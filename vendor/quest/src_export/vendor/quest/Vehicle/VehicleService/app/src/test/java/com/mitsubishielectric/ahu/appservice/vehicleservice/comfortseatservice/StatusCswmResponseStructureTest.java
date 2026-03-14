/**
 * @file       StatusCswmResponseStructureTest.java
 * @brief      This file contains the Junit test cases for StatusCswmResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

/**
 * Test for StatusCswmResponseStructureTest class
 */
public class StatusCswmResponseStructureTest {

    /**
     * Variable to store object of StatusCswmResponseStructure
     */
    StatusCswmResponseStructure statusCswmResponseStructure = new StatusCswmResponseStructure();

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getHeatedSeatFlStatus
     */
    @Test
    public void testGetHeatedSeatFlStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFlStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSeatFlStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSeatFlStatus
     */
    @Test
    public void testSetHeatedSeatFlStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFlStatus((byte) 0);
    }

    /**
     * @brief Method to test getHeatedSeatFlFailStatus
     */
    @Test
    public void testGetHeatedSeatFlFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFlFailStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSeatFlFailStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSeatFlFailStatus
     */
    @Test
    public void testSetHeatedSeatFlFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFlFailStatus((byte) 0);
    }

    /**
     * @brief Method to test getHeatedSeatFrStatus
     */
    @Test
    public void testGetHeatedSeatFrStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFrStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSeatFrStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSeatFrStatus
     */
    @Test
    public void testSetHeatedSeatFrStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFrStatus((byte) 0);
    }

    /**
     * @brief Method to test getHeatedSeatFrFailStatus
     */
    @Test
    public void testGetHeatedSeatFrFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFrFailStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSeatFrFailStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSeatFrFailStatus
     */
    @Test
    public void testSetHeatedSeatFrFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSeatFrFailStatus((byte) 0);
    }

    /**
     * @brief Method to test getVentedSeatFlStatus
     */
    @Test
    public void testGetVentedSeatFlStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFlStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getVentedSeatFlStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setVentedSeatFlStatus
     */
    @Test
    public void testSetVentedSeatFlStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFlStatus((byte) 0);
    }

    /**
     * @brief Method to test setVentedSeatFlFailStatus
     */
    @Test
    public void testGetVentedSeatFlFailStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFlFailStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getVentedSeatFlFailStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setVentedSeatFlFailStatus
     */
    @Test
    public void testSetVentedSeatFlFailStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFlFailStatus((byte) 0);
    }

    /**
     * @brief Method to test getVentedSeatFrStatus
     */
    @Test
    public void testGetVentedSeatFrStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFrStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getVentedSeatFrStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setVentedSeatFrStatus
     */
    @Test
    public void testSetVentedSeatFrStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFrStatus((byte) 0);
    }

    /**
     * @brief Method to test getVentedSeatFrFailStatus
     */
    @Test
    public void testGetVentedSeatFrFailStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFrFailStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getVentedSeatFrFailStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setVentedSeatFrFailStatus
     */
    @Test
    public void testSetVentedSeatFrFailStatus() throws Exception {
        statusCswmResponseStructure.setVentedSeatFrFailStatus((byte) 0);
    }

    /**
     * @brief Method to test getHeatedSteeringStatus
     */
    @Test
    public void testGetHeatedSteeringStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSteeringStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSteeringStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSteeringStatus
     */
    @Test
    public void testSetHeatedSteeringStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSteeringStatus((byte) 0);
    }

    /**
     * @brief Method to test getHeatedSteeringFailStatus
     */
    @Test
    public void testGetHeatedSteeringFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSteeringFailStatus((byte) 1f);
        byte result = statusCswmResponseStructure.getHeatedSteeringFailStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setHeatedSteeringFailStatus
     */
    @Test
    public void testSetHeatedSteeringFailStatus() throws Exception {
        statusCswmResponseStructure.setHeatedSteeringFailStatus((byte) 0);
    }
}
