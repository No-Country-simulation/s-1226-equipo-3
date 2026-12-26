# Startup CRM – Backend

Backend de Startup CRM, una aplicación web para centralizar contactos, clientes y comunicaciones de equipos comerciales.

## Stack

- Java 21
- Spring Boot 4.2
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway
- Maven
- Docker (PostgreSQL local e imagen del backend para Render)

## Requisitos

- JDK 21 (`JAVA_HOME` apuntando al JDK 21).
- Docker Desktop o una instancia local de PostgreSQL.
- Git.

## Base de datos

Desde la raíz del repositorio:

```bash
docker compose up -d
```

La configuración levanta PostgreSQL 18 en el puerto `5433` y crea el volumen persistente `postgres_data`.

Variables del archivo `.env` (copiar desde `.env.example`):

```env
POSTGRES_DB=startup_crm_db
POSTGRES_USER=startupcrm
DB_PASSWORD=CAMBIAR_POR_UNA_CLAVE_PROPIA
POSTGRES_PORT=5433
```

Para detener la base sin borrar datos:

```bash
docker compose down
```

Para reiniciar desde cero (borra el volumen y vuelve a aplicar Flyway):

```bash
docker compose down -v
docker compose up -d
```

## Configuración local

El backend lee:

- `DB_URL`: por defecto `jdbc:postgresql://localhost:5433/startup_crm_db`.
- `DB_USERNAME`: por defecto `startupcrm`.
- `DB_PASSWORD`: obligatoria.

Spring Boot no carga `.env` automáticamente. En PowerShell:

```powershell
$env:DB_PASSWORD='TU_CLAVE_LOCAL'
```

En CMD:

```cmd
set DB_PASSWORD=TU_CLAVE_LOCAL
```

## Ejecutar el backend

```cmd
cd backend
mvnw.cmd spring-boot:run
```

El servidor queda en `http://localhost:8080`.

Health:

- `GET http://localhost:8080/health`
- `GET http://localhost:8080/api/v1/health`

Documentación API:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Autenticación

Endpoints:

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Público |
| `GET` | `/api/v1/auth/me` | Bearer JWT |
| `POST` | `/api/v1/auth/refresh` | Público con refresh token |
| `POST` | `/api/v1/auth/logout` | Bearer JWT |

Ejemplo de login:

```powershell
$body = @{ email = 'admin@startupcrm.dev'; password = 'Admin123!' } | ConvertTo-Json
$response = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/v1/auth/login' -ContentType 'application/json' -Body $body
$response.accessToken
```

Variables:

- `JWT_SECRET`: mínimo 32 caracteres.
- `JWT_ACCESS_TTL_MINUTES`: 60 por defecto.
- `JWT_REFRESH_TTL_DAYS`: 30 por defecto.
- `FRONTEND_ORIGIN`: origen permitido por CORS (default `http://localhost:5173`).

## Usuarios

Solo `ADMIN`:

| Método | Ruta |
|---|---|
| `GET` | `/api/v1/users?page=0&size=20&search=` |
| `POST` | `/api/v1/users` |
| `PATCH` | `/api/v1/users/{id}` |
| `DELETE` | `/api/v1/users/{id}` (desactiva, no borra) |

`POST`:

```json
{"email":"agent@startupcrm.dev","fullName":"Sam Agente","password":"Agent123!","role":"AGENT"}
```

`PATCH`:

```json
{"fullName":"Sam Agente","role":"AGENT","active":true}
```

`UserResponse`: `{id,email,fullName,role,active,createdAt,updatedAt}`.

Reglas: `company_id` sale del token, `404` para usuarios de otra empresa, `409` para email duplicado o para dejar la empresa sin administrador activo.

