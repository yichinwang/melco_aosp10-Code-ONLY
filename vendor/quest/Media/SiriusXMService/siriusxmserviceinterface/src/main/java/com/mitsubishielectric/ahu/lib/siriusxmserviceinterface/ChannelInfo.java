/**
 * @file      ChannelInfo.java
 * @brief     This is the class for channel information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Siriusxm ChannelInfo class.
 */
public class ChannelInfo implements Parcelable {

    /**
     * Member variable for keeping the channel number.
     */
    private int mChannelIndex;

    /**
     * Member variable for keeping display channel number.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping type of channel ie,live or sports.
     */
    private int mChannelType;

    /**
     * Member variable for keeping the channel name.
     */
    private String mDisplayChannelName;

    /**
     * Member variable for keeping the channel descriptions.
     */
    private String mChannelDescription;

    /**
     * Member variable for keeping the channel info details.
     */
    private String mContextualBanner;

    /**
     * Member variable for keeping the channel category.
     */
    private String mChannelCategory;

    /**
     * Member variable for keeping the channel subName.
     */
    private String mShortName;

    /**
     * Member variable for keeping favourite tag of the channel.
     */
    private boolean mChannelFavourite;

    /**
     * Member variable for keeping boolean is up sell.
     */
    private boolean mIsUpSell;

    /**
     * Member variable for keeping boolean is mature.
     */
    private boolean mIsMature;

    /**
     * Member variable for keeping boolean is locked.
     */
    private boolean mIsLocked;

    /**
     * Member variable for keeping boolean is free to air.
     */
    private boolean mIsFreeToAir;

    /**
     * Member variable for keeping boolean is subscribed.
     */
    private boolean mIsSubscribed;

    /**
     * Member variable for keeping the channel category.
     */
    private String mChannelLogoUri;

    /**
     * Member variable for keeping the channel category.
     */
    private String mCategoryBackground;

    /**
     * Member variable for keeping the channel category.
     */
    private int mSId;

    /**
     * @brief The default constructor.
     */
    public ChannelInfo() {}

    /**
     * @brief This is the parametrized constructor for ChannelInfo.
     * @param channelIndex : SiriusXM channel index.
     * @param channelNumber : SiriusXM channel number.
     * @param channelName : SiriusXM channel name.
     * @param channelDescription : SiriusXM channel log.
     * @param channelFavourite : SiriusXM channel favorite status.
     */
    public ChannelInfo(int channelIndex, long channelNumber, String channelName,
                       String channelDescription, boolean channelFavourite) {
        mChannelIndex = channelIndex;
        mChannelNumber = channelNumber;
        mDisplayChannelName = channelName;
        mChannelDescription = channelDescription;
        mChannelFavourite = channelFavourite;
    }

