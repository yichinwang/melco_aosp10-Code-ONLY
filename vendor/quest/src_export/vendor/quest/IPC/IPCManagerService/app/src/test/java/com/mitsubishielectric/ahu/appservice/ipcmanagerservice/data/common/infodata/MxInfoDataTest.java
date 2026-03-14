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

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MxInfoData.class, ToroInfoData.class})
public class MxInfoDataTest {

    /**
     * Variable to store instance of MxInfoData.
     */
    @InjectMocks
    MxInfoData mMxInfoData;

    /**
     * Variable to store Phone Info Code Id.
     */
    @Mock
    HashMap<Integer, Byte> mPhoneInfoCodeId = new HashMap<>();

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
        mPhoneInfoCodeId = null;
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
        mMxInfoData.prepareMediaInfoIdList();
        byte result = mMxInfoData.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.FM);
        Assert.assertEquals(result, IpcServiceManagerConstants.MediaInfoCodeIdForCherokee.FM);
    }

    /*
     * Method to test get Phone info code.
     */
    @Test
    public void test_getPhoneInfoCode() {
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .NO_TEXT, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.NO_TEXT);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
        mMxInfoData.preparePhoneInfoCodeId();
        byte result = mMxInfoData.getPhoneInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL);
        Assert.assertEquals(result, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
    }

    /**
     * @brief Method to test get Vehicle Model name
     * @return : vehicle model
     */
    @Test
    public void test_getModelName() {
        String result = mMxInfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.MX);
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
        mMxInfoData.prepareMediaInfoIdList();
    }

    /*
     * Method to test prepare Phone info code.
     */
    @Test
    public void test_preparePhoneInfoCodeIdCherokee() {
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .NO_TEXT, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.NO_TEXT);
        mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCodeForCherokee
                .INCOMING_CALL, IpcServiceManagerConstants.PhoneInfoCodeIdForCherokee.INCOMING_CALL);
        mMxInfoData.preparePhoneInfoCodeId();
    }

    /*
     * Method to test prepare center button info code.
     */
    @Test
    public void test_prepareCenterInfoCodeId() {
        mMxInfoData.prepareCenterInfoCodeId();
        Byte info = mMxInfoData.getCenterClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                + "" +IpcManagerConstants.MediaInfoCode.FM);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);
    }

    /*
     * Method to test prepare center button info code for invalid input.
     */
    @Test
    public void test_prepareCenterInfoCodeId_invalid() {
        mMxInfoData.prepareCenterInfoCodeId();
        Byte info = mMxInfoData.getCenterClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" +IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL);
        Assert.assertNull(info);
    }

    /*
     * Method to test prepare left button info code.
     */
    @Test
    public void test_prepareLeftArrowInfoCodeId() {
        mMxInfoData.prepareLeftArrowInfoCodeId();
        Byte info = mMxInfoData.getLeftArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                + "" +IpcManagerConstants.MediaInfoCode.AUX);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /*
     * Method to test prepare left button info code for invalid input.
     */
    @Test
    public void test_prepareLeftArrowInfoCodeId_invalid() {
        mMxInfoData.prepareLeftArrowInfoCodeId();
        Byte info = mMxInfoData.getLeftArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" +IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL);
        Assert.assertNull(info);
    }

    /*
     * Method to test prepare rigt button info code.
     */
    @Test
    public void test_prepareRightArrowInfoCodeId() {
        mMxInfoData.prepareRightArrowInfoCodeId();
        Byte info = mMxInfoData.getRightArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                + "" +IpcManagerConstants.MediaInfoCode.CAR_PLAY);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);
    }

    /*
     * Method to test prepare right button info code for invalid input.
     */
    @Test
    public void test_prepareRightArrowInfoCodeId_invalid() {
        mMxInfoData.prepareRightArrowInfoCodeId();
        Byte info = mMxInfoData.getRightArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" +IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL);
        Assert.assertNull(info);
    }

    /*
     * Method to test prepare right button info code for EA Call.
     */
    @Test
    public void test_prepareRightArrowInfoCodeIdForEaCall() {
        mMxInfoData.prepareRightArrowInfoCodeId();
        Byte info = mMxInfoData.getRightArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE
                + "" +IpcServiceManagerConstants.ClusterStatus.EA_CALL);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /*
     * Method to test prepare left button info code for EA Call.
     */
    @Test
    public void test_prepareLeftArrowInfoCodeIdForEaCall() {
        mMxInfoData.prepareLeftArrowInfoCodeId();
        Byte info = mMxInfoData.getLeftArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE
                + "" +IpcServiceManagerConstants.ClusterStatus.EA_CALL);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /*
     * Method to test prepare center button info code for EA Call.
     */
    @Test
    public void test_prepareCenterArrowInfoCodeIdForEaCall() {
        mMxInfoData.prepareCenterInfoCodeId();
        Byte info = mMxInfoData.getCenterClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.EACALL_TYPE
                + "" +IpcServiceManagerConstants.ClusterStatus.EA_CALL);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }
}