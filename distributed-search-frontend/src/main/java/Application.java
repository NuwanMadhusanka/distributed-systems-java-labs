
import cluster.management.ServiceRegistry;
import networking.WebServer;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooKeeper;
import search.UserSearchHandler;

import java.io.IOException;

public class Application implements Watcher {
    private static final String ZOOKEEPER_SERVER_ADDRESS = "localhost:2181";
    private static final int ZOOKEEPER_SESSION_TIMEOUT_MS = 3000;
    private ZooKeeper zooKeeper;

    public static void main(String[] args) throws IOException, InterruptedException, KeeperException {
        int currentServerPort = 9000;
        if (args.length == 1) {
            currentServerPort = Integer.parseInt(args[0]);
        }

        Application application = new Application();
        ZooKeeper zooKeeper = application.connectToZooKeeper();

        ServiceRegistry coordinatorsServiceRegistry = new ServiceRegistry(zooKeeper, ServiceRegistry.COORDINATORS_REGISTRY_ZNODE);

        UserSearchHandler searchHandler = new UserSearchHandler(coordinatorsServiceRegistry);
        WebServer webServer = new WebServer(currentServerPort, searchHandler);
        webServer.startServer();

        System.out.println("Server is listening on port " + currentServerPort);

        application.run();
        application.closeConnection();

        System.out.println("Disconnected from ZooKeeper, exiting application");
    }

    private ZooKeeper connectToZooKeeper() throws IOException {
        this.zooKeeper = new ZooKeeper(ZOOKEEPER_SERVER_ADDRESS, ZOOKEEPER_SESSION_TIMEOUT_MS, this);
        return zooKeeper;
    }

    private void run() throws InterruptedException {
        synchronized (zooKeeper) {
            zooKeeper.wait();
        }
    }

    private void closeConnection() throws InterruptedException {
        zooKeeper.close();
    }

    @Override
    public void process(WatchedEvent event) {
        switch (event.getType()) {
            case None:
                if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                    System.out.println("Successfully connected to ZooKeeper");
                } else {
                    synchronized (zooKeeper) {
                        System.out.println("ZooKeeper connection closed");
                        zooKeeper.notifyAll();
                    }
                }
        }
    }
}
