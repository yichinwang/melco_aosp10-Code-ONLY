package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

public class TripResponseStructureTest {
    @Mock
    Util mUtil;

    @Mock
    LogUtility mLoggerInstance;




    @InjectMocks
    TripResponseStructure tripResponseStructure;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAvgFuelConsumption() throws Exception {
         tripResponseStructure.getAvgFuelConsumption();

    }

    @Test
    public void testSetAvgFuelConsumption() throws Exception {
        tripResponseStructure.setAvgFuelConsumption(new byte[]{(byte) 0});
    }

    @Test
    public void testGetAvgSpeed() throws Exception {
        byte result = tripResponseStructure.getAvgSpeed();
        Assert.assertEquals((byte) 0, result);
    }

    @Test
    public void testSetAvgSpeed() throws Exception {
        tripResponseStructure.setAvgSpeed((byte) 0);
    }

    @Test
    public void testGetPartialOdometer() throws Exception {
       tripResponseStructure.getPartialOdometer();

    }

    @Test
    public void testSetPartialOdometer() throws Exception {
        tripResponseStructure.setPartialOdometer(new byte[]{(byte) 0});
    }

    @Test
    public void testGetTravelTime() throws Exception {
        byte[] result = tripResponseStructure.getTravelTime();

    }

    @Test
    public void testSetTravelTime() throws Exception {
        tripResponseStructure.setTravelTime(new byte[]{(byte) 0});
    }

    @Test
    public void testGetAutonomyDistance() throws Exception {
        byte[] result = tripResponseStructure.getAutonomyDistance();

    }

    @Test
    public void testSetAutonomyDistance() throws Exception {
        tripResponseStructure.setAutonomyDistance(new byte[]{(byte) 0});
    }

    @Test
    public void testGetFuelConsumption1() throws Exception {
        byte result = tripResponseStructure.getFuelConsumption1();
        Assert.assertEquals((byte) 0, result);
    }

    @Test
    public void testSetFuelConsumption1() throws Exception {
        tripResponseStructure.setFuelConsumption1((byte) 0);
    }

    @Test
    public void testGetFuelConsumption2() throws Exception {
        byte result = tripResponseStructure.getFuelConsumption2();
        Assert.assertEquals((byte) 0, result);
    }

    @Test
    public void testSetFuelConsumption2() throws Exception {
        tripResponseStructure.setFuelConsumption2((byte) 0);
    }

    @Test
    public void testGetFuelConsumption3() throws Exception {
        byte result = tripResponseStructure.getFuelConsumption3();
        Assert.assertEquals((byte) 0, result);
    }

    @Test
    public void testSetFuelConsumption3() throws Exception {
        tripResponseStructure.setFuelConsumption3((byte) 0);
    }

    @Test
    public void testGetTotalOdometer() throws Exception {
        byte[] result = tripResponseStructure.getTotalOdometer();

    }

    @Test
    public void testSetTotalOdometer() throws Exception {
        tripResponseStructure.setTotalOdometer(new byte[]{(byte) 0});
    }

    @Test
    public void testGetAutonomyDistanceValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getAutonomyDistanceValue();
       
    }

    @Test
    public void testGetFuelConsumption1Value() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getFuelConsumption1Value();
       
    }

    @Test
    public void testGetFuelConsumption2Value() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getFuelConsumption2Value();
       
    }

    @Test
    public void testGetFuelConsumption3Value() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getFuelConsumption3Value();
       
    }

    @Test
    public void testGetTotalOdometerValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getTotalOdometerValue();
       
    }

    @Test
    public void testGetAvgFuelConsumptionValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getAvgFuelConsumptionValue();
       
    }

    @Test
    public void testGetAvgSpeedValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getAvgSpeedValue();
       
    }

    @Test
    public void testGetPartialOdometerValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getPartialOdometerValue();
       
    }

    @Test
    public void testGetTravelTimeHourValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getTravelTimeHourValue();
       
    }

    @Test
    public void testGetTravelTimeMinuteValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getTravelTimeMinuteValue();
       
    }

    @Test
    public void testGetTravelTimeSecondValue() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        String result = tripResponseStructure.getTravelTimeSecondValue();
       
    }

    @Test
    public void testSetDefaultValue() throws Exception {
        tripResponseStructure.setDefaultValue();
    }

    @Test
    public void testIsValidData() throws Exception {
        when(mUtil.convertToString(anyInt())).thenReturn("convertToStringResponse");
        boolean result = tripResponseStructure.isValidData(0);
        Assert.assertEquals(true, result);
    }
}