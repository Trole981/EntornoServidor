package com.gonzalo.proyectou4.controlador;

import com.gonzalo.proyectou4.dto.UsuarioFormulario;
import com.gonzalo.proyectou4.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
/*
 * [CHECKLIST DE DEPURACIÓN — Controlador de usuarios]
 * - Probado crear "carlos_m" (ya existente): existePorNombre() devuelve true, rejectValue()
 *   añade el error al campo "nombre" y la vista vuelve con el mensaje
 *   "Este nombre de usuario ya existe." y la tabla recargada, sin llegar a la base de datos.
 * - Alta válida: HTTP 302 (POST/Redirect/GET) y el usuario aparece con 0 apuestas.
 * - El borrado no captura excepciones: el 409 lo resuelve ManejadorGlobalExcepciones.
 */
@Controller
public class UsuarioControlador {
    private final UsuarioServicio usuarioServicio;
     public UsuarioControlador(UsuarioServicio usuarioServicio){
         this.usuarioServicio=usuarioServicio;
     }

    @GetMapping("/usuarios")
    public String listar(Model model){
         model.addAttribute("lista", usuarioServicio.listarConRecuento());
         model.addAttribute("formularioUsuario", new UsuarioFormulario());
         return "usuarios/lista";
    }

    @PostMapping("/usuarios")
    public String crear(@Valid @ModelAttribute("formularioUsuario") UsuarioFormulario usuarioFormulario, BindingResult resultado, Model model){
         if(usuarioFormulario.getNombre()!=null && !usuarioFormulario.getNombre().isBlank()) {
             if (usuarioServicio.existePorNombre(usuarioFormulario.getNombre())) {
                 resultado.rejectValue("nombre", "nombre.duplicado", "Este nombre de usuario ya existe.");
             }
         }
         if(resultado.hasErrors()){
             model.addAttribute("lista", usuarioServicio.listarConRecuento());
             return "usuarios/lista";
         }
         usuarioServicio.crearUsuario(usuarioFormulario);
         return "redirect:/usuarios?creado=true";
    }

    @PostMapping("/usuarios/{id}/eliminar")
    public String eliminar(@PathVariable Long id){
         usuarioServicio.eliminarUsuario(id);
         return "redirect:/usuarios?eliminado=true";
    }
}
