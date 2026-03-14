package com.mitsubishielectric.ahu.appservice.featuresetservice.data;
/**
 * @file FeatureDataTest.java
 * @brief Test class interacts with feature data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Senthilvadivu S
 */
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.DataType;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * @brief Test class to mock and test Feature Data
 */
public class FeatureDataTest {

    /**
     * Instance of feature Data class
     */
    private FeatureData featureData;

    /**
     * @brief Method that run before @Test method.
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        featureData = new FeatureData();
    }

    /**
     * @brief Method that run after @Test method.
     * @throws Exception
     */
    @After
    public void tearDown() throws Exception {
        featureData = null;
    }

    /**
     * @brief Method to get Id value
     */
    @Test
    public void getId() {
        assertEquals(0, featureData.getId());
    }

    /**
     * @brief Method to set Id value
     */
    @Test
    public void setId() {
        featureData.setId(1);
        assertEquals(1, featureData.getId());
    }

    /**
     * @brief Method to get proxi value
     */
    @Test
    public void getProxi() {
        assertNull(featureData.getProxi());
    }


    /**
     * @brief Method to set proxi value
     */
    @Test
    public void setProxi() {
        featureData.setProxi(Constants.VehicleProxy.BRAND_CONFIGURATION_2);
        assertEquals(Constants.VehicleProxy.BRAND_CONFIGURATION_2, featureData.getProxi());
    }

    /**
     * @brief Method to return default value
     */
    @Test
    public void getDefaultValue() {
        assertEquals(0, featureData.getDefaultValue());
    }

    /**
     * @brief Method to set default value
     */
    @Test
    public void setDefaultValue() {
        featureData.setDefaultValue(1);
        assertEquals(1, featureData.getDefaultValue());
    }

    /**
     * @brief Method to get status
     */
    @Test
    public void getStatus() {
        assertEquals(false, featureData.getStatus());
    }

    /**
     * @brief Method to set status
     */
    @Test
    public void setStatus() {
        featureData.setStatus(true);
        assertEquals(true, featureData.getStatus());
    }

    /**
     * @brief Method to get DataType
     */
    @Test
    public void getDataType() {
        assertEquals(0, featureData.getDataType());
    }

    /**
     * @brief Method to set Data Type
     */
    @Test
    public void setDataType() {
        featureData.setDataType(1);
        assertEquals(1, featureData.getDataType());
    }

    /**
     * @brief Method to get Integer Value
     */
    @Test
    public void getIntegerReturnValue() {
        assertEquals(0, featureData.getIntegerReturnValue());
    }

    /**
     * @brief Method to set Integer Value
     */
    @Test
    public void setIntegerReturnValue() {
        featureData.setIntegerReturnValue(1);
        assertEquals(1, featureData.getIntegerReturnValue());
    }

    /**
     * @brief Method to get float Value
     */
    @Test
    public void getFloatReturnValue() {
        assertEquals(0f, featureData.getFloatReturnValue(), 0);
    }

    /**
     * @brief Method to set float Value
     */
    @Test
    public void setFloatReturnValue() {
        featureData.setFloatReturnValue(0);
        assertEquals(0f, featureData.getFloatReturnValue(), 0);
    }

    /**
     * @brief Method to test constructor
     */
    @Test
    public void test_FeatureData() {
        featureData = new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId(),
                Constants.VehicleProxy.BRAND_CONFIGURATION_2, 0, false, DataType.BOOLEAN.getDataTypeId());

        assertNotNull(featureData.getProxi());
    }
}