## Etapas del funnel

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/funnel-stages` | `ADMIN` y `AGENT` |
| `POST` | `/api/v1/funnel-stages` | `ADMIN` |
| `PATCH` | `/api/v1/funnel-stages/{id}` | `ADMIN` |
| `DELETE` | `/api/v1/funnel-stages/{id}` | `ADMIN` |

`POST`:

```json
{"name":"Calificado","position":6,"isWon":false,"isLost":false}
```

`isWon` e `isLost` son opcionales (default `false`) y no pueden ser ambos `true`. `FunnelStageResponse`: `{id,name,position,isWon,isLost,isActive,createdAt,updatedAt}`.

Reglas: `GET` devuelve las etapas de la empresa ordenadas por `position`. `name` y `position` son únicos por empresa (`409`). Si una etapa tiene contactos, desactivarla (`isActive: false`) o eliminarla exige `?moveContactsToStageId=<id>` apuntando a otra etapa activa de la misma empresa; si no se indica, responde `409`. Los contactos se reasignan en la misma transacción.

## Etiquetas

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/tags?q=&page=0&size=20` | `ADMIN` y `AGENT` |
| `POST` | `/api/v1/tags` | `ADMIN` |
| `PATCH` | `/api/v1/tags/{id}` | `ADMIN` |
| `DELETE` | `/api/v1/tags/{id}` | `ADMIN` |

`POST`:

```json
{"name":"Urgente","color":"#00FFAA"}
```

`color` es opcional (default `#2563EB`) y debe ser hexadecimal `#RRGGBB`. `TagResponse`: `{id,name,color,createdAt,updatedAt}`. El listado usa `PageResponse` ordenado por `name`, filtra por `q` (parcial, sin distinguir mayúsculas) y `name` es único por empresa (`409`). `DELETE` elimina también las asociaciones `contact_tags`.

## Contactos

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/contacts?q=&type=&stageId=&tagId=&assignedTo=&page=0&size=20&sort=createdAt,desc` | `ADMIN` y `AGENT` |
| `POST` | `/api/v1/contacts` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/contacts/{id}` | `ADMIN` y `AGENT` |
| `PATCH` | `/api/v1/contacts/{id}` | `ADMIN` y `AGENT` |
| `DELETE` | `/api/v1/contacts/{id}` | `ADMIN` |
| `POST` | `/api/v1/contacts/{id}/tags` | `ADMIN` y `AGENT` |
| `DELETE` | `/api/v1/contacts/{id}/tags/{tagId}` | `ADMIN` y `AGENT` |

`POST`:

```json
{
  "firstName":"Ana",
  "lastName":"Pérez",
  "email":"ana@example.com",
  "phone":"+51987654321",
  "company":"Acme",
  "notes":"Interesada",
  "type":"LEAD",
  "stageId":1,
  "assignedToUserId":2,
  "tagIds":[1,2]
}
```

`type`: `LEAD` o `CUSTOMER` (default `LEAD`). `stageId` es obligatorio y debe ser una etapa activa de la empresa. `tagIds` es una lista de IDs de etiquetas de la empresa (se ignoran duplicados). `ContactResponse`: `{id,firstName,lastName,fullName,email,phone,company,notes,type,stageId,commercialStatus,assignedToUserId,tags,createdAt,updatedAt}`, donde `fullName` se calcula y `commercialStatus` es el nombre de la etapa; `tags` es una lista de `{id,name}`.

`PATCH` actualiza solo los campos presentes; `tagIds` reemplaza todas las etiquetas del contacto. `DELETE` es borrado lógico (`deleted_at`), por lo que el email y el teléfono quedan libres para reutilizarse en la empresa.

BE-12 permite añadir etiquetas sin duplicarlas: `POST /api/v1/contacts/{id}/tags` con `{"tagIds":[1,2]}` devuelve el contacto actualizado. `DELETE /api/v1/contacts/{id}/tags/{tagId}` quita una asociación y devuelve `204`. Contacto, etiquetas y usuario asignado siempre se validan dentro de la empresa del contexto JWT.

