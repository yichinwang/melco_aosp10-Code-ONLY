package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VcpuUpdateStateSubscriptionTest {
    @Mock RemoteCallbackList<IVcpuUpdateStateListener> remoteCallbackListMock;

    @Mock IVcpuUpdateStateListener vcpuUpdateStateListener1;

    @Mock IVcpuUpdateStateListener vcpuUpdateStateListener2;

    private VcpuUpdateStateSubscription vcpuUpdateStateSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        vcpuUpdateStateSubscription = new VcpuUpdateStateSubscription(remoteCallbackListMock);
    }

    @Test
    public void getVcpuUpdateState() {
        for (EVcpuUpdateState state : EVcpuUpdateState.values()) {
            vcpuUpdateStateSubscription.onVcpuUpdateStateChanged(state);
            Assert.assertEquals(vcpuUpdateStateSubscription.getVcpuUpdateState(), state);
        }
    }

    @Test
    public void onVcpuUpdateStateChanged() throws RemoteException {
        when(remoteCallbackListMock.beginBroadcast()).thenReturn(2);
        when(remoteCallbackListMock.getBroadcastItem(0)).thenReturn(vcpuUpdateStateListener1);
        when(remoteCallbackListMock.getBroadcastItem(1)).thenReturn(vcpuUpdateStateListener2);
        for (EVcpuUpdateState state : EVcpuUpdateState.values()) {
            vcpuUpdateStateSubscription.onVcpuUpdateStateChanged(state);
            verify(vcpuUpdateStateListener1, times(1)).onVcpuUpdateStateChanged(state);
            verify(vcpuUpdateStateListener2, times(1)).onVcpuUpdateStateChanged(state);
        }
        verify(remoteCallbackListMock, times(EVcpuUpdateState.values().length)).beginBroadcast();
        verify(remoteCallbackListMock, times(EVcpuUpdateState.values().length)).finishBroadcast();
    }

    @Test
    public void subscribeVcpuUpdateState() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(vcpuUpdateStateListener1)
                .onVcpuUpdateStateChanged(any(EVcpuUpdateState.class));
        vcpuUpdateStateSubscription.subscribeVcpuUpdateState(null);
        vcpuUpdateStateSubscription.subscribeVcpuUpdateState(vcpuUpdateStateListener1);
        vcpuUpdateStateSubscription.subscribeVcpuUpdateState(vcpuUpdateStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(vcpuUpdateStateListener1);
        verify(remoteCallbackListMock, times(1)).register(vcpuUpdateStateListener2);
        verify(vcpuUpdateStateListener1, times(1))
                .onVcpuUpdateStateChanged(vcpuUpdateStateSubscription.getVcpuUpdateState());
        verify(vcpuUpdateStateListener2, times(1))
                .onVcpuUpdateStateChanged(vcpuUpdateStateSubscription.getVcpuUpdateState());
    }

    @Test
    public void subscribeVcpuUpdateNewState() throws RemoteException {
        vcpuUpdateStateSubscription.subscribeVcpuUpdateStateWoNotification(null);
        vcpuUpdateStateSubscription.subscribeVcpuUpdateStateWoNotification(
                vcpuUpdateStateListener1);
        vcpuUpdateStateSubscription.subscribeVcpuUpdateStateWoNotification(
                vcpuUpdateStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(vcpuUpdateStateListener1);
        verify(remoteCallbackListMock, times(1)).register(vcpuUpdateStateListener2);
        verify(vcpuUpdateStateListener1, never())
                .onVcpuUpdateStateChanged(vcpuUpdateStateSubscription.getVcpuUpdateState());
        verify(vcpuUpdateStateListener2, never())
                .onVcpuUpdateStateChanged(vcpuUpdateStateSubscription.getVcpuUpdateState());
    }

    @Test
    public void unsubscribeVcpuUpdateState() {
        vcpuUpdateStateSubscription.unsubscribeVcpuUpdateState(null);
        vcpuUpdateStateSubscription.unsubscribeVcpuUpdateState(vcpuUpdateStateListener1);
        vcpuUpdateStateSubscription.unsubscribeVcpuUpdateState(vcpuUpdateStateListener2);

        verify(remoteCallbackListMock, never()).unregister(null);
        verify(remoteCallbackListMock, times(1)).unregister(vcpuUpdateStateListener1);
        verify(remoteCallbackListMock, times(1)).unregister(vcpuUpdateStateListener2);
    }
}
