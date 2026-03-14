/**
 * @file      StationInfo.java
 * @brief     This is the class for radio station information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio StationInfo class
 */
public class StationInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<StationInfo> CREATOR = new Creator<StationInfo>() {

        // Return the instances of  StationInfo Parcelable class.
        public StationInfo createFromParcel(Parcel source) {
            return new StationInfo(source);
        }

        //Return the the size of StationInfo
        public StationInfo[] newArray(int size) {
            return new StationInfo[size];
        }
    };

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mId;

    /**
     * Member variable for keeping the band mode
     */
    private int mBandMode;

    /**
     * Member variable for keeping the frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping the station name.
     */
    private String mStationName;

    /**
     * Member variable for keeping the short station name.
     */
    private String mStationShortName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the signal strength
     */
    private int mSignalStrength;

    /**
     * Member variable for keeping information about traffic program.
     */
    private boolean mTp;

    /**
     * @brief  This is the parametrized constructor for StationInfo
     * @param  bandMode: current radio band
     * @param  freq: station frequency
     * @param  programType: program played in the station
     * @param  displayFreq: displaying frequency
     * @param  stationName: radio station name
     * @param  genreName: playing station genre name
     * @param  signalStrength: playing station signal strength
     */

    /**
     * @brief This is empty constructor for StationInfo.
     */
    public StationInfo() {
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBandMode : " + mBandMode);
        strBuffer.append(", mFrequency : " + mFrequency);
        strBuffer.append(", mStationName : " + mStationName);
        strBuffer.append(", mStationShortName : " +mStationShortName);
        strBuffer.append(", mGenreName : " +mGenreName);
        strBuffer.append(", mId : " + mId);
        strBuffer.append(", mSignalStrength : " + mSignalStrength);
        strBuffer.append(", mTp : " + mTp);
        return strBuffer.toString();
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected StationInfo(Parcel in) {
        mBandMode = in.readInt();
        mFrequency = in.readInt();
        mStationName = in.readString();
        mStationShortName = in.readString();
        mGenreName = in.readString();
        mId = in.readParcelable(StationIdInfo.class.getClassLoader());
        mSignalStrength = in.readInt();
        mTp = in.readInt() == 1;
    }

    /**
     * @brief  This method is called for getting station name.
     * @return String: returns station name.
     */
    public String getStationName() {
        return mStationName;
    }

    /**
     * @brief  This method is called for set the station name.
     * @param  stationName: Station name
     */
    public void setStationName(String stationName) {
        mStationName = Utils.getString(stationName);
    }

    /**
     * @brief  This method is called for getting frequency
     * @return int: returns frequency
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief  This method is called for set the frequency
     * @param  frequency: frequency
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
    }

    /**
     * @brief  This method is called for getting short station name.
     * @return String: returns short station name.
     */
    public String getStationShortName() {
        return mStationShortName;
    }

    /**
     * @brief  This method is called for set the short station name.
     * @param  stationShortName: Short station name.
     */
    public void setStationShortName(String stationShortName) {
        mStationShortName = Utils.getString(stationShortName);
    }

    /**
     * @brief  This method is called for getting genre name
     * @return String: returns genre name
     */
    public String getGenreName() {
        return mGenreName;
    }

    /**
     * @brief  This method is called for set the genre name
     * @param  genreName: genre name
     */
    public void setGenreName(String genreName) {
        mGenreName = Utils.getString(genreName);
    }

    /**
     * @brief  This method is called for getting band name
     * @return int: returns band name
     */
    public int getBandMode() {
        return mBandMode;
    }

    /**
     * @brief  This method is called for set the band name
     * @param  bandMode: band name
     */
    public void setBandMode(int bandMode) {
        mBandMode = bandMode;
    }

    /**
     * @brief  This method is called for getting station id info.
     * @return StationIdInfo: object of stationIdInfo.
     */
    public StationIdInfo getId() {
        return mId;
    }

    /**
     * @brief  This method is called for set the station id info.
     * @param  stationIdInfo: Object of stationIdInfo.
     */
    public void setId(StationIdInfo stationIdInfo) {
        mId = stationIdInfo;
    }

    /**
     * @brief  This method is called for getting signal strength
     * @return int : returns signal strength
     */
    public int getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief  This method is called for set the signal strength
     * @param  signalStrength : signal strength
     */
    public void setSignalStrength(int signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief  This method is to get traffic programme information.
     * @return boolean : Returns traffic program.
     */
    public boolean getTp() {
        return mTp;
    }

    /**
     * @brief This method is to set traffic program information.
     * @param tp : Boolean value to represent traffic program.
     */
    public void setTp(boolean tp) {
        mTp = tp;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Flatten this object in to a Parcel.
     * @param  dest: The Parcel in which the object should be written.
     * @param  flags: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mBandMode);
        dest.writeInt(mFrequency);
        dest.writeString(mStationName);
        dest.writeString(mStationShortName);
        dest.writeString(mGenreName);
        dest.writeParcelable(mId, flags);
        dest.writeInt(mSignalStrength);
        dest.writeInt(mTp ? 1 : 0);
    }
}
