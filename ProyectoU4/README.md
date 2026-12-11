# Casino Gonzalo — Proyecto integrador de persistencia (Fase 2)

Aplicación web Spring Boot para gestionar las **apuestas de un casino de ruleta y blackjack**. Cada usuario puede tener muchas apuestas y conseguir logros. Las apuestas se listan con filtros y paginación, se crean, se editan, se resuelven (ganada o perdida) y se borran. Los datos se guardan en **MariaDB** mediante JPA/Hibernate.

No incluye login, sesiones ni Spring Security: corresponden a la fase `03-login-y-sesiones`.

---

## 1. Dominio: entidades y relaciones

| Entidad | Atributos principales | Papel |
|---|---|---|
| `Usuario` | `idUsuario`, `nombreUsuario` (único, máx. 25), `contrasenia` | Entidad **padre** |
| `Apuesta` | `idApuesta`, `descripcion` (máx. 50), `cantidad` (`BigDecimal`), `fecha` (`LocalDate`), `resultado` | Entidad **principal** |
| `Logro` | `idLogro`, `nombreLogro`, `dificultad`, `tipo` | Catálogo de logros |

| Relación | Tipo | Mapeo JPA |
|---|---|---|
| `Usuario` → `Apuesta` | **1:N / N:1** | `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name = "idUsuario")` en `Apuesta` (propietaria); `@OneToMany(mappedBy = "usuario")` en `Usuario`. **Sin `CascadeType.REMOVE`**: la base de datos impide borrar un usuario con apuestas. |
| `Usuario` ↔ `Logro` | **N:M** | `@ManyToMany` + `@JoinTable(name = "Logros_Usuario")` en `Usuario` (propietaria); `@ManyToMany(mappedBy = "logros")` en `Logro`. |

```
Usuario 1 ───── N Apuesta
   N
   │
   M
 Logro          (tabla intermedia: logros_usuario)
```

**Enums** (todos con `@Enumerated(EnumType.STRING)`):

- `Resultado` — estado de la apuesta: `EN_CURSO`, `GANADA`, `PERDIDA`.
- `Dificultad` — `FACIL`, `MEDIO`, `DIFICIL`.
- `TipoLogro` — `PERSISTENCIA`, `ESTRATEGIA`, `SUERTE`.

**Reglas de negocio** (en la capa `@Service`):

- Toda apuesta nueva empieza en `EN_CURSO`.
- Solo se puede resolver una apuesta `EN_CURSO`, y solo a `GANADA` o `PERDIDA`.
- No se puede repetir un nombre de usuario.
- No se puede borrar un usuario que tiene apuestas (HTTP 409).

---

## 2. Base de datos y configuración

### 2.1. Crear la base de datos vacía

Script en `bd/crear_bd.sql`. Ejecutarlo como administrador de MariaDB (`mariadb -u root -p`):

```sql
CREATE DATABASE IF NOT EXISTS u4miniproyecto
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'Proyecto4'@'localhost' IDENTIFIED BY 'cambia_esta_clave';

GRANT ALL PRIVILEGES ON u4miniproyecto.* TO 'Proyecto4'@'localhost';
```

Las tablas **no se crean a mano**: Hibernate las genera al arrancar (`ddl-auto=update`) y el `CommandLineRunner` carga los datos iniciales.

### 2.2. Variables de entorno

La contraseña nunca está en el código ni en Git. `application.properties` lee estas variables, con valores por defecto para desarrollo local:

| Variable | Valor por defecto | ¿Obligatoria? |
|---|---|---|
| `DB_URL` | `jdbc:mariadb://localhost:3306/u4miniproyecto` | No |
| `DB_USERNAME` | `Proyecto4` | No |
| `DB_PASSWORD` | *(vacío)* | **Sí** |

**En IntelliJ:** *Run → Edit Configurations → ProyectoU4Application → Modify options → Environment variables* y añadir `DB_PASSWORD=tu_contraseña`. No marcar *Store as project file*.

