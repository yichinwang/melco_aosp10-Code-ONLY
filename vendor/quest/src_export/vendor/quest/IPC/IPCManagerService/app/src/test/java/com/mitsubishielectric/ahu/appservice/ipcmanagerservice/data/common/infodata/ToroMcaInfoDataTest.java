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

import static org.junit.Assert.*;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ToroMcaInfoData.class, DefaultInfoCode.class})
public class ToroMcaInfoDataTest {

    /**
     * Variable to store instance of MxInfoData.
     */
    @InjectMocks
    ToroMcaInfoData mToroMcaInfoData;

    /**
     * Variable to store Media Info Code Id.
     */
    @Mock
    HashMap<Integer, Byte> mMediaInfoCodeId = new HashMap<>();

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
     * Method to test get Media info code.
     */
    @Test
    public void getMediaInfoCode() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mToroMcaInfoData.prepareMediaInfoIdList();
        byte result = mToroMcaInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }

    /*
     * Method to test get Vehicle Model Name.
     */
    @Test
    public void getModelName() {
        String result = mToroMcaInfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.TORO_MCA);
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void test_prepareMediaInfoId() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mToroMcaInfoData.prepareMediaInfoIdList();
    }
}