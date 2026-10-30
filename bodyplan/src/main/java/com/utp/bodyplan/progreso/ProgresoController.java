package com.utp.bodyplan.progreso;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProgresoController {

    private final ProgresoService progresoService;

    @PostMapping("/api/clientes/{id}/sesiones")
    @PreAuthorize("#id.toString() == authentication.name")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionResponse registrarSesion(@PathVariable Long id, @RequestBody SesionRequest r) {
        return progresoService.registrarSesion(id, r);
    }

    @GetMapping("/api/clientes/{id}/sesiones")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR') or #id.toString() == authentication.name")
    public List<SesionResponse> misSesiones(@PathVariable Long id) {
        return progresoService.misSesiones(id);
    }

    @PostMapping("/api/clientes/{id}/mediciones")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicionResponse registrarMedicion(@PathVariable Long id, @Valid @RequestBody MedicionRequest r,
                                               Authentication auth) {
        return progresoService.registrarMedicion(id, Long.valueOf(auth.getName()), r);
    }

    @GetMapping("/api/clientes/{id}/mediciones")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR') or #id.toString() == authentication.name")
    public List<MedicionResponse> misMediciones(@PathVariable Long id) {
        return progresoService.misMediciones(id);
    }

    @PostMapping("/api/mediciones/{id}/foto")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public MedicionResponse subirFoto(@PathVariable Long id, @RequestParam("foto") MultipartFile foto) {
        return progresoService.subirFotoMedicion(id, foto);
    }
}