**En PowerShell:**

```powershell
$env:DB_PASSWORD = "tu_contraseña"
.\mvnw.cmd spring-boot:run
```

### 2.3. Propiedades principales

| Propiedad | Valor | Motivo |
|---|---|---|
| `spring.jpa.hibernate.ddl-auto` | `update` | Crea las tablas que faltan sin borrar datos entre reinicios |
| `spring.jpa.open-in-view` | `false` | La sesión de Hibernate se cierra al terminar el `@Service`; obliga a resolver en el servicio todo lo que necesita la vista |
| `spring.jpa.show-sql` / `format_sql` | `true` | Muestra en consola el SQL que genera Hibernate |

### 2.4. Arrancar

Con MariaDB en marcha y `DB_PASSWORD` definida, ejecutar `ProyectoU4Application` y abrir <http://localhost:8080>.

Requisitos: **Java 21**, **Spring Boot 4.x**, **MariaDB**.

### 2.5. Datos iniciales

`config/DatosInicialesRunner` (un `CommandLineRunner`) carga automáticamente, solo si la base de datos está vacía (`count() == 0`):

- **6 logros**.
- **5 usuarios**, con logros asignados. `nuevo_usuario` **no tiene apuestas**, para probar el borrado correcto.
- **22 apuestas** de ruleta y blackjack, repartidas entre 4 usuarios (8, 6, 5 y 3), con 6 apuestas `EN_CURSO` para probar la acción de resolver.

---

## 3. Rutas y arquitectura

