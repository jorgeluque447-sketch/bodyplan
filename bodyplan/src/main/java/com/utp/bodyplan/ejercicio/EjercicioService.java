package com.utp.bodyplan.ejercicio;

import com.utp.bodyplan.auth.RecursoNoEncontradoException;
import com.utp.bodyplan.common.PaginaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EjercicioService {

    private static final int TAMANO_PAGINA = 20;
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final EjercicioRepository ejercicios;

    @Value("${bodyplan.uploads.dir}")
    private String uploadsDir;

    @Transactional
    public EjercicioResponse crear(EjercicioRequest r) {
        Ejercicio e = new Ejercicio();
        copiarDatos(e, r);
        return EjercicioResponse.de(ejercicios.save(e));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<EjercicioResponse> listar(String buscar, int pagina) {
        String q = buscar == null ? "" : buscar.trim();
        Page<Ejercicio> page = ejercicios.buscar(q,
                PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre")));
        return PaginaResponse.de(page.map(EjercicioResponse::de));
    }

    @Transactional(readOnly = true)
    public EjercicioResponse obtener(Long id) {
        return EjercicioResponse.de(buscarEjercicio(id));
    }

    @Transactional
    public EjercicioResponse actualizar(Long id, EjercicioRequest r) {
        Ejercicio e = buscarEjercicio(id);
        copiarDatos(e, r);
        return EjercicioResponse.de(ejercicios.save(e));
    }

    @Transactional
    public EjercicioResponse cambiarEstado(Long id, boolean activo) {
        Ejercicio e = buscarEjercicio(id);
        e.setEstado(activo);
        return EjercicioResponse.de(ejercicios.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        Ejercicio e = buscarEjercicio(id);
        borrarArchivoSiExiste(e.getFotoUrl());
        ejercicios.delete(e);
    }

    @Transactional
    public EjercicioResponse subirFoto(Long id, MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una foto");
        }
        if (!TIPOS_PERMITIDOS.contains(foto.getContentType())) {
            throw new IllegalArgumentException("La foto debe ser JPG, PNG o WEBP");
        }

        Ejercicio e = buscarEjercicio(id);
        borrarArchivoSiExiste(e.getFotoUrl());

        String extension = switch (foto.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String nombreArchivo = UUID.randomUUID() + extension;

        try {
            Path carpeta = Path.of(uploadsDir, "ejercicios");
            Files.createDirectories(carpeta);
            Files.copy(foto.getInputStream(), carpeta.resolve(nombreArchivo));
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar la foto", ex);
        }

        e.setFotoUrl("/uploads/ejercicios/" + nombreArchivo);
        return EjercicioResponse.de(ejercicios.save(e));
    }

    // ----- apoyo -----

    private Ejercicio buscarEjercicio(Long id) {
        return ejercicios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ejercicio no encontrado"));
    }

    private void copiarDatos(Ejercicio e, EjercicioRequest r) {
        e.setNombre(r.nombre().trim());
        e.setGrupoMuscular(r.grupoMuscular().trim());
        e.setDescripcion(r.descripcion().trim());
        e.setComoHacerlo(r.comoHacerlo().trim());
    }

    private void borrarArchivoSiExiste(String fotoUrl) {
        if (fotoUrl == null) return;
        try {
            Files.deleteIfExists(Path.of(uploadsDir, fotoUrl.replaceFirst("^/uploads/", "")));
        } catch (IOException ignored) {
            // si no se pudo borrar el archivo viejo, no detiene el proceso
        }
    }
}