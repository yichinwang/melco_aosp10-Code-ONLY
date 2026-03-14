package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemUiWindowsSubscriptionTest {
    @Mock RemoteCallbackList<ISystemUiWindowsListener> mMockRemoteCallbackList;

    @Mock ISystemUiWindowsListener mListener1;

    @Mock ISystemUiWindowsListener mListener2;

    private SystemUiWindowsSubscription mSystemUIWindowsSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mSystemUIWindowsSubscription = new SystemUiWindowsSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void changeHmiMode() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mListener2);
        for (long i = 1; i <= 10; i++) {
            mSystemUIWindowsSubscription.changeHmiMode(i);
            verify(mListener1, times(1)).showHmi(i);
            verify(mListener2, times(1)).showHmi(i);
        }
        verify(mMockRemoteCallbackList, times(10)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(10)).finishBroadcast();
    }

    @Test
    public void subscribeSystemUiWindows() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg")).when(mListener1).showHmi(anyLong());
        mSystemUIWindowsSubscription.subscribeISystemUiWindows(null);
        mSystemUIWindowsSubscription.subscribeISystemUiWindows(mListener1);
        mSystemUIWindowsSubscription.subscribeISystemUiWindows(mListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mListener2);
        verify(mListener1, times(1)).showHmi(0);
        verify(mListener2, times(1)).showHmi(0);
    }

    @Test
    public void subscribeSystemUiWindowsNew() throws RemoteException {
        mSystemUIWindowsSubscription.subscribeISystemUiWindowsWoNotification(null);
        mSystemUIWindowsSubscription.subscribeISystemUiWindowsWoNotification(mListener1);
        mSystemUIWindowsSubscription.subscribeISystemUiWindowsWoNotification(mListener2);

        verify(mMockRemoteCallbackList, never()).register(null);
        verify(mMockRemoteCallbackList, times(1)).register(mListener1);
        verify(mMockRemoteCallbackList, times(1)).register(mListener2);
        verify(mListener1, never()).showHmi(anyLong());
        verify(mListener2, never()).showHmi(anyLong());
    }

    @Test
    public void unsubscribeSystemUiWindows() {
        mSystemUIWindowsSubscription.unsubscribeSystemUiWindows(null);
        mSystemUIWindowsSubscription.unsubscribeSystemUiWindows(mListener1);
        mSystemUIWindowsSubscription.unsubscribeSystemUiWindows(mListener2);

        verify(mMockRemoteCallbackList, never()).unregister(null);
        verify(mMockRemoteCallbackList, times(1)).unregister(mListener1);
        verify(mMockRemoteCallbackList, times(1)).unregister(mListener2);
    }

    @Test
    public void changeHmiModeFailed() throws RemoteException {
        mSystemUIWindowsSubscription.changeHmiMode(0);
        verify(mListener1, times(0)).showHmi(0);
        verify(mListener2, times(0)).showHmi(0);
    }
}
