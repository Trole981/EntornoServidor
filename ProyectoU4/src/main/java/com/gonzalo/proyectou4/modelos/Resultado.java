package com.gonzalo.proyectou4.modelos;

public enum Resultado {
    GANADA("Ganada"),
    PERDIDA("Perdida"),
    EN_CURSO("En_Curso");

    private final String resultado;

    Resultado(String resultado) {
        this.resultado = resultado;
    }

    /**
     * Nombre legible para mostrar en desplegables y tablas HTML sin exponer constantes en mayúsculas.
     */
    public String getResultado() {
        return resultado;
    }
}
