# Startup CRM

Proyecto de simulación laboral **No Country · S-1226 · Equipo 3**.

**Estado de referencia: 14 de diciembre de 2026.** Sprint 1 iniciado, con planificación asíncrona en curso.

**Project Manager:** Tara Campos Padilla.

---

## Producto

CRM web omnicanal para startups y pequeños equipos comerciales de distintos sectores. Centraliza conversaciones por WhatsApp y correo electrónico, organiza leads y clientes, automatiza seguimientos y facilita la colaboración y la consulta de indicadores comerciales.

La propuesta de producto aprobada por la PM, pendiente de ratificación del equipo, contempla:

- Multiempresa básico, con aislamiento de datos, usuarios, canales y configuraciones.
- Administradores y agentes comerciales como usuarios internos; leads y clientes como contactos externos sin acceso a la plataforma.
- Contactos únicos con historial multicanal, responsable asignable y conservación del historial al convertir un lead en cliente.
- Separación entre tipo de contacto y estado comercial; estados definitivos por acordar.
- Exclusión de facturación, suscripciones, contabilidad, inventario y otros procesos ERP.

## Requerimientos oficiales

El brief exige:

- Gestión de contactos y segmentación por funnel.
- Integración con WhatsApp Cloud API.
- Correo electrónico mediante SMTP o Brevo.
- Envío y registro de emails con etiquetas y plantillas.
- Recordatorios automáticos.
- Panel de métricas: contactos activos, mensajes enviados y tasa de respuesta.
- Exportación CSV o PDF.
- Etiquetas, vistas y filtros guardados.

**Entregables:** prototipo funcional, panel de métricas, documentación de endpoints y guía de instalación.

No exige explícitamente IA generativa, Kanban ni un motor generalista de automatización. El alcance detallado del MVP todavía no está aprobado.

## Equipo

| Integrante | Rol registrado |
|---|---|
| Tara Campos Padilla | Project Manager |
| Rider Renato Manrique Cueto | Backend |
| Wilson Acevedo Molinares | Backend |
| Sonny Pimentel | Full Stack |
| Carla Vallejos Ari | Full Stack |
| Héctor Alonso Esquivel Rodríguez | Backend |
| Joams Mogro | Full Stack |
| Yerko Bryan Reyes Ávila | Project Manager |

La distribución efectiva de responsabilidades y los horarios permanecen pendientes de acuerdo. Colombia (UTC-5) es la referencia horaria propuesta.

## Calendario

| Etapa | Fechas |
|---|---|
| Semana 0 | 7–13 dic. 2026 |
| Sprint 1 | 14–20 dic. 2026 |
| Sprint 2 | 21–27 dic. 2026 |
| Sprint 3 | 28 dic. 2026–3 ene. 2027 |
| Sprint 4 / cierre | 4–11 ene. 2027 |

Hitos de Sprint 1: planning y carga de entregables el lunes 14, daily el martes 15, demo obligatoria el jueves 17 y checkpoint el viernes 18.

El alcance de la demo está pendiente. El planning asíncrono no implica por sí mismo cumplimiento formal de la reunión obligatoria.

## Arquitectura y tecnología: discusión abierta

Propuesta inicial de Semana 0:

- Java 21.
- Spring Boot.
- React + Vite.
- PostgreSQL.
- Spring Security / JWT.
- Swagger / OpenAPI.
- Git / GitHub.
- Docker.

La propuesta tecnológica general todavía no está ratificada colectivamente.

La rama `back` contiene una configuración inicial de backend con Java, Spring Boot, Maven y PostgreSQL, además de archivos Docker para facilitar la preparación del entorno local.

### Criterios de evaluación

- Presupuesto objetivo de 0 USD.
- HTTPS público.
- Evitar cobros automáticos y dependencia de créditos agotables.
- Minimizar complejidad operativa.
- Validar disponibilidad para webhooks y procesos asíncronos.

| Alternativa | Frontend | Backend | Datos |
|---|---|---|---|
| A | Render / React + Vite | Render: Java, Node.js, FastAPI o Rust | Supabase o Neon |
| B | Vercel / React + Vite | Vercel Functions: Node.js o Python | Supabase o Neon |
| C | Cloudflare / React + Vite | Workers JS/TS | Supabase o Neon |
| D | Cloudflare / React + Vite | Supabase Edge Functions | Supabase PostgreSQL, Auth, Realtime y Cron |

