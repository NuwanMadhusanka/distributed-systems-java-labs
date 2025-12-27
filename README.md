# Distributed Banking System - Kafka Learning Project

## Overview

This project is a hands-on learning exercise for Apache Kafka, implementing a distributed banking system with multiple microservices. The system demonstrates real-world use cases of Kafka for event-driven architecture, message passing, and distributed system communication.

**Note**: This is an educational project based on the Udemy course "Distributed Systems & Cloud Computing with Java" by Michael Pogrebinsky. It's designed for learning Kafka concepts and distributed system patterns.

## Disclaimer & License

This project is based on the Udemy course
"Distributed Systems & Cloud Computing with Java" by Michael Pogrebinsky.

The original source code is licensed under the MIT License:
see [LICENSE](./LICENSE) for details.

This repository is intended for **educational and learning purposes only**.
Modifications and documentation are added by me for learning Kafka and
distributed systems concepts.

## Business Scenario

The system simulates a bank's fraud detection mechanism:

1. **Credit Card Transactions**: Users make purchases using credit cards at various locations
2. **Fraud Detection**: The system flags transactions as suspicious if the user's residence country doesn't match the transaction location
3. **Transaction Processing**: Valid transactions are processed for account management, while suspicious ones trigger user notifications
4. **Reporting**: All transactions are logged for investigation and monthly statements

## Architecture

The system consists of four microservices communicating through Kafka topics:

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│   Banking API   │───▶│  Kafka Topics    │───▶│  Consumer Services  │
│    Service      │    │                  │    │                     │
│  (Producer)     │    │ • valid-trans    │    │ • Account Manager   │
└─────────────────┘    │ • suspicious-    │    │ • User Notification │
                       │   trans          │    │ • Reporting Service │
                       └──────────────────┘    └─────────────────────┘
