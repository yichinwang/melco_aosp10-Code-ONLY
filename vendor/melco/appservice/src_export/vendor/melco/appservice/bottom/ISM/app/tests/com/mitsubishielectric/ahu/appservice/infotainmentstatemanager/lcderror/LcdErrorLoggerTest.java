package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerial;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerial"
})
public class LcdErrorLoggerTest {
    private LcdErrorLogger mLcdErrorLogger;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(LogdogSerial.class);

        mLcdErrorLogger = new LcdErrorLogger();
    }

    @Test
    public void testLogLcdError() {
        mLcdErrorLogger.logLcdError(true, true);
    }
}
