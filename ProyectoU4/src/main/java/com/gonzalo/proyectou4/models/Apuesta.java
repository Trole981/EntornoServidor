package com.gonzalo.proyectou4.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "apuesta")
@Getter
@Setter
@NoArgsConstructor

//Vamos a hacer el modelo para una de las tablas
public class Apuesta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idApuesta;

    @Column(nullable = false)
    private Long Cantidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Resultado Resultado;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", nullable = false)
    private Usuario usuario;
}

