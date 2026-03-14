/**
 * @file       VehicleConfig.java
 * @brief      Class for storing vehicle config details
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Radhika B S
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for storing vehicle config details.
 */
public class VehicleConfig implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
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
     * Boolean variable to store siriusxm presence.
     */
    private boolean mSiriusxmPresence;

    /**
     * Boolean variable to store DAB presence.
     */
    private boolean mDabPresence;

    /**
     * Integer variable to store market area
     */
    private int mMarketArea;

    /**
     * Integer variable to store aux presence
     */
    private int mAuxPresence;

    /**
     * Integer variable to store Alexa presence
     */
    private int mAlexaPresence;

    /**
     * Integer variable to store usb presence
     */
    private int mUsbPresence;

    /**
     * Integer variable to store external ports
     */
    private int mExternalPorts;

    /**
     * Integer variable to store audio repetition
     */
    private int mAudioRepetition;

    /**
     * Integer variable to store projectionMode
     */
    private int mProjectionMode;

    /**
     * Integer variable to store countryCode
     */
    private int mCountryCode;

    /**
     * Integer variable to store vehicleline configuration
     */
    private int mVehicleLineConfiguration;

    /**
     * String variable to store vehicle model
     */
    private String mVehicleModel;

    /**
     * Boolean variable to store nav presence
     */
    private boolean mNavPresence;

    /**
     * Integer variable to store CAN architecture status.
     */
    private int mCanArchStatus;

    /**
     * Integer variable to store the current vehicle model year.
     */
    private int mModelYear;

    /**
     * @brief Constructor for this class
     */
    public VehicleConfig() {
        mMarketArea = Constants.MarketArea.EMEA;
        mAuxPresence = Constants.AuxPresence.PRESENT;
        mUsbPresence = Constants.UsbPresence.USB_2;
        mAlexaPresence = Constants.AlexaPresence.ABSENT;
        mExternalPorts = Constants.ExternalPorts.AUX_USB2;
        mAudioRepetition = Constants.AudioRepetition.ABSENT;
        mProjectionMode = Constants.ProjectionMode.ABSENT;
        mNavPresence = Constants.CONST_FALSE;
        mModelYear = Constants.INVALID_VALUE;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public VehicleConfig(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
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
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.entryLog();
        if (dest != null) {
            dest.writeInt(mMarketArea);
            dest.writeInt(mAuxPresence);
            dest.writeInt(mUsbPresence);
            dest.writeInt(mAlexaPresence);
            dest.writeInt(mExternalPorts);
            dest.writeByte(mSiriusxmPresence ? (byte) 1 : (byte) 0);
            dest.writeByte(mDabPresence ? (byte) 1 : (byte) 0);
            dest.writeInt(mAudioRepetition);
            dest.writeInt(mProjectionMode);
            dest.writeInt(mCountryCode);
            dest.writeInt(mVehicleLineConfiguration);
            dest.writeByte(mNavPresence ? (byte) 1 : (byte) 0);
            dest.writeString(mVehicleModel);
            dest.writeInt(mCanArchStatus);
            dest.writeInt(mModelYear);
        } else {
            TraceLog.log(Log.WARN, TAG, "writeToParcel: parcel value is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Read from parcel class
     * @param in : parcel object
     */
    public void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        if (in != null) {
            mMarketArea = in.readInt();
            mAuxPresence = in.readInt();
            mUsbPresence = in.readInt();
            mAlexaPresence = in.readInt();
            mExternalPorts = in.readInt();
            mSiriusxmPresence = in.readByte() != 0;
            mDabPresence = in.readByte() != 0;
            mAudioRepetition = in.readInt();
            mProjectionMode = in.readInt();
            mCountryCode = in.readInt();
            mVehicleLineConfiguration = in.readInt();
            mNavPresence = in.readByte() != 0;
            mVehicleModel = in.readString();
            mCanArchStatus = in.readInt();
            mModelYear = in.readInt();
        } else {
            TraceLog.log(Log.WARN, TAG, "readFromParcel: parcel value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get market area
     * @return int : market area
     */
    public int getMarketArea() {
        return mMarketArea;
    }

    /**
     * @brief Method to set market area
     * @param marketArea : market area
     */
    public void setMarketArea(int marketArea) {
        mMarketArea = marketArea;
    }

    /**
     * @brief Method to get aux presence
     * @return int : aux presence
     */
    public int getAuxPresence() {
        return mAuxPresence;
    }

    /**
     * @brief Method to set aux presence
     * @param auxPresence : aux presence
     */
    public void setAuxPresence(int auxPresence) {
        mAuxPresence = auxPresence;
    }

    /**
     * @brief Method to get Alexa presence
     * @return int : Alexa presence
     */
    public int getAlexaPresence() {
        return mAlexaPresence;
    }

    /**
     * @brief Method to set Alexa presence
     * @param alexaPresence : Alexa presence
     */
    public void setAlexaPresence(int alexaPresence) {
        mAlexaPresence = alexaPresence;
    }

    /**
     * @brief Method to get usb presence
     * @return int : usb presence
     */
    public int getUsbPresence() {
        return mUsbPresence;
    }

    /**
     * @brief Method to set usb presence
     * @param usbPresence : usb presence
     */
    public void setUsbPresence(int usbPresence) {
        mUsbPresence = usbPresence;
    }

    /**
     * @brief Method to get Navigation presence
     * @return boolean : Navigation presence
     */
    public boolean getNavPresence() {
        return mNavPresence;
    }

    /**
     * @brief Method to set Navigation presence
     * @param navPresence : Navigation presence
     */
    public void setNavPresence(boolean navPresence) {
        mNavPresence = navPresence;
    }

    /**
     * @brief Method to get external ports
     * @return int : external ports
     */
    public int getExternalPorts() {
        return mExternalPorts;
    }

    /**
     * @brief Method to set external ports
     * @param externalPorts : external ports
     */
    public void setExternalPorts(int externalPorts) {
        mExternalPorts = externalPorts;
    }

    /**
     * @brief Method to get Siriusxm presence.
     * @return boolean : Siriusxm presence.
     */
    public boolean getSiriusxmPresence() {
        return mSiriusxmPresence;
    }

    /**
     * @brief Method to set Siriusxm presence.
     * @param siriusxmPresence : Siriusxm presence.
     */
    public void setSiriusxmPresence(boolean siriusxmPresence) {
        mSiriusxmPresence = siriusxmPresence;
    }

    /**
     * @brief Method to get country code
     * @return int : country code
     */
    public int getCountryCode() {
        return mCountryCode;
    }

    /**
     * @brief Method to set country code
     * @param countryCode : country code
     */
    public void setCountryCode(int countryCode) {
        mCountryCode = countryCode;
    }

    /**
     * @brief Method to get audio repetition
     * @return int : audio repetition value
     */
    public int getAudioRepetition() {
        return mAudioRepetition;
    }

    /**
     * @brief Method to set audio repetition
     * @param audioRepetition : audio repetition value
     */
    public void setAudioRepetition(int audioRepetition) {
        mAudioRepetition = audioRepetition;
    }

    /**
     * @brief Method to get projection mode
     * @return int : projection mode status
     */
    public int getProjectionMode() {
        return mProjectionMode;
    }

    /**
     * @brief Method to set projection mode
     * @param projectionMode : projection mode status
     */
    public void setProjectionMode(int projectionMode) {
        mProjectionMode = projectionMode;
    }

    /**
     * @brief Method to get DAB presence.
     * @return boolean : DAB presence.
     */
    public boolean getDabPresence() {
        return mDabPresence;
    }

    /**
     * @brief Method to set DAB presence.
     * @param dabPresence : DAB presence.
     */
    public void setDabPresence(boolean dabPresence) {
        mDabPresence = dabPresence;
    }

    /**
     * @brief Method to get vehicle line configuration
     * @return int : vehicle line configuration
     */
    public int getVehicleLineConfiguration() {
        return mVehicleLineConfiguration;
    }

    /**
     * @brief Method to set vehicle line configuaration
     * @param vehicleLineConfiguration : vehicle line configuration
     */
    public void setVehicleLineConfiguration(int vehicleLineConfiguration) {
        mVehicleLineConfiguration = vehicleLineConfiguration;
    }

    /**
     * @brief Method to get vehicle model
     * @return String : vehicle model
     */
    public String getVehicleModel() {
        return mVehicleModel;
    }

    /**
     * @brief Method to set vehicle model
     * @param vehicleModel : vehicle model
     */
    public void setVehicleModel(String vehicleModel) {
        mVehicleModel = vehicleModel;
    }

    /**
     * @brief Method to CAN architecture status
     * @return boolean :CAN architecture status
     */
    public int getPNetArchStatus() {
        return mCanArchStatus;
    }

    /**
     * @brief Method to set CAN architecture status.
     * @param canArchStatus : CAN architecture status.
     */
    public void setPNetArchStatus(int canArchStatus) {
        this.mCanArchStatus = canArchStatus;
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
}
