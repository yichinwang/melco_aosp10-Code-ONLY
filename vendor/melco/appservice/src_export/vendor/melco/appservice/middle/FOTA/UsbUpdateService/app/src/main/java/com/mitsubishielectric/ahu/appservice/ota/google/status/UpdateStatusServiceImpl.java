/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;

import java.util.List;
import java.util.LinkedList;

import static com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS.UPDATE_NOT_STARTED;

public class UpdateStatusServiceImpl implements IUpdateStatusSetter {
    private List<IUpdateStatusListener> mListeners = new LinkedList<>();
    private static final String LAST_STATUS_KEY = "last_status";
    private UPDATE_STATUS mStatus = UPDATE_NOT_STARTED;
    private boolean mABSyncInProgress = false;
    private IPersistentStore mPersistentStore = null;
    private Handler mHandler;

    public UpdateStatusServiceImpl(Context context, IPersistentStore persistentStore) {
        mHandler = new Handler(context.getMainLooper());
        initPersistentStore(persistentStore);
    }

    public void subscribeListener(IUpdateStatusListener listener) {
        if (listener == null) {
            UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UpdateStatusService.subscribeListener listener is null");
        } else if (mListeners.contains(listener)) {
            UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UpdateStatusService.subscribeListener listener was already registered");
        } else {
            mListeners.add(listener);
        }
    }

    public void requestResult() {
        mHandler.post(this::notifyResult);
    }

    @Override
    public synchronized void setStatus(UPDATE_STATUS status) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                "UpdateStatusService.setStatus status = " + status.toString() +
                        " mStatus = " + status.toString());
        if (!mStatus.isEqual(status)) {
            mStatus = status;
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                    "UpdateStatusService.setStatus Save persistent mStatus = " + status.toString());
            mPersistentStore.writeInt(LAST_STATUS_KEY, mStatus.toInteger());
        }
    }

    private void initPersistentStore(IPersistentStore persistentStore) {
        mPersistentStore = persistentStore;
        try {
            mStatus = UPDATE_STATUS.fromInteger(mPersistentStore.readInt(LAST_STATUS_KEY, UPDATE_NOT_STARTED.toInteger()));
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                    "UpdateStatusService.initPersistentStore Read persistent mStatus = " + mStatus.toString());
        } catch (IllegalArgumentException ex) {
            UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UpdateStatusService.initPersistentStore Error: " + ex.toString());
            mStatus = UPDATE_NOT_STARTED;
        }
    }

    @Override
    public synchronized void setABSyncStatus(boolean inProgress) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                "UpdateStatusService.setABSyncStatus inProgress = " + inProgress +
                        " mABSyncInProgress = " + mABSyncInProgress);
        if (mABSyncInProgress != inProgress) {
            mABSyncInProgress = inProgress;
        }
    }

    private synchronized void notifyResult() {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UpdateStatusService.notifyResult");
        UPDATE_STATUS status2notify = (mStatus == UPDATE_STATUS.UPDATE_FINISHED && mABSyncInProgress)
                ? UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED : mStatus;
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UpdateStatusService.notifyResult status2notify = " + status2notify +
                "mListeners: " + mListeners.size());
        for (IUpdateStatusListener listener : mListeners) {
            try {
                listener.onResult(status2notify);
            } catch (RemoteException e) {
                UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral,
                        "UpdateStatusService: Access to listener failed: " + e.toString());
            }
        }
    }
}
