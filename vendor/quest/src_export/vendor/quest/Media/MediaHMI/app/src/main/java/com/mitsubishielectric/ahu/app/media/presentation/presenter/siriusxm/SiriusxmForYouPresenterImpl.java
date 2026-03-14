/**
 * @file      SiriusxmForYouPresenterImpl.java
 * @brief     Presenter implementation class which passes for you lists
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmForYouModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmForYouModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmForYouView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of siriusxm for you Presenter class.
 *        This class contain implementation for siriusxm for you presenter class.
 */
public class SiriusxmForYouPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmForYouPresenter {

    /**
     * Variable to store the object of ui update handler.
     */
    private final Handler mUiHandler;

    /**
     * Variable to store the object of ISiriusxmForYouModel.
     */
    private ISiriusxmForYouModel mSiriusxmForYouModel;

    /**
     * Variable to store the object of ISiriusxmForYouView.
     */
    private ISiriusxmForYouView mSiriusxmForYouView;

    /**
     * @brief SiriusxmForYouPresenterImpl constructor.
     * @param forYouView : object of ISiriusxmForYouView.
     */
    public SiriusxmForYouPresenterImpl(ISiriusxmForYouView
                                                    forYouView) {
        mSiriusxmForYouView = forYouView;
        mSiriusxmForYouModel = new
                SiriusxmForYouModelImpl(this);
        initBasePresenter(mSiriusxmForYouView, mSiriusxmForYouModel);
        mUiHandler = new Handler();
    }

    /**
     * @brief To get current channel info constructor.
     * @return SiriusxmForYouModel.getCurrentChannelInfo : To get the current channel info
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return mSiriusxmForYouModel.getCurrentChannelInfo();
    }

    /**
     * @brief To tune the selected channel.
     * @param  channelNumber : Channel number.
     * @return SiriusxmForYouModel.tuneChannel : To tune the current channel.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        return mSiriusxmForYouModel.tuneChannel(channelNumber);
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmForYouModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmForYouModel.getKeySenseValue();
    }

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    @Override
    public int getSubscribeModal() {
        return mSiriusxmForYouModel.getSubscribeModal();
    }

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    @Override
    public int getUpSellModal() {
        return mSiriusxmForYouModel.getUpSellModal();
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmForYouModel.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmForYouModel.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) {
        return mSiriusxmForYouModel.getImageUriString(type, channelNumber);
    }

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return mSiriusxmForYouModel.getSignalState();
    }

    /**
     * @brief  Method to get for you channel list.
     */
    @Override
    public void getForYouList() {
        mSiriusxmForYouModel.getForYouList();
    }

    /**
     * @brief Default function to notify adapter change.
     */
    @Override
    public void onNotifyAdapter() {
        mSiriusxmForYouView.onNotifyAdapterChange();
    }

    /**
     * @brief Method to notify for you channel list.
     * @param forYouChannelList : For you channel list.
     */
    @Override
    public void onNotifyForYouList(List<ForYouInfo> forYouChannelList) {
        mUiHandler.post(() -> mSiriusxmForYouView.onNotifyForYouList(forYouChannelList));
    }

    /**
     *  @breif  Method to get channel number in Hmi Data.
     *  @return long : Current channel number.
     */
    @Override
    public long getChannelNumberInHmiData() {
        return mSiriusxmForYouModel.getChannelNumberInHmiData();
    }

    /**
     * @brief  Method to get the tab index.
     * @return int : Tab index.
     */
    @Override
    public int getTabIndex() {
        return mSiriusxmForYouModel.getTabIndex();
    }
}
