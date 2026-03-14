/**
 * @file        SiriusxmHmiChannelData.java
 * @brief       This file contains the implementation of siriusxm channel details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jithin J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Sirius SiriusxmChannelContent class
 */
public class SiriusxmHmiChannelData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<SiriusxmHmiChannelData> CREATOR = new Creator<SiriusxmHmiChannelData>() {

        // Return the instances of  SiriusChannelContent Parcelable class.
        public SiriusxmHmiChannelData createFromParcel(Parcel source) {
            return new SiriusxmHmiChannelData(source);
        }

        //Return the the size of SiriusChannelContent
        public SiriusxmHmiChannelData[] newArray(int size) {
            return new SiriusxmHmiChannelData[size];
        }
    };

    /**
     * Member variable for keeping the channel logo.
     */
    private String mChannelLogo;

    /**
     * Member variable for keeping the home team logo.
     */
    private String mHomeTeamLogo;

    /**
     * Member variable for keeping the away team logo.
     */
    private String mAwayTeamLogo;

    /**
     * Member variable for keeping the away team nick name.
     */
    private String mAwayTeamNickName;

    /**
     * Member variable for keeping the home team nick name.
     */
    private String mHomeTeamNickName;

    /**
     * Member variable for keeping the WSID of channel.
     */
    private int mWsId;

    /**
     * Member variable for keeping the type of content.
     */
    private int mContentType;

    /**
     * Member variable for keeping the channel name.
     */
    private String mChannelName;

    /**
     * Member variable for keeping the channel number.
     */
    private long mChannelNum;

    /**
     * Member variable for keeping the home team name.
     */
    private String mHomeTeamName;

    /**
     * Member variable for keeping the away team name.
     */
    private String mAwayTeamName;

    /**
     * Member variable for keeping the away team abbreviation.
     */
    private String mAwayTeamAbvn;

    /**
     * Member variable for keeping the home team abbreviation.
     */
    private String mHomeTeamAbvn;

    /**
     * Member variable for keeping the artist name.
     */
    private String mArtist;

    /**
     * Member variable for keeping the channel description.
     */
    private String mChannelDescription;

    /**
     * Member variable for keeping the score.
     */
    private String mScore;

    /**
     * Member variable for keeping the selected category.
     */
    private int mSelectedCategory;

    /**
     * Member variable for keeping the channel availability.
     */
    private int mChannelAvailability;

    /**
     * Member variable to store away team Id.
     */
    private int mAwayTeamId;

    /**
     * Member variable to store home team Id.
     */
    private int mHomeTeamId;

    /**
     * Member variable to store awayTeam league.
     */
    private int mAwayTeamLeague;

    /**
     * Member variable to store home team league.
     */
    private int mHomeTeamLeague;

    /**
     * Member variable to store away team key;
     */
    private String mAwayTeamKey;

    /**
     * Member variable to store home team key
     */
    private String mHomeTeamKey;

    /**
     * Member variable to store mature status.
     */
    private boolean mIsMature;

    /**
     * @brief This is empty constructor for StationInfo.
     */
    public SiriusxmHmiChannelData() {
    }

    /**
     * @brief  Constructor for parcel class.
     * @param  in : parcel object.
     */
    protected SiriusxmHmiChannelData(Parcel in) {
        mWsId = in.readInt();
        mContentType = in.readInt();
        mChannelAvailability = in.readInt();
        mChannelLogo = in.readString();
        mHomeTeamLogo = in.readString();
        mAwayTeamLogo = in.readString();
        mChannelName = in.readString();
        mHomeTeamName = in.readString();
        mAwayTeamName = in.readString();
        mAwayTeamAbvn = in.readString();
        mHomeTeamAbvn = in.readString();
        mArtist = in.readString();
        mChannelDescription = in.readString();
        mScore = in.readString();
        mAwayTeamNickName = in.readString();
        mHomeTeamNickName = in.readString();
        mAwayTeamId = in.readInt();
        mHomeTeamId = in.readInt();
        mAwayTeamLeague = in.readInt();
        mHomeTeamLeague = in.readInt();
        mAwayTeamKey = in.readString();
        mHomeTeamKey = in.readString();
        mIsMature = in.readByte() != 0;
        mChannelNum = in.readLong();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Flatten this object in to a Parcel.
     * @param  parcel : The Parcel in which the object should be written.
     * @param  i : Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(mWsId);
        parcel.writeInt(mContentType);
        parcel.writeInt(mChannelAvailability);
        parcel.writeString(mChannelLogo);
        parcel.writeString(mHomeTeamLogo);
        parcel.writeString(mAwayTeamLogo);
        parcel.writeString(mChannelName);
        parcel.writeString(mHomeTeamName);
        parcel.writeString(mAwayTeamName);
        parcel.writeString(mAwayTeamAbvn);
        parcel.writeString(mHomeTeamAbvn);
        parcel.writeString(mArtist);
        parcel.writeString(mChannelDescription);
        parcel.writeString(mScore);
        parcel.writeString(mAwayTeamNickName);
        parcel.writeString(mHomeTeamNickName);
        parcel.writeInt(mAwayTeamId);
        parcel.writeInt(mHomeTeamId);
        parcel.writeInt(mAwayTeamLeague);
        parcel.writeInt(mHomeTeamLeague);
        parcel.writeString(mAwayTeamKey);
        parcel.writeString(mHomeTeamKey);
        parcel.writeByte(mIsMature ? (byte) 1 : (byte) 0);
        parcel.writeLong(mChannelNum);
    }

    /**
     * @brief  This method is called for getting logo.
     * @return String : returns channel or team logo.
     */
    public String getChannelLogo() {
        return mChannelLogo;
    }

    /**
     * @brief  This method is called for set the logo.
     * @param  logo : channel or team logo.
     */
    public void setChannelLogo(String logo) {
        mChannelLogo = logo;
    }

    /**
     * @brief  This method is called for getting WsId.
     * @return int : returns WsId.
     */
    public int getWsId() {
        return mWsId;
    }

    /**
     * @brief  This method is called for set WSID.
     * @param  wsId : wsId.
     */
    public void setWsId(int wsId) {
        mWsId = wsId;
    }

    /**
     * @brief  This method is called for getting home team logo.
     * @return String : returns home team logo.
     */
    public String getHomeTeamLogo() {
        return mHomeTeamLogo;
    }

    /**
     * @brief  This method is called for setting home team logo.
     * @param logo : home team logo.
     */
    public void setHomeTeamLogo(String logo) {
        mHomeTeamLogo = logo;
    }

    /**
     * @brief  This method is called for getting away team logo.
     * @return String : returns away team logo.
     */
    public String getAwayTeamLogo() {
        return mAwayTeamLogo;
    }

    /**
     * @brief  This method is called for setting away team logo.
     * @param logo : away team logo.
     */
    public void setAwayTeamLogo(String logo) {
        mAwayTeamLogo = logo;
    }

    /**
     * @brief  This method is called for getting content type.
     * @return int : returns content type.
     */
    public int getContentType() {
        return mContentType;
    }

    /**
     * @brief  This method is called for set the content type.
     * @param  contentType : content type.
     */
    public void setContentType(int contentType) {
        mContentType = contentType;
    }

    /**
     * @brief  This method is called for getting channel name.
     * @return String : returns channel name.
     */
    public String getChannelName() {
        return mChannelName;
    }

    /**
     * @brief  This method is called for set the band name.
     * @param  channelName : channel name.
     */
    public void setChannelName(String channelName) {
        mChannelName = channelName;
    }

    /**
     * @brief  This method is called for getting the Away team nick name.
     * @return mAwayTeamNickName : Returns Away team nick name.
     */
    public String getAwayTeamNickName() {
        return mAwayTeamNickName;
    }

    /**
     * @brief  This method is called for setting the Away team nick name.
     * @param awayTeamNickName : : Variable to set the away team nick name.
     */
    public void setAwayTeamNickName(String awayTeamNickName) {
        mAwayTeamNickName = awayTeamNickName;
    }

    /**
     * @brief  This method is called for getting the Home team nick name.
     * @return mAwayTeamNickName : Returns Home team nick name.
     */
    public String getHomeTeamNickName() {
        return mHomeTeamNickName;
    }

    /**
     * @brief  This method is called for setting the Home team nick name.
     * @param homeTeamNickName : Variable to set the home team nick name.
     */
    public void setHomeTeamNickName(String homeTeamNickName) {
        mHomeTeamNickName = homeTeamNickName;
    }

    /**
     * @brief  This method is called for getting home team name.
     * @return String : returns home team name.
     */
    public String getHomeTeamName() {
        return mHomeTeamName;
    }

    /**
     * @brief  This method is called for set the home team name.
     * @param  homeTeamName : home team name.
     */
    public void setHomeTeamName(String homeTeamName) {
        mHomeTeamName = homeTeamName;
    }

    /**
     * @brief  This method is called for getting away team name.
     * @return String : returns away team name.
     */
    public String getAwayTeamName() {
        return mAwayTeamName;
    }

    /**
     * @brief  This method is called for set the away team name.
     * @param  awayTeamName : away team name.
     */
    public void setAwayTeamName(String awayTeamName) {
        mAwayTeamName = awayTeamName;
    }

    /**
     * @brief  This method is called for getting the away team abbreviation.
     * @return String : Returns away team abbreviation.
     */
    public String getAwayTeamAbvn() {
        return mAwayTeamAbvn;
    }

    /**
     * @brief This method is called for set the away team abbreviation.
     * @param awayTeamAbvn : Away team abbreviation.
     */
    public void setAwayTeamAbvn(String awayTeamAbvn) {
        mAwayTeamAbvn = awayTeamAbvn;
    }

    /**
     * @brief  This method is called for getting the home team abbreviation.
     * @return String : Returns home team abbreviation.
     */
    public String getHomeTeamAbvn() {
        return mHomeTeamAbvn;
    }

    /**
     * @brief This method is called for set the home team abbreviation.
     * @param homeTeamAbvn : Home team abbreviation.
     */
    public void setHomeTeamAbvn(String homeTeamAbvn) {
        mHomeTeamAbvn = homeTeamAbvn;
    }

    /**
     * @brief  This method is called for getting artist name.
     * @return String : returns artist name.
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * @brief  This method is called for set the artist name.
     * @param  artist : artist name.
     */
    public void setArtist(String artist) {
        mArtist = artist;
    }

    /**
     * @brief  This method is called for getting channel description.
     * @return String : returns channel description.
     */
    public String getChannelDescription() {
        return mChannelDescription;
    }

    /**
     * @brief  This method is called for set the channel description.
     * @param  channelDescription : channel description.
     */
    public void setChannelDescription(String channelDescription) {
        mChannelDescription = channelDescription;
    }

    /**
     * @brief  This method is called for getting score
     * @return String : returns score.
     */
    public String getScore() {
        return mScore;
    }

    /**
     * @brief  This method is called for set the score.
     * @param  score : score.
     */
    public void setScore(String score) {
        mScore = score;
    }

    /**
     * @brief  This method is called for getting channel availability.
     * @return int : returns channel availability.
     */
    public int getChannelAvailability() {
        return mChannelAvailability;
    }

    /**
     * @brief  This method is called for set the channel availability.
     * @param  channelAvailability : channel availability.
     */
    public void setChannelAvailability(int channelAvailability) {
        mChannelAvailability = channelAvailability;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return int : returns the integer value corresponding to the category.
     */
    public int getSelectedCategory() {
        return mSelectedCategory;
    }

    /**
     * @brief  This method is called for setting the selected category in vehicle favorite modal.
     * @param  selectedCategory : selected category (channel/home team/away team).
     */
    public void setSelectedCategory(int selectedCategory) {
        mSelectedCategory = selectedCategory;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return long : returns the channel number .
     */
    public long getChannelNum() {
        return mChannelNum;
    }

    /**
     * @brief  This method is called for setting the channel number.
     * @param  channelNum : channel number.
     */
    public void setChannelNum(long channelNum) {
        mChannelNum = channelNum;
    }

    /**
     * @brief  This method is called for getting the away team.
     * @return int : Returns the team id.
     */
    public int getAwayTeamId() {
        return mAwayTeamId;
    }

    /**
     * @brief  This method is called for setting the away team id.
     * @param  awayTeamId : Away team id.
     */
    public void setAwayTeamId(int awayTeamId) {
        mAwayTeamId = awayTeamId;
    }

    /**
     * @brief  This method is called for getting the home team id.
     * @return int  : returns the home team id.
     */
    public int getHomeTeamId() {
        return mHomeTeamId;
    }

    /**
     * @brief  This method is called for setting the home team id.
     * @param  homeTeamId : Home team Id.
     */
    public void setHomeTeamId(int homeTeamId) {
        mHomeTeamId = homeTeamId;
    }

    /**
     * @brief  This method is called for getting the away team league.
     * @return int : Returns the away team league.
     */
    public int getAwayTeamLeague() {
        return mAwayTeamLeague;
    }

    /**
     * @brief  This method is called for setting the away team league.
     * @param  awayTeamLeague : Away team league.
     */
    public void setAwayTeamLeague(int awayTeamLeague) {
        mAwayTeamLeague = awayTeamLeague;
    }

    /**
     * @brief  This method is called for getting the home team league.
     * @return int : Returns the home team league.
     */
    public int getHomeTeamLeague() {
        return mHomeTeamLeague;
    }

    /**
     * @brief  This method is called for setting the home team league.
     * @param  homeTeamLeague : channel number.
     */
    public void setHomeTeamLeague(int homeTeamLeague) {
        mHomeTeamLeague = homeTeamLeague;
    }

    /**
     * @brief  This method is called for getting the away team key.
     * @return String : Returns the team key.
     */
    public String getAwayTeamKey() {
        return mAwayTeamKey;
    }

    /**
     * @brief  This method is called for setting the away team key.
     * @param  awayTeamKey : Away team key.
     */
    public void setAwayTeamKey(String awayTeamKey) {
        mAwayTeamKey = awayTeamKey;
    }

    /**
     * @brief  This method is called for getting the home team key.
     * @return String  : returns the home team key.
     */
    public String getHomeTeamKey() {
        return mHomeTeamKey;
    }

    /**
     * @brief  This method is called for setting the home team key.
     * @param  homeTeamKey : Home team key.
     */
    public void setHomeTeamKey(String homeTeamKey) {
        mHomeTeamKey = homeTeamKey;
    }

    /**
     * @brief This method is used to set the mature status.
     * @param isMature : Mature status of the channel.
     */
    public void setMature(boolean isMature) {
        mIsMature = isMature;
    }

    /**
     * @brief  This method is used to set the mature status.
     * @return boolean  : Returns mature status.
     */
    public boolean getMature() {
        return mIsMature;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : ChannelInfo object in human readable format.
     */
    @Override
    public String toString() {
        return "SiriusxmHmiChannelData{"
                + "mChannelNum='" + mChannelNum + '\''
                + ",mChannelName='" + mChannelName + '\''
                + ", mChannelDescription=" + mChannelDescription
                + '}';
    }

}