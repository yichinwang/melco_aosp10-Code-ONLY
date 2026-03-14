/**
 * @file       DjD2InfoDataTest.java
 * @brief      Test class for DjD2InfoData.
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

@RunWith(PowerMockRunner.class)
@PrepareForTest({DjD2InfoData.class, DefaultInfoCode.class})
public class DjD2InfoDataTest {

    /**
     * Variable to store Direction Info Code Id.
     */
    @Mock
    HashMap<String, Byte> mDirectionId = new HashMap<>();

    /**
     * Variable to store Media Info Code Id.
     */
    @Mock
    HashMap<Integer, Byte> mMediaInfoCodeId = new HashMap<>();


    /**
     * Variable to store instance of DjD2InfoData.
     */
    @InjectMocks
    DjD2InfoData mDjD2InfoData;

    /*
     * Method to set up before test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to test prepare direction info code.
     */
    @Test
    public void test_prepareDirectionIdList() {
        mDjD2InfoData.prepareDirectionIdList();
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void test_prepareMediaInfoIdList() {
        mDjD2InfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test prepare Phone info code.
     */
    @Test
    public void test_preparePhoneInfoCodeIdCherokee() {
        mDjD2InfoData.preparePhoneInfoCodeId();
    }


    /*
     * Method to test get Model name.
     */
    @Test
    public void test_getModelName() {
        String result = mDjD2InfoData.getModelName();
        Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2, result);
    }

    /*
     * Method to test get direction info code.
     */
    @Test
    public void test_getDirectionInfoCode() {
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_N,
                IpcServiceManagerConstants.GcherokeeDirectionId.NORTH);
        mDirectionId.put(IpcManagerConstants.GcherokeeDirection.CMP_N_E,
                IpcServiceManagerConstants.GcherokeeDirectionId.NORTH_EAST);
        mDjD2InfoData.prepareDirectionIdList();
        byte result = mDjD2InfoData.getDirectionInfoCode(IpcManagerConstants.Direction.NORTH);
        Assert.assertEquals(result, IpcServiceManagerConstants.GcherokeeDirectionId.NORTH);
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfoCode() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AM);
        mDjD2InfoData.prepareMediaInfoIdList();
        byte result = mDjD2InfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.FM);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.FM);
    }

    /*
     * Method to test get Phone info code.
     */
    @Test
    public void test_getPhoneInfoCode() {

        mDjD2InfoData.preparePhoneInfoCodeId();
        byte result = mDjD2InfoData.getPhoneInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL);
        Assert.assertEquals(result, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
    }


}

