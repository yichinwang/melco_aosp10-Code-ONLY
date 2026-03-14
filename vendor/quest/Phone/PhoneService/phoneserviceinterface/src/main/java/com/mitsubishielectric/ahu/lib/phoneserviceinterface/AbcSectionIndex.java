/**
 * @file        AbcSectionIndex.java
 * @brief       Class for ABC section index
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.Serializable;

/**
 * @brief Class for ABC section index
 */
public class AbcSectionIndex implements Serializable, Parcelable {

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<AbcSectionIndex> CREATOR = new Creator<AbcSectionIndex>() {
        @Override
        public AbcSectionIndex createFromParcel(Parcel in) {
            return new AbcSectionIndex(in);
        }

        @Override
        public AbcSectionIndex[] newArray(int size) {
            return new AbcSectionIndex[size];
        }
    };

    /**
     * Variable that stores character in ABC index
     */
    private String mCharacter;
    /**
     * Variable that stores Index in ABC index
     */
    private int mIndex;

    /**
     * @brief Constructor which takes parcel as argument
     * @param in : input parcel object
     */
    public AbcSectionIndex(Parcel in) {
        if (in != null) {
            mCharacter = in.readString();
            mIndex = in.readInt();
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Parcel object in is null");
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AbcSectionIndex >> Parcel object is null");
        }
    }

    /**
     * @brief Parametric constructor
     * @param character : character in the section index object
     * @param index : Index in the section index object
     */
    public AbcSectionIndex(String character, int index) {
        mCharacter = character;
        mIndex = index;
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return PhoneConstants.DEFAULT_INITIALIZE_VALUE;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeString(mCharacter);
            dest.writeInt(mIndex);
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Parcel object in is null");
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AbcSectionIndex >> Parcel object  is null");
        }
    }

    /**
     * @brief Getter function to get index
     * @return int : Index in the ABC index
     */
    public int getIndex() {
        return mIndex;
    }

    /**
     * @brief Setter function to set Index
     * @param index : Index to be set
     */
    public void setIndex(int index) {
        mIndex = index;
    }

    /**
     * @brief Getter function to get character
     * @return String : character in the ABC index
     */
    public String getCharacter() {
        return mCharacter;
    }

    /**
     * @brief Setter function to set character
     * @param character : Character to be set
     */
    public void setCharacter(String character) {
        mCharacter = character;
    }

    /**
     * @brief Function converts AbcSectionIndex to a string
     * @return String
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ABCSectionIndex { Section: count ");
        sb.append(getCharacter() + " : " + getIndex());
        sb.append(" }");
        return sb.toString();
    }
}