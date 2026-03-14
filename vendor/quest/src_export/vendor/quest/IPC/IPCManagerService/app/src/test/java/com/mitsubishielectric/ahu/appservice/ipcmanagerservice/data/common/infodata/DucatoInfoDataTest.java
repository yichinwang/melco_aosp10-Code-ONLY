/**
 * @file       DucatoInfoData.java
 * @brief      Test class for DucatoInfoData.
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DucatoInfoData.class, DefaultInfoCode.class})
public class DucatoInfoDataTest {

    /**
     * Variable to store instance of DucatoInfoData.
     */
    @InjectMocks
    DucatoInfoData ducatoInfoData;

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
        ducatoInfoData.prepareDirectionIdList();
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_prepareMediaInfoIdList() {
        ducatoInfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfoCode() {
        ducatoInfoData.prepareMediaInfoIdList();
        byte result = ducatoInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, MediaInfoCodeId.CLEAR_AUDIO);
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfocode_invalid() {
        ducatoInfoData.prepareMediaInfoIdList();
        Byte result = ducatoInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.HU_LOCKED);
        Assert.assertNull(result);
    }

    /*
     * Method to test get Model name.
     */
    @Test
    public void test_getModelName() {
        String result = ducatoInfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, VehicleModel.DUCATO);
    }

    /*
     * Method to test get direction info code.
     */
    @Test
    public void test_getDirectionInfoCode() {
        ducatoInfoData = new DucatoInfoData();
        ducatoInfoData.prepareDirectionIdList();
        Byte result = ducatoInfoData.getDirectionInfoCode(IpcManagerConstants.Direction.NORTH);
        Assert.assertEquals(result, (Byte) DirectionId.NORTH);
    }

    /*
     * Method to test get phone info code.
     */
    @Test
    public void test_getPhoneInfoCode() {
        ducatoInfoData = new DucatoInfoData();
        ducatoInfoData.preparePhoneInfoCodeId();
        Byte result = ducatoInfoData.getPhoneInfoCode(IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL);
        Assert.assertEquals(result, (Byte) PhoneInfoCodeId.OUTGOING_CALL);
    }


    /*
     * Method to test get phone info code.
     */
    @Test
    public void test_getPhoneBrowsingInfoCode() {
        ducatoInfoData = new DucatoInfoData();
        ducatoInfoData.preparePhoneBrowsingInfoCodeId();
        Byte result = ducatoInfoData.getPhoneBrowsingInfoCode(IpcManagerConstants.PhoneBrowsingInfoCode
                .EMPTY_CALL_LIST);
        Assert.assertEquals(result,  (Byte) IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.EMPTY_CALL_LIST);
    }

}
