/*
 * @file      PlayHeadControl.java
 * @brief     This is the class for Play head controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the class for Play head controls
 */
public class PlayHeadControl implements Parcelable {

    /**
     * Member variable for keeping is forward skip available.
     */
    private boolean mIsBackwardSkipAllowed;

    /**
     * Member variable for keeping is backward skip available.
     */
    private boolean mIsForwardSkipAllowed;

    /**
     * Member variable for keeping is backward skip available count.
     */
    private int mAvailableForwardSkips;

    /**
     * Member variable for keeping is forward skip available count.
     */
    private int mAvailableBackwardSkips;

    /**
     * @brief Default constructor.
     */
    public PlayHeadControl() {
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected PlayHeadControl(Parcel in) {
        mIsBackwardSkipAllowed = in.readByte() != 0;
        mIsForwardSkipAllowed = in.readByte() != 0;
        mAvailableForwardSkips = in.readInt();
        mAvailableBackwardSkips = in.readInt();
    }

    /**
     * @brief This method will return is backward skip allowed or not,
     * @return boolean : Is backward skip allowed or not
     */
    public boolean isBackwardSkipAllowed() {
        return mIsBackwardSkipAllowed;
    }

    /**
     * @brief Setter method for backward skip allowed or not.
     * @param backwardSkipAllowed : Backward skip allowed or not.
     */
    public void setBackwardSkipAllowed(boolean backwardSkipAllowed) {
        mIsBackwardSkipAllowed = backwardSkipAllowed;
    }

    /**
     * @brief This method will return is forward skip allowed or not,
     * @return boolean : Is forward skip allowed or not
     */
    public boolean isForwardSkipAllowed() {
        return mIsForwardSkipAllowed;
    }

    /**
     * @brief Setter method for backward skip forward or not.
     * @param forwardSkipAllowed : Forward skip allowed or not.
     */
    public void setForwardSkipAllowed(boolean forwardSkipAllowed) {
        mIsForwardSkipAllowed = forwardSkipAllowed;
    }

    /**
     * @brief Getter method for available forward skip count.
     * @return Integer : Available forward skip count.
     */
    public int getAvailableForwardSkips() {
        return mAvailableForwardSkips;
    }

    /**
     * @brief Setter method for available forward skip count.
     * @param availableForwardSkips : Available forward skip count.
     */
    public void setAvailableForwardSkips(int availableForwardSkips) {
        mAvailableForwardSkips = availableForwardSkips;
    }

    /**
     * @brief Getter method for available backward skip count.
     * @return Integer : Available backward skip count.
     */
    public int getAvailableBackwardSkips() {
        return mAvailableBackwardSkips;
    }

    /**
     * @brief Setter method for available backward skip count.
     * @param availableBackwardSkips : Available backward skip count.
     */
    public void setAvailableBackwardSkips(int availableBackwardSkips) {
        mAvailableBackwardSkips = availableBackwardSkips;
    }

    /**
     * @brief Method converts object to readable string.
     * @return String : Readable object.
     */
    @Override
    public String toString() {
        return "PlayHeadControl{" +
                "mIsBackwardSkipAllowed=" + mIsBackwardSkipAllowed +
                ", mIsForwardSkipAllowed=" + mIsForwardSkipAllowed +
                ", mAvailableForwardSkips=" + mAvailableForwardSkips +
                ", mAvailableBackwardSkips=" + mAvailableBackwardSkips +
                '}';
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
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
        dest.writeByte(mIsBackwardSkipAllowed ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsForwardSkipAllowed ? (byte) 1 : (byte) 0);
        dest.writeInt(mAvailableForwardSkips);
        dest.writeInt(mAvailableBackwardSkips);
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<PlayHeadControl> CREATOR = new Parcelable.Creator<PlayHeadControl>() {
        @Override
        public PlayHeadControl createFromParcel(Parcel source) {
            return new PlayHeadControl(source);
        }

        @Override
        public PlayHeadControl[] newArray(int size) {
            return new PlayHeadControl[size];
        }
    };
}
