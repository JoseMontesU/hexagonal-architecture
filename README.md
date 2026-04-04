# Auth Service

Microservicio centralizado de Autenticación para el ecosistema bancario, construido con **Spring Boot 4**, **Java 25**, y **Arquitectura Hexagonal**.

## Tecnologías Principales

- **Lenguaje**: Java 25 (LTS)
- **Framework Core**: Spring Boot 4.0.0
- **Reactor**: Spring WebFlux para manejo puramente no bloqueante
- **Base de Datos**: SQL Server (Vía R2DBC para reactividad, JDBC estándar para Flyway)
- **Migraciones**: Flyway Core + Flyway SQLServer
- **Construcción**: Gradle 9.2.1
- **Seguridad**: Spring Security + JSON Web Token (JJWT)
- **Calidad y Auditoría**: JaCoCo (Coverage Analysis > 80%) y OWASP Dependency-Check Fortify Ready.

## Arquitectura

El proyecto está diseñado bajo una **Arquitectura Hexagonal (Ports and Adapters)** pura para maximizar la desacoplación:

- `domain/`: Lógica de negocio core (entidades, excepciones estandarizadas) libres de utilidades externas o anotaciones de Spring (No Lombok dependiente del contexto de la base de datos).
- `application/`:
  - `ports/`: Interfaces perimetrales donde entran peticiones (`in/`) y cómo los servicios deben hablar con sistemas externos (`out/`).
  - `service/`: Casos de uso e integraciones que orquestan el negocio implementando `LoginUseCase`.
- `infrastructure/`:
  - `input/rest`: Controladores WebFlux reactivos y mapeos HTTP (DTOs).
  - `output/persistence`: Integración con Spring Data R2DBC y mapeo entre las tablas `user` físicas a entidades de dominio puras.
  - `output/security`: Gestor de creación de JWT cifrados y configuración perimetral WebFlux de Spring Security.

## Requisitos Previos

- **JDK 25** instalado en el sistema y configurado en el `JAVA_HOME`.
- Acceso a una instancia de **SQL Server** en el puerto `1433` (revisa y ajusta las credenciales en `application.yml` en caso de variar).
- **Docker** instalado en la máquina (Si deseas compilar la imagen nativa multi-stage).

## Base de Datos (Flyway)

Las migraciones de bases de datos se gestionan automáticamente a través de **Flyway**. Al iniciar la aplicación, Flyway buscará el archivo secuencial `V1__create_users_table.sql` mediante el driver jdbc hacia MSSQL ejecutando la inicialización en la base de datos antes de que los repositorios R2DBC asuman el control interactivo.

## Construcción y Pruebas

Para compilar el proyecto y ejecutar las pruebas reactivas con sus analizadores estáticos:

```bash
# Compilar, ejecutar dependencias OWASP y revisar reporte de cobertura JaCoCo
./gradlew build
```

> **Aviso de JaCoCo**: La tarea `jacocoTestCoverageVerification` está parametrizada a un límite estricto de cobertura, la compilación se detendrá y fallará de forma preventiva si tu código cae debajo del 80% de testing unitario.

## Ejecución Local

Para levantar este microservicio reactivo de manera local:

```bash
./gradlew bootRun
```
*El API inicializará embebidamente hacia el puerto `8080` de Host local.*

### Endpoints Principales Disponibles

**POST** `/api/v1/auth/login`

**Request Body (JSON)**
```json
{
  "username": "mi_usuario",
  "password": "mi_password123"
}
```

**Response Exitoso (200 OK)**
```json
{
  "token": "eyJhbGciOiJIUzI1...",
  "expiresIn": 3600000
}
```

## Contenedores Y Dockerización

El proyecto posee un fichero `Dockerfile` robusto con soporte nativo de un patrón *multi-stage build* que primero usa una imagen grande de desarrollador (Gradle JDK25) para compilar y luego purga todos los ficheros pesados dejando a Spring Boot corriendo sobre un contenedor livianísimo puro `alpine-jre`.

**Construcción de Imagen**
```bash
docker build -t micro-auth-service .
```

**Arranque Rápido**
```bash
docker run -p 8080:8080 micro-auth-service
```
