///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    MusicList.java
/// @brief   The music list.
/// @details The iPod music list for IpodIapService,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-08-27
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-08-27                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

public class MusicList implements Parcelable, Cloneable {
    private String mName;
    private String mPid;
    private int mIndex;
    private String mInitial;
    private String mKoName;

    /**
     * ipod media list.
     */
    public MusicList(String name, String id, int index, String initial, String koname) {
        mName = name;
        mPid = id;
        mIndex = index;
        mInitial = initial;
        mKoName = koname;
    }

    protected MusicList(Parcel in) {
        mName = in.readString();
        mPid = in.readString();
        mIndex = in.readInt();
        mInitial = in.readString();
        mKoName = in.readString();
    }

    public static final Creator<MusicList> CREATOR = new Creator<MusicList>() {
        @Override
        public MusicList createFromParcel(Parcel in) {
            return new MusicList(in);
        }

        @Override
        public MusicList[] newArray(int size) {
            return new MusicList[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mName);
        parcel.writeString(mPid);
        parcel.writeInt(mIndex);
        parcel.writeString(mInitial);
        parcel.writeString(mKoName);
    }

    public String getName() {
        return mName;
    }

    public void setName(String name) {
        this.mName = name;
    }

    public String getPid() {
        return mPid;
    }

    public void setPid(String pid) {
        this.mPid = pid;
    }

    public int getIndex() {
        return mIndex;
    }

    public void setIndex(int index) {
        this.mIndex = index;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    public String getInitial() {
        return mInitial;
    }

    public void setInitial(String initial) {
        this.mInitial = initial;
    }

    public String getKoName() {
        return mKoName;
    }

    public void setKoName(String koname) {
        this.mKoName = koname;
    }

    @Override
    public String toString() {
        return "MusicList{" + "Name :'" + mName + '\''
                + ", Pid :'" + mPid + '\''
                + ", Index :'" + mIndex + '\''
                + ", Initial :'" + mInitial + '\''
                + ", KoName :'" + mKoName + '\'' + '}';
    }
}