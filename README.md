# Veyora — Advanced Full-Stack E-Commerce Application

**Designed for your everyday.**

Veyora is a modern full-stack e-commerce application built using **Java 21, Spring Boot, React, and MySQL**. It provides a complete shopping experience with product discovery, cart management, order processing, secure authentication, online payments, and a dedicated administration dashboard.

The project demonstrates practical full-stack development, REST API integration, database management, application security, payment verification, automated testing, and deployment configurations.

## ✨ Key Features

### Customer Experience
- User registration and login.
- Secure JWT-based authentication.
- Browse products and product categories.
- Product search and category filtering.
- Detailed product pages with image galleries.
- Shopping cart and quantity management.
- Checkout and order placement.
- Order history and status tracking.
- Product ratings and customer reviews.
- Product stock availability.

### Admin Dashboard
- Separate administrator interface.
- Product and category management.
- Inventory and stock management.
- Order management.
- Store statistics and dashboard information.
- Customer and store operations management.

### Payment Integration
- Razorpay payment gateway integration.
- Payment order creation.
- Payment signature verification.
- Payment attempt tracking.
- Payment status management.
- Recovery support for eligible payment transactions.

### Additional Capabilities
- Database versioning using Flyway.
- Email notifications using asynchronous event handling.
- Automated backend tests.
- Docker and Docker Compose configurations.
- Application monitoring with Prometheus and Grafana.
- Production-oriented environment configuration.

## 🎨 Design & Brand Identity

Veyora follows a **Quiet Luxury** design direction.

- Ivory-first visual palette.
- Champagne-gold accent details.
- Custom ribbon-inspired V monogram.
- Clean typography and generous spacing.
- Minimal, premium product presentation.
- Responsive React interface.

**Brand assets:**
- Logo: `frontend/public/brand/veyora-monogram.svg`
- Logo component: `frontend/src/components/BrandLogo.jsx`
- Brand guidelines: `docs/BRAND_GUIDELINES.md`
- Brand concept: `docs/brand/veyora-monogram-concept.png`

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend | Spring Boot |
| Frontend | React, JavaScript, Vite |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| API Communication | REST APIs |
| Database Migration | Flyway |
| Payment Gateway | Razorpay |
| Build Tool | Maven |
| Testing | JUnit, Testcontainers |
| Monitoring | Actuator, Prometheus, Grafana |
| Containerization | Docker, Docker Compose |

## 🏗️ Application Architecture

Veyora uses a frontend-backend architecture. The React application communicates with the Spring Boot backend through REST APIs.

```text
                 VEYORA E-COMMERCE
                         |
             +-----------+-----------+
             |                       |
        React Frontend          Spring Boot Backend
             |                       |
      +------+-------+       +-------+--------+
      |              |       |       |        |
   Customer       Admin   Security Products  Orders
   Interface    Dashboard    JWT      APIs     APIs
                                  |
                             MySQL Database
                                  |
                           Razorpay Integration
```

### Main Application Components

- **Frontend:** Customer shopping interface and admin dashboard.
- **Backend:** Business logic, REST APIs, authentication, products, carts, orders, and payments.
- **Database:** Persistent storage for users, products, categories, orders, payments, and reviews.
- **Payment Gateway:** Razorpay integration for online payment processing.
- **Monitoring:** Application health and metrics through Actuator, Prometheus, and Grafana.

## 📂 Project Structure

```text
Veyora/
│
├── src/
│   ├── main/
│   │   ├── java/com/Veyora/
│   │   └── resources/
│   └── test/
│
├── frontend/
│   ├── public/
│   ├── src/
│   └── package.json
│
├── docs/
│   ├── brand/
│   └── BRAND_GUIDELINES.md
│
├── monitoring/
│
├── docker-compose.yml
├── Dockerfile
├── render.yaml
├── .env.example
├── .gitignore
└── README.md
```

## ⚙️ Getting Started

### Prerequisites

Install the following software:

- Java Development Kit (JDK) 21
- Node.js and npm
- MySQL
- IntelliJ IDEA
- Maven
- Git
- Docker Desktop (for containerized services and relevant tests)

### 1. Clone the Repository

```bash
git clone https://github.com/Mamoon3011/Veyora.git
cd Veyora
```

### 2. Configure Environment Variables

Use the provided `.env.example` file as a reference for the required configuration.

Create your local `.env` file and configure the necessary values for:

- MySQL database connection
- JWT authentication
- Razorpay test credentials
- SMTP email configuration
- Monitoring and other application settings

Use only your own credentials. Never commit `.env` or real passwords, API secrets, or tokens to GitHub.

### 3. Configure MySQL

Create the application database:

```sql
CREATE DATABASE veyora_advanced_db;
```

Configure your database connection through the environment variables used by the application.

Flyway manages database schema migrations during application startup.

### 4. Start the Backend

Open the project in IntelliJ IDEA.

Configure the required environment variables and run the Spring Boot application.

Backend URL:

```text
http://localhost:8080
```

### 5. Start the Frontend

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

The React frontend communicates with the Spring Boot backend through REST APIs.

## 💳 Razorpay Payment Flow

Veyora integrates Razorpay for online payment processing.

The general payment flow:

1. Customer proceeds to checkout.
2. Backend creates a Razorpay order.
3. Razorpay Checkout opens on the frontend.
4. Customer completes the payment.
5. Backend verifies the payment signature.
6. Payment and order records are updated.

Use Razorpay test mode while developing and testing the application. Live payments require the appropriate Razorpay account setup and credentials.

## 🧪 Testing

The backend includes automated tests using JUnit and Testcontainers.

Run the tests through IntelliJ IDEA's Maven panel or, if Maven is available in your terminal:

```bash
mvn test
```

Docker Desktop is required for tests that use Testcontainers.

## 📊 Monitoring

The project includes monitoring and observability configurations using:

- Spring Boot Actuator
- Prometheus
- Grafana

Docker Compose configuration is provided for supporting application services.

## 🔐 Security

Security-related implementation includes:

- Spring Security authentication.
- JWT-based authorization.
- Role-based access for customers and administrators.
- Environment-based sensitive configuration.
- Payment signature verification.
- Protected backend endpoints.

Never publish production credentials or private configuration files.

## 🚀 Future Improvements

Potential enhancements include:

- Razorpay webhook integration.
- Improved order and shipment tracking.
- Advanced product recommendations.
- Additional automated frontend tests.
- Further performance and security improvements.

## 👨‍💻 Developer

**Md Mamoon Rashid**

Java Full Stack Developer | Software Engineer

- **GitHub:** [Mamoon3011](https://github.com/Mamoon3011)
- **LinkedIn:** [Md Mamoon Rashid](https://www.linkedin.com/in/md-mamoon-rashid-24a5a9415)
- **Portfolio:** [Personal Portfolio](https://mamoon-portfolio-psi.vercel.app/)

## 📌 Project Information

Veyora is a full-stack portfolio project developed to demonstrate practical knowledge of Java, Spring Boot, React, MySQL, REST APIs, authentication, and payment gateway integration.

**Built with Java, Spring Boot, React, and MySQL.**

---

*Veyora — Designed for your everyday.*
