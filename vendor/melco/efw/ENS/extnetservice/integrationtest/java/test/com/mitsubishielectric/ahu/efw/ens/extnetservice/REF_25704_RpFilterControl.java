/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;

import android.net.INetworkManagementEventObserver;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemProperties.class})
public class REF_25704_RpFilterControl extends EnsEnvironmentExt {
    private final Map<String, String> mPropMap = new HashMap<>();
    private static final String TEST_IFACE_NAME = "testtun";
    private static final String TUNNEL_IFACE_NAME = "tun";
    private static final String RP_FILTER_PROP = "vendor.ens.rp_filter.default";
    private static final String RP_FILTER_CUSTOM_START_PROP = "vendor.ens.rp_filter.custom.start";
    private static final String RP_FILTER_CUSTOM_NAME_PROP = "vendor.ens.rp_filter.custom.name";
    private INetworkManagementEventObserver mLinkMonitor;

    @Before
    public void setUp() throws Exception {
        init();
        startService();
        mLinkMonitor = getMock(AndroidOsCumulativeMock.class).getLinkMonitor();

        PowerMockito.mockStatic(SystemProperties.class);
        PowerMockito.doAnswer(
                        invocation -> {
                            String key = invocation.getArgument(0);
                            String value = invocation.getArgument(1);
                            mPropMap.put(key, value);
                            return null;
                        })
                .when(SystemProperties.class, "set", anyString(), anyString());
    }

    @Test
    @DiagramReference("REF-25734")
    public void testDisableRpFilter() throws Exception {
        mLinkMonitor.interfaceAdded(TEST_IFACE_NAME);
        checkFilterDisabled(TEST_IFACE_NAME);

        mPropMap.clear();

        mLinkMonitor.interfaceAdded(TUNNEL_IFACE_NAME);
        checkFilterDisabled(TUNNEL_IFACE_NAME);
    }

    @Test
    @DiagramReference("REF-25734")
    public void testEnableRpFilter() throws Exception {
        mLinkMonitor.interfaceRemoved(TEST_IFACE_NAME);
        checkFilterEnabled(TEST_IFACE_NAME);

        mPropMap.clear();

        mLinkMonitor.interfaceRemoved(TUNNEL_IFACE_NAME);
        checkFilterEnabled(TUNNEL_IFACE_NAME);
    }

    private void checkFilterDisabled(String ifname) {
        assertEquals("false", mPropMap.get(RP_FILTER_PROP));
        assertEquals("true", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
        assertEquals(ifname, mPropMap.get(RP_FILTER_CUSTOM_NAME_PROP));
    }

    private void checkFilterEnabled(String ifname) {
        assertEquals("true", mPropMap.get(RP_FILTER_PROP));
        assertEquals("false", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
    }
}
