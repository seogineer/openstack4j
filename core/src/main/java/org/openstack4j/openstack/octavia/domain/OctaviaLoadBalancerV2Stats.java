package org.openstack4j.openstack.octavia.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.openstack4j.util.ToStringHelper;
import org.openstack4j.model.octavia.LoadBalancerV2Stats;

/**
 * The statistics about an lbaas v2 loadbalancer
 *
 * @author wei
 */
@JsonRootName("stats")
public class OctaviaLoadBalancerV2Stats implements LoadBalancerV2Stats {
    private static final long serialVersionUID = 1L;
    @JsonProperty("bytes_in")
    private Long bytesIn;

    @JsonProperty("bytes_out")
    private Long bytesOut;

    @JsonProperty("total_connections")
    private Long totalConnections;

    @JsonProperty("active_connections")
    private Integer activeConnections;

    @JsonProperty("request_errors")
    private Long requestErrors;

    /**
     * {@inheritDoc}
     */
    @Override
    public Long getBytesIn() {
        return bytesIn;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Long getBytesOut() {
        return bytesOut;
    }

    /**
     * {@inheritDoc}
     */
    @Deprecated
    @Override
    public Integer getTotalConnections() {
        return totalConnections == null ? null : Math.toIntExact(totalConnections);
    }

    @Override
    public Long getTotalConnectionsLong() {
        return totalConnections;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer getActiveConnections() {
        return activeConnections;
    }

    @Override
    public Long getRequestErrors() {
        return requestErrors;
    }

    @Override
    public String toString() {
        return new ToStringHelper(this)
                .add("bytesIn", bytesIn)
                .add("bytesOut", bytesOut)
                .add("totalConnections", totalConnections)
                .add("activeConnections", activeConnections)
                .toString();
    }
}
