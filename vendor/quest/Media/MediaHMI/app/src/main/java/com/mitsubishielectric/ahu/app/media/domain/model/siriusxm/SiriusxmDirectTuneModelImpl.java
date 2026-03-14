/**
 * @file      SiriusxmDirectTuneModelImpl.java
 * @brief     Model class for getting channel info for direct tune fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmDirectTuneModelImpl class.
 *        This class contains the implementation for siriusxm direct tune model class.
 */
public class SiriusxmDirectTuneModelImpl extends MediaBaseModelImpl implements
        ISiriusxmDirectTuneModel {

    /**
     * List to store object of ChannelInfo.
     */
    private List<ChannelInfo> mChannelList = new ArrayList<>();

    /**
     * List to store object of Keypad numbers.
     */
    private List<Integer> mKeypadNumbers = new ArrayList<>();

    /**
     * @brief  Method to get siriusxm now playing channel info.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
    }

    /**
     * @brief  Method to get siriusxm now playing channel metadata info.
     * @return MetadataInfo : Object of MetadataInfo.
     */
    @Override
    public MetadataInfo getCurrentMetaData() {
        return getSiriusxmHmiServiceInterface().getCurrentMetaData();
    }

    /**
     * @brief  Method to get siriusxm MetadataInfo.
     * @param  channelNumber : Channel number.
     * @return MetaData : Returns the object of MetaData.
     */
    @Override
    public MetaData getMetaDataByChannelNumber(long channelNumber) {
        return getSiriusxmHmiServiceInterface().getMetaDataByChannelNumber(channelNumber, true);
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) {
        return getSiriusxmHmiServiceInterface().getImageUriString(type, channelNumber);
    }

    /**
     * @brief Method to initialize siriusxm channel list.
     */
    @Override
    public void initializeChannelList() {
        TraceLog.entryLog();
        mChannelList = getSiriusxmHmiData().getChannelList();
        if (mChannelList == null || mChannelList.isEmpty()) {
            getSiriusxmHmiServiceInterface().intializeChannelInfoList();
            mChannelList = getSiriusxmHmiData().getChannelList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to tune channel in playing screen.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        return getSiriusxmHmiServiceInterface().tuneChannel(channelNumber);
    }

    /**
     * @brief  Method to check availability of channel for keypad.
     * @param  channelNumber : Channel number.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    @Override
    public ChannelInfo checkChannelAvailability(long channelNumber) {
        TraceLog.entryLog();
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        ChannelInfo channelInfo = null;
        for (ChannelInfo channelInfos : mChannelList) {
            if (channelInfos.getChannelNumber() == channelNumber) {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "checkChannelAvailability : channelNumber :" + channelNumber);
                channelInfo = getChannelInfo(channelInfos.getChannelIndex(),
                        MediaConstants.SeekDirection.SEEK_CURRENT);
                break;
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "checkChannelAvailability : not available");
            }
        }
        TraceLog.exitLog();
        return channelInfo;
    }

    /**
     * @brief     Method to check the availability of channel and to display the required
     *            numbers in the keypad.
     * @param     channelNumber : Channel number.
     * @return    List : Active keypad numbers list.
     * @exception NumberFormatException : Number format exception.
     */
    @Override
    public List<Integer> predictiveKeypad(String channelNumber) {
        TraceLog.entryLog();
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mKeypadNumbers.clear();
        try {
            if (channelNumber != null) {
                for (int index = SiriusXmConstants.MIN_DIGIT; index <= SiriusXmConstants.MAX_DIGIT;
                     index++) {
                    String temp = channelNumber + index;
                    int length = temp.length();
                    int channelNum = Integer.parseInt(temp);
                    for (ChannelInfo channelInfo : mChannelList) {
                        if (splitValueCreator(channelInfo.getChannelNumber(), length) == channelNum) {
                            mKeypadNumbers.add(index);
                        }
                    }
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "predictiveKeypad : channelNumber is null");
            }
        } catch (NumberFormatException ex) {
            TraceLog.exceptionLog("On predictiveKeypad: ", ex);
        }
        TraceLog.exitLog();
        return ((List) ((ArrayList) mKeypadNumbers).clone());
    }

    /**
     * @brief  Method to split the channel number according to the length given.
     * @param  channelNumber : Channel number.
     * @param  length : Length of predicted channel number
     * @return int : Split channel number.
     */
    private int splitValueCreator(long channelNumber, int length) {
        String str = String.valueOf(channelNumber);
        if (str.length() > length) {
            str = str.substring(0, length);
        }
        return Integer.valueOf(str);
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
    }

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     channelNumber : Channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     * @exception NumberFormatException : Number format exception.
     */
    @Override
    public int nearChannelFinder(String channelNumber, int seekDirection) {
        TraceLog.entryLog();
        int channelIndex = MediaConstants.ITEM_INVALID;
        try {
            if (channelNumber != null && !channelNumber.isEmpty()) {
                long channelNum = Long.parseLong(channelNumber);
                boolean isFoundIndex = false;
                if (!mChannelList.isEmpty() && seekDirection == MediaConstants.SeekDirection.SEEK_NEXT) {
                    // Seek next available channel in forward direction.
                    channelIndex = onSeekNextNearChannelFinder(channelNum, channelIndex, isFoundIndex);
                } else {
                    // Seek next available channel in backward direction.
                    channelIndex = onSeekPreviousNearChannelFinder(channelNum, channelIndex, isFoundIndex);
                }
            }
        } catch (NumberFormatException ex) {
            TraceLog.exceptionLog("On nearChannelFinder: ", ex);
        }
        TraceLog.exitLog();
        return channelIndex;
    }

    /**
     * @brief  Method to get next/previous ChannelInfo in the direct tune screen.
     * @param  channelIndex : Channel index.
     * @param  mode : Different types of mode(next, previous, current).
     * @return ChannelInfo : Object of ChannelInfo class.
     */
    public ChannelInfo getChannelInfo(int channelIndex, int mode) {
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        ChannelInfo channelInfo = new ChannelInfo();
        if (mChannelList != null && !mChannelList.isEmpty()) {
            channelInfo = onSeekGetChannelInfo(mode, channelIndex, mChannelList);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getChannelInfo : channelInfoArrayList is null");
        }
        return channelInfo;
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return getSiriusxmHmiServiceInterface().showSubscriptionModal();
    }

    /**
     * @brief  This method is used to show the upsell modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showUpsellModal() {
        return getSiriusxmHmiServiceInterface().showUpsellModal();
    }

    /**
     * @brief  Method to get signal status.
     * @return boolean : Signal status-ie:true or false.
     */
    @Override
    public boolean getSignalState() {
        return getSiriusxmHmiData().getSignalState();
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param touchStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setFindLowestHighlightIndexStatus(boolean touchStatus) {
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(touchStatus);
    }

    /**
     * @brief  Method to get block explicit status.
     * @return boolean : Return block explicit status.
     */
    @Override
    public boolean getBlockExplicitStatus() {
        return getSiriusxmHmiData().getBlockExplicitStatus();
    }

    /**
     * @brief This method to stop listening metadata change in direct tune.
     */
    @Override
    public void stopDirectTuneLiveUpdate() {
        getSiriusxmHmiServiceInterface().stopDirectTuneLiveUpdate();
    }

    /**
     * @brief Method to find near channel when seek next .
     * @param channelNum : channel number
     * @param channelIndex : Index of channel
     * @param isFoundIndex : index of nearest channel
     * @return int : channel index
     */
    private int onSeekNextNearChannelFinder(long channelNum, int channelIndex, boolean isFoundIndex) {
        long lastChannelNumber = mChannelList.get(mChannelList.size()
                - MediaConstants.INDEX_ONE).getChannelNumber();
        int channelIndexNum = channelIndex;
        for (long index = channelNum; index <= lastChannelNumber && !isFoundIndex;
             index++) {
            for (ChannelInfo channelInfo : mChannelList) {
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        return channelIndexNum;
    }

    /**
     * @brief Method to find near channel when seek previous .
     * @param channelNum : channel number
     * @param channelIndex : Index of channel
     * @param isFoundIndex : index of nearest channel
     * @return int : channel index
     */
    private int onSeekPreviousNearChannelFinder(long channelNum, int channelIndex, boolean isFoundIndex) {
        int channelIndexNum = channelIndex;
        for (long index = channelNum; index >= MediaConstants.INDEX_ZERO && !isFoundIndex; index--) {
            for (ChannelInfo channelInfo : mChannelList) {
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        return channelIndexNum;
    }

    /**
     * @brief Method to find  channel info on seek
     * @param mode : seek direction mode
     * @param channelIndex : channel index
     * @param channelInfoArrayList : array list of channel info
     * @return ChannelInfo : channel information
     */
    private ChannelInfo onSeekGetChannelInfo(int mode, int channelIndex, List<ChannelInfo> channelInfoArrayList) {
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        ChannelInfo channelInfo = new ChannelInfo();
        if (mode == MediaConstants.SeekDirection.SEEK_CURRENT) {
            channelInfo = channelInfoArrayList.get(channelIndex);
        } else if (mode == MediaConstants.SeekDirection.SEEK_NEXT) {
            channelIndex = channelIndex + MediaConstants.INDEX_ONE;
            if (channelIndex >= channelInfoArrayList.size()) {
                // For showing first channel when list reached end.
                channelInfo = channelInfoArrayList.get(MediaConstants.INDEX_ZERO);
            } else {
                channelInfo = channelInfoArrayList.get(channelIndex);
            }
        } else if (mode == MediaConstants.SeekDirection.SEEK_PREVIOUS) {
            channelIndex = channelIndex - MediaConstants.INDEX_ONE;
            if (channelIndex <= MediaConstants.INVALID_POSITION
                    || (channelIndex > channelInfoArrayList.size() - 1)) {
                // For showing last channel when list reached initial position.
                channelInfo = channelInfoArrayList
                        .get(channelInfoArrayList.size() - MediaConstants.INDEX_ONE);
            } else {
                channelInfo = channelInfoArrayList.get(channelIndex);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onSeekGetChannelInfo : Invalid mode value");
        }
        return channelInfo;
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    @Override
    public boolean getBlockExplicitPopupStatus() {
        return getSiriusxmHmiData().getBlockExplicitPopupStatus();
    }

    /**
     * @brief  Method to get stored current channel info.
     * @return ChannelInfo : Return current channel info.
     */
    @Override
    public ChannelInfo  getStoredCurrentChannelInfo() {
        return getSiriusxmHmiData().getCurrentChannelInfo();
    }

    /**
     * @brief  Method to get siriusxm now playing channel info.
     *         This is to get channel info from all channel list.
     *         (To avoid chIndex mismatch from mature/non mature channel list) .
     * @return ChannelInfo : Object of ChannelInfo.
     */
    @Override
    public ChannelInfo getChannelInfoForDirectTune() {
        return getSiriusxmHmiServiceInterface().getChannelInfoForDirectTune();
    }

    /**
     * @brief  Method to get currently playing channel availability.
     * @return boolean : Channel availability status.
     */
    @Override
    public boolean getCurrentChannelAvailability() {
        return getSiriusxmHmiData().getCurrentChannelAvailability();
    }
}