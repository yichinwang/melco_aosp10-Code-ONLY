///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayRecentItem.java
/// @brief   The recent item.
/// @details The recent item for CarPlay.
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


public class CarPlayRecentItem implements Parcelable, Cloneable {
    private String mName;
    private String mPhoneNumber;
    private int mIndex;
    private int mType;
    private String mLabel;
    private String mAddressBookId;
    private int mService;
    private long mUnixTimestamp;
    private int mDuration;
    private int mOccurrences;

    public static final int CP_PHONE_RECENT_ITEM_TYPE_UNKNOW   = 0;
    public static final int CP_PHONE_RECENT_ITEM_TYPE_INCOMING = 1;
    public static final int CP_PHONE_RECENT_ITEM_TYPE_OUTGOING = 2;
    public static final int CP_PHONE_RECENT_ITEM_TYPE_MISSED   = 3;


    /**
     * carplay recent list.
     */
    public CarPlayRecentItem(String name, String phoneNumber, int index, int type,
                String label, String abId, int service, long unixTimeStamp,
                int duration, int occurrences) {
        mName = name;
        mPhoneNumber = phoneNumber;
        mIndex = index;
        mType = type;
        mLabel = label;
        mAddressBookId = abId;
        mService = service;
        mUnixTimestamp = unixTimeStamp;
        mDuration = duration;
        mOccurrences = occurrences;
    }

    protected CarPlayRecentItem(Parcel in) {
        mName = in.readString();
        mPhoneNumber = in.readString();
        mIndex = in.readInt();
        mType = in.readInt();
        mLabel = in.readString();
        mAddressBookId = in.readString();
        mService = in.readInt();
        mUnixTimestamp = in.readLong();
        mDuration = in.readInt();
        mOccurrences = in.readInt();
    }

    public static final Creator<CarPlayRecentItem> CREATOR = new Creator<CarPlayRecentItem>() {
        @Override
        public CarPlayRecentItem createFromParcel(Parcel in) {
            return new CarPlayRecentItem(in);
        }

        @Override
        public CarPlayRecentItem[] newArray(int size) {
            return new CarPlayRecentItem[size];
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
        parcel.writeInt(mType);
        parcel.writeString(mLabel);
        parcel.writeString(mAddressBookId);
        parcel.writeInt(mService);
        parcel.writeLong(mUnixTimestamp);
        parcel.writeInt(mDuration);
        parcel.writeInt(mOccurrences);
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

    public int getType() {
        return mType;
    }

    public void setType(int type) {
        this.mType = type;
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

    public long getUnixTimestamp() {
        return mUnixTimestamp;
    }

    public void setUnixTimestamp(long unixTimeStamp) {
        this.mUnixTimestamp = unixTimeStamp;
    }

    public int getDuration() {
        return mDuration;
    }

    public void setDuration(int duration) {
        this.mDuration = duration;
    }

    public int getOccurrences() {
        return mOccurrences;
    }

    public void setOccurrences(int occurrences) {
        this.mOccurrences = occurrences;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "CarPlayRecentItem{" + "Name :'" + mName + '\''
                + ", PhoneNumber :'" + mPhoneNumber + '\''
                + ", Index :'" + mIndex + '\''
                + '}';
    }
}
