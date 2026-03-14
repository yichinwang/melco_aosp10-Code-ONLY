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
@PrepareForTest({RenegadeInfoCode.class, ToroInfoData.class})
public class RenegadeInfoCodeTest {

    /**
     * Variable to store instance of RenegadeInfoCode.
     */
    @InjectMocks
    RenegadeInfoCode mRenegadeInfoCode;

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

    @After
    public void tearDown() {
        mMediaInfoCodeId = null;
    }

    @Test
    public void getMediaInfoCode() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.SEEKING,
                IpcServiceManagerConstants.MediaInfoCodeId.SEEKING);
        mRenegadeInfoCode.prepareMediaInfoIdList();
        byte result = mRenegadeInfoCode.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeId.CLEAR_AUDIO);
    }

    @Test
    public void getModelName() {
        String result = mRenegadeInfoCode.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.RENEGADE);
    }

    /*
     * Method to test prepare Media info code.
     */
    @Test
    public void test_prepareMediaInfoId() {
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.FM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);
        mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.AM,
                IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.AM);
        mRenegadeInfoCode.prepareMediaInfoIdList();
    }

}