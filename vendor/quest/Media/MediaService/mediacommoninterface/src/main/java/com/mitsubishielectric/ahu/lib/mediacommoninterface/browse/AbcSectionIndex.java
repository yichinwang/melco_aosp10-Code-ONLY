/**
 * @file        AbcSectionIndex.java
 * @brief       Class for ABC section index
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for ABC section index
 */
public class AbcSectionIndex implements Parcelable {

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
    AbcSectionIndex(Parcel in) {
        if (in != null) {
            mCharacter = in.readString();
            mIndex = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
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
        if (dest != null) {
            dest.writeString(mCharacter);
            dest.writeInt(mIndex);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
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
}