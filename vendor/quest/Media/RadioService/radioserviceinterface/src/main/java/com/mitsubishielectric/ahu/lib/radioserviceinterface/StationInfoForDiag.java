/**
 * @file      StationInfoForDiag.java
 * @brief     This is the class for radio station information for engineering/diag mode
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;

/**
 * @brief Radio StationInfoForDiag class inherited from StationInfo.
 */
public class StationInfoForDiag extends StationInfo {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<StationInfoForDiag> CREATOR = new Creator<StationInfoForDiag>() {

        // Return the instances of  StationInfo Parcelable class.
        public StationInfoForDiag createFromParcel(Parcel source) {
            return new StationInfoForDiag(source);
        }

        //Return the the size of StationInfo
        public StationInfoForDiag[] newArray(int size) {
            return new StationInfoForDiag[size];
        }
    };

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    public StationInfoForDiag(Parcel in) {
        super(in);
    }

    /**
     * @brief This is empty constructor for StationInfo.
     */
    public StationInfoForDiag() {
    }
}
