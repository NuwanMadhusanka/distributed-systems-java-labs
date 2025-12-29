# Distributed Document Search System

## 📖 The Learning Journey

This project represents a hands-on exploration into the fascinating world of distributed systems, born from the practical challenges of building scalable search infrastructure. Imagine needing to search through thousands of documents instantly - a single machine quickly becomes overwhelmed, but what if we could harness the power of multiple computers working together? This distributed document search system tackles exactly that challenge, demonstrating how modern distributed architectures solve real-world scalability problems.

The journey begins with a simple HTML interface where users type their search queries, but behind the scenes lies a sophisticated orchestra of distributed components. The frontend discovers available search coordinators through ZooKeeper's service registry, seamlessly converting user requests from JSON to Protocol Buffers for efficient network communication. The elected leader coordinator then intelligently divides the document corpus among worker nodes, using pure Java serialization for lightning-fast inter-node communication. Each worker processes its assigned documents in parallel, calculating TF-IDF relevance scores, before results flow back through the system to present users with ranked, relevant documents in milliseconds.

This isn't just code - it's a complete distributed systems education compressed into a working search engine. Every component demonstrates fundamental concepts: leader election ensures coordination, service discovery enables dynamic scaling, load balancing distributes work efficiently, and fault tolerance keeps the system running even when nodes fail. Built during the "Distributed Systems & Cloud Computing with Java" course on Udemy, this project transforms theoretical distributed systems concepts into tangible, working software that you can run, modify, and learn from.

A comprehensive learning project implementing a distributed document search engine using Java, demonstrating key distributed systems concepts and cloud computing principles.

## Disclaimer & License

This project is based on the Udemy course
"Distributed Systems & Cloud Computing with Java" by Michael Pogrebinsky.

The original source code is licensed under the MIT License:
see [LICENSE](./LICENSE) for details.

This repository is intended for **educational and learning purposes only**.
Modifications and documentation are added by me for learning
distributed systems concepts.

## 📚 Learning Context

This project was developed as part of the **"Distributed Systems & Cloud Computing with Java 
"** course on Udemy. It serves as a hands-on implementation of distributed systems concepts, focusing on building a scalable document search engine from scratch.

**⚠️ Educational Purpose Only**: This project is designed for learning and demonstration purposes. It showcases distributed systems patterns and is not intended for production use.

## 🔄 High-Level System Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           DISTRIBUTED SEARCH SYSTEM FLOW                            │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                     │
│  1. USER INTERACTION (HTML/CSS/JS Frontend)                                        │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  Browser → HTML Form → JavaScript → AJAX POST                          │   │
│     │  JSON: {"search_query": "machine learning", "min_score": 0.5}          │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  2. FRONTEND SERVICE DISCOVERY (Java Backend)                                      │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  UserSearchHandler → ServiceRegistry → ZooKeeper                       │   │
│     │  • Discovers available coordination services                            │   │
│     │  • Selects random coordinator for load balancing                       │   │
│     │  • JSON → Protocol Buffers conversion (Jackson → Protobuf)             │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  3. FRONTEND-TO-COORDINATOR COMMUNICATION (Protocol Buffers)                       │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  HTTP POST → Coordinator Endpoint                                      │   │
│     │  Payload: SearchModel.Request.newBuilder()                             │   │
│     │           .setSearchQuery("machine learning").build().toByteArray()    │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  4. COORDINATOR TASK DISTRIBUTION (Leader Node)                                    │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  SearchCoordinator:                                                     │   │
│     │  • Splits document corpus among available workers                       │   │
│     │  • Creates Task objects: new Task(searchTerms, documentSubset)         │   │
│     │  • Distributes tasks to workers via HTTP POST                          │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  5. COORDINATOR-TO-WORKER COMMUNICATION (Java Standard Serialization)             │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  SerializationUtils.serialize(task) → Byte Stream                      │   │
│     │  • NO Jackson, NO JSON - Pure Java ObjectOutputStream                  │   │
│     │  • HTTP POST with byte[] payload to worker endpoints                   │   │
│     │  • Workers deserialize: (Task) SerializationUtils.deserialize(bytes)  │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  6. PARALLEL WORKER PROCESSING                                                     │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  Each SearchWorker:                                                     │   │
│     │  • Processes assigned document subset                                   │   │
│     │  • Calculates TF-IDF scores for search terms                           │   │
│     │  • Creates Result objects with DocumentData                            │   │
│     │  • Returns serialized Result via byte stream                           │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
│                                        │                                           │
│                                        ▼                                           │
│  7. RESULT AGGREGATION & RESPONSE                                                  │
│     ┌─────────────────────────────────────────────────────────────────────────┐   │
│     │  Coordinator:                                                           │   │
│     │  • Collects Results from all workers (Java deserialization)            │   │
│     │  • Aggregates and ranks documents by TF-IDF scores                     │   │
│     │  • Returns Protocol Buffers response to frontend                       │   │
│     │  Frontend: Protobuf → JSON conversion → HTML display                   │   │
│     └─────────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

