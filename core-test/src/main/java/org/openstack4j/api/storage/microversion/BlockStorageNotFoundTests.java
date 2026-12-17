package org.openstack4j.api.storage.microversion;

import java.util.List;
import java.util.Map;

import org.openstack4j.api.Builders;
import org.openstack4j.api.NotFoundCalls;
import org.openstack4j.api.storage.BlockStorageService;
import org.openstack4j.model.storage.block.options.GroupCreate;
import org.openstack4j.model.storage.block.options.SnapshotManageRequest;
import org.openstack4j.model.storage.block.options.VolumeManageRequest;
import org.openstack4j.model.storage.block.options.WorkerCleanupRequest;
import org.testng.annotations.Test;

/** Creates, updates and action results of the block storage APIs added in this fork raise a 404. */
@Test(suiteName = "BlockStorage/NotFound")
public class BlockStorageNotFoundTests extends AbstractBlockStorageMicroVersionTest {

    public void writesRaise404() throws Exception {
        negotiate("3.71");
        BlockStorageService cinder = osv3().blockStorage();
        Map<String, String> strings = Map.of("k", "v");
        Map<String, Object> objects = Map.of("k", "v");

        new NotFoundCalls()
                .add("attachments.create", () -> cinder.attachments().create(VOLUME, "i1", null, null))
                .add("attachments.update", () -> cinder.attachments().update("a1", objects))
                .add("clusters.enable", () -> cinder.clusters().enable("c1", "cinder-volume"))
                .add("clusters.disable", () -> cinder.clusters().disable("c1", "cinder-volume", "r"))
                .add("defaultTypes.set", () -> cinder.defaultTypes().set("p1", "t1"))
                .add("groups.create", () -> cinder.groups().create(GroupCreate.create("g", "gt1", List.of("t1"))))
                .add("groups.createFromSource", () -> cinder.groups().createFromSource("g", "d", "gs1", null))
                .add("groups.update", () -> cinder.groups().update("g1", "n", null, null, null))
                .add("groups.listReplicationTargets", () -> cinder.groups().listReplicationTargets("g1"))
                .add("groupSnapshots.create", () -> cinder.groupSnapshots().create("g1", "n", "d"))
                .add("groupTypes.create", () -> cinder.groupTypes().create("n", "d", true, strings))
                .add("groupTypes.update", () -> cinder.groupTypes().update("gt1", "n", "d", true))
                .add("groupTypes.setGroupSpecs", () -> cinder.groupTypes().setGroupSpecs("gt1", strings))
                .add("groupTypes.updateGroupSpec", () -> cinder.groupTypes().updateGroupSpec("gt1", "k", "v"))
                .add("manageableSnapshots.manage", () -> cinder.manageableSnapshots().manage(SnapshotManageRequest.create(VOLUME, strings)))
                .add("manageableVolumes.manage", () -> cinder.manageableVolumes().manage(VolumeManageRequest.create(strings).host("h")))
                .add("qosSpecs.create", () -> cinder.qosSpecs().create("n", strings))
                .add("qosSpecs.update", () -> cinder.qosSpecs().update("q1", strings))
                .add("quotaSets.updateQuotaClass", () -> cinder.quotaSets().updateQuotaClass("default", Builders.blockQuotaSet().volumes(1).build()))
                .add("services.getLog", () -> cinder.services().getLog("cinder-api", null, null))
                .add("backups.update", () -> cinder.backups().update("b1", "n", "d"))
                .add("backups.importRecord", () -> cinder.backups().importRecord("svc", "url"))
                .add("volumes.setMetadata", () -> cinder.volumes().setMetadata(VOLUME, strings))
                .add("volumes.replaceMetadata", () -> cinder.volumes().replaceMetadata(VOLUME, strings))
                .add("volumes.updateMetadataItem", () -> cinder.volumes().updateMetadataItem(VOLUME, "k", "v"))
                .add("volumes.imageMetadata", () -> cinder.volumes().imageMetadata(VOLUME))
                .add("volumes.setImageMetadata", () -> cinder.volumes().setImageMetadata(VOLUME, strings))
                .add("volumes.initializeConnection", () -> cinder.volumes().initializeConnection(VOLUME, objects))
                .add("snapshots.setMetadata", () -> cinder.snapshots().setMetadata(SNAPSHOT, strings))
                .add("snapshots.replaceMetadata", () -> cinder.snapshots().replaceMetadata(SNAPSHOT, strings))
                .add("snapshots.updateMetadataItem", () -> cinder.snapshots().updateMetadataItem(SNAPSHOT, "k", "v"))
                .add("volumeTransfers.create", () -> cinder.volumeTransfers().create(VOLUME, "n", null))
                .add("volumeTransfers.accept", () -> cinder.volumeTransfers().accept("tr1", "key"))
                .add("volumeTypes.create", () -> cinder.volumeTypes().create(Builders.volumeType().name("n").build()))
                .add("volumeTypes.update", () -> cinder.volumeTypes().update("t1", "n", "d", true))
                .add("volumeTypes.setExtraSpecs", () -> cinder.volumeTypes().setExtraSpecs("t1", strings))
                .add("volumeTypes.updateExtraSpec", () -> cinder.volumeTypes().updateExtraSpec("t1", "k", "v"))
                .add("volumeTypes.createEncryption", () -> cinder.volumeTypes().createEncryption("t1", Builders.volumeTypeEncryption().provider("luks").build()))
                .add("volumeTypes.updateEncryption", () -> cinder.volumeTypes().updateEncryption("t1", "e1", Builders.volumeTypeEncryption().provider("luks").build()))
                .add("workers.cleanup", () -> cinder.workers().cleanup(WorkerCleanupRequest.create()))
                .assertAllRaise(server);
    }
}
