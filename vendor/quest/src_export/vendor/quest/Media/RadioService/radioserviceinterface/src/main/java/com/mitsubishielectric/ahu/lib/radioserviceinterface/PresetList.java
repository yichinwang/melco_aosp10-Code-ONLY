/**
 * @file       PresetList.java
 * @brief      This class is for storing preset list in Radio
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is for storing database values.
 */
public class PresetList implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *         field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<PresetList> CREATOR = new Creator<PresetList>() {

        // Return the instances of  PresetInfo Parcelable class.
        public PresetList createFromParcel(Parcel source) {
            return new PresetList(source);
        }

        // Return the the size of PresetInfo
        public PresetList[] newArray(int size) {
            return new PresetList[size];
        }
    };

    /**
     * Variable to keep channel content.
     */
    private ChannelContent mChannelContent;

    /**
     * Variable to keep source type.
     */
    private int mSourceType;

    /**
     * Variable to represent radio band.
     */
    private int mBand;

    /**
     * Variable to represent radio frequency.
     */
    private int mFrequency;

    /**
     * Variable to represent radio preset index. This is the primary key.
     */
    private int mPresetIndex;

    /**
     * Member variable for keeping the object of StationIdInfo.
     */
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the object of StationInfo.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to represent station icon.
     */
    private String mIcon;

    /**
     * Variable to represent station name.
     */
    private String mStationName;

    /**
     * Variable to represent short label.
     */
    private String mStationShortName;

    /**
     * Variable to represent Genre name.
     */
    private String mGenreName;

    /**
     * Variable to represent Preset key.
     */
    private int mPresetKey;

    /**
     * Variable to store BroadcastId.
     */
    private int mBroadcastId;

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected PresetList(Parcel in) {
        TraceLog.entryLog();
        mPresetIndex = in.readInt();
        mBand = in.readInt();
        mFrequency = in.readInt();
        mBroadcastId = in.readInt();
        mIcon = in.readString();
        mStationName = in.readString();
        mGenreName = in.readString();
        mStationIdInfo =  in.readParcelable(StationIdInfo.class.getClassLoader());
        mStationInfo =  in.readParcelable(StationInfo.class.getClassLoader());
        mSourceType = in.readInt();
        mChannelContent = in.readParcelable(ChannelContent.class.getClassLoader());
        mPresetKey = in.readInt();
        mStationShortName = in.readString();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for presetList class.
     */
    public PresetList() {
        TraceLog.entryLog();
    }

    /**
     * @brief  Method to return band of preset.
     * @return int: station band.
     */
    public int getBand() {
        return mBand;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "PresetList{"
                + "mBand=" + mBand
                + ", mFrequency=" + mFrequency
                + ", mPresetIndex=" + mPresetIndex
                + ", mSourceType=" + mSourceType
                + ", mChannelContent=" + mChannelContent
                + ", mStationIdInfo=" + mStationIdInfo
                + ", mStationInfo=" + mStationInfo
                + ", mIcon='" + mIcon
                + ", mStationName='" + mStationName
                + ", mGenreName='" + mGenreName
                + ", mBroadcastId='" + mBroadcastId + '\''
                + ", mStationShortName=" + mStationShortName
                + '}';
    }

    /**
     * @brief Method set band of preset.
     * @param band : current band.
     */
    public void setBand(int band) {
        this.mBand = band;
    }

    /**
     * @brief  Method to return type of preset.
     * @return int : type.
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief Method set type of preset.
     * @param type : type.
     */
    public void setSourceType(int type) {
        this.mSourceType = type;
    }

    /**
     * @brief  Method to return frequency of preset.
     * @return int : frequency.
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief Method set frequency of preset.
     * @param frequency : frequency.
     */
    public void setFrequency(int frequency) {
        this.mFrequency = frequency;
    }

    /**
     * @brief  Method get preset Index.
     * @return int : presetIndex.
     */
    public int getPresetIndex() {
        return mPresetIndex;
    }

    /**
     * @brief Method get preset Index.
     * @param presetIndex : preset index value.
     */
    public void setPresetIndex(int presetIndex) {
        this.mPresetIndex = presetIndex;
    }

    /**
     * @brief  Method to get Icon.
     * @return String : Icon path.
     */
    public String getIcon() {
        return mIcon;
    }

    /**
     * @brief Method to set Icon.
     * @param icon : Icon.
     */
    public void setIcon(String icon) {
        this.mIcon = icon;
    }

    /**
     * @brief  Method to get Station name.
     * @return String: station name.
     */
    public String getStationName() {
        return mStationName;
    }

    /**
     * @brief Method to set Station name.
     * @param stationName : station name.
     */
    public void setStationName(String stationName) {
        this.mStationName = stationName;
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
     * @brief  Method to get genre name.
     * @return String : genre name.
     */
    public String getGenreName() {
        return mGenreName;
    }

    /**
     * @brief Method to set genre name.
     * @param genreName : genre name.
     */
    public void setGenreName(String genreName) {
        this.mGenreName = genreName;
    }

    /**
     * @brief  This method is called for getting station id info.
     * @return StationIdInfo: object of stationIdInfo.
     */
    public StationIdInfo getId() {
        return mStationIdInfo;
    }

    /**
     *@brief This method is called for set the station id info.
     *@param stationIdInfo : Object of stationIdInfo.
     */
    public void setId(StationIdInfo stationIdInfo) {
        mStationIdInfo = stationIdInfo;
    }

    /**
     * @brief  This method is called for getting station info.
     * @return StationInfo: object of StationInfo.
     */
    public StationInfo getStationInfo() {
        return mStationInfo;
    }

    /**
     *@brief This method is called for set the station info.
     *@param stationInfo : Object of stationInfo.
     */
    public void setStationInfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     *@brief This method is called for get channel content.
     *@return ChannelContent: object of ChannelContent.
     */
    public ChannelContent getChannelContent() {
        return mChannelContent;
    }

    /**
     *@brief This method is called for set the station id info.
     *@param channelContent : Object of ChannelContent.
     */
    public void setChannelContent(ChannelContent channelContent) {
        this.mChannelContent = channelContent;
    }

    /**
     *@brief This method is called for get channel content.
     *@return int : preset key.
     */
    public int getPresetKey() {
        return mPresetKey;
    }

    /**
     *@brief This method is called for set the station id info.
     *@param presetKey : preset key.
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
     * @brief  Describe the kinds of special objects contained in this
     *         Parcelable instance's marshaled representation.
     * @return int : Value zero.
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
        dest.writeInt(mPresetIndex);
        dest.writeInt(mBand);
        dest.writeInt(mFrequency);
        dest.writeInt(mBroadcastId);
        dest.writeString(mIcon);
        dest.writeString(mStationName);
        dest.writeString(mGenreName);
        dest.writeParcelable(mStationIdInfo, flags);
        dest.writeParcelable(mStationInfo, flags);
        dest.writeInt(mSourceType);
        dest.writeParcelable(mChannelContent, flags);
        dest.writeInt(mPresetKey);
        dest.writeString(mStationShortName);
        TraceLog.exitLog();
    }
}
