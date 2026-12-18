package org.openstack4j.api.octavia;

import org.openstack4j.api.octavia.ext.AbstractOctaviaExtTest;
import org.openstack4j.model.octavia.LoadBalancerV2Stats;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Octavia stats keep a total connection count above the int range. */
@Test(suiteName = "Octavia/TotalConnections")
public class TotalConnectionsTests extends AbstractOctaviaExtTest {

    private static final String BIG = "{\"stats\":{\"bytes_in\":1,\"bytes_out\":2,\"total_connections\":3000000000,\"active_connections\":7}}";
    private static final String SMALL = "{\"stats\":{\"bytes_in\":1,\"bytes_out\":2,\"total_connections\":42,\"active_connections\":7}}";

    public void loadBalancerStatsAboveIntRange() throws Exception {
        respondWith(200, BIG);
        LoadBalancerV2Stats stats = osv3().octavia().loadBalancerV2().stats("lb1");
        expect("GET", "/lbaas/loadbalancers/lb1/stats");
        Assert.assertEquals(stats.getTotalConnectionsLong(), Long.valueOf(3000000000L));
        Assert.assertThrows(ArithmeticException.class, stats::getTotalConnections);
    }

    public void listenerStatsAboveIntRange() throws Exception {
        respondWith(200, BIG);
        LoadBalancerV2Stats stats = osv3().octavia().listenerV2().stats("l1");
        expect("GET", "/lbaas/listeners/l1/stats");
        Assert.assertEquals(stats.getTotalConnectionsLong(), Long.valueOf(3000000000L));
    }

    public void smallValueReadsTheSameFromBothGetters() throws Exception {
        respondWith(200, SMALL);
        LoadBalancerV2Stats stats = osv3().octavia().loadBalancerV2().stats("lb1");
        expect("GET", "/lbaas/loadbalancers/lb1/stats");
        Assert.assertEquals(stats.getTotalConnections(), Integer.valueOf(42));
        Assert.assertEquals(stats.getTotalConnectionsLong(), Long.valueOf(42));
    }

    public void missingValueIsNullFromBothGetters() throws Exception {
        respondWith(200, "{\"stats\":{\"bytes_in\":1}}");
        LoadBalancerV2Stats stats = osv3().octavia().loadBalancerV2().stats("lb1");
        expect("GET", "/lbaas/loadbalancers/lb1/stats");
        Assert.assertNull(stats.getTotalConnections());
        Assert.assertNull(stats.getTotalConnectionsLong());
    }
}
