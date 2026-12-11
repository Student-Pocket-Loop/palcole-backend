# PalCole Backend

API REST para **PalCole**, una plataforma escolar orientada a la comunidad educativa del centro. El backend cubre la gestión de usuarios y roles, un mercadillo de artículos académicos de segunda mano, promociones y descuentos, favoritos, mensajería entre alumnos y reseñas entre comprador y vendedor.

El proyecto está construido con **Java 25** y **Spring Boot 4.1.2** siguiendo una **arquitectura hexagonal** (puertos y adaptadores), con autenticación **JWT**, persistencia en **MySQL 8**, validación de datos, documentación automática con **OpenAPI/Swagger**, subida de imágenes a **Cloudinary** y una batería de más de **740 tests** unitarios y de integración.

---

## Índice

1. [Descripción general](#descripción-general)
2. [Funcionalidades](#funcionalidades)
3. [Stack tecnológico](#stack-tecnológico)
4. [Arquitectura](#arquitectura)
5. [Estructura del proyecto](#estructura-del-proyecto)
6. [Modelo de datos](#modelo-de-datos)
7. [Puesta en marcha](#puesta-en-marcha)
8. [Configuración](#configuración)
9. [Autenticación y autorización](#autenticación-y-autorización)
10. [Endpoints de la API](#endpoints-de-la-api)
11. [Ejemplos de uso](#ejemplos-de-uso)
12. [Manejo de errores](#manejo-de-errores)
13. [Subida de imágenes con Cloudinary](#subida-de-imágenes-con-cloudinary)
14. [Tests y cobertura](#tests-y-cobertura)
15. [Calidad de código](#calidad-de-código)
16. [Observabilidad](#observabilidad)
17. [Colecciones de peticiones HTTP](#colecciones-de-peticiones-http)
18. [Usuarios de ejemplo](#usuarios-de-ejemplo)
19. [Decisiones de diseño y notas](#decisiones-de-diseño-y-notas)
20. [Licencia](#licencia)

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
- Bloqueo temporal tras **3 intentos de login fallidos** (15 minutos).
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
- Favoritos de artículos y promociones por usuario.
- Reseñas vinculadas a transacciones completadas, con valoración y comentario.
- Consulta pública de las reseñas recibidas por un usuario.

### Mensajería y transacciones

- Conversaciones asociadas a un artículo y a un comprador.
- Mensajes dentro de cada conversación con control de participación.
- Transacciones de compraventa con estados (`RESERVADO`, `COMPLETADO`, etc.).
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
| Tests | JUnit 5 + Mockito + MockMvc | — |
| Cobertura | JaCoCo | 0.8.15 |
| Formato | Spotless + Google Java Format | 2.45.0 / 1.28.0 |
| Build | Maven Wrapper (`mvnw`) | — |

---

## Arquitectura

El proyecto sigue el patrón de **arquitectura hexagonal** (también conocida como *ports and adapters*). La idea central es que el dominio no dependa de frameworks ni de detalles de infraestructura, sino de interfaces (puertos) que la infraestructura implementa.

```
                    ┌──────────────────────────────────────────┐
                    │             INFRAESTRUCTURA              │
                    │  REST · JPA · Cloudinary · Seguridad     │
                    └───────────────┬──────────────────────────┘
                                    │ implementa / usa
                    ┌───────────────▼──────────────────────────┐
                    │               APLICACIÓN                 │
                    │      Implementaciones de casos de uso    │
                    └───────────────┬──────────────────────────┘
                                    │ implementa
                    ┌───────────────▼──────────────────────────┐
                    │                 DOMINIO                  │
                    │  Modelos · Puertos · Excepciones         │
                    │  (sin dependencias de Spring/JPA)        │
                    └───────────────▲──────────────────────────┘
                                    │ usa
                    ┌───────────────┴──────────────────────────┐
                    │          ADAPTADORES DE SALIDA           │
                    │  *StorageImpl · Converters · Repositorios │
                    └──────────────────────────────────────────┘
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

```
Cliente HTTP
   │
   ▼
JwtAuthenticationFilter  ──► valida el token y carga authorities
   │
   ▼
Controller (@PreAuthorize, @Valid)  ──► DTO de entrada
   │
   ▼
UseCase (application)  ──► lógica de caso de uso
   │
   ▼
Outbound Port (domain)  ──► contrato
   │
   ▼
*StorageImpl (infrastructure)  ──► repositorio JPA / Cloudinary
   │
   ▼
Converter de salida  ──► modelo de dominio  ──► DTO de respuesta
```

### Ventajas de este diseño

- **Testabilidad**: los casos de uso se prueban con mocks de los puertos de salida.
- **Aislamiento del dominio**: cambiar MySQL, Cloudinary o el framework web no afecta a las reglas de negocio.
- **Separación de responsabilidades**: controladores delgados, lógica en casos de uso, persistencia en adaptadores.
- **Evolución controlada**: nuevas implementaciones de un puerto no obligan a modificar el resto del sistema.

---

## Estructura del proyecto

```
palcole-backend/
├── pom.xml
├── mvnw / mvnw.cmd
├── request.http                 # Peticiones de ejemplo (camino feliz)
├── requestexception.http        # Peticiones que provocan errores controlados
├── src/
│   ├── main/
│   │   ├── java/org/vedruna/palcole/
│   │   │   ├── PalcoleApplication.java
│   │   │   ├── application/         # Casos de uso (implementaciones)
│   │   │   ├── config/              # Beans, seguridad, CORS, OpenAPI, caché
│   │   │   ├── controller/          # Auth, main, DTOs y converters de auth
│   │   │   ├── domain/
│   │   │   │   ├── exception/       # Excepciones de negocio
│   │   │   │   ├── model/           # Entidades de dominio
│   │   │   │   ├── modelutils/      # Paginación y criterios de búsqueda
│   │   │   │   └── ports/
│   │   │   │       ├── inbound/     # Interfaces de casos de uso
│   │   │   │       └── outbound/    # Interfaces de almacenamiento
│   │   │   ├── filter/              # JwtAuthenticationFilter
│   │   │   ├── infrastructure/
│   │   │   │   ├── adapters/
│   │   │   │   │   ├── inbound/
│   │   │   │   │   │   ├── rest/        # Controladores REST
│   │   │   │   │   │   ├── converter/   # MapStruct de entrada
│   │   │   │   │   │   └── dto/         # DTOs de petición/respuesta
│   │   │   │   │   ├── outbound/
│   │   │   │   │   │   ├── converter/   # MapStruct de salida
│   │   │   │   │   │   └── storage/     # Cloudinary y entidades/repos JPA
│   │   │   │   │   └── util/            # Utilidades de paginación
│   │   │   │   └── *StorageImpl.java    # Implementaciones de puertos de salida
│   │   │   ├── persistance/         # Entidades y repositorios JPA principales
│   │   │   └── service/             # Servicios de autenticación y JWT
│   │   └── resources/
│   │       ├── application.yaml
│   │       └── db/mysql/
│   │           ├── schema.sql       # Creación del esquema
│   │           └── data.sql         # Datos de demostración
│   └── test/java/org/vedruna/palcole/   # Tests espejo de la estructura principal
└── target/
    ├── site/jacoco/                 # Informe de cobertura
    └── surefire-reports/            # Resultados de los tests
```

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
| `reviews` | Reseñas asociadas a una transacción. |
| `favorite_items` | Artículos favoritos por usuario. |
| `favorite_promotions` | Promociones favoritas por usuario. |
| `conversations` | Conversaciones asociadas a un artículo y un comprador. |
| `messages` | Mensajes de cada conversación. |

### Relaciones principales

- Un `user` tiene un `role` (`users.roles_role_id → roles.role_id`).
- Un `academic_item` pertenece a un `user` (estudiante) y a una `category`.
- Un `academic_item` tiene muchas `academic_item_images`.
- Una `marketplace_transaction` referencia un artículo, un comprador y un vendedor.
- Una `review` pertenece a una transacción, un reseñador y un reseñado.
- `favorite_items` y `favorite_promotions` son tablas puente con clave primaria compuesta.
- Una `conversation` referencia un artículo y un comprador; un `message` referencia una conversación y un emisor.

### Roles iniciales

| ID | Nombre |
| --- | --- |
| 1 | `ADMIN` |
| 2 | `USER` |

---

## Puesta en marcha

### Requisitos

- **JDK 25** instalado y configurado (`JAVA_HOME`).
- **MySQL 8** en ejecución en `localhost:3306`.
- No es necesario tener Maven instalado: el proyecto incluye el **Maven Wrapper**.
- Una cuenta de **Cloudinary** (opcional, solo si se van a subir imágenes).

### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd palcole-backend
```

### 2. Crear la base de datos

El script `schema.sql` **elimina y recrea** la base de datos `palcole`, por lo que hay que ejecutarlo con cuidado en entornos con datos reales.

```bash
mysql -u root -p < src/main/resources/db/mysql/schema.sql
mysql -u root -p < src/main/resources/db/mysql/data.sql
```

- `schema.sql`: crea la base de datos y todas las tablas.
- `data.sql`: inserta roles, usuarios, categorías, promociones, artículos, imágenes, transacciones, reseñas, favoritos, conversaciones y mensajes de ejemplo.

> La aplicación usa `spring.jpa.hibernate.ddl-auto: validate`, por lo que **no crea ni modifica tablas automáticamente**. El esquema debe existir antes de arrancar.

### 3. Configurar la conexión y las variables

Edita `src/main/resources/application.yaml` si tu MySQL usa otras credenciales:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/palcole?createDatabaseIfNotExist=true
    username: <tu_usuario>
    password: <tu_contraseña>
```

Para Cloudinary, define la variable de entorno con la URL completa del dashboard:

```bash
# Linux / macOS
export CLOUDINARY_URL="cloudinary://<api_key>:<api_secret>@<cloud_name>"

# Windows PowerShell
$env:CLOUDINARY_URL = "cloudinary://<api_key>:<api_secret>@<cloud_name>"
```

Si no se configura Cloudinary, los endpoints que suben imágenes a Cloudinary fallarán, pero el resto de la aplicación funcionará con normalidad.

### 4. Arrancar la aplicación

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

También se puede empaquetar y ejecutar el JAR:

```bash
.\mvnw.cmd clean package
java -jar target/palcole-0.0.1-SNAPSHOT.jar
```

### 5. Comprobar que funciona

| Recurso | URL |
| --- | --- |
| API base | <http://localhost:8080/api/v1> |
| Swagger UI | <http://localhost:8080/swagger-ui/index.html> |
| OpenAPI JSON | <http://localhost:8080/v3/api-docs> |
| Health check | <http://localhost:8080/actuator/health> |

---

## Configuración

La configuración principal vive en `src/main/resources/application.yaml`.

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
| `management.endpoints.web.exposure.include` | `*` | Expone todos los endpoints de Actuator. |

> **Seguridad:** las claves JWT están incluidas en el repositorio como valores por defecto. En un entorno real deben sustituirse por variables de entorno o un gestor de secretos. No reutilices estas claves en producción.

---

## Autenticación y autorización

### Flujo de autenticación

1. El cliente se registra en `POST /api/v1/auth/register` o inicia sesión en `POST /api/v1/auth/login`.
2. El backend valida las credenciales con Spring Security y el `AuthenticationManager`.
3. Si son correctas, devuelve un **Access Token** y un **Refresh Token**.
4. El cliente envía el Access Token en cada petición protegida:

   ```http
   Authorization: Bearer <access_token>
   ```

5. Cuando el Access Token caduca, se solicita uno nuevo con `POST /api/v1/auth/refresh` enviando el Refresh Token.
6. `GET /api/v1/auth/me` devuelve los datos del usuario autenticado.

### Tokens

| Token | Duración por defecto | Uso |
| --- | --- | --- |
| Access Token | 1 hora (`3600000` ms) | Autoriza las peticiones a la API. |
| Refresh Token | 7 días (`604800000` ms) | Obtiene nuevos Access Tokens. |

> El valor `auth.access-token-expiration` está expresado en **milisegundos** (`3600000` ms = 1 hora; la respuesta de login devuelve `expiresIn` en segundos: `3600000`). Ajusta este valor según las necesidades del entorno antes de desplegar.

Los tokens se firman con **HMAC-SHA** usando claves Base64 independientes. El filtro `JwtAuthenticationFilter` valida la firma y la expiración, carga los `UserDetails` y establece la autenticación en el `SecurityContextHolder` con las authorities del usuario.

### Roles y permisos

| Rol | Descripción |
| --- | --- |
| `ADMIN` | Acceso completo: usuarios, roles, categorías, promociones, consultas administrativas, etc. |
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
- **Intentos de login:** tras 3 fallos, la cuenta se bloquea temporalmente 15 minutos (caché Caffeine).
- **Hash de contraseña:** no se serializa en `UserDTO` gracias a `@JsonIgnore`.
- **Contraseñas:** se almacenan con `BCryptPasswordEncoder`.
- **CORS:** el origen global permite `http://localhost:4321` (Astro) y `http://localhost:5173` (Vite/React).

> **Nota:** varios controladores declaran adicionalmente `@CrossOrigin(origins = "http://localhost:4321")`. Si se conecta un frontend en otro puerto (por ejemplo, `5173`), esas anotaciones deben revisarse para que el navegador no bloquee las peticiones.

### Endpoints públicos

No requieren token:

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

Todas las rutas están bajo el prefijo `/api/v1`. La columna **Acceso** indica el requisito mínimo.

### Autenticación (`/auth`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Registra un usuario con rol `USER`. | Público |
| `POST` | `/auth/login` | Inicia sesión y devuelve los tokens. | Público |
| `POST` | `/auth/refresh` | Renueva el Access Token. | Público |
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
| `GET` | `/users/{userId}` | Consulta un usuario por ID. | `ADMIN` |
| `PUT` | `/users/{userId}` | Actualiza el perfil propio (`username`, `email`, `password` opcional). | `ADMIN` o el propio usuario |
| `PUT` | `/users/{userId}/admin` | Actualización administrativa completa (rol, centro, estado, contraseña opcional). | `ADMIN` |
| `DELETE` | `/users/{userId}` | Elimina un usuario. | `ADMIN` o el propio usuario |
| `PUT` | `/users/me/password` | Cambia la contraseña del usuario autenticado. | Autenticado |
| `GET` | `/users/public/{userId}` | Perfil público de un usuario. | Público |

### Roles (`/roles`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/roles/` | Lista todos los roles. | `ADMIN` |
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
| `GET` | `/academic-items/explore` | Artículos disponibles, excluyendo los del usuario autenticado. | Público / Autenticado |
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
| `GET` | `/conversations/{conversationId}` | Consulta una conversación. | Participante o `ADMIN` |
| `DELETE` | `/conversations/{conversationId}` | Elimina una conversación. | Participante o `ADMIN` |

### Mensajes (`/messages`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/messages/` | Lista todos los mensajes. | `ADMIN` |
| `POST` | `/messages/` | Envía un mensaje. | Participante o `ADMIN` |
| `GET` | `/messages/{messageId}` | Consulta un mensaje. | Participante o `ADMIN` |
| `PUT` | `/messages/{messageId}` | Edita un mensaje. | Emisor o `ADMIN` |
| `DELETE` | `/messages/{messageId}` | Elimina un mensaje. | Emisor o `ADMIN` |

### Transacciones (`/marketplace-transactions`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/marketplace-transactions/` | Lista todas las transacciones. | `ADMIN` |
| `POST` | `/marketplace-transactions/` | Crea una transacción. | `ADMIN` |
| `POST` | `/marketplace-transactions/items/{itemId}/reserve` | Reserva un artículo. | Autenticado |
| `GET` | `/marketplace-transactions/mine` | Transacciones del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/me/purchases` | Compras del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/me/sales` | Ventas del usuario. | Autenticado |
| `GET` | `/marketplace-transactions/{transactionId}` | Consulta una transacción. | Participante o `ADMIN` |
| `DELETE` | `/marketplace-transactions/{transactionId}` | Elimina una transacción. | `ADMIN` |
| `POST` | `/marketplace-transactions/{transactionId}/complete` | Completa una transacción. | Participante o `ADMIN` |
| `POST` | `/marketplace-transactions/{transactionId}/cancel` | Cancela una transacción. | Participante o `ADMIN` |

### Favoritos

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/favorite-items/` | Lista todos los artículos favoritos. | `ADMIN` |
| `POST` | `/favorite-items/` | Marca un artículo como favorito. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-items/{userId}/{itemId}` | Consulta un favorito. | `ADMIN` o el propio usuario |
| `DELETE` | `/favorite-items/{userId}/{itemId}` | Elimina un favorito. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-promotions/` | Lista todas las promociones favoritas. | `ADMIN` |
| `POST` | `/favorite-promotions/` | Marca una promoción como favorita. | `ADMIN` o el propio usuario |
| `GET` | `/favorite-promotions/{userId}/{promotionId}` | Consulta un favorito. | `ADMIN` o el propio usuario |
| `DELETE` | `/favorite-promotions/{userId}/{promotionId}` | Elimina un favorito. | `ADMIN` o el propio usuario |

### Reseñas (`/reviews`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/reviews/` | Lista todas las reseñas. | `ADMIN` |
| `POST` | `/reviews/` | Crea una reseña. | Autenticado |
| `GET` | `/reviews/users/{revieweeId}` | Reseñas recibidas por un usuario. | Público |
| `GET` | `/reviews/{reviewId}` | Consulta una reseña. | `ADMIN` |
| `DELETE` | `/reviews/{reviewId}` | Elimina una reseña. | `ADMIN` |

### Paginación y filtros

Los endpoints que devuelven listas paginadas aceptan los parámetros estándar de Spring Data:

| Parámetro | Ejemplo | Descripción |
| --- | --- | --- |
| `page` | `0` | Número de página (base 0). |
| `size` | `10` | Tamaño de página. |
| `sort` | `username,asc` | Campo y dirección de ordenación. |

`/academic-items/explore` acepta además filtros de búsqueda como categoría, rango de precio y estado de venta.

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

Respuesta (resumida):

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 3600,
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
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

```bash
curl -X PUT http://localhost:8080/api/v1/users/2/admin \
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

La contraseña es opcional: si se omite, se conserva la actual. La fecha de creación y las fechas de expiración no se modifican.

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

---

## Manejo de errores

La API devuelve errores siguiendo el estándar **Problem Details for HTTP APIs** (`ProblemDetail`), de modo que todas las respuestas de error tienen una estructura homogénea:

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
| `401 Unauthorized` | No autenticado o credenciales incorrectas. | Token ausente, expirado o inválido. |
| `403 Forbidden` | Autenticado pero sin permisos. | Un `USER` intentando acceder a rutas `ADMIN`. |
| `404 Not Found` | Recurso inexistente. | Usuario, artículo, rol o categoría inexistente. |
| `409 Conflict` | Conflicto de negocio o integridad. | Email duplicado, borrado del último administrador. |
| `429 Too Many Requests` | Demasiados intentos de login. | 3 fallos consecutivos. |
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
- Los límites de subida son **10 MB por archivo** y **55 MB por petición**.
- Si Cloudinary no está configurado, los endpoints de subida devuelven un error controlado, pero el resto de la API sigue funcionando.
- Al eliminar un artículo se eliminan también sus imágenes.

---

## Tests y cobertura

El proyecto cuenta con **119 clases de test** y más de **740 métodos de prueba** que cubren dominio, aplicación, infraestructura, seguridad y controladores.

### Ejecutar los tests

```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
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
- **Filtro JWT:** autenticación, tokens inválidos y usuarios inexistentes.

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

Spring Boot Actuator está habilitado y expone todos sus endpoints:

| Endpoint | Descripción |
| --- | --- |
| `/actuator/health` | Estado de la aplicación y detalles de salud. |
| `/actuator/metrics` | Métricas de la JVM y de la aplicación. |
| `/actuator/prometheus` | Métricas en formato Prometheus. |
| `/actuator/info` | Información de la aplicación. |
| `/actuator` | Índice de endpoints disponibles. |

La configuración incluye percentiles HTTP, exportación a Prometheus y trazas hacia Zipkin (`http://localhost:9411/api/v2/spans`). Zipkin es opcional: si no hay un colector levantado, la aplicación sigue funcionando sin trazas.

---

## Colecciones de peticiones HTTP

El repositorio incluye dos archivos compatibles con el **REST Client de IntelliJ/VS Code**:

| Archivo | Contenido |
| --- | --- |
| `request.http` | Flujo feliz: login, consultas, altas, actualizaciones y borrados. |
| `requestexception.http` | Casos de error controlados: `400`, `401`, `403`, `404`, `409`, `429`, `500`. |

Ambos usan variables como `{{baseUrl}}`, `{{loginAdmin.response.body.$.access_token}}` y `{{loginUser.response.body.$.access_token}}`, por lo que basta ejecutar primero los bloques de login para reutilizar los tokens.

---

## Usuarios de ejemplo

Los datos de `data.sql` incluyen tres cuentas listas para probar (las contraseñas de prueba se definen en el propio script):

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
- **Caché de intentos de login:** Caffeine con expiración de 15 minutos y un máximo de 500 entradas.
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
