/*
 * @file      SiriusxmPresetContent.java
 * @brief     This is the class for Siriusxm Preset Content.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class SiriusxmPresetContent implements Parcelable
{
    /**
     * Member variable for keeping the object of StationInfo.
     */
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the object of SiriusChannelContent.
     */
    private SiriusxmChannelContent mChannelContent;

    /**
     * Member variable for keeping the type of the Preset content.
     */
    private int mSourceType;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<SiriusxmPresetContent> CREATOR = new Creator<SiriusxmPresetContent>() {

        // Return the instances of  SiriusxmPresetContent Parcelable class.
        public SiriusxmPresetContent createFromParcel(Parcel source) {
            return new SiriusxmPresetContent(source);
        }

        //Return the the size of SiriusxmPresetContent
        public SiriusxmPresetContent[] newArray(int size) {
            return new SiriusxmPresetContent[size];
        }
    };

    /**
     * @brief This is empty constructor for SiriusxmPresetContent.
     */
    public SiriusxmPresetContent() {
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected SiriusxmPresetContent(Parcel in) {
        mSourceType = in.readInt();
        mStationInfo = in.readParcelable(StationInfo.class.getClassLoader());
        mChannelContent = in.readParcelable(SiriusxmChannelContent.class.getClassLoader());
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
    public SiriusxmChannelContent getChannelContent() {
        return mChannelContent;
    }

    /**
     * @brief  This method is called for set the content type
     * @param  contentType: content type
     */
    public void setSetChannelContent(SiriusxmChannelContent contentType) {
        mChannelContent = contentType;
    }
}
