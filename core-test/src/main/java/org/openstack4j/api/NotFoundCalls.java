package org.openstack4j.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.openstack4j.api.exceptions.ResponseException;
import org.testng.Assert;

/** Runs named calls against a server that answers 404 and checks that each call raises it or returns null. */
public final class NotFoundCalls {

    private final Map<String, Supplier<?>> calls = new LinkedHashMap<>();

    /** For calls that return nothing. */
    public NotFoundCalls addVoid(String name, Runnable call) {
        return add(name, () -> {
            call.run();
            return null;
        });
    }

    public NotFoundCalls add(String name, Supplier<?> call) {
        Assert.assertNull(calls.put(name, call), "duplicate call name " + name);
        return this;
    }

    public void assertAllRaise(MockWebServer server) throws InterruptedException {
        List<String> silent = new ArrayList<>();
        for (Map.Entry<String, Supplier<?>> call : calls.entrySet()) {
            respond404(server);
            try {
                call.getValue().get();
                silent.add(call.getKey());
            } catch (ResponseException e) {
                Assert.assertEquals(e.getStatus(), 404, call.getKey());
                Assert.assertTrue(String.valueOf(e.getMessage()).contains("it is gone"), call.getKey() + ": " + e.getMessage());
            } catch (NullPointerException e) {
                silent.add(call.getKey() + " (NullPointerException)");
            }
            Assert.assertNotNull(server.takeRequest(5, TimeUnit.SECONDS), call.getKey() + " sent no request");
        }
        Assert.assertTrue(silent.isEmpty(), silent.size() + " of " + calls.size() + " calls hide the 404: " + silent);
    }

    public void assertAllNull(MockWebServer server) throws InterruptedException {
        for (Map.Entry<String, Supplier<?>> call : calls.entrySet()) {
            respond404(server);
            Assert.assertNull(call.getValue().get(), call.getKey());
            Assert.assertNotNull(server.takeRequest(5, TimeUnit.SECONDS), call.getKey() + " sent no request");
        }
    }

    private static void respond404(MockWebServer server) {
        server.enqueue(new MockResponse().setResponseCode(404).addHeader("Content-Type", "application/json")
                .setBody("{\"itemNotFound\": {\"message\": \"it is gone\", \"code\": 404}}"));
    }
}
