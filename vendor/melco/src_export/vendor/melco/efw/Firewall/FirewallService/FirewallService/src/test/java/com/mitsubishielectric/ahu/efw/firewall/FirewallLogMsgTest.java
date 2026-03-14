/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.firewall;

import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FirewallLogMsgTest {

    @Before
    public void init() {
        mockStatic(MLog.class);
        // TODO FIXME disabled due to migration to new platform.
        // currently native methods are disabled in MLog
        // suppress(method(MLog.class, "nativeInitialize"));
        // suppress(method(MLog.class, "nativeAddLogMessageFormat", int.class, int.class,
        //        String.class, MLog.DisplayType[].class));
        // suppress(method(MLog.class, "nativeDumpToCsv"));
        // suppress(method(MLog.class, "nativeTerminate"));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void FirewallLogMsgTestInitLogTerminate() {
        FirewallLogMsg.init();
        FirewallLogMsg.i("Test");
        FirewallLogMsg.d("Test");
        FirewallLogMsg.w("Test");
        FirewallLogMsg.dump();
        FirewallLogMsg.terminate();
    }
}
