package com.gonzalo.proyectou4.controlador;

import com.gonzalo.proyectou4.dto.ApuestaFormulario;
import com.gonzalo.proyectou4.modelo.Resultado;
import com.gonzalo.proyectou4.servicio.ApuestaServicio;
import com.gonzalo.proyectou4.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
/*
 * [CHECKLIST DE DEPURACIÓN — Controlador]
 * - Breakpoint en crear(): enviado el formulario con la jugada vacía, BindingResult.hasErrors()
 *   es true; no se llama al servicio y vuelve al formulario con el mensaje de error,
 *   los datos introducidos y el <select> de usuarios recargado.
 * - Network: el alta válida responde 302 (POST/Redirect/GET) y redirige al listado.
 * - Probado GET /apuestas/9999/editar: el servicio lanza RecursoNoEncontradoException
 *   y @ControllerAdvice devuelve la vista error/404 con HTTP 404.
 * - Patrón aplicado: separación MVC (el controlador solo llama a servicios, nunca a
 *   repositorios) + DTO de entrada (ApuestaFormulario) para el binding del formulario.
 */
@Controller
public class ApuestaControlador {

    private final ApuestaServicio apuestaServicio;
    private final UsuarioServicio usuarioServicio;

    public ApuestaControlador(ApuestaServicio apuestaServicio, UsuarioServicio usuarioServicio) {
        this.apuestaServicio=apuestaServicio;
        this.usuarioServicio=usuarioServicio;
    }

    @GetMapping("/")
    public String redireccionar(){
        return "redirect:/apuestas";
    }

    @GetMapping("/apuestas")
    public String listar(@RequestParam(required = false, name = "texto") String texto,
                         @RequestParam(required = false, name = "idUsuario") Long idUsuario,
                         @PageableDefault(size = 8, sort = "descripcion", direction = Sort.Direction.ASC) Pageable pageable,
                         Model model){
        model.addAttribute("pagina", apuestaServicio.buscarPaginado(texto, idUsuario, pageable));
        model.addAttribute("texto", texto);
        model.addAttribute("idUsuario", idUsuario);
        cargarUsuarios(model);
        return "apuestas/lista";
    }

    @GetMapping("/apuestas/nueva")
    public String mostrarFormularioNuevo(Model model){
        model.addAttribute("formulario", new ApuestaFormulario());
        cargarUsuarios(model);
        return "apuestas/formulario";
    }

    /**
     * [CHECKLIST DE DEPURACIÓN — se rellena cuando lo hayas probado]
     */
    @PostMapping("/apuestas")
    public String crear(
             @Valid @ModelAttribute("formulario") ApuestaFormulario formulario,
             BindingResult resultado,
             Model model) {
        if (resultado.hasErrors()) {
            cargarUsuarios(model);             // recarga obligatoria del <select>
            return "apuestas/formulario";       // sin redirect: conserva datos y errores
        }

        apuestaServicio.crearApuesta(formulario);
        return "redirect:/apuestas?creado=true"; // POST/Redirect/GET
    }

    @GetMapping("/apuestas/{id}/editar")
    public String mostrarFormularioEditar(
        @PathVariable Long id,
        Model model){
        model.addAttribute("formulario",apuestaServicio.obtenerParaEditar(id));
        model.addAttribute("apuestaId", id);
        cargarUsuarios(model);
        return "apuestas/formulario";
    }

    @PostMapping("/apuestas/{id}/editar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("formulario") ApuestaFormulario formulario,
            BindingResult resultado,
            Model model){
        if (resultado.hasErrors()) {
            model.addAttribute("apuestaId", id);   // también aquí, o el formulario perdería su URL
            cargarUsuarios(model);
            return "apuestas/formulario";
        }
        apuestaServicio.actualizarApuesta(id, formulario);
        return "redirect:/apuestas?actualizado=true";
    }

    @PostMapping("/apuestas/{id}/resolver")
    public String resolver(@PathVariable Long id,
                            @RequestParam("resultado") Resultado resultado) {
        apuestaServicio.resolverApuesta(id,resultado);
        return "redirect:/apuestas?resultadoCambiado=true";
    }

    @PostMapping("/apuestas/{id}/eliminar")
    public String eliminar(@PathVariable Long id){
        apuestaServicio.eliminarApuesta(id);
        return "redirect:/apuestas?eliminado=true";
    }

    private void cargarUsuarios(Model model){
        model.addAttribute("usuarios", usuarioServicio.listarParaSelector());
    }
}
