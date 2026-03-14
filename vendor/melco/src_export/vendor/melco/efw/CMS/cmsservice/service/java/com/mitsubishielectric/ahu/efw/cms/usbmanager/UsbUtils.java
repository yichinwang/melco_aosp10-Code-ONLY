/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_CLASS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class UsbUtils {

    public static final int MEDIAHUB_DEVICE_CLASS = 9;

    public static final int VENDOR_ID_GOOGLE = 0x18D1;
    public static final int PRODUCT_ID_AOAP = 0x2D00;
    public static final int PRODUCT_ID_AOAP_ADB = 0x2D01;
    public static final int PRODUCT_ID_AOAP_AUDIO = 0x2D04;
    public static final int PRODUCT_ID_AOAP_AUDIO_ADB = 0x2D05;
    public static final String APTIVE_MEDIA_HUB_PATH_NODE = "/dev/bulkgout0";
    public static final String MICROCHIP_MEDIA_HUB_PATH_NODE = "/dev/usb491x";

    /**
     * Returns UsbDevice device by serial number
     *
     * @return {@link UsbDevice} or null if not found
     */
    @Nullable
    public static UsbDevice getUsbDevice(
            @Nullable String serial, @Nullable UsbManager aospUsbManager) {
        UsbDevice usbDevice = null;
        if (aospUsbManager != null && serial != null) {
            Map<String, UsbDevice> aospDevices = aospUsbManager.getDeviceList();
            usbDevice = getAospUsbDevice(serial, aospDevices);
        }
        return usbDevice;
    }

    @Nullable
    private static UsbDevice getAospUsbDevice(
            @NonNull String serial, @NonNull Map<String, UsbDevice> aospDevices) {
        return aospDevices.values().stream()
                .filter(e -> serial.equals(getSerialNumber(e)))
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if Android USB device in Accessory mode
     *
     * @return true if USB device is in Accessory mode
     */
    public static boolean isDeviceInAoapMode(@NonNull UsbDevice usbDevice) {
        int devId = usbDevice.getVendorId();
        int prodId = usbDevice.getProductId();
        return isDeviceInAoapMode(devId, prodId);
    }

    public static boolean isDeviceInAoapMode(@NonNull DeviceInformation di)
            throws NumberFormatException {
        boolean result = false;
        final String venId = di.getExtraData(USB_IDVENDOR);
        final String prodId = di.getExtraData(USB_IDPRODUCT);
        if (venId != null && prodId != null) {
            result = isDeviceInAoapMode(Integer.parseInt(venId), Integer.parseInt(prodId));
        }
        return result;
    }

    private static boolean isDeviceInAoapMode(int vId, int pId) {
        boolean result = false;
        if (vId == VENDOR_ID_GOOGLE
                && (pId == PRODUCT_ID_AOAP
                        || pId == PRODUCT_ID_AOAP_ADB
                        || pId == PRODUCT_ID_AOAP_AUDIO
                        || pId == PRODUCT_ID_AOAP_AUDIO_ADB)) {
            result = true;
        }
        return result;
    }

    public static boolean isSame(
            @NonNull DeviceInformation info, @NonNull InternalMHDescriptor usbDevice) {
        boolean result = false;
        String idVendor = info.getExtraData(USB_IDVENDOR);
        String idProduct = info.getExtraData(USB_IDPRODUCT);

        if (idVendor != null && idProduct != null) {
            result =
                    Integer.parseInt(idVendor) == usbDevice.getVid()
                            && Integer.parseInt(idProduct) == usbDevice.getPid();
        }
        return result;
    }

    public static boolean checkVidPid(
            @NonNull DeviceInformation info, @NonNull InternalUsbDevice usbDevice) {
        return checkVidPid(info, usbDevice.getVendorId(), usbDevice.getProductId());
    }

    public static boolean checkVidPid(@NonNull DeviceInformation info, int vid, int pid) {
        int actualVid = CmsUtils.getIntegerFromString(info.getExtraData(USB_IDVENDOR), -1);
        int actualPid = CmsUtils.getIntegerFromString(info.getExtraData(USB_IDPRODUCT), -1);

        return vid == actualVid && pid == actualPid;
    }

    public static boolean isMediaHub(@NonNull InternalUsbDevice usbDevice) {
        return usbDevice.getDevClass() == MEDIAHUB_DEVICE_CLASS
                && usbDevice.getPathEntry() != null
                && usbDevice.getPathEntry().matches("[0-9]+-[0-9]$");
    }

    @NonNull
    public static List<DeviceInformation> findMediaHubs(
            @NonNull List<InternalMHDescriptor> descriptors,
            @NonNull List<DeviceInformation> devices) {

        List<DeviceInformation> result = new ArrayList<>();
        for (DeviceInformation info : devices) {
            if (!info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB)) {
                continue;
            }
            for (InternalMHDescriptor descriptor : descriptors) {
                if (UsbUtils.isSame(info, descriptor)) {
                    result.add(info);
                }
            }
        }
        return result;
    }

    @Nullable
    public static DeviceInformation findDeviceByUsbDevice(
            @NonNull List<DeviceInformation> cmsDevices, @NonNull InternalUsbDevice usbDevice) {
        DeviceInformation result;

        String serial = usbDevice.getSerialNumber();
        List<DeviceInformation> list =
                cmsDevices.stream()
                        .filter(d -> TextUtils.equals(serial, getExtraData(d, USB_ID, "")))
                        .filter(d -> d.getExtraData().containsKey(USB_IDVENDOR))
                        .filter(d -> d.getExtraData().containsKey(USB_IDPRODUCT))
                        .collect(Collectors.toList());

        result =
                list.stream()
                        .filter(d -> UsbUtils.checkVidPid(d, usbDevice))
                        .findFirst()
                        .orElse(null);

        // CACDF-65949: Hub and device can had equals serial number
        // and device can change vid and pid after reboot.
        if (result == null) {
            if (!isMediaHub(usbDevice)) {
                result =
                        list.stream()
                                .filter(d -> !"9".equals(d.getExtraData(USB_CLASS)))
                                .findFirst()
                                .orElse(null);
            }
        }

        return result;
    }

    @NonNull
    public static Predicate<DeviceInformation> filterDeviceByPortNum(int portNum) {
        return device ->
                String.valueOf(portNum).equals(device.getExtraData(USB_HUBPORTNUM))
                        && device.getConnected().contains(CONN_USB);
    }

    @Nullable
    public static <T> T findDeviceBy(@NonNull List<T> values, Predicate<T> condition) {
        return values.stream().filter(condition).findFirst().orElse(null);
    }

    @NonNull
    private static CharSequence getExtraData(
            @NonNull DeviceInformation di, @NonNull String key, @NonNull String def) {
        String result = di.getExtraData(key);
        if (result == null) {
            result = def;
        }
        return result;
    }

    public static boolean isNcmRoleSwitchSupported(@NonNull VehicleLine line) {
        boolean result;
        switch (line) {
            case FIAT_500BEV:
            case JEEP_GRAND_CHEROKEE:
            case FIAT_TIPO:
            case FIAT_DUCATO:
            case RAM_1500:
            case RAM_1500_25DT:
            case RAM_3500_25HDCC:
            case RAM_2500:
            case RAM_3500:
            case RAM_3500_DD:
            case RAM_3500_DP:
            case RAM_3500_DF:
            case PACIFICA:
                result = true;
                break;
            default:
                result = false;
        }

        return result;
    }

    public static boolean isUsbDeviceEntry(@NonNull String name) {
        boolean result;
        String[] parts = name.split("\\.");

        if (parts.length > 1) {
            boolean isUsbPortsCorrect = true;
            for (int i = 1; i < parts.length; i++) {
                if (parts[i].length() != 1 || !Character.isDigit(parts[i].charAt(0))) {
                    isUsbPortsCorrect = false;
                    break;
                }
            }

            result = isUsbHub(parts[0]) && isUsbPortsCorrect;
        } else {
            result = isUsbHub(parts[0]);
        }

        return result;
    }

    public static boolean isUsbHub(@NonNull String hub) {
        return hub.length() == 3
                && Character.isDigit(hub.charAt(0))
                && "-".equals("" + hub.charAt(1))
                && Character.isDigit(hub.charAt(2));
    }

    /**
     * Returns serial number of {@link UsbDevice} without trailing \0 terminator and subsequent
     * symbols.
     */
    @Nullable
    public static String getSerialNumber(@NonNull UsbDevice device) {
        Objects.requireNonNull(device);
        return adjustSerialNumber(device.getSerialNumber());
    }

    /** Removes trailing \0 terminator and subsequent symbols from USB serial number. */
    @Nullable
    public static String adjustSerialNumber(@Nullable String serial) {
        if (serial != null) {
            int nullIndex = serial.indexOf('\0');
            if (nullIndex > 0) {
                serial = serial.substring(0, nullIndex);
            }
        }
        return serial;
    }

    public static void delay(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static final class SystemPropertyKey {

        public static final String SYS_OTG_PORT_POWER = "sys.otg.port.power";

        public static final String SYS_USB_PORT_DEVICE = "sys.usb.port.device";

        public static final String SYS_USB_CONFIG = "sys.usb.config";

        public static final String SYS_OTG_MODE = "sys.otg.mode";

        public static final String DEBUG_DMM_USBROLE = "debug.dmm.usbrole";
    }

    public static final class SystemPropertyValue {

        public static final String SYS_USB_CONFIG_NONE = "none";

        public static final String SYS_OTG_MODE_HOST = "host";

        public static final String SYS_OTG_MODE_PERIPHERAL = "peripheral";

        public static final String SYS_USB_CONFIG_IAP_NCM = "iap,ncm";

        public static final String SYS_USB_CONFIG_IAP_EANT = "iap,eant";

        public static final String DMM_USBROLE_PERIPHERAL = "dmm.usbrole.peripheral";

        public static final String DMM_USBROLE_HOST = "dmm.usbrole.host";
    }
}
