/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.DELIMITER_TWO_COLONS;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IUserDataManager.USBPortUsage;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class CmsManagerAdapter implements ICaeAdapter<IConnectionManagementService> {

    private RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks
            = new RemoteCallbackList<>();
    private Handler mAidlCallbacksEventsHandler = null;

    private IConnectionManagementService mCmsBinder = null;
    private final static CmsManagerAdapter INSTANCE = new CmsManagerAdapter();

    private final IUsbPortChangeCallback mUsbPortChangeCallback
            = new IUsbPortChangeCallback.Stub() {

        @Override
        public void onUSBPortUsageChange(final String usbID, final int usage) {
            mAidlCallbacksEventsHandler.post(() -> {
                onUSBPortUsageChangeAsync(usbID, usage);
            });
        }

        private void onUSBPortUsageChangeAsync(String usbID, int usage) {
            USBPortUsage usageConverted = convertUSBPortUsage(usage);

            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_ON_USB_DEVICE_USAGE_STATUS_CHANGE,
                    usage, usbID + DELIMITER_TWO_COLONS + usageConverted);

            for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mAidlUserDataCallbacks.getBroadcastItem(i).
                            onUSBPortUsageChange(usbID, usageConverted.ordinal());
                } catch (RemoteException e) {
                    MLog.w(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_USAGE_STATUS_CHANGE_BROADCAST);
                }
            }
            mAidlUserDataCallbacks.finishBroadcast();
        }

        @Override
        public void onPowerPlugLoadChange(final String usbID, final float powerLoad) {
            mAidlCallbacksEventsHandler.post(() -> {
                onPowerPlugLoadChangeAsync(usbID, powerLoad);
            });
        }

        private void onPowerPlugLoadChangeAsync(String usbID, float powerLoad) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_ON_USB_DEVICE_POWER_LOAD_CHANGE,
                    powerLoad, usbID);

            for (int i = mAidlUserDataCallbacks.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    mAidlUserDataCallbacks.getBroadcastItem(i).
                            onPowerPlugLoadChange(usbID, powerLoad);
                } catch (RemoteException e) {
                    MLog.w(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_POWER_LOAD_CHANGE_BROADCAST);
                }
            }
            mAidlUserDataCallbacks.finishBroadcast();
        }
    };

    private CmsManagerAdapter() {}

    public static CmsManagerAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(Handler mAidlUserDataHandler,
            RemoteCallbackList<IFCAIUserDataCallback> fcaRemoteCbList) {
        mAidlCallbacksEventsHandler = mAidlUserDataHandler;
        mAidlUserDataCallbacks = fcaRemoteCbList;
    }

    @Override
    public boolean initializeConnection(@NonNull IConnectionManagementService binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mCmsBinder = binder;
        boolean result = false;
        try {
            mCmsBinder.registerUsbPortChangeCallback(
                    mUsbPortChangeCallback);
            result = true;
        } catch (RemoteException e) {
            MLog.e(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_INIT);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mCmsBinder.unregisterUsbPortChangeCallback(
                    mUsbPortChangeCallback);
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_TERMINATE);
            } finally {
                mCmsBinder = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mCmsBinder != null && mAidlCallbacksEventsHandler != null;
    }

    public HashMap<String, Float> getUSBPowerLoadStatus() {
        HashMap<String, Float> res = new HashMap<>();

        if (isAdapterInitialized()) {
            try {
                res = (HashMap<String, Float>) mCmsBinder.getUsbPowerLoadStatus();

                // log the resulting Map
                res.entrySet().stream().forEach(e ->
                        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                                FcaUserDataServiceLog.LOG_ID_USB_DEVICE_POWER_LOAD,
                                e.getValue(), e.getKey())
                );
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_POWER_LOAD_STATUS);
            }
        } else {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_USB_POWER_LOAD_STATUS_FAILED_BINDER_IS_NULL);
        }

        return res;
    }

    public HashMap<String, Integer> getUSBPortUsage() {
        Map<String, Integer> resConverted = new HashMap<>();

        if (isAdapterInitialized()) {
            try {
                HashMap<String, Integer> res =
                        (HashMap<String, Integer>) mCmsBinder.getUSBPortUsage();

                // log the input Map
                res.entrySet().stream().forEach(e ->
                        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                                FcaUserDataServiceLog.LOG_ID_USB_DEVICE_PORT_USAGE,
                                e.getValue(), e.getKey())
                );

                resConverted = res.entrySet().stream().collect(
                        Collectors.toMap(
                                Map.Entry::getKey,
                                e -> convertUSBPortUsage(e.getValue()).ordinal()));
            } catch (RemoteException e) {
                MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_PORT_USAGE_STATUS);
            }
        } else {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_USB_PORT_USAGE_STATUS_FAILED_BINDER_IS_NULL);
        }

        return (HashMap<String, Integer>) resConverted;
    }

    /**
     * This method determines and returns the Bluetooth address of the device that uses projection.
     * This device can be only one: connected by CarPlay or AndroidAuto or Baidu (CarLife).
     * @return Bluetooth device address
     */
    @NonNull
    public String getBTAddress() {
        if (!isAdapterInitialized()) {
            return new String();
        }
        DeviceQuery deviceQuery = getActCapabilityDeviceQuery(
                DeviceInformation.DeviceCapability.CAP_CARPLAY).
                    or(getActCapabilityDeviceQuery(
                        DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO)).
                    or(getActCapabilityDeviceQuery(DeviceInformation.DeviceCapability.CAP_CARLIFE)).
                    or(getActCapabilityDeviceQuery(
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY)).
                    or(getActCapabilityDeviceQuery(
                        DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO)).
                    or(getActCapabilityDeviceQuery(
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE));
        return getDeviceIdByQuery(deviceQuery);
    }

    @NonNull
    private DeviceQuery getActCapabilityDeviceQuery(@NonNull String capability) {
        return new DeviceQuery().actCapability(capability).
                and(new DeviceQuery().hasCapability(capability));
    }

    @NonNull
    private String getDeviceIdByQuery(@NonNull DeviceQuery query) {
        List<DeviceInformation> deviceInformationList = new ArrayList<>();
        String btAdress = null;
        try {
            deviceInformationList = mCmsBinder.getDevicesByQuery(query);
            if (deviceInformationList != null && !deviceInformationList.isEmpty()) {
                // since only one device can be connected through the projection at the same time,
                // then, accordingly, there will be only one element in the letter
                DeviceInformation deviceInfo = deviceInformationList.get(0);
                btAdress = deviceInfo.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
            }
        } catch (RemoteException ex) {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_GET_BD_ADRESS);
        }

        return btAdress != null ? btAdress : new String();
    }

    private USBPortUsage convertUSBPortUsage(int cmsVal) {
        USBPortUsage usageConverted = USBPortUsage.UNUSED;

        switch (cmsVal) {
            case Constants.USBPortUsageEnum.DATA_TRANSFER:
                usageConverted = USBPortUsage.DATA_TRANSFER;
                break;
            case Constants.USBPortUsageEnum.CHARGE_ONLY:
                usageConverted = USBPortUsage.CHARGE_ONLY;
                break;
            case Constants.USBPortUsageEnum.UNUSED:
            default:
                break;
        }

        return usageConverted;
    }
}
