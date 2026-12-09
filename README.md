# Veyora – Advanced Full-Stack E-Commerce Application

Veyora is a full-stack e-commerce web application built using **Java, Spring Boot, React, and MySQL**. It provides a modern shopping experience with product browsing, cart management, order processing, online payment integration, and an admin dashboard for store management.

The project focuses on building a practical e-commerce system with secure authentication, REST APIs, database management, and payment verification.

## 🚀 Features

### Customer Features
- User registration and login.
- Secure authentication and role-based access.
- Browse products and categories.
- Search and filter products.
- View product details and image galleries.
- Add products to cart and manage quantities.
- Place orders and view order history.
- Online payment integration using Razorpay.
- Submit product ratings and reviews.
- Check product stock availability.

### Admin Features
- Admin dashboard.
- Manage products and categories.
- Manage customer orders.
- Monitor inventory and stock availability.
- View store statistics and order information.
- Manage store operations through a separate admin interface.

### Payment Integration
- Razorpay payment gateway integration.
- Create payment orders.
- Verify payment signatures.
- Track payment attempts and payment status.
- Payment recovery support for eligible transactions.

## 🛠️ Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | React, JavaScript, Vite |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| API | REST APIs |
| Database Migration | Flyway |
| Payment Gateway | Razorpay |
| Build Tool | Maven |
| Testing | JUnit, Testcontainers |
| Monitoring | Spring Boot Actuator, Prometheus, Grafana |
| Containerization | Docker, Docker Compose |

## 🏗️ Project Architecture

Veyora follows a frontend-backend architecture.

- **Frontend:** React provides the customer shopping interface and admin dashboard.
- **Backend:** Spring Boot handles business logic, authentication, product management, cart operations, orders, and payments.
- **Database:** MySQL stores users, products, categories, orders, transactions, and reviews.
- **Communication:** The React frontend communicates with the backend through REST APIs.

```text
              VEYORA E-COMMERCE
                      |
          +-----------+-----------+
          |                       |
     React Frontend          Spring Boot Backend
          |                       |
     Customer UI              REST APIs
     Admin Dashboard              |
          |              +--------+--------+
          |              |        |        |
          +---------- Authentication  Products
                         Orders       Payments
                              |
                            MySQL
                              |
                          Razorpay
```

## 📂 Project Structure

```text
Veyora/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/Veyora/
│   │   └── resources/
│   │
│   └── test/
│
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
│
├── monitoring/
├── docker-compose.yml
├── Dockerfile
├── render.yaml
├── .env.example
├── .gitignore
└── README.md
```

## ⚙️ Installation and Setup

### Prerequisites

Make sure you have installed:

- Java 21
- Node.js and npm
- MySQL
- Maven
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Mamoon3011/Veyora.git
```

```bash
cd Veyora
```

### 2. Configure Environment Variables

Create your local environment configuration using the provided `.env.example` as a reference.

Configure the required values for:

- MySQL database connection
- JWT authentication secret
- Razorpay test API credentials
- Email configuration, if using email features
- Other application settings

**Important:** Never upload your actual `.env` file, passwords, API secrets, or private credentials to GitHub.

### 3. Configure MySQL

Create the database configured in your application settings.

The default database used during development is:

```sql
CREATE DATABASE veyora_advanced_db;
```

Update your local database credentials through environment variables.

Flyway manages database migrations when the application starts.

### 4. Run the Backend

Open the project in IntelliJ IDEA and run the Spring Boot application.

The backend runs at:

```text
http://localhost:8080
```

### 5. Run the Frontend

Open a separate terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the frontend:

```bash
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

## 💳 Razorpay Integration

Veyora integrates Razorpay for online payment processing.

The payment flow includes:

1. Customer proceeds to checkout.
2. Backend creates a Razorpay order.
3. Razorpay Checkout opens on the frontend.
4. Customer completes the payment.
5. Backend verifies the payment signature.
6. Payment status and order information are updated.

Use Razorpay test credentials while developing and testing the application.

## 🧪 Testing

The backend includes automated tests using JUnit and Testcontainers.

Run the tests using Maven:

```bash
mvn test
```

Docker must be available for tests that use Testcontainers.

## 🔐 Security

- Spring Security-based authentication.
- JWT-based authorization.
- Role-based access for customers and administrators.
- Environment-based configuration for sensitive credentials.
- Payment signature verification.
- Protected application endpoints.

## 📈 Monitoring

The project includes monitoring support through:

- Spring Boot Actuator
- Prometheus
- Grafana

Docker Compose configuration is also provided for supporting services.

## 👨‍💻 Developer

**Md Mamoon Rashid**

Java Full Stack Developer | Software Engineer

- GitHub: [Mamoon3011](https://github.com/Mamoon3011)
- LinkedIn: [Md Mamoon Rashid](https://www.linkedin.com/in/md-mamoon-rashid-24a5a9415)
- Portfolio: [Personal Portfolio](https://mamoon-portfolio-psi.vercel.app/)

## 📌 Project Status

Veyora is an actively developed full-stack e-commerce project. It demonstrates practical experience with Java, Spring Boot, React, MySQL, REST APIs, authentication, and payment gateway integration.

---

**