## 🔧 Communication Protocols & Serialization

### **Frontend ↔ Coordination Service**
- **Format**: Protocol Buffers (binary)
- **Transport**: HTTP POST requests
- **Conversion**: Jackson JSON ↔ Protobuf (in UserSearchHandler)
- **Discovery**: ZooKeeper service registry for coordinator endpoints

### **Coordinator ↔ Workers**  
- **Format**: Java Standard Serialization (ObjectOutputStream/ObjectInputStream)
- **Transport**: HTTP POST with byte[] payload
- **No External Libraries**: Pure Java serialization, no Jackson or JSON
- **Objects**: Task and Result classes implement Serializable interface

### **Service Discovery**
- **ZooKeeper**: Centralized service registry for all nodes
- **Dynamic Discovery**: Real-time coordinator/worker endpoint updates
- **Load Balancing**: Random coordinator selection from available services

## 🏗️ High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Distributed Search System                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────┐    ┌─────────────────┐    ┌──────────────┐ │
│  │   Web Frontend  │    │   ZooKeeper     │    │   Search     │ │
│  │   (React/HTML)  │    │   Cluster       │    │   Nodes      │ │
│  │                 │    │   Coordination  │    │   (Workers)  │ │
│  └─────────────────┘    └─────────────────┘    └──────────────┘ │
│           │                       │                      │      │
│           │              ┌────────┴────────┐            │      │
│           │              │                 │            │      │
│           │         ┌────▼────┐       ┌────▼────┐      │      │
│           │         │ Leader  │       │ Leader  │      │      │
│           │         │Election │       │Election │      │      │
│           │         │ Node 1  │       │ Node 2  │      │      │
│           │         └─────────┘       └─────────┘      │      │
│           │                                            │      │
│           └────────────────────────────────────────────┘      │
│                              │                                │
│                    ┌─────────▼─────────┐                     │
│                    │  Document Corpus  │                     │
│                    │  (Classic Books)  │                     │
│                    └───────────────────┘                     │
└─────────────────────────────────────────────────────────────────┘
```

## 🎯 Key Distributed Systems Concepts Demonstrated

### 1. **Service Discovery & Registry**
- **ZooKeeper Integration**: Automatic service registration and discovery
- **Dynamic Node Management**: Nodes join/leave cluster automatically
- **Health Monitoring**: Continuous monitoring of node availability

### 2. **Leader Election**
- **Consensus Algorithm**: ZooKeeper-based leader election
- **Role Assignment**: Dynamic coordinator vs worker role assignment
- **Fault Tolerance**: Automatic re-election on leader failure

### 3. **Load Balancing & Distribution**
- **Work Distribution**: Intelligent task partitioning across workers
- **Request Routing**: Automatic load balancing of search requests
- **Horizontal Scaling**: Add/remove nodes dynamically

### 4. **Communication Protocols**
- **HTTP/REST APIs**: JSON-based communication
- **Protocol Buffers**: Efficient binary serialization
- **Asynchronous Processing**: Non-blocking request handling

### 5. **Distributed Computing Patterns**
- **Map-Reduce Pattern**: Distributed document processing
- **Scatter-Gather**: Parallel search across multiple nodes

### 6. **Data Consistency & Coordination**
- **Distributed Coordination**: ZooKeeper for cluster state management
- **Service Registry**: Centralized service discovery
- **Configuration Management**: Distributed configuration updates

## 🏛️ System Components

### 1. **Distributed Search Cluster Node** (`distributed-search-cluster-node/`)
The core distributed search engine implementation:

- **Search Coordinator**: Orchestrates distributed search operations
- **Search Workers**: Process document subsets in parallel  
- **Leader Election**: ZooKeeper-based consensus for coordinator selection
- **Service Registry**: Automatic node discovery and registration
- **TF-IDF Algorithm**: Text relevance scoring implementation
- **HTTP Server**: RESTful API endpoints for search requests

**Key Technologies**: Java, ZooKeeper, HTTP Server, Protocol Buffers

### 2. **Web Frontend** (`distributed-search-frontend/`)
Java-based web service with HTML interface for interacting with the distributed search system:

- **Simple Search Interface**: Clean HTML form with search input and parameter controls
- **Search Parameters**: Maximum results and minimum score filtering options
- **Results Table**: Dynamic table display with document names and relevance scores
- **Service Discovery**: ZooKeeper-based coordinator discovery and load balancing
- **Protocol Translation**: JSON ↔ Protocol Buffers conversion for cluster communication
- **Error Handling**: Basic error display and connection status handling

**Key Technologies**: Java, Maven, HTML/CSS/JavaScript, jQuery, Jackson JSON, Protocol Buffers, ZooKeeper

## 🚀 Getting Started

### Prerequisites
- **Java 11+**: Core runtime environment
- **Apache ZooKeeper**: Distributed coordination service
- **Maven**: Build and dependency management

### Quick Start

1. **Start ZooKeeper**:
   ```bash
   # Download and start ZooKeeper on localhost:2181
   zkServer.sh start
   ```

2. **Build and Run Search Nodes**:
   ```bash
   cd distributed-search-cluster-node
   mvn clean compile
   
   # Start multiple nodes (different terminals)
   java Application 8080  # Node 1
   java Application 8081  # Node 2  
   java Application 8082  # Node 3
   ```

3. **Start Frontend**:
   ```bash
   cd distributed-search-frontend
   mvn clean compile
   java Application 9000  # Frontend service on port 9000
   ```

4. **Access the System**:
   - Frontend: `http://localhost:9000`
   - Direct API: `http://localhost:8080/search`

