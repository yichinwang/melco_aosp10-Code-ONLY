///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkDevice.java
/// @brief   The device data
/// @details The device data for LinkService,CarPlay and Android Auto.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;


/**
 * The device data for LinkService and CarPlay and Android Auto.
 */
public class DeviceMirrorDevice implements Parcelable {

    private static final String TAG = "DeviceMirrorDevice";

    /**
     * The mode of connection ,refer to LinkConst.LinkMode.
     */
    private int mCurrentMode;
    /**
     * The status of connection,refer to LinkConst.LinkStatus.
     */
    private int mStatus;
    /**
     * The UsbDevice is provided by Android system .
     */
    private UsbDevice mUsbDevice;
    /**
     * The type of connection,refer to LinkConst.LinkType.
     */
    private int mLinkType;
    /**
     * The BluetoothDevice is provided by android system .
     */
    private BluetoothDevice mBluetoothDevice;
    /**
     * The device id is from ConnectionManager.
     */
    private int mDeviceId;
    /**
     * The mode of connection ,refer to LinkConst.LinkMode.
     */
    private int mSupportMode;
    /**
     * Refer to DeviceMirrorConst.ConnMode .
     */
    private int mConnMode = DeviceMirrorConst.ConnMode.MODE_DEFAULT_CONN.ordinal();
    /**
     * Device Handler of iPod or CarPlay.
     */
    private int mDeviceHandle = -1 ;
    /**
     * The error code of connect status.
     */
    private int mErrorcode = -1 ;
    /**
     * The battery volume of connect device.
     */
    private int mBatteryVol = -1 ;
    /**
     * The port number of connect device.
     */
    private int mPortNo = -1;

    /**
     * The construction method of LinkDevice.
     */
    public DeviceMirrorDevice() {

    }

    /**
     * The construct method .
     *
     * @param in Parcel object .
     */
    public DeviceMirrorDevice(Parcel in) {
        mCurrentMode = in.readInt();
        mStatus = in.readInt();
        mUsbDevice = in.readParcelable(UsbDevice.class.getClassLoader());
        mLinkType = in.readInt();
        mBluetoothDevice = in.readParcelable(BluetoothDevice.class.getClassLoader());
        mDeviceId = in.readInt();
        mSupportMode = in.readInt();
        mConnMode = in.readInt();
        mDeviceHandle = in.readInt();
        mErrorcode = in.readInt();
        mBatteryVol = in.readInt();
        mPortNo = in.readInt();
    }


