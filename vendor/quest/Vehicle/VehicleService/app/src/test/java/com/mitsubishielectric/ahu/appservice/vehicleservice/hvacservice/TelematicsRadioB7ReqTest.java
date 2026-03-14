/**
 * @file       TelematicsRadioB7ReqTest.java
 * @brief      This file contains the Junit test cases for TelematicsRadioB7Req class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.internal.util.reflection.FieldSetter;

import java.lang.reflect.Field;

/**
 * Test for TelematicsRadioB7Req class.
 */
public class TelematicsRadioB7ReqTest {

    /**
     * Variable to store object of TelematicsRadioB7Req
     */
    TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();

    /**
     * @brief Method to test getRearAuto.
     */
    @Test
    public void testGetRearAuto() throws NoSuchFieldException {
        Field stepExprField = telematicsRadioB7Req.getClass().getDeclaredField("mRearAuto");
        FieldSetter.setField(telematicsRadioB7Req, stepExprField, (byte) 1f);
        byte result = telematicsRadioB7Req.getRearAuto();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setRearAuto.
     */
    @Test
    public void testsetRearAuto() {
        telematicsRadioB7Req.setRearAuto((byte) 1f);
    }

    /**
     * @brief Method to test getRearHvacSwRq.
     */
    @Test
    public void testGetRearHvacSwRq() throws NoSuchFieldException {
        Field stepExprField = telematicsRadioB7Req.getClass().getDeclaredField("mRearHvacSwRq");
        FieldSetter.setField(telematicsRadioB7Req, stepExprField, (byte) 1f);
        byte result = telematicsRadioB7Req.getRearHvacSwRq();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setRearHvacSwRq.
     */
    @Test
    public void testSetRearHvacSwRq() {
        telematicsRadioB7Req.setRearHvacSwRq((byte) 2f);
    }

    /**
     * @brief Method to test getRearModePanel.
     */
    @Test
    public void testGetRearModePanel() throws NoSuchFieldException {
        Field stepExprField = telematicsRadioB7Req.getClass().getDeclaredField("mRearModePanel");
        FieldSetter.setField(telematicsRadioB7Req, stepExprField, (byte) 2f);
        byte result = telematicsRadioB7Req.getRearModePanel();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRearModePanel.
     */
    @Test
    public void testSetRearModePanel() {
        telematicsRadioB7Req.setRearModePanel((byte) 1f);
    }

    /**
     * @brief Method to test getRearModeFloor.
     */
    @Test
    public void testGetRearModeFloor() throws NoSuchFieldException {
        Field stepExprField = telematicsRadioB7Req.getClass().getDeclaredField("mRearModeFloor");
        FieldSetter.setField(telematicsRadioB7Req, stepExprField, (byte) 2f);
        byte result = telematicsRadioB7Req.getRearModeFloor();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRearModeFloor.
     */
    @Test
    public void testSetRearModeFloor() {
        telematicsRadioB7Req.setRearModeFloor((byte) 1f);
    }

}

