package org.openstack4j.openstack.networking.internal.ext;

import org.openstack4j.core.transport.ExecutionOptions;
import org.openstack4j.openstack.internal.microversion.JsonBody;
import org.openstack4j.model.network.options.PortForwardingUpdate;
import java.util.Objects;
import java.util.List;
import java.util.Map;

import org.openstack4j.api.networking.ext.PortForwardingService;
import org.openstack4j.model.common.ActionResponse;
import org.openstack4j.model.network.ext.PortForwarding;
import org.openstack4j.openstack.networking.domain.ext.FloatingIPPortForwarding;
import org.openstack4j.openstack.networking.internal.BaseNetworkingServices;

/**
 * {@inheritDoc}
 */
public class PortForwardingServiceImpl extends BaseNetworkingServices implements PortForwardingService {

    /**
     * {@inheritDoc}
     */
    @Override
    public List<? extends PortForwarding> list(String floatingIpId) {
        return get(FloatingIPPortForwarding.PortForwardings.class, uri("/floatingips/%s/port_forwardings", floatingIpId)).execute().getList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<? extends PortForwarding> list(String floatingIpId, Map<String, String> filteringParams) {
        Invocation<FloatingIPPortForwarding.PortForwardings> req = get(FloatingIPPortForwarding.PortForwardings.class, uri("/floatingips/%s/port_forwardings", floatingIpId));
        if (filteringParams != null) {
            for (Map.Entry<String, String> entry : filteringParams.entrySet()) {
                req = req.param(entry.getKey(), entry.getValue());
            }
        }
        return req.execute().getList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PortForwarding get(String floatingIpId, String id) {
        return get(FloatingIPPortForwarding.class, uri("/floatingips/%s/port_forwardings/%s", floatingIpId, id)).execute();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ActionResponse delete(String floatingIpId, String id) {
        return deleteWithResponse(uri("/floatingips/%s/port_forwardings/%s", floatingIpId, id)).execute();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PortForwarding create(String floatingIpId, PortForwarding portForwarding) {
        return post(FloatingIPPortForwarding.class, uri("/floatingips/%s/port_forwardings", floatingIpId)).entity(portForwarding).execute();
    }

    @Override
    public PortForwarding update(String floatingIpId, String id, PortForwardingUpdate update) {
        return put(FloatingIPPortForwarding.class, uri("/floatingips/%s/port_forwardings/%s", Objects.requireNonNull(floatingIpId), Objects.requireNonNull(id)))
                .entity(JsonBody.of("port_forwarding", Objects.requireNonNull(update).toMap())).execute(ExecutionOptions.propagate404());
    }
}
