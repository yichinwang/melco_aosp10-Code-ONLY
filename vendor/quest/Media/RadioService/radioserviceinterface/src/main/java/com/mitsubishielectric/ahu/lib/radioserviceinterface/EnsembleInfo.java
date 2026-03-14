/**
 * @file      EnsembleInfo.java
 * @brief     This is the class for ensemble list model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio EnsembleInfo class
 */
public class EnsembleInfo implements Parcelable {

    /**
     * Member variable for keeping the ensemble id.
     */
    private int mId;

    /**
     * Member variable for keeping the ensemble name.
     */
    private String mName;

    /**
     * Member variable for keeping the short name of ensemble.
     */
    private String mShortName;

    /**
     * @brief This is the default constructor for MetaInfo.
     */
    public EnsembleInfo() {
        // Empty constructor
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected EnsembleInfo(Parcel in) {
        mId = in.readInt();
        mName = in.readString();
        mShortName = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<EnsembleInfo> CREATOR = new Creator<EnsembleInfo>() {

        // Return the instances of  EnsembleInfo Parcelable class.
        public EnsembleInfo createFromParcel(Parcel source) {
            return new EnsembleInfo(source);
        }

        //Return the the size of EnsembleInfo
        public EnsembleInfo[] newArray(int size) {
            return new EnsembleInfo[size];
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
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mId);
        dest.writeString(mName);
        dest.writeString(mShortName);
    }

    /**
     * Method to get ensemble id
     * @return int: ensemble id
     */
    public int getId() {
        return mId;
    }

    /**
     * Method to set ensemble id
     * @param id: ensemble id
     */
    public void setId(int id) {
        mId = id;
    }

    /**
     * Method to get ensemble name
     * @return String: ensemble name
     */
    public String getName() {
        return mName;
    }

    /**
     * Method to set ensemble name
     * @param name: ensemble name
     */
    public void setName(String name) {
        mName = name;
    }

    /**
     * Method to get ensemble item's short name
     * @return String: short name
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * Method to set ensemble item's short name
     * @param shortName: ensemble item's short name
     */
    public void setShortName(String shortName) {
        mShortName = shortName;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mId : " + mId);
        strBuffer.append(", mName : " + mName);
        strBuffer.append(", mShortName : " + mShortName);
        return strBuffer.toString();
    }
}
