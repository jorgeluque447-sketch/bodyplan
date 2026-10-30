package com.utp.bodyplan.coach;

import com.utp.bodyplan.cliente.ClienteDetalle;
import com.utp.bodyplan.cliente.ClienteDetalleRepository;
import com.utp.bodyplan.progreso.SesionEntrenamiento;
import com.utp.bodyplan.progreso.SesionEntrenamientoRepository;
import com.utp.bodyplan.rutina.ClienteRutina;
import com.utp.bodyplan.rutina.ClienteRutinaRepository;
import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PanelCoachService {

    private static final int DIAS_VENTANA = 30;
    private static final int SESIONES_ESPERADAS_SEMANA = 3;
    private static final int DIAS_SIN_REGISTRAR = 7;
    private static final int DIAS_RUTINA_SIN_RENOVAR = 60;

    private final UsuarioRepository usuarios;
    private final ClienteDetalleRepository clienteDetalles;
    private final SesionEntrenamientoRepository sesiones;
    private final ClienteRutinaRepository clienteRutinas;

    @Transactional(readOnly = true)
    public PanelCoachResponse generar(Long idCoach) {
        List<ClienteDetalle> misDetalles = clienteDetalles.findAll().stream()
                .filter(d -> idCoach.equals(d.getIdCoach()))
                .toList();

        List<Usuario> misClientes = usuarios.findAllById(
                misDetalles.stream().map(ClienteDetalle::getIdUsuario).toList());

        LocalDate hoy = LocalDate.now();
        int entrenaronHoy = 0;
        int sinRegistrar = 0;
        int rutinasPorRenovar = 0;

        List<ClienteFilaPanelResponse> filas = misClientes.stream().map(u -> {
            List<SesionEntrenamiento> misSesiones = sesiones.findByIdUsuarioOrderByFechaDesc(u.getId());
            Optional<SesionEntrenamiento> ultima = misSesiones.stream().findFirst();

            long sesionesEnVentana = sesiones.countByIdUsuarioAndFechaBetween(
                    u.getId(), hoy.minusDays(DIAS_VENTANA), hoy);
            long esperadas = (long) SESIONES_ESPERADAS_SEMANA * (DIAS_VENTANA / 7);
            int cumplimiento = esperadas == 0 ? 0 :
                    (int) Math.min(100, Math.round((sesionesEnVentana * 100.0) / esperadas));

            String rutinaNombre = clienteRutinas.findByIdUsuarioAndActivaTrue(u.getId())
                    .map(cr -> cr.getRutina().getNombre()).orElse("Sin rutina");

            String ultimaSesionTexto;
            String estado;
            if (ultima.isEmpty()) {
                ultimaSesionTexto = "Sin registrar";
                estado = "Inactivo";
            } else {
                long diasDesde = ChronoUnit.DAYS.between(ultima.get().getFecha(), hoy);
                ultimaSesionTexto = diasDesde == 0 ? "Hoy" : diasDesde == 1 ? "Ayer" : "Hace " + diasDesde + " días";
                estado = diasDesde <= 2 ? "Al día" : diasDesde <= 7 ? "Atención" : "Inactivo";
            }

            return new ClienteFilaPanelResponse(u.getId(), nombreCorto(u), rutinaNombre,
                    ultimaSesionTexto, cumplimiento, estado);
        }).toList();

        for (Usuario u : misClientes) {
            boolean entrenoHoy = sesiones.findByIdUsuarioOrderByFechaDesc(u.getId()).stream()
                    .anyMatch(s -> s.getFecha().equals(hoy));
            if (entrenoHoy) entrenaronHoy++;

            Optional<SesionEntrenamiento> ultima = sesiones.findByIdUsuarioOrderByFechaDesc(u.getId())
                    .stream().findFirst();
            boolean sinRegistrarMasDe7 = ultima.isEmpty()
                    || ChronoUnit.DAYS.between(ultima.get().getFecha(), hoy) > DIAS_SIN_REGISTRAR;
            if (sinRegistrarMasDe7) sinRegistrar++;
        }

        LocalDate hace60 = hoy.minusDays(DIAS_RUTINA_SIN_RENOVAR);
        rutinasPorRenovar = (int) clienteRutinas.findByActivaTrue().stream()
                .filter(cr -> misClientes.stream().anyMatch(u -> u.getId().equals(cr.getIdUsuario())))
                .filter(cr -> cr.getFechaAsignacion().isBefore(hace60.atStartOfDay()))
                .count();

        return new PanelCoachResponse(misClientes.size(), entrenaronHoy, rutinasPorRenovar, sinRegistrar, filas);
    }

    private String nombreCorto(Usuario u) {
        return u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
    }
        private static final java.time.format.DateTimeFormatter MES_CORTO2 =
            java.time.format.DateTimeFormatter.ofPattern("MMM", new java.util.Locale("es", "ES"));

    @Transactional(readOnly = true)
    public java.util.List<com.utp.bodyplan.reporte.AltaMesResponse> clientesAtendidosPorMes(Long idCoach) {
        var misIds = clienteDetalles.findAll().stream()
                .filter(d -> idCoach.equals(d.getIdCoach()))
                .map(ClienteDetalle::getIdUsuario)
                .toList();

        LocalDate hoy = LocalDate.now();
        var resultado = new java.util.ArrayList<com.utp.bodyplan.reporte.AltaMesResponse>();
        for (int i = 5; i >= 0; i--) {
            java.time.YearMonth ym = java.time.YearMonth.from(hoy.minusMonths(i));
            long cantidad = misIds.stream()
                    .filter(idCliente -> sesiones.findByIdUsuarioOrderByFechaDesc(idCliente).stream()
                            .anyMatch(s -> java.time.YearMonth.from(s.getFecha()).equals(ym)))
                    .count();
            String mes = ym.format(MES_CORTO2);
            mes = mes.isEmpty() ? mes : Character.toUpperCase(mes.charAt(0)) + mes.substring(1);
            resultado.add(new com.utp.bodyplan.reporte.AltaMesResponse(mes, cantidad));
        }
        return resultado;
    }
}