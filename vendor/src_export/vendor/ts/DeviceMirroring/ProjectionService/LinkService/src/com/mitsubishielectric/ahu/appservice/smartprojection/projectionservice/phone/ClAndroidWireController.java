///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ClAndroidWireController.java
/// @brief   The controller of wire CarLife.
/// @details The controller of wire CarLife.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-09
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-09                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.content.Context;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import java.io.IOException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The controller of wire CarLife.Created by yinyn 2019-01-09.
 */

public class ClAndroidWireController extends WirePhoneController {

    public static final String TAG = "ClAndroidWireController";

    private static final int ACCESSORY_VENODR_ID = 0x18D1;
    private static final int ACCESSORY_PRODUCT_ID0 = 0x2D00;
    private static final int ACCESSORY_PRODUCT_ID1 = 0x2D01;
    private static final int ACCESSORY_PRODUCT_ID4 = 0x2D04;
    private static final int ACCESSORY_PRODUCT_ID5 = 0x2D05;
    private static Set<Integer> ACCESSORY_PRODUCT_IDS = new HashSet<Integer>();

    private static final int TIME_OUT = 0;

    private static final int SHIFT_8_BIT = 8;

    private static final int INDEX_0 = 0;
    private static final int INDEX_1 = 1;
    private static final int INDEX_2 = 2;
    private static final int INDEX_3 = 3;
    private static final int INDEX_4 = 4;
    private static final int INDEX_5 = 5;

    /**
     * The timeout of controlTransfer usb,the unit is ms.
     */
    private static final int USB_TIMEOUT_MS = 100 * 1000;
    private static final int AOA_MAX_BUFFER_BYTES = 16 * 1024;
    private byte[] mDataBuffer = new byte[AOA_MAX_BUFFER_BYTES];

    private static final int AOA_GET_PROTOCOL = 51;
    private static final int AOA_SEND_IDENT = 52;
    private static final int AOA_START_ACCESSORY = 53;
    private static final int AOA_AUDIO_SUPPORT = 58;

    private static final int USB_SWITCH_MODE_AOA = 3;

    private static final String AOA_MANUFACTURER = "Baidu";
    private static final String AOA_MODEL_NAME = "CarLife";
    private static final String AOA_DESCRIPTION = "Baidu CarLife";
    private static final String AOA_VERSION = "1.0.0";
    private static final String AOA_URI = "http://carlife.baidu.com/";
    private static final String AOA_SERIAL_NUMBER = "0720SerialNo.";

    /**
     * The request const.
     */
    private static final int REQUEST = 51;
    /**
     * The lenght const.
     */
    private static final int LENGTH = 2;

    // private static final int MAX_VALID_AOA_VERSION = 20;

    /**
     * The boundary const.
     */
    private static final int BOUNDARY = 8;

    // private static final int ACCESSORY_SEND_CONST = 52;

    // private static final int ACCESSORY_START_CONST = 53;

    private Context mContext = null;
    private CarPlayWireController mCarPlayWireController;

    private static final int NUMBER_0XFF = 0xFF;

