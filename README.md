# Bookstore Management System

## Overview

This project is a comprehensive Bookstore Management System built with **Spring Boot 3**, **Java 17**, and **MySQL**. It provides a complete RESTful API for managing books, customers, and orders, with a strong focus on security and transactional integrity. The system features JWT-based authentication, role-based access control, and detailed API documentation using Swagger/OpenAPI.

## Key Features

- **Secure Authentication**: JWT-based authentication to secure all endpoints.
- **Role-Based Access Control (RBAC)**: Differentiated access levels for **Admin** and **Customer** roles.
  - **Admin**: Full CRUD access to books and order management.
  - **Customer**: Can browse books and manage their own orders.
- **Book Management**: Admins can create, read, update, and delete book listings.
- **Transactional Order Management**: Customers can place orders, and the system ensures stock is updated atomically.
- **Global Exception Handling**: Centralized error handling for clear and consistent API responses.
- **API Documentation**: Integrated **Swagger UI** for interactive API testing and documentation.

## Project Deliverables

All project deliverables are located in the `/deliveries` folder.

| File                             | Description                                           |
| -------------------------------- | ----------------------------------------------------- |
| `bookstore_db.sql`               | SQL dump file for creating and seeding the database.  |
| `Bookstore_API_Collection.json`  | Postman collection for testing all API endpoints.     |
| `Swagger-Screenshots/`           | Screenshots demonstrating the Swagger UI and API docs.|

## Setup and Installation

Follow these steps to set up and run the project locally.

### Prerequisites

- **Java 17** or later
- **Apache Maven**
- **XAMPP** (or any other MySQL server)

### 1. Database Configuration (XAMPP)

1.  **Start XAMPP**: Launch the XAMPP Control Panel and start the **Apache** and **MySQL** modules.
2.  **Open phpMyAdmin**: Navigate to `http://localhost/phpmyadmin` in your browser.
3.  **Create Database**: Click on "New" in the left sidebar, enter `bookstore_db` as the database name, and click "Create".
4.  **Import SQL File**:
    - Select the `bookstore_db` database.
    - Go to the "Import" tab.
    - Click "Choose File" and select the `deliveries/bookstore_db.sql` file from this project.
    - Click "Go" to execute the SQL script.

### 2. Application Configuration

1.  **Clone the Repository**:
    ```bash
    git clone <repository-url>
    cd bookstore-management-system
    ```
2.  **Configure Properties**:
    - Open `src/main/resources/application.properties`.
    - Ensure the `spring.datasource.username` and `spring.datasource.password` match your MySQL setup (XAMPP default is `root` with no password).
3.  **Run the Application**:
    - Open a terminal in the project root and run:
      ```bash
      ./mvnw spring-boot:run
      ```
    - The server will start on port **8081**.

## API Documentation

The API is documented using OpenAPI v3. Once the application is running, you can access the interactive Swagger UI at:

**`http://localhost:8081/swagger-ui.html`**

### API Endpoints

| Method | Endpoint                      | Description                                  | Access    |
| :----- | :---------------------------- | :------------------------------------------- | :-------- |
| `POST` | `/api/auth/register`          | Register a new user (Admin or Customer).     | Public    |
| `POST` | `/api/auth/login`             | Authenticate a user and receive a JWT.       | Public    |
| `GET`  | `/api/books`                  | Get a list of all available books.           | Customer  |
| `GET`  | `/api/books/{id}`             | Get details of a specific book by ID.        | Customer  |
| `POST` | `/api/books`                  | Add a new book to the store.                 | Admin     |
| `PUT`  | `/api/books/{id}`             | Update an existing book's details.           | Admin     |
| `DELETE`| `/api/books/{id}`             | Delete a book from the store.                | Admin     |
| `POST` | `/api/orders/place`           | Place a new order.                           | Customer  |
| `GET`  | `/api/orders`                 | Get a list of all orders for the current user.| Customer  |
| `GET`  | `/api/orders/{id}`            | Get details of a specific order by ID.       | Customer  |
| `GET`  | `/api/orders/all`             | Get a list of all orders in the system.      | Admin     |
| `PUT`  | `/api/orders/{id}/status`     | Update the status of an existing order.      | Admin     |

## Error Handling

The API provides standardized error responses for different scenarios:

- **404 Not Found**: Returned when a specific resource (like a book or order) is not found.
- **400 Bad Request**: Returned for invalid input, such as missing fields in a request body or insufficient stock during order placement.
- **401 Unauthorized**: Returned if a request is made to a protected endpoint without a valid JWT token.
- **403 Forbidden**: Returned if a user tries to access a resource they do not have permission for (e.g., a Customer trying to access an Admin-only endpoint).
- **500 Internal Server Error**: Returned for unexpected server-side errors.

```json
{
    "timestamp": "2026-03-20T12:00:00.000+00:00",
    "status": 404,
    "error": "Not Found",
    "message": "Book not found with ID: 999",
    "path": "/api/books/999"
}
```
