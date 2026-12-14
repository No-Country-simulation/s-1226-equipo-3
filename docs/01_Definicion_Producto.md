# Startup CRM — Definición del producto

**Fecha:** 14 de diciembre de 2026  
**Estado:** Aprobado por Project Manager (Tara Padilla); pendiente de socialización y acuerdo con el equipo.

## 1. Definición del producto

- **Nombre:** Startup CRM.
- **Público objetivo:** Startups y pequeños equipos comerciales de diferentes sectores económicos.
- **Problema de negocio:** La dispersión de las comunicaciones, la dificultad para organizar los contactos comerciales, la pérdida de oportunidades por falta de seguimiento y la poca visibilidad sobre la gestión comercial.
- **Solución propuesta:** Una plataforma web de gestión comercial omnicanal que permita centralizar las comunicaciones mediante WhatsApp y correo electrónico, gestionar leads y clientes, automatizar seguimientos y facilitar el trabajo colaborativo.
- **Propuesta de valor:** Simplificar la gestión de las relaciones comerciales, reducir la pérdida de oportunidades y facilitar la toma de decisiones mediante indicadores de gestión.
- **Alcance de negocio:** Gestión de relaciones comerciales, sin pretender abarcar procesos administrativos, contables, financieros o de inventario.

## 2. Actores del sistema y responsabilidades

| Actor | Responsabilidades |
| --- | --- |
| Administrador | Gestionar usuarios, permisos, canales de comunicación, configuraciones y métricas generales. |
| Agente comercial | Gestionar contactos, conversaciones, estados comerciales, tareas y seguimientos. |
| Lead | Potencial cliente que interactúa con la empresa mediante WhatsApp o correo electrónico. |
| Cliente | Contacto que ya tiene una relación comercial establecida con la empresa. |

### Decisiones funcionales aprobadas

- Administrador y agente comercial son usuarios internos con acceso al CRM.
- Leads y clientes son contactos externos que no necesitan registrarse ni acceder a la plataforma.
- Un lead puede convertirse en cliente sin perder su historial de conversaciones y seguimientos.
- Un administrador también puede realizar funciones de agente comercial.
- Los agentes pueden colaborar en la gestión de contactos, aunque cada contacto puede tener un responsable asignado.

### Enfoque multiempresa

Se aprueba una implementación multiempresa básica (multi-tenant). Diferentes empresas utilizan la misma plataforma, con usuarios, contactos, canales y configuraciones independientes. No se incorporan suscripciones, facturación ni planes comerciales.

## 3. Flujo funcional del producto

1. **Configuración de la empresa:** usuarios, agentes, canales y parámetros comerciales.
2. **Canales de comunicación:** WhatsApp y correo electrónico.
3. **Captación e identificación del contacto:** registro manual o identificación mediante los canales de comunicación.
4. **Gestión comercial:** asignación de responsable, clasificación, conversaciones e historial.
5. **Seguimiento y automatización:** tareas, recordatorios y alertas comerciales. Esta actividad se retroalimenta con la gestión comercial.
6. **Evolución de la relación comercial:** conversión de leads y seguimiento de clientes existentes.
7. **Analítica y reportes:** indicadores, métricas y exportación de información.

### Reglas generales del producto

- Cada empresa administra independientemente sus datos, usuarios, canales y configuraciones.
- Un contacto puede interactuar por diferentes canales sin duplicar su registro.
- Las conversaciones, tareas y seguimientos quedan asociados al contacto.
- Un contacto puede tener un agente responsable y conservar su historial si cambia de responsable.
- La conversión de un lead en cliente no implica finalizar su gestión comercial.
- La analítica se alimenta de las operaciones reales del CRM.

### Tipo de contacto y estado comercial

Se aprueba separar el tipo de contacto de su estado comercial.

| Tipo de contacto | Posibles estados comerciales |
| --- | --- |
| Lead | Nuevo, contactado, en seguimiento, descartado. |
| Cliente | Activo, en seguimiento, inactivo. |

Los estados específicos son ilustrativos y están pendientes de definición definitiva. Esta separación permite segmentar los dos tipos de contactos solicitados por el cliente sin limitar el seguimiento comercial a la captación de nuevos clientes.

## 4. Fuentes y límites de aprobación

- Requerimiento oficial: Startup CRM.pdf.
- Antecedentes del equipo: Minuta_01_Startup_CRM_2026-12-10.md y Minuta_02_Startup_CRM_2026-12-11.md.
- Definiciones de producto aprobadas por Tara Padilla el 14 de diciembre de 2026.

El enfoque multiempresa, los roles internos y los límites del alcance de negocio son decisiones de producto, no exigencias explícitas del cliente. Este documento no formaliza acuerdos del equipo ni aprueba aún los módulos funcionales, el alcance detallado del MVP, la arquitectura, el stack, la distribución de responsabilidades o la planificación por sprints.
