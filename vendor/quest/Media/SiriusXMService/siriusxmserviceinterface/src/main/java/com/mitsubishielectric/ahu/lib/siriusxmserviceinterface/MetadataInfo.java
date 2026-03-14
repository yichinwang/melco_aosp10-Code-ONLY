/**
 * @file      MetadataInfo.java
 * @brief     This is the class for siriusxm meta data info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Siriusxm MetadataInfo class.
 */
public class MetadataInfo implements Parcelable {

    /**
     * Member variable for keeping the title name.
     */
    private String mTrackName;

    /**
     * Member variable for keeping the artist name.
     */
    private String mArtistName;

    /**
     * Member variable for keeping the album name.
     */
    private String mAlbumArt;

    /**
     * Member variable for keeping sports visitor team score.
     */
    private String mGameVisitorScore;

    /**
     * Member variable for keeping sports home team score.
     */
    private String mGameHomeScore;

    /**
     * Member variable for keeping game time.
     */
    private String mGameTime;

    /**
     * Member variable for keeping sports type-ie, professional or college.
     */
    private String mSportsType;

    /**
     * Member variable for keeping the game progress-ie, pre game, in progress, final.
     */
    private String mGameState;

    /**
     * Member variable for keeping visitors team logo.
     */
    private String mVisitorLogo;

    /**
     * Member variable for keeping home team logo.
     */
    private String mHomeLogo;

    /**
     * Member variable for keeping whether the visitor team favorite or not.
     */
    private boolean mVisitorIsFavorite;

    /**
     * Member variable for keeping whether the home team favorite or not.
     */
    private boolean mHomeIsFavorite;

    /**
     * Member variable for keeping the visitor team abbreviation.
     */
    private String mAwayTeamName;

    /**
     * Member variable for keeping the away team nick name.
     */
    private String mAwayTeamNickName;

    /**
     * Member variable for keeping the home team nick name.
     */
    private String mHomeTeamNickName;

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
     * Member variable for keeping the audio feed status
     * ie, which teams audio feed is currently playing.
     */
    private int mAudioFeedStatus;

    /**
     * Member variable for keeping the possession status of ball (for NFL Games).
     */
    private int mPossessionStatus;

    /**
     * Member variable for keeping top bottom indication (for MLB Games).
     */
    private int mTopBottomStatus;

    /**
     * Member variable for keeping the channel category.
     */
    private String mChannelCategory;

    /**
     * Member variable for keeping type of channel ie,live or sports.
     */
    private int mChannelType;

    /**
     * Member variable for keeping the live sports event title.
     */
    private String mSportsEventText;

    /**
     * Member variable for keeping display channel number.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping boolean is subscribed.
     */
    private boolean mIsSubscribed;

    /**
     * Member variable for keeping boolean is up sell.
     */
    private boolean mIsUpSell;

    /**
     * Member variable for keeping boolean is free to air.
     */
    private boolean mIsFreeToAir;

    /**
     * Member variable for keeping the audio feed home channel number.
     */
    private long mHomeAudioFeedChannel;

    /**
     * Member variable for keeping the audio feed home channel number.
     */
    private long mAwayAudioFeedChannel;

    /**
     * Member variable for keeping is forward skip available.
     */
    private boolean isBackwardSkipAllowed;

    /**
     * Member variable for keeping is backward skip available.
     */
    private boolean isForwardSkipAllowed;

    /**
     * Member variable keeping home data set or not.
     */
    private boolean isHomeDataReady;

    /**
     * Member variable keeping away data set or not.
     */
    private boolean isAwayDataReady;

    /**
     * Member variable keeping home team id.
     */
    private int mHomeId;

    /**
     * Member variable keeping home league id.
     */
    private int mHomeLeagueId;

    /**
     * Member variable keeping away team id.
     */
    private int mAwayId;

    /**
     * Member variable keeping away league id.
     */
    private int mAwayLeagueId;

    /**
     * Member variable for keeping league logo.
     */
    private String mLeagueLogo;

    /**
     * Member variable for keeping away team key.
     */
    private String mAwayKey;

