/**
 * @file        SiriusxmDirectTunePresenterImpl.java
 * @brief       Presenter class which passes Channel information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;

import android.os.Handler;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmDirectTuneModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmDirectTuneModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmDirectTuneView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of Siriusxm DirectTune Presenter class.
 *        This class contain implementation for siriusxm direct tune presenter class.
 */
public class SiriusxmDirectTunePresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmDirectTunePresenter {

    /**
     * Variable to store the object of ISiriusxmDirectTuneView.
     */
    private ISiriusxmDirectTuneView mSiriusxmDirectTuneView;

    /**
     * Variable to store the object of ISiriusxmDirectTuneModel.
     */
    private ISiriusxmDirectTuneModel mSiriusxmDirectTuneModel;

    /**
     * Variable to store selected channel information.
     */
    private ChannelInfo mSelectedChannelInfo;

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
     * Integer to store current channel index.
     */
    private int mCurrentChannelIndex;

    /**
     * Variable to store current channel number.
     */
    private String mCurrentChannelNumber;

    /**
     * Variable to store currently playing channel information.
     */
    private ChannelInfo mNowPlayChannelInfo;

    /**
     * Boolean to recognize click from keyboard.
     */
    private boolean mIsFirstTimeClicked;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmDirectTunePresenterImpl constructor.
     * @param siriusxmTuneControlView : Object of ISiriusxmDirectTuneView.
     */
    public SiriusxmDirectTunePresenterImpl(ISiriusxmDirectTuneView siriusxmTuneControlView) {
        mSiriusxmDirectTuneView = siriusxmTuneControlView;
        mSiriusxmDirectTuneModel = new SiriusxmDirectTuneModelImpl();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBasePresenter(siriusxmTuneControlView, mSiriusxmDirectTuneModel);
    }

    /**
     * @brief  Method to handle forward/backward seek click.
     * @param  channelIndex : Index of channel.
     * @param  mode : Different types of mode(next, previous, current).
     */
    @Override
    public void onChannelSeekClick(int channelIndex, int mode) {
        mSelectedChannelInfo = mSiriusxmDirectTuneModel.getChannelInfo(channelIndex, mode);
        updateChannelInfo(mSelectedChannelInfo);
    }

    /**
     * @brief  Method to find available nearest channel index, in case of invalid channel number.
     * @param  channelNumber : Channel number.
     * @param  seekDirection : Seek direction (next/previous).
     * @return int : Channel index.
     */
    @Override
    public int nearChannelFinder(String channelNumber, int seekDirection) {
        return mSiriusxmDirectTuneModel.nearChannelFinder(channelNumber, seekDirection);
    }

    /**
     * @brief Method to set current channel number.
     * @param channelNumber : Channel number.
     */
    @Override
    public void setCurrentChannelNumber(String channelNumber) {
        mCurrentChannelNumber = channelNumber;
    }

    /**
     * @brief Method to get current channel index.
     * @return int : Current channel index.
     */
    @Override
    public int getCurrentChannelIndex() {
        return mCurrentChannelIndex;
    }

    /**
     * @brief Method to set whether button is clicked first time or not.
     * @param isClicked : Clicked status.
     */
    @Override
    public void setIsFirstTimeClicked(boolean isClicked) {
        mIsFirstTimeClicked = isClicked;
    }

