/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.ipccontrol;

import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.WIFI;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Timer;
import java.util.TimerTask;

public class IpcManagerAdapterTest {

    private Iipcmanagerserviceinterface mIipcmanagerserviceinterfaceMock = mock(
            Iipcmanagerserviceinterface.class);

    private IipcManagerTelematicRequestInterface mTelematicRequestSenderMock = mock(
            IipcManagerTelematicRequestInterface.class);

    private IIpcManagerAdapter mIpcManagerAdapter;

    final int mWifiOffInt = 0;
    final int mWifiOnInt = 1;

    public IpcManagerAdapterTest() throws RemoteException {
        when(mIipcmanagerserviceinterfaceMock.getBinderForTelematicRequest()).thenReturn(
                mTelematicRequestSenderMock);

        mIpcManagerAdapter = new IpcManagerAdapter();
        mIpcManagerAdapter.setIpcManager(mIipcmanagerserviceinterfaceMock);
    }

    @Test (expected = NullPointerException.class)
    public void setIpcManagerWithNullPointer() {
        mIpcManagerAdapter.setIpcManager(null);
    }

    @Test (expected = IllegalStateException.class)
    public void ipcManagerIsNull_OnGetBinderForTelematicRequestCallDuringNotifyCallStatus() throws RemoteException {
        mIpcManagerAdapter = new IpcManagerAdapter();

        mIpcManagerAdapter.notifyCallStatus(ECallRequest.CALL_REQUEST_B1_CALL, ECallAction.NO_ACTION);
    }

    @Test (expected = IllegalStateException.class)
    public void ipcManagerIsNull_OnGetBinderForTelematicRequestCallDuringNotifyWiFiOnOff() throws RemoteException {
        mIpcManagerAdapter = new IpcManagerAdapter();

        mIpcManagerAdapter.notifyWiFiOnOff(false);
    }

    @Test
    public void notifyCallStatusSuccessful() throws RemoteException {
        final ECallRequest callRequest = ECallRequest.CALL_REQUEST_B2_CALL;
        final ECallAction callAction = ECallAction.START;

        scheduleCallRequestNotification(callAction, callRequest, 100L);
        mIpcManagerAdapter.notifyCallStatus(callRequest, callAction);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mTelematicRequestSenderMock, times(1))
                .setStatus(CALL_ACTION, callAction.getByte());
        verify(mTelematicRequestSenderMock, times(1))
                .setStatus(CALL_REQUEST, callRequest.getByte());

        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    @Test
    public void notifyCallStatusTimeoutCase() throws RemoteException {
        final ECallRequest callRequest = ECallRequest.CALL_REQUEST_B2_CALL;
        final ECallAction callAction = ECallAction.START;

        mIpcManagerAdapter.notifyCallStatus(callRequest, callAction);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mTelematicRequestSenderMock, times(1))
                .setStatus(CALL_ACTION, callAction.getByte());
        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    @Test
    public void notifyCallStatusWrongCallActionAndRequestNotified() throws RemoteException {
        final ECallRequest callRequest = ECallRequest.CALL_REQUEST_B2_CALL;
        final ECallAction callAction = ECallAction.START;

        scheduleCallRequestNotification(ECallAction.NO_ACTION,
                ECallRequest.CALL_REQUEST_NO_CALL, 200L);
        mIpcManagerAdapter.notifyCallStatus(callRequest, callAction);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mTelematicRequestSenderMock, times(1))
                .setStatus(CALL_ACTION, callAction.getByte());
        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    @Test
    public void notifyWiFiOff() throws RemoteException {
        final boolean wifiOn = false;

        mIpcManagerAdapter.notifyWiFiOnOff(wifiOn);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mTelematicRequestSenderMock, times(1))
                .setStatus(WIFI, mWifiOffInt);
        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    @Test
    public void notifyWiFiOffTwice() throws RemoteException {
        final boolean wifiOn = false;

        mIpcManagerAdapter.notifyWiFiOnOff(wifiOn);
        mIpcManagerAdapter.notifyWiFiOnOff(wifiOn);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mIipcmanagerserviceinterfaceMock, times(1)).getBinderForTelematicRequest();
        verify(mTelematicRequestSenderMock, times(2)).setStatus(WIFI, mWifiOffInt);
        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    @Test
    public void notifyWiFiOn() throws RemoteException {
        final boolean wifiOn = true;

        mIpcManagerAdapter.notifyWiFiOnOff(wifiOn);

        verify(mTelematicRequestSenderMock, times(1))
                .subscribe(any(IipcMangerServiceListener.class));
        verify(mTelematicRequestSenderMock, times(1)).setStatus(WIFI, mWifiOnInt);
        verifyNoMoreInteractions(mTelematicRequestSenderMock);
    }

    private void scheduleCallRequestNotification(ECallAction callAction,
            ECallRequest callRequest, long delay) {
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                new Worker(callAction, callRequest).run();
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, delay);
    }

    private class Worker {

        private static final String LISTENER_FIELD_NAME = "mListener";

        private ECallAction mCallAction;
        private ECallRequest mCallRequest;

        Worker(ECallAction callAction, ECallRequest callRequest) {
            mCallAction = callAction;
            mCallRequest = callRequest;
        }

        public void run() {
            try {
                Field listenerField = mIpcManagerAdapter.getClass()
                        .getDeclaredField(LISTENER_FIELD_NAME);
                listenerField.setAccessible(true);
                IipcMangerServiceListener listener =
                        (IipcMangerServiceListener) listenerField.get(mIpcManagerAdapter);
                listener.notifyStatus(CALL_ACTION, mCallAction.ordinal());
                listener.notifyStatus(CALL_REQUEST, mCallRequest.ordinal());
            } catch (NoSuchFieldException | IllegalAccessException | RemoteException e) {
                e.printStackTrace();
            }
        }
    }
}
