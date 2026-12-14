# Startup CRM — Estado del proyecto y continuidad del Sprint Planning 1

**Corte:** lunes 14 de diciembre de 2026, después de las intervenciones de la tarde en Discord.  
**PM:** Tara Campos Padilla.  
**Estado:** Sprint 1 iniciado; planning asíncrono en curso, no cerrado.

## 1. Propósito y fuentes de continuidad

Este documento permite retomar el proyecto en otra conversación sin repetir investigaciones ni confundir propuestas con decisiones. Leer conjuntamente:
- Startup CRM.pdf (requerimiento oficial).
- Minuta_01_Startup_CRM_2026-12-10.md y Minuta_02_Startup_CRM_2026-12-11.md (antecedentes).
- 01_Definicion_Producto.md (definiciones aprobadas por Tara).
- 03_Equipo_Disponibilidad_y_Participacion.md (perfiles y comunicaciones).
La aprobación de Tara como PM no equivale a ratificación del equipo. No dar por aprobada ninguna propuesta técnica por el hecho de aparecer en este informe.

## 2. Calendario y situación operativa

Semana 0: organización, del 7 al 13 de diciembre. Sprint 1: 14–20 de diciembre; Sprint 2: 21–27 de diciembre; Sprint 3: 28 de diciembre–3 de enero; Sprint 4: 4–11 de enero de 2027 (ventana de cierre). El calendario mostrado confirma cuatro sprints y cierre el 11 de enero.
Hitos visibles de esta semana: lunes 14 carga de entregables y planning obligatorio; martes 15 daily; jueves 17 demo obligatoria; viernes 18 checkpoint y cierre de reubicaciones. No se verificaron los hitos detallados de las semanas posteriores.
Navidad y Año Nuevo afectan la capacidad disponible. La planificación debe considerar que la primera demo es el jueves 17, no el domingo.
El planning presencial del lunes no se concretó por falta de horario común y asistencia. Tara publicó una votación de horarios y abrió discusiones asíncronas. No consta todavía resultado definitivo. No interpretar el planning asíncrono como cumplimiento formal de la reunión obligatoria sin verificar las reglas de No Country.

## 3. Decisiones de producto aprobadas por la PM

La fuente rectora es 01_Definicion_Producto.md. Se aprobaron:
- CRM web de gestión comercial omnicanal para startups y pequeños equipos comerciales de diferentes industrias.
- Centralizar WhatsApp y correo, gestionar relaciones con leads/clientes, automatizar seguimientos, colaborar y consultar indicadores.
- Actores internos: administrador y agente comercial; externos: lead y cliente, sin acceso al CRM.
- Multiempresa básico (multi-tenant), con aislamiento de usuarios, datos, canales y configuraciones; sin suscripciones ni facturación.
- Flujo: configuración de empresa, canales, captación/identificación, gestión comercial, seguimiento, evolución de relación, analítica.
- Historial conservado al convertir un lead en cliente o reasignar responsable; un contacto puede usar múltiples canales sin duplicarse.
- Separar tipo de contacto (lead/cliente) de estado comercial. Estados específicos aún ilustrativos.
- Excluir ERP, contabilidad, inventario y procesos financieros.
Se generaron tres infografías (definición, actores/multiempresa, flujo) y Tara confirmó que las publicó en el canal de Project Manager, como propuesta para discusión colectiva. No consta ratificación posterior del equipo.

## 4. Requerimiento oficial y alcance pendiente

Obligaciones del brief: gestión de contactos y segmentación por estado del funnel; integración WhatsApp Cloud API y correo (SMTP o Brevo); envío y registro de emails con etiquetas y plantillas; recordatorios automáticos de tareas/seguimientos; panel de métricas (contactos activos, mensajes enviados, tasa de respuesta); exportación CSV o PDF; etiquetas, vistas y filtros guardados; colaboración y experiencia simple/asincrónica; prototipo funcional, documentación de endpoints y guía de instalación.
No exige explícitamente LLM, agentes de IA, Kanban ni un motor de automatización generalista. Recepción de correo, permisos detallados, estados del funnel y fórmulas de KPIs requieren definición. Diferenciar IA como herramienta de desarrollo de IA como funcionalidad del producto.
Se discutieron módulos y posibles diferenciales, pero el MVP detallado no fue aprobado. CSV como primera opción, bandeja unificada, alertas, priorización inteligente y respuestas sugeridas son propuestas, no compromisos. No se requiere un frente independiente de Data Science en esta etapa.

