/**
 * @file       MetaDataRadioAndDlsData.java
 * @brief      MetaDataRadioAndDlsData provide the model to store the call details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @biref Class to store the radio and dls data of meta data info.
 */
public class MetaDataRadioAndDlsData implements Parcelable {

    public static final Creator<MetaDataRadioAndDlsData> CREATOR = new Creator<MetaDataRadioAndDlsData>() {
        @Override
        public MetaDataRadioAndDlsData createFromParcel(Parcel in) {
            return new MetaDataRadioAndDlsData(in);
        }

        @Override
        public MetaDataRadioAndDlsData[] newArray(int size) {
            return new MetaDataRadioAndDlsData[size];
        }
    };

    /**
     * Instance to store the contact call type.
     */
    private int mRadioOrDlsType;

    /**
     * Instance to store the Name or phone number.
     */
    private String mRadioOrDlsText;


    protected MetaDataRadioAndDlsData(Parcel in) {
        mRadioOrDlsType = in.readInt();
        mRadioOrDlsText = in.readString();
    }

    /**
     * @breif Default constructor
     */
    public MetaDataRadioAndDlsData() {}

    /**
     * @brief Method to set the Radio or Dls type.
     * @param radioOrDlsType It can be Radio or dls type.
     */
    public void setRadioOrDlsType(int radioOrDlsType) {
        this.mRadioOrDlsType = radioOrDlsType;
    }

    /**
     * @brief Method to set the Radio or Dls text value.
     * @param radioOrDlsText It can be Radio or dls text value.
     */
    public void setRadioOrDlsText(String radioOrDlsText) {
        this.mRadioOrDlsText = radioOrDlsText;
    }

    /**
     * @brief Method to get the Radio or Dls type.
     */
    public int getRadioOrDlsType() {
        return mRadioOrDlsType;
    }

    /**
     * @brief Method to get the Radio or Dls text value.
     */
    public String getRadioOrDlsText() {
        return mRadioOrDlsText;
    }

    /**
     * @brief Parcelable object description
     * @return length of the description.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Method to write data in parcelable object.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mRadioOrDlsType);
        dest.writeString(mRadioOrDlsText);
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "" + mRadioOrDlsType + "," + mRadioOrDlsText;
    }
}
