/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSettingsCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AmmService.class,
        AudioStateMachine.class, RequestObject.class, AudioStateMachine.class})
public class AudioSettingRequestTest {

    private IAudioModeServiceAudioSettingsCallback mIAudioModeServiceAudioSettingsCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mIAudioModeServiceAudioSettingsCallback = PowerMockito.spy(
                new IAudioModeServiceAudioSettingsCallback.Stub() {
                    @Override
                    public void onSuccess(AudioModeManager.AudioSettings audioSettings) {

                    }

                    @Override
                    public void onFailure(String msg) {
                    }
                });
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws RemoteException {
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(true);

        AudioSettingRequest mAudioSettingRequest = new AudioSettingRequest(
                mIAudioModeServiceAudioSettingsCallback, mAmmService, mDLog);

        mAudioSettingRequest.run();
        verify(mIAudioModeServiceAudioSettingsCallback).onSuccess(any());
    }

    @Test
    public void MRL_16211_UT_002_requestAudioSettingFromVCPUFalse() throws RemoteException {
        when(mAmmService.requestAudioSettingFromVCPU()).thenReturn(false);

        AudioSettingRequest mAudioSettingRequest = new AudioSettingRequest(
                mIAudioModeServiceAudioSettingsCallback, mAmmService, mDLog);

        mAudioSettingRequest.run();
        verify(mIAudioModeServiceAudioSettingsCallback).onFailure(any());
    }

    @Test
    public void MRL_16211_UT_003_runRemoteException() throws RemoteException {
        mIAudioModeServiceAudioSettingsCallback = PowerMockito.spy(
                new IAudioModeServiceAudioSettingsCallback.Stub() {
                    @Override
                    public void onSuccess(AudioModeManager.AudioSettings audioSettings)
                            throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        AudioSettingRequest mAudioSettingRequest = new AudioSettingRequest(
                mIAudioModeServiceAudioSettingsCallback, mAmmService, mDLog);

        mAudioSettingRequest.run();
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2049), anyObject());
    }

    @Test
    public void MRL_33439_UT_008_ignoredAudioSettingRequest() {
        AudioSettingRequest mAudioSettingRequest = new AudioSettingRequest(
                mIAudioModeServiceAudioSettingsCallback, mAmmService, mDLog);
        Thread.currentThread().interrupt();
        mAudioSettingRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BF);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_009_ignoredAudioSettingRequest_RemoteException() {
        mIAudioModeServiceAudioSettingsCallback = PowerMockito.spy(
                new IAudioModeServiceAudioSettingsCallback.Stub() {
                    @Override
                    public void onSuccess(AudioModeManager.AudioSettings audioSettings)
                            throws RemoteException {

                    }

                    @Override
                    public void onFailure(String msg) throws RemoteException {
                        throw new RemoteException();
                    }
                });
        AudioSettingRequest mAudioSettingRequest = new AudioSettingRequest(
                mIAudioModeServiceAudioSettingsCallback, mAmmService, mDLog);
        Thread.currentThread().interrupt();
        mAudioSettingRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21BF);
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CC), anyObject());
        assertFalse(Thread.interrupted());
    }
}
