/**
 * @file      RadioAudioManagerAutoTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeManager.class,RadioAudioManager.class,
        LogUtility.class,
        IVehiclePowerServiceListener.Stub.class
})
public class RadioAudioManagerAutoTest {

    /**
     * Constant value to denote the field FIELD_HARD_KEY.
     */
    public static final String FIELD_TA_START = "mTaStart";

    /**
     * Member variable for keeping the instance of AudioManagerRegisterCallback.
     */
    @Mock
    RadioAudioManager.IAudioManagerRegisterCallback mAudioManagerRegisterCallback;

    /**
     * Member variable for keeping the instance of RadioMuteStateListener.
     */
    @Mock
    AudioModeManager.OnEntertainmentMuteStateListener mRadioMuteStateListener;

    /**
     * Member variable for keeping the instance of ResultIgnoringVolumeChangeCallback.
     */
    @Mock
    AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback;

    /**
     * Member variable for keeping the instance of TaActionListener.
     */
    @Mock
    AudioModeManager.OnTAActionListener mTaActionListener;

    /**
     * Member variable for keeping the instance of LastAudioCallback.
     */
    @Mock
    AudioModeManager.Callback<Integer> mLastAudioCallback;

    /**
     * Member variable for keeping the instance of RadioAudioManager.
     */
    RadioAudioManager radioAudioManager;

    /**
     * Member variable for keeping the instance of IBinder.
     */
    @Mock
    IBinder mIBinder;

    /**
     * Member variable for keeping the instance of AudioModeManager.
     */
    @Mock
    AudioModeManager mAudioModeManager;

    /**
     * Member variable for keeping the instance of Throwable.
     */
    @Mock
    Throwable throwable;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    RadioCommonInfo radioCommonInfo;

    /**
     * Member variable for keeping the value for LogUtility
     */
    LogUtility mLogUtility;


    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        radioAudioManager = RadioAudioManager.getRadioAudioManagerInstance();
        Whitebox.setInternalState(radioAudioManager, "mAudioModeManager", mAudioModeManager);
    }

    /**
     * @brief Method to test GetRadioAudioManagerInstance.
     */
    @Test
    public void testGetRadioAudioManagerInstance() throws Exception {

        RadioAudioManager result = RadioAudioManager.getRadioAudioManagerInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test BindExtService.
     */
    @Test
    public void testBindExtService() throws Exception {
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManager);
        Whitebox.setInternalState(radioAudioManager, "mAudioManagerRegisterCallback", mAudioManagerRegisterCallback);
        radioAudioManager.bindExtService(mIBinder);
    }

    /**
     * @brief Method to test BindExtService null.
     */
    @Test
    public void testBindExtService_null() throws Exception {
        when(AudioModeManager.getInstance()).thenReturn(null);
        radioAudioManager.bindExtService(null);
    }

    /**
     * @brief Method to test unregisterEvents.
     */
    @Test
    public void testunregisterEvents() throws Exception {
        radioAudioManager.unregisterEvents();
    }

    /**
     * @brief Method to test unregisterEvents for audio maneger null.
     */
    @Test
    public void testunregisterEvents_null() throws Exception {
        Field stepExprField = radioAudioManager.getClass().getDeclaredField("mAudioModeManager");
        FieldSetter.setField(radioAudioManager, stepExprField, null);
        radioAudioManager.unregisterEvents();
    }

    /**
     * @brief Method to test RequestRadioMuteState.
     */
    @Test
    public void testRequestRadioMuteState() throws Exception {
        int result = radioAudioManager.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestRadioMuteState.
     */
    @Test
    public void testRequestRadioMuteState_1() throws Exception {
        when(radioCommonInfo.getMuteState()).thenReturn(1);
        int result = radioAudioManager.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestRadioMuteState.
     */
    @Test
    public void testStoreAnnouncements() throws Exception {
        when(radioCommonInfo.getMuteState()).thenReturn(1);
        int result = radioAudioManager.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test ChangeRadioMute.
     */
    @Test
    public void testChangeRadioMute() throws Exception {
        radioAudioManager.changeRadioMute(0);
    }

    /**
     * @brief Method to test PlayConfirmationTone.
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        radioAudioManager.playConfirmationTone(0);
    }

    /**
     * @brief Method to test PlayAlert.
     */
    @Test
    public void testPlayAlert() throws Exception {
        radioAudioManager.playAlert(0);
    }

    /**
     * @brief Method to test DisableVolumeChange.
     */
    @Test
    public void testDisableVolumeChange() throws Exception {
        radioAudioManager.disableVolumeChange();
    }

    /**
     * @brief Method to test EnableVolumeChange.
     */
    @Test
    public void testEnableVolumeChange() throws Exception {
        radioAudioManager.enableVolumeChange();
    }

    /**
     * @brief Method to test RequestIgnoringVolumeChange.
     */
    @Test
    public void testRequestIgnoringVolumeChange() throws Exception {
        radioAudioManager.requestIgnoringVolumeChange(0, null);
    }

    /**
     * @brief Method to test RequestTaStart.
     */

    @Test
    public void testRequestTaStart() throws Exception {
        radioAudioManager.requestTaStart(0);
    }

    /**
     * @brief Method to test RequestTaEnd.
     */
    @Test
    public void testRequestTaEnd() throws Exception {
        radioAudioManager.requestTaEnd(0);
    }

    /**
     * @brief Method to test TaStartAction.
     */
    @Test
    public void testTaStartAction() throws Exception {
        radioAudioManager.taStartAction();
    }

    /**
     * @brief Method to test TaEndAction.
     */
    @Test
    public void testTaEndAction() throws Exception {
        radioAudioManager.taEndAction();
    }

    /**
     * @brief Method to test isAnnouncementOngoing valid case.
     */
    @Test
    public void test_isAnnouncementOngoing_true() {
        Whitebox.setInternalState(radioAudioManager, FIELD_TA_START, Boolean.TRUE);
        when(radioCommonInfo.getAnnouncementPlayStatus()).thenReturn(AudioModeManager.ACTION_START);
        when(radioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        radioAudioManager.isAnnouncementOngoing();
    }

    /**
     * @brief Method to test isAnnouncementOngoing invalid case.
     */
    @Test
    public void test_isAnnouncementOngoing_false() {
        Whitebox.setInternalState(radioAudioManager, FIELD_TA_START, Boolean.FALSE);
        when(radioCommonInfo.getAnnouncementPlayStatus()).thenReturn(AudioModeManager.ACTION_STOP);
        when(radioCommonInfo.getAnnouncementStatus()).thenReturn(false);
        radioAudioManager.isAnnouncementOngoing();
    }
}

