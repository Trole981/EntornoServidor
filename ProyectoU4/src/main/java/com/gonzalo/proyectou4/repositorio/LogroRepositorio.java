package com.gonzalo.proyectou4.repositorio;

import com.gonzalo.proyectou4.modelo.Logro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface LogroRepositorio extends JpaRepository<Logro, Long>{

    /**Al usar JpaRepository, esto hace que heredemos las funciones de findall y save.  */

    List<Logro> findAllByOrderByNombreLogroAsc();
}
