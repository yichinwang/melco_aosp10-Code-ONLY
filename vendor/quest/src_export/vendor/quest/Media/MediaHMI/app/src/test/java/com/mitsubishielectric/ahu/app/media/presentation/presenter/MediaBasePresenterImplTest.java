/**
 * @file       MediaBasePresenterImplTest.java
 * @brief      This file contains test implementation of MediaBasePresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TWO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static junit.framework.Assert.assertNotNull;


/**
 * @brief Test for MediaBasePresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaBasePresenterImpl.class, LogUtility.class})
public class MediaBasePresenterImplTest {

    /**
     * Variable to store mock object of MediaBasePresenterImpl
     */
    @Mock
    MediaBasePresenterImpl mMediaBasePresenterImpl ;

    /**
     * Variable to store mock object of MediaBaseModelImpl
     */
    @Mock
    MediaBaseModelImpl mMediaBaseModel;

    /**
     * Variable to store mock object of MediaBaseModelImpl
     */
    @Mock
    IMediaBaseView mMediaBaseView;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaBasePresenterImpl = new MediaBasePresenterImpl();
        Whitebox.setInternalState(mMediaBasePresenterImpl, "mMediaBaseModel", mMediaBaseModel);
        Whitebox.setInternalState(mMediaBasePresenterImpl, "mMediaBaseView", mMediaBaseView);
    }

    /**
     * @brief Method to test start()
     */
    @Test
    public void test_start() {
        mMediaBasePresenterImpl.start();
        verify(mMediaBaseModel, times(1)).start();
    }

    /**
     * @brief Method to test stop()
     */
    @Test
    public void test_stop() {
        mMediaBasePresenterImpl.stop();
        verify(mMediaBaseModel, times(1)).stop();
    }

    /**
     * @brief Method to test getCurrentPlayStatus() with pause
     */
    @Test
    public void test_getCurrentPlayStatus_pause() {
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(Constants.PlayStatus.PAUSE);
        assertEquals(Constants.PlayStatus.PAUSE, mMediaBasePresenterImpl.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getChannelContent() with pause
     */
    @Test
    public void test_getChannelContent() {
        SiriusxmHmiChannelData siriusxmHmiChannelData = new SiriusxmHmiChannelData();
        when(mMediaBaseModel.getChannelContent()).thenReturn(siriusxmHmiChannelData);
        assertEquals(siriusxmHmiChannelData, mMediaBasePresenterImpl.getChannelContent());
    }

    /**
     * @brief Method to test getCurrentPlayStatus() with play
     */
    @Test
    public void test_getCurrentPlayStatus_play() {
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(Constants.PlayStatus.PLAY);
        assertEquals(Constants.PlayStatus.PLAY, mMediaBasePresenterImpl.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentPlayStatus() with ffwd
     */
    @Test
    public void test_getCurrentPlayStatus_ffwd() {
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(Constants.PlayStatus.FFWD);
        assertEquals(Constants.PlayStatus.FFWD, mMediaBasePresenterImpl.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentPlayStatus() with frwd
     */
    @Test
    public void test_getCurrentPlayStatus_frwd() {
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(Constants.PlayStatus.FRWD);
        assertEquals(Constants.PlayStatus.FRWD, mMediaBasePresenterImpl.getCurrentPlayStatus());
    }

    /**
     * @brief Method to test getCurrentSource() with none
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSource_none() throws Exception {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        when(mMediaBaseModel.getCurrentSourceState()).thenReturn(sourceStateInfo);
        assertEquals(sourceStateInfo, mMediaBasePresenterImpl.getCurrentSourceState());
        assertEquals(Constants.SourceType.NONE,
                mMediaBasePresenterImpl.getCurrentSourceState().getSourceType());
    }

    /**
     * @brief Method to test getCurrentSource() with usb
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSource_usb() throws Exception {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        when(mMediaBaseModel.getCurrentSourceState()).thenReturn(sourceStateInfo);
        assertEquals(sourceStateInfo, mMediaBasePresenterImpl.getCurrentSourceState());
        assertEquals(Constants.SourceType.USB1,
                mMediaBasePresenterImpl.getCurrentSourceState().getSourceType());
    }

    /**
     * @brief Method to test getCurrentSource() with BTA
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentSource_bt1() throws Exception {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.BTA);
        when(mMediaBaseModel.getCurrentSourceState()).thenReturn(sourceStateInfo);
        assertEquals(sourceStateInfo, mMediaBasePresenterImpl.getCurrentSourceState());
        assertEquals(Constants.SourceType.BTA,
                mMediaBasePresenterImpl.getCurrentSourceState().getSourceType());
    }

    /**
     * @brief Method to test setAppActiveStatus with Active
     */
    @Test
    public void test_setAppActiveStatus_active() {
        int active = MediaConstants.ActiveTag.ACTIVE;
        mMediaBasePresenterImpl.setAppActiveStatus(active);
        verify(mMediaBaseModel, times(1)).
                setAppActiveStatus(active);
    }

    /**
     * @brief Method to test getAppActiveStatus with Active
     */
    @Test
    public void test_getAppActiveStatus_active() {
        int active = MediaConstants.ActiveTag.ACTIVE;
        when(mMediaBaseModel.getAppActiveStatus()).thenReturn(active);
        assertEquals(active, mMediaBasePresenterImpl.getAppActiveStatus());
    }

    /**
     * @brief Method to test setCurrentFragment
     */
    @Test
    public void test_setCurrentFragment() {
        int browse = MediaConstants.FragmentsTag.BROWSE_FRAGMENT;
        mMediaBasePresenterImpl.setCurrentFragment(browse);
        verify(mMediaBaseModel, times(1)).
                setCurrentFragment(browse);
    }

    /**
     * @brief Method to test getAppActiveStatus
     */
    @Test
    public void test_getCurrentFragment() {
        int browse = MediaConstants.FragmentsTag.BROWSE_FRAGMENT;
        when(mMediaBaseModel.getCurrentFragment()).thenReturn(browse);
        assertEquals(browse, mMediaBasePresenterImpl.getCurrentFragment());
    }

    /**
     * @brief Method to test changeRadioMute() for verify.
     */
    @Test
    public void test_changeRadioMute_verify() {
        mMediaBasePresenterImpl.changeRadioMute(INVALID_POSITION);
        verify(mMediaBaseModel, atLeastOnce()).changeRadioMute(INVALID_POSITION);
    }

    /**
     * @brief Method to test changeRadioMute() with one.
     */
    @Test
    public void test_changeRadioMute_one() {
        mMediaBasePresenterImpl.changeRadioMute(CONST_TWO);
        when(mMediaBasePresenterImpl.requestRadioMuteState()).thenReturn(CONST_TWO);
        assertEquals(CONST_TWO, mMediaBaseModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with zero.
     */
    @Test
    public void test_changeRadioMute_zero() {
        mMediaBasePresenterImpl.changeRadioMute(CONST_ZERO);
        when(mMediaBasePresenterImpl.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mMediaBaseModel.requestRadioMuteState());
    }

    /**
     * @brief Method to test changeRadioMute() with invalid.
     */
    @Test
    public void test_changeRadioMute_invalid() {
        mMediaBasePresenterImpl.changeRadioMute(INVALID_POSITION);
        when(mMediaBasePresenterImpl.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mMediaBaseModel.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState return with one.
     */
    @Test
    public void test_requestRadioMuteState_one() {
        when(mMediaBaseModel.requestRadioMuteState()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mMediaBasePresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState for verify.
     */
    @Test
    public void test_requestRadioMuteState_verify() {
        mMediaBasePresenterImpl.requestRadioMuteState();
        verify(mMediaBaseModel,atLeastOnce()).requestRadioMuteState();
    }

    /**
     * @brief method to test onSeekUpKeyLongPress for verify.
     */
    @Test
    public void test_onSeekUpKeyLongPress() {
        mMediaBasePresenterImpl.onSeekUpKeyLongPress();
    }

    /**
     * @brief method to test onSeekDownKeyLongPress for verify.
     */
    @Test
    public void test_onSeekDownKeyLongPress() {
        mMediaBasePresenterImpl.onSeekDownKeyLongPress();
        verify(mMediaBaseView,atLeastOnce()).onSeekDownKeyLongPress();
    }

    /**
     * @brief method to test onSeekDownKeyRelease for verify.
     */
    @Test
    public void test_onSeekDownKeyRelease() {
        mMediaBasePresenterImpl.onSeekDownKeyRelease();
        verify(mMediaBaseView,atLeastOnce()).onSeekDownKeyRelease();
    }

    /**
     * @brief method to test onTuneComplete for verify.
     */
    @Test
    public void test_onTuneComplete() {
        StationInfo stationInfo = new StationInfo();
        mMediaBasePresenterImpl.onTuneComplete(stationInfo);
        verify(mMediaBaseView,atLeastOnce()).onTuneComplete(stationInfo);
    }

    /**
     * @brief method to test notifyTopActivityChange for verify.
     */
    @Test
    public void test_notifyTopActivityChange() {
        String topActivity  = "MainActivity";
        mMediaBasePresenterImpl.notifyTopActivityChange(topActivity);
        verify(mMediaBaseView,atLeastOnce()).notifyTopActivityChange(topActivity);
    }

    /**
     * @brief method to test getFavoriteBarVisibility for verify.
     */
    @Test
    public void test_getFavoriteBarVisibility() {
        mMediaBaseModel.setFavoriteBarVisibility(true);
        when(mMediaBaseModel.getFavoriteBarVisibility()).thenReturn(true);
        assertEquals(true, mMediaBasePresenterImpl.getFavoriteBarVisibility());
    }

    /**
     * @brief method to test getFavoriteBarVisibility for verify.
     */
    @Test
    public void test_getRadioPersonalAccountStatus() {
        when(mMediaBaseModel.getRadioPersonalAccountStatus()).thenReturn(true);
        assertEquals(true, mMediaBasePresenterImpl.getRadioPersonalAccountStatus());
    }



    /**
     * @brief method to test onRadioPersonalAccountReady for verify.
     */
    @Test
    public void test_onRadioPersonalAccountReady() {
        mMediaBasePresenterImpl.onRadioPersonalAccountReady();
        verify(mMediaBaseView,atLeastOnce()).onRadioPersonalAccountReady();
    }


    /**
     * @brief method to test getSxmNotificationScreen for verify.
     */
    @Test
    public void test_getSxmNotificationScreen() {
        when(mMediaBaseModel.getSxmNotificationScreen()).thenReturn(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
        assertEquals(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM, mMediaBasePresenterImpl.getSxmNotificationScreen());
    }

    /**
     * @brief method to test onTuneComplete for verify.
     */
    @Test
    public void test_getSettingsActiveCategoryId() {
        when(mMediaBaseModel.getSettingsActiveCategoryId()).thenReturn(MediaConstants.SettingsCategoryId.BALANCE_FADE);
        assertEquals( MediaConstants.SettingsCategoryId.BALANCE_FADE, mMediaBasePresenterImpl.getSettingsActiveCategoryId());
    }

    /**
     * @brief method to test onTuneComplete for verify.
     */
    @Test
    public void test_setSettingsActiveCategoryId() {
        mMediaBasePresenterImpl.setSettingsActiveCategoryId(MediaConstants.SettingsCategoryId.BALANCE_FADE);
        verify(mMediaBaseModel, atLeastOnce()).setSettingsActiveCategoryId(MediaConstants.SettingsCategoryId.BALANCE_FADE);
    }

    /**
     * @brief method to test getLastAttachedDeviceType for verify.
     */
    @Test
    public void test_getLastAttachedDeviceType() {
        mMediaBasePresenterImpl.getLastAttachedDeviceType(
                Constants.SourceType.RADIO_AM);
        verify(mMediaBaseModel, atLeastOnce()).getLastAttachedDeviceType(
                Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief method to test setSxmNotificationScreen for verify.
     */
    @Test
    public void test_setSxmNotificationScreen() {
        mMediaBasePresenterImpl.setSxmNotificationScreen(
                SiriusxmConstants.Screen.NONE);
        verify(mMediaBaseModel, atLeastOnce()).setSxmNotificationScreen(
                SiriusxmConstants.Screen.NONE);
    }

    /**
     * @brief method to test requestRadioMuteState return with invalid.
     */
    @Test
    public void test_requestRadioMuteState_invalid() {
        when(mMediaBaseModel.requestRadioMuteState()).thenReturn(INVALID_POSITION);
        assertEquals(INVALID_POSITION, mMediaBasePresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test requestRadioMuteState return with zero.
     */
    @Test
    public void test_requestRadioMuteState_zero() {
        when(mMediaBaseModel.requestRadioMuteState()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mMediaBasePresenterImpl.requestRadioMuteState());
    }

    /**
     * @brief method to test getProjectionType return with one.
     */
    @Test
    public void test_getProjectionType_one() {
        when(mMediaBaseModel.getProjectionType(Constants.SourceType.NONE)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mMediaBasePresenterImpl.getProjectionType(Constants.SourceType.NONE));
    }

    /**
     * @brief method to test isLastProjectionSource return.
     */
    @Test
    public void test_isLastProjectionSource() {
        when(mMediaBaseModel.isLastProjectionSource(Constants.SourceType.NONE)).thenReturn(true);
        assertEquals(true, mMediaBasePresenterImpl.isLastProjectionSource(Constants.SourceType.NONE));
    }

    /**
     * @brief method to test getPhoneCallActiveState return.
     */
    @Test
    public void test_getPhoneCallActiveState() {
        when(mMediaBaseModel.getPhoneCallActiveState()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mMediaBasePresenterImpl.getPhoneCallActiveState());
    }

    /**
     * @brief method to test isProjection return.
     */
    @Test
    public void test_isProjection() {
        when(mMediaBaseModel.isProjection(Constants.SourceType.NONE)).thenReturn(true);
        assertEquals(true, mMediaBasePresenterImpl.isProjection(Constants.SourceType.NONE));
    }
    
    /**
     * @brief method to test getFm2Presence.
     */
    @Test
    public void test_getFm2Presence() {
        when(mMediaBaseModel.getFm2Presence()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mMediaBasePresenterImpl.getFm2Presence());
    }



    /**
     * @brief method to test isLastProjectionSourceActive return.
     */
    @Test
    public void test_isLastProjectionSourceActive() {
        when(mMediaBaseModel.isLastProjectionSourceActive()).thenReturn(true);
        assertEquals(true, mMediaBasePresenterImpl.isLastProjectionSourceActive());
    }

    /**
     * @brief Method to test change audios source.
     */
    @Test
    public void test_changeAudioSource() {
        mMediaBasePresenterImpl.changeAudioSource(Constants.SourceType.AA_PROJECTION);
        verify(mMediaBaseModel).changeAudioSource(Constants.SourceType.AA_PROJECTION);
    }

    /**
     * @brief Method to getJudgementState source.
     */
    @Test
    public void test_getJudgementState() {
        mMediaBasePresenterImpl.getJudgementState(Constants.SourceType.AA_PROJECTION);
        verify(mMediaBaseModel).getJudgementState(Constants.SourceType.AA_PROJECTION);
    }


    /**
     * @brief Method to notifyEmergencyCallStatus source.
     */
    @Test
    public void test_notifyEmergencyCallStatus() {
        mMediaBasePresenterImpl.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        verify(mMediaBaseView).notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }


    /**
     * @brief Method to notifyDabPresenceChanged source.
     */
    @Test
    public void test_notifyDabPresenceChanged() {
        mMediaBasePresenterImpl.notifyDabPresenceChanged();
        verify(mMediaBaseView).notifyDabPresenceChanged();
    }




    /**
     * @brief Method to setFavoriteBarVisibility source.
     */
    @Test
    public void test_setFavoriteBarVisibility() {
        mMediaBasePresenterImpl.setFavoriteBarVisibility(true);
        verify(mMediaBaseModel).setFavoriteBarVisibility(true);
    }

    /**
     * @brief Method to test notifyEmergencyCallStatus source null.
     */
    @Test
    public void test_notifyEmergencyCallStatus_null() throws Exception{
        mMediaBasePresenterImpl.initBasePresenter(mock(IMediaBaseView.class), null);
        mMediaBasePresenterImpl.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @brief Method to test change audios source.
     */
    @Test
    public void test_getJudgementType() {
        mMediaBasePresenterImpl.getJudgementType();
        verify(mMediaBaseModel).getJudgementType();
    }


    /**
     * @brief Method to test isProjectionSupportedSource.
     */
    @Test
    public void test_isProjectionSupportedSource() {
        when(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.USB1)).thenReturn(true);
        when(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.USB2)).thenReturn(true);
        when(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION)).thenReturn(true);
        when(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION)).thenReturn(true);
        when(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CL_PROJECTION)).thenReturn(true);
        assertTrue(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.USB1));
        assertTrue(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.USB2));
        assertTrue(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION));
        assertTrue(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION));
        assertTrue(mMediaBasePresenterImpl.isProjectionSupportedSource(Constants.SourceType.CL_PROJECTION));
    }

    /**
     * @brief method to test showEmergencyCallPopup.
     */
    @Test
    public void test_showEmergencyCallPopup() {
        mMediaBasePresenterImpl.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mMediaBaseModel, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief method to test showEmergencyCallPopup.
     */
    @Test
    public void test_showEmergencyCallPopup_else() {
        mMediaBasePresenterImpl.initBasePresenter(mock(IMediaBaseView.class), null);
        mMediaBasePresenterImpl.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief method to test getEmergencyCallStatus.
     */
    @Test
    public void test_getEmergencyCallStatus() {
        Mockito.when(mMediaBaseModel.getEmergencyCallStatus()).thenReturn(Constants.EPhoneCallStatus.STARTED);
        assertEquals(Constants.EPhoneCallStatus.STARTED, mMediaBasePresenterImpl.getEmergencyCallStatus());
    }

    /**
     * @brief method to test getEmergencyCallStatus.
     */
    @Test
    public void test_getEmergencyCallStatus_else() {
        mMediaBasePresenterImpl.initBasePresenter(mock(IMediaBaseView.class),null);
        Mockito.when(mMediaBaseModel.getEmergencyCallStatus()).thenReturn(Constants.EPhoneCallStatus.STARTED);
        assertEquals(Constants.EPhoneCallStatus.TERMINATED, mMediaBasePresenterImpl.getEmergencyCallStatus());
    }

    /**
    * @brief Method to test get top activity.
    */
    @Test
    public void test_getTopActivity() {
        Mockito.when(mMediaBaseModel.getTopActivity()).thenReturn(Constants.ScreenName.HOME);
        assertEquals(Constants.ScreenName.HOME, mMediaBasePresenterImpl.getTopActivity());
    }

    /**
     * @brief Method to test get top activity.
     */
    @Test
    public void test_getTopActivity_else() {
        mMediaBasePresenterImpl.initBasePresenter(mock(IMediaBaseView.class),null);
        assertEquals(Constants.ScreenName.HOME, mMediaBasePresenterImpl.getTopActivity());
    }

    /**
     * @brief Method to test getKeySenseMuteStatus(.
     */
    @Test
    public void test_getKeySenseMuteStatus() throws Exception {
        mMediaBasePresenterImpl.getKeySenseMuteStatus();
        assertNotNull(mMediaBasePresenterImpl.getKeySenseMuteStatus());
    }

    /**
     * @brief Method to test isAlexaLinked().
     */
    @Test
    public void test_isAlexaLinked() {
        when(mMediaBasePresenterImpl.isAlexaLinked()).thenReturn(true);
        assertTrue(mMediaBasePresenterImpl.isAlexaLinked());
    }

    /**
     * @brief Method to test onNotifyAuthStateChange
     */
    @Test
    public void test_onNotifyAuthStateChange() throws Exception {
        mMediaBasePresenterImpl.onNotifyAuthStateChange(true);
    }

    /**
     * @brief Method to test onNotifyAlexaPresenceChange.
     */
    @Test
    public void test_onNotifyAlexaPresenceChange() throws Exception {
        mMediaBasePresenterImpl.onNotifyAlexaPresenceChange(1);
    }

    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField = mMediaBasePresenterImpl.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mMediaBasePresenterImpl,field);
    }


}
