/**
 * @file       ComfortFeature.java
 * @brief      ComfortFeature class holds the values of Comfort Features availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import android.os.Parcel;

/**
 * @brief ComfortFeature class will hold the availability of comfort features.
 */
public class ComfortFeature implements android.os.Parcelable {

    public static final Creator<ComfortFeature> CREATOR = new Creator<ComfortFeature>() {
        @Override
        public ComfortFeature createFromParcel(Parcel in) {
            return new ComfortFeature(in);
        }

        @Override
        public ComfortFeature[] newArray(int size) {
            return new ComfortFeature[size];
        }
    };

    /**
     * Variable to hold Feature kind.
     */
    private int mFeatureKind;

    /**
     * Variable to hold function availability status.
     */
    private boolean mAvailability;

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected ComfortFeature(Parcel in) {
        mFeatureKind = in.readInt();
        mAvailability = in.readByte() != 0;
    }

    /**
     * @brief Parameterized constructor
     * @param featureKind : feature type
     * @param availabilityStatus : available status
     */
    public ComfortFeature(int featureKind, boolean availabilityStatus) {
        this.mFeatureKind = featureKind;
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
        dest.writeInt(mFeatureKind);
        dest.writeByte((byte) (mAvailability ? 1 : 0));
    }

    /**
     * @brief Method to get the function type.
     * @return mFeatureKind : function type id.
     */
    public int getFeatureKind() {
        return mFeatureKind;
    }

    /**
     * @brief Method to get the availability status
     * @return mAvailability : availability status.
     */
    public boolean getAvailabilityStatus() {
        return mAvailability;
    }
}
