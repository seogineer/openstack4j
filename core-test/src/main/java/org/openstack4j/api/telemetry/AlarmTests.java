package org.openstack4j.api.telemetry;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import okhttp3.mockwebserver.RecordedRequest;
import org.openstack4j.api.AbstractTest;
import org.openstack4j.api.Apis;
import org.openstack4j.api.NotFoundCalls;
import org.openstack4j.model.telemetry.Alarm;
import org.openstack4j.openstack.telemetry.domain.CeilometerAlarm;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * telemetry alarm test cases
 *
 * @author zhangjianweibj
 */
@Test(suiteName = "Alarms")
public class AlarmTests extends AbstractTest {

    private static final String JSON_ALARMS = "/telemetry/alarms.json";

    private static final String JSON_ALARM = "/telemetry/alarm.json";

    @Override
    protected Service service() {
        return Service.TELEMETRY;
    }


    public void listAlarmTest() throws IOException, InterruptedException {
        respondWith(JSON_ALARMS);
        List<? extends Alarm> list = osv3().telemetry().alarms().list();

        RecordedRequest listRequest = server.takeRequest();
        assertEquals(7, list.size());

    }


    public void getAlarmTest() throws IOException, InterruptedException {
        respondWith(JSON_ALARM);

        Alarm alarm = osv3().telemetry().alarms().getById("03757eede9c540338e732d1a7fb07966");
        RecordedRequest listRequest = server.takeRequest();
        assertNotNull(alarm);
        assertEquals(alarm.getAlarmId(), "03757eede9c540338e732d1a7fb07966");
    }

    /** These methods return nothing, so an exception is the only way to see that the write failed. */
    public void voidWritesRaise404() throws InterruptedException {
        TelemetryService telemetry = osv3().telemetry();
        new NotFoundCalls()
                .addVoid("alarms.update", () -> telemetry.alarms().update("a1", new CeilometerAlarm()))
                .addVoid("aodh alarms.update", () -> Apis.get(AlarmAodhService.class).update("a1", new CeilometerAlarm()))
                .addVoid("meters.putSamples", () -> telemetry.meters().putSamples(Collections.emptyList(), "cpu"))
                .assertAllRaise(server);
    }

}
