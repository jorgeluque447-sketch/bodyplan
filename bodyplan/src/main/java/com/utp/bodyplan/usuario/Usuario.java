package com.utp.bodyplan.usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_persona")
    private Persona persona;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_gimnasio")
    private Gimnasio gimnasio;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_perfil")
    private Perfil perfil;

    @Column(nullable = false, length = 254)
    private String correo;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean estado = true;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private java.time.LocalDateTime fechaCreacion;
}