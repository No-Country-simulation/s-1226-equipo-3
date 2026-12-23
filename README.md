
# Startup CRM

CRM SaaS multi-tenant orientado a startups y pequeños equipos comerciales. El objetivo es centralizar la gestión de contactos, oportunidades comerciales, conversaciones y tareas de seguimiento en una única plataforma.

## Descripción del proyecto

Startup CRM permite organizar la actividad comercial de una empresa, gestionar sus contactos y mantener un historial de las interacciones con clientes potenciales y clientes actuales.

La aplicación está pensada para equipos comerciales que necesitan trabajar de manera colaborativa, organizar sus oportunidades y realizar un seguimiento de sus actividades.

El sistema utiliza una arquitectura cliente-servidor, con un frontend independiente y una API backend.

## Objetivos

- Centralizar la información de contactos y clientes.
- Gestionar oportunidades comerciales y etapas del embudo de ventas.
- Registrar conversaciones e interacciones.
- Organizar tareas y recordatorios de seguimiento.
- Facilitar el trabajo colaborativo entre integrantes de una empresa.
- Proporcionar métricas para visualizar la actividad comercial.
- Mantener aislada la información de cada empresa mediante una arquitectura multi-tenant.

## Alcance del MVP

### Funcionalidades principales

- Autenticación y gestión de usuarios.
- Gestión de empresas y miembros.
- Administración de contactos.
- Clasificación de contactos como LEAD o CUSTOMER.
- Gestión de etapas del embudo comercial.
- Asignación de contactos a integrantes del equipo.
- Etiquetas para organizar contactos.
- Registro de conversaciones y mensajes.
- Gestión de tareas y seguimientos.
- Vistas y filtros guardados.
- Dashboard con métricas comerciales.
- Exportación de información en CSV y PDF.

### Fuera del alcance del MVP

- Facturación y suscripciones.
- Contabilidad.
- Gestión de inventario.
- ERP.
- Acceso directo al CRM para clientes externos.

## Arquitectura general

El proyecto utiliza una arquitectura separada por responsabilidades:

- **Frontend:** interfaz de usuario y comunicación con la API.
- **Backend:** lógica de negocio, autenticación, autorización y acceso a datos.
- **Base de datos:** almacenamiento persistente de la información.

### Tecnologías

| Componente | Tecnología |
|---|---|
| Backend | Java 21 |
| Framework backend | Spring Boot |
| Persistencia | Spring Data JPA / Hibernate |
| Seguridad | Spring Security |
| Autenticación | JWT |
| Base de datos | PostgreSQL |
| Migraciones | Flyway |
| API | REST |
| Documentación API | Springdoc / Swagger |
| Frontend | React |
| Herramientas frontend | Vite |
| Contenedores | Docker |
| Control de versiones | Git / GitHub |

## Estructura del repositorio

```text
s-1226-equipo-3/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/startupcrm/backend/
│   │   │   │       ├── channel/
│   │   │   │       ├── common/
│   │   │   │       ├── company/
│   │   │   │       ├── config/
│   │   │   │       ├── contact/
│   │   │   │       ├── conversation/
│   │   │   │       ├── funnel/
│   │   │   │       ├── metrics/
│   │   │   │       ├── tag/
│   │   │   │       ├── task/
│   │   │   │       └── user/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.properties
│   │   └── test/
│   │
├── frontend/
│   └── Aplicación React
│
├── docker-compose.yml
├── .env.example
└── README.md
```

La estructura puede ampliarse a medida que se incorporen nuevas funcionalidades.

## Modelo multi-tenant

Startup CRM está diseñado para permitir que distintas empresas utilicen la misma aplicación sin compartir sus datos comerciales.

Los registros pertenecientes a una empresa deben estar asociados a su correspondiente `company_id`.

La aplicación debe verificar el contexto de empresa del usuario autenticado antes de permitir operaciones sobre los recursos.

La identificación de la empresa no debe depender de un identificador enviado libremente por el frontend.

### Entidades principales

- **Company:** empresa o espacio de trabajo.
- **User:** usuario del sistema.
- **Contact:** contacto comercial.
- **FunnelStage:** etapa del embudo de ventas.
- **Tag:** etiqueta de clasificación.
- **Conversation:** conversación.
- **Message:** mensaje.
- **Task:** tarea de seguimiento.
- **SavedView:** vista o filtro guardado.

### Tipos de contacto

- `LEAD`: contacto potencial.
- `CUSTOMER`: cliente.

La conversión de un lead a cliente debe conservar el historial y las interacciones existentes.

## Requisitos para el entorno local

Antes de comenzar, instalar:

- JDK 21.
- Docker Desktop.
- Git.
- Maven o utilizar el Maven Wrapper del proyecto.
- Node.js y npm para trabajar con el frontend.
- Visual Studio Code o IntelliJ IDEA.

## Configuración de variables de entorno

El archivo `.env.example` contiene las variables de referencia para configurar el entorno local.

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

No subir el archivo `.env` a GitHub. No compartir credenciales ni contraseñas.

