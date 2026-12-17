# Microservicios bancarios

## 1. Descripción y objetivos

Solución de referencia para administrar clientes, cuentas, movimientos y estados de cuenta mediante dos microservicios independientes. El diseño prioriza consistencia financiera, datos aislados por servicio, mensajería asíncrona y facilidad de ejecución local.

## 2. Arquitectura general

`customers-service` administra personas/clientes; `accounts-service` administra referencias locales de clientes, cuentas, movimientos y reportes. Cada servicio es dueño de su base de datos. No hay relaciones JPA ni consultas síncronas entre servicios. El detalle de decisiones, contratos, modelo lógico y riesgos está en [ARCHITECTURE.md](ARCHITECTURE.md).

```mermaid
flowchart LR
    User[API Client] --> CS[customers-service]
    User --> AS[accounts-service]
    CS --> CDB[(customers database)]
    AS --> ADB[(accounts database)]
    CS --> OB[Transactional outbox]
    OB --> MQ{{RabbitMQ customer.lifecycle}}
    MQ --> AS
```

La creación/actualización del cliente y su evento outbox se confirman juntos. RabbitMQ entrega al menos una vez; el consumidor deduplica por `eventId` y valida `aggregateVersion`. Las operaciones financieras bloquean la cuenta, actualizan su saldo e insertan el movimiento en una transacción SQL. El saldo disponible nunca puede ser negativo.

## 3. Tecnología y estructura

Java 21, Spring Boot 3.4, Spring MVC, Spring Data JPA, PostgreSQL 18.4, Flyway, RabbitMQ, Maven, JUnit 5, Mockito, Testcontainers, Karate DSL, Springdoc OpenAPI y Docker Compose.

```text
customers-service/  Servicio de clientes, migraciones y pruebas
accounts-service/   Servicio de cuentas, movimientos y reportes
database/           Script de referencia y configuración de bases
postman/            Colección Postman
docker-compose.yml  Despliegue local
ARCHITECTURE.md     Decisiones y diagramas
```

## 4. Requisitos y configuración

Se requiere Docker Compose v2 y Java 21/Maven 3.9+ para compilar y ejecutar pruebas localmente. Para desplegar:

```powershell
Copy-Item .env.example .env
docker compose up --build
docker compose down
```

Los valores de `.env.example` son exclusivamente de desarrollo; reemplácelos antes de usar cualquier entorno compartido. PostgreSQL crea dos bases, `customers` y `accounts`, con credenciales distintas mediante `database/init-databases.sql`. Este script SQL se ejecuta al inicializar un volumen PostgreSQL vacío; Flyway dentro de cada servicio es la única fuente de verdad para evolucionar los esquemas de tablas. `database/BaseDatos.sql` reutiliza las migraciones para inicializar una instalación nueva.

Docker Compose inicia PostgreSQL con zona horaria predeterminada UTC, también para los logs, incluso con un volumen existente. Una sesión puede establecer una zona horaria distinta. Tras cambiar esta configuración, `docker compose up -d` recrea el contenedor sin borrar el volumen.

Si un volumen PostgreSQL existente fue inicializado antes de crear los roles y aparece `Role "customers_user" does not exist`, la inicialización automática no vuelve a ejecutarse sobre volúmenes existentes. El script es idempotente y se puede aplicar sin borrar datos:

```powershell
docker compose up -d --force-recreate postgres
docker compose exec -T postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -v ON_ERROR_STOP=1 -f /docker-entrypoint-initdb.d/01-init-databases.sql'
docker compose up -d --build
```

## 5. URLs

| Servicio | API | OpenAPI | Swagger UI |
|---|---|---|---|
| `customers-service` | `http://localhost:8081/api/v1/customers` | `http://localhost:8081/api-docs` | `http://localhost:8081/swagger-ui.html` |
| `accounts-service` | `http://localhost:8082/api/v1/accounts` | `http://localhost:8082/api-docs` | `http://localhost:8082/swagger-ui.html` |
| `accounts-service` | `/api/v1/transactions`, `/api/v1/statements` | Igual puerto | Igual puerto |
| RabbitMQ | `localhost:5672` | Administración: `http://localhost:15672` | Credenciales del `.env` |

El endpoint de reporte requiere `customerId`, `startDate` y `endDate` ISO (`YYYY-MM-DD`). `page` y `size` permiten paginar movimientos. Los errores siguen `ProblemDetail`, incluyen código estable y nunca revelan stack traces ni contraseñas. Los nombres de campos y códigos técnicos permanecen en inglés; los mensajes para usuarios y los valores de enums de la API están en español. Los eventos internos mantienen sus nombres y estados en inglés.

## 6. Datos de demostración

Al levantar Compose se activa el perfil `demo`. Los clientes se crean de forma idempotente; sus contraseñas de demostración se almacenan con BCrypt. `accounts-service` espera la réplica local de clientes y crea las cuentas y movimientos una sola vez mediante claves de idempotencia. Saldos esperados: `478758` = 1425, `225487` = 700, `495878` = 15, `496825` = 0 y `585545` = 1000.

## 7. Pruebas

Pruebas unitarias (no necesitan Docker):

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
mvn test
```

Las pruebas Testcontainers en los dos módulos validan persistencia/migraciones, publicación desde outbox y consumo asíncrono con PostgreSQL y RabbitMQ reales. Se omiten automáticamente si Docker no está disponible. Karate ejecuta contra servicios ya levantados:

```powershell
mvn -Pkarate -pl accounts-service -am verify
```

Maven inicia las JVM de pruebas en UTC y las instancias PostgreSQL de Testcontainers usan UTC, sin configurar `JAVA_TOOL_OPTIONS`. Esta configuración aplica a las pruebas ejecutadas con Maven; Karate consulta los servicios de Docker Compose por separado.

La colección `postman/banking-api.postman_collection.json` incluye solicitudes CRUD, depósitos, retiros, conflicto por fondos insuficientes y estados de cuenta. Configure `customersBaseUrl`, `accountsBaseUrl`, `customerId` y `accountId` en Postman.

## 8. Decisiones, limitaciones y mejoras futuras

La estrategia JPA `JOINED` separa `Person` y `Customer`. `customerId` es UUID público, distinto del ID interno y de `idNumber`. Los movimientos son inmutables y las escrituras financieras son atómicas; se requiere una clave de idempotencia UUID por petición. Los clientes replicados pueden tardar en aparecer: durante la propagación, crear una cuenta responde `409 CUSTOMER_NOT_AVAILABLE`.

La solución aún no incorpora autenticación/autorización, límites por usuario, particionamiento, auditoría centralizada ni monitoreo distribuido. Una evolución debería agregar identidad/autorización, métricas y trazas, políticas de retención/archivo de movimientos y pruebas de carga antes de escalar infraestructura.
