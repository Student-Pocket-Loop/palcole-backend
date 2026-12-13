# PalCole Backend

[![Java 25](https://img.shields.io/badge/Java-25-AC3027?style=flat-square&logo=openjdk&logoColor=white)](#stack-tecnológico)
[![Spring Boot 4.1.2](https://img.shields.io/badge/Spring_Boot-4.1.2-3D7623?style=flat-square&logo=springboot&logoColor=white)](#stack-tecnológico)
[![MySQL 8](https://img.shields.io/badge/MySQL-8-005C84?style=flat-square&logo=mysql&logoColor=white)](#modelo-de-datos)
[![Maven Wrapper](https://img.shields.io/badge/Maven-Wrapper-A42355?style=flat-square&logo=apachemaven&logoColor=white)](#puesta-en-marcha)
[![JWT](https://img.shields.io/badge/Autenticaci%C3%B3n-JWT-27272A?style=flat-square&logo=jsonwebtokens&logoColor=white)](#autenticación-y-autorización)
[![OpenAPI y Swagger](https://img.shields.io/badge/API-OpenAPI-426300?style=flat-square&logo=swagger&logoColor=white)](#endpoints-de-la-api)
[![Cloudinary](https://img.shields.io/badge/Im%C3%A1genes-Cloudinary-3448C5?style=flat-square&logo=cloudinary&logoColor=white)](#subida-de-imágenes-con-cloudinary)
[![JaCoCo](https://img.shields.io/badge/Cobertura-JaCoCo-67459B?style=flat-square)](#tests-y-cobertura)

API REST de **PalCole**, el proyecto de 2.º de DAW para la comunidad educativa de Santa Joaquina de Vedruna. Permite publicar y reservar material escolar, acordar la entrega por chat, consultar promociones, guardar favoritos y valorar una transacción completada. El panel de administración gestiona usuarios, roles y las operaciones del catálogo.

El backend está desarrollado con **Java 25**, **Spring Boot 4.1.2** y **MySQL 8**. Usa JWT para la autenticación y Cloudinary para las imágenes subidas por los usuarios.

[Frontend Astro](https://github.com/Student-Pocket-Loop/palcole-astro) · [Panel React](https://github.com/Student-Pocket-Loop/palcole-react) · [Peticiones de ejemplo](request.http) · [Licencia](LICENSE)

## Índice

1. [Puesta en marcha](#puesta-en-marcha)
2. [Demo del mercadillo](#demo-del-mercadillo)
3. [Descripción general](#descripción-general)
4. [Funcionalidades](#funcionalidades)
5. [Stack tecnológico](#stack-tecnológico)
6. [Arquitectura](#arquitectura)
7. [Estructura del proyecto](#estructura-del-proyecto)
8. [Modelo de datos](#modelo-de-datos)
9. [Configuración](#configuración)
10. [Autenticación y autorización](#autenticación-y-autorización)
11. [Endpoints de la API](#endpoints-de-la-api)
12. [Ejemplos de uso](#ejemplos-de-uso)
13. [Manejo de errores](#manejo-de-errores)
14. [Subida de imágenes con Cloudinary](#subida-de-imágenes-con-cloudinary)
15. [Tests y cobertura](#tests-y-cobertura)
16. [Calidad de código](#calidad-de-código)
17. [Observabilidad](#observabilidad)
18. [Diagnóstico](#diagnóstico)
19. [Colecciones de peticiones HTTP](#colecciones-de-peticiones-http)
20. [Usuarios de ejemplo](#usuarios-de-ejemplo)
21. [Decisiones de diseño y notas](#decisiones-de-diseño-y-notas)
22. [Licencia](#licencia)

## Puesta en marcha

Necesitas Git, **JDK 25**, un servidor **MySQL 8** y el cliente `mysql`. El repositorio incluye Maven Wrapper. Cloudinary es necesario para las operaciones sobre archivos alojados en ese servicio. Puedes recorrer la demo con los datos iniciales sin configurar Cloudinary.

```bash
git clone https://github.com/Student-Pocket-Loop/palcole-backend.git
cd palcole-backend
java -version
```

### 1. Preparar una base de desarrollo

> [!WARNING]
> [`schema.sql`](src/main/resources/db/mysql/schema.sql) elimina y vuelve a crear la base `palcole`. Ejecútalo únicamente en una instancia de desarrollo cuya base puedas borrar. [`data.sql`](src/main/resources/db/mysql/data.sql) carga los registros de demostración.

Desde la raíz del repositorio, abre el cliente MySQL con una cuenta que pueda crear la base. Sustituye `root` si usas otra cuenta para inicializarla.

```console
mysql -u root -p
```

Ejecuta estos comandos dentro del cliente MySQL. Este paso es igual desde PowerShell, CMD, Bash o Zsh.

```sql
SOURCE src/main/resources/db/mysql/schema.sql
SOURCE src/main/resources/db/mysql/data.sql
```

### 2. Configurar y arrancar la API

Define tus credenciales locales en la terminal que vas a usar para arrancar la aplicación. La URL de ejemplo apunta a la base que acabas de preparar. Ajusta el servidor, puerto y usuario si tu instalación usa otros valores.

**Windows PowerShell**

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/palcole'
$env:SPRING_DATASOURCE_USERNAME = '<usuario_mysql>'
$env:SPRING_DATASOURCE_PASSWORD = '<contraseña_mysql>'
.\mvnw.cmd spring-boot:run
```

**Linux o macOS**

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/palcole'
export SPRING_DATASOURCE_USERNAME='<usuario_mysql>'
export SPRING_DATASOURCE_PASSWORD='<contraseña_mysql>'
./mvnw spring-boot:run
```

Hibernate arranca con `ddl-auto: validate`. Si el esquema falta o difiere del modelo Java, el arranque falla con el detalle de la tabla o columna afectada.

### 3. Comprobar el arranque

| Recurso | URL |
| --- | --- |
| Comprobación pública de la API | [GET /api/v1/main/public](http://localhost:8080/api/v1/main/public) |
| Catálogo público de artículos disponibles | [GET /api/v1/academic-items/explore](http://localhost:8080/api/v1/academic-items/explore) |
| Swagger UI | [Explorar y probar la API](http://localhost:8080/swagger-ui/index.html) |
| OpenAPI en JSON | [GET /v3/api-docs](http://localhost:8080/v3/api-docs) |

### 4. Empaquetar y ejecutar el JAR

Con MySQL configurado, ejecuta `verify` según la sección de pruebas o empaqueta directamente con `.\mvnw.cmd clean package` en PowerShell y `./mvnw clean package` en Linux o macOS. Una vez generado el JAR, puedes iniciarlo con el mismo entorno local.

```console
java -jar target/palcole-0.0.1-SNAPSHOT.jar
```

---

## Demo del mercadillo

Las cuentas de abajo se cargan con `data.sql`. Las tres usan la contraseña `Abcd1234` en la base de demostración.

| Usuario | Rol | Papel en la demo |
| --- | --- | --- |
| `joaquin` | `ADMIN` | Probar las operaciones del panel. |
| `lucia` | `USER` | Reservar el libro y valorar la entrega. |
| `manuel` | `USER` | Confirmar la entrega como propietario del libro. |

1. En Swagger, ejecuta `POST /api/v1/auth/login` con `lucia` y copia el `access_token` en **Authorize**. Pega el token sin escribir el prefijo `Bearer`.
2. Consulta `GET /api/v1/academic-items/explore`. Con los datos iniciales, el artículo `1` es un libro publicado por Manuel. Resérvalo con `POST /api/v1/marketplace-transactions/items/1/reserve` y guarda el `transactionId` que devuelve la API.
3. Inicia sesión con `manuel`, cambia el token en **Authorize** y confirma la entrega con `POST /api/v1/marketplace-transactions/{transactionId}/complete`. El artículo pasa a `ENTREGADO` y la transacción a `COMPLETADO`.
4. Vuelve a autorizarte con el token de `lucia` y llama a `POST /api/v1/reviews/`. Envía el `transactionId` obtenido, `rating: 5` y un `comment` no vacío. Comprueba que la respuesta incluye `itemId: 1`. Puedes consultar la valoración recibida por Manuel en `GET /api/v1/reviews/users/2`.

Si pruebas con datos ya utilizados, elige otro artículo disponible y usa el token de su propietario para confirmar la entrega. Para repetir solo la parte de reserva, puedes cancelarla mientras esté activa.

Para mostrar la edición desde el panel, inicia sesión con `joaquin` y ejecuta los bloques **EDITAR ARTÍCULO FAVORITO**, **EDITAR PROMOCIÓN FAVORITA** y **EDITAR VALORACIÓN**. Para editar una conversación, ejecuta primero **CREAR CONVERSACIÓN SIN MENSAJES PARA PROBAR LA EDICIÓN**. Los bloques de favoritos usan los identificadores de los datos iniciales. Después de cada sustitución, el favorito queda identificado por el artículo o la promoción de destino.

[request.http](request.http) permite ejecutar las peticiones desde un cliente HTTP del IDE. El bloque **LOGIN USER LUCIA** usa la cuenta `lucia` de `data.sql`. [requestexception.http](requestexception.http) contiene casos de error controlados, incluido un recorrido aislado que comprueba el bloqueo por tres contraseñas incorrectas.

---

## Descripción general

PalCole nace como una aplicación para que los alumnos puedan **comprar, vender, intercambiar o regalar material escolar** dentro del centro, al mismo tiempo que consultan **promociones** de tiendas y se comunican mediante un **chat interno** para acordar la entrega de los artículos.

El backend expone una API REST versionada bajo el prefijo `/api/v1` y actúa como única fuente de verdad para:

- La autenticación y autorización de los usuarios.
- La administración de cuentas, roles y permisos.
- El catálogo de artículos académicos y sus imágenes.
- Las promociones y el catálogo de categorías.
- Las transacciones de compraventa, las reseñas y los favoritos.
- Las conversaciones y los mensajes entre usuarios.

---

## Funcionalidades

### Gestión de usuarios y seguridad

- Registro público de nuevos usuarios con rol `USER` por defecto.
- Inicio de sesión con **Access Token** y **Refresh Token** (JWT).
- Renovación del token de acceso sin volver a introducir credenciales.
- Consulta del perfil del usuario autenticado.
- CRUD administrativo de usuarios y roles.
- Actualización del perfil propio (nombre, email y contraseña opcional).
- Actualización administrativa completa: rol, centro educativo, estado habilitado/bloqueado y contraseña opcional.
- Protección del **último administrador disponible**: no se puede eliminar, deshabilitar, bloquear ni degradar.
- Bloqueo de cuenta tras **3 contraseñas incorrectas**. El último administrador disponible queda sujeto a un límite temporal de 15 minutos.
- El hash de la contraseña **nunca** se serializa en las respuestas JSON.

### Mercadillo de artículos académicos

- Catálogo paginado con filtros por precio, categoría, estado y tipo de publicación.
- Exploración pública de artículos disponibles, excluyendo los del propio usuario autenticado.
- Publicación de artículos en JSON o en `multipart/form-data` con imágenes.
- Gestión de imágenes por artículo (subida, consulta, actualización y borrado).
- Estados de artículo: `NUEVO`, `COMO_NUEVO`, `USADO`, `DETERIORADO`.
- Tipos de publicación: `VENTA`, `INTERCAMBIO`, `REGALO`.
- Estados de venta: `DISPONIBLE`, `RESERVADO`, `ENTREGADO`.

### Promociones, favoritos y reseñas

- CRUD de categorías y promociones (escritura solo para `ADMIN`).
- Alta, consulta, sustitución y borrado de favoritos de artículos y promociones por usuario.
- Reseñas vinculadas a transacciones completadas, con valoración y comentario editables mientras la reseña esté activa.
- Consulta pública de las reseñas recibidas por un usuario.

### Mensajería y transacciones

- Conversaciones asociadas a un artículo y a un comprador, con listado de chats propios y edición administrativa antes del primer mensaje.
- Mensajes dentro de cada conversación con control de participación y consulta incremental mediante `afterMessageId`.
- Transacciones de compraventa con estados `RESERVADO`, `COMPLETADO` y `CANCELADO`.
- Reserva, finalización y cancelación de transacciones.
- Consulta de compras y ventas propias.

---

## Stack tecnológico

| Categoría | Tecnología | Versión |
| --- | --- | --- |
| Lenguaje | Java | 25 |
| Framework | Spring Boot | 4.1.2 |
| Web | Spring Web MVC | — |
| Persistencia | Spring Data JPA / Hibernate | — |
| Base de datos | MySQL | 8.x |
| Seguridad | Spring Security + JJWT | 0.12.3 |
| Mapeo de objetos | MapStruct | 1.6.3 |
| Reducción de boilerplate | Lombok | — |
| Validación | Jakarta Bean Validation | — |
| Caché | Caffeine | — |
| Imágenes | Cloudinary SDK | 2.6.0 |
| Documentación API | SpringDoc OpenAPI UI | 2.7.0 |
| Monitorización | Spring Boot Actuator | — |
| Tests | JUnit Jupiter + Mockito + MockMvc | — |
| Cobertura | JaCoCo | 0.8.15 |
| Formato | Spotless + Google Java Format | 2.45.0 / 1.28.0 |
| Build | Maven Wrapper (`mvnw`) | — |

---

## Arquitectura

El proyecto sigue el patrón de **arquitectura hexagonal** (también conocida como *ports and adapters*). La idea central es que el dominio no dependa de frameworks ni de detalles de infraestructura, sino de interfaces (puertos) que la infraestructura implementa.

```mermaid
flowchart TD
    HTTP["Cliente HTTP"] --> JWT["Filtro JWT"]
    JWT --> REST["Controladores REST"]
    REST --> IN["Puertos de entrada"]
    IN --> APP["Casos de uso"]
    APP --> OUT["Puertos de salida"]
    OUT --> DB["Adaptadores JPA"]
    OUT --> FILES["Adaptador de imágenes"]
    DB --> MYSQL["MySQL"]
    FILES --> CLOUD["Cloudinary"]
```

### Capas

| Capa | Paquete | Responsabilidad |
| --- | --- | --- |
| **Dominio** | `domain` | Modelos de negocio, objetos de paginación, excepciones y puertos (interfaces) de entrada y salida. No conoce Spring ni JPA. |
| **Aplicación** | `application` | Implementa los puertos de entrada (casos de uso). Orquesta el dominio y delega en los puertos de salida. |
| **Infraestructura de entrada** | `infrastructure.adapters.inbound` | Controladores REST, DTOs, converters de entrada y validación. |
| **Infraestructura de salida** | `infrastructure.adapters.outbound` + `infrastructure.*StorageImpl` | Persistencia JPA, converters de salida, Cloudinary y adaptadores de almacenamiento. |
| **Configuración** | `config` | Bean de aplicación, seguridad, CORS, OpenAPI, caché y guardas de propiedad. |
| **Autenticación** | `controller`, `service`, `filter` | Endpoints de autenticación, servicios JWT y filtro de seguridad. |

### Flujo de una petición

1. El filtro JWT comprueba el token y carga los permisos del usuario, cuando se envía un token válido.
2. El controlador aplica las reglas de acceso y valida el DTO de entrada.
3. El caso de uso ejecuta las reglas de negocio y solicita las operaciones necesarias a través de los puertos de salida.
4. Los adaptadores consultan o escriben en MySQL y gestionan los archivos en Cloudinary cuando corresponde.
5. Los conversores traducen los datos al modelo de dominio y el controlador devuelve el DTO de respuesta.

### Anotaciones por capa

| Anotación | Uso en PalCole |
| --- | --- |
| `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | Registran los controladores REST y definen el método y la ruta de cada operación. |
| `@RequestBody`, `@RequestPart`, `@PathVariable`, `@RequestParam` | Vinculan los argumentos del controlador con el JSON, las partes multipart, la ruta o la consulta. |
| `@Valid`, `@NotNull`, `@NotBlank`, `@Positive`, `@Size` | Ejecutan las reglas de validación del DTO antes de invocar el caso de uso. |
| `@PreAuthorize`, `@AuthenticationPrincipal` | Aplican permisos de rol o propiedad y proporcionan la cuenta autenticada al controlador. |
| `@Tag`, `@Operation`, `@ApiResponse`, `@Schema` | Describen grupos de endpoints, operaciones, respuestas y DTOs en OpenAPI. |
| `@Configuration`, `@Bean`, `@Component`, `@Service`, `@Repository` | Registran dependencias y declaran su función en el contenedor de Spring. |
| `@Entity`, `@Table`, `@Id`, `@Column`, `@JoinColumn` | Relacionan las entidades JPA con las tablas, las claves y las columnas del esquema. |
| `@Transactional`, `@Lock` | Delimitan una operación atómica y coordinan las escrituras que compiten por una reserva o artículo. |
| `@Mapper`, `@Mapping` | Generan los conversores de MapStruct y declaran cómo traducir propiedades que requieren un mapeo explícito. |
| `@Cacheable`, `@CacheEvict` | Reutilizan respuestas de consulta y eliminan las entradas afectadas por una modificación. |
| `@RestControllerAdvice`, `@ExceptionHandler` | Traducen excepciones de seguridad y negocio a respuestas HTTP con `ProblemDetail`. |

### Ventajas de este diseño

- **Testabilidad**: los casos de uso se prueban con mocks de los puertos de salida.
- **Aislamiento del dominio**: cambiar MySQL, Cloudinary o el framework web no afecta a las reglas de negocio.
- **Separación de responsabilidades**: controladores delgados, lógica en casos de uso, persistencia en adaptadores.
- **Evolución controlada**: nuevas implementaciones de un puerto no obligan a modificar el resto del sistema.

---

## Estructura del proyecto

| Ruta | Contenido |
| --- | --- |
| [`pom.xml`](pom.xml), `mvnw` y `mvnw.cmd` | Dependencias, compilación y Maven Wrapper. |
| [`request.http`](request.http) y [`requestexception.http`](requestexception.http) | Peticiones de demostración y casos de error. |
| `src/main/java/org/vedruna/palcole/PalcoleApplication.java` | Punto de entrada de Spring Boot. |
| `application/` y `config/` | Casos de uso, beans, seguridad, CORS, OpenAPI y caché. |
| `controller/`, `service/` y `filter/` | Controladores de autenticación y principales, DTOs y conversores de autenticación, servicios JWT y filtro de seguridad. |
| `domain/exception/`, `domain/model/` y `domain/modelutils/` | Excepciones, modelos del dominio, paginación y criterios de búsqueda. |
| `domain/ports/inbound/` y `domain/ports/outbound/` | Contratos de casos de uso y almacenamiento. |
| `infrastructure/adapters/inbound/` | Controladores en `rest/`, conversores MapStruct en `converter/` y contratos HTTP en `dto/`. |
| `infrastructure/adapters/outbound/` | Conversores de salida en `converter/` y almacenamiento JPA o Cloudinary en `storage/`. |
| `infrastructure/adapters/util/` e `infrastructure/*StorageImpl.java` | Utilidades de paginación e implementaciones de los puertos de salida. |
| `persistance/` | Entidades y repositorios JPA de autenticación. |
| [`src/main/resources/application.yaml`](src/main/resources/application.yaml) y [`db/mysql/`](src/main/resources/db/mysql) | Configuración, esquema y datos iniciales. |
| [`src/test/java/org/vedruna/palcole/`](src/test/java/org/vedruna/palcole) | Pruebas organizadas por las capas de la aplicación. |
| `target/site/jacoco/` y `target/surefire-reports/` | Informes generados de cobertura y pruebas. |

Los paquetes Java de la tabla son relativos a `src/main/java/org/vedruna/palcole/`.

---

## Modelo de datos

La base de datos se llama `palcole` y está compuesta por las siguientes tablas:

| Tabla | Descripción |
| --- | --- |
| `roles` | Roles del sistema (`ADMIN`, `USER`). |
| `users` | Cuentas de usuario, credenciales, estado y fechas de expiración. |
| `categories` | Categorías de artículos y promociones. |
| `promotions` | Promociones y descuentos asociados a una categoría. |
| `academic_items` | Artículos del mercadillo publicados por un alumno. |
| `academic_item_images` | Imágenes de cada artículo (Cloudinary o URL externa). |
| `marketplace_transactions` | Transacciones de compraventa entre comprador y vendedor. |
| `reviews` | Reseñas asociadas a una transacción y su artículo, con autor, usuario valorado, puntuación y comentario. |
| `favorite_items` | Artículos favoritos por usuario. |
| `favorite_promotions` | Promociones favoritas por usuario. |
| `conversations` | Conversaciones asociadas a un artículo y un comprador. |
| `messages` | Mensajes de cada conversación. |

### Relaciones principales

- Un `user` tiene un `role` (`users.roles_role_id → roles.role_id`).
- Un `academic_item` pertenece a un `user` (estudiante) y a una `category`.
- Un `academic_item` tiene muchas `academic_item_images`.
- Una `marketplace_transaction` referencia un artículo, un comprador y un vendedor.
- Una `review` referencia una transacción, su artículo, un autor y un usuario valorado. La combinación de transacción y autor es única.
- `favorite_items` y `favorite_promotions` son tablas puente con clave primaria compuesta.
- Una `conversation` referencia un artículo y un comprador; un `message` referencia una conversación y un emisor.

### Roles iniciales

| ID | Nombre |
| --- | --- |
| 1 | `ADMIN` |
| 2 | `USER` |

---

## Configuración

La configuración base está en [`application.yaml`](src/main/resources/application.yaml). Usa variables de entorno para los valores de cada instalación.

| Variable | Uso |
| --- | --- |
| `SPRING_DATASOURCE_URL` | URL JDBC de la base `palcole`. |
| `SPRING_DATASOURCE_USERNAME` | Usuario de la aplicación en MySQL. |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de ese usuario. |
| `CLOUDINARY_URL` | URL de Cloudinary para las operaciones con archivos. |
| `AUTH_ACCESSTOKENSECRETKEY` | Clave Base64 de firma de los tokens de acceso. |
| `AUTH_REFRESHTOKENSECRETKEY` | Clave Base64 independiente para los tokens de renovación. |

Los valores de ejemplo y las cuentas iniciales son para desarrollo. Configura credenciales propias fuera del repositorio antes de desplegar.

| Propiedad | Valor por defecto | Descripción |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/palcole?createDatabaseIfNotExist=true` | Cadena de conexión a MySQL. |
| `spring.datasource.username` | *(definido en `application.yaml`)* | Usuario de base de datos. |
| `spring.datasource.password` | *(definida en `application.yaml`)* | Contraseña de base de datos. |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Valida el esquema; no lo modifica. |
| `spring.jpa.show-sql` | `true` | Muestra las consultas SQL en consola. |
| `spring.servlet.multipart.max-file-size` | `10MB` | Tamaño máximo por archivo. |
| `spring.servlet.multipart.max-request-size` | `55MB` | Tamaño máximo por petición multipart. |
| `spring.cache.type` | `caffeine` | Motor de caché. |
| `spring.cache.caffeine.spec` | `maximumSize=500,expireAfterWrite=10m` | Configuración general de caché. |
| `cloudinary.url` | `${CLOUDINARY_URL:}` | URL de Cloudinary (variable de entorno). |
| `auth.access-token-secret-key` | *(clave oculta)* | Clave de firma del Access Token (Base64). |
| `auth.access-token-expiration` | `3600000` ms | Duración del Access Token (1 hora). |
| `auth.refresh-token-secret-key` | *(clave oculta)* | Clave de firma del Refresh Token (Base64). |
| `auth.refresh-token-expiration` | `604800000` ms | Duración del Refresh Token (7 días). |
| `management.endpoints.web.exposure.include` | `*` | Expone los endpoints de Actuator habilitados y disponibles. Su acceso requiere autenticación. |

---

## Autenticación y autorización

### Flujo de autenticación

1. El cliente se registra en `POST /api/v1/auth/register` o inicia sesión en `POST /api/v1/auth/login`.
2. El backend valida las credenciales con Spring Security y el `AuthenticationManager`.
3. Si son correctas, devuelve un **Access Token** y un **Refresh Token**.
4. El cliente envía el Access Token en la cabecera de cada petición protegida.

   ```http
   Authorization: Bearer <access_token>
   ```

5. Cuando el Access Token caduca, el cliente solicita uno nuevo con `POST /api/v1/auth/refresh` y envía el token de renovación en el campo `refreshToken` del cuerpo.
6. `GET /api/v1/auth/me` devuelve los datos del usuario autenticado.

### Tokens

| Token | Duración por defecto | Uso |
| --- | --- | --- |
| Access Token | 1 hora (`3600000` ms) | Autoriza las peticiones a la API. |
| Refresh Token | 7 días (`604800000` ms) | Obtiene nuevos Access Tokens. |

> La propiedad `auth.access-token-expiration` se configura en milisegundos. La respuesta de login utiliza `expires_in` en segundos, con valor `3600` en la configuración inicial.

Los tokens se firman con **HMAC-SHA** usando claves Base64 independientes. El filtro `JwtAuthenticationFilter` valida la firma y la expiración, carga los `UserDetails` y establece la autenticación en el `SecurityContextHolder` con los permisos del usuario cuando la cuenta está desbloqueada.

### Roles y permisos

| Rol | Descripción |
| --- | --- |
| `ADMIN` | Gestiona usuarios, roles, categorías y promociones y accede al panel según las reglas de cada recurso. |
| `USER` | Acceso al catálogo, publicación de artículos, favoritos, chat, transacciones y reseñas. |

Las reglas se aplican con `@PreAuthorize` a nivel de clase y de método. Algunos ejemplos:

- `hasRole('ADMIN')`: solo administradores.
- `hasRole('ADMIN') or #userId == principal.userId`: administrador o el propio usuario.
- `isAuthenticated()`: cualquier usuario autenticado.
- `@ownershipGuard.isConversationParticipant(...)`: solo participantes de una conversación.
- `@ownershipGuard.isAcademicItemOwner(...)`: solo el propietario de un artículo.
- `@ownershipGuard.isMessageSender(...)`: solo el emisor de un mensaje.

### Protecciones adicionales

- **Último administrador disponible:** no se puede eliminar, deshabilitar, bloquear ni cambiar a otro rol si es el único `ADMIN` habilitado y no bloqueado. La operación devuelve `409 Conflict`.
- **Intentos de login.** La tercera contraseña incorrecta dentro de la ventana del contador deja la cuenta bloqueada y devuelve `401`. Una cuenta bloqueada tampoco puede utilizar un token de acceso anterior ni renovar la sesión. Un `ADMIN` puede desbloquearla con `PUT /api/v1/users/{userId}/admin`, enviando los datos requeridos y `isLocked: false`. Si se alcanza el límite con el último administrador disponible, la API devuelve `429` y limita temporalmente el login durante 15 minutos.
- **Hash de contraseña:** no se serializa en `UserDTO` gracias a `@JsonIgnore`.
- **Contraseñas:** se almacenan con `BCryptPasswordEncoder`.
- **CORS:** el origen global permite `http://localhost:4321` (Astro) y `http://localhost:5173` (Vite/React).

> Varios controladores declaran además `@CrossOrigin(origins = "http://localhost:4321")`. Si se configura otro origen para el frontend, comprueba la política global y las anotaciones del controlador correspondiente.

### Endpoints públicos

Estas rutas admiten peticiones sin un token de acceso.

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `GET /api/v1/main/public`
- `GET /api/v1/academic-items/**`
- `GET /api/v1/categories/**`
- `GET /api/v1/promotions/**`
- `GET /api/v1/users/public/{userId}`
- `GET /api/v1/reviews/users/{userId}`
- Swagger UI (`/swagger-ui/**`, `/v3/api-docs/**`) y `/error`

---

## Endpoints de la API

Todas las rutas de estas tablas usan el prefijo `/api/v1`. [Swagger UI](http://localhost:8080/swagger-ui/index.html) incluye los esquemas, cuerpos de petición y respuestas.

### Autenticación (`/auth`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Registra un usuario con rol `USER`. | Público |
| `POST` | `/auth/login` | Inicia sesión y devuelve los tokens. | Público |
| `POST` | `/auth/refresh` | Renueva el token de acceso. | Requiere un `refreshToken` válido y una cuenta desbloqueada. |
| `GET` | `/auth/me` | Datos del usuario autenticado. | Autenticado |

### Principal (`/main`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/main/public` | Endpoint de prueba público. | Público |
| `GET` | `/main/private` | Endpoint de prueba autenticado. | Autenticado |
| `GET` | `/main/admin` | Endpoint de prueba de administración. | `ADMIN` |

### Usuarios (`/users`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/users/` | Lista paginada de usuarios. | `ADMIN` |
| `POST` | `/users/` | Crea un usuario con rol opcional (`rolesRoleId`, por defecto `USER`). | `ADMIN` |
| `GET` | `/users/{userId}` | Consulta un usuario por ID. | `ADMIN` o el propio usuario |
| `PUT` | `/users/{userId}` | Actualiza el perfil propio (`username`, `email`, `password` opcional). | `ADMIN` o el propio usuario |
| `PUT` | `/users/{userId}/admin` | Actualización administrativa completa (rol, centro, estado, contraseña opcional). | `ADMIN` |
| `DELETE` | `/users/{userId}` | Elimina un usuario. | `ADMIN` o el propio usuario |
| `PUT` | `/users/me/password` | Cambia la contraseña con `currentPassword` y `newPassword`. | `USER` o `ADMIN` |
| `GET` | `/users/public/{userId}` | Perfil público de un usuario. | Público |

### Roles (`/roles`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/roles/` | Lista los roles de forma paginada. | `ADMIN` |
| `POST` | `/roles/` | Crea un rol. | `ADMIN` |
| `GET` | `/roles/{roleId}` | Consulta un rol. | `ADMIN` |
| `PUT` | `/roles/{roleId}` | Actualiza un rol. | `ADMIN` |
| `DELETE` | `/roles/{roleId}` | Elimina un rol. | `ADMIN` |

### Categorías (`/categories`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/categories/` | Lista paginada de categorías. | Público |
| `POST` | `/categories/` | Crea una categoría. | `ADMIN` |
| `GET` | `/categories/{categoryId}` | Consulta una categoría. | Público |
| `PUT` | `/categories/{categoryId}` | Actualiza una categoría. | `ADMIN` |
| `DELETE` | `/categories/{categoryId}` | Elimina una categoría. | `ADMIN` |

### Artículos académicos (`/academic-items`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/academic-items/` | Lista paginada con filtros. | Público |
| `GET` | `/academic-items/explore` | Artículos `DISPONIBLE`. Con JWT, excluye los del usuario autenticado. | Público |
| `POST` | `/academic-items/` | Crea un artículo (JSON). | `ADMIN` o el propio estudiante |
| `POST` | `/academic-items/` | Crea un artículo con imágenes (`multipart/form-data`). | `ADMIN` o el propio estudiante |
| `GET` | `/academic-items/{itemId}` | Consulta un artículo. | Público |
| `PUT` | `/academic-items/{itemId}` | Actualiza un artículo. | `ADMIN` o el propietario |
| `DELETE` | `/academic-items/{itemId}` | Elimina un artículo y sus imágenes. | `ADMIN` o el propietario |

#### Imágenes de artículos

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/academic-items/{itemId}/images` | Sube una imagen. | `ADMIN` o el propietario |
| `GET` | `/academic-items/{itemId}/images` | Lista las imágenes del artículo. | Público |
| `GET` | `/academic-items/{itemId}/images/{imageId}` | Consulta una imagen. | Público |
| `PUT` | `/academic-items/{itemId}/images/{imageId}` | Reemplaza una imagen. | `ADMIN` o el propietario |
| `DELETE` | `/academic-items/{itemId}/images/{imageId}` | Elimina una imagen. | `ADMIN` o el propietario |

### Promociones (`/promotions`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/promotions/` | Lista paginada de promociones. | Público |
| `POST` | `/promotions/` | Crea una promoción. | `ADMIN` |
| `GET` | `/promotions/{promotionId}` | Consulta una promoción. | Público |
| `PUT` | `/promotions/{promotionId}` | Actualiza una promoción. | `ADMIN` |
| `DELETE` | `/promotions/{promotionId}` | Elimina una promoción. | `ADMIN` |

### Conversaciones (`/conversations`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/conversations/` | Lista todas las conversaciones. | `ADMIN` |
| `POST` | `/conversations/` | Crea una conversación. | `ADMIN` o el comprador |
| `GET` | `/conversations/mine` | Lista los chats propios como comprador o vendedor. | Autenticado |
| `GET` | `/conversations/{conversationId}/messages` | Lista los mensajes. Con `afterMessageId`, devuelve solo los posteriores. | Participante o `ADMIN` |
| `GET` | `/conversations/{conversationId}` | Consulta una conversación. | Participante o `ADMIN` |
| `PUT` | `/conversations/{conversationId}` | Cambia `itemId` y `buyerId` en un chat vacío. La combinación debe ser única. | `ADMIN` |
| `DELETE` | `/conversations/{conversationId}` | Elimina una conversación. | Participante o `ADMIN` |

### Mensajes (`/messages`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/messages/` | Lista todos los mensajes. | `ADMIN` |
| `POST` | `/messages/` | Envía un mensaje. El remitente debe participar en la conversación. | Participante en su propio nombre o `ADMIN` en nombre de un participante |
| `GET` | `/messages/{messageId}` | Consulta un mensaje. | Participante o `ADMIN` |
| `PUT` | `/messages/{messageId}` | Edita un mensaje. | Emisor o `ADMIN` |
| `DELETE` | `/messages/{messageId}` | Elimina un mensaje. | Emisor o `ADMIN` |

### Transacciones (`/marketplace-transactions`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/marketplace-transactions/` | Lista todas las transacciones. | `ADMIN` |
| `POST` | `/marketplace-transactions/` | Crea una reserva para el artículo y comprador indicados. | `ADMIN` |
| `POST` | `/marketplace-transactions/items/{itemId}/reserve` | Reserva un artículo. | Autenticado |
| `GET` | `/marketplace-transactions/mine` | Transacciones del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/me/purchases` | Compras del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/me/sales` | Ventas del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/{transactionId}` | Consulta una transacción. | Participante o `ADMIN` |
| `PUT` | `/marketplace-transactions/{transactionId}` | Reemplaza el artículo y comprador de una reserva activa usando `itemId` y `buyerId`. Devuelve `200 OK` con la reserva actualizada. | `ADMIN` |
| `DELETE` | `/marketplace-transactions/{transactionId}` | Cancela una reserva activa y conserva su historial. | `ADMIN` |
| `POST` | `/marketplace-transactions/{transactionId}/complete` | Confirma la entrega de una reserva activa. | Vendedor |
| `POST` | `/marketplace-transactions/{transactionId}/cancel` | Cancela una reserva activa y devuelve el artículo al catálogo disponible. | Comprador o vendedor |

Al cambiar de artículo, el anterior vuelve a estar disponible y el nuevo queda reservado. El servidor obtiene el vendedor y el importe del nuevo artículo. Si solo cambia el comprador, conserva el importe registrado. Una transacción completada o cancelada devuelve `409 Conflict` al intentar editarla.

### Favoritos

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/favorite-items/` | Lista todos los artículos favoritos. | `ADMIN` |
| `POST` | `/favorite-items/` | Marca un artículo como favorito. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-items/{userId}/{itemId}` | Consulta un favorito. | `ADMIN` o el propio usuario |
| `PUT` | `/favorite-items/{userId}/{itemId}` | Sustituye el artículo del favorito mediante `newItemId`. | `ADMIN` o el propio usuario |
| `DELETE` | `/favorite-items/{userId}/{itemId}` | Elimina un favorito. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-promotions/` | Lista todas las promociones favoritas. | `ADMIN` |
| `POST` | `/favorite-promotions/` | Marca una promoción como favorita. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-promotions/{userId}/{promotionId}` | Consulta un favorito. | `ADMIN` o el propio usuario |
| `PUT` | `/favorite-promotions/{userId}/{promotionId}` | Sustituye la promoción del favorito mediante `newPromotionId`. | `ADMIN` o el propio usuario |
| `DELETE` | `/favorite-promotions/{userId}/{promotionId}` | Elimina un favorito. | `ADMIN` o el propio usuario |

### Reseñas (`/reviews`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/reviews/` | Lista todas las reseñas. | `ADMIN` |
| `POST` | `/reviews/` | Crea una reseña en una transacción completada. | Comprador o vendedor de la transacción |
| `GET` | `/reviews/users/{revieweeId}` | Reseñas recibidas por un usuario. | Público |
| `GET` | `/reviews/{reviewId}` | Consulta una reseña. | `ADMIN` |
| `PUT` | `/reviews/{reviewId}` | Edita `rating` de 1 a 5 y `comment` obligatorio de hasta 2000 caracteres. Conserva los vínculos originales y requiere una reseña activa. | Autor o `ADMIN` |
| `DELETE` | `/reviews/{reviewId}` | Elimina una reseña de forma lógica. | `ADMIN` |

Los cuatro `PUT` de favoritos, conversaciones y valoraciones devuelven el registro actualizado con `200 OK`. La sustitución de un favorito requiere que exista el recurso de destino y devuelve `409` si ya está guardado por el usuario.

### Paginación y filtros

Los endpoints que devuelven listas paginadas aceptan los parámetros estándar de Spring Data:

| Parámetro | Ejemplo | Descripción |
| --- | --- | --- |
| `page` | `0` | Número de página (base 0). |
| `size` | `10` | Tamaño de página. |
| `sort` | `username,asc` | Campo y dirección de ordenación. |

`/academic-items/explore` admite `categoryId`, `minPrice` y `maxPrice`. Siempre filtra por `DISPONIBLE`. Para filtrar por un estado de venta concreto, usa el listado general (`GET /academic-items/`).

---

## Ejemplos de uso

### Iniciar sesión

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "joaquin",
    "password": "<tu_contraseña>"
  }'
```

Respuesta de ejemplo con la duración por defecto.

```json
{
  "token_type": "Bearer",
  "access_token": "<token de acceso>",
  "expires_in": 3600,
  "refresh_token": "<token de renovación>"
}
```

### Crear un usuario desde administración

```bash
curl -X POST http://localhost:8080/api/v1/users/ \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alumno1",
    "email": "alumno1@localhost.es",
    "password": "<contraseña>",
    "rolesRoleId": 2,
    "educationalCenter": "Santa Joaquina de Vedruna"
  }'
```

### Actualizar un usuario desde el panel de administración

Sustituye `<userId>` por el identificador que devolvió el alta del usuario.

```bash
curl -X PUT 'http://localhost:8080/api/v1/users/<userId>/admin' \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alumno1_editado",
    "email": "alumno1@localhost.es",
    "rolesRoleId": 2,
    "educationalCenter": "Santa Joaquina de Vedruna",
    "isEnabled": true,
    "isLocked": false
  }'
```

La contraseña es opcional. Al omitirla se conserva la actual, junto con la fecha de creación y las fechas de expiración de la cuenta.

### Publicar un artículo con imágenes

```bash
curl -X POST http://localhost:8080/api/v1/academic-items/ \
  -H "Authorization: Bearer <access_token>" \
  -F 'item={
    "studentId": 2,
    "categoryId": 1,
    "title": "Libro de programación",
    "description": "Libro en buen estado",
    "price": 12.50,
    "itemCondition": "COMO_NUEVO",
    "listingType": "VENTA"
  };type=application/json' \
  -F "images=@libro-1.jpg" \
  -F "images=@libro-2.jpg"
```

### Editar un artículo favorito

```bash
curl -X PUT http://localhost:8080/api/v1/favorite-items/2/2 \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"newItemId": 3}'
```

Con los datos iniciales, este ejemplo cambia el favorito de Manuel del artículo `2` al `3`. La respuesta contiene la nueva clave y las siguientes consultas deben usar `/favorite-items/2/3`.

---

## Manejo de errores

Los manejadores de la API usan el formato **Problem Details for HTTP APIs** (`ProblemDetail`). Este es un ejemplo de respuesta por recurso inexistente.

```json
{
  "type": "about:blank",
  "title": "ResourceNotFoundException: Resource Not Found",
  "status": 404,
  "detail": "No se encuentra el usuario con id: 99",
  "instance": "/api/v1/users/99"
}
```

### Códigos de estado habituales

| Código | Significado | Ejemplos |
| --- | --- | --- |
| `200 OK` | Operación correcta. | Consultas y actualizaciones. |
| `201 Created` | Recurso creado. | Alta de usuario, artículo, promoción. |
| `204 No Content` | Operación correcta sin cuerpo. | Borrado, cambio de contraseña. |
| `400 Bad Request` | Datos inválidos o petición mal formada. | Validaciones, JSON corrupto, parámetros incorrectos. |
| `401 Unauthorized` | Error de autenticación. | Credenciales incorrectas o cuenta bloqueada durante el login. |
| `403 Forbidden` | Acceso denegado. | Acceso sin autenticación a rutas protegidas o con permisos insuficientes. |
| `404 Not Found` | Recurso inexistente. | Usuario, artículo, rol o categoría inexistente. |
| `409 Conflict` | Conflicto de negocio o integridad. | Favorito duplicado, conversación con mensajes, reseña eliminada o transición de reserva incompatible. |
| `429 Too Many Requests` | Límite temporal de intentos de login. | Demasiados fallos del último administrador disponible. |
| `500 Internal Server Error` | Error inesperado del servidor. | Fallos no controlados. |

Los manejadores globales son:

- `HandlerExceptionController`: excepciones de negocio, validación, persistencia y errores genéricos.
- `HandlerSecurityExController`: excepciones de autenticación y autorización de Spring Security.

---

## Subida de imágenes con Cloudinary

- La configuración se toma de `cloudinary.url` (`${CLOUDINARY_URL:}`).
- Las imágenes se suben a la carpeta `palcole/academic-items/{itemId}`.
- Cada imagen recibe un `public_id` aleatorio (UUID).
- Se almacenan el `cloudinary_public_id` y la `secure_url` en `academic_item_images`.
- Los límites de subida son **10 MB por archivo**, **55 MB por petición** y **cinco imágenes por artículo**. Se validan los formatos JPEG, PNG y WebP.
- Si Cloudinary no está configurado, los endpoints de subida devuelven un error controlado, pero el resto de la API sigue funcionando.
- Al eliminar un artículo se eliminan también sus imágenes.

En `POST /academic-items/` con `multipart/form-data`, envía la parte `item` como JSON y las partes `images` como archivos. Consulta el [ejemplo de publicación con imágenes](#publicar-un-artículo-con-imágenes).

---

## Tests y cobertura

La versión de entrega incluye más de **120 archivos de prueba** y más de **790 métodos de prueba** que cubren dominio, aplicación, infraestructura, seguridad y controladores.

### Ejecutar los tests

La verificación del contexto completo de Spring Boot requiere MySQL con el esquema aplicado y las credenciales configuradas.

```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

### Ejecutar los tests sin MySQL

Excluye `PalcoleApplicationTests`, que carga el contexto completo de Spring Boot y valida el esquema.

```powershell
.\mvnw.cmd "-Dtest=*,!PalcoleApplicationTests" test
```

```bash
./mvnw "-Dtest=*,!PalcoleApplicationTests" test
```

### Ejecutar tests concretos

```bash
.\mvnw.cmd "-Dtest=UserControllerTest,UserStorageImplTest" test
```

### Verificación completa con cobertura

```bash
.\mvnw.cmd verify
```

JaCoCo genera el informe en:

```
target/site/jacoco/index.html
```

Y los resultados de Surefire en:

```
target/surefire-reports/
```

### Umbrales de cobertura

JaCoCo está configurado con las siguientes reglas en la fase `verify`:

| Ámbito | Métrica | Mínimo |
| --- | --- | --- |
| Proyecto (`BUNDLE`) | Cobertura de líneas | 80 % |
| Proyecto (`BUNDLE`) | Cobertura de ramas | 80 % |
| Cada clase (`CLASS`) | Cobertura de líneas | 50 % |
| Cada clase (`CLASS`) | Cobertura de ramas | 50 % |

Se excluyen del cálculo las clases de configuración, modelos, repositorios, DTOs, excepciones y la clase `*Application`.

### Tipos de tests

- **Unitarios de casos de uso:** Mockito sobre los puertos de salida.
- **Unitarios de almacenes:** mocks de repositorios JPA, `PasswordEncoder` y converters.
- **Converters:** verificación de los mapeos MapStruct.
- **Controladores:** `MockMvc` con seguridad simulada y validación de respuestas.
- **Seguridad y CORS:** reglas de autorización y orígenes permitidos.
- **Servicios de autenticación/JWT:** generación, validación y renovación de tokens.
- **Filtro JWT:** autenticación, tokens inválidos, usuarios inexistentes y bloqueo del uso de tokens emitidos previamente.
- **Arranque de Spring Boot:** carga del contexto y validación del esquema con MySQL.

---

## Calidad de código

El proyecto usa **Spotless** con **Google Java Format** para mantener un estilo homogéneo:

- Se aplica automáticamente en la fase `compile`.
- Elimina imports no utilizados.
- Garantiza un salto de línea final.
- Indentación de 2 espacios y ancho máximo de 100 caracteres.

Para formatear manualmente:

```bash
.\mvnw.cmd spotless:apply
```

Para comprobar el formato sin modificar archivos:

```bash
.\mvnw.cmd spotless:check
```

---

## Observabilidad

Spring Boot Actuator expone los endpoints habilitados y disponibles. La configuración de seguridad de PalCole requiere autenticación para estas rutas.

| Endpoint | Descripción |
| --- | --- |
| `/actuator/health` | Estado de la aplicación y detalles de salud. |
| `/actuator/metrics` | Métricas de la JVM y de la aplicación. |
| `/actuator/prometheus` | Exportación en formato Prometheus cuando se incorpora el registro de Micrometer correspondiente. |
| `/actuator/info` | Información de la aplicación. |
| `/actuator` | Índice de endpoints disponibles. |

La configuración habilita histogramas para las métricas HTTP e incluye propiedades para integrar Prometheus y Zipkin. El destino configurado de Zipkin es `http://localhost:9411/api/v2/spans`. Para usar ambos servicios, configura el registro de métricas o el exportador de trazas y su destino.

---

## Diagnóstico

| Si ocurre esto | Comprueba esto primero |
| --- | --- |
| El backend no arranca | Versión 25 de Java, conexión a MySQL y esquema aplicado. |
| Swagger funciona pero el frontend rechaza la petición | Puerto del frontend, URL base de la API, token y configuración de CORS. Los orígenes locales previstos son `http://localhost:4321` y `http://localhost:5173`. |
| El artículo no sale en «Explorar» | Estado de venta del artículo y usuario asociado al token. |
| La subida falla | Variable `CLOUDINARY_URL`, tamaño y formato de los archivos. |
| Actuator deniega el acceso | `/actuator/health` y `/actuator/metrics` requieren un token válido con la configuración del proyecto. |

---

## Colecciones de peticiones HTTP

El repositorio incluye dos archivos compatibles con el **REST Client de IntelliJ/VS Code**:

| Archivo | Contenido |
| --- | --- |
| `request.http` | Flujo feliz: login, consultas, altas, actualizaciones y borrados. |
| `requestexception.http` | Casos de error controlados: `400`, `401`, `403`, `404`, `409`, `429`, `500`. |

Ambos usan variables como `{{baseUrl}}`, `{{loginAdmin.response.body.$.access_token}}` y `{{loginUser.response.body.$.access_token}}`, por lo que basta ejecutar primero los bloques de login para reutilizar los tokens.

Para reutilizar el bloque `loginLucia` con los datos iniciales, usa la cuenta `lucia`. Si sigues primero el registro de ejemplo, puedes iniciar sesión como `lucia2`.

---

## Usuarios de ejemplo

Entre las cuentas incluidas en `data.sql` están las siguientes. La contraseña de demostración para estas tres cuentas es `Abcd1234`.

| Usuario | Rol | Email |
| --- | --- | --- |
| `joaquin` | `ADMIN` | `admin@localhost.es` |
| `manuel` | `USER` | `manuel@localhost.es` |
| `lucia` | `USER` | `lucia@localhost.es` |

> Estas credenciales son solo para desarrollo y demostración. No deben usarse en producción.

---

## Decisiones de diseño y notas

- **Arquitectura hexagonal:** el dominio define puertos; la infraestructura los implementa. Esto facilita los tests y el cambio de tecnologías.
- **DTOs y MapStruct:** la API no expone entidades JPA; los converters traducen entre capas.
- **Separación de actualizaciones de usuario:**
  - `PUT /users/{userId}`: perfil propio, solo nombre, email y contraseña opcional.
  - `PUT /users/{userId}/admin`: actualización administrativa completa, con rol y estado.
- **Contraseñas opcionales en actualizaciones:** si no se envía contraseña, se conserva el hash actual.
- **Protección del último administrador:** se comprueba en el PUT administrativo y en el DELETE.
- **Errores homogéneos:** `ProblemDetail` con título, detalle, estado e instancia.
- **Caché de intentos de login:** Caffeine con expiración de 15 minutos y un máximo de 500 entradas. El bloqueo de la cuenta se guarda en `users.is_locked`.
- **Publicación disponible:** las reservas y los cambios de imágenes invalidan la caché del listado de artículos disponibles.
- **Validación temprana:** `@Valid` + Jakarta Bean Validation en los DTOs de entrada.
- **CORS global configurable** en `SecurityConfig`; revisar los `@CrossOrigin` por controlador si se añaden nuevos orígenes.
- **Secretos:** las claves JWT del `application.yaml` son valores de desarrollo; externalizarlas antes de desplegar.
- **Esquema manual:** `schema.sql` y `data.sql` se ejecutan a mano; la aplicación solo valida el esquema (`ddl-auto: validate`).

### Posibles mejoras futuras

- Externalizar todas las credenciales y secretos mediante variables de entorno o Vault.
- Añadir migraciones versionadas con Flyway o Liquibase.
- Incorporar Docker Compose para MySQL y la aplicación.
- Añadir paginación y filtros adicionales en los listados administrativos.
- Documentar formalmente los contratos con ejemplos OpenAPI generados desde tests.
- Añadir un endpoint de salud específico para Cloudinary.

---

## Licencia

Este proyecto se distribuye bajo la **GNU General Public License v3.0**. Consulta el archivo [`LICENSE`](LICENSE) para más detalles.
