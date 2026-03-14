/**
 * @file       PtyInfo.java
 * @brief      This class is for storing program type(pty) item in Radio.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is for storing database values for radio program type(pty).
 */
public class PtyInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<PtyInfo> CREATOR = new Creator<PtyInfo>() {

        // Return the instances of  PtyInfo Parcelable class.
        public PtyInfo createFromParcel(Parcel source) {
            return new PtyInfo(source);
        }

        // Return the the size of PtyInfo
        public PtyInfo[] newArray(int size) {
            return new PtyInfo[size];
        }
    };

    /**
     * Variable to represent program type(pty) code.
     */
    private int mCode;

    /**
     * Variable to represent program type value.
     */
    private String mGenre;

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected PtyInfo(Parcel in) {
        TraceLog.entryLog();
        mCode = in.readInt();
        mGenre = in.readString();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for PtyInfo class.
     */
    public PtyInfo() {
        TraceLog.entryLog();
    }

    /**
     * @brief  Method to return program type.
     * @return int: Program type code.
     */
    public int getCode() {
        return mCode;
    }

    /**
     * @brief Method set program type code.
     * @param ptyCode : Program type code.
     */
    public void setCode(int ptyCode) {
        mCode = ptyCode;
    }

    /**
     * @brief  Method to return program type value..
     * @return String : Program type value.
     */
    public String getGenre() {
        return mGenre;
    }

    /**
     * @brief Method set program type value.
     * @param genre : Program type value.
     */
    public void setGenre(String genre) {
        mGenre = genre;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this
     *         Parcelable instance's marshaled representation.
     * @return int : Value zero.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *                May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.entryLog();
        dest.writeInt(mCode);
        dest.writeString(mGenre);
        TraceLog.exitLog();
    }
}
