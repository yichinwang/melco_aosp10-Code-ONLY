///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodMediaInfo.java
/// @brief   The media info.
/// @details The iPod media info for IpodIapService,IpodIapManager.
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

import java.util.ArrayList;
import java.util.List;

/**
 * The media info for iPodService.
 */
public class IpodMediaInfo implements Parcelable, Cloneable {

    private int mSize;
    private int mTotalCount;
    private int mStartIndex;
    private int mEndIndex;
    private int mLevel;
    private int mCategoryType;
    private int mSubCount;
    private ArrayList<MusicList> mMusicList = new ArrayList<>();

    public IpodMediaInfo() {
    }

    /**
     * ipod media info.
     */
    public IpodMediaInfo(ArrayList<MusicList> musiclist ,
                         int size, int total, int start, int end,
                         int level, int category, int subCount) {
        mSize = size;
        mTotalCount = total;
        mStartIndex = start;
        mEndIndex = end;
        mLevel = level;
        mCategoryType = category;
        mSubCount = subCount;
        mMusicList.clear();
        mMusicList.addAll(musiclist);
    }

    protected IpodMediaInfo(Parcel in) {
        mSize = in.readInt();
        mTotalCount = in.readInt();
        mStartIndex = in.readInt();
        mEndIndex = in.readInt();
        mLevel = in.readInt();
        mCategoryType = in.readInt();
        mSubCount = in.readInt();
        mMusicList.clear();
        in.readList(mMusicList, getClass().getClassLoader());
        //mMusicList = in.readArrayList(getClass().getClassLoader());
    }

    public static final Creator<IpodMediaInfo> CREATOR = new Creator<IpodMediaInfo>() {
        @Override
        public IpodMediaInfo createFromParcel(Parcel in) {
            return new IpodMediaInfo(in);
        }

        @Override
        public IpodMediaInfo[] newArray(int size) {
            return new IpodMediaInfo[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(mSize);
        parcel.writeInt(mTotalCount);
        parcel.writeInt(mStartIndex);
        parcel.writeInt(mEndIndex);
        parcel.writeInt(mLevel);
        parcel.writeInt(mCategoryType);
        parcel.writeInt(mSubCount);
        parcel.writeList(mMusicList);
    }

    public int getSize() {
        return mSize;
    }

    public void setSize(int size) {
        this.mSize = size;
    }

    public int getTotalCount() {
        return mTotalCount;
    }

    public void setTotalCount(int totalCount) {
        this.mTotalCount = totalCount;
    }

    public int getStartIndex() {
        return mStartIndex;
    }

    public void setStartIndex(int startIndex) {
        this.mStartIndex = startIndex;
    }

    public int getEndIndex() {
        return mEndIndex;
    }

    public void setEndIndex(int endIndex) {
        this.mEndIndex = endIndex;
    }

    public int getLevel() {
        return mLevel;
    }

    public void setLevel(int level) {
        this.mLevel = level;
    }

    public int getCategoryType() {
        return mCategoryType;
    }

    public void setCategoryType(int categoryType) {
        this.mCategoryType = categoryType;
    }

    public void setSubCount(int subCount) {
        this.mSubCount = subCount;
    }

    public int getSubCount() {
        return mSubCount;
    }

    public ArrayList<MusicList> getMusicList() {
        return mMusicList;
    }

    public void setMusicList(ArrayList<MusicList> musicList) {
        this.mMusicList = musicList;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        String arrStr = "";
        for (int i = 0; i < mMusicList.size(); i++) {
            arrStr += mMusicList.get(i).getName() + ", \n";

        }
        return "IpodMediaInfo{" + "Size :'" + mSize + '\n'
                + ", TotalCount :'" + mTotalCount + '\n'
                + ", StartIndex :'" + mStartIndex + '\n'
                + ", EndIndex :'" + mEndIndex + '\n'
                + ", Level :'" + mLevel + '\n'
                + ", CategoryType :'" + mCategoryType + '\n'
                + ", MusicList :'" + arrStr + '\n'
                + ", SubCount : " + mSubCount + '}';
    }
}