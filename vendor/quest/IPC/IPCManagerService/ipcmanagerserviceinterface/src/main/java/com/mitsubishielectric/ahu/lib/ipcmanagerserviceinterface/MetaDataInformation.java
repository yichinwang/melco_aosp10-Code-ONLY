/**
 * @file       MetaDataInformation.java
 * @brief      MetaDataInformation provide the model to store the call details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;

/**
 * @biref Class to store the meta data details.
 */
public class MetaDataInformation implements Parcelable {

    public static final Creator<MetaDataInformation> CREATOR = new Creator<MetaDataInformation>() {
        @Override
        public MetaDataInformation createFromParcel(Parcel in) {
            return new MetaDataInformation(in);
        }

        @Override
        public MetaDataInformation[] newArray(int size) {
            return new MetaDataInformation[size];
        }
    };

    /**
     * Variable to store the value of current time in minute
     */
    private int mCurrentTimeMin;

    /**
     * Variable to store the value of current time in second
     */
    private int mCurrentTimeSec;

    /**
     * Variable to store the value of DLS
     */
    private ArrayList<MetaDataRadioAndDlsData> mDlsList;

    /**
     * Variable to store the value of preset number
     */
    private int  mPresetNumber;

    /**
     * Variable to store the value of preset
     */
    private int  mPreset;

    /**
     * Variable to store the value of progress bar percentage
     */
    private int  mProgressBarPerc;

    /**
     * Variable to store the value of PTY
     */
    private int  mPty;

    /**
     * Variable to store the value of radio text
     */
    private ArrayList<MetaDataRadioAndDlsData> mRadioTextList;

    /**
     * Variable to store the value of total duration in minute
     */
    private int mTotalDurMin;

    /**
     * Variable to store the value of total duration in second
     */
    private int mTotalDurSec;

    /**
     * Variable to store the value of total duration in second
     */
    private int mTrafficAnnouncement;

    /**
     * @brief Parameter Constructor.
     * @param in Parcel Data.
     */
    protected MetaDataInformation(Parcel in) {
        mCurrentTimeMin = in.readInt();
        mCurrentTimeSec = in.readInt();
        mDlsList = in.readArrayList(MetaDataRadioAndDlsData.class.getClassLoader());
        mPresetNumber = in.readInt();
        mPreset = in.readInt();
        mProgressBarPerc = in.readInt();
        mPty = in.readInt();
        mRadioTextList = in.readArrayList(MetaDataRadioAndDlsData.class.getClassLoader());
        mTotalDurMin = in.readInt();
        mTotalDurSec = in.readInt();
        mTrafficAnnouncement = in.readInt();

    }

    /**
     * @breif Default constructor
     */
    public MetaDataInformation() {}

    /**
     * @brief Method to set the current time in minute.
     * @param currentTimeMin Current time in minute.
     */
    public void setCurrentTimeMin(int currentTimeMin) {
        this.mCurrentTimeMin = currentTimeMin;
    }

    /**
     * @brief Method to get the current time in minute.
     */
    public int getCurrentTimeMin() {
        return mCurrentTimeMin;
    }

    /**
     * @brief Method to set the current time in second.
     * @param currentTimeSec Current time in second.
     */
    public void setCurrentTimeSec(int currentTimeSec) {
        this.mCurrentTimeSec = currentTimeSec;
    }

    /**
     * @brief Method to get the current time in second.
     */
    public int getCurrentTimeSec() {
        return mCurrentTimeSec;
    }

    /**
     * @brief Method to set DLS data.
     * @param dlsList DLS data.
     */
    public void setDlsList(ArrayList<MetaDataRadioAndDlsData> dlsList) {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (dlsList != null) {
            temp = new ArrayList<>(dlsList);
        }
        this.mDlsList = temp;
    }

