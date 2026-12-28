# Startup CRM

Startup CRM es un CRM SaaS multi-tenant para startups y equipos comerciales. Reúne contactos, oportunidades, conversaciones, tareas y métricas en una aplicación web con API REST.

## Alcance del producto

- Autenticación, empresas y membresías de usuarios.
- Contactos tipo `LEAD` o `CUSTOMER`, etapas de funnel, etiquetas y asignación a integrantes.
- Conversaciones, mensajes, tareas y recordatorios.
- Dashboard, exportaciones y vistas guardadas.
- Aislamiento de datos por empresa: el backend deriva el `companyId` del usuario autenticado y no confía en un identificador de tenant enviado libremente por el cliente.

Facturación, contabilidad, inventario, ERP y acceso de clientes externos quedan fuera del alcance actual del MVP.

## Requerimientos y planificación

El brief del cliente incluye gestión de contactos y funnel, WhatsApp Cloud API, correo mediante SMTP o Brevo, registro de mensajes con etiquetas y plantillas, recordatorios, métricas comerciales y exportación CSV/PDF. El brief también solicita vistas/filtros guardados, prototipo funcional, documentación de endpoints y guía de instalación. El nivel de automatización, los estados definitivos y el alcance de la demo se mantienen sujetos a acuerdo del equipo.

La planificación de Semana 0 propone cuatro sprints entre el 14 de diciembre de 2026 y el 11 de enero de 2027. El planning, los hitos de demo y checkpoint, la disponibilidad del equipo y la arquitectura general son material preliminar; no constituyen aprobación colectiva. Consultar [02 — Estado y planning Sprint 1](docs/02_Status_y_Planning_Sprint_1.md) y [03 — Equipo, disponibilidad y participación](docs/03_Equipo_Disponibilidad_y_Participacion.md) para el detalle y sus asuntos abiertos.

Las alternativas de despliegue analizadas incluyen Render, Vercel, Cloudflare y datos en Supabase/Neon. Los criterios propuestos son costo objetivo cero, HTTPS, ausencia de cobros automáticos, simplicidad operativa y soporte de webhooks/procesos asíncronos. Ninguna alternativa se considera elegida hasta validar límites, costos de integraciones y controles multi-tenant.

## Arquitectura y tecnologías

| Componente | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring MVC |
| Seguridad | Spring Security, JWT, roles `ADMIN` y `AGENT`, BCrypt |
| Persistencia | Spring Data JPA / Hibernate, PostgreSQL 18, Flyway |
| API | REST, Jakarta Validation, OpenAPI / Swagger |
| Frontend | React, Vite |
| Entorno local | Docker Compose, Maven Wrapper |

El repositorio separa el frontend y el backend. El backend contiene módulos de autenticación, empresas, contactos, funnel, etiquetas, conversaciones, tareas, dashboard, exportación y vistas guardadas.

## Estructura

```text
s-1226-equipo-3/
├── backend/
│   ├── src/main/java/com/startupcrm/backend/
│   ├── src/main/resources/db/migration/
│   └── src/test/
├── frontend/
├── docs/
├── docker-compose.yml
├── .env.example
└── README.md
```

La documentación específica del backend está en [backend/README.md](backend/README.md).

## Requisitos para desarrollo local

- JDK 21.
- Docker Desktop / Docker Compose para PostgreSQL local.
- Node.js y npm para el frontend.
- Git.

Maven se ejecuta mediante el wrapper incluido; no es necesario instalar Maven globalmente.

### 1. Configurar el entorno

Desde la raíz, crear `.env` y sustituir los valores de ejemplo por credenciales locales:

```cmd
copy .env.example .env
```

`DB_PASSWORD` es utilizado por Docker Compose y por Spring Boot. No subir `.env` ni compartir sus credenciales. Docker Compose lee `.env`; Spring Boot no lo carga automáticamente.

### 2. Iniciar PostgreSQL

```cmd
docker compose up -d db
docker compose ps
```

