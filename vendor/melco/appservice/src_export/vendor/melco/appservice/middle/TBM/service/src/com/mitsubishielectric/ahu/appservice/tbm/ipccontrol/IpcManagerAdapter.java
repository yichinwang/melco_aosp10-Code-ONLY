/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.ipccontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CALL_ACTION_SET_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CALL_REQUEST_SET_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CALL_REQUEST_SET_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IPCMA_NOTIFY_IPCMANAGER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IPCMA_SET_IPC_MANAGER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.WIFI;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;

import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * This class is responsible for sending notifications to IPC Manager
 */
public final class IpcManagerAdapter implements IIpcManagerAdapter {

    private static final int PERMITS = 1;
    private static final long TIMEOUT_MS = 1000;

    private final Semaphore mSemaphore = new Semaphore(PERMITS);

    private Iipcmanagerserviceinterface mIpcManager;
    private IipcManagerTelematicRequestInterface mTelematicRequestSender;

    private int mCallAction;
    private int mCallRequest;

    private final IipcMangerServiceListener mListener = new IipcMangerServiceListener.Stub() {

        @Override
        public void notifyStatus(int kind, int value) {
            if (kind == CALL_ACTION && value == mCallAction) {
                MLog.i(TBM_FUNCTION_ID, CALL_ACTION_SET_SUCCESS, value);
                mSemaphore.release();
            }
            if (kind == CALL_REQUEST && value == mCallRequest) {
                MLog.i(TBM_FUNCTION_ID, CALL_REQUEST_SET_SUCCESS, value);
            }
        }

        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) {
            // No need to handle this notification
        }

        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) {
            if (requestResult == IpcManagerConstants.IpcRequestResult.SUCCESS) {
                notifyStatus(kind, value);
            }
        }
    };

    @Override
    public synchronized void notifyCallStatus(ECallRequest callRequest, ECallAction callAction)
            throws RemoteException, IllegalStateException {
        checkIpcManagerConnection();
        mCallAction = callAction.getByte();
        mCallRequest = callRequest.getByte();
        mSemaphore.acquireUninterruptibly();
        MLog.i(TBM_FUNCTION_ID, IPCMA_NOTIFY_IPCMANAGER,
                "callAction = " + callAction.name());
        mTelematicRequestSender.setStatus(CALL_ACTION, mCallAction);
        try {
            if (mSemaphore.tryAcquire(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                MLog.i(TBM_FUNCTION_ID, IPCMA_NOTIFY_IPCMANAGER,
                        "callRequest = " + callRequest.name());
                mTelematicRequestSender.setStatus(CALL_REQUEST, mCallRequest);
            }
        } catch (InterruptedException e) {
            logException(CALL_REQUEST_SET_EXCEPTION, e);
            Thread.currentThread().interrupt();
        } finally {
            mSemaphore.release();
        }
    }

    @Override
    public void notifyWiFiOnOff(boolean on) throws RemoteException, IllegalStateException {
        MLog.i(TBM_FUNCTION_ID, IPCMA_NOTIFY_IPCMANAGER, "Setting wifi on: " + on);
        checkIpcManagerConnection();
        mTelematicRequestSender.setStatus(WIFI, on ? 1 : 0);
    }

    @Override
    public void setIpcManager(Iipcmanagerserviceinterface ipcManager) {
        mIpcManager = Objects.requireNonNull(ipcManager,
                "TBM. IpcManagerAdapter. IPC manager parameter is null");
        MLog.i(TBM_FUNCTION_ID, IPCMA_SET_IPC_MANAGER);
    }

    private void checkIpcManagerConnection() throws RemoteException, IllegalStateException {
        if (mIpcManager == null) {
            throw new IllegalStateException("TBM. IpcManagerAdapter. IPC Manager is null");
        }

        if (mTelematicRequestSender == null) {
            mTelematicRequestSender = mIpcManager.getBinderForTelematicRequest();
            mTelematicRequestSender.subscribe(mListener);
        }
    }
}
