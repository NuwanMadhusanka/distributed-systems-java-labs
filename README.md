# ZooKeeper Leader Election Implementation

A Java implementation of the ZooKeeper leader election algorithm for learning distributed systems and cloud computing concepts.

## Features

- **Fault Tolerance**: Any number of nodes can fail, and the cluster stays functional
- **Horizontal Scalability**: Add nodes dynamically without service interruption
- **No Performance Bottlenecks**: Eliminates the Herd Effect through optimized watch mechanism

## Prerequisites

- Java Development Kit (JDK) 8 or higher
- Apache ZooKeeper 3.x
- Maven or Gradle (optional, for dependency management)

## Dependencies

Add the ZooKeeper client dependency to your project:

### Maven
```xml
<dependency>
    <groupId>org.apache.zookeeper</groupId>
    <artifactId>zookeeper</artifactId>
    <version>3.8.0</version>
</dependency>
```

### Gradle
```gradle
implementation 'org.apache.zookeeper:zookeeper:3.8.0'
```

## Setup Instructions

### 1. Install and Start ZooKeeper

Download ZooKeeper from the [official website](https://zookeeper.apache.org/releases.html).

**Start ZooKeeper Server:**
```bash
# Navigate to ZooKeeper directory
cd apache-zookeeper-x.x.x-bin

# Start the server
bin/zkServer.sh start  # Linux/Mac
bin\zkServer.cmd start # Windows
```

**Verify ZooKeeper is running:**
```bash
bin/zkCli.sh -server localhost:2181
```

### 2. Build the Project

**Compile the Java file:**
```bash
javac -cp zookeeper-3.8.0.jar LeaderElection.java
```

**Create JAR file:**
```bash
# Create manifest file
echo "Main-Class: LeaderElection" > manifest.txt

# Create JAR
jar cfm LeaderElection.jar manifest.txt LeaderElection.class
```

**Or using Maven:**
```bash
mvn clean package
```

## Running the Application

### Run Multiple Instances

Open multiple terminal windows and run:

**Terminal 1:**
```bash
java -jar LeaderElection.jar
```

**Terminal 2:**
```bash
java -jar LeaderElection.jar
```

**Terminal 3:**
```bash
java -jar LeaderElection.jar
```

Or with classpath:
```bash
java -cp LeaderElection.jar:zookeeper-3.8.0.jar LeaderElection
```

## How It Works

### Algorithm Overview

1. **Node Registration**: Each node creates an ephemeral sequential znode under `/election`
2. **Leader Determination**: The node with the smallest sequence number becomes the leader
3. **Watch Mechanism**: Non-leader nodes watch only their immediate predecessor (eliminates Herd Effect)
4. **Re-election**: When a node fails, only the next node is notified and triggers re-election

### Example Output

**Leader Node:**
```
Successfully connected to ZooKeeper
Created znode: /election/c_0000000001
I am the leader
```

**Follower Node:**
```
Successfully connected to ZooKeeper
Created znode: /election/c_0000000003
I am not the leader
Watching znode: c_0000000002
```

## Testing Scenarios

### 1. Leader Failure
- Start 3 nodes
- Kill the leader node (Ctrl+C)
- Observe the next node becoming the new leader

### 2. Follower Failure
- Start 3 nodes
- Kill a follower node
- Observe that only the watching node is notified (no Herd Effect)

### 3. Dynamic Scaling
- Start 2 nodes
- Add more nodes while the cluster is running
- Observe automatic integration into the election

## Configuration

Modify these constants in the code to customize behavior:
```java
private static final String ZOOKEEPER_SERVER_ADDRESS = "localhost:2181";
private static final int ZOOKEEPER_SESSION_TIMEOUT_MS = 3000;
private static final String LEADER_ELECTION_NAMESPACE = "/election";
```

## Troubleshooting

### Connection Refused
- Ensure ZooKeeper is running on `localhost:2181`
- Check firewall settings

### Session Timeout
- Increase `ZOOKEEPER_SESSION_TIMEOUT_MS` if network is slow
- Default: 3000ms (3 seconds)

### Port Already in Use
- Change ZooKeeper port in `zoo.cfg`
- Update `ZOOKEEPER_SERVER_ADDRESS` in the code

## Key Concepts Demonstrated

- **Ephemeral Sequential Nodes**: Automatically deleted when client disconnects
- **Watches**: Efficient notification mechanism
- **Herd Effect Elimination**: Only one node watches its predecessor
- **Automatic Failover**: Seamless leader re-election on failure

## Learning Objectives

This implementation helps understand:
- Distributed consensus mechanisms
- ZooKeeper coordination service
- Fault-tolerant system design
- Leader election patterns in distributed systems

## Cleanup

Stop ZooKeeper server:
```bash
bin/zkServer.sh stop  # Linux/Mac
bin\zkServer.cmd stop # Windows
```

Remove znodes (optional):
```bash
zkCli.sh
deleteall /election
quit
```

## License

This is educational code for learning purposes.

## References

- [Apache ZooKeeper Documentation](https://zookeeper.apache.org/doc/current/)
- [ZooKeeper Recipes - Leader Election](https://zookeeper.apache.org/doc/current/recipes.html#sc_leaderElection)

---

**Note**: This implementation is for educational purposes only and demonstrates core concepts. Production systems should include additional error handling, logging, and monitoring capabilities.