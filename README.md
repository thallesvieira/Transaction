# 💸 Internal Transfers API

A **Java + Spring Boot** application for managing **internal money transfers between accounts**.  
It provides HTTP endpoints to create accounts, check balances, and perform transactions.  
The system uses a **PostgreSQL** database to persist account and transaction data.

---

## 🚀 Technologies

- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- PostgreSQL
- Flyway (database migrations)
- Gradle
- Docker & Docker Compose

---

## 🧱 Project Structure
src/
* main/java/.../controller      → REST endpoints
* main/java/.../service         → Business logic
* main/java/.../repository      → Persistence layer
* main/java/.../domain/entity   → JPA entities
* main/resources/db/migration   → Flyway SQL scripts

## ⚙️ Main Endpoints

### **Create Account**
`POST /accounts`

**Request Body:**
```json
{
  "account_id": 123,
  "initial_balance": "100.23344"
}
```
**Response:**
```json
{}
```

### **Get Account**
`GET /accounts/{account_id}`

**Response:**
```json
{
  "account_id": 123,
  "balance": "100.23344"
}
```

### **Perform Transfer**
`POST /transactions`

**Request Body:**
```json
{
  "source_account_id": 123,
  "destination_account_id": 456,
  "amount": "100.12345"
}
```
**Response:**
```json
{}
```

## 🐳 Running with Docker

### Prerequisites

- Docker and Docker Compose installed.

### Steps

1. Clone the repository:
    ```bash
    git clone https://github.com/<your-username>/<your-repository>.git
    ```
2. Navigate to the project directory:
    ```bash
    cd transaction
    ```
3. Build and start the containers:
    ```bash
    docker compose up --build
    ```

### Access the API

- Swagger UI (if configured):  
  [http://localhost:7001/swagger-ui/index.html](http://localhost:7001/swagger-ui/index.html)

- API root:  
  [http://localhost:7001](http://localhost:7001)

## ⚙️ Default Configuration

### Database

- Host: `db`
- Port: `5432`
- Database: `transfers`
- User: `postgres`
- Password: `postgres`

You can change these values in the `docker-compose.yml` or `application.properties` file.

## 🧩 Database Migrations (Flyway)


The migration is initiated automatically to create the accounts and transaction_log tables.
