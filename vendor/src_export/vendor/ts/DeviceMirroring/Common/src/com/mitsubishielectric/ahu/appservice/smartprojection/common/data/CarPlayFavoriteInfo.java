///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayFavoriteInfo.java
/// @brief   The favorite info.
/// @details The favorite info for CarPlay.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-02-16
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2020-02-16                    shichuangkai                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

/**
 * The favorite info for carplay.
 */
public class CarPlayFavoriteInfo implements Parcelable, Cloneable {

    private int mSize;
    private int mTotalCount;
    private int mStartIndex;
    private int mEndIndex;
    private ArrayList<CarPlayFavoriteItem> mCarPlayFavoriteList = new ArrayList<>();

    public CarPlayFavoriteInfo() {
    }

    /**
     * carplay favorite info.
     */
    public CarPlayFavoriteInfo(ArrayList<CarPlayFavoriteItem> carPlayFavoritelist ,
                         int size, int total, int start, int end) {
        mSize = size;
        mTotalCount = total;
        mStartIndex = start;
        mEndIndex = end;
        mCarPlayFavoriteList.clear();
        mCarPlayFavoriteList.addAll(carPlayFavoritelist);
    }

    protected CarPlayFavoriteInfo(Parcel in) {
        mSize = in.readInt();
        mTotalCount = in.readInt();
        mStartIndex = in.readInt();
        mEndIndex = in.readInt();
        mCarPlayFavoriteList.clear();
        in.readList(mCarPlayFavoriteList, getClass().getClassLoader());
    }

    public static final Creator<CarPlayFavoriteInfo> CREATOR = new Creator<CarPlayFavoriteInfo>() {
        @Override
        public CarPlayFavoriteInfo createFromParcel(Parcel in) {
            return new CarPlayFavoriteInfo(in);
        }

        @Override
        public CarPlayFavoriteInfo[] newArray(int size) {
            return new CarPlayFavoriteInfo[size];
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
        parcel.writeList(mCarPlayFavoriteList);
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

    public ArrayList<CarPlayFavoriteItem> getCarPlayFavoriteList() {
        return mCarPlayFavoriteList;
    }

    public void setFavoriteList(ArrayList<CarPlayFavoriteItem> carplayFavoriteList) {
        this.mCarPlayFavoriteList = carplayFavoriteList;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        String arrStr = "";
        for (int i = 0; i < mCarPlayFavoriteList.size(); i++) {
            arrStr += mCarPlayFavoriteList.get(i).getName() + ", \n";

        }
        return "CarPlayRecentInfo{" + "Size :'" + mSize + '\n'
                + ", TotalCount :'" + mTotalCount + '\n'
                + ", StartIndex :'" + mStartIndex + '\n'
                + ", EndIndex :'" + mEndIndex + '\n'
                + ", CarPlayFavoriteList :'" + arrStr + '\n'
                + '}';
    }
}