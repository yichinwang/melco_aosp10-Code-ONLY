/**
 * @file       BodyCntrl3ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for BodyCntrl3ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import org.junit.Assert;
import org.junit.Test;
/**
 * Test for BodyCntrl3ResponseStructure class.
 */
public class BodyCntrl3ResponseStructureTest {

    /**
     * Variable to store object of BodyCntrl3ResponseStructure
     */
    BodyCntrl3ResponseStructure bdyCntrl3ResponseStructure =
            new BodyCntrl3ResponseStructure();

    /**
     * @brief Method to test getECMirrorStatus
     */
    @Test
    public void testGetECMirrorStatus() throws Exception {
        bdyCntrl3ResponseStructure.setEcMirrorStatus((byte) 1f);
        byte result = bdyCntrl3ResponseStructure.getEcMirrorStatus();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setECMirrorStatus
     */
    @Test
    public void testSetEcMirrorStatus() throws Exception {
        bdyCntrl3ResponseStructure.setEcMirrorStatus((byte) 0);
    }
}

