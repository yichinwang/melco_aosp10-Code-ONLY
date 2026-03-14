/**
 * @file      ChannelContent.java
 * @brief     This is the class for the channel content info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jithin J
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief  ChannelContent class
 */
public class ChannelContent implements Parcelable {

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
     * Member variable for keeping the WSID of channel.
     */
    private int mWSID;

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
     * Member variable for keeping the home team id.
     */
    private int mHomeTeamId;

    /**
     * Member variable for keeping the home team league.
     */
    private int mHomeTeamLeague;

    /**
     * Member variable for keeping the away team id.
     */
    private int mAwayTeamId;

    /**
     * Member variable for keeping the away team league.
     */
    private int mAwayTeamLeague;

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
    private boolean mChannelAvailability;

    /**
     * Member variable for keeping the game state.
     */
    private int mGameState;

    /**
     * Member variable for keeping current division string.
     */
    private String mCurrentDivisionString;

    /**
     * Member variable for keeping channel is free to air.
     */
    private boolean mIsFreeToAir;

    /**
     * Member variable for keeping channel is subscribed.
     */
    private boolean mIsSubscribed;

    /**
     * Member variable for keeping boolean is up sell.
     */
    private boolean mIsUpSell;

    /**
     * Member variable for keeping contextual banner.
     */
    private String mContextualBanner;

    /**
     * Member variable to store xL status.
     */
    private boolean mIsMature;

    /**
     * Member variable to store away team key;
     */
    private String mAwayTeamKey;

    /**
     * Member variable to store home team key
     */
    private String mHomeTeamKey;

    /**
     * @brief This is empty constructor for StationInfo.
     */
    public ChannelContent() {
    }

    /**
     * @brief  This method is called for getting logo.
     * @return String: returns channel or team logo.
     */
    public String getChannelLogo() {
        return mChannelLogo;
    }

    /**
     * @brief  This method is called for set the logo
     * @param  logo: channel or team logo.
     */
    public void setChannelLogo(String logo) {
        mChannelLogo = logo;
    }

    /**
     * @brief  This method is called for getting WSID.
     * @return int: returns WSID.
     */
    public int getWSID() {
        return mWSID;
    }

    /**
     * @brief  This method is called for set WSID.
     * @param  wSID: WSID.
     */
    public void setWSID(int wSID) {
        mWSID = wSID;
    }

    /**
     * @brief  This method is called for getting home team logo.
     * @return String: returns home team logo.
     */
    public String getHomeTeamLogo() {
        return mHomeTeamLogo;
    }

    /**
     * @brief  This method is called for setting home team logo.
     * @param logo: home team logo.
     */
    public void setHomeTeamLogo(String logo) {
        mHomeTeamLogo = logo;
    }

    /**
     * @brief  This method is called for getting away team logo.
     * @return String: returns away team logo.
     */
    public String getAwayTeamLogo() {
        return mAwayTeamLogo;
    }

    /**
     * @brief  This method is called for setting away team logo.
     * @param logo: away team logo.
     */
    public void setAwayTeamLogo(String logo) {
        mAwayTeamLogo = logo;
    }

    /**
     * @brief  This method is called for getting content type.
     * @return int: returns content type.
     */
    public int getContentType() {
        return mContentType;
    }

    /**
     * @brief  This method is called for set the content type.
     * @param  contentType: content type.
     */
    public void setContentType(int contentType) {
        mContentType = contentType;
    }

    /**
     * @brief  This method is called for getting channel name.
     * @return String: returns channel name.
     */
    public String getChannelName() {
        return mChannelName;
    }

    /**
     * @brief  This method is called for set the band name.
     * @param  channelName: channel name.
     */
    public void setChannelName(String channelName) {
        mChannelName = channelName;
    }

    /**
     * @brief  This method is called for getting home team name.
     * @return String: returns home team name.
     */
    public String getHomeTeamName() {
        return mHomeTeamName;
    }

    /**
     * @brief  This method is called for set the home team name.
     * @param  homeTeamName: home team name.
     */
    public void setHomeTeamName(String homeTeamName) {
        mHomeTeamName = homeTeamName;
    }

    /**
     * @brief  This method is called for getting away team name.
     * @return String: returns away team name.
     */
    public String getAwayTeamName() {
        return mAwayTeamName;
    }

    /**
     * @brief  This method is called for set the away team name.
     * @param  awayTeamName: away team name.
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
     * @return String: returns artist name.
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * @brief  This method is called for set the artist name.
     * @param  artist: artist name.
     */
    public void setArtist(String artist) {
        mArtist = artist;
    }

