package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class RearCameraDisplayStateSubscriptionTest {

    @Mock RemoteCallbackList<IRearCameraDisplayStateListener> remoteCallbackListMock;

    @Mock IRearCameraDisplayStateListener iRearCameraDisplayStateListener1;

    @Mock IRearCameraDisplayStateListener iRearCameraDisplayStateListener2;

    RearCameraDisplayStateSubscription callStateSubscriptionUnderTest;

    ArrayList<ERearCameraDisplayState> eRearCameraDisplayStates;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        eRearCameraDisplayStates = new ArrayList<>();
        eRearCameraDisplayStates.add(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        eRearCameraDisplayStates.add(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        eRearCameraDisplayStates.add(ERearCameraDisplayState.UNKNOWN);
        callStateSubscriptionUnderTest =
                new RearCameraDisplayStateSubscription(remoteCallbackListMock);
        when(remoteCallbackListMock.beginBroadcast()).thenReturn(2);
        when(remoteCallbackListMock.getBroadcastItem(0))
                .thenReturn(iRearCameraDisplayStateListener1);
        when(remoteCallbackListMock.getBroadcastItem(1))
                .thenReturn(iRearCameraDisplayStateListener2);
    }

    @Test
    public void getRearCameraDisplayState() {
        Assert.assertEquals(
                callStateSubscriptionUnderTest.getRearCameraDisplayState(),
                ERearCameraDisplayState.UNKNOWN);
    }

    @Test
    public void onRearCameraDisplayStateChanged() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(iRearCameraDisplayStateListener1)
                .onRearCameraDisplayStateChanged(any(ERearCameraDisplayState.class));
        callStateSubscriptionUnderTest.onRearCameraDisplayStateChanged(
                ERearCameraDisplayState.UNKNOWN);
        for (ERearCameraDisplayState e : eRearCameraDisplayStates) {
            callStateSubscriptionUnderTest.onRearCameraDisplayStateChanged(e);
        }
        verify(remoteCallbackListMock, times(eRearCameraDisplayStates.size())).beginBroadcast();
        verify(remoteCallbackListMock, times(eRearCameraDisplayStates.size())).finishBroadcast();
        verify(remoteCallbackListMock, times(eRearCameraDisplayStates.size())).getBroadcastItem(0);
        verify(remoteCallbackListMock, times(eRearCameraDisplayStates.size())).getBroadcastItem(1);
        verify(iRearCameraDisplayStateListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.UNKNOWN);
        verify(iRearCameraDisplayStateListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        verify(iRearCameraDisplayStateListener1, times(1))
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test
    public void subscribeRearCameraDisplayState() throws RemoteException {
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayState(null);
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayState(
                iRearCameraDisplayStateListener1);
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayState(
                iRearCameraDisplayStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(iRearCameraDisplayStateListener1);
        verify(remoteCallbackListMock, times(1)).register(iRearCameraDisplayStateListener2);
        verify(iRearCameraDisplayStateListener1, times(1))
                .onRearCameraDisplayStateChanged(
                        callStateSubscriptionUnderTest.getRearCameraDisplayState());
        verify(iRearCameraDisplayStateListener2, times(1))
                .onRearCameraDisplayStateChanged(
                        callStateSubscriptionUnderTest.getRearCameraDisplayState());
    }

    @Test
    public void subscribeRearCameraDisplayNewState() throws RemoteException {
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayStateWoNotification(null);
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayStateWoNotification(
                iRearCameraDisplayStateListener1);
        callStateSubscriptionUnderTest.subscribeRearCameraDisplayStateWoNotification(
                iRearCameraDisplayStateListener2);

        verify(remoteCallbackListMock, never()).register(null);
        verify(remoteCallbackListMock, times(1)).register(iRearCameraDisplayStateListener1);
        verify(remoteCallbackListMock, times(1)).register(iRearCameraDisplayStateListener2);
        verify(iRearCameraDisplayStateListener1, never())
                .onRearCameraDisplayStateChanged(
                        callStateSubscriptionUnderTest.getRearCameraDisplayState());
        verify(iRearCameraDisplayStateListener2, never())
                .onRearCameraDisplayStateChanged(
                        callStateSubscriptionUnderTest.getRearCameraDisplayState());
    }

    @Test
    public void unsubscribeRearCameraDisplayState() {
        callStateSubscriptionUnderTest.unsubscribeRearCameraDisplayState(null);
        callStateSubscriptionUnderTest.unsubscribeRearCameraDisplayState(
                iRearCameraDisplayStateListener1);
        callStateSubscriptionUnderTest.unsubscribeRearCameraDisplayState(
                iRearCameraDisplayStateListener2);

        verify(remoteCallbackListMock, never()).unregister(null);
        verify(remoteCallbackListMock, times(1)).unregister(iRearCameraDisplayStateListener1);
        verify(remoteCallbackListMock, times(1)).unregister(iRearCameraDisplayStateListener2);
    }
}
