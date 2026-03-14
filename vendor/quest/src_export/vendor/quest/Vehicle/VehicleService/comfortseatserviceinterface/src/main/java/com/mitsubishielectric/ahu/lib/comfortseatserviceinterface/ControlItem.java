/**
 * @file       ControlItem.java
 * @brief      ControlItem class holds the values of Comfort Features availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import android.os.Parcel;

/**
 * @brief Class provide the required constant for the control api details.
 */
public class ControlItem implements android.os.Parcelable {

    /**
     * @breif Create the parcelable object.
     */
    public static final Creator<ControlItem> CREATOR = new Creator<ControlItem>() {
        @Override
        public ControlItem createFromParcel(Parcel in) {
            return new ControlItem(in);
        }

        @Override
        public ControlItem[] newArray(int size) {
            return new ControlItem[size];
        }
    };

    /**
     * Instance for constant.
     */
    private int mControlItemId;

    /**
     * Instance for constant.
     */
    private int mControlLevel;

    /**
     * Instance for constant.
     */
    private int mCurrentStatus;

    /**
     * Instance for constant.
     */
    private int mSeatPosition;

    /**
     * @breif Parameterized constructor.
     * @param controlItemId Item id.
     * @param controlLevel Current max level
     * @param currentStatus Current status .
     * @param seatPosition Driver seat position.
     */
    public ControlItem(int controlItemId, int controlLevel,
                       int currentStatus, int seatPosition) {
        mControlItemId = controlItemId;
        mControlLevel = controlLevel;
        mCurrentStatus = currentStatus;
        mSeatPosition = seatPosition;
    }

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected ControlItem(Parcel in) {
        mControlItemId = in.readInt();
        mControlLevel = in.readInt();
        mCurrentStatus = in.readInt();
        mSeatPosition = in.readInt();
    }

    /**
     * @breif Method to set get value.
     * @return  Status.
     */
    public int getControlItemId() {
        return mControlItemId;
    }

    /**
     * @breif Method to set get value.
     * @return  Status.
     */
    public int getControlLevel() {
        return mControlLevel;
    }

    /**
     * @breif Method to set get value.
     * @return  Status.
     */
    public int getCurrentStatus() {
        return mCurrentStatus;
    }

    /**
     * @breif Method to set get value.
     * @return  Status.
     */
    public int getSeatPosition() {
        return mSeatPosition;
    }

    /**
     * @brief Method to describe contents
     * @return : int
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to write parcel
     * @param dest : parcel
     * @param flags : flag
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mControlItemId);
        dest.writeInt(mControlLevel);
        dest.writeInt(mCurrentStatus);
        dest.writeInt(mSeatPosition);
    }
}
