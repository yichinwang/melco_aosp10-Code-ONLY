///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceManager.java
/// @brief    The class of manager device
/// @details The class of manager device ,such as add/remove device
///           and find the device in device list.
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
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManagerListener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The class of manager device ,such as add/remove device
 * and find the device in device list.
 */
public class DeviceManager {

    private static final String TAG = "DeviceManager";

    /**
     * The Conext object.
     */
    private Context mContext;

    /**
     * The model of device manager which is communication with sqlite database.
     */
    //private IDeviceModel mDeviceModel;

    private DeviceManagerListener mDeviceManagerListener;

    private LinkController mLinkController;

    /**
     * The map of device status list.
     */
    private ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> mDeviceStatusList;

    private PhoneManagerListener mPhoneManagerListener;

    private DeviceManager() {

    }

    /**
     * The method of get Device Manager object.
     *
     * @return DeviceManager object.
     */
    public static DeviceManager getInstance() {
        return DeviceManagerInner.deviceManager;
    }


    private static class DeviceManagerInner {
        public static DeviceManager deviceManager = new DeviceManager();
    }

    /**
     * The method of init .
     */
    public void init(Context context, LinkController linkController) {
        mContext = context;
        mLinkController = linkController;
        //mDeviceModel = new DeviceModelImpl(context);
        mDeviceStatusList = new ConcurrentHashMap<>();
    }

    /**
     * The method of regist DevcieManagerListener object.
     *
     * @param deviceManagerListener DeviceManagerListener object.
     */
    public void registDeviceManagerListener(DeviceManagerListener deviceManagerListener) {
        this.mDeviceManagerListener = deviceManagerListener;
    }

    /**
     * The method of unregist DeviceManagerListener.
     */
    public void unRegistDeviceManagerListener() {
        this.mDeviceManagerListener = null;
    }


    /**
     * The method of add new LinkDevice.
     *
     * @param linkDevice The device will be added.
     * @return Whether add successful ,true:success,false:fail.
     */
    public boolean addDevice(DeviceMirrorDevice linkDevice) {
        boolean isAdded = false;
        if (linkDevice != null) {
            // isAdded = mDeviceModel.addDevice(linkDevice);
            LogUtil.info(TAG, "addDevice isAdded:" + isAdded);
            //add LinkDevice status into mDeviceStatusList.
            updateDeviceStatus(linkDevice, DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT,
                    StatusConst.AoaStatus.AOA_STATUS_INIT);
        }
        return isAdded;
    }


    /**
     * check new device whether in device list.
     *
     * @param linkDevice The device be finded.
     * @return Whether the device in device list,true:in ,false: not in.
     */
    public boolean checkDeviceInDeviceList(DeviceMirrorDevice linkDevice) {
        boolean isInDeviceList = false;
        String sourceSerialNumber = "";
        if (linkDevice != null && linkDevice.getUsbDevice() != null) {
            sourceSerialNumber = linkDevice.getUsbDevice().getSerialNumber();
        } else {
            return isInDeviceList;
        }
        LogUtil.info(TAG, "checkDeviceInDeviceList sourceSerialNumber:" + sourceSerialNumber);
        if (mDeviceStatusList != null && !mDeviceStatusList.isEmpty()) {
            Iterator<DeviceMirrorDevice> iterator = mDeviceStatusList.keySet().iterator();
            while (iterator.hasNext()) {
                DeviceMirrorDevice itemDevice = iterator.next();
                if (itemDevice != null) {
                    UsbDevice itemUsbDevice = itemDevice.getUsbDevice();
                    if (itemUsbDevice != null) {
                        String serialNumber = itemUsbDevice.getSerialNumber();
                        if (!TextUtils.isEmpty(serialNumber) && serialNumber.equals(sourceSerialNumber)
                            && itemDevice.isWireLink()) {
                            isInDeviceList = true;
                            break;
                        }
                    }
                }
            }

        }
        return isInDeviceList;
    }

