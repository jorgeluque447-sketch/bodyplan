package com.utp.bodyplan.coach;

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

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoachService {

    private static final String PERFIL_COACH = "ENTRENADOR";
    private static final int TAMANO_PAGINA = 20;

    private final UsuarioRepository usuarios;
    private final PersonaRepository personas;
    private final PerfilRepository perfiles;
    private final GimnasioRepository gimnasios;
    private final CoachDetalleRepository detalles;
    private final PasswordEncoder encoder;

    @Transactional
    public CoachResponse crear(CoachRequest r) {
        String correo = r.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("Ese correo ya está registrado");
        }
        if (personas.existsByDni(r.dni())) {
            throw new DatoDuplicadoException("Ese DNI ya está registrado");
        }

        Gimnasio gym = gimnasios.findAll().stream().findFirst().orElseThrow();
        Perfil perfil = perfiles.findByCodigo(PERFIL_COACH).orElseThrow();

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

        CoachDetalle d = new CoachDetalle();
        d.setIdUsuario(u.getId());
        d.setSueldo(r.sueldo());
        d.setEspecialidad(r.especialidad().trim());
        d.setHorario(r.horario().trim());
        d = detalles.save(d);

        return CoachResponse.de(u, d);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<CoachResponse> listar(String buscar, int pagina) {
        String q = buscar == null ? "" : buscar.trim();
        Page<Usuario> page = usuarios.buscarCoaches(q,
                PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("id")));

        Map<Long, CoachDetalle> porId = detalles
                .findAllById(page.getContent().stream().map(Usuario::getId).toList())
                .stream()
                .collect(Collectors.toMap(CoachDetalle::getIdUsuario, Function.identity()));

        return PaginaResponse.de(page.map(u -> CoachResponse.de(u, porId.get(u.getId()))));
    }

    @Transactional(readOnly = true)
    public CoachResponse obtener(Long id) {
        Usuario u = buscarCoach(id);
        return CoachResponse.de(u, detalles.findById(id).orElse(null));
    }

    @Transactional
    public CoachResponse actualizar(Long id, CoachActualizarRequest r) {
        Usuario u = buscarCoach(id);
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

        CoachDetalle d = detalles.findById(id).orElseGet(() -> {
            CoachDetalle nuevo = new CoachDetalle();
            nuevo.setIdUsuario(id);
            return nuevo;
        });
        d.setSueldo(r.sueldo());
        d.setEspecialidad(r.especialidad().trim());
        d.setHorario(r.horario().trim());
        d = detalles.save(d);

        return CoachResponse.de(u, d);
    }

    @Transactional
    public CoachResponse cambiarEstado(Long id, boolean activo) {
        Usuario u = buscarCoach(id);
        u.setEstado(activo);
        usuarios.save(u);
        return CoachResponse.de(u, detalles.findById(id).orElse(null));
    }

    private Usuario buscarCoach(Long id) {
        return usuarios.findById(id)
                .filter(u -> PERFIL_COACH.equals(u.getPerfil().getCodigo()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Coach no encontrado"));
    }
}