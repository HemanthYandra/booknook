# BookNook REST API

A backend application built using Java, Spring Boot, Spring Data JPA, Spring Security, and MySQL to manage books, genres, personal reading lists, and reviews through RESTful APIs.

## Features

- Add, retrieve, update, and delete books linked to genres (with single batch genre lookup and creation)
- JWT-based authentication and role-based access control (`ADMIN` and `READER`)
- Personal reading lists with `READING` and `FINISHED` status tracking
- Book reviews (1–5 rating and `TEXT` comment) with automatic `averageRating` recalculation and `404` checks for missing books
- Input validation using Jakarta Validation (`@Valid`, `@NotBlank`, `@Size`) with whitespace normalization
- Centralized exception handling using `ResponseEntityExceptionHandler` (including `DataIntegrityViolationException` → `409 Conflict`) and SLF4J logging
- Service-layer unit testing with JUnit 5 and Mockito (12 passing tests)
- Interactive API documentation using Swagger UI with JWT Bearer support
- MySQL database integration with `TEXT` columns for long book descriptions and review comments

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.3.1
- **Security:** Spring Security & JWT (`jjwt` 0.12.6)
- **Database:** MySQL
- **ORM:** Spring Data JPA / Hibernate
- **Testing:** JUnit 5 & Mockito
- **Build Tool:** Maven
- **API Testing:** Postman
- **API Documentation:** Swagger UI (`springdoc-openapi`)
- **Version Control:** Git and GitHub

## Project Structure

```text
booknook/
├── src/
│   ├── main/
│   │   ├── java/com/hemanth/booknook/
│   │   │   ├── config/        # JwtAuthFilter, WebSecurityConfig, OpenApiConfig
│   │   │   ├── controller/    # Auth, Book, Genre, ReadingList, Review controllers
│   │   │   ├── entity/        # User, Book, Genre, ReadingList, Review entities
│   │   │   ├── exception/     # GlobalExceptionHandler & custom exceptions
│   │   │   ├── model/         # Request DTOs with validation
│   │   │   ├── repository/    # Spring Data JPA repositories
│   │   │   ├── service/       # Interfaces, JwtService, and service implementations
│   │   │   └── BooknookApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/hemanth/booknook/
│           ├── BooknookApplicationTests.java
│           └── BookNookServiceTests.java
├── .env.example
├── .gitignore
├── pom.xml
├── mvnw
└── README.md
```

## API Endpoints

**Base URL:** `http://localhost:8080`

### Auth (Public)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/auth/register` | Register a new user (`READER` role) |
| `POST` | `/auth/login` | Authenticate and receive a JWT token |

### Books & Genres
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/books` | Authenticated | Get all books (supports `title`, `author`, `genre`, `rating` query params) |
| `GET` | `/books/{id}` | Authenticated | Get book by ID (includes `averageRating`) |
| `POST` | `/books` | `ADMIN` | Add a new book (resolves genres in batch) |
| `PUT` | `/books/{id}` | `ADMIN` | Update a book |
| `DELETE` | `/books/{id}` | `ADMIN` | Delete a book and its reviews / reading list entries |
| `GET` | `/genres` | Authenticated | Get all genres |
| `POST` | `/genres` | `ADMIN` | Add a new genre (trimmed before duplicate check) |

### Reading List (Authenticated)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/reading-list` | View the logged-in user's reading list |
| `PUT` | `/reading-list/{bookId}` | Add or update a book's status (`READING` / `FINISHED`) |
| `DELETE` | `/reading-list/{bookId}` | Remove a book from the reading list |

### Reviews (Authenticated)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/books/{bookId}/reviews` | List all reviews for a book (`404` if book does not exist) |
| `POST` | `/books/{bookId}/reviews` | Post a review (1–5 rating; recalculates `averageRating`) |

## Review JSON Example

```json
{
  "rating": 5,
  "comment": "Testing reader access"
}
```

## Validation & Error Handling

The application validates incoming requests (`@NotBlank`, `@Size` limits matching DB column lengths) and handles errors centrally, returning structured JSON responses for:
- Missing or invalid fields (`400 Bad Request`)
- Malformed JSON or type mismatches (`400 Bad Request`)
- Missing or invalid JWT tokens (`401 Unauthorized` via `HttpStatusEntryPoint`)
- Insufficient role permissions (`403 Forbidden`)
- Resource not found (`404 Not Found`)
- Unsupported HTTP methods (`405 Method Not Allowed`)
- Duplicate resources or database constraint violations (`409 Conflict` via `ConflictException` and `DataIntegrityViolationException`)

## Setup and Installation

### 1. Clone the repository
```bash
git clone https://github.com/HemanthYandra/booknook.git
cd booknook
```

### 2. Create MySQL database
```sql
CREATE DATABASE booknook;
```

If upgrading an existing database created before the `TEXT` column changes:
```sql
USE booknook;
ALTER TABLE books MODIFY COLUMN description TEXT;
ALTER TABLE reviews MODIFY COLUMN comment TEXT;
```

### 3. Configure environment variables
Copy `.env.example` to `.env` in the project root and fill in your local values:

```env
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secret_key_at_least_32_characters_long
```

You can generate a strong `JWT_SECRET` using:
```bash
openssl rand -base64 32
```

### 4. Run the application
```bash
./mvnw spring-boot:run
```

The application runs at:
```text
http://localhost:8080
```

### 5. Promote a user to `ADMIN` (optional)
New users register with the `READER` role by default. To grant a user `ADMIN` access, run this in MySQL and log in again to get a fresh token:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your_email@example.com';
```

### 6. Run tests
```bash
./mvnw test
```

## Swagger API Documentation

Explore and test the available endpoints using Swagger UI:
```text
http://localhost:8080/swagger-ui.html
```

To test protected endpoints, log in via `POST /auth/login`, copy the JWT token, click **Authorize** at the top right, and paste the token (without the `Bearer ` prefix).

## Future Improvements

- Pagination and sorting for book listings
- Combine multiple filters (e.g., author + genre + minimum rating in one query)
- Containerization with Docker and deployment to a cloud platform

## Author

**Hemanth Yandra**  
GitHub: [HemanthYandra](https://github.com/HemanthYandra)