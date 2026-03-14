///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodDataInfo.java
/// @brief   The iPod data
/// @details The iPod data for IpodIapService,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-21
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-21                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * The device data for iPodService.
 */
public class IpodDataInfo implements Parcelable {

    private String mName;
    private int mDbCategoryType;
    private int mTrackId;

    public IpodDataInfo() {
    }

    /**
     * IpodDataInfo.
     */
    public IpodDataInfo(String musicName, int albumTrackIndex, int trackId) {
        this.mName = musicName;
        this.mDbCategoryType = albumTrackIndex;
        this.mTrackId = trackId;
    }

    protected IpodDataInfo(Parcel in) {
        mName = in.readString();
        mDbCategoryType = in.readInt();
        mTrackId = in.readInt();
    }

    public static final Creator<IpodDataInfo> CREATOR = new Creator<IpodDataInfo>() {
        @Override
        public IpodDataInfo createFromParcel(Parcel in) {
            return new IpodDataInfo(in.readString(), in.readInt(), in.readInt());
        }

        @Override
        public IpodDataInfo[] newArray(int size) {
            return new IpodDataInfo[size];
        }
    };

    public String getName() {
        return mName;
    }

    public void setName(String name) {
        this.mName = name;
    }


    public int getDbCategoryType() {
        return mDbCategoryType;
    }

    public void setDbCategoryType(int dbCategoryType) {
        this.mDbCategoryType = dbCategoryType;
    }

    public int getTrackId() {
        return mTrackId;
    }

    public void setTrackId(int trackId) {
        this.mTrackId = trackId;
    }

    @Override
    public String toString() {
        return "IpodInfo{" + "MusicName='" + mName + '\''
                + ", DbCategoryType='" + mDbCategoryType + '\''
                + ", TrackId='" + mTrackId + '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mName);
        parcel.writeInt(mDbCategoryType);
        parcel.writeInt(mTrackId);
    }
}
