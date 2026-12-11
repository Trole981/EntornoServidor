package com.gonzalo.proyectou4.servicio;

import com.gonzalo.proyectou4.dto.UsuarioFormulario;
import com.gonzalo.proyectou4.dto.UsuarioListadoDto;
import com.gonzalo.proyectou4.excepcion.RecursoNoEncontradoException;
import com.gonzalo.proyectou4.modelo.Usuario;
import com.gonzalo.proyectou4.repositorio.ApuestaRepositorio;
import com.gonzalo.proyectou4.repositorio.LogroRepositorio;
import com.gonzalo.proyectou4.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;


    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio){
        this.usuarioRepositorio=usuarioRepositorio;

    }

    public List<Usuario> listarParaSelector(){
        return usuarioRepositorio.findAllByOrderByNombreUsuarioAsc();
    }

    public List<UsuarioListadoDto> listarConRecuento(){
        return usuarioRepositorio.listarConRecuentoApuestas();
    }

    public boolean existePorNombre(String nombre){
        return usuarioRepositorio.existsByNombreUsuarioIgnoreCase(nombre);
    }

   @Transactional
    public void crearUsuario(UsuarioFormulario formulario){
        Usuario usuario=new Usuario();
        usuario.setNombreUsuario(formulario.getNombre());
        usuario.setContrasenia(formulario.getContrasenia());
        usuarioRepositorio.save(usuario);
   }
    /**
     * flush() envía el DELETE en este momento, en vez de al cerrar la transacción: si el usuario
     * tiene apuestas, la clave foránea apuesta.id_usuario lo impide y la
     * DataIntegrityViolationException salta aquí mismo. No se captura: la convierte en 409
     * ManejadorGlobalExcepciones.
     */
   @Transactional
    public void eliminarUsuario(Long id){
        Usuario usuario=buscarUsuarioPorId(id);
        usuarioRepositorio.delete(usuario);
        usuarioRepositorio.flush();
    }

    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún usuario con id " + id));
    }
}
