/**
 * @file        UsbDeviceListHandler.java
 * @brief       This class is for handling USB list.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief This class is for handling USB list.
 */
public class UsbDeviceListHandler {

    /**
     *@brief Default constructor
     */
    private UsbDeviceListHandler() {

    }

    /**
     * @brief To get details about connected USB devices
     * @param context : Application context
     * @return ArrayList : UsbDetails:details about connected USB including name,ID,rootPath
     */
    public static ArrayList<UsbDetails> getUsbDeviceList(Context context) {
        TraceLog.entryLog();
        UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        ArrayList<UsbDetails> usbDetailsList = new ArrayList<>();


        if (usbManager != null) {
            HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
            // This loop will iterate through device list and collect device information's
            for (UsbDevice usbDevice : deviceList.values()) {
                TraceLog.log(TAG, "DeviceName: " + usbDevice.getDeviceName());
                TraceLog.log(TAG, "DeviceId: " + usbDevice.getDeviceId());
                TraceLog.log(TAG, "ProductName: " + usbDevice.getProductName());

                boolean isMassStorage = false;
                int count = usbDevice.getInterfaceCount();
                for (int i = 0; i < count; i++) {
                    UsbInterface usbDeviceInterface = usbDevice.getInterface(i);
                    int interfaceClass = usbDeviceInterface.getInterfaceClass();
                    if (interfaceClass == UsbConstants.USB_CLASS_MASS_STORAGE) {
                        isMassStorage = true;
                    }
                    TraceLog.log(TAG, "interfaceClass=" + interfaceClass);
                }
                if (isMassStorage) {
                    UsbDetails details = new UsbDetails(usbDevice.getSerialNumber(),
                            usbDevice.getProductName(), usbDevice.getDeviceName());
                    usbDetailsList.add(details);
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "USB manager object is null");
        }
        TraceLog.exitLog();
        return usbDetailsList;
    }
}