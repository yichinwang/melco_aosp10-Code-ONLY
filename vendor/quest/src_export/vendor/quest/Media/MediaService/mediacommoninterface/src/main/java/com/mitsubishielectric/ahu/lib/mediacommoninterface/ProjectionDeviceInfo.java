/**
 * @file        ProjectionDeviceInfo.java
 * @brief       Class for ProjectionDeviceInfo
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitz C
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class represents ProjectionDeviceInfo
 */
public class ProjectionDeviceInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<ProjectionDeviceInfo> CREATOR = new Creator<ProjectionDeviceInfo>() {
        @Override
        public ProjectionDeviceInfo createFromParcel(Parcel in) {
            return new ProjectionDeviceInfo(in);
        }

        @Override
        public ProjectionDeviceInfo[] newArray(int size) {
            return new ProjectionDeviceInfo[size];
        }
    };

    /**
     * Variable to store device id
     */
    private String mDeviceId;

    /**
     * Variable to store connection manager device Id
     */
    private int mConnectionId;

    /**
     * Variable to store connection type
     */
    private int mConnectionType;

    /**
     * Variable to store projection type
     */
    private int mProjectionType;

    /**
     * Variable to store source type
     */
    private int mSourceType;

    /**
     * @brief Constructor for this class
     * @param deviceId : Value of projection device id
     * @param connectionType : Value of connection type
     * @param projectionType : Value of projection type
     * @param sourceType : Value of source type
     * @param connectionId : Value of connection manager device Id
     */
    public ProjectionDeviceInfo(
            String deviceId, int connectionType, int projectionType, int sourceType, int connectionId) {
        mDeviceId = deviceId;
        mConnectionType = connectionType;
        mProjectionType = projectionType;
        mSourceType = sourceType;
        mConnectionId = connectionId;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : Object of parcel class
     */
    public ProjectionDeviceInfo(Parcel in) {
        mDeviceId = in.readString();
        mConnectionType = in.readInt();
        mProjectionType = in.readInt();
        mSourceType = in.readInt();
        mConnectionId = in.readInt();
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
        dest.writeString(mDeviceId);
        dest.writeInt(mConnectionType);
        dest.writeInt(mProjectionType);
        dest.writeInt(mSourceType);
        dest.writeInt(mConnectionId);
    }

    /**
     * Function to get connection type
     * @return int: Value of connection type
     */
    public int getConnectionType() {
        return mConnectionType;
    }

    /**
     * Function to set connection type
     * @param connectionType : Value of connection type
     */
    public void setConnectionType(int connectionType) {
        this.mConnectionType = connectionType;
    }

    /**
     * Function to get projection type
     * @return int: Value of projection type
     */
    public int getProjectionType() {
        return mProjectionType;
    }

    /**
     * Function to set projection type
     * @param projectionType : Value of projection type
     */
    public void setProjectionType(int projectionType) {
        this.mProjectionType = projectionType;
    }

    /**
     * Function to get device id
     * @return String: Value of device id
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * Function to get source type
     * @return int: Value of source type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * Function to set source type
     * @param sourceType : Value of source type
     */
    public void setSourceType(int sourceType) {
        this.mSourceType = sourceType;
    }

    /**
     * Function to get connection manager device Id
     * @return int: Value of connection manager device Id
     */
    public int getConnectionId() {
        return mConnectionId;
    }

    /**
     * Function to set connection manager device Id
     * @param connectionId : Value of connection manager device Id
     */
    public void setConnectionId(int connectionId) {
        this.mConnectionId = connectionId;
    }

    /**
     * Method to return ProjectionDeviceInfo class values as string
     * @return String: ProjectionDeviceInfo values
     */
    @Override
    public String toString() {
        return "ProjectionDeviceInfo{"
                + "mDeviceId=" + mDeviceId
                + ", mConnectionType=" + mConnectionType
                + ", mProjectionType=" + mProjectionType
                + ", mSourceType=" + mSourceType
                + '}';
    }
}