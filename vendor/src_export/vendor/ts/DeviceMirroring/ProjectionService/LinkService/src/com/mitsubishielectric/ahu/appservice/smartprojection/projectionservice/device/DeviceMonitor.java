///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceMonitor.java
/// @brief   The class of monitor device .
/// @details The class of monitor device ,such as find new device .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-01
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-01                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * The class of monitor device ,such as find new device .
 */
public class DeviceMonitor {

    private static final String TAG = "DeviceMonitor";
    /**
     * The time of thread sleep.
     */
    private static final int TIME_SLEEP = 1000;

    private static final int BT_DEVICE_STATUS_INIT = 0;
    private static final int BT_DEVICE_STATUS_DISCOVER_START = 1;
    private static final int BT_DEVICE_STATUS_DISCOVER_FINISH = 2;
    /**
     * The list of usb event.
     */
    private LinkedBlockingDeque<DeviceEvent> mDeviceEventList;
    /**
     * The thread of monitor device event.
     */
    private MonitorThread mMonitorThread;


    private int mBluetoothDeviceStatus;

    /**
     * The bluetooth device list.
     */
    private List<BluetoothDevice> mBluetoothDeviceList;

    /**
     * The construct method.
     */
    private DeviceMonitor() {

    }

    /**
     * The method of return DeviceMonitor object.
     *
     * @return The DeviceMonitor object.
     */
    public static DeviceMonitor getInstance() {
        return DeviceMonitorInner.deviceMonitor;
    }

    /**
     * The static class .
     */
    private static class DeviceMonitorInner {
        public static DeviceMonitor deviceMonitor = new DeviceMonitor();
    }

    /**
     * The method of init.
     */
    public void init(Context context) {
        LogUtil.info(TAG, "DeviceMonitor init");
        mDeviceEventList = new LinkedBlockingDeque<DeviceEvent>();
        mBluetoothDeviceList = new ArrayList<BluetoothDevice>();
        mMonitorThread = new MonitorThread();
        mMonitorThread.startMonitorThread();
    }


    /**
     * The monitor thread.
     */
    private class MonitorThread extends Thread {
        /**
         * The flag of monitor thread run .
         */
        private boolean mMonitorThreadRun;

        private Object mLock = new Object();

        /**
         * The construction method .
         */
        public MonitorThread() {
        }


        @Override
        public void run() {
            super.run();
            monitorDeviceEvent();
        }

        private void monitorDeviceEvent() {
            while (mMonitorThreadRun) {
                if (mDeviceEventList != null && !mDeviceEventList.isEmpty()) {
                    Iterator<DeviceEvent> iterator = mDeviceEventList.iterator();
                    LogUtil.info(TAG, "Monitor Thread is running and "
                            + "deviceEventList is not empty ");
                    if (iterator != null) {
                        while (iterator.hasNext()) {
                            DeviceEvent deviceEvent = iterator.next();
                            if (deviceEvent != null) {
                                if (deviceEvent.isAttachEvent()) {
                                    onDeviceAdd(deviceEvent);
                                    mDeviceEventList.remove(deviceEvent);
                                } else if (deviceEvent.isDetachEvent()) {
                                    onDeviceRemove(deviceEvent);
                                    mDeviceEventList.remove(deviceEvent);
                                }
                            }
                        }
                    }
                } else {
                    LogUtil.info(TAG, "Monitor Thread wait ");
                    waitThread();
                }
            }
        }

        /**
         * Notifi the thread .
         */
        public void notifiThread() {
            synchronized (mLock) {
                mLock.notifyAll();
            }
        }

