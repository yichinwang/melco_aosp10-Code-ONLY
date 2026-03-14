/**
 * @file        MediaIpod.java
 * @brief       Aidl for Ipod device details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.lib.ipodserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class for holding Ipod device details.
 */
public class MediaIpodDevice implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<MediaIpodDevice> CREATOR = new Creator<MediaIpodDevice>() {

        @Override
        public MediaIpodDevice createFromParcel(Parcel in) {
            return new MediaIpodDevice(in);
        }

        @Override
        public MediaIpodDevice[] newArray(int size) {
            return new MediaIpodDevice[size];
        }
    };

    /**
     * Member variable for keeping the iPod serial number.
     */
    private String mIpodSerialNo;

    /**
     * Member variable for keeping the iPod name.
     */
    private String mIpodName;

    /**
     * Member variable for keeping the iPod port.
     */
    private int mIpodPort;

    /**
     * Member variable for keeping the iPod device Id.
     */
    private int mIpodDeviceId;

    /**
     * Member variable for keeping the iPod device Id.
     */
    private int mConnectionStatus;

    /**
     * @brief Constructor for IpodDetails,initializing member variables are done from here.
     * @param serialNo : serial no
     * @param deviceName : device name
     * @param port : port
     * @param deviceId : device id
     */
    public MediaIpodDevice(String serialNo, String deviceName, int port, int deviceId) {
        mIpodSerialNo = serialNo;
        mIpodName = deviceName;
        mIpodPort = port;
        mIpodDeviceId = deviceId;
    }

    /**
     * @brief Constructor
     */
    public MediaIpodDevice() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public MediaIpodDevice(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.entryLog();
        dest.writeString(mIpodSerialNo);
        dest.writeString(mIpodName);
        dest.writeInt(mIpodPort);
        dest.writeInt(mIpodDeviceId);
        dest.writeInt(mConnectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        if (in != null) {
            mIpodSerialNo = in.readString();
            mIpodName = in.readString();
            mIpodPort = in.readInt();
            mIpodDeviceId = in.readInt();
            mConnectionStatus = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get iPod serial number.
     * @return String : serial number.
     */
    public String getIpodSerialNo() {
        return mIpodSerialNo;
    }

    /**
     * @brief Function to set iPod serial number.
     * @param ipodSerialNo : Serial number.
     */
    public void setIpodSerialNo(String ipodSerialNo) {
        mIpodSerialNo = ipodSerialNo;
    }

    /**
     * @brief Function to get iPod Name
     * @return String : Ipod name
     */
    public String getIpodName() {
        return mIpodName;
    }

    /**
     * @brief Function to set iPod Name
     * @param ipodName : Ipod name
     */
    public void setIpodName(String ipodName) {
        mIpodName = ipodName;
    }

    /**
     * @brief Function to get iPod port
     * @return String : iPod port
     */
    public int getIpodPort() {
        return mIpodPort;
    }

    /**
     * @brief Function to set iPod port
     * @param  ipodPort : iPod port
     */
    public void setIpodPort(int ipodPort) {
        mIpodPort = ipodPort;
    }

    /**
     * @brief Function to get iPod device id.
     * @return String : iPod Device id.
     */
    public int getIpodDeviceId() {
        return mIpodDeviceId;
    }

    /**
     * @brief Function to set iPod device id.
     * @param ipodDeviceId : iPod Device id.
     */
    public void setIpodDeviceId(int ipodDeviceId) {
        this.mIpodDeviceId = ipodDeviceId;
    }

    /**
     * @brief Function to get connection status.
     * @return int : connection status.
     */
    public int getConnectionStatus() {
        return mConnectionStatus;
    }

    /**
     * @brief Function to set connection status.
     * @param connectionStatus : connection status.
     */
    public void setConnectionStatus(int connectionStatus) {
        mConnectionStatus = connectionStatus;
    }
}