/**
 * @file      SiriusxmPresetInfo.java
 * @brief     This is the class for radio mixed preset structure
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio SiriusxmPresetInfo class
 */
public class SiriusxmPresetInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<SiriusxmPresetInfo> CREATOR = new Creator<SiriusxmPresetInfo>() {

        // Return the instances of  SiriusxmPresetInfo Parcelable class.
        public SiriusxmPresetInfo createFromParcel(Parcel source) {
            return new SiriusxmPresetInfo(source);
        }

        //Return the the size of SiriusxmPresetInfo
        public SiriusxmPresetInfo[] newArray(int size) {
            return new SiriusxmPresetInfo[size];
        }
    };

    /**
     * Member variable for keeping the preset index
     */
    private int mPresetIndex;

    /**
     * Member variable for keeping the band name
     */
    private int mBand;

    /**
     * Member variable for keeping the frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping the icon
     */
    private String mIcon;

    /**
     * Member variable for keeping the station name
     */
    private String mStationName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the object of SiriusxmChannelContent.
     */
    private SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Member variable for keeping the type of the Preset content.
     */
    private int mSourceType;

    /**
     * Member variable for keeping the type of the Preset key.
     */
    private int mPresetKey;

    /**
     * Variable to store BroadcastId.
     */
    private int mBroadcastId;

    /**
     * @return String: Returns the values of the member variables.
     * @brief This method is called for getting the values of member variables.
     */
    @Override
    public String toString() {
        return "SiriusxmPresetInfo{" +
                "mPresetIndex=" + mPresetIndex +
                ", mBand=" + mBand +
                ", mFrequency=" + mFrequency +
                ", mIcon='" + mIcon + '\'' +
                ", mStationName='" + mStationName + '\'' +
                ", mGenreName='" + mGenreName + '\'' +
                ", mStationIdInfo=" + mStationIdInfo +
                ", mSiriusxmChannelContent=" + mSiriusxmChannelContent +
                ", mSourceType=" + mSourceType +
                ", mPresetKey=" + mPresetKey +
                ", mBroadcastId=" + mBroadcastId +
                '}';
    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected SiriusxmPresetInfo(Parcel in) {
        mPresetIndex = in.readInt();
        mBand = in.readInt();
        mFrequency = in.readInt();
        mIcon = in.readString();
        mStationName = in.readString();
        mGenreName = in.readString();
        mStationIdInfo =  in.readParcelable(StationIdInfo.class.getClassLoader());
        mSiriusxmChannelContent = in.readParcelable(SiriusxmChannelContent.class.getClassLoader());
        mSourceType = in.readInt();
        mPresetKey = in.readInt();
        mBroadcastId = in.readInt();
    }

    /**
     * @brief  Empty constructor for SiriusxmPresetInfo
     */
    public SiriusxmPresetInfo() {
        // Empty constructor
    }

    /**
     * @brief  This method is called for getting preset index
     * @return int : returns preset index
     */
    public int getPresetIndex() {
        return mPresetIndex;
    }

    /**
     * @brief  This method is called to the preset index
     * @param  presetIndex: preset index
     */
    public void setPresetIndex(int presetIndex) {
        mPresetIndex = presetIndex;
    }

    /**
     * @brief  This method is called for getting band name
     * @return int : returns band name
     */
    public int getBand() {
        return mBand;
    }

    /**
     * @brief  This method is called to set band name
     * @param  band : band name
     */
    public void setBand(int band) {
        mBand = band;
    }

    /**
     * @brief  This method is called for getting frequency
     * @return int : returns frequency name
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief  This method is called to set frequency
     * @param  frequency : frequency name
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
    }

    /**
     * @brief  This method is called for getting icon path
     * @return String : returns icon path
     */
    public String getIcon() {
        return mIcon;
    }

    /**
     * @brief  This method is called to set station icon path
     * @param  icon : icon path
     */
    public void setIcon(String icon) {
        mIcon = Utils.getString(icon);
    }

    /**
     * @brief  This method is called for getting station name
     * @return String: returns current station name
     */
    public String getStationName() {
        return mStationName;
    }

    /**
     * @brief  This method is called to set station name
     * @param  stationName : station name
     */
    public void setStationName(String stationName) {
        mStationName = Utils.getString(stationName);
    }

    /**
     * @brief  This method is called for getting genre name
     * @return String: returns genre name
     */
    public String getGenreName() {
        return mGenreName;
    }

    /**
     * @brief  This method is called to set genre name
     * @param  genreName : genre name
     */
    public void setGenreName(String genreName) {
        mGenreName = Utils.getString(genreName);
    }

    /**
     * @brief  This method is called for getting station id info.
     * @return StationIdInfo : object of stationIdInfo.
     */
    public StationIdInfo getId() {
        return mStationIdInfo;
    }

    /**
     * @brief  This method is called for set the station id info.
     * @param  stationIdInfo : Object of stationIdInfo.
     */
    public void setId(StationIdInfo stationIdInfo) {
        mStationIdInfo = stationIdInfo;
    }

    /**
     * @brief  This method is called for getting the channel content
     * @return SiriusxmChannelContent: returns the channel content
     */
    public SiriusxmChannelContent getChannelContent() {
        return mSiriusxmChannelContent;
    }

    /**
     * @brief  This method is called for set the channel content
     * @param  siriusxmChannelContent : content type
     */
    public void setChannelContent(SiriusxmChannelContent siriusxmChannelContent) {
        mSiriusxmChannelContent = siriusxmChannelContent;
    }

    /**
     * @brief  This method is called for getting the source type
     * @return int: returns the source type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  sourceType: content type
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }

    /**
     * @brief  This method is called for getting the source type
     * @return int: returns preset key
     */
    public int getPresetKey() {
        return mPresetKey;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  presetKey : preset type
     */
    public void setPresetKey(int presetKey) {
        this.mPresetKey = presetKey;
    }

    /**
     * @brief  Method to get BroadcastId.
     * @return int : BroadcastId.
     */
    public int getBroadcastId() {
        return mBroadcastId;
    }

    /**
     * @brief Method to set BroadcastId.
     * @param broadcastId : BroadcastId.
     */
    public void setBroadcastId(int broadcastId) {
        mBroadcastId = broadcastId;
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
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mPresetIndex);
        dest.writeInt(mBand);
        dest.writeInt(mFrequency);
        dest.writeString(mIcon);
        dest.writeString(mStationName);
        dest.writeString(mGenreName);
        dest.writeParcelable(mStationIdInfo, flags);
        dest.writeParcelable(mSiriusxmChannelContent, flags);
        dest.writeInt(mSourceType);
        dest.writeInt(mPresetKey);
        dest.writeInt(mBroadcastId);
    }
}