## 5. Decisiones y debate técnico

Semana 0: propuesta de Java 21 + Spring Boot, React + Vite, PostgreSQL, Spring Security + JWT, Swagger/OpenAPI, Git/GitHub y Docker. Héctor y Carla expresaron conformidad. No hay ratificación definitiva.
Tara señaló que debe validarse la arquitectura completa (frontend, backend, BD, despliegue e integraciones), no elegir frameworks aislados. No se debe trasladar a la PM la obligación de pagar infraestructura ni asumir toda su configuración. Criterio de trabajo: presupuesto 0 USD, sin depender de créditos monetarios agotables, evitar cobros automáticos, HTTPS público, mínima complejidad operativa y desarrollo asistido por IA. La disponibilidad durante evaluación y procesos asíncronos debe comprobarse.
Se planteó al equipo en Discord la duda sobre Spring Boot: Render Free ofrece hosting gratuito pero con RAM limitada y suspensión por inactividad, lo que puede afectar webhooks y tareas programadas. Tara confirmó envío.
Se discutió mantener React + Vite y PostgreSQL como puntos de partida, no decisiones cerradas. Node.js/JS/TS, Python/FastAPI, Rust y serverless son alternativas abiertas. No confundir serverless (modelo de ejecución) con lenguaje/framework. No existe prueba comparativa de productividad del equipo con Claude.
Monolito modular, repositorio único o separado, servicios gestionados y arquitectura simple se discutieron, pero no se aprobaron como diseño definitivo. La experiencia de Tara en Zendarma motivó cuestionar complejidad innecesaria; no es evidencia de que una tecnología concreta sea superior.

## 6. Alternativas completas presentadas para discusión

| Opción | Frontend | Backend | Datos |
| --- | --- | --- | --- |
| A | Render, React + Vite | Render: Java/Spring Boot, Node.js, Python/FastAPI o Rust | PostgreSQL Supabase o Neon |
| B | Vercel, React + Vite | Vercel Functions: Node.js o Python | PostgreSQL Supabase o Neon |
| C | Cloudflare Workers, React + Vite | Workers: JS/TS | PostgreSQL Supabase o Neon |
| D | Cloudflare, React + Vite | Supabase Edge Functions (TypeScript/Deno) | Supabase PostgreSQL, Auth, Realtime y Cron |

Se preparó el mensaje de alternativas tecnológicas para Discord. El usuario no confirmó explícitamente su envío; verificar antes de repetirlo. El mensaje solicita experiencia, opiniones y herramientas de IA, no votación vinculante.
Render: candidato, 512 MB y suspensión tras 15 minutos según investigación previa; PostgreSQL gratuito expira a 30 días y no es recomendable para continuidad. Render MySQL persistente implica almacenamiento de pago.
Railway: descartado por dependencia de créditos de consumo. Oracle Always Free: descartado como solución principal por falta efectiva de capacidad; Tara intenta conseguir instancia desde octubre sin éxito. Koyeb: explorado, no seleccionado.
Vercel Hobby: candidato por repositorio público; limitaciones de colaboración administrativa, uso no comercial y posible autorización de integración en organización GitHub. No se probó la conexión; verificar términos actuales, no asumir aprobación.
Cloudflare Workers: candidato sin servidor permanente, sujeto a límites de CPU/peticiones y compatibilidad del runtime.
Supabase: alternativa BaaS con Auth, PostgreSQL, Realtime, Cron, Edge Functions; reduce trabajo repetitivo, pero exige diseño y pruebas de aislamiento multiempresa (RLS), migraciones, secretos y lógica de negocio. Puede pausarse por inactividad. Su CLI y soporte para agentes de programación se discutieron; no se configuraron.
Neon: alternativa PostgreSQL. Redis/Upstash puede complementar, no se propone como BD principal. MySQL/TiDB se exploró sin aprobarlo. Latencia entre backend y BD: elegir regiones cercanas, usar pooling y medir; las Edge Functions tampoco garantizan por sí mismas proximidad.
Toda información comercial procede de investigación discutida en el chat y no de pruebas de despliegue; volver a comprobar cuotas y condiciones antes de comprometerse. Referencias: https://render.com/docs/free ; https://vercel.com/docs/plans/hobby ; https://vercel.com/docs/git ; https://supabase.com/pricing ; https://neon.com/ ; https://developers.cloudflare.com/workers/platform/limits/ .
Pendiente comprobar costos/cuotas de WhatsApp Cloud API y Brevo/SMTP, recepción de webhooks, recordatorios, tiempo real, rendimiento y disponibilidad. No se garantiza aún costo total cero.

