/**
 * @file      SiriusxmLinearTunerPresenterImpl.java.
 * @brief     This file contains the Sirusxm Linear Tuner Presenter implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;

import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmLinearTunerModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmLinearTunerModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmLinearTunerView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerNormalHolder;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for ISiriusxmLinearTunerPresenter class.
 *        It extends class  MediaBasePresenterImpl
 *        also implements ISiriusxmLinearTunerPresenter class.
 */
public class SiriusxmLinearTunerPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmLinearTunerPresenter {

    /**
     * Variable to store TAG of class name.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * IDLE TIME 8 SEC for Non Interaction on Screen - 8s.
     */
    private static final long NON_INTERACTION_TIME_TRACKER = 8000L;

    /**
     * Linear tuner idle scroll tune delay.
     */
    private static final long IDLE_TUNE_DELAY = 1000;

    /**
     * Linear tuner idle scroll tune delay.
     */
    private static final long IDLE_INITIAL_TUNE_DELAY = 1500;

    /**
     * Variable to store default channel index.
     */
    private static final int DEFAULT_CH_INDEX = -1;

    /**
     * Variable to store default channel number.
     */
    private static final int DEFAULT_CH_NUMBER = -1;

    /**
     * Variable to store default channel name.
     */
    private static final String DEFAULT_CH_NAME = "-1";

    /**
     * Variable to store default channel desc.
     */
    private static final String DEFAULT_CH_DESC = "-1";

    /**
     * Variable to store default channel favorite.
     */
    private static final boolean DEFAULT_CH_FAVORITE = false;

    /**
     * Variable to store object of ISiriusxmLinearTunerView.
     */
    private ISiriusxmLinearTunerView mSiriusxmLinearTunerView;

    /**
     * Variable to store object of ISiriusxmLinearTunerModel.
     */
    private ISiriusxmLinearTunerModel mSiriusxmLinearTunerModel;

    /**
     * Variable to store object of Channel Info List.
     */
    private List<ChannelInfo> mChannelInfoList;

    /**
     * Variable to store object of Handler.
     * For Tracking IDLE STATE
     */
    private Handler mTrackerHandler;

    /**
     * Variable to store object of Runnable.
     */
    private Runnable mTrackerRunnable;

    /**
     * Variable to store ui handler for posting setAdapter on ui thread.
     */
    private Handler mUiHandler;

    /**
     * Variable to store tune delay handler for idle scroll tuning.
     */
    private Handler mTuneHandler;

    /**
     * Variable to store tune delay handler before initial tuning.
     */
    private Handler mInitialTuneHandler;

    /**
     * Variable to store Channel Index.
     * Will be modified accordingly, based on prev or next.
     */
    private int mChannelIndex = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store mode, prev or next.
     */
    private int mDirection;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store recyclerview scrolling state.
     */
    private boolean mIsScrolling;

