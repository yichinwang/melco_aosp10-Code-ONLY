/**
 * @file       CallListItem.java
 * @brief      CallListItem provide the model to store the call details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @biref Class to store the contact details.
 */
public class CallListItem implements Parcelable {

    public static final Creator<CallListItem> CREATOR = new Creator<CallListItem>() {
        @Override
        public CallListItem createFromParcel(Parcel in) {
            return new CallListItem(in);
        }

        @Override
        public CallListItem[] newArray(int size) {
            return new CallListItem[size];
        }
    };

    /**
     * Instance to store the Name or phone number.
     */
    private String mCallerId;

    /**
     * Instance to store the contact call type.
     */
    private int mType;

    /**
     * @brief Parameter Constructor.
     * @param in Parcel Data.
     */
    protected CallListItem(Parcel in) {
        mCallerId = in.readString();
        mType = in.readInt();
    }

    /**
     * @breif Default constructor
     */
    public CallListItem() {}

    /**
     * @brief Method to set the CallerId.
     * @param mCallerId It can be caller name or phone number to be set.
     */
    public void setCallerId(String mCallerId) {
        this.mCallerId = mCallerId;
    }

    /**
     * @brief Method to set the Call type.
     * @param mType Call type to be set.
     */
    public void setCallType(int mType) {
        this.mType = mType;
    }

    /**
     * @brief Method to get the Caller ID.
     */
    public String getCallerId() {
        return mCallerId;
    }

    /**
     * @brief Method to get the call type.
     */
    public int getCallType() {
        return mType;
    }

    /**
     * @brief Parcelable object description
     * @return length of the description.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Method to write data in parcelable object.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mCallerId);
        dest.writeInt(mType);
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "" + mCallerId + "," + mType;
    }
}
