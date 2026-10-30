package com.utp.bodyplan.cliente;

import com.utp.bodyplan.auth.DatoDuplicadoException;
import com.utp.bodyplan.auth.RecursoNoEncontradoException;
import com.utp.bodyplan.common.PaginaResponse;
import com.utp.bodyplan.usuario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private static final String PERFIL_CLIENTE = "CLIENTE";
    private static final String PERFIL_COACH = "ENTRENADOR";
    private static final int TAMANO_PAGINA = 20;

    private final UsuarioRepository usuarios;
    private final PersonaRepository personas;
    private final PerfilRepository perfiles;
    private final GimnasioRepository gimnasios;
    private final ClienteDetalleRepository detalles;
    private final PasswordEncoder encoder;

    @Transactional
    public ClienteResponse crear(ClienteRequest r) {
        String correo = r.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("Ese correo ya está registrado");
        }
        if (personas.existsByDni(r.dni())) {
            throw new DatoDuplicadoException("Ese DNI ya está registrado");
        }
        Usuario coach = r.idCoach() == null ? null : validarCoach(r.idCoach());

        Gimnasio gym = gimnasios.findAll().stream().findFirst().orElseThrow();
        Perfil perfil = perfiles.findByCodigo(PERFIL_CLIENTE).orElseThrow();

        Persona p = new Persona();
        p.setNombre(r.nombre().trim());
        p.setApePaterno(r.apePaterno().trim());
        p.setApeMaterno(r.apeMaterno().trim());
        p.setDni(r.dni());
        p.setTelefono(r.telefono());
        p = personas.save(p);

        Usuario u = new Usuario();
        u.setPersona(p);
        u.setGimnasio(gym);
        u.setPerfil(perfil);
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(r.password()));
        u = usuarios.save(u);

        ClienteDetalle d = new ClienteDetalle();
        d.setIdUsuario(u.getId());
        d.setObjetivo(limpiar(r.objetivo()));
        d.setIdCoach(coach == null ? null : coach.getId());
        d = detalles.save(d);

        return ClienteResponse.de(u, d, coach == null ? null : nombreCorto(coach));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ClienteResponse> listar(String buscar, int pagina) {
        String q = buscar == null ? "" : buscar.trim();
        Page<Usuario> page = usuarios.buscarClientes(q,
                PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("id")));

        Map<Long, ClienteDetalle> porId = detalles
                .findAllById(page.getContent().stream().map(Usuario::getId).toList())
                .stream()
                .collect(Collectors.toMap(ClienteDetalle::getIdUsuario, Function.identity()));
        Map<Long, String> coaches = nombresCoach(porId.values());

        return PaginaResponse.de(page.map(u -> {
            ClienteDetalle d = porId.get(u.getId());
            String coachNombre = d == null || d.getIdCoach() == null ? null : coaches.get(d.getIdCoach());
            return ClienteResponse.de(u, d, coachNombre);
        }));
    }
        @Transactional(readOnly = true)
    public PaginaResponse<ClienteResponse> misClientes(Long idCoach) {
        var misDetalles = detalles.findAll().stream()
                .filter(d -> idCoach.equals(d.getIdCoach()))
                .toList();

        var idsClientes = misDetalles.stream().map(d -> d.getIdUsuario()).toList();
        var usuariosClientes = usuarios.findAllById(idsClientes);

        var respuestas = usuariosClientes.stream()
                .map(u -> {
                    var detalle = misDetalles.stream()
                            .filter(d -> d.getIdUsuario().equals(u.getId()))
                            .findFirst().orElse(null);
                    return ClienteResponse.de(u, detalle, null);
                })
                .toList();

        return new PaginaResponse<>(respuestas, 0, 1, respuestas.size());
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        Usuario u = buscarCliente(id);
        return armar(u, detalles.findById(id).orElse(null));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteActualizarRequest r) {
        Usuario u = buscarCliente(id);
        String correo = r.correo().trim().toLowerCase();

        if (usuarios.existsByCorreoAndIdNot(correo, id)) {
            throw new DatoDuplicadoException("Ese correo ya está registrado");
        }
        if (personas.existsByDniAndIdNot(r.dni(), u.getPersona().getId())) {
            throw new DatoDuplicadoException("Ese DNI ya está registrado");
        }

        Persona p = u.getPersona();
        p.setNombre(r.nombre().trim());
        p.setApePaterno(r.apePaterno().trim());
        p.setApeMaterno(r.apeMaterno().trim());
        p.setDni(r.dni());
        p.setTelefono(r.telefono());
        personas.save(p);

        u.setCorreo(correo);
        usuarios.save(u);

        ClienteDetalle d = detalleOCrear(id);
        d.setObjetivo(limpiar(r.objetivo()));
        d = detalles.save(d);

        return armar(u, d);
    }

    @Transactional
    public ClienteResponse cambiarEstado(Long id, boolean activo) {
        Usuario u = buscarCliente(id);
        u.setEstado(activo);
        usuarios.save(u);
        return armar(u, detalles.findById(id).orElse(null));
    }

    @Transactional
    public ClienteResponse asignarCoach(Long id, Long idCoach) {
        Usuario u = buscarCliente(id);
        validarCoach(idCoach);

        ClienteDetalle d = detalleOCrear(id);
        d.setIdCoach(idCoach);
        d = detalles.save(d);

        return armar(u, d);
    }

    @Transactional
    public ClienteResponse actualizarPlan(Long idCliente, Long idCoach, PlanPersonalizadoRequest r) {
        Usuario u = buscarCliente(idCliente);

        ClienteDetalle d = detalleOCrear(idCliente);
        if (!idCoach.equals(d.getIdCoach())) {
            throw new RecursoNoEncontradoException("Ese cliente no es tuyo");
        }

        d.setHorarioTexto(r.horarioTexto());
        d.setNutricionTexto(r.nutricionTexto());
        d.setMetaPesoKg(r.metaPesoKg());
        d.setMetaCinturaCm(r.metaCinturaCm());
        d = detalles.save(d);

        return armar(u, d);
    }

    // ----- apoyo -----

    private Usuario buscarCliente(Long id) {
        return usuarios.findById(id)
                .filter(u -> PERFIL_CLIENTE.equals(u.getPerfil().getCodigo()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
    }

    /** El coach debe existir, ser entrenador y estar activo. */
    private Usuario validarCoach(Long idCoach) {
        return usuarios.findById(idCoach)
                .filter(c -> PERFIL_COACH.equals(c.getPerfil().getCodigo()) && c.isEstado())
                .orElseThrow(() -> new RecursoNoEncontradoException("Coach no encontrado o inactivo"));
    }

    private ClienteDetalle detalleOCrear(Long id) {
        return detalles.findById(id).orElseGet(() -> {
            ClienteDetalle nuevo = new ClienteDetalle();
            nuevo.setIdUsuario(id);
            return nuevo;
        });
    }

    private ClienteResponse armar(Usuario u, ClienteDetalle d) {
        String coachNombre = null;
        if (d != null && d.getIdCoach() != null) {
            coachNombre = usuarios.findById(d.getIdCoach()).map(this::nombreCorto).orElse(null);
        }
        return ClienteResponse.de(u, d, coachNombre);
    }

    private Map<Long, String> nombresCoach(Collection<ClienteDetalle> ds) {
        var ids = ds.stream().map(ClienteDetalle::getIdCoach).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return usuarios.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, this::nombreCorto));
    }

    private String nombreCorto(Usuario u) {
        return u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}