
# Startup CRM - Backend

Backend de Startup CRM, una aplicación web para centralizar contactos, clientes y comunicaciones de equipos comerciales.

El backend proporciona la lógica de negocio, persistencia, validación y servicios necesarios para la gestión comercial de startups y pequeños equipos.

## Stack tecnológico

- Java 21.
- Spring Boot 4.2.0.
- Spring Web MVC.
- Spring Data JPA / Hibernate.
- Jakarta Bean Validation.
- Spring Security.
- PostgreSQL 18.
- Flyway.
- Maven Wrapper.
- Docker.
- Springdoc OpenAPI / Swagger UI.

## Requisitos

- JDK 21, con `JAVA_HOME` configurado.
- Docker Desktop con Docker Compose.
- Git.

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven globalmente.

## Configuración local

Desde la raíz del repositorio, crear el archivo `.env`:

```cmd
copy .env.example .env
```

Editar `.env` y configurar una contraseña local propia.

Ejemplo:

```env
POSTGRES_DB=startup_crm_db
POSTGRES_USER=startupcrm
POSTGRES_PASSWORD=TU_CONTRASEÑA_LOCAL
POSTGRES_PORT=5433

DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db
DB_USERNAME=startupcrm
DB_PASSWORD=TU_CONTRASEÑA_LOCAL
```

No subir el archivo `.env` a GitHub ni compartir credenciales.

### Variables de entorno

| Variable | Descripción | Valor predeterminado |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5433/startup_crm_db` |
| `DB_USERNAME` | Usuario de PostgreSQL | `startupcrm` |
| `DB_PASSWORD` | Contraseña de conexión | Obligatoria |
| `POSTGRES_DB` | Base de datos de Docker | `startup_crm_db` |
| `POSTGRES_USER` | Usuario de Docker | `startupcrm` |
| `POSTGRES_PASSWORD` | Contraseña de Docker | Configurar localmente |
| `POSTGRES_PORT` | Puerto local publicado | `5433` |

**Importante:** Docker Compose lee automáticamente el archivo `.env`, pero Spring Boot no lo carga automáticamente. Las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` deben estar disponibles en la terminal donde se inicia la aplicación.

## PostgreSQL con Docker

Desde la raíz del repositorio:

```cmd
docker compose up -d db
```

Comprobar el estado:

```cmd
docker compose ps
```

Consultar los registros:

```cmd
docker compose logs db
```

La configuración utiliza PostgreSQL 18 y publica el puerto local `5433`, conectado al puerto `5432` del contenedor.

Se utiliza un volumen persistente para conservar los datos de la base.

Para detener los servicios:

```cmd
docker compose down
```

No ejecutar `docker compose down -v` si se desea conservar la información almacenada.

Si se modifica el puerto local, actualizar también `DB_URL`.

## Ejecutar el backend

Desde la raíz del repositorio, establecer las variables en CMD:

```cmd
set "DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db"
set "DB_USERNAME=startupcrm"
set "DB_PASSWORD=TU_CONTRASEÑA_LOCAL"
```

Ingresar al directorio:

```cmd
cd backend
```

Ejecutar las pruebas:

```cmd
mvnw.cmd clean test
```

Iniciar la aplicación:

```cmd
mvnw.cmd spring-boot:run
```

El servidor escucha en:

`http://localhost:8080`

Para detener la aplicación, presionar `Ctrl + C`.

## Health Check

La aplicación incluye un controlador de estado del servicio.

Rutas disponibles:

- `GET http://localhost:8080/health`
- `GET http://localhost:8080/api/v1/health`

## OpenAPI y Swagger UI

Con el backend iniciado:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

La documentación permite consultar los esquemas y contratos publicados por la aplicación.

La disponibilidad de operaciones de negocio depende de la implementación de sus controladores REST. Los DTOs existentes no implican por sí solos que las operaciones HTTP estén disponibles.

## Modelo de datos

El backend utiliza una arquitectura multi-tenant.

Los registros comerciales pertenecen a una empresa identificada mediante `company_id`. Las operaciones deben respetar el contexto de empresa y evitar el acceso a información de otros tenants.