**Importante:** Docker Compose utiliza las variables de su archivo `.env`. Spring Boot no carga automáticamente ese archivo. Las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` deben estar disponibles en el entorno donde se ejecuta el backend.

## Base de datos PostgreSQL

El proyecto utiliza PostgreSQL ejecutado mediante Docker Compose.

Desde la raíz del repositorio:

```cmd
docker compose up -d db
```

Comprobar el estado de los contenedores:

```cmd
docker compose ps
```

Consultar los registros:

```cmd
docker compose logs db
```

La configuración local utiliza el puerto `5433` del equipo para conectarse al puerto `5432` del contenedor.

La base de datos utiliza un volumen persistente para conservar los datos.

Para detener los servicios:

```cmd
docker compose down
```

No utilizar `docker compose down -v` si se desea conservar la información de la base de datos.

## Configuración del backend

El backend está desarrollado con Java 21 y Spring Boot.

### Variables de conexión

Desde la raíz del repositorio, abrir CMD y establecer las variables:

```cmd
set "DB_URL=jdbc:postgresql://localhost:5433/startup_crm_db"
set "DB_USERNAME=startupcrm"
set "DB_PASSWORD=TU_CONTRASEÑA_LOCAL"
```

Ingresar al directorio:

```cmd
cd backend
```

### Ejecutar las pruebas

```cmd
mvnw.cmd clean test
```

### Iniciar el backend

```cmd
mvnw.cmd spring-boot:run
```

La aplicación escucha en:

`http://localhost:8080`

Para detenerla, presionar `Ctrl + C`.

### Documentación de la API

Swagger UI:

`http://localhost:8080/swagger-ui.html`

Documentación OpenAPI:

`http://localhost:8080/v3/api-docs`

La disponibilidad de los endpoints depende de la implementación y configuración actual del backend.

## Migraciones de base de datos

El proyecto utiliza Flyway para administrar las migraciones del esquema de PostgreSQL.

Las migraciones se encuentran en:

```text
backend/src/main/resources/db/migration/
```

Convención de nombres:

```text
V1__init_schema.sql
V2__nombre_de_la_migracion.sql
V3__nombre_de_la_migracion.sql
```

Cada migración aplicada debe mantenerse versionada y no debe modificarse posteriormente en una base de datos compartida o donde ya haya sido ejecutada.

Para incorporar cambios al esquema, crear una nueva migración.

Hibernate utiliza validación del esquema mediante:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

## Configuración del frontend

El frontend está desarrollado con React y Vite.

Desde una terminal:

```cmd
cd frontend
npm install
npm run dev
```

Vite informa la dirección local donde queda disponible la aplicación.

Para generar una compilación de producción:

```cmd
npm run build
```

## API y seguridad

El backend expone servicios REST para que el frontend pueda interactuar con los recursos del CRM.

La arquitectura contempla:

- Autenticación de usuarios.
- Autorización según roles.
- Protección de endpoints.
- Tokens JWT.
- Validación de datos de entrada.
- Manejo centralizado de errores.
- Aislamiento de datos por empresa.

Los permisos y las operaciones deben validarse en el backend. No se debe confiar únicamente en las restricciones de la interfaz.

## Trabajo colaborativo y Git

El repositorio utiliza GitHub para el control de versiones y la colaboración.

### Criterios de trabajo

- Mantener `main` como rama estable.
- Utilizar `develop` como rama de integración.
- Trabajar en ramas específicas para cada funcionalidad.
- Evitar realizar cambios directamente sobre `main`.
- Compartir los cambios mediante Pull Requests.
- Revisar los cambios antes de integrarlos.
- Mantener actualizadas las ramas de trabajo.

Los nombres de las ramas de trabajo deben coordinarse con el equipo para evitar divergencias.

### Flujo de trabajo recomendado

Actualizar la rama de integración:

```cmd
git checkout develop
git pull origin develop
```

Crear una rama para una nueva funcionalidad:

```cmd
git checkout -b feature/nombre-funcionalidad
```

Revisar los cambios:

```cmd
git status
```

Agregar los archivos:

```cmd
git add .
```

Crear un commit:

```cmd
git commit -m "feat: descripcion del cambio"
```

Publicar la rama:

```cmd
git push -u origin feature/nombre-funcionalidad
```

Luego, crear un Pull Request hacia la rama de integración acordada por el equipo.

### Convenciones de commits

Se recomienda utilizar Conventional Commits:

- `feat`: nueva funcionalidad.
- `fix`: corrección de errores.
- `docs`: documentación.
- `refactor`: refactorización.
- `test`: pruebas.
- `chore`: tareas de mantenimiento.

Ejemplos:

```text
feat(backend): add contact management
fix(auth): correct token validation
docs: update backend setup instructions
test(contact): add request validation tests
```

## Metodología de trabajo

El desarrollo se organiza mediante una metodología ágil, con trabajo colaborativo y entregas incrementales.

Se utilizan:

- Sprints.
- Reuniones de seguimiento.
- Discord para la comunicación del equipo.
- GitHub para el seguimiento del código.
- Pull Requests para revisar e integrar cambios.

### Planificación

| Sprint | Período |
|---|---|
| Sprint 1 | 14 al 20 de diciembre |
| Sprint 2 | 21 al 27 de diciembre |
| Sprint 3 | 28 de diciembre al 3 de enero |
| Sprint 4 | 4 al 11 de enero |

Las tareas y prioridades pueden ajustarse de acuerdo con los avances y acuerdos del equipo.

## Buenas prácticas

- No subir archivos `.env`.
- No compartir contraseñas ni tokens.
- No modificar migraciones que ya fueron aplicadas.
- Validar los datos recibidos por la API.
- Mantener el aislamiento multi-tenant.
- Evitar consultas que expongan datos de otras empresas.
- Escribir pruebas para las funcionalidades nuevas.
- Mantener actualizada la documentación.
- Revisar los cambios antes de abrir un Pull Request.
- No integrar código sin comprobar su compatibilidad con el resto del proyecto.

## Repositorio

Proyecto:

https://github.com/No-Country-simulation/s-1226-equipo-3

## Estado del proyecto

Startup CRM se encuentra en desarrollo dentro de la simulación de No Country.

La implementación se realiza de manera incremental, integrando el backend y el frontend mediante una API REST y una base de datos PostgreSQL.

Este documento funciona como guía general para configurar el entorno, comprender la arquitectura y colaborar en el desarrollo.
