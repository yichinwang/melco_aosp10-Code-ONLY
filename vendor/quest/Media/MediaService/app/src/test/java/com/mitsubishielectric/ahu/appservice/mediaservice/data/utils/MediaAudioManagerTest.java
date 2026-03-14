/**
 * @file        MediaAudioManagerTest.java
 * @brief       This file contains the Junit test cases for MediaAudioManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.ProjectionManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.internal.verification.VerificationModeFactory;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import javassist.bytecode.stackmap.BasicBlock;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Class contains the JUnit test cases for MediaAudioManager class.
 * All the test cases for methods in the MediaAudioManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, EISState.class, DeviceData.class,
        ICpuComServiceListener.Stub.class, AuxManager.class, MediaServiceManager.class,
        IDeviceManagerService.class, AudioModeManager.OnAudioSourceStateListener.class,
        AudioModeManager.AudioSourceStateInfo.class, MediaUtils.class, ExtSrvManager.class, AudioModeManager.class})
@Config(manifest = Config.NONE)
public class MediaAudioManagerTest {

    /**
     * Variable to store the object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of OnAudioSourceStateListener.
     */

    private AudioModeManager.OnAudioSourceStateListener mOnAudioSourceStateListener;

    /**
     * Variable for keeping audio focus change listener
     */
    @Mock
    private MediaAudioManager.IAudioFocusChangeListener mAudioFocusChangeListener;

    /**
     * Variable for keeping audio focus change listener
     */
    @Mock
    private MediaUtils mMediaUtils;

    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of PowerMockRule.
     */
    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Variable to store the object of MediaAudioManager.
     */
    private MediaAudioManager mMediaAudioManager;

    /**
     * Member variable for keeping the instance of AudioManager.
     */
    @Mock
    private AudioManager mAudioManager;

    /**
     * Variable to store the object of AudioSourceStateInfo.
     */
    private AudioModeManager.AudioSourceStateInfo mAudioSourceStateInfo;

    /**
     * Variable to store the object of Bundle.
     */
    private Bundle mBundle;

    /**
     * Variable to store the object of Bundle.
     */
    @Mock
    private ExtSrvManager mExtSrvManager;

    /**
     * Variable for keeping audio mode manager instance
     */

    private AudioModeManager mAudioModeManager;

    /**
     * Variable for keeping audio mode manager instance
     */
    @Mock
    private Handler mHandler;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MediaAudioManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaAudioManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaAudioManager, value);
    }

    /**
     * @brief Method to test variable init
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaUtils.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        mMediaAudioManager = MediaAudioManager.getInstance();
        PowerMockito.mockStatic(AudioModeManager.class);
        mAudioModeManager = mock(AudioModeManager.class);
        Whitebox.setInternalState(mMediaAudioManager, "mAudioFocusChangeListener", mAudioFocusChangeListener);
        mOnAudioSourceStateListener = Whitebox.getInternalState(mMediaAudioManager, "mOnAudioSourceStateListener");
    }

    /**
     * @breif Method to test init method.
     */
    @Test
    public void test_Init() throws Exception {
        mMediaAudioManager.init(mContext, mAudioFocusChangeListener);
    }

    /**
     * @breif Method to test init else method.
     */
    @Test
    public void test_Init_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mMediaAudioManager.init(mContext, mAudioFocusChangeListener);
    }

    /**
     * @breif Method to test init else method.
     */
    @Test
    public void test_onAudioSourceStateChanged() throws Exception {
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager.AudioSourceStateInfo.class);
        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfoList = new ArrayList<>();
        audioSourceStateInfoList.clear();
        Whitebox.setInternalState(mMediaAudioManager, "mIsCallActive", true);
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo1 = new AudioModeManager.AudioSourceStateInfo();
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo2 = new AudioModeManager.AudioSourceStateInfo();
        audioSourceStateInfo1.priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        audioSourceStateInfo2.priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
        audioSourceStateInfoList.add(audioSourceStateInfo1);
        audioSourceStateInfoList.add(audioSourceStateInfo2);
        audioSourceStateInfoList.add(audioSourceStateInfo);
        mOnAudioSourceStateListener.onAudioSourceStateChanged(audioSourceStateInfoList);
    }

    /**
     * @breif Method to test switchAudioFocus .
     */
    @Test
    public void test_switchAudioFocus() throws Exception {
        mMediaAudioManager.switchAudioFocus(Constants.ServiceType.USB_MSC2);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.switchAudioFocus(Constants.ServiceType.USB_MSC2);
        setPrivateField("mAudioModeManager", null);
        mMediaAudioManager.switchAudioFocus(Constants.ServiceType.USB_MSC2);
    }

    /**
     * @breif method to set source switch identifier
     */
    @Test
    public void test_setForceSourceSwitch() throws Exception {

        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.setForceSourceSwitch(Constants.CONST_TRUE);
    }

    /**
     * @breif method to set source switch identifier
     */
    @Test
    public void test_isForceSourceSwitch() throws Exception {
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.isForceSourceSwitch();
    }

    /**
     * @breif Method to test switchAudioFocus .
     */
    @Test
    public void test_requestIgnoringVolumeChange() throws Exception {
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestIgnoringVolumeChange(1, 1);
    }

    /**
     * @breif Method to test getAudioAttributes .
     */
    @Test
    public void test_getAudioAttributes() throws Exception {
        mMediaAudioManager.getAudioAttributes(Constants.ServiceType.USB_MSC2);
        AudioAttributes audioAttributes = mock(AudioAttributes.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        when(mAudioModeManager.getAudioAttributes(anyInt())).thenReturn(audioAttributes);
        assertEquals(audioAttributes, mMediaAudioManager.getAudioAttributes(Constants.ServiceType.USB_MSC2));
        setPrivateField("mAudioModeManager", null);
        mMediaAudioManager.getAudioAttributes(Constants.ServiceType.USB_MSC2);
    }

    /**
     * @breif Method to test requestChangeAudioSetting .
     */
    @Test
    public void test_requestChangeAudioSetting() throws Exception {

        mMediaAudioManager.requestChangeAudioSetting(1, 1, null);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        MediaAudioManager.IAudioManagerSettingsCallback callback = mock(MediaAudioManager.IAudioManagerSettingsCallback.class);
        mMediaAudioManager.requestChangeAudioSetting(1, 1, callback);
    }

    /**
     * @breif Method to test setChangeVolumeSetting .
     */
    @Test
    public void test_setChangeVolumeSetting() throws Exception {
        mMediaAudioManager.setChangeVolumeSetting(1, 1);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.setChangeVolumeSetting(1, 1);
        setPrivateField("mAudioModeManager", null);
        mMediaAudioManager.setChangeVolumeSetting(1, 1);
    }

    /**
     * @breif Method to test playConfirmationTone .
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        setPrivateField("mAudioManager", mAudioManager);
        mMediaAudioManager.playConfirmationTone(1);
        mMediaAudioManager.playConfirmationTone(2);
        setPrivateField("mAudioManager", null);
        mMediaAudioManager.playConfirmationTone(1);
    }

    /**
     * @breif Method to test requestChangeMuteState .
     */
    @Test
    public void test_requestChangeMuteState() throws Exception {
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestChangeMuteState(1);
        setPrivateField("mAudioModeManager", null);
        mMediaAudioManager.requestChangeMuteState(1);
    }

    /**
     * @breif Method to test requestVolume .
     */
    @Test
    public void test_requestVolume() throws Exception {
        AudioModeManager.Callback<AudioModeManager.VolumeInfo> volumeAdjustmentListener = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestVolume(volumeAdjustmentListener);
    }

    /**
     * @breif Method to test requestSurroundSoundAvailableListener .
     */
    @Test
    public void test_requestSurroundSoundAvailableListener() throws Exception {
        AudioModeManager.Callback<Integer> settingsCallback = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestSurroundSoundAvailableListener(settingsCallback);
    }

    /**
     * @breif Method to test registerVolumeChangeLister .
     */
    @Test
    public void test_registerSurroundSoundAvailableListener() throws Exception {
        AudioModeManager.Callback<Integer> settingsCallback = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.registerSurroundSoundAvailableListener(settingsCallback);
    }

    /**
     * @breif Method to test unregisterVolumeChangeLister .
     */
    @Test
    public void test_unRegisterSurroundSoundAvailableListener() throws Exception {
        AudioModeManager.Callback<Integer> settingsCallback = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.unRegisterSurroundSoundAvailableListener(settingsCallback);
    }

    /**
     * @breif Method to test requestAudioSetting .
     */
    @Test
    public void test_requestAudioSetting() throws Exception {
        AudioModeManager.Callback<AudioModeManager.AudioSettings> audioSettingsCallback = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestAudioSetting(audioSettingsCallback);
    }

    /**
     * @breif Method to test registerVolumeChangeLister .
     */
    @Test
    public void test_registerVolumeChangeLister() throws Exception {
        AudioModeManager.OnVolumeStateListener volumeStateListener = mock(AudioModeManager.OnVolumeStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.registerVolumeChangeLister(volumeStateListener);
    }

    /**
     * @breif Method to test unregisterVolumeChangeLister .
     */
    @Test
    public void test_unregisterVolumeChangeLister() throws Exception {
        AudioModeManager.OnVolumeStateListener volumeStateListener = mock(AudioModeManager.OnVolumeStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.unregisterVolumeChangeLister(volumeStateListener);
    }

    /**
     * @breif Method to test registerMuteStateChangeListener .
     */
    @Test
    public void test_registerMuteStateChangeListener() throws Exception {
        AudioModeManager.OnEntertainmentMuteStateListener muteStateListener = mock(AudioModeManager.OnEntertainmentMuteStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.registerMuteStateChangeListener(muteStateListener);
    }

    /**
     * @breif Method to test unregisterMuteStateChangeListener .
     */
    @Test
    public void test_unregisterMuteStateChangeListener() throws Exception {
        AudioModeManager.OnEntertainmentMuteStateListener muteStateListener = mock(AudioModeManager.OnEntertainmentMuteStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.unregisterMuteStateChangeListener(muteStateListener);
    }

    /**
     * @breif Method to test registerOnAudioSourceStateListener .
     */
    @Test
    public void test_registerOnAudioSourceStateListener() throws Exception {
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.registerOnAudioSourceStateListener();
    }

    /**
     * @breif Method to test unregisterOnAudioSourceStateListener .
     */
    @Test
    public void test_unregisterOnAudioSourceStateListener() throws Exception {
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.unregisterOnAudioSourceStateListener();
    }

    /**
     * @breif Method to test registerVolumeExtendedStateLister .
     */
    @Test
    public void test_registerVolumeExtendedStateLister() throws Exception {
        AudioModeManager.OnVolumeExtendedStateListener
                volumeExtendedStateListener = mock(AudioModeManager.OnVolumeExtendedStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.registerVolumeExtendedStateLister(volumeExtendedStateListener);
    }

    /**
     * @breif Method to test unRegisterVolumeExtendedStateLister .
     */
    @Test
    public void test_unRegisterVolumeExtendedStateLister() throws Exception {
        AudioModeManager.OnVolumeExtendedStateListener
                volumeExtendedStateListener = mock(AudioModeManager.OnVolumeExtendedStateListener.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.unregisterVolumeExtendedStateLister(volumeExtendedStateListener);
    }

    /**
     * @breif Method to test requestLastAudio .
     */
    @Test
    public void test_requestLastAudio() throws Exception {
        AudioModeManager.Callback<Integer> lastAudioListener = mock(AudioModeManager.Callback.class);
        setPrivateField("mAudioModeManager", mAudioModeManager);
        mMediaAudioManager.requestLastAudio(lastAudioListener);
    }

    /**
     * @breif Method to test convertToAudioSourceId .
     */
    @Test
    public void test_convertToAudioSourceId() throws Exception {
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_MSC1));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_MSC2));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.IPOD1));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.IPOD2));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_MTP1));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_MTP2));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.BTA));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.AUX));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.AM));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.FM));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.SIRIUSXM));
        assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.DAB));
        assertEquals(Constants.INVALID_VALUE,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_PROJECTION1));
        assertEquals(Constants.INVALID_VALUE,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.USB_PROJECTION2));
        assertEquals(Constants.INVALID_VALUE,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.CP_PROJ_SRV));
        assertEquals(Constants.INVALID_VALUE,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.AA_PROJ_SRV));
        assertEquals(Constants.INVALID_VALUE,
                mMediaAudioManager.convertToAudioSourceId(Constants.ServiceType.CP_PROJ_SRV));
    }

    /**
     * @breif Method to test convertToService .
     */
    @Test
    public void test_convertToService() throws Exception {
        for (int i = 0; i < 21; i++) {
            mMediaAudioManager.convertToService(i);
        }
        mMediaAudioManager.convertToService(56);
        mMediaAudioManager.convertToService(115);
    }

    /**
     * @breif Method to test onRequestEntertainmentAction .
     */
    @Test
    public void test_onRequestEntertainmentAction() throws Exception {
        setPrivateField("mAudioFocusChangeListener", mAudioFocusChangeListener);
        Object mEntertainmentActionListener = getField("mEntertainmentActionListener");
        AudioModeManager.ReasonInfo reasonInfo = mock(AudioModeManager.ReasonInfo.class);
        Method privateMethod = mEntertainmentActionListener.getClass().getDeclaredMethod("onRequestEntertainmentAction", int.class, int.class, AudioModeManager.ReasonInfo.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mEntertainmentActionListener, 1, 1, reasonInfo);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(String fieldName) throws NoSuchFieldException, IllegalAccessException {
        return getField(mMediaAudioManager, fieldName);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @param object : object.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(Object object, String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    /**
     * @breif method to set isPhoneCallActive
     */
    @Test
    public void test_isPhoneCallActive() throws Exception {
        mMediaAudioManager.isPhoneCallActive();
        assertEquals(false, mMediaAudioManager.isPhoneCallActive());
    }

    /**
     * @breif method to set setBinder
     */
    @Test
    public void test_setBinder() throws Exception {
        IBinder binder = mock(IBinder.class);
        setPrivateField("mHandler", mHandler);
        mMediaAudioManager.setBinder(null);
        setPrivateField("mHandler", null);
        mMediaAudioManager.setBinder(null);
        setPrivateField("mHandler", mHandler);
        mMediaAudioManager.setBinder(binder);
    }
}