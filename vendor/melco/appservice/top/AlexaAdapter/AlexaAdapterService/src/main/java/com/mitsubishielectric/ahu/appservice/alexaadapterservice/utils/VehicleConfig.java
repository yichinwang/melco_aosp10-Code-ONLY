/**
 * @file       VehicleConfig.java
 * Class for storing vehicle config details
 * @copyright  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Class for storing vehicle config details.
 */
public class VehicleConfig implements Parcelable {

    /**
     * Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<VehicleConfig> CREATOR = new Creator<VehicleConfig>() {

        public VehicleConfig createFromParcel(Parcel in) {
            return new VehicleConfig(in);
        }

        public VehicleConfig[] newArray(int size) {
            return new VehicleConfig[size];
        }
    };

    /**
     * Integer variable to store market area
     */
    private int mMarketArea;

    /**
     * Integer variable to store projectionMode
     */
    private int mProjectionMode;

    /**
     * String variable to store vehicle model
     */
    private String mVehicleModel;

    /**
     * Boolean variable to store nav presence
     */
    private boolean mNavPresence;

    /**
     * Integer variable to store the current vehicle model year.
     */
    private int mModelYear;

    /**
     * boolean value to store the value of the unique steering wheel control.
     */
    private boolean mIsUniqueCoreSteeringWheel;

    /**
     * integer value to store the value of the mAudioRepetition.
     */
    private int mAudioRepetition;

    /**
     * Constructor for this class
     */
    public VehicleConfig() {
        mMarketArea = Constants.MarketArea.EMEA;
        mProjectionMode = Constants.ProjectionMode.ABSENT;
        mNavPresence = Constants.CONST_FALSE;
        mModelYear = Constants.INVALID_VALUE;
        mAudioRepetition = Constants.INVALID_VALUE;
    }

    /**
     * Constructor for parcel class
     * @param in : parcel object
     */
    public VehicleConfig(Parcel in) {
        if (in != null) {
            mMarketArea = in.readInt();
            mProjectionMode = in.readInt();
            mNavPresence = in.readByte() != 0;
            mVehicleModel = in.readString();
            mModelYear = in.readInt();
            mIsUniqueCoreSteeringWheel = in.readByte() != 0;
            mAudioRepetition = in.readInt();
        }
    }

    /**
     * Describe the kinds of special objects contained in this Parcelable
     *       instance's marshaled representation. For example, if the object will
     *       include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *       the return value of this method must include the
     *       @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return a bitmask indicating the set of special object types marshaled
     *        by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mMarketArea);
            dest.writeInt(mProjectionMode);
            dest.writeByte(mNavPresence ? (byte) 1 : (byte) 0);
            dest.writeString(mVehicleModel);
            dest.writeInt(mModelYear);
            dest.writeBoolean(mIsUniqueCoreSteeringWheel);
            dest.writeInt(mAudioRepetition);
        }
    }

    /**
     * Method to get market area
     * @return int : market area
     */
    public int getMarketArea() {
        return mMarketArea;
    }

    /**
     * Method to set market area
     * @param marketArea : market area
     */
    public void setMarketArea(int marketArea) {
        mMarketArea = marketArea;
    }

    /**
     * Method to get Navigation presence
     * @return boolean : Navigation presence
     */
    public boolean getNavPresence() {
        return mNavPresence;
    }

    /**
     * Method to set Navigation presence
     * @param navPresence : Navigation presence
     */
    public void setNavPresence(boolean navPresence) {
        mNavPresence = navPresence;
    }

    /**
     * Method to get projection mode
     * @return int : projection mode status
     */
    public int getProjectionMode() {
        return mProjectionMode;
    }

    /**
     * Method to set projection mode
     * @param projectionMode : projection mode status
     */
    public void setProjectionMode(int projectionMode) {
        mProjectionMode = projectionMode;
    }

    /**
     * Method to get vehicle model
     * @return String : vehicle model
     */
    public String getVehicleModel() {
        return mVehicleModel;
    }

    /**
     * Method to set vehicle model
     * @param vehicleModel : vehicle model
     */
    public void setVehicleModel(String vehicleModel) {
        mVehicleModel = vehicleModel;
    }

    /**
     * Method to get model year.
     * @return model year.
     */
    public int getModelYear() {
        return mModelYear;
    }

    /**
     * Method to set model year.
     * @param modelYear model year.
     */
    public void setModelYear(int modelYear) {
        mModelYear = modelYear;
    }

    /**
     * Method to get the unique steering wheel information.
     * @return boolean status.
     */
    public boolean isIsUniqueCoreSteeringWheel() {
        return mIsUniqueCoreSteeringWheel;
    }

    /**
     * Method to set the unique steering wheel control information.
     * @param isUniqueCoreSteeringWheel : status.
     */
    public void setIsUniqueCoreSteeringWheel(boolean isUniqueCoreSteeringWheel) {
        mIsUniqueCoreSteeringWheel = isUniqueCoreSteeringWheel;
    }

    /**
     * Method to get audioRepetition.
     */
    public int getAudioRepetition() {
        return mAudioRepetition;
    }

    /**
     * Method to set audioRepetition.
     * @param audioRepetition audio repetition.
     */
    public void setAudioRepetition(int audioRepetition) {
        this.mAudioRepetition = audioRepetition;
    }
}
