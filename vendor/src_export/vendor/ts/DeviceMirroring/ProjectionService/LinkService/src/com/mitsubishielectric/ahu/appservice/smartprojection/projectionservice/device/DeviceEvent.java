///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceEvent.java
/// @brief   The DeviceEvent object .
/// @details The DeviceEvent object for the state of usb device.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device;


import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;

/**
 * The DeviceEvent object for the state of usb device.
 */

public class DeviceEvent {

    /**
     * The event type of usb device.
     */
    public static final int DEVICE_EVENT_TYPE_USB = 0;
    /**
     * The event type of bluetooth device.
     */
    public static final int DEVICE_EVENT_TYPE_BT = 1;

    /**
     * The event of usb device plugged in.
     */
    public static final int DEVICE_EVENT_ATTACH = 0;
    /**
     * The event of usb device pull out.
     */
    public static final int DEVICE_EVENT_DETACH = 1;

    /**
     * The type of event.
     */
    private int mEventType;

    /**
     * The event of usb device.
     */
    private int mEvent;
    /**
     * The usb device object.
     */
    private UsbDevice mUsbDevice;

    /**
     * The bluetooth device object.
     */
    private BluetoothDevice mBluetoothDevice;

    /**
     * The construct method of create usb event.
     *
     * @param event     The event of usb device.
     * @param usbDevice The UsbDevice object.
     */
    public DeviceEvent(int event, UsbDevice usbDevice) {
        this.mEventType = DEVICE_EVENT_TYPE_USB;
        this.mEvent = event;
        this.mUsbDevice = usbDevice;
    }

    /**
     * The construct method of create bluetooth event.
     *
     * @param event           The event of bluetooth device .
     * @param bluetoothDevice The bluetooth device.
     */
    public DeviceEvent(int event, BluetoothDevice bluetoothDevice) {
        this.mEventType = DEVICE_EVENT_TYPE_BT;
        this.mEvent = event;
        this.mBluetoothDevice = bluetoothDevice;
    }


    /**
     * Whether is usb event.
     *
     * @return true:usb event ,false:not usb event.
     */
    public boolean isUsbEvent() {
        return mEventType == DEVICE_EVENT_TYPE_USB;
    }

    /**
     * Whether is bluetooth event.
     *
     * @return true:bluetooth event ,false:not bluetooth event.
     */
    public boolean isBluetoothEvent() {
        return mEventType == DEVICE_EVENT_TYPE_BT;
    }

    /**
     * Whether is attach event.
     *
     * @return true: attach event ,false: not attach event.
     */
    public boolean isAttachEvent() {
        return mEvent == DEVICE_EVENT_ATTACH;
    }

    /**
     * Whether is detach event.
     *
     * @return true: detach event ,false: not detach event.
     */
    public boolean isDetachEvent() {
        return mEvent == DEVICE_EVENT_DETACH;
    }

    @Override
    public boolean equals(Object o) {
        if (o != null) {
            if (this.getClass() == o.getClass()) {
                DeviceEvent deviceEvent = (DeviceEvent) o;
                if (deviceEvent.getEvent() == mEvent) {
                    if (deviceEvent.getUsbDevice() != null) {
                        if (deviceEvent.getUsbDevice().equals(mUsbDevice)) {
                            return true;
                        }
                    }
                    if (deviceEvent.getBluetoothDevice() != null) {
                        if (deviceEvent.getBluetoothDevice().equals(mBluetoothDevice)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public int getEvent() {
        return mEvent;
    }

    public void setEvent(int event) {
        this.mEvent = event;
    }

    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    public void setUsbDevice(UsbDevice usbDevice) {
        this.mUsbDevice = usbDevice;
    }

    public BluetoothDevice getBluetoothDevice() {
        return mBluetoothDevice;
    }

    public void setBluetoothDevice(BluetoothDevice bluetoothDevice) {
        this.mBluetoothDevice = bluetoothDevice;
    }
}
