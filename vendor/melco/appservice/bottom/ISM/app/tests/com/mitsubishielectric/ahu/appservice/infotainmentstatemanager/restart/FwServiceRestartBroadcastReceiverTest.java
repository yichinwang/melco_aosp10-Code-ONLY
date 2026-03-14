/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Bundle.class})
public class FwServiceRestartBroadcastReceiverTest {

    private IFwServiceRestartEventReceiver mInternalReceiverMock1 =
            mock(IFwServiceRestartEventReceiver.class);
    private IFwServiceRestartEventReceiver mInternalReceiverMock2 =
            mock(IFwServiceRestartEventReceiver.class);
    @Mock private IBinder mMockBinder;
    @Mock private Context mMockContext;
    @Mock private Intent mMockIntent;
    @Mock private Bundle mMockBundle;

    private FwServiceRestartBroadcastReceiver mBroadcastReceiver;

    private final String mServiceName = "SomeServiceName";

    public FwServiceRestartBroadcastReceiverTest() {
        mockStatic(MLog.class);

        mBroadcastReceiver =
                new FwServiceRestartBroadcastReceiver(
                        Arrays.asList(mInternalReceiverMock1, mInternalReceiverMock2));
    }

    @Before
    public void setup() {
        when(mMockBundle.keySet())
                .thenReturn(new HashSet<>(Collections.singletonList(mServiceName)));
        when(mMockBundle.getBinder(mServiceName)).thenReturn(mMockBinder);

        when(mMockIntent.getExtras()).thenReturn(mMockBundle);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListeners() {
        new FwServiceRestartBroadcastReceiver(null);
    }

    @Test
    public void onReceiveWithValidExtraData() {
        mBroadcastReceiver.onReceive(mMockContext, mMockIntent);

        verify(mInternalReceiverMock1, times(1)).onFwServiceRestarted(mServiceName, mMockBinder);
        verify(mInternalReceiverMock2, times(1)).onFwServiceRestarted(mServiceName, mMockBinder);
    }

    @Test
    public void onReceiveWithNullExtraData() {
        when(mMockIntent.getExtras()).thenReturn(null);
        mBroadcastReceiver.onReceive(mMockContext, mMockIntent);

        verifyZeroInteractions(mInternalReceiverMock1);
        verifyZeroInteractions(mInternalReceiverMock2);
    }
}