    /**
     * @brief  Method to get keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmDirectTuneModel.getKeySenseValue();
    }

    /**
     * @brief Method to fetch data and update view for the initial time.
     */
    @Override
    public void onInitialise() {
        mSiriusxmDirectTuneModel.initializeChannelList();
        boolean status = mSiriusxmDirectTuneModel.getCurrentChannelAvailability();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CHANNEL_AVAILABILITY_STATUS, status);
        if (status) {
            mNowPlayChannelInfo = mSiriusxmDirectTuneModel.getChannelInfoForDirectTune();
            if (mNowPlayChannelInfo != null) {
                long mNowPlayingNum = mNowPlayChannelInfo.getChannelNumber();
                String mNowPlayingName = mNowPlayChannelInfo.getDisplayChannelName();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CHANNELINFO,
                        mNowPlayingNum + " " + mNowPlayingName);
                updateChannelInfo(mNowPlayChannelInfo);
            } else {
                updateChannelInfo(mSiriusxmDirectTuneModel.getStoredCurrentChannelInfo());
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CHANNEL_CHANNEL_NOT_AVAILABLE);
            // Fix for CACDF-87027, channel not available not showing in direct tune.
            mSiriusxmDirectTuneView.onChannelNotAvailable();
        }
    }

    /**
     * @brief  Method to get selected channel display name.
     * @return String : Returns selected channel display name.
     */
    @Override
    public String getSelectedDisplayChannelName() {
        return mSelectedChannelInfo.getDisplayChannelName();
    }

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean availability) {
        if (mSelectedChannelInfo != null
                && SiriusXmConstants.CHANNAL_NUMBER_ZERO_CASE != mSelectedChannelInfo.getChannelNumber()) {
            handleContextualBanner(mSelectedChannelInfo);
        } else {
            // Fully functional channel.
            mSiriusxmDirectTuneView.updateBannerView(MediaConstants.EMPTY_STRING,
                    true, false, false, false); // For displaying fully functional channel.
        }
    }

    /**
     * @brief Method to erase digit in keypad edittext field on backspace button press.
     * @param text : Edittext field text.
     */
    @Override
    public void onClickErase(String text) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_ONCLICK_ERASE);
        if (!text.isEmpty()) {
            text = text.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
            text = text.substring(0, text.length() - 1);
            if (!mIsFirstTimeClicked) {
                text = MediaConstants.EMPTY_STRING;
                mSiriusxmDirectTuneView.enableEditChannelNumber(true);
            }
            mIsFirstTimeClicked = true;
            mCurrentChannelNumber = text;
            if (!text.isEmpty()) {
                updateChannelInfo(mSiriusxmDirectTuneModel
                        .checkChannelAvailability(Integer.parseInt(text)));
            } else {
                //showing now playing channel
                updateChannelInfo(mNowPlayChannelInfo);
            }
            mSiriusxmDirectTuneView.setEditChannelNumberText(text);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to erase full digits in keypad edittext field on backspace button long press.
     * @param text : Edittext field text.
     */
    @Override
    public void onClickFullErase(String text) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_ONCLICK_ERASE);
        if (!text.isEmpty()) {
            mCurrentChannelNumber = MediaConstants.EMPTY_STRING;
            //showing now playing channel
            updateChannelInfo(mNowPlayChannelInfo);
            mSiriusxmDirectTuneView.setEditChannelNumberText(MediaConstants.EMPTY_STRING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get block explicit.
     * @return  boolean : block explicit value.
     */
    @Override
    public boolean getBlockExplicit() {
        return mSiriusxmDirectTuneModel.getBlockExplicitStatus();
    }

    /**
     * @brief Method for handle go button click.
     */
    @Override
    public void onClickGo() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
        } else {
            TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
            if (mSiriusxmDirectTuneModel.getSignalState()) {
                boolean isMatured = mSelectedChannelInfo.isMature()
                        && mSiriusxmDirectTuneModel.getBlockExplicitStatus();
                String channelDetails = "NUMBER:" + mSelectedChannelInfo.getChannelNumber() + " isMatured :"
                        + isMatured + "FTA:" + mSelectedChannelInfo.isFreeToAir() + "SUB:"
                        + mSelectedChannelInfo.isSubscribed() + "UPSELL: " + mSelectedChannelInfo.isUpSell();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_GO_BUTTON, channelDetails);
                if (mSelectedChannelInfo.isFreeToAir() && !isMatured) {
                    // channel is free to air.
                    tuneChannel();
                    TraceLog.log(Log.INFO, TAG, "Try me: free to air channel: ");
                } else if (!mSelectedChannelInfo.isSubscribed()) {
                    // channel is not subscribed.
                    if (mSelectedChannelInfo.isUpSell()) {
                        showUpsellModal();
                    } else {
                        showSubscriptionModal();
                    }
                    TraceLog.log(Log.INFO, TAG, "Not subscribed");
                } else if (mSelectedChannelInfo.isUpSell()) {
                    // channel is not upgrade to listen.
                    showUpsellModal();
                    TraceLog.log(Log.INFO, TAG, "Upgrade to listen");
                } else if (isMatured) {
                    // Channel is block explicit content.
                    if (!mSiriusxmDirectTuneModel.getBlockExplicitPopupStatus()) {
                        mSiriusxmDirectTuneView.showBlockExplicitPopUp();
                    }
                    TraceLog.log(Log.INFO, TAG, "Explicit Channel: Blocked");
                } else {
                    // Tune to channel.
                    tuneChannel();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for keypad numbers button press.
     * @param buttonText : Text in the button.
     */
    @Override
    public void onClickKeypad(String buttonText) {
        TraceLog.entryLog();
        if (!mIsFirstTimeClicked) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_ONCLICK_KEYPAD_MISFIRSTTIMECLICK);
            TraceLog.log(Log.INFO, TAG, "onClickKeyboard_mIsFirstTimeClick");
            mIsFirstTimeClicked = true;
            mSiriusxmDirectTuneView.enableEditChannelNumber(true);
            mSiriusxmDirectTuneView.setEditChannelNumberText(MediaConstants.EMPTY_STRING);
        }
        mCurrentChannelNumber = mSiriusxmDirectTuneView.getCurrentEditChannelNumber();
        mCurrentChannelNumber += buttonText;
        mSiriusxmDirectTuneView.setEditChannelNumberText(mCurrentChannelNumber);
        TraceLog.log(Log.INFO, TAG, "onClickKeypad Channel Number : " + mCurrentChannelNumber);
        updateChannelInfo(mSiriusxmDirectTuneModel
                .checkChannelAvailability(Long.parseLong(mCurrentChannelNumber)));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify channel list info change event.
     */
    @Override
    public void onNotifyChannelListChange() {
        TraceLog.log(Log.INFO, TAG, "DirectTune : onNotifyChannelListChange presenter");
        mSiriusxmDirectTuneModel.initializeChannelList();
        // CACDF-63365 : Sxm direct tune channel number change issue fix.
        ChannelInfo channelInfo = null;
        if (mSelectedChannelInfo != null) {
            channelInfo = mSiriusxmDirectTuneModel
                    .checkChannelAvailability(mSelectedChannelInfo.getChannelNumber());
        }
        if (channelInfo == null) {
            ChannelInfo currentChannelInfo = mSiriusxmDirectTuneModel.getCurrentChannelInfo();
            if (currentChannelInfo != null) {
                channelInfo = currentChannelInfo;
            } else {
                channelInfo = mSiriusxmDirectTuneModel.getStoredCurrentChannelInfo();
            }
        }
        if (channelInfo != null) {
            TraceLog.log(Log.INFO, TAG, "DirectTune : onNotifyChannelListChange channelNo: "
                    + channelInfo.getChannelNumber());
        }
        updateChannelInfo(channelInfo);
    }

    /**
     * @brief For updating view components of siriusxm direct tune based on ChannelInfo.
     * @param channelInfo : ChannelInfo object.
     */
    private void updateChannelInfo(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_UPDATE_CHANNEL_INFO);
        if (channelInfo != null) {
            mSelectedChannelInfo = channelInfo;
            mCurrentChannelIndex = channelInfo.getChannelIndex();
            long channelNumber = channelInfo.getChannelNumber();
            mCurrentChannelNumber = String.valueOf(channelNumber);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_UPDATE_CHANNEL_INFO,
                    " Current channel index " + mCurrentChannelIndex
                            + " Current Channel number" + mCurrentChannelNumber);
            mSiriusxmDirectTuneView.onChannelAvailable(mCurrentChannelNumber);
            mSiriusxmDirectTuneView.updateTileView(channelNumber, mNowPlayChannelInfo != null
                    && channelNumber != MediaConstants.DIGIT_ZERO
                    && channelNumber == mNowPlayChannelInfo.getChannelNumber());

            // Handling channel logo.
            mSiriusxmDirectTuneView.handleChannelLogo(mSiriusxmDirectTuneModel
                    .getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO,
                            mSelectedChannelInfo.getChannelNumber()));

            // For updating metadata
            updateMetadata(mSiriusxmDirectTuneModel
                    .getMetaDataByChannelNumber(channelInfo.getChannelNumber()));

            // For handling contextual banner
            if (SiriusXmConstants.CHANNAL_NUMBER_ZERO_CASE != channelInfo.getChannelNumber()) {
                handleContextualBanner(channelInfo);
            } else {
                // Fully functional channel.
                mSiriusxmDirectTuneView.updateBannerView(MediaConstants.EMPTY_STRING,
                        true, false, false, false); // For displaying fully functional channel.
            }
        } else {
            mSiriusxmDirectTuneView.onChannelNotAvailable();
        }

        if (mIsFirstTimeClicked) {
            checkChannelNumber(mCurrentChannelNumber);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to check channel number and enable keypad
     * @param currentChannelNumber : Parameter to hold current channel number
     */
    private void checkChannelNumber(String currentChannelNumber) {
        if (currentChannelNumber.length() < MediaConstants.DIGIT_FOUR
                && !mCurrentChannelNumber.trim().isEmpty()) {
            List<Integer> enabledNumbers = mSiriusxmDirectTuneModel.predictiveKeypad(currentChannelNumber);
            if (MediaConstants.DIGIT_ZERO == Integer.parseInt(currentChannelNumber)) {
                enabledNumbers.remove(MediaConstants.DIGIT_ZERO);
                mSiriusxmDirectTuneView.disableNumberZero();
                mSiriusxmDirectTuneView.disableGoButton();
            }
            mSiriusxmDirectTuneView.enableNumbersInKeyBoard(enabledNumbers);
        } else if (currentChannelNumber.length() == MediaConstants.DIGIT_FOUR) {
            mSiriusxmDirectTuneView.resetKeyboard();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "CurrentChannelNumber is greater than Four");
        }
    }

    /**
     * @brief For updating meta data view components of siriusxm direct tune.
     * @param metadataInfo : MetaData object.
     */
    private void updateMetadata(MetaData metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null) {
            mSiriusxmDirectTuneView
                    .updateMetadataView(SiriusxmUtils.textWrapper(metadataInfo.getArtistName(),
                            SiriusXmConstants.SIRIUSXM_TRACK_NAME_CHAR_LIMIT),
                            SiriusxmUtils.textWrapper(metadataInfo.getTrackName(),
                                    SiriusXmConstants.SIRIUSXM_TRACK_NAME_CHAR_LIMIT));
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_UPDATE_META_DATA_INFO_NULL);
            mSiriusxmDirectTuneView
                    .updateMetadataView(MediaConstants.EMPTY_STRING, MediaConstants.EMPTY_STRING);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method for handling contextual banner in channel tile.
     */
    private void handleContextualBanner(ChannelInfo channelInfo) {
        String channelDetails = "Channel no" + channelInfo.getChannelNumber()
                + "Contextual Banner text" + channelInfo.getContextualBanner();
        TraceLog.log(Log.INFO, TAG, "Linear tuner contextual banner details" + channelDetails);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_CONTEXTUAL_BANNER, channelDetails);
        if (!mSiriusxmDirectTuneModel.getSignalState()) {
            // Channel is unavailable due to sat signal loss.
            mSiriusxmDirectTuneView
                    .updateSignalState(View.VISIBLE, mSiriusxmDirectTuneView
                                    .getResourceString(hmi.common.resources
                                            .R.string.media_siriusxm_contextual_banner_unavailable));
        } else {
            if (channelInfo.getChannelNumber() != CONST_ZERO) {
                mSiriusxmDirectTuneView.updateBannerView(channelInfo.getContextualBanner(),
                        channelInfo.isSubscribed(), channelInfo.isFreeToAir(), channelInfo.isUpSell(),
                        channelInfo.isMature());
            } else {
                mSiriusxmDirectTuneView.updateBannerView(MediaConstants.EMPTY_STRING,
                        true, false, false, false); // For displaying
                // fully functional channel for channel zero.
            }
        }
    }

    /**
     * @brief This method to stop listening metadata change in direct tune.
     */
    @Override
    public void stopDirectTuneLiveUpdate() {
        mSiriusxmDirectTuneModel.stopDirectTuneLiveUpdate();
    }

    /**
     * @brief Method for tune channel, if it is not currently playing.
     */
    private void tuneChannel() {
        if (mSelectedChannelInfo != null && mNowPlayChannelInfo != null) {
            if (mSelectedChannelInfo.getChannelNumber() == mNowPlayChannelInfo.getChannelNumber()) {
                mSiriusxmDirectTuneView.onCloseButtonClick();
                TraceLog.log(Log.INFO, TAG, "Continue Playing");
            } else {
                tune();
            }
        } else if (mSelectedChannelInfo != null) {
            tune();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_CONTEXTUAL_BANNER,
                    "Error null object reference");
        }
    }

    /**
     * @brief  This method is used to tune channel.
     */
    private void tune() {
        if (mSiriusxmDirectTuneModel.tuneChannel(mSelectedChannelInfo.getChannelNumber())
                == SiriusXmConstants.TUNE_SUCCESS) {
            mSiriusxmDirectTuneView.onCloseButtonClick();
            mSiriusxmDirectTuneModel.setFindLowestHighlightIndexStatus(true);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_CONTEXTUAL_BANNER, "Error Occurred on tuning");
        }
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    private int showSubscriptionModal() {
        return mSiriusxmDirectTuneModel.showSubscriptionModal();
    }

    /**
     * @brief  This method is used to show the upsell modal popup.
     * @return int : Status of the api call.
     */
    private int showUpsellModal() {
        return mSiriusxmDirectTuneModel.showUpsellModal();
    }

    /**
     * @brief Method to fetch now playing channel information.
     * @return ChannelInfo : Returns now play information.
     */
    @Override
    public ChannelInfo getNowPlayChannelInfo() {
        return mNowPlayChannelInfo;
    }

    /**
     * @brief  Method to fetch selected channel information.
     * @return long : Returns selected information.
     */
    @Override
    public long getSelectedChannelNumber() {
        long selectedChannel = MediaConstants.CONST_ZERO;
        if (mSelectedChannelInfo != null) {
            selectedChannel = mSelectedChannelInfo.getChannelNumber();
        }
        return selectedChannel;
    }

    /**
     * @brief  Method to fetch selected channel information.
     * @return ChannelInfo : Returns selected information.
     */
    @Override
    public ChannelInfo getSelectedChannelDetails() {
        return mSelectedChannelInfo;
    }

    /**
     * @brief Initialize the Handler.
     */
    @Override
    public void initHandler() {
        TraceLog.log(Log.INFO, TAG, "initHandler()");
        mTrackerHandler = new Handler();
    }

    /**
     * @brief Initialize the Runnable.
     *        Involvement in tracking IDLE STATE and once time elapsed,
     *        navigate back to Now Playing Screen.
     */
    @Override
    public void setUpRunnable() {
        TraceLog.log(Log.INFO, TAG, "setUpRunnable()");
        mTrackerRunnable = (() -> {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_DISMSS_DIALOG_SETUP_RUNNABLE);
            mSiriusxmDirectTuneView.dismissDirectTunePopup();
        });
    }

    /**
     * @brief Start the runnable for tracking IDLE time.
     */
    @Override
    public void startTrackingIdleState() {
        TraceLog.log(Log.INFO, TAG, "startTrackingIdleState()");
        if (mTrackerHandler != null && mTrackerRunnable != null) {
            mTrackerHandler.postDelayed(mTrackerRunnable, MediaConstants.POP_UP_TIME_OUT);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_DISMSS_DIALOG_SETUP_RUNNABLE,
                    "startTrackingIdleState() : Null object reference");
        }
    }

    /**
     * @brief Remove Runnable from Handler.
     */
    @Override
    public void stopTrackingIdleState() {
        TraceLog.log(Log.INFO, TAG, "stopTrackingIdleState()");
        if (mTrackerHandler != null && mTrackerRunnable != null) {
            mTrackerHandler.removeCallbacks(mTrackerRunnable);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_PRESENTER_DISMSS_DIALOG_SETUP_RUNNABLE,
                    "stopTrackingIdleState(): Null object reference.");
        }
    }

}