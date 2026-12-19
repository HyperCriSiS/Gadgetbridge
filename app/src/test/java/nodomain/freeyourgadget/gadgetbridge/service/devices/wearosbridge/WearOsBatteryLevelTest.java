package nodomain.freeyourgadget.gadgetbridge.service.devices.wearosbridge;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class WearOsBatteryLevelTest {
    @Test
    public void acceptsAll256ByteValuesOnlyWithinBatteryRange() {
        for (int level = 0; level <= 255; level++) {
            assertEquals(level <= 100 ? level : -1, WearOsBatteryLevel.decode(new byte[]{(byte) level}));
        }
    }

    @Test
    public void rejectsMissingOrWrongLength() {
        assertEquals(-1, WearOsBatteryLevel.decode(null));
        assertEquals(-1, WearOsBatteryLevel.decode(new byte[0]));
        assertEquals(-1, WearOsBatteryLevel.decode(new byte[]{50, 0}));
    }
}
