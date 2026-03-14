/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.NCM_OBSERVER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NcmObserverEnum.HANDLE_NCM_ATTACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NcmObserverEnum.HANDLE_NCM_DETACH;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.FirewallWrapper;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey;
import java.util.Map;

public final class NcmObserver {

    private static final LogdogCMS mLog = new LogdogCMSImpl(NCM_OBSERVER.ordinal());
    private static final boolean ROLE_SWITCH_ACTIVE = true;
    public static final int NCM_PRODUCT_ID = 0x4910;
    public static final int NCM_VENDOR_ID = 0x0424;

    private final ICmsContext mContext;
    private String mNcmInterface = "0:usb0";

    public NcmObserver(@NonNull ICmsContext context) {
        mContext = context;
    }

    public boolean handleNcmAttach(@Nullable InternalUsbDevice device) {
        mLog.m(HANDLE_NCM_ATTACH, "handleNcmAttach " + device);
        boolean result = false;
        if (device != null
                && device.getProductId() == NCM_PRODUCT_ID
                && device.getVendorId() == NCM_VENDOR_ID) {

            IVehicleInfoProvider vehicleInfoProvider =
                    mContext.getMelcoService(IVehicleInfoProvider.class);
            if (UsbUtils.isNcmRoleSwitchSupported(vehicleInfoProvider.getVehicleLine())) {
                // CACAQ-11422
                // 500BEV should be processed in NetworkManagementService
                String ncmInterface = device.getNcmIface();
                if (TextUtils.isEmpty(ncmInterface)) {
                    ncmInterface = "0:usb0";
                }
                mNcmInterface = ncmInterface;
                result = true;

            } else {

                IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
                UsbDescriptor usbDescriptor = usbManager.getLastFrontPortDevice();

                usbManager.setConfigured(INVALID_DEVICE_ID);
                if (usbDescriptor != null) {
                    int deviceId = usbDescriptor.getDeviceId();

                    boolean roleSwitchMode = usbManager.isRoleSwitch(deviceId);
                    if (roleSwitchMode) {
                        // current action which shall be done during NCM attach are placed in
                        // NetworkManagementServiceListener to speed up CP starting.
                        // So here we just update device information data which cannot be retrieved
                        // during interface link up.
                        mContext.getLocalService(IDeviceInfoManager.class)
                                .setRuntimeData(deviceId, collectUsbData(device));

                        mLog.i(HANDLE_NCM_ATTACH, "handleNcmAttach: for non 500BEV");
                        usbManager.setConfigured(deviceId);
                        usbManager.unsetSwitchModeFlag(deviceId);
                        mContext.getLocalService(ICallbackManager.class)
                                .onUsbDeviceAttach(
                                        deviceId,
                                        usbDescriptor.getUsbDevice(),
                                        ROLE_SWITCH_ACTIVE,
                                        usbDescriptor.getHubPort());

                        usbManager.updateUsbPortUsageStatus(usbDescriptor.getHubPort());

                        mContext.getMelcoService(FirewallWrapper.class).firewallAct(deviceId, true);
                        result = true;
                    }
                }
            }
        }
        mLog.i(HANDLE_NCM_ATTACH, result);
        return result;
    }

    public boolean handleNcmDetach(@Nullable UsbDevice device) {
        mLog.m(HANDLE_NCM_DETACH, "handleNcmDetach " + device);
        boolean result = false;
        if (device != null
                && device.getProductId() == NCM_PRODUCT_ID
                && device.getVendorId() == NCM_VENDOR_ID) {

            IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
            UsbDescriptor usbDescriptor = usbManager.getLastFrontPortDevice();

            usbManager.setConfigured(INVALID_DEVICE_ID);

            if (usbDescriptor != null) {
                int deviceId = usbDescriptor.getDeviceId();

                mContext.getLocalService(ICallbackManager.class)
                        .onUsbDeviceDetach(
                                deviceId,
                                usbDescriptor.getUsbDevice(),
                                usbManager.isRoleSwitch(deviceId),
                                usbDescriptor.getHubPort());

                IDeviceInfoManager devInfoManager =
                        mContext.getLocalService(IDeviceInfoManager.class);
                devInfoManager.setExtraData(deviceId, USB_HUBPORTNUM, null);
                usbManager.updateUsbPortUsageStatus(usbDescriptor.getHubPort());

                mContext.getLocalService(IStateMachine.class)
                        .requestAction(deviceId, TransitionEvent.EV_DISCONNECT_USB, null);

                devInfoManager.setConnected(deviceId, ConnectionMethodKey.CONN_USB, false);

                result = true;
            }
        }
        return result;
    }

    @NonNull
    private Map<String, String> collectUsbData(@NonNull InternalUsbDevice device) {
        Map<String, String> extraDataMap = new ArrayMap<>();
        extraDataMap.put(Constants.DeviceInfoKey.REAL_SYSFS_ENT, device.getPathEntry());
        extraDataMap.put(
                Constants.DeviceInfoKey.REAL_USB_HUBPORT_NUM,
                Integer.toString(device.getPortnum()));
        extraDataMap.put(Constants.DeviceInfoKey.USB_NCM_IFNAME, device.getNcmIface());
        extraDataMap.put(USB_HUBPORTNUM, Integer.toString(device.getPortnum()));
        return extraDataMap;
    }

    @NonNull
    public String getNcmInterface() {
        return mNcmInterface;
    }
}
