package org.openstack4j.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.openstack4j.api.exceptions.ResponseException;
import org.testng.Assert;

/** Runs named calls against a server that answers 404 and reports every call that does not raise it. */
public final class NotFoundCalls {

    private final Map<String, Runnable> calls = new LinkedHashMap<>();

    public NotFoundCalls add(String name, Runnable call) {
        Assert.assertNull(calls.put(name, call), "duplicate call name " + name);
        return this;
    }

    public void assertAllRaise(MockWebServer server) throws InterruptedException {
        List<String> silent = new ArrayList<>();
        for (Map.Entry<String, Runnable> call : calls.entrySet()) {
            server.enqueue(new MockResponse().setResponseCode(404).addHeader("Content-Type", "application/json")
                    .setBody("{\"itemNotFound\": {\"message\": \"it is gone\", \"code\": 404}}"));
            try {
                call.getValue().run();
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
}
