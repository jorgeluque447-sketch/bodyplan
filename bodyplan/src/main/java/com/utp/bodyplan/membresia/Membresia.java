package com.utp.bodyplan.membresia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "membresia")
@Getter @Setter @NoArgsConstructor
public class Membresia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_membresia")
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_plan")
    private PlanMembresia plan;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "precio_pagado", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPagado;

    @Column(name = "medio_pago", nullable = false, length = 20)
    private String medioPago = "EFECTIVO";

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private java.time.LocalDateTime fechaRegistro;
}