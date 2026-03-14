/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.sxm;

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
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

public class SiriusXMUpdater implements IUpdater {
    // TODO: fixme for Migration use only
    class Const {
        public static final String SIRIUSXM_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.siriusxmservice";
        public static final String SIRIUSXM_SERVICE_CLASS = SIRIUSXM_SERVICE_PACKAGE + ".SiriusxmService";
    }

    private static final int MESSAGE_TIMEOUT = 1;
    private static final int UPDATE_TIMEOUT = 180000; // 3 minutes timeout
    private final IUpdateListener mUpdateListener;
    private final Context mContext;
    private String mSiriusFilePath;
    private ISiriusxmFirmwareUpdateInterface mSiriusXMService;
    private ISiriusxmFirmwareUpdateListener mSiriusxmFirmwareUpdateListener;
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;

    private Handler mTimeOutHandler;

    private ServiceConnection mSiriusXMServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            CommonLog.i(LibOtaCommonLog.LogID.SXM_SERVICE_CONNECTED);
            mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
            startUpdate();
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            CommonLog.i(LibOtaCommonLog.LogID.SXM_SERVICE_DISCONNECTED);
            mSiriusXMService = null;
        }
    };

    public SiriusXMUpdater(IUpdateListener updateListener, Context context, String siriusFilePath) {
        mUpdateListener = updateListener;
        mContext = context;
        mSiriusFilePath = siriusFilePath;

        mTimeOutHandler = new Handler() {
            @Override
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                if (msg.what == MESSAGE_TIMEOUT) {
                    mUpdateListener.onUpdateError(EEcuType.SXM, "SXM update timeout", 0);
                    CommonLog.i(LibOtaCommonLog.LogID.SXM_MESSAGE_TIMEOUT);
                }
            }
        };

        mSiriusxmFirmwareUpdateListener =
                new ISiriusxmFirmwareUpdateListener.Stub() {
                    @Override
                    public void onProgressUpdate(int progress) {
                        CommonLog.i(LibOtaCommonLog.LogID.SXM_PROGRESS_UPD, progress);
                        mTimeOutHandler.removeMessages(MESSAGE_TIMEOUT);
                        mUpdateListener.onUpdateProgress(EEcuType.SXM, progress);
                        mTimeOutHandler.sendEmptyMessageDelayed(MESSAGE_TIMEOUT, UPDATE_TIMEOUT);
                    }

                    @Override
                    public void onStatusUpdate(int status) {
                        CommonLog.i(LibOtaCommonLog.LogID.SXM_STATUS_UPD, status);
                        if (status == SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_SUCCESS) {
                            mTimeOutHandler.removeMessages(MESSAGE_TIMEOUT);
                            mUpdateListener.onUpdateCompletion(EEcuType.SXM, status);
                        } else if ((status == SiriusxmConstants.FirmwareUpdateStatus.EMMA_NOT_READY) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.START_SERVICE_FAILED) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FILE_UPLOAD_FAILED) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.UPDATE_API_FAILED) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_UNKNOWN) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_ABORTED) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FIRMWARE_UPDATE_FAILED) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.MODULE_RESET_ERROR) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FILE_NOT_EXIST) ||
                            (status == SiriusxmConstants.FirmwareUpdateStatus.FILE_IO_EXCEPTION)) {
                                mTimeOutHandler.removeMessages(MESSAGE_TIMEOUT);
                                mUpdateListener.onUpdateError(EEcuType.SXM, "SXM update failed",
                                        Error.ERROR_INSTALL_SXM_BASE + status);
                        } else {
                            CommonLog.i(LibOtaCommonLog.LogID.SXM_GENERAL, "SXM update status was ignored - " + status + ". Potential bug!");
                        }

                    }
                };
    }

    @Override
    public void startUpdate(AbstractVersion version) {
        if (mSiriusXMService == null) {
            CommonLog.i(LibOtaCommonLog.LogID.SXM_GENERAL, "Connect SXM service");
            connect();
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.SXM_GENERAL, "Retry SXM update");
            startUpdate();
        }
    }

    @Override
    public void finishUpdate() {
        disconnect();
    }

    private void startUpdate() {
        try {
            mSiriusXMService = mSiriusxmServiceInterface.getSiriusxmFirmwareInterface();
            mTimeOutHandler.sendEmptyMessageDelayed(MESSAGE_TIMEOUT, UPDATE_TIMEOUT);
            int result = mSiriusXMService.requestSiriusUpdate(
                    mSiriusFilePath,
                    mSiriusxmFirmwareUpdateListener
            );

            CommonLog.i(LibOtaCommonLog.LogID.SXM_REQ_STRING, String.valueOf(result));
        } catch (RemoteException e) {
            CommonLog.i(LibOtaCommonLog.LogID.SXM_SERVICE_CONN_EXC, e);
            e.printStackTrace();
        }
    }

    private void connect() {
        if (mSiriusXMService == null && mContext != null) {
            Intent intent = new Intent();
            intent.setClassName(Const.SIRIUSXM_SERVICE_PACKAGE, Const.SIRIUSXM_SERVICE_CLASS);
            mContext.bindService(intent, mSiriusXMServiceConnection, Context.BIND_AUTO_CREATE);
            CommonLog.i(LibOtaCommonLog.LogID.SXM_CONNECTED);
        } else {
            CommonLog.d(LibOtaCommonLog.LogID.SXM_GENERAL, "Connect SXM ignored");
        }
    }

    private void disconnect() {
        if (mSiriusXMService != null && mContext != null) {
            // TODO: 22.04.20 unsubscribe
            mContext.unbindService(mSiriusXMServiceConnection);
            mSiriusXMService = null;
        }
    }
}
