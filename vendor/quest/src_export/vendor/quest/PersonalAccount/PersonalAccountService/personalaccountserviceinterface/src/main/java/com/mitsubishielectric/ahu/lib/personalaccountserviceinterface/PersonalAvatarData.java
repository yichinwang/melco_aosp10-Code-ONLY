/**
 * @file        PersonalAvatarData.java
 * @brief       PersonalAvatarData class defines avatar data properties.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.lib.personalaccountserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief PersonalAvatarData class defines avatar data properties.
 */
public class PersonalAvatarData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<PersonalAvatarData> CREATOR = new
            Creator<PersonalAvatarData>() {
                @Override
                public PersonalAvatarData createFromParcel(Parcel in) {
                    return new PersonalAvatarData(in);
                }

                @Override
                public PersonalAvatarData[] newArray(int size) {
                    return new PersonalAvatarData[size];
                }
            };

    /**
     * Variable to denote avatar id
     */
    private int mAvatarId;

    /**
     * Variable to denote avatar type
     */
    private int mAvatarType;

    /**
     * Variable to denote category type
     */
    private String mCategoryType;

    /**
     * Variable to denote category name
     */
    private String mCategoryName;

    /**
     * Variable to denote first resource id
     */
    private String mFirstResourceId;

    /**
     * Variable to denote second resource id
     */
    private String mSecondResourceId;

    /**
     * Variable to denote visibility flag
     */
    private int mAvatarSelected;

    /**
     * Variable to denote visibility flag
     */
    private int mListedPage;


    public int getmListedPage() {
        return mListedPage;
    }

    public void setmListedPage(int mListedPage) {
        this.mListedPage = mListedPage;
    }


    public int getAvatarSelected() {
        return mAvatarSelected;
    }

    public void setAvatarSelected(int mAvatarSelected) {
        this.mAvatarSelected = mAvatarSelected;
    }

    /**
     * @brief Method to get avatar id
     * @return int : id of avatar
     */
    public int getAvatarId() {
        return mAvatarId;
    }

    /**
     * @brief Method to set avatar id
     * @param avatarId : id of avatar
     */
    public void setAvatarId(int avatarId) {
        mAvatarId = avatarId;
    }

    /**
     * @brief Method to get avatar type
     * @return int : avatar type; 1 for image, 2 for color
     */
    public int getAvatarType() {
        return mAvatarType;
    }

    /**
     * @brief Method to set avatar type
     * @param avatarType : type of avatar
     */
    public void setAvatarType(int avatarType) {
        mAvatarType = avatarType;
    }

    /**
     * @brief Method to get first resource id
     * @return String : first resource id of avatar
     */
    public String getFirstResourceId() {
        return mFirstResourceId;
    }

    /**
     * @brief Method to set first resource id
     * @param firstResourceId : id of first resource
     */
    public void setFirstResourceId(String firstResourceId) {
        mFirstResourceId = firstResourceId;
    }

    /**
     * @brief Method to get second resource id
     * @return String : second resource id of avatar
     */
    public String getSecondResourceId() {
        return mSecondResourceId;
    }

    /**
     * @brief Method to set second resource id
     * @param secondResourceId : id of second resource
     */
    public void setSecondResourceId(String secondResourceId) {
        mSecondResourceId = secondResourceId;
    }

    /**
     * @brief Method to get category type
     * @return String : category type; icon , text etc
     */
    public String getCategoryType() {
        return mCategoryType;
    }

    /**
     * @brief Method to set category type
     * @param categoryType : type of avatar
     */
    public void setCategoryType(String categoryType) {
        mCategoryType = categoryType;
    }

    /**
     * @brief Method to get category name
     * @return String : category name of avatar
     */
    public String getCategoryName() {
        return mCategoryName;
    }

    /**
     * @brief Method to set category name
     * @param categoryName : category name of avatar
     */
    public void setCategoryName(String categoryName) {
        mCategoryName = categoryName;
    }


    /**
     * @brief Parameterized constructor.
     * @param in: Parcel type.
     */
    protected PersonalAvatarData(Parcel in) {
        mAvatarId = in.readInt();
        mAvatarType = in.readInt();
        mFirstResourceId = in.readString();
        mSecondResourceId = in.readString();
        mAvatarSelected = in.readInt();
        mListedPage = in.readInt();
        mCategoryType = in.readString();
        mCategoryName = in.readString();
    }

    /**
     * @brief Default constructor.
     */
    public PersonalAvatarData() {
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Overridden method for writing data to parcel.
     * @param dest : Parcel type
     * @param flags : int type
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mAvatarId);
        dest.writeInt(mAvatarType);
        dest.writeString(mFirstResourceId);
        dest.writeString(mSecondResourceId);
        dest.writeInt(mAvatarSelected);
        dest.writeInt(mListedPage);
        dest.writeString(mCategoryType);
        dest.writeString(mCategoryName);
    }
}
