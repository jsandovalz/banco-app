# Banco App

Aplicacion bancaria full-stack:

- **Backend**: Java 17 + Spring Boot 3 + JPA + MySQL 8 + MapStruct + Lombok + OpenPDF
- **Frontend**: Angular 17 (standalone components, signals) + Jest
- **Despliegue**: Docker Compose (MySQL + Backend + Frontend con Nginx)
- **Validador API**: Coleccion Postman v2.1 (compatible v9.13.2)

## Estructura

```
banco-app/
  backend/                # Spring Boot
  frontend/               # Angular 17
  postman/                # Coleccion + environment de validacion
  BaseDatos.sql           # Script de creacion + datos de ejemplo
  docker-compose.yml      # Orquesta MySQL + backend + frontend
```

## Patrones y buenas practicas aplicadas

- **MVC** con capas: controller -> service -> repository -> entity.
- **DTO + MapStruct** para no exponer entidades (ClientRequest/Response, etc.).
- **Strategy** para la logica de movimientos (`DepositStrategy`, `WithdrawStrategy`) con un `TransactionStrategyFactory` que indexa los beans por tipo.
- **Singleton de configuracion** via `@ConfigurationProperties` (`BankProperties`).
- **Exception Handler global** (`GlobalExceptionHandler`) que devuelve un `ApiError` uniforme.
- **Validaciones a nivel de modelo** con `jakarta.validation` (`@NotBlank`, `@Min`, `@Pattern`, `@DecimalMin`, etc.) tanto en entidades como en DTOs.
- **Programacion funcional** con streams, `Predicate`, `map/filter/reduce` y lambdas en servicios y reportes.
- **Herencia JPA JOINED**: `Cliente` extiende `Persona`.
- **Pruebas unitarias** con JUnit 5, Mockito y MockMvc; tests de servicios y de controladores.

## Endpoints principales

| Metodo | Ruta                                          | Descripcion |
|--------|-----------------------------------------------|-------------|
| GET/POST/PUT/PATCH/DELETE | `/api/clientes`, `/api/clientes/{clientId}`   | CRUD de clientes |
| GET/POST/PUT/PATCH/DELETE | `/api/cuentas`, `/api/cuentas/{accountNumer}` | CRUD de cuentas |
| GET/POST/DELETE | `/api/movimientos`, `/api/movimientos/{id}`   | CRUD de movimientos |
| GET | `/api/reportes?clientId=&from=&to=`           | Estado de cuenta JSON + PDF base64 |
| GET | `/api/reportes/pdf?clientId=&from=&to=`       | Descarga directa del PDF |

Swagger UI: http://localhost:8080/api/swagger-ui.html

## Reglas de negocio implementadas

- Credito (DEPOSITO) -> suma al `saldoDisponible`. Debito (RETIRO) -> resta.
- Si `saldoDisponible == 0` y se intenta debitar -> respuesta 400 con mensaje **"Saldo no disponible"**.
- Si `retirosDelDia + valor > limiteDiario (1000)` -> respuesta 400 con mensaje **"Cupo diario Excedido"**.
- El limite diario es configurable en `application.yml` (`bank.withdraw.daily-limit`).

## Despliegue con Docker (recomendado)

Requisitos: Docker Desktop o Docker + Docker Compose.

```bash
cd banco-app
docker compose up -d
```

Servicios:
- MySQL: `localhost:3306` (db `bancodb`, user `banco`, pass `banco123`)
- Backend: http://localhost:8080/api
- Frontend: http://localhost:4200

El script `BaseDatos.sql` se ejecuta automaticamente la primera vez que arranca MySQL.

Para detener: `docker compose down`. Para borrar tambien la BD: `docker compose down -v`.

## Ejecucion local sin Docker

### Backend

```bash
cd backend
mvn spring-boot:run
```

Necesitas MySQL corriendo en `localhost:3306` con la BD `bancodb`. Si quieres regenerar el esquema, ejecuta `BaseDatos.sql`.

Ejecutar pruebas:
```bash
mvn test
```

### Frontend

```bash
cd frontend
npm install --legacy-peer-deps
npm start
```

Abre http://localhost:4200.

Ejecutar tests Jest:
```bash
npm test
npm run test:coverage
```

## Validacion con Postman v9.13.2

1. Abrir Postman v9.13.2.
2. Importar `postman/Banco.postman_collection.json`.
3. Importar `postman/Banco.postman_environment.json` y seleccionarlo.
4. Ejecutar la coleccion completa con **Runner**. Cada request tiene tests automaticos (status code, mensajes de negocio, content-type, etc.).

## Casos de uso del enunciado

Los datos de ejemplo (Jose Lema, Marianela Montalvo, Juan Osorio) ya estan precargados via `BaseDatos.sql`. Puedes:

1. Crear cuentas adicionales (POST `/cuentas`).
2. Realizar movimientos (POST `/movimientos`):
    - Retiro 575 sobre 478758 -> saldo final 1425.
    - Deposito 600 sobre 225487 -> saldo final 700.
    - Deposito 150 sobre 495878 -> saldo final 150.
    - Retiro 540 sobre 496825 -> saldo final 0.
3. Generar el reporte de estado de cuenta de Marianela Montalvo entre dos fechas.

## Notas

- El backend usa `ddl-auto: update`, por lo que la primera vez puede crear tablas adicionales si las del SQL inicial difieren. En produccion conviene cambiar a `validate` o `none` y manejar migraciones (Flyway/Liquibase).
- El CORS esta abierto solamente para `http://localhost:4200` y para el contenedor `frontend`.
