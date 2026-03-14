/*
 * @file      NowPlayingSportsTeamAlertInfo.java
 * @brief     This is the class is used for now playing sports team details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the class is used for now playing sports team details.
 */
public class NowPlayingSportsTeamAlertInfo implements Parcelable {

    /**
     * Member variable for keeping the home team details.
     */
    private SportsTeamAlertInfo mHomeTeam;

    /**
     * Member variable for keeping the away team details.
     */
    private SportsTeamAlertInfo mAwayTeam;

    /**
     * Member variable for keeping current sports alert count.
     */
    private long mAlertCount;

    /**
     * Member variable for keeping flag for home team set or not.
     */
    private boolean mIsSetHomeTeam;

    /**
     * Member variable for keeping flag for away team set or not.
     */
    private boolean mIsSetAwayTeam;

    /**
     * Member variable for keeping flag for count set or not.
     */
    private boolean mIsSetAlertCount;

    /**
     * @brief This is the default constructor for MetadataInfo.
     */
    public NowPlayingSportsTeamAlertInfo() {
        mIsSetHomeTeam = false;
        mIsSetAwayTeam = false;
        mIsSetAlertCount = false;
        mAlertCount = -1;
    }

    /**
     * @brief This is method to set the sport home team.
     * @param homeTeam : Sport home team.
     */
    public void setHomeTeam(SportsTeamAlertInfo homeTeam) {
        mHomeTeam = homeTeam;
    }

    /**
     * @brief This is method to set sport away team.
     * @param awayTeam : Sport away team.
     */
    public void setAwayTeam(SportsTeamAlertInfo awayTeam) {
        mAwayTeam = awayTeam;
    }

    /**
     * @brief This is method to set sports alert count.
     * @param alertCount : Alert count.
     */
    public void setAlertCount(long alertCount) {
        mAlertCount = alertCount;
        setIsSetAlertCount(true);
    }

    /**
     * @brief This is method to set the sport home team filled or not.
     * @param isHomeTeamFilled : Sport home team.
     */
    public void setIsSetHomeTeam(boolean isHomeTeamFilled) {
        mIsSetHomeTeam = isHomeTeamFilled;
    }

    /**
     * @brief This is method to set sport away team filled or not.
     * @param isAwayTeamFilled : Is alert count set flag.
     */
    public void setIsSetAwayTeam(boolean isAwayTeamFilled) {
        mIsSetAwayTeam = isAwayTeamFilled;
    }

    /**
     * @brief This is method to set flag is alert count set flag.
     * @param isAlertCountFilled : Is alert count set flag.
     */
    public void setIsSetAlertCount(boolean isAlertCountFilled) {
        mIsSetAlertCount = isAlertCountFilled;
    }

    /**
     * @brief  This method is called for getting is home team data filled.
     * @return boolean : The flag is home team data filled.
     */
    public boolean isSetHomeTeam() {
        return mIsSetHomeTeam;
    }

    /**
     * @brief  This method is called for getting is away team data filled.
     * @return boolean : The flag is away team data filled.
     */
    public boolean isSetAwayTeam() {
        return mIsSetAwayTeam;
    }

    /**
     * @brief  This method is called for getting flag is alert count set.
     * @return boolean : Tha flag is alert count set.
     */
    public boolean isSetAlertCount() {
        return mIsSetAlertCount;
    }

    /**
     * @brief  This method is called for getting home team info object.
     * @return SportsTeamAlertInfo : the home team info object.
     */
    public SportsTeamAlertInfo getHomeTeam() {
        return mHomeTeam;
    }

    /**
     * @brief  This method is called for getting away team info object.
     * @return SportsTeamAlertInfo : The away team info object.
     */
    public SportsTeamAlertInfo getAwayTeam() {
        return mAwayTeam;
    }

    /**
     * @brief  This method is called for getting alert count.
     * @return long : The sports team alert count.
     */
    public long getAlertCount() {
        return mAlertCount;
    }

    /**
     * @brief This method used to check all async item are filled or not.
     * @return boolean : True if all sync data is filled otherwise false.
     */
    public boolean isReady() {
        return mIsSetAwayTeam && mIsSetHomeTeam && mIsSetAlertCount;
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
        dest.writeParcelable(this.mHomeTeam, flags);
        dest.writeParcelable(this.mAwayTeam, flags);
        dest.writeLong(this.mAlertCount);
        dest.writeByte(this.mIsSetHomeTeam ? (byte) 1 : (byte) 0);
        dest.writeByte(this.mIsSetAwayTeam ? (byte) 1 : (byte) 0);
        dest.writeByte(this.mIsSetAlertCount ? (byte) 1 : (byte) 0);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected NowPlayingSportsTeamAlertInfo(Parcel in) {
        this.mHomeTeam = in.readParcelable(SportsTeamAlertInfo.class.getClassLoader());
        this.mAwayTeam = in.readParcelable(SportsTeamAlertInfo.class.getClassLoader());
        this.mAlertCount = in.readLong();
        this.mIsSetHomeTeam = in.readByte() != 0;
        this.mIsSetAwayTeam = in.readByte() != 0;
        this.mIsSetAlertCount = in.readByte() != 0;
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<NowPlayingSportsTeamAlertInfo> CREATOR = new Creator<NowPlayingSportsTeamAlertInfo>() {
        @Override
        public NowPlayingSportsTeamAlertInfo createFromParcel(Parcel source) {
            return new NowPlayingSportsTeamAlertInfo(source);
        }

        @Override
        public NowPlayingSportsTeamAlertInfo[] newArray(int size) {
            return new NowPlayingSportsTeamAlertInfo[size];
        }
    };

    /**
     * @brief This overridden method will convert the object to readable format.
     * @return String : Object in readable form.
     */
    @Override
    public String toString() {
        return "NowPlayingSportsTeamAlertInfo{" +
                "mHomeTeam=" + mHomeTeam.toString() +
                ", mAwayTeam=" + mAwayTeam.toString() +
                ", mAlertCount=" + mAlertCount +
                ", mIsSetHomeTeam=" + mIsSetHomeTeam +
                ", mIsSetAwayTeam=" + mIsSetAwayTeam +
                ", mIsSetAlertCount=" + mIsSetAlertCount +
                '}';
    }
}