    /**
     * Remove the device from database.
     *
     * @param linkDevice The device will be removed.
     * @return true: success,false:fail.
     */
    public boolean onRemoveDeviceStatus(DeviceMirrorDevice linkDevice) {
        boolean isRemoved = true;
        if (linkDevice != null && mDeviceStatusList != null) {
            LogUtil.info(TAG, "onRemoveDeviceStatus start size:" + mDeviceStatusList.size());
            DeviceMirrorDevice targetDevice = getTargetDevice(linkDevice);
            LogUtil.info(TAG, "onRemoveDeviceStatus targetDevice:" + targetDevice);
            if (targetDevice != null) {
                mDeviceStatusList.remove(targetDevice);
            }
            LogUtil.info(TAG, "onRemoveDeviceStatus finish size:" + mDeviceStatusList.size());
        }
        //String serialNumber = getUsbSerialNumber(linkDevice);
        // LogUtil.info(TAG, "onRemoveDeviceStatus serialNumber:" + serialNumber);
        //removeDeviceStatus(serialNumber);
        return isRemoved;
    }

    /**
     * private void removeDeviceStatus(String serialNumber) {
     * LogUtil.info(TAG, "removeDeviceStatus serialNumber:" + serialNumber);
     * if (mDeviceStatusList != null) {
     * DeviceMirrorDevice targetDevice = getTargetDeviceBySerialNumber(serialNumber);
     * LogUtil.info(TAG, "removeDeviceStatus mDeviceStatusList start remove size:"
     * + mDeviceStatusList.size() + "," + targetDevice);
     * if (targetDevice != null) {
     * mDeviceStatusList.remove(targetDevice);
     * }
     * LogUtil.info(TAG, "removeDeviceStatus mDeviceStatusList finish remove size:"
     * + mDeviceStatusList.size());
     * }
     * }
     */

    private String getUsbSerialNumber(DeviceMirrorDevice linkDevice) {
        String serialNumber = "";
        if (linkDevice != null && linkDevice.getUsbDevice() != null) {
            serialNumber = linkDevice.getUsbDevice().getSerialNumber();
        }
        return serialNumber;
    }


    /**
     * Return target device in memory.
     *
     * @param linkDevice The LinkDevice object.
     *
     * @return Target device in memory.
     */
    public DeviceMirrorDevice getTargetDevice(DeviceMirrorDevice linkDevice) {
        DeviceMirrorDevice targetDevice = null;
        if (mLinkController != null) {
            PhoneController phoneController = mLinkController.getCurrentPhoneController(linkDevice);
            if (phoneController != null) {
                targetDevice = phoneController.getTargetDevice(linkDevice, mDeviceStatusList);
            }
        }
        return targetDevice;
    }


    /**
     * Return all device list from database.
     *
     * @return All device list from database.
     */
    public List<DeviceMirrorDevice> getDeviceList() {
        return null;
    }

    private void onStatusChanged(DeviceMirrorDevice linkDevice,
                                 DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                 DeviceMirrorConst.LinkErrorCode errorCode) {

        LogUtil.info(TAG, "onStatusChanged linkStatus:" + linkStatus);
        if (mDeviceManagerListener != null) {
            mDeviceManagerListener.onStatusChanged(linkDevice, linkStatus, errorCode);
        }
    }


