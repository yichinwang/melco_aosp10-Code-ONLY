/*
 * @file      Song.java
 * @brief     This is the class for super category info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief SongAlert class model class for song alert.
 */
public class SongAlert implements Parcelable {

    /**
     * Member variable for keeping the song name.
     */
    private String mSongName;

    /**
     * Member variable for keeping the booleam is alert enabled.
     */
    private boolean mIsAlertEnabled;

    /**
     * Member variable for keeping the boolean is alert available.
     */
    private boolean mIsAlertAvailable;

    /**
     * @brief Default constructor.
     */
    public SongAlert() {}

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
        dest.writeString(mSongName);
        dest.writeByte(mIsAlertEnabled ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsAlertAvailable ? (byte) 1 : (byte) 0);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    private SongAlert(Parcel in) {
        mSongName = in.readString();
        mIsAlertEnabled = in.readByte() != 0;
        mIsAlertAvailable = in.readByte() != 0;
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<SongAlert> CREATOR = new Parcelable.Creator<SongAlert>() {
        @Override
        public SongAlert createFromParcel(Parcel source) {
            return new SongAlert(source);
        }

        @Override
        public SongAlert[] newArray(int size) {
            return new SongAlert[size];
        }
    };

    /**
     * @brief This method is called for get song name.
     * @return String : The string containing the song name.
     */
    public String getSongName() {
        return mSongName;
    }

    /**
     * @brief This method is called for set song name.
     * @param songName : The string containing the song name.
     */
    public void setSongName(String songName) {
        mSongName = Utils.getString(songName);
    }

    /**
     * @brief This method is called for get is alert enabled.
     * @return boolean : The boolean value containing is alert enabled.
     */
    public boolean isAlertEnabled() {
        return mIsAlertEnabled;
    }

    /**
     * @brief This method is called for set is alert enabled.
     * @param alertEnabled : The boolean value containing is alert enabled.
     */
    public void setAlertEnabled(boolean alertEnabled) {
        mIsAlertEnabled = alertEnabled;
    }

    /**
     * @brief This method is called for get is alert available.
     * @return boolean : The boolean value containing is alert available.
     */
    public boolean isAlertAvailable() {
        return mIsAlertAvailable;
    }

    /**
     * @brief This method is called for set is alert available.
     * @param alertAvailable : The boolean value containing is alert available.
     */
    public void setAlertAvailable(boolean alertAvailable) {
        mIsAlertAvailable = alertAvailable;
    }

    /**
     * @brief This method will print the object members in string format.
     * @return String value in readable format of the object.
     */
    @Override
    public String toString() {
        return "SongAlert{" +
                "mSongName=" + mSongName +
                ", mIsAlertEnabled=" + mIsAlertEnabled +
                ", mIsAlertAvailable=" + mIsAlertAvailable +
                '}';
    }

}