/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.EvBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.JeepBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.RamBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.RuBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.SrtBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.VehicleBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 * {@link com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.VehicleBrandPageParamsFactory}
 */
@PrepareForTest({GLog.class, ConfigManager.class})
@RunWith(RobolectricTestRunner.class)
public class VehicleBrandPageParamsFactoryTest {

    private VehicleBrandPageParamsFactory mVehicleBrandPageParamsFactory;

    @Mock
    private ConfigManager mConfigManagerMock;

    @Before
    public void setup(){
        mConfigManagerMock = mock(ConfigManager.class);
        mVehicleBrandPageParamsFactory = new VehicleBrandPageParamsFactory(mConfigManagerMock);
    }


    @Ignore("Classes provided by jars built with make cannot be instantiated by test runner. " +
            "E.g.: VehicleConfigManager.class")
    @Test
    public void testRu() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.RU);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_CHRYSLER);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.NOT_SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.NONE);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof RuBrandPageParams);
    }

    @Ignore
    @Test
    public void testSrt() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.DT);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_RAM);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.NONE);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof SrtBrandPageParams);
    }

    @Ignore
    @Test
    public void testRam() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.DT);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_RAM);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.NOT_SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.NONE);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof RamBrandPageParams);
    }

    @Ignore
    @Test
    public void testJeep() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.DT);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_JEEP);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.NOT_SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.NONE);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof JeepBrandPageParams);
    }

    @Ignore
    @Test
    public void testHybridPhev() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.DT);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_FIAT);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.NOT_SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.PHEV);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof EvBrandPageParams);
    }

    @Ignore
    @Test
    public void testHybridBev() {
        assertNotNull(mConfigManagerMock);
        when(mConfigManagerMock.getVehicleModel()).thenReturn(VCConstants.VehicleModel.DT);
        when(mConfigManagerMock.getVehicleBrand()).thenReturn(VCConstants.BrandConfigurationPNet.PNET_FIAT);
        when(mConfigManagerMock.getSrtVehiclePresent()).thenReturn(VCConstants.SrtVehiclePresent.NOT_SET);
        when(mConfigManagerMock.getDriveModeFeaturePresent()).thenReturn(VCConstants.DriveModePresent.NOT_SET);
        when(mConfigManagerMock.getHybridType()).thenReturn(VCConstants.HybridType.BEV);

        VehicleBrandPageParams brandPageParams = mVehicleBrandPageParamsFactory.create();
        assertTrue(brandPageParams instanceof EvBrandPageParams);
    }
}