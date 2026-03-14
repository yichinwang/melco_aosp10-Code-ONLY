///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DbDeviceInfo.java
/// @brief   The device db data class.
/// @details The device db data class.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-14                 bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.database;


import android.content.ContentValues;
import android.hardware.usb.UsbDevice;
import android.os.Parcel;
import android.os.Parcelable;

import java.io.InputStream;

/**
 * The device db data class.
 */

public class DbDeviceInfo {

    /**
     * Table name of device .
     */
    public static final String TABLE_NAME = "DB_DEVICE_INFO";

    /**
     * The colum name of primary key.
     */
    public static final String COLUMN_USB_DEVICE_UUID = "USB_DEVICE_UUID";
    /**
     * The colum name of usb device name.
     */
    public static final String COLUMN_USB_DEVICE_MODE = "USB_DEVICE_MODE";
    /**
     * The colum name of usb device status.
     */
    public static final String COLUMN_USB_DEVICE_STATUS = "USB_DEVICE_STATUS";
    /**
     * The colum name of usb device linktype.
     */
    public static final String COLUMN_USB_DEVICE_LINKTYPE = "USB_DEVICE_LINKTYPE";
    /**
     * The colum name of usb device name.
     */
    public static final String COLUMN_USB_DEVICE_NAME = "USB_DEVICE_NAME";
    /**
     * The colum name of usb device manfacturer name.
     */
    public static final String COLUMN_USB_DEVICE_MANFACTURER_NAME = "USB_DEVICE_MANFACTURER_NAME";
    /**
     * The colum name of usb device product name.
     */
    public static final String COLUMN_USB_DEVICE_PRODUCT_NAME = "USB_DEVICE_PRODUCT_NAME";
    /**
     * The colum name of usb device version.
     */
    public static final String COLUMN_USB_DEVICE_VERSION = "USB_DEVICE_VERSION";
    /**
     * The colum name of usb device serial name.
     */
    public static final String COLUMN_USB_DEVICE_SERIAL_NUMBER = "USB_DEVICE_SERIAL_NUMBER";
    /**
     * The colum name of usb device vendor id.
     */
    public static final String COLUMN_USB_DEVICE_VENDOR_ID = "USB_DEVICE_VENDOR_ID";
    /*
     * The colum name of usb device product id.
     */
    public static final String COLUMN_USB_DEVICE_PRODUCT_ID = "USB_DEVICE_PRODUCT_ID";
    /**
     * The colum name of bluetooth address.
     */
    public static final String COLUMN_BT_ADDRESS = "BT_DEVICE_ADDRESS";
    /**
     * The colum name of usb device.
     */
    public static final String COLUMN_USB_DEVICE = "USB_DEVICE";

    /**
     * The primary key.
     */
    private String mUuid;
    /**
     * The mode of connection ,refer to LinkConst.LinkMode.
     */
    private int mMode;
    /**
     * The status of connection,refer to LinkConst.LinkStatus.
     */
    private int mStatus;
    /**
     * The type of connection,refer to LinkConst.LinkType.
     */
    private int mLinkType;

    /**
     * Usb device name.
     */
    private String mDeviceName;
    /**
     * Usb device manufacturer name.
     */
    private String mManufacturerName;
    /**
     * Usb device product name.
     */
    private String mProductName;
    /**
     * Usb device version.
     */
    private String mVersion;
    /**
     * Usb device serial number.
     */
    private String mSerialNumber;
    /**
     * Usb device vendor id.
     */
    private int mVendorId;
    /**
     * Usb device product id.
     */
    private int mProductId;
    /**
     * Bluetooth address.
     */
    private String mBtAddress;

    /**
     * Usb device.
     */
    private UsbDevice mUsbDevice;


    private byte[] parcelableToByte(Parcelable parcelable) {
        Parcel parcel = Parcel.obtain();
        parcelable.writeToParcel(parcel, 0);
        byte[] bytes = parcel.marshall();
        parcel.recycle();
        return bytes;
    }

    /**
     * Convert Byte[] to Parcelable object.
     *
     * @param bytes   byte[] object.
     * @param creator Parcelable.Creator object.
     * @return UsbDevice object.
     */
    public UsbDevice byteToParcelable(byte[] bytes, Parcelable.Creator<UsbDevice> creator) {
        Parcel parcel = Parcel.obtain();
        parcel.unmarshall(bytes, 0, bytes.length);
        parcel.setDataPosition(0); // this is extremely important!
        UsbDevice retUsbDevice = creator.createFromParcel(parcel);
        parcel.recycle();
        return retUsbDevice;
    }

    /**
     * Retruns ContentValues device data.
     *
     * @return ContentValues device data.
     */
    public ContentValues getDeviceData() {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USB_DEVICE_UUID, mUuid);
        values.put(COLUMN_USB_DEVICE_MODE, mMode);
        values.put(COLUMN_USB_DEVICE_STATUS, mStatus);
        values.put(COLUMN_USB_DEVICE_LINKTYPE, mLinkType);
        values.put(COLUMN_USB_DEVICE_NAME, mDeviceName);
        values.put(COLUMN_USB_DEVICE_MANFACTURER_NAME, mManufacturerName);
        values.put(COLUMN_USB_DEVICE_PRODUCT_NAME, mProductName);
        values.put(COLUMN_USB_DEVICE_VERSION, mVersion);
        values.put(COLUMN_USB_DEVICE_SERIAL_NUMBER, mSerialNumber);
        values.put(COLUMN_USB_DEVICE_VENDOR_ID, mVendorId);
        values.put(COLUMN_USB_DEVICE_PRODUCT_ID, mProductId);
        values.put(COLUMN_BT_ADDRESS, mBtAddress);
        values.put(COLUMN_USB_DEVICE, parcelableToByte(mUsbDevice));
        return values;
    }

    public String getUuid() {
        return mUuid;
    }

    public void setUuid(String uuid) {
        this.mUuid = uuid;
    }

    public int getMode() {
        return mMode;
    }

    public void setMode(int mode) {
        this.mMode = mode;
    }

    public int getStatus() {
        return mStatus;
    }

    public void setStatus(int status) {
        this.mStatus = status;
    }

    public int getLinkType() {
        return mLinkType;
    }

    public void setLinkType(int linkType) {
        this.mLinkType = linkType;
    }

    public String getDeviceName() {
        return mDeviceName;
    }

    public void setDeviceName(String deviceName) {
        this.mDeviceName = deviceName;
    }

    public String getManufacturerName() {
        return mManufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.mManufacturerName = manufacturerName;
    }

    public String getProductName() {
        return mProductName;
    }

    public void setProductName(String productName) {
        this.mProductName = productName;
    }

    public String getVersion() {
        return mVersion;
    }

    public void setVersion(String version) {
        this.mVersion = version;
    }

    public String getSerialNumber() {
        return mSerialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.mSerialNumber = serialNumber;
    }

    public int getVendorId() {
        return mVendorId;
    }

    public void setVendorId(int vendorId) {
        this.mVendorId = vendorId;
    }

    public int getProductId() {
        return mProductId;
    }

    public void setProductId(int productId) {
        this.mProductId = productId;
    }

    public String getBtAddress() {
        return mBtAddress;
    }

    public void setBtAddress(String btAddress) {
        this.mBtAddress = btAddress;
    }

    public Parcelable getUsbDevice() {
        return mUsbDevice;
    }

    public void setUsbDevice(UsbDevice usbDevice) {
        this.mUsbDevice = usbDevice;
    }
}