### Entidades principales

- `Company`: empresa o espacio de trabajo.
- `User`: usuario del sistema.
- `FunnelStage`: etapa del embudo comercial.
- `Contact`: contacto comercial.
- `Tag`: etiqueta de clasificación.

### Tipos de contacto

El enum `ContactType` contempla:

- `LEAD`: contacto potencial.
- `CUSTOMER`: cliente.

La conversión de un lead a cliente debe conservar su historial y sus interacciones.

## DTOs de contactos

Los DTOs se encuentran en:

`src/main/java/com/startupcrm/backend/contact/dto/`

### ContactCreateRequest

Representa los datos de entrada para crear un contacto.

Campos principales:

| Campo | Descripción |
|---|---|
| `firstName` | Nombre del contacto. |
| `lastName` | Apellido. |
| `email` | Correo electrónico. |
| `phone` | Teléfono. |
| `company` | Empresa del contacto. |
| `notes` | Observaciones. |
| `type` | Tipo: `LEAD` o `CUSTOMER`. |
| `funnelStageId` | Identificador de la etapa comercial. |
| `tagIds` | Identificadores de etiquetas. |
| `assignedToUserId` | Usuario responsable. |

Ejemplo ilustrativo del contrato:

```json
{
  "firstName": "Maria",
  "lastName": "Lopez",
  "email": "maria@example.com",
  "phone": "+5491112345678",
  "company": "Acme",
  "notes": "Interesada en el producto",
  "type": "LEAD",
  "funnelStageId": 1,
  "tagIds": [1, 2],
  "assignedToUserId": 2
}
```

### ContactUpdateRequest

Representa los datos modificables de un contacto.

Permite actualizar los campos contemplados por el DTO, respetando sus validaciones.

### ContactResponse

Representa los datos de salida del contacto.

Incluye información como:

- Identificador.
- Nombre y apellido.
- Correo electrónico.
- Teléfono.
- Empresa.
- Observaciones.
- Tipo de contacto.
- Etapa comercial.
- Estado comercial.
- Usuario asignado.
- Etiquetas.

Los ejemplos describen contratos de datos Java y no garantizan la existencia de endpoints hasta que sus controladores estén implementados.

## Manejo de errores

El backend incorpora un manejador global de excepciones mediante `ApiExceptionHandler`.

La estructura de respuesta contempla:

```json
{
  "timestamp": "2026-12-26T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/ruta/solicitada",
  "validationErrors": {
    "firstName": "must not be blank"
  }
}
```

Errores contemplados:

- `400 Bad Request`: errores de validación o JSON inválido.
- `404 Not Found`: recurso no encontrado mediante `ResourceNotFoundException`.

La estructura permite centralizar el tratamiento de errores de la API.

## Canales de comunicación

El proyecto contempla una abstracción de proveedores para los canales:

- `EMAIL`.
- `WHATSAPP`.

Los proveedores mock permiten simular respuestas locales sin realizar envíos reales de correos electrónicos ni mensajes de WhatsApp.

Las integraciones externas se incorporarán según las necesidades y decisiones del equipo.

## Migraciones con Flyway

Las migraciones SQL se encuentran en:

`src/main/resources/db/migration/`

La migración inicial es:

`V1__init_schema.sql`

Flyway administra la evolución del esquema de PostgreSQL.

Configuración de Hibernate:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Hibernate valida el esquema existente, pero no crea ni modifica tablas automáticamente.

Reglas importantes:

- No modificar migraciones que ya fueron aplicadas.
- Crear una nueva migración para cada cambio de esquema.
- Utilizar nombres secuenciales, por ejemplo `V2__nombre_del_cambio.sql`.
- Revisar las migraciones antes de integrarlas en una rama compartida.

No eliminar el volumen de PostgreSQL para resolver conflictos de código o migraciones sin revisar previamente el impacto sobre los datos locales.

## Datos de desarrollo

El proyecto incorpora un inicializador de datos locales.

En entornos distintos de producción puede preparar:

