# Moon Bank

**Bank Service project:** A prototype Spring Boot application for core banking operations like account management, deposits, and withdrawals, using ***PostgreSQL***in docker.
This system handles authentication, real time balance update and detailed transaction history.

## ✨ Features

* **Security:** User registration and login to your account(Using JWT), which is linked to moon bank account.
* **Bank Account:** Create a bank account which will be linked to your user account. You can deposit, withdraw money and view transaction history.
* **Bank To Bank Transaction:** You can transfer money from your account to another person account.
* **Transaction History:** You can view your transactions when you are deposited or withdrawn money from account, with time and date.
* **Automatic Interest Schedule:** If you have 10,000 or more than that. It will give interest for balance with interest rate of 2.5% at first day of the month automatically.

## ⚙️ Tech Stack

* ***Framework:*** Spring Boot 3.x
* ***Security:*** Spring Security(JWT-based Authentication)
* ***Database:*** PostgreSQL(Running via Docker)
* ***Persistence:*** Spring Data Jpa / Hibernate
* ***Testing:*** JUnit 5, Mockito

### 🚀 Getting Started

**1. Environment Variable**
Ensure your application.properties or application.yml matches the docker credentials:

* **-URL:**
jdbc:postgresql://localhost:5432/db_name

* **- Username:** postgres

* **- Password:** password

**2. 🧪Testing**

**Unit Tests:** Powered by JUnit and Mockito to mock repository layers and test service logic in isolation.

**Integration Test:** Testing the API endpoints and JPA layer using @SpringBootTest.

***To run the full test suite:***

*./mvnw test*

### 🔏 Security Implementation
**1. Password Encoding:** All passwords are encrypted using BCryptPasswordEncoder.
**2. Method-Level Security:** Critical methods are secured using @PreAuthorize annotations.

### 📸 Media & Gallery

<img src ="screenshots/swagger-ui/Swagger1.png" alt="Swagger UI" width="800"/>

<details>
  <summary>
    <b>
      click here to see more screenshots
    </b>
  </summary>

  <br>

  #### Database Schema (PostgreSQL)
  <img src ="screenshots/postgres/UserLogin.png" alt="PostgreSQL Schema" width="800"/>

  #### User Registration
  <img src ="screenshots/postman/register.png" alt="User Registration" width="600"/>

  #### Full Test Suite Execution
  !<img src ="screenshots/TestResult.png" alt="Test Results" width="800"/>
</details>

## 📬 Contact Me

If you have any questions about this project or want to chat about Spring Boot, feel free to reach out!

**Praveen Kavali**
* **LinkedIn:** [LinkedIn](https://www.linkedin.com/in/praveen-kavali-ba2378314)
* **Email:** kavalipraveen01@gmail.com

