# Danske Banking System

A banking system REST API for managing bank customers and their accounts.

### Prerequisites

- Java 17
- Maven 3.6+

### Run Application

```bash
mvn spring-boot:run
```

Application starts on: **http://localhost:8080**

### Verify It's Running

```bash
# Check health
curl http://localhost:8080/api/customers

# Should return list of 3 test customers
```

---

### 3 REST API Endpoints

**1. Create Customer**

```bash
POST /api/customers
```

Creates a new customer with personal data and addresses.

**2. Update Customer**

```bash
PUT /api/customers/{id}?assignToAccountId={accountId}
```

Updates customer information and optionally assigns to account.

**3. Search Customers**

```bash
GET /api/customers?searchTerm={term}&page={page}&size={size}
GET /api/customers?id={id}
```

Search by name, city, street, age, or get by ID with pagination.

---

## Testing

### Postman Collection

Import `DanskeBankingSystem.postman_collection.json` into Postman for complete API tests.

### Run Tests

```bash
mvn test
```

**Accounts:** ACC-001 (Checking), ACC-002 (Savings), ACC-003 (Business), ACC-004 (Checking)

---

## Technologies

- **Java 17**
- **Spring Boot 3.2.0**
- **H2 Database** (in-memory)
- **Hibernate Envers** (auditing)
- **Maven**
- **Lombok**
- **JUnit 5 & Mockito**

---

## API Examples

### Create Customer

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Tomas",
    "lastName": "Kazlauskas",
    "email": "tomas@example.lt",
    "phoneNumber": "+37060012345",
    "dateOfBirth": "1995-06-15",
    "customerType": "INDIVIDUAL",
    "addresses": [{
      "street": "Gedimino prospektas",
      "houseNumber": "9",
      "city": "Vilnius",
      "postalCode": "01103",
      "country": "Lithuania",
      "isPrimary": true
    }]
  }'
```

### Search Customers

```bash
# Search by city
curl "http://localhost:8080/api/customers?searchTerm=Vilnius&page=0&size=10"

# Search by age
curl "http://localhost:8080/api/customers?searchTerm=35&page=0&size=10"

# Get by ID
curl "http://localhost:8080/api/customers?id=1"
```

### Update Customer & Assign to Account

```bash
curl -X PUT "http://localhost:8080/api/customers/1?assignToAccountId=3" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "+37067787677",
    "customerType": "INDIVIDUAL",
    "addresses": [{
      "id": 1,
      "street": "Main Street",
      "city": "Vilnius",
      "country": "Lithuania"
    }]
  }'
```

---

## Build & Package

```bash
# Build
mvn clean install

# Skip tests
mvn clean install -DskipTests

```

---

## Database

**H2 Console:** http://localhost:8080/h2-console

**JDBC URL:** `jdbc:h2:mem:testdb`  
**Username:** `sa`  
**Password:** _(empty)_

---
