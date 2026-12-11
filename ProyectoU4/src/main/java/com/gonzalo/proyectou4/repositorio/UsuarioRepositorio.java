package com.gonzalo.proyectou4.repositorio;

import com.gonzalo.proyectou4.dto.UsuarioListadoDto;
import com.gonzalo.proyectou4.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface UsuarioRepositorio extends JpaRepository<Usuario, Long>{

    /**Al usar JpaRepository, esto hace que heredemos las funciones de findall y save.*/

    @Query("""
    SELECT new com.gonzalo.proyectou4.dto.UsuarioListadoDto(
        u.idUsuario,
        u.nombreUsuario,
        COUNT(a)
    )
    FROM Usuario u
    LEFT JOIN u.apuestas a
    GROUP BY u.idUsuario, u.nombreUsuario
    ORDER BY u.nombreUsuario ASC
    """)
    List<UsuarioListadoDto> listarConRecuentoApuestas();

    List<Usuario> findAllByOrderByNombreUsuarioAsc();
    boolean existsByNombreUsuarioIgnoreCase(String nombre);
}
