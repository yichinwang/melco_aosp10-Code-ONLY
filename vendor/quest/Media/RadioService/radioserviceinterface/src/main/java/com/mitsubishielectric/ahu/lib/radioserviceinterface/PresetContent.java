package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class PresetContent implements Parcelable
{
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
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<PresetContent> CREATOR = new Creator<PresetContent>() {

        // Return the instances of  PresetContent Parcelable class.
        public PresetContent createFromParcel(Parcel source) {
            return new PresetContent(source);
        }

        //Return the the size of PresetContent
        public PresetContent[] newArray(int size) {
            return new PresetContent[size];
        }
    };

    /**
     * @brief This is empty constructor for PresetContent.
     */
    public PresetContent() {
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected PresetContent(Parcel in) {
        mStationInfo = in.readParcelable(StationInfo.class.getClassLoader());
        mChannelContent = in.readParcelable(ChannelContent.class.getClassLoader());
        mSourceType = in.readInt();
    }


    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Flatten this object in to a Parcel.
     * @param  parcel: The Parcel in which the object should be written.
     * @param  i: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(mSourceType);
        parcel.writeParcelable(mStationInfo, i);
        parcel.writeParcelable(mChannelContent, i);
    }

    /**
     * @brief  This method is called for getting the content type
     * @return String: returns the content type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  contentType: content type
     */
    public void setSourceType(int contentType) {
        mSourceType = contentType;
    }

    /**
     * @brief  This method is called for getting the content type
     * @return String: returns the content type
     */
    public StationInfo getStationInfo() {
        return mStationInfo;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  stationInfo: station info
     */
    public void setStationInfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     * @brief  This method is called for getting the content type
     * @return String: returns the content type
     */
    public ChannelContent getChannelContent() {
        return mChannelContent;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  contentType: content type
     */
    public void setSetChannelContent(ChannelContent contentType) {
        mChannelContent = contentType;
    }
}
