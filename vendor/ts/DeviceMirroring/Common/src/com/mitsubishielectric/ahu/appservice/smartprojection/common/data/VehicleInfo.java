///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    VehicleInfo.java
/// @brief   Car information.
/// @details Car information, Bluetooth address, Software version, hardware
///                   version, serial number, OEM Icon Path Information, Input
///                   device type.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-06-14                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

/**
 * Car information.
 *
 * @author wangxy
 */
public class VehicleInfo {

    /**
     * Input type : touch event.
     */
    public static final int INPUT_TYPE_TOUCH = 0;
    /**
     * Input type : key event.
     */
    public static final int INPUT_TYPE_HARD_KEY = 1;
    /**
     * Input type : microphone.
     */
    public static final int INPUT_TYPE_MAC = 3;

    /**
     * Bluetooth address.
     */
    private String mBluetoothMac;
    /**
     * Software version.
     */
    private String mSoftwareVer;
    /**
     * Hardware version.
     */
    private String mHardwareVer;
    /**
     * Serial number.
     */
    private String mSerial;
    /**
     * OEM Icon Path Information.
     */
    private String mOemIcon;
    /**
     * Input device type.
     */
    private int mInputType;

    /**
     * Set Bluetooth address.
     *
     * @param bluetoothMac
     *         Bluetooth address.
     */
    public void setBluetoothMac(String bluetoothMac) {
        mBluetoothMac = bluetoothMac;
    }

    /**
     * Get Bluetooth address.
     *
     * @return Bluetooth address.
     */
    public String getBluetoothMac() {
        return mBluetoothMac;
    }

    /**
     * Set Software version.
     *
     * @param softwareVer
     *         Software version.
     */
    public void setSoftwareVer(String softwareVer) {
        mSoftwareVer = softwareVer;
    }

    /**
     * Get Software version.
     *
     * @return Software version.
     */
    public String getSoftwareVer() {
        return mSoftwareVer;
    }

    /**
     * Set Hardware version.
     *
     * @param hardwareVer
     *         Hardware version.
     */
    public void setHardwareVer(String hardwareVer) {
        mHardwareVer = hardwareVer;
    }

    /**
     * Get Hardware version.
     *
     * @return Hardware version.
     */
    public String getHardwareVer() {
        return mHardwareVer;
    }

    /**
     * Set Serial number.
     *
     * @param serial
     *         Serial number.
     */
    public void setSerial(String serial) {
        mSerial = serial;
    }

    /**
     * Get Serial number.
     *
     * @return Serial number.
     */
    public String getSerial() {
        return mSerial;
    }

    /**
     * Set OEM Icon Path Information.
     *
     * @param oemIcon
     *         OEM Icon Path Information.
     */
    public void setOemIcon(String oemIcon) {
        mOemIcon = oemIcon;
    }

    /**
     * Get OEM Icon Path Information.
     *
     * @return OEM Icon Path Information.
     */
    public String getOemIcon() {
        return mOemIcon;
    }

    /**
     * Set Input device type.
     *
     * @param inputType
     *         Input device type.
     */
    public void setmInputType(int inputType) {
        mInputType = inputType;
    }

    /**
     * Get Input device type.
     *
     * @return Input device type.
     */
    public int getmInputType() {
        return mInputType;
    }

    @Override
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("mBluetoothMac : ").append(mBluetoothMac)
                .append(" mSoftwareVer : ").append(mSoftwareVer)
                .append(" mHardwareVer : ").append(mHardwareVer)
                .append(" mSerial : ").append(mSerial)
                .append(" mOemIcon : ").append(mOemIcon)
                .append(" mInputType : ").append(mInputType);
        return sb.toString();
    }
}
