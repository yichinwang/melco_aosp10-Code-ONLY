/**
 * @file        MediaIndexingStatus.java
 * @brief       Class for storing Indexing Status details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for storing Indexing Status details.
 */
public class MediaIndexingStatus implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<MediaIndexingStatus> CREATOR = new Creator<MediaIndexingStatus>() {

        public MediaIndexingStatus createFromParcel(Parcel source) {
            return new MediaIndexingStatus(source);
        }

        public MediaIndexingStatus[] newArray(int size) {
            return new MediaIndexingStatus[size];
        }
    };

    /**
     * Integer variable to store indexing progress
     */
    private int mIndexingProgress;

    /**
     * Integer variable to store count
     */
    private int mCount;

    /**
     * Integer variable to store port number
     */
    private int mPort;

    /**
     * Integer variable to store indexing event triggered from status
     */
    private int mIndexingEventTriggerd;

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public MediaIndexingStatus(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Constructor for this class
     * @param indexingProgress : indexing progress
     * @param count : count
     */
    public MediaIndexingStatus(int indexingProgress, int count) {
        mIndexingProgress = indexingProgress;
        mCount = count;
        mPort = Constants.DEFAULT_INT_VALUE_ZERO;
        mIndexingEventTriggerd = Constants.IndexingEventTrigger.INDEXING;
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
        TraceLog.entryLog();
        if (dest != null) {
            dest.writeInt(mIndexingProgress);
            dest.writeInt(mCount);
            dest.writeInt(mPort);
            dest.writeInt(mIndexingEventTriggerd);
        } else {
            TraceLog.log(Log.WARN, TAG, "writeToParcel: parcel value is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Read from parcel class
     * @param in : parcel object
     */
    public void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        if (in != null) {
            mIndexingProgress = in.readInt();
            mCount = in.readInt();
            mPort = in.readInt();
            mIndexingEventTriggerd = in.readInt();
        } else {
            TraceLog.log(Log.WARN, TAG, "readFromParcel: parcel value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get indexing progress
     * @return int : indexingProgress: indexing Progress
     */
    public int getIndexingProgress() {
        return mIndexingProgress;
    }

    /**
     * @brief Method to set indexing progress
     * @param indexingProgress : indexing progress
     */
    public void setIndexingProgress(int indexingProgress) {
        mIndexingProgress = indexingProgress;
    }

    /**
     * @brief Method to get index count
     * @return int : index count
     */
    public int getCount() {
        return mCount;
    }

    /**
     * @brief Method to set index count
     * @param count : index count
     */
    public void setCount(int count) {
        mCount = count;
    }

    /**
     * @brief Method to get port number
     * @return int : port number
     */
    public int getPort() {
        return mPort;
    }

    /**
     * @brief Method to set port number
     * @param port : port number
     */
    public void setPort(int port) {
        mPort = port;
    }

    /**
     * @brief Method to get indexing event triggered
     * @return int : event triggered
     */
    public int getIndexingEventTrigger() {
        return mIndexingEventTriggerd;
    }

    /**
     * @brief Method to set indexing event triggered
     * @param eventTriggered : eventTriggered
     */
    public void setIndexingEventTrigger(int eventTriggered) {
        this.mIndexingEventTriggerd = eventTriggered;
    }
}