Filtros combinables en `GET`: `q` (coincidencia parcial sobre nombre, apellido, email, teléfono o empresa), `type`, `stageId`, `tagId`, `assignedTo`. `sort` acepta `id`, `createdAt`, `updatedAt`, `firstName`, `lastName`, `email`, `lastInteractionAt` con `,asc` o `,desc` (default `createdAt,desc`). Reglas: `company_id` siempre sale del token y los recursos de otra empresa devuelven `404`; email duplicado, teléfono duplicado o etapa inactiva devuelven `409`; campos inválidos devuelven `400` con `ProblemResponse` RFC 7807.

## Datos de desarrollo

Con cualquier perfil distinto de `prod`, al arrancar se crea (si la base está vacía):

- Empresa: `Empresa Demo`.
- Usuario administrador: `admin@startupcrm.dev` / `Admin123!`.
- Usuario agente: `agent@startupcrm.dev` / `Agent123!`.
- Etapas del funnel: Nuevo, Contactado, En negociación, Ganado, Perdido.
- Etiquetas: Prioridad, Demo agendada, Inbound, Renovación.

Cambiar estas credenciales en cualquier entorno compartido.

## Migraciones

- Ubicación: `src/main/resources/db/migration`.
- Versión inicial: `V1__init_schema.sql` (esquema multi-tenant mínimo, en inglés).
- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate no crea ni modifica tablas.
- `spring.flyway.baseline-on-migrate=false`.
- No editar una migración ya aplicada: crear `V2__...`.
- Si se aplicó una migración local y se reescribe, reiniciar el volumen con `docker compose down -v`.

## Pruebas

Con la base de datos levantada y las variables configuradas:

```cmd
cd backend
mvnw.cmd test
```

Las pruebas integran el contexto de Spring, aplican Flyway y validan el mapeo de entidades contra PostgreSQL. Usar una base de datos de test separada si se quiere evitar el seed en la base de desarrollo.

## Despliegue en Render con Docker

