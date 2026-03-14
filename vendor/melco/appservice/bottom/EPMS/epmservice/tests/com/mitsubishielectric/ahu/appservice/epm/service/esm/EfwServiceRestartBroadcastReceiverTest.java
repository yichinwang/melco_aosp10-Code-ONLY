package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "android.os.Bundle"
})
@PrepareForTest({MLog.class, Intent.class, Binder.class})
public class EfwServiceRestartBroadcastReceiverTest {
    private List<IEfwServiceRestartEventReceiver> mList = new ArrayList<>();

    @Mock private Intent mIntentMock;

    @Mock private IBinder mBinderMock;

    @Mock private Bundle mBundleMock;

    @Mock private IEfwServiceRestartEventReceiver listener;

    private EfwServiceRestartBroadcastReceiver mEfwServiceRestartBroadcastReceiver;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(MLog.class);
        mEfwServiceRestartBroadcastReceiver = new EfwServiceRestartBroadcastReceiver(mList);

        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);
        whenNew(Bundle.class).withNoArguments().thenReturn(mBundleMock);
    }

    @Test(expected = RuntimeException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new EfwServiceRestartBroadcastReceiver(null);
    }

    @Test
    public void onReceive() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(mBinderMock);
        when(mBundleMock.keySet())
                .thenReturn(new HashSet<>(Collections.singletonList(ESM_SERVICE)));
        mEfwServiceRestartBroadcastReceiver.subscribe(listener);
        mEfwServiceRestartBroadcastReceiver.onReceive(mock(Context.class), mIntentMock);
        verify(listener).onEfwServiceRestarted(ESM_SERVICE, mBinderMock);
    }

    @Test
    public void onReceiveIntentIsNull() {
        mEfwServiceRestartBroadcastReceiver.onReceive(mock(Context.class), null);
        verify(listener, times(0)).onEfwServiceRestarted(ESM_SERVICE, mBinderMock);
    }

    @Test
    public void onReceiveBundleIsNull() {
        mEfwServiceRestartBroadcastReceiver.onReceive(mock(Context.class), mIntentMock);
        verify(listener, times(0)).onEfwServiceRestarted(ESM_SERVICE, mBinderMock);
    }
}
