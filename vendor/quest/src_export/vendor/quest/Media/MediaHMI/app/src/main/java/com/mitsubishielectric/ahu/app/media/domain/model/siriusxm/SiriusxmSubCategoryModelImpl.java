/**
 * @file      SiriusxmSubCategoryModelImpl.java
 * @brief     Model class for SiriusxmSubCategoryModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategoryPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmSubCategoryModelImpl class.
 *        SiriusxmSubCategoryModelImpl class contain implementation for
 *        siriusxm sub category model class.
 */
public class SiriusxmSubCategoryModelImpl extends MediaBaseModelImpl implements
        ISiriusxmSubCategoryModel {

    /**
     * Variable to store object of ISiriusxmSubCategoryPresenter.
     */
    private ISiriusxmSubCategoryPresenter mSiriusxmSubCategoryPresenter;

    /**
     * Variable to store category name
     */
    private String mCategoryName;

    /**
     * Variable to store super category name
     */
    private String mSuperCategoryName;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store category browse channel list.
     */
    private List<ChannelInfo> mBrowseChannelList;

    /**
     * @brief SiriusxmSubCategoryModelImpl constructor.
     * @param siriusxmSubCategoryPresenter : Object of ISiriusxmSubCategoryPresenter.
     */
    public SiriusxmSubCategoryModelImpl(ISiriusxmSubCategoryPresenter
                                                  siriusxmSubCategoryPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSubCategoryPresenter = siriusxmSubCategoryPresenter;
        initBaseModel(mSiriusxmSubCategoryPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILTERED_CHANNEL_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST);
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
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FILTERED_CHANNEL_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_FILTERED_CHANNEL_LIST");
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_FILTERED_CHANNEL_LIST);
                BrowseChannelInfo browseCategoryInfo = (BrowseChannelInfo) data;
                mBrowseChannelList = browseCategoryInfo.getFilteredChannelList();
                updateBannerInChannelList(null);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE,
                        "SiriusxmSubCategoryModelImpl : notifyEvent()");
                getSiriusxmHmiData().setChannelNumber(((ChannelInfo) data).getChannelNumber());
                mSiriusxmSubCategoryPresenter.onNotifyBrowseChannelChange();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                getSiriusxmHmiData().getSuperCategoryInfoList().clear();
                getSiriusxmHmiData().getCategoryHashMap().clear();
                getFilteredChannelList(mSuperCategoryName, mCategoryName);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm subcategory AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                mSiriusxmSubCategoryPresenter.onNotifySignalStateChangeEvent((boolean) data);
                getSiriusxmHmiData().setSignalState((boolean) data);
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, ((boolean) data));
                mSiriusxmSubCategoryPresenter.onNotifyBrowseChannelChange();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.LIVE_CHANNEL) {
                    mSiriusxmSubCategoryPresenter.onNotifyLogoUpdateEvent();
                }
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
     * @brief Method to update channel list with sports contextual banner list.
     */
    private void updateBannerInChannelList(List<ChannelInfo> bannerList) {
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                "SCB updateBannerInChannelList: browse list");
        List<ChannelInfo> bannerChannelList;
        if (bannerList == null) {
            bannerChannelList = getSiriusxmHmiServiceInterface().getSportsBannerList();
        } else {
            bannerChannelList = new ArrayList<>(bannerList);
        }
        if (mBrowseChannelList != null && !mBrowseChannelList.isEmpty()
                && bannerChannelList != null && !bannerChannelList.isEmpty()) {
            for (ChannelInfo channelInfo : mBrowseChannelList) {
                for (ChannelInfo bannerChannelInfo : bannerChannelList) {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                            "SCB updateBannerInChannelList: browse list loop ch:"
                                    + channelInfo.getChannelNumber() + "contextual banner"
                                    + bannerChannelInfo.getContextualBanner());
                    processListComparison(channelInfo, bannerChannelInfo);
                }
            }
        }
        mSiriusxmSubCategoryPresenter.onNotifyBrowseChannelList(mBrowseChannelList);
    }

    /**
     * @brief Method to process comparison between two objects.
     * @param channelInfo : Object of browse category ChannelInfo class.
     * @param bannerChannelInfo : Object of sports banner ChannelInfo class
     */
    private void processListComparison(ChannelInfo channelInfo, ChannelInfo bannerChannelInfo) {
        if (channelInfo.getChannelNumber() == bannerChannelInfo.getChannelNumber()
                && channelInfo.isSubscribed() && !channelInfo.isUpSell()) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "SCB processListComparison: browse ch:"
                    + channelInfo.getChannelNumber() + "contextual banner"
                    + bannerChannelInfo.getContextualBanner());
            channelInfo.setContextualBanner(bannerChannelInfo.getContextualBanner());
            channelInfo.setChannelType(bannerChannelInfo.getChannelType());
        }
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
     * @brief To tune the selected channel.
     * @param channelNumber : Channel number to be passed.
     * @return Channel to be tuned
     */
    @Override
    public int tuneChannel(long channelNumber) {
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
        return getSiriusxmHmiServiceInterface().tuneChannel(channelNumber);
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
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playConfirmationTone(toneType);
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
     * @brief To get the filtered channel list.
     * @param superCategoryName : Super Category name to be passed to get the channel list
     * @param categoryName : Category name to be passed to get the channel list
     */
    @Override
    public void getFilteredChannelList(String superCategoryName, String categoryName) {
        mCategoryName = categoryName;
        mSuperCategoryName = superCategoryName;
        getSiriusxmHmiServiceInterface().getFilteredChannelList(superCategoryName, categoryName);
    }

    /**
     * @brief Method to get category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @return Parcelable : Last state of recycler view.
     */
    @Override
    public Parcelable getCategoryRecyclerState(String type) {
        return getSiriusxmHmiData().getRecyclerState(type);
    }

    /**
     * @brief Method to set category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @param subCategoryRecyclerState : Current state of recyclerview.
     */
    @Override
    public void setCategoryRecyclerState(String type, Parcelable subCategoryRecyclerState) {
        getSiriusxmHmiData().setRecyclerState(type, subCategoryRecyclerState);
    }

    /**
     * @brief Method to set channel number in Hmi data.
     * @param channelNumber : Channel number is stored
     */
    @Override
    public void setChannelNumberInHmiData(long channelNumber) {
        getSiriusxmHmiData().setChannelNumber(channelNumber);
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
     * @brief Method to get channel number in Hmi data.
     * @return channelNumber:  Channel number is returned
     */
    @Override
    public long getChannelNumberInHmiData() {
        return getSiriusxmHmiData().getChannelNumber();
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
}