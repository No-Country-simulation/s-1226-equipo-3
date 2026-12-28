# Startup CRM — Backend

API del CRM multi-tenant. El backend administra autenticación, permisos, reglas de negocio, persistencia y documentación OpenAPI.

## Stack y requisitos

- Java 21 y Spring Boot 4.2.
- Spring MVC, Spring Security, Spring Data JPA / Hibernate y Jakarta Validation.
- PostgreSQL 18, JDBC y Flyway.
- Maven Wrapper (`mvnw.cmd`); Docker Compose para PostgreSQL local.
- JWT, BCrypt y Springdoc OpenAPI / Swagger UI.

## Configuración local

Desde la raíz del repositorio:

```cmd
copy .env.example .env
```

Configurar una clave propia para `DB_PASSWORD` y un `JWT_SECRET` de al menos 32 caracteres. No subir `.env`. Docker Compose carga este archivo; Spring Boot no lo carga automáticamente.

Variables principales:

| Variable | Uso | Predeterminado |
|---|---|---|
| `DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5433/startup_crm_db` |
| `DB_USERNAME` | Usuario PostgreSQL | `startupcrm` |
| `DB_PASSWORD` | Clave de PostgreSQL y Compose | Obligatoria |
| `POSTGRES_DB` | Base en Compose | `startup_crm_db` |
| `POSTGRES_USER` | Usuario en Compose | `startupcrm` |
| `POSTGRES_PORT` | Puerto publicado | `5433` |
| `JWT_SECRET` | Firma de tokens | Configurar localmente |
| `JWT_ACCESS_TTL_MINUTES` | Duración del access token | `60` |
| `JWT_REFRESH_TTL_DAYS` | Duración del refresh token | `30` |
| `FRONTEND_ORIGIN` | Orígenes CORS, separados por coma | `localhost:5173` y `127.0.0.1:5173` |

Spring datasource y Hibernate fuerzan UTC, una zona válida para PostgreSQL. Surefire también fija UTC para que las pruebas no hereden una zona inválida del JVM del host.

### PostgreSQL local

Desde la raíz:

```cmd
docker compose up -d db
docker compose ps
docker compose logs db
```

El puerto local `5433` se conecta al `5432` del contenedor. Compose utiliza un volumen persistente. Para detenerlo conservando los datos:

```cmd
docker compose down
```

No ejecutar `docker compose down -v` si se deben conservar los datos.

### Ejecutar y probar

En CMD, establecer las variables en la misma terminal donde se ejecutará Maven:

```cmd
set "DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db"
set "DB_USERNAME=startupcrm"
set "DB_PASSWORD=TU_CLAVE_LOCAL"
set "JWT_SECRET=TU_SECRETO_LOCAL_DE_AL_MENOS_32_CARACTERES"
cd backend
mvnw.cmd clean test
```

Los tests de integración que inician Spring requieren PostgreSQL accesible, migraciones disponibles y datos de prueba configurados. No ejecutar contra una base con datos que no deban modificarse.

Para iniciar:

```cmd
mvnw.cmd spring-boot:run
```

Servidor: `http://localhost:8080`.

## Endpoints de referencia

### Salud y documentación

- `GET /health`
- `GET /api/v1/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Autenticación

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Público |
| `GET` | `/api/v1/auth/me` | Bearer JWT |
| `POST` | `/api/v1/auth/refresh` | Refresh token |
| `POST` | `/api/v1/auth/logout` | Bearer JWT |

Enviar el access token protegido mediante `Authorization: Bearer <token>`.

### Usuarios

`GET /api/v1/users/directory` está disponible para usuarios autenticados y limita sus resultados al `companyId` del principal. La administración de usuarios requiere rol `ADMIN`:

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/users?page=0&size=20&search=` | Listar y buscar usuarios de la empresa |
| `POST` | `/api/v1/users` | Crear usuario |
| `PATCH` | `/api/v1/users/{id}` | Actualizar rol, nombre o estado |
| `DELETE` | `/api/v1/users/{id}` | Desactivar, no borrar |

No se puede desactivar ni degradar al último administrador activo de una empresa.

## Contactos, funnel y etiquetas

