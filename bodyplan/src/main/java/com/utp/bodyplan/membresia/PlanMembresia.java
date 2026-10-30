package com.utp.bodyplan.membresia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "plan_membresia")
@Getter @Setter @NoArgsConstructor
public class PlanMembresia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan")
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "dias_duracion", nullable = false)
    private Integer diasDuracion;

    @Column(name = "descuento_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;

    @Column(length = 150)
    private String beneficio;

    @Column(nullable = false)
    private boolean estado = true;
}