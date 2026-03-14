/**
 * @file      CategoryInfo.java
 * @brief     This is the class for super category info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class ForYouInfo implements Parcelable {

    /**
     * Member variable for keeping the For You tile type info details.
     */
    private String mForYouTileType;

    /**
     * Member variable for keeping the channel info details.
     */
    private String mContextualBanner;

    /**
     * Member variable for keeping the channel category.
     */
    private String mChannelCategory;

    /**
     * Member variable for keeping the channel descriptions.
     */
    private String mChannelDescription;

    /**
     * Member variable for keeping the channel name.
     */
    private String mChannelName;

    /**
     * Member variable for keeping the channel category.
     */
    private String mChannelLogoUri;

    /**
     * Member variable for keeping the game progress-ie, pre game, in progress, final.
     */
    private String mGameState;

    /**
     * Member variable for keeping the away team abbreviation.
     */
    private String mAwayTeamName;

    /**
     * Member variable for keeping the home team abbreviation.
     */
    private String mHomeTeamName;

    /**
     * Member variable for keeping the away team abbreviation.
     */
    private String mAwayTeamAbvn;

    /**
     * Member variable for keeping the home team abbreviation.
     */
    private String mHomeTeamAbvn;

    /**
     * Member variable for keeping away team logo.
     */
    private String mAwayTeamLogoUri;

    /**
     * Member variable for keeping home team logo.
     */
    private String mHomeTeamLogoUri;

    /**
     * Member variable for keeping home team logo.
     */
    private String mTileBackgroundUri;

    /**
     * Member variable for keeping the current division.
     */
    private String mCurrentDivison;

    /**
     * Member variable for keeping the album PDT.
     */
    private String mAlbumPDT;

    /**
     * Member variable for keeping the artist PDT.
     */
    private String mArtistPDT;

    /**
     * Member variable for keeping game start time.
     */
    private String mGameStartTime;

    /**
     * Member variable for keeping sports away team score.
     */
    private long mAwayTeamScore;

    /**
     * Member variable for keeping sports home team score.
     */
    private long mHomeTeamScore;

    /**
     * Member variable for keeping display channel number.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping boolean is free to air.
     */
    private boolean mIsFreeToAir;

    /**
     * Member variable for keeping boolean is subscribed.
     */
    private boolean mIsSubscribed;

    /**
     * Member variable for keeping boolean is up sell.
     */
    private boolean mIsUpSell;

    /**
     * Member variable for keeping the channel subName.
     */
    private String mShortName;

    /**
     * @brief The default constructor.
     */
    public ForYouInfo() {
    }

    /**
     * @brief This method is called for get contextual banner.
     */
    public String getContextualBanner() {
        return mContextualBanner;
    }

    /**
     * @brief This method is called for set the contextual banner.
     * @param contextualBanner : String contextual banner.
     */
    public void setContextualBanner(String contextualBanner) {
        mContextualBanner = Utils.getString(contextualBanner);
    }

    /**
     * @brief  This method is called for getting channel category.
     * @return String : Returns channel category.
     */
    public String getChannelCategory() {
        return mChannelCategory;
    }

    /**
     * @brief This method is called for setting channel category.
     * @param channelCategory : Channel category.
     */
    public void setChannelCategory(String channelCategory) {
        mChannelCategory = Utils.getString(channelCategory);
    }

    /**
     * @breif  This method is called for getting the channel descriptions.
     * @return String : Returns the Channel descriptions.
     */
    public String getChannelDescription() {
        return mChannelDescription;
    }

    /**
     * @brief This method is called for set the channel descriptions.
     * @param channelDescription : Channel descriptions.
     */
    public void setChannelDescription(String channelDescription) {
        mChannelDescription = Utils.getString(channelDescription);
    }

    /**
     * @brief  This method is called for getting channel name.
     * @return String : Returns the Channel name to display.
     */
    public String getChannelName() {
        return mChannelName;
    }

    /**
     * @brief This method is called for set the channel name.
     * @param channelName : Channel name.
     */
    public void setChannelName(String channelName) {
        mChannelName = Utils.getString(channelName);
    }

    /**
     * @brief This method is called for get channel logo uri.
     */
    public String getChannelLogoUri() {
        return mChannelLogoUri;
    }

    /**
     * @brief  This method is called for getting game state.
     * @return String : Returns game state.
     */
    public String getGameState() {
        return mGameState;
    }

    /**
     * @brief This method is called for set game state.
     * @param gameState : Game state.
     */
    public void setGameState(String gameState) {
        mGameState = Utils.getString(gameState);
    }

    /**
     * @brief This method is called for set the channel logo uri.
     * @param channelLogoUri : Channel logo uri.
     */
    public void setChannelLogoUri(String channelLogoUri) {
        mChannelLogoUri = Utils.getString(channelLogoUri);
    }

    /**
     * @brief  This method is called for getting the away team name.
     * @return String : Returns away team name.
     */
    public String getAwayTeamName() {
        return mAwayTeamName;
    }

    /**
     * @brief This method is called for set the away team name.
     * @param awayTeamName : Away team name.
     */
    public void setAwayTeamName(String awayTeamName) {
        mAwayTeamName = Utils.getString(awayTeamName);
    }

    /**
     * @brief  This method is called for getting the home team name.
     * @return String : Returns home team name.
     */
    public String getHomeTeamName() {
        return mHomeTeamName;
    }

    /**
     * @brief This method is called for set the home team name.
     * @param homeTeamName : Home team name.
     */
    public void setHomeTeamName(String homeTeamName) {
        mHomeTeamName = Utils.getString(homeTeamName);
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
        mAwayTeamAbvn = Utils.getString(awayTeamAbvn);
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
        mHomeTeamAbvn = Utils.getString(homeTeamAbvn);
    }

    /**
     * @brief  This method is called for getting away team logo file location.
     * @return String : Returns away logo file location.
     */
    public String getAwayTeamLogoUri() {
        return mAwayTeamLogoUri;
    }

    /**
     * @brief This method is called for set away team logo file location.
     * @param awayTeamLogoUri : Away team logo file location.
     */
    public void setAwayTeamLogoUri(String awayTeamLogoUri) {
        mAwayTeamLogoUri = Utils.getString(awayTeamLogoUri);
    }

    /**
     * @brief  This method is called for getting home team logo file location.
     * @return String : Returns home logo file location.
     */
    public String getHomeTeamLogoUri() {
        return mHomeTeamLogoUri;
    }

    /**
     * @brief This method is called for set home team logo file location.
     * @param homeTeamLogoUri : Home logo file location.
     */
    public void setHomeTeamLogoUri(String homeTeamLogoUri) {
        mHomeTeamLogoUri = Utils.getString(homeTeamLogoUri);
    }

    /**
     * @brief  This method is called for getting tile background file location.
     * @return String : Tile background file location.
     */
    public String getTileBackgroundUri() {
        return mTileBackgroundUri;
    }

    /**
     * @brief This method is called for set tile background file location.
     * @param tileBackgroundUri : Tile background file location.
     */
    public void setTileBackgroundUri(String tileBackgroundUri) {
        mTileBackgroundUri = Utils.getString(tileBackgroundUri);
    }

    /**
     * @brief  This method is called for getting the for You tile type.
     * @return String : Return "channel" or "sports".
     */
    public String getForYouTileType() {
        return mForYouTileType;
    }

    /**
     * @brief This method is called for set tile background file location.
     * @param forYouTileType : Set tile type as "channel" or "sports".
     */
    public void setForYouTileType(String forYouTileType) {
        mForYouTileType = Utils.getString(forYouTileType);
    }

    /**
     * @brief  This method is called for getting the current division.
     * @return String : Return the current division.
     */
    public String getCurrentDivison() {
        return mCurrentDivison;
    }

    /**
     * @brief This method is called for setting the current division.
     * @param currentDivison : String contains the current division.
     */
    public void setCurrentDivison(String currentDivison) {
        mCurrentDivison = Utils.getString(currentDivison);
    }

    /**
     * @brief  This method is called for getting the album PDT.
     * @return String : Return the album PDT.
     */
    public String getAlbumPDT() {
        return mAlbumPDT;
    }

    /**
     * @brief This method is called for setting the album PDT.
     * @param albumPDT : String with album PDT.
     */
    public void setAlbumPDT(String albumPDT) {
        mAlbumPDT = Utils.getString(albumPDT);
    }

    /**
     * @brief  This method is called for getting the artist PDT.
     * @return String : Return the artist PDT.
     */
    public String getArtistPDT() {
        return mArtistPDT;
    }

    /**
     * @brief This method is called for setting the artist PDT.
     * @param artistPDT : String with artist PDT.
     */
    public void setArtistPDT(String artistPDT) {
        mArtistPDT = Utils.getString(artistPDT);
    }

    /**
     * @brief  This method is called for getting game start time.
     * @return String : Returns game time.
     */
    public String getGameStartTime() {
        return mGameStartTime;
    }

    /**
     * @brief This method is called for set game start time.
     * @param gameStartTime : Game time.
     */
    public void setGameStartTime(String gameStartTime) {
        mGameStartTime = Utils.getString(gameStartTime);
    }

    /**
     * @brief  This method is called for getting away game score.
     * @return String : Returns away team score.
     */
    public long getAwayTeamScore() {
        return mAwayTeamScore;
    }

    /**
     * @brief This method is called for set away game score.
     * @param awayTeamScore : Away team score.
     */
    public void setAwayTeamScore(long awayTeamScore) {
        mAwayTeamScore = awayTeamScore;
    }

    /**
     * @brief  This method is called for getting home game score.
     * @return String : Returns home team score.
     */
    public long getHomeTeamScore() {
        return mHomeTeamScore;
    }

    /**
     * @brief This method is called for set home game score.
     * @param homeTeamScore : Home team score.
     */
    public void setHomeTeamScore(long homeTeamScore) {
        mHomeTeamScore = homeTeamScore;
    }

    /**
     * @brief  This method is called for getting channel number.
     * @return long : Returns the Channel number.
     */
    public long getChannelNumber() {
        return mChannelNumber;
    }

    /**
     * @brief This method is called for set the channel number.
     * @param channelNumber : Channel number.
     */
    public void setChannelNumber(long channelNumber) {
        mChannelNumber = channelNumber;
    }

    /**
     * @brief This method is called for get is free to air.
     * @return boolean : The boolean value containing is free to air.
     */
    public boolean isFreeToAir() {
        return mIsFreeToAir;
    }

    /**
     * @brief This method is called for set is free to air.
     * @param isFreeToAir : The boolean value containing is free to air.
     */
    public void setIsFreeToAir(boolean isFreeToAir) {
        mIsFreeToAir = isFreeToAir;
    }

    /**
     * @brief This method is called for get is subscribed.
     * @return boolean : The boolean value containing is subscribed.
     */
    public boolean isSubscribed() {
        return mIsSubscribed;
    }

    /**
     * @brief This method is called for set is subscribed.
     * @param isSubscribed : The boolean value containing is subscribed.
     */
    public void setIsSubscribed(boolean isSubscribed) {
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
     * @brief This method is called for get channel short name.
     * @return mShortName : channel short name
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * @brief This method is called for set channel short name.
     * @param shortName : channel short name
     */
    public void setShortName(String shortName) {
        mShortName = shortName;
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    public ForYouInfo(Parcel in) {
        mChannelCategory = in.readString();
        mChannelDescription = in.readString();
        mChannelName = in.readString();
        mChannelLogoUri = in.readString();
        mContextualBanner = in.readString();
        mGameState = in.readString();
        mHomeTeamName = in.readString();
        mAwayTeamName = in.readString();
        mHomeTeamAbvn = in.readString();
        mAwayTeamAbvn = in.readString();
        mHomeTeamLogoUri = in.readString();
        mAwayTeamLogoUri = in.readString();
        mTileBackgroundUri = in.readString();
        mForYouTileType = in.readString();
        mCurrentDivison = in.readString();
        mAlbumPDT = in.readString();
        mArtistPDT = in.readString();
        mGameStartTime = in.readString();
        mAwayTeamScore = in.readLong();
        mHomeTeamScore = in.readLong();
        mChannelNumber = in.readLong();
        mIsFreeToAir = in.readByte() != 0;
        mIsSubscribed = in.readByte() != 0;
        mIsUpSell = in.readByte() != 0;
        mShortName = in.readString();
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
        dest.writeString(mChannelCategory);
        dest.writeString(mChannelDescription);
        dest.writeString(mChannelName);
        dest.writeString(mChannelLogoUri);
        dest.writeString(mContextualBanner);
        dest.writeString(mGameState);
        dest.writeString(mHomeTeamName);
        dest.writeString(mAwayTeamName);
        dest.writeString(mHomeTeamAbvn);
        dest.writeString(mAwayTeamAbvn);
        dest.writeString(mHomeTeamLogoUri);
        dest.writeString(mAwayTeamLogoUri);
        dest.writeString(mTileBackgroundUri);
        dest.writeString(mForYouTileType);
        dest.writeString(mCurrentDivison);
        dest.writeString(mAlbumPDT);
        dest.writeString(mArtistPDT);
        dest.writeString(mGameStartTime);
        dest.writeLong(mAwayTeamScore);
        dest.writeLong(mHomeTeamScore);
        dest.writeLong(mChannelNumber);
        dest.writeByte(mIsFreeToAir ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsSubscribed ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsUpSell ? (byte) 1 : (byte) 0);
        dest.writeString(mShortName);
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<ForYouInfo> CREATOR = new Creator<ForYouInfo>() {

        /**
         * @brief  create instances of ForYouInfo Parcelable class.
         * @param  in : parcel object.
         * @return ForYouInfo : return the instance of CategoryInfo Parcelable class.
         */
        @Override
        public ForYouInfo createFromParcel(Parcel in) {
            return new ForYouInfo(in);
        }

        /**
         * @brief  create instances of ForYouInfo Parcelable class.
         * @param  size : size of array.
         * @return ForYouInfo[] : return new array of CategoryInfo Parcelable class.
         */
        @Override
        public ForYouInfo[] newArray(int size) {
            return new ForYouInfo[size];
        }
    };

    /**
     * @return String : ForYouInfo object in human readable format.
     * @brief This method will print the field in readable format.
     */
    @Override
    public String toString() {
        return "ForYouInfo{" +
                "mForYouTileType='" + mForYouTileType + '\'' +
                ", mContextualBanner='" + mContextualBanner + '\'' +
                ", mChannelCategory='" + mChannelCategory + '\'' +
                ", mChannelDescription='" + mChannelDescription + '\'' +
                ", mChannelName='" + mChannelName + '\'' +
                ", mChannelLogoUri='" + mChannelLogoUri + '\'' +
                ", mGameState='" + mGameState + '\'' +
                ", mAwayTeamName='" + mAwayTeamName + '\'' +
                ", mHomeTeamName='" + mHomeTeamName + '\'' +
                ", mAwayTeamAbvn='" + mAwayTeamAbvn + '\'' +
                ", mHomeTeamAbvn='" + mHomeTeamAbvn + '\'' +
                ", mAwayTeamLogoUri='" + mAwayTeamLogoUri + '\'' +
                ", mHomeTeamLogoUri='" + mHomeTeamLogoUri + '\'' +
                ", mTileBackgroundUri='" + mTileBackgroundUri + '\'' +
                ", mCurrentDivison='" + mCurrentDivison + '\'' +
                ", mAlbumPDT='" + mAlbumPDT + '\'' +
                ", mArtistPDT='" + mArtistPDT + '\'' +
                ", mGameStartTime='" + mGameStartTime + '\'' +
                ", mAwayTeamScore=" + mAwayTeamScore +
                ", mHomeTeamScore=" + mHomeTeamScore +
                ", mChannelNumber=" + mChannelNumber +
                ", mIsFreeToAir=" + mIsFreeToAir +
                ", mIsSubscribed=" + mIsSubscribed +
                ", mIsUpSell=" + mIsUpSell +
                ", mShortName='" + mShortName +
        '}';
    }
}
