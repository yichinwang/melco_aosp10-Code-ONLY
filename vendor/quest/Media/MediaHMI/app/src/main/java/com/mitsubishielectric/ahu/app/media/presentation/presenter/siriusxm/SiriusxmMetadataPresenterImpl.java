/**
 * @file        SiriusxmMetadataPresenterImpl.java
 * @brief       This file contains the metadata presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.core.text.TextUtilsCompat;
import androidx.core.view.ViewCompat;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmMetadataModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmMetadataModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmMetadataView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;


/**
 * @brief Implementation of siriusxm metadata Presenter class.
 *        This class contain implementation for siriusxm meta Data presenter class.
 */
public class SiriusxmMetadataPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmMetadataPresenter {

    /**
     * Member variable to store channelAvailability.
     */
    protected boolean mChannelAvailability = true;

    /**
     * variable store object of ISiriusxmMetadataView.
     */
    private ISiriusxmMetadataView mSiriusxmMetadataView;

    /**
     * variable store object of ISiriusxmMetadataModel.
     */
    private ISiriusxmMetadataModel mSiriusxmMetadataModel;

    /**
     * Short integer to store currently playing channel type.
     */
    private int mChannelType = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store current channel number.
     */
    private long mCurrentChannelNumber = MediaConstants.ITEM_INVALID;

    /**
     * Member variable to store loading screen is shown or not.
     */
    private boolean mIsLoadingShowing;

    /**
     * Member variable to check availability of metadata.
     */
    private boolean mMetaDataAvailable;

    /**
     * Member variable to store the audio availability
     */
    private boolean mAudioAvailable = true;

    /**
     * Member variable to store the signal availability
     */
    private boolean mSignalAvailable = true;

    /**
     * Member variable to store the antenna availability
     */
    private boolean mAntennaAvailable = true;

    /**
     * Variable to store CountDownTimer.
     */
    private CountDownTimer mCountDownTimer;

    /**
     * Variable to store currently playing ChannelInfo object.
     */
    private ChannelInfo mCurrentChannelInfo;

    /**
     * Variable to store currently playing MetadataInfo object.
     */
    private MetadataInfo mCurrentMetaDataInfo;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store ArtistSongAlertInfo
     */
    private ArtistSongAlertInfo mArtistSongAlertInfo;

    /**
     * Variable to store prev VisitorLogo.
     */
    private String mPrevVisitorLogo = "";

    /**
     * Variable to store prev home logo.
     */
    private String mPrevHomeLogo = "";

    /**
     * Variable to store prev league logo.
     */
    private String mPrevLeagueLogo = "";

    /**
     * Variable to store channel data.
     */
    private ChannelData mChannelData;

    /**
     * Variable to store audio timout status.
     */
    private boolean mAudioTimeOut = false;

    /**
     * Variable to store is sports team tuning started or not.
     */
    private boolean mIsSportsTeamTuning;

    /**
     * Variable to store SatModuleError fault event status ("SAT Hardware Error").
     */
    private boolean mSatModuleError;

    /**
     * Variable to store background timer.
     */
    private CountDownTimer mBackGroundTimer;

    /**
     * Variable to store background timer running status.
     */
    private boolean mIsBgTimerRunning = false;

    /**
     * Variable to store the logo received status.
     */
    private boolean mIsLogoReceived = false;

    /**
     * Variable to store the view created status.
     */
    private boolean mIsViewCreated = true;

    /**
     * Variable to store the previous channel info.
     */
    private ChannelInfo mPrevChannelInfo;

    /**
     * Variable to store the channel tuned status.
     */
    private boolean mIsChannelTuned = false;


