package com.utp.bodyplan.reporte;

import com.utp.bodyplan.cliente.ClienteDetalleRepository;
import com.utp.bodyplan.progreso.SesionEntrenamientoRepository;
import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.utp.bodyplan.calificacion.CalificacionCoachRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final int DIAS_VENTANA = 30;
    private static final int DIAS_INACTIVIDAD = 14;
    private static final int SESIONES_ESPERADAS_POR_SEMANA = 3;

    private final UsuarioRepository usuarios;
    private final ClienteDetalleRepository clienteDetalles;
    private final SesionEntrenamientoRepository sesiones;

    @Transactional(readOnly = true)
    public List<ReporteCoachResponse> generar() {
        List<Usuario> coaches = usuarios.findAll().stream()
                .filter(u -> "ENTRENADOR".equals(u.getPerfil().getCodigo()) && u.isEstado())
                .toList();

        LocalDate hoy = LocalDate.now();
        LocalDate inicioVentana = hoy.minusDays(DIAS_VENTANA);
        LocalDate inicioInactividad = hoy.minusDays(DIAS_INACTIVIDAD);

        return coaches.stream().map(coach -> {
            List<Long> idsClientes = clienteDetalles.findAll().stream()
                    .filter(d -> coach.getId().equals(d.getIdCoach()))
                    .map(d -> d.getIdUsuario())
                    .toList();

            int totalClientes = idsClientes.size();
            int conProgreso = 0;
            int inactivos = 0;
            long sesionesCompletadas = 0;

            for (Long idCliente : idsClientes) {
                long sesionesEnVentana = sesiones.countByIdUsuarioAndFechaBetween(idCliente, inicioVentana, hoy);
                long sesionesRecientes = sesiones.countByIdUsuarioAndFechaBetween(idCliente, inicioInactividad, hoy);

                if (sesionesEnVentana > 0) conProgreso++;
                if (sesionesRecientes == 0) inactivos++;
                sesionesCompletadas += sesionesEnVentana;
            }

            long sesionesEsperadas = (long) totalClientes * SESIONES_ESPERADAS_POR_SEMANA
                    * (DIAS_VENTANA / 7);

            BigDecimal cumplimiento = sesionesEsperadas == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(sesionesCompletadas)
                        .divide(BigDecimal.valueOf(sesionesEsperadas), 4, RoundingMode.HALF_UP)
                        .min(BigDecimal.ONE)
                        .multiply(BigDecimal.valueOf(100));

            BigDecimal tasaActivos = totalClientes == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(totalClientes - inactivos)
                        .divide(BigDecimal.valueOf(totalClientes), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

                        Double promedio = calificaciones.promedioDe(coach.getId());
            BigDecimal calificacionSobre100 = promedio == null
                    ? BigDecimal.valueOf(60)  // sin calificaciones todavía: puntaje neutro, ni castiga ni premia
                    : BigDecimal.valueOf(promedio).divide(BigDecimal.valueOf(5), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

            BigDecimal puntaje = cumplimiento.multiply(BigDecimal.valueOf(0.5))
                    .add(tasaActivos.multiply(BigDecimal.valueOf(0.2)))
                    .add(calificacionSobre100.multiply(BigDecimal.valueOf(0.3)))
                    .setScale(0, RoundingMode.HALF_UP);

             return new ReporteCoachResponse(
                    coach.getId(), nombreCorto(coach), totalClientes, conProgreso,
                    cumplimiento.setScale(0, RoundingMode.HALF_UP), promedio, inactivos, puntaje);
        }).toList();
    }

    private String nombreCorto(Usuario u) {
        return u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
    }
    private final CalificacionCoachRepository calificaciones;

}