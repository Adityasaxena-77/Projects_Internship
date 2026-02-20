# 📚 Bookstore Management System — REST API

A fully featured RESTful API built with **Spring Boot 3**, **Spring Security**, **JWT**, **MySQL**, and **Swagger**.

---

## 🧱 Project Structure

```
bookstore/
├── src/
│   ├── main/
│   │   ├── java/com/bookstore/
│   │   │   ├── BookstoreApplication.java       # Entry point
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java         # Spring Security + JWT config
│   │   │   │   └── OpenApiConfig.java          # Swagger / OpenAPI 3 config
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java         # /api/register, /api/login
│   │   │   │   ├── BookController.java         # /api/books
│   │   │   │   └── OrderController.java        # /api/orders
│   │   │   ├── dto/
│   │   │   │   ├── ApiResponse.java            # Generic response wrapper
│   │   │   │   ├── AuthDto.java                # Auth request/response DTOs
│   │   │   │   ├── BookDto.java                # Book request/response DTOs
│   │   │   │   └── OrderDto.java               # Order request/response DTOs
│   │   │   ├── entity/
│   │   │   │   ├── User.java                   # User JPA entity
│   │   │   │   ├── Book.java                   # Book JPA entity
│   │   │   │   ├── Order.java                  # Order JPA entity
│   │   │   │   ├── OrderItem.java              # Order line item entity
│   │   │   │   └── enums/
│   │   │   │       ├── Role.java               # CUSTOMER | ADMIN
│   │   │   │       ├── OrderStatus.java        # PENDING | SHIPPED | etc.
│   │   │   │       └── PaymentStatus.java      # PENDING | PAID | etc.
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java # Centralized error handling
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── BadRequestException.java
│   │   │   │   └── InsufficientStockException.java
│   │   │   ├── repository/
│   │   │   │   ├── BookRepository.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── OrderRepository.java
│   │   │   ├── security/
│   │   │   │   ├── JwtUtils.java               # JWT generation & validation
│   │   │   │   ├── AuthTokenFilter.java        # JWT filter per request
│   │   │   │   └── UserDetailsServiceImpl.java # Spring Security user loader
│   │   │   └── service/
│   │   │       ├── AuthService.java
│   │   │       ├── BookService.java
│   │   │       └── OrderService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/bookstore/
│       │   ├── AuthServiceTest.java
│       │   ├── BookServiceTest.java
│       │   └── BookControllerTest.java
│       └── resources/
│           └── application-test.properties
└── pom.xml
```

---

## ⚙️ Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

---

## 🚀 Getting Started

### 1. Create the MySQL database

```sql
CREATE DATABASE bookstore_db;
```

### 2. Configure database credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookstore_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build and run

```bash
cd bookstore
mvn clean install
mvn spring-boot:run
```

The API will be available at: **http://localhost:8080**

---

## 📖 API Documentation (Swagger)

Once running, open your browser:

```
http://localhost:8080/swagger-ui.html
```

You can authorize with your JWT token by clicking the **🔒 Authorize** button and entering:

```
Bearer <your_jwt_token>
```

---

## 🔐 Authentication

### Register a new user

```http
POST /api/register
Content-Type: application/json

{
  "name": "Alice Smith",
  "email": "alice@example.com",
  "password": "securepassword",
  "role": "CUSTOMER"
}
```

**Roles:** `CUSTOMER` or `ADMIN`

### Login

```http
POST /api/login
Content-Type: application/json

{
  "email": "alice@example.com",
  "password": "securepassword"
}
```

**Response:**

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGci...",
    "type": "Bearer",
    "id": 1,
    "name": "Alice Smith",
    "email": "alice@example.com",
    "role": "CUSTOMER"
  }
}
```

Use the token in all subsequent requests:

```
Authorization: Bearer eyJhbGci...
```

---

## 📚 Books API

| Method | Endpoint           | Auth         | Description              |
|--------|--------------------|--------------|--------------------------|
| GET    | /api/books         | Public       | List all books (paginated)|
| GET    | /api/books/{id}    | Public       | Get book by ID           |
| POST   | /api/books         | Admin only   | Create new book          |
| PUT    | /api/books/{id}    | Admin only   | Update book              |
| DELETE | /api/books/{id}    | Admin only   | Delete book              |

### Query parameters for GET /api/books

| Param  | Default | Description                    |
|--------|---------|--------------------------------|
| page   | 0       | Page number (0-indexed)        |
| size   | 10      | Items per page                 |
| sortBy | title   | Sort field                     |
| search | -       | Search by title or author      |
| genre  | -       | Filter by genre                |

### Create Book Request Body

```json
{
  "title": "The Pragmatic Programmer",
  "authors": "David Thomas, Andrew Hunt",
  "genre": "Programming",
  "isbn": "978-0135957059",
  "price": 49.99,
  "description": "Your journey to mastery.",
  "stockQuantity": 25,
  "imageUrl": "https://example.com/cover.jpg"
}
```

---

## 🛒 Orders API

| Method | Endpoint                | Auth          | Description               |
|--------|-------------------------|---------------|---------------------------|
| GET    | /api/orders             | Admin only    | Get all orders (paginated)|
| GET    | /api/orders/my-orders   | Authenticated | Get my orders             |
| GET    | /api/orders/{id}        | Authenticated | Get order by ID           |
| POST   | /api/orders             | Customer only | Place a new order         |
| PUT    | /api/orders/{id}/status | Admin only    | Update order status       |

### Place Order Request Body

```json
{
  "items": [
    { "bookId": 1, "quantity": 2 },
    { "bookId": 3, "quantity": 1 }
  ]
}
```

### Update Order Status Request Body

```json
{
  "status": "SHIPPED",
  "paymentStatus": "PAID"
}
```

**Order statuses:** `PENDING`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`
**Payment statuses:** `PENDING`, `PAID`, `FAILED`, `REFUNDED`

---

## 🧪 Running Tests

```bash
# Run all tests (uses H2 in-memory database)
mvn test

# Run with coverage report
mvn test jacoco:report
```

---

## 🔒 Security Summary

| Endpoint                    | Access Level     |
|-----------------------------|-----------------|
| GET /api/books/**           | Public          |
| POST/PUT/DELETE /api/books  | Admin only      |
| POST /api/register          | Public          |
| POST /api/login             | Public          |
| GET /api/orders             | Admin only      |
| GET /api/orders/my-orders   | Authenticated   |
| GET /api/orders/{id}        | Owner or Admin  |
| POST /api/orders            | Customer only   |
| PUT /api/orders/{id}/status | Admin only      |

---

## 📊 Error Responses

All errors follow the same envelope format:

```json
{
  "success": false,
  "message": "Book not found with id: 99",
  "data": null
}
```

| HTTP Code | Meaning                    |
|-----------|---------------------------|
| 200       | OK                        |
| 201       | Created                   |
| 400       | Bad Request               |
| 401       | Unauthorized              |
| 403       | Forbidden                 |
| 404       | Not Found                 |
| 500       | Internal Server Error     |

---

## 🛠 Technologies

| Technology         | Purpose                    |
|--------------------|---------------------------|
| Spring Boot 3.2    | Application framework      |
| Spring Security    | Authentication & RBAC      |
| JWT (jjwt 0.12)    | Stateless auth tokens      |
| Spring Data JPA    | Database ORM               |
| MySQL 8            | Primary database           |
| H2                 | In-memory DB for testing   |
| SpringDoc OpenAPI  | Swagger UI & API docs      |
| Lombok             | Boilerplate reduction      |
| JUnit 5 + Mockito  | Unit & integration testing |
