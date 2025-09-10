Marketplace Microservice (Spring Boot + Kafka + H2)

This project is a simple **marketplace application** built with **Spring Boot**, **Spring Data JPA**, **Apache Kafka**, and **H2 in-memory database**.  
It demonstrates **event-driven architecture** where user balance top-ups and product purchases emit events to Kafka topics, and a transaction service consumes those events to record transaction history.

---

##  Features

- **User Management**
  - Create user
  - View user details
  - Top-up user balance
  - View all users

- **Product Management**
  - Create product
  - View product details
  - Purchase product (deducts user balance & stock)
  - View all products

- **Transactions**
  - Handled asynchronously via Kafka events (`balance-events`, `purchase-events`)
  - Recorded into the database as immutable history

- **Tech Stack**
  - Java Spring Boot 
  - Spring Data JPA + H2 Database
  - Apache Kafka + Zookeeper

---

## Architecture Overview

```text
UserController ---------> UserService ---------> Kafka (balance-events)
       |                                         |
       |                                         v
       |                                    TransactionService
       |                                         |
ProductController -----> ProductService -----> Kafka (purchase-events)
```

API endpoints

1. create user
curl --location 'http://localhost:8080/api/users' \
--header 'Content-Type: application/json' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08' \
--data-raw '{"username":"budy","email":"budy@example.com","balance":0}'

2. check all & created user

curl --location 'http://localhost:8080/api/users' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

curl --location 'http://localhost:8080/api/users/8' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

3.  top up balance
curl --location --request POST 'http://localhost:8080/api/users/8/top-up?amount=200' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

4. check balance
curl --location 'http://localhost:8080/api/users/8' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

5. create product
curl --location 'http://localhost:8080/api/products' \
--header 'Content-Type: application/json' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08' \
--data '{"name":"MacBook Pro","price":1999.99,"stockQuantity":10}'

6. purchase product
curl --location --request POST 'http://localhost:8080/api/products/1/purchase?userId=1&quantity=1' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08; JSESSIONID=0693397C4F290093992E27134FDE0A08'

7. check all & detail product
curl --location 'http://localhost:8080/api/products' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

curl --location 'http://localhost:8080/api/products/3' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

8. check user balance
curl --location 'http://localhost:8080/api/users/8' \
--header 'Cookie: JSESSIONID=0693397C4F290093992E27134FDE0A08'

HOW TO STARTED

- git clone https://github.com/jansenka22/small-marketplace.git
- cd marketplace-service
- docker-compose up -d
- ./mvnw spring-boot:run

Future Enhancements
- Add authentication (Spring Security + JWT)
- Support refunds
- Add product categories
- Replace H2 with PostgreSQL/MySQL
- Deploy Kafka with persistent storage





