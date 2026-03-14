/**
 * @file      UserMessageInfo.aidl
 * @brief     This is the parcelable class for UserMessageInfo. Which used to store notification
 *            details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the parcelable class for UserMessageInfo. Which used to store notification
 *        details.
 */
public class UserMessageInfo implements Parcelable {

    /**
     * Member variable for keeping the message guid.
     */
    private String mGuid;

    /**
     * Member variable for keeping the body text.
     */
    private String mBodyText;

    /**
     * Member variable for keeping the title text.
     */
    private String mTitleText;

    /**
     * Member variable for keeping the out of app text.
     */
    private String mOutOfAppText;

    /**
     * Member variable for keeping the days remaining.
     */
    private int mDaysRemaining;

    /**
     * Member variable for keeping the hours remaining.
     */
    private int mHoursRemaining;

    /**
     * Member variable for keeping the sub text.
     */
    private String mSubText;

    /**
     * Member variable for keeping the primary button.
     */
    private String mPrimaryButton;

    /**
     * Member variable for keeping the secondary button.
     */
    private String mSecondaryButton;

    /**
     * Member variable for keeping the tertiary button.
     */
    private String mTertiaryButton;

    /**
     * Member variable for keeping the image uri.
     */
    private String mImageUri;

    /**
     * Member variable for keeping the left image uri.
     */
    private String mLeftImageUri;

    /**
     * Member variable for keeping the right image uri.
     */
    private String mRightImageUri;

    /**
     * Member variable for keeping the left image fall back text.
     */
    private String mLeftImageFallBackText;

    /**
     * Member variable for keeping the right image fall back text.
     */
    private String mRightImageFallBackText;

    /**
     * Member variable for keeping the icon string.
     */
    private String mIconString;

    /**
     * Member variable for keeping is ivsm message.
     */
    private boolean mIsIvsmMessage;

    /**
     * Member variable for keeping message type.
     */
    private int mMessageType;

    /**
     * Member variable for keeping is fta message.
     */
    private boolean mFtaMessage;

    /**
     * Member variable for keeping the queue id.
     */
    private int mQueueId;

    /**
     * @brief This is default constructor.

     */
    public UserMessageInfo() {
    }


    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected UserMessageInfo(Parcel in) {
        mGuid = in.readString();
        mBodyText = in.readString();
        mTitleText = in.readString();
        mOutOfAppText = in.readString();
        mDaysRemaining = in.readInt();
        mHoursRemaining = in.readInt();
        mSubText = in.readString();
        mPrimaryButton = in.readString();
        mSecondaryButton = in.readString();
        mTertiaryButton = in.readString();
        mImageUri = in.readString();
        mLeftImageUri = in.readString();
        mRightImageUri = in.readString();
        mLeftImageFallBackText = in.readString();
        mRightImageFallBackText = in.readString();
        mIconString = in.readString();
        mIsIvsmMessage = in.readByte() != 0;
        mFtaMessage = in.readByte() != 0;
        mQueueId = in.readInt();
        mMessageType = in.readInt();
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mGuid);
        dest.writeString(mBodyText);
        dest.writeString(mTitleText);
        dest.writeString(mOutOfAppText);
        dest.writeInt(mDaysRemaining);
        dest.writeInt(mHoursRemaining);
        dest.writeString(mSubText);
        dest.writeString(mPrimaryButton);
        dest.writeString(mSecondaryButton);
        dest.writeString(mTertiaryButton);
        dest.writeString(mImageUri);
        dest.writeString(mLeftImageUri);
        dest.writeString(mRightImageUri);
        dest.writeString(mLeftImageFallBackText);
        dest.writeString(mRightImageFallBackText);
        dest.writeString(mIconString);
        dest.writeByte((byte) (mIsIvsmMessage ? 1 : 0));
        dest.writeByte((byte) (mFtaMessage ? 1 : 0));
        dest.writeInt(mQueueId);
        dest.writeInt(mMessageType);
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
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<UserMessageInfo> CREATOR = new Creator<UserMessageInfo>() {
        @Override
        public UserMessageInfo createFromParcel(Parcel in) {
            return new UserMessageInfo(in);
        }

        @Override
        public UserMessageInfo[] newArray(int size) {
            return new UserMessageInfo[size];
        }
    };

    /**
     * @brief Setter method for guid.
     * @param guid : Emma id for message.
     */
    public void setGuid(String guid) {
        mGuid = guid;
    }

    /**
     * @brief Getter method for message guid.
     * @return mGuid : String Emma guid.
     */
    public String getGuid() {
        return mGuid;
    }

