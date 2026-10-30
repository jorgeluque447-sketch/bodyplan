package com.utp.bodyplan.config;

import com.utp.bodyplan.usuario.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInicializador implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PersonaRepository personas;
    private final GimnasioRepository gimnasios;
    private final PerfilRepository perfiles;
    private final PasswordEncoder encoder;

    @Value("${bodyplan.admin.correo:admin@bodyplan.test}")
    private String correo;

    @Value("${bodyplan.admin.password:Admin123!}")
    private String password;

    @Override
    public void run(String... args) {
        if (usuarios.existsByCorreo(correo)) return;

        Gimnasio gym = gimnasios.findAll().stream().findFirst().orElseThrow();
        Perfil perfil = perfiles.findByCodigo("ADMINISTRADOR").orElseThrow();

        Persona p = new Persona();
        p.setNombre("Administrador");
        p.setApePaterno("Del");
        p.setApeMaterno("Sistema");
        p.setDni("00000001");
        p = personas.save(p);

        Usuario u = new Usuario();
        u.setPersona(p);
        u.setGimnasio(gym);
        u.setPerfil(perfil);
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(password));
        usuarios.save(u);

        System.out.println(">>> Administrador creado: " + correo);
    }
}