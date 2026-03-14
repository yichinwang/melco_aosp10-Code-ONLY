///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    AAPWireController.java
/// @brief   The controller of wire Android Auto.
/// @details The controller of wire Android Auto.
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
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.Const;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * The controller of wire Android Auto.Created by songbing on 18-6-4.
 */

public class AapWireController extends WirePhoneController {

    public static final String TAG = "AAPWireController";

    private static final int ACCESSORY_VENODR_ID = 0x18D1;
    private static final int ACCESSORY_PRODUCT_ID0 = 0x2D00;
    private static final int ACCESSORY_PRODUCT_ID1 = 0x2D01;
    private static final int ACCESSORY_PRODUCT_ID4 = 0x2D04;
    private static final int ACCESSORY_PRODUCT_ID5 = 0x2D05;
    private static Set<Integer> ACCESSORY_PRODUCT_IDS = new HashSet<Integer>();

    private static final int AOAP_STR_MANUFACTURER_NAME = 0;
    private static final int AOAP_STR_MODEL_NAME = 1;
    private static final int AOAP_STR_DESCRIPTION = 2;
    private static final int AOAP_STR_VERSION = 3;
    private static final int AOAP_STR_URI = 4;
    private static final int AOAP_STR_SERIAL_NUMBER = 5;
    /**
     * The timeout of controlTransfer usb,the unit is ms.
     */
    private static final int USB_TIMEOUT_MS = 100 * 1000;
    private static final int SWITCH_AOA_SEND_INFO_TIMEOUT_MS = 50;
    /**
     * The timeout of controlTransfer usb,the unit is ms, which is use check aoa version.
     */
    private static final int CHECK_AOA_USB_TIMEOUT_MS = 500;
    private static final int SWITCH_AOA_GET_PROTOCAOL_TIMEOUT_MS = 50;

    private static final int USB_RESET_WAIT_TIME = 10;

    private static final String ACCESSORY_MANUFACTURER_NAME = "Android";
    private static final String ACCESSORY_MODEL_NAME = "Android Auto";
    private static final String ACCESSORY_DESCRIPTION = "Android Auto";
    private static final String ACCESSORY_VERSION = "1.0";
    private static final String ACCESSORY_URI = "http://www.android.com/auto";
    private static final String ACCESSORY_SERIAL_NUMBER = "0000000012345678";

    /**
     * The request const.
     */
    private static final int REQUEST = 51;
    /**
     * The lenght const.
     */
    private static final int LENGTH = 2;

    private static final int MAX_VALID_AOA_VERSION = 20;

    /**
     * The boundary const.
     */
    private static final int BOUNDARY = 8;

    private static final int ACCESSORY_SEND_CONST = 52;

    private static final int ACCESSORY_START_CONST = 53;

    private static final int USB_SWITCH_MODE_AOA = 3;

    public static final int MESSAGE_RETRY_SWITCH_AOA = 0;
    public static final int RETRY_RESET_DEVICE = 4;
    private static final int MS_RETRY_SWITCH_AOA_TIMEOUT = 10000;
    private static final int MS_RETRY_RESET_DEVICE_TIMEOUT = 500;

    private CarPlayWireController mCarPlayWireController;

    private Context mContext = null;

