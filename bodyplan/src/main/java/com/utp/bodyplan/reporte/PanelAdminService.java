package com.utp.bodyplan.reporte;

import com.utp.bodyplan.membresia.Membresia;
import com.utp.bodyplan.membresia.MembresiaRepository;
import com.utp.bodyplan.ejercicio.EjercicioRepository;
import com.utp.bodyplan.progreso.SesionEntrenamientoRepository;
import com.utp.bodyplan.rutina.ClienteRutinaRepository;
import com.utp.bodyplan.rutina.RutinaRepository;
import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PanelAdminService {

    private static final DateTimeFormatter MES_CORTO = DateTimeFormatter.ofPattern("MMM", new Locale("es", "ES"));
    private static final int DIAS_SIN_ENTRENAR = 14;
    private static final int DIAS_AVISO_MEMBRESIA = 7;
    private static final int DIAS_RUTINA_SIN_RENOVAR = 60;
    private static final int PUNTAJE_MINIMO_COACH = 65;

    private final UsuarioRepository usuarios;
    private final MembresiaRepository membresias;
    private final EjercicioRepository ejercicios;
    private final RutinaRepository rutinas;
    private final ClienteRutinaRepository clienteRutinas;
    private final SesionEntrenamientoRepository sesiones;
    private final ReporteService reporteService;

    @Transactional(readOnly = true)
    public PanelAdminResponse generar() {
        return new PanelAdminResponse(altasPorMes(), ingresosDelMes(), actividadReciente(), atencionRequerida());
    }

    private List<AltaMesResponse> altasPorMes() {
        LocalDate hoy = LocalDate.now();
        List<Usuario> clientes = usuarios.findAll().stream()
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()))
                .toList();

        List<AltaMesResponse> resultado = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(hoy.minusMonths(i));
            long cantidad = clientes.stream()
                    .filter(u -> u.getFechaCreacion() != null && YearMonth.from(u.getFechaCreacion()).equals(ym))
                    .count();
            resultado.add(new AltaMesResponse(capitalizar(ym.format(MES_CORTO)), cantidad));
        }
        return resultado;
    }

    private BigDecimal ingresosDelMes() {
        YearMonth actual = YearMonth.now();
        return membresias.findAll().stream()
                .filter(m -> m.getFechaRegistro() != null && YearMonth.from(m.getFechaRegistro()).equals(actual))
                .map(Membresia::getPrecioPagado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<EventoActividadResponse> actividadReciente() {
        List<EventoActividadResponse> eventos = new ArrayList<>();

        usuarios.findAll().stream()
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()) && u.getFechaCreacion() != null)
                .forEach(u -> eventos.add(new EventoActividadResponse(
                        "Nuevo cliente: " + nombreCorto(u), u.getFechaCreacion())));

        membresias.findAll().stream()
                .filter(m -> m.getFechaRegistro() != null)
                .forEach(m -> {
                    String nombreCliente = usuarios.findById(m.getIdUsuario())
                            .map(this::nombreCorto).orElse("Un cliente");
                    eventos.add(new EventoActividadResponse(
                            nombreCliente + " pagó el plan " + m.getPlan().getNombre(), m.getFechaRegistro()));
                });

        ejercicios.findAll().stream()
                .filter(e -> e.getFechaCreacion() != null)
                .forEach(e -> eventos.add(new EventoActividadResponse(
                        "Ejercicio agregado: " + e.getNombre(), e.getFechaCreacion())));

        rutinas.findAll().stream()
                .filter(r -> r.getFechaCreacion() != null)
                .forEach(r -> {
                    String nombreCoach = usuarios.findById(r.getIdCoach())
                            .map(this::nombreCorto).orElse("Un coach");
                    eventos.add(new EventoActividadResponse(
                            nombreCoach + " creó la rutina " + r.getNombre(), r.getFechaCreacion()));
                });

        return eventos.stream()
                .sorted(Comparator.comparing(EventoActividadResponse::fecha).reversed())
                .limit(8)
                .toList();
    }

    private AtencionRequeridaResponse atencionRequerida() {
        LocalDate hoy = LocalDate.now();
        LocalDate hace14 = hoy.minusDays(DIAS_SIN_ENTRENAR);
        LocalDate hace60 = hoy.minusDays(DIAS_RUTINA_SIN_RENOVAR);

        List<Usuario> clientesActivos = usuarios.findAll().stream()
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()) && u.isEstado())
                .toList();

        long sinEntrenar14 = clientesActivos.stream()
                .filter(u -> sesiones.countByIdUsuarioAndFechaBetween(u.getId(), hace14, hoy) == 0)
                .count();

        long porVencer = clientesActivos.stream()
                .filter(u -> membresias.buscarVigente(u.getId())
                        .map(m -> {
                            long dias = ChronoUnit.DAYS.between(hoy, m.getFechaFin());
                            return dias >= 0 && dias <= DIAS_AVISO_MEMBRESIA;
                        })
                        .orElse(false))
                .count();

        long coachesBajoPuntaje = reporteService.generar().stream()
                .filter(r -> r.puntaje().compareTo(BigDecimal.valueOf(PUNTAJE_MINIMO_COACH)) < 0)
                .count();

        long rutinasPorRenovar = clienteRutinas.findByActivaTrue().stream()
                .filter(cr -> cr.getFechaAsignacion().isBefore(hace60.atStartOfDay()))
                .count();

        return new AtencionRequeridaResponse(sinEntrenar14, porVencer, coachesBajoPuntaje, rutinasPorRenovar);
    }

    private String nombreCorto(Usuario u) {
        return u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
    }

    private String capitalizar(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}