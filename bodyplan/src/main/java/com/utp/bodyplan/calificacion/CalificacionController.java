package com.utp.bodyplan.calificacion;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CalificacionController {

    private final CalificacionService calificacionService;

    @PostMapping("/api/clientes/{id}/calificar-coach")
    @PreAuthorize("#id.toString() == authentication.name")
    @ResponseStatus(HttpStatus.CREATED)
    public CalificacionResponse calificar(@PathVariable Long id, @Valid @RequestBody CalificacionRequest r) {
        return calificacionService.calificar(id, r);
    }
}