    /**
     * @brief This is method to set the body text.
     * @param bodyText : Body text.
     */
    public void setBodyText(String bodyText) {
        mBodyText = Utils.getString(bodyText);
    }

    /**
     * @brief This is method to set the title text.
     * @param titleText : Title text.
     */
    public void setTitleText(String titleText) {
        mTitleText = Utils.getString(titleText);
    }

    /**
     * @brief This is method to set the out of app text.
     * @param outOfAppText : Out of app text.
     */
    public void setOutOfAppText(String outOfAppText) {
        mOutOfAppText = Utils.getString(outOfAppText);
    }

    /**
     * @brief This is method to set the days remaining.
     * @param daysRemaining : Days remaining.
     */
    public void setDaysRemaining(int daysRemaining) {
        mDaysRemaining = daysRemaining;
    }

    /**
     * @brief This is method to set the hours remaining.
     * @param hoursRemaining : Hours remaining.
     */
    public void setHoursRemaining(int hoursRemaining) {
        mHoursRemaining = hoursRemaining;
    }

    /**
     * @brief This is method to set the primary button text.
     * @param primaryButton : Primary button text.
     */
    public void setPrimaryButton(String primaryButton) {
        mPrimaryButton = Utils.getString(primaryButton);
    }

    /**
     * @brief This is method to set the sub text.
     * @param subText : Sub text.
     */
    public void setSubText(String subText) {
        mSubText = Utils.getString(subText);
    }

    /**
     * @brief This is method to set the secondary button text.
     * @param secondaryButton : Secondary button text.
     */
    public void setSecondaryButton(String secondaryButton) {
        mSecondaryButton = Utils.getString(secondaryButton);
    }

    /**
     * @brief This is method to set the tertiary button text.
     * @param tertiaryButton : Tertiary button text.
     */
    public void setTertiaryButton(String tertiaryButton) {
        mTertiaryButton = Utils.getString(tertiaryButton);
    }

    /**
     * @brief This is method to set the image uri string.
     * @param imageUri : Image uri string.
     */
    public void setImageUri(String imageUri) {
        mImageUri = Utils.getString(imageUri);
    }

    /**
     * @brief This is method to set the left image uri string.
     * @param leftImageUri : Image uri string.
     */
    public void setLeftImageUri(String leftImageUri) {
        mLeftImageUri = Utils.getString(leftImageUri);
    }

    /**
     * @brief This is method to set the right image uri string.
     * @param rightImageUri : Image uri string.
     */
    public void setRightImageUri(String rightImageUri) {
        mRightImageUri = Utils.getString(rightImageUri);
    }

    /**
     * @brief This is method to set the right image fall back text.
     * @param rightImageFallBackText : Image fall back text.
     */
    public void setRightImageFallBackText(String rightImageFallBackText) {
        mRightImageFallBackText = Utils.getString(rightImageFallBackText);
    }

    /**
     * @brief This is method to set the left image fall back text.
     * @param leftImageFallBackText : Image fall back text.
     */
    public void setLeftImageFallBackText(String leftImageFallBackText) {
        mLeftImageFallBackText = Utils.getString(leftImageFallBackText);
    }

    /**
     * @brief This is method to set the icon string.
     * @param iconString : Icon string.
     */
    public void setIconString(String iconString) {
        mIconString = Utils.getString(iconString);
    }

    /**
     * @brief  This method is called for getting body text.
     * @return String : Returns the body text.
     */
    public String getBodyText() {
        return mBodyText;
    }

    /**
     * @brief  This method is called for getting out of app text.
     * @return String : Returns the out of app text.
     */
    public String getTitleText() {
        return mTitleText;
    }

    /**
     * @brief  This method is called for getting artist name.
     * @return String : Returns the ArtistAlert name.
     */
    public String getOutOfAppText() {
        return mOutOfAppText;
    }

    /**
     * @brief  This method is called for getting days remaining.
     * @return int : Returns the days remaining.
     */
    public int getDaysRemaining() {
        return mDaysRemaining;
    }

    /**
     * @brief  This method is called for getting hours remaining.
     * @return int : Returns the hours remaining.
     */
    public int getHoursRemaining() {
        return mHoursRemaining;
    }

    /**
     * @brief  This method is called for getting primary button text.
     * @return String : Returns the primary button text.
     */
    public String getPrimaryButton() {
        return mPrimaryButton;
    }

    /**
     * @brief  This method is called for getting sub text.
     * @return String : Returns the sub text.
     */
    public String getSubText() {
        return mSubText;
    }

