/**
 * @file       HvacSubfunction.java
 * @brief      HvacSubfunction class holds the values of Hvac sub functions availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.lib.hvacserviceinterface;

import android.os.Parcel;

/**
 * @brief HvacSubfunction class will hold the availability of havc sub functions.
 */
public class HvacSubfunction implements android.os.Parcelable {

    public static final Creator<HvacSubfunction> CREATOR = new Creator<HvacSubfunction>() {
        @Override
        public HvacSubfunction createFromParcel(Parcel in) {
            return new HvacSubfunction(in);
        }

        @Override
        public HvacSubfunction[] newArray(int size) {
            return new HvacSubfunction[size];
        }
    };

    /**
     * Variable to hold Function type.
     */
    private int mFunctionType;

    /**
     * Variable to hold function availability status.
     */
    private boolean mAvailability;

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected HvacSubfunction(Parcel in) {
        mFunctionType = in.readInt();
        mAvailability = in.readByte() != 0;
    }

    /**
     * @brief Parameterized constructor
     * @param featureType : feature type
     * @param availabilityStatus : available status
     */
    public HvacSubfunction(int featureType, boolean availabilityStatus) {
        this.mFunctionType = featureType;
        this.mAvailability = availabilityStatus;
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
        dest.writeInt(mFunctionType);
        dest.writeByte((byte) (mAvailability ? 1 : 0));
    }

    /**
     * @brief Method to get the function type.
     * @return mFunctionType : function type id.
     */
    public int getFunctionType() {
        return mFunctionType;
    }

    /**
     * @brief Method to get the availability status
     * @return mAvailability : availability status.
     */
    public boolean getAvailabilityStatus() {
        return mAvailability;
    }
}
