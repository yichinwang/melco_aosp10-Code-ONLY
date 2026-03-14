/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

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
public class EntertainmentSourceChangeStartRequestTest {

    private IAudioModeServiceEntertainmentCallback mAudioModeServiceEntertainmentCallback;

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
        mAudioModeServiceEntertainmentCallback = PowerMockito.spy(
                new IAudioModeServiceEntertainmentCallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {

                    }

                    @Override
                    public void unregisterEntertainmentRequest(String clientId) {

                    }
                });
    }

    @Test
    public void MRL_16211_UT_001_runOk() {
        doReturn(null).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        mEntertainmentSourceChangeStartRequest.run();
        verify(mAmmService).registerAudioCallback(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                mAudioModeServiceEntertainmentCallback);
        verify(mAmmService).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_002_runRequestObjectNotNull() throws Exception {
        RequestObject mRequestObject = spy(
                new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        mEntertainmentSourceChangeStartRequest.run();
        verify(mAudioModeServiceEntertainmentCallback,
                times(1)).unregisterEntertainmentRequest(clientId);
    }

    @Test
    public void MRL_16211_UT_002_runRequestObjectNotStartResume() {
        RequestObject mRequestObject = spy(
                new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
                        clientId));
        mRequestObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        mEntertainmentSourceChangeStartRequest.run();
        verify(mAmmService, never()).registerAudioCallback(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
                mAudioModeServiceEntertainmentCallback);
        verify(mAmmService).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_003_runRemoteException() {
        RequestObject mRequestObject = spy(
                new RequestObject(TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findBySourceId(anyInt(), anyString());

        mAudioModeServiceEntertainmentCallback = PowerMockito.spy(
                new IAudioModeServiceEntertainmentCallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {

                    }

                    @Override
                    public void unregisterEntertainmentRequest(String clientId)
                            throws RemoteException {
                        throw new RemoteException();
                    }
                });

        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        mEntertainmentSourceChangeStartRequest.run();
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_2198), anyObject());
    }

    @Test
    public void MRL_33439_UT_012_ignoredEntertainmentSourceChangeStartRequest() {
        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        Thread.currentThread().interrupt();
        mEntertainmentSourceChangeStartRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C0);
        assertFalse(Thread.interrupted());
    }

    @Test
    public void MRL_33439_UT_013_ignoredEntertainmentSourceChangeStartRequest_RemoteException() {
        mAudioModeServiceEntertainmentCallback = PowerMockito.spy(
                new IAudioModeServiceEntertainmentCallback.Stub() {
                    @Override
                    public void dispatchAction(int audioSourceId, String clientId, int action,
                            AudioModeManager.ReasonInfo reasonInfo) {

                    }

                    @Override
                    public void unregisterEntertainmentRequest(String clientId)
                            throws RemoteException {
                        throw new RemoteException();
                    }
                });
        EntertainmentSourceChangeStartRequest mEntertainmentSourceChangeStartRequest =
                new EntertainmentSourceChangeStartRequest(
                        AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        mAudioModeServiceEntertainmentCallback,
                        clientId, mDLog, mAudioStateMachine, mAmmService,
                        RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START);

        Thread.currentThread().interrupt();
        mEntertainmentSourceChangeStartRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C0);
        verify(mDLog).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21CD), anyObject());
        assertFalse(Thread.interrupted());
    }
}