| Módulo | Rutas principales |
|---|---|
| Contactos | `GET/POST /api/v1/contacts`, `GET/PATCH/DELETE /api/v1/contacts/{id}`, `POST /api/v1/contacts/{id}/tags`, `DELETE /api/v1/contacts/{id}/tags/{tagId}` |
| Funnel | `GET/POST /api/v1/funnel-stages`, `PATCH/DELETE /api/v1/funnel-stages/{id}` |
| Etiquetas | `GET/POST /api/v1/tags`, `PATCH/DELETE /api/v1/tags/{id}` |
| Exportación | `GET /api/v1/exports/contacts` |

El listado de contactos acepta filtros `q`, `type`, `stageId`, `tagId`, `assignedTo`, paginación y `sort`. El `companyId` se toma del principal autenticado. `stageId` es el nombre actual del campo y `funnelStageId` se acepta como alias JSON para clientes anteriores.

Solicitud de creación ilustrativa:

```json
{
  "firstName": "Ana",
  "lastName": "Pérez",
  "email": "ana@example.com",
  "phone": "+51987654321",
  "company": "Acme",
  "notes": "Interesada",
  "type": "LEAD",
  "stageId": 1,
  "assignedToUserId": 2,
  "tagIds": [1, 2]
}
```

La etapa, las etiquetas y el usuario responsable se validan contra la empresa del usuario autenticado. La respuesta incluye nombre completo, estado comercial, asignación, etiquetas `{id,name}` y marcas de tiempo. El borrado de contactos es lógico; las asociaciones de etiquetas pueden añadirse de forma idempotente.

## Conversaciones, tareas y métricas

- Conversaciones y mensajes: `/api/v1/conversations` y sus subrutas `/messages`.
- Tareas: `/api/v1/tasks`; resumen en `/api/v1/tasks/summary`, finalización en `/{id}/complete`.
- Recordatorios: `/api/v1/reminders/due` y `/api/v1/reminders/dispatch`.
- Dashboard: `/api/v1/dashboard/summary`, `/funnel`, `/messages-series`, `/agents-performance` y `/export`.
- Vistas guardadas: `/api/v1/saved-views`.

Los proveedores locales mock de WhatsApp y email solo simulan una respuesta aceptada; no realizan envíos externos.

## Errores y contratos

`ApiExceptionHandler` centraliza respuestas RFC 7807. Se contemplan errores de validación/JSON inválido (`400`), falta o invalidez de autenticación (`401`), autorización (`403`), recurso fuera de alcance o inexistente (`404`) y conflictos de datos/reglas (`409`). Los errores de validación pueden incluir los campos que fallaron.

## Multi-tenancy y datos

Las operaciones de contactos, funnel, etiquetas, tareas y usuarios deben acotar las consultas por `companyId` obtenido de la identidad autenticada. Los IDs recibidos del cliente se vuelven a validar dentro de esa empresa; nunca conceden acceso por sí solos.

Los contactos tienen tipo `LEAD` o `CUSTOMER`, una etapa asociada a `funnel_stage_id`, asignación opcional y relación con etiquetas. El DTO usa `stageId`; acepta `funnelStageId` como alias para solicitudes legadas. Las etiquetas se envían mediante `tagIds`.

Las migraciones Flyway se encuentran en `src/main/resources/db/migration/`. No editar una migración aplicada: agregar una nueva migración versionada. Hibernate valida el esquema con `spring.jpa.hibernate.ddl-auto=validate`.

En un perfil distinto de `prod`, el inicializador local puede crear una empresa de demostración, un administrador (`admin@startupcrm.dev` / `Admin123!`), un agente (`agent@startupcrm.dev` / `Agent123!`), etapas y etiquetas, si la base está vacía. Usar esas credenciales solo localmente y nunca en producción.

## Despliegue

El directorio incluye `Dockerfile` para construir el backend como imagen. El despliegue necesita definir por entorno `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `FRONTEND_ORIGIN`; Flyway aplica migraciones al iniciar. Mantener secretos en el gestor de variables del proveedor, no en la imagen ni en `.env` versionado. La configuración de hosting y sus costos deben validarse antes de elegir un proveedor.

## Estructura por módulos

El código de aplicación se organiza bajo `src/main/java/com/startupcrm/backend/`: `auth`, `company`, `contact`, `funnel`, `tag`, `task`, `conversation`, `dashboard`, `export`, `savedview`, `user`, `config` y `common`. Los tests están en `src/test/java`.