## 🔍 How It Works

### Search Process Flow

1. **User Query**: User submits search query through web interface
2. **Load Balancing**: Frontend routes request to available coordinator
3. **Task Distribution**: Coordinator splits document corpus among workers
4. **Parallel Processing**: Workers compute TF-IDF scores for their document subset
5. **Result Aggregation**: Coordinator combines and ranks all results
6. **Response Delivery**: Ranked results returned to user interface

### Cluster Management

1. **Node Startup**: New nodes register with ZooKeeper service registry
2. **Leader Election**: ZooKeeper coordinates leader selection among nodes
3. **Role Assignment**: Leader becomes coordinator, others become workers
4. **Dynamic Scaling**: Add/remove nodes without system downtime
5. **Fault Recovery**: Automatic failover and re-election on node failures

## 📊 Performance Characteristics

- **Horizontal Scalability**: Linear performance improvement with additional nodes
- **Fault Tolerance**: System continues operating with node failures
- **Load Distribution**: Automatic work balancing across available workers
- **Low Latency**: Parallel processing reduces search response time

## 🛠️ Development & Learning

### Key Learning Outcomes

- **Distributed Systems Design**: Understanding of distributed architecture patterns
- **Consensus Algorithms**: Practical implementation of leader election
- **Service Discovery**: ZooKeeper-based service coordination
- **Load Balancing**: Request distribution strategies
- **Fault Tolerance**: Building resilient distributed systems
- **Protocol Design**: HTTP/REST and binary protocol implementation

