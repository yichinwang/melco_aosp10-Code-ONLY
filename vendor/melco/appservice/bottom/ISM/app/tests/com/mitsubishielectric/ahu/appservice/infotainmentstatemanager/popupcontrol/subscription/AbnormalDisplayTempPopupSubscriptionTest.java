/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AbnormalDisplayTempPopupSubscriptionTest {
    @Mock RemoteCallbackList<IAbnormalDisplayTempPopupStatusListener> mMockRemoteCallbackList;

    @Mock IAbnormalDisplayTempPopupStatusListener mListener1;

    @Mock IAbnormalDisplayTempPopupStatusListener mListener2;

    private AbnormalDisplayTempPopupSubscription mAbnormalDisplayTempPopupSubscription;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mAbnormalDisplayTempPopupSubscription =
                new AbnormalDisplayTempPopupSubscription(mMockRemoteCallbackList);
    }

    @Test
    public void displayAbnormalTempPopupStatusChanged() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mListener2);

        mAbnormalDisplayTempPopupSubscription.displayAbnormalTempPopupStatusChanged(
                EDisplayTempPopupStatus.SHOW);

        verify(mListener1, times(1))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.SHOW);
        verify(mListener2, times(1))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.SHOW);
        verify(mMockRemoteCallbackList, times(1)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(1)).finishBroadcast();
    }

    @Test
    public void displayAbnormalTempPopupStatusNotChanged() throws RemoteException {
        mAbnormalDisplayTempPopupSubscription.displayAbnormalTempPopupStatusChanged(
                EDisplayTempPopupStatus.HIDE);

        verify(mListener1, times(0))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.HIDE);
        verify(mListener2, times(0))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.HIDE);
        verify(mMockRemoteCallbackList, times(0)).beginBroadcast();
        verify(mMockRemoteCallbackList, times(0)).finishBroadcast();
    }

    @Test
    public void subscribePopupStatusSuccess() throws RemoteException {
        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatus(mListener1);

        verify(mMockRemoteCallbackList, times(1)).register(mListener1);
        verify(mListener1, times(1))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.HIDE);
    }

    @Test
    public void subscribePopupNewStatusSuccess() throws RemoteException {
        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatusWoNotification(
                mListener1);

        verify(mMockRemoteCallbackList, times(1)).register(mListener1);
        verify(mListener1, times(0))
                .abnormalDisplayTemperaturePopupStatusChanged(any(EDisplayTempPopupStatus.class));
    }

    @Test
    public void subscribeNullListenerFail() {
        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatus(null);
        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatusWoNotification(
                null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }

    @Test
    public void catchRemoteExceptionAndNotifyAllOtherListeners() throws RemoteException {
        when(mMockRemoteCallbackList.beginBroadcast()).thenReturn(2);
        when(mMockRemoteCallbackList.getBroadcastItem(0)).thenReturn(mListener1);
        when(mMockRemoteCallbackList.getBroadcastItem(1)).thenReturn(mListener2);

        doThrow(new RemoteException("Some Err Msg"))
                .when(mListener1)
                .abnormalDisplayTemperaturePopupStatusChanged(any(EDisplayTempPopupStatus.class));

        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatus(mListener1);
        mAbnormalDisplayTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatus(mListener2);

        mAbnormalDisplayTempPopupSubscription.displayAbnormalTempPopupStatusChanged(
                EDisplayTempPopupStatus.SHOW);

        verify(mListener1, times(1))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.SHOW);
        verify(mListener2, times(1))
                .abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus.SHOW);
    }

    @Test
    public void unsubscribePopupStatusSuccess() {
        mAbnormalDisplayTempPopupSubscription.unsubscribeAbnormalDisplayTempPopupStatus(mListener1);

        verify(mMockRemoteCallbackList, times(1)).unregister(mListener1);
    }

    @Test
    public void unsubscribeNullListenerFail() {
        mAbnormalDisplayTempPopupSubscription.unsubscribeAbnormalDisplayTempPopupStatus(null);

        verifyZeroInteractions(mMockRemoteCallbackList);
    }

    @Test
    public void getAbnormalDisplayTempPopupStatus() {
        for (EDisplayTempPopupStatus status : EDisplayTempPopupStatus.values()) {
            mAbnormalDisplayTempPopupSubscription.displayAbnormalTempPopupStatusChanged(status);
            assertEquals(
                    mAbnormalDisplayTempPopupSubscription.getAbnormalDisplayTempPopupStatus(),
                    status);
        }
    }
}
