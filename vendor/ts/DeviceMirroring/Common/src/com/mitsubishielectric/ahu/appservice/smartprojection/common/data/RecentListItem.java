///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    RecentListItem.java
/// @brief   The recent item.
/// @details The recent item for CarPlay.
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


public class RecentListItem implements Parcelable {
    private String mContactName;
    private String mContactNumber;
    private String mCallDate;
    private int mCallDateTime;
    private int mCallType;
    private int mContactType;
    private int mCallLogCount;


    /**
     * carplay recent item data.
     */
    public RecentListItem() {

    }

    protected RecentListItem(Parcel in) {
        mContactName = in.readString();
        mContactNumber = in.readString();
        mCallDate = in.readString();
        mCallDateTime = in.readInt();
        mCallType = in.readInt();
        mContactType = in.readInt();
        mCallLogCount = in.readInt();
    }

    public static final Creator<RecentListItem> CREATOR = new Creator<RecentListItem>() {
        @Override
        public RecentListItem createFromParcel(Parcel in) {
            return new RecentListItem(in);
        }

        @Override
        public RecentListItem[] newArray(int size) {
            return new RecentListItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mContactName);
        parcel.writeString(mContactNumber);
        parcel.writeString(mCallDate);
        parcel.writeInt(mCallDateTime);
        parcel.writeInt(mCallType);
        parcel.writeInt(mContactType);
        parcel.writeInt(mCallLogCount);
    }

    /*
     * Get Contact Name.
     */
    public String getContactName() {
        return mContactName;
    }

    /*
     * Set Contact Name.
     */
    public void setContactName(String contactName) {
        this.mContactName = contactName;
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
     * Get Call Date.
     * Format is HH:mm:ss YYYY/MM/DD
     * 00:00:00 2020/04/20
     */
    public String getCallDate() {
        return mCallDate;
    }

    /*
     * Set Call Date.
     * Format is HH:mm:ss YYYY/MM/DD
     * 00:00:00 2020/04/20
     */
    public void setCallDate(String callDate) {
        this.mCallDate = callDate;
    }

    /*
     * Get Call Date Time.
     * mCallDateTime: calling duration(s).
     * Unit: s.
     */
    public int getCallDateTime() {
        return mCallDateTime;
    }

    /*
     * Set Call Date Time.
     * callDateTime: calling duration(s).
     * Unit: s.
     * This parameter is only sent when callLogCount is 1.
     */
    public void setCallDateTime(int callDateTime) {
        this.mCallDateTime = callDateTime;
    }

    /*
     * Get Call Type.
     * mCallType: 0 unknown   1 incoming  2 outgoing  3 missed.
     */
    public int getCallType() {
        return mCallType;
    }

    /*
     * Set Call Type.
     * callType: unknown = 0,incoming = 1,outgoing = 2,missed = 3.
     */
    public void setCallType(int callType) {
        this.mCallType = callType;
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

    /*
     * Get CallLogCount.
     * mCallLogCount: occurrences of a particular call .
     */
    public int getCallLogCount() {
        return mCallLogCount;
    }

    /*
     * Set CallLogCount.
     * callLogCount: occurrences of a particular call.
     * This parameter will always be 1 unless RecentsListCombine is True.
     */
    public void setCallLogCount(int callLogCount) {
        this.mCallLogCount = callLogCount;
    }

    @Override
    public String toString() {
        return "RecentListItem{" + "Name :'" + mContactName + '\''
                + ", PhoneNumber :'" + mContactNumber + '\''
                + '}';
    }
}
