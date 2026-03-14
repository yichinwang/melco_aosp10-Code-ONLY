/**
 * @file       VolumeData.java
 * @brief      Class for storing volume data
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Austin Renitez C
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief This class contains implementation for VolumeData
 */
public class VolumeData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<VolumeData> CREATOR = new Creator<VolumeData>() {
        @Override
        public VolumeData createFromParcel(Parcel in) {
            return new VolumeData(in);
        }

        @Override
        public VolumeData[] newArray(int size) {
            return new VolumeData[size];
        }
    };

    /**
     * Integer array to store volume level
     */
    private int[] mVolume;

    /**
     * Integer variable to store current volume group
     */
    private int mCurrentVolumeGroup;

    /**
     * Integer variable to store volume request id
     */
    private int mRequestId;

    /**
     * @brief Constructor for this class.
     * @param volumeGroup : Current volume group
     * @param volume : All Volume level
     * @param requestId : requestId
     */
    public VolumeData(int volumeGroup, int[] volume, int requestId) {
        mCurrentVolumeGroup = volumeGroup;
        mVolume = volume.clone();
        mRequestId = requestId;
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public VolumeData(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *       instance's marshaled representation. For example, if the object will
     *       include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *       the return value of this method must include the
     *       @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return a bitmask indicating the set of special object types marshaled
     *        by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeIntArray(mVolume);
        dest.writeInt(mCurrentVolumeGroup);
        dest.writeInt(mRequestId);
    }

    /**
     * @brief Read from parcel class
     * @param in : parcel object
     */
    public void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        if (in != null) {
            mVolume = in.createIntArray();
            mCurrentVolumeGroup = in.readInt();
            mRequestId = in.readInt();
        } else {
            TraceLog.log(Log.WARN, TAG, "readFromParcel: parcel value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get volume
     * @return array : volume level
     */
    public int[] getVolume() {
        return mVolume.clone();
    }

    /**
     * @brief Function to set volume
     * @param volume : volume level
     */
    public void setVolume(int[] volume) {
        this.mVolume = volume.clone();
    }

    /**
     * @brief Function to get current volume group
     * @return int : current volume group
     */
    public int getCurrentVolumeGroup() {
        return mCurrentVolumeGroup;
    }

    /**
     * @brief Function to set current volume group
     * @param currentVolumeGroup : current volume group
     */
    public void setCurrentVolumeGroup(int currentVolumeGroup) {
        this.mCurrentVolumeGroup = currentVolumeGroup;
    }

    /**
     * @brief Function to get RequestId
     * @return int : requestId
     */
    public int getRequestId() {
        return mRequestId;
    }

    /**
     * @brief Function to set RequestId
     * @param requestId : requestId
     */
    public void setRequestId(int requestId) {
        this.mRequestId = requestId;
    }

    /**
     * @return String : VolumeData values
     * @brief Method to return VolumeData class values as string
     */
    @Override
    public String toString() {
        return "VolumeData{"
                + "mVolume=" + Arrays.toString(mVolume)
                + ", mCurrentVolumeGroup=" + mCurrentVolumeGroup
                + ", mRequestId=" + mRequestId
                + '}';
    }
}
