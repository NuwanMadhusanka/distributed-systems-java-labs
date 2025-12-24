# ZooKeeper Service Registry & Discovery

A comprehensive Java implementation demonstrating **Service Registry** and **Service Discovery** patterns using Apache ZooKeeper. This project is designed for learning distributed systems concepts focusing on dynamic service registration, discovery, and cluster membership management.

> **Note**: This branch focuses on Service Registry concepts. Leader Election is covered in a separate branch with its own documentation.

## 🎯 Learning Objectives

This project teaches core service registry concepts:
- **Service Registration**: How services announce their availability to the cluster
- **Service Discovery**: How clients find and connect to available services
- **Dynamic Membership**: Real-time tracking of service instances joining/leaving
- **Health Monitoring**: Automatic cleanup of failed service instances
- **ZooKeeper Coordination**: Using ZooKeeper as a service registry backend

## 📁 Project Structure

```
src/main/java/
├── Application.java                    # Main application demonstrating service registry
├── OnElectionAction.java              # Integration with leader election (separate concept)
└── cluster/management/
    ├── ServiceRegistry.java           # Core service registry implementation
    ├── LeaderElection.java            # Leader election (covered in separate branch)
    └── OnElectionCallback.java        # Interface for election callbacks
```

## 🏗️ Service Registry Architecture

### Core Service Registry Component

The `ServiceRegistry` class implements the service registry pattern with these key responsibilities:

1. **Service Registration**: Register service instances with their network addresses
2. **Service Discovery**: Retrieve list of available service instances
3. **Health Monitoring**: Automatic cleanup when services become unavailable
4. **Real-time Updates**: Notify clients when service topology changes

### ZooKeeper Node Structure for Service Registry

```
/service_registry/                   # Root path for all services
├── service_node_0000000001         # Service instance 1 (ephemeral sequential)
├── service_node_0000000002         # Service instance 2 (ephemeral sequential)
└── service_node_0000000003         # Service instance 3 (ephemeral sequential)
```

Each service node contains:
- **Node Data**: Service address (e.g., "http://hostname:8080")
- **Node Type**: Ephemeral Sequential (auto-cleanup on disconnect)
- **Sequence Number**: Automatic ordering by ZooKeeper

## 🔄 Service Registry Flow

### 1. Service Registration Process

```mermaid
graph TD
    A[Service Starts] --> B[Connect to ZooKeeper]
    B --> C[Create Service Registry Root]
    C --> D[Register Service Instance]
    D --> E[Create Ephemeral Sequential Node]
    E --> F[Store Service Address as Data]
    F --> G[Service Available for Discovery]
    G --> H[Monitor for Updates]
```

### 2. Service Discovery Process

```mermaid
graph TD
    A[Client Needs Service] --> B[Query Service Registry]
    B --> C[Get All Child Nodes]
    C --> D[Read Service Addresses]
    D --> E[Return Available Services List]
    E --> F[Client Selects Service]
    F --> G[Establish Connection]
```

### 3. Automatic Cleanup on Failure

```mermaid
graph TD
    A[Service Instance Fails] --> B[ZooKeeper Session Expires]
    B --> C[Ephemeral Node Deleted]
    C --> D[Watch Event Triggered]
    D --> E[Registry Updates Service List]
    E --> F[Clients Get Updated List]
```

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Apache ZooKeeper 3.8.5**
- **Maven 3.6+**

### 1. Start ZooKeeper Server

```bash
# Download and start ZooKeeper
wget https://downloads.apache.org/zookeeper/zookeeper-3.8.5/apache-zookeeper-3.8.5-bin.tar.gz
tar -xzf apache-zookeeper-3.8.5-bin.tar.gz
cd apache-zookeeper-3.8.5-bin

# Start ZooKeeper
bin/zkServer.sh start  # Linux/Mac
bin\zkServer.cmd start # Windows
```

### 2. Build the Project

```bash
mvn clean compile assembly:single
```

### 3. Run Service Registry Demo

**Terminal 1 - Service Instance 1:**
```bash
java -jar target/zookeeper-leader-election-1.0.0-jar-with-dependencies.jar 8080
```

**Terminal 2 - Service Instance 2:**
```bash
java -jar target/zookeeper-leader-election-1.0.0-jar-with-dependencies.jar 8081
```

**Terminal 3 - Service Instance 3:**
```bash
java -jar target/zookeeper-leader-election-1.0.0-jar-with-dependencies.jar 8082
```

## 📊 Service Registry Output Examples

### Service Registration:
```
Successfully connected to ZooKeeper
Service instance registered successfully
Available service addresses: [http://hostname:8080, http://hostname:8081]
```

### Service Discovery Updates:
```
Available service addresses: [http://hostname:8080, http://hostname:8081, http://hostname:8082]
Available service addresses: [http://hostname:8080, http://hostname:8082]  # After 8081 fails
```

