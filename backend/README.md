# Startup CRM - Backend

Backend de Startup CRM, una aplicación para la gestión comercial de startups y
equipos pequeños.

## Requisitos

- JDK 21.
- Docker Desktop con Docker Compose.
- Git.

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven.

## Tecnologías

- Java 21 y Spring Boot 4.2.0.
- Spring MVC, Spring Data JPA / Hibernate y Jakarta Bean Validation.
- PostgreSQL 18.
- springdoc-openapi 3.3.0 para OpenAPI 3 y Swagger UI.
- Contrato de proveedores mock de email y WhatsApp, sin integraciones externas.

## Configuración local

Desde la raíz del repositorio, crea tu archivo local de variables:

```powershell
Copy-Item .env.example .env
```

Edita `.env` y reemplaza `DB_PASSWORD` por una clave propia. No guardes
credenciales reales en Git. La configuración de aplicación está en
`backend/src/main/resources/application.properties`.

Variables utilizadas:

| Variable | Uso | Valor por defecto |
| --- | --- | --- |
| `DB_URL` | URL JDBC que utiliza el backend | `jdbc:postgresql://localhost:5433/startup_crm_db` |
| `DB_USERNAME` | Usuario de PostgreSQL que utiliza el backend | `startupcrm` |
| `DB_PASSWORD` | Contraseña de PostgreSQL para backend y Compose | Sin valor; debe definirse |
| `POSTGRES_DB` | Base inicializada por Docker Compose | `startup_crm_db` |
| `POSTGRES_USER` | Usuario inicializado por Docker Compose | `startupcrm` |
| `POSTGRES_PORT` | Puerto local publicado por Docker Compose | `5433` |

El archivo `.env` es leído automáticamente por Docker Compose, pero no exporta
variables al proceso del backend que se ejecuta en el host. Define las variables
de `DB_*` en la terminal antes de iniciar la aplicación.

## Iniciar PostgreSQL

Desde la raíz del repositorio:

```powershell
docker compose up -d db
```

Para comprobar el contenedor:

```powershell
docker compose ps
```

Compose publica PostgreSQL en `localhost:5433`, según `POSTGRES_PORT`.
Si modificas ese puerto, actualiza también `DB_URL` para que Spring Boot se
conecte al puerto publicado.

## Ejecutar el backend

Desde la raíz del repositorio, en PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/startup_crm_db"
$env:DB_USERNAME = "startupcrm"
$env:DB_PASSWORD = "la misma clave configurada en .env"
Set-Location backend
.\mvnw.cmd spring-boot:run
```

El servidor escucha en `http://localhost:8080`.

## OpenAPI y Swagger UI

Con el backend iniciado:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- OpenAPI YAML: <http://localhost:8080/v3/api-docs.yaml>

La rama actual no contiene controladores REST. Por ello, OpenAPI no enumera
rutas de negocio y Swagger UI no ofrece operaciones para ejecutar. No se
documentan rutas ficticias. Los ejemplos de abajo reflejan los DTOs existentes;
no son operaciones HTTP disponibles hasta que se implementen sus controladores.
Los esquemas y ejemplos quedan publicados en `components.schemas` y
`components.examples` del documento OpenAPI.

## DTOs existentes: ejemplos de contrato

### ContactCreateRequest

El nombre es obligatorio y admite hasta 150 caracteres; `type` y
`funnelStageId` son obligatorios; `funnelStageId` debe ser positivo. Email,
teléfono, empresa, responsable y etiquetas tienen límites/validaciones definidos
por el DTO.

| Campo | Validación |
| --- | --- |
| `fullName` | Obligatorio, no vacío, hasta 150 caracteres. |
| `email` | Opcional; si se informa debe tener formato email y hasta 150 caracteres. |
| `phone` | Opcional, hasta 30 caracteres. |
| `company` | Opcional, hasta 150 caracteres. |
| `notes` | Opcional, sin límite declarado en el DTO. |
| `type` | Obligatorio: `LEAD` o `CUSTOMER`. |
| `funnelStageId` | Obligatorio y positivo. |
| `assignedToUserId` | Opcional y positivo. |
| `tags` | Opcional; hasta 50 elementos, cada uno no vacío y hasta 80 caracteres. |

```json
{
  "fullName": "Maria Lopez",
  "email": "maria@example.com",
  "phone": "+5491112345678",
  "company": "Acme",
  "notes": "Interesada en el producto",
  "type": "LEAD",
  "funnelStageId": 1,
  "assignedToUserId": 2,
  "tags": ["startup"]
}
```

### ContactResponse

```json
{
  "id": 42,
  "fullName": "Maria Lopez",
  "email": "maria@example.com",
  "phone": "+5491112345678",
  "company": "Acme",
  "notes": "Interesada en el producto",
  "type": "LEAD",
  "funnelStageId": 1,
  "commercialStatus": "En seguimiento",
  "assignedToUserId": 2,
  "tags": ["startup"]
}
```

`ContactUpdateRequest` utiliza los mismos campos que `ContactCreateRequest`.
Estos ejemplos describen las estructuras Java existentes; no implican que haya
una ruta de creación, actualización o consulta de contactos.
`commercialStatus` es texto libre en el DTO actual; el valor del ejemplo no
define un catálogo de estados.

## Formato de errores

Cuando un controlador invoque el manejador global, la respuesta usa esta
estructura (`validationErrors` puede estar vacío). Los valores de `path` en
los ejemplos son ilustrativos; no corresponden a rutas implementadas.

```json
{
  "timestamp": "2026-12-23T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/ruta/solicitada",
  "validationErrors": {
    "fullName": "must not be blank"
  }
}
```

El `ApiExceptionHandler` actual produce:

- `400 Bad Request` para errores de validación y cuerpos JSON no legibles.
  Los cuerpos JSON inválidos llevan `validationErrors: {}`.
- `404 Not Found` para `ResourceNotFoundException`.

Ejemplo de error 404:

```json
{
  "timestamp": "2026-12-23T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Contact not found",
  "path": "/ruta/ilustrativa/recurso-inexistente",
  "validationErrors": {}
}
```

No hay endpoints de negocio actualmente que devuelvan estos errores. El
manejador global no define por ahora una respuesta específica para `403`.

## Contrato de canales (mock local)

`ChannelProvider` abstrae el envío y sus tipos `EMAIL` y `WHATSAPP`. Los mocks
devuelven `ACCEPTED` y un identificador local con prefijo `mock-`; esto solo
representa la aceptación simulada por el proveedor y **no envía** emails ni
mensajes de WhatsApp. `ProviderResponse` también permite representar un rechazo
con su motivo. No hay endpoints ni persistencia para conversaciones o mensajes.

## Tests y empaquetado

Desde `backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package
```

La persistencia actual usa `spring.jpa.hibernate.ddl-auto=update`; no hay
migraciones SQL en el proyecto.