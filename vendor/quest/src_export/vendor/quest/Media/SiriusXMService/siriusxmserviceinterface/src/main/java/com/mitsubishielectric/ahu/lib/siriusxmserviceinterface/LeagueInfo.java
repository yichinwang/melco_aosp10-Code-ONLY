/*
 * @file      LeagueInfo.aidl
 * @brief     This is the parcelable class for LeagueInfo which store league details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the parcelable class for LeagueInfo which store league details.
 */
public class LeagueInfo implements Parcelable {

    /**
     * Member variable for keeping league id.
     */
    private int mLeagueId;

    /**
     * Member variable for keeping league mName.
     */
    private String mName;

    /**
     * Member variable for keeping league mShortName.
     */
    private String mShortName;

    /**
     * Member variable for keeping the logo uri string.
     */
    private String mLogoUriString;

    /**
     * @brief Default constructor.
     */
    public LeagueInfo() {
    }

    /**
     * @brief This is method to set the league id.
     * @param leagueId : League id.
     */
    public void setLeagueId(int leagueId) {
        mLeagueId = leagueId;
    }

    /**
     * @brief This is method to set the league mName.
     * @param name : League mName.
     */
    public void setName(String name) {
        mName = Utils.getString(name);
    }

    /**
     * @brief This is method to set the league mShortName.
     * @param name : League mName.
     */
    public void setShortName(String name) {
        mShortName = Utils.getString(name);
    }

    /**
     * @brief This is method to set the league logo uri string.
     * @param logoUriString : The league logo uri string.
     */
    public void setLogoUriString(String logoUriString) {
        mLogoUriString = Utils.getString(logoUriString);
    }

    /**
     * @brief  This method is called for getting league id.
     * @return int : Returns league id.
     */
    public int getLeagueId() {
        return mLeagueId;
    }

    /**
     * @brief  This method is called for getting league mName.
     * @return String : Returns the league mName.
     */
    public String getName() {
        return mName;
    }

    /**
     * @brief  This method is called for getting league mShortName.
     * @return String : Returns the league mShortName.
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * @brief  This method is called for getting league logo uri string.
     * @return String : Returns the league logo uri string.
     */
    public String getLogoUriString() {
        return mLogoUriString;
    }

    /**
     * @brief  This overridden method will convert the object to readable format.
     * @return String : Object in readable form.
     */
    @Override
    public String toString() {
        return "LeagueInfo{" +
                "mLeagueId=" + mLeagueId +
                ", mName='" + mName + '\'' +
                ", mShortName='" + mShortName + '\'' +
                ", mLogoUriString='" + mLogoUriString + '\'' +
                '}';
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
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
        dest.writeInt(mLeagueId);
        dest.writeString(mName);
        dest.writeString(mShortName);
        dest.writeString(mLogoUriString);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected LeagueInfo(Parcel in) {
        mLeagueId = in.readInt();
        mName = in.readString();
        mShortName = in.readString();
        mLogoUriString = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<LeagueInfo> CREATOR = new Creator<LeagueInfo>() {
        @Override
        public LeagueInfo createFromParcel(Parcel source) {
            return new LeagueInfo(source);
        }

        @Override
        public LeagueInfo[] newArray(int size) {
            return new LeagueInfo[size];
        }
    };
}
