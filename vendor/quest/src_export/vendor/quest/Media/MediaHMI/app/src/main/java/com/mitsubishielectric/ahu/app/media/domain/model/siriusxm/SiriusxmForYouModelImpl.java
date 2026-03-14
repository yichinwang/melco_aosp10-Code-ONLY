/**
 * @file      SiriusxmForYouModelImpl.java
 * @brief     Model class for SiriusxmForYouModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmForYouPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmForYouModelImpl class.
 *        SiriusxmForYouModelImpl class contain implementation for
 *        siriusxm for you model class.
 */
public class SiriusxmForYouModelImpl  extends MediaBaseModelImpl implements
        ISiriusxmForYouModel {

    /**
     * Variable to store object of ISiriusxmForYouPresenter.
     */
    private ISiriusxmForYouPresenter mSiriusxmForYouPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store for you channel list.
     */
    private List<ForYouInfo> mForYouChannelList;

    /**
     * @brief SiriusxmForYouModelImpl constructor.
     * @param siriusxmForYouPresenter : Object of SiriusxmForYouModelImpl.
     */
    public SiriusxmForYouModelImpl(ISiriusxmForYouPresenter
                                                siriusxmForYouPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmForYouPresenter = siriusxmForYouPresenter;
        initBaseModel(mSiriusxmForYouPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FOR_YOU_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST);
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
     * @brief To get the current channel info.
     * @return getCurrentChannelInfo : Get channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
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
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playConfirmationTone(toneType);
        TraceLog.exitLog();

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
     * @brief Method to handle notification from service.
     * @param event : This event is triggered when the channel list is obtained .
     * @param data : The channel list is returned as data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FOR_YOU_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_FOR_YOU_LIST");
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_FOR_YOU_LIST);
                mForYouChannelList = (List<ForYouInfo>) data;
                updateBannerInChannelList(null);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,
                        "SiriusxmForYouModelImpl : notifyEvent()");
                getSiriusxmHmiData().getSuperCategoryInfoList().clear();
                getSiriusxmHmiData().getCategoryHashMap().clear();
                getSiriusxmHmiServiceInterface().getForYouList();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm for you AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                getSiriusxmHmiData().setSignalState((boolean) data);
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, ((boolean) data));
                mSiriusxmForYouPresenter.onNotifyAdapter();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SPORTS_BANNER_LIST");
                updateBannerInChannelList((List<ChannelInfo>) data);
                break;

            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get for you channel list.
     */
    @Override
    public void getForYouList() {
        getSiriusxmHmiServiceInterface().getForYouList();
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

    /**
     * @brief Method to update channel list with sports contextual banner list.
     */
    private void updateBannerInChannelList(List<ChannelInfo> bannerList) {
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                "SCB updateBannerInChannelList: for you list");
        List<ChannelInfo> bannerChannelList;
        if (bannerList == null) {
            bannerChannelList = getSiriusxmHmiServiceInterface().getSportsBannerList();
        } else {
            bannerChannelList = new ArrayList<>(bannerList);
        }
        if (mForYouChannelList != null && !mForYouChannelList.isEmpty()
                && bannerChannelList != null && !bannerChannelList.isEmpty()) {
            for (ForYouInfo forYouInfo : mForYouChannelList) {
                for (ChannelInfo bannerChannelInfo : bannerChannelList) {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                            "SCB updateBannerInChannelList: for you list loop ch:"
                                    + forYouInfo.getChannelNumber() + "contextual banner"
                                    + bannerChannelInfo.getContextualBanner());
                    processListComparison(forYouInfo, bannerChannelInfo);
                }
            }
        }
        mSiriusxmForYouPresenter.onNotifyForYouList(mForYouChannelList);
    }

    /**
     * @brief Method to process comparison between two objects.
     * @param forYouInfo : Object of forYouInfo class.
     * @param bannerChannelInfo : Object of sports banner ChannelInfo class
     */
    private void processListComparison(ForYouInfo forYouInfo, ChannelInfo bannerChannelInfo) {
        if (forYouInfo.getChannelNumber() == bannerChannelInfo.getChannelNumber()
                && !forYouInfo.getForYouTileType().equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)
                && forYouInfo.isSubscribed() && !forYouInfo.isUpSell()) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "SCB processListComparison: for you ch:"
                    + forYouInfo.getChannelNumber() + "contextual banner"
                    + bannerChannelInfo.getContextualBanner());
            forYouInfo.setContextualBanner(bannerChannelInfo.getContextualBanner());
            forYouInfo.setGameState(SiriusXmConstants.SXM_SPORTS);
        }
    }

    /**
     * @brief  Method to get the tab index.
     * @return int : Tab index.
     */
    @Override
    public int getTabIndex() {
        return getMediaHmiData().getTabIndex();
    }
}