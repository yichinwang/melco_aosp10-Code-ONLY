///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    WirePhoneController.java
/// @brief   The controller of wire phone .
/// @details The controller of wire phone .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The controller of wire phone .
 */

public class WirePhoneController extends PhoneController {
    public static final String TAG = "WirePhoneController";

    /**
     * Check the device whether support wire projection (Android Auto or CarPlay).
     *
     * @param linkDevice The LinkDevice object.
     * @return true:support ,false:not support.
     */
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        return false;
    }

    @Override
    public DeviceMirrorDevice getTargetDevice(
            DeviceMirrorDevice linkDevice,
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceStatusList) {
        // LogUtil.info(TAG, "getTargetDevice start--->");
        DeviceMirrorDevice targetDevice = null;
        if (linkDevice != null && deviceStatusList != null) {
            targetDevice = getTargetUsbDevice(linkDevice,deviceStatusList);
        }
        // LogUtil.info(TAG, "getTargetDevice end targetDevice:" + targetDevice);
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

    /**
     * Reset the USB device.
     *
     * @param linkDevice link device
     */
    public void reqResetUsb(DeviceMirrorDevice linkDevice) {
        //TODO: done it later.
    }

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
    }

    @Override
    public void startConnectDevice(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "startConnectDevice wire:" + device);
        if (mLinkController != null) {
            mLinkController.connectWire(device);
        }
    }

    protected DeviceMirrorDevice getTargetUsbDevice(DeviceMirrorDevice sourceDevice,
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceStatusList) {
        DeviceMirrorDevice targetDevice = null;
        if (deviceStatusList != null) {
            Iterator<DeviceMirrorDevice> iterator = deviceStatusList.keySet().iterator();
            while (iterator.hasNext()) {
                DeviceMirrorDevice device = iterator.next();
                // LogUtil.info(TAG,"getTargetUsbDevice source:" + sourceDevice);
                // LogUtil.info(TAG,"getTargetUsbDevice device:" + device);
                if (isSameDevice(sourceDevice,device)) {
                    targetDevice = device;
                    break;
                }
            }
        }
        return targetDevice;
    }


    protected String getUsbSerialNumber(DeviceMirrorDevice linkDevice) {
        String serialNumber = "";
        if (linkDevice != null && linkDevice.getUsbDevice() != null) {
            serialNumber = linkDevice.getUsbDevice().getSerialNumber();
        }
        return serialNumber;
    }

    /**
     * Returns whether support wire connection.
     *
     * @param device The wire device.
     * @return true:support ,false: not support.
     */
    public boolean isSupportWireDevice(DeviceMirrorDevice device) {
        boolean isSupport = false;
        if (device != null) {
            int supportMode = device.getSupportMode();
            LogUtil.info(TAG, "isSupportWireDevice supportMode:" + supportMode);
            int aapMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber();
            int cpMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber();
            int ipodMode = DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_IPOD.toNumber();
            if ((aapMode & supportMode) == aapMode
                    || (cpMode & supportMode) == cpMode
                    || (ipodMode & supportMode) == ipodMode) {
                isSupport = true;
            }
        }
        LogUtil.info(TAG, "isSupportWireDevice:" + isSupport);
        return isSupport;
    }

    @Override
    public boolean isSameDevice(DeviceMirrorDevice device1, DeviceMirrorDevice device2) {
        boolean isSame = false;
        if (device1 != null && device2 != null) {
            UsbDevice usbDevice1 = device1.getUsbDevice();
            UsbDevice usbDevice2 = device2.getUsbDevice();
            if (usbDevice1 != null && usbDevice2 != null) {
                String serialNumber1 = usbDevice1.getSerialNumber();
                String serialNumber2 = usbDevice2.getSerialNumber();
                int linkType1 = device1.getLinkType();
                int linkType2 = device2.getLinkType();
                if (!TextUtils.isEmpty(serialNumber1) && serialNumber1.equals(serialNumber2)
                        && linkType1 == linkType2) {
                    isSame = true;
                }
            }
        }
        return isSame;
    }

}
