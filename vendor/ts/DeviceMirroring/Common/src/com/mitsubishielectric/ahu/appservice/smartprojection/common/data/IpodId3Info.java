///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIdThreeInfo.java
/// @brief   The iPod ID3 info
/// @details The iPod ID3 info for IpodIapService,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-07-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-07-12                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * The device data for iPodService.
 */
public class IpodId3Info implements Parcelable {

    private String mTitle;
    private String mAlbum;
    private String mArtist;
    private String mGenre;
    private String mComposer;
    private boolean mIsChangePositionAvaible;
    private boolean[] mBarry = new boolean[1];
    private String mPid;
    private int mMediaType;
    private String mAppName;
    private String mAppBundleid;


    public IpodId3Info() {
    }

    /**
     *IpodIdThreeInfo.
     */
    public IpodId3Info(String title, String album,
                       String artist, String genre,
                       String composer, boolean isChangePositionAvaible,
                       String pid, int mediaType,
                       String appName, String appBundleid) {
        this.mTitle = title;
        this.mAlbum = album;
        this.mArtist = artist;
        this.mGenre = genre;
        this.mComposer = composer;
        this.mIsChangePositionAvaible = isChangePositionAvaible;
        this.mBarry[0] = isChangePositionAvaible;
        this.mPid = pid;
        this.mMediaType = mediaType;
        this.mAppName = appName;
        this.mAppBundleid = appBundleid;
    }

    /**
     *IpodIdThreeInfo.
     */
    public IpodId3Info(Parcel in) {
        mTitle = in.readString();
        mAlbum = in.readString();
        mArtist = in.readString();
        mGenre = in.readString();
        mComposer = in.readString();
        in.readBooleanArray(mBarry);
        mIsChangePositionAvaible = mBarry[0];
        mPid = in.readString();
        mMediaType = in.readInt();
        mAppName = in.readString();
        mAppBundleid = in.readString();
    }

    public static final Creator<IpodId3Info> CREATOR = new Creator<IpodId3Info>() {
        @Override
        public IpodId3Info createFromParcel(Parcel in) {
            return new IpodId3Info(in);
        }

        @Override
        public IpodId3Info[] newArray(int size) {
            return new IpodId3Info[size];
        }
    };

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String title) {
        this.mTitle = title;
    }


    public String getAlbum() {
        return mAlbum;
    }

    public void setAlbum(String album) {
        this.mAlbum = album;
    }

    public String getArtist() {
        return mArtist;
    }

    public void setArtist(String artist) {
        this.mArtist = artist;
    }

    public String getGenre() {
        return mGenre;
    }

    public void setGenre(String genre) {
        this.mGenre = genre;
    }

    public String getComposer() {
        return mComposer;
    }

    public void setComposer(String composer) {
        this.mComposer = composer;
    }

    public boolean getIsChangePositionAvaible() {
        return mIsChangePositionAvaible;
    }

    public void setIsChangePositionAvaible(boolean isChangePositionAvaible) {
        this.mIsChangePositionAvaible = isChangePositionAvaible;
    }

    public void setPid(String pid) {
        this.mPid = pid;
    }

    public String getPid() {
        return mPid;
    }

    public void setMediaType(int mediaType) {
        this.mMediaType = mediaType;
    }

    public int getMediaType() {
        return mMediaType;
    }

    public void setAppName(String appName) {
        this.mAppName = appName;
    }

    public String getAppName() {
        return mAppName;
    }

    public void setAppBundleid(String appBundleid) {
        this.mAppBundleid = appBundleid;
    }

    public String getAppBundleid() {
        return mAppBundleid;
    }

    @Override
    public String toString() {
        return "IpodInfo{" + "Title :'" + mTitle + '\''
                + ", Album :'" + mAlbum + '\''
                + ", Artist :'" + mArtist + '\''
                + ", Genre :'" + mGenre + '\''
                + ", Composer :'" + mComposer + '\''
                + ", IsChangePositionAvaible :'" + mIsChangePositionAvaible + '\''
                + ", Pid : " + mPid + '\''
                + ", MediaType : " + mMediaType + '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mTitle);
        parcel.writeString(mAlbum);
        parcel.writeString(mArtist);
        parcel.writeString(mGenre);
        parcel.writeString(mComposer);
        parcel.writeBooleanArray(mBarry);
        parcel.writeString(mPid);
        parcel.writeInt(mMediaType);
        parcel.writeString(mAppName);
        parcel.writeString(mAppBundleid);
    }
}
