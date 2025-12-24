package cluster.management;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ServiceRegistry implements Watcher {

    private static final String SERVICE_REGISTRY_ROOT_PATH = "/service_registry";
    private final ZooKeeper zooKeeperClient;
    private String currentServiceNodePath = null;
    private List<String> cachedServiceAddresses = null;

    public ServiceRegistry(ZooKeeper zooKeeperClient) {
        this.zooKeeperClient = zooKeeperClient;
        initializeServiceRegistryRoot();
    }

    public void registerServiceInstance(String serviceAddress) throws InterruptedException, KeeperException {
        if (this.currentServiceNodePath != null) {
            System.out.println("Already registered to service registry");
            return;
        }

        this.currentServiceNodePath = zooKeeperClient.create(SERVICE_REGISTRY_ROOT_PATH + "/n", serviceAddress.getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);
        System.out.println("Registered to service registry");
    }

    public void subscribeToServiceUpdates() {
        try {
            refreshServiceAddressList();
        } catch (KeeperException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public synchronized List<String> getAvailableServiceAddresses() throws InterruptedException, KeeperException {
        if (cachedServiceAddresses == null) {
            refreshServiceAddressList();
        }
        return cachedServiceAddresses;
    }

    public void unregisterServiceInstance() {
        try {
            if (currentServiceNodePath != null && zooKeeperClient.exists(currentServiceNodePath, false) != null) {
                zooKeeperClient.delete(currentServiceNodePath, -1);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (KeeperException e) {
            throw new RuntimeException(e);
        }
    }

    private synchronized void refreshServiceAddressList() throws InterruptedException, KeeperException {
        List<String> serviceNodeNames = zooKeeperClient.getChildren(SERVICE_REGISTRY_ROOT_PATH, this);
        List<String> serviceAddresses = new ArrayList<>(serviceNodeNames.size());

        for (String serviceNodeName : serviceNodeNames) {
            String serviceNodeFullPath = SERVICE_REGISTRY_ROOT_PATH + "/" + serviceNodeName;
            Stat nodeStatistics = zooKeeperClient.exists(serviceNodeFullPath, false);
            if (nodeStatistics == null) {
                continue;
            }

            byte[] serviceAddressBytes = zooKeeperClient.getData(serviceNodeFullPath, false, nodeStatistics);
            String serviceAddress = new String(serviceAddressBytes);
            serviceAddresses.add(serviceAddress);
        }

        this.cachedServiceAddresses = Collections.unmodifiableList(serviceAddresses);
        System.out.println("The cluster addresses are: " + this.cachedServiceAddresses);
    }

    private void initializeServiceRegistryRoot() {
        try {
            if (zooKeeperClient.exists(SERVICE_REGISTRY_ROOT_PATH, false) == null) {
                zooKeeperClient.create(SERVICE_REGISTRY_ROOT_PATH, new byte[]{}, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (KeeperException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void process(WatchedEvent event) {
        try {
            refreshServiceAddressList();
        } catch (KeeperException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