    /**
     * @brief SiriusxmMetadataPresenterImpl constructor.
     * @param siriusxmMetadataView : object of ISiriusxmMetadataView.
     */
    public SiriusxmMetadataPresenterImpl(ISiriusxmMetadataView siriusxmMetadataView) {
        mSiriusxmMetadataView = siriusxmMetadataView;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmMetadataModel = new SiriusxmMetadataModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mSiriusxmMetadataView, mSiriusxmMetadataModel);
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @return Uri: Image Uri of the specified channel.
     */
    @Override
    public Uri getImageUriString() {
        TraceLog.entryLog();
        Uri backgroundImageUri = null;
        if (mCurrentChannelInfo != null) {
            String categoryBackground = mCurrentChannelInfo.getCategoryBackground();
            if (!TextUtils.isEmpty(categoryBackground)) {
                backgroundImageUri = Uri.parse(categoryBackground);
            }
        } else if (mIsViewCreated && mPrevChannelInfo != null) {
            backgroundImageUri = getPrevChannelUri();
            mIsViewCreated = false;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BACKGROUND_IMAGE, "getImageUriString : Channel info is null");
            TraceLog.log(Log.INFO, TAG, "getImageUriString: mCurrentChannelInfo is null");
        }
        TraceLog.exitLog();
        return backgroundImageUri;
    }

    /**
     * @brief  Method to get current playing channel type.
     * @return int : Channel type - ie:sports or live.
     */
    @Override
    public int getCurrentChannelType() {
        return mChannelType;
    }

    /**
     * @brief Method to fetch channel information on view initialisation.
     */
    @Override
    public void onInitialiseView() {
        mLogUtility.info(SiriusxmHmiLogIds.INITIALISE_VIEW_ENTRY);
        // For tuning to previously played channel
        mCurrentChannelInfo = mSiriusxmMetadataModel.getCurrentChannelInfo();
        mCurrentMetaDataInfo = mSiriusxmMetadataModel.getCurrentMetadata();
        mPrevChannelInfo = mCurrentChannelInfo;
        if (mCurrentMetaDataInfo != null) {
            mMetaDataAvailable = true;
            TraceLog.log(Log.INFO, TAG, "mCurrentMetaDataInfo not null");
        }
        mSiriusxmMetadataModel.setPresetFallbackStatus(false);
        setFallBackState(mSiriusxmMetadataModel.getFallBackStatus());
        setChannelInfoContent(mCurrentChannelInfo);
        startTimer();
        if (mChannelType == SiriusxmConstants.ChannelType.LIVE) {
            mArtistSongAlertInfo = mSiriusxmMetadataModel.getCurrentArtistAndSongAlertDetails();
            if (mArtistSongAlertInfo != null) {
                mSiriusxmMetadataView.setArtistSongAlertInfo(mArtistSongAlertInfo);
                handleNotificationIcon();
            }
        } else if (mChannelType == SiriusxmConstants.ChannelType.SPORTS) {
            mSiriusxmMetadataView.setNotificationIcon(true);
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled channel type");
        }
        killBackGroundTimer();
        backGroundTimer();
        mSiriusxmMetadataView.setBackgroundImage();
        TraceLog.log(Log.INFO, TAG, "onInitialiseView");
    }

    /**
     * @brief Method to set the channel info content.
     * @param currentChannelInfo : Channel info details.
     */
    private void setChannelInfoContent(ChannelInfo currentChannelInfo) {
        if (currentChannelInfo != null) {
            mChannelType = currentChannelInfo.getChannelType();
            mCurrentChannelNumber = currentChannelInfo.getChannelNumber();
            mChannelAvailability = true;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_MCURRENTCHANNELINFO_NULL);

        }
    }

    /**
     * @brief Method to set the fallback state.
     * @param fallBackStatus : Array of integers.
     */
    private void setFallBackState(int[] fallBackStatus) {
        if (fallBackStatus != null && fallBackStatus.length >= MediaConstants.CONST_FOUR) {
            mAudioAvailable = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_ZERO]);
            mAudioTimeOut = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_ONE]);
            mSignalAvailable = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_TWO]);
            mAntennaAvailable = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_THREE]);
            mChannelAvailability = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_FOUR]);
            mSatModuleError = SiriusxmUtils.convertToBoolean(fallBackStatus[MediaConstants.CONST_FIVE]);
            TraceLog.log(Log.INFO, TAG, "setFallBackState Audio :" + mAudioAvailable + " TimeOut :"
                    + mAudioTimeOut + "Signal :" + mSignalAvailable + "Antenna :" + mAntennaAvailable
                    + " mChannelAvailability :" + mChannelAvailability + " SatModuleError: "
                    + mSatModuleError);
            mSiriusxmMetadataView.onNotifyAntennaStateEvent(mAntennaAvailable);
            mSiriusxmMetadataView.onNotifySignalStateChangeEvent(mSignalAvailable);
        } else {
            TraceLog.log(Log.INFO, TAG, "Fallback status is null");
        }
    }

    /**
     * @brief Method to handle the notification icon status based on alert status.
     */
    private void handleNotificationIcon() {
        TraceLog.entryLog();
        String signalStatus = "signal:antenna:" + mSignalAvailable + "::" + mAntennaAvailable;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_ON_NOTIFY_META_DATA_CHANGE, signalStatus);
        TraceLog.log(Log.INFO, TAG, "signal & antena" + signalStatus);
        if (mCurrentChannelInfo != null) {
            if (mChannelType == SiriusxmConstants.ChannelType.LIVE && mArtistSongAlertInfo != null) {
                boolean isSongAlertAvailable = mArtistSongAlertInfo.getSong().isAlertAvailable();
                boolean isArtistAlertAvailable = mArtistSongAlertInfo.getArtist().isAlertAvailable();
                String message = "Artist :" + isArtistAlertAvailable + "song :" + isSongAlertAvailable;
                mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_PRESENTER_HANDLE_NOTIFICATION, message);

                if ((isSongAlertAvailable || isArtistAlertAvailable) && mAntennaAvailable
                        && mSignalAvailable) {
                    mSiriusxmMetadataView.setNotificationIcon(true);
                } else {
                    mSiriusxmMetadataView.setNotificationIcon(false);
                }
            }
        } else {
            mSiriusxmMetadataView.setNotificationIcon(false);
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mCurrentChannelInfo is null for handle notification");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify siriusxm station change.
     * @param channelInfo : current station info.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        if (mCurrentChannelInfo != null && channelInfo != null) {
            TraceLog.log(Log.INFO, TAG, "previous channel info"
                    + mCurrentChannelInfo.getChannelNumber()
                    + "current channel info" + channelInfo.getChannelNumber());
            if (mCurrentChannelInfo.getChannelNumber() != channelInfo.getChannelNumber()) {
                mSiriusxmMetadataView.dismissSetSportsNotificationView();
                mSiriusxmMetadataView.dismissSetArtistNotificationView();
            } else {
                TraceLog.log(Log.INFO, TAG, "channel changed");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onNotifyChannelChange : channel info null");
        }
        mPrevChannelInfo = channelInfo;
        mCurrentChannelInfo = channelInfo;
        if (channelInfo != null) {
            mChannelAvailability = true;
            mSiriusxmMetadataModel.setCurrentChannelAvailability(mChannelAvailability);
            mChannelType = channelInfo.getChannelType();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onNotifyChannelChange : channel info null");
        }
        // For dismissing set notification screen.
        checkSubscriptionStatus();
        mSiriusxmMetadataView.onNotifyChannelChange(channelInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify siriusxm metadata.
     * @param metadataInfo : MetadataInfo object.
     */
    @Override
    public void onNotifyMetaDataChange(MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_ON_NOTIFY_META_DATA_CHANGE);
        mChannelAvailability = true;
        mArtistSongAlertInfo = mSiriusxmMetadataModel.getCurrentArtistAndSongAlertDetails();
        mSiriusxmMetadataView.setArtistSongAlertInfo(mArtistSongAlertInfo);
        if (mChannelType == SiriusxmConstants.ChannelType.LIVE) {
            if (mArtistSongAlertInfo != null) {
                handleNotificationIcon();
            }
        } else if (mChannelType == SiriusxmConstants.ChannelType.SPORTS) {
            mSiriusxmMetadataView.setNotificationIcon(true);
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled channel type");
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_PRESENTER_HANDLE_NOTIFICATION,
                "prev metadata info" + mCurrentMetaDataInfo
                + "current meta data info" + metadataInfo);
        dismissPopupOnMetadataChange(metadataInfo);
        mCurrentMetaDataInfo = metadataInfo;
        if (!isMetaDataContentEmpty(metadataInfo)) {
            TraceLog.log(Log.INFO, TAG, "isMetaDataContentEmpty is false");
            mMetaDataAvailable = true;
            handleMetadataAvailable();
        } else {
            TraceLog.log(Log.INFO, TAG, "isMetaDataContentEmpty is true");
            mMetaDataAvailable = false;
        }
        // For dismissing set notification screen.
        mSiriusxmMetadataView.onNotifyMetaDataChange(metadataInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss set notification popup on metadata change.
     * @param metadataInfo : MetadataInfo object.
     */
    private void dismissPopupOnMetadataChange(MetadataInfo metadataInfo) {
        if (mCurrentMetaDataInfo != null && metadataInfo != null) {
            if (mChannelType == SiriusxmConstants.ChannelType.LIVE) {
                if ((mCurrentMetaDataInfo.getArtistName() != null
                        && !(mCurrentMetaDataInfo.getArtistName().equals(metadataInfo.getArtistName())))
                        || (mCurrentMetaDataInfo.getTrackName() != null
                        && !(mCurrentMetaDataInfo.getTrackName().equals(metadataInfo.getTrackName())))) {
                    TraceLog.log(Log.INFO, TAG, "dismiss artist popup");
                    mSiriusxmMetadataView.dismissSetArtistNotificationView();
                }  else {
                    TraceLog.log(Log.INFO, TAG, "MetaDataInfo live channel condition not satisfied");
                }
            } else if (mChannelType == SiriusxmConstants.ChannelType.SPORTS) {
                if ((mCurrentMetaDataInfo.getHomeTeamName() != null
                        && !(mCurrentMetaDataInfo.getHomeTeamName().equals(metadataInfo.getHomeTeamName())))
                        || (mCurrentMetaDataInfo.getAwayTeamName() != null
                        && !(mCurrentMetaDataInfo.getAwayTeamName().equals(metadataInfo.getAwayTeamName())))) {
                    TraceLog.log(Log.INFO, TAG, "dismiss sports popup");
                    dismissSetSportsNotificationView(metadataInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "MetaDataInfo sports channel condition not satisfied");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid channel type");
            }
        }
    }

    /**
     * @brief Method to dismiss set sports notification view.
     * @param metadataInfo : MetadataInfo object.
     */
    private void dismissSetSportsNotificationView(MetadataInfo metadataInfo) {
        if (mCurrentMetaDataInfo != null && metadataInfo != null) {
            if (mCurrentMetaDataInfo.getHomeLeagueId() != metadataInfo.getHomeLeagueId()
                    || mCurrentMetaDataInfo.getAwayLeagueId() != metadataInfo.getAwayLeagueId()
                    || mCurrentMetaDataInfo.getHomeTeamId() != metadataInfo.getHomeTeamId()
                    || mCurrentMetaDataInfo.getAwayTeamId() != metadataInfo.getAwayTeamId()) {
                mSiriusxmMetadataView.dismissSetSportsNotificationView();
            } else {
                TraceLog.log(Log.INFO, TAG, "metadata changed");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "dismissSetSportsNotificationView : channel info null");
        }
    }

    /**
     * @brief Method to get CurrentMetaData.
     */
    @Override
    public MetadataInfo getCurrentMetaData() {
        TraceLog.entryLog();
        if (mCurrentMetaDataInfo == null) {
            mCurrentMetaDataInfo = mSiriusxmMetadataModel.getCurrentMetadata();
            if (mCurrentMetaDataInfo != null) {
                mMetaDataAvailable = true;
            }
        } else {
            mMetaDataAvailable = true;
        }
        TraceLog.exitLog();
        return  mCurrentMetaDataInfo;
    }

    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.entryLog();
        if (mCurrentChannelInfo == null) {
            mCurrentChannelInfo = mSiriusxmMetadataModel.getCurrentChannelInfo();
        }
        TraceLog.exitLog();
        return  mCurrentChannelInfo;
    }

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Boolean availability true or false.
     * @param audioTimeOut : Boolean to set the timeout.
     */
    @Override
    public void onNotifyAudioAvailable(boolean availability, boolean audioTimeOut) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyAudioAvailable:"
                + availability);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_AUDIO_AVAILABILITY, availability);
        mAudioAvailable = availability;
        mSiriusxmMetadataView.onNotifyAudioAvailable(mAudioAvailable);
        mAudioTimeOut = audioTimeOut;
        handleAudioFallback();
    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    public void onNotifySignalStateChangeEvent(boolean availability) {
        mSignalAvailable = availability;
        mSiriusxmMetadataView.onNotifySignalStateChangeEvent(availability);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_SIGNAL_AVAILABILITY, availability);
        handleAudioFallback();
        handleNotificationIcon();
    }

    /**
     * @brief This method is called to get signal state.
     * @return : Signal state.
     */
    @Override
    public boolean getSignalState() {
        return mSiriusxmMetadataModel.getSignalState();
    }

    /**
     * @brief Method to check the subscription status of the user.
     */
    @Override
    public void checkSubscriptionStatus() {
        int status = mSiriusxmMetadataModel.getSubscriptionStatus();
        int serviceStatus = mSiriusxmMetadataModel.getServiceState();
        String subStatus = "sub: " + status + "servicestatus" + serviceStatus;
        TraceLog.log(Log.INFO, TAG, "sxm user subscription status : "
                + subStatus);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_PRESENTER_SUBSCRIPTION, subStatus);
        if (mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (serviceStatus == SiriusxmConstants.ServiceState.READY
                    && status == SiriusxmConstants.SubscriptionStatus.NOT_SUBSCRIBED) {
                mSiriusxmMetadataView.showSubscribeButton();
            } else {
                mSiriusxmMetadataView.hideSubscribeButton();
            }
        } else {
            if (!mIsLoadingShowing) {
                if (serviceStatus == SiriusxmConstants.ServiceState.READY
                        && status == SiriusxmConstants.SubscriptionStatus.SUBSCRIBED) {
                    mSiriusxmMetadataView.enableRelatedButton(true);
                } else {
                    mSiriusxmMetadataView.enableRelatedButton(false);
                }
            } else {
                mSiriusxmMetadataView.enableRelatedButton(false);
            }
        }
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return mSiriusxmMetadataModel.showSubscriptionModal();
    }


    /**
     * @brief This method will notify tune request event.
     * @param status : The status success or failure.
     */
    @Override
    public void onNotifyTuneRequestEvent(int status) {
        TraceLog.entryLog();
        mCurrentChannelInfo = null;
        mCurrentMetaDataInfo = null;
        mMetaDataAvailable = false;
        mPrevLeagueLogo = "";
        mPrevHomeLogo = "";
        mPrevVisitorLogo = "";
        mSiriusxmMetadataModel.setNowPlayUpdateReceiveFlag(true);
        mSiriusxmMetadataModel.setPresetFallbackStatus(false);
        // Fix for CACAQ-20359
        if (!mIsSportsTeamTuning) {
            mSiriusxmMetadataView.setSportsLayoutVisibility(View.GONE);
            mSiriusxmMetadataView.setLiveLayoutVisibility(View.VISIBLE);
            mSiriusxmMetadataView.setChannelLogo(null, MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveChannelNameText(MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveChannelNumberText(MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveArtistNameText(MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveTrackNameText(MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveChannelNumberNameText(MediaConstants.EMPTY_STRING,
                    MediaConstants.EMPTY_STRING);
            startTimer();
        } else {
            TraceLog.log(Log.INFO, TAG, "Tuning from sports pxp team icon click");
        }
        mIsSportsTeamTuning = false;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get siriusxm current channel artist and song alert information.
     * @return ArtistSongAlertInfo : Object of ArtistSongAlertInfo class.
     */
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() {
        return  mSiriusxmMetadataModel.getCurrentArtistAndSongAlertDetails();
    }

    /**
     * @brief  Method to get siriusxm current channel sports alert information.
     * @return int : status of get current sports alert details.
     */
    public int getCurrentSportsAlertDetails() {
        return  mSiriusxmMetadataModel.getCurrentSportsAlertDetails();
    }

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    @Override
    public void onNotifyAntennaStateChangeEvent(boolean isAntennaAvailable) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyAntennaStateChangeEvent:"
                + isAntennaAvailable);
        mAntennaAvailable = isAntennaAvailable;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_ANTENNA_AVAILABILITY, isAntennaAvailable);
        mSiriusxmMetadataView.onNotifyAntennaStateEvent(isAntennaAvailable);
        handleAudioFallback();
        handleNotificationIcon();
    }

    /**
     * @brief This method is to tune a sports team.
     * @param type : Team type ie:- home or away.
     */
    @Override
    public void sportsTeamTuner(int type) {
        mIsSportsTeamTuning = false;
        if (mChannelType == SiriusxmConstants.ChannelType.SPORTS && mCurrentMetaDataInfo != null) {
            if (mCurrentMetaDataInfo.getAudioFeedStatus() != SiriusxmConstants.AudioFeed.HOME
                    && type == SiriusxmConstants.AudioFeed.HOME) {
                long channelNumber = mCurrentMetaDataInfo.getHomeAudioFeedChannel();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "getHomeAudioFeedChannel:"
                        + channelNumber);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_HOME_CHANNEL,
                        (int) channelNumber);
                if (mSiriusxmMetadataModel.tuneChannel(channelNumber)
                        == SiriusXmConstants.TUNE_SUCCESS) {
                    mIsSportsTeamTuning = true;
                }
            } else if (mCurrentMetaDataInfo.getAudioFeedStatus() != SiriusxmConstants.AudioFeed.AWAY
                    && type == SiriusxmConstants.AudioFeed.AWAY) {
                long channelNumber = mCurrentMetaDataInfo.getAwayAudioFeedChannel();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "getAwayAudioFeedChannel:"
                        + channelNumber);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_AWAY_CHANNEL,
                        (int) channelNumber);
                if (mSiriusxmMetadataModel.tuneChannel(channelNumber)
                        == SiriusXmConstants.TUNE_SUCCESS) {
                    mIsSportsTeamTuning = true;
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Team Type other than Home and Away");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "teamTuner: Channel is not sports type || mCurrentMetaDataInfo is null");
        }
    }

    /**
     * @brief This method is called to start timer.
     */
    @Override
    public void startTimer() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_TIMER_ENTRY);

        // set a new Timer
        killTimer();
        if (mAntennaAvailable && mSignalAvailable && mAudioAvailable
                && mCurrentChannelInfo == null && mCurrentMetaDataInfo == null) {
            mSiriusxmMetadataView.enableRelatedButton(false);
            mSiriusxmMetadataView.enableOrDisablePlayControl(false);
            mSiriusxmMetadataView.hideAlbumArt();
            mChannelData = null;
            mChannelData = mSiriusxmMetadataModel.getLoadingStateInfo();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TIMER_SET_LOADING_STATE);
            if (mChannelData != null) {
                setChannelContent(mChannelData);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_LOADING_STATE_INFO_NULL);

            }
            if (!mSatModuleError) {
                countDownTimer();  // Sonarqube Bugfix
            } else {
                TraceLog.log(Log.INFO, TAG, "Fault event active");
            }
        } else {
            handleAudioFallback();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for countdown timer.
     */
    private void countDownTimer() {
        mCountDownTimer = new CountDownTimer(SiriusXmConstants
                .SIRIUSXM_TIMER_MAX, SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {

            /**
             * @brief Method to update metadata when timer is running.
             * @param millisUntilFinished : time in milli seconds.
             */
            @Override
            public void onTick(long millisUntilFinished) {
                setChannelContent();
                if (millisUntilFinished < SiriusXmConstants.SIRIUSXM_TIMER_DELAY) {
                    mSiriusxmMetadataView.setSportsLayoutVisibility(View.GONE);
                    mSiriusxmMetadataView.setLiveLayoutVisibility(View.VISIBLE);
                    mSiriusxmMetadataView.setLiveArtistNameText(SiriusxmUtils
                            .textWrapper(mSiriusxmMetadataView.getStringResource(
                                    hmi.common.resources.R.string.media_siriusxm_loading),
                                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_PRESENTER_COUNT_TIMER, mMetaDataAvailable);
                    mSiriusxmMetadataView.enableRelatedButton(false);
                    mSiriusxmMetadataView.updateReplayButton(false);
                    mSiriusxmMetadataView.setNotificationIcon(false);
                    mSiriusxmMetadataView.setLiveTrackNameText(MediaConstants.EMPTY_STRING);
                    if (!mMetaDataAvailable && !mAudioAvailable) {
                        mIsLoadingShowing = true;
                    }
                }
                if (mCurrentChannelInfo != null && mCurrentMetaDataInfo != null) {
                    handleMetadataAvailable();
                }

            }

            /**
             * @brief Method to update metadata when timer stops.
             */
            @Override
            public void onFinish() {
                mIsLoadingShowing = false;
                mCurrentMetaDataInfo = mSiriusxmMetadataModel.getCurrentMetadata();
                if (mCurrentMetaDataInfo != null) {
                    mMetaDataAvailable = true;
                }
                handleMetadataAvailable();
            }
        }.start();
    }

    /**
     * @brief Method to set the channel content and other info.
     */
    private void setChannelContent() {
        if (mChannelData == null) {
            mChannelData = mSiriusxmMetadataModel.getLoadingStateInfo();
            if (mChannelData != null) {
                setChannelContent(mChannelData);
            } else {
                TraceLog.log(Log.INFO, TAG, "onTick : channeldata is not null");
            }
        }
        if (mCurrentChannelInfo == null) {
            mCurrentChannelInfo = mSiriusxmMetadataModel.getCurrentChannelInfo();
            setChannelInfoContent(mCurrentChannelInfo);
        }

        if (mCurrentMetaDataInfo == null) {
            mCurrentMetaDataInfo = mSiriusxmMetadataModel.getCurrentMetadata();
            if (mCurrentMetaDataInfo != null) {
                mMetaDataAvailable = true;
                TraceLog.log(Log.INFO, TAG, "mCurrentMetaDataInfo not null");
            }
        }
    }

    /**
     * @brief Method to set the channel content while loading,
     * @param channelData : Class which contains name and number of channel.
     */
    private void setChannelContent(ChannelData channelData) {
        long channelNumber = channelData.getChannelNumber();
        String channelName = channelData.getChannelName();
        String channelLogoString = channelData.getChannelLogo();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LOADING_STATE_CHANNEL_NAME, channelName);
        mSiriusxmMetadataModel.setCurrentChannelNumber(channelNumber);
        TraceLog.log(Log.INFO, TAG, "Currently tuned channel number is : " + channelNumber
                + " and channel name is : " + channelName + " and album art is : " + channelLogoString);
        String formatedChText = MediaConstants.EMPTY_STRING;

        if (channelNumber != MediaConstants.ITEM_INVALID) {
            formatedChText = String.valueOf(channelNumber).trim();
        }
        TraceLog.log(Log.INFO, TAG, "channel Number: " + formatedChText);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO, formatedChText);
        if (mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            TraceLog.log(Log.INFO, TAG, "setLiveChannelNumberNameText :seven inch");
            mSiriusxmMetadataView.setLiveChannelNumberNameText(channelName,
                    SiriusXmConstants.INVALID_STRING_WHITE_SPACE + formatedChText);
        } else {
            mSiriusxmMetadataView.setLiveChannelNumberText(formatedChText);
            if (channelNumber != MediaConstants.ITEM_INVALID && channelName != null) {
                mSiriusxmMetadataView.setLiveChannelNameText(MediaConstants.HYPHEN_STRING_SPACE
                            .concat(channelName.trim()));
            } else if (channelName != null) {
                mSiriusxmMetadataView.setLiveChannelNameText(channelName.trim());
            } else {
                mSiriusxmMetadataView.setLiveChannelNameText(MediaConstants.EMPTY_STRING);

                mLogUtility.info(SiriusxmHmiLogIds
                                .SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO_CHANNELNAME_NUMBER_EMPTY,
                        "setChannelContent");
            }
            if (channelLogoString != null) {
                mSiriusxmMetadataView.setChannelLogo(Uri.parse(channelLogoString), channelData.getShortName());
            } else {
                mSiriusxmMetadataView.setChannelLogo(null, channelData.getChannelName());
            }
        }

    }

    /**
     * @brief Method to update view for music channel view.
     * @param channelInfo : Channel information.
     */
    private void updateLiveChannelInfo(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        mSiriusxmMetadataView.setSportsLayoutVisibility(View.GONE);
        mSiriusxmMetadataView.setLiveLayoutVisibility(View.VISIBLE);
        String formatedChText = MediaConstants.EMPTY_STRING;
        if (channelInfo != null) {
            mCurrentChannelNumber = channelInfo.getChannelNumber();
            String liveChannelName = channelInfo.getDisplayChannelName();
            if (mCurrentChannelNumber != MediaConstants.ITEM_INVALID) {
                formatedChText = String.valueOf(mCurrentChannelNumber).trim();
            }
            TraceLog.log(Log.INFO, TAG, "currentChNumber " + mCurrentChannelNumber
                    + "formatted channel Number: " + formatedChText);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO, formatedChText);
            if (mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                mSiriusxmMetadataView.setLiveChannelNumberNameText(liveChannelName,
                        SiriusXmConstants.INVALID_STRING_WHITE_SPACE + formatedChText);
            } else {
                if (mCurrentChannelNumber != MediaConstants.ITEM_INVALID) {
                    mSiriusxmMetadataView.setLiveChannelNumberText(formatedChText);
                    if (liveChannelName != null) {
                        mSiriusxmMetadataView.setLiveChannelNameText(MediaConstants.HYPHEN_STRING_SPACE
                                .concat(liveChannelName.trim()));
                    }
                } else if (liveChannelName != null) {
                    mSiriusxmMetadataView.setLiveChannelNameText(liveChannelName.trim());
                } else {
                    mSiriusxmMetadataView.setLiveChannelNameText(MediaConstants.EMPTY_STRING);

                    mLogUtility.info(SiriusxmHmiLogIds
                            .SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO_CHANNELNAME_NUMBER_EMPTY,
                            "updateLiveChannelInfo");
                }
                mSiriusxmMetadataView.setChannelLogo(Uri.parse(channelInfo.getChannelLogoUri()),
                        channelInfo.getShortName());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update siriusxm sports pxp channel view.
     * @param channelInfo : Object of ChannelInfo class.
     */
    private void updateSportsChannelInfo(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        if (channelInfo != null) {
            mSiriusxmMetadataView.setLiveLayoutVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsLayoutVisibility(View.VISIBLE);
            mCurrentChannelNumber = channelInfo.getChannelNumber();
            String formatedChText = MediaConstants.EMPTY_STRING;
            if (mCurrentChannelNumber != MediaConstants.ITEM_INVALID) {
                formatedChText = (String.valueOf(mCurrentChannelNumber).trim());
            }
            TraceLog.log(Log.INFO, TAG, "sports display frequency " + mCurrentChannelNumber);
            String channelName = channelInfo.getDisplayChannelName();
            if (mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                mSiriusxmMetadataView.setSportsChannelNameNumberText(formatedChText, channelName);
            } else {
                mSiriusxmMetadataView.setSportsChannelNumberText(formatedChText);
                if (mCurrentChannelNumber != MediaConstants.ITEM_INVALID) {
                    if (!TextUtils.isEmpty(channelName)) {
                        mSiriusxmMetadataView.setSportsChannelNameText("- ".concat(channelName.trim()));
                    }
                } else if (!TextUtils.isEmpty(channelName)) {
                    mSiriusxmMetadataView.setSportsChannelNameText(channelName.trim());
                } else {
                    mSiriusxmMetadataView.setSportsChannelNameText(MediaConstants.EMPTY_STRING);

                    mLogUtility.info(SiriusxmHmiLogIds
                            .SXM_META_DATA_PRESENTER_UPDATE_SPORTS_CHANNEL_INFO_CHANNELNAME_NUMBER_EMPTY);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view with live meta data information.
     * @param metadataInfo : Meta data information.
     */
    private void updateLiveMetadata(MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null) {
            String mArtistName = metadataInfo.getArtistName();
            String trackName = metadataInfo.getTrackName();
            TraceLog.log(Log.INFO, TAG, "updateLiveMetadata artist and track "
                    + metadataInfo.getArtistName() + "::" + metadataInfo.getTrackName());
            if (mCurrentChannelInfo != null) {
                if (TextUtils.isEmpty(mArtistName) && TextUtils.isEmpty(trackName)) {
                    mSiriusxmMetadataView.setLiveArtistNameText(SiriusxmUtils
                            .textWrapper(mCurrentChannelInfo.getDisplayChannelName().trim(),
                                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
                    mSiriusxmMetadataView.setLiveTrackNameText(MediaConstants.EMPTY_STRING);
                    mSiriusxmMetadataView.updateAlbumArt(null);
                    TraceLog.log(Log.INFO, TAG, "ArtistInfo: " + metadataInfo.getArtistName());
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_UPDATE_METADATA_ARTIST_NAME,
                            metadataInfo.getArtistName());
                } else {
                    if (!TextUtils.isEmpty(mArtistName)) {
                        mSiriusxmMetadataView.setLiveArtistNameText(SiriusxmUtils
                                .textWrapper(metadataInfo.getArtistName(),
                                        SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
                    } else {
                        mSiriusxmMetadataView.setLiveArtistNameText(SiriusxmUtils
                                .textWrapper(mCurrentChannelInfo.getDisplayChannelName().trim(),
                                        SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
                    }
                    mSiriusxmMetadataView.setLiveTrackNameText(SiriusxmUtils
                            .textWrapper(metadataInfo.getTrackName(), SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT));
                }
            }
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_UPDATE_METADATA_META_DATA_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for sports channel meta data information.
     * @param metadataInfo : Meta data information.
     */
    private void updateSportsMetadata(MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null) {
            if (isSportsMetaDataContentEmpty(metadataInfo)) {
                // For displaying live layout is no sports data available
                updateLiveChannelInfo(mCurrentChannelInfo);
                updateLiveMetadata(metadataInfo);
            } else {
                // For setting the game score.
                setGameScore(metadataInfo);
                // For setting the game time.
                setGameTime(metadataInfo);
                if (metadataInfo.getVisitorLogo() != null && !mPrevVisitorLogo.equals(metadataInfo.getVisitorLogo())) {
                    mPrevVisitorLogo = metadataInfo.getVisitorLogo();
                    mSiriusxmMetadataView
                            .setVisitorTeamLogo(Uri.parse(metadataInfo.getVisitorLogo()));
                }
                if (metadataInfo.getHomeLogo() != null && !mPrevHomeLogo.equals(metadataInfo.getHomeLogo())) {
                    mSiriusxmMetadataView
                            .setHomeTeamLogo(Uri.parse(metadataInfo.getHomeLogo()));
                    mPrevHomeLogo = metadataInfo.getHomeLogo();
                }
                mSiriusxmMetadataView.setHomeVisitorAbbrev(metadataInfo.getHomeTeamAbvn(),
                        metadataInfo.getAwayTeamAbvn());
                setAudioFeedIndicator(metadataInfo.getAudioFeedStatus());

                setPossessionStatusIndicator(metadataInfo.getPossessionStatus());

                setTopBottomIndicator(metadataInfo.getTopBottomStatus());
                //To set league logo for 8.4 inch screen.
                setLeagueLogo(metadataInfo);
            }
        } else {

            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_META_DATA_PRESENTER_UPDATE_SPORTS_METADATA_META_DATA_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set game score.
     * @param metadataInfo : Meta data information.
     */
    private void setGameScore(MetadataInfo metadataInfo) {
        int visitorScore = Integer.parseUnsignedInt(metadataInfo.getGameVisitorScore());
        int homeScore = Integer.parseUnsignedInt(metadataInfo.getGameVisitorScore());
        if (!TextUtils.isEmpty(metadataInfo.getGameVisitorScore()) && !TextUtils.isEmpty(
                metadataInfo.getGameHomeScore()) && visitorScore != MediaConstants
                .INVALID_POSITION && homeScore != MediaConstants.INVALID_POSITION) {
            if (TextUtilsCompat.getLayoutDirectionFromLocale(Locale.getDefault())
                    == ViewCompat.LAYOUT_DIRECTION_RTL) {
                String score = (metadataInfo.getGameHomeScore().trim() + MediaConstants
                        .HYPHEN_STRING + metadataInfo.getGameVisitorScore().trim());
                mSiriusxmMetadataView.setSportsScoreText(score);
                TraceLog.log(Log.INFO, TAG, "GameScore: Arabic " + score);
            } else {
                String score = (metadataInfo.getGameVisitorScore().trim() + MediaConstants
                        .HYPHEN_STRING + metadataInfo.getGameHomeScore().trim());
                mSiriusxmMetadataView.setSportsScoreText(score);
                TraceLog.log(Log.INFO, TAG, "GameScore: " + score);
            }
        } else {
            // PDT Line 1
            mSiriusxmMetadataView.setSportsScoreText(metadataInfo.getArtistName().trim());
        }
    }

    /**
     * @brief Method to set league logo.
     * @param metadataInfo : Meta data information.
     */
    private void setLeagueLogo(MetadataInfo metadataInfo) {
        int audioFeedStatus = metadataInfo.getAudioFeedStatus();
        TraceLog.log(Log.INFO, TAG, "AudioFeedStatus: " + audioFeedStatus);
        if (audioFeedStatus == SiriusxmConstants.AudioFeed.NATIONAL) {
            mSiriusxmMetadataView.setLeagueLogo(Uri.parse(mCurrentChannelInfo.getChannelLogoUri()),
                    mCurrentChannelInfo.getDisplayChannelName());
        } else {
            if (metadataInfo.getLeagueLogo() != null && !mPrevLeagueLogo.equals(metadataInfo.getLeagueLogo())) {
                mPrevLeagueLogo = metadataInfo.getLeagueLogo();
                mSiriusxmMetadataView.setLeagueLogo(Uri.parse(metadataInfo.getLeagueLogo()),
                        mCurrentChannelInfo.getDisplayChannelName());
            }
        }

    }

    /**
     * @brief Method to set game time.
     * @param metadataInfo : Meta data information.
     */
    private void setGameTime(MetadataInfo metadataInfo) {
        String gameTime = metadataInfo.getGameTime();
        if (!TextUtils.isEmpty(gameTime)) {
            mSiriusxmMetadataView.setSportsGameTimeText(gameTime.trim());
        } else {
            // PDT Line 2
            mSiriusxmMetadataView.setSportsGameTimeText(metadataInfo.getTrackName().trim());
        }
    }

    /**
     * @brief Method to set currently playing team audio feed indicator in sports pxp.
     * @param audioFeed : Audio feed indicator value.
     */
    private void setAudioFeedIndicator(int audioFeed) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_SET_AUDIO_FEED_INDICATOR, audioFeed);
        if (audioFeed == SiriusxmConstants.AudioFeed.AWAY) {
            mSiriusxmMetadataView.setSportsHomeFeedIconVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsVisitFeedIconVisibility(View.VISIBLE);
        } else if (audioFeed == SiriusxmConstants.AudioFeed.HOME) {
            mSiriusxmMetadataView.setSportsVisitFeedIconVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsHomeFeedIconVisibility(View.VISIBLE);
        } else {
            mSiriusxmMetadataView.setSportsHomeFeedIconVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsVisitFeedIconVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check the game info is null for Sports team.
     * @param  metadataInfo : Object of MetadataInfo.
     * @return boolean : Status of the sports game data.
     */
    private boolean isSportsMetaDataContentEmpty(MetadataInfo metadataInfo) {
        boolean status = false;
        if (TextUtils.isEmpty(metadataInfo.getGameHomeScore()) && TextUtils.isEmpty(metadataInfo
                .getGameVisitorScore()) && TextUtils.isEmpty(metadataInfo.getGameTime())
                && TextUtils.isEmpty(metadataInfo.getHomeLogo()) && TextUtils.isEmpty(metadataInfo
                .getVisitorLogo()) && TextUtils.isEmpty(metadataInfo.getAwayTeamAbvn()) && TextUtils
                .isEmpty(metadataInfo.getHomeTeamAbvn())) {
            status = true;
            TraceLog.log(Log.INFO, TAG, "Sports game data is empty");
        }
        return status;
    }

    /**
     * @brief  Method to check the metadata content is null or not.
     * @param  metadataInfo : Object of MetadataInfo.
     * @return boolean : Status of the metadata content.
     */
    private boolean isMetaDataContentEmpty(MetadataInfo metadataInfo) {
        return metadataInfo == null || (TextUtils.isEmpty(metadataInfo.getArtistName())
                && TextUtils.isEmpty(metadataInfo.getTrackName()));
    }

    /**
     * @brief Method to set current ball possession indicator in sports pxp.
     * @param possessionStatus : Possession status indicator value.
     */
    private void setPossessionStatusIndicator(int possessionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_SET_POSSESION_STATUS_INDICATOR, possessionStatus);
        if (possessionStatus == SiriusxmConstants.BallPossession.AWAY) {
            mSiriusxmMetadataView.setSportsHomePosnVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsVisitorPosnVisibility(View.VISIBLE);
        } else if (possessionStatus == SiriusxmConstants.BallPossession.HOME) {
            mSiriusxmMetadataView.setSportsVisitorPosnVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsHomePosnVisibility(View.VISIBLE);
        } else {
            mSiriusxmMetadataView.setSportsHomePosnVisibility(View.GONE);
            mSiriusxmMetadataView.setSportsVisitorPosnVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MLB top/down indicator in sports pxp.
     * @param topBottomStatus : Top/down status indicator value.
     */
    private void setTopBottomIndicator(int topBottomStatus) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_SET_TOP_BOTTOM_INDICATOR, topBottomStatus);
        TraceLog.log(Log.INFO, TAG, "setTopBottomIndicator" + topBottomStatus);
        if (topBottomStatus == SiriusxmConstants.TopBottom.TOP) {
            mSiriusxmMetadataView.setSportsTopBotIconVisibility(View.VISIBLE);
            mSiriusxmMetadataView.setSportsTopBotIconRotation(SiriusXmConstants.SXM_ROTATE_180);
        } else if (topBottomStatus == SiriusxmConstants.TopBottom.BOTTOM) {
            mSiriusxmMetadataView.setSportsTopBotIconVisibility(View.VISIBLE);
            mSiriusxmMetadataView.setSportsTopBotIconRotation(SiriusXmConstants.SXM_ROTATE_ZERO);
        } else {
            mSiriusxmMetadataView.setSportsTopBotIconVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle metadata available condition.
     */
    private void handleMetadataAvailable() {
        TraceLog.entryLog();
        String metadataStatus = "Metadata availability : "
                + mMetaDataAvailable + " Loading status : " + mIsLoadingShowing + "mAudio : "
                + mAudioAvailable + " channelAvail : " + mChannelAvailability + "Type : "  + mChannelType;
        TraceLog.log(Log.INFO, TAG, metadataStatus + "mCurrentchannelInfo "
                + mCurrentChannelInfo + "mCurrentmetadata " + mCurrentMetaDataInfo);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_METADATA_VARIABLE_STATUS, metadataStatus);
        mSiriusxmMetadataModel.setCurrentChannelAvailability(mChannelAvailability);
        if (!mIsLoadingShowing && mMetaDataAvailable && mAudioAvailable
                && mCurrentChannelInfo != null && mChannelAvailability && mCurrentMetaDataInfo != null) {
            mSiriusxmMetadataView.enablePlayHeadControls();
            // Handle album art.
            mSiriusxmMetadataView.setFallbackStatus(false);
            mSiriusxmMetadataModel.setPresetFallbackStatus(false);
            String albumArtImageUri = mCurrentMetaDataInfo.getAlbumArt();
            Uri uri = null;
            killTimer();
            if (!TextUtils.isEmpty(albumArtImageUri)) {
                uri = Uri.parse(albumArtImageUri);
            }
            // Updating metadata layout and data according to channel type
            if (mChannelType == SiriusxmConstants.ChannelType.LIVE) {
                updateLiveChannelInfo(mCurrentChannelInfo);
                // For updating album art if it is a live channel.
                mSiriusxmMetadataView.updateAlbumArt(uri);
                updateLiveMetadata(mCurrentMetaDataInfo);
            } else if (mChannelType == SiriusxmConstants.ChannelType.SPORTS) {
                // For setting the now playing background image.
                updateSportsChannelInfo(mCurrentChannelInfo);
                updateSportsMetadata(mCurrentMetaDataInfo);
                mSiriusxmMetadataModel.setHomeTeamChannel(mCurrentMetaDataInfo.getHomeAudioFeedChannel());
                mSiriusxmMetadataModel.setAwayTeamChannel(mCurrentMetaDataInfo.getAwayAudioFeedChannel());
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mChannelType other than Live and Sports");
            }

            mIsLoadingShowing = false;
            checkSubscriptionStatus();
            mSiriusxmMetadataView.enableOrDisablePlayControl(true);
            mSiriusxmMetadataView.updateReplayButton(true);
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_HANDLE_METADATA_FALL_BACK_METADATA_NOTAVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check for audio fallback.
     */
    private void handleAudioFallback() {
        TraceLog.entryLog();
        String fallbackStatus = " AudioAvailable : " + mAudioAvailable + " audioTimeOut "
                + mAudioTimeOut + " AntennaAvailable : " + mAntennaAvailable
                + "mChannelAvailability : " + mChannelAvailability + "mSignal :" + mSignalAvailable;
        TraceLog.log(Log.INFO, TAG, fallbackStatus);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_AUDIO_FALLBACK_STATUS, fallbackStatus);
        if (mAudioAvailable && mMetaDataAvailable) {
            handleMetadataAvailable();
            mSiriusxmMetadataModel.setPresetFallbackStatus(false);
        } else if (!mAudioAvailable && !mAudioTimeOut && !mAntennaAvailable) {
            // SAT Antenna Error displayed - CACDF-90103 - PDT line2 removed.
            showErrorFallback(SiriusxmUtils.textWrapper(
                    mSiriusxmMetadataView.getStringResource(
                            hmi.common.resources.R.string.media_siriusxm_check_antenna),
                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT), "");
            // For disabling related button
            mSiriusxmMetadataView.enableRelatedButton(false);
            mSiriusxmMetadataView.setNotificationIcon(false);
        } else if (!mAudioAvailable && !mAudioTimeOut && !mSignalAvailable) {
            handleSignalLoss();
            // For disabling related button
            mSiriusxmMetadataModel.setPresetFallbackStatus(true);
            mSiriusxmMetadataView.enableRelatedButton(false);
            mSiriusxmMetadataView.setNotificationIcon(false);
        } else if (!mChannelAvailability) {
            // Channel Not Available is shown
            channelNotAvailableFallback();
            // For disabling related button
            mSiriusxmMetadataView.enableRelatedButton(false);
            mSiriusxmMetadataView.setNotificationIcon(false);
        } else if (!mAudioAvailable && mAudioTimeOut) {
            // Showing error fallback in unexpected audio loss.
            mSiriusxmMetadataModel.setPresetFallbackStatus(true);
            showErrorFallback(SiriusxmUtils.textWrapper(
                    mSiriusxmMetadataView
                            .getStringResource(hmi.common.resources
                                    .R.string.media_siriusxm_audio_fallback_something_went_wrong),
                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT), SiriusxmUtils.textWrapper(
                    mSiriusxmMetadataView.getStringResource(hmi.common.resources
                            .R.string.media_siriusxm_audio_fallback_please_retry_shortly), SiriusXmConstants
                            .MAX_NOWPLAY_CHARACTER_LIMIT));
            // For disabling related button
            mSiriusxmMetadataModel.setPresetFallbackStatus(true);
            mSiriusxmMetadataView.enableRelatedButton(false);
            mSiriusxmMetadataView.setNotificationIcon(false);
        } else {
            // For showing loading while no fallback occurred and sound is available.
            mSiriusxmMetadataView.setLiveArtistNameText(MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.setLiveTrackNameText(MediaConstants.EMPTY_STRING);
            killTimer();
            countDownTimer();
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleAudioFallback : Audio Fallback Error");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle signal loss.
     */
    private void handleSignalLoss() {
        if (mSiriusxmMetadataModel.getStartUpStatus()) {
            // Showing error fallback in signal and audio is loss during playback.
            showErrorFallback(SiriusxmUtils.textWrapper(mSiriusxmMetadataView.getStringResource(
                    hmi.common.resources.R.string.media_siriusxm_signal_fallback_text_header),
                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT), SiriusxmUtils.textWrapper(
                            mSiriusxmMetadataView.getStringResource(hmi.common.resources.R.string
                            .media_siriusxm_signal_fallback_sub_text), SiriusXmConstants
                            .MAX_NOWPLAY_CHARACTER_LIMIT));
        } else {
            // Showing error fallback in signal and audio is loss during start up.
            showErrorFallback(SiriusxmUtils.textWrapper(mSiriusxmMetadataView.getStringResource(
                    hmi.common.resources.R.string.media_siriusxm_no_satellite_signal_fallback),
                    SiriusXmConstants.MAX_NOWPLAY_CHARACTER_LIMIT), SiriusxmUtils.textWrapper(
                    mSiriusxmMetadataView.getStringResource(hmi.common.resources.R.string
                            .media_siriusxm_no_satellite_signal_fallback_msg), SiriusXmConstants
                            .MAX_NOWPLAY_CHARACTER_LIMIT));
        }
    }

    /**
     * @brief Method to show error fallback in now playing screen.
     * @param pdtLineOne : PDT line one string.
     * @param pdtLineTwo : PDT line two string.
     */
    private void showErrorFallback(String pdtLineOne, String pdtLineTwo) {
        killTimer();
        mSiriusxmMetadataView.setFallbackStatus(true);
        mSiriusxmMetadataView.setSportsLayoutVisibility(View.GONE);
        mSiriusxmMetadataView.setLiveLayoutVisibility(View.VISIBLE);
        if (mCurrentChannelInfo != null) {
            updateLiveChannelInfo(mCurrentChannelInfo);
            String albumArtString = MediaConstants.EMPTY_STRING;
            if (mCurrentMetaDataInfo != null) {
                albumArtString = mCurrentMetaDataInfo.getAlbumArt();
            }
            if (!TextUtils.isEmpty(albumArtString)) {
                // For setting the now playing background image.
                mSiriusxmMetadataView.setBackgroundImage();
                TraceLog.log(Log.INFO, TAG, "showErrorFallback:");
            }
        }
        mSiriusxmMetadataView.setLiveArtistNameText(pdtLineOne);
        mSiriusxmMetadataView.setLiveTrackNameText(pdtLineTwo);
        if (mSiriusxmMetadataView.getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            mSiriusxmMetadataView.hideAlbumArt();
        }
        mSiriusxmMetadataView.enableRelatedButton(false);
        mSiriusxmMetadataView.enableOrDisablePlayControl(false);
    }

    /**
     * @brief This method is called to stop the timer when metadata is
     *        available or audio is available.
     */
    @Override
    public void killTimer() {
        TraceLog.entryLog();

        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_PRESENTER_KILL_TIMER_HANDLED);
        // Stop the timer, if it's not already null
        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
            mIsLoadingShowing = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss notification dialogue if showing.
     */
    @Override
    public void dismissNotificationDialogue() {
        TraceLog.entryLog();
        mSiriusxmMetadataView.dismissSetArtistNotificationView();
        mSiriusxmMetadataView.dismissSetSportsNotificationView();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify get current sports team alert details.
     * @param nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportTeamAlertInfo.
     */
    @Override
    public void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        mSiriusxmMetadataView.onNotifyCurrentSportsTeamDetails(nowPlayingSportsTeamAlertInfo);
    }

    /**
     * @brief This callback is notified when channel is not available.
     */
    @Override
    public void onNotifyChannelNotAvailable() {
        TraceLog.entryLog();
        mChannelAvailability = false;
        // Added for CACDF-85725(channel not available fallback)
        mMetaDataAvailable = false;
        handleAudioFallback();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Channel not available fallback.
     */
    public void channelNotAvailableFallback() {
        TraceLog.entryLog();
        showErrorFallback((mSiriusxmMetadataView.getStringResource(
                hmi.common.resources.R.string.media_siriusxm_channel_not_available)),
                MediaConstants.EMPTY_STRING);
        mSiriusxmMetadataModel.setPresetFallbackStatus(true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    @Override
    public void onNotifyServiceStateReady(int state) {
        checkSubscriptionStatus();
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        checkSubscriptionStatus();
    }

    /**
     * @brief Method to get Next or Previous channel.
     * @param direction : Next or Previous value.
     */
    @Override
    public void tuneToNextOrPreviousChannel(int direction) {
        mSiriusxmMetadataModel.tuneToNextOrPreviousChannel(direction);
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (logoItemType == SiriusxmConstants.LogoItem.CATEGORY) {
            mIsLogoReceived = true;
        }
        TraceLog.log(Log.INFO, TAG, "onNotifyLogoUpdateEvent: "
                + mIsBgTimerRunning + mIsChannelTuned);
        boolean isTuned = getChannelTunedStatus();
        TraceLog.log(Log.INFO, TAG, "onNotifyLogoUpdateEvent: " + mIsBgTimerRunning + isTuned);
        if (logoItemType == SiriusxmConstants.LogoItem.CATEGORY
                && (mIsBgTimerRunning || isTuned)) {
            TraceLog.log(Log.INFO, TAG, "Category logo update not needed");
        } else {
            mSiriusxmMetadataView.onNotifyLogoUpdateEvent(logoItemType);
            TraceLog.log(Log.INFO, TAG, "onNotifyLogoUpdateEvent: triggered");
        }
    }

    /**
     * @brief Method to get the channel tuned status.
     * @return boolean : True if channel tuning is done.
     */
    @Override
    public boolean getChannelTunedStatus() {
        return mSiriusxmMetadataModel.getChannelTunedStatus();
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    @Override
    public void setReplayToggleState(boolean state) {
        mSiriusxmMetadataModel.setReplayToggleState(state);
    }

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    @Override
    public boolean getReplayToggleState() {
        return mSiriusxmMetadataModel.getReplayToggleState();
    }

    /**
     * @brief This interface is used to suppress the Now Playing controls.
     */
    public interface INotifySuppressControls {
        /**
         * @brief Method to enable play head controls based on the status.
         * @param status : True to enable and false to disable.
         */
        void enablePlayHead(boolean status);

        /**
         * @brief Method to update replay button based on the status.
         * @param status : True to enable and false to disable.
         */
        void updateReplayButton(boolean status);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        mSiriusxmMetadataView.sxmScreenNavigationEvent(screen);
    }

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    @Override
    public void onNotifyFaultEvent(int faultEventType) {
        TraceLog.log(Log.INFO, TAG, "onNotifyFaultEvent: " + faultEventType);
        if (faultEventType == SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR) {
            mSatModuleError = true;
            showErrorFallback(mSiriusxmMetadataView.getStringResource(
                    hmi.common.resources.R.string.media_siriusxm_sat_hardware_error),
                    MediaConstants.EMPTY_STRING);
            mSiriusxmMetadataView.hideSubscribeButton();
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled fault event");
        }
    }

    /**
     * @brief Method to notify tune Started event.
     */
    @Override
    public void onNotifyTuneStartedEvent() {
        TraceLog.entryLog();
        ChannelData chData = mSiriusxmMetadataModel.getLoadingStateInfo();
        if (chData != null) {
            TraceLog.log(Log.INFO, TAG, "onNotifyTuneStartedEvent: cno : "
                    + chData.getChannelNumber());
        }
        mIsLogoReceived = false;
        killBackGroundTimer();
        backGroundTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start timer for updating background.
     */
    private void backGroundTimer() {
        mIsBgTimerRunning = true;
        mBackGroundTimer = new CountDownTimer(SiriusXmConstants.SIRIUSXM_TIMER_DELAY,
                SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {

            /**
             * @brief Method to update metadata when timer is running.
             * @param millisUntilFinished : time in milli seconds.
             */
            @Override
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, TAG, "Millis finished : " + millisUntilFinished);
            }

            /**
             * @brief Method to update metadata when timer stops.
             */
            @Override
            public void onFinish() {
                mIsBgTimerRunning = false;
                String msg = "onFinish background ";
                mSiriusxmMetadataView.onNotifyLogoUpdateEvent(SiriusxmConstants.LogoItem.CATEGORY);
                msg += " CATEGORY";
                mLogUtility.info(SiriusxmHmiLogIds.SXM_BACKGROUND_IMAGE, msg);
            }
        }.start();
    }

    /**
     * @brief Method to cancel the background timer.
     */
    @Override
    public void killBackGroundTimer() {
        if (mBackGroundTimer != null) {
            mBackGroundTimer.cancel();
            mIsBgTimerRunning = false;
        }
    }

    /**
     * @brief Method to get the background timer status.
     * @return boolean : Status of the background timer status.
     */
    @Override
    public boolean getBackgroundTimerStatus() {
        return mIsBgTimerRunning;
    }

    /**
     * @brief Method to get the previous channel uri, if current ChannelInfo is null.
     * @return Uri : Image uri of the previous channel.
     */
    @Override
    public Uri getPrevChannelUri() {
        String categoryBackground;
        Uri backgroundImageUri = null;
        if (mPrevChannelInfo != null) {
            categoryBackground = mPrevChannelInfo.getCategoryBackground();
            if (!TextUtils.isEmpty(categoryBackground)) {
                backgroundImageUri = Uri.parse(categoryBackground);
            } else {
                TraceLog.log(Log.INFO, TAG, "Category background uri empty");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Previous channel is null");
        }
        return backgroundImageUri;
    }

    /**
     * @brief Method to get sxm background.
     * @param sxmBackGround : Bitmap image of sxm category background.
     */
    public void setSxmBackGround(Bitmap sxmBackGround) {
        mSiriusxmMetadataModel.setSxmBackGround(sxmBackGround);
    }

    /**
     * @brief  Method to set sxm background.
     * @return Bitmap : Bitmap image.
     */
    public Bitmap getSxmBackGround() {
        return mSiriusxmMetadataModel.getSxmBackGround();
    }
}