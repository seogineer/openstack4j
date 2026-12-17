package org.openstack4j.api.network;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openstack4j.api.AbstractTest;
import org.openstack4j.api.Builders;
import org.openstack4j.api.exceptions.ClientResponseException;
import org.openstack4j.model.common.ActionResponse;
import org.openstack4j.model.network.ext.NetQosPolicy;
import org.openstack4j.openstack.networking.domain.ext.NeutronNetQosPolicy;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * Test cases for (Neutron) qos policy extension based Services
 *
 * @author bboyHan
 */
@Test(suiteName = "Network/qosPolicy")
public class NetQosPolicyTests extends AbstractTest {

    private static final String QOS_POLICY_JSON = "/network/qos_policy.json";
    private static final String QOS_POLICIES_JSON = "/network/qos_policies.json";

    public void list() throws IOException {
        respondWith(QOS_POLICIES_JSON);
        List<? extends NetQosPolicy> netQosPolicies = osv3().networking().netQosPolicy().list();
        assertEquals(1, netQosPolicies.size());
        assertEquals("10Mbit", netQosPolicies.get(0).getName());
        assertFalse(netQosPolicies.get(0).isDefault());
    }

    public void get() throws IOException {
        respondWith(QOS_POLICY_JSON);
        NetQosPolicy netQosPolicy = osv3().networking().netQosPolicy().get("networkId");
        assertEquals("8d4c70a21fed4aeba121a1a429ba0d04", netQosPolicy.getTenantId());
        assertEquals("10Mbit", netQosPolicy.getName());
    }

    public void delete() {
        respondWith(204);
        ActionResponse response = osv3().networking().netQosPolicy().delete("policyId");
        assertTrue(response.isSuccess());
    }

    public void create() throws IOException {
        respondWith(QOS_POLICY_JSON);
        NetQosPolicy qosPolicy = osv3().networking().netQosPolicy()
                .create(NeutronNetQosPolicy.builder().name("name").build());
        assertEquals("8d4c70a21fed4aeba121a1a429ba0d04", qosPolicy.getTenantId());
        assertFalse(qosPolicy.isShared());
    }

    public void create404Raises() {
        respondWith(404, "{\"NeutronError\": {\"message\": \"The resource could not be found.\", \"type\": \"HTTPNotFound\"}}");
        NetQosPolicy policy = NeutronNetQosPolicy.builder().name("name").build();

        ClientResponseException e = expectThrows(ClientResponseException.class,
                () -> osv3().networking().netQosPolicy().create(policy));

        assertEquals(e.getStatus(), 404);
        assertTrue(e.getMessage().contains("The resource could not be found."), e.getMessage());
    }

    public void update404Raises() {
        respondWith(404, "{\"NeutronError\": {\"message\": \"QoS policy p1 could not be found.\", \"type\": \"QosPolicyNotFound\"}}");

        ClientResponseException e = expectThrows(ClientResponseException.class,
                () -> osv3().networking().netQosPolicy().update(Builders.netQosPolicyUpdate().id("p1").name("x").build()));

        assertEquals(e.getStatus(), 404);
        assertTrue(e.getMessage().contains("QoS policy p1 could not be found."), e.getMessage());
    }

    public void createSchema() throws IOException {
        NetQosPolicy build = NeutronNetQosPolicy.builder().name("name").build();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.valueToTree(build);
        assertFalse(jsonNode.has("default"));
        assertTrue(jsonNode.has("is_default"));
    }

    @Override
    protected Service service() {
        return Service.NETWORK;
    }
}
