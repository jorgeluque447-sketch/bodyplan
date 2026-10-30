package com.utp.bodyplan.progreso;

import com.utp.bodyplan.rutina.Rutina;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "sesion_entrenamiento")
@Getter @Setter @NoArgsConstructor
public class SesionEntrenamiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sesion")
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_rutina")
    private Rutina rutina;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private boolean completada = true;
}