/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;


import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Matchers.notNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.when;

import android.media.AudioAttributes;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSettingsCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSourceStateInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIgnoringVolumeChangeCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeNotificationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEndPointNotificationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.MockParcel;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.PausableThreadPoolExecutor;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AudioModeManager.class, IAudioModeService.Stub.class, AudioModeManager
        .AudioSourceStateInfo.class, IAudioModeServiceAudioSourceStateInfoCallback.class,
        IAudioModeServiceIgnoringVolumeChangeCallback.class, DLog.class})
public class AudioModeManagerTest {

    private int callNumber = 0;

    private IAudioModeService mIAudioModeService = null;

    private AudioModeManager mInstance = null;

    private IAudioModeServiceIntegerCallback.Stub mIAMSMuteStateChangeListener = null;
    private IAudioModeServiceVolumeNotificationCallback.Stub mIAMSOnVolumeStateListener = null;
    private IAudioModeServiceIntegerCallback.Stub mIAMSRingtoneMuteStateChangeListener = null;
    private IAudioModeServiceEndPointNotificationCallback.Stub
            mIAudioModeServiceEndPointNotificationListener = null;

    @Before
    public void init() throws RemoteException {
        callNumber = 0;
        IBinder iBinderMock = mock(IBinder.class);

        mIAudioModeService = mock(IAudioModeService.class);

        mockStatic(IAudioModeService.Stub.class);
        Mockito.when(IAudioModeService.Stub.asInterface(iBinderMock)).thenReturn(
                mIAudioModeService);


        doAnswer((InvocationOnMock invocation) -> {
            mIAMSMuteStateChangeListener =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            return null;
        }).when(mIAudioModeService).registerOnEntertainmentMuteStateChangeCallback(
                notNull(IAudioModeServiceIntegerCallback.class));

        doAnswer((InvocationOnMock invocation) -> {
            mIAMSOnVolumeStateListener =
                    (IAudioModeServiceVolumeNotificationCallback.Stub) invocation.getArguments()[0];
            return null;
        }).when(mIAudioModeService).registerOnVolumeChangeListenerCallback(
                notNull(IAudioModeServiceVolumeNotificationCallback.class));

        doAnswer((InvocationOnMock invocation) -> {
            mIAMSRingtoneMuteStateChangeListener =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            return null;
        }).when(mIAudioModeService).registerOnRingtoneMuteStateListenerCallback(
                notNull(IAudioModeServiceIntegerCallback.class));

        doAnswer((InvocationOnMock invocation) -> {
            mIAudioModeServiceEndPointNotificationListener =
                    (IAudioModeServiceEndPointNotificationCallback.Stub) invocation.getArguments()[0];
            return null;
        }).when(mIAudioModeService).registerOnAudioModeServiceEndPointNotificationCallback(
                notNull(IAudioModeServiceEndPointNotificationCallback.class));

        AudioModeManager.setBinder(iBinderMock);
        mInstance = spy(AudioModeManager.getInstance());
    }

