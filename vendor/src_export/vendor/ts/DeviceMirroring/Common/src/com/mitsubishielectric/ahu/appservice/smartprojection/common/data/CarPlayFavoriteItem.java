///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayFavoriteItem.java
/// @brief   The favorite item.
/// @details The favorite item for CarPlay.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-02-16
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2020-02-16                    shichuangkai                            Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

public class CarPlayFavoriteItem implements Parcelable, Cloneable {
    private String mName;
    private String mPhoneNumber;
    private int mIndex;
    private String mLabel;
    private String mAddressBookId;
    private int mService;


    /**
     * carplay favorite item.
     */
    public CarPlayFavoriteItem(String name, String phoneNumber, int index,
                String label, String abId, int service) {
        mName = name;
        mPhoneNumber = phoneNumber;
        mIndex = index;
        mLabel = label;
        mAddressBookId = abId;
        mService = service;
    }

    protected CarPlayFavoriteItem(Parcel in) {
        mName = in.readString();
        mPhoneNumber = in.readString();
        mIndex = in.readInt();
        mLabel = in.readString();
        mAddressBookId = in.readString();
        mService = in.readInt();
    }

    public static final Creator<CarPlayFavoriteItem> CREATOR = new Creator<CarPlayFavoriteItem>() {
        @Override
        public CarPlayFavoriteItem createFromParcel(Parcel in) {
            return new CarPlayFavoriteItem(in);
        }

        @Override
        public CarPlayFavoriteItem[] newArray(int size) {
            return new CarPlayFavoriteItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mName);
        parcel.writeString(mPhoneNumber);
        parcel.writeInt(mIndex);
        parcel.writeString(mLabel);
        parcel.writeString(mAddressBookId);
        parcel.writeInt(mService);
    }

    public String getName() {
        return mName;
    }

    public void setName(String name) {
        this.mName = name;
    }

    public String getPhoneNumber() {
        return mPhoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.mPhoneNumber = phoneNumber;
    }

    public int getIndex() {
        return mIndex;
    }

    public void setIndex(int index) {
        this.mIndex = index;
    }

    public String getLabel() {
        return mLabel;
    }

    public void setLabel(String label) {
        this.mLabel = label;
    }

    public String getAddressBookId() {
        return mAddressBookId;
    }

    public void setAddressBookId(String addressBookId) {
        this.mAddressBookId = addressBookId;
    }

    public int getService() {
        return mService;
    }

    public void setService(int service) {
        this.mService = service;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "CarPlayFavoriteItem{" + "Name :'" + mName + '\''
                + ", PhoneNumber :'" + mPhoneNumber + '\''
                + ", Index :'" + mIndex + '\''
                + '}';
    }
}