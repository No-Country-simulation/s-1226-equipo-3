# Startup CRM – Backend

Backend de Startup CRM, una aplicación web orientada a centralizar la gestión de contactos, clientes y comunicaciones de equipos comerciales.

## Tecnologías

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- Docker

## Requisitos

- JDK 21
- Docker Desktop
- Git

## Base de datos

El proyecto utiliza PostgreSQL.

Para el entorno local, se puede iniciar una instancia mediante Docker:

```bash
docker run -d --name startup-crm-db --restart unless-stopped -e POSTGRES_DB=startup_crm_db -e POSTGRES_USER=startupcrm -e POSTGRES_PASSWORD=TU_PASSWORD -p 5433:5432 -v startup_crm_data:/var/lib/postgresql postgres:18
```

Configurar las siguientes variables de entorno:

- `DB_URL`: URL de conexión a PostgreSQL.
- `DB_USERNAME`: usuario de la base de datos.
- `DB_PASSWORD`: contraseña de la base de datos.

## Configuración local

La configuración se encuentra en:

`src/main/resources/application.properties`

No guardar contraseñas ni credenciales reales en el repositorio.

## Ejecutar el backend

En Windows (CMD):

```cmd
set DB_PASSWORD=TU_PASSWORD
mvnw.cmd spring-boot:run
```

El servidor se inicia en:

`http://localhost:8080`

## Compilar el proyecto

```cmd
mvnw.cmd clean package
```

## Estructura

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/startupcrm/backend/
│   │   └── resources/
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Estado del desarrollo

Proyecto en etapa inicial de desarrollo. Los módulos, endpoints y funcionalidades se incorporarán progresivamente según las definiciones del equipo.