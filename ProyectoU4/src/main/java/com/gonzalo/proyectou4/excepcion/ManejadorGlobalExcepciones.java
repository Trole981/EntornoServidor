package com.gonzalo.proyectou4.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Manejo centralizado de excepciones (@ControllerAdvice): se aplica a todos los
 * controladores, así ninguno necesita try/catch y los errores se muestran siempre
 * con una vista propia y el código HTTP correcto (nunca la Whitelabel Error Page).
 *
 * [CHECKLIST DE DEPURACIÓN — Manejo global de errores]
 * - Probado GET /apuestas/9999/editar: RecursoNoEncontradoException -> vista error/404
 *   con HTTP 404 (comprobado en Network).
 * - Probado borrado de un usuario con apuestas asociadas: el flush() del servicio lanza
 *   DataIntegrityViolationException por la clave foránea apuesta.id_usuario
 *   -> vista error/409 con HTTP 409.
 * - Probado borrado de un usuario sin apuestas: se elimina correctamente y redirige
 *   con HTTP 302.
 * - Probado resolver dos veces la misma apuesta: IllegalStateException -> vista error/409
 *   con HTTP 409.
 */

@ControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ModelAndView manejarNoEncontrado(RecursoNoEncontradoException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("mensaje", ex.getMessage());
        return mav;
    }

    /**
     * Captura violaciones de integridad referencial o unicidad lanzadas por la base de datos
     * (traducidas por Spring desde SQLException a DataIntegrityViolationException).
     *
     * Caso didáctico principal: intentar eliminar un Usuario que todavía tiene apuestas
     * apuntandoles.
     * Se responde con HTTP 409 (Conflict) y una explicación clara para la persona usuaria.
     */

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView manejarIntegridadReferencial(DataIntegrityViolationException ex) {
        ModelAndView mav = new ModelAndView("error/409");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("mensaje",
                "No se puede completar la operación porque existen registros relacionados "
                        + "en la base de datos o el valor ya está registrado.");
        mav.addObject("detalleTecnico", ex.getMostSpecificCause().getMessage());
        return mav;
    }

    /**es un 409 porque la petición es válida, pero entra en conflicto con el estado actual de la apuesta.*/
    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView manejarCampoInvalido(IllegalStateException ex){
        ModelAndView mav = new ModelAndView("error/409");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("mensaje",
                ex.getMessage());
        return mav;
    }
}
