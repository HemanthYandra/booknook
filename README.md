# BookNook API

A RESTful Spring Boot backend for tracking books, managing personal reading lists, and posting reviews with automatic average rating calculation.

## Features

- **Books & Genres Catalog**: Create, read, update, and delete books linked to genres.
- **JWT Authentication & Role-Based Access**: User registration (`READER` role), login with JWT tokens, and `ADMIN`-only access for modifying books and genres.
- **Personal Reading Lists**: Track books with `READING` or `FINISHED` status.
- **Reviews & Average Ratings**: Authenticated users can post one review (1–5 rating and comment) per book, and the book's `averageRating` recalculates automatically.
- **Unit Tested**: Service-layer unit tests written with JUnit 5 and Mockito.

## Tech Stack

- **Java 21** & **Spring Boot 4.2.1**
- **MySQL** & **Spring Data JPA (Hibernate)**
- **Spring Security** & **JWT** (`jjwt` 0.12.6)
- **JUnit 5** & **Mockito**
- **Maven**

## Project Structure

```text
booknook/
├── src/
│   ├── main/
│   │   ├── java/com/hemanth/booknook/
│   │   │   ├── config/        # JwtAuthFilter, WebSecurityConfig
│   │   │   ├── controller/    # Auth, Book, Genre, ReadingList, Review controllers
│   │   │   ├── entity/        # User, Book, Genre, ReadingList, Review entities
│   │   │   ├── exception/     # Custom exceptions and global error handler
│   │   │   ├── model/         # Request DTOs with validation
│   │   │   ├── repository/    # Spring Data JPA repositories
│   │   │   └── service/       # Interfaces, JwtService, and service implementations
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/hemanth/booknook/
│           ├── BooknookApplicationTests.java
│           └── BookNookServiceTests.java
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## Setup & Running Locally

### 1. Clone the repository
```bash
git clone https://github.com/HemanthYandra/booknook.git
cd booknook
```

### 2. Create the MySQL database
```sql
CREATE DATABASE booknook;
```

### 3. Configure environment variables
Copy `.env.example` to `.env` in the project root (next to `pom.xml`) and fill in your local values:

```env
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secret_key_at_least_32_characters_long
```

You can generate a strong `JWT_SECRET` using:
```bash
openssl rand -base64 32
```

*(Spring Boot loads `.env` automatically via `spring.config.import=optional:file:.env[.properties]`. `.env` is ignored by Git.)*

### 4. Run the application
```bash
mvn spring-boot:run
```
The API will start on `http://localhost:8080`.

### 5. Promote a user to `ADMIN` (optional)
New users register with the `READER` role by default. To grant a user `ADMIN` access for adding/editing/deleting books and genres, run this in MySQL and then log in again to get a fresh token:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your_email@example.com';
```

### 6. Run unit tests
```bash
mvn test
```

## API Endpoints

Pass your JWT token in the `Authorization` header for protected endpoints:
```text
Authorization: Bearer <your_token>
```

### Auth (Public)
| Method | Endpoint         | Description                                  |
| ------ | ---------------- | -------------------------------------------- |
| `POST` | `/auth/register` | Register a new user (`READER` role)          |
| `POST` | `/auth/login`    | Authenticate and receive a JWT token         |

### Books & Genres
| Method   | Endpoint      | Access        | Description                                      |
| -------- | ------------- | ------------- | ------------------------------------------------ |
| `GET`    | `/books`      | Authenticated | List all books                                   |
| `GET`    | `/books/{id}` | Authenticated | Get a book by ID (includes `averageRating`)      |
| `POST`   | `/books`      | `ADMIN`       | Add a new book                                   |
| `PUT`    | `/books/{id}` | `ADMIN`       | Update an existing book                          |
| `DELETE` | `/books/{id}` | `ADMIN`       | Delete a book                                    |
| `GET`    | `/genres`     | Authenticated | List all genres                                  |
| `POST`   | `/genres`     | `ADMIN`       | Add a new genre                                  |

### Reading List (Authenticated)
| Method   | Endpoint                  | Description                                          |
| -------- | ------------------------- | ---------------------------------------------------- |
| `GET`    | `/reading-list`           | View the logged-in user's reading list               |
| `PUT`    | `/reading-list/{bookId}`  | Add or update a book's status (`READING`/`FINISHED`) |
| `DELETE` | `/reading-list/{bookId}`  | Remove a book from the reading list                  |

### Reviews (Authenticated)
| Method | Endpoint                  | Description                                              |
| ------ | ------------------------- | -------------------------------------------------------- |
| `GET`  | `/books/{bookId}/reviews` | List all reviews for a book                              |
| `POST` | `/books/{bookId}/reviews` | Post a review (rating 1–5; recalculates `averageRating`) |