    @Override
    public int describeContents() {
        return 0;
    }


    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mCurrentMode);
        dest.writeInt(mStatus);
        dest.writeParcelable(mUsbDevice, flags);
        dest.writeInt(mLinkType);
        dest.writeParcelable(mBluetoothDevice, flags);
        dest.writeInt(mDeviceId);
        dest.writeInt(mSupportMode);
        dest.writeInt(mConnMode);
        dest.writeInt(mDeviceHandle);
        dest.writeInt(mErrorcode);
        dest.writeInt(mBatteryVol);
        dest.writeInt(mPortNo);
    }


    public static final Parcelable.Creator<DeviceMirrorDevice> CREATOR = new
            Creator<DeviceMirrorDevice>() {
        @Override
        public DeviceMirrorDevice createFromParcel(Parcel source) {
            DeviceMirrorDevice linkDevice = new DeviceMirrorDevice(source);
            return linkDevice;
        }

        @Override
        public DeviceMirrorDevice[] newArray(int size) {
            return new DeviceMirrorDevice[size];
        }
    };


    /**
     * Whether is wire connection.
     *
     * @return true: wire connection,false:wireless connection.
     */
    public boolean isWireLink() {
        return mLinkType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal();
    }

    /**
     * Whether is wire connection.
     *
     * @param linkType The type of connection ,wire and wireless.
     * @return true: wire connection,false:wireless connection.
     */
    public boolean isWireLink(int linkType) {
        return linkType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                .ordinal();
    }

    /**
     * Whether is wireless connection.
     *
     * @return true: wireless connection,false:wire connection.
     */
    public boolean isWireLessLink() {
        return mLinkType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS
                .ordinal();
    }


    /**
     * Whether is wireless connection.
     *
     * @param linkType The type of connection ,wire and wireless.
     * @return true: wireless connection,false:wire connection.
     */
    public boolean isWireLessLink(int linkType) {
        return linkType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal();
    }

    /**
     * Whether is Android Auto projection.
     *
     * @return true:Android Auto ,false:not Android Auto.
     */
    public boolean isAapMode() {
        return mCurrentMode == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber();
    }

    /**
     * Whether is CarPlay projection.
     *
     * @return true:CarPlay ,false:notCarPlay.
     */
    public boolean isCarPlayMode() {
        return mCurrentMode == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber();
    }

    /**
     * Whether is CarLife projection.
     *
     * @return true:CarLife ,false:not CarLife.
     */
    public boolean isCarLifeMode() {
        return mCurrentMode == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber();
    }

    /**
     * Return whether auto connect.
     *
     * @return true:auto connect.
     */
    public boolean isAutoConnect() {
        return (mConnMode == DeviceMirrorConst.ConnMode.MODE_AUTO_CONN.ordinal());
    }

    public int getCurrentMode() {
        return mCurrentMode;
    }

    public void setCurrentMode(int currentMode) {
        this.mCurrentMode = currentMode;
    }

    public int getStatus() {
        return mStatus;
    }

    public void setStatus(int status) {
        this.mStatus = status;
    }

    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    public void setUsbDevice(UsbDevice usbDevice) {
        this.mUsbDevice = usbDevice;
    }

    public int getLinkType() {
        return mLinkType;
    }

    public void setLinkType(int linkType) {
        this.mLinkType = linkType;
    }

    public BluetoothDevice getBluetoothDevice() {
        return mBluetoothDevice;
    }

    public void setBluetoothDevice(BluetoothDevice bluetoothDevice) {
        this.mBluetoothDevice = bluetoothDevice;
    }

    public void setDeviceId(int deviceId) {
        this.mDeviceId = deviceId;
    }

    public int getDeviceId() {
        return mDeviceId;
    }

    public int getSupportMode() {
        return mSupportMode;
    }

    public void setSupportMode(int supportMode) {
        this.mSupportMode = supportMode;
    }

    public int getConnMode() {
        return mConnMode;
    }

    public void setConnMode(int connMode) {
        this.mConnMode = connMode;
    }


    public int getDeviceHandle() {
        return mDeviceHandle;
    }

    public void setDeviceHandle(int deviceHandle) {
        this.mDeviceHandle = deviceHandle;
    }

    public int getErrorCode() {
        return mErrorcode;
    }

    public void setErrorCode(int errorCode) {
        this.mErrorcode = errorCode;
    }

    public int getBatteryVol() {
        return mBatteryVol;
    }

    public void setBatteryVol(int batteryVol) {
        this.mBatteryVol = batteryVol;
    }

    public int getPortNo() {
        return mPortNo;
    }

    public void setPortNo(int portNo) {
        mPortNo = portNo;
    }

    @Override
    public boolean equals(Object o) {
        if (o != null) {
            if (this.getClass() == o.getClass()) {
                DeviceMirrorDevice deviceMirrorDevice = (DeviceMirrorDevice) o;
                if (mLinkType != deviceMirrorDevice.getLinkType()
                        || mCurrentMode != deviceMirrorDevice.getCurrentMode()) {
                    return false;
                }
                if (mUsbDevice != null) {
                    String sourceSerialNumber = "";
                    sourceSerialNumber = mUsbDevice.getSerialNumber();
                    UsbDevice usbDevice = deviceMirrorDevice.getUsbDevice();
                    String targetSerialNumber = "";
                    if (usbDevice != null) {
                        targetSerialNumber = usbDevice.getSerialNumber();
                    }
                    LogUtil.info(TAG, "sourceSerialNumber:" + sourceSerialNumber + " "
                            + "targetSerialNumber:" + targetSerialNumber);
                    if (!TextUtils.isEmpty(sourceSerialNumber)
                            && sourceSerialNumber.equals(targetSerialNumber)) {
                        return true;
                    }
                }
                if (mBluetoothDevice != null) {
                    String sourceBtMac = "";
                    sourceBtMac = mBluetoothDevice.getAddress();
                    BluetoothDevice bluetoothDevice = deviceMirrorDevice.getBluetoothDevice();
                    String targetBtMac = "";
                    if (bluetoothDevice != null) {
                        targetBtMac = bluetoothDevice.getAddress();
                    }
                    LogUtil.info(TAG, "sourceBtMac:" + sourceBtMac + " " + "targetBtMac:"
                            + targetBtMac);
                    if (!TextUtils.isEmpty(sourceBtMac) && sourceBtMac.equals(targetBtMac)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        if (mUsbDevice != null
            && mUsbDevice.getSerialNumber() != null
            && mLinkType == DeviceMirrorConst.DeviceMirrorType
            .DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
            return mUsbDevice.getSerialNumber().hashCode();
        } else if (mBluetoothDevice != null
            && mBluetoothDevice.getAddress() != null
            && mLinkType == DeviceMirrorConst.DeviceMirrorType
            .DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
            return mBluetoothDevice.getAddress().hashCode();
        } else {
            LogUtil.error(TAG, "Invalid mirror device: " + this.toString());
            return -1;
        }
    }

    /**
     * The method of copy DeviceMirrorDevice.
     *
     * @param mirrorDevice The DeviceMirrorDevice object.
     */
    public void copy(DeviceMirrorDevice mirrorDevice) {
        if (mirrorDevice != null) {
            mCurrentMode = mirrorDevice.getCurrentMode();
            mStatus = mirrorDevice.getStatus();
            mLinkType = mirrorDevice.getLinkType();
            mUsbDevice = mirrorDevice.getUsbDevice();
            mBluetoothDevice = mirrorDevice.getBluetoothDevice();
            mDeviceId = mirrorDevice.getDeviceId();
            mSupportMode = mirrorDevice.getSupportMode();
            mConnMode = mirrorDevice.getConnMode();
            mDeviceHandle = mirrorDevice.getDeviceHandle();
            mErrorcode = mirrorDevice.getErrorCode();
            mBatteryVol = mirrorDevice.getBatteryVol();
            mPortNo = mirrorDevice.getPortNo();
        }
    }

    @Override
    public String toString() {

        StringBuffer sb = new StringBuffer();
        sb.append("Device(")
                .append(mCurrentMode).append(" ")
                .append(mStatus).append(" ")
                .append(mLinkType).append(" ")
                .append(mDeviceId).append(" ")
                .append(mErrorcode).append(" ");
        if (mUsbDevice != null) {
            sb.append(mUsbDevice.getDeviceName()).append(" ");
            sb.append(mUsbDevice.getSerialNumber()).append(" ");
        }
        sb.append(getBluetoothDevice()).append(" ");
        sb.append(getPortNo());
        sb.append(")");
        return sb.toString();
    }
}
