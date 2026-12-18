package org.openstack4j.api.network;

import org.openstack4j.api.AbstractTest;
import org.openstack4j.model.network.ext.LbPoolStats;
import org.openstack4j.model.network.ext.LoadBalancerV2Stats;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Neutron LBaaS stats keep a total connection count above the int range. */
@Test(suiteName = "Network/TotalConnections")
public class TotalConnectionsTests extends AbstractTest {

    private static final String BIG = "{\"stats\":{\"bytes_in\":1,\"bytes_out\":2,\"total_connections\":3000000000,\"active_connections\":7}}";
    private static final String SMALL = "{\"stats\":{\"bytes_in\":1,\"bytes_out\":2,\"total_connections\":42,\"active_connections\":7}}";

    public void loadBalancerStatsAboveIntRange() throws Exception {
        respondWith(200, BIG);
        LoadBalancerV2Stats stats = osv3().networking().lbaasV2().loadbalancer().stats("lb1");
        Assert.assertTrue(takeRequest().getPath().endsWith("/lbaas/loadbalancers/lb1/stats"));
        Assert.assertEquals(stats.getTotalConnectionsLong(), Long.valueOf(3000000000L));
        Assert.assertThrows(ArithmeticException.class, stats::getTotalConnections);
    }

    public void poolStatsAboveIntRange() throws Exception {
        respondWith(200, BIG);
        LbPoolStats stats = osv3().networking().loadbalancers().lbPool().stats("p1");
        Assert.assertTrue(takeRequest().getPath().endsWith("/lb/pools/p1/stats.json"));
        Assert.assertEquals(stats.getTotalConnectionsLong(), Long.valueOf(3000000000L));
        Assert.assertThrows(ArithmeticException.class, stats::getTotalConnections);
    }

    public void smallValueReadsTheSameFromBothGetters() throws Exception {
        respondWith(200, SMALL);
        LoadBalancerV2Stats lb = osv3().networking().lbaasV2().loadbalancer().stats("lb1");
        takeRequest();
        respondWith(200, SMALL);
        LbPoolStats pool = osv3().networking().loadbalancers().lbPool().stats("p1");
        takeRequest();
        Assert.assertEquals(lb.getTotalConnections(), Integer.valueOf(42));
        Assert.assertEquals(lb.getTotalConnectionsLong(), Long.valueOf(42));
        Assert.assertEquals(pool.getTotalConnections(), Integer.valueOf(42));
        Assert.assertEquals(pool.getTotalConnectionsLong(), Long.valueOf(42));
    }

    @Override
    protected Service service() {
        return Service.NETWORK;
    }
}
