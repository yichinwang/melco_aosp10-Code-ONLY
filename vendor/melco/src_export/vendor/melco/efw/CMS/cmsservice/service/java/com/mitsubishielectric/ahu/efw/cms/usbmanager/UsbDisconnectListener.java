/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_DISCONNECT_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbDisconnectListenerEnum.ON_USB_DEVICE_DETACH;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Set;

/**
 * Port of UsbManager component to receive #onUsbDeviceDetach events from ConnectionManager and
 * trigger resetting port in same USB group functionality.
 */
public class UsbDisconnectListener extends CmsListenerAdapter {
    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_DISCONNECT_LISTENER);
    private final ICmsContext mContext;

    public UsbDisconnectListener(@NonNull ICmsContext context) {
        mContext = context;
    }

    @Override
    public void onUsbDeviceDetach(
            int id, @Nullable UsbDevice usbDevice, boolean roleSwitch, int port) {
        boolean result = handleResetUsbGroup(id, roleSwitch);
        mLog.m(
                ON_USB_DEVICE_DETACH,
                "id: "
                        + id
                        + ", usbDevice: "
                        + usbDevice
                        + ", roleSwitch: "
                        + roleSwitch
                        + ", port: "
                        + port
                        + ", result: "
                        + result);
    }

    /**
     * Handles reset usb group by an id of the device and roleSwitch state. Method cannot be merged
     * with {@link #onUsbDeviceDetach(int, UsbDevice, boolean, int)} because this is functional part
     * of requirements and should be separated from outer trigger's dependencies.
     */
    public boolean handleResetUsbGroup(int id, boolean roleSwitch) {
        boolean result = false;
        if (!roleSwitch) {
            DeviceInformation info =
                    mContext.getLocalService(IDeviceInfoManager.class).getDeviceInformation(id);

            if (info != null && !isLocalReset(info)) {
                Set<String> caps = info.getCapabilities();

                if (isCapabilitySupported(caps)) {

                    mContext.getLocalService(IUsbManager.class).resetUsbGroup(id);
                    result = true;
                }
            }
        }
        return result;
    }

    private static boolean isCapabilitySupported(@NonNull Set<String> caps) {
        return caps.contains(CAP_CARPLAY)
                || caps.contains(CAP_ANDROIDAUTO)
                || caps.contains(CAP_CARLIFE);
    }

    private static boolean isLocalReset(@NonNull DeviceInformation info) {
        return Boolean.parseBoolean(info.getExtraData(UsbGroupResetHandler.EXTRA_LOCAL_RESET));
    }
}
