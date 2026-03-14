/**
 * @file       RadioB8RequestTest.java
 * @brief      This file contains the Junit test cases for RadioB8RequestTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.internal.util.reflection.FieldSetter;

import java.lang.reflect.Field;

/**
 * Test for RadioB8Request class.
 */
public class RadioB8RequestTest {


    /**
     * Variable to store object of RadioB8Request
     */
    RadioB8Request radioB8Request = new RadioB8Request();

    /**
     * @brief Getter method to get the value of front axle pressure.
     * @return byte : Value of front axle pressure.
     */
    @Test
    public void testGetStfaFtAlertPress() throws NoSuchFieldException {
        Field stepExprField = radioB8Request.getClass().getDeclaredField("mStfaFtAlertPress");
        FieldSetter.setField(radioB8Request, stepExprField, (byte) 2f);
        byte result = radioB8Request.getStfaFtAlertPress();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Setter method to set the value of front axle pressure.
     */
    @Test
    public void testSetStfaFtAlertPress() {
        radioB8Request.setStfaFtAlertPress((byte) 2f);
    }

    /**
     * @brief Getter method to get the value of rear axle pressure.
     * @return byte : Value of rear axle pressure.
     */
    @Test
    public void testGetStfaRrAlertPress() throws NoSuchFieldException {
        Field stepExprField = radioB8Request.getClass().getDeclaredField("mStfaRrAlertPress");
        FieldSetter.setField(radioB8Request, stepExprField, (byte) 2f);
        byte result = radioB8Request.getStfaRrAlertPress();
        Assert.assertEquals((byte) 2f, result);
    }
    /**
     * @brief Setter method to set the value of rear axle pressure.
     */
    @Test
    public void testSetStfaRrAlertPress() {
        radioB8Request.setStfaRrAlertPress((byte) 2f);
    }
}

