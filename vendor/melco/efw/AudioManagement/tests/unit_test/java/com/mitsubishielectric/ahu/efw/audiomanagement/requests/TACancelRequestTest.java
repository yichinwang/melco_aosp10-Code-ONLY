/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AudioStateMachine.class, AmmService.class,
        RequestObject.class})
public class TACancelRequestTest {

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
    }

    @Test
    public void MRL_16211_UT_001_runOk() {
        RequestObject mRequestObject = spy(
                new RequestObject(1, AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, clientId));
        doReturn(mRequestObject).when(mAudioStateMachine).findActiveTASource();

        TACancelRequest mTACancelRequest =
                new TACancelRequest(mDLog, mAmmService, mAudioStateMachine);

        mTACancelRequest.run();
        verify(mAmmService).runRequest(anyInt(), anyInt(), any(), anyString());
    }

    @Test
    public void MRL_16211_UT_002_runRequestObjectNull() {
        doReturn(null).when(mAudioStateMachine).findActiveTASource();

        TACancelRequest mTACancelRequest =
                new TACancelRequest(mDLog, mAmmService, mAudioStateMachine);

        mTACancelRequest.run();
        verify(mDLog).d(DLog.LOG_ID_AUDIOMODESERVICE_2195);
    }

    @Test
    public void MRL_33439_UT_023_ignoredTACancelRequest() {
        TACancelRequest mTACancelRequest =
                new TACancelRequest(mDLog, mAmmService, mAudioStateMachine);
        Thread.currentThread().interrupt();
        mTACancelRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21C6);
        assertFalse(Thread.interrupted());
    }
}
