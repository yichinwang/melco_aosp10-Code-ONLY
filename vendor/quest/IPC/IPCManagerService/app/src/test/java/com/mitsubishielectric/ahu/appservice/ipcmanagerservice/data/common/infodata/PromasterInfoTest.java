/**
 * @file       PromasterInfoCodeTest.java
 * @brief      Test class for PromasterInfoCode.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PromasterInfo.class, DefaultInfoCode.class})
public class PromasterInfoTest {

    /**
     * Variable to store instance of PromasterInfo.
     */
    @InjectMocks
    PromasterInfo promasterInfoData;

    /**
     * Variable to store Direction Info Code Id.
     */
    @Mock
    HashMap<String, Byte> mDirectionId;


    /*
     * Method to set up before test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to test directionID list.
     */
    @Test
    public void test_prepareDirectionIdList() {
        promasterInfoData.prepareDirectionIdList();
    }

    /*
     * Method to test Media info code.
     */
    @Test
    public void test_prepareMediaInfoIdList() {
        promasterInfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfoCode() {
        promasterInfoData.prepareMediaInfoIdList();
        byte result = promasterInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfocode_invalid() {
        promasterInfoData.prepareMediaInfoIdList();
        Byte result = promasterInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.HU_LOCKED);
        Assert.assertNull(result);
    }

    /*
     * Method to test get Model name.
     */
    @Test
    public void test_getModelName() {
        String result = promasterInfoData.getModelName();
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.PROMASTER);
    }

    /*
     * Method to test get direction info code.
     */
    @Test
    public void test_getDirectionInfoCode() {
        promasterInfoData = new PromasterInfo();
        promasterInfoData.prepareDirectionIdList();
        byte result = promasterInfoData.getDirectionInfoCode(IpcManagerConstants.Direction.NORTH);
        Assert.assertEquals(result, IpcServiceManagerConstants.DirectionId.NORTH);
    }

}
