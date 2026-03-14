/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    MLog.class,
})
public class AudioModeSubscriptionTest {
    @Mock private RemoteCallbackList<IAudioModeChangeListener> mCallBackListMock;

    @Mock private IAudioModeChangeListener mIAudioModeChangeListener1Mock;

    @Mock private IAudioModeChangeListener mIAudioModeChangeListener2Mock;

    @InjectMocks private AudioModeSubscription mAudioModeSubscription;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        Whitebox.setInternalState(mAudioModeSubscription, "mCallBackList", mCallBackListMock);
    }

    @Test
    public void onStateChangedNotifyAllListeners() throws RemoteException {
        when(mCallBackListMock.beginBroadcast()).thenReturn(2);
        when(mCallBackListMock.getBroadcastItem(0)).thenReturn(mIAudioModeChangeListener1Mock);
        when(mCallBackListMock.getBroadcastItem(1)).thenReturn(mIAudioModeChangeListener2Mock);

        mAudioModeSubscription.onStateChanged(EAudioMode.Unknown);
        verify(mIAudioModeChangeListener1Mock).onAudioModeChange(EAudioMode.Unknown);
        verify(mIAudioModeChangeListener2Mock).onAudioModeChange(EAudioMode.Unknown);
    }

    @Test
    public void onStateChangedOnlyFinishBroadcast() {
        mAudioModeSubscription.onStateChanged(EAudioMode.Unknown);
        verifyZeroInteractions(mIAudioModeChangeListener1Mock);
        verifyZeroInteractions(mIAudioModeChangeListener2Mock);
    }

    @Test
    public void subscribeAudioModeNew() throws RemoteException {
        mAudioModeSubscription.subscribeAudioModeWoNotification(mIAudioModeChangeListener1Mock);
        verify(mCallBackListMock).register(mIAudioModeChangeListener1Mock);
        verify(mIAudioModeChangeListener1Mock, never()).onAudioModeChange(EAudioMode.Unknown);
    }

    @Test
    public void subscribeAudioMode() throws RemoteException {
        mAudioModeSubscription.subscribeAudioMode(mIAudioModeChangeListener1Mock);
        verify(mCallBackListMock).register(mIAudioModeChangeListener1Mock);
        verify(mIAudioModeChangeListener1Mock).onAudioModeChange(EAudioMode.Unknown);
    }

    @Test
    public void subscribeAudioModeListenerIsNull() {
        mAudioModeSubscription.subscribeAudioMode(null);
        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mIAudioModeChangeListener1Mock);
        verifyZeroInteractions(mIAudioModeChangeListener2Mock);
    }

    @Test
    public void subscribeAudioModeNewListenerIsNull() {
        mAudioModeSubscription.subscribeAudioModeWoNotification(null);
        verify(mCallBackListMock, never()).register(null);
        verifyZeroInteractions(mCallBackListMock);
        verifyZeroInteractions(mIAudioModeChangeListener1Mock);
        verifyZeroInteractions(mIAudioModeChangeListener2Mock);
    }

    @Test
    public void unsubscribeAudioMode() {
        mAudioModeSubscription.unsubscribeAudioMode(mIAudioModeChangeListener1Mock);
        verify(mCallBackListMock).unregister(mIAudioModeChangeListener1Mock);
    }

    @Test
    public void unsubscribeAudioModeListenerIsNull() {
        mAudioModeSubscription.unsubscribeAudioMode(null);
        verifyZeroInteractions(mCallBackListMock);
    }

    @Test
    public void getAudioMode() {
        assertEquals(EAudioMode.Unknown, mAudioModeSubscription.getAudioMode());
    }

    @Test
    public void notifyListenerRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIAudioModeChangeListener1Mock)
                .onAudioModeChange(EAudioMode.Unknown);
        mAudioModeSubscription.subscribeAudioMode(mIAudioModeChangeListener1Mock);
        verify(mIAudioModeChangeListener1Mock).onAudioModeChange(EAudioMode.Unknown);
    }
}
