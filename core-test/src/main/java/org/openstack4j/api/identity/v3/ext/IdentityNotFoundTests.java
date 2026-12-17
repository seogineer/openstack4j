package org.openstack4j.api.identity.v3.ext;

import java.util.List;
import java.util.Map;

import org.openstack4j.api.NotFoundCalls;
import org.openstack4j.api.identity.v3.IdentityService;
import org.openstack4j.model.identity.v3.options.ApplicationCredentialCreate;
import org.openstack4j.model.identity.v3.options.TrustCreate;
import org.testng.annotations.Test;

/** Creates and updates of the identity APIs added in this fork raise a 404. */
@Test(suiteName = "Identity/V3/Ext/NotFound")
public class IdentityNotFoundTests extends AbstractIdentityExtTest {

    public void writesRaise404() throws Exception {
        IdentityService keystone = osv3().identity();
        Map<String, Object> attributes = Map.of("enabled", true);
        Map<String, Map<String, Object>> config = Map.of("ldap", Map.of("url", "ldap://x"));
        List<Map<String, Object>> rules = List.of(Map.of("local", List.of(), "remote", List.of()));

        new NotFoundCalls()
                .add("applicationCredentials.create", () -> keystone.applicationCredentials().create(USER, ApplicationCredentialCreate.create("ac")))
                .add("domains.createConfig", () -> keystone.domains().createConfig("d1", config))
                .add("domains.updateConfig", () -> keystone.domains().updateConfig("d1", config))
                .add("endpointFilter.createEndpointGroup", () -> keystone.endpointFilter().createEndpointGroup("n", "d", attributes))
                .add("endpointFilter.updateEndpointGroup", () -> keystone.endpointFilter().updateEndpointGroup("eg1", "n", "d", attributes))
                .add("identityProviders.create", () -> keystone.federation().identityProviders().create("idp1", attributes))
                .add("identityProviders.update", () -> keystone.federation().identityProviders().update("idp1", attributes))
                .add("identityProviders.createProtocol", () -> keystone.federation().identityProviders().createProtocol("idp1", "saml2", "m1"))
                .add("identityProviders.updateProtocol", () -> keystone.federation().identityProviders().updateProtocol("idp1", "saml2", "m1"))
                .add("limits.update", () -> keystone.limits().update("l1", 5, "d"))
                .add("mappings.create", () -> keystone.federation().mappings().create("m1", rules))
                .add("mappings.update", () -> keystone.federation().mappings().update("m1", rules))
                .add("oauth1.createConsumer", () -> keystone.oauth1().createConsumer("d"))
                .add("oauth1.updateConsumer", () -> keystone.oauth1().updateConsumer("c1", "d"))
                .add("oauth1.authorize", () -> keystone.oauth1().authorize("rt1", List.of("r1")))
                .add("oauth2.token", () -> keystone.oauth2().token("client", "secret"))
                .add("projects.replaceTags", () -> keystone.projects().replaceTags(PROJECT, List.of("t")))
                .add("registeredLimits.update", () -> keystone.registeredLimits().update("rl1", 5, "d"))
                .add("roles.createImpliedRole", () -> keystone.roles().createImpliedRole("r1", "r2"))
                .add("serviceProviders.create", () -> keystone.federation().serviceProviders().create("sp1", attributes))
                .add("serviceProviders.update", () -> keystone.federation().serviceProviders().update("sp1", attributes))
                .add("trusts.create", () -> keystone.trusts().create(TrustCreate.create(USER, USER, false)))
                .assertAllRaise(server);
    }
}
