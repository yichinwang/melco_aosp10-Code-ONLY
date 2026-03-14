/**
 * @file       MetaDataInfoMessage.java
 * @brief      MetaDataInfoMessage provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataRadioAndDlsData;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provider the meta data details.
 */
public class MetaDataInfoMessage extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Variable to store the info code
     */
    private int mInfoCode;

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
    private transient ArrayList<MetaDataRadioAndDlsData> mDlsList;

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
    private transient ArrayList<MetaDataRadioAndDlsData> mRadioTextList;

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
     * Variable to store utf text.
     */
    private String mUtfText1;

    /**
     * Variable to store utf text.
     */
    private String mUtfText2;

    /**
     * Variable to store utf text.
     */
    private String mUtfText3;

    /**
     * Default constructor
     */
    public MetaDataInfoMessage() {
        mInfoCode = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mCurrentTimeMin = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mCurrentTimeSec = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mDlsList = new ArrayList<>();
        mPresetNumber = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mPreset = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mProgressBarPerc = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mPty = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mRadioTextList = new ArrayList<>();
        mTotalDurMin = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mTotalDurSec = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mTrafficAnnouncement = IpcServiceManagerConstants.DEFAULT_FRAMED_VALUE;
        mUtfText1 = null;
        mUtfText2 = null;
        mUtfText3 = null;
    }

    /**
     * @brief Cnstructor of the class.
     * @param metaDataInformation : Meta data.
     * @param text1 : First string text message.
     * @param text2 : Second string text message.
     * @param text3 : Third string text message.
     */
    public MetaDataInfoMessage(int infoCode, MetaDataInformation metaDataInformation,
                               String text1, String text2, String text3) {
        mInfoCode = infoCode;
        mCurrentTimeMin = metaDataInformation.getCurrentTimeMin();
        mCurrentTimeSec = metaDataInformation.getCurrentTimeSec();
        mDlsList = metaDataInformation.getDlsList();
        mPresetNumber = metaDataInformation.getPresetNumber();
        mPreset = metaDataInformation.getPreset();
        mProgressBarPerc = metaDataInformation.getProgressBarPerc();
        mPty = metaDataInformation.getPty();
        mRadioTextList = metaDataInformation.getRadioTextList();
        mTotalDurMin = metaDataInformation.getTotalDurMin();
        mTotalDurSec = metaDataInformation.getTotalDurSec();
        mTrafficAnnouncement = metaDataInformation.getTrafficAnnouncement();
        mUtfText1 = text1;
        mUtfText2 = text2;
        mUtfText3 = text3;
    }

    /**
     * @brief Method to update Metadata object.
     * @param metaDataInformation newly received current time Metadata information.
     */
    public void updateCurrentTimeMetaData(MetaDataInfoMessage metaDataInformation) {
        if (metaDataInformation != null) {
            mCurrentTimeMin = metaDataInformation.getCurrentTimeMin();
            mCurrentTimeSec = metaDataInformation.getCurrentTimeSec();
            mPresetNumber = metaDataInformation.getPresetNumber();
            mPreset = metaDataInformation.getPreset();
            mProgressBarPerc = metaDataInformation.getProgressBarPerc();
            mPty = metaDataInformation.getPty();
            mTotalDurMin = metaDataInformation.getTotalDurMin();
            mTotalDurSec = metaDataInformation.getTotalDurSec();
            mTrafficAnnouncement = metaDataInformation.getTrafficAnnouncement();
        }
    }

    /**
     * @brief Method to get the info code.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Method to get the current time in minute.
     */
    public int getCurrentTimeMin() {
        return mCurrentTimeMin;
    }

    /**
     * @brief Method to get the current time in second.
     */
    public int getCurrentTimeSec() {
        return mCurrentTimeSec;
    }

    /**
     * @brief Method to get the DLS data.
     */
    public List<MetaDataRadioAndDlsData> getDlsList() {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (mDlsList != null) {
            temp = new ArrayList<>(mDlsList);
        }
        return temp;
    }

    /**
     * @brief Method to get the preset number.
     */
    public int getPresetNumber() {
        return mPresetNumber;
    }

    /**
     * @brief Method to get the preset.
     */
    public int getPreset() {
        return mPreset;
    }

    /**
     * @brief Method to get the progress bar percentage.
     */
    public int getProgressBarPerc() {
        return mProgressBarPerc;
    }

    /**
     * @brief Method to get the pty.
     */
    public int getPty() {
        return mPty;
    }


    /**
     * @brief Method to get the radio text data.
     */
    public List<MetaDataRadioAndDlsData> getRadioTextList() {
        ArrayList<MetaDataRadioAndDlsData> temp = new ArrayList<>();
        if (mRadioTextList != null) {
            temp = new ArrayList<>(mRadioTextList);
        }
        return temp;
    }

    /**
     * @brief Method to get total duration in minute.
     */
    public int getTotalDurMin() {
        return mTotalDurMin;
    }

    /**
     * @brief Method to get total duration in second.
     */
    public int getTotalDurSec() {
        return mTotalDurSec;
    }


    /**
     * @brief Method to get traffic announcement.
     */
    public int getTrafficAnnouncement() {
        return mTrafficAnnouncement;
    }

    /**
     * @brief Method to get first utf text.
     */
    public String getUtfText1() {
        return mUtfText1;
    }

    /**
     * @brief Method to get second utf text.
     */
    public String getUtfText2() {
        return mUtfText2;
    }

    /**
     * @brief Method to get third utf text.
     */
    public String getUtfText3() {
        return mUtfText3;
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "" + mCurrentTimeMin + "," + mCurrentTimeSec + "," + mDlsList + "," + mPresetNumber
                + "," + mPreset + "," + mProgressBarPerc + "," + mPty + "," + mRadioTextList
                + "," + mTotalDurMin + "," + mTotalDurSec + "," + mTrafficAnnouncement + "," + mUtfText1
                + "," + mUtfText2 + "," + mUtfText3;
    }
}
