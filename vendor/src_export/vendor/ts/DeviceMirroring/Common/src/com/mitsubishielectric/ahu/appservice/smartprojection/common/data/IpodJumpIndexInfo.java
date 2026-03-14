///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodJumpIndexInfo.java
/// @brief   The iPod jump index
/// @details The iPod jump index for HMI.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-09-18
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-09-18                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * The jump index data for ABC-Jump.
 */
public class IpodJumpIndexInfo implements Parcelable {

    private String mJumpSection;
    private int mJumpIndex;

    public IpodJumpIndexInfo() {
    }

    /**
     * IpodJumpIndexInfo.
     */
    public IpodJumpIndexInfo(String jumpSection, int jumpIndex) {
        this.mJumpSection = jumpSection;
        this.mJumpIndex = jumpIndex;
    }

    protected IpodJumpIndexInfo(Parcel in) {
        mJumpSection = in.readString();
        mJumpIndex = in.readInt();
    }

    public static final Creator<IpodJumpIndexInfo> CREATOR = new Creator<IpodJumpIndexInfo>() {
        @Override
        public IpodJumpIndexInfo createFromParcel(Parcel in) {
            return new IpodJumpIndexInfo(in.readString(), in.readInt());
        }

        @Override
        public IpodJumpIndexInfo[] newArray(int size) {
            return new IpodJumpIndexInfo[size];
        }
    };

    public String getJumpSection() {
        return mJumpSection;
    }

    public void setJumpSection(String jumpSection) {
        this.mJumpSection = jumpSection;
    }


    public int getJumpIndex() {
        return mJumpIndex;
    }

    public void setJumpIndex(int jumpIndex) {
        this.mJumpIndex = jumpIndex;
    }

    @Override
    public String toString() {
        return "IpodJumpIndexInfo{" + "JumpSection='" + mJumpSection + '\''
                + ", JumpIndex='" + mJumpIndex + '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mJumpSection);
        parcel.writeInt(mJumpIndex);
    }
}
