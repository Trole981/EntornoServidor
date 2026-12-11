package com.gonzalo.proyectou4.config;

import com.gonzalo.proyectou4.modelo.Apuesta;
import com.gonzalo.proyectou4.modelo.Dificultad;
import com.gonzalo.proyectou4.modelo.Logro;
import com.gonzalo.proyectou4.modelo.Resultado;
import com.gonzalo.proyectou4.modelo.TipoLogro;
import com.gonzalo.proyectou4.modelo.Usuario;
import com.gonzalo.proyectou4.repositorio.ApuestaRepositorio;
import com.gonzalo.proyectou4.repositorio.LogroRepositorio;
import com.gonzalo.proyectou4.repositorio.UsuarioRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Precarga inicial de datos semilla (requisito 7, RA6 b).
 *
 * Spring ejecuta run() una sola vez justo después de arrancar la aplicación.
 * Es IDEMPOTENTE: si ya hay usuarios o apuestas en la base de datos no hace nada,
 * así que reiniciar la aplicación nunca duplica registros.
 *
 * Datos pensados para poder probar todos los casos de aceptación:
 * - 22 apuestas: con 8 por página hay 3 páginas para probar la paginación.
 * - Repartidas de forma desigual entre 4 usuarios (8, 6, 5 y 3) para el filtro por usuario.
 * - El usuario "nuevo_usuario" NO tiene apuestas: su borrado debe funcionar (302).
 *   Borrar cualquier otro usuario debe dar la vista 409 (integridad referencial).
 * - Varias apuestas EN_CURSO para probar la acción rápida "resolver".
 * - Descripciones con el juego delante ("Ruleta: ...", "Blackjack: ...") y palabras repetidas
 *   ("rojo", "negro", "pleno", "doblar", "VIP"...) para probar el filtro de texto
 *   (por ejemplo, buscar "ruleta" o "ROJO" sin distinguir mayúsculas).
 * - Todas las cantidades son >= 10 por la regla @DecimalMin("10") del formulario.
 *
 * Se usan directamente los repositorios (y no ApuestaServicio.crearApuesta) porque
 * la precarga necesita fijar resultados distintos de EN_CURSO, cosa que la regla
 * de negocio del servicio no permite al crear.
 *
 * -[CHECKLIST DE DEPURACIÓN — Precarga]
 *  Arranque con BD vacía (tablas borradas): breakpoint en la comprobación del count();
 *  evaluado usuarioRepositorio.count() = 0, F8 entra en la creación de datos.
 *  En consola (show-sql) aparecen los INSERT de logro, usuario, logros_usuario y apuesta,
 *  en ese orden por las claves foráneas.
 *  Comprobado en MariaDB: 6 logros, 5 usuarios, 10 filas en logros_usuario y 22 apuestas.
 *  Reinicio: evaluado usuarioRepositorio.count() = 5, F8 entra en el return;
 *  no aparece ningún INSERT y los recuentos en MariaDB no cambian -> precarga idempotente.
 */
@Component
public class DatosInicialesRunner implements CommandLineRunner {

    private final UsuarioRepositorio usuarioRepositorio;
    private final ApuestaRepositorio apuestaRepositorio;
    private final LogroRepositorio logroRepositorio;

    public DatosInicialesRunner(UsuarioRepositorio usuarioRepositorio,
                                ApuestaRepositorio apuestaRepositorio,
                                LogroRepositorio logroRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.apuestaRepositorio = apuestaRepositorio;
        this.logroRepositorio = logroRepositorio;
    }

