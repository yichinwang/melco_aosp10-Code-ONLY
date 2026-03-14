/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.FwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FwServiceRestartBroadcastReceiverTest {

    private IFwServiceRestartEventReceiver mMockReceiver1 =
            mock(IFwServiceRestartEventReceiver.class);
    private IFwServiceRestartEventReceiver mMockReceiver2 =
            mock(IFwServiceRestartEventReceiver.class);

    private final Intent mMockIntent = mock(Intent.class);
    private final Context mFinalContext = mock(Context.class);
    private Bundle mMockBundle = mock(Bundle.class);

    private FwServiceRestartBroadcastReceiver mFwServiceRestartBroadcastReceiver;

    public FwServiceRestartBroadcastReceiverTest() {
        mFwServiceRestartBroadcastReceiver =
                new FwServiceRestartBroadcastReceiver(
                        Arrays.asList(mMockReceiver1, mMockReceiver2));
    }

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new FwServiceRestartBroadcastReceiver(null);
    }

    @Test
    public void onReceiveWithNullIntent() {
        mFwServiceRestartBroadcastReceiver.onReceive(mFinalContext, mMockIntent);

        verifyZeroInteractions(mMockReceiver1);
        verifyZeroInteractions(mMockReceiver2);
    }

    @Test
    public void onReceiveWithOneBinderInIntentBundle() {
        final String serviceName = "SomeServiceName";
        final IBinder binder = new Binder();

        when(mMockBundle.keySet())
                .thenReturn(new HashSet<>(Collections.singletonList(serviceName)));
        when(mMockBundle.getBinder(serviceName)).thenReturn(binder);
        when(mMockIntent.getExtras()).thenReturn(mMockBundle);

        mFwServiceRestartBroadcastReceiver.onReceive(mFinalContext, mMockIntent);

        verify(mMockReceiver1, times(1)).onFwServiceRestarted(serviceName, binder);
        verify(mMockReceiver2, times(1)).onFwServiceRestarted(serviceName, binder);

        verifyNoMoreInteractions(mMockReceiver1);
        verifyNoMoreInteractions(mMockReceiver2);
    }

    @Test
    public void onReceiveWithTwoBinderInIntentBundle() {
        final String serviceName = "SomeServiceName";
        final IBinder binder = new Binder();

        final String serviceNameAnother = "SomeServiceNameAnother";
        final IBinder anotherBinder = new Binder();

        when(mMockBundle.keySet())
                .thenReturn(new HashSet<>(Arrays.asList(serviceName, serviceNameAnother)));
        when(mMockBundle.getBinder(serviceName)).thenReturn(binder);
        when(mMockBundle.getBinder(serviceNameAnother)).thenReturn(anotherBinder);
        when(mMockIntent.getExtras()).thenReturn(mMockBundle);

        mMockIntent.putExtras(mMockBundle);

        mFwServiceRestartBroadcastReceiver.onReceive(mFinalContext, mMockIntent);

        verify(mMockReceiver1, times(1)).onFwServiceRestarted(serviceName, binder);
        verify(mMockReceiver2, times(1)).onFwServiceRestarted(serviceName, binder);

        verify(mMockReceiver1, times(1)).onFwServiceRestarted(serviceNameAnother, anotherBinder);
        verify(mMockReceiver2, times(1)).onFwServiceRestarted(serviceNameAnother, anotherBinder);

        verifyNoMoreInteractions(mMockReceiver1);
        verifyNoMoreInteractions(mMockReceiver2);
    }
}
