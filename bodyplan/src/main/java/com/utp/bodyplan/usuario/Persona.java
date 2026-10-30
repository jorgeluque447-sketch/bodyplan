package com.utp.bodyplan.usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "persona")
@Getter @Setter @NoArgsConstructor
public class Persona {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "ape_paterno", nullable = false, length = 100)
    private String apePaterno;

    @Column(name = "ape_materno", nullable = false, length = 100)
    private String apeMaterno;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 8)
    private String dni;

    @Column(length = 15)
    private String telefono;
}