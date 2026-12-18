# Startup CRM

Proyecto de simulación laboral No Country · S-1226 · Equipo 3.

**Estado al 14 de diciembre de 2026:** Sprint 1 iniciado, planning asíncrono en curso. Project Manager: Tara Campos Padilla.

## Producto

CRM web omnicanal para startups y pequeños equipos comerciales de distintos sectores. Centraliza conversaciones por WhatsApp y correo electrónico, organiza leads y clientes, automatiza seguimientos y facilita la colaboración y la consulta de indicadores comerciales.

La propuesta de producto aprobada por la PM, pendiente de ratificación del equipo, contempla:
- Multiempresa básico, con aislamiento de datos, usuarios, canales y configuraciones.
- Administradores y agentes comerciales como usuarios internos; leads y clientes como contactos externos sin acceso a la plataforma.
- Contactos únicos con historial multicanal, responsable asignable y conservación del historial al convertir un lead en cliente.
- Separación entre tipo de contacto y estado comercial; estados definitivos por acordar.
- Exclusión de facturación, suscripciones, contabilidad, inventario y otros procesos ERP.

## Requerimientos oficiales

El brief exige gestión de contactos y segmentación por funnel, WhatsApp Cloud API, correo mediante SMTP o Brevo, envío y registro de emails con etiquetas y plantillas, recordatorios automáticos, panel de métricas (contactos activos, mensajes enviados, tasa de respuesta), exportación CSV o PDF, etiquetas, vistas y filtros guardados.

Entregables: prototipo funcional, panel de métricas, documentación de endpoints y guía de instalación. No exige explícitamente IA generativa, Kanban ni un motor generalista de automatización. El alcance detallado del MVP todavía no está aprobado.

## Equipo

| Integrante | Rol registrado |
| --- | --- |
| Tara Campos Padilla | Project Manager |
| Rider Manrique Manrique Cueto | Backend |
| Wilson Acevedo Molinares | Backend |
| Sonny Pimentel | Full Stack |
| Carla Vallejos Ari | Full Stack |
| Héctor Alonso Esquivel Rodríguez | Backend |
| Joams Mogro | Full Stack |
| Yerko Bryan Reyes Ávila | Project Manager |

La distribución efectiva de responsabilidades y los horarios permanecen pendientes de acuerdo. Colombia (UTC-5) es la referencia horaria propuesta.

## Calendario

| Etapa | Fechas |
| --- | --- |
| Semana 0 | 7–13 dic. 2026 |
| Sprint 1 | 14–20 dic. 2026 |
| Sprint 2 | 21–27 dic. 2026 |
| Sprint 3 | 28 dic. 2026–3 ene. 2027 |
| Sprint 4 / cierre | 4–11 ene. 2027 |

Hitos de Sprint 1: planning y carga de entregables el lunes 14, daily el martes 15, demo obligatoria el jueves 17 y checkpoint el viernes 18. El alcance de la demo está pendiente. El planning asíncrono no implica por sí mismo cumplimiento formal de la reunión obligatoria.

## Arquitectura y tecnología: discusión abierta

Propuesta inicial de Semana 0: Java 21, Spring Boot, React + Vite, PostgreSQL, Spring Security/JWT, Swagger/OpenAPI, Git/GitHub y Docker. No ratificada.

Criterios de evaluación: presupuesto objetivo de 0 USD, HTTPS público, evitar cobros automáticos y dependencia de créditos agotables, minimizar complejidad operativa y validar disponibilidad para webhooks y procesos asíncronos.

| Alternativa | Frontend | Backend | Datos |
| --- | --- | --- | --- |
| A | Render / React + Vite | Render: Java, Node.js, FastAPI o Rust | Supabase o Neon |
| B | Vercel / React + Vite | Vercel Functions: Node.js o Python | Supabase o Neon |
| C | Cloudflare / React + Vite | Workers JS/TS | Supabase o Neon |
| D | Cloudflare / React + Vite | Supabase Edge Functions | Supabase PostgreSQL, Auth, Realtime y Cron |

Las alternativas no constituyen decisiones. Se deben validar cuotas, costos de integraciones, disponibilidad, seguridad y aislamiento multiempresa antes de elegir. Ya existe un scaffolding inicial de frontend para desarrollo local; la arquitectura de producción, los contratos API y la integración real con Supabase siguen pendientes de aprobación.

## Prioridades abiertas

Acordar horario, arquitectura y responsables; definir alcance MVP y demo del jueves 17; concretar backlog, criterios de aceptación y entregables por sprint. La planificación preliminar se conserva en la documentación y no representa compromisos aprobados.

## Documentación

| Documento | Contenido y estado |
| --- | --- |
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

## Repositorio

[No-Country-simulation/s-1226-equipo-3](https://github.com/No-Country-simulation/s-1226-equipo-3). Rama principal: `main`. La estructura de ramas, CI/CD y arquitectura de aplicación sigue pendiente de definición.

La carpeta `docs/` conserva las fuentes y antecedentes. Este README resume su contenido; no sustituye el requerimiento oficial ni formaliza acuerdos del equipo. Mantener las minutas originales y distinguir propuestas, decisiones de PM y acuerdos colectivos al actualizar la documentación.

## Inicio del frontend

Requiere Node.js y npm. Desde la raíz del repositorio:

```bash
npm install
npm run dev
```

El proyecto usa React, TypeScript, Vite, Tailwind CSS, React Router y lucide-react. La aplicación inicia con dos empresas de demostración aisladas; los selectores de desarrollo del encabezado permiten cambiar de empresa y rol. Para habilitar el cliente de Supabase, copia `.env.example` a `.env` y completa `VITE_SUPABASE_URL` y `VITE_SUPABASE_ANON_KEY`. Sin esas variables, el demo funciona con datos locales.

El modelo TypeScript está en `src/shared/types/crm.types.ts`; el estado multiempresa de demostración vive en `src/app/`. El archivo `public/_redirects` configura el fallback de rutas de Cloudflare Pages.
