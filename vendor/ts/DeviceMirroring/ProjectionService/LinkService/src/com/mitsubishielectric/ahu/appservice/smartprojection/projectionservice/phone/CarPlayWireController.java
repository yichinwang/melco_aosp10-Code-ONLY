///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayWireController.java
/// @brief   The controller of Wire CarPlay.
/// @details The controller of Wire CarPlay.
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

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;

/**
 * The controller of Wire CarPlay.
 */
public class CarPlayWireController extends WirePhoneController {

    /**
     * TAG.
     */
    public static final String TAG = "CarPlayWireController";

    /**
     * The apple device id.
     */
    public static final int APPLE_DEVICE_ID = 0x05ac;

    private ModeController mModeController = null;

    private ModelListener mModelListener = null;

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);

        mModeController = ModeController.getInstance(mContext);
        mModelListener = new ModelListener() {
            @Override
            public String getNcmIfname(int deviceId) {
                return mLinkController.getNcmIfname(deviceId);
            }
        };
        mModeController.addModelListener(mModelListener);
    }

    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        return checkSupportCarPlay(linkDevice);
    }

    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        if (mPhoneManager != null) {
            return mPhoneManager.connect(linkDevice);
        }
        return super.connect(linkDevice);
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        if (mPhoneManager != null) {
            return mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        return super.disConnect(linkDevice, connectErrorCode);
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
     * Check the device whether support CarPlay.
     *
     * @param linkDevice The LinkDevice object.
     * @return true:support ,false: not support.
     */
    public boolean checkSupportCarPlay(DeviceMirrorDevice linkDevice) {
        boolean isSupport = false;
        if (!ProjectionAvailableManager.getInstance().isCpWireEnable()) {
            LogUtil.info(TAG, "checkAndroidDevice isCpWireEnable false");
            return isSupport;
        }
        if (mModeController != null && linkDevice != null) {
            isSupport = mModeController.checkSupportCarPlay(linkDevice.getUsbDevice());
        }
        LogUtil.info(TAG, "checkSupportCarPlay is support : " + isSupport);
        return isSupport;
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
