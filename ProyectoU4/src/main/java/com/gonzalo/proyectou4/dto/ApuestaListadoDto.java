package com.gonzalo.proyectou4.dto;

import com.gonzalo.proyectou4.modelo.Resultado;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ApuestaListadoDto(
    Long id,
    String descripcion,
    BigDecimal cantidad,
    Resultado resultado,
    LocalDate fecha,
    Long idUsuario,
    String nombreUsuario
) {}
