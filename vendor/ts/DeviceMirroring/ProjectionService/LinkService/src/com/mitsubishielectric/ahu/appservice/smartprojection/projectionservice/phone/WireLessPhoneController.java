
///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    WireLessPhoneController.java
/// @brief   The controller of wireless phone .
/// @details The controller of wireless phone .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-27
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-27                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.bluetooth.BluetoothDevice;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The controller of wireless phone .
 */
public class WireLessPhoneController extends PhoneController {
    public static final String TAG = "WireLessPhoneController";

    /**
     * Check the device whether support wireless projection (Android Auto or CarPlay).
     *
     * @param linkDevice The LinkDevice object.
     * @return true:support ,false:not support.
     */
    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        return false;
    }

    @Override
    public DeviceMirrorDevice getTargetDevice(
            DeviceMirrorDevice linkDevice,
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceStatusList) {
        // LogUtil.info(TAG, "getTargetDevice Bluetooth start--->");
        DeviceMirrorDevice targetDevice = null;
        if (linkDevice != null && deviceStatusList != null) {
            String bluetoothAddress = getTargetBluetoothAddress(linkDevice);
            targetDevice = getTargetBluetoothDevice(bluetoothAddress, deviceStatusList);
        }
        // LogUtil.info(TAG, "getTargetDevice end Bluetooth :" + targetDevice);
        return targetDevice;
    }

    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        return 0;
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        return 0;
    }

    @Override
    public void startConnectDevice(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "startConnectDevice wireless:" + device);
        if (mLinkController != null) {
            mLinkController.connectWireless(device);
        }
    }

    /**
     * Returns whether support wireless connection.
     *
     * @param device The remote device.
     * @return true:support ,false: not support.
     */
    public boolean isSupportWireLessDevice(DeviceMirrorDevice device) {
        boolean isSupport = false;
        if (device != null) {
            int supportMode = device.getSupportMode();
            LogUtil.info(TAG, "isSupportWireLessDevice supportMode:" + supportMode);
            int aapMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber();
            int cpMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber();
            if ((aapMode & supportMode) == aapMode
                    || (cpMode & supportMode) == cpMode) {
                isSupport = true;
            }
        }
        LogUtil.info(TAG, "isSupportWireLessDevice:" + isSupport);
        return isSupport;
    }

    @Override
    public boolean isSameDevice(DeviceMirrorDevice device1, DeviceMirrorDevice device2) {
        boolean isSame = false;
        if (device1 != null && device2 != null) {
            if (device1.getBluetoothDevice() != null && device2.getBluetoothDevice() != null) {
                String addr1 = device1.getBluetoothDevice().getAddress();
                String addr2 = device2.getBluetoothDevice().getAddress();
                int linkType1 = device1.getLinkType();
                int linkType2 = device2.getLinkType();
                if (!TextUtils.isEmpty(addr1) && addr1.equals(addr2) && linkType1 == linkType2) {
                    isSame = true;
                }
            }
        }
        return isSame;
    }

    protected DeviceMirrorDevice getTargetBluetoothDevice(
            String bluetoothAddress,
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceStatusList) {
        DeviceMirrorDevice targetDevice = null;
        // LogUtil.info(TAG, "getTargetBluetoothDevice bluetoothAddress:" + bluetoothAddress);
        if (deviceStatusList != null) {
            Iterator<DeviceMirrorDevice> iterator = deviceStatusList.keySet().iterator();
            while (iterator.hasNext()) {
                DeviceMirrorDevice device = iterator.next();
                if (device != null && device.getLinkType() == DeviceMirrorConst
                        .DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
                    String address = "";
                    if (device.getBluetoothDevice() != null) {
                        address = device.getBluetoothDevice().getAddress();
                    }
                    // LogUtil.info(TAG, "getTargetBluetoothDevice address:" + address
                    //        + " bluetoothAddress:" + bluetoothAddress);
                    if (!TextUtils.isEmpty(bluetoothAddress)
                            && bluetoothAddress.equals(address)) {
                        targetDevice = device;
                        break;
                    }
                }
            }
        }
        return targetDevice;
    }

    private String getTargetBluetoothAddress(DeviceMirrorDevice linkDevice) {
        String btAddress = "";
        if (linkDevice != null && linkDevice.getLinkType() == DeviceMirrorConst
                .DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
            if (linkDevice.getBluetoothDevice() != null) {
                btAddress = linkDevice.getBluetoothDevice().getAddress();
            }
        }
        return btAddress;
    }
}
