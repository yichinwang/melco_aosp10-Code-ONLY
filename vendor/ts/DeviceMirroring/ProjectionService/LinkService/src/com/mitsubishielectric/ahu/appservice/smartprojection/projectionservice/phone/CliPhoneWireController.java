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

import android.hardware.usb.UsbManager;
import android.content.Context;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;

public class CliPhoneWireController extends WirePhoneController {
    /**
     * TAG.
     */
    private static final String TAG = "CliPhoneWireController";

    /**
     * The apple device id.
     */
    private static final int APPLE_DEVICE_ID = 0x05ac;

    /**
     * RequestType: USB Vendor Request for Apple Device to Get Supported Capabilities.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-3.
     */
    private static final int REQUEST_TYPE_SUPPORTS_PROTOCOL = 0xc0;

    /**
     * Request: USB Vendor Request for Apple Device to Get Supported Capabilities.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-3.
     */
    private static final int REQUEST_SUPPORTS_PROTOCOL = 0x53;

    /**
     * The type of the USB Vendor Request values,Apple device supports Apple CarPlay.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-4.
     */
    private static final int TYPE_DEVICE_SUPPORTS_APPLE_CARPLAY = 1;

    /**
     * Default parameter of the controlTransferOut time out.
     */
    private static final int TIME_OUT = 0;

    private UsbDevice mUsbDevice;
    private UsbInterface mUsbInterface = null;
    private UsbDeviceConnection mUsbDeviceConnection = null;

    private UsbEndpoint mUsbEndpointIn = null;
    private UsbEndpoint mUsbEndpointOut = null;

    private ModeController mModeController = null;

    private ModelListener mModelListener = null;

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
        LogUtil.info(TAG, "CliPhoneWireController init");
        mModeController = ModeController.getInstance(mContext);
        // initModelListener();
        // mModeController.addModelListener(mModelListener);
    }

    private void initModelListener() {
        mModelListener = new ModelListener() {
            @Override
            public String getNcmIfname(int deviceId) {
                //return mLinkController.getNcmIfname(deviceId);
                return "";
            }
        };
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
        return state;
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        int state = 0;
        LogUtil.info(TAG, "disConnect connectErrorCode:" + connectErrorCode);
        if (linkDevice != null && mPhoneManager != null) {
            state = mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        return state;
    }

    /**
     * Check whether support CarLife.
     *
     * @param linkDevice The device will be checked.
     * @return true:support,false:not support.
     */
    public boolean checkSupportCarLife(DeviceMirrorDevice linkDevice) {
        boolean isSupport = false;
        if (!ProjectionAvailableManager.getInstance().isClWireEnable()) {
            LogUtil.info(TAG, "checkSupportCarLife isClWireEnable false");
            return isSupport;
        }
        if (mModeController != null && linkDevice != null) {
            //support CarPlay also support CarLife
            isSupport = mModeController.checkSupportCarPlay(linkDevice.getUsbDevice());
        }
        LogUtil.info(TAG, "checkSupportCarLife is support : " + isSupport);
        return isSupport;
    }

    /**
     * Check whether the device is Apple device.
     *
     * @param linkDevice The device will be checked.
     * @return true:apple device ,false: not apple device.
     */
    public boolean checkAppleDevice(DeviceMirrorDevice linkDevice) {
        boolean appleDevice = false;
        if (linkDevice != null) {
            UsbDevice usbDevice = linkDevice.getUsbDevice();
            if (usbDevice != null) {
                int deviceId = usbDevice.getVendorId();
                LogUtil.info(TAG, "checkAppleDevice deviceId:" + deviceId);
                if (deviceId == APPLE_DEVICE_ID) {
                    appleDevice = true;
                }
            }
        }
        LogUtil.info(TAG, "checkAppleDevice is Apple device : " + appleDevice);
        return appleDevice;
    }

    /**
     * Callback when the roleSwitch times out.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchTimeOut(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onRoleSwitchTimeOut linkDevice : " + linkDevice);
        if (mPhoneManager != null) {
            mPhoneManager.onRoleSwitchFailed(linkDevice);
        }
    }
}