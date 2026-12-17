package org.openstack4j.api.compute.microversion;

import java.util.Map;

import org.openstack4j.api.NotFoundCalls;
import org.openstack4j.api.compute.ComputeService;
import org.openstack4j.model.compute.ext.ServiceUpdate;
import org.testng.annotations.Test;

/** Creates and updates of the compute APIs added in this fork raise a 404. */
@Test(suiteName = "Compute/NotFound")
public class ComputeNotFoundTests extends AbstractComputeMicroVersionTest {

    public void writesRaise404() throws Exception {
        negotiate("2.120");
        ComputeService nova = osv3().compute();

        new NotFoundCalls()
                .add("assistedVolumeSnapshots.create", () -> nova.assistedVolumeSnapshots().create("v1", Map.of("snapshot_id", "s1")))
                .add("servers.setMetadata", () -> nova.servers().setMetadata(SERVER, Map.of("k", "v")))
                .add("servers.remoteConsole", () -> nova.servers().remoteConsole(SERVER, "vnc", "novnc"))
                .add("servers.updatePinnedAvailabilityZone", () -> nova.servers().updatePinnedAvailabilityZone(SERVER, "az1"))
                .add("servers.attachShare", () -> nova.servers().attachShare(SERVER, "sh1", "tag"))
                .add("services.update", () -> nova.services().update("svc1", ServiceUpdate.create().disable("maint")))
                .add("interfaces.attachToNetwork", () -> nova.servers().interfaces().attachToNetwork(SERVER, "n1", null))
                .assertAllRaise(server);
    }

    /** /os-services/disable-log-reason was removed in 2.53, so it is called without negotiation. */
    public void disableWithReasonRaises404() throws Exception {
        ComputeService nova = osv3().compute();
        new NotFoundCalls().add("services.disableWithReason", () -> nova.services().disableWithReason("nova-compute", "h1", "maint"))
                .assertAllRaise(server);
    }
}
