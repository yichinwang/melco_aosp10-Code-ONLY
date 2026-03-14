/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ConfigInteractionTest {

    private ConfigInteraction mConfigInteraction;

    public ConfigInteractionTest() {
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        mConfigInteraction = new ConfigInteraction(vehicleConfigManagerMock);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullVehicleConfigManager() {
        new ConfigInteraction(null);
    }

    @Test
    public void getArchitectureProvider() {
        assertThat(mConfigInteraction.getArchitectureProvider(), instanceOf(ConfigProvider.class));
    }

    @Test
    public void getTbmConfigurationProvider() {
        assertThat(mConfigInteraction.getTbmConfigurationProvider(),
                instanceOf(ConfigProvider.class));
    }

    @Test
    public void testGetMarketAreaProvider() {
        assertThat(mConfigInteraction.getMarketAreaProvider(), instanceOf(ConfigProvider.class));
    }

    @Test
    public void testGetVehicleLineProvider() {
        assertThat(mConfigInteraction.getVehicleModelProvider(), instanceOf(ConfigProvider.class));
    }

    @Test
    public void testGetECallButtonVariantProvider() {
        assertThat(mConfigInteraction.getECallButtonVariantProvider(),
                instanceOf(ConfigProvider.class));
    }
}
