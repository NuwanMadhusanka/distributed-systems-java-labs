package cluster.management;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.util.Collections;
import java.util.List;

public class LeaderElection implements Watcher {

    private static final String LEADER_ELECTION_NAMESPACE = "/election";
    private String currentNodeName;

    private ZooKeeper zooKeeperClient;
    private OnElectionCallback onElectionCallback;

    public LeaderElection(ZooKeeper zooKeeper, OnElectionCallback onElectionCallback) {
        this.zooKeeperClient = zooKeeper;
        this.onElectionCallback = onElectionCallback;
    }

    public void registerForLeaderElection()
            throws InterruptedException, KeeperException {

        String nodePrefix = LEADER_ELECTION_NAMESPACE + "/c_";
        String fullNodePath = zooKeeperClient.create(
                nodePrefix,
                new byte[]{},
                ZooDefs.Ids.OPEN_ACL_UNSAFE,
                CreateMode.EPHEMERAL_SEQUENTIAL
        );

        System.out.println("Created znode: " + fullNodePath);
        this.currentNodeName =
                fullNodePath.replace(LEADER_ELECTION_NAMESPACE + "/", "");
    }

    public void performLeaderElection()
            throws InterruptedException, KeeperException {

        Stat predecessorStat = null;
        String predecessorNodeName = "";

        while (predecessorStat == null) {

            List<String> children =
                    zooKeeperClient.getChildren(LEADER_ELECTION_NAMESPACE, false);

            Collections.sort(children);
            String smallestNode = children.get(0);

            if (smallestNode.equals(currentNodeName)) {
                System.out.println("I am the leader");
                onElectionCallback.onElectedToBeLeader();
                return;
            } else {
                System.out.println("I am not the leader");

                int predecessorIndex =
                        Collections.binarySearch(children, currentNodeName) - 1;

                predecessorNodeName = children.get(predecessorIndex);
                predecessorStat = zooKeeperClient.exists(
                        LEADER_ELECTION_NAMESPACE + "/" + predecessorNodeName,
                        this
                );
            }
        }

        onElectionCallback.onWorker();
        System.out.println("Watching znode: " + predecessorNodeName);
        System.out.println();
    }

    @Override
    public void process(WatchedEvent event) {
        switch (event.getType()) {
            case NodeDeleted:
                try {
                    performLeaderElection();
                } catch (InterruptedException | KeeperException ignored) {
                }
        }
    }
}
