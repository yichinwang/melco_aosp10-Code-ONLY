/**
 * @file        UsbDetails.java
 * @brief       This class is for storing USB details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

/**
 * @brief This class is for storing USB details.
 */
public class UsbDetails {

    /**
     * Member variable for keeping the Usb serial number.
     */
    private String mUsbSerialNo;
    /**
     * Member variable for keeping the Usb name.
     */
    private String mUsbName;
    /**
     * Member variable for keeping the usb root path.
     */
    private String mUsbRootPath;

    /**
     * @brief Constructor for UsbDetails,initializing values to member variables are done from here.
     * @param serialNo :    USB serial number
     * @param deviceName :  USB name
     * @param usbRootPath : USB root path
     */
    public UsbDetails(String serialNo, String deviceName, String usbRootPath) {
        mUsbSerialNo = serialNo;
        mUsbName = deviceName;
        mUsbRootPath = usbRootPath;
    }

    /**
     * @brief Function for get USB ID
     * @return String : ID
     */
    public String getUsbId() {
        return mUsbSerialNo;
    }

    /**
     * @brief Function for get USB Name
     * @return String : USB name
     */
    public String getUsbName() {
        return mUsbName;
    }

    /**
     * @brief Function for get USB root Pat
     * @return String : USB root path
     */
    public String getUsbRootPath() {
        return mUsbRootPath;
    }
}
