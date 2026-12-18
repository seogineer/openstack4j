package org.openstack4j.api.storage;

import java.util.Map;

import okhttp3.mockwebserver.RecordedRequest;
import org.openstack4j.api.AbstractTest;
import org.openstack4j.model.storage.object.options.ObjectLocation;
import org.openstack4j.model.storage.object.options.ObjectPutOptions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Container and object names are sent as the names Swift stores, whatever characters they hold. */
@Test(suiteName = "ObjectStorage/NameEncoding")
public class SwiftNameEncodingTests extends AbstractTest {

    @Override
    protected Service service() {
        return Service.OBJECT_STORAGE;
    }

    @DataProvider
    public Object[][] objectNames() {
        return new Object[][] {
                {"a b", "a%20b"},
                {"x#y", "x%23y"},
                {"q?z", "q%3Fz"},
                {"100%", "100%25"},
                {"p%20q", "p%2520q"},
                {"한글", "%ED%95%9C%EA%B8%80"},
                {"a+b", "a%2Bb"},
                {"dir/sub/f-1_2.~txt", "dir/sub/f-1_2.~txt"},
        };
    }

    private String path() throws InterruptedException {
        return takeRequest().getPath();
    }

    @Test(dataProvider = "objectNames")
    public void objectCalls(String name, String encoded) throws Exception {
        String expected = "/c%20d/" + encoded;

        respondWith(204);
        osv3().objectStorage().objects().delete("c d", name);
        Assert.assertEquals(path(), expected);

        respondWith(200);
        osv3().objectStorage().objects().get("c d", name);
        Assert.assertEquals(path(), expected);

        respondWith(201);
        osv3().objectStorage().objects().put("c d", name, null);
        Assert.assertEquals(path(), expected);

        respondWith(202);
        osv3().objectStorage().objects().updateMetadata(ObjectLocation.create("c d", name), Map.of("k", "v"));
        Assert.assertEquals(path(), expected);

        respondWith(200);
        osv3().objectStorage().objects().getMetadata("c d", name);
        Assert.assertEquals(path(), expected);

        respondWith(200);
        osv3().objectStorage().objects().download("c d", name).getHttpResponse().close();
        Assert.assertEquals(path(), expected);

        respondWith(201);
        osv3().objectStorage().objects().copy(ObjectLocation.create("c d", name), ObjectLocation.create("e", name));
        RecordedRequest copy = takeRequest();
        Assert.assertEquals(copy.getPath(), "/e/" + encoded);
        Assert.assertEquals(copy.getHeader("X-Copy-From"), expected);

        Assert.assertEquals(ObjectLocation.create("c d", name).getURI(), expected);
    }

    public void putUnderPathEncodesTheJoinedName() throws Exception {
        respondWith(201);
        osv3().objectStorage().objects().put("c", "x#y", null, ObjectPutOptions.create().path("my dir"));
        Assert.assertEquals(path(), "/c/my%20dir/x%23y");
    }

    @DataProvider
    public Object[][] containerNames() {
        return new Object[][] {{"a b", "a%20b"}, {"x#y", "x%23y"}, {"q?z", "q%3Fz"}, {"100%", "100%25"}, {"한글", "%ED%95%9C%EA%B8%80"}};
    }

    @Test(dataProvider = "containerNames")
    public void containerCalls(String name, String encoded) throws Exception {
        String expected = "/" + encoded;

        respondWith(201);
        osv3().objectStorage().containers().create(name);
        Assert.assertEquals(path(), expected);

        respondWith(204);
        osv3().objectStorage().containers().update(name, null);
        Assert.assertEquals(path(), expected);

        respondWith(204);
        osv3().objectStorage().containers().delete(name);
        Assert.assertEquals(path(), expected);

        respondWith(204);
        osv3().objectStorage().containers().getMetadata(name);
        Assert.assertEquals(path(), expected);

        respondWith(204);
        osv3().objectStorage().containers().updateMetadata(name, Map.of("k", "v"));
        Assert.assertEquals(path(), expected);

        respondWith(200, "[]");
        osv3().objectStorage().objects().list(name);
        Assert.assertTrue(path().startsWith(expected + "?"));
    }

    @DataProvider
    public Object[][] invalidContainers() {
        return new Object[][] {{"a/b"}, {""}, {"."}, {".."}};
    }

    @Test(dataProvider = "invalidContainers", expectedExceptions = IllegalArgumentException.class)
    public void containerNameMustBeOneSegment(String name) {
        osv3().objectStorage().containers().delete(name);
    }

    @DataProvider
    public Object[][] invalidObjects() {
        // "" would address the container; okhttp resolves dot segments, so ".." would address the account
        return new Object[][] {{""}, {"."}, {".."}, {"a/../b"}, {"./x"}, {"a/."}};
    }

    @Test(dataProvider = "invalidObjects", expectedExceptions = IllegalArgumentException.class)
    public void objectNameIsRejected(String name) {
        osv3().objectStorage().objects().delete("c", name);
    }

    public void dotsInsideASegmentAreKept() throws Exception {
        respondWith(204);
        osv3().objectStorage().objects().delete("c", "a/..b/.hidden/x..");
        Assert.assertEquals(path(), "/c/a/..b/.hidden/x..");
    }
}
