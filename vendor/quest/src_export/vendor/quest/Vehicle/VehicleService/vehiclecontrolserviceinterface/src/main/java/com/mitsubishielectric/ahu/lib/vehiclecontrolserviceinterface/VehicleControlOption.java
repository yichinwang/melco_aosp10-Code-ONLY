/**
 * @file       VehicleControlOption.java
 * @brief      VehicleControlOption class holds the values of Control o[ptions availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief VehicleControlOption class will hold the availability of havc sub functions.
 */

public class VehicleControlOption implements Parcelable {

    public static final Creator<VehicleControlOption> CREATOR = new Creator<VehicleControlOption>() {
        @Override
        public VehicleControlOption createFromParcel(Parcel in) {
            return new VehicleControlOption(in);
        }

        @Override
        public VehicleControlOption[] newArray(int size) {
            return new VehicleControlOption[size];
        }
    };

    /**
     * Variable to hold Function type.
     */
    private int mOptionType;

    /**
     * Variable to hold function availability status.
     */
    private boolean mAvailability;

    /**
     * Variable to hold camera favorite status.
     */
    private boolean mFavoriteStatus;

    /**
     * Variable to hold function working condition status.
     */
    private int mWorkingConditionStatus;

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected VehicleControlOption(Parcel in) {
        mOptionType = in.readInt();
        mAvailability = in.readByte() != 0;
        mFavoriteStatus = in.readByte() != 0;
        mWorkingConditionStatus = in.readInt();
    }

    /**
     * @brief Parameterized constructor
     * @param controlOption : feature type
     * @param availabilityStatus : available status
     * @param favoriteStatus : favoriteStatus
     */
    public VehicleControlOption(int controlOption, boolean availabilityStatus, int workingConditionStatus,
                                boolean favoriteStatus) {
        this.mOptionType = controlOption;
        this.mAvailability = availabilityStatus;
        this.mFavoriteStatus = favoriteStatus;
        this.mWorkingConditionStatus = workingConditionStatus;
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
        dest.writeInt(mOptionType);
        dest.writeByte((byte) (mAvailability ? 1 : 0));
        dest.writeByte((byte) (mFavoriteStatus ? 1 : 0));
        dest.writeInt(mWorkingConditionStatus);
    }

    /**
     * @brief Method to get the function type.
     * @return mOptionType : Control option type id.
     */
    public int getOptionType() {
        return mOptionType;
    }

    /**
     * @brief Method to get the availability status
     * @return mAvailability : availability status.
     */
    public boolean isAvailable() {
        return mAvailability;
    }

    /**
     * @brief Method to get camera favorite status
     * @return mFavoriteStatus : availability status.
     */
    public boolean getFavoriteStatus() {
        return mFavoriteStatus;
    }

    /**
     * @brief Method to get the working condition.
     * @return mWorkingConditionStatus : Control option working condition status.
     */
    public int getWorkingConditionStatus() {
        return mWorkingConditionStatus;
    }
}