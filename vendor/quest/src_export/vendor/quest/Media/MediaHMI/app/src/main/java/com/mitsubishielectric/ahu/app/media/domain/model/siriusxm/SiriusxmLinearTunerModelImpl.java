/**
 * @file        SiriusxmLinearTunerModelImpl.java.
 * @brief       This file contains the Siriusxm Linear Tuner Model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmLinearTunerPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for SiriusxmLinearTunerModelImpl class.
 *        It requests Channel Info List through ServiceInterface Manager.
 *        It extends class  MediaBaseModelImpl
 *        also implements ISiriusxmLinearTunerModel class.
 *        Upon receiving List from Service,
 *        Presenter interface is used to pass data to LinearTunerPresenterImp class.
 */
public class SiriusxmLinearTunerModelImpl extends MediaBaseModelImpl
        implements ISiriusxmLinearTunerModel {

    /**
     * Variable to store object of ISiriusxmLinearTunerPresenter.
     */
    private ISiriusxmLinearTunerPresenter mSiriusxmLinearTunerPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmLinearTunerModelImpl constructor.
     * @param siriusxmLinearTunerPresenter : Instance of ISiriusxmLinearTunerPresenter.
     */
    public SiriusxmLinearTunerModelImpl(
            ISiriusxmLinearTunerPresenter siriusxmLinearTunerPresenter) {
        TraceLog.entryLog();
        mSiriusxmLinearTunerPresenter = siriusxmLinearTunerPresenter;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseModel(mSiriusxmLinearTunerPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Received siriusxm AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
            mSiriusxmLinearTunerPresenter.onNotifySignalStateChangeEvent((boolean) data);
        } else {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
            super.notifyEvent(event, data);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Channel list from channel list change event.
     * @param isChannelListChange : Channel change event flag
     */
    @Override
    public void getChannelList(boolean isChannelListChange) {
        TraceLog.entryLog();
        List<ChannelInfo> channelInfoList;
        boolean status;
        channelInfoList = getSiriusxmHmiData().getFilteredChannelList();
        status = getSiriusxmHmiServiceInterface().getIgnstatus();
        if (channelInfoList == null || channelInfoList.isEmpty() || status) {
            getSiriusxmHmiServiceInterface().setIgnstatus(false);
            TraceLog.log(Log.INFO, TAG, "Failed Getting Channel List");
            mSiriusxmLinearTunerPresenter
                    .onNotifyGetChannelListFailure(MediaConstants.MSG_LT_FAILED_GETTING_LIST);
            getSiriusxmHmiServiceInterface().intializeChannelInfoList();
            channelInfoList = getSiriusxmHmiData().getFilteredChannelList();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GET_CHANNEL_LIST_FAILED, isChannelListChange);
        } else {
            TraceLog.log(Log.INFO, TAG, "Already have channel list");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GET_CHANNEL_LIST);
        }
        if (isChannelListChange) {
            mSiriusxmLinearTunerPresenter.onNotifyChannelListChange(channelInfoList);
        } else {
            mSiriusxmLinearTunerPresenter.onNotifyGetChannelListSuccess(channelInfoList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) {
        return getSiriusxmHmiServiceInterface().getImageUriString(type, channelNumber);
    }

    /**
     * @brief Method to tune channel on Tap in Focused Item.
     *        Invocation of tuneChannel from SiriusxmHmiServiceInterface.
     *        on Success, Pass the status to SiriusxmLinearTunerPresenter.
     * @param channelNumber : Channel Number.
     */
    @Override
    public void tuneChannel(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "tuneChannel() " + channelNumber);
        mSiriusxmLinearTunerPresenter.onNotifyTuneChannelStatus(getSiriusxmHmiServiceInterface()
                .tuneChannel(channelNumber));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return getSiriusxmHmiServiceInterface().showSubscriptionModal();
    }


    /**
     * @brief This method is used to show the upsell modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showUpsellModal() {
        return getSiriusxmHmiServiceInterface().showUpsellModal();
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
     * @brief Method to get signal status.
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
     * @brief Method to get siriusxm MetadataInfo.
     * @param  channelNumber : Channel number.
     * @return MetaData : Returns the object of MetaData.
     */
    @Override
    public MetaData getMetaDataByChannelNumber(long channelNumber) {
        return getSiriusxmHmiServiceInterface().getMetaDataByChannelNumber(channelNumber, false);
    }
}
