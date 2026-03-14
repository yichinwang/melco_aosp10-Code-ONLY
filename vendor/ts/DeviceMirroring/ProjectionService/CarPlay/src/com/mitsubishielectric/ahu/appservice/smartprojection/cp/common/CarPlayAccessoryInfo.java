/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayAccessoryInfo.java
/// @brief    CarPlayAccessoryInfo.
/// @details  CarPlayAccessoryInfo.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

import android.content.Context;
import android.app.UiModeManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * AccessoryInfo module of CarPlay.
 */

public class CarPlayAccessoryInfo {

    private static final String TAG = "CarPlayAccessoryInfo";

    public static final String OEMICON_LABLE = "FCA";
    public static final String OEMICON_PATH = "/data/images/carplay_oemicon.png";
    public static final char   OEM_ICON_LENGTH = 1;
    public static final short  USB_COUNTRY_CODE_US = 33;
    public static final short  USB_VENDOR_TOUCH = 0x1234;
    public static final short  USB_PRODUCT_TOUCH = 0x1234;
    public static final short  SCREEN_HEIGHT = 480;
    public static final short  SCREEN_WIDTH =  800;
    public static final short  PHY_SCREEN_HEIGHT = 480;
    public static final short  PHY_SCREEN_WIDTH = 800;
    public static final char   SCREEN_FPS = 60;
    public static final String INTERFACE_NAME = "usb0";
    public static final String ACCESSORY_NAME = "FCA";
    public static final String ACCESSORY_MODEL = "R1L";
    public static final String ACCESSORY_MANU = "FCA";
    public static final String ACCESSORY_SERIAL = "01234567";
    public static final String ACCESSORY_FWREVISION = "1.0";
    public static final String ACCESSORY_HWREVISION = "1.0";
    public static final short  CARPLAY_OEMICON_104_SIZE = 104;


    private static CarPlayAccessoryInfo sCarPlayAccessoryInfo = null;
    private CarPlayInfo mCarPlayInfo;

    private boolean mNightMode;
    private boolean mLimitedUi;
    /**
     * Member variable to hold the context.
     */
    private Context mContext;

    /**
     * Construct this is construct function of the class.
     *
     */
    public CarPlayAccessoryInfo() {
        if (sCarPlayAccessoryInfo != null) {
            throw new IllegalStateException(
                "sCarPlayAccessoryInfo was already created, use getInstance instead.");
        }

        mNightMode = false;
        mLimitedUi = false;
        mContext = null;

        mCarPlayInfo = new CarPlayInfo();
        sCarPlayAccessoryInfo = this;
    }

    /**
     *  Obtain an instance of the CarPlayAccessoryInfo class.
     */
    public static CarPlayAccessoryInfo getInstance() {
        if (sCarPlayAccessoryInfo == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayAccessoryInfo before construct was called.");
        }
        return sCarPlayAccessoryInfo;
    }

    /**
     *  Init.
     */
    public void init(Context context) {
        if (context != null) {
            mContext = context.getApplicationContext();
        }
    }

    public int setCarPlayInfo(CarPlayInfo carPlayInfo) {
        mCarPlayInfo = carPlayInfo;
        return 0;
    }

    public int setNightMode(boolean mode) {
        mNightMode = mode;
        return 0;
    }

    public int setLimitedUi(boolean mode) {
        mLimitedUi = mode;
        return 0;
    }

    public CarPlayInfo getCarPlayInfo() {
        return mCarPlayInfo;
    }

    public boolean getNightMode() {
        return mNightMode;
    }

    public boolean getLimitedUi() {
        return mLimitedUi;
    }

    private void initAccessoryInfo() {

        mCarPlayInfo.mName = ACCESSORY_NAME;
        mCarPlayInfo.mModel = ACCESSORY_MODEL;
        mCarPlayInfo.mFwRevision = ACCESSORY_FWREVISION;
        mCarPlayInfo.mHwRevision = ACCESSORY_HWREVISION;
        mCarPlayInfo.mManufacturer = ACCESSORY_MANU;
        mCarPlayInfo.mSerial = ACCESSORY_SERIAL;

        CarPlayInfo.CarPlayOemIconInfo carPlayOemIconInfo;
        carPlayOemIconInfo = new CarPlayInfo.CarPlayOemIconInfo();
        carPlayOemIconInfo.mHeightPixel = CARPLAY_OEMICON_104_SIZE;
        carPlayOemIconInfo.mWidthPixel = CARPLAY_OEMICON_104_SIZE;
        carPlayOemIconInfo.mPreRendered = false;
        carPlayOemIconInfo.mFilePath = OEMICON_PATH;
        mCarPlayInfo.mCarPlayOemIconInfo = carPlayOemIconInfo;

        CarPlayInfo.CarPlayScreenInfo carPlayScreenInfo;
        carPlayScreenInfo = new CarPlayInfo.CarPlayScreenInfo();
        carPlayScreenInfo.mHeightPixel = SCREEN_HEIGHT;
        carPlayScreenInfo.mWidthPixel = SCREEN_WIDTH;
        carPlayScreenInfo.mHeightPhysical = PHY_SCREEN_HEIGHT;
        carPlayScreenInfo.mWidthPhysical = PHY_SCREEN_WIDTH;
        carPlayScreenInfo.mFramesPerSec = SCREEN_FPS;
        carPlayScreenInfo.mInputDevice = CarPlayInfo.CarPlayScreenInfo.CARPLAY_INPUT_TOUCHSCREEN;
        mCarPlayInfo.mCarPlayScreenInfo = carPlayScreenInfo;

        CarPlayInfo.CarPlayHidTouchInfo carPlayHidTouchInfo;
        carPlayHidTouchInfo = new CarPlayInfo.CarPlayHidTouchInfo();
        carPlayHidTouchInfo.mCountryCode = USB_COUNTRY_CODE_US;
        carPlayHidTouchInfo.mVendorId = USB_VENDOR_TOUCH;
        carPlayHidTouchInfo.mProductId = USB_PRODUCT_TOUCH;
        carPlayHidTouchInfo.mLowFidelity = false;
        carPlayHidTouchInfo.mMultiTouch = false;
        carPlayHidTouchInfo.mLogicalMinX = 0;
        carPlayHidTouchInfo.mLogicalMaxX = SCREEN_WIDTH;
        carPlayHidTouchInfo.mLogicalMinY = 0;
        carPlayHidTouchInfo.mLogicalMaxY = SCREEN_HEIGHT;
        mCarPlayInfo.mCarPlayHidTouchInfo = carPlayHidTouchInfo;

        CarPlayInfo.CarPlayHidKeyInfo carPlayHidKeyInfo;
        carPlayHidKeyInfo = new CarPlayInfo.CarPlayHidKeyInfo();
        carPlayHidKeyInfo.mCountryCode = USB_COUNTRY_CODE_US;
        carPlayHidKeyInfo.mVendorId = USB_VENDOR_TOUCH;
        carPlayHidKeyInfo.mProductId = USB_PRODUCT_TOUCH;
        carPlayHidKeyInfo.mKeyMask = ((1 << CarPlayInfo.CARPLAY_KEY_NEXTTRACK)
                                    | (1 << CarPlayInfo.CARPLAY_KEY_PREVTRACK)
                                    | (1 << CarPlayInfo.CARPLAY_KEY_PLAY));
        mCarPlayInfo.mCarPlayHidKeyInfo = carPlayHidKeyInfo;
    }

}


