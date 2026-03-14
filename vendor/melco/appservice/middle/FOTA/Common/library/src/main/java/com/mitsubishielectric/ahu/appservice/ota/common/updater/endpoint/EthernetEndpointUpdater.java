/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.endpoint;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

import java.io.File;
import java.util.Objects;

public class EthernetEndpointUpdater implements IUpdater {

    private static final String END_POINT_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.epm.service";
    private static final String END_POINT_SERVICE_NAME = ".EndPointManagerService";
    public static final String UPDATE_FILENAME = "ep_fw.zip";

    private static final int MESSAGE_UPDATE_TIMEOUT = 1;
    private static final int MESSAGE_ROLLBACK_TIMEOUT = 2;
    private static final int UPDATE_TIMEOUT_MSEC =
            (UAHelper.getUAType() == UAHelper.UAType.SIMPLE) ? 60_000 : 120_000; // 60/120s timeout
    private static final int ROLLBACK_TIMEOUT_MSEC = 60_000; // 60 seconds timeout
    public static final String ROLLBACK_FW_DIR = "/vendor/etc/firmware";
    private final IUpdateListener mUpdateListener;
    private final Context mContext;
    private IEndPointManagerService mEndPointManagerService;
    private final UpdateResultCallback mUpdateResultCallback;
    private final Handler mTimeOutHandler;
    private final EthernetEndpointServiceConnection mEndPointManagerServiceConnection;

    public EthernetEndpointUpdater(IUpdateListener updateListener, Context context) {
        mUpdateListener = Objects.requireNonNull(updateListener, "EthernetEndpointUpdater: updateListener is NULL");
        mContext = Objects.requireNonNull(context, "EthernetEndpointUpdater: context is NULL");

        mTimeOutHandler = new EthernetEndpointErrorHandler(this);
        mUpdateResultCallback = new UpdateResultCallback();
        mEndPointManagerServiceConnection = new EthernetEndpointServiceConnection(this);
    }

    @Override
    public void startUpdate(AbstractVersion version) {
        connectAndRun(this::start);
    }

    @Override
    public void rollbackUpdate() {
        connectAndRun(this::rollback);
    }

    @Override
    public void finishUpdate() {
        disconnect();
    }

    private void connectAndRun(Runnable callback) {
        if (mEndPointManagerService == null) {
            CommonLog.i(LibOtaCommonLog.LogID.EEU_BIND_EPM);
            Intent intent = new Intent();
            intent.setClassName(
                    END_POINT_SERVICE_PACKAGE_NAME,
                    END_POINT_SERVICE_PACKAGE_NAME + END_POINT_SERVICE_NAME);
            mEndPointManagerServiceConnection.setCallback(callback);
            mContext.bindService(
                    intent,
                    mEndPointManagerServiceConnection,
                    Context.BIND_AUTO_CREATE);
        } else {
            callback.run();
        }
    }

    private void disconnect() {
        if (mEndPointManagerService != null) {
            CommonLog.i(LibOtaCommonLog.LogID.EEU_UNBIND_EPM);
            mContext.unbindService(mEndPointManagerServiceConnection);
        }
    }

    private boolean isUpdateSucceeded(EUpdateStatus status) {
        return status == EUpdateStatus.NO_ERROR;
    }

    private void start() {
        EUpdateRequestResult result;
        try {
            mTimeOutHandler.removeMessages(MESSAGE_UPDATE_TIMEOUT);
            mTimeOutHandler.sendEmptyMessageDelayed(MESSAGE_UPDATE_TIMEOUT, UPDATE_TIMEOUT_MSEC);
            result = mEndPointManagerService.startUpdate(
                    UAHelper.getUpdateDir() + File.separator + UPDATE_FILENAME,
                    mUpdateResultCallback
            );
            CommonLog.i(LibOtaCommonLog.LogID.EEU_REQ_RESULT, result.toString());
            if (result != EUpdateRequestResult.NO_ERROR) {
                mTimeOutHandler.removeMessages(MESSAGE_UPDATE_TIMEOUT);
                mUpdateListener.onUpdateError(
                        EEcuType.ENDPOINT,
                        "EthernetEndpoint update failed",
                        Error.ERROR_INSTALL_RR_ENDPOINT_BASE + result.ordinal());
            }
        } catch (RemoteException e) {
            CommonLog.e(LibOtaCommonLog.LogID.EEU_SERVICE_CONN_EXC, e.toString());
        }
    }

