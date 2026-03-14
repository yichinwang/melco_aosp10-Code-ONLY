/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import com.fca.uconnect.managers.IAudioManager.RadioDataSystem;

import com.fca.uconnect.PropertyNotSupported;

import android.os.Parcelable;
import android.os.Parcel;

public final class ParcelRadioDataSystem implements RadioDataSystem, Parcelable {

    private String mRadioID;
    private String mProgramID;
    private long mRequestTime;
    private String mTimezone;
    private double mGpsLatitude;
    private double mGpsLongitude;
    private String mAudioMetadata;

    // Constants for ParcelRadioDataSystem logging
    private static final String LOG_RADIO_ID           = " radioID:";
    private static final String LOG_PROGRAM_ID         = " programID:";
    private static final String LOG_REQUEST_TIME       = " requestTime:";
    private static final String LOG_TIMEZONE           = " timezone:";
    private static final String LOG_AUDIO_META_DATA    = " audioMetaData:";

    public ParcelRadioDataSystem() {  }

    private ParcelRadioDataSystem(Parcel in) {
        mRadioID = in.readString();
        mProgramID = in.readString();
        mRequestTime = in.readLong();
        mTimezone = in.readString();
        mGpsLatitude = in.readDouble();
        mGpsLongitude = in.readDouble();
        mAudioMetadata = in.readString();
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mRadioID);
        out.writeString(mProgramID);
        out.writeLong(mRequestTime);
        out.writeString(mTimezone);
        out.writeDouble(mGpsLatitude);
        out.writeDouble(mGpsLongitude);
        out.writeString(mAudioMetadata);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<ParcelRadioDataSystem> CREATOR
            = new Parcelable.Creator<ParcelRadioDataSystem>() {
        public ParcelRadioDataSystem createFromParcel(Parcel in) {
            return new ParcelRadioDataSystem(in);
        }

        public ParcelRadioDataSystem[] newArray(int size) {
            return new ParcelRadioDataSystem[size];
        }
    };

    @Override
    public String getRadioID() throws PropertyNotSupported {
        return mRadioID;
    }

    @Override
    public String getProgramID() throws PropertyNotSupported {
        return mProgramID;
    }

    @Override
    public long getRequestTime() throws PropertyNotSupported {
        return mRequestTime;
    }

    @Override
    public String getTimezone() throws PropertyNotSupported {
        return mTimezone;
    }

    @Override
    public double getGPSLatitude() throws PropertyNotSupported {
        return mGpsLatitude;
    }

    @Override
    public double getGPSLongitude() throws PropertyNotSupported {
        return mGpsLongitude;
    }

    @Override
    public String getAudioMetadata() throws PropertyNotSupported {
        return mAudioMetadata;
    }

    public void setRadioID(String radioID) {
        mRadioID = radioID;
    }

    public void setProgramID(String programID) {
        mProgramID = programID;
    }

    public void setRequestTime(long requestTime) {
        mRequestTime = requestTime;
    }

    public void setTimezone(String timezone) {
        mTimezone = timezone;
    }

    public void setGPSLatitude(double gpsLatitude) {
        mGpsLatitude = gpsLatitude;
    }

    public void setGPSLongitude(double gpsLongitude) {
        mGpsLongitude = gpsLongitude;
    }

    public void setAudioMetadata(String audioMetadata) {
        mAudioMetadata = audioMetadata;
    }

    /**
     * Method allows to receive following data of RadioDataSystem:
     * radioID, programID, requestTime, timezone, audioMetadata.
     * This method will be used for logging and because of this we do not write
     * GPSLatitude and GPSLongtitude (GPS position logging is prohibited).
     */
    @Override
    public String toString() {
        // we will not modify string, so there is no need to create StringBuilder
        // compiler will use StringBuilder automatically
        return  LOG_RADIO_ID + mRadioID +
                LOG_PROGRAM_ID + mProgramID +
                LOG_REQUEST_TIME + mRequestTime +
                LOG_TIMEZONE + mTimezone +
                LOG_AUDIO_META_DATA + mAudioMetadata;
    }
}
