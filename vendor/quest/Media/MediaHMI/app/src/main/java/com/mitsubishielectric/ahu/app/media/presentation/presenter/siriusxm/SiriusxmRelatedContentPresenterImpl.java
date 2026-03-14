/**
 * @file        SiriusxmRelatedContentPresenterImpl.java
 * @brief       This file contains the siriusxm related content presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmRelatedContentModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmRelatedContentModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmRelatedContentView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmRelatedContentFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of siriusxm related content Presenter class.
 *        This class contain implementation for siriusxm related content presenter class.
 */
public class SiriusxmRelatedContentPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmRelatedContentPresenter {

    /**
     * Variable to store object of ISiriusxmRelatedContentView.
     */
    private ISiriusxmRelatedContentView mSiriusxmRelatedContentView;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of SiriusxmRelatedContentFragment.
     */
    private SiriusxmRelatedContentFragment.RelatedContentAdapter
            .RelatedContentViewHolder mSiriusxmRelatedViewHolder;

    /**
     * Variable to store object of ISiriusxmRelatedContentModel.
     */
    private ISiriusxmRelatedContentModel mSiriusxmRelatedContentModel;

    /**
     * Variable to store the related channel list.
     */
    private List<ChannelInfo> mRelatedChannelList;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * @brief SiriusxmRelatedContentPresenterImpl constructor.
     * @param siriusxmRelatedContentView : Object of ISiriusxmRelatedContentView.
     */
    public SiriusxmRelatedContentPresenterImpl(ISiriusxmRelatedContentView siriusxmRelatedContentView) {
        mSiriusxmRelatedContentView = siriusxmRelatedContentView;
        mSiriusxmRelatedContentModel = new SiriusxmRelatedContentModelImpl(this);
        initBasePresenter(mSiriusxmRelatedContentView, mSiriusxmRelatedContentModel);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    @Override
    public int getRelatedChannelList() {
        return mSiriusxmRelatedContentModel.getRelatedChannelList();
    }

    /**
     * @breif Method to get signal state.
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return mSiriusxmRelatedContentModel.getSignalState();
    }

    /**
     * @brief  Method to tune channel in playing screen.
     * @param  position : position of the channel in the list.
     * @return int : Tune status.
     */
    @Override
    public int tuneChannel(int position) {
        return mSiriusxmRelatedContentModel.tuneChannel(mRelatedChannelList
                .get(position).getChannelNumber());
    }


    /**
     * @brief  Method to get current playing ChannelInfo object.
     * @return SiriusxmRelatedContentModel.getCurrentChannelInfo : To get the current channel info
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return mSiriusxmRelatedContentModel.getCurrentChannelInfo();
    }

    /**
     * @brief Method to set the holder tile with respective contnets.
     * @param position : Position of the View holder.
     * @param relatedContentViewHolder : View holder object.
     */
    @Override
    public void onBindRelatedViewHolderAtPosition(int position, SiriusxmRelatedContentFragment
            .RelatedContentAdapter.RelatedContentViewHolder relatedContentViewHolder, int selectedPosition) {
        TraceLog.entryLog();
        mSiriusxmRelatedViewHolder = relatedContentViewHolder;
        ChannelInfo relatedChannel = mRelatedChannelList.get(position);

        TraceLog.log(Log.INFO, TAG, "Related channel info in position " + position + "is"
                + relatedChannel);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_PRESENTER_POSITION,
                "onBindRelatedViewHolderAtPosition :" + position);

        relatedContentViewHolder.setChannelCategory(relatedChannel.getChannelCategory());
        relatedContentViewHolder.setChannelDescription(relatedChannel.getChannelDescription());
        String channelName = relatedChannel.getDisplayChannelName();
        String logoUri = relatedChannel.getChannelLogoUri();
        String shortName = relatedChannel.getShortName();
        long number = relatedChannel.getChannelNumber();
        if (number != MediaConstants.ITEM_INVALID) {
            relatedContentViewHolder.setChannelNumber(number);
        }
        //For setting channel logo
        if (logoUri != null
                && channelName != null) {
            relatedContentViewHolder.setChannelLogo(logoUri,
                    channelName, shortName);
            TraceLog.log(Log.INFO, TAG, "Related Channel Logo url" + ":"
                    + logoUri);

            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_CHANNEL_LOGO,
                    logoUri);

            TraceLog.log(Log.INFO, TAG, "Related Channel name" + ":"
                    + channelName);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_CHANNEL_LOGO,
                    channelName);
        } else {
            TraceLog.log(Log.INFO, TAG, "Logo or name is null");
        }

        //For setting channel background
        if (relatedChannel.getCategoryBackground() != null && !relatedChannel.getCategoryBackground().isEmpty()) {
            relatedContentViewHolder.setBackgroundImage(relatedChannel.getCategoryBackground());
        }
        // For handling each channel item contextual banner in the list.
        handlerContextualBanner(relatedContentViewHolder, relatedChannel);

        // Checking selected item for highlighting
        relatedContentViewHolder.updateTuneKnobForGridLayout(position, selectedPosition, mIsTuneKnobEnabled);

        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling browse channel contextual banner.
     * @param relatedContentViewHolder : View holder object of the RelatedContentViewHolder class
     * @param relatedChannelInfo : Channel Information.
     */
    private void handlerContextualBanner(SiriusxmRelatedContentFragment.RelatedContentAdapter
                                                 .RelatedContentViewHolder relatedContentViewHolder,
                                         ChannelInfo relatedChannelInfo) {
        // To check if subscribed, FTA, UpSell or not
        if (!getSignalState()) {
            relatedContentViewHolder.displaySignalLoseState();
        } else {
            String contextualBanner = relatedChannelInfo.getContextualBanner();
            if (relatedChannelInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS
                    && !TextUtils.isEmpty(contextualBanner)) {
                relatedContentViewHolder.updateSportsBannerView(contextualBanner);
            } else {
                relatedContentViewHolder.updateBannerView(contextualBanner,
                        relatedChannelInfo.isSubscribed(),
                        relatedChannelInfo.isFreeToAir(), relatedChannelInfo.isUpSell());
            }
        }
    }

    /**
     * @brief Method to set the channel list to the presenter.
     * @param relatedChannel : Related channel lists.
     */
    @Override
    public void setChannelList(List<ChannelInfo> relatedChannel) {
        mRelatedChannelList = ((List) ((ArrayList) relatedChannel).clone());
    }

    /**
     * @brief Method to set the on click logic of the adapter.
     * @param adapterPosition : Position of the adapter.
     */
    @Override
    public void onItemClick(int adapterPosition) {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_PRESENTER_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
        } else {
            TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
            ChannelInfo channelInfo = mRelatedChannelList.get(adapterPosition);
            if (channelInfo != null) {
                if (getSignalState()) {
                    checkSubscription(channelInfo);
                    mSiriusxmRelatedViewHolder.playTone();
                } else {
                    mSiriusxmRelatedViewHolder.playErrorTone();
                    TraceLog.log(Log.INFO, TAG, "No signal");
                }
            }
        }
    }


    /**
     * @brief Method for checking subscription for live channel.
     * @param relatedChannel : ChannelInfo object..
     */
    private void checkSubscription(ChannelInfo relatedChannel) {
        if (relatedChannel.isFreeToAir()) {
            setClickForIsFreeToAir(relatedChannel.getChannelNumber());
        } else if (!relatedChannel.isSubscribed()) {
            if (relatedChannel.isUpSell()) {
                TraceLog.log(Log.INFO, TAG, "Channel is Upgrade to Listen");
                mSiriusxmRelatedContentModel.getUpSellModal();
            } else {
                mSiriusxmRelatedContentModel.getSubscribeModal();
            }
        } else if (relatedChannel.isUpSell()) {
            TraceLog.log(Log.INFO, TAG, "Channel is Upgrade to Listen");
            mSiriusxmRelatedContentModel.getUpSellModal();
        } else {
            TraceLog.log(Log.INFO, TAG, "Channel is not subscribed");
            setClickForIsSubscribed(relatedChannel.getChannelNumber());
        }
    }

    /**
     * @brief Method for checking isSubscribed for live channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void setClickForIsSubscribed(long channelNumber) {
        TraceLog.log(Log.INFO, TAG, "Channel is Subscribed");
        if (mSiriusxmRelatedContentModel.getChannelNumberInHmiData() != channelNumber) {
            if (mSiriusxmRelatedContentModel.tuneChannel((int) channelNumber)
                    == SiriusXmConstants.TUNE_SUCCESS) {
                mSiriusxmRelatedViewHolder.dismissDialog();

            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_PRESENTER_POSITION,
                        "setClickForIsSubscribed :Error while tuning the channel");
            }
        } else {
            mSiriusxmRelatedViewHolder.dismissDialog();
        }
    }

    /**
     * @brief Method for checking isFree to Air for live channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void setClickForIsFreeToAir(long channelNumber) {
        TraceLog.log(Log.INFO, TAG, "Channel is FreeToAir");
        if (mSiriusxmRelatedContentModel.getChannelNumberInHmiData() != channelNumber) {

            if (mSiriusxmRelatedContentModel.tuneChannel((int) channelNumber)
                    == SiriusXmConstants.TUNE_SUCCESS) {
                mSiriusxmRelatedViewHolder.dismissDialog();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_PRESENTER_POSITION,
                        "setClickForIsFreeToAir :Error while tuning the channel");
            }
        } else {
            mSiriusxmRelatedViewHolder.dismissDialog();
        }
    }

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    @Override
    public int getUpSellModal() {
        return mSiriusxmRelatedContentModel.getUpSellModal();
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmRelatedContentModel.getKeySenseValue();
    }

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    @Override
    public int getSubscribeModal() {
        return mSiriusxmRelatedContentModel.getSubscribeModal();
    }

    /**
     * @brief  Method to return the channel list size.
     * @return int : size of the list.
     */
    @Override
    public int channelListSize() {
        return mRelatedChannelList.size();
    }

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    @Override
    public void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled) {
        mIsTuneKnobEnabled = isTuneKnobEnabled;
    }
}