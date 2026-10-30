package com.utp.bodyplan.rutina;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rutina")
@Getter @Setter @NoArgsConstructor
public class Rutina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rutina")
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "id_coach", nullable = false)
    private Long idCoach;

    @Column(nullable = false)
    private boolean estado = true;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private java.time.LocalDateTime fechaCreacion;
}