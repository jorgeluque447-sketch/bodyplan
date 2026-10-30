package com.utp.bodyplan.ejercicio;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ejercicio")
@Getter @Setter @NoArgsConstructor
public class Ejercicio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ejercicio")
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "grupo_muscular", nullable = false, length = 40)
    private String grupoMuscular;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Column(name = "como_hacerlo", nullable = false, length = 500)
    private String comoHacerlo;

    @Column(name = "foto_url")
    private String fotoUrl;

    @Column(nullable = false)
    private boolean estado = true;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private java.time.LocalDateTime fechaCreacion;
}