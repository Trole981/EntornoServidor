package com.gonzalo.proyectou4.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor

//Vamos a hacer el modelo para una de las tablas
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    @Column(nullable = false, length = 25, unique = true)
    private String nombreUsuario;

    @Column(nullable = false)
    private String contrasenia; /**La contraseña se cifrará, en esta practica, al no haber login, es un atributo de relleno.
                                    Se puede tratar como cualquier otro atributo de texto plano. */

    @OneToMany(mappedBy = "usuario")
    private Set<Apuesta> apuestas = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "Logros_Usuario",
            joinColumns = @JoinColumn(name = "idUsuario"),
            inverseJoinColumns = @JoinColumn(name = "idLogro")
    )
    private Set<Logro> logros = new HashSet<>();
}