Las alternativas no constituyen decisiones. Se deben validar cuotas, costos de integraciones, disponibilidad, seguridad y aislamiento multiempresa antes de elegir.

## Prioridades abiertas

- Acordar horario, arquitectura y responsables.
- Definir alcance del MVP y de la demo.
- Concretar backlog y criterios de aceptación.
- Definir entregables por sprint.
- Acordar contratos API e integración entre módulos.

La planificación preliminar se conserva en la documentación y no representa compromisos aprobados.

---

## Documentación

| Documento | Contenido y estado |
|---|---|
| [Startup CRM.pdf](docs/Startup%20CRM.pdf) | Requerimiento oficial del cliente; fuente del alcance obligatorio. |
| [01 — Definición del producto](docs/01_Definicion_Producto.md) | Problema, solución, actores, flujo, multiempresa y reglas; aprobado por PM, pendiente de ratificación colectiva. |
| [02 — Estado y planning Sprint 1](docs/02_Status_y_Planning_Sprint_1.md) | Calendario, estado operativo, alternativas técnicas, riesgos, propuestas y asuntos pendientes. |
| [03 — Equipo, disponibilidad y participación](docs/03_Equipo_Disponibilidad_y_Participacion.md) | Perfiles, competencias declaradas, horarios y distribución preliminar sin aceptación formal. |
| [Minuta 01 — 10 de diciembre](docs/Minuta_01_Startup_CRM_2026-12-10.md) | Primer encuentro de Semana 0 y propuesta tecnológica inicial. |
| [Minuta 02 — 11 de diciembre](docs/Minuta_02_Startup_CRM_2026-12-11.md) | Segundo encuentro, disponibilidad y continuidad de la organización. |

### Material visual

- [Infografía de definición del producto](docs/Startup%20CRM%20Dashboard%20Infographic.png)
- [Modelo multiempresa](docs/Modelo%20multiempresa%20de%20Startup%20CRM.png)
- [Flujo de funcionamiento](docs/Startup%20CRM_%20Flujo%20de%20funcionamiento.png)

---

## Entorno de desarrollo Backend

El backend requiere JDK 21 y Docker Compose. Incluye Maven Wrapper, por lo que
no es necesario instalar Maven. La guía completa de configuración, variables
de entorno y OpenAPI está en [backend/README.md](backend/README.md).

Inicio rápido desde la raíz del repositorio, en PowerShell:

```powershell
Copy-Item .env.example .env
# Reemplaza DB_PASSWORD en .env por una clave local propia.
docker compose up -d db
$env:DB_URL = "jdbc:postgresql://localhost:5433/startup_crm_db"
$env:DB_USERNAME = "startupcrm"
$env:DB_PASSWORD = "la misma clave configurada en .env"
Set-Location backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

La aplicación escucha en `http://localhost:8080`; Swagger UI está en
`http://localhost:8080/swagger-ui.html`. Todavía no hay endpoints de negocio.
El archivo `.env` es para Docker Compose; Spring Boot no lo carga
automáticamente. Mantén sincronizados `POSTGRES_PORT` y `DB_URL` si cambias el
puerto local.

---

## Repositorio y control de versiones

Repositorio GitHub:

[No-Country-simulation/s-1226-equipo-3](https://github.com/No-Country-simulation/s-1226-equipo-3)

Ramas de trabajo y colaboración:

- `main`: rama principal del repositorio.
- `develop`: rama de integración.
- `back`: trabajo del backend.

Los cambios deben compartirse mediante commits y Pull Requests, respetando la organización de ramas y los acuerdos del equipo.

La configuración Docker está incorporada en la rama `back`:

- `docker-compose.yml`
- `.env.example`
- `.gitignore`

La carpeta `docs/` conserva las fuentes y antecedentes. Este README resume su contenido; no sustituye el requerimiento oficial ni formaliza acuerdos del equipo.

Mantener las minutas originales y distinguir propuestas, decisiones de PM y acuerdos colectivos al actualizar la documentación.