/**
 * @file      SiriusxmRelatedContentModelImpl.java
 * @brief     Model class for related content list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmRelatedContentPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;


/**
 * @brief Implementation of SiriusxmRelatedContentModelImpl class.
 *        This class contains the implementation for siriusxm related content model class.
 */
public class SiriusxmRelatedContentModelImpl extends MediaBaseModelImpl implements
        ISiriusxmRelatedContentModel {

    /**
     * Variable to store object of ISiriusxmRelatedContentPresenter.
     */
    private ISiriusxmRelatedContentPresenter mSiriusxmRelatedContentPresenter;

    /**
     * @brief SiriusxmRelatedContentModelImpl constructor.
     * @param siriusxmRelatedContentPresenter : Object of ISiriusxmRelatedContentPresenter.
     */
    public SiriusxmRelatedContentModelImpl(ISiriusxmRelatedContentPresenter
                                                   siriusxmRelatedContentPresenter) {
        mSiriusxmRelatedContentPresenter = siriusxmRelatedContentPresenter;
        initBaseModel(mSiriusxmRelatedContentPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);

    }

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    @Override
    public int getRelatedChannelList() {
        return getSiriusxmHmiServiceInterface().getRelatedChannelList();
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
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
    }

    /**
     * @breif Method to get signal state.
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return getSiriusxmHmiData().getSignalState();
    }

    /**
     * @brief  Method to tune channel in playing screen.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        getRadioHmiData().setLowestIndexPreset(true);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
        return getSiriusxmHmiServiceInterface().tuneChannel(channelNumber);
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
     * @brief Method to get channel number in Hmi data.
     * @return channelNumber:  Channel number is returned
     */
    @Override
    public long getChannelNumberInHmiData() {
        return getSiriusxmHmiData().getChannelNumber();
    }
}