## 🔍 Key Service Registry Methods

### ServiceRegistry Class API

```java
public class ServiceRegistry {
    // Register this service instance
    public void registerServiceInstance(String serviceAddress)
    
    // Get all available service addresses
    public List<String> getAvailableServiceAddresses()
    
    // Subscribe to service topology changes
    public void subscribeToServiceUpdates()
    
    // Unregister this service instance
    public void unregisterServiceInstance()
    
    // Internal: Refresh cached service list
    private void refreshServiceAddressList()
}
```

### Usage Example

```java
// Create service registry
ServiceRegistry registry = new ServiceRegistry(zooKeeperClient);

// Register this service
String myAddress = "http://localhost:8080";
registry.registerServiceInstance(myAddress);

// Discover other services
List<String> services = registry.getAvailableServiceAddresses();
System.out.println("Available services: " + services);

// Subscribe to updates
registry.subscribeToServiceUpdates();
```

## 🧪 Service Registry Testing Scenarios

### 1. Dynamic Service Registration
```bash
# Start first service - observe empty registry
# Start second service - observe it appears in registry
# Start third service - observe all services listed
```

### 2. Service Failure Detection
```bash
# Start multiple services
# Kill one service (Ctrl+C)
# Observe automatic removal from registry
# Remaining services see updated list
```

### 3. Network Partition Recovery
```bash
# Start services
# Stop ZooKeeper temporarily
# Restart ZooKeeper
# Observe services re-register automatically
```

## 🎓 Service Registry Learning Points

### 1. **Service Discovery Patterns**

**Client-Side Discovery:**
- Clients query registry directly
- Clients handle load balancing
- Lower latency, higher client complexity

**Server-Side Discovery:**
- Load balancer queries registry
- Clients connect to load balancer
- Higher latency, simpler clients

### 2. **Health Checking Strategies**

**Ephemeral Nodes (This Implementation):**
- Automatic cleanup on disconnect
- Session-based health checking
- Simple but coarse-grained

**Heartbeat-Based:**
- Active health reporting
- More granular health status
- Requires additional complexity

### 3. **Service Registry Trade-offs**

**Consistency vs Availability:**
- Strong consistency: All clients see same view
- High availability: Registry remains accessible during partitions
- ZooKeeper provides strong consistency

### 4. **Real-World Considerations**

**Service Metadata:**
- Version information
- Health status
- Capability descriptions
- Load metrics

**Security:**
- Authentication for registration
- Authorization for discovery
- Encrypted communication

## 🔧 Configuration

### Service Registry Settings
```java
// In ServiceRegistry.java
private static final String SERVICE_REGISTRY_ROOT_PATH = "/service_registry";

// In Application.java
private static final String ZOOKEEPER_SERVER_ADDRESS = "localhost:2181";
private static final int ZOOKEEPER_SESSION_TIMEOUT_MS = 3000;
```

### Customization Options
- Change registry root path for different service types
- Adjust session timeout for different network conditions
- Modify service address format (HTTP, TCP, etc.)

## 🐛 Troubleshooting Service Registry

### Common Issues

**Services Not Appearing:**
```bash
# Check ZooKeeper connection
bin/zkCli.sh
ls /service_registry
```

**Stale Service Entries:**
- Verify ephemeral node creation
- Check session timeout settings
- Monitor ZooKeeper logs

**Discovery Delays:**
- Watch events may have slight delays
- Consider polling as backup mechanism
- Tune ZooKeeper tick time

## 🧹 Cleanup

```bash
# Stop ZooKeeper
bin/zkServer.sh stop

# Clean up service registry (optional)
bin/zkCli.sh
deleteall /service_registry
quit
```

## 📚 Service Registry Resources

### Patterns and Best Practices
- [Microservices Patterns - Service Registry](https://microservices.io/patterns/service-registry.html)
- [Service Discovery in Distributed Systems](https://www.nginx.com/blog/service-discovery-in-a-microservices-architecture/)
- [ZooKeeper Service Discovery Recipe](https://zookeeper.apache.org/doc/current/recipes.html)

### Alternative Implementations
- **Consul**: HashiCorp's service discovery solution
- **Eureka**: Netflix's service registry
- **etcd**: CoreOS distributed key-value store
- **Kubernetes Services**: Built-in service discovery

## 🤝 Extending This Implementation

Ideas for enhancement:
- Add service health checks beyond session monitoring
- Implement service versioning and compatibility
- Add service metadata (tags, capabilities, load metrics)
- Create client-side load balancing
- Add service dependency tracking

## 📄 License

This project is for educational purposes. Use freely for learning service registry and discovery concepts.

---

**💡 Learning Tip**: Try running this with different service configurations and observe how the registry maintains real-time awareness of service topology. This is the foundation of modern microservices architectures!