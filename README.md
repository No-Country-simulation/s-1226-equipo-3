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

La rama `feature/backend-foundation` consolida el trabajo de backend (`back` + `feature/backend`) con Java, Spring Boot, Maven, PostgreSQL, Flyway y archivos Docker para facilitar la preparación del entorno local.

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
| [04 — Plan de implementación MVP](docs/04_Plan_Implementacion_MVP.md) | Plan adaptado al repo y al frontend: alcance, arquitectura, modelo de datos, endpoints, backlog, cronograma, pruebas y riesgos. |
| [Minuta 01 — 10 de diciembre](docs/Minuta_01_Startup_CRM_2026-12-10.md) | Primer encuentro de Semana 0 y propuesta tecnológica inicial. |
| [Minuta 02 — 11 de diciembre](docs/Minuta_02_Startup_CRM_2026-12-11.md) | Segundo encuentro, disponibilidad y continuidad de la organización. |

### Material visual

- [Infografía de definición del producto](docs/Startup%20CRM%20Dashboard%20Infographic.png)
- [Modelo multiempresa](docs/Modelo%20multiempresa%20de%20Startup%20CRM.png)
- [Flujo de funcionamiento](docs/Startup%20CRM_%20Flujo%20de%20funcionamiento.png)

---

## Entorno de desarrollo Backend

Esta sección describe cómo preparar un entorno local de desarrollo con Java, Spring Boot, Maven, Docker y PostgreSQL.

### Requisitos

- Java JDK 21.
- Maven.
- Docker Desktop.
- Git.
- Visual Studio Code o IntelliJ IDEA.

### 1. Clonar el repositorio

```bash
git clone https://github.com/No-Country-simulation/s-1226-equipo-3.git
cd s-1226-equipo-3
```

Para utilizar la configuración de backend de la rama de trabajo:

```bash
git checkout feature/backend-foundation
```

### 2. Configurar las variables de entorno

Crear el archivo local `.env` a partir del ejemplo:

```cmd
copy .env.example .env
```

Abrir `.env` y configurar una contraseña propia:

```env
POSTGRES_DB=startup_crm_db
POSTGRES_USER=startupcrm
DB_PASSWORD=TU_CONTRASEÑA_LOCAL
POSTGRES_PORT=5433
```

Cada desarrollador debe utilizar sus propias credenciales locales.

**Importante:** `.env` contiene información privada y no debe subirse a GitHub. El repositorio incluye `.env.example` como referencia.

### 3. Levantar PostgreSQL con Docker

Desde la raíz del repositorio, ejecutar:

```bash
docker compose up -d
```

Verificar el estado del servicio:

```bash
docker compose ps
```

Consultar los registros:

```bash
docker compose logs db
```

La configuración utiliza PostgreSQL 18 y crea automáticamente un volumen Docker persistente para conservar los datos locales.

Para detener los servicios:

```bash
docker compose down
```

Este comando conserva el volumen y los datos. No utilizar `docker compose down -v` si se desea conservar la base de datos.

**Nota:** el puerto predeterminado es 5433. Si está ocupado, se puede modificar `POSTGRES_PORT` en `.env` y utilizar el mismo puerto en la configuración de conexión del backend.

### 4. Configuración de conexión del backend

El archivo de configuración se encuentra en:

`backend/src/main/resources/application.properties`

Configuración predeterminada:

| Parámetro | Valor |
|---|---|
| Base de datos | startup_crm_db |
| Usuario | startupcrm |
| Puerto | 5433 |
| Servidor | localhost |
| Motor | PostgreSQL 18 |

URL de conexión:

```text
jdbc:postgresql://localhost:5433/startup_crm_db
```

El backend obtiene las credenciales mediante variables de entorno:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Spring Boot no carga automáticamente el archivo `.env`. Para ejecutar el backend desde CMD en Windows, establecer las variables en la misma ventana:

```cmd
set "DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db"
set "DB_USERNAME=startupcrm"
set "DB_PASSWORD=TU_CONTRASEÑA_LOCAL"
```

### 5. Ejecutar el backend

Desde la raíz del repositorio:

```cmd
cd backend
```

Compilar y ejecutar las pruebas:

```cmd
mvnw.cmd clean test
```

Iniciar la aplicación:

```cmd
mvnw.cmd spring-boot:run
```

El backend estará disponible en:

```text
http://localhost:8080
```

Health:

```text
http://localhost:8080/health
http://localhost:8080/api/v1/health
```

Datos de desarrollo (perfil distinto de `prod`): `admin@startupcrm.dev` / `Admin123!` y `agent@startupcrm.dev` / `Agent123!`. El detalle está en [backend/README.md](backend/README.md).

Para detener la aplicación, presionar `Ctrl + C`.

### 6. Consideraciones para el equipo

- Cada integrante debe contar con su propia instalación local de Docker y PostgreSQL.
- Cada integrante tendrá su propio volumen y sus propios datos.
- No compartir contraseñas ni subir archivos `.env`.
- No subir datos locales de PostgreSQL al repositorio.
- Verificar que el puerto 5433 esté disponible antes de levantar el servicio.
- Mantener las variables de conexión consistentes entre Docker y Spring Boot.

---

## Repositorio y control de versiones

Repositorio GitHub:

[No-Country-simulation/s-1226-equipo-3](https://github.com/No-Country-simulation/s-1226-equipo-3)

Ramas de trabajo y colaboración:

- `main`: rama principal del repositorio.
- `develop`: rama de integración.
- `feature/backend-foundation`: rama de trabajo del backend (fundación del MVP).

Los cambios deben compartirse mediante commits y Pull Requests, respetando la organización de ramas y los acuerdos del equipo.

La configuración Docker está incorporada en la rama `feature/backend-foundation`:

- `docker-compose.yml`
- `.env.example`
- `.gitignore`

La carpeta `docs/` conserva las fuentes y antecedentes. Este README resume su contenido; no sustituye el requerimiento oficial ni formaliza acuerdos del equipo.

Mantener las minutas originales y distinguir propuestas, decisiones de PM y acuerdos colectivos al actualizar la documentación.