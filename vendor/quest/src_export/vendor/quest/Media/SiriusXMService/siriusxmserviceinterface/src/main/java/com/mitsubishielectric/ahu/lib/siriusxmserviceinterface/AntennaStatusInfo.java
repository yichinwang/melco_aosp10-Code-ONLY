/*
 * @file      AntennaStatusInfo.java
 * @brief     This is the class for Antenna status
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is get antenna status details.
 */
public class AntennaStatusInfo implements Parcelable{

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<AntennaStatusInfo> CREATOR = new Creator<AntennaStatusInfo>() {
        @Override
        public AntennaStatusInfo createFromParcel(Parcel in) {
            return new AntennaStatusInfo(in);
        }

        @Override
        public AntennaStatusInfo[] newArray(int size) {
            return new AntennaStatusInfo[size];
        }
    };

    /**
     * Member to store antenna status.
     */
    private int mAntennaStatus;

    /**
     * Member to store signal status.
     */
    private int mSignalStatus;

    /**
     * Member to store terrestrial signal.
     */
    private int mTerrestrialSignal;

    /**
     * Member to store audio decoder bitrate.
     */
    private int mAudioDecoderBitrate;

    /**
     * Member to store satellite signal.
     */
    private int mSatelliteSignal;

    /**
     * @brief  Empty constructor for ModuleVersionInfo
     */
    public AntennaStatusInfo() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected AntennaStatusInfo(Parcel in) {
        mAntennaStatus = in.readInt();
        mSignalStatus = in.readInt();
        mTerrestrialSignal = in.readInt();
        mAudioDecoderBitrate = in.readInt();
        mSatelliteSignal = in.readInt();
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param parcel : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(mAntennaStatus);
        parcel.writeInt(mSignalStatus);
        parcel.writeInt(mTerrestrialSignal);
        parcel.writeInt(mAudioDecoderBitrate);
        parcel.writeInt(mSatelliteSignal);
    }

    /**
     * @brief Method to get antenna status.
     * @return int : Returns antenna status.
     */
    public int getAntennaStatus() {
        return mAntennaStatus;
    }

    /**
     * @brief Method to set antenna status.
     * @param antennaStatus int : Antenna status.
     */
    public void setAntennaStatus(int antennaStatus) {
        mAntennaStatus = antennaStatus;
    }

    /**
     * @brief Method to get signal status.
     * @return int : Returns signal status.
     */
    public int getSignalStatus() {
        return mSignalStatus;
    }

    /**
     * @brief Method to set signal status.
     * @param signalStatus int : Signal status.
     */
    public void setSignalStatus(int signalStatus) {
        mSignalStatus = signalStatus;
    }

    /**
     * @brief Method to get Terrestrial Signal.
     * @return int : Returns Terrestrial Signal.
     */
    public int getTerrestrialSignal() {
        return mTerrestrialSignal;
    }

    /**
     * @brief Method to set Terrestrial Signal.
     * @param terrestrialSignal int : Terrestrial Signal.
     */
    public void setTerrestrialSignal(int terrestrialSignal) {
        mTerrestrialSignal = terrestrialSignal;
    }

    /**
     * @brief Method to get Audio Decoder Bitrate.
     * @return int : Returns Audio Decoder Bitrate.
     */
    public int getAudioDecoderBitrate() {
        return mAudioDecoderBitrate;
    }

    /**
     * @brief Method to set Audio Decoder Bitrate.
     * @param audioDecoderBitrate int : Audio Decoder Bitrate.
     */
    public void setAudioDecoderBitrate(int audioDecoderBitrate) {
        mAudioDecoderBitrate = audioDecoderBitrate;
    }

    /**
     * @brief Method to get Satellite Signal.
     * @return int : Returns Satellite Signal.
     */
    public int getSatelliteSignal() {
        return mSatelliteSignal;
    }

    /**
     * @brief Method to set Satellite Signal.
     * @param satelliteSignal int : Satellite Signal.
     */
    public void setSatelliteSignal(int satelliteSignal) {
        mSatelliteSignal = satelliteSignal;
    }
}
