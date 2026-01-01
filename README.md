# 📦 Reactive Order Management System

A high-performance, non-blocking Microservice built with **Java 17**, **Spring WebFlux**, and **Kafka**. This project demonstrates modern reactive patterns, handling asynchronous data streams with **Project Reactor**, and providing full observability via **Prometheus** and **Grafana**.

---

## 🏗️ Architecture Diagram

```mermaid
graph TD
    User((User/Client)) -->|REST API| Controller[Order Controller]
    Controller -->|Mono/Flux| Service[Order Service]
    Service -->|Reactive Query| DB[(PostgreSQL)]
    Service -->|Publish Event| Kafka[Kafka Broker]
    Kafka -->|Consume Event| Consumer[Order Consumer]
    
    subgraph Observability
        App[Spring Boot App] -->|Metrics| Prom[Prometheus]
        Prom -->|Visualize| Grafana[Grafana]
    end

    subgraph Infrastructure
        DB
        Kafka
    end
```

---

## 🚀 Key Features

- **Non-blocking I/O**: Entire pipeline from Controller to Database (R2DBC) is non-blocking.
- **Event-Driven Architecture**: Uses Kafka for asynchronous order processing and decoupled communication.
- **No Lombok**: Pure Java implementations to ensure compatibility and transparency.
- **High Observability**: Integrated Micrometer metrics exported to Prometheus and visualized in Grafana.
- **Auto-Schema**: Automatic PostgreSQL table creation on startup.

---

## 🛠️ Tech Stack

- **Lanuage**: Java 17
- **Framework**: Spring Boot 3.2 (WebFlux)
- **Database**: PostgreSQL (via R2DBC)
- **Messaging**: Apache Kafka
- **Monitoring**: Micrometer, Prometheus, Grafana
- **Infrastructure**: Docker Compose

---

## 🏃 Getting Started

### 1. Prerequisites
- Docker & Docker Compose
- Maven 3.8+
- Java 17

### 2. Launch Infrastructure
Start the database, message broker, and monitoring tools:
```bash
docker-compose up -d
```

### 3. Run Application
```bash
mvn spring-boot:run
```

### 4. Run End-to-End Tests
I have included a dedicated script to test all APIs:
```bash
chmod +x test-apis.sh
./test-apis.sh
```

---

## 📡 API Reference

### Inventory Management
- **Add Stock**: `POST /api/inventory/{productId}/add?quantity=100`
- **Check Inventory**: `GET /api/inventory/{productId}`
- **List All Stock**: `GET /api/inventory`

### Order Management
- **Place Order**: `POST /api/orders`
  ```json
  {
    "customerId": "shiv_007",
    "productId": 101,
    "quantity": 5
  }
  ```
- **Track Order**: `GET /api/orders/{id}`
- **Order History**: `GET /api/orders`

---

## 📊 Monitoring Dashboards

| Service | URL | Credentials |
| :--- | :--- | :--- |
| **Grafana** | `http://localhost:3000` | `admin / admin` |
| **Prometheus** | `http://localhost:9090` | N/A |
| **Metrics JSON** | `http://localhost:8080/actuator/prometheus` | N/A |

---

## 💡 Reactive Concepts Used
- **Mono<T>**: Used for single-item responses (e.g., finding an order by ID).
- **Flux<T>**: Used for streaming multiple items (e.g., listing all inventory).
- **Backpressure**: Handled by Project Reactor to ensure the system isn't overwhelmed by high-volume traffic.
- **Zip/FlatMap**: Used to combine inventory checks and order placement in a single non-blocking chain.
