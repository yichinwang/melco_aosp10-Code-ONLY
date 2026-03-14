/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.DELIMITER_TWO_COLONS;
import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.LogUtil.ordinalToBtProfileString;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DeviceManagerAdapter implements ICaeAdapter<IDeviceManagerService> {

    private RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks
            = new RemoteCallbackList<>();
    private Handler mAidlCallbacksEventsHandler = null;
    private static final DeviceManagerAdapter INSTANCE = new DeviceManagerAdapter();

    public static enum ConnectionType {
        PROJECTION_CONNECTION,
        HFP_PROTOCOL_CONNECTION,
        NO_CONNECTIONS
    }

    /**
     * Variable contains IBinder instance of DeviceManagerService
     */
    private IDeviceManagerService mDeviceManagerSrvBinder = null;

    private final IDeviceManagerConnectionCallbacks mDeviceManagerConnectionListener
            = new IDeviceManagerConnectionCallbacks.Stub() {

        @Override
        public void notifyProfileStatusChanged(final String deviceId,
                final int profileType, final int profileStatus) {
            mAidlCallbacksEventsHandler.post(() -> {
                notifyProfileStatusChangedAsync(deviceId, profileType, profileStatus);
            });
        }

        private void notifyProfileStatusChangedAsync(String deviceId,
                int profileType, int profileStatus) {
            BTProfile btProfile = convertBTProfileData(profileType);
            // if a received profile type is an "invalid", just abort notification of 2ndPartyApps
            if (btProfile == null) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_NOTIFIED_BT_PROFILE_INVALID);
                return;
            }

            boolean isDeviceConnected = (profileStatus == DeviceConstants.ConnectionState.CONNECTED);

            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_ON_BT_DEVICE_PROFILE_STATUS_CHANGE,
                    isDeviceConnected ? 1 : 0, deviceId + DELIMITER_TWO_COLONS + btProfile);

            // notify clients about change of bluetooth device status
            for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mAidlUserDataCallbacks.getBroadcastItem(i).
                            onBTDeviceStatusChange(deviceId, btProfile.ordinal(), isDeviceConnected);
                } catch (RemoteException e) {
                    MLog.w(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_BT_DEVICE_PROFILE_STATUS_CHANGE_BROADCAST);
                }
            }
            mAidlUserDataCallbacks.finishBroadcast();
        }
    };

    private DeviceManagerAdapter() {}

    public static DeviceManagerAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(Handler mAidlUserDataHandler,
            RemoteCallbackList<IFCAIUserDataCallback> fcaRemoteCbList) {
        mAidlCallbacksEventsHandler = mAidlUserDataHandler;
        mAidlUserDataCallbacks = fcaRemoteCbList;
    }

    @Override
    public boolean initializeConnection(@NonNull IDeviceManagerService dmBinder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mDeviceManagerSrvBinder = dmBinder;
        boolean result = false;
        try {
            mDeviceManagerSrvBinder.registerDeviceConnectionCallbacks(
                    mDeviceManagerConnectionListener);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_INIT);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mDeviceManagerSrvBinder.unregisterDeviceConnectionCallbacks(
                        mDeviceManagerConnectionListener);
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_TERMINATE);
            } finally {
                mDeviceManagerSrvBinder = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mDeviceManagerSrvBinder != null && mAidlCallbacksEventsHandler != null;
    }

    public HashMap<String, Integer> getConnectedDevices() {

        HashMap<String, Integer> res = new HashMap<>();

        if (!isAdapterInitialized()) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_CONNECTED_DEVICES_DMS_BINDER_IS_NULL);
            return res;
        }

        // fetch connected BT devices
        List<String> hfpDeviceList = getConnectedDevicesByBtProfile(BTProfile.HFP);
        List<String> a2dpDeviceList = getConnectedDevicesByBtProfile(BTProfile.A2DP);
        List<String> pbapDeviceList = getConnectedDevicesByBtProfile(BTProfile.PBAP);

        // collect all fetched BT devices to the resulting map considering their priority
        hfpDeviceList.forEach(e -> res.put(e, BTProfile.HFP.ordinal()));
        a2dpDeviceList.forEach(e -> res.put(e, BTProfile.A2DP.ordinal()));
        pbapDeviceList.forEach(e -> res.put(e, BTProfile.PBAP.ordinal()));

        // log fetched list of connected BT devices
        for (Map.Entry<String, Integer> device : res.entrySet()) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_CONNECTED_DEVICE,
                    device.getKey() +
                    DELIMITER_TWO_COLONS +
                    ordinalToBtProfileString(device.getValue()));
        }

        return res;
    }

    @NonNull
    List<String> getConnectedDevicesByBtProfile(@NonNull BTProfile profile) {
        List<String> res = new ArrayList<>();
        if (!isAdapterInitialized()) {
            return res;
        }

        // default value is always mapped to some DeviceManager constant in the switch-case
        int converted = -1;

        switch (profile) {
            case HFP:
                converted = DeviceConstants.PROFILE_HFP;
                break;
            case A2DP:
                converted = DeviceConstants.PROFILE_A2DP;
                break;
            case PBAP:
                converted = DeviceConstants.PROFILE_PBAP;
                break;
        }

        try {
            res = mDeviceManagerSrvBinder.getConnectedDeviceList(converted).stream()
                    .map(DeviceData::getDeviceId).collect(Collectors.toList());
        } catch (RemoteException e) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTED_DEVICE_LIST);
        }

        return res;
    }

    public ConnectionType getTypeOfCurrentConnectedDevice() {
        ConnectionType res = ConnectionType.NO_CONNECTIONS;
        if (!isAdapterInitialized()) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_CONNECTION_TYPE_BINDER_IS_NULL);
            return res;
        }

        try {
            List<DeviceData> hfpConnection = mDeviceManagerSrvBinder
                    .getConnectedDeviceList(DeviceConstants.PROFILE_HFP);

            if (!hfpConnection.isEmpty()) {
                res = ConnectionType.HFP_PROTOCOL_CONNECTION;
            } else {
                int projectionProfile = mDeviceManagerSrvBinder.getActiveProjectionProfile();

                if (projectionProfile != DeviceConstants.FUNCTION_INVALID) {
                    res = ConnectionType.PROJECTION_CONNECTION;
                }
            }
        } catch (RemoteException e) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTION_TYPE);
        }

        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_RETURN_CONNECTION_TYPE, res.name());
        return res;
    }

    /**
     * This function maps id of bluetooth profile that has been obtained
     * from DeviceManagerService to one of the values that are declared in
     * the BTProfile enumeration (defined in IUserDataManager).
     *
     * "null" is returned if an obtained value is not listed in
     * the IUserDataManager API and considered as "unknown".
     */
    private BTProfile convertBTProfileData(int deviceProfileId) {
        BTProfile res = null;

        switch (deviceProfileId) {
            case DeviceConstants.PROFILE_HFP:
                res = BTProfile.HFP;
                break;
            case DeviceConstants.PROFILE_PBAP:
                res = BTProfile.PBAP;
                break;
            case DeviceConstants.PROFILE_A2DP:
                res = BTProfile.A2DP;
                break;
            default :
                break;
        }

        return res;
    }
}
