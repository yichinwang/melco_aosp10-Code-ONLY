/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayInfo.java
/// @brief    CarPlayInfo.
/// @details  CarPlayInfo.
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

import android.os.Parcel;
import android.os.Parcelable;

/**
 * AccessoryInfo module of CarPlay.
 */

public class CarPlayInfo {

    public static final int CARPLAY_TRISTATE_INVALID = -1;
    public static final int CARPLAY_TRISTATE_FALSE = 0;
    public static final int CARPLAY_TRISTATE_TRUE = 1;


    public static final int CARPLAY_SPEECH_INVALID = -1;
    public static final int CARPLAY_SPEECH_NONE = 0;
    public static final int CARPLAY_SPEECH_SPEAKING = 1;
    public static final int CARPLAY_SPEECH_RECOGNIZING = 2;

    public static final int CARPLAY_KEY_HOME = 1;
    public static final int CARPLAY_KEY_PLAY = 2;
    public static final int CARPLAY_KEY_PAUSE = 3;
    public static final int CARPLAY_KEY_PLAYPAUSE = 4;
    public static final int CARPLAY_KEY_NEXTTRACK = 5;
    public static final int CARPLAY_KEY_PREVTRACK = 6;

    public static final int CARPLAY_OEMICON_104_SIZE = 104;

    /**
     * Construct of the class.
     */
    public CarPlayInfo() {
    }

    /*
     * This information may include parameters for all or at-least one CarPlay interface layer
     * (MFI, Audio, Screen and Device)
     */
    public String mPlatformInfo;

    /*
     * This is the INI configuration file path.
     */
    public String mConfigFile;

    /*
     * This is the array of MAC address strings for the Bluetooth modules in the accessory.
     */
    public String mBluetoothId;

    /*
     * This is the accessory name.
     */
    public String mName;

    /*
     * This the model name of the accessory.
     */
    public String mModel;

    /*
     * This is the firmware revision of the accessory.
     */
    public String mFwRevision;

    /*
     * This is the hardware revision of the accessory.
     */
    public String mHwRevision;

    /*
     * This is the name of the accessory manufacturer.
     */
    public String mManufacturer;

    /*
     * This is the Serial number of the accessory.
     */
    public String mSerial;

    /*
     * This is unique MAC address of the accessory.
     */
    public String mUniqueId;

    public CarPlayOemIconInfo mCarPlayOemIconInfo;


    public static class CarPlayOemIconInfo {

        public CarPlayOemIconInfo() {
        }

        /*
         * Icon height in pixels (Valid values: 104, 120, 180, 256).
         */
        public short mHeightPixel;

        /*
         * Icon width in pixels (Valid values: 104, 120, 180, 256).
         */
        public short mWidthPixel;

        /*
         * Indicates if the icon is full-bleed.
         */
        public boolean mPreRendered;

        /*
         * Aboslute icon file path on the system.
         */
        public String mFilePath;
    }


    /*
     * This is the label shown underneath the oemIcon.
     */
    public String mOemIconLabel;

    /*
     * This is a flag to indicate whether or not the oemIcon is visible on the home screen.
     */
    public boolean mOemIconEnabled;

    /*
     * This is the operating system information including name, version, and architecture.
     */
    public String mOsInfo;

    /*
     * This is to indicate whether or not the vehicle is right hand drive.
     */
    public boolean mRightHandMode = false;

    /*
     * This is the platform specific network interface on which CarPlay should run.
     */
    public boolean mInterfaceName;

    /*
     * This is the accessory settings picture file path.
     */
    public boolean mSettingsIconPath;

    public CarPlayScreenInfo mCarPlayScreenInfo;

    public static class CarPlayScreenInfo {

        public CarPlayScreenInfo() {
        }

        public static final int CARPLAY_INPUT_INVALID = 0;
        public static final int CARPLAY_INPUT_TOUCHSCREEN = 1;
        public static final int CARPLAY_INPUT_KNOB = 2;
        public static final int CARPLAY_INPUT_PLAYKEYS = 3;
        public static final int CARPLAY_INPUT_TELKEYS = 4;
        public static final int CARPLAY_INPUT_GENERIC = 5;
        public static final int CARPLAY_INPUT_TOUCHPAD = 6;

        /*
         * UUID: to uniquely identify the screen.
         */
        public String mUnid;

        /*
         * Screen height in pixels (Valid values: 480, 540).
         */
        public short mHeightPixel;

        /*
         * Screen width in pixels (Valid values: 800, 960).
         */
        public short mWidthPixel;

        /*
         * Screen height in millimeters. Must be non-zero.
         */
        public short mHeightPhysical;

        /*
         * Screen width in millimeters. Must be non-zero.
         */
        public short mWidthPhysical;

        /*
         * Maximum frames per second which screen supports (Valid values: 30, 60).
         */
        public char mFramesPerSec;

        /*
         * Primary input device to be used for navigating the user interface.
         */
        public char mInputDevice;
    }

    /*
     * This is bit field with the limited UI elements supported.
     */
    public int mLimitedUielements;

    /*
     * List of BCP-47 language code strings for languages supported by the accessory.
     */
    public String[] mHidLanguages;

    /*
     * Valid input types supported by the Accessory.
     */
    public int mInputMask;

    public CarPlayHidTouchInfo mCarPlayHidTouchInfo;

    public static class CarPlayHidTouchInfo {

        public CarPlayHidTouchInfo() {
        }

        /*
         * UUID: to uniquely identify the HID device.
         */
        public String mUnid;

        /*
         * HID: countryCode.
         */
        public short mCountryCode;

        /*
         * HID: vendorId.
         */
        public short mVendorId;

        /*
         * HID: productId.
         */
        public short mProductId;

        /*
         * Low fidelity touch.
         */
        public boolean mLowFidelity;

        /*
         * Multi/Single touch.
         */
        public boolean mMultiTouch;

        /*
         * Touchscreen width: logical minimum, Default 0.
         */
        public short mLogicalMinX;

        /*
         * Touchscreen width: logical maximum, Default 0x7FFF.
         */
        public short mLogicalMaxX;

        /*
         * Touchscreen height: logical minimum, Default 0.
         */
        public short mLogicalMinY;

        /*
         * Touchscreen height: logical maximum, Default 0x7FFF.
         */
        public short mLogicalMaxY;
    }


    public CarPlayHidKeyInfo mCarPlayHidKeyInfo;

    public static class CarPlayHidKeyInfo {

        public CarPlayHidKeyInfo() {
        }

        /*
         * UUID: to uniquely identify the HID device.
         */
        public String mUnid;

        /*
         * HID: countryCode.
         */
        public short mCountryCode;

        /*
         * HID: vendorId.
         */
        public short mVendorId;

        /*
         * HID: productId.
         */
        public short mProductId;

        /*
         * Key mask. Valid keys in the accessory.
         */
        public short mKeyMask;
    }


    /**
     * Implement the Parcelable interface.
     */
    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel dest, int flags) {
    }
}