La configuración local publica PostgreSQL 18 en el puerto `5433` (puerto `5432` del contenedor) y conserva sus datos en un volumen persistente. Para detenerlo sin borrar datos:

```cmd
docker compose down
```

No usar `docker compose down -v` salvo que se quiera borrar intencionalmente el volumen y los datos.

### 3. Ejecutar backend

Spring necesita `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en el entorno de la terminal. Desde CMD, si no se cargaron en la sesión:

```cmd
set "DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db"
set "DB_USERNAME=startupcrm"
set "DB_PASSWORD=TU_CLAVE_LOCAL"
cd backend
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

La aplicación escucha en `http://localhost:8080`. Las pruebas de integración que inician el contexto requieren la base PostgreSQL configurada y disponible; consultar [backend/README.md](backend/README.md).

### 4. Ejecutar frontend

```cmd
cd frontend
npm install
npm run dev
```

Para validar la compilación de producción: `npm run build`.

## API y seguridad

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/health` y `http://localhost:8080/api/v1/health`

Los endpoints protegidos usan `Authorization: Bearer <access-token>`. Las operaciones de negocio deben aplicar autorización por rol y filtrar datos mediante el `companyId` del principal autenticado. La interfaz no es una frontera de seguridad.

## Base de datos y migraciones

Flyway administra el esquema en `backend/src/main/resources/db/migration/`. Las migraciones ya aplicadas no deben editarse; incorporar cambios en una migración nueva. Hibernate valida el esquema (`spring.jpa.hibernate.ddl-auto=validate`). La configuración JDBC e Hibernate utiliza UTC.

## Documentación de producto y planificación

El cronograma y las alternativas tecnológicas que siguen son material de planificación; no implican aprobación colectiva ni reemplazan el alcance funcional.

| Documento | Contenido |
|---|---|
| [Startup CRM.pdf](docs/Startup%20CRM.pdf) | Requerimiento del cliente y alcance solicitado. |
| [01 — Definición del producto](docs/01_Definicion_Producto.md) | Problema, solución, actores, flujos y reglas multi-tenant. |
| [02 — Estado y planning Sprint 1](docs/02_Status_y_Planning_Sprint_1.md) | Estado operativo, alternativas, riesgos y asuntos pendientes. |
| [03 — Equipo, disponibilidad y participación](docs/03_Equipo_Disponibilidad_y_Participacion.md) | Perfiles y coordinación preliminar. |
| [04 — Plan de implementación MVP](docs/04_Plan_Implementacion_MVP.md) | Arquitectura, modelo, endpoints, backlog, pruebas y riesgos. |
| [Minuta 01](docs/Minuta_01_Startup_CRM_2026-12-10.md) y [Minuta 02](docs/Minuta_02_Startup_CRM_2026-12-11.md) | Acuerdos y propuestas de Semana 0. |

El plan preliminar incluye cuatro sprints entre el 14 de diciembre de 2026 y el 11 de enero de 2027. La planificación y las opciones de despliegue (Render, Vercel, Cloudflare y Supabase/Neon) son propuestas sujetas a validar costos, cuotas, HTTPS, webhooks, seguridad y aislamiento multiempresa.

### Material visual

- [Infografía de definición del producto](docs/Startup%20CRM%20Dashboard%20Infographic.png)
- [Modelo multiempresa](docs/Modelo%20multiempresa%20de%20Startup%20CRM.png)
- [Flujo de funcionamiento](docs/Startup%20CRM_%20Flujo%20de%20funcionamiento.png)

## Colaboración

El equipo utiliza GitHub, ramas de trabajo, Pull Requests, revisión y pruebas antes de integrar cambios. `main` es la rama estable y `develop` la rama de integración descrita por el flujo del proyecto; coordinar nombres y destino de ramas con el equipo antes de iniciar trabajo.

Se recomienda Conventional Commits (`feat`, `fix`, `docs`, `refactor`, `test`, `chore`). Mantener actualizada la documentación y no modificar migraciones ya ejecutadas.
