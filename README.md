# Library API - CI/CD Pipeline Project

## Introducció

Aplicació REST API headless per a la gestió d'una biblioteca, desenvolupada amb **Java 21**, **Spring Boot 3.2**, **PostgreSQL** i **Docker**. El projecte implementa una pipeline de CI/CD amb **GitHub Actions**.

### Estructura del projecte

```
├── .github/workflows/ci.yml     # Pipeline CI amb GitHub Actions
├── src/
│   ├── main/
│   │   ├── java/com/example/library/
│   │   │   ├── LibraryApplication.java
│   │   │   ├── model/           # Entitats JPA (Author, Book, Loan)
│   │   │   ├── repository/      # Repositoris Spring Data JPA
│   │   │   ├── service/         # Lògica de negoci
│   │   │   ├── controller/      # REST Controllers (endpoints JSON)
│   │   │   └── exception/       # Gestió d'errors global
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/init-data.sql  # Fixtures (PostgreSQL)
│   └── test/
│       ├── java/com/example/library/
│       │   ├── unit/             # Tests unitaris (Mockito)
│       │   ├── integration/      # Tests d'integració (Spring + H2)
│       │   └── acceptance/       # Tests d'acceptació (TestRestTemplate)
│       └── resources/
│           ├── application-test.properties
│           └── data.sql          # Fixtures (H2)
├── scripts/acceptance-test.sh    # Tests d'acceptació amb curl
├── docker-compose.yml            # Serveis: app + PostgreSQL
├── Dockerfile                    # Multi-stage build
├── pom.xml                       # Configuració Maven
├── checkstyle.xml                # Regles de linting
└── .gitignore
```

### Entitats i taules

| Entitat  | Taula     | Camps principals                                     |
|----------|-----------|------------------------------------------------------|
| `Author` | `authors` | id, name, nationality, birth_year                    |
| `Book`   | `books`   | id, title, isbn, published_year, author_id (FK)      |
| `Loan`   | `loans`   | id, borrower_name, borrower_email, book_id (FK), loan_date, return_date |

### Endpoints de l'API

| Mètode | URL                 | Descripció                |
|--------|---------------------|---------------------------|
| GET    | `/api/authors`      | Llistar tots els autors   |
| GET    | `/api/authors/{id}` | Obtenir un autor per ID   |
| POST   | `/api/authors`      | Crear un nou autor        |
| PUT    | `/api/authors/{id}` | Actualitzar un autor      |
| DELETE | `/api/authors/{id}` | Eliminar un autor         |
| GET    | `/api/books`        | Llistar tots els llibres  |
| GET    | `/api/books/{id}`   | Obtenir un llibre per ID  |
| POST   | `/api/books`        | Crear un nou llibre       |
| PUT    | `/api/books/{id}`   | Actualitzar un llibre     |
| DELETE | `/api/books/{id}`   | Eliminar un llibre        |
| GET    | `/api/loans`        | Llistar tots els préstecs |
| GET    | `/api/loans/{id}`   | Obtenir un préstec per ID |
| POST   | `/api/loans`        | Crear un nou préstec      |
| PUT    | `/api/loans/{id}`   | Actualitzar un préstec    |
| DELETE | `/api/loans/{id}`   | Eliminar un préstec       |

---

## Posar en marxa l'aplicació

### Requisits previs

- Docker i Docker Compose
- Java 21 i Maven (per a desenvolupament local)

### Amb Docker Compose (recomanat)

```bash
# Iniciar els serveis (PostgreSQL + Aplicació)
docker compose up -d

# Verificar que els serveis estan en marxa
docker compose ps

# Veure els logs de l'aplicació
docker compose logs -f app
```

L'aplicació estarà disponible a `http://localhost:8080`.
Les dades de prova (fixtures) es carreguen automàticament a l'inici (10 autors, 10 llibres, 10 préstecs).

### Aturar els serveis

```bash
# Aturar i eliminar els contenidors
docker compose down

# Aturar i eliminar també els volums (dades de la BD)
docker compose down -v
```

### Desenvolupament local (sense Docker)

```bash
# Cal tenir PostgreSQL en marxa localment i configurar application.properties
# O usar el perfil de test amb H2:
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

---

## Executar els tests

### Tots els tests

```bash
mvn test
```

### Per categoria (usant JUnit 5 Tags)

```bash
# Tests unitaris (24 tests - Mockito, sense BD)
mvn test -Dgroups=unit

# Tests d'integració (12 tests - Spring Boot + H2)
mvn test -Dgroups=integration

# Tests d'acceptació JUnit (14 tests - TestRestTemplate + H2)
mvn test -Dgroups=acceptance

# Tests d'acceptació amb Docker (curl)
docker compose up -d
./scripts/acceptance-test.sh
docker compose down -v
```

### Checkstyle (validació del format del codi)

```bash
mvn checkstyle:check
```

---

## Verificar el funcionament (curl)

### Autors

```bash
# Llistar autors
curl -s http://localhost:8080/api/authors | jq

# Obtenir un autor
curl -s http://localhost:8080/api/authors/1 | jq