```

### Services

#### 1. Banking API Service (Producer)
- **Purpose**: Entry point for all credit card transactions
- **Functionality**: 
  - Reads incoming transactions from `user-transactions.txt`
  - Compares transaction location with user's residence from `user-residence.txt`
  - Routes transactions to appropriate Kafka topics based on fraud detection logic
- **Topics**: Produces to `valid-transactions` and `suspicious-transactions`

#### 2. Account Manager Service (Consumer)
- **Purpose**: Processes legitimate transactions
- **Functionality**:
  - Consumes from `valid-transactions` topic
  - Authorizes transactions and transfers money
  - Simulates account balance updates
- **Consumer Group**: `account-manager`

#### 3. User Notification Service (Consumer)
- **Purpose**: Handles suspicious transaction alerts
- **Functionality**:
  - Consumes from `suspicious-transactions` topic
  - Sends notifications to users for transaction approval/rejection
- **Consumer Group**: `user-notification`

#### 4. Reporting Service (Consumer)
- **Purpose**: Transaction logging and reporting
- **Functionality**:
  - Consumes from both topics
  - Stores transactions for investigation and monthly statements
- **Consumer Group**: `reporting`

## Kafka Topics

| Topic Name | Partitions | Replication Factor | Purpose |
|------------|------------|-------------------|---------|
| `valid-transactions` | 3 | 3 | Legitimate transactions for processing |
| `suspicious-transactions` | 2 | 3 | Flagged transactions requiring user approval |

## Technology Stack

- **Java 11**: Core programming language
- **Apache Kafka 2.3.0**: Message broker for service communication
- **Jackson 2.10.1**: JSON serialization/deserialization
- **Maven**: Build and dependency management
- **Log4j**: Logging framework

## Project Structure

```
├── account-manager/           # Account management service
│   ├── src/main/java/
│   │   ├── Application.java   # Main consumer application
│   │   └── Transaction.java   # Transaction model with deserializer
│   └── pom.xml
├── bank-api-service/          # Main API service (producer)
│   ├── src/main/java/
│   │   ├── Application.java           # Main producer application
│   │   ├── Transaction.java           # Transaction model with serializer
│   │   ├── IncomingTransactionsReader.java  # Reads transaction data
│   │   └── UserResidenceDatabase.java       # User residence lookup
│   ├── src/main/resources/
│   │   ├── user-transactions.txt      # Sample transaction data
│   │   └── user-residence.txt         # User residence data
│   └── pom.xml
├── reporting-service/         # Reporting and analytics service
├── user-notification-service/ # User notification service
└── README.md
```

## Sample Data

### User Transactions
```
john1967 Germany 110
msmith2015 California 50
tom_stevens12 England 1000
```

### User Residence
```
john1967 Germany
msmith2015 Oregon
tom_stevens12 England
```

## Getting Started

### Prerequisites

1. **Java 11** or higher
2. **Apache Kafka** (download from [kafka.apache.org](https://kafka.apache.org/downloads))
3. **Maven** for building the projects

### Kafka Setup

1. **Start Zookeeper**:
   ```bash
   bin/zookeeper-server-start.sh config/zookeeper.properties
   ```

2. **Start Kafka Brokers** (3 instances):
   ```bash
   # Broker 1 (port 9092)
   bin/kafka-server-start.sh config/server.properties
   
   # Broker 2 (port 9093) - modify server.properties
   bin/kafka-server-start.sh config/server-1.properties
   
   # Broker 3 (port 9094) - modify server.properties  
   bin/kafka-server-start.sh config/server-2.properties
   ```

3. **Create Topics**:
   ```bash
   # Valid transactions topic
   bin/kafka-topics.sh --create --topic valid-transactions \
     --bootstrap-server localhost:9092 \
     --partitions 3 --replication-factor 3
   
   # Suspicious transactions topic
   bin/kafka-topics.sh --create --topic suspicious-transactions \
     --bootstrap-server localhost:9092 \
     --partitions 2 --replication-factor 3
   ```

4. **Verify Topics**:
   ```bash
   bin/kafka-topics.sh --list --bootstrap-server localhost:9092
   ```

### Building and Running

1. **Build each service**:
   ```bash
   cd bank-api-service
   mvn clean package
   
   cd ../account-manager
   mvn clean package
   
   # Repeat for other services
   ```

2. **Run the services**:
   ```bash
   # Start consumers first
   java -jar account-manager/target/account-manager-1.0-SNAPSHOT-jar-with-dependencies.jar
   
   # Start producer
   java -jar bank-api-service/target/banking-api-service-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

## Learning Objectives

This project demonstrates key Kafka concepts:

- **Producer/Consumer Pattern**: How services communicate asynchronously
- **Topic Partitioning**: Load distribution across multiple partitions
- **Replication**: Data durability and fault tolerance
- **Consumer Groups**: Parallel processing and load balancing
- **Serialization**: Custom serializers/deserializers for complex objects
- **Message Routing**: Conditional message routing based on business logic

## Key Kafka Features Demonstrated

1. **Message Serialization**: Custom JSON serialization for Transaction objects
2. **Producer Configuration**: Bootstrap servers, client ID, serializers
3. **Consumer Configuration**: Consumer groups, auto-commit settings, deserializers
4. **Topic Management**: Multiple topics with different partition strategies
5. **Fault Tolerance**: Multi-broker setup with replication
6. **Message Ordering**: Partition-level ordering guarantees

## Fraud Detection Logic

The system implements a simple fraud detection algorithm:

```java
if (userResidence.equals(transaction.getTransactionLocation())) {
    // Send to valid-transactions topic
    record = new ProducerRecord<>(VALID_TRANSACTIONS_TOPIC, transaction.getUser(), transaction);
} else {
    // Send to suspicious-transactions topic  
    record = new ProducerRecord<>(SUSPICIOUS_TRANSACTIONS_TOPIC, transaction.getUser(), transaction);
}
```

## Monitoring and Debugging

- **Console Output**: Each service logs message processing details
- **Kafka Tools**: Use Kafka command-line tools to monitor topics and consumer groups
- **Message Inspection**: View messages using kafka-console-consumer


This project provides a solid foundation for understanding Kafka in distributed systems and can be extended with additional features as you advance in your learning journey.