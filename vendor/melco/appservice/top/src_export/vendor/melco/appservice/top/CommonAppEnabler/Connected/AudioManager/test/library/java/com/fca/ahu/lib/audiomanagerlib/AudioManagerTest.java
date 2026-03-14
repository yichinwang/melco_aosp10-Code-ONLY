/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.audiomanagerlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.ahu.lib.audiomanagerlib.AudioManager;
import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnect.managers.IAudioManager.FcaIAudioCallback;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class, ParcelAudioPlaybackInfo.class, ParcelAudioSettings.class,
        ParcelRadioDataSystem.class})
public class AudioManagerTest {

    @Mock private IFcaAudioService mIFcaAudioServiceMock;
    @Mock private ParcelAudioPlaybackInfo mParcelAudioPlaybackInfoMock;
    @Mock private ParcelAudioSettings mParcelAudioSettingsMock;
    @Mock private ParcelRadioDataSystem mParcelRadioDataSystemMock;
    @Mock private FcaIAudioCallback mFcaIAudioCallbackMock;

    @Captor ArgumentCaptor<IFcaIAudioCallback> mIFcaIAudioCallbackCaptor;

    private final double DOUBLE_ZERO = 0.0;

    private AudioManager mAudioManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mAudioManager = new AudioManager(mIFcaAudioServiceMock);
    }

    private IFcaIAudioCallback captureFcaIAudioCallback() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock);
        verify(mIFcaAudioServiceMock).registerAudioCallback(mIFcaIAudioCallbackCaptor.capture());
        return mIFcaIAudioCallbackCaptor.getValue();
    }

    @Test
    public void REF_13981_UT_001_constructorTest() {
        assertNotNull(new AudioManager(mIFcaAudioServiceMock));
    }

    @Test
    public void REF_13981_UT_002_getManagerVersion() {
        assertEquals(mAudioManager.getManagerVersion(), IAudioManager.version);
    }

    @Test
    public void REF_13981_UT_003_getAudioPlaybackStatus() throws Exception {
        when(mIFcaAudioServiceMock.getAudioPlaybackStatus()).thenReturn(
                mParcelAudioPlaybackInfoMock);
        assertNotNull(mAudioManager.getAudioPlaybackStatus());
    }

    @Test
    public void REF_13981_UT_004_getAudioPlaybackStatus_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getAudioPlaybackStatus();
        assertNotNull(mAudioManager.getAudioPlaybackStatus());
    }

    @Test
    public void REF_13981_UT_005_getCurrentAudioSettings() throws Exception {
        when(mIFcaAudioServiceMock.getCurrentAudioSettings()).thenReturn(mParcelAudioSettingsMock);
        assertNotNull(mAudioManager.getCurrentAudioSettings());
    }

    @Test
    public void REF_13981_UT_006_getCurrentAudioSettings_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getCurrentAudioSettings();
        assertNull(mAudioManager.getCurrentAudioSettings());
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_007_getMindBValue() throws Exception {
        when(mIFcaAudioServiceMock.getMindBValue()).thenReturn(DOUBLE_ZERO);
        mAudioManager.getMindBValue();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_008_getMindBValue_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getMindBValue();
        mAudioManager.getMindBValue();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_009_getMaxdBValue() throws Exception {
        when(mIFcaAudioServiceMock.getMaxdBValue()).thenReturn(DOUBLE_ZERO);
        mAudioManager.getMaxdBValue();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_010_getMaxdBValue_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getMaxdBValue();
        mAudioManager.getMaxdBValue();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_011_getLeftAudioChanneldBLevel() throws Exception {
        when(mIFcaAudioServiceMock.getLeftAudioChanneldBLevel()).thenReturn(DOUBLE_ZERO);
        mAudioManager.getLeftAudioChanneldBLevel();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_012_getLeftAudioChanneldBLevel_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getLeftAudioChanneldBLevel();
        mAudioManager.getLeftAudioChanneldBLevel();
    }

    @Test
    public void REF_13981_UT_013_getCurrentRadioDataStation() throws Exception {
        when(mIFcaAudioServiceMock.getCurrentRadioDataStation()).thenReturn(
                mParcelRadioDataSystemMock);
        assertNotNull(mAudioManager.getCurrentRadioDataStation());
    }

    @Test
    public void REF_13981_UT_014_getCurrentRadioDataStation_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getCurrentRadioDataStation();
        assertNull(mAudioManager.getCurrentRadioDataStation());
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_015_getRightAudioChanneldBLevel() throws Exception {
        when(mIFcaAudioServiceMock.getRightAudioChanneldBLevel()).thenReturn(DOUBLE_ZERO);
        mAudioManager.getRightAudioChanneldBLevel();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_016_getRightAudioChanneldBLevel_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getRightAudioChanneldBLevel();
        mAudioManager.getRightAudioChanneldBLevel();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_017_release() throws Exception {
        mAudioManager.release();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_018_release_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).release();
        mAudioManager.release();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_019_setEnabled() throws Exception {
        mAudioManager.setEnabled(true);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_020_setEnabled_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).setEnabled(true);
        mAudioManager.setEnabled(true);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_021_getEnabled() throws Exception {
        mAudioManager.getEnabled();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_022_getEnabled_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getEnabled();
        mAudioManager.getEnabled();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_023_getCaptureSizeRange() throws Exception {
        mAudioManager.getCaptureSizeRange();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_024_getCaptureSizeRange_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getCaptureSizeRange();
        mAudioManager.getCaptureSizeRange();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_025_getMaxCaptureRate() throws Exception {
        mAudioManager.getMaxCaptureRate();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_026_getMaxCaptureRate_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getMaxCaptureRate();
        mAudioManager.getMaxCaptureRate();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_027_setCaptureSize() throws Exception {
        mAudioManager.setCaptureSize(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_028_setCaptureSize_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).setCaptureSize(0);
        mAudioManager.setCaptureSize(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_029_getCaptureSize() throws Exception {
        mAudioManager.getCaptureSize();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_030_getCaptureSize_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getCaptureSize();
        mAudioManager.getCaptureSize();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_031_getSamplingRate() throws Exception {
        mAudioManager.getSamplingRate();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_032_getSamplingRate_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getSamplingRate();
        mAudioManager.getSamplingRate();
    }

    @Test
    public void REF_13981_UT_033_getConnectedAudioSources() throws Exception {
        when(mIFcaAudioServiceMock.getConnectedAudioSources()).thenReturn(
                new String[]{"String", "String"});
        assertTrue(mAudioManager.getConnectedAudioSources().length != 0);
    }

    @Test
    public void REF_13981_UT_034_getConnectedAudioSources_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getConnectedAudioSources();
        assertTrue(mAudioManager.getConnectedAudioSources().length == 0);
    }

    @Test
    public void REF_13981_UT_035_getCurrentConnectedAudioSource() throws Exception {
        when(mIFcaAudioServiceMock.getCurrentConnectedAudioSource()).thenReturn(new String());
        assertNotNull(mAudioManager.getCurrentConnectedAudioSource());
    }

    @Test
    public void REF_13981_UT_036_getCurrentConnectedAudioSource_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).getCurrentConnectedAudioSource();
        assertNull(mAudioManager.getCurrentConnectedAudioSource());
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_037_setConnectedAudioSource() throws Exception {
        mAudioManager.setConnectedAudioSource("");
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_038_setConnectedAudioSource_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).setConnectedAudioSource("");
        mAudioManager.setConnectedAudioSource("");
    }

    @Test
    public void REF_13981_UT_039_registerAudioCallback() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        assertTrue(mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_040_registerAudioCallback_notRegister() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(false);
        assertFalse(mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_041_registerAudioCallback_alreadyRegistered() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock);
        assertTrue(mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_042_registerAudioCallback_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).registerAudioCallback(any());
        assertFalse(mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_043_registerAudioCallback_callbackNull() throws Exception {
        assertFalse(mAudioManager.registerAudioCallback(null));
    }

    @Test
    public void REF_13981_UT_044_unregisterAudioCallback() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock);

        when(mIFcaAudioServiceMock.unregisterAudioCallback(any())).thenReturn(true);

        assertTrue(mAudioManager.unregisterAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_045_unregisterAudioCallback_throwRemoteException() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock);

        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).unregisterAudioCallback(any());

        assertFalse(mAudioManager.unregisterAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_046_unregisterAudioCallback_inputCallbackNotRegister()
            throws Exception {
        assertFalse(mAudioManager.unregisterAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_047_unregisterAudioCallback_sizeMoreThanExpected() throws Exception {
        when(mIFcaAudioServiceMock.registerAudioCallback(any())).thenReturn(true);
        mAudioManager.registerAudioCallback(mFcaIAudioCallbackMock);
        FcaIAudioCallback callback = org.mockito.Mockito.mock(FcaIAudioCallback.class);
        mAudioManager.registerAudioCallback(callback);

        assertTrue(mAudioManager.unregisterAudioCallback(mFcaIAudioCallbackMock));
    }

    @Test
    public void REF_13981_UT_048_unregisterAudioCallback_inputCallbackNull() throws Exception {
        assertFalse(mAudioManager.unregisterAudioCallback(null));
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_049_registerDataCaptureCallback() throws Exception {
        mAudioManager.registerDataCaptureCallback(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_050_registerDataCaptureCallback_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).
                registerDataCaptureCallback(any(), anyInt());
        mAudioManager.registerDataCaptureCallback(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_051_unregisterDataCaptureCallback() throws Exception {
        mAudioManager.unregisterDataCaptureCallback(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13981_UT_052_unregisterDataCaptureCallback_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaAudioServiceMock).
                unregisterDataCaptureCallback(any());
        mAudioManager.unregisterDataCaptureCallback(null);
    }

    @Test
    public void REF_13981_UT_053_onAudioSourceChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        String currentAudioSourceName = "audio source";

        callback.onAudioSourceChange(currentAudioSourceName);

        verify(mFcaIAudioCallbackMock).onAudioSourceChange(currentAudioSourceName);
    }

    @Test
    public void REF_13981_UT_054_onRightAudioChanneldBLevelChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        callback.onRightAudioChanneldBLevelChange(0.0);
    }

    @Test
    public void REF_13981_UT_055_onLeftAudioChanneldBlevelChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        callback.onLeftAudioChanneldBlevelChange(0.0);
    }

    @Test
    public void REF_13981_UT_056_onConnectedAudioSourcesChanged() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        String[] disconnectedAudioSources = {"source1", "source2"};

        callback.onConnectedAudioSourcesChanged(disconnectedAudioSources);

        verify(mFcaIAudioCallbackMock).onConnectedAudioSourcesChanged(disconnectedAudioSources);
    }

    @Test
    public void REF_13981_UT_057_onAudioPlaybackStatusChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        callback.onAudioPlaybackStatusChange(mParcelAudioPlaybackInfoMock);

        verify(mFcaIAudioCallbackMock).onAudioPlaybackStatusChange(mParcelAudioPlaybackInfoMock);
    }

    @Test
    public void REF_13981_UT_058_onAudioSettingsChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        callback.onAudioSettingsChange(mParcelAudioSettingsMock);

        verify(mFcaIAudioCallbackMock).onAudioSettingsChange(mParcelAudioSettingsMock);
    }

    @Test
    public void REF_13981_UT_059_onRadioDataStationChange() throws Exception {
        IFcaIAudioCallback callback = captureFcaIAudioCallback();

        callback.onRadioDataStationChange(mParcelRadioDataSystemMock);

        verify(mFcaIAudioCallbackMock).onRadioDataStationChange(mParcelRadioDataSystemMock);
    }
}
