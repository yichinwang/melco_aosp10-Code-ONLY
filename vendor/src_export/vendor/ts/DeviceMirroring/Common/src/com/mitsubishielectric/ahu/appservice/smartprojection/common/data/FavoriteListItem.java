///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    FavoriteListItem.java
/// @brief   The favorite item.
/// @details The favorite item for CarPlay.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-04-0
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2020-04-20                    shichuangkai                            Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;


public class FavoriteListItem implements Parcelable {
    private String mDisplayName;
    private String mContactNumber;
    private int mContactType;


    /**
     * carplay favorite item data.
     */
    public FavoriteListItem() {

    }

    protected FavoriteListItem(Parcel in) {
        mDisplayName = in.readString();
        mContactNumber = in.readString();
        mContactType = in.readInt();
    }

    public static final Creator<FavoriteListItem> CREATOR = new Creator<FavoriteListItem>() {
        @Override
        public FavoriteListItem createFromParcel(Parcel in) {
            return new FavoriteListItem(in);
        }

        @Override
        public FavoriteListItem[] newArray(int size) {
            return new FavoriteListItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mDisplayName);
        parcel.writeString(mContactNumber);
        parcel.writeInt(mContactType);
    }

    /*
     * Get Display Name.
     */
    public String getDisplayName() {
        return mDisplayName;
    }

    /*
     * Set Display Name.
     */
    public void setDisplayName(String displayName) {
        this.mDisplayName = displayName;
    }

    /*
     * Get Contact Number.
     */
    public String getContactNumber() {
        return mContactNumber;
    }

    /*
     * Set Contact Number.
     */
    public void setContactNumber(String contactNumber) {
        this.mContactNumber = contactNumber;
    }

    /*
     * Get Contact Type.
     * mContactType: TYPE_HOME = 1,TYPE_MOBILE = 2,TYPE_WORK = 3,TYPE_OTHER = 7.
     */
    public int getContactType() {
        return mContactType;
    }

    /*
     * Set Contact Type.
     * contactType: TYPE_HOME = 1,TYPE_MOBILE = 2,TYPE_WORK = 3,TYPE_OTHER = 7.
     */
    public void setContactType(int contactType) {
        this.mContactType = contactType;
    }

    @Override
    public String toString() {
        return "FavoriteListItem{" + "Name :'" + mDisplayName + '\''
                + ", PhoneNumber :'" + mContactNumber + '\''
                + '}';
    }
}
