package com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class TirePressureValue implements Parcelable {

    public static final Creator<TirePressureValue> CREATOR = new Creator<TirePressureValue>() {
        @Override
        public TirePressureValue createFromParcel(Parcel in) {
            return new TirePressureValue(in);
        }

        @Override
        public TirePressureValue[] newArray(int size) {
            return new TirePressureValue[size];
        }
    };

    /**
     * Variable to hold front axle pressure.
     */
    private int mFrontAxle;

    /**
     * Variable to hold rear axle pressure.
     */
    private int mRearAxle;

    /**
     * @brief Default constructor
     */
    public TirePressureValue() {
    }

    /**
     * @param in : parcel
     * @brief Parameterized constructor
     */

    protected TirePressureValue(Parcel in) {
        mFrontAxle = in.readInt();
        mRearAxle = in.readInt();
    }

    /**
     * @param frontAxle : front axle pressure
     * @param rearAxle  : rear axle pressure
     * @brief Parameterized constructor
     */
    public TirePressureValue(int frontAxle, int rearAxle) {
        this.mFrontAxle = frontAxle;
        this.mRearAxle = rearAxle;
    }

    /**
     * @return : int
     * @brief Method to describe contents
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @param dest  : parcel
     * @param flags : flag
     * @brief Method to write parcel
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mFrontAxle);
        dest.writeInt(mRearAxle);
    }

    /**
     * @return front axle pressure value
     * @brief Method to get the Front axle pressure
     */
    public int getFrontAxle() {
        return mFrontAxle;
    }

    /**
     * @param frontAxle :front axle pressure value
     * @brief Method to set the Front axle pressure
     */
    public void setFrontAxle(int frontAxle) {
        this.mFrontAxle = frontAxle;
    }

    /**
     * @return front axle pressure value
     * @brief Method to get the Front axle pressure
     */
    public int getRearAxle() {
        return mRearAxle;
    }

    /**
     * @param rearAxle : rear axle pressure value
     * @brief Method to set the Front axle pressure
     */
    public void setRearAxle(int rearAxle) {
        this.mRearAxle = rearAxle;
    }
}
