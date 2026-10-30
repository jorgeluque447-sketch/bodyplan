package com.utp.bodyplan.calificacion;

import com.utp.bodyplan.auth.RecursoNoEncontradoException;
import com.utp.bodyplan.cliente.ClienteDetalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CalificacionService {

    private static final int DIAS_ENTRE_CALIFICACIONES = 30;

    private final CalificacionCoachRepository calificaciones;
    private final ClienteDetalleRepository clienteDetalles;

    @Transactional
    public CalificacionResponse calificar(Long idCliente, CalificacionRequest r) {
        Long idCoach = clienteDetalles.findById(idCliente)
                .map(d -> d.getIdCoach())
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes un coach asignado"));

        calificaciones.findFirstByIdClienteOrderByFechaDesc(idCliente).ifPresent(ultima -> {
            if (ultima.getFecha().isAfter(LocalDateTime.now().minusDays(DIAS_ENTRE_CALIFICACIONES))) {
                throw new IllegalStateException("Ya calificaste a tu coach este mes");
            }
        });

        CalificacionCoach c = new CalificacionCoach();
        c.setIdCliente(idCliente);
        c.setIdCoach(idCoach);
        c.setPuntaje(r.puntaje());
        c.setComentario(r.comentario());
        c = calificaciones.save(c);

        return new CalificacionResponse(c.getId(), c.getPuntaje(), c.getComentario(), c.getFecha());
    }

    @Transactional(readOnly = true)
    public Double promedioDe(Long idCoach) {
        return calificaciones.promedioDe(idCoach);
    }
}