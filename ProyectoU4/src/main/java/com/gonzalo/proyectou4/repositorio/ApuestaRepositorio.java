package com.gonzalo.proyectou4.repositorio;

import com.gonzalo.proyectou4.dto.ApuestaListadoDto;
import com.gonzalo.proyectou4.modelo.Apuesta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/*
 * [CHECKLIST DE DEPURACIÓN — Repositorio y acceso a datos]
 * - Pila observada: Spring Data JPA (genera la implementación de esta interfaz)
 *   -> Hibernate ORM (traduce la JPQL a SQL) -> driver JDBC de MariaDB.
 * - Consola SQL (show-sql) al abrir /apuestas: 1 SELECT de apuesta con JOIN a usuario
 *   proyectado a ApuestaListadoDto + 1 SELECT COUNT para la paginación
 *   (+1 SELECT de usuarios para el <select> del filtro, que viene de otro servicio).
 *   No aparece ninguna consulta extra por fila: sin problema N+1, compatible con
 *   open-in-view=false porque la vista recibe datos simples y no entidades LAZY.
 * - El ORDER BY y el LIMIT no están en la JPQL: los añade Spring a partir del Pageable.
 * - Filtros comprobados: "ruleta" -> 13 apuestas / 2 páginas; "RULETA" -> mismo resultado
 *   (LOWER en ambos lados); usuario carlos_m -> 8; "ruleta" + carlos_m -> 5.
 *   La página 2 de "ruleta" conserva el filtro en la URL y muestra 5 de 13.
 * - Observado: cuando la primera página devuelve menos filas que el tamaño de página
 *   (p. ej. 5 < 8), Spring Data NO lanza el COUNT porque ya conoce el total.
 * - Los valores de los filtros viajan como parámetros (?) del PreparedStatement:
 *   no hay riesgo de inyección SQL.
 */
public interface ApuestaRepositorio extends JpaRepository<Apuesta, Long> {

    /**Al usar JpaRepository, esto hace que heredemos las funciones de findall y save*/

    @Query(
            value = """
                SELECT new com.gonzalo.proyectou4.dto.ApuestaListadoDto(
                a.idApuesta,
                a.descripcion,
                a.cantidad,
                a.resultado,
                a.fecha,
                u.idUsuario,
                u.nombreUsuario
            )
            FROM Apuesta a
            Join a.usuario u
            WHERE (:texto IS NULL OR LOWER(a.descripcion) LIKE LOWER(CONCAT('%', :texto, '%')))
                            AND (:idUsuario IS NULL OR u.idUsuario = :idUsuario)
            """,
            countQuery = """
               SELECT COUNT(a)
               FROM Apuesta a
                   WHERE (:texto IS NULL OR LOWER(a.descripcion) LIKE LOWER(CONCAT('%', :texto, '%')))
                            AND (:idUsuario IS NULL OR a.usuario.idUsuario = :idUsuario)
            """)
    Page<ApuestaListadoDto> buscarConFiltros(
            @Param("texto") String texto,
            @Param("idUsuario") Long idUsuario,
            Pageable pageable);
}
