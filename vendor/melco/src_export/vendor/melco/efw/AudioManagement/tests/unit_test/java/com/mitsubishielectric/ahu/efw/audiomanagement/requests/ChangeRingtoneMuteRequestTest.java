/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteControlRequest;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, CpuComManager.class, RingtoneMuteControlRequest.class,
        ChangeRingtoneMuteRequest.class})
public class ChangeRingtoneMuteRequestTest {

    @Mock
    private CpuComManager mCpuComManager;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws Exception {
        RingtoneMuteControlRequest mRingtoneMuteControlRequest = mock(
                RingtoneMuteControlRequest.class);
        PowerMockito.whenNew(RingtoneMuteControlRequest.class).withAnyArguments().thenReturn(
                mRingtoneMuteControlRequest);

        ChangeRingtoneMuteRequest mChangeRingtoneMuteRequest =
                new ChangeRingtoneMuteRequest(
                        1, mCpuComManager);

        mChangeRingtoneMuteRequest.run();
        Mockito.verify(mRingtoneMuteControlRequest).sendCmd(any());
    }

    @Test
    public void MRL_33439_UT_010_ignoredChangeRingtoneMuteRequest() {
        ChangeRingtoneMuteRequest mChangeRingtoneMuteRequest =
                new ChangeRingtoneMuteRequest(
                        1, mCpuComManager);
        Thread.currentThread().interrupt();
        mChangeRingtoneMuteRequest.run();
        assertFalse(Thread.interrupted());
    }
}