    /**
     * @brief SiriusxmLinearTunerPresenterImpl constructor.
     * @param siriusxmLinearTunerView : Instance of ISiriusxmLinearTunerView.
     */
    public SiriusxmLinearTunerPresenterImpl(ISiriusxmLinearTunerView siriusxmLinearTunerView) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER);
        mSiriusxmLinearTunerView = siriusxmLinearTunerView;
        mSiriusxmLinearTunerModel = new SiriusxmLinearTunerModelImpl(this);
        initBasePresenter(mSiriusxmLinearTunerView, mSiriusxmLinearTunerModel);
        mChannelInfoList = new ArrayList<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Helper method to request List from LinearTunerModelImpl.
     */
    @Override
    public void getChannelList() {
        TraceLog.log(Log.INFO, TAG, "getChannelList()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_GET_CHANNEL_LIST);
        mSiriusxmLinearTunerModel.getChannelList(false);
    }

    /**
     * @brief Callback method from SiriusXmLinearTunerModel,
     *        on Success after requesting getChannelList.
     * @param channelInfoList : ChannelInfo List.
     */
    @Override
    public void onNotifyGetChannelListSuccess(List<ChannelInfo> channelInfoList) {
        TraceLog.log(Log.INFO, TAG, "onNotifyGetChannelListSuccess()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_GET_CHANNEL_LIST_SUCCESS);
        initChannelList(channelInfoList);
    }

    /**
     * @brief Callback method from SiriusXmLinearTunerModel,
     *        on Success after requesting getChannelList.
     * @param channelInfoList : ChannelInfo List.
     */
    @Override
    public void onNotifyChannelListChange(List<ChannelInfo> channelInfoList) {
        AsyncTask.execute(() -> {
            if (channelInfoList != null) {
                mChannelInfoList = new ArrayList<>();
                mChannelInfoList.clear();
                mChannelInfoList.addAll(channelInfoList);

                // Add a dummy channel to differentiate the GAP in adapter.
                mChannelInfoList.add(new ChannelInfo(
                        DEFAULT_CH_INDEX, DEFAULT_CH_NUMBER, DEFAULT_CH_NAME,
                        DEFAULT_CH_DESC, DEFAULT_CH_FAVORITE));
            }
        });
        mSiriusxmLinearTunerView.setAdapter();
    }

    /**
     * @brief Callback method from SiriusXmLinearTunerModel,
     *        on Failed after requesting getChannelList.
     * @param errorMsg : Error message during failed getting channel list.
     */
    @Override
    public void onNotifyGetChannelListFailure(String errorMsg) {

        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_GET_CHANNEL_LIST_FAILURE);
    }

    /**
     * @brief Method to notify status after tune channel initiated.
     * @param status : Tune status of the particular channel.
     */
    @Override
    public void onNotifyTuneChannelStatus(int status) {
        TraceLog.log(Log.INFO, TAG, "onNotifyTuneChannelStatus()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_TUNE_CHANNEL_STATUS);

        if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
            mSiriusxmLinearTunerView.onSuccessTuningChannel(status);
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_FAILED_GETTING_CHANNEL_LIST);
            mSiriusxmLinearTunerView.onFailedTuningChannel(status);
        }
    }

    /**
     * @brief Method to release resources of SiriusXmLinearTunerModel.
     */
    @Override
    public void releaseModelResource() {
        TraceLog.log(Log.INFO, TAG, "releaseModelResource()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_RELEASE_MODEL_RESOURCE);
        if (mSiriusxmLinearTunerModel != null) {
            mSiriusxmLinearTunerModel = null;
        }
    }

    /**
     * @brief Method to get channel list size.
     * @return int : List size.
     */
    @Override
    public int getChannelListSize() {
        return mChannelInfoList.size();
    }

    /**
     * @brief Method for tuning to a channel while linear tuner item is in focus.
     * @param realPosition : Item position.
     */
    @Override
    public void onFocusChannelTuning(int realPosition) {
        mTuneHandler.removeCallbacksAndMessages(null);
        mTuneHandler.postDelayed(() ->
            beforeTuneChannel(realPosition, false), IDLE_TUNE_DELAY);
    }

    /**
     * @brief Method for tuning to a channel while linear tuner item is in tuned using HardKey.
     * @param realPosition : Item position.
     */
    @Override
    public void onTuneKnobTuneChannel(int realPosition) {
        beforeTuneChannel(realPosition, true);
    }

    /**
     * @brief Method for handling each recycler view item click.
     * @param adapterPosition : Item position.
     */
    @Override
    public void onItemClick(int adapterPosition) {
        if (mChannelInfoList != null && !mChannelInfoList.isEmpty()) {
            if (mTuneHandler != null) {
                mTuneHandler.removeCallbacksAndMessages(null);
            }
            // For tuning channel while initially loading.
            if (mInitialTuneHandler != null) {
                mInitialTuneHandler.removeCallbacksAndMessages(null);
            }
            int currentPos = adapterPosition % getChannelListSize();
            beforeTuneChannel(currentPos, true);

        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_ON_ITEM_CLICK_LIST_SIZE_NULL);
        }
    }

    /**
     * @brief Method for getting total item count.
     */
    @Override
    public int getRowsCount() {
        return mChannelInfoList == null ? MediaConstants.CONST_ZERO : (mChannelInfoList.size()
                * SiriusxmConstants.LIST_MAX_THRESHOLD);
    }

    /**
     * @brief  Method to get keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmLinearTunerModel.getKeySenseValue();
    }

    /**
     * @brief Method for binding recycler view view holder operation.
     * @param linearTunerNormalHolder : LinearTunerNormalHolder instance.
     * @param position : Item position.
     */
    @Override
    public void onBindRowViewAtPosition(LinearTunerNormalHolder linearTunerNormalHolder, int position) {
        if (mChannelInfoList != null) {
            int currentPos = position % (mChannelInfoList.size());
            ChannelInfo channelInfoEntity = mChannelInfoList.get(currentPos);
            // pass the channelInfo of current index.
            bindNormalHolderOperation(channelInfoEntity, linearTunerNormalHolder);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_BIND_ROW_VIEW_CHANNELLIST_CONTEXT_NULL);

        }
    }

    /**
     * @brief Method, returns for returning view type.
     *         VIEW_TYPE_NORMAL for Normal Tiles and
     *         VIEW_TYPE_GAP for TRANSPARENT GAP, representing last channel in a List.
     * @return int : Item View Type Position.
     */
    @Override
    public int getRowViewType(int position) {
        int viewType = SiriusXmConstants.VIEW_TYPE_NORMAL;
        if (mChannelInfoList != null) {
            int pos = position % mChannelInfoList.size();

            if (pos != mChannelInfoList.size() - MediaConstants.CONST_ONE) {
                viewType = SiriusXmConstants.VIEW_TYPE_NORMAL;
            } else {
                // If current position is last item, then return view type as GAP
                viewType = SiriusXmConstants.VIEW_TYPE_GAP;
            }
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_GET_ROW_VIEW_CHANNELLIST_NULL);
        }
        return viewType;
    }

    /**
     * @brief Method to find the index of next/previous channel from current channel index.
     */
    @Override
    public void nextPreChannelFinder() {
        TraceLog.entryLog();
        int nextPreIndex;
        if (mDirection == MediaConstants.CONST_PREV_CHANNEL_MODE) {
            // If Channel Index is 1, then make current Index as last tile index.
            if ((mChannelIndex == MediaConstants.CONST_ONE)
                    || (mChannelIndex == MediaConstants.CONST_ZERO)
                    || mChannelIndex == MediaConstants.CONST_MINUS_ONE) {
                nextPreIndex = (mChannelInfoList.size()) - MediaConstants.CONST_TWO;
            } else {
                // Else, subtract 1.
                nextPreIndex = mChannelIndex - MediaConstants.CONST_ONE;
            }
        } else {
            if ((mChannelIndex >= (mChannelInfoList.size()) - MediaConstants.CONST_TWO)) {
                nextPreIndex = MediaConstants.CONST_ONE;
            } else if (mChannelIndex == MediaConstants.CONST_MINUS_ONE) {
                // If Next Mode, add 1.
                nextPreIndex = mChannelIndex + MediaConstants.CONST_TWO;
            } else {
                // If Next Mode, add 1.
                nextPreIndex = mChannelIndex + MediaConstants.CONST_ONE;
            }
        }
        TraceLog.log(Log.INFO, TAG, "Next Pre Index " + nextPreIndex);
        // For scrolling to next/previous location.
        mSiriusxmLinearTunerView.scrollFocusToPosition(nextPreIndex, getChannelListSize());

        // For tuning channel while initially loading.
        mInitialTuneHandler.removeCallbacksAndMessages(null);
        mInitialTuneHandler.postDelayed(() -> {
            // No need to tune channel if it is in scrolling state.
            if (!mIsScrolling) {
                beforeTuneChannel(nextPreIndex, false);
            }
        }, IDLE_INITIAL_TUNE_DELAY);
    }

    /**
     * @brief  Method to set current scroll status.
     * @param  scrollStatus : Is scrolling or not.
     */
    @Override
    public void setIsScrolling(boolean scrollStatus) {
        mIsScrolling = scrollStatus;
    }

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean availability) {
        mUiHandler.post(() -> {
            mSiriusxmLinearTunerView.setAdapter();
            mSiriusxmLinearTunerView
                    .scrollFocusToPosition(mChannelIndex, getChannelListSize());
        });
    }

    /**
     * @brief  Method to get currently tuned channel index.
     * @return int : Channel index.
     */
    @Override
    public int getChannelIndex() {
        return mChannelIndex;
    }

    /**
     * @brief Initialize the Runnable.
     *        Involvement in tracking IDLE STATE and once time elapsed,
     *        navigate back to Now Playing Screen.
     */
    @Override
    public void setUpRunnable() {
        TraceLog.log(Log.INFO, TAG, "setUpRunnable()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_SET_UP_RUNNABLE);
        mTrackerRunnable = (() -> {
            mSiriusxmLinearTunerView.navigateBackToNowPlaying();
            mSiriusxmLinearTunerView.setBackgroundImageOnExit();
        });

    }

    /**
     * @brief Start the runnable for tracking IDLE time.
     */
    @Override
    public void startTrackingIdleState() {
        TraceLog.log(Log.INFO, TAG, "startTrackingIdleState()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_START_TRACKING_IDLE_STATE);
        if (mTrackerHandler != null && mTrackerRunnable != null) {
            mTrackerHandler.postDelayed(mTrackerRunnable, NON_INTERACTION_TIME_TRACKER);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_START_TRACKING_IDLE_STATE,
                    "Unable to init startTrackingIdleState()");
        }
    }

    /**
     * @brief Remove Runnable from Handler.
     */
    @Override
    public void stopTrackingIdleState() {
        TraceLog.log(Log.INFO, TAG, "stopTrackingIdleState()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_STOP_TRACKING_IDLE_STATE);
        if (mTrackerHandler != null && mTrackerRunnable != null) {
            mTrackerHandler.removeCallbacks(mTrackerRunnable);
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_UNABLETO_INIT_STOP_TRACKING_IDLE_STATE);
        }
    }

    /**
     * @brief Method for setting channel index and direction - ie, previous or next.
     * @param channelIndex : Current channel index.
     * @param direction : Direction of initial scroll.
     */
    @Override
    public void setChannelModeIndex(int channelIndex, int direction) {
        mChannelIndex = channelIndex;
        // Direction passed from Now Playing, either prev or next.
        mDirection = direction;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_CHANNEL_MODE_INDEX, mChannelIndex);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_CHANNEL_MODE_DIRECTION, mDirection);
        TraceLog.log(Log.INFO, TAG, "Index :"
                + mChannelIndex + ",Index : " + mDirection);
    }

    /**
     * @brief Initialize the Handler.
     */
    @Override
    public void initHandler() {
        TraceLog.log(Log.INFO, TAG, "initHandler()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_INIT_HANDLER);
        mTrackerHandler = new Handler();
        mUiHandler = new Handler();
        mTuneHandler = new Handler();
        mInitialTuneHandler = new Handler();
    }

    /**
     * @brief Method to remove tune delay runnable from handler.
     */
    @Override
    public void removeTunerCallbacksAndMessages() {
        if (mTuneHandler != null) {
            mTuneHandler.removeCallbacksAndMessages(null);
        }
    }

    /**
     * @brief Method to clean up resources - listeners, adapter, list, handler.
     */
    @Override
    public void cleanUpResources() {
        stopTrackingIdleState();

        if (mUiHandler != null) {
            mUiHandler.removeCallbacks(null);
        }

        if (mTuneHandler != null) {
            mTuneHandler.removeCallbacksAndMessages(null);
        }

        if (mInitialTuneHandler != null) {
            mInitialTuneHandler.removeCallbacksAndMessages(null);
        }
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    private Uri getImageUriString(int type, long channelNumber) {
        return mSiriusxmLinearTunerModel.getImageUriString(type, channelNumber);
    }

    /**
     * @brief Method for binding LinearTunerNormalHolder operation.
     * @param channelInfo : ChannelInfo instance.
     * @param linearTunerNormalHolder : LinearTunerNormalHolder instance.
     */
    private void bindNormalHolderOperation(ChannelInfo channelInfo,
                                           @NonNull LinearTunerNormalHolder linearTunerNormalHolder) {
        if (channelInfo != null) {
            long channelNumber = channelInfo.getChannelNumber();
            String channelName = channelInfo.getDisplayChannelName();
            String channelDescription = channelInfo.getChannelDescription();
            if (channelNumber == MediaConstants.CONST_ZERO) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RADIO_ID, channelDescription);
                linearTunerNormalHolder.setChannelLogoVisibility(View.INVISIBLE);
                linearTunerNormalHolder.setChannelNameVisibility(View.VISIBLE);
                linearTunerNormalHolder.setChannelName(channelName);
                linearTunerNormalHolder.setDescription(channelDescription);
                linearTunerNormalHolder.setChannelNumber(String.valueOf(channelNumber));
                linearTunerNormalHolder.updateBannerView(MediaConstants.EMPTY_STRING,
                        true, false, false); // For displaying fully functional channel
            } else {
                linearTunerNormalHolder.setChannelLogoVisibility(View.VISIBLE);
                linearTunerNormalHolder.setChannelNameVisibility(View.GONE);
                linearTunerNormalHolder
                        .setChannelLogo(getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO,
                                channelNumber), channelName, channelInfo.getShortName());
                linearTunerNormalHolder.setDescription(channelDescription);
                linearTunerNormalHolder.setChannelNumber(String.valueOf(channelNumber));
                handleContextualBanner(channelInfo, linearTunerNormalHolder);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_BIND_NORMAL_CHANNEL_INFO_ENTITY_NULL);

        }
    }

    /**
     * @brief Method to handle contextual banner and fallback before calling tune channel.
     * @param index : Index of the channel list.
     * @param isClicked : Check whether tuned from Onclick or not.
     */
    private void beforeTuneChannel(int index, boolean isClicked) {
        TraceLog.entryLog();
        if (!mChannelInfoList.isEmpty()
                && index >= MediaConstants.CONST_ZERO && index < mChannelInfoList.size()) {
            ChannelInfo channelInfo = mChannelInfoList.get(index);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                    "beforeTuneChannel" + channelInfo.getChannelNumber());
            if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_KEY_SENSE_MUTE_STATE_ON);
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
            } else {
                TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
                if (channelInfo.getChannelNumber() != MediaConstants.CONST_ZERO) {
                    if (channelInfo.isFreeToAir()) {
                        // channel is free to air: need to tune channel.
                        tuneChannel(channelInfo.getChannelNumber(), index, isClicked);
                        TraceLog.log(Log.INFO, TAG, "Try me: free to air channel");
                    } else if (!channelInfo.isSubscribed() && channelInfo.getChannelNumber() != CONST_ZERO) {
                        // channel is not subscribed.
                        onChannelNotSubscribed(isClicked, channelInfo); // Sonarqube Bugfix
                    } else if (channelInfo.isUpSell()) {
                        // channel is upgrade to listen.
                        onChannelUpgradetoListen(isClicked);
                    } else {
                        // Tune to channel.
                        tuneChannel(channelInfo.getChannelNumber(), index, isClicked);
                    }
                } else {
                    stopTrackingIdleState();
                }
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "beforeTuneChannel : channelInfoList is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show popup modal when channel is not subscribed.
     * @param isClicked : Check whether tuned from Onclick or not.
     * @param channelInfo : Channel Information
     */
    private void onChannelNotSubscribed(boolean isClicked, ChannelInfo channelInfo) {
        TraceLog.log(Log.INFO, TAG, "Not subscribed");
        stopTrackingIdleState();
        if (isClicked && channelInfo.isUpSell()) {
            showUpsellModal();
        } else if (isClicked) {
            showSubscriptionModal();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Channel not clicked");
        }
    }

    /**
     * @brief Method to show popup modal when channel is upgrade to listen.
     * @param isClicked : Check whether tuned from Onclick or not.
     */
    private void onChannelUpgradetoListen(boolean isClicked) {
        TraceLog.log(Log.INFO, TAG, "Upgrade to listen");
        stopTrackingIdleState();
        if (isClicked) {
            showUpsellModal();
        }
    }

    /**
     * @brief Method to tune channel,  only if channel is valid.
     * @param channelNumber : Channel number.
     * @param index : Index of the channel list.
     * @param isClicked : Check whether tuned from Onclick or not.
     */
    private void tuneChannel(long channelNumber, int index, boolean isClicked) {
        TraceLog.entryLog();
        if (channelNumber != SiriusXmConstants.CHANNAL_NUMBER_ZERO_CASE) {
            if (index != getChannelIndex()) {
                String mChannelNumber = String.valueOf(channelNumber);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                        "tuneChannel :" + mChannelNumber);
                mSiriusxmLinearTunerModel.tuneChannel(channelNumber);
                mSiriusxmLinearTunerModel.setFindLowestHighlightIndexStatus(true);
                mChannelIndex = index;
            }
            // Start timeout runner
            startTrackingIdleState();
            if (isClicked) {
                mSiriusxmLinearTunerView.navigateBackToNowPlaying();
            } else {
                MetaData metaData = mSiriusxmLinearTunerModel.getMetaDataByChannelNumber(channelNumber);
                if (metaData != null) {
                    updateMetaDataInfo(metaData);
                }
            }
        } else {
            // Setting index in zero channel case.
            mChannelIndex = index;
            // Stop timeout runner
            stopTrackingIdleState();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the meta data information.
     * @param metaDataInfo : Object of meta data info class.
     */
    private void updateMetaDataInfo(MetaData metaDataInfo) {
        mSiriusxmLinearTunerView.setMetaDataInfo(metaDataInfo.getArtistName(), metaDataInfo.getTrackName());
    }

    /**
     * @brief  Method to initialize the channel list
     *         and addition of items to it,from Service.
     * @param  channelInfoList : ChannelInfo object's list.
     */
    private void initChannelList(List<ChannelInfo> channelInfoList) {
        TraceLog.log(Log.INFO, TAG, "initChannelList()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_INIT_CHANNEL_LIST);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_CHANNEL_INDEX, channelInfoList.size());

        mChannelInfoList = new ArrayList<>();
        mChannelInfoList.clear();
        mChannelInfoList.addAll(channelInfoList);

        // Add a dummy channel to differentiate the GAP in adapter.
        mChannelInfoList.add(new ChannelInfo(
                DEFAULT_CH_INDEX, DEFAULT_CH_NUMBER, DEFAULT_CH_NAME,
                DEFAULT_CH_DESC, DEFAULT_CH_FAVORITE));

        // For setting up the recycler view adapter.
        mUiHandler.post(() ->
                mSiriusxmLinearTunerView.setAdapter());

        // For setting the correct channel index on channel next/previous advance.
        nextPreChannelFinder();
    }

    /**
     * @brief Method for handling contextual banner in channel tile.
     */
    private void handleContextualBanner(ChannelInfo channelInfo,
                                        @NonNull LinearTunerNormalHolder linearTunerNormalHolder) {
        String channelDetails = "Channel no" + channelInfo.getChannelNumber()
                + "Contextual Banner text" + channelInfo.getContextualBanner();
        TraceLog.log(Log.INFO, TAG, "Contextual banner details" + channelDetails);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_PRESENTER_CONTEXTUAL_BANNER, channelDetails);
        if ((!mSiriusxmLinearTunerModel.getSignalState())) {
            // Channel is unavailable due to sat signal loss.
            linearTunerNormalHolder
                    .updateSignalState(View.VISIBLE, mSiriusxmLinearTunerView
                                    .getResourceString(hmi.common.resources
                                            .R.string.media_siriusxm_contextual_banner_unavailable),
                            false,
                            /*R.color.color_unavailable_signal_loss*/
                            hmi.common.resources.R.drawable.sxm_banner_gray_bg_active);
        } else {
            linearTunerNormalHolder.updateBannerView(channelInfo.getContextualBanner(),
                    channelInfo.isSubscribed(), channelInfo.isFreeToAir(), channelInfo.isUpSell());
        }
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    private int showSubscriptionModal() {
        return mSiriusxmLinearTunerModel.showSubscriptionModal();
    }

    /**
     * @brief  This method is used to show the upsell modal popup.
     * @return int : Status of the api call.
     */
    private int showUpsellModal() {
        return mSiriusxmLinearTunerModel.showUpsellModal();
    }
}