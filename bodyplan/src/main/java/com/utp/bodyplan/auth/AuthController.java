package com.utp.bodyplan.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegistroService registroService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse registro(@Valid @RequestBody RegistroRequest req) {
        return registroService.registrarCliente(req);
    }

    @GetMapping("/yo")
    public Map<String, Object> yo(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "idUsuario", jwt.getSubject(),
                "perfil", jwt.getClaimAsString("perfil"),
                "nombre", jwt.getClaimAsString("nombre"));
    }
}