    /**
     * The status of Aoa mode.
     */
    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
        LogUtil.info(TAG, "ClAndroidWireController init");
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID0);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID1);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID4);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID5);
        mContext = context;
    }

    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        return checkSupportCarLife(linkDevice);
    }


    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        int state = 0;
        if (linkDevice != null && mPhoneManager != null) {
            ModeController.getInstance(mContext).confirmUsbPort(linkDevice);
            state = mPhoneManager.connect(linkDevice);
        }
        //update device status LINK_STATUS_ACTIVATING.
        updateDeviceStatus(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
                           .LINK_STATUS_ACTIVATING, null);
        return state;
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        int state = 0;
        LogUtil.info(TAG, "disConnect connectErrorCode:" + connectErrorCode);
        if (linkDevice != null && mPhoneManager != null) {
            state = mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        //update device status LINK_STATUS_DEACTIVATING.
        // updateDeviceStatus(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
        //                    .LINK_STATUS_DEACTIVATING, null);
        return state;
    }

    /**
     * Check whether support CarLife.
     *
     * @param linkDevice The device will be checked.
     * @return true:support,false:not support.
     */
    private boolean checkSupportCarLife(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "checkSupportCarLife usbDevice:" + linkDevice.getUsbDevice());
        if (mLinkController.checkDeviceInDeviceList(linkDevice)) {
            LogUtil.info(TAG, "checkSupportCarLife isInLocal device list return true");
            return true;
        }

        boolean isSupportCarLife = false;
        LogUtil.info(TAG, "checkSupportCarLife linkDevice is android device");
        int aoaVersion = getAoaVersion(linkDevice);
        LogUtil.info(TAG, "checkSupportCarLife aoaVersion:" + aoaVersion);
        if (aoaVersion > 0) {
            isSupportCarLife = true;
        }

        return isSupportCarLife;
    }

    /**
     * Returns the aoa version of the device.
     *
     * @param linkDevice The LinkDevice object.
     * @return The aoa version.
     */
    private int getAoaVersion(DeviceMirrorDevice linkDevice) {
        int aoaVersion = -1;
        UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        UsbDevice usbDevice = linkDevice.getUsbDevice();
        if (usbManager != null) {
            UsbDeviceConnection connection = usbManager.openDevice(usbDevice);
            if (connection == null) {
                LogUtil.info(TAG, "getAoaVersion connection 1 is null");
                UsbDevice newUsbDevice = getNewUsbDevice(usbDevice);
                connection = usbManager.openDevice(newUsbDevice);
            }

            if (connection == null) {
                LogUtil.info(TAG, "getAoaVersion connection 2 is null");
            } else {
                aoaVersion = getAccessoryProtocol(connection);
                connection.close();
            }
        }

        return aoaVersion;
    }


    /**
     * Returns the protocol version, or -1 on failure.
     *
     * @param conn UsbDeviceConnection object.
     * @return the protoco version.
     */
    private int getAccessoryProtocol(UsbDeviceConnection conn) {
        byte[] buffer = new byte[2];
        if (conn != null) {
            int bytesReceived = conn.controlTransfer(
                                    UsbConstants.USB_DIR_IN | UsbConstants.USB_TYPE_VENDOR,
                                    REQUEST, 0, 0, buffer, LENGTH, USB_TIMEOUT_MS);
            LogUtil.info(TAG, "getAccessoryProtocol bytesReceived:" + bytesReceived);
            if (bytesReceived == 2) {
                return (NUMBER_0XFF & buffer[0]) + (buffer[1] << BOUNDARY);
            }
        }
        return -1;
    }

    private UsbDevice getNewUsbDevice(UsbDevice usbDevice) {
        UsbDevice newUsbDevice = null;
        String sourceSerialNumber = "";
        if (usbDevice != null) {
            sourceSerialNumber = usbDevice.getSerialNumber();
        }
        LogUtil.info(TAG, "sourceSerialNumber:" + sourceSerialNumber);
        UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        if (usbManager != null) {
            HashMap<String, UsbDevice> deviceMap = usbManager.getDeviceList();
            if (deviceMap != null) {
                Iterator<Map.Entry<String, UsbDevice>> iterator = deviceMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, UsbDevice> map = iterator.next();
                    if (map != null) {
                        UsbDevice device = map.getValue();
                        if (device != null) {
                            String serialNumber = device.getSerialNumber();
                            LogUtil.info(TAG, "serialNumber:" + serialNumber);
                            if (serialNumber != null && serialNumber.equals(sourceSerialNumber)) {
                                newUsbDevice = device;
                                break;
                            }
                        }
                    }
                }
            }
        }
        LogUtil.info(TAG, "newUsbDevice:" + newUsbDevice);
        return newUsbDevice;
    }

    private void updateDeviceStatus(DeviceMirrorDevice linkDevice,
                                    DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                    StatusConst.AoaStatus aoaStatus) {
        if (linkDevice != null && mLinkController != null) {
            mLinkController.updateDeviceStatus(linkDevice, linkStatus, aoaStatus);
        }
    }

    public void setCarPlayWireController(CarPlayWireController carPlayWireController) {
        this.mCarPlayWireController = carPlayWireController;
    }

    /**
     * Check the device whether is in Aoa mode .
     *
     * @param linkDevice The phone device.
     * @return true: Aoa mode, false:not Aoa mdoe.
     */
    public boolean checkDeviceIsAoaMode(DeviceMirrorDevice linkDevice) {
        boolean isAoaMode = false;
        if (linkDevice != null) {
            UsbDevice usbDevice = linkDevice.getUsbDevice();
            if (usbDevice != null) {
                int vendorId = usbDevice.getVendorId();
                int productId = usbDevice.getProductId();
                LogUtil.debug(TAG, "checkDeviceIsAoaMode vendor: " + vendorId
                    + " product: " + productId);
                if ((ACCESSORY_VENODR_ID == vendorId)
                         && ACCESSORY_PRODUCT_IDS.contains(productId)) {
                    isAoaMode = true;
                }
            }
        }
        return isAoaMode;
    }

    /**
     * Check the device whether is Android device.
     *
     * @param linkDevice The device which will be checked.
     * @return true: Android device ,false: not Android device.
     */
    public boolean checkAndroidDevice(DeviceMirrorDevice linkDevice) {
        if (linkDevice == null) {
            LogUtil.info(TAG, "checkAndroidDevice linkDevice is null");
            return false;
        }
        LogUtil.info(TAG, "checkAndroidDevice usbDevice:"
            + linkDevice.getUsbDevice().getSerialNumber());
        boolean isAndroidDevice = false;
        boolean isInLocal = false;
        if (mCarPlayWireController != null
                && mCarPlayWireController.checkAppleDevice(linkDevice)) {
            return isAndroidDevice;
        }
        if (linkDevice != null && mLinkController != null) {
            isInLocal = mLinkController.checkDeviceInDeviceList(linkDevice);
        }
        LogUtil.info(TAG, "checkAndroidDevice isInLocal:" + isInLocal);
        if (!ProjectionAvailableManager.getInstance().isClWireEnable()) {
            LogUtil.info(TAG, "checkAndroidDevice isClWireEnable false");
            return false;
        }

        if (isInLocal) {
            isAndroidDevice = true;
        } else {
            int aoaVersion = getAoaVersion(linkDevice);
            LogUtil.info(TAG, "checkAndroidDevice aoaVersion:" + aoaVersion);
            if (aoaVersion > 0) {
                isAndroidDevice = true;
            }
        }
        return isAndroidDevice;
    }
}