        private void waitThread() {
            synchronized (mLock) {
                try {
                    mLock.wait();
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
        }

        /**
         * Start thread .
         */
        public void startMonitorThread() {
            mMonitorThreadRun = true;
            start();
        }

        /**
         * Stop thread.
         */
        public void stopMonitorThread() {
            mMonitorThreadRun = false;
            notifiThread();
            try {
                join();
            } catch (InterruptedException ex) {
                ex.printStackTrace();
                Thread.currentThread().interrupt();
            }
        }
    }

    private void notifiMonitorThread() {
        LogUtil.info(TAG, "notifiMonitorThread");
        if (mMonitorThread != null) {
            mMonitorThread.notifiThread();
        }
    }

    private boolean checkAddDeviceEvent(LinkedBlockingDeque<DeviceEvent> list, DeviceEvent device) {
        if (list != null && device != null) {
            return true;
        }
        return false;
    }

    /**
     * The method will be called when a new device is plugged in usb.
     *
     * @param usbDevice UsbDevice object.
     */
    public void onUsbDeviceAttached(UsbDevice usbDevice) {
        LogUtil.info(TAG, "onUsbDeviceAttached usbDevice:" + (usbDevice == null));
        if (usbDevice != null) {
            DeviceEvent deviceEvent = toUsbDeviceEvent(DeviceEvent.DEVICE_EVENT_ATTACH, usbDevice);
            if (checkAddDeviceEvent(mDeviceEventList, deviceEvent)) {
                LogUtil.info(TAG, "onUsbDeviceAttached add Usb Device");
                mDeviceEventList.add(deviceEvent);
                notifiMonitorThread();
            }
        }
    }

    /**
     * The method will be called when a device is pull out from thd usb .
     *
     * @param usbDevice UsbDevice object.
     */
    public void onUsbDeviceDetached(UsbDevice usbDevice) {
        if (usbDevice != null) {
            DeviceEvent deviceEvent = toUsbDeviceEvent(DeviceEvent.DEVICE_EVENT_DETACH, usbDevice);
            if (checkAddDeviceEvent(mDeviceEventList, deviceEvent)) {
                LogUtil.info(TAG, "onUsbDeviceDetached remove Usb Device");
                mDeviceEventList.add(deviceEvent);
                notifiMonitorThread();
            }
        }
    }

    /**
     * The method will be called when a new bluetooth device connect to rfcomm server.
     *
     * @param bluetoothDevice The remote bluetooth device.
     */
    public void onBluetoothDeviceAttached(BluetoothSocket bluetoothSocket,
                                          BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice != null) {
            DeviceEvent deviceEvent = toBluetoothDeviceEvent(
                    DeviceEvent.DEVICE_EVENT_ATTACH, bluetoothDevice);
            LogUtil.info(TAG, "onBluetoothDeviceAttached add bluetooth device");
            onBluetoothDeviceAdd(deviceEvent, bluetoothSocket);
        }
    }

    /**
     * The method will be called when a device is disconnected from rfcomm server.
     *
     * @param bluetoothDevice The remote bluetooth device.
     */
    public void onBluetoothDeviceDetached(BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice != null) {
            DeviceEvent deviceEvent = toBluetoothDeviceEvent(
                    DeviceEvent.DEVICE_EVENT_DETACH, bluetoothDevice);
            LogUtil.info(TAG, "onBluetoothDeviceDetached remove bluetooth device");
            onBluetoothDeviceRemove(deviceEvent);
        }
    }

    /**
     * Add new device and call LinkController object to add a new device.
     *
     * @param deviceEvent The DeviceEvent object.
     */
    private void onDeviceAdd(DeviceEvent deviceEvent) {
        if (deviceEvent != null) {
            DeviceMirrorDevice linkDevice = toLinkDevice(deviceEvent);
            if (linkDevice != null) {
                //LinkController.getInstance().onUsbDeviceAttach(linkDevice.getUsbDevice());
            }
        }
    }

    /**
     * Remove the device and call LinkController object to remove the device.
     *
     * @param deviceEvent The DeviceEvent object.
     * @return true:remove successful,false:remove fail.
     */
    private boolean onDeviceRemove(DeviceEvent deviceEvent) {
        boolean isRemoved = false;
        if (deviceEvent != null) {
            DeviceMirrorDevice linkDevice = toLinkDevice(deviceEvent);
            //call LinkController object to remove device
            //isRemoved = LinkController.getInstance().onDeviceDetached(linkDevice);
            if (linkDevice != null) {
                //LinkController.getInstance().onUsbDeviceDetach(linkDevice.getUsbDevice());
            }
        }
        LogUtil.info(TAG, "onDeviceRemove isRemoved:" + isRemoved);
        return isRemoved;
    }


