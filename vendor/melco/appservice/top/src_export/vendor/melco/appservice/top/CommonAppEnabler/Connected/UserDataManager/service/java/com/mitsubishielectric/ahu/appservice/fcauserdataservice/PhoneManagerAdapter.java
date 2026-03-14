/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.DELIMITER_TWO_COLONS;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToPhoneCallStatusString;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyCallStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PhoneManagerAdapter implements ICaeAdapter<IPhoneService> {

    private RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks =
            new RemoteCallbackList<>();
    private Handler mAidlCallbacksEventsHandler = null;

    private IPhoneService mPhoneBinder = null;

    private final INotifyCallStatus mPhoneCallStatusCallback = new PhoneCallStatusCallback();
    private final static PhoneManagerAdapter INSTANCE = new PhoneManagerAdapter();

    /**
     * Constants to denote converted call status from PhoneService.
     */
    public static final String PS_CALL_STATUS_IDLE      = "IDLE";
    public static final String PS_CALL_STATUS_WAITING   = "WAITING";
    public static final String PS_CALL_STATUS_DIALING   = "DIALING";
    public static final String PS_CALL_STATUS_ACTIVE    = "ACTIVE";
    public static final String PS_CALL_STATUS_RINGING   = "RINGING";
    public static final String PS_CALL_STATUS_HOLD      = "ON_HOLD";

    /**
     * Local cache is implemented by ConcurrentHashMap to ensure thread-safety.
     * Local cache contains data, that is not converted to Uconnect constants
     * and collected "as is" from PhoneService, for proper convertation
     * see method mapCallStatuses()
     */
    private final Map<String, String> mLastPhoneCallStatusMap =
            new ConcurrentHashMap<String, String>();

    private PhoneManagerAdapter() {}

    public static PhoneManagerAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(Handler mAidlUserDataHandler,
            RemoteCallbackList<IFCAIUserDataCallback> fcaRemoteCbList) {
        mAidlCallbacksEventsHandler = mAidlUserDataHandler;
        mAidlUserDataCallbacks = fcaRemoteCbList;
    }

    @Override
    public boolean initializeConnection(IPhoneService phoneBinder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mPhoneBinder = phoneBinder;
        boolean result = false;
        try {
            mPhoneBinder.registerCallStatusCallbacks(mPhoneCallStatusCallback);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_INIT);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mPhoneBinder.unregisterCallStatusCallbacks(mPhoneCallStatusCallback);
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_TERMINATE);
            } finally {
                mPhoneBinder = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mPhoneBinder != null && mAidlCallbacksEventsHandler != null;
    }

    public HashMap<String, Integer> getDevicePhoneCallStatus() {
        Map<String, Integer> phoneCallStatus = new HashMap<String, Integer>();

        if (!isAdapterInitialized()) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_PHONE_CALL_STATUS_FAILED_BINDER_IS_NULL);
            return (HashMap<String, Integer>) phoneCallStatus;
        }

        try {
            Map<String, String> callStatus =
                    (HashMap<String, String>) mPhoneBinder.getDevicePhoneCallStatus();

            if (callStatus != null) {

                updateLocalCache(callStatus);
                /**
                 * After local cache updates, we can return it as result to client,
                 * because it will have all updated data, agreed with PhoneService's
                 */
                phoneCallStatus = mapCallStatuses(mLastPhoneCallStatusMap);

                for (Map.Entry<String, Integer> entry : phoneCallStatus.entrySet()) {
                    MLog.i(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_PHONE_CALL_STATUS_RETURNED,
                            entry.getKey() +
                            DELIMITER_TWO_COLONS +
                            ordinalToPhoneCallStatusString(entry.getValue()));
                }
            }
            else {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_PHONE_CALL_NULL_MAP_RETURNED_FROM_SERVICE);
            }
        } catch (RemoteException e) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_PHONE_CALL_STATUS);
        }
        return (HashMap<String, Integer>) phoneCallStatus;
    }

    public class PhoneCallStatusCallback extends INotifyCallStatus.Stub {

        @Override
        public void onPhoneCallStatusChange(final Map callStatus) {
            // Create event in thread-pool for execution
            mAidlCallbacksEventsHandler.post(() -> {
                notifyCallStatusAsync(callStatus);
            });
        }
    };

    private void notifyCallStatusAsync(Map<String, String> callStatus) {
        Map<String, String> callStatusMap = (HashMap<String, String>) callStatus;

        if (callStatusMap == null) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_PHONE_CALL_NULL_MAP_NOTIFIED_FROM_SERVICE);
            return;
        }

        List<String> deviceIdsToBeNotified = updateLocalCache(callStatusMap);
        Map<String, Integer> convertedCallStatusMap =
                mapCallStatuses(mLastPhoneCallStatusMap);

        for (String deviceId : deviceIdsToBeNotified) {
            Integer status = convertedCallStatusMap.get(deviceId);

            for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mAidlUserDataCallbacks.getBroadcastItem(i)
                            .onPhoneCallStatusChange(deviceId, status);
                } catch (RemoteException e) {
                    MLog.w(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_PHONE_CALL_STATUS_BROADCAST);
                }
            }
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_PHONE_CALL_STATUS_NOTIFIED,
                    deviceId + DELIMITER_TWO_COLONS + ordinalToPhoneCallStatusString(status));
            mAidlUserDataCallbacks.finishBroadcast();
        }
    }

    /**
     * Method for updating local cache agreed with incoming map from PhoneService.
     * @param callStatusMap map, received from PhoneService. Can be empty, but not null.
     * @return list with deviceIds of all devices, whose statuses should be notified to
     * 2ndPartyApps (duplicated and device disconnections are ignored).
     */
    private List<String> updateLocalCache(Map<String, String> callStatusMap) {
        /**
         * Storage with deviceIds' that are changed and need to be passed
         * to 2ndPartyApps via notification
         */
        List<String> updatedDeviceIds = new ArrayList<String>();
        List<String> connectedDevicesHFP = getConnectedDevicesHFP();
        Map<String, String> newLocalCache = new HashMap<String, String>();

        /**
         * There are two cases when an empty map can be received
         * from PhoneService:
         * 1) device has been connected for the first time
         * 2) device has been disconnected and there are no connected devices left
         * They need to be differed and handled accordingly
         */
        if (callStatusMap.isEmpty()) {
            for (String id : connectedDevicesHFP) {
                String status = mLastPhoneCallStatusMap.get(id);
                if (status == null) {
                    /**
                     * If there is no element in local cache and null is returned,
                     * treat that case as device pairing and give status IDLE to new device.
                     * Also, this deviceId and it status need to be notified to 2ndPartyApp.
                     */
                    newLocalCache.put(id, PS_CALL_STATUS_IDLE);
                    updatedDeviceIds.add(id);
                }
                else {
                    /**
                     * If this element already exists in local cache we
                     * should keep it with the same status.
                     * Treat that case as device disconnection and do not notify it to
                     * 2ndPartyApp
                     */
                    newLocalCache.put(id, status);
                }
            }
        }
        else {
            for (Map.Entry<String, String> entry : callStatusMap.entrySet()) {
                String deviceId = entry.getKey();
                String status = entry.getValue();
                String lastStatus = mLastPhoneCallStatusMap.get(deviceId);
                // ignore all devices that are not connected via HFP
                if (connectedDevicesHFP.contains(deviceId)) {
                    /**
                     * duplicates are ignored and not notified to 2ndPartyApps, but
                     * included in updated cache
                     */
                    if (lastStatus == null || !lastStatus.equals(status)) {
                        updatedDeviceIds.add(deviceId);
                    }
                    newLocalCache.put(deviceId, status);
                }
            }
        }

        mLastPhoneCallStatusMap.clear();
        mLastPhoneCallStatusMap.putAll(newLocalCache);

        return updatedDeviceIds;
    }

    /**
     * Proxy method which is used to get all devices connected via HFP
     * @return list of deviceIds of all devices connected via HFP
     */
    private List<String> getConnectedDevicesHFP() {
        return DeviceManagerAdapter.getInstance().getConnectedDevicesByBtProfile(BTProfile.HFP);
    }

    private Map<String, Integer> mapCallStatuses(Map<String, String> inMap) {
        Map<String, Integer> outMap = new HashMap<String, Integer>();

        for (Map.Entry<String,String> entry : inMap.entrySet()) {
            switch(entry.getValue()) {
                case PS_CALL_STATUS_IDLE:
                    outMap.put(entry.getKey(), PhoneCallStatus.IDLE.ordinal());
                    break;
                case PS_CALL_STATUS_DIALING:
                    outMap.put(entry.getKey(), PhoneCallStatus.DIALING.ordinal());
                    break;
                case PS_CALL_STATUS_ACTIVE:
                    outMap.put(entry.getKey(), PhoneCallStatus.ACTIVE.ordinal());
                    break;
                case PS_CALL_STATUS_HOLD:
                    outMap.put(entry.getKey(), PhoneCallStatus.ON_HOLD.ordinal());
                    break;
                case PS_CALL_STATUS_RINGING:
                    outMap.put(entry.getKey(), PhoneCallStatus.RINGING.ordinal());
                    break;
                case PS_CALL_STATUS_WAITING:
                    outMap.put(entry.getKey(), PhoneCallStatus.WAITING.ordinal());
                    break;
            }
        }
        return outMap;
    }
}
