package com.utp.bodyplan.cliente;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cliente_detalle")
@Getter @Setter @NoArgsConstructor
public class ClienteDetalle {
    @Id
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(length = 60)
    private String objetivo;

    @Column(name = "id_coach")
    private Long idCoach;

    @Column(name = "horario_texto", length = 500)
    private String horarioTexto;

    @Column(name = "nutricion_texto", length = 500)
    private String nutricionTexto;

    @Column(name = "meta_peso_kg", precision = 5, scale = 2)
    private java.math.BigDecimal metaPesoKg;

    @Column(name = "meta_cintura_cm", precision = 5, scale = 2)
    private java.math.BigDecimal metaCinturaCm;
}