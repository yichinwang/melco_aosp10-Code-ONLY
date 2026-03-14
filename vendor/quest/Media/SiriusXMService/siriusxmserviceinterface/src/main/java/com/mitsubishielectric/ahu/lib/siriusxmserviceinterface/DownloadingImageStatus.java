/*
 * @file      DownloadingImageStatus.java
 * @brief     This is the data model class used for the response of Image state update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the data model class used for the response of Image mState update.
 */
public class DownloadingImageStatus implements Parcelable {

    /**
     * Member variable for keeping the type.
     */
    private int mType;

    /**
     * Member variable for keeping the uri string list.
     */
    private int mState;

    /**
     * @brief The parametrized constructor for the class.
     * @param type  : The type of the image.
     * @param state : The state of the image task.
     */
    public DownloadingImageStatus(int type, int state) {
        mType = type;
        mState = state;
    }

    /**
     * @brief  This method is called to get the type.
     * @return mType : The type of the image.
     */
    public int getType() {
        return mType;
    }

    /**
     * @brief This method is called for set the type.
     * @param type : The type of the image.
     */
    public void setType(int type) {
        mType = type;
    }

    /**
     * @brief  This method is called to get the state.
     * @return mState : The state of the image task.
     */
    public int getState() {
        return mState;
    }

    /**
     * @brief This method is called for set the state.
     * @param state : The state of the image task.
     */
    public void setState(int state) {
        mState = state;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected DownloadingImageStatus(Parcel in) {
        mType = in.readInt();
        mState = in.readInt();
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mType);
        dest.writeInt(mState);
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */

    public static final Creator<DownloadingImageStatus> CREATOR = new Creator<DownloadingImageStatus>() {
        @Override
        public DownloadingImageStatus createFromParcel(Parcel source) {
            return new DownloadingImageStatus(source);
        }

        @Override
        public DownloadingImageStatus[] newArray(int size) {
            return new DownloadingImageStatus[size];
        }
    };
}
