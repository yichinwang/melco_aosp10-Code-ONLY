/**
 * @file      DabServiceInfo.java
 * @brief     This is the class for dab service info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha Thasneem G
 */
package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief DAB service info class
 */
public class DabServiceInfo implements Parcelable {
    /**
     * Member variable for keeping the dab service id.
     */
    private int mId;

    /**
     * Member variable for keeping the dab service label.
     */
    private String mLabel;

    /**
     * Member variable for keeping the dab service short label
     */
    private String mShortLabel;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<DabServiceInfo> CREATOR = new Parcelable.Creator<DabServiceInfo>() {

        // Return the instances of  DabServiceInfo Parcelable class.
        public DabServiceInfo createFromParcel(Parcel source) {
            return new DabServiceInfo(source);
        }

        //Return the the size of DabServiceInfo
        public DabServiceInfo[] newArray(int size) {
            return new DabServiceInfo[size];
        }
    };

    /**
     * @brief This is the default constructor for DabServiceInfo.
     */
    public DabServiceInfo() {
        // Empty constructor
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected DabServiceInfo(Parcel in) {
        mId = in.readInt();
        mLabel = in.readString();
        mShortLabel = in.readString();
    }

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
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mId);
        dest.writeString(mLabel);
        dest.writeString(mShortLabel);
    }

    /**
     * Method to get dab service id
     * @return int : dab service id
     */
    public int getId() {
        return mId;
    }

    /**
     * Method to set dab service id
     * @param id : dab service id
     */
    public void setId(int id) {
        mId = id;
    }

    /**
     * Method to get dab service label
     * @return String : service label
     */
    public String getLabel() {
        return mLabel;
    }

    /**
     * Method to set dab service label
     * @param label : dab service label
     */
    public void setLabel(String label) {
        mLabel= label;
    }

    /**
     * Method to get dab service short label
     * @return String : service short label
     */
    public String getShortLabel() {
        return mShortLabel;
    }

    /**
     * Method to set dab service short label
     * @param shortLabel : service short label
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
        strBuffer.append(", mId : " + mId);
        strBuffer.append(", mLabel : " + mLabel);
        strBuffer.append(", mShortLabel : " + mShortLabel);
        return strBuffer.toString();
    }
}
