package org.openstack4j.model.octavia;

import org.openstack4j.model.ModelEntity;

/**
 * The statistics about an lbaas v2 loadbalancer
 *
 * @author wei
 */
public interface LoadBalancerV2Stats extends ModelEntity {
    /**
     * @return The inbound bytes of the loadbalancer.
     */
    public Long getBytesIn();

    /**
     * @return The inbound bytes of the loadbalancer.
     */
    public Long getBytesOut();

    /**
     * @return The number of total connections of the loadbalancer.
     * @throws ArithmeticException when the count does not fit in an {@code Integer}; use {@link #getTotalConnectionsLong()}
     * @deprecated the count can pass the {@code Integer} range; use {@link #getTotalConnectionsLong()}
     */
    @Deprecated
    public Integer getTotalConnections();

    /** @return the number of total connections of the loadbalancer, or null */
    default Long getTotalConnectionsLong() {
        Integer count = getTotalConnections();
        return count == null ? null : count.longValue();
    }

    /**
     * @return The number of active connections of the loadbalancer.
     */
    public Integer getActiveConnections();

    /** @return the number of request errors of the loadbalancer, or null */
    default Long getRequestErrors() {
        return null;
    }
}
