package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.net.INetworkManagementEventObserver;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtnetdClient.class,
    ExtNetworkService.class,
})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4601_DeviceMatcherMatchesLink extends EnsEnvironmentExt {
    @Before
    public void setUp() throws Exception {
        init();
        startService();
    }

    @Test
    @DiagramReference("REF-4404")
    public void testLinkMatch() throws Exception {
        // Check that only startup entities were registered at this point
        assertTrue(registeredAmountOfEntities(4).call());

        NetworkDeviceInformation tbmInfo = mock(NetworkDeviceInformation.class);
        when(tbmInfo.getVendorId()).thenReturn(0x2be9);
        when(tbmInfo.getDeviceId()).thenReturn(0x0110);
        when(tbmInfo.getInterfaceSubType()).thenReturn("ncm");
        when(tbmInfo.getIfname()).thenReturn("usb1");

        when(mExtnetdClient.getAllNetworkDeviceInformation())
                .thenReturn(Arrays.asList(mEthInfo, tbmInfo));

        AndroidOsCumulativeMock aospMock = getMock(AndroidOsCumulativeMock.class);
        INetworkManagementEventObserver linkMonitor = aospMock.getLinkMonitor();
        linkMonitor.interfaceAdded(tbmInfo.getIfname());

        // Check detected entities registration (TBM chain)
        Awaitility.await()
                .atMost(10000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(registeredAmountOfEntities(7));
    }
}
