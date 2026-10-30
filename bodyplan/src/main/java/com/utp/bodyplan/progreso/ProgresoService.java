package com.utp.bodyplan.progreso;

import com.utp.bodyplan.auth.RecursoNoEncontradoException;
import com.utp.bodyplan.rutina.ClienteRutinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProgresoService {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final SesionEntrenamientoRepository sesiones;
    private final MedicionRepository mediciones;
    private final ClienteRutinaRepository clienteRutinas;

    @Value("${bodyplan.uploads.dir}")
    private String uploadsDir;

    @Transactional
    public SesionResponse registrarSesion(Long idCliente, SesionRequest r) {
        var cr = clienteRutinas.findByIdUsuarioAndActivaTrue(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("No tienes una rutina asignada"));

        SesionEntrenamiento s = new SesionEntrenamiento();
        s.setIdUsuario(idCliente);
        s.setRutina(cr.getRutina());
        s.setFecha(LocalDate.now());
        s.setCompletada(r.completada());
        s = sesiones.save(s);

        return new SesionResponse(s.getId(), cr.getRutina().getNombre(), s.getFecha(), s.isCompletada());
    }

    @Transactional(readOnly = true)
    public List<SesionResponse> misSesiones(Long idCliente) {
        return sesiones.findByIdUsuarioOrderByFechaDesc(idCliente).stream()
                .map(s -> new SesionResponse(s.getId(), s.getRutina().getNombre(), s.getFecha(), s.isCompletada()))
                .toList();
    }

    @Transactional
    public MedicionResponse registrarMedicion(Long idCliente, Long idRegistrador, MedicionRequest r) {
        Medicion m = new Medicion();
        m.setIdUsuario(idCliente);
        m.setIdRegistradoPor(idRegistrador);
        m.setFecha(LocalDate.now());
        m.setPeso(r.peso());
        m.setCintura(r.cintura());
        m.setPecho(r.pecho());
        m.setBrazo(r.brazo());
        m.setObservaciones(r.observaciones());
        m = mediciones.save(m);
        return armar(m, null);
    }

    @Transactional(readOnly = true)
    public List<MedicionResponse> misMediciones(Long idCliente) {
        List<Medicion> lista = mediciones.findByIdUsuarioOrderByFechaDesc(idCliente);
        return lista.stream()
                .map(m -> {
                    int i = lista.indexOf(m);
                    Medicion anterior = (i + 1 < lista.size()) ? lista.get(i + 1) : null;
                    return armar(m, anterior);
                })
                .toList();
    }

    @Transactional
    public MedicionResponse subirFotoMedicion(Long idMedicion, MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una foto");
        }
        if (!TIPOS_PERMITIDOS.contains(foto.getContentType())) {
            throw new IllegalArgumentException("La foto debe ser JPG, PNG o WEBP");
        }

        Medicion m = mediciones.findById(idMedicion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medición no encontrada"));

        String extension = switch (foto.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String nombreArchivo = UUID.randomUUID() + extension;

        try {
            Path carpeta = Path.of(uploadsDir, "progreso");
            Files.createDirectories(carpeta);
            Files.copy(foto.getInputStream(), carpeta.resolve(nombreArchivo));
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar la foto", ex);
        }

        m.setFotoUrl("/uploads/progreso/" + nombreArchivo);
        return armar(mediciones.save(m), null);
    }

    private MedicionResponse armar(Medicion m, Medicion anterior) {
        BigDecimal cambio = anterior == null ? null : m.getPeso().subtract(anterior.getPeso());
        return new MedicionResponse(m.getId(), m.getFecha(), m.getPeso(), m.getCintura(), m.getPecho(),
                m.getBrazo(), m.getObservaciones(), m.getFotoUrl(), cambio);
    }
}