### 3.1. Rutas

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/` | Redirige a `/apuestas` |
| GET | `/apuestas` | Listado paginado y ordenable. Filtros opcionales: `texto` (jugada, sin distinguir mayúsculas) e `idUsuario`. Parámetros de paginación: `page`, `size`, `sort` |
| GET | `/apuestas/nueva` | Formulario de alta |
| POST | `/apuestas` | Crea la apuesta (validación + POST/Redirect/GET) |
| GET | `/apuestas/{id}/editar` | Formulario de edición (404 si no existe) |
| POST | `/apuestas/{id}/editar` | Guarda los cambios |
| POST | `/apuestas/{id}/resolver` | **Acción rápida de cambio de estado**: marca la apuesta como `GANADA` o `PERDIDA` |
| POST | `/apuestas/{id}/eliminar` | Borra la apuesta |
| GET | `/usuarios` | Listado de usuarios con su número de apuestas + formulario de alta |
| POST | `/usuarios` | Crea un usuario (comprueba que el nombre no exista) |
| POST | `/usuarios/{id}/eliminar` | Borra el usuario (409 si tiene apuestas) |

Todas las acciones que modifican datos usan `POST`; ningún borrado se hace con un enlace `GET`.

### 3.2. Capas

| Paquete | Responsabilidad |
|---|---|
| `modelo` | Entidades JPA (`Usuario`, `Apuesta`, `Logro`) y enums. `@Getter`, `@Setter`, `@NoArgsConstructor` (nunca `@Data`). |
| `dto` | DTOs de entrada (`ApuestaFormulario`, `UsuarioFormulario`, con Jakarta Validation) y de salida (`ApuestaListadoDto`, `UsuarioListadoDto`, como `record`). La vista nunca recibe una entidad con relaciones LAZY sin cargar. |
| `repositorio` | Interfaces Spring Data JPA. |
| `servicio` | Lógica de negocio y transacciones (`@Transactional`). Único punto que accede a los repositorios. |
| `controlador` | Recibe las peticiones, valida los DTOs (`@Valid` + `BindingResult`) y prepara el `Model`. No accede a repositorios ni contiene reglas de negocio. |
| `excepcion` | `RecursoNoEncontradoException` y `ManejadorGlobalExcepciones` (`@ControllerAdvice`): 404 y 409 con vistas propias. |
| `config` | `DatosInicialesRunner`: precarga idempotente. |

Vistas en `templates/`: fragmento común `fragments/layout.html` (cabecera, navegación y pie), `apuestas/`, `usuarios/` y `error/` (404 y 409). Estilos propios en `static/css/casino.css`, adaptados a móvil.

### 3.3. Tecnologías de acceso a datos

```
Spring Data JPA  ->  Hibernate ORM  ->  JDBC (driver MariaDB)  ->  MariaDB
```

- **Spring Data JPA** genera la implementación de los repositorios a partir de las interfaces.
- **Hibernate** traduce JPQL a SQL, gestiona las entidades (dirty checking) y la carga LAZY.
- **JDBC** envía el SQL con parámetros (`PreparedStatement`), lo que evita la inyección SQL.

Estrategias de consulta utilizadas:

| Estrategia | Dónde | Para qué |
|---|---|---|
| *Derived Query* | `findAllByOrderByNombreUsuarioAsc`, `existsByNombreUsuarioIgnoreCase`, `findAllByOrderByNombreLogroAsc` | Opciones del `<select>` y comprobación de duplicados |
| `@Query` JPQL + proyección DTO + `countQuery` | `ApuestaRepositorio.buscarConFiltros` | Listado filtrado y paginado en **una sola consulta con JOIN** (sin N+1) |
| `@Query` JPQL con `LEFT JOIN` + `COUNT` + `GROUP BY` | `UsuarioRepositorio.listarConRecuentoApuestas` | Número de apuestas de cada usuario, incluidos los que tienen 0 |

---

## 4. Casos comprobados

Verificados con el depurador de IntelliJ, la consola SQL (`show-sql`) y la pestaña Network del navegador. El detalle de cada prueba está en los comentarios `[CHECKLIST DE DEPURACIÓN]` de `DatosInicialesRunner`, `ApuestaRepositorio`, `ApuestaServicio`, `ApuestaControlador`, `UsuarioControlador` y `ManejadorGlobalExcepciones`.

| Prueba | Resultado observado | Estado |
|---|---|---|
| Arrancar contra BD vacía | Se crean las tablas; `count() = 0` y la precarga inserta 6 logros, 5 usuarios, 10 filas en `logros_usuario` y 22 apuestas | ✅ |
| Reiniciar la aplicación | `count() = 5`, la precarga sale por el `return` y no hay `INSERT` nuevos | ✅ |
| Navegar entre páginas con filtros | "ruleta" → 13 apuestas en 2 páginas; la página 2 conserva el filtro en la URL | ✅ |
| Ordenar columnas manteniendo filtros | | ✅ |
| Alta con errores | `hasErrors() = true`; vuelve al formulario con mensajes, datos y `<select>` cargado | ✅ |
| Alta válida | HTTP 302 (POST/Redirect/GET) | ✅ |
| Editar un registro y reiniciar | | ✅ |
| Acción rápida de cambio de estado | `UPDATE` ejecutado al cerrar la transacción, sin `save()` (dirty checking); comprobado en MariaDB | ✅ |
| Resolver una apuesta ya resuelta | `IllegalStateException` → vista 409, HTTP 409 | ✅ |
| `/apuestas/9999/editar` | Vista 404 propia, HTTP 404 | ✅ |
| Borrar usuario vacío vs. con apuestas | Vacío: HTTP 302. Con apuestas: `DataIntegrityViolationException` → vista 409, HTTP 409 | ✅ |
| Nombre de usuario duplicado | Error junto al campo, sin llegar a la base de datos | ✅ |
| Consola SQL al listar una página | 1 `SELECT` con `JOIN` + 1 `SELECT COUNT` (+1 de usuarios para el filtro). Sin N+1 | ✅ |
| Carga LAZY en edición | El usuario es un proxy de Hibernate; se inicializa dentro de la transacción, sin `LazyInitializationException` | ✅ |
