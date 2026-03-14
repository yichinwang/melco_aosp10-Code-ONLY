package com.mitsubishielectric.ahu.efw.cms.cmstestapp;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_LOC;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.LinkedList;
import java.util.List;

public class CmsListenerBinder extends CmsListenerAdapter {

    private LinkedList<String> mUsbEvents = new LinkedList<>();

    public CmsListenerBinder() {
        System.err.println("New instance of CmsListener");
    }

    public List<String> getUsbEvents() {
        return mUsbEvents;
    }

    @Override
    public void onUsbDeviceAttach(int id, UsbDevice usbDevice, boolean roleSwitch, int port) {
        mUsbEvents.addFirst("Attach:" + usbEventToString(id, roleSwitch, port));
    }

    @Override
    public void onUsbDeviceDetach(int id, UsbDevice usbDevice, boolean roleSwitch, int port) {
        mUsbEvents.addFirst("Detach:" + usbEventToString(id, roleSwitch, port));
    }

    private String usbEventToString(int id, boolean roleSwitch, int port) {
        DeviceInformation deviceInf =
                ConnectionManagementServiceManager.getInstance().getDeviceInformation(id);
        return "id: " + id + ", RS: " + Boolean.toString(roleSwitch).substring(0, 1) + ", port: "
                + port + ", group: " + deviceInf.getExtraData(USB_GROUP) + ", location: "
                + deviceInf.getExtraData(USB_LOC) + ", group mode: " + deviceInf.getExtraData(
                USB_GROUP_MODE);
    }
}
