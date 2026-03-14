/**
 * @file        SiriusxmTuneControlModelImpl.java
 * @brief       This file contains the TuneControl model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmTuneControlPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmTuneControlModelImpl class.
 *        SiriusxmTuneControlModelImpl contains the implementations required TuneControl Model.
 */
public class SiriusxmTuneControlModelImpl extends MediaBaseModelImpl implements
        ISiriusxmTuneControlModel {

    /**
     * Variable to store object of ISiriusxmTuneControlPresenter.
     */
    private ISiriusxmTuneControlPresenter mSiriusxmTuneControlPresenter;

    /**
     * List to store object of ChannelInfo.
     */
    private List<ChannelInfo> mChannelList = new ArrayList<>();

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmTuneControlModelImpl constructor.
     * @param siriusxmTuneControlPresenter : Object of ISiriusxmoTuneControlPresenter.
     */
    public SiriusxmTuneControlModelImpl(ISiriusxmTuneControlPresenter siriusxmTuneControlPresenter
    ) {
        TraceLog.entryLog();
        mSiriusxmTuneControlPresenter = siriusxmTuneControlPresenter;
        // Initialize media base model class.
        initBaseModel(mSiriusxmTuneControlPresenter);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.log(Log.INFO, XM_TAG, "Events add start");
        // Register hmi events here.
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        TraceLog.log(Log.INFO, XM_TAG, "Events add complete");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : Hmi event id.
     * @param data : Hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, XM_TAG, "hmi event: " + event);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "hmi event:" + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, XM_TAG, "AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                mSiriusxmTuneControlPresenter.onNotifyCurrentChannelChange((ChannelInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside tunecontrol model");
                Bundle bundle = ((Bundle) data);
                if (bundle != null) {
                    String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mSiriusxmTuneControlPresenter.sxmScreenNavigationEvent(screen);
                }
                break;

            default:
                TraceLog.log(Log.INFO, XM_TAG, "Event not handled:" + event);
                super.notifyEvent(event, data);
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for get current channel Information for siriusxm.
     * @return ChannelInfo : Currently playing channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelInfo is called");
        return getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
    }

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner.-1 Occurs in case if channel list is null and not updated.
     * @return int : Return Channel index value.
     */
    @Override
    public int getCurrentChannelIndex() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelIndex is called");
        return getSiriusxmHmiServiceInterface().getCurrentChannelIndex();
    }

    /**
     * @brief Method to get flag to identify whether NowPlayUpdateEvent is received from service.
     *        This flag is used to call getChannelIndex() API to change the channel before NowPlayUpdate is
     *        triggered in Linear tuner.
     * @return  boolean  : Returns Flag with true/false value.
     */
    @Override
    public boolean getNowPlayUpdateReceiveFlag() {
        return getSiriusxmHmiServiceInterface().getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief This method is used to set a flag used to call getChannelIndex() API to change the
     *        channel before NowPlayUpdate is triggered in Linear tuner.
     *        Situation: When Next/Prev play button press before Nowplay is triggered, channel tile is focused on same
     *        channel shown previous.
     * @param nowPlayUpdateReceiveFlag  : Flag with true/false value.
     */
    @Override
    public void setNowPlayUpdateReceiveFlag(boolean nowPlayUpdateReceiveFlag) {
        getSiriusxmHmiServiceInterface().setNowPlayUpdateReceiveFlag(nowPlayUpdateReceiveFlag);
    }

    /**
     * @brief This method is to set current channel index to HmiData.
     * @param channelIndex : Current channel index.
     */
    @Override
    public void setCurrentChannelIndexToHmi(int channelIndex) {
        getSiriusxmHmiData().setCurrentChannelIndex(channelIndex);
    }

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     * @exception NumberFormatException : Number format exception.
     */
    @Override
    public int nearChannelFinder(int seekDirection) {
        TraceLog.entryLog();
        mChannelList = getSiriusxmHmiData().getFilteredChannelList();
        String channelNumber = String.valueOf(getSiriusxmHmiData().getChannelNumber());
        if (mChannelList == null || mChannelList.isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "Failed Getting Channel List");
            getSiriusxmHmiServiceInterface().intializeChannelInfoList();
            mChannelList = getSiriusxmHmiData().getChannelList();
        } else {
            TraceLog.log(Log.INFO, TAG, "Already have channel list");
        }

        TraceLog.log(Log.INFO, TAG, "Current channel number " + channelNumber);
        int channelIndex = MediaConstants.ITEM_INVALID;
        try {
            if (channelNumber != null && !channelNumber.isEmpty()) {
                long channelNum = Long.parseLong(channelNumber);
                boolean isFoundIndex = false;
                if (!mChannelList.isEmpty() && seekDirection == MediaConstants.CONST_NEXT_CHANNEL_MODE) {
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
        long nextChannelNum = MediaConstants.INVALID_POSITION;
        for (long index = channelNum; index <= lastChannelNumber && !isFoundIndex;
             index++) {
            for (ChannelInfo channelInfo : mChannelList) {
                nextChannelNum = channelInfo.getChannelNumber();
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        if (nextChannelNum != channelNum) {
            channelIndexNum = channelIndexNum - MediaConstants.CONST_ONE;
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
        long prevChannelNum = MediaConstants.INVALID_POSITION;
        for (long index = channelNum; index >= MediaConstants.INDEX_ZERO && !isFoundIndex; index--) {
            for (ChannelInfo channelInfo : mChannelList) {
                prevChannelNum = channelInfo.getChannelNumber();
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        if (prevChannelNum != channelNum) {
            channelIndexNum = channelIndexNum + MediaConstants.CONST_ONE;
        }
        return channelIndexNum;
    }
}