    private void rollback() {
        EUpdateRequestResult result;
        try {
            mTimeOutHandler.removeMessages(MESSAGE_ROLLBACK_TIMEOUT);
            mTimeOutHandler.sendEmptyMessageDelayed(MESSAGE_ROLLBACK_TIMEOUT, ROLLBACK_TIMEOUT_MSEC);
            result = mEndPointManagerService.startUpdate(
                    ROLLBACK_FW_DIR + File.separator + UPDATE_FILENAME,
                    mUpdateResultCallback
            );
            CommonLog.i(LibOtaCommonLog.LogID.EEU_REQ_RESULT, result.toString());
            if (result != EUpdateRequestResult.NO_ERROR) {
                mTimeOutHandler.removeMessages(MESSAGE_ROLLBACK_TIMEOUT);
                mUpdateListener.onRollbackError(
                        EEcuType.ENDPOINT,
                        "EthernetEndpoint rollback failed",
                        Error.ERROR_INSTALL_RR_ENDPOINT_BASE + result.ordinal());
            }
        } catch (RemoteException e) {
            CommonLog.e(LibOtaCommonLog.LogID.EEU_SERVICE_CONN_EXC, e.toString());
        }
    }

    class UpdateResultCallback extends IUpdateResultCallback.Stub {

        @Override
        public void onUpdateFinished(EUpdateStatus status) {
            try {
                CommonLog.i(LibOtaCommonLog.LogID.EEU_CALLBACK_RESULT, status.toString());
                if (mTimeOutHandler.hasMessages(MESSAGE_UPDATE_TIMEOUT)) {
                    mTimeOutHandler.removeMessages(MESSAGE_UPDATE_TIMEOUT);
                    if (isUpdateSucceeded(status)) {
                        mUpdateListener.onUpdateCompletion(EEcuType.ENDPOINT, status.ordinal());
                    } else {
                        mUpdateListener.onUpdateError(
                                EEcuType.ENDPOINT,
                                "EthernetEndpoint update failed",
                                Error.ERROR_INSTALL_CB_ENDPOINT_BASE + status.ordinal());
                    }
                } else if (mTimeOutHandler.hasMessages(MESSAGE_ROLLBACK_TIMEOUT)) {
                    mTimeOutHandler.removeMessages(MESSAGE_ROLLBACK_TIMEOUT);
                    if (isUpdateSucceeded(status)) {
                        mUpdateListener.onRollbackCompletion(EEcuType.ENDPOINT, status.ordinal());
                    } else {
                        mUpdateListener.onRollbackError(
                                EEcuType.ENDPOINT,
                                "EthernetEndpoint rollback failed",
                                Error.ERROR_INSTALL_CB_ENDPOINT_BASE + status.ordinal());
                    }
                } else {
                    CommonLog.e(LibOtaCommonLog.LogID.GENERAL_STRING, "No messages! ERROR");
                }
            } catch (NullPointerException e) {
                CommonLog.e(LibOtaCommonLog.LogID.EEU_CALLBACK_IS_NULL, e.toString());
            }
        }
    }

    static class EthernetEndpointServiceConnection implements ServiceConnection {
        private Runnable mCallback;
        private final EthernetEndpointUpdater mUpdater;

        public EthernetEndpointServiceConnection(EthernetEndpointUpdater updater) {
            mUpdater = updater;
        }

        public void setCallback(Runnable callback) {
            mCallback = callback;
        }

        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            CommonLog.i(LibOtaCommonLog.LogID.EEU_EPM_CONNECTED);
            mUpdater.mEndPointManagerService = IEndPointManagerService.Stub.asInterface(service);
            mCallback.run();
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            CommonLog.i(LibOtaCommonLog.LogID.EEU_EPM_DISCONNECTED);
            mUpdater.mEndPointManagerService = null;
        }
    }

    static class EthernetEndpointErrorHandler extends Handler {
        private final EthernetEndpointUpdater mUpdater;

        public EthernetEndpointErrorHandler(EthernetEndpointUpdater updater) {
            mUpdater = updater;
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
            case MESSAGE_UPDATE_TIMEOUT:
                mUpdater.disconnect();
                mUpdater.mUpdateListener.onUpdateError(EEcuType.ENDPOINT,
                        "EthernetEndpoint update timeout",
                        Error.ERROR_INSTALL_HC_ENDPOINT_NO_RES_FROM_EPMS);
                CommonLog.i(LibOtaCommonLog.LogID.EEU_MESSAGE_UPDATE_TIMEOUT);
                break;
            case MESSAGE_ROLLBACK_TIMEOUT:
                mUpdater.disconnect();
                mUpdater.mUpdateListener.onRollbackError(EEcuType.ENDPOINT,
                        "EthernetEndpoint rollback timeout", Error.ERROR_INSTALL_HC_ENDPOINT_NO_RES_FROM_EPMS);
                CommonLog.i(LibOtaCommonLog.LogID.EEU_MESSAGE_ROLLBACK_TIMEOUT);
                break;
            default:
                break;
            }
        }
    }
}
