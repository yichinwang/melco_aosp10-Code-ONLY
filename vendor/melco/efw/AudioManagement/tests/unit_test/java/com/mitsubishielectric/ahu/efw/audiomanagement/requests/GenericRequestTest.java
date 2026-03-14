/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AmmService.class})
public class GenericRequestTest {

    @Mock
    private AmmService mAmmService;

    @Mock
    private DLog mDLog;

    private String clientId = "clientId";

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void MRL_16211_UT_001_runOK() {
        GenericRequest mGenericRequest = new GenericRequest(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1, mDLog,
                mAmmService);

        mGenericRequest.run();

        verify(mAmmService).runRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1,
                null, "");
    }

    @Test
    public void MRL_16211_UT_002_runWithParameter() {
        Object mParameter = mock(Object.class);

        GenericRequest mGenericRequest = new GenericRequest(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1, mDLog, mParameter,
                mAmmService);

        mGenericRequest.run();

        verify(mAmmService).runRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1,
                mParameter, "");
    }

    @Test
    public void MRL_16211_UT_003_runWithClientID() {
        Object mParameter = mock(Object.class);

        GenericRequest mGenericRequest = new GenericRequest(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1, mDLog, mParameter,
                clientId, mAmmService);

        mGenericRequest.run();

        verify(mAmmService).runRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1,
                mParameter, clientId);
    }

    @Test
    public void MRL_33439_UT_014_ignoredGenericRequest() {
        Object mParameter = mock(Object.class);
        GenericRequest mGenericRequest = new GenericRequest(
                AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL, 1, mDLog, mParameter,
                clientId, mAmmService);
        Thread.currentThread().interrupt();
        mGenericRequest.run();
        verify(mDLog).i(DLog.LOG_ID_AUDIOMODESERVICE_21D2);
        assertFalse(Thread.interrupted());
    }
}