    /**
     * @brief Method to get the DLS data.
     */
    public ArrayList<MetaDataRadioAndDlsData> getDlsList() {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (mDlsList != null) {
            temp = new ArrayList<>(mDlsList);
        }
        return temp;
    }

    /**
     * @brief Method to set preset number.
     * @param presetNumber Preset Number.
     */
    public void setPresetNumber(int presetNumber) {
        this.mPresetNumber = presetNumber;
    }

    /**
     * @brief Method to get the preset number.
     */
    public int getPresetNumber() {
        return mPresetNumber;
    }

    /**
     * @brief Method to set preset.
     * @param preset preset is available or not.
     */
    public void setPreset(int preset) {
        this.mPreset = preset;
    }

    /**
     * @brief Method to get the preset.
     */
    public int getPreset() {
        return mPreset;
    }

    /**
     * @brief Method to set progress bar percentage.
     * @param progressBarPerc progress bar percentage.
     */
    public void setProgressBarPerc(int progressBarPerc) {
        this.mProgressBarPerc = progressBarPerc;
    }

    /**
     * @brief Method to get the progress bar percentage.
     */
    public int getProgressBarPerc() {
        return mProgressBarPerc;
    }

    /**
     * @brief Method to set pty.
     * @param pty PTY value.
     */
    public void setPty(int pty) {
        this.mPty = pty;
    }

    /**
     * @brief Method to get the pty.
     */
    public int getPty() {
        return mPty;
    }

    /**
     * @brief Method to set radio text data.
     * @param radioTextList radio text data.
     */
    public void setRadioTextList(ArrayList<MetaDataRadioAndDlsData> radioTextList) {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (radioTextList != null) {
            temp = new ArrayList<>(radioTextList);
        }
        this.mRadioTextList = temp;
    }

    /**
     * @brief Method to get the radio text data.
     */
    public ArrayList<MetaDataRadioAndDlsData> getRadioTextList() {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (mRadioTextList != null) {
            temp = new ArrayList<>(mRadioTextList);
        }
        return temp;
    }

    /**
     * @brief Method to set total duration in minute.
     * @param totalDurMin total duration in minute.
     */
    public void setTotalDurMin(int totalDurMin) {
        this.mTotalDurMin = totalDurMin;
    }

    /**
     * @brief Method to get total duration in minute.
     */
    public int getTotalDurMin() {
        return mTotalDurMin;
    }

    /**
     * @brief Method to set total duration in second.
     * @param totalDurSec Total duration in second.
     */
    public void setTotalDurSec(int totalDurSec) {
        this.mTotalDurSec = totalDurSec;
    }

    /**
     * @brief Method to get total duration in second.
     */
    public int getTotalDurSec() {
        return mTotalDurSec;
    }

    /**
     * @brief Method to set traffic announcement.
     * @param trafficAnnouncement Trafic announcement value.
     */
    public void setTrafficAnnouncement(int trafficAnnouncement) {
        this.mTrafficAnnouncement = trafficAnnouncement;
    }

    /**
     * @brief Method to get traffic announcement.
     */
    public int getTrafficAnnouncement() {
        return mTrafficAnnouncement;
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

        dest.writeInt(mCurrentTimeMin);
        dest.writeInt(mCurrentTimeSec);
        dest.writeList(mDlsList);
        dest.writeInt(mPresetNumber);
        dest.writeInt(mPreset);
        dest.writeInt(mProgressBarPerc);
        dest.writeInt(mPty);
        dest.writeList(mRadioTextList);
        dest.writeInt(mTotalDurMin);
        dest.writeInt(mTotalDurSec);
        dest.writeInt(mTrafficAnnouncement);
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return mCurrentTimeMin + "," + mCurrentTimeSec + "," + mDlsList + ","
                + mPresetNumber + "," + mPreset + "," + mProgressBarPerc + "," + mPty + ","
                + mRadioTextList + "," + mTotalDurMin + "," + mTotalDurSec + ","
                + mTrafficAnnouncement;
    }
}
