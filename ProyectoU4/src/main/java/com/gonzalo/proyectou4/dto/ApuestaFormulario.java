package com.gonzalo.proyectou4.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ApuestaFormulario {

    @NotBlank(message = "Escribe una descripción.")
    @Size(max = 50, message = "La descripción no puede superar los 50 caracteres.")
    private String descripcion;

    @NotNull(message = "Indica la cantidad de la apuesta")
    @DecimalMin(value = "0", message = "La apuesta mínima es de 1 ficha de 10", inclusive = false)
    private BigDecimal cantidad;

    @NotNull(message = "Introduzca la fecha en la que se ha realizado.")
    @PastOrPresent
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Selecciona un usuario.")
    private Long idUsuario;
}
