package com.utp.bodyplan.rutina;

import com.utp.bodyplan.ejercicio.Ejercicio;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rutina_ejercicio")
@Getter @Setter @NoArgsConstructor
public class RutinaEjercicio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rutina_ejercicio")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_rutina")
    private Rutina rutina;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_ejercicio")
    private Ejercicio ejercicio;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private Integer series;

    @Column(nullable = false, length = 20)
    private String repeticiones;

    @Column(name = "descanso_segundos", nullable = false)
    private Integer descansoSegundos = 60;
}