### Extending the System

- **Add Caching**: Implement distributed caching layer
- **Enhance Search**: Add fuzzy matching, stemming, synonyms
- **Monitoring**: Add metrics collection and dashboards
- **Security**: Implement authentication and authorization
- **Persistence**: Add distributed data storage

## 📁 Project Structure

```
distributed-systems-java-labs/
├── README.md                           # This file
├── distributed-search-cluster-node/    # Core search engine
│   ├── src/main/java/
│   │   ├── Application.java            # Main application entry point
│   │   ├── CoordinationServiceClient.java # Client for coordination services
│   │   ├── OnElectionAction.java       # Role assignment logic
│   │   ├── cluster/management/         # ZooKeeper integration
│   │   │   ├── LeaderElection.java     # Consensus algorithm
│   │   │   ├── OnElectionCallback.java # Election event interface
│   │   │   └── ServiceRegistry.java    # Service discovery
│   │   ├── search/                     # Search algorithms
│   │   │   ├── JsonSearchCoordinator.java # JSON-aware coordinator
│   │   │   ├── SearchCoordinator.java  # Main search coordinator
│   │   │   ├── SearchWorker.java       # Worker node implementation
│   │   │   └── TFIDF.java              # Search algorithm
│   │   ├── networking/                 # HTTP server/client
│   │   │   ├── OnRequestCallback.java  # Request handler interface
│   │   │   ├── WebClient.java          # HTTP client
│   │   │   └── WebServer.java          # HTTP server
│   │   └── model/                      # Data models
│   │       ├── DocumentData.java       # Document metadata
│   │       ├── Result.java             # Search results
│   │       ├── SerializationUtils.java # Java serialization utilities
│   │       ├── Task.java               # Search tasks
│   │       └── proto/                  # Protocol buffer definitions
│   ├── src/main/resources/books/       # Document corpus (20 classic books)
│   └── pom.xml                         # Maven configuration
└── distributed-search-frontend/        # Web interface (Java + HTML)
    ├── src/main/java/
    │   ├── Application.java            # Frontend service entry point (Port 9000)
    │   ├── cluster/management/
    │   │   └── ServiceRegistry.java    # ZooKeeper service discovery
    │   ├── model/                      # Frontend data models
    │   │   ├── FrontendSearchRequest.java  # Search request model
    │   │   ├── FrontendSearchResponse.java # Search response model
    │   │   └── proto/
    │   │       └── SearchModel.java    # Protocol buffer definitions
    │   ├── networking/                 # HTTP communication
    │   │   ├── OnRequestCallback.java  # Request handler interface
    │   │   ├── WebClient.java          # HTTP client
    │   │   └── WebServer.java          # HTTP server
    │   └── search/
    │       └── UserSearchHandler.java  # Request processing & service discovery
    ├── src/main/resources/
    │   ├── ui_assets/                  # Static web assets
    │   │   ├── index.html              # Main HTML interface
    │   │   ├── javascript.js           # Frontend logic (jQuery + AJAX)
    │   │   └── style.css               # Styling
    │   ├── books/                      # Document corpus (20 classic books)
    │   └── log4j.properties            # Logging configuration
    └── pom.xml                         # Maven configuration
```


## 📝 Course Reference

**Course**: "Distributed Systems & Cloud Computing with Java" on Udemy  
**Project**: "Build Distributed Document Search"  
**Focus**: Hands-on implementation of distributed systems concepts

---

**Note**: This is a learning project created for educational purposes. The implementation prioritizes clarity and demonstration of concepts over production-ready optimizations.