    @Override
    public void run(String... args) {
        // Idempotencia: solo se precarga contra una base de datos vacía.
        if (usuarioRepositorio.count() > 0 || apuestaRepositorio.count() > 0) {
            return;
        }

        // 1. Logros (no dependen de nadie: se guardan primero)
        Logro primeraVictoria = crearLogro("Primera victoria", Dificultad.FACIL, TipoLogro.SUERTE);
        Logro rachaDeTres = crearLogro("Racha de tres", Dificultad.MEDIO, TipoLogro.ESTRATEGIA);
        Logro constante = crearLogro("Apostador constante", Dificultad.FACIL, TipoLogro.PERSISTENCIA);
        Logro plenoNumero = crearLogro("Pleno al número", Dificultad.DIFICIL, TipoLogro.ESTRATEGIA);
        Logro veterano = crearLogro("Veterano de mesa", Dificultad.DIFICIL, TipoLogro.PERSISTENCIA);
        Logro blackjackNatural = crearLogro("Blackjack natural", Dificultad.MEDIO, TipoLogro.SUERTE);
        logroRepositorio.saveAll(List.of(primeraVictoria, rachaDeTres, constante,
                plenoNumero, veterano, blackjackNatural));

        // 2. Usuarios. Usuario es el lado PROPIETARIO de la N:M con Logro:
        //    los logros se añaden a usuario.getLogros() ANTES de guardar el usuario,
        //    y así Hibernate rellena la tabla intermedia logros_usuario.
        Usuario carlos = crearUsuario("carlos_m");
        carlos.getLogros().addAll(List.of(primeraVictoria, rachaDeTres, constante, veterano));

        Usuario lucia = crearUsuario("lucia_r");
        lucia.getLogros().addAll(List.of(primeraVictoria, plenoNumero));

        Usuario javi = crearUsuario("javi_gol");
        javi.getLogros().addAll(List.of(primeraVictoria, blackjackNatural, constante));

        Usuario marta = crearUsuario("marta_bet");
        marta.getLogros().add(primeraVictoria);

        // Usuario sin apuestas: es la "categoría vacía" para probar el borrado correcto.
        Usuario nuevo = crearUsuario("nuevo_usuario");

        usuarioRepositorio.saveAll(List.of(carlos, lucia, javi, marta, nuevo));

        // 3. Apuestas (necesitan el usuario ya guardado: la FK es obligatoria)
        apuestaRepositorio.saveAll(List.of(
                // carlos_m: 8 apuestas
                crearApuesta("Ruleta: rojo", "50.00", "2026-09-14", Resultado.GANADA, carlos),
                crearApuesta("Blackjack: mesa VIP, doblar con 11", "120.50", "2026-04-26", Resultado.PERDIDA, carlos),
                crearApuesta("Ruleta: pleno al 17", "30.00", "2026-10-05", Resultado.GANADA, carlos),
                crearApuesta("Blackjack: plantarse con 17", "15.75", "2026-11-02", Resultado.PERDIDA, carlos),
                crearApuesta("Ruleta: docena 1-12", "200.00", "2026-05-30", Resultado.GANADA, carlos),
                crearApuesta("Ruleta: negro", "45.00", "2026-12-06", Resultado.EN_CURSO, carlos),
                crearApuesta("Blackjack: pedir carta con 12", "25.00", "2026-12-07", Resultado.EN_CURSO, carlos),
                crearApuesta("Ruleta: par", "80.00", "2026-06-20", Resultado.PERDIDA, carlos),

                // lucia_r: 6 apuestas
                crearApuesta("Blackjack: blackjack natural", "60.00", "2026-06-07", Resultado.GANADA, lucia),
                crearApuesta("Ruleta: columna 3", "35.50", "2026-07-10", Resultado.PERDIDA, lucia),
                crearApuesta("Blackjack: separar ases", "40.00", "2026-11-15", Resultado.GANADA, lucia),
                crearApuesta("Ruleta: impar", "22.00", "2026-09-06", Resultado.PERDIDA, lucia),
                crearApuesta("Ruleta: pleno al 0", "75.00", "2026-05-24", Resultado.GANADA, lucia),
                crearApuesta("Blackjack: doblar con 10", "18.00", "2026-12-08", Resultado.EN_CURSO, lucia),

                // javi_gol: 5 apuestas
                crearApuesta("Ruleta: rojo", "10.00", "2026-10-19", Resultado.PERDIDA, javi),
                crearApuesta("Blackjack: plantarse con 20", "12.50", "2026-01-15", Resultado.GANADA, javi),
                crearApuesta("Ruleta: semipleno 8-11", "55.00", "2026-01-11", Resultado.PERDIDA, javi),
                crearApuesta("Ruleta: falta 1-18", "20.00", "2026-12-09", Resultado.EN_CURSO, javi),
                crearApuesta("Blackjack: mesa VIP, seguro", "100.00", "2026-07-19", Resultado.GANADA, javi),

                // marta_bet: 3 apuestas
                crearApuesta("Ruleta: pasa 19-36", "14.99", "2026-07-26", Resultado.GANADA, marta),
                crearApuesta("Blackjack: pedir carta con 16", "11.00", "2026-11-23", Resultado.PERDIDA, marta),
                crearApuesta("Ruleta: negro", "65.00", "2026-12-10", Resultado.EN_CURSO, marta)
        ));
    }

    private Logro crearLogro(String nombre, Dificultad dificultad, TipoLogro tipo) {
        Logro logro = new Logro();
        logro.setNombreLogro(nombre);
        logro.setDificultad(dificultad);
        logro.setTipo(tipo);
        return logro;
    }

    private Usuario crearUsuario(String nombre) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombre);
        // Valor de ejemplo, no es una contraseña real (en esta fase no hay login).
        usuario.setContrasenia("cambiar1234");
        return usuario;
    }

    private Apuesta crearApuesta(String descripcion, String cantidad, String fecha,
                                 Resultado resultado, Usuario usuario) {
        Apuesta apuesta = new Apuesta();
        apuesta.setDescripcion(descripcion);
        // BigDecimal a partir de String para que el importe sea exacto (sin errores de double).
        apuesta.setCantidad(new BigDecimal(cantidad));
        apuesta.setFecha(LocalDate.parse(fecha));
        apuesta.setResultado(resultado);
        apuesta.setUsuario(usuario);
        return apuesta;
    }
}