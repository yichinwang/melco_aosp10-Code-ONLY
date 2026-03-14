/*
 * @file      MetaData.java
 * @brief     This is the class for meta data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief MetaData class model class for meta data for direct tune.
 */
public class MetaData implements Parcelable {

    /**
     * Member variable for keeping the track name.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping the track name.
     */
    private String mTrackName;

    /**
     * Member variable for keeping the artist name.
     */
    private String mArtistName;

    /**
     * @brief This is the parametrized constructor for MetadataInfo.
     * @param channelNumber  : Playing program channel number.
     * @param trackName      : Playing program track name.
     * @param artistName     : Playing program artist name.
     */
    public MetaData(long channelNumber, String trackName, String artistName) {
        mChannelNumber = channelNumber;
        mTrackName = trackName;
        mArtistName = artistName;
    }

    /**
     * @brief This is the parametrized constructor for MetadataInfo.
     * @param trackName  : Playing program track name.
     * @param artistName : Playing program artist name.
     */
    public MetaData( String trackName, String artistName) {
        mTrackName = trackName;
        mArtistName = artistName;
    }

    /**
     * @brief Default constructor.
     */
    public MetaData() {
    }

    /**
     * @brief  This method is called for getting track name.
     * @return String : Returns the Track name.
     */
    public String getTrackName() {
        return mTrackName;
    }

    /**
     * @brief This is method to set the track name.
     * @param trackName : Track name.
     */
    public void setTrackName(String trackName) {
        mTrackName = Utils.getString(trackName);
    }

    /**
     * @brief  This method is called for getting artist name.
     * @return String : Returns the ArtistAlert name.
     */
    public String getArtistName() {
        return mArtistName;
    }

    /**
     * @brief  This method is called for getting channel number.
     * @return String : Returns the channel number.
     */
    public long getChannelNumber() {
        return mChannelNumber;
    }

    /**
     * @brief  This method is called for setting channel number.
     * @param  channelNumber : The channel number.
     */
    public void setChannelNumber(long channelNumber) {
        mChannelNumber = channelNumber;
    }

    /**
     * @brief This methos is called for set artist name.
     * @param artistName : ArtistAlert name.
     */
    public void setArtistName(String artistName) {
        mArtistName = Utils.getString(artistName);
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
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
        dest.writeLong(mChannelNumber);
        dest.writeString(mTrackName);
        dest.writeString(mArtistName);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected MetaData(Parcel in) {
        mChannelNumber = in.readLong();
        mTrackName = in.readString();
        mArtistName = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<MetaData> CREATOR = new Parcelable.Creator<MetaData>() {
        @Override
        public MetaData createFromParcel(Parcel source) {
            return new MetaData(source);
        }

        @Override
        public MetaData[] newArray(int size) {
            return new MetaData[size];
        }
    };

    /**
     * @brief  This overridden method will convert the object to readable format.
     * @return String : Object in readable form.
     */
    @Override
    public String toString() {
        return "MetaData{" +
                "mChannelNumber='" + mChannelNumber + '\'' +
                "mTrackName='" + mTrackName + '\'' +
                ", mArtistName='" + mArtistName + '\'' +
                '}';
    }
}
