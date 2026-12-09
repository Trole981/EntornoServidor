package com.gonzalo.proyectou4.repositorio;

import com.gonzalo.proyectou4.modelos.Apuesta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApuestaRepositorio extends JpaRepository<Apuesta, Long> {

    /**Al usar JpaRepository, esto hace que heredemos las funciones de findall y save.
     Asi que no hace falta ningun metodo de momento.*/
}
