/** COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WifiParameter implements Parcelable {
    private static final String TORO_IP = "192.168.43.1";
    /** WiFi SSID */
    private String mSsid = "";
    /** IP Config */
    private String mIpConfig = TORO_IP;
    /** Wifi Mac Address */
    private String mMacAddr;
    /** Network Password */
    private String mPass;
    /** Byte count (Tx) */
    private int mTxByteCount;
    /** Byte count (Rx) */
    private int mRxByteCount;
    /** RSSI of each connected device */
    private List<WifiConnectedDevice> mWifiConnectedDevices = new ArrayList<>();

    @NonNull
    public String getApSSID() {
        return mSsid;
    }

    @NonNull
    public String getApPassphrase() {
        return mPass;
    }

    @NonNull
    public String getApIpAddr() {
        return mIpConfig;
    }

    @NonNull
    public String getApMacAddr() {
        return mMacAddr;
    }

    public int getApRxCount() {
        return mRxByteCount;
    }

    public int getApTxCount() {
        return mTxByteCount;
    }

    @NonNull
    public List<WifiConnectedDevice> getConnectedDevices() {
        return Collections.unmodifiableList(mWifiConnectedDevices);
    }

    public WifiParameter(
            @NonNull String ssid,
            @NonNull String pass,
            @NonNull String mac,
            int rx,
            int tx,
            @NonNull List<WifiConnectedDevice> devices) {
        this(ssid, pass, TORO_IP, mac, rx, tx, devices);
    }

    private WifiParameter(
            @NonNull String ssid,
            @NonNull String pass,
            @NonNull String ip,
            @NonNull String mac,
            int rx,
            int tx,
            @NonNull List<WifiConnectedDevice> devices) {
        mSsid = ssid;
        mPass = pass;
        mIpConfig = ip;
        mMacAddr = mac;
        mRxByteCount = rx;
        mTxByteCount = tx;
        mWifiConnectedDevices = Collections.unmodifiableList(devices);
    }

    public WifiParameter(@NonNull Parcel in) {
        mSsid = in.readString();
        mPass = in.readString();
        mIpConfig = in.readString();
        mMacAddr = in.readString();
        mRxByteCount = in.readInt();
        mTxByteCount = in.readInt();
        readDevice(mWifiConnectedDevices, in);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeString(getApSSID());
        parcel.writeString(getApPassphrase());
        parcel.writeString(getApIpAddr());
        parcel.writeString(getApMacAddr());
        parcel.writeInt(getApRxCount());
        parcel.writeInt(getApTxCount());
        writeDevice(mWifiConnectedDevices, parcel);
    }

    public static final Parcelable.Creator<WifiParameter> CREATOR =
            new Parcelable.Creator<WifiParameter>() {
                @Override
                @NonNull
                public WifiParameter createFromParcel(@NonNull Parcel parcel) {
                    return new WifiParameter(parcel);
                }

                @Override
                @NonNull
                public WifiParameter[] newArray(int size) {
                    return new WifiParameter[size];
                }
            };

    @Override
    @NonNull
    public String toString() {
        StringBuilder ret = new StringBuilder("WifiParam[");
        ret.append("id=")
                .append(getApSSID())
                .append(", ")
                .append("ip=")
                .append(getApIpAddr())
                .append(", ")
                .append("mac=")
                .append(getApMacAddr())
                .append(", ")
                .append("pas=")
                .append(getApPassphrase())
                .append(", ")
                .append("rx=")
                .append(getApRxCount())
                .append(", ")
                .append("tx=")
                .append(getApTxCount())
                .append(" ");
        for (WifiConnectedDevice device : mWifiConnectedDevices) {
            ret.append("[")
                    .append(device.getMacAddr())
                    .append(" ")
                    .append(device.getRSSI())
                    .append("] ");
        }
        return ret.toString().trim() + "]";
    }

    private void readDevice(@NonNull List<WifiConnectedDevice> list, @NonNull Parcel in) {
        int sz = in.readInt();
        list.clear();
        for (int i = 0; i < sz; i++) {
            list.add(new WifiConnectedDevice(in.readString(), in.readInt()));
        }
    }

    private void writeDevice(@NonNull List<WifiConnectedDevice> list, @NonNull Parcel out) {
        List<WifiConnectedDevice> toParcel = Collections.unmodifiableList(mWifiConnectedDevices);
        out.writeInt(list.size());
        for (WifiConnectedDevice dev : toParcel) {
            out.writeString(dev.getMacAddr());
            out.writeInt(dev.getRSSI());
        }
    }
}
