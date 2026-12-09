package com.gonzalo.proyectou4.modelos;

public enum TipoLogro {
    PERSISTENCIA("Persistencia"),
    ESTRATEGIA("Estrategia"),
    SUERTE("Suerte");

    private final String tipo;

    TipoLogro(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Nombre legible para mostrar en desplegables y tablas HTML sin exponer constantes en mayúsculas.
     */
    public String getTipo() {
        return tipo;
    }
}
