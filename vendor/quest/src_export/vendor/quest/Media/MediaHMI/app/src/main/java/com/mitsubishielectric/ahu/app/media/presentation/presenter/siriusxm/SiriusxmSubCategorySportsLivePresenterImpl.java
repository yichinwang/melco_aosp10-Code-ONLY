/**
 * @file      SiriusxmSubCategorySportsLivePresenterImpl.java
 * @brief     Presenter implementation class which passes sub category sports live lists
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmSubCategorySportsLiveModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmSubCategorySportsLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmSubCategorySportsLiveView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsSubCategoryLiveSportsFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmSubCategorySportsLivePresenterImpl class.
 *        This class contain implementation for siriusxm sub category sports live presenter class.
 */
public class SiriusxmSubCategorySportsLivePresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmSubCategorySportsLivePresenter {

    /**
     * Variable to store the object of ISiriusxmSubCategorySportsLiveModel.
     */
    private ISiriusxmSubCategorySportsLiveModel mSiriusxmSubCategorySportsLiveModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * List of Live sports Channel.
     */
    private List<MetadataInfo> mLiveChannelList;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * Variable to store the object of SiriusxmSportsSubCategoryLiveSportsFragment.
     */
    private SiriusxmSportsSubCategoryLiveSportsFragment.SiriusxmSportsSubCategoryLiveSportsAdapter
            .SiriusxmSportsSubCategoryLiveSportsViewHolder mSiriusxmSubCategoryLiveViewHolder;

    /**
     * Variable to store the object of ISiriusxmSubCategorySportsLiveView.
     */
    private ISiriusxmSubCategorySportsLiveView mSiriusxmSubCategorySportsLiveView;

    /**
     * @brief SiriusxmSubCategoryPresenterImpl constructor.
     * @param subCategorySportsLiveView : object of ISiriusxmSubCategoryView.
     */
    public SiriusxmSubCategorySportsLivePresenterImpl(ISiriusxmSubCategorySportsLiveView
                                                    subCategorySportsLiveView) {
        mSiriusxmSubCategorySportsLiveView = subCategorySportsLiveView;
        mSiriusxmSubCategorySportsLiveModel = new
                SiriusxmSubCategorySportsLiveModelImpl(this);
        initBasePresenter(mSiriusxmSubCategorySportsLiveView, mSiriusxmSubCategorySportsLiveModel);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mLiveChannelList = new ArrayList<>();
    }

    /**
     * @brief To get current channel info constructor.
     * @return SiriusxmSubCategoryModel.getCurrentChannelInfo : To get the current channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        return mSiriusxmSubCategorySportsLiveModel.getCurrentChannelInfo();
    }

    /**
     * @brief To tune the selected channel.
     * @param  channelNumber : Channel number.
     * @return SiriusxmSubCategoryModel.tuneChannel : To tune the current channel.
     */
    @Override
    public int tuneChannel(long channelNumber) {
        return mSiriusxmSubCategorySportsLiveModel.tuneChannel(channelNumber);
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmSubCategorySportsLiveModel.getKeySenseValue();
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategorySportsLiveModel.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategorySportsLiveModel.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    @Override
    public boolean getSignalState() {
        return mSiriusxmSubCategorySportsLiveModel.getSignalState();
    }

    /**
     * @brief Method to get liveS sports channel list.
     */
    @Override
    public void getLiveSportsChannelList() {
        TraceLog.entryLog();
        mSiriusxmSubCategorySportsLiveModel.getLiveSportsChannelList();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmSubCategorySportsLiveModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get live sports channel list size.
     * @return int : Returns list of live sports channel list size.
     */
    @Override
    public int getLiveSportChannelList() {
        return mSiriusxmSubCategorySportsLiveModel.getLiveSportChannelListSize();
    }

    /**
     * @brief Default function to notify siriusxm sports live channel data change.
     * @param channelInfoList : List of sports channel.
     */
    @Override
    public void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList) {
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "PresenterImp onNotifyBrowseLiveSportsList");
        mSiriusxmSubCategorySportsLiveView.onNotifyBrowseLiveSportsList(channelInfoList);
    }

    /**
     * @brief Default function to notify adapter change.
     */
    @Override
    public void onNotifyAdapter() {
        mSiriusxmSubCategorySportsLiveView.onNotifyAdapterChange();
    }

