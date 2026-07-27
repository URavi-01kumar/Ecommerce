# 🛒 Enterprise E-Commerce Microservices Platform

[![Java](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square&logo=openjdk)](https://jdk.java.net/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.1-blue.svg?style=flat-square&logo=spring)](https://spring.io/projects/spring-cloud)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?style=flat-square&logo=docker)](https://www.docker.com/)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-Enabled-326CE5.svg?style=flat-square&logo=kubernetes)](https://kubernetes.io/)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-Event%20Driven-231F20.svg?style=flat-square&logo=apachekafka)](https://kafka.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

A state-of-the-art, event-driven, production-ready **E-Commerce Microservices Platform** built with **Java 21**, **Spring Boot 3.2.4**, and **Spring Cloud**. 

This system features distributed transaction orchestration using the **Saga Pattern**, asynchronous event streams powered by **Apache Kafka**, database-per-service isolation with **MySQL**, distributed tracing via **Zipkin**, metric collection via **Prometheus & Grafana**, and turnkey deployment capabilities on **Docker** and **Kubernetes**.

---

## 📐 System Architecture

```mermaid
flowchart TD
    subgraph Clients["Clients & Outer Edge"]
        Client["Web / Mobile / Third-Party Applications"]
    end

    subgraph EdgeLayer["Edge & Gateway Layer"]
        Gateway["API Gateway\n(Spring Cloud Gateway :8080)"]
    end

    subgraph ServiceRegistryLayer["Core Infrastructure Services"]
        Eureka["Eureka Discovery Server\n(:8761)"]
        ConfigServer["Spring Cloud Config Server\n(:8888)"]
    end

    subgraph Microservices["Core Domain Microservices"]
        AuthService["Auth Service\n(:8081)"]
        UserService["User Service\n(:8082)"]
        ProductService["Product Service\n(:8083)"]
        InventoryService["Inventory Service\n(:8084)"]
        OrderService["Order Service\n(:8085)"]
        PaymentService["Payment Service\n(:8086)"]
        NotificationService["Notification Service\n(:8087)"]
        SagaService["Saga Orchestrator Service\n(:8088)"]
    end

    subgraph Databases["Isolated Data Tier (MySQL)"]
        UserDB[(User & Auth DB)]
        ProductDB[(Product DB)]
        InventoryDB[(Inventory DB)]
        OrderDB[(Order DB)]
        PaymentDB[(Payment DB)]
        NotificationDB[(Notification DB)]
        SagaDB[(Saga DB)]
    end

    subgraph Messaging["Event Stream & Messaging"]
        Kafka[["Apache Kafka Message Broker\n(:9092)"]]
        Zookeeper[["Zookeeper\n(:2181)"]]
    end

    subgraph Observability["Observability & Monitoring"]
        Zipkin["Zipkin Tracing\n(:9411)"]
        Prometheus["Prometheus\n(:9090)"]
        Grafana["Grafana Dashboards\n(:3000)"]
    end

    %% Connectivity
    Client --> Gateway
    Gateway --> Eureka
    Gateway --> ConfigServer
    Gateway --> AuthService
    Gateway --> UserService
    Gateway --> ProductService
    Gateway --> InventoryService
    Gateway --> OrderService
    Gateway --> PaymentService

    AuthService --> UserDB
    UserService --> UserDB
    ProductService --> ProductDB
    InventoryService --> InventoryDB
    OrderService --> OrderDB
    PaymentService --> PaymentDB
    NotificationService --> NotificationDB
    SagaService --> SagaDB

    OrderService --> Kafka
    SagaService --> Kafka
    PaymentService --> Kafka
    NotificationService --> Kafka
    InventoryService --> Kafka

    Kafka <--> Zookeeper

    Microservices -. Metrics / Spans .-> Prometheus
    Microservices -. Metrics / Spans .-> Zipkin
    Prometheus --> Grafana
```

---

## 📦 Microservices Ecosystem

| Service Name | Port | Description | Tech Stack / Dependencies |
| :--- | :---: | :--- | :--- |
| **[Discovery Server](file:///d:/AI/Ecommerce/discovery-server)** | `8761` | Service Registration & Dynamic Discovery | Spring Cloud Netflix Eureka |
| **[Config Server](file:///d:/AI/Ecommerce/config-server)** | `8888` | Centralized Configuration Management | Spring Cloud Config |
| **[API Gateway](file:///d:/AI/Ecommerce/api-gateway)** | `8080` | Unified Entry Point, Routing & Security | Spring Cloud Gateway, Reactive Web |
| **[Auth Service](file:///d:/AI/Ecommerce/auth-service)** | `8081` | Authentication, JWT Issuance & Token Refresh | Spring Security, JJWT, MySQL |
| **[User Service](file:///d:/AI/Ecommerce/user-service)** | `8082` | User Profile Management & Addresses | Spring Data JPA, MySQL |
| **[Product Service](file:///d:/AI/Ecommerce/product-service)** | `8083` | Product Catalog, Search & Categories | Spring Data JPA, MySQL |
| **[Inventory Service](file:///d:/AI/Ecommerce/inventory-service)** | `8084` | Stock Reservations & Quantity Auditing | Spring Data JPA, MySQL |
| **[Order Service](file:///d:/AI/Ecommerce/order-service)** | `8085` | Order Placement & Lifecycle Management | Spring Data JPA, Apache Kafka, MySQL |
| **[Payment Service](file:///d:/AI/Ecommerce/payment-service)** | `8086` | Payment Processing & Transactions | Spring Data JPA, Kafka, MySQL |
| **[Notification Service](file:///d:/AI/Ecommerce/notification-service)** | `8087` | Email & SMS Notifications for Events | Spring Kafka, JavaMail, MySQL |
| **[Saga Orchestrator](file:///d:/AI/Ecommerce/saga-orchestrator-service)** | `8088` | Orchestrates Multi-Service Distributed Transactions | Spring Boot, Kafka, MySQL |

---

## ✨ Key Technical Features

- ⚡ **Java 21 & Spring Boot 3.2**: Leverages modern Java language features (Pattern Matching, Records, Virtual Threads) and Spring Boot 3 performance gains.
- 🔐 **Centralized Security**: Edge-level JWT validation with Spring Cloud Gateway and role-based access control (RBAC).
- 🔄 **Saga Distributed Transactions**: Implements Orchestrated Saga transactions across Order, Payment, and Inventory services to guarantee ultimate consistency without blocking 2PC locks.
- 📡 **Event-Driven Architecture**: Asynchronous message streaming between microservices using **Apache Kafka**.
- 🗄️ **Database per Service**: Strict data isolation using dedicated MySQL instances per microservice context.
- 📊 **Full-Stack Observability**: End-to-end distributed tracing using **Zipkin** and metrics collection with **Prometheus** & **Grafana**.
- 🐳 **Containerized & Orchestrated**: Complete multi-stage Docker builds and production-grade Kubernetes manifests with Persistent Volumes, ConfigMaps, and Services.
- 🤖 **CI/CD Automation**: Integrated [Jenkinsfile](file:///d:/AI/Ecommerce/Jenkinsfile) pipeline covering automated builds, testing, image creation, and deployment.

---

## 🚀 Getting Started

### Prerequisites

Ensure you have the following installed on your machine:
- **Java Development Kit (JDK 21+)**
- **Apache Maven 3.9+**
- **Docker Desktop** (with Docker Compose)
- *(Optional)* **Kubernetes CLI (`kubectl`)** or **Minikube**

---

### Option 1: Quick Launch via Docker Compose (Recommended)

You can launch the entire stack (Infrastructure + Databases + All Microservices) with a single command:

```bash
# Clone the repository
git clone https://github.com/your-username/ecommerce-platform.git
cd ecommerce-platform

# Spin up all containers in detached mode
docker compose up -d
```

To view the live container status:
```bash
docker compose ps
```

To stop all services:
```bash
docker compose down
```

---

### Option 2: Building & Running Locally

If you prefer building the artifacts manually using Maven:

```bash
# 1. Compile and build all modules
mvn clean package -DskipTests

# 2. Start Infrastructure Containers (Databases, Kafka, Eureka, Zipkin)
docker compose up -d user-db product-db inventory-db order-db payment-db notification-db saga-db kafka zookeeper zipkin prometheus grafana discovery-server config-server

# 3. Run individual services using Maven or Java executable
java -jar discovery-server/target/discovery-server-1.0.0-SNAPSHOT.jar
java -jar config-server/target/config-server-1.0.0-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar
```

---

## ☸️ Kubernetes Deployment

Production-ready Kubernetes manifests are available in the [`k8s/`](file:///d:/AI/Ecommerce/k8s) directory.

### Deploy to Kubernetes Cluster

```bash
# 1. Create the e-commerce namespace & Persistent Volumes
kubectl apply -f k8s/00-namespace-pv.yaml

# 2. Deploy Discovery & Config Servers
kubectl apply -f k8s/01-discovery-server.yaml
kubectl apply -f k8s/02-config-server.yaml

# 3. Deploy API Gateway & Microservices
kubectl apply -f k8s/
```

### Monitor Deployment Status

```bash
# View all running pods in the ecommerce namespace
kubectl get pods -n ecommerce

# View services and exposed NodePorts / LoadBalancers
kubectl get svc -n ecommerce
```

---

## 🌐 Management Dashboards & URLs

When the environment is running, access the following web dashboards:

| Component | Endpoint / URL | Default Credentials |
| :--- | :--- | :--- |
| **API Gateway** | `http://localhost:8080` | N/A |
| **Eureka Discovery Dashboard** | `http://localhost:8761` | `eureka` / `password` |
| **Spring Cloud Config Server** | `http://localhost:8888/actuator/health` | N/A |
| **Grafana Dashboards** | `http://localhost:3000` | `admin` / `admin` |
| **Prometheus Metrics UI** | `http://localhost:9090` | N/A |
| **Zipkin Distributed Tracing** | `http://localhost:9411` | N/A |

---

## 🔑 Core API Endpoints

All requests pass through the **API Gateway** on port `8080`.

### 1. Authentication Service (`/api/v1/auth`)
- `POST /api/v1/auth/register` - Register a new user account
- `POST /api/v1/auth/login` - Authenticate and receive JWT access/refresh tokens
- `POST /api/v1/auth/refresh` - Refresh an expired access token

### 2. User Service (`/api/v1/users`)
- `GET /api/v1/users/profile` - Retrieve current user profile
- `PUT /api/v1/users/profile` - Update user details
- `POST /api/v1/users/addresses` - Add user shipping address

### 3. Product Catalog Service (`/api/v1/products`)
- `GET /api/v1/products` - List all products (with pagination & sorting)
- `GET /api/v1/products/{id}` - Fetch detailed product specifications
- `POST /api/v1/products` - Create new product (Admin role)

### 4. Inventory Service (`/api/v1/inventory`)
- `GET /api/v1/inventory/{skuCode}` - Check available stock quantity
- `POST /api/v1/inventory/reserve` - Reserve stock during checkout

### 5. Order Service (`/api/v1/orders`)
- `POST /api/v1/orders` - Place a new order (Triggers Saga transaction)
- `GET /api/v1/orders/{id}` - Retrieve order status and history

---

## 📁 Repository Structure

```
.
├── api-gateway/                 # Spring Cloud API Gateway Service
├── auth-service/                # JWT Auth & Security Service
├── config-server/               # Centralized Spring Cloud Config
├── discovery-server/            # Netflix Eureka Service Registry
├── inventory-service/           # Inventory & Stock Management
├── notification-service/        # Event Notification Consumer
├── order-service/               # Order Lifecycle Service
├── payment-service/             # Payment Gateway Integrations
├── product-service/             # Catalog & Search Service
├── saga-orchestrator-service/   # Distributed Saga Coordinator
├── user-service/                # User Profile & Address Service
├── k8s/                         # Kubernetes Manifests (00-11)
├── prometheus/                  # Prometheus Scraping Configurations
├── docker-compose.yml           # Complete Multi-Container Setup
├── Jenkinsfile                  # CI/CD Pipeline Script
└── pom.xml                      # Parent Maven Project Configuration
```

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. **Fork** the repository.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git checkout -b feature/AmazingFeature`).
5. Open a **Pull Request**.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