# Crear un autor
curl -s -X POST http://localhost:8080/api/authors \
  -H "Content-Type: application/json" \
  -d '{"name":"Nou Autor","nationality":"Spanish","birthYear":1990}' | jq

# Actualitzar un autor
curl -s -X PUT http://localhost:8080/api/authors/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Autor Actualitzat","nationality":"Spanish","birthYear":1990}' | jq

# Eliminar un autor
curl -s -X DELETE http://localhost:8080/api/authors/11
```

### Llibres

```bash
# Llistar llibres
curl -s http://localhost:8080/api/books | jq

# Crear un llibre (referenciant un autor existent)
curl -s -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Nou Llibre","isbn":"123-NEW","publishedYear":2025,"author":{"id":1}}' | jq
```

### Préstecs

```bash
# Llistar préstecs
curl -s http://localhost:8080/api/loans | jq

# Crear un préstec
curl -s -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{"borrowerName":"Joan","borrowerEmail":"joan@test.com","book":{"id":1},"loanDate":"2025-03-01"}' | jq
```

---

## Tests - Descripció

### Tests unitaris (24 tests) - `@Tag("unit")`

Tests amb **Mockito** que verifiquen la lògica de negoci dels serveis sense necessitat de BD ni context Spring:

| Classe            | Tests | Descripció                                                                            |
|-------------------|-------|---------------------------------------------------------------------------------------|
| `AuthorServiceTest` | 7   | findAll, findById (ok/not found), save, deleteById (ok/not found), findByNationality  |
| `BookServiceTest`   | 9   | findAll, findById (ok/not found), save (ok/author not found), deleteById (ok/not found), findByAuthorId (ok/empty) |
| `LoanServiceTest`   | 8   | findAll, findById (ok/not found), save (ok/book not found), deleteById (ok/not found), findActiveLoans |

### Tests d'integració (12 tests) - `@Tag("integration")`

Tests amb **@SpringBootTest** i base de dades H2 que verifiquen les consultes dels repositoris amb dades reals:

| Classe                  | Tests | Descripció                                                         |
|-------------------------|-------|--------------------------------------------------------------------|
| `AuthorIntegrationTest` | 3     | findAll (10 autors), findByNationality, findById (dades correctes) |
| `BookIntegrationTest`   | 4     | findAll (10 llibres), findByAuthorId (ok/buit), findById (dades + relació author) |
| `LoanIntegrationTest`   | 5     | findAll (10 préstecs), findByBorrowerEmail, findActive, findByBookId, findById (dades correctes) |

### Tests d'acceptació (14 tests) - `@Tag("acceptance")`

Tests amb **TestRestTemplate** que verifiquen els endpoints HTTP complets (request/response JSON):

| Classe                  | Tests | Descripció                                                      |
|-------------------------|-------|-----------------------------------------------------------------|
| `AuthorAcceptanceTest`  | 5     | GET all, GET by id, POST create, GET not found (404), PUT update |
| `BookAcceptanceTest`    | 5     | GET all, GET by id, POST create, GET not found (404), GET with author info |
| `LoanAcceptanceTest`    | 4     | GET all, GET by id, POST create, GET not found (404)            |

### Tests d'acceptació Docker (10 tests) - `scripts/acceptance-test.sh`

Script bash que verifica els endpoints contra els contenidors Docker reals amb `curl`:
- 4 tests d'autors (GET all, GET by id, POST, GET not found)
- 3 tests de llibres (GET all, GET by id, POST)
- 3 tests de préstecs (GET all, GET by id, POST)

**Total: 50 tests JUnit + 10 tests curl = 60 verificacions**

---

## Pipeline CI - GitHub Actions

El fitxer `.github/workflows/ci.yml` defineix la pipeline de Continuous Integration amb els següents passos:

| Pas | Descripció                          | Comanda                              |
|-----|-------------------------------------|--------------------------------------|
| 1   | Checkout del codi                   | `actions/checkout@v4`                |
| 2   | Configurar Java 21 (Temurin)        | `actions/setup-java@v4`              |
| 3   | Validar format del codi (Checkstyle)| `mvn checkstyle:check`               |
| 4   | Executar tests unitaris             | `mvn test -Dgroups=unit`             |
| 5   | Executar tests d'integració         | `mvn test -Dgroups=integration,acceptance` |
| 6   | Build de les imatges Docker         | `docker compose build`               |
| 7   | Executar tests d'acceptació         | `docker compose up + acceptance-test.sh` |

La pipeline s'executa automàticament en cada `push` o `pull request` a la branca `main`.

---

## Tecnologies utilitzades

- **Java 21** - Llenguatge de programació
- **Spring Boot 3.2** - Framework d'aplicació
- **Apache Tomcat** - Servidor d'aplicacions (embedded)
- **Spring Data JPA / Hibernate** - ORM i accés a dades
- **PostgreSQL 16** - Base de dades (producció/Docker)
- **H2** - Base de dades en memòria (tests)
- **JUnit 5** - Framework de tests
- **Mockito** - Framework de mocking
- **Maven** - Gestió del projecte i dependències
- **Docker / Docker Compose** - Contenidors
- **Checkstyle** - Linting del codi Java
- **GitHub Actions** - CI/CD Pipeline
