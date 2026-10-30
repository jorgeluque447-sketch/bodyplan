package com.utp.bodyplan.coach;

import com.utp.bodyplan.common.PaginaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coaches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class CoachController {

    private final CoachService coachService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CoachResponse crear(@Valid @RequestBody CoachRequest r) {
        return coachService.crear(r);
    }

    @GetMapping
    public PaginaResponse<CoachResponse> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "0") int pagina) {
        return coachService.listar(buscar, pagina);
    }

    @GetMapping("/{id}")
    public CoachResponse obtener(@PathVariable Long id) {
        return coachService.obtener(id);
    }

    @PutMapping("/{id}")
    public CoachResponse actualizar(@PathVariable Long id, @Valid @RequestBody CoachActualizarRequest r) {
        return coachService.actualizar(id, r);
    }

    @PatchMapping("/{id}/estado")
    public CoachResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest r) {
        return coachService.cambiarEstado(id, r.activo());
    }
}