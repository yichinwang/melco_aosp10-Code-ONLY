/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeControlRequest;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, VolumeControlRequest.class, ChangeVolumeRequest.class})
public class ChangeVolumeRequestTest {

    @Mock
    private CpuComManager mCpuComManager;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void MRL_16211_UT_001_runOk() throws Exception {
        VolumeControlRequest mVolumeControlRequest = mock(VolumeControlRequest.class);
        whenNew(VolumeControlRequest.class).withAnyArguments().thenReturn(mVolumeControlRequest);

        ChangeVolumeRequest mChangeVolumeRequest = new ChangeVolumeRequest(
                1, 1, mCpuComManager);

        mChangeVolumeRequest.run();
        verify(mVolumeControlRequest).sendCmd(mCpuComManager);
    }

    @Test
    public void MRL_33439_UT_011_ignoredChangeVolumeRequest() {
        ChangeVolumeRequest mChangeVolumeRequest = new ChangeVolumeRequest(
                1, 1, mCpuComManager);
        Thread.currentThread().interrupt();
        mChangeVolumeRequest.run();
        assertFalse(Thread.interrupted());
    }
}