    /**
     * Member variable for keeping home team key.
     */
    private String mHomeKey;

    /**
     * @brief The default constructor.
     */
    public MetadataInfo() {
        isHomeDataReady = false;
        isAwayDataReady = false;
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
     * @brief This methos is called for set artist name.
     * @param artistName : ArtistAlert name.
     */
    public void setArtistName(String artistName) {
        mArtistName = Utils.getString(artistName);
    }

    /**
     * @brief  This method is called for getting album icon.
     * @return String : returns the Album icon.
     */
    public String getAlbumArt() {
        return mAlbumArt;
    }

    /**
     * @brief This method is called for set the album icon.
     * @param albumArt : Album icon.
     */
    public void setAlbumArt(String albumArt) {
        mAlbumArt = Utils.getString(albumArt);
    }

    /**
     * @brief  This method is called for getting visitor game score.
     * @return String : Returns visitor team score.
     */
    public String getGameVisitorScore() {
        return mGameVisitorScore;
    }

    /**
     * @brief This method is called for set visitor game score.
     * @param gameVisitorScore : Visitor team score.
     */
    public void setGameVisitorScore(String gameVisitorScore) {
        mGameVisitorScore = Utils.getString(gameVisitorScore);
    }

    /**
     * @brief  This method is called for getting home game score.
     * @return String : Returns home team score.
     */
    public String getGameHomeScore() {
        return mGameHomeScore;
    }

    /**
     * @brief This method is called for set home game score.
     * @param gameHomeScore : Home team score.
     */
    public void setGameHomeScore(String gameHomeScore) {
        mGameHomeScore = Utils.getString(gameHomeScore);
    }

    /**
     * @brief  This method is called for getting game time.
     * @return String : Returns game time.
     */
    public String getGameTime() {
        return mGameTime;
    }

    /**
     * @brief This method is called for set game time.
     * @param gameTime : Game time.
     */
    public void setGameTime(String gameTime) {
        mGameTime = Utils.getString(gameTime);
    }

    /**
     * @brief  This method is called for getting sports type.
     * @return String : Returns sports type.
     */
    public String getSportsType() {
        return mSportsType;
    }

    /**
     * @brief This method is called for set sports type.
     * @param sportsType : Sports type.
     */
    public void setSportsType(String sportsType) {
        mSportsType = Utils.getString(sportsType);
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
     * @brief  This method is called for getting visitor team logo file location.
     * @return String : Returns visitor logo file location.
     */
    public String getVisitorLogo() {
        return mVisitorLogo;
    }

    /**
     * @brief This method is called for set visitor team logo file location.
     * @param visitorLogo : Visitor logo file location.
     */
    public void setVisitorLogo(String visitorLogo) {
        mVisitorLogo = Utils.getString(visitorLogo);
    }

    /**
     * @brief  This method is called for getting home team logo file location.
     * @return String : Returns home logo file location.
     */
    public String getHomeLogo() {
        return mHomeLogo;
    }

    /**
     * @brief This method is called for set home team logo file location.
     * @param homeLogo : Home logo file location.
     */
    public void setHomeLogo(String homeLogo) {
        mHomeLogo = Utils.getString(homeLogo);
    }

    /**
     * @brief  This method is called for getting visitor team favorite status.
     * @return String : Returns visitor team favorite status.
     */
    public boolean getVisitorIsfavorite() {
        return mVisitorIsFavorite;
    }

    /**
     * @brief This method is called for set visitor team favorite status.
     * @param visitorIsfavorite : Visitor team favorite status.
     */
    public void setVisitorIsfavorite(boolean visitorIsfavorite) {
        mVisitorIsFavorite = visitorIsfavorite;
    }

    /**
     * @brief  This method is called for getting visitor team favorite status.
     * @return String : Returns visitor team favorite status.
     */
    public boolean getHomeIsFavorite() {
        return mHomeIsFavorite;
    }

    /**
     * @brief This method is called for set visitor team favorite status.
     * @param visitorIsfavorite : Visitor team favorite status.
     */
    public void setHomeIsFavorite(boolean visitorIsfavorite) {
        mHomeIsFavorite = visitorIsfavorite;
    }

    /**
     * @brief  This method is called for getting the visitor team abbreviation.
     * @return String : Returns visitor team abbreviation.
     */
    public String getAwayTeamName() {
        return mAwayTeamName;
    }

    /**
     * @brief This method is called for set the visitor team abbreviation.
     * @param awayTeamName : Visitor team abbreviation.
     */
    public void setAwayTeamName(String awayTeamName) {
        mAwayTeamName = Utils.getString(awayTeamName);
    }

    /**
     * @brief  This method is called for getting the home team abbreviation.
     * @return String : Returns home team abbreviation.
     */
    public String getHomeTeamName() {
        return mHomeTeamName;
    }

    /**
     * @brief This method is called for set the home team abbreviation.
     * @param homeTeamName : Home team abbreviation.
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
     * @brief  This method is called for getting away team nick name.
     * @return mAwayTeamNickName : Returns away team nick name.
     */
    public String getAwayTeamNickName() {
        return mAwayTeamNickName;
    }

    /**
     * @brief  This method is called for setting away team nick name.
     * @param awayTeamNickName : Nick name of away team.
     */
    public void setAwayTeamNickName(String awayTeamNickName) {
        mAwayTeamNickName = awayTeamNickName;
    }

    /**
     * @brief  This method is called for getting home team nick name.
     * @return mHomeTeamNickName : Returns home team nick name.
     */
    public String getHomeTeamNickName() {
        return mHomeTeamNickName;
    }

    /**
     * @brief  This method is called for setting home team nick name.
     * @param homeTeamNickName : Nick name of Home team.
     */
    public void setHomeTeamNickName(String homeTeamNickName) {
        mHomeTeamNickName = homeTeamNickName;
    }

    /**
     * @brief  This method is called for getting audio feed status.
     * @return String : Returns home team abbreviation.
     */
    public int getAudioFeedStatus() {
        return mAudioFeedStatus;
    }

    /**
     * @brief This method is called for set the home team abbreviation.
     * @param audioFeedStatus : Home team abbreviation.
     */
    public void setAudioFeedStatus(int audioFeedStatus) {
        mAudioFeedStatus = audioFeedStatus;
    }

    /**
     * @brief  This method is called for getting possession status of ball.
     * @return String : Returns possession status.
     */
    public int getPossessionStatus() {
        return mPossessionStatus;
    }

    /**
     * @brief This method is called for set possession status of ball.
     * @param possessionStatus : Possession status.
     */
    public void setPossessionStatus(int possessionStatus) {
        mPossessionStatus = possessionStatus;
    }
    /**
     * @brief  This method is called for getting top bottom indication status.
     * @return String : Returns top bottom indication.
     */
    public int getTopBottomStatus() {
        return mTopBottomStatus;
    }

    /**
     * @brief This method is called for set top bottom indication status.
     * @param topBottomStatus : Top bottom indication.
     */
    public void setTopBottomStatus(int topBottomStatus) {
        mTopBottomStatus = topBottomStatus;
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
     * @brief This method is called for get channel type.
     */
    public int getChannelType() {
        return mChannelType;
    }

    /**
     * @brief This method is called for set the channel type.
     * @param channelType : Channel type.
     */
    public void setChannelType(int channelType) {
        mChannelType = channelType;
    }

    /**
     * @brief This method is called for getting the live sports event name
     */
    public String getSportsEventText() {
        return mSportsEventText;
    }

    /**
     * @brief This method is called for setting the live sports event name.
     * @param sportsEventText : Live sports event name.
     */
    public void setSportsEventText(String sportsEventText) {
        mSportsEventText = Utils.getString(sportsEventText);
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
     * @brief  This method is used to get the home audio feed channel number.
     * @return mHomeAudioFeedChannel : The home audio feed channel number.
     */
    public long getHomeAudioFeedChannel() {
        return mHomeAudioFeedChannel;
    }

    /**
     * @brief  This method is used to set the home audio feed channel number.
     * @param  homeAudioFeedChannel : The home audio feed channel number.
     */
    public void setHomeAudioFeedChannel(long homeAudioFeedChannel) {
        mHomeAudioFeedChannel = homeAudioFeedChannel;
    }

    /**
     * @brief  This method is used to get the away audio feed channel number.
     * @return mHomeAudioFeedChannel : The away audio feed channel number.
     */
    public long getAwayAudioFeedChannel() {
        return mAwayAudioFeedChannel;
    }

    /**
     * @brief  This method is used to set the away audio feed channel number.
     * @param  awayAudioFeedChannel : The away audio feed channel number.
     */
    public void setAwayAudioFeedChannel(long awayAudioFeedChannel) {
        mAwayAudioFeedChannel = awayAudioFeedChannel;
    }

    /**
     * @brief  This method is called to check is backward skip allowed.
     * @return isBackwardSkipAllowed :  The boolean value.
     */
    public boolean isBackwardSkipAllowed() {
        return isBackwardSkipAllowed;
    }

    /**
     * @brief  This method is called to set is backward skip allowed.
     * @param  backwardSkipAllowed :  The boolean value.
     */
    public void setBackwardSkipAllowed(boolean backwardSkipAllowed) {
        isBackwardSkipAllowed = backwardSkipAllowed;
    }

    /**
     * @brief  This method is called to check is forward skip allowed.
     * @return isForwardSkipAllowed :  The boolean value.
     */
    public boolean isForwardSkipAllowed() {
        return isForwardSkipAllowed;
    }

    /**
     * @brief  This method is called to set is forward skip allowed.
     * @param  forwardSkipAllowed :  The boolean value.
     */
    public void setForwardSkipAllowed(boolean forwardSkipAllowed) {
        isForwardSkipAllowed = forwardSkipAllowed;
    }

    /**
     * @brief This method is used to get the home data ready or not.
     * @return isHomeDataReady : Is set home data.
     */
    public boolean isHomeDataReady() {
        return isHomeDataReady;
    }

    /**
     * @brief This method is used to set the home data ready or not.
     * @param  homeDataReady : Is set home data.
     */
    public void setHomeDataReady(boolean homeDataReady) {
        isHomeDataReady = homeDataReady;
    }

    /**
     * @brief This method is used to get the away data ready or not.
     * @return isHomeDataReady : Is set away data.
     */
    public boolean isAwayDataReady() {
        return isAwayDataReady;
    }

    /**
     * @brief This method is used to set the away data ready or not.
     * @param  awayDataReady : Is set away data.
     */
    public void setAwayDataReady(boolean awayDataReady) {
        isAwayDataReady = awayDataReady;
    }

    /**
     * @brief  This method is called to set home team id.
     * @param  teamId : Home team id.
     */
    public void setHomeTeamId(int teamId) {
        mHomeId = teamId;
    }

    /**
     * @brief  This method is called to set away team id.
     * @param  teamId : Away team id.
     */
    public void setAwayTeamId(int teamId) {
        mAwayId = teamId;
    }

    /**
     * @brief  This method is called to set home league id.
     * @param  leagueId : Home league id.
     */
    public void setHomeLeagueId(int leagueId) {
        mHomeLeagueId = leagueId;
    }

    /**
     * @brief  This method is called to set away league id.
     * @param  leagueId :  Away league id.
     */
    public void setAwayLeagueId(int leagueId) {
        mAwayLeagueId = leagueId;
    }

    /**
     * @brief This method is used to get the home team id.
     * @return mHomeId : Home team id.
     */
    public int getHomeTeamId() {
        return mHomeId;
    }

    /**
     * @brief This method is used to get the away team id.
     * @return mAwayId : Away team id.
     */
    public int getAwayTeamId() {
        return mAwayId;
    }

    /**
     * @brief This method is used to get the home league id.
     * @return mHomeLeagueId : Home league id.
     */
    public int getHomeLeagueId() {
        return mHomeLeagueId;
    }

    /**
     * @brief This method is used to get the away league id.
     * @return mAwayLeagueId : Away league id.
     */
    public int getAwayLeagueId() {
        return mAwayLeagueId;
    }

    /**
     * @brief  This method is called for getting league logo file location.
     * @return String : Returns league logo file location.
     */
    public String getLeagueLogo() {
        return mLeagueLogo;
    }

    /**
     * @brief This method is called for set league logo file location.
     * @param leagueLogo : league logo file location.
     */
    public void setLeagueLogo(String leagueLogo) {
        mLeagueLogo = Utils.getString(leagueLogo);
    }

    /**
     * @brief Setter for away team key.
     * @param awayKey : Away team key.
     */
    public void setAwayKey(String awayKey) {
        mAwayKey = awayKey;
    }

    /**
     * @brief Setter for home team key.
     * @param homeKey : Home team key.
     */
    public void setHomeKey(String homeKey) {
        mHomeKey = homeKey;
    }

    /**
     * @brief Getter method for away key.
     * @return String : Away team key.
     */
    public String getAwayKey() {
        return mAwayKey;
    }

    /**
     * @brief Getter method for home key.
     * @return String : Home team key.
     */
    public String getHomeKey() {
        return mHomeKey;
    }

    /**
     * @return String : MetadataInfo object in human readable format.
     * @brief This method will print the field in readable format.
     */
    @Override
    public String toString() {
        return "MetadataInfo{" +
                "mTrackName='" + mTrackName + '\'' +
                ", mArtistName='" + mArtistName + '\'' +
                ", mAlbumArt='" + mAlbumArt + '\'' +
                ", mGameVisitorScore='" + mGameVisitorScore + '\'' +
                ", mGameHomeScore='" + mGameHomeScore + '\'' +
                ", mGameTime='" + mGameTime + '\'' +
                ", mSportsType='" + mSportsType + '\'' +
                ", mGameState='" + mGameState + '\'' +
                ", mVisitorLogo='" + mVisitorLogo + '\'' +
                ", mHomeLogo='" + mHomeLogo + '\'' +
                ", mLeagueLogo='" + mLeagueLogo + '\'' +
                ", mVisitorIsFavorite=" + mVisitorIsFavorite +
                ", mHomeIsFavorite=" + mHomeIsFavorite +
                ", mAwayTeamName='" + mAwayTeamName + '\'' +
                ", mHomeTeamName='" + mHomeTeamName + '\'' +
                ", mAwayTeamAbvn='" + mAwayTeamAbvn + '\'' +
                ", mHomeTeamAbvn='" + mHomeTeamAbvn + '\'' +
                ", mAudioFeedStatus=" + mAudioFeedStatus +
                ", mPossessionStatus=" + mPossessionStatus +
                ", mTopBottomStatus=" + mTopBottomStatus +
                ", mChannelCategory='" + mChannelCategory + '\'' +
                ", mChannelType=" + mChannelType +
                ", mSportsEventText='" + mSportsEventText + '\'' +
                ", mChannelNumber=" + mChannelNumber +
                ", mIsSubscribed=" + mIsSubscribed +
                ", mIsUpSell=" + mIsUpSell +
                ", mIsFreeToAir=" + mIsFreeToAir +
                ", mHomeAudioFeedChannel=" + mHomeAudioFeedChannel +
                ", mAwayAudioFeedChannel=" + mAwayAudioFeedChannel +
                ", isBackwardSkipAllowed=" + isBackwardSkipAllowed +
                ", isForwardSkipAllowed=" + isForwardSkipAllowed +
                ", isHomeDataReady=" + isHomeDataReady +
                ", isAwayDataReady=" + isAwayDataReady +
                ", mHomeId=" + mHomeId +
                ", mHomeLeagueId=" + mHomeLeagueId +
                ", mAwayId=" + mAwayId +
                ", mAwayLeagueId=" + mAwayLeagueId +
                ", mAwayTeamNickName=" + mAwayTeamNickName +
                ", mHomeTeamNickName=" + mHomeTeamNickName +
                ", mAwayKey=" + mAwayKey +
                ", mHomeKey=" + mHomeKey +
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
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mTrackName);
        dest.writeString(mArtistName);
        dest.writeString(mAlbumArt);
        dest.writeString(mGameVisitorScore);
        dest.writeString(mGameHomeScore);
        dest.writeString(mGameTime);
        dest.writeString(mSportsType);
        dest.writeString(mGameState);
        dest.writeString(mVisitorLogo);
        dest.writeString(mHomeLogo);
        dest.writeByte(mVisitorIsFavorite ? (byte) 1 : (byte) 0);
        dest.writeByte(mHomeIsFavorite ? (byte) 1 : (byte) 0);
        dest.writeString(mAwayTeamName);
        dest.writeString(mHomeTeamName);
        dest.writeString(mAwayTeamAbvn);
        dest.writeString(mHomeTeamAbvn);
        dest.writeInt(mAudioFeedStatus);
        dest.writeInt(mPossessionStatus);
        dest.writeInt(mTopBottomStatus);
        dest.writeString(mChannelCategory);
        dest.writeInt(mChannelType);
        dest.writeString(mSportsEventText);
        dest.writeLong(mChannelNumber);
        dest.writeByte(mIsSubscribed ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsUpSell ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsFreeToAir ? (byte) 1 : (byte) 0);
        dest.writeLong(mHomeAudioFeedChannel);
        dest.writeLong(mAwayAudioFeedChannel);
        dest.writeByte(isBackwardSkipAllowed ? (byte) 1 : (byte) 0);
        dest.writeByte(isForwardSkipAllowed ? (byte) 1 : (byte) 0);
        dest.writeByte(isHomeDataReady ? (byte) 1 : (byte) 0);
        dest.writeByte(isAwayDataReady ? (byte) 1 : (byte) 0);
        dest.writeInt(mHomeId);
        dest.writeInt(mHomeLeagueId);
        dest.writeInt(mAwayId);
        dest.writeInt(mAwayLeagueId);
        dest.writeString(mLeagueLogo);
        dest.writeString(mAwayTeamNickName);
        dest.writeString(mHomeTeamNickName);
        dest.writeString(mAwayKey);
        dest.writeString(mHomeKey);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected MetadataInfo(Parcel in) {
        mTrackName = in.readString();
        mArtistName = in.readString();
        mAlbumArt = in.readString();
        mGameVisitorScore = in.readString();
        mGameHomeScore = in.readString();
        mGameTime = in.readString();
        mSportsType = in.readString();
        mGameState = in.readString();
        mVisitorLogo = in.readString();
        mHomeLogo = in.readString();
        mVisitorIsFavorite = in.readByte() != 0;
        mHomeIsFavorite = in.readByte() != 0;
        mAwayTeamName = in.readString();
        mHomeTeamName = in.readString();
        mAwayTeamAbvn = in.readString();
        mHomeTeamAbvn = in.readString();
        mAudioFeedStatus = in.readInt();
        mPossessionStatus = in.readInt();
        mTopBottomStatus = in.readInt();
        mChannelCategory = in.readString();
        mChannelType = in.readInt();
        mSportsEventText = in.readString();
        mChannelNumber = in.readLong();
        mIsSubscribed = in.readByte() != 0;
        mIsUpSell = in.readByte() != 0;
        mIsFreeToAir = in.readByte() != 0;
        mHomeAudioFeedChannel = in.readLong();
        mAwayAudioFeedChannel = in.readLong();
        isBackwardSkipAllowed = in.readByte() != 0;
        isForwardSkipAllowed = in.readByte() != 0;
        isHomeDataReady = in.readByte() != 0;
        isAwayDataReady = in.readByte() != 0;
        mHomeId = in.readInt();
        mHomeLeagueId = in.readInt();
        mAwayId = in.readInt();
        mAwayLeagueId = in.readInt();
        mLeagueLogo = in.readString();
        mAwayTeamNickName = in.readString();
        mHomeTeamNickName = in.readString();
        mAwayKey = in.readString();
        mHomeKey = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<MetadataInfo> CREATOR = new Creator<MetadataInfo>() {
        @Override
        public MetadataInfo createFromParcel(Parcel source) {
            return new MetadataInfo(source);
        }

        @Override
        public MetadataInfo[] newArray(int size) {
            return new MetadataInfo[size];
        }
    };
}
