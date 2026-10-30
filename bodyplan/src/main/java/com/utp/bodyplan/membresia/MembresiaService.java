package com.utp.bodyplan.membresia;

import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MembresiaService {

    private static final int DIAS_AVISO_VENCIMIENTO = 7;

    private final PlanMembresiaRepository planes;
    private final MembresiaRepository membresias;
    private final UsuarioRepository usuarios;

    @Transactional(readOnly = true)
    public List<PlanResponse> listarPlanes() {
        return planes.findByEstadoTrue().stream().map(PlanResponse::de).toList();
    }

    @Transactional
    public MembresiaResponse registrarPago(Long idUsuarioCliente, RegistrarPagoRequest r) {
        Usuario cliente = usuarios.findById(idUsuarioCliente)
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()))
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        PlanMembresia plan = planes.findById(r.idPlan())
                .filter(PlanMembresia::isEstado)
                .orElseThrow(() -> new IllegalArgumentException("Plan no encontrado"));

        LocalDate hoy = LocalDate.now();
        // Si todavía tiene días vigentes, la renovación se suma al final, no se pierden días pagados
        LocalDate inicio = membresias.buscarVigente(idUsuarioCliente)
                .map(Membresia::getFechaFin)
                .filter(fin -> fin.isAfter(hoy))
                .orElse(hoy);
        LocalDate fin = inicio.plusDays(plan.getDiasDuracion());

        BigDecimal factor = BigDecimal.ONE.subtract(
                plan.getDescuentoPorcentaje().divide(BigDecimal.valueOf(100)));
        BigDecimal precioFinal = plan.getPrecio().multiply(factor).setScale(2, RoundingMode.HALF_UP);

        Membresia m = new Membresia();
        m.setIdUsuario(idUsuarioCliente);
        m.setPlan(plan);
        m.setFechaInicio(inicio);
        m.setFechaFin(fin);
        m.setPrecioPagado(precioFinal);
        m.setMedioPago(r.medioPago());
        membresias.save(m);

        return armar(cliente, m);
    }

    @Transactional(readOnly = true)
    public MembresiaResponse obtenerDeCliente(Long idUsuarioCliente) {
        Usuario cliente = usuarios.findById(idUsuarioCliente)
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()))
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        Optional<Membresia> vigente = membresias.buscarVigente(idUsuarioCliente);
        if (vigente.isEmpty()) {
            return new MembresiaResponse(idUsuarioCliente, nombreCorto(cliente),
                    null, null, null, null, null, null, null, "SIN_MEMBRESIA", 0);
        }
        return armar(cliente, vigente.get());
    }

    @Transactional(readOnly = true)
    public List<MembresiaResponse> listarDetalle() {
        return usuarios.findAll().stream()
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()))
                .map(c -> membresias.buscarVigente(c.getId())
                        .map(m -> armar(c, m))
                        .orElse(new MembresiaResponse(c.getId(), nombreCorto(c),
                                null, null, null, null, null, null, null, "SIN_MEMBRESIA", 0)))
                .toList();
    }

    private MembresiaResponse armar(Usuario cliente, Membresia m) {
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), m.getFechaFin());
        String estado = dias < 0 ? "VENCIDA" : dias <= DIAS_AVISO_VENCIMIENTO ? "POR_VENCER" : "ACTIVA";

        return new MembresiaResponse(
                cliente.getId(), nombreCorto(cliente), m.getPlan().getNombre(),
                m.getFechaInicio(), m.getFechaFin(), m.getPrecioPagado(),
                m.getPlan().getDescuentoPorcentaje(), m.getPlan().getBeneficio(),
                m.getMedioPago(), estado, Math.max(dias, 0));
    }

    private String nombreCorto(Usuario u) {
        return u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
    }

        private static final java.time.format.DateTimeFormatter MES_CORTO =
            java.time.format.DateTimeFormatter.ofPattern("MMM", new java.util.Locale("es", "ES"));

    @Transactional(readOnly = true)
    public java.util.List<IngresoMesResponse> ingresosPorMes() {
        LocalDate hoy = LocalDate.now();
        var todas = membresias.findAll();
        var resultado = new java.util.ArrayList<IngresoMesResponse>();
        for (int i = 5; i >= 0; i--) {
            java.time.YearMonth ym = java.time.YearMonth.from(hoy.minusMonths(i));
            BigDecimal total = todas.stream()
                    .filter(m -> java.time.YearMonth.from(m.getFechaRegistro()).equals(ym))
                    .map(Membresia::getPrecioPagado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            String mes = ym.format(MES_CORTO);
            mes = mes.isEmpty() ? mes : Character.toUpperCase(mes.charAt(0)) + mes.substring(1);
            resultado.add(new IngresoMesResponse(mes, total));
        }
        return resultado;
    }
}