    /**
     * @brief This is copy constructor for ChannelInfo.
     * @param channelInfo : variable to hold ChannelInfo.
     */
    public ChannelInfo(ChannelInfo channelInfo) {
        mChannelIndex = channelInfo.mChannelIndex;
        mChannelNumber = channelInfo.mChannelNumber;
        mChannelType = channelInfo.mChannelType;
        mDisplayChannelName = channelInfo.mDisplayChannelName;
        mChannelDescription = channelInfo.mChannelDescription;
        mContextualBanner = channelInfo.mContextualBanner;
        mChannelCategory = channelInfo.mChannelCategory;
        mShortName = channelInfo.mShortName;
        mChannelFavourite = channelInfo.mChannelFavourite;
        mIsUpSell = channelInfo.mIsUpSell;
        mIsMature = channelInfo.mIsMature;
        mIsLocked = channelInfo.mIsLocked;
        mIsFreeToAir = channelInfo.mIsFreeToAir;
        mIsSubscribed = channelInfo.mIsSubscribed;
        mChannelLogoUri = channelInfo.mChannelLogoUri;
        mCategoryBackground = channelInfo.mCategoryBackground;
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
     * @brief  This method is called for getting channel index.
     * @return int : returns the Channel index.
     */
    public int getChannelIndex() {
        return mChannelIndex;
    }

    /**
     * @brief This method is called for set the channel index.
     * @param channelIndex : Channel index.
     */
    public void setChannelIndex(int channelIndex) {
        mChannelIndex = channelIndex;
    }
    /**
     * @brief  This method is called for getting display Channel name.
     * @return String : Returns the Channel name to display.
     */
    public String getDisplayChannelName() {
        return mDisplayChannelName;
    }

    /**
     * @brief This method is called for set the display Channel name.
     * @param displayChannelName : Channel name.
     */
    public void setDisplayChannelName(String displayChannelName) {
        mDisplayChannelName = Utils.getString(displayChannelName);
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
     * @brief This method is called for get, whether channel is tagged as favourite.
     */
    public boolean getChannelFavourite() {
        return mChannelFavourite;
    }

    /**
     * @brief This method is called for set the channel as favourite.
     * @param channelFavourite : Channel tagged as favourite.
     */
    public void setChannelFavourite(boolean channelFavourite) {
        mChannelFavourite = channelFavourite;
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
     * @brief This method is called for get is mature.
     * @return mIsMature : Boolean is mature.
     */
    public boolean isMature() {
        return mIsMature;
    }

    /**
     * @brief This method is called to set boolean is mature.
     * @param isMature : Boolean is mature.
     */
    public void setIsMature(boolean isMature) {
        this.mIsMature = isMature;
    }

    /**
     * @brief This method is called to set boolean is locked.
     * @param isLocked : Boolean is locked.
     */
    public void setIsLocked(boolean isLocked) {
        mIsLocked = isLocked;
    }

    /**
     * @brief This method is called for get is locked.
     * @return mIsUpSell : Boolean is locked.
     */
    public boolean isLocked() {
        return mIsLocked;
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
     * @brief This method is called for get channel logo uri.
     */
    public String getChannelLogoUri() {
        return mChannelLogoUri;
    }

    /**
     * @brief This method is called for set the channel logo uri.
     * @param channelLogoUri : Channel logo uri.
     */
    public void setChannelLogoUri(String channelLogoUri)     {
        mChannelLogoUri = Utils.getString(channelLogoUri);
    }

    /**
     * @brief This method is called for get category background.
     * @return mCategoryBackground : Channel logo uri.
     */
    public String getCategoryBackground() {
        return mCategoryBackground;
    }

    /**
     * @brief This method is called for set category background.
     * @param categoryBackground : Channel logo uri.
     */
    public void setCategoryBackground(String categoryBackground) {
        mCategoryBackground = Utils.getString(categoryBackground);
    }

    /**
     * @brief This method is called for get channel short name.
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * @brief This method is called for set channel short name.
     */
    public void setShortName(String shortName) {
        mShortName = shortName;
    }

    /**
     * @brief This method is called for get channel sId.
     */
    public int getsId() {
        return mSId;
    }

    /**
     * @brief This method is called for set channel sId.
     */
    public void setsId(int sId) {
        mSId = sId;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : ChannelInfo object in human readable format.
     */
    @Override
    public String toString() {
        return "ChannelInfo{" +
                "mChannelIndex=" + mChannelIndex +
                ", mChannelNumber=" + mChannelNumber +
                ", mChannelType=" + mChannelType +
                ", mDisplayChannelName='" + mDisplayChannelName + '\'' +
                ", mChannelDescription='" + mChannelDescription + '\'' +
                ", mContextualBanner='" + mContextualBanner + '\'' +
                ", mChannelCategory='" + mChannelCategory + '\'' +
                ", mChannelFavourite=" + mChannelFavourite +
                ", mIsUpSell=" + mIsUpSell +
                ", mIsMature=" + mIsMature +
                ", mIsLocked=" + mIsLocked +
                ", mIsFreeToAir=" + mIsFreeToAir +
                ", mIsSubscribed=" + mIsSubscribed +
                ", mChannelLogoUri='" + mChannelLogoUri + '\'' +
                ", mCategoryBackground='" + mCategoryBackground + '\'' +
                ", mShortName='" + mShortName + '\'' +
                ", mSId='" + mSId + '\'' +
                '}';
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
     *               by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *                May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mChannelIndex);
        dest.writeInt(mChannelType);
        dest.writeLong(mChannelNumber);
        dest.writeString(mDisplayChannelName);
        dest.writeString(mChannelDescription);
        dest.writeString(mContextualBanner);
        dest.writeString(mChannelCategory);
        dest.writeString(mChannelLogoUri);
        dest.writeString(mCategoryBackground);
        dest.writeString(mShortName);
        dest.writeByte(mChannelFavourite ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsLocked ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsFreeToAir ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsSubscribed ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsUpSell ? (byte) 1 : (byte) 0);
        dest.writeByte(mIsMature ? (byte) 1 : (byte) 0);
        dest.writeInt(mSId);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : Parcel object.
     */
    protected ChannelInfo(Parcel in) {
        mChannelIndex = in.readInt();
        mChannelType = in.readInt();
        mChannelNumber = in.readLong();
        mDisplayChannelName = in.readString();
        mChannelDescription = in.readString();
        mContextualBanner = in.readString();
        mChannelCategory = in.readString();
        mChannelLogoUri = in.readString();
        mCategoryBackground = in.readString();
        mShortName = in.readString();
        mChannelFavourite = in.readByte() != 0;
        mIsLocked = in.readByte() != 0;
        mIsFreeToAir = in.readByte() != 0;
        mIsSubscribed = in.readByte() != 0;
        mIsUpSell = in.readByte() != 0;
        mIsMature = in.readByte() != 0;
        mSId = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<ChannelInfo> CREATOR = new Creator<ChannelInfo>() {
        @Override
        public ChannelInfo createFromParcel(Parcel source) {
            return new ChannelInfo(source);
        }

        @Override
        public ChannelInfo[] newArray(int size) {
            return new ChannelInfo[size];
        }
    };

}
