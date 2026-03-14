///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodDevice.java
/// @brief   The device data
/// @details The device data for IpodIapService,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-21
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-21                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.hardware.usb.UsbDevice;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * The device data for iPodService.
 */
public class IpodDevice implements Parcelable {

    /**
     * The UsbDevice is provided by Android system .
     */
    private UsbDevice mUsbDevice;

    // port no of old version
    private UsbPort mUsbPort;

    private int mPortNo;

    public IpodDevice(){
    }

    public IpodDevice(UsbDevice usbDevice, UsbPort usbPort) {
        this.mUsbDevice = usbDevice;
        this.mUsbPort = usbPort;
    }


    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    public void setUsbDevice(UsbDevice usbDevice) {
        this.mUsbDevice = usbDevice;
    }

    public UsbPort getUsbPort() {
        return mUsbPort;
    }

    public void setUsbPort(UsbPort usbPort) {
        mUsbPort = usbPort;
    }

    public int getPortNo() {
        return mPortNo;
    }

    public void setPortNo(int portNo) {
        mPortNo = portNo;
    }


    protected IpodDevice(Parcel in) {
        mUsbDevice = in.readParcelable(UsbDevice.class.getClassLoader());
        mUsbPort = (UsbPort) in.readSerializable();
        mPortNo = in.readInt();
    }

    public static final Creator<IpodDevice> CREATOR = new Creator<IpodDevice>() {
        @Override
        public IpodDevice createFromParcel(Parcel in) {
            return new IpodDevice(in);
        }

        @Override
        public IpodDevice[] newArray(int size) {
            return new IpodDevice[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeParcelable(mUsbDevice, i);
        parcel.writeSerializable(mUsbPort);
        parcel.writeInt(mPortNo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        IpodDevice ipodDevice = (IpodDevice) o;
        return Objects.equals(mUsbDevice.getSerialNumber(),
                ipodDevice.mUsbDevice.getSerialNumber());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
    /**
     * iPod USB port.
     */
    public enum UsbPort {
        /**
         * Usb0.
         */
        USB0(0),
        /**
         * Usb1.
         */
        USB1(1);

        private int mVal = -1;

        private UsbPort(int val) {
            mVal = val;
        }

        /**
         * get int Value.
         *
         * @return mVal enum number.
         */
        public int getVal() {
            return mVal;
        }

    }
}