- Empresa de demostración.
- Usuario administrador.
- Usuario agente.
- Etapas del embudo comercial.
- Etiquetas de ejemplo.

Las credenciales de demostración deben utilizarse únicamente en entornos locales controlados. Nunca deben utilizarse en producción ni en entornos compartidos.

## Pruebas

Desde la carpeta `backend`:

Ejecutar todas las pruebas:

```cmd
mvnw.cmd clean test
```

Generar el paquete sin ejecutar pruebas:

```cmd
mvnw.cmd -DskipTests package
```

Se recomienda ejecutar las pruebas con PostgreSQL disponible y las variables de conexión configuradas cuando se requiera validar la integración con la base de datos.

## Estructura del backend

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/startupcrm/backend/
│   │   │   ├── channel/
│   │   │   ├── common/
│   │   │   ├── company/
│   │   │   ├── config/
│   │   │   ├── contact/
│   │   │   ├── conversation/
│   │   │   ├── funnel/
│   │   │   ├── metrics/
│   │   │   ├── tag/
│   │   │   ├── task/
│   │   │   └── user/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Control de versiones

El desarrollo se realiza mediante Git y GitHub.

Buenas prácticas:

- Mantener `main` como rama estable.
- Utilizar la rama de integración acordada por el equipo.
- Trabajar en ramas de funcionalidades.
- Evitar cambios directos sobre `main`.
- Crear Pull Requests para integrar modificaciones.
- Revisar los cambios antes de aprobarlos.
- Mantener las migraciones y los contratos del backend coordinados con el frontend.

### Convención de commits

Se recomienda utilizar Conventional Commits:

| Prefijo | Uso |
|---|---|
| `feat` | Nueva funcionalidad. |
| `fix` | Corrección de errores. |
| `docs` | Documentación. |
| `refactor` | Refactorización. |
| `test` | Pruebas. |
| `chore` | Mantenimiento. |

Ejemplos:

```text
feat(backend): add contact management
fix(auth): correct token validation
docs: update backend setup instructions
test(contact): add request validation tests
```

## Estado del backend

La implementación se desarrolla de manera incremental.

La fundación del MVP incorpora:

- Configuración de Spring Boot y PostgreSQL.
- Migraciones con Flyway.
- Entidades base del modelo multi-tenant.
- Entidades de empresa, usuario, contactos, etapas y etiquetas.
- Inicialización de datos locales.
- Configuración de manejo de errores.
- DTOs y validaciones de contactos.
- Controlador de estado del servicio.

Los módulos de autenticación, autorización, gestión completa de contactos, conversaciones, tareas y métricas deben integrarse y validarse progresivamente.

## Repositorio

Proyecto:

https://github.com/No-Country-simulation/s-1226-equipo-3

## Autenticación JWT

Endpoints disponibles:

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/v1/auth/login` | Público |
| GET | `/api/v1/auth/me` | Bearer JWT |
| POST | `/api/v1/auth/refresh` | Público con refresh token |
| POST | `/api/v1/auth/logout` | Bearer JWT |

Variables de configuración:

- `JWT_SECRET`: secreto de al menos 32 caracteres.
- `JWT_ACCESS_TTL_MINUTES`: duración del access token (60 por defecto).
- `JWT_REFRESH_TTL_DAYS`: duración del refresh token (30 por defecto).
- `FRONTEND_ORIGIN`: origen permitido por CORS (`http://localhost:5173` por defecto).

## Datos de desarrollo

En perfiles distintos de `prod`, el seed local puede crear una empresa demo, usuarios de prueba, etapas del funnel y etiquetas.

Credenciales de desarrollo informadas por la implementación:

- Administrador: `admin@startupcrm.dev`
- Agente: `agent@startupcrm.dev`

No utilizar credenciales de desarrollo en entornos compartidos o productivos.

## Migraciones

- Ubicación: `src/main/resources/db/migration`.
- Migraciones administradas mediante Flyway.
- `spring.jpa.hibernate.ddl-auto=validate`.
- No modificar migraciones que ya fueron aplicadas: crear una nueva versión, por ejemplo `V2__...`.
