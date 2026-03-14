/**
 * @file      PresetInfo.java
 * @brief     This is the class for radio mixed preset structure
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio PresetInfo class
 */
public class  PresetInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<PresetInfo> CREATOR = new Creator<PresetInfo>() {

        // Return the instances of  PresetInfo Parcelable class.
        public PresetInfo createFromParcel(Parcel source) {
            return new PresetInfo(source);
        }

        //Return the the size of PresetInfo
        public PresetInfo[] newArray(int size) {
            return new PresetInfo[size];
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
     * Variable to represent short label.
     */
    private String mStationShortName;

    /**
     * Member variable for keeping the genre name
     */
    private String mGenreName;

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the object of StationInfo.
     */
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the object of ChannelContent.
     */
    private ChannelContent mChannelContent;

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
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mPresetIndex : " + mPresetIndex);
        strBuffer.append(", mBand : " + mBand );
        strBuffer.append(", mFrequency : " +  mFrequency);
        strBuffer.append(", mIcon : " + mIcon);
        strBuffer.append(", mStationName : " + mStationName);
        strBuffer.append(", mStationInfo : " + mStationInfo);
        strBuffer.append(", mGenreName : " + mGenreName);
        strBuffer.append(", mStationShortName : " + mStationShortName);
        strBuffer.append(", mBroadcastId : " + mBroadcastId);
        return strBuffer.toString();
    }

    /**
     * @brief  Empty constructor for PresetInfo
     */
    public PresetInfo() {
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
        mIcon = icon;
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
        mStationName = stationName;
    }

    /**
     * @brief  Method to get Short label.
     * @return String: short label.
     */
    public String getStationShortName() {
        return mStationShortName;
    }

    /**
     * @brief Method to set Short label.
     * @param stationShortName : short label.
     */
    public void setStationShortName(String stationShortName) {
        this.mStationShortName = stationShortName;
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
        mGenreName = genreName;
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
     * @brief  This method is called for getting station info.
     * @return StationInfo: object of StationInfo.
     */
    public StationInfo getStationinfo() {
        return mStationInfo;
    }

    /**
     *@brief This method is called for set the station info.
     *@param stationInfo : Object of stationInfo.
     */
    public void setStationinfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     * @brief  This method is called for getting the channel content
     * @return ChannelContent: returns the channel content
     */
    public ChannelContent getChannelContent() {
        return mChannelContent;
    }

    /**
     * @brief  This method is called for set the channel content
     * @param  channelContent: content type
     */
    public void setChannelContent(ChannelContent channelContent) {
        mChannelContent = channelContent;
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
        dest.writeString(mStationShortName);
        dest.writeParcelable(mStationIdInfo, flags);
        dest.writeParcelable(mStationInfo, flags);
        dest.writeParcelable(mChannelContent, flags);
        dest.writeInt(mSourceType);
        dest.writeInt(mPresetKey);
        dest.writeInt(mBroadcastId);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: Parcel object.
     */
    protected PresetInfo(Parcel in) {
        mPresetIndex = in.readInt();
        mBand = in.readInt();
        mFrequency = in.readInt();
        mIcon = in.readString();
        mStationName = in.readString();
        mGenreName = in.readString();
        mStationShortName = in.readString();
        mStationIdInfo =  in.readParcelable(StationIdInfo.class.getClassLoader());
        mStationInfo =  in.readParcelable(StationInfo.class.getClassLoader());
        mChannelContent = in.readParcelable(ChannelContent.class.getClassLoader());
        mSourceType = in.readInt();
        mPresetKey = in.readInt();
        mBroadcastId = in.readInt();
    }
}
