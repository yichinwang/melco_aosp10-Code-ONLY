/**
 * @file       PlacardTirePressure.java
 * @brief      PlacardTirePressure class holds the values of front and rear axle pressure values.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief PlacardTirePressure class will hold the Pressure values.
 */
public class PlacardTirePressure implements Parcelable {

    public static final Creator<PlacardTirePressure> CREATOR = new Creator<PlacardTirePressure>() {
        @Override
        public PlacardTirePressure createFromParcel(Parcel in) {
            return new PlacardTirePressure(in);
        }

        @Override
        public PlacardTirePressure[] newArray(int size) {
            return new PlacardTirePressure[size];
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
     * @param in : parcel
     * @brief Parameterized constructor
     */
    protected PlacardTirePressure(Parcel in) {
        mFrontAxle = in.readInt();
        mRearAxle = in.readInt();
    }

    /**
     * @brief Parameterized constructor
     * @param frontAxle : front axle pressure
     * @param rearAxle : rear axle pressure
     */
    public PlacardTirePressure(int frontAxle, int rearAxle) {
        this.mFrontAxle = frontAxle;
        this.mRearAxle = rearAxle;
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
     * @param dest  : parcel
     * @param flags : flag
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mFrontAxle);
        dest.writeInt(mRearAxle);
    }

    /**
     * @brief Method to get the Front axle pressure
     * @return front axle pressure value
     */
    public int getFrontAxle() {
        return mFrontAxle;
    }

    /**
     * @brief Method to set the Front axle pressure
     * @param frontAxle :front axle pressure value
     */
    public void setFrontAxle(int frontAxle) {
        this.mFrontAxle = frontAxle;
    }

    /**
     * @brief Method to get the Front axle pressure
     * @return front axle pressure value
     */
    public int getRearAxle() {
        return mRearAxle;
    }

    /**
     * @brief Method to set the Front axle pressure
     * @param rearAxle : rear axle pressure value
     */
    public void setRearAxle(int rearAxle) {
        this.mRearAxle = rearAxle;
    }
}
