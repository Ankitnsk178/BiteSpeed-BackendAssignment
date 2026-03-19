# BiteSpeed - Backend Assignment



## 📌 API Endpoint

### `POST /identify`

#### ✅ Request Body

```json
{
  "email": "lorraine@hillvalley.edu",
  "phoneNumber": "1234"
}
```

* `email`: optional (can be null)
* `phoneNumber`: optional (can be null)
* At least one field must be present

---

#### ✅ Response Payload

```json
{
  "contact": {
    "primaryContactId": 1,
    "emails": ["lorraine@hillvalley.edu"],
    "phoneNumbers": ["1234"],
    "secondaryContactIds": []
  }
}
```

---

## 🧠 How It Works

1. The system checks if the given email or phone number already exists.
2. If found:

   * Links all related contacts
   * Determines the **primary contact**
3. If not found:

   * Creates a new **primary contact**
4. If partial match exists:

   * Creates a **secondary contact**
   * Links it to the existing primary

---

## 🛠️ Tech Stack

* Java 17+
* Spring Boot
* Spring Data JPA (Hibernate)
* MySQL
* Maven

---

## ⚙️ Setup Instructions

### 1. Clone the Repository

### 2. Configure Database

Create `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/contact_db
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

### 3. Build the Project

```bash
mvn clean install
```

---

### 4. Run the Application

```bash
mvn spring-boot:run
```

OR run the main class from your IDE.

---

### 5. Test the API

Use **Postman** or **cURL**:

```bash
curl -X POST http://localhost:8080/identify \
-H "Content-Type: application/json" \
-d '{
  "email": "lorraine@hillvalley.edu",
  "phoneNumber": null
}'
```

---

## 📂 Project Structure

```
src/main/java/com/example/project
│
├── controller       # REST Controllers
├── service          # Business logic
├── repository       # JPA repositories
├── model            # Database entities
├── dto              # Request & Response DTOs
└── exception        # Custom exceptions & handlers
```

---

## ⚠️ Validations

* Both `email` and `phoneNumber` cannot be null
* Email format should be valid
* Duplicate contacts are handled via linking logic

---

