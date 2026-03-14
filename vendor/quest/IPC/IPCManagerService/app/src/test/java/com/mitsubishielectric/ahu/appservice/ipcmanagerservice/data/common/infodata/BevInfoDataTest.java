package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;


import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.After;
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
@PrepareForTest({BevInfoData.class, DefaultInfoCode.class})
public class BevInfoDataTest {

    /**
     * Variable to store instance of BevInfoData.
     */
    @InjectMocks
    BevInfoData mBevInfoData;

    /**
     * Variable to store Media Info Code Id.
     */
    @Mock
    HashMap<Integer, Byte> mMediaInfoCodeId = new HashMap<>();

    /**
     * Variable to store Media Info Code Id.
     */
    @Mock
    HashMap<String, Byte> mDirectionId = new HashMap<>();

    /*
     * Method to set up before test begins.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to tear down after test ends.
     */
    @After
    public void tearDown() {
        mMediaInfoCodeId = null;
    }

    /*
     * Method to test get Model name.
     */
    @Test
    public void test_getModelName() {
        String result = mBevInfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.BEV);
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfocode() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mBevInfoData.prepareMediaInfoIdList();
        byte result = mBevInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }

    /*
     * Method to test get Media info code.
     */
    @Test
    public void test_getMediaInfocode_invalid() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mBevInfoData.prepareMediaInfoIdList();
        Byte result = mBevInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.MUTE);
        Assert.assertNotNull(result);
    }


    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void prepareMediaInfoId() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AM);
        mBevInfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void prepareDirectionIdList() {
        mDirectionId.put(IpcManagerConstants.Direction.NORTH,
                IpcServiceManagerConstants.DirectionId.NORTH);
        mDirectionId.put(IpcManagerConstants.Direction.NORTH_EAST,
                IpcServiceManagerConstants.DirectionId.NORTH_EAST);
        mBevInfoData.prepareDirectionIdList();
    }
}