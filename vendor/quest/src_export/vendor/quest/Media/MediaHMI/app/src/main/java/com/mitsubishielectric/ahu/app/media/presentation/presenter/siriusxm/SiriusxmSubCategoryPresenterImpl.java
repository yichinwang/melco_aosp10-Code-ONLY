/**
 * @file      SiriusxmSubCategoryPresenterImpl.java
 * @brief     Presenter implementation class which passes sub category lists
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Handler;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSubCategoryModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmSubCategoryModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSubCategoryView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSubCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Implementation of siriusxm subcategory Presenter class.
 *        This class contain implementation for siriusxm sub category presenter class.
 */
public class SiriusxmSubCategoryPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmSubCategoryPresenter {

    /**
     * Member variable to store the signal availability.
     */
    protected boolean mSignalAvailable = true;

    /**
     * Variable to store the object of ui update handler.
     */
    private final Handler mUiHandler;

    /**
     * Variable to store the object of ISiriusxmSubCategoryModel.
     */
    private ISiriusxmSubCategoryModel mSiriusxmSubCategoryModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of ISiriusxmSubCategoryView.
     */
    private ISiriusxmSubCategoryView mSiriusxmSubCategoryView;

    /**
     * CategoryInfo array to store items of channel list.
     */
    private List<ChannelInfo> mChannelAdapterList;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * Variable to store the object of SiriusxmSubCategoryViewHolder.
     */
    private SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
            .SiriusxmSubCategoryViewHolder mSiriusxmSubCategoryViewHolder;

    /**
     * @brief SiriusxmSubCategoryPresenterImpl constructor.
     * @param subCategoryView : object of ISiriusxmSubCategoryView.
     */
    public SiriusxmSubCategoryPresenterImpl(ISiriusxmSubCategoryView
                                                      subCategoryView) {
        mSiriusxmSubCategoryView = subCategoryView;
        mSiriusxmSubCategoryModel = new
                SiriusxmSubCategoryModelImpl(this);
        initBasePresenter(mSiriusxmSubCategoryView, mSiriusxmSubCategoryModel);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mChannelAdapterList = new ArrayList<>();
        mUiHandler = new Handler();
    }

