package com.utp.bodyplan.calificacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "calificacion_coach")
@Getter @Setter @NoArgsConstructor
public class CalificacionCoach {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_calificacion")
    private Long id;

    @Column(name = "id_cliente", nullable = false)
    private Long idCliente;

    @Column(name = "id_coach", nullable = false)
    private Long idCoach;

    @Column(nullable = false)
    private Integer puntaje;

    @Column(length = 255)
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
}