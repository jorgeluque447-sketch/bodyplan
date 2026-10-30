package com.utp.bodyplan.auth;

import com.utp.bodyplan.usuario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final PersonaRepository personas;
    private final UsuarioRepository usuarios;
    private final PerfilRepository perfiles;
    private final GimnasioRepository gimnasios;
    private final PasswordEncoder encoder;
    private final AuthService authService;

    @Transactional
    public LoginResponse registrarCliente(RegistroRequest r) {
        String correo = r.correo().trim().toLowerCase();

        if (usuarios.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("Ese correo ya está registrado");
        }
        if (personas.existsByDni(r.dni())) {
            throw new DatoDuplicadoException("Ese DNI ya está registrado");
        }

        // Un solo gimnasio: todos los clientes caen en el primero
        Gimnasio gym = gimnasios.findAll().stream().findFirst().orElseThrow();
        // El perfil lo decide el servidor, nunca el formulario
        Perfil perfil = perfiles.findByCodigo("CLIENTE").orElseThrow();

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
        usuarios.save(u);

        return authService.login(new LoginRequest(correo, r.password()));
    }
}