    private void stubMuteServiceCallback() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            mIAMSMuteStateChangeListener.onSuccess((Integer) invocation.getArguments()[0]);
            return null;
        }).when(mIAudioModeService).requestChangeEntertainmentMute(anyInt());
    }

    private void stubRingtoneMuteServiceCallback() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            mIAMSRingtoneMuteStateChangeListener.onSuccess(
                    Integer.parseInt(invocation.getArguments()[0].toString()));
            return null;
        }).when(mIAudioModeService).requestChangeRingtoneMute(anyInt());
    }

    private void switchGen5Features(Object obj, int isActive) {
        Whitebox.setInternalState(obj,"mGen5FeaturesStatus", isActive);
    }

    @Test
    public void MRL_551_UT_001_test_requestChangeEntertainmentMuteOff() throws RemoteException {
        stubMuteServiceCallback();
        mInstance.registerOnEntertainmentMuteStateChangeListener(
                (int muteState) -> assertEquals(AudioModeManager.MUTE_OFF, muteState));
        mInstance.requestChangeEntertainmentMute(AudioModeManager.MUTE_OFF);
    }

    @Test
    public void MRL_551_UT_002_test_requestChangeEntertainmentMuteOn() throws RemoteException {
        stubMuteServiceCallback();
        mInstance.registerOnEntertainmentMuteStateChangeListener(
                (int muteState) -> assertEquals(AudioModeManager.MUTE_ON, muteState));
        mInstance.requestChangeEntertainmentMute(AudioModeManager.MUTE_ON);
    }

    @Test
    public void MRL_551_UT_003_test_unregisterOnEntertainmentMuteStateChangeListener()
            throws RemoteException {
        stubMuteServiceCallback();

        AudioModeManager.OnEntertainmentMuteStateListener l = (int muteState) -> fail(
                TestConstants.FAIL_MESSAGE);
        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
        mInstance.unregisterOnEntertainmentMuteStateChangeListener(l);
        mInstance.requestChangeEntertainmentMute(AudioModeManager.MUTE_ON);
    }

    private void stubMuteStateCallbackOnSuccessMuteOff() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAMSMuteStateCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAMSMuteStateCallback.onSuccess(AudioModeManager.MUTE_OFF);
            return null;
        }).when(mIAudioModeService).requestMuteState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));
    }

    @Test
    public void MRL_551_UT_004_test_requestEntertainmentMuteState() throws RemoteException {
        stubMuteStateCallbackOnSuccessMuteOff();
        mInstance.requestEntertainmentMuteState((Throwable e, Integer value) -> {
            assertNull(e);
            assertEquals(AudioModeManager.MUTE_OFF, (int) value);
        });
    }

    @Test
    public void MRL_551_UT_005_test_requestEntertainmentMuteStateException()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAMSMuteStateCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAMSMuteStateCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestMuteState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        mInstance.requestEntertainmentMuteState((Throwable e, Integer value) -> {
            assertNotNull(e);
            assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
        });
    }

    @Test
    public void MRL_551_UT_006_test_notifyOnRegisterMuteState() throws RemoteException {
        stubMuteServiceCallback();
        stubMuteStateCallbackOnSuccessMuteOff();

        AudioModeManager.OnEntertainmentMuteStateListener l = spy(
                new AudioModeManager.OnEntertainmentMuteStateListener() {
                    @Override
                    public void onEntertainmentMuteStateChanged(int muteState) {
                        assertEquals(AudioModeManager.MUTE_OFF, muteState);
                    }
                });
        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
        verify(l, times(1)).onEntertainmentMuteStateChanged(anyInt());
    }

    @Test
    public void MRL_386_UT_001_test_requestChangeVolume() throws RemoteException {
        mInstance.registerOnVolumeChangeListener(
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(0x01, volumeLevel);
                    assert changedByUser;
                });
        doAnswer((InvocationOnMock invocation) -> {
            int volumeGroup = Integer.parseInt(invocation.getArguments()[0].toString());
            int volumeLevel = Integer.parseInt(invocation.getArguments()[1].toString());
            mIAMSOnVolumeStateListener.onSuccess(volumeGroup, volumeLevel, 0, 0);
            return null;
        }).when(mIAudioModeService).requestChangeVolume(anyInt(), anyInt());
        mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
        verify(mIAudioModeService).requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                0x01);
    }

    @Test
    public void MRL_386_UT_001_test_requestChangeVolumeException() throws RemoteException {
        mInstance.registerOnVolumeChangeListener(
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(0x01, volumeLevel);
                    assert changedByUser;
                });
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestChangeVolume(anyInt(), anyInt());
        mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
        verify(mIAudioModeService).requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                0x01);
    }

    @Test
    public void MRL_386_UT_002_test_unregisterOnVolumeChangeListener() throws RemoteException {
        AudioModeManager.OnVolumeStateListener l =
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };
        mInstance.registerOnVolumeChangeListener(l);
        mInstance.unregisterOnVolumeChangeListener(l);

        doAnswer((InvocationOnMock invocation) -> {
            int volumeGroup = Integer.parseInt(invocation.getArguments()[0].toString());
            int volumeLevel = Integer.parseInt(invocation.getArguments()[1].toString());
            mIAMSOnVolumeStateListener.onSuccess(volumeGroup, volumeLevel, 0, 0);
            return null;
        }).when(mIAudioModeService).requestChangeVolume(anyInt(), anyInt());
        mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_386_UT_003_test_requestChangeVolumeException() {
        mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, -0x01);
    }

    private AudioModeManager.VolumeInfo mVolumeInfo = new AudioModeManager.VolumeInfo();

    @Test
    public void MRL_386_UT_004_test_requestVolume() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceVolumeInfoCallback.Stub iAMSMuteStateCallback =
                    (IAudioModeServiceVolumeInfoCallback.Stub) invocation.getArguments()[0];
            iAMSMuteStateCallback.onSuccess(mVolumeInfo);
            return null;
        }).when(mIAudioModeService).requestVolume(
                notNull(IAudioModeServiceVolumeInfoCallback.Stub.class));
        mInstance.requestVolume((Throwable e, AudioModeManager.VolumeInfo value) -> {
            assertNull(e);
            assert value == mVolumeInfo;
        });
    }

    @Test
    public void MRL_386_UT_005_test_requestVolumeException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceVolumeInfoCallback.Stub iAMSMuteStateCallback =
                    (IAudioModeServiceVolumeInfoCallback.Stub) invocation.getArguments()[0];
            iAMSMuteStateCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestVolume(
                notNull(IAudioModeServiceVolumeInfoCallback.Stub.class));
        mInstance.requestVolume((Throwable e, AudioModeManager.VolumeInfo value) -> {
            assertNotNull(e);
            assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
        });
    }

    @Test
    public void MRL_386_UT_006_test_requestVolumeException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestVolume(
                notNull(IAudioModeServiceVolumeInfoCallback.Stub.class));
        mInstance.requestVolume((Throwable e, AudioModeManager.VolumeInfo value) -> {
            assertNotNull(e);
            assertEquals(null, e.getMessage());
        });
    }

    @Test
    public void MRL_385_UT_001_test_getAudioAttributes() {
        final int TOTAL_AUDIO_SOURCE_ID_COUNT = 107;
        int[] entertainmentCases = {
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_OWNERSMANUAL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA
        };

        int[] naviCases = {
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS
        };

        int[] tel8KCases = {AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB};

        int[] tel16KCases = {
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL
        };

        int[] tel24KCases = {
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME,
        };

        int[] alternateCases = {
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR
        };

        int[] exceptionCases = new int[TOTAL_AUDIO_SOURCE_ID_COUNT];
        Arrays.fill(exceptionCases, 0);

        int[] unexpectedCases = {
                TestConstants.ILLEGAL_VALUE_1,
                TestConstants.ILLEGAL_VALUE_2,
                TestConstants.ILLEGAL_VALUE_3,
                TestConstants.ILLEGAL_VALUE_4,
                TestConstants.ILLEGAL_VALUE_5,
        };

        // Testing ENTERTAINMENT cases
        final String addr = "addr=";
        AudioAttributes.Builder builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .addTag(addr + AudioModeManager.ENTERTAINMENT)
                .setUsage(AudioAttributes.USAGE_MEDIA);
        AudioAttributes audioAttributesExpected = builder.build();
        assertArrayOfCases(entertainmentCases, audioAttributesExpected, exceptionCases);

        // Testing NAVI cases
        builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .addTag(addr + AudioModeManager.NAVI)
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
        audioAttributesExpected = builder.build();
        assertArrayOfCases(naviCases, audioAttributesExpected, exceptionCases);

        // Testing TEL_16K cases
        builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .addTag(addr + AudioModeManager.TEL_16)
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION);
        audioAttributesExpected = builder.build();
        assertArrayOfCases(tel16KCases, audioAttributesExpected, exceptionCases);

        // Testing TEL_8K cases
        builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .addTag(addr + AudioModeManager.TEL_8)
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION);
        audioAttributesExpected = builder.build();
        assertArrayOfCases(tel8KCases, audioAttributesExpected, exceptionCases);

        // Testing TEL_24K cases
        builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .addTag(addr + AudioModeManager.TEL_24)
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION);
        audioAttributesExpected = builder.build();
        assertArrayOfCases(tel24KCases, audioAttributesExpected, exceptionCases);

        // Testing ALTERNATE cases
        builder = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .addTag(addr + AudioModeManager.ALTERNATE)
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY);
        audioAttributesExpected = builder.build();
        assertArrayOfCases(alternateCases, audioAttributesExpected, exceptionCases);

        // Testing others cases
        for (int oneCase : exceptionCases) {
            try {
                AudioModeManager.getInstance().getAudioAttributes(oneCase);
            } catch (IllegalArgumentException e) {
                assertEquals(e.getMessage(), "Unknown AudioSourceId");
            }
        }

        for (int oneCase : unexpectedCases) {
            try {
                AudioModeManager.getInstance().getAudioAttributes(oneCase);
            } catch (IllegalArgumentException e) {
                assertEquals(e.getMessage(), "Unknown AudioSourceId");
            }
        }
    }

    private void assertArrayOfCases(int[] cases, AudioAttributes audioAttributesExpected,
            int[] nullCases) {
        AudioAttributes audioAttributesTested;
        for (int oneCase : cases) {
            audioAttributesTested = mInstance.getAudioAttributes(oneCase);
            assertEquals(audioAttributesExpected, audioAttributesTested);
            nullCases[oneCase] = 1;
        }
    }

    @Test
    public void MRL_385_UT_002_test_getAudioAttributes_eAVB_USB() {
        final String addr = "addr=";
        final String ECALL_TBM_SKT_NAME = "skt_name=eavb_out_1";
        final String ECALL_TBM_USB_NAME = "card=31;device=0;";

        //eAVB case
        AudioAttributes.Builder builder = new AudioAttributes.Builder()
                .addTag(addr + ECALL_TBM_SKT_NAME);
        AudioAttributes audioAttributesExpected = builder.build();
        Assert.assertEquals(audioAttributesExpected, mInstance.getAudioAttributes(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL_TBM_EAVB));

        // Usb case
        builder = new AudioAttributes.Builder()
                .addTag(addr + ECALL_TBM_USB_NAME);
        audioAttributesExpected = builder.build();
        Assert.assertEquals(audioAttributesExpected, mInstance.getAudioAttributes(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL_TBM_USB));
    }

    @Test
    public void MRL_2163_UT_002_test_playAlert() {
        mInstance.playAlert(AudioModeManager.ALERT_TYPE_1);
    }

    @Test
    public void MRL_2163_UT_003_test_playConfirmationTone() {
        mInstance.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
    }

    @Test
    public void MRL_2163_UT_004_test_requestAudioSettings() throws RemoteException {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceAudioSettingsCallback.Stub iAMServiceAudioSettingsCallback =
                    (IAudioModeServiceAudioSettingsCallback.Stub) invocation.getArguments()[0];
            iAMServiceAudioSettingsCallback.onSuccess(audioSettings);
            return null;
        }).when(mIAudioModeService).requestAudioSetting(
                notNull(IAudioModeServiceAudioSettingsCallback.Stub.class));

        mInstance.requestAudioSetting((Throwable e, AudioModeManager.AudioSettings value) -> {
            assertNull(e);
            assert value == audioSettings;
        });
    }

    @Test
    public void MRL_380_UT_001_test_requestSourceChangeStart() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
    }

    @Test
    public void MRL_6847_UT_001_test_multiplyRequestSourceChangeStart() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            ++callNumber;

            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;

            // Simulate that AudioModeService wasn't answer when a new request comes
            // AudioModeManager makes request 1
            // AudioModeManager makes request 2
            // AudioModeService makes answer to request 1
            // AudioModeService makes answer to request 2
            if (callNumber == 2) {
                iOnEntertainmentActionListenerCallback.unregisterEntertainmentRequest(
                        (String) invocation.getArguments()[2]);
            } else if (callNumber != 1) {
                iOnEntertainmentActionListenerCallback.dispatchAction(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                        (String) invocation.getArguments()[2],
                        AudioModeManager.ACTION_START, reasonInfo
                );
            }

            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        AudioModeManager.OnEntertainmentActionListener l = (audioSourceId, action, reasonInfo) -> {
            switch (callNumber) {
                case 1:
                case 2:
                case 3:
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                    break;
                default:
                    fail("Should be called");
            }
        };

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, l);
        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, l);
        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, l);
        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3, l);
    }

    @Test
    public void MRL_380_UT_001_test_requestSourceChangeStartException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
    }

    @Test
    public void MRL_380_UT_002_test_requestSourceChangeStart() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                    "",
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
    }

    @Test
    public void MRL_28054_UT_001_test_requestSourceChangeStart_invalidID() throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MAX_VALUE;
        mInstance.requestSourceChangeStart(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
        verify(mIAudioModeService, times(0)).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());
    }

    @Test
    public void MRL_380_UT_003_test_requestTAStart() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceTACallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceTACallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestTASourceChangeStart(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());

        AudioModeManager.OnTAActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
            assertEquals(action, AudioModeManager.ACTION_START);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };

        mInstance.requestTAStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);

        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceTACallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceTACallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestTASourceChangeEnd(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());

        mInstance.requestTAEnd(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);
    }

    @Test
    public void MRL_380_UT_003_test_requestTAStartException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestTASourceChangeStart(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());

        AudioModeManager.OnTAActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
            assertEquals(action, AudioModeManager.ACTION_START);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };

        mInstance.requestTAStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestTASourceChangeEnd(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());

        mInstance.requestTAEnd(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);
    }

    @Test
    public void MRL_28054_UT_002_test_requestTAStart_invalidID() throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MIN_VALUE;
        mInstance.requestTAStart(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
        verify(mIAudioModeService, times(0)).requestTASourceChangeStart(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_380_UT_004_test_requestTAEnd() {
        AudioModeManager.OnTAActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
            assertEquals(action, AudioModeManager.ACTION_START);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };
        mInstance.requestTAEnd(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);
    }

    @Test
    public void MRL_28054_UT_003_test_requestTAEnd_invalidID() throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MAX_VALUE;
        mInstance.requestTAEnd(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
        verify(mIAudioModeService, times(0)).requestTASourceChangeEnd(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());
    }

    @Test
    public void MRL_3796_UT_001_test_requestTACancel() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceTACallback.Stub iOnTAActionListenerCallback =
                    (IAudioModeServiceTACallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnTAActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestTASourceChangeStart(anyInt(),
                notNull(IAudioModeServiceTACallback.Stub.class), anyString());

        AudioModeManager.OnTAActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS);
            assertEquals(action, AudioModeManager.ACTION_START);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };
        mInstance.requestTAStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
                listener);

        mInstance.requestTACancel();
    }

    @Test
    public void MRL_3796_UT_002_test_requestTACancelException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestTACancel();

        mInstance.requestTACancel();
    }

    @Test
    public void MRL_381_UT_001_test_startInterrupt_and_stopInterrupt() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceInformationCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceInformationCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_INTERRUPT;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                };

        mInstance.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);

        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceInformationCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceInformationCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_INTERRUPT;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).stopInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        mInstance.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);
    }

    @Test
    public void MRL_381_UT_001_test_startInterrupt_and_stopInterruptException()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                };

        mInstance.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).stopInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        mInstance.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_381_UT_002_test_stopInterrupt() {
        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                };

        mInstance.stopInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);
    }

    @Test
    public void MRL_28054_UT_004_test_startInterrupt_invalidID() throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MIN_VALUE;
        mInstance.startInterrupt(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                });
        verify(mIAudioModeService, times(0)).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());
    }

    @Test
    public void MRL_28054_UT_005_test_stopInterrupt_invalidID() throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MAX_VALUE;
        mInstance.stopInterrupt(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                });
        verify(mIAudioModeService, times(0)).stopInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());
    }

    @Test
    public void MRL_28054_UT_006_test_startInterrupt_invalidID() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            List<AudioModeManager.AudioSourceStateInfo> stateInfo =
                    new ArrayList<AudioModeManager.AudioSourceStateInfo>();
            stateInfo.add(new AudioModeManager.AudioSourceStateInfo());
            stateInfo.get(0).audioSourceId =
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT;
            stateInfo.get(0).audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION;
            stateInfo.add(new AudioModeManager.AudioSourceStateInfo());
            stateInfo.get(1).audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
            stateInfo.get(1).audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT;
            stateInfo.add(new AudioModeManager.AudioSourceStateInfo());
            stateInfo.get(2).audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS;
            stateInfo.get(2).audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION;
            stateInfo.add(new AudioModeManager.AudioSourceStateInfo());
            stateInfo.get(3).audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION;
            stateInfo.get(3).audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_CONFIRMATION_TONE;
            return stateInfo;
        }).when(mIAudioModeService).getAudioSourceStateInfo();

        int INVALID_AUDIOSOURCE_ID = Integer.MIN_VALUE;
        mInstance.startInterrupt(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                    assertArrayEquals(reasonInfo.activeInformations, new int[]{
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS});
                    assertEquals(reasonInfo.activeEntertainment,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2);
                });
        verify(mIAudioModeService, times(0)).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());
    }

    @Test
    public void MRL_28054_UT_007_test_requestForceSourceChangeStart_invalidID()
            throws RemoteException {
        int INVALID_AUDIOSOURCE_ID = Integer.MAX_VALUE;
        mInstance.requestForceSourceChangeStart(INVALID_AUDIOSOURCE_ID,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, INVALID_AUDIOSOURCE_ID);
                    assertEquals(action, AudioModeManager.ACTION_DENY);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
        verify(mIAudioModeService, times(0)).requestForceSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());
    }

    @Test
    public void MRL_388_UT_001_test_requestAudioSetting() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceAudioSettingsCallback.Stub iAudioModeServiceAudioSettingsCallback =
                    (IAudioModeServiceAudioSettingsCallback.Stub) invocation.getArguments()[0];
            AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
            audioSettings.auxVolumeOffset = 1;
            iAudioModeServiceAudioSettingsCallback.onSuccess(audioSettings);
            return null;
        }).when(mIAudioModeService).requestAudioSetting(
                notNull(IAudioModeServiceAudioSettingsCallback.Stub.class));

        mInstance.requestAudioSetting((Throwable e, AudioModeManager.AudioSettings value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            } else {
                assertEquals(value.auxVolumeOffset, 1);
            }
        });
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_388_UT_001_test_requestAudioSettingException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestAudioSetting(
                notNull(IAudioModeServiceAudioSettingsCallback.Stub.class));

        mInstance.requestAudioSetting((Throwable e, AudioModeManager.AudioSettings value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            } else {
                assertEquals(value.auxVolumeOffset, 1);
            }
        });
    }

    @Test
    public void MRL_388_UT_002_test_requestAudioSetting() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceAudioSettingsCallback.Stub iAudioModeServiceAudioSettingsCallback =
                    (IAudioModeServiceAudioSettingsCallback.Stub) invocation.getArguments()[0];
            iAudioModeServiceAudioSettingsCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestAudioSetting(
                notNull(IAudioModeServiceAudioSettingsCallback.Stub.class));

        mInstance.requestAudioSetting((Throwable e, AudioModeManager.AudioSettings value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            } else {
                assertEquals(value.auxVolumeOffset, 1);
            }
        });
    }

    @Test
    public void MRL_388_UT_003_test_getAudioSourceStateInfo() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            List<AudioModeManager.AudioSourceStateInfo> stateInfo =
                    new ArrayList<AudioModeManager.AudioSourceStateInfo>();
            AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                    .AudioSourceStateInfo();
            sourceStateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
            stateInfo.add(sourceStateInfo);
            return stateInfo;
        }).when(mIAudioModeService).getAudioSourceStateInfo();


        List<AudioModeManager.AudioSourceStateInfo> stateInfo = mInstance.getAudioSourceStateInfo();
        assertEquals(stateInfo.get(0).audioSourceId,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
    }

    @Test
    public void MRL_381_UT_004_test_startInterrupt_and_cancelInterrupt() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceInformationCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceInformationCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_INTERRUPT;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                };

        mInstance.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);

        mInstance.cancelInterrupt(TestConstants.ILLEGAL_VALUE_1);

        List<AudioModeManager.AudioSourceStateInfo> stateInfo = mInstance.getAudioSourceStateInfo();
        assertTrue(stateInfo.isEmpty());
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_381_UT_004_test_startInterrupt_and_cancelInterruptException()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).startInterrupt(anyInt(),
                notNull(IAudioModeServiceInformationCallback.Stub.class), anyString());

        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId,
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_INTERRUPT);
                };

        mInstance.startInterrupt(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT, listener);

        mInstance.cancelInterrupt(TestConstants.ILLEGAL_VALUE_1);

        List<AudioModeManager.AudioSourceStateInfo> stateInfo = mInstance.getAudioSourceStateInfo();
        assertTrue(stateInfo.isEmpty());
    }

    @Test
    public void MRL_388_UT_002_test_arbitrationTableCondition() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            return AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND;
        }).when(mIAudioModeService).getArbitrationTableCondition(anyInt(), anyInt());

        mInstance.setArbitrationTableCondition(AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND);
        assertEquals(AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND,
                mInstance.getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY,
                        AudioModeManager.ARBITRATION_TYPE_VR_CARPLAY));
    }

    @Test
    public void MRL_381_UT_008_test_requestChangeAudioSetting() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceCallback.Stub iAudioModeServiceCallback =
                    (IAudioModeServiceCallback.Stub) invocation.getArguments()[2];
            iAudioModeServiceCallback.onSuccess();
            return null;
        }).when(mIAudioModeService).requestChangeAudioSetting(anyInt(), anyInt(),
                notNull(IAudioModeServiceCallback.Stub.class));

        mInstance.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE, 1,
                (Throwable e, Void value) -> {
                    if (e != null) {
                        assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
                    }
                });
    }

    @Test
    public void MRL_381_UT_009_test_requestAudioModeState() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAudioModeServiceIntegerCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAudioModeServiceIntegerCallback.onSuccess(1);
            return null;
        }).when(mIAudioModeService).requestAudioModeState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        mInstance.requestAudioModeState((Throwable e, Integer value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            }
        });
    }

    @Test
    public void MRL_381_UT_009_test_requestAudioModeStateException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestAudioModeState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        mInstance.requestAudioModeState((Throwable e, Integer value) -> {
            if (e != null) {
                assertNull(e.getMessage());
            }
        });
    }

    @Test
    public void MRL_381_UT_011_test_unregisterOnAudioSourceStateListener() throws RemoteException {
        stubMuteServiceCallback();

        AudioModeManager.OnAudioSourceStateListener l
                = (List<AudioModeManager.AudioSourceStateInfo> muteState) -> fail(
                TestConstants.FAIL_MESSAGE);
        mInstance.registerOnAudioSourceStateListener(l);
        mInstance.unregisterOnAudioSourceStateListener(l);
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            iOnEntertainmentActionListenerCallback.dispatchAction(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START,
                    reasonInfo
            );
            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
    }

    @Test
    public void MRL_2163_UT_005_test_requestLastAudio() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAudioModeServiceIntegerCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAudioModeServiceIntegerCallback.onSuccess(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA);
            iAudioModeServiceIntegerCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestLastAudio(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        mInstance.requestLastAudio((Throwable e, Integer value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            } else {
                assertEquals(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA, (int) value);
            }
        });
    }

    @Test
    public void MRL_2566_UT_001_test_requestChangeRingtoneMute() throws RemoteException {
        stubRingtoneMuteServiceCallback();
        mInstance.registerOnRingtoneMuteStateListener(
                (int muteState) -> assertEquals(AudioModeManager.RINGTONE_MUTE_ON, muteState));
        mInstance.registerOnRingtoneMuteStateListener(
                (int muteState) -> assertEquals(AudioModeManager.RINGTONE_MUTE_ON, muteState));
        mInstance.requestChangeRingtoneMute(AudioModeManager.RINGTONE_MUTE_ON);
    }

    @Test
    public void MRL_2566_UT_001_test_unregisterOnRingtoneMuteStateListener()
            throws RemoteException {
        AudioModeManager.OnRingtoneMuteStateListener l = (int muteState) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnRingtoneMuteStateListener(l);
        mInstance.unregisterOnRingtoneMuteStateListener(l);

        doAnswer((InvocationOnMock invocation) -> {
            int muteState = Integer.parseInt(invocation.getArguments()[0].toString());
            mIAMSRingtoneMuteStateChangeListener.onSuccess(muteState);
            return null;
        }).when(mIAudioModeService).requestChangeRingtoneMute(anyInt());
        mInstance.requestChangeRingtoneMute(AudioModeManager.MUTE_ON);
    }

    @Test
    public void MRL_2566_UT_002_test_unregisterSecondOnRingtoneMuteStateListener()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            mIAMSRingtoneMuteStateChangeListener =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            return null;
        }).when(mIAudioModeService).unregisterOnRingtoneMuteStateListenerCallback(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnRingtoneMuteStateListener l = (int muteState) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnRingtoneMuteStateListener(l);
        mInstance.registerOnRingtoneMuteStateListener(l);
        mInstance.unregisterOnRingtoneMuteStateListener(l);
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_2566_UT_003_test_registerOnRingtoneMuteStateListenerException()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnRingtoneMuteStateListenerCallback(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnRingtoneMuteStateListener l = (int muteState) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnRingtoneMuteStateListener(l);
    }

    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_2566_UT_003_test_unregisterOnRingtoneMuteStateListenerException()
            throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).unregisterOnRingtoneMuteStateListenerCallback(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnRingtoneMuteStateListener l = (int muteState) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnRingtoneMuteStateListener(l);
        mInstance.unregisterOnRingtoneMuteStateListener(l);
    }


    /**
     * Expected no exceptions
     */
    @Test
    public void MRL_2566_UT_001_test_requestChangeRingtoneMuteException() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestChangeRingtoneMute(anyInt());
        mInstance.registerOnRingtoneMuteStateListener(
                (int muteState) -> assertEquals(AudioModeManager.RINGTONE_MUTE_ON, muteState));
        mInstance.registerOnRingtoneMuteStateListener(
                (int muteState) -> assertEquals(AudioModeManager.RINGTONE_MUTE_ON, muteState));
        mInstance.requestChangeRingtoneMute(AudioModeManager.RINGTONE_MUTE_ON);
    }

    @Test
    public void MRL_2508_UT_001_test_parcel_audio_settings() {
        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        settings.fade = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.balance = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.equalizerBass = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.equalizerMid = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.equalizerTreble = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.speedAdjustedVolumeLevel = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.surroundSoundPresent = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.surroundSoundEnabled = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.loudnessPresent = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.loudnessEnabled = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        settings.auxVolumeOffset = TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;

        Parcel parcel = MockParcel.obtain();
        settings.writeToParcel(parcel, 0);
        AudioModeManager.AudioSettings createFromParcelSettings =
                AudioModeManager.AudioSettings.CREATOR.createFromParcel(parcel);

        assertEquals(settings.fade, createFromParcelSettings.fade);
        assertEquals(settings.balance, createFromParcelSettings.balance);
        assertEquals(settings.equalizerBass, createFromParcelSettings.equalizerBass);
        assertEquals(settings.equalizerMid, createFromParcelSettings.equalizerMid);
        assertEquals(settings.equalizerTreble, createFromParcelSettings.equalizerTreble);
        assertEquals(settings.speedAdjustedVolumeLevel,
                createFromParcelSettings.speedAdjustedVolumeLevel);
        assertEquals(settings.surroundSoundPresent, createFromParcelSettings.surroundSoundPresent);
        assertEquals(settings.surroundSoundEnabled, createFromParcelSettings.surroundSoundEnabled);
        assertEquals(settings.loudnessPresent, createFromParcelSettings.loudnessPresent);
        assertEquals(settings.loudnessEnabled, createFromParcelSettings.loudnessEnabled);
        assertEquals(settings.auxVolumeOffset, createFromParcelSettings.auxVolumeOffset);
    }

    @Test
    public void MRL_2508_UT_002_test_parcel_reason_info() {
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        info.reason = AudioModeManager.REASON_INTERRUPT;
        info.activeEntertainment = AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION;
        info.activeInformations = new int[]{AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION};

        Parcel parcel = MockParcel.obtain();
        info.writeToParcel(parcel, 0);
        AudioModeManager.ReasonInfo createFromParselInfo =
                AudioModeManager.ReasonInfo.CREATOR.createFromParcel(parcel);

        assertEquals(info.reason, createFromParselInfo.reason);
        assertEquals(info.activeEntertainment, createFromParselInfo.activeEntertainment);
        Assert.assertThat(info.activeInformations,
                IsNot.not(IsEqual.equalTo(createFromParselInfo.activeInformations)));
    }

    @Test
    public void MRL_2508_UT_003_test_parcel_volume_info() {
        final int TEST_ENT_VOLUME = 1;
        final int TEST_NAVI_VOLUME = 2;

        AudioModeManager.VolumeInfo info = new AudioModeManager.VolumeInfo();
        info.volume = new int[]{TEST_ENT_VOLUME, TEST_NAVI_VOLUME};
        info.currentVolumeGroup = AudioModeManager.VOLUME_GROUP_NAVIGATION;

        Parcel parcel = MockParcel.obtain();
        info.writeToParcel(parcel, 0);
        AudioModeManager.VolumeInfo createFromParselInfo =
                AudioModeManager.VolumeInfo.CREATOR.createFromParcel(parcel);

        Assert.assertThat(info.volume,
                IsNot.not(IsEqual.equalTo(createFromParselInfo.volume)));
        assertEquals(info.currentVolumeGroup, createFromParselInfo.currentVolumeGroup);
    }

    @Test
    public void MRL_2508_UT_004_test_parcel_audio_source_state_info() {
        AudioModeManager.AudioSourceStateInfo audio = new AudioModeManager.AudioSourceStateInfo();
        audio.audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL;
        audio.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_WAIT;
        audio.audioSourceType = AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT;
        audio.reason = AudioModeManager.REASON_SHUTDOWN;
        audio.priorityType = AudioModeManager.PRIORITY_TYPE_VR;
        audio.isTA = true;

        Parcel parcel = MockParcel.obtain();
        audio.writeToParcel(parcel, 0);
        AudioModeManager.AudioSourceStateInfo createFromParselAudio =
                AudioModeManager.AudioSourceStateInfo.CREATOR.createFromParcel(parcel);

        assertEquals(audio.audioSourceId, createFromParselAudio.audioSourceId);
        assertEquals(audio.audioSourceState, createFromParselAudio.audioSourceState);
        assertEquals(audio.audioSourceType, createFromParselAudio.audioSourceType);
        assertEquals(audio.reason, createFromParselAudio.reason);
        assertEquals(audio.priorityType, createFromParselAudio.priorityType);
        assertTrue(audio.isTA);
    }

    @Test
    public void MRL_25564_UT_001_test_parcel_audio_source_state_info_not_ta() {
        AudioModeManager.AudioSourceStateInfo audio = new AudioModeManager.AudioSourceStateInfo();
        audio.isTA = false;

        Parcel parcel = MockParcel.obtain();
        audio.writeToParcel(parcel, 0);
        AudioModeManager.AudioSourceStateInfo createFromParselAudio =
                AudioModeManager.AudioSourceStateInfo.CREATOR.createFromParcel(parcel);

        assertFalse(audio.isTA);
    }

    @Test
    public void MRL_2547_UT_001_test_requestChangeAudioSettingFailure() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceCallback.Stub iAudioModeServiceCallback =
                    (IAudioModeServiceCallback.Stub) invocation.getArguments()[2];
            iAudioModeServiceCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestChangeAudioSetting(anyInt(), anyInt(),
                notNull(IAudioModeServiceCallback.Stub.class));

        mInstance.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE, 1,
                (Throwable e, Void value) -> {
                    if (e != null) {
                        assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
                    }
                });
    }

    @Test
    public void MRL_2547_UT_003_test_requestAudioModeStateOnFailure() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAudioModeServiceIntegerCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAudioModeServiceIntegerCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestAudioModeState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        mInstance.requestAudioModeState((Throwable e, Integer value) -> {
            if (e != null) {
                assertEquals(e.getMessage(), TestConstants.ERROR_MESSAGE);
            }
        });
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_requestChangeVolumeException()
            throws IllegalArgumentException {
        try {
            mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                    0x1ff);
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_2508_UT_001_test_AudioSourceStateInfo() {
        final int ARRAY_SIZE = 5;
        AudioModeManager.AudioSourceStateInfo audioSourceStateInfo = mock(AudioModeManager
                .AudioSourceStateInfo.class);
        assertEquals(0, audioSourceStateInfo.describeContents());

        AudioModeManager.AudioSourceStateInfo.CREATOR.newArray(ARRAY_SIZE);
    }

    @Test
    public void MRL_2508_UT_002_test_AudioSourceStateInfo() {
        final int ARRAY_SIZE = 5;
        Parcel in = mock(Parcel.class);
        AudioModeManager.ResultIgnoringVolumeChange change =
                new AudioModeManager.ResultIgnoringVolumeChange(in);

        AudioModeManager.ResultIgnoringVolumeChange.CREATOR.createFromParcel(in);
        AudioModeManager.ResultIgnoringVolumeChange.CREATOR.newArray(ARRAY_SIZE);
        assertEquals(0, change.describeContents());
        change.writeToParcel(in, 1);
    }

    @Test
    public void MRL_2508_UT_003_test_VolumeInfo() {
        final int ARRAY_SIZE = 5;
        AudioModeManager.VolumeInfo info = new AudioModeManager.VolumeInfo();
        AudioModeManager.VolumeInfo.CREATOR.newArray(ARRAY_SIZE);
        assertEquals(0, info.describeContents());
    }

    @Test
    public void MRL_2508_UT_004_test_ReasonInfo() {
        final int ARRAY_SIZE = 5;
        AudioModeManager.ReasonInfo info = new AudioModeManager.ReasonInfo();
        AudioModeManager.ReasonInfo.CREATOR.newArray(ARRAY_SIZE);
        assertEquals(0, info.describeContents());
    }

    @Test
    public void MRL_2508_UT_005_test_AudioSettings() {
        final int ARRAY_SIZE = 5;
        AudioModeManager.AudioSettings settings = new AudioModeManager.AudioSettings();
        AudioModeManager.AudioSettings.CREATOR.newArray(ARRAY_SIZE);
        assertEquals(0, settings.describeContents());
    }

    @Test(expected = IllegalStateException.class)
    public void MRL_2547_UT_005_test_ConstructorException() throws IllegalStateException {
        IBinder iBinderMock = mock(IBinder.class);
        AudioModeManager instance = mock(AudioModeManager.class);
        AudioModeManager.setBinder(iBinderMock);
        AudioModeManager newInstance = instance.getInstance();
        assertNotNull(newInstance);
        newInstance = instance.getInstance();
        assertNotNull(newInstance);
        Whitebox.setInternalState(AudioModeManager.class,
                "sBinder", (IBinder) null);
        Whitebox.setInternalState(AudioModeManager.class,
                "sInstance", (IBinder) null);
        instance.getInstance();
    }

    @Test
    public void MRL_2547_test_006_registerOnVolumeChangeListenerNotEmptyVolumeStateListener()
            throws RemoteException {
        mInstance.registerOnVolumeChangeListener(
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(0x01, volumeLevel);
                    assert changedByUser;
                });

        mInstance.registerOnVolumeChangeListener(
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(0x01, volumeLevel);
                    assert changedByUser;
                });

        mInstance.requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, 0x01);
        verify(mIAudioModeService).requestChangeVolume(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                0x01);
    }

    @Test
    public void MRL_2547_UT_007_test_unregisterOnVolumeChangeListenerNotEmptyVolumeStateListener() {
        List<AudioModeManager.OnVolumeStateListener> onVolumeStateListeners = spy(
                new ArrayList<>());
        AudioModeManager.OnVolumeStateListener l
                = (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        onVolumeStateListeners.add(l);
        doAnswer((InvocationOnMock invocation) -> false).when(onVolumeStateListeners).isEmpty();
        Whitebox.setInternalState(mInstance, "mVolumeStateListeners", onVolumeStateListeners);
        mInstance.unregisterOnVolumeChangeListener(l);
    }

    @Test
    public void MRL_2547_UT_008_test_registerOnEntertainmentMuteStateChangeListenerEmptyList()
            throws RemoteException {
        List<AudioModeManager.OnEntertainmentMuteStateListener> onEntertainmentMuteStateListener =
                spy(new ArrayList<>());
        stubMuteServiceCallback();
        doAnswer((InvocationOnMock invocation) -> false).when(
                onEntertainmentMuteStateListener).isEmpty();
        doAnswer((InvocationOnMock invocation) -> 1).when(onEntertainmentMuteStateListener).size();
        Whitebox.setInternalState(mInstance, "mMuteStateListeners",
                onEntertainmentMuteStateListener);
        mInstance.registerOnEntertainmentMuteStateChangeListener(
                (int muteState) -> assertEquals(AudioModeManager.MUTE_OFF, muteState));
    }

    @Test
    public void MRL_2547_UT_009_test_unregisterOnEntertainmentMuteStateChangeListenerEmptyList()
            throws RemoteException {
        stubMuteServiceCallback();

        AudioModeManager.OnEntertainmentMuteStateListener l = (int muteState) -> fail(
                TestConstants.FAIL_MESSAGE);
        List<AudioModeManager.OnEntertainmentMuteStateListener> onEntertainmentMuteStateListener =
                spy(new ArrayList<>());
        doAnswer((InvocationOnMock invocation) -> false).when(
                onEntertainmentMuteStateListener).isEmpty();
        Whitebox.setInternalState(mInstance, "mMuteStateListeners",
                onEntertainmentMuteStateListener);
        mInstance.unregisterOnEntertainmentMuteStateChangeListener(
                (int muteState) -> assertEquals(AudioModeManager.MUTE_OFF, muteState));

        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
        mInstance.unregisterOnEntertainmentMuteStateChangeListener(l);
    }

    @Test
    public void MRL_2547_UT_010_test_unregisterOnAudioSourceStateListenerNonEmptyList()
            throws RemoteException {
        stubMuteServiceCallback();
        List<AudioModeManager.OnEntertainmentMuteStateListener> audioSourceStateListeners =
                spy(new ArrayList<>());
        doAnswer((InvocationOnMock invocation) -> false).when(audioSourceStateListeners).isEmpty();
        Whitebox.setInternalState(mInstance, "mAudioSourceStateListeners",
                audioSourceStateListeners);
        AudioModeManager.OnAudioSourceStateListener l
                = (List<AudioModeManager.AudioSourceStateInfo> muteState) -> fail(
                TestConstants.FAIL_MESSAGE);

        mInstance.registerOnAudioSourceStateListener(l);
        mInstance.unregisterOnAudioSourceStateListener(l);
    }

    @Test
    public void MRL_2547_UT_011_test_requestEntertainmentMuteStateENotNull()
            throws RemoteException {

        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback.Stub iAMSMuteStateCallback =
                    (IAudioModeServiceIntegerCallback.Stub) invocation.getArguments()[0];
            iAMSMuteStateCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestMuteState(
                notNull(IAudioModeServiceIntegerCallback.Stub.class));

        AudioModeManager.OnEntertainmentMuteStateListener l = (int muteState) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };

        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
    }

    @Test
    public void MRL_2547_UT_012_test_registerOnAudioSourceStateListenerCallback()
            throws RemoteException {
        List<AudioModeManager.OnAudioSourceStateListener> audioSourceStateListeners =
                spy(new ArrayList<>());
        AudioModeManager.OnAudioSourceStateListener l = mock(AudioModeManager
                .OnAudioSourceStateListener.class);
        audioSourceStateListeners.add(l);
        mInstance.registerOnAudioSourceStateListener(l);
        Whitebox.setInternalState(mInstance, "mAudioSourceStateListeners",
                audioSourceStateListeners);

        List<AudioModeManager.AudioSourceStateInfo> stateInfo = null;
        try {
            Whitebox.invokeMethod(mInstance, "registerOnAudioSourceStateListenerCallback");
        } catch (Exception e) {
            throw new RemoteException();
        }
        IAudioModeServiceAudioSourceStateInfoCallback callback
                = Whitebox.getInternalState(mInstance, "mServiceAudioSourceStateInfoCallback");
        callback.onSuccess(stateInfo);
        callback.onFailure("Error");
    }

    @Test
    public void MRL_2547_UT_013_test_registerOnAudioSourceStateListenerRemoteExceptionBranch()
            throws RemoteException {
        try {
            when(mIAudioModeService,
                    "registerOnAudioSourceStateListenerCallback", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnAudioSourceStateListener l = mock(AudioModeManager
                .OnAudioSourceStateListener.class);
        mInstance.registerOnAudioSourceStateListener(l);
    }

    @Test
    public void MRL_2547_UT_014_test_registerOnVolumeChangeListenerRemoteExceptionBranch()
            throws RemoteException {
        try {
            when(mIAudioModeService,
                    "registerOnVolumeChangeListenerCallback", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnVolumeStateListener l = mock(AudioModeManager
                .OnVolumeStateListener.class);
        mInstance.registerOnVolumeChangeListener(l);
    }

    @Test
    public void MRL_2547_UT_015_test_registerOnVolumeChangeListenerFailure()
            throws RemoteException {

        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnVolumeStateListener l = (int volumeGroup, int volumeLevel,
                boolean changedByUser) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnVolumeChangeListener(l);
        IAudioModeServiceVolumeNotificationCallback iAudioModeServiceVolumeNotificationCallback =
                Whitebox.getInternalState(mInstance, "mServiceVolumeNotificationCallback");
        iAudioModeServiceVolumeNotificationCallback.onFailure(TestConstants.PASSED);
    }

    @Test
    public void MRL_2547_UT_016_test_registerOnEntertainmentMuteStateChangeListenerRemoteExceptionBranch()
            throws RemoteException {
        try {
            when(mIAudioModeService,
                    "registerOnEntertainmentMuteStateChangeCallback", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnEntertainmentMuteStateListener l = mock(AudioModeManager
                .OnEntertainmentMuteStateListener.class);
        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
    }

    @Test
    public void MRL_2547_UT_017_test_registerOnEntertainmentMuteStateChangeListener()
            throws RemoteException {

        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnEntertainmentMuteStateListener l = (int muteSate) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnEntertainmentMuteStateChangeListener(l);
        IAudioModeServiceIntegerCallback iAudioModeServiceIntegerCallback =
                Whitebox.getInternalState(mInstance, "mServiceIntegerCallback");
        iAudioModeServiceIntegerCallback.onFailure(TestConstants.PASSED);
    }

    @Test
    public void MRL_2547_UT_018_test_registerOnRingtoneMuteStateListener() throws RemoteException {

        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnRingtoneMuteStateListener l = (int muteSate) -> {
            fail(TestConstants.FAIL_MESSAGE);
        };
        mInstance.registerOnRingtoneMuteStateListener(l);
        IAudioModeServiceIntegerCallback iAudioModeServiceIntegerCallback =
                Whitebox.getInternalState(mInstance, "mServiceRingtoneMuteStateCallback");
        iAudioModeServiceIntegerCallback.onFailure(TestConstants.PASSED);
    }

    @Test
    public void MRL_2547_UT_020_test_unregisterOnVolumeChangeListenerCallbackRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "unregisterOnVolumeChangeListenerCallback", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnVolumeStateListener l = mock(
                AudioModeManager.OnVolumeStateListener.class);
        mInstance.unregisterOnVolumeChangeListener(l);
    }


    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2547_UT_021_test_requestLastAudioRemoteException() throws RemoteException {
        try {
            when(mIAudioModeService, "requestLastAudio", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.Callback<Integer> callback = mock(AudioModeManager.Callback.class);
        mInstance.requestLastAudio(callback);
    }

    @Test
    public void MRL_2547_UT_022_test_requestChangeEntertainmentMuteRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "requestChangeEntertainmentMute", anyInt())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.requestChangeEntertainmentMute(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2547_UT_023_test_requestEntertainmentMuteStateRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "requestMuteState", any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.Callback<Integer> callback = mock(AudioModeManager.Callback.class);
        mInstance.requestEntertainmentMuteState(callback);
    }

    @Test
    public void MRL_2547_UT_024_test_requestEntertainmentMuteStateRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService,
                    "unregisterOnEntertainmentMuteStateChangeCallback",
                    any()).thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnEntertainmentMuteStateListener callback = mock(
                AudioModeManager.OnEntertainmentMuteStateListener.class);
        mInstance.unregisterOnEntertainmentMuteStateChangeListener(callback);
    }

    @Test
    public void MRL_2547_UT_025_test_playAlertRemoteException() throws RemoteException {
        try {
            when(mIAudioModeService, "requestEntertainmentAndInformationAlertsPlay",
                    anyInt()).thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.playAlert(0);
    }

    @Test
    public void MRL_2547_UT_026_test_playConfirmationToneRemoteException() throws RemoteException {
        try {
            when(mIAudioModeService, "requestConfirmationPlayTone",
                    anyInt()).thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.playConfirmationTone(0);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2547_UT_027_test_playConfirmationToneRemoteException() throws RemoteException {
        try {
            when(mIAudioModeService, "requestChangeAudioSetting",
                    anyInt(), anyInt(), any())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.Callback<Void> callback = mock(AudioModeManager.Callback.class);
        mInstance.requestChangeAudioSetting(0, 1, callback);
    }

    @Test
    public void MRL_2547_UT_028_test_unregisterOnAudioSourceStateListenerRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "unregisterOnAudioSourceStateListenerCallback",
                    any()).thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        AudioModeManager.OnAudioSourceStateListener l = mock(
                AudioModeManager.OnAudioSourceStateListener.class);
        mInstance.unregisterOnAudioSourceStateListener(l);
    }

    @Test
    public void MRL_2547_UT_029_test_getAudioSourceStateInfoRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "getAudioSourceStateInfo")
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.getAudioSourceStateInfo();
    }

    @Test
    public void MRL_2547_UT_030_test_setArbitrationTableConditionRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "setArbitrationTableCondition",
                    anyInt(), anyInt(), anyInt())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.setArbitrationTableCondition(1, 1, 1);
    }

    @Test
    public void MRL_2547_UT_031_test_getArbitrationTableConditionRemoteException()
            throws RemoteException {
        try {
            when(mIAudioModeService, "getArbitrationTableCondition",
                    anyInt(), anyInt())
                    .thenThrow(new RemoteException());
        } catch (Exception e) {
            throw new RemoteException();
        }
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        mInstance.getArbitrationTableCondition(1, 1);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2547_UT_032_test_requestIgnoringVolumeChangeRemoteException()
            throws RemoteException {
        AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> callback
                = mock(AudioModeManager.Callback.class);
        mInstance.requestIgnoringVolumeChange(1, 1, callback);
        try {
            when(mIAudioModeService,
                    "requestIgnoringVolumeChange", anyInt(), anyInt(), any())
                    .thenThrow(new RemoteException());
            mInstance.requestIgnoringVolumeChange(1, 1, callback);
        } catch (Exception e) {
            throw new RemoteException();
        }

        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIgnoringVolumeChangeCallback.Stub subCallback =
                    (IAudioModeServiceIgnoringVolumeChangeCallback.Stub) invocation.getArguments()[2];
            subCallback.onFailure(TestConstants.ERROR_MESSAGE);
            return null;
        }).when(mIAudioModeService).requestIgnoringVolumeChange(anyInt(), anyInt(), any());
        mInstance.requestIgnoringVolumeChange(1, 1, callback);

        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIgnoringVolumeChangeCallback.Stub subCallback =
                    (IAudioModeServiceIgnoringVolumeChangeCallback.Stub) invocation.getArguments()[2];
            subCallback.onSuccess(new AudioModeManager.ResultIgnoringVolumeChange());
            return null;
        }).when(mIAudioModeService).requestIgnoringVolumeChange(anyInt(), anyInt(), any());
        mInstance.requestIgnoringVolumeChange(1, 1, callback);
    }

    @Test
    public void MRL_2547_UT_033_test_getAudioSourceStateInfo() throws RemoteException {
        doAnswer((InvocationOnMock invocation) -> {
            List<AudioModeManager.AudioSourceStateInfo> stateInfo =
                    new ArrayList<AudioModeManager.AudioSourceStateInfo>();
            AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                    .AudioSourceStateInfo();
            sourceStateInfo.audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
            stateInfo.add(sourceStateInfo);
            return stateInfo;
        }).when(mIAudioModeService).getAudioSourceStateInfo();


        List<AudioModeManager.AudioSourceStateInfo> stateInfo = mInstance.getAudioSourceStateInfo();
        assertEquals(stateInfo.get(0).audioSourceId,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
        int r = stateInfo.get(0).describeContents();
        assertEquals(0, r);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void MRL_2547_UT_035_test_getAudioSourceId() throws IllegalArgumentException {
        AudioModeManager.OnInformationActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
            assertEquals(action, 0);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };
        Class clazz;
        try {
            clazz = Whitebox.getInnerClassType(AudioModeManager.class,
                    "AudioModeRequest");
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException();
        }
        Constructor[] cstors = clazz.getConstructors();
        Constructor c = null;
        for (Constructor<?> constructor : cstors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes[1].equals(AudioModeManager.OnInformationActionListener.class)) {
                c = constructor;
                break;
            }
        }
        try {
            if (c != null) {
                Object t = c.newInstance(1, listener, "test");
                Class[] cArg = {};
                Method getAudioSourceId = clazz.getMethod("getAudioSourceId", cArg);
                getAudioSourceId.setAccessible(true);
                Object o = getAudioSourceId.invoke(t);
                assertEquals("1", o.toString());
            } else {
                fail();
            }
        } catch (Exception e) {
            throw new IllegalArgumentException();
        }
    }

    @Test
    public void MRL_3153_024_test_IAudioModeServiceEntertainmentCallbackAsBinder() {
        IAudioModeServiceEntertainmentCallback.Stub instance = mock(
                IAudioModeServiceEntertainmentCallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    public void MRL_3153_025_test_IAudioModeServiceInformationCallbackAsBinder() {
        IAudioModeServiceInformationCallback.Stub instance = mock(
                IAudioModeServiceInformationCallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    public void MRL_3153_026_test_IAudioModeServiceTACallbackAsBinder() {
        IAudioModeServiceTACallback.Stub instance = mock(IAudioModeServiceTACallback.Stub.class,
                Mockito.CALLS_REAL_METHODS);
        assertEquals(instance, instance.asBinder());
    }

    @Test
    public void MRL_4395_01_test_updateSetting() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_FADE,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_EQ_BASS,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_EQ_MID,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_EQ_TREBLE,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        audioSettings.updateSetting(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.fade,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.balance,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.equalizerBass,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.equalizerMid,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.equalizerTreble,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.speedAdjustedVolumeLevel,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.loudnessEnabled,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.surroundSoundEnabled,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
        assertEquals(audioSettings.auxVolumeOffset,
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_4395_02_test_updateSetting() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.updateSetting(TestConstants.ILLEGAL_VALUE_1,
                TestConstants.ILLEGAL_VALUE_2);
    }

    @Test
    public void MRL_4395_01_isSettingAbsent() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.fadePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.equalizerBassPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.equalizerMidPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.equalizerTreblePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.speedAdjustedVolumeLevelPresent =
                AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.loudnessPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.surroundSoundPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        audioSettings.auxVolumePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED));
        assertTrue(audioSettings.isSettingAbsent(
                AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED));
        assertTrue(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET));
    }

    @Test
    public void MRL_4395_02_isSettingAbsent() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.fadePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.equalizerBassPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.equalizerMidPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.equalizerTreblePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.speedAdjustedVolumeLevelPresent =
                AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.loudnessPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.surroundSoundPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        audioSettings.auxVolumePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED));
        assertFalse(audioSettings.isSettingAbsent(
                AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED));
        assertFalse(audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET));
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_4395_03_isSettingAbsent() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.isSettingAbsent(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test
    public void MRL_4395_01_copySettings() {
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        audioSettings.fade =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.balance =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.equalizerBass =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.equalizerMid =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.equalizerTreble =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.speedAdjustedVolumeLevel =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.loudnessEnabled =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.surroundSoundEnabled =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        audioSettings.auxVolumeOffset =
                TestConstants.STANDARD_AUDIO_SETTING_VALUE_0;
        AudioModeManager.AudioSettings copy = new AudioModeManager.AudioSettings();
        copy.copySettings(audioSettings);
        assertEquals(audioSettings.fade, copy.fade);
        assertEquals(audioSettings.fadePresent, copy.fadePresent);
        assertEquals(audioSettings.balance, copy.balance);
        assertEquals(audioSettings.balancePresent, copy.balancePresent);
        assertEquals(audioSettings.equalizerBass, copy.equalizerBass);
        assertEquals(audioSettings.equalizerBassPresent, copy.equalizerBassPresent);
        assertEquals(audioSettings.equalizerMid, copy.equalizerMid);
        assertEquals(audioSettings.equalizerMidPresent, copy.equalizerMidPresent);
        assertEquals(audioSettings.equalizerTreble, copy.equalizerTreble);
        assertEquals(audioSettings.equalizerTreblePresent, copy.equalizerTreblePresent);
        assertEquals(audioSettings.speedAdjustedVolumeLevel, copy.speedAdjustedVolumeLevel);
        assertEquals(audioSettings.speedAdjustedVolumeLevelPresent,
                copy.speedAdjustedVolumeLevelPresent);
        assertEquals(audioSettings.loudnessEnabled, copy.loudnessEnabled);
        assertEquals(audioSettings.loudnessPresent, copy.loudnessPresent);
        assertEquals(audioSettings.surroundSoundEnabled, copy.surroundSoundEnabled);
        assertEquals(audioSettings.surroundSoundPresent, copy.surroundSoundPresent);
        assertEquals(audioSettings.auxVolumeOffset, copy.auxVolumeOffset);
    }

    @Test
    public void MRL_5645_UT_test_cancelInterrupt() throws RemoteException {
        final int INVOCATIONS = 1;
        mIAudioModeService = mock(IAudioModeService.class);
        Mockito.doThrow(new RemoteException()).when(mIAudioModeService).cancelInterrupt(anyInt());
        Whitebox.setInternalState(mInstance, TestConstants.INTERFACE, mIAudioModeService);
        try {
            Whitebox.invokeMethod(mInstance,
                    "cancelInterrupt", AudioModeManager.PRIORITY_TYPE_ECALL);
            Mockito.verify(mIAudioModeService, Mockito.times(
                    INVOCATIONS)).cancelInterrupt(Matchers.anyInt());
        } catch (Exception e) {
            throw new RemoteException();
        }
    }

    @Test
    public void MRL_5645_UT_test_genKey() throws RemoteException {
        Object obj = null;
        String res;
        int audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION;
        try {
            res = Whitebox.invokeMethod(mInstance, TestConstants.GEN_KEY,
                    obj, audioSourceId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException();
        }
        Assert.assertEquals(mInstance.toString() + "_" + audioSourceId + "_" + Process.myPid(),
                res);
    }

    @Test
    public void MRL_5645_UT_01_dispatchAction() throws RemoteException {
        IAudioModeServiceInformationCallback callback =
                Whitebox.getInternalState(mInstance,
                        TestConstants.AUDIO_MODE_SERVICE_INFO_CALLBACK);
        callback.dispatchAction(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1, AudioModeManager.ACTION_START,
                new AudioModeManager.ReasonInfo());
    }

    @Test
    public void MRL_5645_UT_02_dispatchAction() throws RemoteException {
        IAudioModeServiceTACallback callback =
                Whitebox.getInternalState(mInstance, TestConstants.AUDIO_MODE_SERVICE_TA_CALLBACK);
        callback.dispatchAction(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                TestConstants.CLIENT_ID_1, AudioModeManager.ACTION_START,
                new AudioModeManager.ReasonInfo());
    }

    @Test
    public void MRL_5645_UT_03_dispatchAction() throws RemoteException {
        IAudioModeServiceTACallback callback =
                Whitebox.getInternalState(mInstance, TestConstants.AUDIO_MODE_SERVICE_TA_CALLBACK);
        AudioModeManager.OnEntertainmentActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                };
        try {
            PowerMockito.doReturn(TestConstants.CLIENT_ID_1).when(
                    mInstance, TestConstants.GEN_KEY,
                    listener, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2);
            Whitebox.invokeMethod(mInstance, TestConstants.REQUEST_SOURCE_CHANGE_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                    listener);
        } catch (Exception e) {
            e.printStackTrace();
        }
        callback.dispatchAction(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, AudioModeManager.ACTION_START,
                new AudioModeManager.ReasonInfo());
    }

    @Test
    public void MRL_5645_UT_04_dispatchAction() throws RemoteException {
        IAudioModeServiceInformationCallback callback =
                Whitebox.getInternalState(mInstance,
                        TestConstants.AUDIO_MODE_SERVICE_INFO_CALLBACK);
        AudioModeManager.OnEntertainmentActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                };
        try {
            PowerMockito.doReturn(TestConstants.CLIENT_ID_1).when(
                    mInstance, TestConstants.GEN_KEY,
                    listener, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2);
            Whitebox.invokeMethod(mInstance, TestConstants.REQUEST_SOURCE_CHANGE_START,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                    listener);
        } catch (Exception e) {
            e.printStackTrace();
        }
        callback.dispatchAction(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, AudioModeManager.ACTION_START,
                new AudioModeManager.ReasonInfo());
    }

    @Test
    public void MRL_5645_UT_05_dispatchAction() throws RemoteException {
        IAudioModeServiceEntertainmentCallback callback =
                Whitebox.getInternalState(mInstance, TestConstants.AUDIO_MODE_SERVICE_ENT_CALLBACK);
        AudioModeManager.OnInformationActionListener listener =
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                };
        try {
            PowerMockito.doReturn(TestConstants.CLIENT_ID_1).when(
                    mInstance, TestConstants.GEN_KEY,
                    listener, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2);
            mInstance.startInterrupt(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2, listener);
        } catch (Exception e) {
            e.printStackTrace();
        }
        callback.dispatchAction(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
                TestConstants.CLIENT_ID_1, AudioModeManager.ACTION_START,
                new AudioModeManager.ReasonInfo());
    }

    private DLog initDLog() throws Exception {
        PowerMockito.mockStatic(DLog.class);
        DLog testDLog = Mockito.mock(DLog.class);
        Whitebox.setInternalState(mInstance, "mDLog", testDLog);
        when(DLog.class, "getErrorTypeFromException", any()).thenCallRealMethod();
        return testDLog;
    }

    private String formatDLogStr(String expectedException) {
        int exceptionLogLength = 100;
        return String.format("%-" + exceptionLogLength + "s",
                expectedException).substring(0, exceptionLogLength);
    }

    @Test
    public void MRL_5646_UT_01_registerOnVolumeChangeListenerCallback() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnVolumeStateListener testVolumeStateListener =
                spy(new AudioModeManager.OnVolumeStateListener() {
                    @Override
                    public void onVolumeStateChanged(int volumeGroup, int volumeLevel,
                            boolean changedByUser) {
                        throw new NegativeArraySizeException();
                    }
                });

        mInstance.registerOnVolumeChangeListener(testVolumeStateListener);
        IAudioModeServiceVolumeNotificationCallback testServiceVolumeNotificationCallback =
                Whitebox.getInternalState(mInstance, "mServiceVolumeNotificationCallback");
        testServiceVolumeNotificationCallback.onSuccess(0, 10, 0, 0);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnVolumeChangeListenerCallback(testServiceVolumeNotificationCallback);
        Mockito.verify(testVolumeStateListener, Mockito.times(1)).
                onVolumeStateChanged(0, 10, true);
        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18172),
                anyInt(),
                eq(formatDLogStr("java.lang.NegativeArraySizeException")), anyString(), anyString(),
                anyString());
    }

    @Test
    public void MRL_5646_UT_02_registerOnEntertainmentMuteStateChangeCallback() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnEntertainmentMuteStateListener testMuteStateListener =
                spy(new AudioModeManager.OnEntertainmentMuteStateListener() {
                    @Override
                    public void onEntertainmentMuteStateChanged(int muteState) {
                        throw new NullPointerException("Test msg");
                    }
                });

        mInstance.registerOnEntertainmentMuteStateChangeListener(testMuteStateListener);
        IAudioModeServiceIntegerCallback testServiceIntegerCallback =
                Whitebox.getInternalState(mInstance, "mServiceIntegerCallback");
        testServiceIntegerCallback.onSuccess(1);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnEntertainmentMuteStateChangeCallback(testServiceIntegerCallback);
        Mockito.verify(testMuteStateListener, Mockito.times(1)).
                onEntertainmentMuteStateChanged(1);
        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18173),
                anyInt(),
                eq(formatDLogStr("java.lang.NullPointerException: Test msg")), anyString(),
                anyString(), anyString());
    }

    @Test
    public void MRL_5646_UT_03_registerOnAudioSourceStateListenerCallback() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnAudioSourceStateListener testAudioSourceStateListener =
                spy(new AudioModeManager.OnAudioSourceStateListener() {
                    @Override
                    public void onAudioSourceStateChanged(@NonNull
                            List<AudioModeManager.AudioSourceStateInfo> stateInfo) {
                        throw new UnsupportedOperationException("Test msg");
                    }
                });

        mInstance.registerOnAudioSourceStateListener(testAudioSourceStateListener);
        IAudioModeServiceAudioSourceStateInfoCallback testServiceAudioSourceStateInfoCallback =
                Whitebox.getInternalState(mInstance, "mServiceAudioSourceStateInfoCallback");
        testServiceAudioSourceStateInfoCallback.onSuccess(new ArrayList<>());

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnAudioSourceStateListenerCallback(testServiceAudioSourceStateInfoCallback);
        Mockito.verify(testAudioSourceStateListener, Mockito.times(1)).
                onAudioSourceStateChanged(new ArrayList<>());
        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18174),
                anyInt(),
                eq(formatDLogStr("java.lang.UnsupportedOperationException: Test msg")), anyString(),
                anyString(), anyString());
    }

    @Test
    public void MRL_5646_UT_04_registerOnRingtoneMuteStateListenerCallback() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnRingtoneMuteStateListener testRingtoneMuteStateListener =
                spy(new AudioModeManager.OnRingtoneMuteStateListener() {
                    @Override
                    public void onMuteStateRingtoneChanged(int ringtoneMuteState) {
                        throw new ClassCastException("Test msg");
                    }
                });

        mInstance.registerOnRingtoneMuteStateListener(testRingtoneMuteStateListener);
        IAudioModeServiceIntegerCallback testServiceRingtoneMuteStateCallback =
                Whitebox.getInternalState(mInstance, "mServiceRingtoneMuteStateCallback");
        testServiceRingtoneMuteStateCallback.onSuccess(1);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnRingtoneMuteStateListenerCallback(testServiceRingtoneMuteStateCallback);
        Mockito.verify(testRingtoneMuteStateListener, Mockito.times(1)).
                onMuteStateRingtoneChanged(1);
        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18175),
                anyInt(),
                eq(formatDLogStr("java.lang.ClassCastException: Test msg")), anyString(),
                anyString(), anyString());
    }

    @Test
    public void MRL_5646_UT_05_IAudioModeServiceEntertainmentCallback_dispatchAction()
            throws Exception {
        int audiosourceId = 4;
        int action = 0;
        AudioModeManager.OnEntertainmentActionListener testEntertainmentActionListener =
                spy(new AudioModeManager.OnEntertainmentActionListener() {
                    @Override
                    public void onRequestEntertainmentAction(int audioSourceId, int action,
                            @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                        throw new ArithmeticException("Test msg");
                    }
                });
        mInstance.requestSourceChangeStart(audiosourceId, testEntertainmentActionListener);
        AudioModeManager.ReasonInfo testReasonInfo = new AudioModeManager.ReasonInfo();
        ConcurrentHashMap<String, Object> mAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        String clientID = mAudioModeRequestMap.keys().nextElement();

        IAudioModeServiceEntertainmentCallback testAudioModeServiceEntertainmentCallback =
                Whitebox.getInternalState(mInstance, "mAudioModeServiceEntertainmentCallback");
        testAudioModeServiceEntertainmentCallback.dispatchAction(audiosourceId, clientID, action,
                testReasonInfo);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                requestEntertainmentSourceChangeStart(audiosourceId,
                        testAudioModeServiceEntertainmentCallback, clientID);
        Mockito.verify(testEntertainmentActionListener, Mockito.times(1)).
                onRequestEntertainmentAction(audiosourceId, action, testReasonInfo);
    }

    @Test
    public void MRL_5646_UT_06_IAudioModeServiceInformationCallback_dispatchAction()
            throws Exception {
        int audiosourceId = 74;
        int action = 0;
        AudioModeManager.OnInformationActionListener testInformationActionListener =
                spy(new AudioModeManager.OnInformationActionListener() {
                    @Override
                    public void onRequestInformationAction(int audioSourceId, int action,
                            @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                        throw new ArrayStoreException("Test msg");
                    }
                });

        mInstance.startInterrupt(audiosourceId, testInformationActionListener);
        AudioModeManager.ReasonInfo testReasonInfo = new AudioModeManager.ReasonInfo();
        ConcurrentHashMap<String, Object> mAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        String clientID = mAudioModeRequestMap.keys().nextElement();

        IAudioModeServiceInformationCallback testAudioModeServiceInformationCallback =
                Whitebox.getInternalState(mInstance, "mAudioModeServiceInformationCallback");
        testAudioModeServiceInformationCallback.dispatchAction(audiosourceId, clientID, action,
                testReasonInfo);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).startInterrupt(audiosourceId,
                testAudioModeServiceInformationCallback, clientID);
        Mockito.verify(testInformationActionListener, Mockito.times(1)).
                onRequestInformationAction(audiosourceId, action, testReasonInfo);
    }

    @Test
    public void MRL_5646_UT_07_IAudioModeServiceTACallback_dispatchAction()
            throws Exception {
        int audiosourceId = 54;
        int action = 0;
        AudioModeManager.OnTAActionListener testOnTAActionListener =
                spy(new AudioModeManager.OnTAActionListener() {
                    @Override
                    public void onRequestTAAction(int audioSourceId, int action,
                            @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                        throw new ArrayStoreException("Test msg");
                    }
                });
        mInstance.requestTAStart(audiosourceId, testOnTAActionListener);
        AudioModeManager.ReasonInfo testReasonInfo = new AudioModeManager.ReasonInfo();
        ConcurrentHashMap<String, Object> mAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        String clientID = mAudioModeRequestMap.keys().nextElement();

        IAudioModeServiceTACallback testIAudioModeServiceTACallback =
                Whitebox.getInternalState(mInstance, "mAudioModeServiceTACallback");
        testIAudioModeServiceTACallback.dispatchAction(audiosourceId, clientID, action,
                testReasonInfo);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).requestTASourceChangeStart(
                audiosourceId, testIAudioModeServiceTACallback, clientID);
        Mockito.verify(testOnTAActionListener, Mockito.times(1)).
                onRequestTAAction(audiosourceId, action, testReasonInfo);
    }

    @Test
    public void MRL_5646_UT_08_registerOnEntertainmentMuteStateChangeListener_dispatchAction()
            throws Exception {
        DLog testDLog = initDLog();
        doAnswer((InvocationOnMock invocation) -> {
            IAudioModeServiceIntegerCallback callback =
                    (IAudioModeServiceIntegerCallback) invocation.getArguments()[0];
            callback.onSuccess(1);
            return null;
        }).when(mIAudioModeService).requestMuteState(any());

        AudioModeManager.OnEntertainmentMuteStateListener testMuteStateListener =
                spy(new AudioModeManager.OnEntertainmentMuteStateListener() {
                    @Override
                    public void onEntertainmentMuteStateChanged(int muteState) {
                        throw new NullPointerException("Test msg");
                    }
                });
        mInstance.registerOnEntertainmentMuteStateChangeListener(testMuteStateListener);

        Mockito.verify(mInstance, Mockito.times(1)).requestEntertainmentMuteState(any());
        Mockito.verify(testMuteStateListener, Mockito.times(1)).
                onEntertainmentMuteStateChanged(1);
        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18176),
                anyInt(),
                eq(formatDLogStr("java.lang.NullPointerException: Test msg")), anyString(),
                anyString(), anyString());
    }

    @Test
    public void MRL_5647_UT_01_IAudioModeServiceEntertainmentCallback_dispatchAction_stop()
            throws Exception {
        int audiosourceId = 4;
        int action = AudioModeManager.ACTION_STOP;

        AudioModeManager.OnEntertainmentActionListener testEntertainmentActionListener =
                spy(new AudioModeManager.OnEntertainmentActionListener() {
                    @Override
                    public void onRequestEntertainmentAction(int audioSourceId, int action,
                            @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                        Assert.assertEquals(AudioModeManager.ACTION_STOP, action);
                    }
                });
        mInstance.requestSourceChangeStart(audiosourceId, testEntertainmentActionListener);
        AudioModeManager.ReasonInfo testReasonInfo = new AudioModeManager.ReasonInfo();
        ConcurrentHashMap<String, Object> testAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        Assert.assertEquals(1, testAudioModeRequestMap.size());
        String clientID = testAudioModeRequestMap.keys().nextElement();

        IAudioModeServiceEntertainmentCallback testAudioModeServiceEntertainmentCallback =
                Whitebox.getInternalState(mInstance, "mAudioModeServiceEntertainmentCallback");
        testAudioModeServiceEntertainmentCallback.dispatchAction(audiosourceId, clientID, action,
                testReasonInfo);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                requestEntertainmentSourceChangeStart(audiosourceId,
                        testAudioModeServiceEntertainmentCallback, clientID);
        Mockito.verify(testEntertainmentActionListener, Mockito.times(1)).
                onRequestEntertainmentAction(audiosourceId, action, testReasonInfo);
        testAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        Assert.assertEquals(0, testAudioModeRequestMap.size());
    }

    @Test
    public void MRL_5647_UT_02_unregisterEntertainmentRequest_null() throws Exception {
        int audiosourceId = 4;

        AudioModeManager.OnEntertainmentActionListener testEntertainmentActionListener = mock(
                AudioModeManager.OnEntertainmentActionListener.class);
        mInstance.requestSourceChangeStart(audiosourceId, testEntertainmentActionListener);

        ConcurrentHashMap<String, Object> testAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        Assert.assertEquals(1, testAudioModeRequestMap.size());

        IAudioModeServiceEntertainmentCallback testAudioModeServiceEntertainmentCallback =
                Whitebox.getInternalState(mInstance, "mAudioModeServiceEntertainmentCallback");
        testAudioModeServiceEntertainmentCallback.unregisterEntertainmentRequest("Test null");

        testAudioModeRequestMap =
                Whitebox.getInternalState(mInstance, "mAudioModeRequestMap");
        Assert.assertEquals(1, testAudioModeRequestMap.size());
    }

    /**
     * Testing the creation of AudioSettings from a parcel with nonzero values
     */
    @Test
    public void MRL_8369_UT_01_AudioSettingsCreateFromParcel() {
        Parcel parcel = PowerMockito.spy(new Parcel());
        Mockito.doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)      // fadePresent
                .doReturn(9)                                                // fade
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // balancePresent
                .doReturn(-4)                                               // balance
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // equalizerBassPresent
                .doReturn(-7)                                               // equalizerBass
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // equalizerMidPresent
                .doReturn(6)                                                // equalizerMid
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // eqTreblePresent
                .doReturn(3)                                                // equalizerTreble
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // spdAdjVolLevelPresent
                .doReturn(1)                                                // spdAdjVolLevel
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // surroundSoundPresent
                .doReturn(1)                                                // surroundSound
                .doReturn(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED)     // loudnessPresent
                .doReturn(1)                                                // loudness
                .doReturn(1)                                                // auxVolumeOffset
                .when(parcel).readInt();

        AudioModeManager.AudioSettings settings =
                AudioModeManager.AudioSettings.CREATOR.createFromParcel(parcel);

        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.fadePresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.balancePresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.equalizerBassPresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.equalizerMidPresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.equalizerTreblePresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED,
                settings.speedAdjustedVolumeLevelPresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.surroundSoundPresent);
        assertEquals(AudioModeManager.AUDIO_SETTING_VALUE_ENABLED, settings.loudnessPresent);

        assertEquals(9, settings.fade);
        assertEquals(-4, settings.balance);
        assertEquals(-7, settings.equalizerBass);
        assertEquals(6, settings.equalizerMid);
        assertEquals(3, settings.equalizerTreble);
        assertEquals(1, settings.speedAdjustedVolumeLevel);
        assertEquals(1, settings.surroundSoundEnabled);
        assertEquals(1, settings.loudnessEnabled);
        assertEquals(1, settings.auxVolumeOffset);
    }

    /**
     * Testing the creation of AudioSourceStateInfo from a parcel with nonzero values
     */
    @Test
    public void MRL_8369_UT_01_audioSourceStateInfoCreateFromParcel() {
        int audioSourceId = 5;

        Parcel parcel = PowerMockito.spy(new Parcel());
        Mockito.doReturn(audioSourceId)                                     // audioSourceId
                .doReturn(AudioModeManager.AUDIOSOURCE_STATE_WAIT)          // audioSourceState
                .doReturn(AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION)    // audioSourceType
                .doReturn(AudioModeManager.REASON_INTERRUPT)                // reason
                .doReturn(AudioModeManager.PRIORITY_TYPE_HFP)               // priorityType
                .when(parcel).readInt();

        AudioModeManager.AudioSourceStateInfo info =
                AudioModeManager.AudioSourceStateInfo.CREATOR.createFromParcel(parcel);

        assertEquals(audioSourceId, info.audioSourceId);
        assertEquals(AudioModeManager.AUDIOSOURCE_STATE_WAIT, info.audioSourceState);
        assertEquals(AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION, info.audioSourceType);
        assertEquals(AudioModeManager.REASON_INTERRUPT, info.reason);
        assertEquals(AudioModeManager.PRIORITY_TYPE_HFP, info.priorityType);
    }

    /**
     * Testing the creation of ResultIgnoringVolumeChange from a parcel with nonzero values
     */
    @Test
    public void MRL_8369_UT_01_resultIgnoringVolumeChangeCreateFromParcel() {
        Parcel parcel = PowerMockito.spy(new Parcel());
        Mockito.doReturn(AudioModeManager.IGNORE_STATE_ON)                  // statusVolumeGroup
                .doReturn(AudioModeManager.VOLUME_GROUP_VR)                 // volumeGroup
                .when(parcel).readInt();

        AudioModeManager.ResultIgnoringVolumeChange volumeChange =
                AudioModeManager.ResultIgnoringVolumeChange.CREATOR.createFromParcel(parcel);

        assertEquals(AudioModeManager.IGNORE_STATE_ON, volumeChange.statusVolumeGroup);
        assertEquals(AudioModeManager.VOLUME_GROUP_VR, volumeChange.volumeGroup);
    }

    /**
     * Testing the creation of VolumeInfo from a parcel with nonzero values
     */
    @Test
    public void MRL_8369_UT_01_volumeInfoCreateFromParcel() {
        int[] volumes = {1, 2, 3};

        Parcel parcel = PowerMockito.spy(new Parcel());
        Mockito.doReturn(volumes).when(parcel).createIntArray();
        Mockito.doReturn(AudioModeManager.VOLUME_GROUP_PHONE).when(parcel).readInt();

        AudioModeManager.VolumeInfo info =
                AudioModeManager.VolumeInfo.CREATOR.createFromParcel(parcel);

        assertEquals(AudioModeManager.VOLUME_GROUP_PHONE, info.currentVolumeGroup);
        assertArrayEquals(volumes, info.volume);
    }

    /**
     * Testing the creation of ReasonInfo from a parcel with nonzero values
     */
    @Test
    public void MRL_8369_UT_01_ReasonInfoCreateFromParcel() {
        int audioSourceId = 5;
        int[] infos = {101, 79};

        Parcel parcel = PowerMockito.spy(new Parcel());
        Mockito.doReturn(AudioModeManager.REASON_AUDIOMODE)                 // reason
                .doReturn(audioSourceId)                                    // activeEntertainment
                .when(parcel).readInt();
        Mockito.doReturn(infos).when(parcel).createIntArray();              // activeInformations

        AudioModeManager.ReasonInfo info =
                AudioModeManager.ReasonInfo.CREATOR.createFromParcel(parcel);

        assertEquals(AudioModeManager.REASON_AUDIOMODE, info.reason);
        assertEquals(audioSourceId, info.activeEntertainment);
        assertArrayEquals(infos, info.activeInformations);
    }

    @Test
    public void MRL_9438_CheckUsbSourceChangeAfterTA() throws RemoteException {
        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });

        AudioModeManager.OnTAActionListener listener
                = (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
            assertEquals(audioSourceId,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM);
            assertEquals(action, AudioModeManager.ACTION_START);
            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
        };
        mInstance.requestTAStart(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM, listener);

        mInstance.requestSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                (int audioSourceId, int action, AudioModeManager.ReasonInfo reasonInfo) -> {
                    assertEquals(audioSourceId, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                    assertEquals(action, AudioModeManager.ACTION_START);
                    assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                });
    }

    @Test
    public void MRL_15354_UT_001_registerSignalSourceEventCallback() throws RemoteException {

        AudioModeManager.OnSignalSourceStateListener listener = mock(
                AudioModeManager.OnSignalSourceStateListener.class);

        mInstance.registerSignalSourceEventCallback(listener);

        List<AudioModeManager.Callback<Integer>> signalSourceListeners =
                Whitebox.getInternalState(mInstance, "mSignalSourceListeners");

        assertTrue(!signalSourceListeners.isEmpty());
        mInstance.registerSignalSourceEventCallback(listener);
        assertTrue((signalSourceListeners.size() == 2));
    }

    @Test
    public void MRL_15354_UT_002_registerConfirmationToneEventCallback()
            throws RemoteException {

        AudioModeManager.OnConfirmationToneStateListener listener = mock(
                AudioModeManager.OnConfirmationToneStateListener.class);

        mInstance.registerConfirmationToneEventCallback(listener);

        List<AudioModeManager.Callback<Integer>> confirmationToneListeners =
                Whitebox.getInternalState(mInstance, "mConfirmationToneListeners");

        assertTrue(!confirmationToneListeners.isEmpty());
        mInstance.registerConfirmationToneEventCallback(listener);
        assertTrue((confirmationToneListeners.size() == 2));
    }

    @Test
    public void MRL_15354_UT_003_registerAlertEventCallback() throws RemoteException {

        AudioModeManager.OnAlertStateListener listener = mock(
                AudioModeManager.OnAlertStateListener.class);

        mInstance.registerAlertEventCallback(listener);

        List<AudioModeManager.Callback<Integer>> alertListeners =
                Whitebox.getInternalState(mInstance, "mAlertListeners");

        assertTrue(!alertListeners.isEmpty());
        mInstance.registerAlertEventCallback(listener);
        assertTrue(alertListeners.size() == 2);
    }

    @Test
    public void MRL_15354_UT_004_unregisterSignalSourceEventCallback() throws RemoteException {

        AudioModeManager.OnSignalSourceStateListener listener = mock(
                AudioModeManager.OnSignalSourceStateListener.class);

        List<AudioModeManager.Callback<Integer>> signalSourceListeners =
                Whitebox.getInternalState(mInstance, "mSignalSourceListeners");

        mInstance.registerSignalSourceEventCallback(listener);
        mInstance.registerSignalSourceEventCallback(listener);

        assertTrue(signalSourceListeners.size() == 2);

        mInstance.unregisterSignalSourceEventCallback(listener);

        assertTrue(signalSourceListeners.size() == 1);
        mInstance.unregisterSignalSourceEventCallback(listener);

        assertTrue(signalSourceListeners.isEmpty());
    }

    @Test
    public void MRL_15354_UT_005_unregisterSignalSourceEventCallbackException()
            throws RemoteException {

        Mockito.doThrow(new RemoteException()).when(
                mIAudioModeService).unregisterOnSignalSourceNotification(any());

        AudioModeManager.OnSignalSourceStateListener listener = mock(
                AudioModeManager.OnSignalSourceStateListener.class);

        mInstance.registerSignalSourceEventCallback(listener);
        mInstance.unregisterSignalSourceEventCallback(listener);
    }

    @Test
    public void MRL_15354_UT_006_unregisterConfirmationToneEventCallback()
            throws RemoteException {

        AudioModeManager.OnConfirmationToneStateListener listener = mock(
                AudioModeManager.OnConfirmationToneStateListener.class);

        List<AudioModeManager.Callback<Integer>> confirmationToneListeners =
                Whitebox.getInternalState(mInstance, "mConfirmationToneListeners");

        mInstance.registerConfirmationToneEventCallback(listener);
        mInstance.registerConfirmationToneEventCallback(listener);

        assertTrue(confirmationToneListeners.size() == 2);

        mInstance.unregisterConfirmationToneEventCallback(listener);

        assertTrue(confirmationToneListeners.size() == 1);
        mInstance.unregisterConfirmationToneEventCallback(listener);

        assertTrue(confirmationToneListeners.isEmpty());
    }

    @Test
    public void MRL_15354_UT_007_unregisterConfirmationToneEventCallbackException()
            throws RemoteException {

        Mockito.doThrow(new RemoteException()).when(
                mIAudioModeService).unregisterOnConfirmationToneNotification(any());

        AudioModeManager.OnConfirmationToneStateListener listener = mock(
                AudioModeManager.OnConfirmationToneStateListener.class);

        mInstance.registerConfirmationToneEventCallback(listener);
        mInstance.unregisterConfirmationToneEventCallback(listener);
    }


    @Test
    public void MRL_15354_UT_008_unregisterAlertEventCallback() throws RemoteException {

        AudioModeManager.OnAlertStateListener listener = mock(
                AudioModeManager.OnAlertStateListener.class);

        List<AudioModeManager.Callback<Integer>> alertListeners =
                Whitebox.getInternalState(mInstance, "mAlertListeners");

        mInstance.registerAlertEventCallback(listener);
        mInstance.registerAlertEventCallback(listener);

        assertTrue(alertListeners.size() == 2);

        mInstance.unregisterAlertEventCallback(listener);

        assertTrue(alertListeners.size() == 1);
        mInstance.unregisterAlertEventCallback(listener);

        assertTrue(alertListeners.isEmpty());
    }

    @Test
    public void MRL_15354_UT_009_unregisterAlertEventCallbackException()
            throws RemoteException {

        Mockito.doThrow(new RemoteException()).when(
                mIAudioModeService).unregisterOnAlertNotification(any());

        AudioModeManager.OnAlertStateListener listener = mock(
                AudioModeManager.OnAlertStateListener.class);

        mInstance.registerAlertEventCallback(listener);
        mInstance.unregisterAlertEventCallback(listener);
    }

    @Test
    public void MRL_15354_UT_010_createSignalSourceEventCallback() throws RemoteException {

        AudioModeManager.OnSignalSourceStateListener testSignalSourceStateListener = mock(
                AudioModeManager.OnSignalSourceStateListener.class);

        mInstance.registerSignalSourceEventCallback(testSignalSourceStateListener);
        IAudioModeServiceIntegerCallback testSignalSourceEventCallback =
                Whitebox.getInternalState(mInstance, "mSignalSourceEventCallback");
        testSignalSourceEventCallback.onSuccess(1);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnSignalSourceNotification(testSignalSourceEventCallback);
    }

    @Test
    public void MRL_15354_UT_011_createSignalSourceEventCallbackException()
            throws Exception {

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnSignalSourceNotification(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnSignalSourceStateListener testSignalSourceStateListener =
                spy(new AudioModeManager.OnSignalSourceStateListener() {
                    @Override
                    public void onSignalSourceChanged(int result) {
                        throw new ClassCastException("Test msg");
                    }
                });

        mInstance.registerSignalSourceEventCallback(testSignalSourceStateListener);

        IAudioModeServiceIntegerCallback testSignalSourceEventCallback =
                Whitebox.getInternalState(mInstance, "mSignalSourceEventCallback");
        testSignalSourceEventCallback.onSuccess(1);
        testSignalSourceEventCallback.onFailure(TestConstants.PASSED);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnSignalSourceNotification(testSignalSourceEventCallback);
        Mockito.verify(testSignalSourceStateListener, Mockito.times(1)).
                onSignalSourceChanged(1);
    }

    @Test
    public void MRL_15354_UT_012_createConfirmationToneEventCallback() throws RemoteException {

        AudioModeManager.OnConfirmationToneStateListener testConfirmationToneStateListener = mock(
                AudioModeManager.OnConfirmationToneStateListener.class);

        mInstance.registerConfirmationToneEventCallback(testConfirmationToneStateListener);
        IAudioModeServiceIntegerCallback testConfirmationToneEventCallback =
                Whitebox.getInternalState(mInstance, "mConfirmationToneEventCallback");
        testConfirmationToneEventCallback.onSuccess(1);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnConfirmationToneNotification(testConfirmationToneEventCallback);
    }

    @Test
    public void MRL_15354_UT_013_createConfirmationToneEventException()
            throws Exception {

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnConfirmationToneNotification(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnConfirmationToneStateListener testConfirmationToneStateListener =
                spy(new AudioModeManager.OnConfirmationToneStateListener() {
                    @Override
                    public void onConfirmationToneChanged(int result) {
                        throw new ClassCastException("Test msg");
                    }
                });

        mInstance.registerConfirmationToneEventCallback(testConfirmationToneStateListener);

        IAudioModeServiceIntegerCallback testConfirmationToneEventCallback =
                Whitebox.getInternalState(mInstance, "mConfirmationToneEventCallback");
        testConfirmationToneEventCallback.onSuccess(1);
        testConfirmationToneEventCallback.onFailure(TestConstants.PASSED);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnConfirmationToneNotification(testConfirmationToneEventCallback);
        Mockito.verify(testConfirmationToneStateListener, Mockito.times(1)).
                onConfirmationToneChanged(1);
    }

    @Test
    public void MRL_15354_UT_014_createAlertEventCallback() throws RemoteException {

        AudioModeManager.OnAlertStateListener testAlertStateListener = mock(
                AudioModeManager.OnAlertStateListener.class);

        mInstance.registerAlertEventCallback(testAlertStateListener);
        IAudioModeServiceIntegerCallback testAlertStateEventCallback =
                Whitebox.getInternalState(mInstance, "mAlertEventCallback");
        testAlertStateEventCallback.onSuccess(1);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnAlertNotification(testAlertStateEventCallback);
    }

    @Test
    public void MRL_15354_UT_015_createAlertEventCallbackException()
            throws Exception {

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnAlertNotification(
                notNull(IAudioModeServiceIntegerCallback.class));

        AudioModeManager.OnAlertStateListener testAlertStateListener =
                spy(new AudioModeManager.OnAlertStateListener() {
                    @Override
                    public void onAlertChanged(int result) {
                        throw new ClassCastException("Test msg");
                    }
                });

        mInstance.registerAlertEventCallback(testAlertStateListener);

        IAudioModeServiceIntegerCallback testAlertEventCallback =
                Whitebox.getInternalState(mInstance, "mAlertEventCallback");
        testAlertEventCallback.onSuccess(1);
        testAlertEventCallback.onFailure(TestConstants.PASSED);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnAlertNotification(testAlertEventCallback);
        Mockito.verify(testAlertStateListener, Mockito.times(1)).
                onAlertChanged(1);
    }

    /**
     * Test normal case for forcible source change
     *
     * @throws Exception       on verifyPrivate issues
     * @throws RemoteException on issues with requests to AudioModeService
     */
    @Test
    public void MRL_22415_UT_01_requestForceSourceChangeStart() throws Exception {
        final int ENT_USB_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        final int ENT_BTA_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA;
        final String[] clientIdUSB = new String[1];
        callNumber = 0;
        final IAudioModeServiceEntertainmentCallback.Stub[]
                iOnEntertainmentActionListenerCallback =
                new IAudioModeServiceEntertainmentCallback.Stub[1];

        /* Answer on source change */
        doAnswer((InvocationOnMock invocation) -> {
            ++callNumber;

            iOnEntertainmentActionListenerCallback[0] =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;
            clientIdUSB[0] = (String) invocation.getArguments()[2];

            iOnEntertainmentActionListenerCallback[0].dispatchAction(ENT_USB_SOURCE,
                    clientIdUSB[0], AudioModeManager.ACTION_START,
                    reasonInfo);

            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        /* Answer on force source change */
        doAnswer((InvocationOnMock invocation) -> {
            ++callNumber;

            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;

            iOnEntertainmentActionListenerCallback[0].dispatchAction(ENT_USB_SOURCE,
                    clientIdUSB[0],
                    AudioModeManager.ACTION_STOP, reasonInfo);

            iOnEntertainmentActionListenerCallback[0].dispatchAction(ENT_BTA_SOURCE,
                    (String) invocation.getArguments()[2],
                    AudioModeManager.ACTION_START, reasonInfo);

            return null;
        }).when(mIAudioModeService).requestForceSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        AudioModeManager.OnEntertainmentActionListener listener =
                (audioSourceId, action, reasonInfo) -> {
                    switch (callNumber) {
                        case 1:
                            assertEquals(ENT_USB_SOURCE,
                                    audioSourceId);
                            assertEquals(AudioModeManager.ACTION_START, action);
                            assertEquals(AudioModeManager.REASON_SOURCE_CHANGE, reasonInfo
                                    .reason);
                            break;
                        case 2:
                            assertEquals(ENT_USB_SOURCE, audioSourceId);
                            assertEquals(AudioModeManager.ACTION_STOP, action);
                            assertEquals(AudioModeManager.REASON_SOURCE_CHANGE, reasonInfo
                                    .reason);
                            break;
                    }
                };

        AudioModeManager.OnEntertainmentActionListener forceListener =
                (audioSourceId, action, reasonInfo) -> {
                    if (callNumber == 2) {
                        assertEquals(ENT_BTA_SOURCE,
                                audioSourceId);
                        assertEquals(AudioModeManager.ACTION_START, action);
                        assertEquals(AudioModeManager.REASON_SOURCE_CHANGE, reasonInfo.reason);
                    }
                };

        /* Start ENT source */
        mInstance.requestSourceChangeStart(ENT_USB_SOURCE,
                listener);
        verifyPrivate(mInstance, times(1)).invoke(
                "registerAudioIdRequest", any());

        /* Force ENT source change start after profile changed */
        mInstance.requestForceSourceChangeStart(ENT_BTA_SOURCE,
                forceListener);
        verifyPrivate(mInstance, times(2)).invoke(
                "registerAudioIdRequest", any());
    }

    /**
     * Test forcible source change on the same source id
     *
     * @throws Exception       on verifyPrivate issues
     * @throws RemoteException on issues with requests to AudioModeService
     */
    @Test
    public void MRL_22415_UT_02_requestForceSourceChangeStart() throws Exception {
        doAnswer((InvocationOnMock invocation) -> {
            ++callNumber;

            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;

            // Simulate that dispatch action doesn't called first time
            if (callNumber != 1) {
                iOnEntertainmentActionListenerCallback.dispatchAction(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                        (String) invocation.getArguments()[2],
                        AudioModeManager.ACTION_START, reasonInfo
                );
            }

            return null;
        }).when(mIAudioModeService).requestForceSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        AudioModeManager.OnEntertainmentActionListener listener =
                (audioSourceId, action, reasonInfo) -> {
                    switch (callNumber) {
                        case 1:
                            fail("Shouldn't be called");
                            break;
                        case 2:
                            assertEquals(audioSourceId,
                                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3);
                            assertEquals(action, AudioModeManager.ACTION_START);
                            assertEquals(reasonInfo.reason, AudioModeManager.REASON_SOURCE_CHANGE);
                            break;
                        default:
                            fail("Should be called");
                    }
                };

        mInstance.requestForceSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                listener);
        mInstance.requestForceSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                listener);
        mInstance.requestForceSourceChangeStart(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                listener);
    }

    /**
     * Test RemoteException handling on force source change start call
     *
     * @throws Exception       on verifyPrivate issues
     * @throws RemoteException on issues with requests to AudioModeService
     */
    @Test
    public void MRL_22415_UT_03_requestForceSourceChangeStartRemoteException() throws Exception {
        final int ENT_USB_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
        final int ENT_BTA_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA;

        doAnswer((InvocationOnMock invocation) -> {

            IAudioModeServiceEntertainmentCallback.Stub iOnEntertainmentActionListenerCallback =
                    (IAudioModeServiceEntertainmentCallback.Stub) invocation.getArguments()[1];
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = AudioModeManager.REASON_SOURCE_CHANGE;

            iOnEntertainmentActionListenerCallback.dispatchAction(ENT_USB_SOURCE,
                    (String) invocation.getArguments()[2], AudioModeManager.ACTION_START,
                    reasonInfo);


            return null;
        }).when(mIAudioModeService).requestEntertainmentSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        AudioModeManager.OnEntertainmentActionListener listener =
                (audioSourceId, action, reasonInfo) -> {
                    assertEquals(ENT_USB_SOURCE, audioSourceId);
                    assertEquals(AudioModeManager.ACTION_START, action);
                    assertEquals(AudioModeManager.REASON_SOURCE_CHANGE, reasonInfo.reason);
                };

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).requestForceSourceChangeStart(anyInt(),
                notNull(IAudioModeServiceEntertainmentCallback.Stub.class), anyString());

        /* Start ENT source */
        mInstance.requestSourceChangeStart(ENT_USB_SOURCE, listener);
        verifyPrivate(mInstance, times(1)).invoke(
                "registerAudioIdRequest", any());

        DLog testDLog = initDLog();
        /* Force ENT source change start after profile changed*/
        mInstance.requestForceSourceChangeStart(ENT_BTA_SOURCE, listener);
        verifyPrivate(mInstance, times(2)).invoke(
                "registerAudioIdRequest", any());

        Mockito.verify(testDLog, Mockito.times(1)).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18212),
                anyInt(), anyObject());
    }

    @Test
    public void MRL_23476_UT_01_registerOnVolumeExtendedChangeListener() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnVolumeExtendedStateListener listener =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(10, volumeLevel);
                    assertEquals(AudioModeManager.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION, reason);
                    assertEquals(AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT,
                            volumeLimitStatus);
                };

        mInstance.registerOnVolumeChangeListener(listener);
        mIAMSOnVolumeStateListener.onSuccess(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                10, AudioModeManager.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION,
                AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT);

        Mockito.verify(testDLog).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18216),
                anyInt(),
                any(AudioModeManager.OnVolumeExtendedStateListener.class));
        Mockito.verify(testDLog).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18143),
                anyInt());
        Mockito.verify(testDLog).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18213),
                anyInt(),
                eq(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT),
                eq(10),
                eq(AudioModeManager.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION),
                eq(AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT));
        Mockito.verify(testDLog).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18214),
                anyInt(),
                any(AudioModeManager.OnVolumeExtendedStateListener.class));
        Mockito.verifyNoMoreInteractions(testDLog);
    }

    @Test
    public void MRL_23476_UT_02_registerOnVolumeExtendedChangeListener() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnVolumeExtendedStateListener listener =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    throw new RuntimeException();
                };

        mInstance.registerOnVolumeChangeListener(listener);
        mIAMSOnVolumeStateListener.onSuccess(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                10, AudioModeManager.VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST,
                AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT);

        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18215),
                anyInt(),
                eq(formatDLogStr("java.lang.RuntimeException")), anyString(), anyString(),
                anyString());
    }

    @Test
    public void MRL_23476_UT_03_unregisterOnVolumeExtendedChangeListenerSingle() throws Exception {
        AudioModeManager.OnVolumeExtendedStateListener listener =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };
        mInstance.registerOnVolumeChangeListener(listener);
        mInstance.unregisterOnVolumeChangeListener(listener);

        Mockito.verify(mIAudioModeService).unregisterOnVolumeChangeListenerCallback(any());
    }

    @Test
    public void MRL_23476_UT_04_unregisterOnVolumeExtendedChangeListenerMany() throws Exception {
        AudioModeManager.OnVolumeStateListener listener =
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };

        AudioModeManager.OnVolumeExtendedStateListener listenerExtended1 =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };

        AudioModeManager.OnVolumeExtendedStateListener listenerExtended2 =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };

        mInstance.registerOnVolumeChangeListener(listener); // register AMS callback here
        mInstance.registerOnVolumeChangeListener(listenerExtended1);
        mInstance.registerOnVolumeChangeListener(listenerExtended2);
        mInstance.unregisterOnVolumeChangeListener(listener);
        mInstance.unregisterOnVolumeChangeListener(listenerExtended1);
        mInstance.unregisterOnVolumeChangeListener(listenerExtended2); // unregister AMS callback

        verify(mIAudioModeService).registerOnVolumeChangeListenerCallback(any());
        verify(mIAudioModeService).unregisterOnVolumeChangeListenerCallback(any());
        verifyNoMoreInteractions(mIAudioModeService);
    }

    @Test
    public void MRL_23476_UT_05_unregisterOnVolumeExtendedChangeListenerError() throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnVolumeExtendedStateListener listener =
                (int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus) -> {
                    fail(TestConstants.FAIL_MESSAGE);
                };

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).unregisterOnVolumeChangeListenerCallback(
                notNull(IAudioModeServiceVolumeNotificationCallback.Stub.class));

        mInstance.registerOnVolumeChangeListener(listener);
        mInstance.unregisterOnVolumeChangeListener(listener);

        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18218),
                anyInt(),
                any(RemoteException.class));
    }

    @Test
    public void MRL_23476_UT_06_registerOnVolumeChangeListenerByUser() throws Exception {
        AudioModeManager.OnVolumeStateListener listener =
                (int volumeGroup, int volumeLevel, boolean changedByUser) -> {
                    assertEquals(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeGroup);
                    assertEquals(10, volumeLevel);
                    assertFalse(changedByUser);
                };

        mInstance.registerOnVolumeChangeListener(listener);
        mIAMSOnVolumeStateListener.onSuccess(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                10, AudioModeManager.VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION,
                AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT);
    }

    @Test
    public void MRL_58330_UT_003_registerOnEndPointStreamChangeListener() throws RemoteException {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        mInstance.registerOnEndPointStreamChangeListener(listener);

        verify(mIAudioModeService).registerOnAudioModeServiceEndPointNotificationCallback(
                anyObject());
    }

    @Test
    public void MRL_58330_UT_003_registerOnEndPointStreamChangeListener_nonNull()
            throws RemoteException {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        mInstance.registerOnEndPointStreamChangeListener(listener);
        mInstance.registerOnEndPointStreamChangeListener(listener);

        verify(mIAudioModeService, times(1)).registerOnAudioModeServiceEndPointNotificationCallback(
                anyObject());
    }

    @Test
    public void MRL_58330_UT_003_unregisterOnEndPointStreamChangeListener() throws RemoteException {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        mInstance.registerOnEndPointStreamChangeListener(listener);
        mInstance.unregisterOnEndPointStreamChangeListener(listener);
        verify(mIAudioModeService).unregisterOnAudioModeServiceEndPointNotificationCallback(
                anyObject());
    }

    @Test
    public void MRL_58330_UT_003_unregisterOnEndPointStreamChangeListener_wrongListener()
            throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        AudioModeManager.OnEndPointStreamChangeListener listener2 = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        mInstance.registerOnEndPointStreamChangeListener(listener);
        mInstance.unregisterOnEndPointStreamChangeListener(listener2);
        verify(mIAudioModeService,
                never()).unregisterOnAudioModeServiceEndPointNotificationCallback(
                anyObject());
        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18233));
    }

    @Test
    public void MRL_58330_UT_003_unregisterOnEndPointStreamChangeListener_remoteException()
            throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).unregisterOnAudioModeServiceEndPointNotificationCallback(
                notNull(IAudioModeServiceEndPointNotificationCallback.Stub.class));

        mInstance.registerOnEndPointStreamChangeListener(listener);
        mInstance.unregisterOnEndPointStreamChangeListener(listener);
        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18230),
                anyInt(),
                any(RemoteException.class));
    }

    @Test
    public void MRL_58330_UT_003_registerOnEndPointStreamChangeListener_remoteException()
            throws Exception {
        DLog testDLog = initDLog();
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnAudioModeServiceEndPointNotificationCallback(
                notNull(IAudioModeServiceEndPointNotificationCallback.Stub.class));

        mInstance.registerOnEndPointStreamChangeListener(listener);
        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18229),
                anyInt(),
                any(RemoteException.class));
    }

    @Test
    public void MRL_58330_UT_003_setEndPointStreamChangeResult() throws Exception {
        DLog testDLog = initDLog();
        assertEquals(mInstance.setEndPointStreamChangeResult(0), 1);
        Mockito.verify(testDLog).w(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18234));
    }

    @Test
    public void MRL_58330_UT_003_setEndPointStreamChangeResult_ok() throws Exception {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        assertEquals(mInstance.setEndPointStreamChangeResult(0), 0);
    }

    @Test
    public void MRL_58330_UT_03_endPointDispatchNotification() throws Exception {
        final int END_POINT_NO_ERROR = 0;
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        DLog testDLog = initDLog();
        PausableThreadPoolExecutor mSingleThreadPoolExecutor =
                PausableThreadPoolExecutor.newThreadPoolExecutor(1);
        doAnswer((InvocationOnMock invocation) -> {
            mSingleThreadPoolExecutor.execute(() -> {
                IAudioModeServiceEndPointNotificationCallback.Stub iEndPointNotificationCallback =
                        (IAudioModeServiceEndPointNotificationCallback.Stub) invocation.getArguments()[0];
                try {
                    iEndPointNotificationCallback.dispatchNotification(
                            AudioModeManager.END_POINT_START);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            });
            return null;
        }).when(mIAudioModeService).registerOnAudioModeServiceEndPointNotificationCallback(
                anyObject());

        mInstance.registerOnEndPointStreamChangeListener(listener);
        verify(listener, timeout(1000)).onEndPointStreamChangeAction(
                AudioModeManager.END_POINT_START);
        verify(testDLog, timeout(1000)).i(eq(DLog.LOG_ID_AUDIOMODEMANAGER_18227), anyInt(),
                anyString());
        mInstance.setEndPointStreamChangeResult(END_POINT_NO_ERROR);
        mSingleThreadPoolExecutor.shutdown();
        assertTrue(mSingleThreadPoolExecutor.awaitTermination(1, TimeUnit.SECONDS));
    }

    @Test
    public void MRL_58330_UT_004_setEndPointStreamChangeResult_InvalidAction() throws Exception {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);

        switchGen5Features(mInstance, TestConstants.GEN5_FEATURES_ON);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        assertEquals(0,
                mInstance.setEndPointStreamChangeResult(TestConstants.ILLEGAL_VALUE_1));

        switchGen5Features(mInstance, TestConstants.GEN5_FEATURES_OFF);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        assertEquals(0,
                mInstance.setEndPointStreamChangeResult(TestConstants.ILLEGAL_VALUE_1));
    }

    @Test
    public void MRL_58330_UT_005_setEndPointStreamChangeResult_Second_Attempt_Error()
            throws Exception {
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        Whitebox.setInternalState(mInstance, "mIsEndPointStartFirstAttempt", false);
        assertEquals(0,
                mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR));
    }

    @Test
    public void MRL_44745_UT_001_requestSurroundSoundAvailable() throws Exception {
        final int RESULT = AudioModeManager.SURROUND_AVAILABLE_FALSE;
        AudioModeManager.Callback<Integer> integerCallback = (e, value) -> {
            assertEquals(RESULT, (long) value);
            assertNull(e);
        };
        doAnswer(invocation -> {
            IAudioModeServiceIntegerCallback callback
                    = (IAudioModeServiceIntegerCallback) invocation.getArguments()[0];
            callback.onSuccess(RESULT);
            return null;
        }).when(mIAudioModeService).requestSurroundSoundAvailable(anyObject());
        mInstance.requestSurroundSoundAvailable(integerCallback);
        Mockito.verify(mIAudioModeService).requestSurroundSoundAvailable(any());

        final String MSG = "Failure";
        integerCallback = (e, value) -> {
            assertNull(value);
            assertNotNull(e);
        };
        doAnswer(invocation -> {
            IAudioModeServiceIntegerCallback callback
                    = (IAudioModeServiceIntegerCallback) invocation.getArguments()[0];
            callback.onFailure(MSG);
            return null;
        }).when(mIAudioModeService).requestSurroundSoundAvailable(anyObject());
        mInstance.requestSurroundSoundAvailable(integerCallback);
        Mockito.verify(mIAudioModeService, times(2)).requestSurroundSoundAvailable(any());

        doThrow(new RemoteException())
                .when(mIAudioModeService).requestSurroundSoundAvailable(anyObject());
        mInstance.requestSurroundSoundAvailable(integerCallback);
    }

    @Test
    public void MRL_44745_UT_002_registerOnSurroundSoundAvailableListener() throws Exception {
        final int RESULT = AudioModeManager.SURROUND_AVAILABLE_FALSE;
        AudioModeManager.Callback<Integer> integerCallback = (e, value) -> {
            assertEquals(RESULT, (long) value);
            assertNull(e);
        };
        doAnswer(invocation -> {
            IAudioModeServiceIntegerCallback callback
                    = (IAudioModeServiceIntegerCallback) invocation.getArguments()[0];
            callback.onFailure(null);
            return null;
        }).when(mIAudioModeService).registerOnSurroundSoundAvailableListener(anyObject());
        mInstance.registerOnSurroundSoundAvailableListener(integerCallback);
        verify(mIAudioModeService).registerOnSurroundSoundAvailableListener(anyObject());

        IAudioModeServiceIntegerCallback callback = Whitebox.getInternalState(
                mInstance, "mOnSurroundSoundAvailableListener");
        callback.onSuccess(RESULT);

        mInstance.unregisterOnSurroundSoundAvailableListener(integerCallback);
        RemoteException re = spy(new RemoteException());
        doThrow(re).when(mIAudioModeService).registerOnSurroundSoundAvailableListener(anyObject());
        integerCallback = (e, value) -> {
            assertEquals(re, e);
        };
        mInstance.registerOnSurroundSoundAvailableListener(integerCallback);
        verify(mIAudioModeService, times(2)).registerOnSurroundSoundAvailableListener(anyObject());
        mInstance.registerOnSurroundSoundAvailableListener(integerCallback);
    }

    @Test
    public void MRL_44745_UT_003_unregisterOnSurroundSoundAvailableListener() throws Exception {
        AudioModeManager.Callback<Integer> integerCallback = mock(AudioModeManager.Callback.class);
        mInstance.unregisterOnSurroundSoundAvailableListener(integerCallback);
        verify(mIAudioModeService).unregisterOnSurroundSoundAvailableListener(anyObject());
        RemoteException re = spy(new RemoteException());
        doThrow(re).when(mIAudioModeService).unregisterOnSurroundSoundAvailableListener(anyObject());
        doAnswer(invocation -> {
            assertEquals(re, invocation.getArguments()[0]);
            return null;
        }).when(integerCallback).onResponse(anyObject(), anyInt());
        mInstance.unregisterOnSurroundSoundAvailableListener(integerCallback);
        verify(mIAudioModeService, times(2)).unregisterOnSurroundSoundAvailableListener(anyObject());

        mInstance.registerOnSurroundSoundAvailableListener(mock(AudioModeManager.Callback.class));
        mInstance.registerOnSurroundSoundAvailableListener(mock(AudioModeManager.Callback.class));
        mInstance.unregisterOnSurroundSoundAvailableListener(mock(AudioModeManager.Callback.class));
        verify(mIAudioModeService, times(2)).unregisterOnSurroundSoundAvailableListener(anyObject());
    }

    @Test
    public void MRL_69803_UT_001_registerAudioSettingsEventCallback() throws RemoteException {

        AudioModeManager.OnAudioSettingsChangedListener listener = mock(
                AudioModeManager.OnAudioSettingsChangedListener.class);

        mInstance.registerOnAudioSettingsChangedListener(listener);

        List<AudioModeManager.Callback<Integer>> listeners =
                Whitebox.getInternalState(mInstance, "mAudioSettingsListeners");

        assertTrue(!listeners.isEmpty());
        mInstance.registerOnAudioSettingsChangedListener(listener);
        assertTrue(listeners.size() == 2);
    }

    @Test
    public void MRL_69803_UT_002_unregisterAudioSettingsEventCallback() throws RemoteException {

        AudioModeManager.OnAudioSettingsChangedListener listener = mock(
                AudioModeManager.OnAudioSettingsChangedListener.class);

        List<AudioModeManager.Callback<Integer>> listeners =
                Whitebox.getInternalState(mInstance, "mAudioSettingsListeners");

        mInstance.registerOnAudioSettingsChangedListener(listener);
        mInstance.registerOnAudioSettingsChangedListener(listener);

        assertTrue(listeners.size() == 2);

        mInstance.unregisterOnAudioSettingsChangedListener(listener);

        assertTrue(listeners.size() == 1);
        mInstance.unregisterOnAudioSettingsChangedListener(listener);

        assertTrue(listeners.isEmpty());
    }

    @Test
    public void MRL_69803_UT_003_unregisterAudioSettingsEventCallbackException()
            throws RemoteException {

        Mockito.doThrow(new RemoteException()).when(
                mIAudioModeService).unregisterOnAudioSettingsChangedListener(any());

        AudioModeManager.OnAudioSettingsChangedListener listener = mock(
                AudioModeManager.OnAudioSettingsChangedListener.class);

        mInstance.registerOnAudioSettingsChangedListener(listener);
        mInstance.unregisterOnAudioSettingsChangedListener(listener);
    }

    @Test
    public void MRL_69803_UT_004_createAudioSettingsEventCallback() throws RemoteException {

        AudioModeManager.OnAudioSettingsChangedListener testAudioSettingsStateListener = mock(
                AudioModeManager.OnAudioSettingsChangedListener.class);

        mInstance.registerOnAudioSettingsChangedListener(testAudioSettingsStateListener);
        IAudioModeServiceAudioSettingsCallback testAudioSettingsChangedCallback =
                Whitebox.getInternalState(mInstance, "mAudioSettingsChangedCallback");
        testAudioSettingsChangedCallback.onSuccess(new AudioModeManager.AudioSettings());

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnAudioSettingsChangedListener(testAudioSettingsChangedCallback);
    }


    @Test
    public void MRL_69803_UT_005_createAudioSettingsEventCallbackException()
            throws Exception {

        doAnswer((InvocationOnMock invocation) -> {
            throw new RemoteException();
        }).when(mIAudioModeService).registerOnAudioSettingsChangedListener(
                notNull(IAudioModeServiceAudioSettingsCallback.class));

        AudioModeManager.OnAudioSettingsChangedListener testAudioSettingsStateListener =
                spy(new AudioModeManager.OnAudioSettingsChangedListener() {
                    @Override
                    public void onAudioSettingsChanged(AudioModeManager.AudioSettings result) {
                        throw new ClassCastException("Test msg");
                    }
                });

        mInstance.registerOnAudioSettingsChangedListener(testAudioSettingsStateListener);

        IAudioModeServiceAudioSettingsCallback testAudioSettingsChangedCallback =
                Whitebox.getInternalState(mInstance, "mAudioSettingsChangedCallback");
        AudioModeManager.AudioSettings audioSettings = new AudioModeManager.AudioSettings();
        testAudioSettingsChangedCallback.onSuccess(audioSettings);
        testAudioSettingsChangedCallback.onFailure(TestConstants.PASSED);

        Mockito.verify(mIAudioModeService, Mockito.times(1)).
                registerOnAudioSettingsChangedListener(testAudioSettingsChangedCallback);
        Mockito.verify(testAudioSettingsStateListener, Mockito.times(1)).
                onAudioSettingsChanged(audioSettings);
    }

    @Test
    public void REF_23662_UT_001_test_classifyType() throws Exception {
        assertEquals(Whitebox.invokeMethod(mInstance, TestConstants.CLASSIFY_TYPE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB),
                AudioModeManager.TEL_32);

        assertEquals(Whitebox.invokeMethod(mInstance, TestConstants.CLASSIFY_TYPE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB),
                AudioModeManager.TEL_48);

        assertEquals(Whitebox.invokeMethod(mInstance, TestConstants.CLASSIFY_TYPE,
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION),
                AudioModeManager.TEL_VR);
    }

    @Test
    public void CACSS_16124_UT_001_test_setEndPointStreamChangeResult_NO_ERROR()
            throws RemoteException {
        when(mIAudioModeService.isGen5FeaturesActive()).thenReturn(true);
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        assertEquals(mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_NO_ERROR)
                , 0);
    }

    @Test
    public void CACSS_16124_UT_002_test_setEndPointStreamChangeResult_SECOND_ATTEMPT() {
        switchGen5Features(mInstance, TestConstants.GEN5_FEATURES_ON);
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        Whitebox.setInternalState(mInstance, TestConstants.END_POINT_START_FIRST_ATTEMPT, false);
        mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR);
        assertEquals(mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR)
                , 0);
    }

    @Test
    public void CACSS_16124_UT_003_test_setEndPointStreamChangeResult_SECOND_ATTEMPT_with_STOP() {
        switchGen5Features(mInstance, TestConstants.GEN5_FEATURES_ON);
        AudioModeManager.OnEndPointStreamChangeListener listener = mock(
                AudioModeManager.OnEndPointStreamChangeListener.class);
        mInstance.registerOnEndPointStreamChangeListener(listener);
        Whitebox.setInternalState(mInstance, TestConstants.END_POINT_START_FIRST_ATTEMPT, true);
        Whitebox.setInternalState(mInstance, "mEndPointStreamCurrentAction",
                AudioModeManager.END_POINT_STOP);
        mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR);
        assertEquals(mInstance.setEndPointStreamChangeResult(AudioModeManager.END_POINT_OTHER_ERROR)
                , 0);
    }
}