    private static final int NUMBER_0XFF = 0xFF;

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID0);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID1);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID4);
        ACCESSORY_PRODUCT_IDS.add(ACCESSORY_PRODUCT_ID5);
        mContext = context;
        LogUtil.info(TAG, "AapWireController init");
    }

    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        boolean supportWireAa = false;
        if (checkAaKeyAndCapability()) {
            if (checkAndroidDevice(linkDevice)) {
                supportWireAa = true;
            }
        }
        return supportWireAa;
    }


    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        int state = 0;
        if (linkDevice != null && mPhoneManager != null) {
            ModeController.getInstance(mContext).confirmUsbPort(linkDevice);
            state = mPhoneManager.connect(linkDevice);
        }
        //update device status LINK_STATUS_ACTIVATING.
        //updateDeviceStatus(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
        //        .LINK_STATUS_ACTIVATING, null);
        return state;
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        int state = 0;
        if (linkDevice != null && mPhoneManager != null) {
            state = mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        //update device status LINK_STATUS_DEACTIVATING.
        //updateDeviceStatus(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
        //        .LINK_STATUS_DEACTIVATING, null);
        return state;
    }


    private UsbDeviceConnection getUsbDeviceConnection(UsbDevice usbDevice) {
        UsbDeviceConnection conn = null;
        UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        if (usbManager != null) {
            conn = usbManager.openDevice(usbDevice);
        }
        return conn;
    }


    /**
     * Returns the protocol version, or -1 on failure.
     *
     * @param conn UsbDeviceConnection object.
     * @return the protoco version.
     */
    private int getAccessoryProtocol(UsbDeviceConnection conn, int timeout) {
        LogUtil.info(TAG, "getAccessoryProtocol conn is null:" + (conn == null));
        byte[] buffer = new byte[2];
        if (conn != null) {
            int bytesReceived = conn.controlTransfer(
                    UsbConstants.USB_DIR_IN | UsbConstants.USB_TYPE_VENDOR,
                    REQUEST, 0, 0, buffer, LENGTH, timeout);
            LogUtil.info(TAG, "getAccessoryProtocol bytesReceived:" + bytesReceived);
            if (bytesReceived == 2) {
                return (NUMBER_0XFF & buffer[0]) + (buffer[1] << BOUNDARY);
            }
        }
        return -1;
    }

    /**
     * Check the device whether is Android device.
     *
     * @param linkDevice The device which will be checked.
     * @return true: Android device ,false: not Android device.
     */
    public boolean checkAndroidDevice(DeviceMirrorDevice linkDevice) {
        if (linkDevice == null || linkDevice.getUsbDevice() == null) {
            LogUtil.info(TAG, "checkAndroidDevice linkDevice or UsbDevice is null");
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
        if (isInLocal) {
            isAndroidDevice = true;
        } else {
            int aoaVersion = getAoaVersion(linkDevice);
            LogUtil.info(TAG, "checkAndroidDevice aoaVersion:" + aoaVersion);
            if (aoaVersion > 0 && aoaVersion < MAX_VALID_AOA_VERSION) {
                isAndroidDevice = true;
            }
        }
        return isAndroidDevice;
    }

    /**
     * Check key install status and wire AA capability.
     * @return true: Key installed and wire AA capability.
     */
    public boolean checkAaKeyAndCapability() {
        boolean isHasClientCert = DecryptKeyManager.getInstance(mContext)
            .getClientCert() != null ? true : false;
        boolean isHasRootCert = DecryptKeyManager.getInstance(mContext)
            .getRootCert() != null ? true : false;
        boolean isHasPrivateKey = DecryptKeyManager.getInstance(mContext)
            .getPrivateKey() != null ? true : false;
        LogUtil.info(TAG, "checkAaKeyAndCapability "
            + " isHasClientCert: " + isHasClientCert
            + " isHasRootCert:" + isHasRootCert
            + " isHasPrivateKey:" + isHasPrivateKey);
        if (!ProjectionAvailableManager.getInstance().isAapWireEnable()) {
            LogUtil.info(TAG, "checkAaKeyAndCapability isAapWireEnable false");
            return false;
        }
        if (!isHasClientCert || !isHasRootCert || !isHasPrivateKey) {
            LogUtil.info(TAG, "checkAaKeyAndCapability do not has cert key");
            return false;
        }
        return true;
    }

    /**
     * Returns the aoa version of the device.
     *
     * @param linkDevice The LinkDevice object.
     * @return The aoa version.
     */

    private int getAoaVersion(DeviceMirrorDevice linkDevice) {
        int aoaVersion = -1;
        if (linkDevice != null) {
            UsbDevice usbDevice = linkDevice.getUsbDevice();
            if (usbDevice != null) {
                UsbDeviceConnection connection = getUsbDeviceConnection(usbDevice);
                LogUtil.info(TAG, "getAoaVersion connection:" + (connection == null));
                if (connection == null) {
                    UsbDevice newUsbDevice = getNewUsbDevice(usbDevice);
                    connection = getUsbDeviceConnection(newUsbDevice);
                }
                LogUtil.info(TAG, "getAoaVersion connection 2:" + (connection == null));
                if (connection != null) {
                    aoaVersion = getAccessoryProtocol(connection, CHECK_AOA_USB_TIMEOUT_MS);
                    connection.close();
                }
            }
        }
        return aoaVersion;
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

    public void setCarPlayWireController(CarPlayWireController carPlayWireController) {
        this.mCarPlayWireController = carPlayWireController;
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

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case MESSAGE_RETRY_SWITCH_AOA:
                    // TODO: 10s timeout.
                    break;
                default:
                    break;
            }
        }
    };

    /**
     * Send empty messag delay.
     */
    private void sendEmptyMessageDelayed(int what, long delayTime) {
        if (mHandler != null) {
            LogUtil.info(TAG, "sendEmptyMessageDelayed what:" + what);
            mHandler.sendEmptyMessageDelayed(what, delayTime);
        }
    }

    /**
     * Remove message.
     */
    public void removeMessage(int what) {
        if (mHandler != null) {
            if (mHandler.hasMessages(what)) {
                LogUtil.info(TAG, "removeMessage what:" + what);
                mHandler.removeMessages(what);
            }
        }
    }

    /**
     * check has message.
     */
    private boolean hasMessage(int what) {
        LogUtil.info(TAG, "check hasMessage what:" + what);
        if (mHandler != null) {
            if (mHandler.hasMessages(what)) {
                return true;
            }
        }
        return false;
    }
}
