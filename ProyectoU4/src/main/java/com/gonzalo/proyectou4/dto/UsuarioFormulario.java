package com.gonzalo.proyectou4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para los formularios de alta y edición de animales.
 *
 * Separar el formulario de la entidad JPA evita que un cliente malintencionado
 * inyecte campos internos (como el id o relaciones completas) mediante el binding HTTP.
 */
@Getter
@Setter
@NoArgsConstructor
public class UsuarioFormulario {

    @NotBlank(message = "Escribe el nombre del usuario.")
    @Size(max = 30, message = "El nombre no puede superar los 30 caracteres.")
    private String nombre;

    @NotBlank(message = "Escribe la contraseña.")
    @Size(min = 8, message = "Debe tener como mínimo 8 caracteres.")
    private String contrasenia;
}