    /**
     * @brief To get current channel info constructor.
     * @return SiriusxmSubCategoryModel.getCurrentChannelInfo : To get the current channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return mSiriusxmSubCategoryModel.getCurrentChannelInfo();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategoryModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategoryModel.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategoryModel.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief To tune the selected channel.
     * @param  channelNumber : Channel number.
     * @return SiriusxmSubCategoryModel.tuneChannel : To tune the current channel.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        return mSiriusxmSubCategoryModel.tuneChannel(channelNumber);
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) {
        return mSiriusxmSubCategoryModel.getImageUriString(type, channelNumber);
    }

    /**
     * @brief To get the filtered channel list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     * @param categoryName : Category name to be passed to get the category list.
     */
    @Override
    public void getFilteredChannelList(String superCategoryName, String categoryName) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_SUPER_CATEGORY_NAME,
                superCategoryName);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_CATEGORY_NAME,
                categoryName);
        mSiriusxmSubCategoryModel.getFilteredChannelList(superCategoryName, categoryName);
    }

    /**
     * @brief  Method to get keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmSubCategoryModel.getKeySenseValue();
    }

    /**
     * @brief Default function to notify siriusxm channel data change.
     * @param channelInfoList : List of channel.
     */
    @Override
    public void onNotifyBrowseChannelList(List<ChannelInfo> channelInfoList) {
        mUiHandler.post(() -> mSiriusxmSubCategoryView.onNotifyChannelInfoList(channelInfoList));
    }

    /**
     * @brief Function to notify siriusxm channel tune change.
     */
    @Override
    public void onNotifyBrowseChannelChange() {
        mSiriusxmSubCategoryView.onNotifyChannelChange();
    }

    /**
     * @brief Function to notify siriusxm signal change.
     * @param state : State of the signal
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean state) {
        mSignalAvailable = state;
    }

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    @Override
    public int getSubscribeModal() {
        return mSiriusxmSubCategoryModel.getSubscribeModal();
    }

    /**
     * @brief Method to get category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @return Parcelable : Last state of recycler view.
     */
    @Override
    public Parcelable getCategoryRecyclerState(String type) {
        return mSiriusxmSubCategoryModel.getCategoryRecyclerState(type);
    }

    /**
     * @brief Method to set category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @param subCategoryRecyclerState : Current state of recycler view.
     */
    @Override
    public void setCategoryRecyclerState(String type, Parcelable subCategoryRecyclerState) {
        mSiriusxmSubCategoryModel.setCategoryRecyclerState(type, subCategoryRecyclerState);
    }

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return mSiriusxmSubCategoryModel.getSignalState();
    }

    /**
     * @bried Method for setting the channel list.
     * @param channelInfo :channel list
     */
    @Override
    public void setSubCategoryList(List<ChannelInfo> channelInfo) {
        mChannelAdapterList = new ArrayList<>();
        //SonarQube bug fix.
        mChannelAdapterList = (channelInfo != null ? new ArrayList<>(channelInfo)
                : Collections.<ChannelInfo>emptyList());
    }

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    @Override
    public int getUpSellModal() {
        return mSiriusxmSubCategoryModel.getUpSellModal();
    }

    /**
     * @brief  Method to get Recycler row count.
     */
    @Override
    public int getRowCount() {
        return mChannelAdapterList.size();
    }

    /**
     * @brief Method to set the onBIndView logic of the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedPosition : Highlighted item position.
     */
    @Override
    public void onBindRepositoryRowViewAtPosition(SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                                                          .SiriusxmSubCategoryViewHolder holder, int position,
                                                  int selectedPosition) {
        mSiriusxmSubCategoryViewHolder = holder;
        ChannelInfo channelInfo = mChannelAdapterList.get(position);
        if (channelInfo != null) {
            long channelNumber = channelInfo.getChannelNumber();
            String channelDetails = "NAME:" + channelInfo.getDisplayChannelName() + "BANNER:"
                    + channelInfo.getContextualBanner() + "DESC:"
                    + channelInfo.getChannelDescription() + "NUMBER:"  + channelNumber;
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_DETAILS, channelDetails);
            if (MediaConstants.EMPTY_STRING.equalsIgnoreCase(channelInfo.getChannelDescription())
                    || channelInfo.getChannelDescription() == null) {
                if (channelInfo.getDisplayChannelName() != null) {
                    holder.setShortDesc(channelInfo.getDisplayChannelName());
                }
            } else {
                holder.setShortDesc(channelInfo.getChannelDescription());
            }
            //To display not playing indicator
            if (channelNumber == mSiriusxmSubCategoryModel.getChannelNumberInHmiData()) {
                holder.displayCurrentLogoTrue();
            } else {
                holder.displayCurrentLogoFalse();
            }
            // For handling each channel item contextual banner in the list.
            handleContextualBanner(holder, channelInfo);

            //To set channel logo
            setChannelLogo(holder, channelInfo);

            // Checking selected item for highlighting
            holder.updateTuneKnobForGridLayout(position, selectedPosition, mIsTuneKnobEnabled);
        }
    }

    /**
     * @brief Method for handling browse channel contextual banner.
     * @param holder : View holder object of the SiriusxmSubCategoryAdapter class
     * @param channelInfo : Channel Information.
     */
    private void handleContextualBanner(SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                                                .SiriusxmSubCategoryViewHolder holder,
                                        ChannelInfo channelInfo) {
        // To check if signal is available or not.
        if (!getSignalState()) {
            holder.updateSignalStatus(View.VISIBLE, mSiriusxmSubCategoryView
                            .getResourceString(
                                    hmi.common.resources.R.string.media_siriusxm_contextual_banner_unavailable),
                    SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA,
                    hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
        } else {
            String contextualBanner = channelInfo.getContextualBanner();
            if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS
                    && !TextUtils.isEmpty(contextualBanner)) {
                holder.updateSportsBannerView(contextualBanner);
            } else {
                // To check if subscribed, FTA, UpSell or not.
                holder.updateBannerView(contextualBanner,
                        channelInfo.isSubscribed(), channelInfo.isFreeToAir(), channelInfo.isUpSell());
            }
        }
    }

    /**
     * @brief Method to set channel number.
     * @param channelNumber : Channel number to be passed.
     */
    private void setChannelNumberInHmiData(long channelNumber) {
        mSiriusxmSubCategoryModel.setChannelNumberInHmiData(channelNumber);
    }

    /**
     * @brief Method to set the on click logic of the adapter.
     * @param position : Position of the adapter.
     */
    @Override
    public void onItemClick(int position) {
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
        } else {
            TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
            ChannelInfo channelInfo = mChannelAdapterList.get(position);
            if (channelInfo != null) {
                long channelNumber = channelInfo.getChannelNumber();
                if (getSignalState()) {
                    if (channelInfo.isFreeToAir()) {
                        isChannelInfoIsFreeToAir(channelNumber);
                    } else if (!channelInfo.isSubscribed()) {
                        onChannelNotSubscribed(channelInfo);
                    } else if (channelInfo.isUpSell()) {
                        mSiriusxmSubCategoryModel.getUpSellModal();
                    } else {
                        isChannelInfoSubscribed(channelNumber);
                    }
                    mSiriusxmSubCategoryViewHolder.playTone();
                } else {
                    mSiriusxmSubCategoryViewHolder.playErrorTone();
                    TraceLog.log(Log.INFO, TAG, "No signal");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "ChannelInfo is Null");
            }
        }
    }

    /**
     * @brief Method to show popup modal when channel is not subscribed.
     * @param channelInfo : Channel Information.
     */
    private void onChannelNotSubscribed(ChannelInfo channelInfo) {
        if (channelInfo.isUpSell()) {
            mSiriusxmSubCategoryModel.getUpSellModal();
        } else {
            mSiriusxmSubCategoryModel.getSubscribeModal();
        }
    }

    /**
     * @brief : Method for setting channel logo
     * @param holder : View holder object of the adapter class
     * @param channelInfo : Channel Information
     */
    private void setChannelLogo(SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                                        .SiriusxmSubCategoryViewHolder holder, ChannelInfo channelInfo) {
        TraceLog.entryLog();
        String logoUri = channelInfo.getChannelLogoUri();
        String channelName = channelInfo.getDisplayChannelName();
        String shortName = channelInfo.getShortName();
        if (logoUri != null) {
            holder.displayChannelLogoTrue(logoUri,
                    channelName, shortName);
            TraceLog.log(Log.INFO, TAG, "Channel Logo url" + ":"
                    + logoUri);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_PRESENTER_CHANNEL_LOGO,
                    logoUri);
        } else {
            if (channelName != null) {
                holder.setChannelName(channelName, shortName);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether channel is subscribed.
     * @param channelNumber : Channel Number.
     */
    private void isChannelInfoSubscribed(long channelNumber) {
        if (channelNumber != mSiriusxmSubCategoryModel.getChannelNumberInHmiData()) {
            if (mSiriusxmSubCategoryModel.tuneChannel(channelNumber)
                    == SiriusXmConstants.TUNE_SUCCESS) {
                mSiriusxmSubCategoryView.updateOnItemClick();
            } else {
                mSiriusxmSubCategoryViewHolder.showAlreadyPlayingChannel();
                TraceLog.log(Log.INFO, TAG, "Tune Error");
            }
        } else {
            mSiriusxmSubCategoryViewHolder.showAlreadyPlayingChannel();
            TraceLog.log(Log.INFO, TAG, "Channel already playing");
        }
    }

    /**
     * @brief Method to check whether channel is free to air.
     * @param channelNumber : Channel Number.
     */
    private void isChannelInfoIsFreeToAir(long channelNumber) {
        if (channelNumber != mSiriusxmSubCategoryModel.getChannelNumberInHmiData()) {
            if (mSiriusxmSubCategoryModel.tuneChannel(channelNumber)
                    == SiriusXmConstants.TUNE_SUCCESS) {
                mSiriusxmSubCategoryView.updateOnItemClick();
            } else {
                mSiriusxmSubCategoryViewHolder.showAlreadyPlayingChannel();
            }
        } else {
            mSiriusxmSubCategoryViewHolder.showAlreadyPlayingChannel();
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        mSiriusxmSubCategoryView.onNotifyLogoUpdateEvent();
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

