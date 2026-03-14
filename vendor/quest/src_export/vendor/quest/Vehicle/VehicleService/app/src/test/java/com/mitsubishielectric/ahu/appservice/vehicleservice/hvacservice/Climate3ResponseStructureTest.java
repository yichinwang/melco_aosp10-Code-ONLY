/**
 * @file       Climate3ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for Climate3ResponseStructure class.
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
 * Test for Climate3ResponseStructure class.
 */
public class Climate3ResponseStructureTest {

    /**
     * Variable to store object of Climate3ResponseStructure
     */
    Climate3ResponseStructure climate3ResponseStructure = new Climate3ResponseStructure();

    /**
     * @brief Method to test getDriverTemp
     */
    @Test
    public void testGetDriverTemp() throws Exception {
        Field stepExprField = climate3ResponseStructure.getClass().getDeclaredField("mDriverTemp");
        FieldSetter.setField(climate3ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate3ResponseStructure.getDriverTemp();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setLevelStatus
     */
    @Test
    public void testSetDriverTemp() throws Exception {
        climate3ResponseStructure.setDriverTemp((byte) 2f);
    }

    /**
     * @brief Method to test getPassTemp
     */
    @Test
    public void testGetPassTemp() throws Exception {
        Field stepExprField = climate3ResponseStructure.getClass().getDeclaredField("mPassengerTemp");
        FieldSetter.setField(climate3ResponseStructure, stepExprField, (byte) 2f);
        byte result = climate3ResponseStructure.getPassTemp();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to test setPassTemp
     */
    @Test
    public void testSetPassTemp() throws Exception {
        climate3ResponseStructure.setPassTemp((byte) 2f);
    }
}

