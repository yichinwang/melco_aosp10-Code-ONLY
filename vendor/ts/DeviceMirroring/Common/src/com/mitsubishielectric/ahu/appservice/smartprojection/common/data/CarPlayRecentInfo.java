///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayRecentInfo.java
/// @brief   The recent info.
/// @details The recent info for CarPlay.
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
 * The recent info for carplay.
 */
public class CarPlayRecentInfo implements Parcelable, Cloneable {

    private int mSize;
    private int mTotalCount;
    private int mStartIndex;
    private int mEndIndex;
    private ArrayList<CarPlayRecentItem> mCarPlayRecentList = new ArrayList<>();

    public CarPlayRecentInfo() {
    }

    /**
     * carplay recent info.
     */
    public CarPlayRecentInfo(ArrayList<CarPlayRecentItem> carPlayRecentlist ,
                         int size, int total, int start, int end) {
        mSize = size;
        mTotalCount = total;
        mStartIndex = start;
        mEndIndex = end;
        mCarPlayRecentList.clear();
        mCarPlayRecentList.addAll(carPlayRecentlist);
    }

    protected CarPlayRecentInfo(Parcel in) {
        mSize = in.readInt();
        mTotalCount = in.readInt();
        mStartIndex = in.readInt();
        mEndIndex = in.readInt();
        mCarPlayRecentList.clear();
        in.readList(mCarPlayRecentList, getClass().getClassLoader());
    }

    public static final Creator<CarPlayRecentInfo> CREATOR = new Creator<CarPlayRecentInfo>() {
        @Override
        public CarPlayRecentInfo createFromParcel(Parcel in) {
            return new CarPlayRecentInfo(in);
        }

        @Override
        public CarPlayRecentInfo[] newArray(int size) {
            return new CarPlayRecentInfo[size];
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
        parcel.writeList(mCarPlayRecentList);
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

    public ArrayList<CarPlayRecentItem> getCarPlayRecentList() {
        return mCarPlayRecentList;
    }

    public void setRecentList(ArrayList<CarPlayRecentItem> carplayRecentList) {
        this.mCarPlayRecentList = carplayRecentList;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        String arrStr = "";
        for (int i = 0; i < mCarPlayRecentList.size(); i++) {
            arrStr += mCarPlayRecentList.get(i).getName() + ", \n";

        }
        return "CarPlayRecentInfo{" + "Size :'" + mSize + '\n'
                + ", TotalCount :'" + mTotalCount + '\n'
                + ", StartIndex :'" + mStartIndex + '\n'
                + ", EndIndex :'" + mEndIndex + '\n'
                + ", CarPlayRecentList :'" + arrStr + '\n'
                + '}';
    }
}