package org.openstack4j.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.openstack4j.api.OSClient.OSClientV3;
import org.openstack4j.api.exceptions.ResponseException;
import org.openstack4j.model.common.Identifier;
import org.openstack4j.openstack.OSFactory;
import org.openstack4j.openstack.networking.domain.ext.NeutronNetQosPolicyBandwidthLimitRule;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Runs against a real OpenStack when the standard OS_* environment variables are set; skipped otherwise.
 * Calls fork-added methods with ids that do not exist, so the server answers 404 and nothing is created.
 */
@Test(suiteName = "NotFound/Live", groups = "not-found-live")
public class NotFoundLiveTests {

    private static final String MISSING = UUID.randomUUID().toString();

    /** Keystone checks the rules before it looks up the mapping, so they must be valid. */
    private static final List<Map<String, Object>> RULES = List.of(Map.of(
            "local", List.of(Map.of("user", Map.of("name", "{0}"))),
            "remote", List.of(Map.of("type", "REMOTE_USER"))));

    private OSClientV3 os;

    @BeforeClass
    public void connect() {
        String url = System.getenv("OS_AUTH_URL");
        if (url == null || url.isEmpty())
            throw new SkipException("OS_AUTH_URL not set; skipping live 404 tests");
        String authUrl = url.replaceAll("/+$", "").endsWith("/v3") ? url.replaceAll("/+$", "") : url.replaceAll("/+$", "") + "/v3";
        String token = System.getenv("OS_TOKEN");
        Identifier project = Identifier.byName(env("OS_PROJECT_NAME", null));
        Identifier projectDomain = Identifier.byName(env("OS_PROJECT_DOMAIN_NAME", "Default"));
        os = token != null && !token.isEmpty()
                ? OSFactory.builderV3().endpoint(authUrl).token(token).scopeToProject(project, projectDomain).authenticate()
                : OSFactory.builderV3().endpoint(authUrl).credentials(env("OS_USERNAME", null), env("OS_PASSWORD", null),
                Identifier.byName(env("OS_USER_DOMAIN_NAME", "Default"))).scopeToProject(project, projectDomain).authenticate();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            if (fallback != null) return fallback;
            throw new SkipException(name + " not set; skipping live 404 tests");
        }
        return value;
    }

    public void blockStorage() {
        os.blockStorage().microVersions().negotiate();
        assertRaise(Map.of(
                "volumes().metadata", () -> os.blockStorage().volumes().metadata(MISSING),
                "volumes().setMetadata", () -> os.blockStorage().volumes().setMetadata(MISSING, Map.of("k", "v")),
                "snapshots().metadata", () -> os.blockStorage().snapshots().metadata(MISSING),
                "volumeTypes().extraSpecs", () -> os.blockStorage().volumeTypes().extraSpecs(MISSING),
                "volumeTypes().setExtraSpecs", () -> os.blockStorage().volumeTypes().setExtraSpecs(MISSING, Map.of("k", "v")),
                "qosSpecs().associations", () -> os.blockStorage().qosSpecs().associations(MISSING)));
        Assert.assertNull(os.blockStorage().volumeTypes().get(MISSING));
        Assert.assertNull(os.blockStorage().volumes().metadataItem(MISSING, "k"));
    }

    public void compute() {
        os.compute().microVersions().negotiate();
        assertRaise(Map.of(
                "servers().ips", () -> os.compute().servers().ips(MISSING),
                "servers().setMetadata", () -> os.compute().servers().setMetadata(MISSING, Map.of("k", "v")),
                "servers().listVolumeAttachments", () -> os.compute().servers().listVolumeAttachments(MISSING),
                "servers().migrations", () -> os.compute().servers().migrations(MISSING),
                "servers().topology", () -> os.compute().servers().topology(MISSING)));
    }

    public void identity() {
        assertRaise(Map.of(
                "projects().tags", () -> os.identity().projects().tags(MISSING),
                "projects().replaceTags", () -> os.identity().projects().replaceTags(MISSING, List.of("t")),
                "domains().config", () -> os.identity().domains().config(MISSING),
                "trusts().roles", () -> os.identity().trusts().roles(MISSING),
                "federation().mappings().update", () -> os.identity().federation().mappings().update(MISSING, RULES)));
        Assert.assertNull(os.identity().federation().mappings().get(MISSING));
        // Keystone answers 200 with no protocols for an identity provider that does not exist
        Assert.assertTrue(os.identity().federation().identityProviders().protocols(MISSING).isEmpty());
        Assert.assertNull(os.identity().trusts().get(MISSING));
    }

    /** QoS create and update raise a 404 since 4.17.0. */
    public void networking() {
        if (!os.networking().extensions().isEnabled("qos"))
            throw new SkipException("qos extension is not enabled");
        assertRaise(Map.of(
                "netQosPolicyBandwidthLimitRule().create", () -> os.networking().netQosPolicyBandwidthLimitRule()
                        .create(MISSING, NeutronNetQosPolicyBandwidthLimitRule.builder().maxKbps(1000).build())));
    }

    private static void assertRaise(Map<String, Supplier<?>> calls) {
        List<String> silent = new ArrayList<>();
        for (Map.Entry<String, Supplier<?>> call : new LinkedHashMap<>(calls).entrySet()) {
            try {
                call.getValue().get();
                silent.add(call.getKey());
            } catch (ResponseException e) {
                if (e.getStatus() != 404)
                    silent.add(call.getKey() + " (status " + e.getStatus() + ": " + e.getMessage() + ")");
            }
        }
        Assert.assertTrue(silent.isEmpty(), "calls that did not raise a 404: " + silent);
    }
}
