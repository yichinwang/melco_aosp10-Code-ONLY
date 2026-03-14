/**
 * @file      PtyInfo.java
 * @brief     This is the class for Genre list model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio PtyInfo class
 */
public class PtyInfo implements Parcelable {

    /**
     * Member variable for keeping pty id of genre
     */
    private int mCode;

    /**
     * Member variable for keeping the Genre Id
     */
    private int mGenre;

    /**
     * @brief  Empty constructor for PtyInfo
     */
    public PtyInfo() {
        // Empty constructor
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<PtyInfo> CREATOR = new Creator<PtyInfo>() {

        // Return the instances of  PtyInfo Parcelable class.
        public PtyInfo createFromParcel(Parcel source) {
            return new PtyInfo(source);
        }

        //Return the the size of PtyInfo
        public PtyInfo[] newArray(int size) {
            return new PtyInfo[size];
        }
    };

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected PtyInfo(Parcel in) {
        mCode = in.readInt();
        mGenre = in.readInt();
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
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mCode);
        dest.writeInt(mGenre);
    }

    /**
     * @brief This method is called for getting pty id of genre
     * @return int: returns pty id of genre
     */
    public int getCode() {
        return mCode;
    }

    /**
     * @brief This method is called for set pty id of genre
     * @param code: pty id of genre
     */
    public void setCode(int code) {
        mCode = code;
    }

    /**
     * @brief This method is called for set genre id
     * @return int: returns genre id
     */
    public int getGenre() {
        return mGenre;
    }

    /**
     * @brief This method is called for set id of genre
     * @param genre: genre id
     */
    public void setGenre(int genre) {
        mGenre = genre;
    }

    /**
     * @brief This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mCode : " + mCode);
        strBuffer.append(", mGenre : " + mGenre );
        return strBuffer.toString();
    }
}
