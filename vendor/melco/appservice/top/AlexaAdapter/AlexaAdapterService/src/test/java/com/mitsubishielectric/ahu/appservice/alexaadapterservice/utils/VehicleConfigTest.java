/**
 * @file        VehicleConfigTest.java
 * Class used to test vehicle config.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.Parcel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Class used to test vehicle config manager test.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({Parcel.class})
public class VehicleConfigTest {

    /**
     * Variable to store the object of VehicleConfig.
     */
    @InjectMocks
    private VehicleConfig vehicleConfig;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(Parcel.class);
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Method to test describeContents.
     */
    @Test
    public void test_describeContents() {
        int result = vehicleConfig.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test writeToParcel.
     */
    @Test
    public void test_writeToParcel() {
        Parcel mock = mock(Parcel.class);
        vehicleConfig.writeToParcel(mock, 0);
        verify(mock, times(4)).writeInt(anyInt());
    }

    /**
     * Method to test writeToParcel_getByteTrue.
     */
    @Test
    public void test_writeToParcel_getByteTrue() {
        Parcel mock = mock(Parcel.class);
        when(mock.readByte()).thenReturn((byte) 1);
        vehicleConfig.writeToParcel(mock, 0);
        verify(mock, times(4)).writeInt(anyInt());
    }

    /**
     * Method to test getMarketArea.
     */
    @Test
    public void test_getMarketArea() {
        int marketArea = Constants.MarketArea.EMEA;
        vehicleConfig.setMarketArea(marketArea);
        assertEquals(vehicleConfig.getMarketArea(), marketArea);
    }

    /**
     * Method to test getNavPresence.
     */
    @Test
    public void test_getNavPresence() {
        vehicleConfig.setNavPresence(false);
        assertFalse(vehicleConfig.getNavPresence());
    }

    /**
     * Method to test getProjectionMode.
     */
    @Test    
    public void test_getProjectionMode() {
        int projectionMode = Constants.ProjectionMode.ABSENT;
        vehicleConfig.setProjectionMode(projectionMode);
        assertEquals(projectionMode, vehicleConfig.getProjectionMode());
    }

    /**
     * Method to test getVehicleModel.
     */
    @Test 
    public void test_getVehicleModel() {
        String bev = Constants.VehicleModelString.BEV;
        vehicleConfig.setVehicleModel(bev);
        assertEquals(vehicleConfig.getVehicleModel(), bev);
    }

    /**
     * Method to test getPNetArchStatus.
     */
    @Test
    public void test_create() {
        Parcel parcel = mock(Parcel.class);
        VehicleConfig.CREATOR.createFromParcel(parcel);
        VehicleConfig.CREATOR.newArray(10);
        vehicleConfig.writeToParcel(null, 0);
        new VehicleConfig(null);
    }

    /**
     * Method to test newVehicleConfig_withParcel.
     */
    @Test
    public void test_newVehicleConfig_withParcel() {
        Parcel parcel = mock(Parcel.class);
        new VehicleConfig(parcel);
        verify(parcel, times(4)).readInt();
    }

    /**
     * Method to test newVehicleConfig_withParcelBooleanTrue.
     */
    @Test
    public void test_newVehicleConfig_withParcelBooleanTrue() {
        Parcel parcel = mock(Parcel.class);
        when(parcel.readByte()).thenReturn((byte) 1);
        new VehicleConfig(parcel);
        verify(parcel, times(4)).readInt();
    }

    /**
     * Method to test newVehicleConfig.
     */
    @Test
    public void test_newVehicleConfig() {
        VehicleConfig model = new VehicleConfig();
        int area = Whitebox.getInternalState(model, "mMarketArea");
        assertEquals(Constants.MarketArea.EMEA, area);
    }

    /**
     * Method to test model year.
     */
    @Test
    public void test_getModelYear() {
        vehicleConfig.setModelYear(23);
        assertEquals(23, vehicleConfig.getModelYear());
    }

    /**
     * Method to test UniqueCoreSteeringWheel.
     */
    @Test
    public void test_isIsUniqueCoreSteeringWheel() {
        vehicleConfig.setIsUniqueCoreSteeringWheel(true);
        assertTrue(vehicleConfig.isIsUniqueCoreSteeringWheel());
    }
}