    /**
     * Check the device whether support Android Auto or CarPlay.
     *
     * @param linkDevice The LinkDevice object.
     * @return true:support ,false:not support.
     */
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        boolean isSupport = false;
        if (mLinkController != null) {
            PhoneController currentController = mLinkController
                    .getCurrentPhoneController(linkDevice);
            if (currentController != null) {
                isSupport = currentController.checkSupportDevice(linkDevice);
            }
        }
        return isSupport;
    }


    /**
     * Find the bluetooth device.
     *
     * @param bluetoothDeviceList The bluetooth device list were founded.
     */
    public void onBluetoothDeviceFound(List<BluetoothDevice> bluetoothDeviceList) {
        //BluetoothController.getInstance().onBluetoothDeviceFound(bluetoothDeviceList);
    }

    private List<DeviceMirrorDevice> toLinkDeviceList(List<BluetoothDevice> bluetoothDeviceList) {
        List<DeviceMirrorDevice> linkDeviceList = null;
        if (bluetoothDeviceList != null && !bluetoothDeviceList.isEmpty()) {
            linkDeviceList = new ArrayList<DeviceMirrorDevice>();
            int size = bluetoothDeviceList.size();
            DeviceMirrorDevice linkDevice = null;
            for (int i = 0; i < size; i++) {
                BluetoothDevice bluetoothDevice = bluetoothDeviceList.get(i);
                if (bluetoothDevice != null) {
                    linkDevice = toLinkDevice(bluetoothDevice);
                    linkDeviceList.add(linkDevice);
                }
            }
        }
        return linkDeviceList;
    }

    private DeviceMirrorDevice toLinkDevice(BluetoothDevice bluetoothDevice) {
        LogUtil.info(TAG, "toLinkDevice BluetoothDevice setCurrentMode");
        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
        linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
        linkDevice.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT.ordinal());
        linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS
                .ordinal());
        linkDevice.setBluetoothDevice(bluetoothDevice);
        return linkDevice;
    }


    /**
     * Returns the list of device status.
     *
     * @return The list of device status.
     */
    public ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> getDeviceStatusList() {
        return mDeviceStatusList;
    }


    /**
     * Returns the status of device.
     *
     * @param linkDevice The remote device.
     * @return The status of device.
     */
    public DeviceStatus getDeviceStatus(DeviceMirrorDevice linkDevice) {
        DeviceStatus devicestatus = null;
        // LogUtil.info(TAG, "getDeviceStatus linkDevice:" + linkDevice);
        DeviceMirrorDevice targetDevice = getTargetDevice(linkDevice);
        // LogUtil.info(TAG, "getDeviceStatus targetDevice:" + targetDevice);
        if (targetDevice != null) {
            devicestatus = mDeviceStatusList.get(targetDevice);
        }
        return devicestatus;
    }

    /**
     * Return the remote device status.
     *
     * @param device The remote device.
     * @return The remote device status.
     */
    public DeviceMirrorConst.DeviceMirrorStatus getDeviceMirrorStatus(DeviceMirrorDevice device) {
        DeviceStatus deviceStatus = getDeviceStatus(device);
        DeviceMirrorConst.DeviceMirrorStatus status = null;
        if (deviceStatus != null) {
            status = deviceStatus.getLinkStatus();
        }
        LogUtil.info(TAG, "getDeviceMirrorStatus status:" + status);
        return status;
    }

    /**
     * Update the LinkStatus into mDeviceStatusList.
     *
     * @param linkDevice   The remote device.
     * @param deviceStatus The status of the remote device.
     */
    public void updateDeviceStatus(DeviceMirrorDevice linkDevice, DeviceStatus deviceStatus) {
        LogUtil.info(TAG, "updateDeviceStatus " + linkDevice);
        if (mDeviceStatusList != null && linkDevice != null) {
            DeviceMirrorDevice targetDevice = getTargetDevice(linkDevice);
            LogUtil.info(TAG, "currtarget:" + targetDevice);
            if (targetDevice != null) {
                DeviceStatus currStatus = mDeviceStatusList.get(targetDevice);
                DeviceMirrorConst.DeviceMirrorStatus linkStatus = null;
                StatusConst.AoaStatus aoaStatus = null;
                if (deviceStatus != null) {
                    linkStatus = deviceStatus.getLinkStatus();
                    aoaStatus = deviceStatus.getAoaStatus();
                }
                LogUtil.info(TAG, "updateDeviceStatus linkStatus:" + linkStatus);
                setDeviceStatus(currStatus, deviceStatus);

                if (aoaStatus != null) {
                    currStatus.setAoaStatus(aoaStatus);
                }
                /// Keep connection mode here to fix last video mode issue (CACDF-21595)
                linkDevice.setConnMode(targetDevice.getConnMode());
                if (linkStatus != null) {
                    linkDevice.setStatus(linkStatus.ordinal());
                }
                LogUtil.info(TAG, "linkDevice:" + linkDevice);
                targetDevice.copy(linkDevice);
                LogUtil.info(TAG, "newtarget:" + targetDevice);
            } else {
                mDeviceStatusList.put(linkDevice, deviceStatus);
                LogUtil.info(TAG, "mDeviceStatusList put " + linkDevice);
            }
        }
    }

    /**
     * Update the LinkStatus into mDeviceStatusList.
     *
     * @param linkDevice The remote device.
     * @param linkStatus The LinkStatus of remote device.
     * @param aoaStatus  The AoaStatus of remote device.
     */
    public void updateDeviceStatus(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorStatus linkStatus, StatusConst.AoaStatus aoaStatus) {
        LogUtil.info(TAG, "updateDeviceStatus 3 paramters------------");
        if (linkDevice != null) {
            DeviceStatus deviceStatus = new DeviceStatus();
            if (linkStatus != null) {
                deviceStatus.setLinkStatus(linkStatus);
            } else {
                DeviceMirrorDevice targetDevice = getTargetDevice(linkDevice);
                LogUtil.info(TAG, "updateDeviceStatus targetDevice:" + targetDevice);
                if (targetDevice != null) {
                    deviceStatus.setLinkStatus(DeviceMirrorConst
                        .DeviceMirrorStatus.values()[targetDevice.getStatus()]);
                }
            }
            if (aoaStatus != null) {
                deviceStatus.setAoaStatus(aoaStatus);
            }
            updateDeviceStatus(linkDevice, deviceStatus);
        }
    }

    /**
     * Update the DeviceMirrorDevice in mDeviceStatusList.
     *
     * @param linkDevice The device will be updated.
     */
    public void updateDevice(DeviceMirrorDevice linkDevice) {
        if (linkDevice != null && mDeviceStatusList != null) {
            DeviceMirrorDevice targetDevice = getTargetDevice(linkDevice);
            LogUtil.info(TAG, "updateDevice targetDevice:" + targetDevice);
            if (targetDevice != null) {
                targetDevice.copy(linkDevice);
            }
            LogUtil.info(TAG, "updateDevice targetDevice:" + targetDevice
                    + ",linkDevice:" + linkDevice);
        }
    }

    /**
     * Whether the new status of device is legal.
     *
     * @param currLinkStatus Current status of device.
     * @param newLinkStatus  New status of device.
     * @return true:new status is ok,else:not ok.
     */
    public boolean isLegalStatus(DeviceMirrorConst.DeviceMirrorStatus currLinkStatus,
                                 DeviceMirrorConst.DeviceMirrorStatus newLinkStatus) {
        boolean isLegalStatus = false;
        // LogUtil.info(TAG, "isLegalStatus currLinkStatus:" + currLinkStatus
        //         + " newLinkStatus:" + newLinkStatus);
        DeviceMirrorConst.DeviceMirrorStatus initStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_INIT;
        DeviceMirrorConst.DeviceMirrorStatus availableStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AVAILABLE;
        DeviceMirrorConst.DeviceMirrorStatus activatingStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
        DeviceMirrorConst.DeviceMirrorStatus activatedStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
        DeviceMirrorConst.DeviceMirrorStatus deactivatingtatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_DEACTIVATING;
        DeviceMirrorConst.DeviceMirrorStatus deactivatedStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
        DeviceMirrorConst.DeviceMirrorStatus connectFailedStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        DeviceMirrorConst.DeviceMirrorStatus showVideoStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_SHOW_VIDEO;
        DeviceMirrorConst.DeviceMirrorStatus aapFrxStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AAP_FRX;
        DeviceMirrorConst.DeviceMirrorStatus aapUserswitchStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_AAP_USERSWITCH;
        DeviceMirrorConst.DeviceMirrorStatus connectErrorStatus = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR;

        DeviceMirrorConst.DeviceMirrorStatus linkStatus = null;
        if (currLinkStatus == newLinkStatus) {
            isLegalStatus = true;
        } else if (currLinkStatus == initStatus) {
            if (newLinkStatus == availableStatus || newLinkStatus == activatingStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == availableStatus) {
            if (newLinkStatus == initStatus || newLinkStatus == activatingStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == activatingStatus) {
            if (newLinkStatus == activatedStatus
                    || newLinkStatus == deactivatingtatus
                    || newLinkStatus == deactivatedStatus
                    || newLinkStatus == connectFailedStatus
                    || newLinkStatus == aapFrxStatus
                    || newLinkStatus == connectErrorStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == activatedStatus) {
            if (newLinkStatus == deactivatingtatus || newLinkStatus == showVideoStatus
                    || newLinkStatus == aapUserswitchStatus
                    || newLinkStatus == deactivatedStatus
                    || newLinkStatus == connectFailedStatus
                    || newLinkStatus == connectErrorStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == deactivatingtatus) {
            if (newLinkStatus == deactivatedStatus
                    || newLinkStatus == connectErrorStatus
                    || newLinkStatus == connectFailedStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == deactivatedStatus) {
            if (newLinkStatus == initStatus || newLinkStatus == availableStatus
                    || newLinkStatus == activatingStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == connectFailedStatus) {
            if (newLinkStatus == initStatus || newLinkStatus == availableStatus
                    || newLinkStatus == activatingStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == showVideoStatus) {
            if (newLinkStatus == deactivatingtatus || newLinkStatus == aapUserswitchStatus
                    || newLinkStatus == connectFailedStatus
                    || newLinkStatus == connectErrorStatus
                    || newLinkStatus == activatedStatus
                    || newLinkStatus == deactivatedStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == aapFrxStatus) {
            if (newLinkStatus == activatedStatus || newLinkStatus == deactivatingtatus
                    || newLinkStatus == showVideoStatus
                    || newLinkStatus == aapUserswitchStatus
                    || newLinkStatus == connectFailedStatus
                    || newLinkStatus == connectErrorStatus
                    || newLinkStatus == deactivatedStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == aapUserswitchStatus) {
            if (newLinkStatus == deactivatingtatus || newLinkStatus == showVideoStatus
                    || newLinkStatus == connectFailedStatus
                    || newLinkStatus == connectErrorStatus
                    || newLinkStatus == activatedStatus
                    || newLinkStatus == deactivatedStatus) {
                isLegalStatus = true;
            }
        } else if (currLinkStatus == connectErrorStatus) {
            if (newLinkStatus == initStatus || newLinkStatus == availableStatus
                    || newLinkStatus == activatingStatus) {
                isLegalStatus = true;
            }
        } else {
            isLegalStatus = true; // For currLinkStatus == null.
        }
        return isLegalStatus;
    }

    private void setDeviceStatus(DeviceStatus currStatus, DeviceStatus newStatus) {
        if (currStatus != null && newStatus != null) {
            DeviceMirrorConst.DeviceMirrorStatus currLinkStatus = currStatus.getLinkStatus();
            DeviceMirrorConst.DeviceMirrorStatus newLinkStatus = newStatus.getLinkStatus();
            LogUtil.info(TAG, "setDeviceStatus currLinkStatus:" + currLinkStatus
                    + " newLinkStatus:" + newLinkStatus);
            if (currLinkStatus == newLinkStatus) {
                return;
            }
            boolean isLegalStatus = isLegalStatus(currLinkStatus, newLinkStatus);
            LogUtil.info(TAG, "setDeviceStatus isLegalStatus:" + isLegalStatus);
            if (isLegalStatus) {
                currStatus.setLinkStatus(newLinkStatus);
            }
        }
    }

    public void addPhoneListener(PhoneManagerListener phoneManagerListener) {
        mPhoneManagerListener = phoneManagerListener;
    }


    /**
     * Returns the status of current device.
     *
     * @param sourceLinkStatus The linkStatus of returning device.
     * @return The status of current device.
     */
    private List<DeviceMirrorDevice> getDeviceListByStatus(DeviceMirrorConst.DeviceMirrorStatus
                                                                   sourceLinkStatus) {
        List<DeviceMirrorDevice> deviceList = null;
        DeviceMirrorDevice currLinkDevice = null;
        // LogUtil.debug(TAG, "getDeviceListByStatus status: " + sourceLinkStatus + " list: "
        //     + (mDeviceStatusList != null ? mDeviceStatusList.size() : "null"));
        if (mDeviceStatusList != null && mDeviceStatusList.size() > 0) {
            Iterator<Map.Entry<DeviceMirrorDevice, DeviceStatus>> iterator
                    = mDeviceStatusList.entrySet().iterator();
            deviceList = new ArrayList<DeviceMirrorDevice>();
            while (iterator.hasNext()) {
                Map.Entry<DeviceMirrorDevice, DeviceStatus> map = iterator.next();
                if (map != null) {
                    DeviceStatus deviceStatus = map.getValue();
                    if (deviceStatus != null) {
                        DeviceMirrorConst.DeviceMirrorStatus linkStatus = deviceStatus
                                .getLinkStatus();
                        // LogUtil.debug(TAG, "getDeviceListByStatus linkStatus: " + linkStatus);
                        if (linkStatus == sourceLinkStatus) {
                            currLinkDevice = map.getKey();
                            //When key status == linkStatus == sourceLinkStatus
                            //,add device into deviceList;
                            if (currLinkDevice != null) {
                                int keyStatus = currLinkDevice.getStatus();
                                // LogUtil.debug(TAG, "getDeviceListByStatus keyStatus: " + keyStatus);
                                if (keyStatus != linkStatus.ordinal()) {
                                    // LogUtil.info(TAG, "getDeviceListByStatus update keyStatus to"
                                    //     + linkStatus);
                                    currLinkDevice.setStatus(linkStatus.ordinal());
                                }
                                deviceList.add(currLinkDevice);
                            }
                        }
                    }
                }
            }
        }
        // LogUtil.debug(TAG, "getDeviceListByStatus return: "
        //     + (deviceList != null ? deviceList.size() : "null"));
        return deviceList;
    }

    /**
     * Returns the status of current connecting device.
     *
     * @return The status of current connecting device.
     */
    public List<DeviceMirrorDevice> getCurrConnectingLinkDevice() {
        List<DeviceMirrorDevice> connectingDeviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING);
        return connectingDeviceList;
    }

    /**
     * Returns the status of current connected device.
     *
     * @return The status of current connected device.
     */
    public List<DeviceMirrorDevice> getCurrConnectedLinkDevice() {
        List<DeviceMirrorDevice> deviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED);
        List<DeviceMirrorDevice> frxDeviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AAP_FRX);
        if (frxDeviceList != null && !frxDeviceList.isEmpty()) {
            if (deviceList == null) {
                deviceList = new ArrayList<DeviceMirrorDevice>();
            }
            deviceList.addAll(frxDeviceList);
        }
        return deviceList;
    }


    /**
     * Returns the connected device list.
     *
     * @return The connected device list.
     */
    public List<DeviceMirrorDevice> getCurrActivitedLinkDevice() {
        List<DeviceMirrorDevice> deviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED);
        return deviceList;
    }

    /**
     * Returns the Frx status device list.
     *
     * @return The Frx status device list.
     */
    public List<DeviceMirrorDevice> getCurrFrxLinkDevice() {
        List<DeviceMirrorDevice> deviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AAP_FRX);
        return deviceList;
    }

    /**
     * Returns the status of current disconnecting device.
     *
     * @return The status of current disconnecting device.
     */
    public List<DeviceMirrorDevice> getCurrDisConnectingLinkDevice() {
        List<DeviceMirrorDevice> disConnectingDeviceList = getDeviceListByStatus(
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING);
        return disConnectingDeviceList;
    }

    /**
     * Returns the device list which status is connecting or disconnecting or connected.
     *
     * @return The device list which status is connecting or disconnecting or connected.
     */
    public List<DeviceMirrorDevice> getCurrDeviceList() {
        List<DeviceMirrorDevice> currDeviceList = new ArrayList<DeviceMirrorDevice>();
        List<DeviceMirrorDevice> connectingDeviceList = getCurrConnectingLinkDevice();
        List<DeviceMirrorDevice> connectedDeviceList = getCurrConnectedLinkDevice();
        List<DeviceMirrorDevice> disConnectingDeviceList = getCurrDisConnectingLinkDevice();
        if (connectingDeviceList != null && !connectingDeviceList.isEmpty()) {
            currDeviceList.addAll(connectingDeviceList);
        }
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            currDeviceList.addAll(connectedDeviceList);
        }
        if (disConnectingDeviceList != null && !disConnectingDeviceList.isEmpty()) {
            currDeviceList.addAll(disConnectingDeviceList);
        }
        return currDeviceList;
    }


    /**
     * Get linkDevice by usbdevice.
     *
     * @param usbdevice usbdevice
     * @return linkDevice
     */
    public DeviceMirrorDevice getLinkDevicebyUsbDevice(UsbDevice usbdevice) {
        DeviceMirrorDevice targetDevice = null;
        String sourceSerialNumber = "";
        if (usbdevice != null) {
            sourceSerialNumber = usbdevice.getSerialNumber();
        }
        LogUtil.info(TAG, "getDeviceStatus sourceSerialNumber:" + sourceSerialNumber);
        List<DeviceMirrorDevice> deviceList = getDeviceList();
        if (deviceList != null) {
            for (DeviceMirrorDevice device : deviceList) {
                if (device != null && device.getUsbDevice() != null) {
                    String serialNumber = device.getUsbDevice().getSerialNumber();
                    LogUtil.info(TAG, "getDeviceStatus serialNumber:" + serialNumber + ","
                            + sourceSerialNumber);
                    if (!TextUtils.isEmpty(serialNumber) && serialNumber
                            .equals(sourceSerialNumber)) {
                        targetDevice = device;
                        break;
                    }
                }
            }
        }
        return targetDevice;
    }


    /**
     * Check the linkDevice whether is in Switching Aoa mode.
     *
     * @param linkDevice The remote device.
     * @return true:In switching aoa mode,else not.
     */
    public boolean isInAoaSwitchingMode(DeviceMirrorDevice linkDevice) {
        boolean isInAoaSwitching = false;
        DeviceStatus deviceStatus = getDeviceStatus(linkDevice);
        LogUtil.info(TAG, " deviceStatus:" + (deviceStatus == null));
        if (deviceStatus != null && deviceStatus.getAoaStatus() != null) {
            LogUtil.info(TAG, " status:" + deviceStatus.getAoaStatus());
            if (deviceStatus.getAoaStatus() == StatusConst.AoaStatus.AOA_STATUS_SWITCHING) {
                isInAoaSwitching = true;
            }
        }
        return isInAoaSwitching;
    }


    /**
     * Return the DeviceMirrorDevice object in memory .
     *
     * @param usbDevice UsbDevice object.
     * @return DeviceMirrorDevice object .
     */
    public DeviceMirrorDevice getDeviceByUsbDevice(UsbDevice usbDevice) {
        DeviceMirrorDevice device = null;
        if (usbDevice != null) {
            String number = usbDevice.getSerialNumber();
            if (mDeviceStatusList != null && !mDeviceStatusList.isEmpty()) {
                Iterator<DeviceMirrorDevice> iterator = mDeviceStatusList.keySet().iterator();
                while (iterator.hasNext()) {
                    DeviceMirrorDevice itemDevice = iterator.next();
                    if (itemDevice != null) {
                        UsbDevice itemUsbDevice = itemDevice.getUsbDevice();
                        if (itemUsbDevice != null) {
                            String serialNumber = itemUsbDevice.getSerialNumber();
                            if (!TextUtils.isEmpty(serialNumber) && serialNumber.equals(number)
                                && itemDevice.isWireLink()) {
                                device = itemDevice;
                                break;
                            }
                        }
                    }
                }

            }
        }
        return device;
    }

    /**
     * Return the DeviceMirrorDevice object in memory .
     *
     * @param btDevice BluetoothDevice object.
     * @return DeviceMirrorDevice object .
     */
    public DeviceMirrorDevice getDeviceByBluetoothDevice(BluetoothDevice btDevice) {
        DeviceMirrorDevice device = null;
        if (btDevice != null) {
            String btAddress = btDevice.getAddress();
            if (mDeviceStatusList != null && !mDeviceStatusList.isEmpty()) {
                Iterator<DeviceMirrorDevice> iterator = mDeviceStatusList.keySet().iterator();
                while (iterator.hasNext()) {
                    DeviceMirrorDevice itemDevice = iterator.next();
                    if (itemDevice != null) {
                        BluetoothDevice itemBtDevice = itemDevice.getBluetoothDevice();
                        if (itemBtDevice != null) {
                            String itemBtAddress = itemBtDevice.getAddress();
                            if (!TextUtils.isEmpty(itemBtAddress) && itemBtAddress.equals(btAddress)
                                && itemDevice.isWireLessLink()) {
                                device = itemDevice;
                                break;
                            }
                        }
                    }
                }

            }
        }
        return device;
    }
}
