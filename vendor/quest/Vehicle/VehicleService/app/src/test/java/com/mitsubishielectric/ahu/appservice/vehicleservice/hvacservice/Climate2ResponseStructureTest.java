/**
 * @file       Climate2ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for Climate2ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.internal.util.reflection.FieldSetter;

import java.lang.reflect.Field;

/**
 * Test for Climate2ResponseStructure class.
 */
public class Climate2ResponseStructureTest {

    /**
     * Variable to store object of Climate2ResponseStructure
     */
    Climate2ResponseStructure climate2ResponseStructure = new Climate2ResponseStructure();

    /**
     * @brief Method to test getAirCondition
     */
    @Test
    public void testGetAirCondition() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mAirCondition");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getAirCondition();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setAirCondition
     */
    @Test
    public void testSetAirCondition() throws Exception {
        climate2ResponseStructure.setAirCondition((byte) 2f);
    }

    /**
     * @brief Method to test getMaxAirCondition
     */
    @Test
    public void testGetMaxAirCondition() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mMaxAirCondition");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getMaxAirCondition();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setMaxAirCondition
     */
    @Test
    public void testSetMaxAirCondition() throws Exception {
        climate2ResponseStructure.setMaxAirCondition((byte) 2f);
    }

    /**
     * @brief Method to test getFrontAutoTemperature
     */
    @Test
    public void testGetFrontAutoTemperature() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mFrontAutoTemp");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getFrontAutoTemperature();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setFrontAutoTemperature
     */
    @Test
    public void testSetFrontAutoTemperature() throws Exception {
        climate2ResponseStructure.setFrontAutoTemperature((byte) 2f);
    }

    /**
     * @brief Method to test getRecirculation
     */
    @Test
    public void testGetRecirculation() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mRecirc");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getRecirculation();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRecirculation
     */
    @Test
    public void testSetRecirculation() throws Exception {
        climate2ResponseStructure.setRecirculation((byte) 2f);
    }

    /**
     * @brief Method to test getModeSts
     */
    @Test
    public void testGetModeSts() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mModeSts");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getModeSts();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setModeSts
     */
    @Test
    public void testSetModeSts() throws Exception {
        climate2ResponseStructure.setModeSts((byte) 2f);
    }

    /**
     * @brief Method to test getSyncStatus
     */
    @Test
    public void testGetSyncStatus() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mSyncStatus");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getSyncStatus();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test git reset HEAD
     */
    @Test
    public void testSetSyncStatus() throws Exception {
        climate2ResponseStructure.setSyncStatus((byte) 2f);
    }

    /**
     * @brief Method to test getHvacPower
     */
    @Test
    public void testGetHvacPower() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mHvacPower");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getHvacPower();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setHvacPower
     */
    @Test
    public void testSetHvacPower() throws Exception {
        climate2ResponseStructure.setHvacPower((byte) 2f);
    }

    /**
     * @brief Method to test getFrontDefrost
     */
    @Test
    public void testGetFrontDefrost() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mFrontDefrost");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getFrontDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setFrontDefrost
     */
    @Test
    public void testSetFrontDefrost() throws Exception {
        climate2ResponseStructure.setFrontDefrost((byte) 2f);
    }

    /**
     * @brief Method to test getRearDefrost
     */
    @Test
    public void testGetRearDefrost() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mRearDefrost");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getRearDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRearDefrost
     */
    @Test
    public void testSetRearDefrost() throws Exception {
        climate2ResponseStructure.setRearDefrost((byte) 2f);
    }

    /**
     * @brief Method to test getFrontBlowerSpeed
     */
    @Test
    public void testGetFrontBlowerSpeed() throws Exception {
        Field stepExprField = climate2ResponseStructure.getClass().getDeclaredField("mFtBlwSpeed");
        FieldSetter.setField(climate2ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate2ResponseStructure.getFrontBlowerSpeed();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setFrontBlowerSpeed
     */
    @Test
    public void testSetFrontBlowerSpeed() throws Exception {
        climate2ResponseStructure.setFrontBlowerSpeed((byte) 2f);
    }
}

