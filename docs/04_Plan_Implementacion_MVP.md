# Startup CRM — Plan de implementación adaptado

**Versión:** 1.1 (adaptada al repositorio y al frontend existente)
**Fecha:** 22 de diciembre de 2026
**Stack:** React + TypeScript · Spring Boot · PostgreSQL · Flyway
**Producto:** CRM omnicanal multiempresa con multi-tenant mínimo
**Integraciones:** WhatsApp Cloud API y Brevo detrás de interfaces, con proveedores mock en el MVP
**Modalidad:** MVP funcional en 10 días hábiles

**Estado de avance (22 dic 2026):** fundación multi-tenant (`feature/backend-foundation`), autenticación JWT y usuarios (`feature/backend-auth`: BE-05..08) implementados; login, `/auth/me`, refresh/logout, roles `ADMIN`/`AGENT`, errores RFC 7807, gestión de usuarios y Swagger operativos. Tests de backend en verde. Próximo bloque: funnel/tags y contactos.

> Este documento adapta `STARTUP_CRM_IMPLEMENTATION_PLAN.md` al estado real del repositorio `No-Country-simulation/s-1226-equipo-3` y a las decisiones tomadas el 22 de diciembre de 2026. La documentación está en español; el código, la base de datos y los valores de enum están en inglés.

---

## 0. Punto de partida del repositorio

### 0.1 Estado de las ramas

| Rama | Contenido | Estado |
|---|---|---|
| `main` | Solo `README.md` y `docs/` | Sin código de aplicación tras el revert del PR #4 |
| `develop` | Docs + frontend React/Vite + esqueleto Spring Boot + Docker/PostgreSQL | Rama de integración real |
| `back` | Backend, Docker, timezone/pool, DTOs de contacto y manejo de errores con tests | No mergeada a `develop` |
| `feature/backend` | Flyway, `V1__init_schema.sql`, `ddl-auto=validate` | No mergeada a `develop` |
| `frontend` / `Frontend` | App React/Vite | Ya integrada a `develop` |
| `integracion-frontend` | Solo agregó la carpeta `frontend/` a `develop` | Integración no funcional |
| `chore/test-branch-from-develop` | Nota menor en docs | Sin código |

**Acción previa al desarrollo:** consolidar `back` y `feature/backend` en una rama de integración, resolver conflictos y reescribir la migración inicial. Hoy conviven tres modelos distintos de contacto y un esquema SQL single-tenant en español.

### 0.1.1 Estrategia de integración y arranque

**Rama de trabajo:** `feature/backend-foundation`.

El nombre indica que es trabajo de backend y que su objetivo es la fundación del MVP: consolidar ramas, reescribir el esquema multi-tenant y dejar entidades base con seed.

```bash
git fetch origin
git switch develop
git pull
git switch -c feature/backend-foundation

# Primero feature/backend para conservar el fast-forward
git merge --ff-only origin/feature/backend

# Después back, que solo agrega eef2def
git merge origin/back
```

**Orden de merge:** `feature/backend` está hoy 4 commits adelante y 0 atrás de `develop`; `back` está 1 adelante y 6 atrás. Si se mergea `back` primero, `feature/backend` deja de ser fast-forward.

**Después del merge:**