    /**
     * Add new device and call LinkController object to add a new bluetooth device.
     *
     * @param deviceEvent     The DeviceEvent object.
     * @param bluetoothSocket The remote bluetooth socket.
     * @return true:add successful,false:add fail.
     */
    private void onBluetoothDeviceAdd(DeviceEvent deviceEvent, BluetoothSocket bluetoothSocket) {
        if (deviceEvent != null) {
            DeviceMirrorDevice linkDevice = toLinkDevice(deviceEvent);
            linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
            linkDevice.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT.ordinal());
            linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS
                    .ordinal());
            LinkController linkController = LinkController.getInstance();
            linkController.addWirelessDevice(bluetoothSocket, linkDevice);
        }
    }

    /**
     * Remove the device and call LinkController object to remove the device.
     *
     * @param deviceEvent The DeviceEvent object.
     * @return true:remove successful,false:remove fail.
     */
    private boolean onBluetoothDeviceRemove(DeviceEvent deviceEvent) {
        boolean isRemoved = false;
        if (deviceEvent != null) {
            DeviceMirrorDevice linkDevice = toLinkDevice(deviceEvent);
            //call LinkController object to remove device
            // isRemoved = LinkController.getInstance().onDeviceDetached(linkDevice);
        }
        return isRemoved;
    }

    /**
     * Convert UsbDevice to DeviceEvent.
     *
     * @param event     event value.
     * @param usbDevice UsbDevice object.
     * @return new DeviceEvent object.
     */
    private DeviceEvent toUsbDeviceEvent(int event, UsbDevice usbDevice) {
        DeviceEvent deviceEvent = new DeviceEvent(event, usbDevice);
        return deviceEvent;
    }

    /**
     * Convert bluetoothDevice to DeviceEvent.
     *
     * @param event           event value.
     * @param bluetoothDevice Bluetooth device object.
     * @return new DeviceEvent object.
     */
    private DeviceEvent toBluetoothDeviceEvent(int event, BluetoothDevice bluetoothDevice) {
        DeviceEvent deviceEvent = new DeviceEvent(event, bluetoothDevice);
        return deviceEvent;
    }


    /**
     * Convert DeviceEvent to LinkDevice.
     *
     * @param deviceEvent deviceEvent object.
     * @return new LinkDevice object.
     */
    private DeviceMirrorDevice toLinkDevice(DeviceEvent deviceEvent) {
        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
        if (deviceEvent != null) {
            if (deviceEvent.isUsbEvent()) {
                UsbDevice usbDevice = deviceEvent.getUsbDevice();
                if (usbDevice != null) {
                    linkDevice.setUsbDevice(usbDevice);
                }
            } else if (deviceEvent.isBluetoothEvent()) {
                BluetoothDevice bluetoothDevice = deviceEvent.getBluetoothDevice();
                if (bluetoothDevice != null) {
                    linkDevice.setBluetoothDevice(bluetoothDevice);
                }
            }
        }
        return linkDevice;
    }

    /**
     * Start discovery bluetooth device.
     */
    public void onDiscoveryStarted() {
        LogUtil.info(TAG, "onDiscoveryStarted bluetoothDevice ");
    }

    /**
     * Finishi discovery bluetooth device.
     */
    public void onDiscoveryFinished() {
        LogUtil.info(TAG, "onDiscoveryFinished bluetoothDevice:" + mBluetoothDeviceList);
        LinkController.getInstance().onBluetoothDeviceFound(mBluetoothDeviceList);
    }


    /**
     * Find the bluetooth device.
     *
     * @param bluetoothDevice The bluetooth device is finded.
     */
    public void onBluetoothDeviceFound(BluetoothDevice bluetoothDevice) {
        LogUtil.info(TAG, "onBluetoothDeviceFound device:" + bluetoothDevice);
        if (mBluetoothDeviceList != null && bluetoothDevice != null) {
            if (!mBluetoothDeviceList.contains(bluetoothDevice)) {
                LogUtil.info(TAG, "onBluetoothDeviceFound add device to List");
                mBluetoothDeviceList.add(bluetoothDevice);
            } else {
                LogUtil.info(TAG, "device already in List");
            }
        }
    }

}
