/**
 * @file       Climate8ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for Climate8ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;

/**
 * Test for Climate8ResponseStructure class.
 */
public class Climate8ResponseStructureTest {

    /**
     * Variable to store object of Climate8ResponseStructure
     */
    Climate8ResponseStructure climate8ResponseStructure =
            new Climate8ResponseStructure();

    /**
     * @brief Method to test Oncreate
     */
    @Test
    public void testGetRearHvacCtrlStat() throws Exception {
        climate8ResponseStructure.setRearHvacCtrlStat((byte) 1f);
        byte result = climate8ResponseStructure.getRearHvacCtrlStat();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test Oncreate
     */
    @Test
    public void testSetRearHvacCtrlStat() throws Exception {
        climate8ResponseStructure.setRearHvacCtrlStat((byte) 0);
    }

    /**
     * @brief Method to test Oncreate
     */
    @Test
    public void testGetRearHvacMdStat() throws Exception {
        climate8ResponseStructure.setRearHvacMdStat((byte) 2f);
        byte result = climate8ResponseStructure.getRearHvacMdStat();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setRearHvacMdStat
     */
    @Test
    public void testSetRearHvacMdStat() throws Exception {
        climate8ResponseStructure.setRearHvacMdStat((byte) 0);
    }

    /**
     * @brief Method to test getRearBlower
     */
    @Test
    public void testGetRearBlower() throws Exception {
        climate8ResponseStructure.setRearBlower((byte) 3f);
        byte result = climate8ResponseStructure.getRearBlower();
        Assert.assertEquals((byte) 3f, result);
    }

    /**
     * @brief Method to test setRearBlower
     */
    @Test
    public void testSetRearBlower() throws Exception {
        climate8ResponseStructure.setRearBlower((byte) 0);
    }

    /**
     * @brief Method to test getRearLeftTemp
     */
    @Test
    public void testGetRearLeftTemp() throws Exception {
        climate8ResponseStructure.setRearLeftTemp((byte) 4f);
        byte result = climate8ResponseStructure.getRearLeftTemp();
        Assert.assertEquals((byte) 4f, result);
    }

    /**
     * @brief Method to test setRearLeftTemp
     */
    @Test
    public void testSetRearLeftTemp() throws Exception {
        climate8ResponseStructure.setRearLeftTemp((byte) 0);
    }

    /**
     * @brief Method to test getRearRightTemp
     */
    @Test
    public void testGetRearRightTemp() throws Exception {
        climate8ResponseStructure.setRearRightTemp((byte) 5f);
        byte result = climate8ResponseStructure.getRearRightTemp();
        Assert.assertEquals((byte) 5f, result);
    }

    /**
     * @brief Method to test setRearRightTemp
     */
    @Test
    public void testSetRearRightTemp() throws Exception {
        climate8ResponseStructure.setRearRightTemp((byte) 0);
    }
}
