/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AmpSurroundAvailableNotification;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.SynchronousQueue;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, AmmService.class,
        AudioStateMachine.class, RequestObject.class, AudioStateMachine.class})
public class AmpSurroundAvailableRequestTest {

    @Mock
    DLog mDLog;
    @Mock
    CpuComManager mCpuComManager;
    @Mock
    SynchronousQueue<AmpSurroundAvailableNotification> mQueue;
    @Mock
    IAudioModeServiceIntegerCallback mCallback;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void MRL_44745_UT_001_runOkNotNull() throws Exception {
        AmpSurroundAvailableNotification notification = mock(AmpSurroundAvailableNotification.class);
        doReturn(notification).when(mQueue).poll(anyLong(), anyObject());
        AmpSurroundAvailableRequest request = new AmpSurroundAvailableRequest(
                mCpuComManager, mQueue, mDLog, mCallback);
        request.run();
        verify(mCallback).onSuccess(anyInt());
    }

    @Test
    public void MRL_44745_UT_002_runOkNull() throws Exception {
        doReturn(null).when(mQueue).poll(anyLong(), anyObject());
        AmpSurroundAvailableRequest request = new AmpSurroundAvailableRequest(
                mCpuComManager, mQueue, mDLog, mCallback);
        request.run();
        verify(mCallback).onFailure(anyString());
    }

    @Test
    public void MRL_44745_UT_003_runRemoteException() throws Exception {
        AmpSurroundAvailableNotification notification = mock(AmpSurroundAvailableNotification.class);
        doReturn(notification).when(mQueue).poll(anyLong(), anyObject());
        RemoteException e = mock(RemoteException.class);
        doThrow(e).when(mCallback).onSuccess(anyInt());
        AmpSurroundAvailableRequest request = new AmpSurroundAvailableRequest(
                mCpuComManager, mQueue, mDLog, mCallback);
        request.run();
        verify(mCallback).onSuccess(anyInt());
        verify(notification).getSurroundAvailableState();
        verify(mDLog).w(anyInt(), eq(e));
    }
}
