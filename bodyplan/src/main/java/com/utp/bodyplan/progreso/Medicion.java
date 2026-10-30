package com.utp.bodyplan.progreso;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "medicion")
@Getter @Setter @NoArgsConstructor
public class Medicion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medicion")
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "id_registrado_por", nullable = false)
    private Long idRegistradoPor;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal peso;

    @Column(precision = 5, scale = 2)
    private BigDecimal cintura;

    @Column(precision = 5, scale = 2)
    private BigDecimal pecho;

    @Column(precision = 5, scale = 2)
    private BigDecimal brazo;

    @Column(length = 255)
    private String observaciones;

    @Column(name = "foto_url")
    private String fotoUrl;
}