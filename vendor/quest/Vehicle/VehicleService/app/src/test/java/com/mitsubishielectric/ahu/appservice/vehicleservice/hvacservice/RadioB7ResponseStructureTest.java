/**
 * @file       RadioB7ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for RadioB7ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;

/**
 * Test for RadioB7ResponseStructure class.
 */
public class RadioB7ResponseStructureTest {

    /**
     * Variable to store object of RadioB7ResponseStructure
     */
    RadioB7ResponseStructure radioB7ResponseStructure =
            new RadioB7ResponseStructure();

    /**
     * @brief Method to test getRearAutoStatus
     */
    @Test
    public void testGetRearAutoStatus() throws Exception {
        radioB7ResponseStructure.setRearAuto((byte) 1f);
        byte result = radioB7ResponseStructure.getRearAutoStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setRearAuto
     */
    @Test
    public void testSetRearAuto() throws Exception {
        radioB7ResponseStructure.setRearAuto((byte) 0);
    }

    /**
     * @brief Method to test getRearHvacSwRq
     */
    @Test
    public void testGetRearHvacSwRq() throws Exception {
        radioB7ResponseStructure.setRearHvacSwRq((byte) 2f);
        byte result = radioB7ResponseStructure.getRearHvacSwRq();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRearHvacSwRq
     */
    @Test
    public void testSetRearHvacSwRq() throws Exception {
        radioB7ResponseStructure.setRearHvacSwRq((byte) 0);
    }

    /**
     * @brief Method to test getRearModePanel
     */
    @Test
    public void testGetRearModePanel() throws Exception {
        radioB7ResponseStructure.setRearModePanel((byte) 3f);
        byte result = radioB7ResponseStructure.getRearModePanel();
        Assert.assertEquals((byte) 3f, result);
    }

    /**
     * @brief Method to test setRearModePanel
     */
    @Test
    public void testSetRearModePanel() throws Exception {
        radioB7ResponseStructure.setRearModePanel((byte) 0);
    }

    /**
     * @brief Method to test getRearModeFloor
     */
    @Test
    public void testGetRearModeFloor() throws Exception {
        radioB7ResponseStructure.setRearModeFloor((byte) 4f);
        byte result = radioB7ResponseStructure.getRearModeFloor();
        Assert.assertEquals((byte) 4f, result);
    }

    /**
     * @brief Method to test setRearModeFloor
     */
    @Test
    public void testSetRearModeFloor() throws Exception {
        radioB7ResponseStructure.setRearModeFloor((byte) 0);
    }
}

