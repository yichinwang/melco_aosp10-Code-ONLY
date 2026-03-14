/**
 * @file        ControllerItem.java
 * @brief       Class for controller item
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aravind C V
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.controller;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class represents controller items
 */
public class ControllerItem implements Parcelable {
    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<ControllerItem> CREATOR = new Parcelable.Creator<ControllerItem>() {
        @Override
        public ControllerItem createFromParcel(Parcel in) {
            return new ControllerItem(in);
        }

        @Override
        public ControllerItem[] newArray(int size) {
            return new ControllerItem[size];
        }
    };

    /**
     * Variable to store control item type.
     */
    private int mControlType;

    /**
     * Whether the control is isEnabled or disabled.
     */
    private boolean mIsEnabled;

    /**
     * Whether the control is isSelected or not.
     */
    private boolean mIsSelected;

    /**
     * @brief Constructor for this class
     * @param controlType : Value of control type
     * @param isEnabled : Value of item enabled state
     * @param isSelected : Value of item selected state
     */
    public ControllerItem(int controlType, boolean isEnabled, boolean isSelected) {
        mControlType = controlType;
        mIsEnabled = isEnabled;
        mIsSelected = isSelected;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : Object of parcel class
     */
    public ControllerItem(Parcel in) {
        readFromParcel(in);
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
        dest.writeInt(mControlType);
        dest.writeBoolean(mIsEnabled);
        dest.writeBoolean(mIsSelected);
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : Object of parcel class
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mControlType = in.readInt();
            mIsEnabled = in.readBoolean();
            mIsSelected = in.readBoolean();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to get control type
     * @return int : Value of control type
     */
    public int getControlType() {
        return mControlType;
    }

    /**
     * @brief Method to set control type
     * @param controlType : Value of control type
     */
    public void setControlType(int controlType) {
        mControlType = controlType;
    }

    /**
     * @brief Method to get control type enabled state
     * @return String : Value of control type enabled state
     */
    public boolean getIsEnabled() {
        return mIsEnabled;
    }

    /**
     * @brief Method to set control type enabled state
     * @param isEnabled : Value of control type enabled state
     */
    public void setIsEnabled(boolean isEnabled) {
        mIsEnabled = isEnabled;
    }

    /**
     * @brief Method to get control type selected state
     * @return boolean : Value of control type selected state
     */
    public boolean getIsSelected() {
        return mIsSelected;
    }

    /**
     * @brief Method to set control type selected state
     * @param isSelected : Value of control type selected state
     */
    public void setIsSelected(boolean isSelected) {
        mIsSelected = isSelected;
    }

    /**
     * @brief Method to return ControllerItem class values as string
     * @return String : ControllerItem values
     */
    @Override
    public String toString() {
        return "ControllerItem{"
                + "mControlType=" + mControlType
                + ", mIsEnabled='" + mIsEnabled + '\''
                + ", mIsSelected=" + mIsSelected
                + '}';
    }
}