    /**
     * @brief  This method is called for getting secondary button text.
     * @return String : Returns the secondary button text.
     */
    public String getSecondaryButton() {
        return mSecondaryButton;
    }

    /**
     * @brief  This method is called for getting tertiary button text.
     * @return String : Returns the tertiary button text.
     */
    public String getTertiaryButton() {
        return mTertiaryButton;
    }

    /**
     * @brief  This method is called for getting image uri string.
     * @return String : Returns the image uri string.
     */
    public String getImageUri() {
        return mImageUri;
    }

    /**
     * @brief  This method is called for getting left image uri string.
     * @return String : Returns the image uri string.
     */
    public String getLeftImageUri() {
        return mLeftImageUri;
    }

    /**
     * @brief  This method is called for getting image right uri string.
     * @return String : Returns the image uri string.
     */
    public String getRightImageUri() {
        return mRightImageUri;
    }

    /**
     * @brief  This method is called for getting image right uri string.
     * @return String : Returns the image uri string.
     */
    public String getRightImageFallBackText() {
        return mRightImageFallBackText;
    }

    /**
     * @brief  This method is called for getting image left uri string.
     * @return String : Returns the image uri string.
     */
    public String getLeftImageFallBackText() {
        return mLeftImageFallBackText;
    }

    /**
     * @brief  This method is called for getting icon string.
     * @return String : Returns the icon string.
     */
    public String getIconString() {
        return mIconString;
    }

    /**
     * @brief This is getter for is ivsm message.
     * @return boolean : Is ivsm message.
     */
    public boolean isIvsmMessage() {
        return mIsIvsmMessage;
    }

    /**
     * @brief This is setter for is ivsm message.
     * @param isIvsmMessage : Is ivsm message.
     */
    public void setIsIvsmMessage(boolean isIvsmMessage) {
        mIsIvsmMessage = isIvsmMessage;
    }

    /**
     * @brief This is setter for notification message type.
     * @param messageType : Notification message type.
     */
    public void setNotificationMessageType(int messageType) {
        mMessageType = messageType;
    }

    /**
     * @brief This is getter for getting notification message type.
     * @return int : Returns message type.
     */
    public int getNotificationMessageType() {
        return mMessageType;
    }

    /**
     * @brief This is getter for is fta message or not.
     * @return boolean : Is fta message.
     */
    public boolean isFtaMessage() {
        return mFtaMessage;
    }

    /**
     * @brief This is setter for is fta message or not.
     * @param isFtaMessage : Is fta message.
     */
    public void setIsFtaMessage(boolean isFtaMessage) {
        mFtaMessage = isFtaMessage;
    }

    /**
     * @brief This is getter for getting queue id from message.
     * @return int : QueueId.
     */
    public int getQueueId() {
        return mQueueId;
    }

    /**
     * @brief This is setter for setting queue id.
     * @param mQueueId : QueueId.
     */
    public void setQueueId(int mQueueId) {
        this.mQueueId = mQueueId;
    }

    /**
     * @return String : Object in readable form.
     * @brief This overridden method will convert the object to readable format.
     */
    @Override
    public String toString() {
        return "UserMessageInfo{" +
                "mGuid='" + mGuid + '\'' +
                "mBodyText='" + mBodyText + '\'' +
                ", mTitleText='" + mTitleText + '\'' +
                ", mOutOfAppText='" + mOutOfAppText + '\'' +
                ", mDaysRemaining=" + mDaysRemaining +
                ", mHoursRemaining=" + mHoursRemaining +
                ", mSubText='" + mSubText + '\'' +
                ", mPrimaryButton='" + mPrimaryButton + '\'' +
                ", mSecondaryButton='" + mSecondaryButton + '\'' +
                ", mTertiaryButton='" + mTertiaryButton + '\'' +
                ", mImageUri='" + mImageUri + '\'' +
                ", mLeftImageUri='" + mLeftImageUri + '\'' +
                ", mRightImageUri='" + mRightImageUri + '\'' +
                ", mLeftImageFallBackText='" + mLeftImageFallBackText + '\'' +
                ", mRightImageFallBackText='" + mRightImageFallBackText + '\'' +
                ", mIconString='" + mIconString + '\'' +
                ", mIsIvsmMessage=" + mIsIvsmMessage +
                ", mFtaMessage=" + mFtaMessage +
                ", mQueueId=" + mQueueId +
                ", mMessageType=" + mMessageType +
                '}';
    }
}
