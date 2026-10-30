package com.utp.bodyplan.rutina;

import com.utp.bodyplan.auth.RecursoNoEncontradoException;
import com.utp.bodyplan.cliente.ClienteDetalleRepository;
import com.utp.bodyplan.ejercicio.Ejercicio;
import com.utp.bodyplan.ejercicio.EjercicioRepository;
import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RutinaService {

    private final RutinaRepository rutinas;
    private final RutinaEjercicioRepository rutinaEjercicios;
    private final ClienteRutinaRepository clienteRutinas;
    private final EjercicioRepository ejercicios;
    private final UsuarioRepository usuarios;
    private final ClienteDetalleRepository clienteDetalles;

    @Transactional
    public RutinaResponse crear(Long idCoach, RutinaRequest r) {
        Rutina rutina = new Rutina();
        rutina.setNombre(r.nombre().trim());
        rutina.setIdCoach(idCoach);
        rutina = rutinas.save(rutina);
        guardarEjercicios(rutina, r.ejercicios());
        return armar(rutina);
    }

    @Transactional(readOnly = true)
    public List<RutinaResponse> listarDeCoach(Long idCoach) {
        return rutinas.findByIdCoachAndEstadoTrue(idCoach).stream().map(this::armar).toList();
    }

    @Transactional(readOnly = true)
    public RutinaResponse obtener(Long id) {
        return armar(buscarRutina(id));
    }

    /** El admin puede asignar cualquier rutina; el coach solo las suyas a sus propios clientes. */
    @Transactional
    public void asignar(Long idUsuarioQueAsigna, boolean esAdmin, Long idCliente, Long idRutina) {
        Rutina rutina = buscarRutina(idRutina);
        if (!esAdmin && !rutina.getIdCoach().equals(idUsuarioQueAsigna)) {
            throw new AccessDeniedException("Esa rutina no te pertenece");
        }
        Usuario cliente = usuarios.findById(idCliente)
                .filter(u -> "CLIENTE".equals(u.getPerfil().getCodigo()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        if (!esAdmin) {
            Long idCoachDelCliente = clienteDetalles.findById(idCliente).map(d -> d.getIdCoach()).orElse(null);
            if (!idUsuarioQueAsigna.equals(idCoachDelCliente)) {
                throw new AccessDeniedException("Ese cliente no es tuyo");
            }
        }

        clienteRutinas.desactivarActual(cliente.getId());
        ClienteRutina cr = new ClienteRutina();
        cr.setIdUsuario(cliente.getId());
        cr.setRutina(rutina);
        clienteRutinas.save(cr);
    }

    @Transactional(readOnly = true)
    public RutinaClienteResponse rutinaDeCliente(Long idCliente) {
        ClienteRutina cr = clienteRutinas.findByIdUsuarioAndActivaTrue(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Todavía no tienes una rutina asignada"));
        List<EjercicioEnRutinaResponse> detalle = detalleDeRutina(cr.getRutina().getId());
        return new RutinaClienteResponse(cr.getRutina().getId(), cr.getRutina().getNombre(),
                cr.getFechaAsignacion(), detalle);
    }

    // ----- apoyo -----

    private void guardarEjercicios(Rutina rutina, List<EjercicioEnRutinaRequest> lista) {
        int orden = 1;
        for (EjercicioEnRutinaRequest item : lista) {
            Ejercicio ej = ejercicios.findById(item.idEjercicio())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Ejercicio no encontrado"));
            RutinaEjercicio re = new RutinaEjercicio();
            re.setRutina(rutina);
            re.setEjercicio(ej);
            re.setOrden(orden++);
            re.setSeries(item.series());
            re.setRepeticiones(item.repeticiones().trim());
            re.setDescansoSegundos(item.descansoSegundos() == null ? 60 : item.descansoSegundos());
            rutinaEjercicios.save(re);
        }
    }

    private Rutina buscarRutina(Long id) {
        return rutinas.findById(id).filter(Rutina::isEstado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rutina no encontrada"));
    }

    private List<EjercicioEnRutinaResponse> detalleDeRutina(Long idRutina) {
        return rutinaEjercicios.findByRutinaIdOrderByOrden(idRutina).stream()
                .map(re -> new EjercicioEnRutinaResponse(
                        re.getEjercicio().getId(), re.getEjercicio().getNombre(),
                        re.getEjercicio().getGrupoMuscular(), re.getEjercicio().getFotoUrl(),
                        re.getOrden(), re.getSeries(), re.getRepeticiones(), re.getDescansoSegundos()))
                .toList();
    }

    private RutinaResponse armar(Rutina rutina) {
        List<EjercicioEnRutinaResponse> detalle = detalleDeRutina(rutina.getId());
        return new RutinaResponse(rutina.getId(), rutina.getNombre(), rutina.getIdCoach(),
                rutina.isEstado(), detalle, 0);
    }
}