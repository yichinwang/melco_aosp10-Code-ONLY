/**
 * @file      SiriusxmSubCategorySportsLiveModelImpl.java
 * @brief     Model class for sub category sports live list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategorySportsLivePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of SiriusxmSubCategorySportsLiveModelImpl class.
 *        SiriusxmSubCategorySportsLiveModelImpl class contain implementation for
 *        siriusxm sub category live sports model class.
 */
public class SiriusxmSubCategorySportsLiveModelImpl extends MediaBaseModelImpl implements
        ISiriusxmSubCategorySportsLiveModel {

    /**
     * Variable to store object of ISiriusxmSubCategorySportsLivePresenter.
     */
    private ISiriusxmSubCategorySportsLivePresenter mSiriusxmSubCategorySportsLivePresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmSubCategorySportsLiveModelImpl constructor.
     * @param siriusxmSubCategorySportsLivePresenter : Object of ISiriusxmSubCategorySportsLivePresenter.
     */
    public SiriusxmSubCategorySportsLiveModelImpl(ISiriusxmSubCategorySportsLivePresenter
                                                siriusxmSubCategorySportsLivePresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSubCategorySportsLivePresenter = siriusxmSubCategorySportsLivePresenter;
        initBaseModel(mSiriusxmSubCategorySportsLivePresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE);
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
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST"
                        + mSiriusxmSubCategorySportsLivePresenter);
                mSiriusxmSubCategorySportsLivePresenter.onNotifyBrowseLiveSportsList((List<MetadataInfo>) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,
                        "SiriusxmSubCategorySportsLiveModelImpl : notifyEvent()");
                getSiriusxmHmiData().getSuperCategoryInfoList().clear();
                getSiriusxmHmiData().getCategoryHashMap().clear();

                //API call to get category name.
                getSiriusxmHmiServiceInterface()
                        .getFilteredCategoryList(getSiriusxmHmiData().getSuperCategoryName());
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm subcategory AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, ((boolean) data));
                getSiriusxmHmiData().setSignalState((boolean) data);
                mSiriusxmSubCategorySportsLivePresenter.onNotifyAdapter();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm  AIDL_NOTIFY_LIVE_SPORTS_CHANGE");
                //API call to get live sports list.
                getLiveSportsChannelList();
                break;
            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the current channel info.
     * @return getCurrentChannelInfo : Get channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
    }

    /**
     * @brief To tune the selected channel.
     * @param channelNumber : Channel number to be passed.
     * @return Channel to be tuned.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
        return getSiriusxmHmiServiceInterface().tuneChannel(channelNumber);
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
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playConfirmationTone(toneType);
    }

    /**
     * @brief To get the sports live channel list.
     */
    @Override
    public void getLiveSportsChannelList() {
        getSiriusxmHmiServiceInterface().initializeLiveSportsInfoList();
    }

    /**
     * @brief To get the sports live channel list.
     * @return int : Returns list of sports live channel list size.
     */
    @Override
    public int getLiveSportChannelListSize() {
        return getSiriusxmHmiData().getSportsLiveCategoryInfoList();
    }

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return getSiriusxmHmiData().getSignalState();
    }

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    @Override
    public int getSubscribeModal() {
        return getSiriusxmHmiServiceInterface().showSubscriptionModal();
    }

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    @Override
    public int getUpSellModal() {
        return getSiriusxmHmiServiceInterface().showUpsellModal();
    }

    /**
     *  @breif  Method to get channel number in Hmi Data.
     *  @return long : Current channel number.
     */
    @Override
    public long getChannelNumberInHmiData() {
        return getSiriusxmHmiData().getChannelNumber();
    }
}