/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;

/** Implementation of BluetoothOobInfo.aidl */
public class BluetoothOobInfo implements Parcelable {
    /** Device name */
    private String mName;

    /** Device MAC */
    private String mMacAddress;

    /** Device class */
    private int mDeviceClass;

    private static final LogCMS mLog = new LogCMS(BluetoothOobInfo.class.getSimpleName());

    public BluetoothOobInfo(@NonNull String name, @NonNull String mac, int deviceClass) {
        mLog.d(
                "call BluetoothOobInfo(name="
                        + name
                        + ",mac="
                        + mac
                        + ",deviceClass="
                        + deviceClass
                        + ")");
        mName = name;
        mMacAddress = mac;
        mDeviceClass = deviceClass;
    }

    private BluetoothOobInfo(@NonNull Parcel in) {
        this(in.readString(), in.readString(), in.readInt());
        mLog.d("call BluetoothOobInfo(in=" + in + ")");
    }

    /**
     * Get device name
     *
     * @return <code>String</code>
     */
    @NonNull
    public String getName() {
        mLog.d("call getName()");
        mLog.d("return getName(mName" + mName + ")");
        return mName;
    }

    /**
     * Get device mac address
     *
     * @return <code>String</code>
     */
    @NonNull
    public String getMacAddress() {
        mLog.d("call getMacAddress()");
        mLog.d("return getMacAddress(mMacAddress=" + mMacAddress + ")");
        return mMacAddress;
    }

    /**
     * Get device class
     *
     * @return <code>int</code> value of device class
     */
    public int getDeviceClass() {
        mLog.d("call getDeviceClass()");
        mLog.d("return getDeviceClass(mDeviceClass=" + mDeviceClass + ")");
        return mDeviceClass;
    }

    /** @see {@link Parcelable#describeContents()} */
    @Override
    public int describeContents() {
        mLog.d("call describeContents()");
        mLog.d("return describeContents(" + 0 + ")");
        return 0;
    }

    /** @see {@link Parcelable#writeToParcel(Parcel, int)} */
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        mLog.d("call writeToParcel(dest=" + dest + ",flags=" + flags + ")");
        dest.writeString(getName());
        dest.writeString(getMacAddress());
        dest.writeInt(getDeviceClass());
    }

    public static final Parcelable.Creator<BluetoothOobInfo> CREATOR =
            new Parcelable.Creator<BluetoothOobInfo>() {
                @NonNull
                public BluetoothOobInfo createFromParcel(@NonNull Parcel in) {
                    mLog.d("CREATOR call createFromParcel(in=" + in + ")");
                    BluetoothOobInfo bluetoothOobInfo = new BluetoothOobInfo(in);
                    mLog.d(
                            "CREATOR return createFromParcel("
                                    + "bluetoothOobInfo="
                                    + bluetoothOobInfo
                                    + ")");
                    return bluetoothOobInfo;
                }

                @NonNull
                public BluetoothOobInfo[] newArray(int size) {
                    mLog.d("CREATOR call newArray(size=" + size + ")");
                    BluetoothOobInfo[] bluetoothOobInfoArr = new BluetoothOobInfo[size];
                    mLog.d(
                            "CREATOR return newArray(bluetoothOobInfoArr="
                                    + bluetoothOobInfoArr
                                    + ")");
                    return bluetoothOobInfoArr;
                }
            };
}
