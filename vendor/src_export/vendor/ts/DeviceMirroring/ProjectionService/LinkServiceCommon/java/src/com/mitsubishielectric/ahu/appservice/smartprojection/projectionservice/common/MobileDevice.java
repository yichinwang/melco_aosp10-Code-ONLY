///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    MobileDevice.java
/// @brief   The mobile device class.
/// @details Represent the mobile device that can be connected to.
/// @version 1.0
/// @author  Feng Zhou
/// @date    2019-01-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-01-12                  Feng Zhou                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;


import android.hardware.usb.UsbDevice;


/**
 * Mobile device class for user switch.
 */
public class MobileDevice {
    public int deviceId;
    public String name;
    public String btMacAddress;
    public String usbSerial;
    public UsbDevice usbDevice;
    public boolean isWirelessSupported;
    public boolean isWireSupported;

    @Override
    public boolean equals(Object obj) {
        if (obj != null && this.getClass() == obj.getClass()) {
            MobileDevice other = (MobileDevice)obj;
            if ((this.btMacAddress != null && this.btMacAddress.equals(other.btMacAddress))
                || (this.usbSerial != null && this.usbSerial.equals(other.usbSerial))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("Mobile Device{ ID: ").append(deviceId);
        sb.append(" Name: ").append(name);
        sb.append(" BT MAC: ").append(btMacAddress);
        sb.append(" USB Serial: ").append(usbSerial);
        sb.append(" UsbDevice: ").append(usbDevice);
        sb.append(" isWirelessSupported: ").append(isWirelessSupported);
        sb.append(" isWireSupported: ").append(isWireSupported);
        sb.append(" }");
        return sb.toString();
    }
}