1. Reemplazar `V1__init_schema.sql` por la migración multi-tenant en inglés.
2. Cambiar `baseline-on-migrate` a `false`.
3. Adaptar los DTOs de `back`: `fullName` → `firstName`/`lastName`, `funnelStageId` → `stageId`, `commercialStatus` como nombre de etapa.
4. Alinear `application.properties` y `.env.example` con `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y puerto `5433`.
5. Crear entidades base `Company`, `User`, `FunnelStage`, `Tag` y seed local.
6. Verificar que la app arranca, Flyway corre desde cero y el health responde.

### 0.2 Decisiones cerradas

| Tema | Decisión |
|---|---|
| Tenancy | Multi-tenant mínimo: `company_id` en tablas de negocio; contexto de empresa desde el usuario autenticado |
| Membresías | `users.company_id` en el MVP; migrar a `memberships` si un usuario debe pertenecer a varias empresas |
| Roles | `ADMIN`, `AGENT` |
| IDs | `BIGINT GENERATED ALWAYS AS IDENTITY` |
| Nomenclatura | Inglés en tablas, columnas, enums y código; camelCase en JSON, snake_case en BD |
| Nombre de contacto | `first_name` + `last_name` en BD; la API devuelve `fullName` calculado |
| Tipo de contacto | `LEAD` / `CUSTOMER`; el front debe renombrar `client` a `customer` |
| Estado comercial | `funnel_stage_id`; la API devuelve `commercialStatus` como el nombre de la etapa |
| Mensajes | `conversations` + `messages`; el front se adapta a conversaciones |
| Tareas | `status` + `completed_at`; el front deriva `completed` |
| Vistas guardadas | `filters JSONB` |
| Configuración de empresa | Funnel y tags normalizados; canales en `companies.settings JSONB` |
| Contacto: empresa y notas | Se conservan como `company` y `notes` opcionales |
| Borrado | Soft delete en `contacts` y `tasks`; `created_at`/`updated_at`; auditoría completa diferida |
| WhatsApp / correo | Interfaces de proveedor con implementaciones mock |

### 0.3 Estado del frontend

El frontend actual es un prototipo funcional de UI con datos demo:

- `TenantAuthProvider` simula dos empresas y cambio de rol.
- `demoData.ts` contiene contactos, mensajes, tareas y vistas.
- `@supabase/supabase-js` está instalado pero no se usa; se debe eliminar.
- No hay login, cliente HTTP, persistencia ni llamadas al backend.
- Las acciones de crear, enviar, exportar y completar son mayormente no funcionales.
- Build verificado: `npm ci` y `npm run build` pasan correctamente.

### 0.4 Restricciones del equipo

El plan original asume 4 backend + 4 frontend. El equipo técnico real son 6 personas, con disponibilidad dispersa y sin QA dedicado. Este plan asume:

- 4 perfiles backend.
- 2 perfiles frontend.
- 1 persona rotando QA, base de datos e integración.
- Las asignaciones concretas requieren aceptación individual; no se asumen en este documento.

---

## 1. Objetivo y alcance

Construir un MVP que permita operar a una empresa (con modelo listo para varias) con usuarios, contactos, leads/clientes, conversaciones, tareas, etiquetas, plantillas básicas y métricas. Las integraciones externas quedan detrás de interfaces y se ejecutan con proveedores mock.

### Incluido en el MVP

- Autenticación JWT y autorización por roles `ADMIN`/`AGENT`.
- Empresa única por usuario, con aislamiento por `company_id`.
- Gestión de usuarios de la empresa.
- Contactos, tipo lead/cliente, etapa del funnel, etiquetas, filtros y paginación.
- Bandeja unificada de conversaciones y mensajes (mock WhatsApp/email).
- Tareas, recordatorios y seguimiento.
- Dashboard con contactos activos, mensajes enviados y tasa de respuesta.
- Exportación CSV.
- Vistas guardadas con filtros JSONB.
- Documentación OpenAPI, configuración y guía de instalación.

### Fuera del MVP / fase posterior

- Constructor visual de automatizaciones.
- Campañas masivas y marketing automation.
- IA generativa respondiendo sin supervisión.
- Sincronización con CRMs externos.
- Apps móviles nativas.
- Facturación y planes SaaS.
- Analítica avanzada, atribución y cohortes.
- Row-Level Security de PostgreSQL.
- Auditoría completa en `audit_logs`.
- Envío/recepción real de WhatsApp o correo (se dejan interfaces y mock).
- Sincronización de bandejas personales por IMAP/OAuth.
- Exportación PDF (P2).
- Gestión multiempresa desde UI, invitaciones y cambio de empresa.
- Roles `OWNER`, `MANAGER`, `VIEWER`.

> **Criterio de alcance:** en 10 días se entrega un flujo vertical operativo (contacto → conversación → tarea/seguimiento → métrica), no una suite CRM empresarial completa.

---

## 2. Arquitectura

### 2.1 Arquitectura lógica

```text
React + TypeScript
  ├── Auth / App shell
  ├── Dashboard
  ├── Contacts & Funnel
  ├── Inbox
  ├── Tasks
  ├── Reports / Settings
  └── API client (JWT)
          |
          v
Spring Boot REST API
  ├── Security / Company context
  ├── Users & Company
  ├── Contacts / Tags / Funnel
  ├── Conversations / Messages
  ├── Tasks / Reminders
  ├── Dashboard / Export / Saved views
  └── Integration adapters (mock)
       ├── WhatsAppProvider
       └── EmailProvider
          |
          v
PostgreSQL + Flyway
```

### 2.2 Principios técnicos

1. **Multi-tenant mínimo desde el inicio:** toda entidad de negocio contiene `company_id`. El backend obtiene la empresa desde el usuario autenticado (JWT), nunca desde un `companyId` arbitrario del cliente.
2. **Aislamiento:** las consultas filtran por `company_id`; los repositorios exponen métodos `findByIdAndCompanyId`. Se difiere RLS; se exige al menos un test negativo de aislamiento.
3. **Integraciones desacopladas:** interfaces `WhatsAppProvider` y `EmailProvider`; el dominio no depende del SDK de Meta ni de Brevo. En el MVP se usan implementaciones mock.
4. **Idempotencia:** el diseño deja lugar para `provider_message_id` y eventos externos únicos; la tabla `webhook_events` se difiere hasta la integración real.
5. **Asincronía:** los recordatorios de tareas usan scheduler con lock. El envío de mensajes en el MVP es síncrono contra el proveedor mock, con estado persistido; el outbox se difiere.
6. **Auditoría:** timestamps `created_at`/`updated_at` y `created_by_user_id` donde aporta. `audit_logs` se difiere.
7. **Migraciones:** Flyway controla el esquema; no hay cambios manuales.
8. **Seguridad:** secretos por variables de entorno; los tokens de proveedores nunca llegan al navegador.

### 2.3 Estructura del backend

Convención: *package by feature*. Cada módulo agrupa su entidad, repositorio, DTOs, servicio y controlador; `common` contiene solo piezas compartidas y `config` solo beans/configuración.

Estructura actual:

```text
backend/src/main/java/com/startupcrm/backend/
├── common/          # BaseEntity, HealthController, exception/
├── company/         # Company
├── config/          # AppConfig, LocalDataSeeder
├── contact/         # ContactType, dto/
├── funnel/          # FunnelStage
├── tag/             # Tag
└── user/            # User, UserRole
```

Estructura objetivo:

```text
backend/src/main/java/com/startupcrm/backend/
├── auth/            # login, JWT, security, dto/
├── common/          # BaseEntity, health, errores, paginación
├── company/         # Company, repository, service, controller
├── config/          # beans, seed, OpenAPI, seguridad
├── contact/         # Contact, repository, service, controller, dto/
├── conversation/    # Conversation, repository, service, controller
├── message/         # Message, repository, service, controller
├── task/            # Task, repository, service, controller
├── dashboard/       # KPIs y series
├── export/          # CSV
├── savedview/       # SavedView
├── integration/
│   ├── whatsapp/    # WhatsAppProvider + mock
│   └── email/       # EmailProvider + mock
├── funnel/
├── tag/
└── user/
```

Convenciones:

- Dentro de cada feature: `Entity`, `EntityRepository`, `EntityService`, `EntityController`, `dto/`.
- `common/` solo para piezas compartidas (errores, paginación, auditoría, health).
- `config/` para beans y configuración, no para lógica de negocio.
- La migración sigue en `src/main/resources/db/migration/` (`V1`, después `V2...`).
- Los tests replican el paquete de la clase que prueban.

### 2.4 Estructura del frontend

Se conserva la estructura existente y se agrega la capa de API:

```text
src/
  ├── app/            # router, providers, layout
  ├── api/            # client, DTOs, services
  ├── features/
  │    ├── auth/
  │    ├── analytics/
  │    ├── contacts/
  │    ├── inbox/
  │    ├── settings/
  │    └── tasks/
  ├── shared/
  │    ├── components/
  │    ├── lib/
  │    └── types/
  └── main.tsx
