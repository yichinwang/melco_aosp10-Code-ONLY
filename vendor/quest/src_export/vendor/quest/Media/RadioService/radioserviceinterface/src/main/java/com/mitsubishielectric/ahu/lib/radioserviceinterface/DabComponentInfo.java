/**
 * @file      DabComponentInfo.java
 * @brief     This is the class for dab component info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha Thasneem G
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief DAB station ComponentInfo class
 */
public class DabComponentInfo implements Parcelable {

    /**
     * Member variable for keeping the dab station type.
     */
    private int mSCIdSType;

    /**
     * Member variable for keeping the dab station component label.
     */
    private String mLabel;

    /**
     * Member variable for keeping the dab station component short label
     */
    private String mShortLabel;

    /**
     * Member variable for keeping the dab Service identifier information of the primary component
     */
    StationIdInfo mPrimaryId;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<DabComponentInfo> CREATOR = new Creator<DabComponentInfo>() {

        // Return the instances of  DabComponentInfo Parcelable class.
        public DabComponentInfo createFromParcel(Parcel source) {
            return new DabComponentInfo(source);
        }

        //Return the the size of DabComponentInfo
        public DabComponentInfo[] newArray(int size) {
            return new DabComponentInfo[size];
        }
    };

    /**
     * @brief This is the default constructor for DabComponentInfo.
     */
    public DabComponentInfo() {
        // Empty constructor
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected DabComponentInfo(Parcel in) {
        mSCIdSType = in.readInt();
        mPrimaryId = in.readParcelable(StationIdInfo.class.getClassLoader());
        mLabel = in.readString();
        mShortLabel = in.readString();

    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mSCIdSType);
        dest.writeParcelable(mPrimaryId,flags);
        dest.writeString(mLabel);
        dest.writeString(mShortLabel);
    }

    /**
     * Method to get dab station component type
     * @return int : stationComponentType
     */
    public int getSCIdSType() {
        return mSCIdSType;
    }

    /**
     * Method to set dab station component type
     * @param scIdSType : stationComponentType
     */
    public void setSCIdSType(int scIdSType) {
        mSCIdSType = scIdSType;
    }

    /**
     * Method to get primary component id
     * @return StationIdInfo : primary id
     */
    public StationIdInfo getPrimaryId () {
        return mPrimaryId;
    }

    /**
     * Method to set primary component id
     * @param primaryId : primary id
     */
    public void setPrimaryId(StationIdInfo primaryId) {
        mPrimaryId = primaryId;
    }

    /**
     * Method to get dab component label
     * @return String : component label
     */
    public String getLabel() {
      return mLabel;
    }

    /**
     * Method to set dab component label
     * @param label : dab component label
     */
    public void setLabel(String label) {
        mLabel= label;
    }

    /**
     * Method to get dab component short label
     * @return String : component short label
     */
    public String getShortLabel() {
        return mShortLabel;
    }

    /**
     * Method to set dab component short label
     * @param shortLabel : component short label
     */
    public void setShortLabel(String shortLabel) {
        mShortLabel = shortLabel;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String : Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mSCIdSType : " + mSCIdSType);
        strBuffer.append(", mPrimaryId : " + mPrimaryId);
        strBuffer.append(", mLabel : " + mLabel);
        strBuffer.append(", mShortLabel : " + mShortLabel);
        return strBuffer.toString();
    }
}
