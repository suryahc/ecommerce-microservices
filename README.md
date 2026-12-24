# E-commerce Microservices (Java 17 + Spring Boot)

A runnable learning starter containing four independently deployable services and a Spring Cloud Gateway.

## Services

| Service | Port | Database |
|---|---:|---|
| API Gateway | 8080 | — |
| User Service | 8081 | users_db |
| Product Service | 8082 | products_db |
| Order Service | 8083 | orders_db |
| Payment Service | 8084 | payments_db |

## Prerequisites
- Java 17+
- Maven 3.9+
- Docker Desktop with Docker Compose

## Run everything
From the project root:

```bash
docker compose up --build
```

Wait for the services to finish starting. Gateway: http://localhost:8080

Stop:
```bash
docker compose down
```

Remove containers and database data:
```bash
docker compose down -v
```

## API examples

### Register and login
```bash
curl -X POST http://localhost:8080/api/users/register   -H "Content-Type: application/json"   -d '{"name":"Surya","email":"surya@example.com","password":"Passw0rd!"}'

curl -X POST http://localhost:8080/api/users/login   -H "Content-Type: application/json"   -d '{"email":"surya@example.com","password":"Passw0rd!"}'
```

### Create a product
```bash
curl -X POST http://localhost:8080/api/products   -H "Content-Type: application/json"   -d '{"name":"Wireless Mouse","description":"Bluetooth mouse","price":799.00,"stock":25}'
```

### List products
```bash
curl http://localhost:8080/api/products
```

### Place an order
Use a real product ID returned by the product endpoint:
```bash
curl -X POST http://localhost:8080/api/orders   -H "Content-Type: application/json"   -d '{"userId":1,"productId":1,"quantity":2}'
```

### List orders
```bash
curl http://localhost:8080/api/orders
```

### List payments
```bash
curl http://localhost:8080/api/payments
```

## Important learning notes
- Each service has its own database/schema and can be built/deployed independently.
- Order Service calls Product Service to validate product/stock and Payment Service to simulate payment.
- Payment is a **mock payment**. No real card details or payment provider are used.
- User Service hashes passwords with BCrypt. The login endpoint currently returns a demo session token; it is not yet wired into gateway authorization. Do not expose this starter as a production system.
- This starter keeps stock validation simple. It does not implement race-safe inventory reservation, distributed transactions, retries, idempotency, or an outbox/event-bus pattern. These are follow-up engineering exercises.
- For local development, Docker Compose uses one MySQL server with four separate databases. In a production deployment, use appropriately secured database instances and credentials.
- Health endpoints are available at `/actuator/health` on each service.

## Build locally without Docker
```bash
mvn clean package
```

Then start MySQL and run each service with its environment variables. The gateway defaults to `localhost` service URLs for local runs; when running it in Docker, set `USER_SERVICE_URL`, `PRODUCT_SERVICE_URL`, `ORDER_SERVICE_URL`, and `PAYMENT_SERVICE_URL` to the corresponding service URLs on the Docker network. Docker Compose is the easiest first run.

## Suggested next steps
1. Add automated unit and integration tests.
2. Add JWT verification at the API Gateway and secure service endpoints.
3. Add stock reservation and payment failure handling.
4. Add RabbitMQ/Kafka for asynchronous events.
5. Container scan images with Trivy and publish them to ECR.
6. Deploy to EKS using Helm and Argo CD.