    /**
     * @bried Method for setting the live channel list.
     * @param liveChannelList :Live sports Channel list.
     */
    @Override
    public void setLiveSportsList(List<MetadataInfo> liveChannelList) {
        // Sonarqube fix
        mLiveChannelList = (liveChannelList != null ? new ArrayList<>(liveChannelList) : null);
    }

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    @Override
    public int getUpSellModal() {
        return mSiriusxmSubCategorySportsLiveModel.getUpSellModal();
    }

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    @Override
    public int getSubscribeModal() {
        return mSiriusxmSubCategorySportsLiveModel.getSubscribeModal();
    }

    /**
     * @brief  Method to get Recycler row count.
     */
    @Override
    public int getRowCount() {
        return mLiveChannelList.size();
    }

    /**
     * @brief Method to set the on click logic of the adapter.
     * @param adapterPosition : Position of the adapter.
     */
    @Override
    public void onItemClick(int adapterPosition) {
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_LIVE_SPORTS_PRESENTER_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
        } else {
            if (adapterPosition >= SiriusXmConstants.CONST_ZERO) {
                MetadataInfo sportLiveInfo = mLiveChannelList.get(adapterPosition);
                if (sportLiveInfo != null) {
                    long channelNumber = sportLiveInfo.getChannelNumber();
                    if (getSignalState()) {
                        isSportsLiveInfoSubscribed(channelNumber);
                        mSiriusxmSubCategoryLiveViewHolder.playTone();
                    } else {
                        mSiriusxmSubCategoryLiveViewHolder.playErrorTone();
                        TraceLog.log(Log.INFO, TAG, "No signal");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid adapter position");
            }
        }
    }

    /**
     * @brief Method to set the onBIndView logic of the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedPosition : Highlighted item position.
     */
    @Override
    public void onBindRepositoryRowViewAtPosition(SiriusxmSportsSubCategoryLiveSportsFragment
                                                              .SiriusxmSportsSubCategoryLiveSportsAdapter
                                                              .SiriusxmSportsSubCategoryLiveSportsViewHolder holder,
                                                  int position, int selectedPosition) {
        mSiriusxmSubCategoryLiveViewHolder = holder;
        MetadataInfo sportLiveInfo = mLiveChannelList.get(position);
        if (sportLiveInfo != null) {
            //Show home team logo
            showTeamLogo(mSiriusxmSubCategoryLiveViewHolder, sportLiveInfo);

            //For setting contextual banner
            if (!getSignalState()) {
                holder.updateSignalStatus(View.VISIBLE, mSiriusxmSubCategorySportsLiveView
                                .getResourceString(hmi.common.resources
                                        .R.string.media_siriusxm_contextual_banner_unavailable),
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA,
                                hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
            } else {
                //For setting game state
                if (SiriusXmConstants.SiriusxmGameState.IN_PROGRESS.equalsIgnoreCase(sportLiveInfo.getGameState())) {
                    holder.displayContextualBannerCurrentDivision(sportLiveInfo.getGameTime());
                    holder.setInProgressColor();
                } else if (SiriusXmConstants.SiriusxmGameState.FINAL.equalsIgnoreCase(sportLiveInfo.getGameState())) {
                    holder.setFinalColor();
                    holder.displayContextualBannerGameState(sportLiveInfo.getGameState());
                } else {
                    holder.setNormalColor();
                    holder.displayContextualBannerGameState(sportLiveInfo.getGameState());
                }
            }
            //For setting team score or Team name
            if (sportLiveInfo.getGameState() != null) {
                switch (sportLiveInfo.getGameState()) {
                    case SiriusXmConstants.SiriusxmGameState.IN_PROGRESS:
                    case SiriusXmConstants.SiriusxmGameState.FINAL:
                        holder.hidePdtContainer();
                        setTeamText(holder, sportLiveInfo);
                        break;
                    case SiriusXmConstants.SiriusxmGameState.SCHEDULED:
                        holder.hidePdtContainer();
                        holder.displayHomeTeamName(sportLiveInfo.getHomeTeamName());
                        holder.displayAwayTeamName(sportLiveInfo.getAwayTeamName());
                        break;
                    case SiriusXmConstants.SiriusxmGameState.PREGAME:
                        holder.displayPdt(sportLiveInfo.getGameTime());
                        break;
                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "getGameState other than IN_PROGRESS and SCHEDULED");
                }
            }
            // Checking selected item for highlighting
            holder.updateTuneKnobForGridLayout(position, selectedPosition, mIsTuneKnobEnabled);
        }
    }

    /**
     * @brief Method to set team text
     * @param holder : View holder object of the adapter class
     * @param sportLiveInfo : sports live info information
     */
    private void setTeamText(SiriusxmSportsSubCategoryLiveSportsFragment
                                     .SiriusxmSportsSubCategoryLiveSportsAdapter
                                     .SiriusxmSportsSubCategoryLiveSportsViewHolder holder,
                             MetadataInfo sportLiveInfo) {
        int visitorScore = Integer.parseUnsignedInt(sportLiveInfo.getGameVisitorScore());
        int homeScore = Integer.parseUnsignedInt(sportLiveInfo.getGameVisitorScore());
        if (sportLiveInfo.getGameHomeScore() != null && !sportLiveInfo.getGameHomeScore()
                .equalsIgnoreCase(SiriusXmConstants.INVALID_STRING_VALUE)
                && homeScore != MediaConstants.ITEM_INVALID) {
            holder.displayHomeTeamScore(sportLiveInfo.getGameHomeScore());
        } else if (sportLiveInfo.getHomeTeamName() != null && !sportLiveInfo.getHomeTeamName()
                .equalsIgnoreCase(SiriusXmConstants.INVALID_STRING_VALUE)) {
            holder.displayHomeTeamName(sportLiveInfo.getHomeTeamName());
        } else {
            holder.hideView();
        }
        if (sportLiveInfo.getGameVisitorScore() != null && !sportLiveInfo.getGameVisitorScore()
                .equalsIgnoreCase(SiriusXmConstants.INVALID_STRING_VALUE)
                && visitorScore != MediaConstants.ITEM_INVALID) {
            holder.displayAwayTeamScore(sportLiveInfo.getGameVisitorScore());
        } else if (sportLiveInfo.getAwayTeamName() != null && !sportLiveInfo.getAwayTeamName()
                .equalsIgnoreCase(SiriusXmConstants.INVALID_STRING_VALUE)) {
            holder.displayAwayTeamName(sportLiveInfo.getAwayTeamName());
        } else {
            holder.hideView();
        }
    }

    /**
     * @brief  Method to show team logo
     * @param holder : View holder object of the adapter class
     * @param sportLiveInfo : Live sports information
     */
    private void showTeamLogo(SiriusxmSportsSubCategoryLiveSportsFragment
                                      .SiriusxmSportsSubCategoryLiveSportsAdapter
                                      .SiriusxmSportsSubCategoryLiveSportsViewHolder holder,
                              MetadataInfo sportLiveInfo) {
        //Show home team logo
        TraceLog.entryLog();
        if (sportLiveInfo.getHomeLogo() != null) {
            TraceLog.log(Log.INFO, TAG, "Home Logo" + ":"
                    + sportLiveInfo.getHomeLogo());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_LIVE_PRESENTER_HOME_LOGO,
                    sportLiveInfo.getHomeLogo());
            holder.displayHomeLogoTrue(sportLiveInfo.getHomeLogo(), sportLiveInfo.getHomeTeamAbvn());
        } else {
            if (sportLiveInfo.getHomeTeamAbvn() != null) {
                holder.displayHomeTeamAbvn(sportLiveInfo.getHomeTeamAbvn());
            }
        }
        //Show visitor team logo
        if (sportLiveInfo.getVisitorLogo() != null) {
            TraceLog.log(Log.INFO, TAG, "Away logo" + ":"
                    + sportLiveInfo.getVisitorLogo());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_LIVE_PRESENTER_AWAY_LOGO,
                    sportLiveInfo.getVisitorLogo());
            holder.displayAwayLogoTrue(sportLiveInfo.getVisitorLogo(), sportLiveInfo.getAwayTeamAbvn());
        } else {
            if (sportLiveInfo.getAwayTeamAbvn() != null) {
                holder.displayAwayTeamAbvn(sportLiveInfo.getAwayTeamAbvn());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method  called when sports live info is subscribed
     * @param channelNumber : channel number
     */
    private void isSportsLiveInfoSubscribed(long channelNumber) {
        if (channelNumber != mSiriusxmSubCategorySportsLiveModel.getChannelNumberInHmiData()) {
            if (mSiriusxmSubCategorySportsLiveModel.tuneChannel(channelNumber)
                    == SiriusXmConstants.TUNE_SUCCESS) {
                mSiriusxmSubCategorySportsLiveView.onUpdateClick();
            } else {
                mSiriusxmSubCategoryLiveViewHolder.showAlreadyPlayingChannel();
                TraceLog.log(Log.INFO, TAG, "Error while tuning");
            }
        } else {
            mSiriusxmSubCategoryLiveViewHolder.showAlreadyPlayingChannel();
            TraceLog.log(Log.INFO, TAG, "Channel is already playing");
        }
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
