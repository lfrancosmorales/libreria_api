# Library API - CI/CD Pipeline Project

## Introducción

REST API headless para la gestión de una biblioteca, desarrollada con **Java 21**, **Spring Boot 3.2**, **PostgreSQL** y **Docker**. El proyecto implementa una pipeline de CI/CD con **GitHub Actions**.

### Estructura del proyecto

```
├── .github/workflows/ci.yml     # Pipeline CI con GitHub Actions
├── src/
│   ├── main/
│   │   ├── java/com/example/library/
│   │   │   ├── LibraryApplication.java
│   │   │   ├── model/           # Entidades JPA (Author, Book, Loan)
│   │   │   ├── repository/      # Repositorios Spring Data JPA
│   │   │   ├── service/         # Lógica de negocio
│   │   │   ├── controller/      # REST Controllers (endpoints JSON)
│   │   │   └── exception/       # Gestión de errores global
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/init-data.sql  # Fixtures (PostgreSQL)
│   └── test/
│       ├── java/com/example/library/
│       │   ├── unit/             # Tests unitarios (Mockito)
│       │   ├── integration/      # Tests de integración (Spring + H2)
│       │   └── acceptance/       # Tests de aceptación (TestRestTemplate)
│       └── resources/
│           ├── application-test.properties
│           └── data.sql          # Fixtures (H2)
├── scripts/acceptance-test.sh    # Tests de aceptación con curl
├── docker-compose.yml            # Servicios: app + PostgreSQL
├── Dockerfile                    # Multi-stage build
├── pom.xml                       # Configuración Maven
├── checkstyle.xml                # Reglas de linting
└── .gitignore
```

### Entidades y tablas

| Entidad  | Tabla     | Campos principales                                   |
|----------|-----------|------------------------------------------------------|
| `Author` | `authors` | id, name, nationality, birth_year                    |
| `Book`   | `books`   | id, title, isbn, published_year, author_id (FK)      |
| `Loan`   | `loans`   | id, borrower_name, borrower_email, book_id (FK), loan_date, return_date |

### Endpoints de la API

| Método | URL                 | Descripción               |
|--------|---------------------|---------------------------|
| GET    | `/api/authors`      | Listar todos los autores  |
| GET    | `/api/authors/{id}` | Obtener un autor por ID   |
| POST   | `/api/authors`      | Crear un nuevo autor      |
| PUT    | `/api/authors/{id}` | Actualizar un autor       |
| DELETE | `/api/authors/{id}` | Eliminar un autor         |
| GET    | `/api/books`        | Listar todos los libros   |
| GET    | `/api/books/{id}`   | Obtener un libro por ID   |
| POST   | `/api/books`        | Crear un nuevo libro      |
| PUT    | `/api/books/{id}`   | Actualizar un libro       |
| DELETE | `/api/books/{id}`   | Eliminar un libro         |
| GET    | `/api/loans`        | Listar todos los préstamos|
| GET    | `/api/loans/{id}`   | Obtener un préstamo por ID|
| POST   | `/api/loans`        | Crear un nuevo préstamo   |
| PUT    | `/api/loans/{id}`   | Actualizar un préstamo    |
| DELETE | `/api/loans/{id}`   | Eliminar un préstamo      |

---

## Poner en marcha la aplicación

### Requisitos previos

- Docker y Docker Compose
- Java 21 y Maven (para desarrollo local)

### Con Docker Compose (recomendado)

```bash
# Iniciar los servicios (PostgreSQL + Aplicación)
docker compose up -d

# Verificar que los servicios están en marcha
docker compose ps

# Ver los logs de la aplicación
docker compose logs -f app
```

La aplicación estará disponible en `http://localhost:8080`.
Los datos de prueba (fixtures) se cargan automáticamente al inicio (10 autores, 10 libros, 10 préstamos).

### Parar los servicios

```bash
# Parar y eliminar los contenedores
docker compose down

# Parar y eliminar también los volúmenes (datos de la BD)
docker compose down -v
```

### Desarrollo local (sin Docker)

```bash
# Es necesario tener PostgreSQL en marcha localmente y configurar application.properties
# O usar el perfil de test con H2:
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

---

## Ejecutar los tests

### Todos los tests

```bash
mvn test
```

### Por categoría (usando JUnit 5 Tags)

```bash
# Tests unitarios (24 tests - Mockito, sin BD)
mvn test -Dgroups=unit

# Tests de integración (12 tests - Spring Boot + H2)
mvn test -Dgroups=integration

# Tests de aceptación JUnit (14 tests - TestRestTemplate + H2)
mvn test -Dgroups=acceptance

# Tests de aceptación con Docker (curl)
docker compose up -d
./scripts/acceptance-test.sh
docker compose down -v
```

### Checkstyle (validación del formato del código)

```bash
mvn checkstyle:check
```

---

## Verificar el funcionamiento (curl)

### Autores

```bash
# Listar autores
curl -s http://localhost:8080/api/authors | jq

# Obtener un autor
curl -s http://localhost:8080/api/authors/1 | jq

