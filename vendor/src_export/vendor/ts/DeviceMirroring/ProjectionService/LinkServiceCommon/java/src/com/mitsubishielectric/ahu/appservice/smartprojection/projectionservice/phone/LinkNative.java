///////////////////////////////////////////////////////////////////////////////
/// @file    LinkNative.java
/// @brief   LinkService Native Method class.
/// @details LinkService Native method operation class.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-09
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -------------------------------------------------------------------------
/// DATE                           NAME                   DESCRIPTION
/// 2018-06-09                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

/**
 * LinkService Native Method class.
 */
public class LinkNative {

    /**
     * Load native so file.
     */
    static {
        System.loadLibrary("linkservicecommon_jni");
    }

    /**
     * LinkNative singleton object.
     */
    private static LinkNative mLinkNative;

    /**
     * LinkNative Constructor, Because it is a singleton, it is a private method.
     */
    private LinkNative() {
    }

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @return LinkNative
     */
    public static synchronized LinkNative getInstance() {
        if (mLinkNative == null) {
            mLinkNative = new LinkNative();
        }
        return mLinkNative;
    }

    /**
     * Switch the USB interface to Designated mode.
     *
     * @param name
     *         Usb name
     * @param mode
     *         usb mode
     *
     * @return Operation result
     */
    public native int switchUsbMode(String name, int mode);

    /**
     * Disconnect the device's Vbus to restore the connected device to Device mode.
     *
     * @param name
     *         Usb name
     *
     * @return Operation result
     */
    public native int resetUsbVbus(String name);
}
