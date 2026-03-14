/**
 * @file       Vehicle376InfoDataTest.java
 * @brief      Test class for Vehicle376InfoData.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.mockito.Mockito.*;

/**
 * @brief Junit test class for the Vehicle376InfoData.
 */
@RunWith(PowerMockRunner.class)
public class Vehicle376InfoDataTest {

    /**
     * Variable to store instance of Vehicle376InfoData.
     */
    @InjectMocks
    Vehicle376InfoData vehicle376InfoData;

    /*
     * Method to set up before test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to test Media info code.
     */
    @Test
    public void getMediaInfoCode() {
        vehicle376InfoData.prepareMediaInfoIdList();
        byte result = vehicle376InfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }

    /*
     * Method to test model name.
     */
    @Test
    public void getModelName() {
        String result = vehicle376InfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.VEHICLE_376);
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void test_prepareMediaInfoId() {
        vehicle376InfoData.prepareMediaInfoIdList();
    }
}