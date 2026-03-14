/**
 * @file      AnnouncementInfo.java
 * @brief     This is the class for radio announcement information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Radio AnnouncementInfo class
 */
public class AnnouncementInfo implements Parcelable {

    /**
     * Member variable for keeping the StationInfo instance.
     */
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the announcement type.
     */
    private int mType;

    /**
     * @brief This is empty constructor for AnnouncementInfo.
     */
    public AnnouncementInfo() {
    }

    /**
     * @brief  Constructor for parcel class.
     * @param  in: object of Parcel.
     */
    protected AnnouncementInfo(Parcel in) {
        mStationInfo = in.readParcelable(StationInfo.class.getClassLoader());
        mType = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<AnnouncementInfo> CREATOR = new Creator<AnnouncementInfo>() {
        // Return the instances of  AnnouncementInfo Parcelable class.
        @Override
        public AnnouncementInfo createFromParcel(Parcel in) {
            return new AnnouncementInfo(in);
        }

        //Return the the size of AnnouncementInfo
        @Override
        public AnnouncementInfo[] newArray(int size) {
            return new AnnouncementInfo[size];
        }
    };

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Flatten this object in to a Parcel.
     * @param  parcel: The Parcel in which the object should be written.
     * @param  flags: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeParcelable(mStationInfo, flags);
        parcel.writeInt(mType);
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "AnnouncementInfo{" +
                "mStationInfo=" + mStationInfo +
                ", mType=" + mType +
                '}';
    }

    /**
     * @brief  Method to compare the objects
     * @param  obj : announcement info object
     * @return boolean : equals status
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "AnnouncementInfo is same object");
            return true;
        }

        if (obj == null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "AnnouncementInfo object is null");
            return false;
        }

        if (this.getClass() == obj.getClass()) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "AnnouncementInfo and object are same instance");
            AnnouncementInfo announcement = (AnnouncementInfo) obj;
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "announcement phyId: " + mStationInfo.getId().getPhysicalid()
                            + " current phyId:" + announcement.getStationInfo().getId().getPhysicalid()
                            + " announcement logId: " + mStationInfo.getId().getLogicalid()
                            + " current logId: " + announcement.getStationInfo().getId().getLogicalid()
                            + " announcement type: " + mType
                            + " current type: " + announcement.getType()
                            + " announcement band: " + mStationInfo.getId().getBand()
                            + " current band: " + announcement.getStationInfo().getId().getBand());
            return mStationInfo.getId().getBand() == announcement.getStationInfo().getId().getBand()
                    && mStationInfo.getId().getLogicalid() == announcement.getStationInfo().getId().getLogicalid()
                    && mStationInfo.getId().getPhysicalid() == announcement.getStationInfo().getId().getPhysicalid()
                    && mType == announcement.getType();
        }
        return false;
    }

    /**
     * @brief This method is supported for the benefit of hash tables.
     * @return int: returns a hash code value for the object.
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * @brief  This method is called for getting station information.
     * @return int: returns station information.
     */
    public StationInfo getStationInfo() {
        return mStationInfo;
    }

    /**
     * @brief  This method is called for set the station information.
     * @param  stationInfo: station information.
     */
    public void setStationInfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     * @brief  This method is called for getting announcement type.
     * @return int: returns announcement type.
     */
    public int getType() {
        return mType;
    }

    /**
     * @brief  This method is called for set the announcement type.
     * @param  type: announcement type.
     */
    public void setType(int type) {
        mType = type;
    }
}
