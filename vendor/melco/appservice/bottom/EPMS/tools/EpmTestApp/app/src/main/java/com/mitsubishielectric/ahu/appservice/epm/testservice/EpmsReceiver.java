/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.testservice;

import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.LogID.EPMTESTAPP_LOGS;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.EFwVersionRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.FwVersionResponse;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class EpmsReceiver extends BroadcastReceiver {

    private static final String TAG = "RECEIVER: ";
    private IEndPointManagerService mEpmService = null;
    private UpdateResultCallback mUpdateResultCallback = null;

    public EpmsReceiver() {
        mUpdateResultCallback = new UpdateResultCallback();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: " + action);
        if (mEpmService == null) {
            MLog.w(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: mEpmService is NULL");
            return;
        }
        if (action == MainActivity.INTENT_START_UPDATE_ACTION) {
            final String mPath = intent.getStringExtra("path");
            if (mPath == null) {
                MLog.w(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: Path cannot be null!");
                return;
            }
            MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: path=" + mPath);
            sendStartUpdate(mPath, mUpdateResultCallback);
            MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: start update sent");

        } else if (action == MainActivity.INTENT_GET_FW_VERSION_ACTION) {
            sendGetFwVersion();
        } else if (action == MainActivity.INTENT_GET_STATUS_ACTION) {
            sendGetStatus();
        } else {
            MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "onReceive: Unknown action received");
        }
    }

    private void sendStartUpdate(String folderPath, IUpdateResultCallback callback) {
        try {
            mEpmService.startUpdate(folderPath, callback);
        } catch (RemoteException e) {
            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    TAG + "sendStartUpdate: catch" + " RemoteException: " + e.getMessage());
        }
    }

    private void sendGetFwVersion() {
        MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "sendGetFwVersion");

        FwVersionResponse fwVersionResponse = new FwVersionResponse();

        try {
            final EFwVersionRequestResult requestResult =
                    mEpmService.getFirmwareVersion(fwVersionResponse);

            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    TAG + "receivedFwVersion:" + requestResult.name());
            if (requestResult == EFwVersionRequestResult.SUCCESS) {
                MLog.i(
                        EPMS_FUNCTION_ID,
                        EPMTESTAPP_LOGS,
                        TAG + "Main Version:" + fwVersionResponse.getMainVersion());
                MLog.i(
                        EPMS_FUNCTION_ID,
                        EPMTESTAPP_LOGS,
                        TAG
                                + "Configuration Version:"
                                + fwVersionResponse.getConfigurationVersion());
            }
        } catch (RemoteException e) {
            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    TAG + "sendGetFwVersion: catch" + " RemoteException: " + e.getMessage());
        }
    }

    private void sendGetStatus() {
        MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, TAG + "sendGetStatus");

        try {
            final EEndPointStatus status = mEpmService.getEndPointStatus();
            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    TAG + "sendGetStatus: Received status: " + status.toString());
        } catch (RemoteException e) {
            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    TAG + "sendGetStatus: catch" + " RemoteException: " + e.getMessage());
        }
    }

    public void setEpmService(IEndPointManagerService epmService) {
        mEpmService = epmService;
    }

    public void setUpdateResultCallback(UpdateResultCallback callback) {
        mUpdateResultCallback = callback;
    }
}