El backend incluye [`backend/Dockerfile`](Dockerfile) (build multi-stage con Java 21 y Maven Wrapper) para desplegarlo como **Web Service con Docker** en [Render](https://render.com/). Flyway aplica las migraciones al arrancar, sin comandos manuales.

### 1. Base de datos

- En el Dashboard de Render: *New* → *Postgres* (o usar una instancia externa como Supabase/Neon accesible por TCP).
- Copiar la **Internal Database URL** (misma región que el Web Service; para una BD externa usar la URL pública con SSL), el usuario y la contraseña.
- La aplicación espera la URL con prefijo `jdbc:`, por ejemplo `jdbc:postgresql://usuario:clave@host:5432/bd?sslmode=require`.

### 2. Web Service (Docker)

1. *New* → *Web Service* → conectar el repositorio `No-Country-simulation/s-1226-equipo-3`.
2. Configurar:

   | Campo | Valor |
   |---|---|
   | Name | `startup-crm-backend` |
   | Language | `Docker` |
   | Branch | `develop` (o `main` una vez mergeado) |
   | Dockerfile Path | `backend/Dockerfile` |
   | Root Directory | vacío (contexto de build = raíz del repo, respeta `.dockerignore`) |
   | Health Check Path | `/health` |
   | Compute Plan | `Free` (0.1 CPU / 512 MB) para pruebas; plan pago para producción |

3. En *Environment*, agregar:

   | Variable | Valor |
   |---|---|
   | `DB_URL` | `jdbc:` + Internal Database URL de Render (con `?sslmode=require`) |
   | `DB_USERNAME` | Usuario de PostgreSQL |
   | `DB_PASSWORD` | Contraseña de PostgreSQL (obligatoria) |
   | `JWT_SECRET` | Secreto aleatorio de mínimo 32 caracteres (ej. `openssl rand -hex 32`) |
   | `FRONTEND_ORIGIN` | URL pública del frontend, ej. `https://startup-crm-frontend.onrender.com` |
   | `JWT_ACCESS_TTL_MINUTES` | Opcional, `60` por defecto |
   | `JWT_REFRESH_TTL_DAYS` | Opcional, `30` por defecto |
   | `SPRING_PROFILES_ACTIVE` | `prod` (configurar después del arranque inicial, ver paso 4) |

Render asigna automáticamente la variable `PORT`; el `ENTRYPOINT` del Dockerfile inicia la aplicación en `${PORT:-8080}` y Render provee HTTPS público en `https://<servicio>.onrender.com`. No subir `.env` al repositorio: los valores se cargan como secretos en el Dashboard y se inyectan en runtime, no en la imagen.

### 3. Verificación

- `GET https://<servicio>.onrender.com/health` → `{"status":"ok","service":"startup-crm-backend"}`.
- `GET https://<servicio>.onrender.com/v3/api-docs` y `/swagger-ui.html`.
- `POST https://<servicio>.onrender.com/api/v1/auth/login` con el usuario administrador.
- En *Logs*, confirmar que `flyway` aplicó `V1__init_schema.sql` sin errores.

### 4. Usuario administrador y perfil `prod`

`LocalDataSeeder` corre solo con perfil distinto de `prod` **y solo si la tabla `company` está vacía**. Para no exponer credenciales de demo:

1. Primer despliegue sin `SPRING_PROFILES_ACTIVE`: se crea `Empresa Demo`, `admin@startupcrm.dev` / `Admin123!` y `agent@startupcrm.dev` / `Agent123!`.
2. Ingresar como admin y crear los usuarios reales con `POST /api/v1/users`, o reemplazar el hash BCrypt del admin directamente en PostgreSQL; desactivar los usuarios de demo.
3. Agregar `SPRING_PROFILES_ACTIVE=prod` y redesplegar para deshabilitar el seeder de forma definitiva.

Si el primer arranque se hace directamente con `SPRING_PROFILES_ACTIVE=prod` sobre una base vacía, no habrá ningún usuario: hay que aprovisionar la empresa y el primer `ADMIN` manualmente (por SQL con hash BCrypt o una nueva migración).

### 5. Consideraciones

- `docker-compose.yml` en la raíz levanta únicamente PostgreSQL para desarrollo local: **no** es el servicio que se despliega en Render.
- El plan `Free` de Render suspende el Web Service tras 15 minutos sin tráfico (la primera petición siguiente tarda ~1 minuto en responder) y la base PostgreSQL gratuita expira a los 30 días. Para un entorno estable, usar plan pago o una base externa.
- Los cambios de esquema se agregan como nuevas migraciones `V2__...` en `src/main/resources/db/migration`; Flyway las ejecuta al reiniciar el servicio. No editar migraciones ya aplicadas.

## Tareas (extendido - diseño inicial)

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/tasks?status=&assignedTo=&contactId=&origin=&overdue=&dueFrom=&dueTo=&q=&page=&size=` | `ADMIN` y `AGENT` |
| `POST` | `/api/v1/tasks` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/tasks/{id}` | `ADMIN` y `AGENT` |
| `PATCH` | `/api/v1/tasks/{id}` | `ADMIN` y `AGENT` |
| `PATCH` | `/api/v1/tasks/{id}/complete` | `ADMIN` y `AGENT` |
| `DELETE` | `/api/v1/tasks/{id}` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/tasks/summary` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/reminders/due` | `ADMIN` y `AGENT` |

`POST /api/v1/tasks` acepta ahora `suggestedChannel` (`WHATSAPP`/`EMAIL`), `origin` (`MANUAL`/`AUTO`) y `ruleKey`. `origin=AUTO` con `ruleKey` se usa para tareas generadas por reglas del sistema.

`TaskResponse` incluye ahora: `contactName`, `contactCompany`, `contactType`, `contactStageName`, `assignedToName`, `suggestedChannel`, `origin`, `ruleKey`, `overdue` (calculado), `hasConversation`.

## Directorio de usuarios

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/users/directory` | `ADMIN` y `AGENT` |

Devuelve `{id, fullName, email, role, active}` de todos los usuarios activos de la empresa del token. Usado por el modal de recordatorio para asignar responsable sin exponer emails ni datos sensibles del endpoint de administración.

## Dashboard (extendido - diseño inicial)

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/dashboard/summary` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/dashboard/funnel` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/dashboard/messages-series?from&to&agentId&channel` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/dashboard/agents-performance?from&to&channel` | `ADMIN` y `AGENT` |
| `GET` | `/api/v1/dashboard/export?format=csv` | `ADMIN` y `AGENT` |

`DashboardSummary` incluye ahora: `messagesWhatsappSent`, `messagesWhatsappReceived`, `messagesEmailSent`, `messagesEmailReceived`, `firstResponseMinutes`, `slaTargetMinutes`, `conversionRate`, `onTimeTasksRate`.

- `messages-series`: buckets diarios con 4 series (WA Env., WA Rec., Correo Env., Correo Rec.).
- `agents-performance`: una fila por usuario activo con contactos asignados, mensajes enviados, tasa de respuesta, tareas a tiempo.
- `export`: descarga CSV con las métricas del resumen.

## Migraciones

- Ubicación: `src/main/resources/db/migration`.
- Versión inicial: `V1__init_schema.sql` (no editar).
- `V2__design_alignment.sql`: añade columnas `suggested_channel`, `origin`, `rule_key` a `tasks`, y `kind` a `messages` (preparado para nota interna, fase 2). Aditiva, nunca modifica `V1`.

## Contrato de canales (mocks locales)

`ChannelProvider` abstrae el envío de mensajes con `ChannelType.EMAIL` y `ChannelType.WHATSAPP`. Las implementaciones `EmailMockChannelProvider` y `WhatsAppMockChannelProvider` devuelven `ProviderStatus.ACCEPTED` con un `providerMessageId` con prefijo `mock-`; **no envían** correos ni mensajes reales. `ProviderResponse.rejected(...)` permite representar un rechazo con su motivo. Todavía no hay endpoints ni persistencia para conversaciones o mensajes.

## Estructura

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/startupcrm/backend/
│   │   │   ├── auth/         # JWT, seguridad y endpoints de auth
│   │   │   ├── channel/      # ChannelProvider y mocks de Email/WhatsApp
│   │   │   ├── common/       # BaseEntity, health, TraceId, errores
│   │   │   ├── company/      # Company
│   │   │   ├── config/       # Beans, OpenAPI y seed local
│   │   │   ├── contact/      # Contact, ContactTag, repositorios, servicio, controlador y DTOs
│   │   │   ├── funnel/       # FunnelStage, repositorio, servicio, controlador y DTOs
│   │   │   ├── tag/          # Tag, repositorio, servicio, controlador y DTOs
│   │   │   ├── task/         # Task, TaskOrigin, DTOs, servicio, controlador
│   │   │   ├── dashboard/    # DashboardService, DashboardSummary, DTOs de métricas extendidas
│   │   │   └── user/         # User, UserRole, UserRepository, directorio de usuarios
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Estado del desarrollo

Fundación del MVP, autenticación JWT y usuarios (BE-05 a BE-08), CRUD de etapas del funnel (BE-09), etiquetas (BE-10) y contactos con filtros (BE-11): esquema multi-tenant, entidades base, seed local, health, Swagger, seguridad con roles `ADMIN`/`AGENT`, login, `/auth/me`, refresh, logout y gestión por empresa. Se incorporó el contrato de canales con mocks locales de Email/WhatsApp.

Alineación al diseño inicial (4 pantallas de referencia): tareas con canal sugerido/origen/regla y DTO enriquecido (contacto, empresa, tipo, etapa, responsable, sobre vencimiento), conversaciones con datos de contacto en el dashboard, directorio de usuarios para asignación de responsable, dashboard extendido con desglose de mensajes por canal, 1ra respuesta promedio, conversión Lead→Cliente, series de mensajes, rendimiento por agente y exportación CSV. Migración `V2__design_alignment.sql` aditiva sobre `V1`. Backend y frontend reconstruidos en `TasksPage`, `InboxPage` y `AnalyticsPage` con todos los datos y acciones contra API real (cero hardcode).