## 7. Repositorio

https://github.com/No-Country-simulation/s-1226-equipo-3
Verificado mediante GitHub el 14 de diciembre: organización No-Country-simulation, público, rama por defecto main, tamaño 0 KB, permisos admin/maintain/push/pull/triage en la cuenta conectada. No se realizaron cambios. No se comprobó instalación de Vercel ni otras integraciones de terceros. No se definió estructura de ramas, repositorios o CI/CD.

## 8. Planning asíncrono: estado real

| Tema | Estado |
| --- | --- |
| Definición de producto | Aprobada por PM, publicada para validación del equipo |
| Actores, multiempresa y flujo | Aprobados por PM, publicados |
| Horarios | Votación publicada; consulta a Héctor enviada; sin consenso |
| Stack Semana 0 | Propuesto, no aprobado |
| Riesgo de infraestructura Java | Consulta enviada |
| Alternativas arquitectónicas | Investigadas, mensaje preparado; envío no confirmado |
| Distribución del equipo | Mensaje preliminar preparado; aceptación individual no confirmada |
| Alcance detallado MVP | Pendiente |
| Roadmap de entregables por sprint | Borrador de discusión, pendiente aprobación |
| Backlog, responsables y criterios de aceptación | Pendientes |
| Demo del jueves 17 | Alcance pendiente |

Propuesta de organización preparada: Rider backend; Wilson backend y apoyo BD; Sonny backend/análisis técnico; Carla frontend; Héctor backend/infraestructura; Joams full stack según preferencias. Ninguna asignación aceptada todavía. No se dispone de confirmación explícita de envío del último mensaje. No confundir roles registrados con competencias verificadas.
Áreas que requieren responsables: frontend, backend, BD, arquitectura/integraciones, infraestructura/despliegue. No hay responsable formal de ninguna de estas áreas. No se necesita Data Science como frente separado ahora.

## 9. Borradores de ejecución (NO aprobados)

Se sugirió adelantar trabajo independiente del stack: frontend: navegación, pantallas y flujos; backend: módulos, reglas y contratos API; BD: modelo ER multiempresa; infraestructura: validar hosting gratuito; integraciones: comprobar WhatsApp y email; PM: alcance, backlog, planificación. Son candidatos a entregables, no tareas asignadas.
Roadmap discutido: S1 fundamentos y primer flujo de contactos, prueba de integraciones; S2 CRM omnicanal, funnel y comunicación; S3 seguimientos, métricas, personalización y exportación para cerrar MVP; S4 estabilidad, despliegue, documentación, demo y posibles diferenciales. Tara indicó que las propuestas previas no estaban aprobadas. No convertir este roadmap en compromiso sin validación.
Objetivo de aceptación final discutido: configurar empresa y agentes, recibir WhatsApp real, identificar contacto, responder, enviar email con plantilla, segmentar, asignar, programar recordatorio, convertir lead conservando historial, consultar métricas/exportar y comprobar aislamiento multiempresa. Aún no aprobado como criterio formal.

## 10. Punto exacto para retomar

Esperar/revisar respuestas de Discord sobre horarios, stack/infraestructura y distribución preliminar. Mientras se reciben, la PM puede avanzar en el alcance MVP y preparar entregables verificables del primer sprint, sin asumir arquitectura ni responsables. Próxima decisión sugerida: definir el objetivo de la demo del jueves y concretar el alcance funcional mínimo, teniendo en cuenta las respuestas del equipo.
Método de trabajo con Tara: presentar una propuesta, discutirla y esperar su aprobación antes de documentarla como decisión o redactar mensajes para el equipo. No enviar mensajes ni cambiar archivos/repositorios sin solicitud. Mantener continuidad, evitar análisis repetidos y distinguir decisiones aprobadas de hipótesis.
