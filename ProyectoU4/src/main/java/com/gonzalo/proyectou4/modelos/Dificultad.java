package com.gonzalo.proyectou4.modelos;

public enum Dificultad {
    DIFICIL("Dificil"),
    MEDIO("Medio"),
    FACIL("Facil");

    private final String nivel;

    Dificultad(String nivel) {
        this.nivel = nivel;
    }

    /**
     * Nombre legible para mostrar en desplegables y tablas HTML sin exponer constantes en mayúsculas.
     */
    public String getDificultad() {
        return nivel;
    }
}
