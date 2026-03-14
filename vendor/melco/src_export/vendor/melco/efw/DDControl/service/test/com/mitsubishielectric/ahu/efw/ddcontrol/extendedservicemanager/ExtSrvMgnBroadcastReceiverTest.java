/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.ExtSrvMgnBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ExtSrvMgnBroadcastReceiverTest {
    @Mock private IEsmRestartSubscriber mIEsmRestartSubscriberMock;

    @Mock private Intent mIntentMock;

    @Mock private Bundle mBundleMock;

    @Mock private IBinder mBinderMock;

    private ExtSrvMgnBroadcastReceiver uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new ExtSrvMgnBroadcastReceiver(mIEsmRestartSubscriberMock);
    }

    @Test(expected = NullPointerException.class)
    public void ExtSrvMgnBroadcastReceiver_nullArg() {
        new ExtSrvMgnBroadcastReceiver(null);
    }

    @Test
    public void onReceive() {
        // given
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(mBinderMock);

        // when
        uut.onReceive(mock(Context.class), mIntentMock);

        // then
        verify(mIntentMock).getExtras();
        verify(mBundleMock).getBinder(ESM_SERVICE);
        verify(mIEsmRestartSubscriberMock).onEsmRestart(mBinderMock);
    }

    @Test
    public void onReceive_nullEsmBinder() {
        // given
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(null);

        // when
        uut.onReceive(mock(Context.class), mIntentMock);

        // then
        verify(mIntentMock).getExtras();
        verify(mBundleMock).getBinder(ESM_SERVICE);
        verifyZeroInteractions(mIEsmRestartSubscriberMock);
    }
}
