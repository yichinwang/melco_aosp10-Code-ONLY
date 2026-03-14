package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DefaultInfoCode.class})
public class DefaultInfoCodeTest {

    DefaultInfoCode defaultInfoCode;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        defaultInfoCode = new DefaultInfoCode();
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(defaultInfoCode);
    }

    @Test
    public void test_prepareDirectionIdList() throws Exception {
        defaultInfoCode.prepareDirectionIdList();
    }



    @Test
    public void test_prepareMediaInfoIdList() throws Exception {
        defaultInfoCode.prepareMediaInfoIdList();
    }



    @Test
    public void test_preparePhoneInfoCodeId() throws Exception {
        defaultInfoCode.preparePhoneInfoCodeId();
    }



    @Test
    public void test_preparePhoneBrowsingInfoCodeId() throws Exception {
        defaultInfoCode.preparePhoneBrowsingInfoCodeId();
    }



    @Test
    public void test_prepareTurnByTurnInfoCodeId() throws Exception {
        defaultInfoCode.prepareTurnByTurnInfoCodeId();
    }



    @Test
    public void test_prepareTurnByTurnPictogramId() throws Exception {
        defaultInfoCode.prepareTurnByTurnPictogramId();
    }



    @Test
    public void test_prepareTurnByTurnUnit() throws Exception {
        defaultInfoCode.prepareTurnByTurnUnit();
    }



    @Test
    public void test_getModelName() throws Exception {
       Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.INVALID,
               defaultInfoCode.getModelName());
    }



    @Test
    public void test_getTbtUnit() throws Exception {
        defaultInfoCode.mTurnByTurnUnit.put(IpcManagerConstants.NavigationTbtUnit.MILE,
                IpcServiceManagerConstants.NavigationTbtUnit.MILE);

        Assert.assertEquals(IpcServiceManagerConstants.NavigationTbtUnit.MILE,
               defaultInfoCode.getTbtUnit(IpcManagerConstants.NavigationTbtUnit.MILE));
    }



    @Test
    public void test_getTurnByTurnPictogramId() throws Exception {
        defaultInfoCode.mTurnByTurnPictogramId.put(IpcManagerConstants.TurnByTurnPictogramId.RESTRICTED_AREA,
                IpcServiceManagerConstants.PictogramData.RESTRICTED_AREA);
        Assert.assertEquals(IpcServiceManagerConstants.PictogramData.RESTRICTED_AREA,
                defaultInfoCode.getTurnByTurnPictogramId(IpcManagerConstants.TurnByTurnPictogramId.RESTRICTED_AREA));
    }



    @Test
    public void test_getTurnByTurnInfoCode() throws Exception {
        defaultInfoCode.mTurnByTurnInfoCodeId.put(IpcManagerConstants.NavigationInfoCode.NAVIGATION,
                IpcServiceManagerConstants.NavigationInfoCodeId.NAVIGATION);
        Assert.assertEquals(IpcServiceManagerConstants.NavigationInfoCodeId.NAVIGATION,
                (byte)defaultInfoCode.getTurnByTurnInfoCode(IpcManagerConstants.NavigationInfoCode.NAVIGATION));

    }



    @Test
    public void test_getRightArrowClusterButtonInfoCode() throws Exception {
        defaultInfoCode.mRightArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS);


        Assert.assertEquals(IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.PRESET_PLUS,
                (byte) defaultInfoCode.getRightArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                       + IpcManagerConstants.MediaInfoCode.DAB));
    }


    @Test
    public void test_getLeftArrowClusterButtonInfoCode() throws Exception {
        defaultInfoCode.mLeftArrowId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);

        Assert.assertEquals(IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK,
                (byte) defaultInfoCode.getLeftArrowClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.AUDIO_OFF));
    }


    @Test
    public void test_getCenterClusterButtonInfoCode() throws Exception {
        defaultInfoCode.mCenterButtonId.put(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB,
                IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE);


        Assert.assertEquals(IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE,
                (byte) defaultInfoCode.getCenterClusterButtonInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO + ""
                        + IpcManagerConstants.MediaInfoCode.DAB));
    }


    @Test
    public void test_getPhoneBrowsingInfoCode() throws Exception {
        defaultInfoCode.mPhoneBrowsingInfoCodeId.put(IpcManagerConstants.PhoneBrowsingInfoCode
                        .FULL_LIST_FAVOURITE,
                IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.FULL_LIST_FAVOURITE);

        Assert.assertEquals(IpcServiceManagerConstants.PhoneBrowsingInfoCodeId.FULL_LIST_FAVOURITE,
                (byte) defaultInfoCode.getPhoneBrowsingInfoCode(IpcManagerConstants.PhoneBrowsingInfoCode
                        .FULL_LIST_FAVOURITE));
    }


    @Test
    public void test_getPhoneInfoCode() throws Exception {
        defaultInfoCode.mPhoneInfoCodeId.put(IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL,
                IpcServiceManagerConstants.PhoneInfoCodeId.OUTGOING_CALL);

        Assert.assertEquals(IpcServiceManagerConstants.PhoneInfoCodeId.OUTGOING_CALL,
                (byte) defaultInfoCode.getPhoneInfoCode(IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL));
    }


    @Test
    public void test_getMediaInfoCode() throws Exception {
        defaultInfoCode.mMediaInfoCodeId.put(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO,
                IpcServiceManagerConstants.MediaInfoCodeId.ANDROID_AUTO);


        Assert.assertEquals(IpcServiceManagerConstants.MediaInfoCodeId.ANDROID_AUTO,
                (byte) defaultInfoCode.getMediaInfoCode(IpcManagerConstants.MediaInfoCode.ANDROID_AUTO));
    }


    @Test
    public void test_getDirectionInfoCode() throws Exception {
        defaultInfoCode.mDirectionId.put(IpcManagerConstants.Direction.SOUTH_WEST,
                IpcServiceManagerConstants.DirectionId.SOUTH_WEST);

        Assert.assertEquals(IpcServiceManagerConstants.DirectionId.SOUTH_WEST,
                (byte) defaultInfoCode.getDirectionInfoCode(IpcManagerConstants.Direction.SOUTH_WEST));
    }





}