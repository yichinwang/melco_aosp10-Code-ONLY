/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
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
@PrepareForTest({DLog.class, AudioStateMachine.class, AmmService.class,
        RequestObject.class})
public class InterruptStartRequestTest {

    private IAudioModeServiceInformationCallback mAudioModeServiceInformationCallback;

    @Mock
    private DLog mDLog;

    @Mock
    private AmmService mAmmService;

    @Mock
    private AudioStateMachine mAudioStateMachine;

    private String clientId = "clientId";


    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        mAudioModeServiceInformationCallback = PowerMockito.spy(
                new IAudioModeServiceInformationCallback.Stub() {

                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) throws RemoteException {

                    }
                });
    }

    @Test
    public void MRL_16211_UT_001_runOk() {
        doReturn(null).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        InterruptStartRequest mInterruptStartRequest =
                new InterruptStartRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);

        mInterruptStartRequest.run();
        verify(mAmmService).registerAudioCallback(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceInformationCallback);
    }

    @Test
    public void MRL_16211_UT_002_runRequestObjectNotNull() {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        InterruptStartRequest mInterruptStartRequest =
                new InterruptStartRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);

        mInterruptStartRequest.run();
        verify(mDLog).w(DLog.LOG_ID_AUDIOMODESERVICE_2075,
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL);
    }

    @Test
    public void MRL_33439_UT_017_ignoredInterruptStartRequest() {
        InterruptStartRequest mInterruptStartRequest =
                new InterruptStartRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceInformationCallback,
                        clientId, mDLog, mAmmService, mAudioStateMachine);
        Thread.currentThread().interrupt();
        mInterruptStartRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C2);
        assertFalse(Thread.interrupted());
    }
}
