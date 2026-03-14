/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EmergencyAudioStatusSubscriptionTest {
    @Mock private RemoteCallbackList<IEmergencyAudioStatusListener> mCallBackListMock;

    @Mock private IEmergencyAudioStatusListener mIEmergencyAudioStatusListenerMock;

    @InjectMocks private EmergencyAudioStatusSubscription mSubscription;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void onStateChanged() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(1);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mIEmergencyAudioStatusListenerMock);

        mSubscription.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);
        mSubscription.onStateChanged(EmergencyAudioStatus.ON);

        verify(mCallBackListMock).register(mIEmergencyAudioStatusListenerMock);
        verify(mIEmergencyAudioStatusListenerMock)
                .onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
        verify(mIEmergencyAudioStatusListenerMock)
                .onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);

        assertEquals(EmergencyAudioStatus.ON, mSubscription.getEmergencyAudioStatus());
    }

    @Test
    public void onStateChangedDoNotNotifySameStatus() throws RemoteException {
        mSubscription.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);
        mSubscription.onStateChanged(EmergencyAudioStatus.OFF);

        verify(mCallBackListMock).register(mIEmergencyAudioStatusListenerMock);
        verify(mIEmergencyAudioStatusListenerMock)
                .onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);

        assertEquals(EmergencyAudioStatus.OFF, mSubscription.getEmergencyAudioStatus());
    }

    @Test
    public void subscribeEmergencyAudioStatusListenerIsNull() {
        mSubscription.subscribeEmergencyAudioStatus(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatus() {
        mSubscription.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);

        verify(mCallBackListMock).register(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatusWoNotificationListenerIsNull() {
        mSubscription.subscribeEmergencyAudioStatusWoNotification(null);

        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatusWoNotification() {
        mSubscription.subscribeEmergencyAudioStatusWoNotification(
                mIEmergencyAudioStatusListenerMock);

        verify(mCallBackListMock).register(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void unsubscribeEmergencyAudioStatusListenerIsNull() {
        mSubscription.unsubscribeEmergencyAudioStatus(null);

        verifyZeroInteractions(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void unsubscribeEmergencyAudioStatus() {
        mSubscription.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);
        mSubscription.unsubscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);

        verify(mCallBackListMock).register(mIEmergencyAudioStatusListenerMock);
        verify(mCallBackListMock).unregister(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void getEmergencyAudioStatus() {
        assertEquals(EmergencyAudioStatus.OFF, mSubscription.getEmergencyAudioStatus());
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIEmergencyAudioStatusListenerMock)
                .onEmergencyAudioStatusChanged(any());

        mSubscription.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);

        verify(mIEmergencyAudioStatusListenerMock)
                .onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
    }
}
