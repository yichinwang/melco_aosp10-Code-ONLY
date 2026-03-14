/**
 * @file       DtInfoDataTest.java
 * @brief      Test class for DtInfoData.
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

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DtInfoData.class, DefaultInfoCode.class})
public class DtInfoDataTest {

    @InjectMocks
    DtInfoData dtInfoData;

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
    DtInfoData mDtInfoData;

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
        mDtInfoData.prepareDirectionIdList();
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void test_prepareMediaInfoIdList() {
        mDtInfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test prepare Phone info code.
     */
    @Test
    public void test_preparePhoneInfoCodeIdCherokee() {
        mDtInfoData.preparePhoneInfoCodeId();
    }

    /*
     * Method to test get Model name.
     */
    @Test
    public void test_getModelName() {
        String result = mDtInfoData.getModelName();
        Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT, result);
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
        mDtInfoData.prepareDirectionIdList();
        byte result = mDtInfoData.getDirectionInfoCode(IpcManagerConstants.Direction.NORTH);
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
        mDtInfoData.prepareMediaInfoIdList();
        byte result = mDtInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.FM);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.FM);
    }

    /*
     * Method to test get Phone info code.
     */
    @Test
    public void test_getPhoneInfoCode() {

        mDtInfoData.preparePhoneInfoCodeId();
        byte result = mDtInfoData.getPhoneInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL);
        Assert.assertEquals(result, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
    }
}

