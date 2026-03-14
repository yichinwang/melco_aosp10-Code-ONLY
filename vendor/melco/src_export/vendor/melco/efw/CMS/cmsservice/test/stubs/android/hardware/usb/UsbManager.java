package android.hardware.usb;

import java.util.HashMap;

public class UsbManager {
    public static final String EXTRA_DEVICE = "device";
    public static final String ACTION_USB_ACCESSORY_ATTACHED =
            "android.hardware.usb.action.USB_ACCESSORY_ATTACHED";
    public static final String ACTION_USB_DEVICE_ATTACHED =
            "android.hardware.usb.action.USB_DEVICE_ATTACHED";
    public static final String ACTION_USB_DEVICE_DETACHED =
            "android.hardware.usb.action.USB_DEVICE_DETACHED";

    public HashMap<String, UsbDevice> getDeviceList() {
        return new HashMap<>();
    }

    public boolean hasPermission(UsbDevice device) {
        return false;
    }

    public void grantPermission(UsbDevice dev) {}

    public UsbDeviceConnection openDevice(UsbDevice dev) {
        return new UsbDeviceConnection(null);
    }
}
