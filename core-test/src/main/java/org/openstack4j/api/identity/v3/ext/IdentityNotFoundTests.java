package org.openstack4j.api.identity.v3.ext;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.openstack4j.api.NotFoundCalls;
import org.openstack4j.api.identity.v3.IdentityService;
import org.openstack4j.model.identity.v3.options.ApplicationCredentialCreate;
import org.openstack4j.model.identity.v3.options.LimitCreate;
import org.openstack4j.model.identity.v3.options.LimitListOptions;
import org.openstack4j.model.identity.v3.options.RegisteredLimitCreate;
import org.openstack4j.model.identity.v3.options.RegisteredLimitListOptions;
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
                .add("domains.updateConfigGroup", () -> keystone.domains().updateConfigGroup("d1", "ldap", Map.of("url", "ldap://x")))
                .add("domains.updateConfigOption", () -> keystone.domains().updateConfigOption("d1", "ldap", "url", "ldap://x"))
                .add("limits.create", () -> keystone.limits().create(List.of(LimitCreate.forProject(PROJECT, "s1", "cores", 10))))
                .add("registeredLimits.create", () -> keystone.registeredLimits().create(List.of(RegisteredLimitCreate.create("s1", "cores", 10))))
                .assertAllRaise(server);
    }

    /** Lists and reads of a part of an entity raise a 404, so a missing parent is not mistaken for an empty value. */
    public void listsAndPartReadsRaise404() throws Exception {
        IdentityService keystone = osv3().identity();

        new NotFoundCalls()
                .add("applicationCredentials().list(USER)", () -> keystone.applicationCredentials().list(USER))
                .add("applicationCredentials().list(USER, 'ac')", () -> keystone.applicationCredentials().list(USER, "ac"))
                .add("domains().config('d1')", () -> keystone.domains().config("d1"))
                .add("domains().configGroup('d1', 'ldap')", () -> keystone.domains().configGroup("d1", "ldap"))
                .add("domains().defaultConfig()", () -> keystone.domains().defaultConfig())
                .add("domains().defaultConfigGroup('ldap')", () -> keystone.domains().defaultConfigGroup("ldap"))
                .add("endpointFilter().listEndpointGroups()", () -> keystone.endpointFilter().listEndpointGroups())
                .add("endpointFilter().endpointGroupEndpoints('eg1')", () -> keystone.endpointFilter().endpointGroupEndpoints("eg1"))
                .add("endpointFilter().endpointGroupProjects('eg1')", () -> keystone.endpointFilter().endpointGroupProjects("eg1"))
                .add("endpointFilter().projectEndpointGroups(PROJECT)", () -> keystone.endpointFilter().projectEndpointGroups(PROJECT))
                .add("endpointFilter().projectEndpoints(PROJECT)", () -> keystone.endpointFilter().projectEndpoints(PROJECT))
                .add("endpointFilter().endpointProjects('e1')", () -> keystone.endpointFilter().endpointProjects("e1"))
                .add("endpointPolicies().endpointsForPolicy('p1')", () -> keystone.endpointPolicies().endpointsForPolicy("p1"))
                .add("federation().projects()", () -> keystone.federation().projects())
                .add("federation().domains()", () -> keystone.federation().domains())
                .add("federation().identityProviders().list()", () -> keystone.federation().identityProviders().list())
                .add("federation().identityProviders().protocols('idp1')", () -> keystone.federation().identityProviders().protocols("idp1"))
                .add("federation().mappings().list()", () -> keystone.federation().mappings().list())
                .add("federation().serviceProviders().list()", () -> keystone.federation().serviceProviders().list())
                .add("limits().list()", () -> keystone.limits().list())
                .add("limits().list(LimitListOptions.create())", () -> keystone.limits().list(LimitListOptions.create()))
                .add("oauth1().listConsumers()", () -> keystone.oauth1().listConsumers())
                .add("oauth1().listAccessTokens(USER)", () -> keystone.oauth1().listAccessTokens(USER))
                .add("oauth1().accessTokenRoles(USER, 'at1')", () -> keystone.oauth1().accessTokenRoles(USER, "at1"))
                .add("projects().tags(PROJECT)", () -> keystone.projects().tags(PROJECT))
                .add("registeredLimits().list()", () -> keystone.registeredLimits().list())
                .add("registeredLimits().list(RegisteredLimitListOptions.create())", () -> keystone.registeredLimits().list(RegisteredLimitListOptions.create()))
                .add("revocationEvents().list()", () -> keystone.revocationEvents().list())
                .add("revocationEvents().list(new Date(0))", () -> keystone.revocationEvents().list(new Date(0)))
                .add("roles().listInheritedRolesOfUserOnDomain('d1', USER)", () -> keystone.roles().listInheritedRolesOfUserOnDomain("d1", USER))
                .add("roles().listInheritedRolesOfGroupOnDomain('d1', 'g1')", () -> keystone.roles().listInheritedRolesOfGroupOnDomain("d1", "g1"))
                .add("roles().listImpliedRoles('r1')", () -> keystone.roles().listImpliedRoles("r1"))
                .add("roles().listRoleInferences()", () -> keystone.roles().listRoleInferences())
                .add("systemRoles().listUserRoles(USER)", () -> keystone.systemRoles().listUserRoles(USER))
                .add("systemRoles().listGroupRoles('g1')", () -> keystone.systemRoles().listGroupRoles("g1"))
                .add("tokens().getSystemScopes('tok')", () -> keystone.tokens().getSystemScopes("tok"))
                .add("trusts().list()", () -> keystone.trusts().list())
                .add("trusts().list(USER, null)", () -> keystone.trusts().list(USER, null))
                .add("trusts().roles('tr1')", () -> keystone.trusts().roles("tr1"))
                .add("users().accessRules(USER)", () -> keystone.users().accessRules(USER))
                .assertAllRaise(server);
    }

    public void singleLookupsStayNull() throws Exception {
        IdentityService keystone = osv3().identity();

        new NotFoundCalls()
                .add("applicationCredentials().get(USER, 'ac1')", () -> keystone.applicationCredentials().get(USER, "ac1"))
                .add("domains().configOption('d1', 'ldap', 'url')", () -> keystone.domains().configOption("d1", "ldap", "url"))
                .add("endpointPolicies().policyForEndpoint('e1')", () -> keystone.endpointPolicies().policyForEndpoint("e1"))
                .add("federation().mappings().get('m1')", () -> keystone.federation().mappings().get("m1"))
                .add("roles().getImpliedRole('r1', 'r2')", () -> keystone.roles().getImpliedRole("r1", "r2"))
                .add("trusts().get('tr1')", () -> keystone.trusts().get("tr1"))
                .add("users().getAccessRule(USER, 'ar1')", () -> keystone.users().getAccessRule(USER, "ar1"))
                .assertAllNull(server);
    }
}
