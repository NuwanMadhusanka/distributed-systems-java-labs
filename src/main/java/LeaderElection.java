import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class LeaderElection implements Watcher {

    private static final String ZOOKEEPER_SERVER_ADDRESS = "localhost:2181";
    private static final int ZOOKEEPER_SESSION_TIMEOUT_MS = 3000;
    private static final String LEADER_ELECTION_NAMESPACE = "/election";

    private ZooKeeper zooKeeper;
    private String currentNodeName;

    public static void main(String[] args)
            throws IOException, InterruptedException, KeeperException {

        LeaderElection leaderElection = new LeaderElection();

        leaderElection.connectToZooKeeper();
        leaderElection.registerForLeaderElection();
        leaderElection.performLeaderElection();
        leaderElection.blockUntilDisconnected();
        leaderElection.closeConnection();

        System.out.println("Disconnected from ZooKeeper, exiting application");
    }

    private void connectToZooKeeper() throws IOException {
        this.zooKeeper = new ZooKeeper(
                ZOOKEEPER_SERVER_ADDRESS,
                ZOOKEEPER_SESSION_TIMEOUT_MS,
                this
        );
    }

    private void registerForLeaderElection()
            throws InterruptedException, KeeperException {

        String nodePrefix = LEADER_ELECTION_NAMESPACE + "/c_";
        String fullNodePath = zooKeeper.create(
                nodePrefix,
                new byte[]{},
                ZooDefs.Ids.OPEN_ACL_UNSAFE,
                CreateMode.EPHEMERAL_SEQUENTIAL
        );

        System.out.println("Created znode: " + fullNodePath);
        this.currentNodeName =
                fullNodePath.replace(LEADER_ELECTION_NAMESPACE + "/", "");
    }

    private void performLeaderElection()
            throws InterruptedException, KeeperException {

        Stat predecessorStat = null;
        String predecessorNodeName = "";

        while (predecessorStat == null) {

            List<String> children =
                    zooKeeper.getChildren(LEADER_ELECTION_NAMESPACE, false);

            Collections.sort(children);
            String smallestNode = children.get(0);

            if (smallestNode.equals(currentNodeName)) {
                System.out.println("I am the leader");
                return;
            } else {
                System.out.println("I am not the leader");

                int predecessorIndex =
                        Collections.binarySearch(children, currentNodeName) - 1;

                predecessorNodeName = children.get(predecessorIndex);
                predecessorStat = zooKeeper.exists(
                        LEADER_ELECTION_NAMESPACE + "/" + predecessorNodeName,
                        this
                );
            }
        }

        System.out.println("Watching znode: " + predecessorNodeName);
        System.out.println();
    }

    private void blockUntilDisconnected() throws InterruptedException {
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
                if (event.getState() == Event.KeeperState.SyncConnected) {
                    System.out.println("Successfully connected to ZooKeeper");
                } else {
                    synchronized (zooKeeper) {
                        System.out.println("ZooKeeper connection closed");
                        zooKeeper.notifyAll();
                    }
                }
                break;

            case NodeDeleted:
                try {
                    performLeaderElection();
                } catch (InterruptedException | KeeperException ignored) {
                }
                break;
        }
    }
}
