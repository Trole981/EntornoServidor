package com.gonzalo.proyectou4.excepcion;
/** Esta clase se lanza cuando se busca por id una apuesta o un usuario que no existe*/
public class RecursoNoEncontradoException extends RuntimeException{
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
