package com.gonzalo.proyectou4.servicio;

import com.gonzalo.proyectou4.dto.ApuestaFormulario;
import com.gonzalo.proyectou4.dto.ApuestaListadoDto;
import com.gonzalo.proyectou4.excepcion.RecursoNoEncontradoException;
import com.gonzalo.proyectou4.modelo.Apuesta;
import com.gonzalo.proyectou4.modelo.Resultado;
import com.gonzalo.proyectou4.modelo.Usuario;
import com.gonzalo.proyectou4.repositorio.ApuestaRepositorio;
import com.gonzalo.proyectou4.repositorio.UsuarioRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de apuestas: concentra la lógica de negocio y las transacciones.
 * El controlador nunca accede a los repositorios; solo llama a estos métodos.
 *
 * @Transactional(readOnly = true) a nivel de clase: todos los métodos son de solo lectura
 * salvo los que escriben (crear, actualizar, resolver, eliminar), que llevan su propio
 * @Transactional para abrir una transacción de escritura.
 *
 * Patrones aplicados: Capa de Servicio + inyección por constructor + SRP.
 * Ejemplos de reglas de negocio que viven aquí y no en el controlador:
 * toda apuesta nueva empieza EN_CURSO, y solo se puede resolver una apuesta EN_CURSO.
 *
 * [CHECKLIST DE DEPURACIÓN — Servicio]
 * - Dirty checking en resolverApuesta(), apuesta id 6 ("Ruleta: negro", EN_CURSO -> GANADA):
 *   el findById solo lanza un SELECT sobre apuesta. Tras F8 sobre setResultado() no aparece
 *   ningún UPDATE; tras F9, al cerrarse la transacción, Hibernate ejecuta
 *   "update apuesta set ... where id_apuesta=?" sin haber llamado a save().
 *   Comprobado en MariaDB: resultado = GANADA. Después se ve el redirect al listado (PRG).
 * - Regla de negocio en resolverApuesta(): misma apuesta abierta en dos pestañas; se resuelve
 *   como PERDIDA en la primera. En la segunda, al pulsar "Ganada", evaluado
 *   apuesta.getResultado() = PERDIDA y entra en el throw de IllegalStateException.
 *   Network: POST /apuestas/{6}/resolver -> HTTP 409 con la vista error/409.
 * - Carga LAZY en obtenerParaEditar(): el findById lanza "select ... from apuesta
 *   where id_apuesta=?" sin JOIN; de la relación solo lee la FK id_usuario. En el
 *   depurador, apuesta.usuario es un proxy de Hibernate con todos sus campos a null.
 *   Tras F8 sobre apuesta.getUsuario().getIdUsuario() aparece el SELECT de usuario:
 *   el proxy se inicializa dentro de la transacción del servicio, sin
 *   LazyInitializationException (con open-in-view=false no podría hacerse en la vista).
 *   El formulario de edición se abre con el usuario correcto seleccionado.
 */
@Service
@Transactional(readOnly = true)
public class ApuestaServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final ApuestaRepositorio apuestaRepositorio;

    public ApuestaServicio(ApuestaRepositorio apuestaRepositorio, UsuarioRepositorio usuarioRepositorio){
        this.usuarioRepositorio=usuarioRepositorio;
        this.apuestaRepositorio=apuestaRepositorio;
    }

    public Page<ApuestaListadoDto> buscarPaginado(String texto, Long idUsuario, Pageable pageable){
        if(texto==null || texto.isBlank()){
           texto=null;
        }
        else{
            texto=texto.trim();
        }
        return this.apuestaRepositorio.buscarConFiltros(texto, idUsuario, pageable);
    }

    public ApuestaFormulario obtenerParaEditar(Long id){
        Apuesta apuesta= buscarApuestaPorId(id);

        ApuestaFormulario formulario = new ApuestaFormulario();
        formulario.setDescripcion(apuesta.getDescripcion());
        formulario.setCantidad(apuesta.getCantidad());
        formulario.setFecha(apuesta.getFecha());
        formulario.setIdUsuario(apuesta.getUsuario().getIdUsuario());
        return formulario;
    }


    @Transactional
    public void crearApuesta(ApuestaFormulario formulario){
        Usuario usuario= buscarUsuarioPorId(formulario.getIdUsuario());

        Apuesta apuesta= new Apuesta();
        apuesta.setCantidad(formulario.getCantidad());
        apuesta.setDescripcion(formulario.getDescripcion());
        apuesta.setFecha(formulario.getFecha());
        apuesta.setResultado(Resultado.EN_CURSO); /**Toda apuesta nueva empieza en curso"*/
        apuesta.setUsuario(usuario);

        apuestaRepositorio.save(apuesta);
    }


    /**Para actualizar una apuesta, no hace falta "save" la apuesta se gestiona directamente en el hibernate por el dirty checking*/
    @Transactional
    public void actualizarApuesta(Long id, ApuestaFormulario formulario){
        Apuesta apuesta=buscarApuestaPorId(id);
        Usuario usuario=buscarUsuarioPorId(formulario.getIdUsuario());
        apuesta.setDescripcion(formulario.getDescripcion());
        apuesta.setCantidad(formulario.getCantidad());
        apuesta.setFecha(formulario.getFecha());
        apuesta.setUsuario(usuario);
    }

    /**Transición de estado de negocio: solo se puede resolver una apuesta EN_CURSO, y solo a GANADA o PERDIDA. Sin save(): el UPDATE lo hace el dirty checking al cerrar la transacción."*/
    @Transactional
    public void resolverApuesta(Long id, Resultado nuevoResultado){
        Apuesta apuesta=buscarApuestaPorId(id);
        if(apuesta.getResultado()!=Resultado.EN_CURSO){
            throw new IllegalStateException("La apuesta ya está resuelta");
        }
        if(nuevoResultado!=Resultado.GANADA && nuevoResultado!=Resultado.PERDIDA){
            throw new IllegalStateException("El resultado debe de ser GANADA o PERDIDA");
        }
        apuesta.setResultado(nuevoResultado);
    }

    @Transactional
    public void eliminarApuesta(Long id){
        Apuesta apuesta=buscarApuestaPorId(id);
        apuestaRepositorio.delete(apuesta);
    }

    private Apuesta buscarApuestaPorId(Long id) {
        return apuestaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ninguna apuesta con id " + id));
    }

    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún usuario con id " + id));
    }
}
