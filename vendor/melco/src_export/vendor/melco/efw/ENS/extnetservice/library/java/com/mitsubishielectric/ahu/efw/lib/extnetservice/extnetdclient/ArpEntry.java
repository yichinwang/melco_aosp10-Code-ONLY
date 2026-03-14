/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public class ArpEntry implements Parcelable {

    private String mIp;
    private String mMac;
    private String mDev;

    /** Default constructor, initializes all object fields to null */
    public ArpEntry() {}

    /**
     * Constructor, initializes all object fields
     *
     * @param ipAddress IP address
     * @param macAddress MAC address
     * @param device network interface
     */
    public ArpEntry(String ipAddress, String macAddress, String device) {
        mIp = ipAddress;
        mMac = macAddress;
        mDev = device;
    }

    /**
     * IP address getter
     *
     * @return IP address
     */
    public String getIp() {
        return mIp;
    }

    /**
     * IP address setter
     *
     * @param ip IP address
     */
    public void setIp(String ip) {
        mIp = ip;
    }

    /**
     * MAC address getter
     *
     * @return MAC addresss
     */
    public String getMac() {
        return mMac;
    }

    /**
     * MAC address setter
     *
     * @param mac address
     */
    public void setMac(String mac) {
        mMac = mac;
    }

    /**
     * Interface device getter
     *
     * @return device (network interface)
     */
    public String getDev() {
        return mDev;
    }

    /**
     * Interface device setter
     *
     * @param dev network interface
     */
    public void setDev(String dev) {
        mDev = dev;
    }

    /**
     * Simple object correctness check for ADD command
     *
     * @return true if all object fields aren't empty, otherwise - false
     */
    public boolean validate() {
        return !TextUtils.isEmpty(mIp) && !TextUtils.isEmpty(mMac) && !TextUtils.isEmpty(mDev);
    }

    /**
     * Serializes command in order to pass it to extnetd via socket
     *
     * @param add true for ADD command, false for DELETE command
     * @return serialized command representation
     */
    public String toCommand(boolean add) {
        StringBuilder result = new StringBuilder();
        if (validate()) {
            result.append(ToolId.TOOL_IP)
                    .append(" neigh ")
                    .append(add ? "replace " : "del ")
                    .append(mIp)
                    .append(" lladdr ")
                    .append(mMac)
                    .append(" dev ")
                    .append(mDev)
                    .append(" nud permanent");
        }
        return result.toString();
    }

    public String toString() {
        return "IP: " + mIp + " MAC: " + mMac + " Device: " + mDev;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mIp);
        dest.writeString(mMac);
        dest.writeString(mDev);
    }

    private ArpEntry(Parcel in) {
        mIp = in.readString();
        mMac = in.readString();
        mDev = in.readString();
    }

    public static final Parcelable.Creator<ArpEntry> CREATOR =
            new Parcelable.Creator<ArpEntry>() {
                public ArpEntry createFromParcel(Parcel in) {
                    return new ArpEntry(in);
                }

                public ArpEntry[] newArray(int size) {
                    return new ArpEntry[size];
                }
            };
}
