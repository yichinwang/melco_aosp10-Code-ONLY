/**
 * @file        PersonalAccountData.java
 * @brief       PersonalAccountData class defines account data properties.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.lib.personalaccountserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief PersonalAccountData class defines account data properties.
 */
public class PersonalAccountData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<PersonalAccountData> CREATOR = new
            Creator<PersonalAccountData>() {
                @Override
                public PersonalAccountData createFromParcel(Parcel in) {
                    return new PersonalAccountData(in);
                }

                @Override
                public PersonalAccountData[] newArray(int size) {
                    return new PersonalAccountData[size];
                }
            };

    /**
     * Variable to store account id
     */
    private int mId;

    /**
     * Variable to store account name.
     */
    private String mName;

    /**
     * Variable to store welcome pop up size.
     */
    private int mPopUpSize;

    /**
     * Variable to store personal avatar data instance.
     */
    private PersonalAvatarData mAvatarData;

    /**
     * Variable to store memory seat.
     */
    private int mMemorySeat;

    /**
     * Variable to indicate a account is selected or not.
     */
    private int mSelected;

    /**
     * Variable to indicate account status as either default or custom.
     */
    private int mAccountStatus;

    /**
     * Variable to indicate the profile language.
     */
    private int mProfileLanguage;

    /**
     * Variable to indicate the cpa connect status.
     */
    private int mCpaConnect;

    /**
     * Variable to indicate the tutorial complete status.
     */
    private int mTutorialStatus;

    /**
     * @brief Default constructor.
     */
    public PersonalAccountData() {
    }

    /**
     * @brief Parameterized constructor.
     * @param in: Parcel type.
     */
    protected PersonalAccountData(Parcel in) {
        mId = in.readInt();
        mName = in.readString();
        mPopUpSize = in.readInt();
        mAvatarData = in.readParcelable(PersonalAvatarData.class.getClassLoader());
        mMemorySeat = in.readInt();
        mSelected = in.readInt();
        mAccountStatus = in.readInt();
        mProfileLanguage = in.readInt();
        mCpaConnect = in.readInt();
        mTutorialStatus = in.readInt();
    }

    /**
     * @brief Method to get account id.
     * @return int: account ID.
     */
    public int getId() {
        return mId;
    }

    /**
     * @brief Method to set account id.
     * @param accountId: account ID.
     */
    public void setId(int accountId) {
        mId = accountId;
    }

    /**
     * @brief Method to get avatar data values.
     * @return PersonalAvatarData: Instance of PersonalAvatarData
     */
    public PersonalAvatarData getAvatarData() {
        return mAvatarData;
    }

    /**
     * @brief Method to set avatar data values.
     * @param avatarData: Instance of PersonalAvatarData
     */
    public void setAvatarData(PersonalAvatarData avatarData) {
        mAvatarData = avatarData;
    }

    /**
     * @brief Method to get welcome popup size.
     * @return int: popup size.
     */
    public int getPopUpSize() {
        return mPopUpSize;
    }

    /**
     * @brief Method to set welcome pop up size.
     * @param popUpSize: pop up size.
     */
    public void setPopUpSize(int popUpSize) {
        mPopUpSize = popUpSize;
    }

    /**
     * @brief Method to get account name.
     * @return String: account name.
     */
    public String getName() {
        return mName;
    }

    /**
     * @brief Method to set account name.
     * @param name: name of account.
     */
    public void setName(String name) {
        mName = name;
    }

    /**
     * @brief Method to get memory seat.
     * @return int: memory seat.
     */
    public int getMemorySeat() {
        return mMemorySeat;
    }

    /**
     * @brief Method to set memory seat.
     * @param memorySeat : memory seat.
     */
    public void setMemorySeat(int memorySeat) {
        mMemorySeat = memorySeat;
    }

    /**
     * @brief Method to check a account is active or not.
     * @return int: 1 for active ; otherwise 0.
     */
    public int isSelected() {
        return mSelected;
    }

    /**
     * @brief Method to set a account as active.
     * @param selected : 1 for active ; otherwise 0.
     */
    public void setSelected(int selected) {
        mSelected = selected;
    }

    /**
     * @brief Method to get status of an account
     * @return int : status of an account; 0 for custom account, 1 for default account
     */
    public int getAccountStatus() {
        return mAccountStatus;
    }

    /**
     * @brief Method to set status of an account either default or custom account.
     * @param accountStatus : status of an account; 0 for custom account, 1 for default account
     */
    public void setAccountStatus(int accountStatus) {
        mAccountStatus = accountStatus;
    }

    /**
     * @brief Method to get the current profile language.
     * @return current language
     */
    public int getProfileLanguage() {
        return mProfileLanguage;
    }

    /**
     * @brief Method to set the current profile language.
     */
    public void setProfileLanguage(int profileLanguage) {
        this.mProfileLanguage = profileLanguage;
    }

    /**
     * @brief Method to get the personal account cloud connect.
     * @return mCpaConnect
     */
    public int getCpaConnect() {
        return mCpaConnect;
    }

    /**
     * @brief Method to set the personal account cloud connect.
     */
    public void setCpaConnect(int mCpaConnect) {
        this.mCpaConnect = mCpaConnect;
    }

    /**
     * @brief Method to get the personal account Tutorial Status.
     * @return mCpaConnect
     */
    public int getTutorialStatus() {
        return mTutorialStatus;
    }

    /**
     * @brief Method to set the personal account Tutorial Status.
     */
    public void setTutorialStatus(int mTutorialStatus) {
        this.mTutorialStatus = mTutorialStatus;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Overridden method for writing data to parcel.
     * @param dest: parcel type.
     * @param flags: int type.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mId);
        dest.writeString(mName);
        dest.writeInt(mPopUpSize);
        dest.writeParcelable(mAvatarData, 0);
        dest.writeInt(mMemorySeat);
        dest.writeInt(mSelected);
        dest.writeInt(mAccountStatus);
        dest.writeInt(mProfileLanguage);
        dest.writeInt(mCpaConnect);
        dest.writeInt(mTutorialStatus);
    }

    /**
     * @brief Method to retrieve data from parcel.
     * @param in: parcel type.
     */
    private void readFromParcel(Parcel in) {
        mId = in.readInt();
        mName = in.readString();
        mPopUpSize = in.readInt();
        mAvatarData = in.readParcelable(PersonalAvatarData.class.getClassLoader());
        mMemorySeat = in.readInt();
        mSelected = in.readInt();
        mAccountStatus = in.readInt();
        mProfileLanguage =in.readInt();
        mCpaConnect = in.readInt();
        mTutorialStatus = in.readInt();
    }


}