```

---

## 3. Roles y permisos

| Rol | Alcance | Permisos principales |
|---|---|---|
| `ADMIN` | Empresa propia | Configuración, usuarios, funnel, etiquetas, contactos, conversaciones, tareas, exportación y borrado lógico |
| `AGENT` | Empresa propia | Contactos, conversaciones, envío de mensajes, tareas asignadas o de su empresa; sin gestión de usuarios ni configuración |

**Reglas:**

- Toda solicitud requiere usuario autenticado y activo.
- El `company_id` se resuelve desde el token/contexto autenticado.
- Un usuario no puede consultar IDs de otra empresa aunque conozca el número.
- Solo `ADMIN` gestiona usuarios, configuración e integraciones.
- Las operaciones destructivas son `ADMIN`; `AGENT` puede editar y completar.
- El borrado es lógico (`deleted_at`) en contactos y tareas.
- No hay `memberships`, invitaciones ni cambio de empresa en el MVP.

---

## 4. Modelo de datos

### 4.1 Diagrama Mermaid

```mermaid
erDiagram
  COMPANY ||--o{ USER : employs
  COMPANY ||--o{ FUNNEL_STAGE : defines
  COMPANY ||--o{ TAG : defines
  COMPANY ||--o{ CONTACT : owns
  COMPANY ||--o{ CONVERSATION : owns
  COMPANY ||--o{ TASK : owns
  COMPANY ||--o{ SAVED_VIEW : owns
  USER ||--o{ CONTACT : assigned
  USER ||--o{ MESSAGE : sends
  USER ||--o{ TASK : assigned
  FUNNEL_STAGE ||--o{ CONTACT : classifies
  CONTACT ||--o{ CONTACT_TAG : has
  TAG ||--o{ CONTACT_TAG : labels
  CONTACT ||--o{ CONVERSATION : participates
  CONVERSATION ||--o{ MESSAGE : contains
  CONTACT ||--o{ TASK : follows
  USER ||--o{ SAVED_VIEW : creates
```

### 4.2 Tablas y campos

| Tabla | Campos principales | Notas |
|---|---|---|
| `companies` | `id BIGINT PK`, `name`, `slug UNIQUE`, `timezone`, `settings JSONB`, `created_at`, `updated_at` | `settings.channels` guarda estado/label de WhatsApp y correo |
| `users` | `id`, `company_id FK`, `email`, `password_hash`, `full_name`, `role`, `active`, `created_at`, `updated_at` | Un usuario pertenece a una empresa en el MVP |
| `funnel_stages` | `id`, `company_id FK`, `name`, `position`, `is_won`, `is_lost`, `is_active` | `UNIQUE(company_id, name)` y `UNIQUE(company_id, position)` |
| `contacts` | `id`, `company_id FK`, `type`, `first_name`, `last_name`, `email`, `phone_e164`, `company`, `notes`, `funnel_stage_id FK`, `assigned_to_user_id FK NULL`, `source`, `last_interaction_at`, `created_at`, `updated_at`, `deleted_at` | `type`: `LEAD`/`CUSTOMER`; la etapa representa el estado comercial |
| `tags` | `id`, `company_id FK`, `name`, `color`, `created_at` | `UNIQUE(company_id, name)` |
| `contact_tags` | `contact_id FK`, `tag_id FK`, `created_at` | PK compuesta |
| `conversations` | `id`, `company_id FK`, `contact_id FK`, `channel`, `status`, `assigned_to_user_id FK NULL`, `external_thread_id`, `last_message_at`, `created_at` | `channel`: `WHATSAPP`/`EMAIL`; `status`: `OPEN`/`CLOSED` |
| `messages` | `id`, `conversation_id FK`, `sender_user_id FK NULL`, `direction`, `body`, `provider_message_id`, `delivery_status`, `sent_at`, `received_at`, `metadata JSONB` | `direction`: `INBOUND`/`OUTBOUND`; estados `QUEUED`/`SENT`/`DELIVERED`/`READ`/`FAILED` |
| `tasks` | `id`, `company_id FK`, `contact_id FK NULL`, `assigned_to_user_id FK`, `created_by_user_id FK`, `title`, `description`, `due_at`, `status`, `reminder_at`, `completed_at`, `created_at`, `updated_at`, `deleted_at` | `status`: `PENDING`/`COMPLETED`/`CANCELLED` |
| `saved_views` | `id`, `company_id FK`, `user_id FK`, `name`, `module`, `filters JSONB`, `is_shared`, `created_at` | `module`: `CONTACTS`/`INBOX`/`TASKS` |

**Diferidas:** `integrations`, `email_templates`, `audit_logs`, `webhook_events`.

### 4.3 Decisiones del modelo

- **`users.company_id`:** simplifica el MVP. Si se necesita que un usuario colabore en varias empresas, se extrae a `memberships` sin cambiar el resto del dominio.
- **`contacts` como entidad única:** un lead no se duplica al convertirse en cliente; cambia `type` y/o etapa y conserva historial.
- **`type` + `funnel_stage_id`:** el tipo de contacto no se mezcla con la etapa comercial. La API devuelve `commercialStatus` con el nombre de la etapa para compatibilidad con el front.
- **`conversations` + `messages`:** una conversación agrupa mensajes por contacto y canal; cada mensaje conserva dirección, estado y referencia del proveedor.
- **`contact_tags`:** relación N:M; el front sigue mostrando nombres de etiquetas y la configuración usa el catálogo `tags`.
- **`tasks`:** seguimiento con responsable, vencimiento y recordatorio.
- **`saved_views`:** filtros como JSONB para no crear una tabla por combinación.
- **Soft delete:** solo en contactos y tareas; el resto usa borrado normal.

### 4.4 Índices y restricciones

- `(company_id, created_at)` en `contacts`, `conversations` y `tasks`.
- `(company_id, funnel_stage_id)` en `contacts`.
- `(company_id, assigned_to_user_id, status)` en `tasks`.
- `(conversation_id, sent_at)` en `messages`.
- Índice único parcial `(company_id, lower(email))` en `contacts` cuando `email IS NOT NULL AND deleted_at IS NULL`.
- Índice único parcial `(company_id, phone_e164)` en `contacts` cuando `phone_e164 IS NOT NULL AND deleted_at IS NULL`.
- `UNIQUE(company_id, name)` en `tags` y `funnel_stages`.
- `UNIQUE(provider_message_id)` en `messages` cuando no sea nulo.
- Índice único parcial `(company_id, contact_id, channel)` en `conversations` para hilos abiertos.
- `CHECK` para roles, tipos, estados, dirección y canal.
- FKs con `ON DELETE RESTRICT` o borrado lógico.

---

## 5. Contrato API

**Base URL:** `/api/v1`
**Formato:** JSON UTF-8
**Autenticación:** `Authorization: Bearer <JWT>`
**IDs:** `BIGINT` serializados como número JSON. El front debe cambiar sus tipos de `string` a `number`.
**Fechas:** ISO-8601 con zona horaria.
**Paginación:** `page` (0-based), `size` (máximo 100), `sort`.

### 5.1 Formato de error

Se adopta RFC 7807 (`application/problem+json`) en lugar del `ApiErrorResponse` actual, conservando `code`, `errors` y `traceId`:

```json
{
  "type": "https://api.startupcrm.app/errors/validation",
  "title": "Validation failed",
  "status": 400,
  "detail": "Uno o más campos no son válidos",
  "instance": "/api/v1/contacts",
  "code": "VALIDATION_ERROR",
  "errors": [
    { "field": "email", "message": "Formato de correo inválido" }
  ],
  "traceId": "..."
}
```

### 5.2 Convenciones

- `PATCH` modifica solo campos enviados.
- No devolver `password_hash` ni secretos.
- Creación: `201`; actualización: `200`; borrado lógico: `204`.
- `401` sin token, `403` sin permiso, `404` para recurso inexistente o de otra empresa, `409` para duplicados.
- Validación en backend aunque el frontend valide.
- Logs con `traceId`, sin tokens ni contraseñas.

---

## 6. Endpoints del MVP

### 6.1 Autenticación

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `POST /auth/login` | `{email,password}` | `{accessToken,expiresIn,user,company}` | Público | `401` sin revelar si el email existe |
| `GET /auth/me` | — | `{id,email,fullName,role,company}` | Autenticado | Sin secretos |
| `POST /auth/refresh` | `{refreshToken}` | `{accessToken,expiresIn}` | Público con token | P1; sin rotación en el MVP |
| `POST /auth/logout` | `{refreshToken}` | `204` | Autenticado | P1; en MVP stateless puede ser no-op |

### 6.2 Empresa y usuarios

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `GET /company` | — | Empresa activa | Todos | Solo la empresa del contexto |
| `PATCH /company` | `{name,timezone}` | Empresa actualizada | `ADMIN` | Validar timezone IANA |
| `GET /users` | `page,size,search` | Página de usuarios | `ADMIN` | Filtra empresa |
| `POST /users` | `{email,fullName,password,role}` | Usuario creado | `ADMIN` | Sin invitaciones por correo |
| `PATCH /users/{id}` | `{fullName,role,active}` | Usuario actualizado | `ADMIN` | No degradar al último admin activo |
| `DELETE /users/{id}` | — | `204` | `ADMIN` | Desactivar; no borrar físico |

### 6.3 Contactos, funnel y etiquetas

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `GET /contacts` | `q,type,stageId,tagId,assignedTo,page,size,sort` | Página de contactos | Todos | Filtros combinables; tenant-safe |
| `POST /contacts` | `{firstName,lastName,email,phone,company,notes,type,stageId,assignedTo,tagIds}` | Contacto creado | Todos | Etapa y asignado de la empresa |
| `GET /contacts/{id}` | — | Contacto + tags + resumen | Todos | `404` si es de otra empresa |
| `PATCH /contacts/{id}` | Campos editables | Contacto actualizado | Todos | Validar propiedad |
| `DELETE /contacts/{id}` | — | `204` | `ADMIN` | Soft delete |
| `POST /contacts/{id}/tags` | `{tagIds[]}` | Contacto con etiquetas | Todos | Idempotente |
| `DELETE /contacts/{id}/tags/{tagId}` | — | `204` | Todos | Verificar tenant |
| `GET /funnel-stages` | — | Lista ordenada | Todos | Orden por `position` |
| `POST /funnel-stages` | `{name,position,isWon,isLost}` | Etapa creada | `ADMIN` | Nombre único por empresa |
| `PATCH /funnel-stages/{id}` | `{name,position,isWon,isLost,isActive}` | Etapa actualizada | `ADMIN` | No desactivar con contactos sin destino |
| `DELETE /funnel-stages/{id}` | `{moveContactsToStageId?}` | `204` | `ADMIN` | Rechazar si tiene contactos y no hay destino |
| `GET /tags` | `q,page,size` | Página de etiquetas | Todos | Filtra empresa |
| `POST /tags` | `{name,color}` | Etiqueta creada | `ADMIN` | Nombre 1–40, color hex |
| `PATCH /tags/{id}` | `{name,color}` | Etiqueta actualizada | `ADMIN` | Único por empresa |
| `DELETE /tags/{id}` | — | `204` | `ADMIN` | Quitar asociaciones; confirmar |

**Contrato de contacto (compatibilidad con el front):**

- Request: `firstName`, `lastName`, `email`, `phone`, `company`, `notes`, `type`, `stageId`, `assignedTo`, `tagIds`.
- Response: `id`, `fullName` (calculado), `firstName`, `lastName`, `email`, `phone`, `company`, `notes`, `type`, `stageId`, `commercialStatus` (nombre de la etapa), `assignedTo`, `tags` (resumen), `createdAt`, `updatedAt`.
- `type`: `LEAD`/`CUSTOMER`; el front cambia `client` por `customer`.

### 6.4 Conversaciones y mensajes

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `GET /conversations` | `channel,status,assignedTo,q,page,size` | Página con contacto y último mensaje | Todos | Orden por último mensaje |
| `GET /conversations/{id}` | — | Conversación + contacto | Todos | `404` cross-tenant |
| `PATCH /conversations/{id}` | `{status,assignedTo}` | Conversación actualizada | Todos | Usuario de la empresa |
| `GET /conversations/{id}/messages` | `page,size` | Mensajes ordenados | Todos | Paginación |
| `POST /conversations/{id}/messages` | `{body}` | `{messageId,status,providerMessageId,createdAt}` | Todos | Body no vacío; persistir antes de enviar |
| `POST /conversations` | `{contactId,channel}` | Conversación creada/recuperada | Todos | Evitar hilo abierto duplicado |

En el MVP no se exponen webhooks públicos. Los proveedores mock pueden simular eventos mediante tests o un endpoint interno de desarrollo, si se necesita.

### 6.5 Tareas y recordatorios

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `GET /tasks` | `status,assignedTo,contactId,dueFrom,dueTo,page,size` | Página de tareas | Todos | Filtros por empresa |
| `POST /tasks` | `{title,description,contactId,assignedTo,dueAt,reminderAt}` | Tarea creada | Todos | Título requerido |
| `GET /tasks/{id}` | — | Tarea + contacto + responsable | Todos | Tenant check |
| `PATCH /tasks/{id}` | Campos editables | Tarea actualizada | Todos | Preservar campos omitidos |
| `PATCH /tasks/{id}/complete` | `{completedAt?}` | Tarea completada | Todos | Idempotente |
| `DELETE /tasks/{id}` | — | `204` | `ADMIN` | Soft delete |
| `GET /reminders/due` | `from,to` | Recordatorios pendientes | Todos | Solo tareas visibles |
| `POST /internal/reminders/dispatch` | Job interno | `{processed,failed}` | Servicio | No público; lock e idempotencia |

### 6.6 Dashboard, exportación y vistas guardadas

| Método y ruta | Entrada | Respuesta | Roles | Notas |
|---|---|---|---|---|
| `GET /dashboard/summary` | `from,to` | KPIs | Todos | Periodo válido; tenant |
| `GET /dashboard/messages-series` | `from,to,granularity,channel` | Serie temporal | Todos | No mezclar empresas |
| `GET /dashboard/funnel` | `from,to` | Conteo por etapa | Todos | Definir estado actual vs movimientos |
| `GET /exports/contacts` | `format=csv,filters...` | CSV | `ADMIN`; `AGENT` según permiso | Sanitizar fórmulas CSV |
| `GET /saved-views` | `module` | Vistas propias/compartidas | Todos | Tenant y módulo |
| `POST /saved-views` | `{name,module,filters,isShared}` | Vista creada | Todos | JSON válido y limitado |
| `PATCH /saved-views/{id}` | Campos editables | Vista actualizada | Creador, `ADMIN` | No editar vista privada ajena |
| `DELETE /saved-views/{id}` | — | `204` | Creador, `ADMIN` | Tenant y propiedad |

### 6.7 Criterios transversales

- `401` sin token, `403` sin permiso, `404` para IDs de otra empresa.
- `400` payload inválido, `409` duplicado.
- Todos los endpoints de negocio filtran por tenant.
- Tests unitarios de servicios y de integración de controladores/repositorios.
- OpenAPI actualizado.
- Paginación y límites en listados.
- Logs con `traceId` y sin datos sensibles.

---

## 7. Backlog adaptado

**Campos del tablero:** `Status`, `Assignee`, `Area`, `Priority`, `Estimate`, `Day`, `Dependencies`, `Acceptance Criteria`.
**Prioridades:** P0 bloqueante, P1 importante, P2 deseable.

### 7.1 Backend

| ID | Área | Día | Prioridad | Tarea | Entregable / aceptación |
|---|---|---:|---|---|---|
| BE-01 | Base | 1 | P0 | Consolidar `back` + `feature/backend` en rama de integración | Build y tests base pasan |
| BE-02 | Base | 1 | P0 | Perfiles local/test, Docker/PostgreSQL, variables | App inicia contra Postgres local |
| BE-03 | Base | 1 | P0 | Reescribir migración `V1` multi-tenant en inglés con BIGINT | Flyway corre desde BD vacía |
| BE-04 | Entidades | 1 | P0 | `Company`, `User` + seed admin/agente/etapas/tags | Login posible con datos seed |
| BE-05 | Seguridad | 2 | P0 | Spring Security, BCrypt, JWT, `companyId` y rol | Endpoints protegidos; `/auth/me` |
| BE-06 | Común | 2 | P0 | DTOs, validación y errores RFC 7807 | Errores consistentes |
| BE-07 | Auth | 2 | P0 | Login, refresh P1, logout P1 | Tests 200/401/400 |
| BE-08 | Usuarios | 2 | P0 | CRUD/directorio de usuarios de la empresa | Solo `ADMIN`; tenant-safe |
| BE-09 | Funnel | 3 | P0 | Entidad, repositorio y CRUD de etapas | Orden y unicidad |
| BE-10 | Tags | 3 | P0 | Entidad, repositorio y CRUD de etiquetas | Unicidad por empresa |
| BE-11 | Contactos | 3 | P0 | Entidad, repositorio, CRUD y filtros | Alta, listado, detalle, edición |
| BE-12 | Contactos | 4 | P0 | Asociación de etiquetas y asignación | Idempotente; tenant-safe |
| BE-13 | Contactos | 4 | P0 | Borrado lógico y restauración manual opcional | `deleted_at`; no rompe historial |
| BE-14 | Conversaciones | 5 | P0 | Entidades `Conversation`, `Message` | Migración y relaciones |
| BE-15 | Conversaciones | 5 | P0 | Listado, detalle e historial paginado | Orden estable |
| BE-16 | Integraciones | 5 | P0 | Interfaces `WhatsAppProvider`/`EmailProvider` + mocks | Envío mock persistido |
| BE-17 | Mensajes | 6 | P0 | Envío con estados `QUEUED` → `SENT`/`FAILED` | Estado persistido antes de enviar |
| BE-18 | Tareas | 6 | P0 | CRUD de tareas y asignaciones | Vencimiento y responsable |
| BE-19 | Recordatorios | 6 | P1 | Scheduler de recordatorios vencidos | Procesa una vez; lock |
| BE-20 | Dashboard | 7 | P0 | Summary, funnel y series | KPIs coherentes con seed |
| BE-21 | Export | 7 | P0 | CSV de contactos con filtros | UTF-8 y CSV seguro |
| BE-22 | Vistas | 7 | P1 | Saved views JSONB | CRUD y propiedad |
| BE-23 | OpenAPI | 8 | P0 | OpenAPI, ejemplos, README y `.env.example` | Documentación reproducible |
| BE-24 | Pruebas | 9 | P0 | Unitarias de servicios y validaciones | Cobertura de reglas |
| BE-25 | Pruebas | 9 | P0 | Integración de auth/roles/tenant | Caso negativo A no ve B |
| BE-26 | Pruebas | 9 | P0 | Integración de contactos/funnel/tags/tasks | CRUD y validaciones |
| BE-27 | Hardening | 10 | P0 | Health, logs, CORS, configuración de demo | Checklist QA y demo |

### 7.2 Frontend

| ID | Área | Día | Prioridad | Tarea | Entregable / aceptación |
|---|---|---:|---|---|---|
| FE-01 | Base | 1 | P0 | Quitar Supabase; crear `api/` con fetch, token y errores | Interceptor y estados 401/403 |
| FE-02 | Auth | 2 | P0 | Reemplazar `TenantAuthProvider` por `AuthProvider` real | Login/logout y guard por rol |
| FE-03 | Modelo | 2 | P0 | Renombrar `Organization`→`Company`, `client`→`customer`, IDs a `number` | Tipos alineados al API |
| FE-04 | Contactos | 3 | P0 | Conectar tabla, búsqueda, filtros y paginación al API | Sincroniza query params |
| FE-05 | Contactos | 4 | P0 | Formulario crear/editar y detalle de contacto | Validación y errores por campo |
| FE-06 | Inbox | 5 | P0 | Conectar conversaciones y mensajes | Lista, hilo y estados |
| FE-07 | Inbox | 5 | P0 | Composer de mensajes con envío | Loading y estado del mensaje |
| FE-08 | Tareas | 6 | P0 | Conectar tareas, completar y crear | Filtros y feedback |
| FE-09 | Analytics | 7 | P0 | Conectar KPIs, funnel y series | Filtros de fecha |
| FE-10 | Settings | 7 | P0 | Empresa, usuarios, funnel, tags y canales | Solo `ADMIN` |
| FE-11 | Vistas/Export | 8 | P1 | Vistas guardadas y exportación CSV | Descarga y error |
| FE-12 | Estados | 8 | P0 | Loading, empty, error y toasts | Sin pantallas rotas |
| FE-13 | QA | 9 | P0 | Flujo E2E contacto→conversación→tarea | Guion de demo |
| FE-14 | Build | 10 | P0 | Responsive, accesibilidad y build final | Build reproducible |

---

## 8. Pantallas frontend

Las pantallas conservan la identidad del prototipo actual. El prototipo es referencia visual, no especificación funcional.

### 8.1 Navegación objetivo

```text
/login
/app
  /inbox
  /contacts/leads
  /contacts/clients
  /contacts/:id
  /tasks
  /analytics
  /settings/company
  /settings/team
  /settings/funnel
  /settings/tags
  /settings/channels
```

Se elimina el selector de empresa del plan original: en el MVP cada usuario pertenece a una empresa. Se mantiene el cambio de rol solo como herramienta de demo, no en producción.

### 8.2 Componentes reutilizables

- `AppLayout`, `Sidebar`, `Topbar`.
- `PageHeader`, `StatCard`, `StatusBadge`.
- `DataTable`, `Pagination`, `FilterBar`, `SearchInput`.
- `ContactForm`, `TagChip`, `FunnelStageSelect`.
- `ConversationList`, `MessageBubble`, `MessageComposer`.
- `TaskForm`, `TaskStatusBadge`.
- `ConfirmDialog`, `Toast`, `Skeleton`, `EmptyState`, `ErrorState`.
- `RoleGate`.

### 8.3 UX importante

- Fechas en zona horaria de la empresa.
- Diferenciar “en cola”, “enviado”, “entregado”, “leído” y “fallido”.
- No depender solo del color para estados.
- Mantener filtros en la URL cuando sea posible.
- Confirmar acciones destructivas.
- En móvil, sidebar como drawer y tablas como cards.
- El botón de exportar CSV debe descargar o mostrar error; no quedar sin acción.

---

## 9. Integraciones

### 9.1 Estrategia del MVP

- `WhatsAppProvider` y `EmailProvider` con implementaciones `MockWhatsAppProvider` y `MockEmailProvider` seleccionables por perfil.
- Los mocks registran el mensaje, devuelven un `providerMessageId` simulado y permiten probar estados.
- No se configuran credenciales reales de Meta/Brevo en el MVP.
- La lógica de ventana de 24 horas de WhatsApp se implementa como servicio testeable, aunque el proveedor sea mock.
- El correo entrante real queda fuera de alcance.

### 9.2 Contratos

```java
public interface WhatsAppProvider {
    SendResult sendText(WhatsAppTextCommand command);
    SendResult sendTemplate(WhatsAppTemplateCommand command);
}

public interface EmailProvider {
    SendResult send(EmailCommand command);
}
```

Cada proveedor devuelve un resultado normalizado. El dominio no conoce el formato propietario de Meta/Brevo.

### 9.3 Habilitación posterior

Para pasar a real se necesita: WABA, número apto, token, URL HTTPS pública, webhook con verificación de firma, plantillas aprobadas y verificación del dominio remitente. La tabla `webhook_events` y los endpoints públicos de webhook se agregan en esa fase.

---

## 10. Cronograma de 10 días hábiles

| Día | Backend | Frontend | Integración / QA |
|---:|---|---|---|
| 1 | Consolidar ramas, base, Flyway, entidades empresa/usuario | Quitar Supabase, cliente API, tipos | Entorno, rama de integración y convenciones |
| 2 | Seguridad JWT, auth, usuarios, errores | Login, AuthProvider, guards | Pruebas de auth y roles |
| 3 | Funnel, tags, contactos CRUD | Contactos: tabla, filtros, paginación | Primer flujo CRUD |
| 4 | Tags de contacto, asignación, soft delete | Formulario y detalle de contacto | Validación tenant y relaciones |
| 5 | Conversaciones, mensajes, providers mock | Inbox y conversación | Integración API/UI |
| 6 | Envío de mensajes, tareas, recordatorios | Tareas y composer | Flujo contacto→seguimiento |
| 7 | Dashboard, export CSV, saved views | Analytics, settings, exportación | Coherencia de KPIs |
| 8 | OpenAPI, README, ajustes de contrato | Estados, permisos, pulido | Contrato front/back |
| 9 | Tests unitarios e integración | E2E y QA | Caso negativo multi-tenant y regresión |
| 10 | Hardening, health, demo | Build final, responsive | Demo, checklist y entrega |

### 10.1 Mapeo a sprints del proyecto

| Sprint | Fechas | Días del plan | Foco |
|---|---|---|---|
| Sprint 2 | 21–27 dic | 1–3 | Base, auth, contactos |
| Sprint 3 | 28 dic–3 ene | 4–6 | Conversaciones, tareas |
| Sprint 4 | 4–11 ene | 7–10 | Dashboard, integración, QA y demo |

Navidad, Año Nuevo y la disponibilidad parcial reducen la capacidad. Los “10 días” son días hábiles de esfuerzo, no 10 días calendario.

### 10.2 Reparto sugerido (no asignado)

- **Back 1:** base técnica, seguridad, auth, usuarios.
- **Back 2:** modelo de datos, contactos, funnel, tags.
- **Back 3:** conversaciones, mensajes, providers mock.
- **Back 4:** tareas, dashboard, exportación, pruebas, documentación.
- **Front 1:** app shell, login, contactos.
- **Front 2:** inbox, tareas, analytics, settings.
- **Rotativo QA/BD/integración:** pruebas cruzadas, seed, demo.

No dar estas posiciones por aceptadas sin confirmación individual.

### 10.3 Camino crítico

1. Reconciliar ramas y esquema multi-tenant.
2. Autenticación y contexto de empresa.
3. Contactos + funnel + tags.
4. Conversaciones + mensajes mock.
5. Tareas y recordatorios.
6. Dashboard y exportación.
7. Integración frontend y QA.

---

## 11. Estrategia de pruebas

### Backend

- Unitarias: servicios, validaciones, permisos y ventana WhatsApp.
- Integración: repositorios y controladores con PostgreSQL de test.
- Seguridad multi-tenant: un usuario de empresa A no puede leer ni editar IDs de empresa B.
- Providers mock: timeout, error y estado.
- Scheduler: no duplicar recordatorios.
- Exportaciones: UTF-8 y fórmulas CSV neutralizadas.

### Frontend

- Formularios: requeridos, formatos y errores del servidor.
- Rutas protegidas por rol.
- Listados: filtros, paginación, vacíos y errores.
- Inbox: estado de envío y fallo.
- Responsive: desktop, tablet y móvil.
- Accesibilidad: labels, foco visible y teclado.

### Casos de aceptación end-to-end

1. `ADMIN` inicia sesión y ve únicamente su empresa.
2. `ADMIN` crea un usuario `AGENT`.
3. `AGENT` crea un contacto y lo asigna.
4. `AGENT` mueve el contacto de etapa y agrega una etiqueta.
5. `AGENT` abre una conversación y envía un mensaje mock.
6. `AGENT` crea una tarea con recordatorio y la completa.
7. El dashboard refleja contacto, mensaje y tarea.
8. `AGENT` no puede acceder a usuarios ni configuración (`403`).
9. Usuario de Empresa A no puede consultar datos de Empresa B (`404`).
10. El CSV exporta solo los contactos autorizados.

---

## 12. Métricas y definiciones

| KPI | Definición inicial |
|---|---|
| Contactos activos | Contactos no eliminados cuya etapa no sea perdida; confirmar con negocio |
| Mensajes enviados | Mensajes salientes con estado `SENT`, `DELIVERED` o `READ` en el periodo |
| Tasa de respuesta | Conversaciones con al menos una respuesta entrante / conversaciones con saliente, en el periodo |
| Leads por etapa | Conteo actual de contactos `LEAD` por etapa |
| Tareas vencidas | Tareas `PENDING` con `due_at < now()` |
| Tiempo de primera respuesta | Diferencia entre mensaje entrante y primera respuesta saliente del equipo |

Documentar zona horaria, periodo, exclusiones y denominador de cada KPI.

---

## 13. Variables de entorno

```dotenv
SPRING_PROFILES_ACTIVE=local
SERVER_PORT=8080

DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db
DB_USERNAME=startupcrm
DB_PASSWORD=change_me

POSTGRES_DB=startup_crm_db
POSTGRES_USER=startupcrm
POSTGRES_PORT=5433

JWT_SECRET=replace_with_long_random_secret
JWT_ACCESS_TTL_MINUTES=60
JWT_REFRESH_TTL_DAYS=30

WHATSAPP_PROVIDER=mock
EMAIL_PROVIDER=mock

FRONTEND_ORIGIN=http://localhost:5173
```

- No subir `.env` real al repositorio.
- En producción usar secret manager y HTTPS.
- Las credenciales de Meta/Brevo se agregan recién en la fase de integración real.

---

## 14. Definition of Done

Una tarea se considera terminada cuando:

- Cumple el criterio de aceptación de la issue.
- Tiene validaciones backend y feedback frontend cuando aplica.
- Respeta `company_id` y roles.
- Tiene pruebas automatizadas o evidencia de prueba documentada.
- No introduce secretos ni datos sensibles en logs.
- Está integrada a la rama acordada y pasó revisión.
- La documentación OpenAPI/README está actualizada.
- No rompe el build ni las migraciones.

### Checklist de entrega

- [ ] Ramas consolidadas y convenciones acordadas.
- [ ] Migraciones Flyway probadas desde cero.
- [ ] Login, roles y contexto de empresa operativos.
- [ ] Aislamiento multi-tenant probado con caso negativo.
- [ ] Contactos, funnel y etiquetas funcionales.
- [ ] Inbox y mensajes mock con estados.
- [ ] Tareas y recordatorios funcionales.
- [ ] Dashboard con definiciones KPI.
- [ ] Exportación CSV.
- [ ] OpenAPI y guía de instalación.
- [ ] Variables de entorno documentadas.
- [ ] QA y demo ejecutados.
- [ ] Frontend sin dependencia de Supabase.

---

## 15. Riesgos y decisiones a confirmar el Día 1

| Tema | Riesgo | Decisión / acción |
|---|---|---|
| Ramas divergentes | `back` y `feature/backend` tienen trabajo incompatible | Consolidar antes de codificar features |
| Esquema actual | `V1` es single-tenant, en español y con otro modelo de contacto | Reescribir desde cero ahora que está vacío |
| Multi-tenant | Fuga de datos entre empresas | Contexto obligatorio y tests negativos |
| Front/back | Tipos y contratos distintos (IDs, enums, nombres) | Acordar contrato OpenAPI y adaptar el front |
| Equipo | Disponibilidad dispersa y sin QA dedicado | Repartir 4 back / 2 front / 1 rotativo |
| Java | El entorno local tiene Java 17 y el proyecto exige 21 | Instalar JDK 21 |
| Meta/Brevo | Credenciales o aprobación no disponibles | Mock desde el inicio; real solo si hay acceso |
| Correo entrante | Brevo no equivale a inbox IMAP completo | Diferir sincronización real |
| PDF | Puede consumir tiempo de formato | CSV P0; PDF P2 |
| Tiempo | 10 días hábiles es agresivo | Priorizar flujo vertical y recortar P1/P2 |
| Métricas | Definiciones ambiguas | Acordar fórmulas con negocio |

### Decisiones recomendadas

1. Providers mock con interfaces, y adaptadores reales después.
2. PostgreSQL + Flyway, `BIGINT` y `company_id` en tablas de negocio.
3. Monolito modular Spring Boot; no microservicios en esta etapa.
4. React + TypeScript sobre la app existente, sin Supabase.
5. CSV obligatorio; PDF condicionado.
6. Sin RLS, auditoría completa, membresías ni 5 roles en el MVP.
7. Un usuario por empresa; migración a `memberships` si el producto lo exige.
8. API camelCase / BD snake_case.

---

## 16. Referencias

- Repositorio: https://github.com/No-Country-simulation/s-1226-equipo-3
- Prototipo visual: https://startup-crm-ten.vercel.app/
- WhatsApp Cloud API: https://developers.facebook.com/docs/whatsapp/cloud-api/
- WhatsApp Webhooks: https://developers.facebook.com/docs/whatsapp/cloud-api/webhooks/
- WhatsApp Templates: https://developers.facebook.com/docs/whatsapp/message-templates/
- Brevo API: https://developers.brevo.com/
- Spring Boot: https://spring.io/projects/spring-boot
- React: https://react.dev/
- PostgreSQL: https://www.postgresql.org/docs/
