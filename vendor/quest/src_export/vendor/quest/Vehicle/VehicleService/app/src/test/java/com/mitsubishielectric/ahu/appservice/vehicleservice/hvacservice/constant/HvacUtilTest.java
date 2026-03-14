/**
 * @file       HvacUtilTest.java
 * @brief      This file contains the Junit test cases for HvacUtil class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.*;

/**
 * Test for HvacUtil class.
 */
public class HvacUtilTest {

    /**
     * Variable to store object of HvacUtil
     */
    HvacUtil hvacUtil;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        hvacUtil = new HvacUtil();
    }

    /**
     * @brief Method to test getCpuComServicePropertyConstant
     */
    @Test
    public void testGetCpuComServicePropertyConstant() throws Exception {
        byte result = hvacUtil.getCpuComServicePropertyConstant(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        Assert.assertEquals((byte) 1, result);
    }

//    /**
//     * @brief Method to test getTemperatureValueToSendCpuComRequest
//     */
//    @Test
//    public void testGetTemperatureValueToSendCpuComRequest() throws Exception {
//        byte result = hvacUtil.getTemperatureValueToSendCpuComRequest(HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC,
//                HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS, new TemperatureValue(0f, 0));
//        Assert.assertEquals((byte) 62, result);
//    }
//
//    /**
//     * @brief Method to test getIndicationValueOfCpuCom
//     */
//    @Test
//    public void testGetIndicationValueOfCpuCom() throws Exception {
//        TemperatureValue temperatureValue =  new TemperatureValue();
//        temperatureValue.setCelsius(HvacServiceInterfaceConstants.TemperatureCelsiusRange.FULL_COLD);
//        temperatureValue.setFahrenheit(HvacServiceInterfaceConstants.TemperatureFahrenheitRange.FULL_COLD);
//        temperatureValue.setRotationAngle(HvacServiceInterfaceConstants.TemperatureManualRange.FULL_COLD);
//        TemperatureValue result = hvacUtil.getIndicationValueOfCpuCom(HvacCpuComServiceConstants.TemperatureCpuComResponseData.INTIALIZATION);
//        Assert.assertEquals(temperatureValue.getCelsius(), result.getCelsius(), 0);
//        Assert.assertEquals(temperatureValue.getFahrenheit(), result.getFahrenheit());
//        Assert.assertEquals(temperatureValue.getRotationAngle(), result.getRotationAngle());
//    }
}

