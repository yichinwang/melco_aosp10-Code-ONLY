///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkDeviceData.java
/// @brief   The LinkDeviceData
/// @details The LinkDeviceData for aidl between sdk and service.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * The LinkDeviceData for aidl between sdk and service.
 */
public class LinkDeviceData implements Parcelable {

    /**
     * The construction method of LinkDeviceData.
     */
    public LinkDeviceData() {

    }

    /**
     * The construction method of LinkDeviceData.
     * @param in Parcel object .
     */
    public LinkDeviceData(Parcel in) {

    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {

    }

    public static final Parcelable.Creator<LinkDeviceData> CREATOR = new Creator<LinkDeviceData>() {

        @Override
        public LinkDeviceData createFromParcel(Parcel source) {
            LinkDeviceData data = new LinkDeviceData(source);
            return data;
        }

        @Override
        public LinkDeviceData[] newArray(int size) {
            return new LinkDeviceData[size];
        }

    };
}