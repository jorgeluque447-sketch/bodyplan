package com.utp.bodyplan.ejercicio;

import com.utp.bodyplan.coach.EstadoRequest;
import com.utp.bodyplan.common.PaginaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ejercicios")
@RequiredArgsConstructor
public class EjercicioController {

    private final EjercicioService ejercicioService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EjercicioResponse crear(@Valid @RequestBody EjercicioRequest r) {
        return ejercicioService.crear(r);
    }

    @PostMapping("/{id}/foto")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EjercicioResponse subirFoto(@PathVariable Long id, @RequestParam("foto") MultipartFile foto) {
        return ejercicioService.subirFoto(id, foto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public PaginaResponse<EjercicioResponse> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "0") int pagina) {
        return ejercicioService.listar(buscar, pagina);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public EjercicioResponse obtener(@PathVariable Long id) {
        return ejercicioService.obtener(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EjercicioResponse actualizar(@PathVariable Long id, @Valid @RequestBody EjercicioRequest r) {
        return ejercicioService.actualizar(id, r);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EjercicioResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest r) {
        return ejercicioService.cambiarEstado(id, r.activo());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        ejercicioService.eliminar(id);
    }
}