    /**
     * @brief  This method is called for getting channel description.
     * @return String: returns channel description.
     */
    public String getChannelDescription() {
        return mChannelDescription;
    }

    /**
     * @brief  This method is called for set the channel description.
     * @param  channelDescription: channel description.
     */
    public void setChannelDescription(String channelDescription) {
        mChannelDescription = channelDescription;
    }

    /**
     * @brief  This method is called for getting score
     * @return String: returns score.
     */
    public String getScore() {
        return mScore;
    }

    /**
     * @brief  This method is called for set the score.
     * @param  score: score.
     */
    public void setScore(String score) {
        mScore = score;
    }

    /**
     * @brief  This method is called for getting channel availability.
     * @return int: returns channel availability.
     */
    public boolean getChannelAvailability() {
        return mChannelAvailability;
    }

    /**
     * @brief  This method is called for set the channel availability.
     * @param  channelAvailability: channel availability.
     */
    public void setChannelAvailability(boolean channelAvailability) {
        mChannelAvailability = channelAvailability;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return int: returns the integer value corresponding to the category.
     */
    public int getSelectedCategory() {
        return mSelectedCategory;
    }

    /**
     * @brief  This method is called for setting the selected category in vehicle favorite modal.
     * @param  selectedCategory: selected category (channel/home team/away team).
     */
    public void setSelectedCategory(int selectedCategory) {
        mSelectedCategory = selectedCategory;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return long: returns the channel number .
     */
    public long getChannelNum() {
        return mChannelNum;
    }

    /**
     * @brief This method is called for setting the channel number.
     * @param channelNum : channel number.
     */
    public void setChannelNum(long channelNum) {
        mChannelNum = channelNum;
    }

    /**
     * @brief  This method is called for getting the game state.
     * @return int : The game state.
     */
    public int getGameState() {
        return mGameState;
    }

    /**
     * @brief This method is called for setting the game state.
     * @param gameState : The game state.
     */
    public void setGameState(int gameState) {
        mGameState = gameState;
    }

    /**
     * @brief  This method is called for getting the home team id.
     * @return int : The home team id.
     */
    public int getHomeTeamId() {
        return mHomeTeamId;
    }

    /**
     * @brief This method is called for setting the home team id.
     * @param homeTeamId : The home team id.
     */
    public void setHomeTeamId(int homeTeamId) {
        mHomeTeamId = homeTeamId;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return int : The home team league id.
     */
    public int getHomeTeamLeague() {
        return mHomeTeamLeague;
    }

    /**
     * @brief This method is called for setting the home team league id.
     * @param homeTeamLeague : The home team league id.
     */
    public void setHomeTeamLeague(int homeTeamLeague) {
        mHomeTeamLeague = homeTeamLeague;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return int : The away team id.
     */
    public int getAwayTeamId() {
        return mAwayTeamId;
    }

    /**
     * @brief This method is called for setting the away team id.
     * @param awayTeamId : The Away team league id.
     */
    public void setAwayTeamId(int awayTeamId) {
        mAwayTeamId = awayTeamId;
    }

    /**
     * @brief  This method is called for getting the selected category.
     * @return int : Returns the channel number .
     */
    public int getAwayTeamLeague() {
        return mAwayTeamLeague;
    }

    /**
     * @brief This method is called for setting the away team league.
     * @param awayTeamLeague: Away team league.
     */
    public void setAwayTeamLeague(int awayTeamLeague) {
        mAwayTeamLeague = awayTeamLeague;
    }

    /**
     * @brief This method is called for setting the current division.
     * @param currentDivisionString :  The current division string.
     */
    public void setCurrentDivisionString(String currentDivisionString) {
        mCurrentDivisionString = currentDivisionString;
    }

    /**
     * @brief  This method is called for getting the current division.
     * @return mCurrentDivisionString : The current division string.
     */
    public String getCurrentDivisionString() {
        return mCurrentDivisionString;
    }

    /**
     * @brief This method is called for setting channel is free to air.
     * @param isFreeToAir : The channel is free to air.
     */
    public void isFreeToAir(boolean isFreeToAir) {
        mIsFreeToAir = isFreeToAir;
    }

    /**
     * @brief This method is called for setting the channel is subscribed.
     * @param isSubscribed : The channel is subscribed.
     */
    public void isSubscribed(boolean isSubscribed) {
        mIsSubscribed = isSubscribed;
    }

    /**
     * @brief This method is called to set boolean is up sell.
     * @param isUpSell : Boolean is up sell.
     */
    public void setIsUpSell(boolean isUpSell) {
        mIsUpSell = isUpSell;
    }

    /**
     * @brief This method is called for get is up sell.
     * @return mIsUpSell : Boolean is up sell.
     */
    public boolean isUpSell() {
        return mIsUpSell;
    }

    /**
     * @brief  This method is called for getting channel is free to air.
     * @return isFreeToAir : The channel is free to air.
     */
    public boolean isFreeToAir() {
        return mIsFreeToAir ;
    }

    /**
     * @brief  This method is called for getting channel is subscribed.
     * @return mIsSubscribed : The channel is subscribed.
     */
    public boolean isSubscribed() {
        return mIsSubscribed ;
    }

    /**
     * @brief This method is called for setting the contextual banner.
     * @param contextualBanner : The contextual banner.
     */
    public void setContextualBanner(String contextualBanner) {
        mContextualBanner = contextualBanner;
    }

    /**
     * @brief  This method is called for getting the contextual banner.
     * @return mContextualBanner : The contextual banner.
     */
    public String getContextualBanner() {
        return mContextualBanner;
    }

    /**
     * @brief This method is called for setting mature status.
     * @param isMature : The channel comes under xL or not.
     */
    public void setIsMature(boolean isMature) {
        mIsMature = isMature;
    }

    /**
     * @brief  This method is called for getting the mature channel.
     * @return boolean : The channel is xL rated or not.
     */
    public boolean isMature() {
        return mIsMature;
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
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mChannelLogo);
        dest.writeString(this.mHomeTeamLogo);
        dest.writeString(this.mAwayTeamLogo);
        dest.writeInt(this.mWSID);
        dest.writeInt(this.mContentType);
        dest.writeString(this.mChannelName);
        dest.writeLong(this.mChannelNum);
        dest.writeString(this.mHomeTeamName);
        dest.writeString(this.mAwayTeamName);
        dest.writeString(this.mAwayTeamAbvn);
        dest.writeString(this.mHomeTeamAbvn);
        dest.writeInt(this.mHomeTeamId);
        dest.writeInt(this.mHomeTeamLeague);
        dest.writeInt(this.mAwayTeamId);
        dest.writeInt(this.mAwayTeamLeague);
        dest.writeString(this.mArtist);
        dest.writeString(this.mChannelDescription);
        dest.writeString(this.mScore);
        dest.writeInt(this.mSelectedCategory);
        dest.writeByte(this.mChannelAvailability ? (byte) 1 : (byte) 0);
        dest.writeInt(this.mGameState);
        dest.writeString(this.mCurrentDivisionString);
        dest.writeByte(this.mIsFreeToAir ? (byte) 1 : (byte) 0);
        dest.writeByte(this.mIsSubscribed ? (byte) 1 : (byte) 0);
        dest.writeByte(this.mIsUpSell ? (byte) 1 : (byte) 0);
        dest.writeString(this.mContextualBanner);
        dest.writeByte(this.mIsMature ? (byte) 1 : (byte) 0);
        dest.writeString(this.mAwayTeamKey);
        dest.writeString(this.mHomeTeamKey);
    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected ChannelContent(Parcel in) {
        this.mChannelLogo = in.readString();
        this.mHomeTeamLogo = in.readString();
        this.mAwayTeamLogo = in.readString();
        this.mWSID = in.readInt();
        this.mContentType = in.readInt();
        this.mChannelName = in.readString();
        this.mChannelNum = in.readLong();
        this.mHomeTeamName = in.readString();
        this.mAwayTeamName = in.readString();
        this.mAwayTeamAbvn = in.readString();
        this.mHomeTeamAbvn = in.readString();
        this.mHomeTeamId = in.readInt();
        this.mHomeTeamLeague = in.readInt();
        this.mAwayTeamId = in.readInt();
        this.mAwayTeamLeague = in.readInt();
        this.mArtist = in.readString();
        this.mChannelDescription = in.readString();
        this.mScore = in.readString();
        this.mSelectedCategory = in.readInt();
        this.mChannelAvailability = in.readByte() != 0;
        this.mGameState = in.readInt();
        this.mCurrentDivisionString = in.readString();
        this.mIsFreeToAir = in.readByte() != 0;
        this.mIsSubscribed = in.readByte() != 0;
        this.mIsUpSell = in.readByte() != 0;
        this.mContextualBanner = in.readString();
        this.mIsMature = in.readByte() != 0;
        this.mAwayTeamKey = in.readString();
        this.mHomeTeamKey = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<ChannelContent> CREATOR = new Creator<ChannelContent>() {
        @Override
        public ChannelContent createFromParcel(Parcel source) {
            return new ChannelContent(source);
        }

        @Override
        public ChannelContent[] newArray(int size) {
            return new ChannelContent[size];
        }
    };
}
