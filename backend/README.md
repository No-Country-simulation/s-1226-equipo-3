# Startup CRM – Backend

Backend de Startup CRM, una aplicación web para centralizar contactos, clientes y comunicaciones de equipos comerciales.

## Stack

- Java 21
- Spring Boot 4.2
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway
- Maven
- Docker (PostgreSQL local)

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

## Estructura

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/startupcrm/backend/
│   │   │   ├── common/       # BaseEntity, health, errores
│   │   │   ├── company/      # Company
│   │   │   ├── config/       # Beans y seed local
│   │   │   ├── contact/      # DTOs de contacto
│   │   │   ├── funnel/       # FunnelStage
│   │   │   ├── tag/          # Tag
│   │   │   └── user/         # User, UserRole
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

Fundación del MVP: esquema multi-tenant, entidades base (`Company`, `User`, `FunnelStage`, `Tag`), seed local, health y configuración de Flyway. Los módulos de autenticación, contactos, inbox, tareas y dashboard se implementan a continuación según el plan adaptado.
