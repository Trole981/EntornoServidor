package com.gonzalo.proyectou4.modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "logro")
@Getter
@Setter
@NoArgsConstructor

//Vamos a hacer el modelo para una de las tablas
public class Logro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLogro;

    @Column(nullable = false, length = 25)
    private String nombreLogro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Dificultad dificultad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLogro tipo;

    @ManyToMany(mappedBy = "logros")
    private Set<Usuario> usuarios = new HashSet<>();
}