# Crear un autor
curl -s -X POST http://localhost:8080/api/authors \
  -H "Content-Type: application/json" \
  -d '{"name":"Nuevo Autor","nationality":"Spanish","birthYear":1990}' | jq

# Actualizar un autor
curl -s -X PUT http://localhost:8080/api/authors/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Autor Actualizado","nationality":"Spanish","birthYear":1990}' | jq

# Eliminar un autor
curl -s -X DELETE http://localhost:8080/api/authors/11
```

### Libros

```bash
# Listar libros
curl -s http://localhost:8080/api/books | jq

# Crear un libro (referenciando un autor existente)
curl -s -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Nuevo Libro","isbn":"123-NEW","publishedYear":2025,"author":{"id":1}}' | jq
```

### Préstamos

```bash
# Listar préstamos
curl -s http://localhost:8080/api/loans | jq

# Crear un préstamo
curl -s -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{"borrowerName":"Juan","borrowerEmail":"juan@test.com","book":{"id":1},"loanDate":"2025-03-01"}' | jq
```

---

## Tests - Descripción

### Tests unitarios (24 tests) - `@Tag("unit")`

Tests con **Mockito** que verifican la lógica de negocio de los servicios sin necesidad de BD ni contexto Spring:

| Clase               | Tests | Descripción                                                                           |
|---------------------|-------|---------------------------------------------------------------------------------------|
| `AuthorServiceTest` | 7     | findAll, findById (ok/not found), save, deleteById (ok/not found), findByNationality  |
| `BookServiceTest`   | 9     | findAll, findById (ok/not found), save (ok/author not found), deleteById (ok/not found), findByAuthorId (ok/empty) |
| `LoanServiceTest`   | 8     | findAll, findById (ok/not found), save (ok/book not found), deleteById (ok/not found), findActiveLoans |

### Tests de integración (12 tests) - `@Tag("integration")`

Tests con **@SpringBootTest** y base de datos H2 que verifican las consultas de los repositorios con datos reales:

| Clase                   | Tests | Descripción                                                        |
|-------------------------|-------|--------------------------------------------------------------------|
| `AuthorIntegrationTest` | 3     | findAll (10 autores), findByNationality, findById (datos correctos)|
| `BookIntegrationTest`   | 4     | findAll (10 libros), findByAuthorId (ok/vacío), findById (datos + relación author) |
| `LoanIntegrationTest`   | 5     | findAll (10 préstamos), findByBorrowerEmail, findActive, findByBookId, findById (datos correctos) |

### Tests de aceptación (14 tests) - `@Tag("acceptance")`

Tests con **TestRestTemplate** que verifican los endpoints HTTP completos (request/response JSON):

| Clase                   | Tests | Descripción                                                     |
|-------------------------|-------|-----------------------------------------------------------------|
| `AuthorAcceptanceTest`  | 5     | GET all, GET by id, POST create, GET not found (404), PUT update|
| `BookAcceptanceTest`    | 5     | GET all, GET by id, POST create, GET not found (404), GET with author info |
| `LoanAcceptanceTest`    | 4     | GET all, GET by id, POST create, GET not found (404)            |

### Tests de aceptación Docker (10 tests) - `scripts/acceptance-test.sh`

Script bash que verifica los endpoints contra los contenedores Docker reales con `curl`:
- 4 tests de autores (GET all, GET by id, POST, GET not found)
- 3 tests de libros (GET all, GET by id, POST)
- 3 tests de préstamos (GET all, GET by id, POST)

**Total: 50 tests JUnit + 10 tests curl = 60 verificaciones**

---

## Pipeline CI - GitHub Actions

El archivo `.github/workflows/ci.yml` define la pipeline de Continuous Integration con los siguientes pasos:

| Paso | Descripción                          | Comando                              |
|------|--------------------------------------|--------------------------------------|
| 1    | Checkout del código                  | `actions/checkout@v4`                |
| 2    | Configurar Java 21 (Temurin)         | `actions/setup-java@v4`              |
| 3    | Validar formato del código (Checkstyle)| `mvn checkstyle:check`             |
| 4    | Ejecutar tests unitarios             | `mvn test -Dgroups=unit`             |
| 5    | Ejecutar tests de integración        | `mvn test -Dgroups=integration,acceptance` |
| 6    | Build de las imágenes Docker         | `docker compose build`               |
| 7    | Ejecutar tests de aceptación         | `docker compose up + acceptance-test.sh` |

La pipeline se ejecuta automáticamente en cada `push` o `pull request` a la rama `main`.

---

## Tecnologías utilizadas

- **Java 21** - Lenguaje de programación
- **Spring Boot 3.2** - Framework de aplicación
- **Apache Tomcat** - Servidor de aplicaciones (embedded)
- **Spring Data JPA / Hibernate** - ORM y acceso a datos
- **PostgreSQL 16** - Base de datos (producción/Docker)
- **H2** - Base de datos en memoria (tests)
- **JUnit 5** - Framework de tests
- **Mockito** - Framework de mocking
- **Maven** - Gestión del proyecto y dependencias
- **Docker / Docker Compose** - Contenedores
- **Checkstyle** - Linting del código Java
- **GitHub Actions** - CI/CD Pipeline
