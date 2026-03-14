/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WirelessModeConfigBuilderTest extends TestCase {

    public void testValidConfig() {
        final List<String> options = Arrays.asList(ALLOWED_VALUE, ENABLED_VALUE);
        WirelessModeConfig config = WirelessModeConfigBuilder.getWirelessModeConfig(options);
        assertEquals(ALLOWED_VALUE, config.getPropState());
        assertEquals(ENABLED_VALUE, config.getAdapterState());
    }

    public void testEmptyConfig() {
        WirelessModeConfig config = WirelessModeConfigBuilder
                .getWirelessModeConfig(new ArrayList<>());
        assertTrue(config.getPropState().isEmpty());
        assertTrue(config.getAdapterState().isEmpty());
    }

    public void testOnlyAdapterStateValues() {
        final List<String> options = Arrays.asList(ENABLED_VALUE, ENABLED_VALUE);
        WirelessModeConfig config = WirelessModeConfigBuilder.getWirelessModeConfig(options);
        assertTrue(config.getPropState().isEmpty());
        assertTrue(config.getAdapterState().isEmpty());
    }

    public void testOnlyPropStateValues() {
        final List<String> options = Arrays.asList(DENIED_VALUE, ALLOWED_VALUE);
        WirelessModeConfig config = WirelessModeConfigBuilder.getWirelessModeConfig(options);
        assertTrue(config.getPropState().isEmpty());
        assertTrue(config.getAdapterState().isEmpty());
    }
}
