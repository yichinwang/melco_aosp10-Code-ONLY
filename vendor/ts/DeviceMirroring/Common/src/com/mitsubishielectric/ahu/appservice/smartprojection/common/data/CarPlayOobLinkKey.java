///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkkeyAddress.java
/// @brief   LinkKey and MAC Address
/// @details the LinkKey and MAC Address for CarPlayOobManager.
/// @version 1.0
/// @author  xiongalong
/// @date    2018-09-29
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-09-29                    xiongalong                             Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;


/**
 * The device data for CarPlayOobManager.
 */
public class CarPlayOobLinkKey implements Parcelable {

    private String linkKey;
    private String macAddress;

    public CarPlayOobLinkKey() {

    }

    public CarPlayOobLinkKey(String linkKey, String macAddress) {
        this.linkKey = linkKey;
        this.macAddress = macAddress;
    }

    protected CarPlayOobLinkKey(Parcel in) {
        linkKey = in.readString();
        macAddress = in.readString();
    }

    public static final Creator<CarPlayOobLinkKey> CREATOR = new Creator<CarPlayOobLinkKey>() {
        @Override
        public CarPlayOobLinkKey createFromParcel(Parcel in) {
            return new CarPlayOobLinkKey(in);
        }

        @Override
        public CarPlayOobLinkKey[] newArray(int size) {
            return new CarPlayOobLinkKey[size];
        }
    };

    public String getLinkKey() {
        return linkKey;
    }

    public void setLinkKey(String linkKey) {
        this.linkKey = linkKey;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    @Override
    public String toString() {
        return "CarPlayOobLinkKey{"
               +  "linkKey='" + linkKey + '\''
               + ", macAddress='" + macAddress + '\''
               + '}';
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(linkKey);
        parcel.writeString(macAddress);
    }
}
