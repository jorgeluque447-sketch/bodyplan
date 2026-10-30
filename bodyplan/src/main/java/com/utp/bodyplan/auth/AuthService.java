package com.utp.bodyplan.auth;

import com.utp.bodyplan.usuario.Usuario;
import com.utp.bodyplan.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final long DURACION_SEGUNDOS = 3600;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarios.findByCorreo(req.correo().trim().toLowerCase())
                .filter(Usuario::isEstado)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        String nombre = u.getPersona().getNombre() + " " + u.getPersona().getApePaterno();
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bodyplan")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(DURACION_SEGUNDOS))
                .subject(String.valueOf(u.getId()))
                .claim("perfil", u.getPerfil().getCodigo())
                .claim("gimnasio", u.getGimnasio().getId())
                .claim("nombre", nombre)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims))
                .getTokenValue();

        return new LoginResponse(token, u.getPerfil().getCodigo(), nombre, DURACION_SEGUNDOS);
    }
}