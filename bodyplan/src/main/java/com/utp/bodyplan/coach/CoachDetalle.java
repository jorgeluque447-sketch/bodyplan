package com.utp.bodyplan.coach;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "coach_detalle")
@Getter @Setter @NoArgsConstructor
public class CoachDetalle {
    @Id
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sueldo;

    @Column(nullable = false, length = 120)
    private String especialidad;

    @Column(nullable = false, length = 120)
    private String horario;
}