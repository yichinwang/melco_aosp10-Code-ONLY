/*
 * @file      ArtistSongAlertInfo.java
 * @brief     This is the class for super category info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is used for holding the alert type and its values.
 */
public class ArtistSongAlertInfo implements Parcelable {

    /**
     * Member variable for keeping the mId value.
     */
    private int mId;

    /**
     * Member variable for keeping the channel number.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping the channel name.
     */
    private String mChannelName;

    /**
     * Member variable for keeping the mArtist alert.
     */
    private ArtistAlert mArtist;

    /**
     * Member variable for keeping the mSong alert.
     */
    private SongAlert mSong;

    /**
     * Member variable for keeping the type of alert.
     */
    private int mSongArtistType;

    /**
     * @brief Default constructor.
     */
    public ArtistSongAlertInfo() { }

    /**
     * @brief This method is called for get the mArtist object.
     * @return mArtist : The instance variable mArtist.
     */
    public ArtistAlert getArtist() {
        return mArtist;
    }

    /**
     * @brief This method is called for set the mArtist object.
     * @param artist : The instance variable mArtist.
     */
    public void setArtist(ArtistAlert artist) {
        mArtist = artist;
    }

    /**
     * @brief This method is called for get the mSong object.
     * @return mSong : The instance variable mSong.
     */
    public SongAlert getSong() {
        return mSong;
    }

    /**
     * @brief This method is called for set the mSong object.
     * @param song : The instance variable mSong.
     */
    public void setSong(SongAlert song) {
        mSong = song;
    }

    /**
     * @brief This method is called for get mSong or mArtist alert type.
     * @return mSongArtistType : The type of alert.
     */
    public int getSongArtistType() {
        return mSongArtistType;
    }

    /**
     * @brief This method is called for get current mId.
     * @return mId : The integer value of the mId.
     */
    public int getId() {
        return mId;
    }

    /**
     * @brief This method is called for set current mId.
     * @param id : Integer value for mId.
     */
    public void setId(int id) {
        mId = id;
    }

    /**
     * @brief This method is called for get current mId.
     * @return mChannelNumber : The integer value of the channel number.
     */
    public long getChannelNumber() {
        return mChannelNumber;
    }

    /**
     * @brief This method is called for channel number.
     * @param channelNumber : Integer value for channel number.
     */
    public void setChannelNumber(long channelNumber) {
        mChannelNumber = channelNumber;
    }

    /**
     * @brief This method is called for get current mId.
     * @return mChannelName : String value of channel name.
     */
    public String getChannelName() {
        return mChannelName;
    }
    /**
     * @brief This method is called for set current channel name.
     * @param channelName : String value for channel name.
     */
    public void setChannelName(String channelName) {
        mChannelName = Utils.getString(channelName);
    }

    /**
     * @brief This method is used to set the Song or artist type.
     * @param songArtistType : Song or artist type.
     */
    public void setSongArtistType(int songArtistType) {
        mSongArtistType = songArtistType;
    }

    /**
     * @return String value in readable format of the object.
     * @brief This method will print the object members in string format.
     */
    @Override
    public String toString() {
        return "ArtistSongAlertInfo{" +
                "mId=" + mId +
                ", mChannelNumber=" + mChannelNumber +
                ", mChannelName=" + mChannelName +
                ", mArtist=" + mArtist +
                ", mSong=" + mSong +
                ", mSongArtistType=" + mSongArtistType +
                '}';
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
        dest.writeInt(mId);
        dest.writeLong(mChannelNumber);
        dest.writeString(mChannelName);
        dest.writeParcelable(mArtist, flags);
        dest.writeParcelable(mSong, flags);
        dest.writeInt(mSongArtistType);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected ArtistSongAlertInfo(Parcel in) {
        mId = in.readInt();
        mChannelNumber = in.readLong();
        mChannelName = in.readString();
        mArtist = in.readParcelable(ArtistAlert.class.getClassLoader());
        mSong = in.readParcelable(SongAlert.class.getClassLoader());
        mSongArtistType = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<ArtistSongAlertInfo> CREATOR = new Creator<ArtistSongAlertInfo>() {
        @Override
        public ArtistSongAlertInfo createFromParcel(Parcel source) {
            return new ArtistSongAlertInfo(source);
        }

        @Override
        public ArtistSongAlertInfo[] newArray(int size) {
            return new ArtistSongAlertInfo[size];
        }
    };
}
