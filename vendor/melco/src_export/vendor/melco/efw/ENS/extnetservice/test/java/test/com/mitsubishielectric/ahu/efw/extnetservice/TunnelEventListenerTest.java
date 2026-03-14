/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.SystemProperties;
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
public class TunnelEventListenerTest {
    private TunnelEventListener mListener;
    private final Map<String, String> mPropMap = new HashMap<>();;
    private static final String TEST_IFACE_NAME = "testtun";
    private static final String TUNNEL_IFACE_NAME = "tun";
    private static final String TEST_IFACE_NAME_CUSTOM = "custom";
    private static final String RP_FILTER_PROP = "vendor.ens.rp_filter.default";
    private static final String RP_FILTER_CUSTOM_START_PROP = "vendor.ens.rp_filter.custom.start";
    private static final String RP_FILTER_CUSTOM_NAME_PROP = "vendor.ens.rp_filter.custom.name";

    @Before
    public void before() throws Exception {
        mListener = new TunnelEventListener();
        mockStatic(SystemProperties.class);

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
    public void testOnAddUnknownInterface() throws Exception {
        mListener.onAddUnknownInterface(TEST_IFACE_NAME_CUSTOM);
        assertNotEquals("false", mPropMap.get(RP_FILTER_PROP));
        assertNotEquals("true", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
        assertNotEquals(TEST_IFACE_NAME, mPropMap.get(RP_FILTER_CUSTOM_NAME_PROP));

        mListener.onAddUnknownInterface(TEST_IFACE_NAME);
        assertEquals("false", mPropMap.get(RP_FILTER_PROP));
        assertEquals("true", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
        assertEquals(TEST_IFACE_NAME, mPropMap.get(RP_FILTER_CUSTOM_NAME_PROP));

        mPropMap.clear();

        mListener.onAddUnknownInterface(TUNNEL_IFACE_NAME);
        assertEquals("false", mPropMap.get(RP_FILTER_PROP));
        assertEquals("true", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
        assertEquals(TUNNEL_IFACE_NAME, mPropMap.get(RP_FILTER_CUSTOM_NAME_PROP));

        PowerMockito.doThrow(new IllegalArgumentException())
                .when(SystemProperties.class, "set", anyString(), anyString());

        mPropMap.clear();

        mListener.onAddUnknownInterface(TEST_IFACE_NAME);
        assertNotEquals("false", mPropMap.get(RP_FILTER_PROP));
        assertNotEquals("true", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
        assertNotEquals(TEST_IFACE_NAME, mPropMap.get(RP_FILTER_CUSTOM_NAME_PROP));
    }

    @Test
    public void testOnRemoveUnknownInterface() {
        mListener.onRemoveUnknownInterface(TEST_IFACE_NAME_CUSTOM);
        assertNotEquals("true", mPropMap.get(RP_FILTER_PROP));
        assertNotEquals("false", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));

        mListener.onRemoveUnknownInterface(TEST_IFACE_NAME);
        assertEquals("true", mPropMap.get(RP_FILTER_PROP));
        assertEquals("false", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));

        mPropMap.clear();

        mListener.onRemoveUnknownInterface(TUNNEL_IFACE_NAME);
        assertEquals("true", mPropMap.get(RP_FILTER_PROP));
        assertEquals("false", mPropMap.get(RP_FILTER_CUSTOM_START_PROP));
    }
}
