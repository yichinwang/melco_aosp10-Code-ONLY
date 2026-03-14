/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.DELIMITER_TWO_COLONS;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToDmPhoneStatusString;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToPhoneCallStatusString;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Pair;

import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorPhoneStatusListener;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.util.HashMap;
import java.util.Map;

public class SmartProjectionAdapter implements ICaeAdapter<DeviceMirrorManager> {

    /** A phone call status which should not be notified to clients. */
    private static final int CALL_STATUS_SKIP = -1;

    private RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks =
            new RemoteCallbackList<>();
    private Handler mAidlCallbacksEventsHandler = null;
    private DeviceMirrorManager mDeviceMirrorManager = null;
    // key - Bluetooth adress, value - phone call status
    private Pair<String, Integer> mLastPhoneCallStatus = null;

    private final static SmartProjectionAdapter INSTANCE = new SmartProjectionAdapter();

    /**
     * Cache of active (not IDLE) call IDs received from DeviceMirrorManager.
     * Key is callId, value is phone call status (from DeviceMirrorConst.PhoneStatus).
     */
    private HashMap<Integer, Integer> mCallStatuses = new HashMap<>();

    private SmartProjectionAdapter() {}

    public static SmartProjectionAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean initializeConnection(@NonNull DeviceMirrorManager binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mDeviceMirrorManager = binder;
        mDeviceMirrorManager.registerPhoneStatusListener(mDeviceMirrorPhoneStatusListener);
        return true;
    }

    public void initializeCallback(@NonNull Handler mAidlUserDataHandler,
            @NonNull RemoteCallbackList<IFCAIUserDataCallback> fcaRemoteCbList) {
        mAidlCallbacksEventsHandler = mAidlUserDataHandler;
        mAidlUserDataCallbacks = fcaRemoteCbList;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            mDeviceMirrorManager.unregisterPhoneStatusListener(mDeviceMirrorPhoneStatusListener);
            mDeviceMirrorManager = null;
        }

        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mDeviceMirrorManager != null && mAidlCallbacksEventsHandler != null;
    }

    // notifyCallStatusAsync and getDevicePhoneCallStatus methods must be synchronized since both
    // use a non-thread-safe resource (pair that cache last phone call status)
    @NonNull
    public synchronized HashMap<String, Integer> getDevicePhoneCallStatus() {
        HashMap<String, Integer> phoneCallStatus = new HashMap<String, Integer>();
        if (!isAdapterInitialized()) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_DEVICE_PHONE_CALL_STATUS_BINDER_NULL);
        } else if (mLastPhoneCallStatus == null) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_PHONE_CALL_STATUS_NOT_YET_RECEIVED);
        } else {
            phoneCallStatus.put(mLastPhoneCallStatus.first, mLastPhoneCallStatus.second);
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_PHONE_CALL_STATUS_RETURNED,
                    mLastPhoneCallStatus.first +
                    DELIMITER_TWO_COLONS +
                    ordinalToPhoneCallStatusString(mLastPhoneCallStatus.second));
        }

        return phoneCallStatus;
    }

    private DeviceMirrorPhoneStatusListener mDeviceMirrorPhoneStatusListener =
            new DeviceMirrorPhoneStatusListener() {

        @Override
        public void onPhoneStatusChanged(int status) {
            /*
             * NOTE: this callback will be deprecated.
             * Detailed information:
             * 1. https://600.sandamelco.jp/Wiki2/display/CAGPJ/Gen4_DVM_Design, search for
             * carplay-call-api_v3.1.xlsx
             * 2. See comments in https://600.sandamelco.jp/JIRA2/browse/CACDF-171755
             */
        }

        @Override
        public void onPhoneStatusChanged(int callId, int status) {
            mAidlCallbacksEventsHandler.post(() -> {
                notifyCallStatusAsync(callId, status);
            });
        }

        @Override
        public void onNotifyPhoneName(String name) {}

        @Override
        public void onNotifyPhoneNumber(String num) {}

        @Override
        public void onNotifyPhoneCallTime(long seconds) {}

        @Override
        public void onNotifyPhoneMuteStatus(int status) {}

    };

    // notifyCallStatusAsync and getDevicePhoneCallStatus methods must be synchronized since both
    // use a non-thread-safe resource (pair that cache last phone call status)
    private synchronized void notifyCallStatusAsync(int callId, int status) {
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_DMPSL_ON_PHONE_STATUS_CHNAGED,
                callId, ordinalToDmPhoneStatusString(status));
        String btAdress = CmsManagerAdapter.getInstance().getBTAddress();
        int returnStatus = convertedCallStatus(callId, status);

        if (returnStatus == CALL_STATUS_SKIP) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_SKIP_CALL_STATUS_NOTIF);
            return;
        }

        for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
            try {
                mAidlUserDataCallbacks.getBroadcastItem(i)
                        .onPhoneCallStatusChange(btAdress, returnStatus);
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.
                        LOG_ID_REMOTE_EXCEPTION_ON_PROJECTION_CALL_STATUS_BROADCAST);
            }
        }

        mAidlUserDataCallbacks.finishBroadcast();
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_PHONE_CALL_STATUS_NOTIFIED,
                btAdress + DELIMITER_TWO_COLONS + ordinalToPhoneCallStatusString(returnStatus));

        mLastPhoneCallStatus = (!btAdress.isEmpty()) ?
                new Pair<String,Integer>(btAdress, returnStatus) : null;
    }

    private int convertedCallStatus(int callId, int status) {
        int res = CALL_STATUS_SKIP;

        if (PhoneStatus.PHONE_READY.toNumber() == status ||
                PhoneStatus.PHONE_DISCONNECTED.toNumber() == status ||
                PhoneStatus.CALL_ENDED.toNumber() == status) {
            mCallStatuses.remove(callId);
            /*
             * Do not consider other calls. See comments
             * in https://600.sandamelco.jp/JIRA2/browse/CACDF-171755.
             * if (mCallStatuses.isEmpty()) {
             *    res = PhoneCallStatus.IDLE.ordinal();
             * }
             */
            res = PhoneCallStatus.IDLE.ordinal();
        } else if (PhoneStatus.INCOMING_CALL.toNumber() == status) {
            // if the previously call is CALL_ACTIVED or CALL_HELD and the next status is
            // INCOMING_CALL, so now the status is WAITING
            if (mCallStatuses.containsValue(PhoneStatus.CALL_ACTIVED.toNumber()) ||
                    mCallStatuses.containsValue(PhoneStatus.CALL_HELD.toNumber())) {
                res = PhoneCallStatus.WAITING.ordinal();
            } else {
                res = PhoneCallStatus.RINGING.ordinal();
            }
            mCallStatuses.put(callId, status);
        } else if (PhoneStatus.OUTGOING_CALL.toNumber() == status) {
            res = PhoneCallStatus.DIALING.ordinal();
            mCallStatuses.put(callId, status);
        } else if (PhoneStatus.CALL_ACTIVED.toNumber() == status) {
            res = PhoneCallStatus.ACTIVE.ordinal();
            mCallStatuses.put(callId, status);
        } else if (PhoneStatus.CALL_HELD.toNumber() == status) {
            res = PhoneCallStatus.ON_HOLD.ordinal();
            mCallStatuses.put(callId, status);
        } else {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNKNOWN_PHONE_CALL_STATUS, status);
            mCallStatuses.put(callId, status);
        }

        for (Map.Entry<Integer, Integer> entry : mCallStatuses.entrySet()) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_CALL_STATUSES_MAP,
                    entry.getKey(), ordinalToDmPhoneStatusString(entry.getValue()));
        }

        return res;
    }
}
