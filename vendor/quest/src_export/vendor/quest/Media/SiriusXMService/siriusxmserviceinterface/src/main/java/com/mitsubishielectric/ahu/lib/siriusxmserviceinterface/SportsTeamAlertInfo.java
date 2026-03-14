/*
 * @file      SportsTeamAlertInfo.java
 * @brief     This is the parcelable class for sports team alert details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the parcelable class for sports team alert details.
 */
public class SportsTeamAlertInfo implements Parcelable {

    /**
     * Member variable for keeping is favourite.
     */
    private boolean mIsFavourite;

    /**
     * Member variable for keeping the team id.
     */
    private int mTeamId;

    /**
     * Member variable for keeping the league id.
     */
    private int mLeagueId;

    /**
     * Member variable for keeping the is flash enabled.
     */
    private boolean mIsFlashEnabled;

    /**
     * Member variable for keeping the sports team name.
     */
    private String mName;

    /**
     * Member variable for keeping the sports team nick name.
     */
    private String mNickName;

    /**
     * Member variable for keeping the sports team logo uri string.
     */
    private String mLogoUriString;

    /**
     * Member variable for keeping the sports team mAbbreviation.
     */
    private String mAbbreviation;

    /**
     * @brief Default constructor.
     */
    public SportsTeamAlertInfo(){

    }

    /**
     * @brief This is method to set is favourite.
     * @param isFavourite : Sports team is favourite.
     */
    public void setIsFavourite(boolean isFavourite) {
        mIsFavourite = isFavourite;
    }

    /**
     * @brief This is method to set the team id.
     * @param teamId : Team id.
     */
    public void setTeamId(int teamId) {
        mTeamId = teamId;
    }

    /**
     * @brief This is method to set the league id.
     * @param leagueId : League id.
     */
    public void setLeagueId(int leagueId) {
        mLeagueId = leagueId;
    }

    /**
     * @brief This is method to set the sports team is flash enabled.
     * @param isFlashEnabled : Sports team is flash enabled.
     */
    public void setIsFlashEnabled(boolean isFlashEnabled) {
        mIsFlashEnabled = isFlashEnabled;
    }

    /**
     * @brief This is method to set the sports team name.
     * @param name : Sports team name.
     */
    public void setName(String name) {
        mName = Utils.getString(name);
    }

    /**
     * @brief This is method to set the sports team logo uri string.
     * @param logoUriString : Sports team logo uri string.
     */
    public void setLogoUriString(String logoUriString) {
        mLogoUriString = Utils.getString(logoUriString);
    }

    /**
     * @brief This is method to set the sports team mAbbreviation.
     * @param abbreviation : Sports team mAbbreviation.
     */
    public void setAbbreviation(String abbreviation) {
        mAbbreviation = Utils.getString(abbreviation);
    }

    /**
     * @brief  This method is called for setting sports team nick name.
     * @param nickName : variable for setting nickname.
     */
    public void setNickName(String nickName) {
        mNickName = Utils.getString(nickName);
    }

    /**
     * @brief  This method is called for getting artist name.
     * @return boolean : Returns the ArtistAlert name.
     */
    public boolean isFavourite() {
        return mIsFavourite;
    }

    /**
     * @brief  This method is called for getting team id.
     * @return int : Returns the team id.
     */
    public int getTeamId() {
        return mTeamId;
    }

    /**
     * @brief  This method is called for getting league id.
     * @return int : Returns the league id.
     */
    public int getLeagueId() {
        return mLeagueId;
    }

    /**
     * @brief  This method is called for getting is flash enabled.
     * @return boolean : Returns the boolean is flash enabled.
     */
    public boolean isFlashEnabled() {
        return mIsFlashEnabled;
    }

    /**
     * @brief  This method is called for getting sports team name.
     * @return String : Returns the sports team name.
     */
    public String getName() {
        return mName;
    }

    /**
     * @brief  This method is called for getting sports team nick name.
     * @return mNickName : Returns the nick name of sports team.
     */
    public String getNickName() {
        return mNickName;
    }

    /**
     * @brief  This method is called for sports team logo uri string.
     * @return String : Returns the sports team logo uri string.
     */
    public String getLogoUriString() {
        return mLogoUriString;
    }

    /**
     * @brief  This method is called for getting sports team mAbbreviation.
     * @return String : Returns the sports team mAbbreviation.
     */
    public String getAbbreviation() {
        return mAbbreviation;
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
        dest.writeByte(mIsFavourite ? (byte) 1 : (byte) 0);
        dest.writeInt(mTeamId);
        dest.writeInt(mLeagueId);
        dest.writeByte(mIsFlashEnabled ? (byte) 1 : (byte) 0);
        dest.writeString(mName);
        dest.writeString(mLogoUriString);
        dest.writeString(mAbbreviation);
        dest.writeString(mNickName);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected SportsTeamAlertInfo(Parcel in) {
        mIsFavourite = in.readByte() != 0;
        mTeamId = in.readInt();
        mLeagueId = in.readInt();
        mIsFlashEnabled = in.readByte() != 0;
        mName = in.readString();
        mLogoUriString = in.readString();
        mAbbreviation = in.readString();
        mNickName = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<SportsTeamAlertInfo> CREATOR = new Parcelable.Creator<SportsTeamAlertInfo>() {
        @Override
        public SportsTeamAlertInfo createFromParcel(Parcel source) {
            return new SportsTeamAlertInfo(source);
        }

        @Override
        public SportsTeamAlertInfo[] newArray(int size) {
            return new SportsTeamAlertInfo[size];
        }
    };

    /**
     * @return String : Object in readable form.
     * @brief This overridden method will convert the object to readable format.
     */
    @Override
    public String toString() {
        return "SportsTeamAlertInfo{" +
                "mIsFavourite=" + mIsFavourite +
                ", mTeamId=" + mTeamId +
                ", mLeagueId=" + mLeagueId +
                ", mIsFlashEnabled=" + mIsFlashEnabled +
                ", mName='" + mName + '\'' +
                ", mLogoUriString='" + mLogoUriString + '\'' +
                ", mAbbreviation='" + mAbbreviation + '\'' +
                ", mNickName='" + mNickName + '\'' +
                '}';
    }
}
