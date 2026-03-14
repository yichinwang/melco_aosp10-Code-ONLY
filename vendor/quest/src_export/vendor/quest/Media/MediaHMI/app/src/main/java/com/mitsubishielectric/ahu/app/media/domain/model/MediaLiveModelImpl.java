/**
 * @file       MediaLiveModelImpl.java
 * @brief      This file contains implementation of MediaLiveModelImpl class
 *             Which is used to update data when hmi is not loaded.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_SOURCE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SbrInfoKey.SBR_MUTE_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SbrInfoKey.SBR_POPUP_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_GROUP;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_LEVEL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_LEVEL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Process;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.Observer;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.VolumePopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.receiver.MediaBroadcastReceiver;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.shortcut.MediaShortcutProvider;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar.MediaStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.AnnouncementStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.popuphandlers.AnnouncementHandler;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut.ShortcutSelectionActionFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmGameScheduledPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSubscriptionModalPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmUpsellModal;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications.SiriusxmFullScreenNotifications;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications.SiriusxmToastNotification;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @brief This class contains implantation of for MediaLiveModelImpl class
 *        Used for updating hmi from the background.
 */
public class MediaLiveModelImpl extends Observer {

    /**
     * Media HMI trace log tag.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to show log for no popup.
     */
    private static final String NO_POPUP = "no popup added";

    /**
     * Instance of Media live model.
     */
    private static MediaLiveModelImpl sInstance;

    /**
     * Context of application to update shortcut.
     */
    private Context mContext;
    /**
     * Variable to set current foreground Activity
     */
    private int mTopActivity;
    /**
     * Status value to check for update shortcut status.
     */
    private boolean mIsShortcutStatusUpdated = false;
    /**
     * Variable to store pending intent for statusBar remote view.
     */
    private PendingIntent mPendingIntent;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * variable to check statusBar update count.
     */
    private int mStatusBarUpdateCount = 0;
    /**
     * Variable to lock statusBar object and it's functionality.
     */
    private final Object mStatusBarLock = new Object();
    /**
     * Variable to lock Context object and it's functionality.
     */
    private final Object mContextLock = new Object();
    /**
     * List of app drawer black list apps
     */
    private List<String> mDisableAppList = new ArrayList<>();

    /**
     * Instance of SiriusxmFullScreenNotifications.
     */
    private SiriusxmFullScreenNotifications mSiriusxmFullScreenNotifications;

    /**
     * Instance of SiriusxmSubscriptionModalPopup.
     */
    private SiriusxmSubscriptionModalPopup mSubscriptionModalPopup;

    /**
     * Instance of SiriusxmToastNotification.
     */
    private SiriusxmToastNotification mSiriusxmToastNotification;

    /**
     * Variable for identify source change information.
     */
    private int mRequestedSourceType = Constants.SourceType.NONE;

    /**
     * Variable for identify shortcut source change information.
     */
    private int mRequestedShortcutSourceType = Constants.SourceType.NONE;

    /**
     * Variable to store MediaStatusBarManager instance.
     */
    private MediaStatusBarManager mMediaStatusBarManager = MediaStatusBarManager.getInstance();

    /**
     * Variable to store statusbar  Type.
     */
    private int mStatusBarType;

    /**
     * Instance of active status bar notification id.
     */
    private int mActiveStatusBarNotificationId;

    /**
     * Variable to store the value of statusBar title.
     */
    private String mStatusBarTitle = null;

    /**
     * Variable to store the value of status bar icon.
     */
    private Icon mStatusBarIcon = null;

    /**
     * Variable to store the keySense value for preset.
     */
    private int mPresetMuteState;

    /**
     * Variable to check update is projection.
     */
    private boolean mIsProjection = false;

    /**
     * Variable to store the value of vehicle model.
     */
    private String mVehicleModel = EMPTY_STRING;

    /**
     * Variable to store status bar update handler.
     */
    private Handler mStatusBarUpdateHandler;

    /**
     * Variable to store song info status bar update handler.
     */
    private Handler mSongInfoStatusBarUpdateHandler;

    /**
     * Variable to store usb browse Handler.
     */
    private Handler mBackgroundThreadHandler;

    /**
     * Variable to store status bar update runnable.
     */
    private Runnable mStatusBarUpdateRunnable = () -> {
        try {
            if (!showStatusBar()) {
                TraceLog.log(Log.INFO, TAG, "mStatusBarUpdateRunnable remove");
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_REMOVE_INSIDE_RUNNABLE);
                removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
                removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                int sourceState = getMediaHmiData().getCurrentSourceStateData().getSourceStatus();
                if (getMediaHmiData().getMuteState() == Constants.MuteState.OFF
                    || sourceState == Constants.SourceState.NO_MEDIA_FILES) {
                    removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mStatusBarUpdateRunnable add");
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_ADD);
                if (mStatusBarUpdateCount >= MediaConstants.MAX_STATUS_BAR_UPDATE_COUNT) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_INIT_INSIDE_RUNNABLE);
                    initializeStatusBar(mContext, mIsProjection);
                    mStatusBarUpdateCount = 0;
                }
                if (mMediaStatusBarManager != null) {
                    mActiveStatusBarNotificationId = mMediaStatusBarManager.addStatusBarInfoView(
                            mStatusBarType, mStatusBarTitle, mStatusBarIcon, mPendingIntent);
                    if (mStatusBarType == MediaConstants.MediaStatusBarType.NO_DEVICE) {
                        removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
                        removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                        removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                    } else if (mStatusBarType == MediaConstants.MediaStatusBarType.SONG_INFO) {
                        removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                        removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                    } else if (mStatusBarType == MediaConstants.MediaStatusBarType.PROJECTION) {
                        removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                        removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mStatusBarUpdateRunnable event not handled");
                    }
                    if (getMediaHmiData().getMuteState() == Constants.MuteState.OFF) {
                        removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                    }
                    TraceLog.log(Log.INFO, TAG, "Added status bar info view");
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "remoteViews object is null");
                }
                mStatusBarUpdateCount++;
            }
        } catch (RuntimeException runtimeException) {
            TraceLog.exceptionLog(TAG, runtimeException);
            TraceLog.log(Log.INFO, TAG, "Status bar update failed");
        }
    };

    /**
     * Variable to handle projection popup behavior.
     */
    private Handler mProjectionHandler = new Handler();

    /**
     * Variable to handle bt popup behavior.
     */
    private Handler mBtPopupHandler = new Handler();

    /**
     * Variable to handle volume popup behavior.
     */
    private Handler mVolumePopupHandler = new Handler();

    /**
     * Variable to store instance of ApplicationSupport
     */
    private ApplicationSupport mApplicationSupport;

    /**
     * Variable to store list of shortcuts received from framework
     */

    private List<ShortcutData> mWidgetshortcuts = new ArrayList<>();

    /**
     * Callback to receive ApplicationSupport instance when it is ready;
     */
    private ApplicationSupport.OnInitializedListener mOnApplicationSupportInitializedListener
            = new ApplicationSupport.OnInitializedListener() {
                @Override
                public void onReady(ApplicationSupport support) {
                    mApplicationSupport = support;
                }
            };


    /**
     * @brief Constructor of MediaLiveModelImpl.
     */
    private MediaLiveModelImpl() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        HandlerThread workerThread = new HandlerThread("MediaHMI live model thread",
                Process.THREAD_PRIORITY_BACKGROUND);
        workerThread.start();
        mStatusBarUpdateHandler = new Handler(workerThread.getLooper());
        mBackgroundThreadHandler = new Handler(workerThread.getLooper());
        mSongInfoStatusBarUpdateHandler = new Handler(workerThread.getLooper());
        registerEvents();
    }

    /**
     * @brief startMediaLiveModel
     * @param context : context
     * @param applicationType : application type
     */
    public void startMediaLiveModel(Context context, int applicationType) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_START_MEDIA_LIVE_MODEL);
        setContext(context, applicationType);
        getServiceInterfaceManager().bindService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save context
     * @param context : context of the application.
     * @param applicationType : application type
     */
    public void setContext(Context context, int applicationType) {
        TraceLog.entryLog();
        mContext = context;
        synchronized (mContextLock) {
            ApplicationSupport.init(context);
            ApplicationSupport.getInstance(mOnApplicationSupportInitializedListener);
        }
        getMediaHmiData().setApplicationType(applicationType);
        MediaKeySenseManager.getInstance().init(mContext);
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            SourceStateInfo stateInfo = getMediaHmiData().getCurrentSourceStateData();
            if (stateInfo != null && getMediaHmiData().isProjection(stateInfo.getSourceType())) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_INIT, "From setContext isProjection : "
                        + MediaConstants.CONST_TRUE);
                initializeStatusBar(context, MediaConstants.CONST_TRUE);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_INIT, "From setContext isProjection : "
                        + MediaConstants.CONST_FALSE);
                initializeStatusBar(context, MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the service events
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_NOTIFY_EVENT, event);
        StationInfo stationInfo = null;
        String removePopup = "removed  SiriusxmFullScreenNotifications";
        int appType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_EVENT_APP_TYPE, appType);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SERVICE_READY");
                boolean status = (boolean) data;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MDL_IMPL_SERVICE_READY_STATUS,
                        "MediaLiveModelImpl : " + status);
                TraceLog.log(Log.INFO, TAG, "status:" + status);
                if (status) {
                    mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_NOTIFY_EVENT_SERVICE_READY,
                            status);
                    MediaHmiServiceInterface mediaHmiServiceInterface = getServiceInterfaceManager()
                            .getMediaHmiServiceInterface();
                    MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface =
                            getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
                    if (mediaHmiSettingsServiceInterface != null
                            && appType == MediaConstants.ApplicationType.MEDIA_HMI) {
                        getMediaHmiData().setSurroundSoundAvailable(mediaHmiSettingsServiceInterface
                                .getCurrentSettings().getSurroundSoundAvailableValue());
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mediaSettingsValues : "
                                + getMediaHmiData().isSurroundSoundAvailable());
                    }
                    if (mediaHmiServiceInterface != null) {
                        VehicleConfig vehicleConfig = mediaHmiServiceInterface.getVehicleConfiguration();
                        if (vehicleConfig != null) {
                            boolean sxmPresence = vehicleConfig.getSiriusxmPresence();
                            mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESENCE_VEHICLE, sxmPresence);
                            TraceLog.log(Log.INFO, TAG, "sxmPresence " + sxmPresence);
                            if (sxmPresence) {
                                ISiriusxmServiceInterface siriusxmServiceInterface = getServiceInterfaceManager()
                                        .getSiriusxmServiceInterface();
                                if (null != siriusxmServiceInterface) {
                                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_NOT_NULL);
                                    serviceReadyActions(true);
                                } else {
                                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_NULL);
                                    getServiceInterfaceManager().bindSiriusxmService();
                                }
                            } else {
                                serviceReadyActions(false);
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfig is null");

                        }
                    } else {
                        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_INTERFACE_NULL);
                    }
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_SERVICE_ACTION_READY_FALSE);
                    mIsShortcutStatusUpdated = false;
                    mRequestedShortcutSourceType = Constants.SourceType.NONE;
                    mRequestedSourceType = Constants.SourceType.NONE;
                    if (isStatusBarUpdateSupported()) {
                        removeAllStatusBars();
                    }
                    getServiceInterfaceManager().getMediaHmiData().setServiceReady(false);
                }
                TraceLog.log(Log.INFO, TAG, "status" + status);
                hideProjectionPopup(true);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE :
                TraceLog.log(Log.INFO, TAG, " Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                SourceStateInfo sourceStateInfo = (SourceStateInfo) data;
                SourceStateInfo prevSourceState = getMediaHmiData().getCurrentSourceStateData();
                int sourceType = ITEM_INVALID;
                int deviceType = ITEM_INVALID;
                if (sourceStateInfo != null) {
                    if (prevSourceState != null) {
                        sourceType = sourceStateInfo.getSourceType();
                        TraceLog.log(Log.INFO, TAG, "sourceType : " + sourceType);
                        TraceLog.log(Log.INFO, TAG,
                                "status : " + sourceStateInfo.getSourceStatus());

                        // Used for SXM Popup.
                        if (mSiriusxmToastNotification != null) {
                            mSiriusxmToastNotification.onNotifySourceStateChange();
                        }
                        deviceType = getMediaHmiData().getConnectedDeviceType(sourceType);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_GET_DEVICE_TYPE, deviceType);
                        if ((sourceStateInfo.getSourceStatus() == Constants.SourceState.READY)
                                && ((deviceType == Constants.DeviceType.IPOD)
                                || (deviceType == Constants.DeviceType.MTP))) {
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_INFO,
                                    "MediaLiveModel:ipod state ready");
                            getMediaHmiServiceInterface().getCurrentTrackInfo();

                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaLiveModel AIDL_NOTIFY_SOURCE_STATE_CHANGE reset metadata");
                            getMediaHmiData().initializeMediaHmiData();
                        }
                        getMediaHmiData().setShuffleStatus(getMediaHmiServiceInterface()
                                .getShuffleStatus());
                        getMediaHmiData().setRepeatStatus(getMediaHmiServiceInterface()
                                .getRepeatStatus());
                        getMediaHmiData().setThumbDownState(getMediaHmiServiceInterface()
                                .getThumbDownState());
                        getMediaHmiData().setThumbUpState(getMediaHmiServiceInterface()
                                .getThumbUpState());
                        getMediaHmiData().setControllerList(getMediaHmiServiceInterface()
                                .getControllerList());
                        getMediaHmiData().setIndexingStatus(getMediaHmiServiceInterface()
                                .getIndexingStatus());
                        if (sourceType != Constants.SourceType.SIRIUS_XM) {
                            getMediaHmiData().setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                            getSiriusxmHmiServiceInterface().setReplayToggleState(false);
                        }
                        TraceLog.log(Log.INFO, TAG, "SourceType Current : " + sourceStateInfo.getSourceType()
                                + "Previous : " + prevSourceState.getSourceType());
                        if (sourceStateInfo.getSourceType() != prevSourceState.getSourceType()) {
                            getMediaHmiData().setPreviousSourceStateData(prevSourceState);
                        }
                        getRadioHmiServiceInterface().setNextSourceType(sourceType);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaLiveModel AIDL_NOTIFY_SOURCE_STATE_CHANGE prevSourceState");
                    }
                    getMediaHmiData().setCurrentSourceStateData(sourceStateInfo);
                    handleSourceConnectionForAppsScreen(Objects.requireNonNull(sourceStateInfo).getSourceType());
                    mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_SOURCE_SHORTCUT,
                            "mRequestedShortcutSourceType :" + mRequestedShortcutSourceType);
                    if (sourceType == Constants.SourceType.BTA
                            && mRequestedShortcutSourceType == Constants.SourceType.BTA) {
                        handleBtSourcePopup();
                        mRequestedSourceType = Constants.SourceType.NONE;
                    } else if (mRequestedSourceType == sourceType) {
                        handleProjectionSourcePopup(prevSourceState, sourceStateInfo);
                        mRequestedSourceType = Constants.SourceType.NONE;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "SourceType else case not handled");
                    }
                    if (((getAvailabilityStatus(sourceType)) || sourceType == Constants.SourceType.SIRIUS_XM)
                            && (isStatusBarUpdateSupported())) {
                        TraceLog.log(Log.INFO, TAG, " SOURCE_STATE_CHANGE handler removed");
                        mSongInfoStatusBarUpdateHandler.removeCallbacksAndMessages(null);
                        int muteState = getMediaHmiData().getMuteState();
                        int sourceStatus = sourceStateInfo.getSourceStatus();
                        boolean isAlexaLinked = getMediaHmiData().isAlexaLinked();
                        int keySenseMuteStatus
                                = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
                        mLogUtility.info(MediaHmiLogIds
                                        .MEDIA_LIVE_MODEL_NTFY_EVNT_SRC_STATE_CHNG_SRC_TYPE_SRC_STATUS_MUTE_STATUS,
                                new Integer[]{sourceType, sourceStatus, muteState, keySenseMuteStatus});
                        if (MediaUtils.isMediaSource(sourceType) && keySenseMuteStatus == Constants.MuteState.ON
                                && sourceStatus == Constants.SourceState.READY
                                && ((sourceType == Constants.SourceType.ALEXA && isAlexaLinked)
                                || getMediaHmiData().getConnectionStatusData(sourceType)
                                == Constants.ConnectionStatus.CONNECTED)) {
                            if (mStatusBarType != MediaConstants.MediaStatusBarType.AUDIO_MUTED) {
                                updateMuteStatusBar(sourceStateInfo, keySenseMuteStatus, MediaConstants.CONST_TRUE);
                            } else {
                                mLogUtility.info(MediaHmiLogIds
                                                .MEDIA_LIVE_MODEL_NTFY_EVNT_SRC_STATE_CHNG_STATUS_BAR_TYPE,
                                        mStatusBarType);
                                TraceLog.log(Log.INFO, TAG, "Source state change status bar type is not mute");
                            }
                        } else {
                            //Status bar doesn't update when projection started waits for track change.
                            if (!getMediaHmiServiceInterface().isProjectionSource(sourceType)) {
                                TraceLog.log(Log.INFO, TAG, " SOURCE_STATE_CHANGE updateStatusBar");
                                updateStatusBar(sourceStateInfo);
                            }
                        }
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaLiveModel AIDL_NOTIFY_SOURCE_STATE_CHANGE sourceStateInfo");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT :
                DeviceConnectionInfo connectionInfo = (DeviceConnectionInfo) data;
                if (connectionInfo == null) {
                    TraceLog.log(Log.ERROR, TAG, "deviceConnectionInfo is null");
                    break;
                }
                updateDeviceConnectionInfo(connectionInfo);
                getMediaHmiData().setConnectionStatusData(connectionInfo);
                hideProjectionPopupOnDeviceConnect(connectionInfo);
                sourceType = connectionInfo.getSourceType();
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER,
                        "Connection status receieved for" + sourceType);
                TraceLog.log(TAG, "Connection status received for" + sourceType);
                if (isStatusBarUpdateSupported()) {
                    updateShortcutStatus((DeviceConnectionInfo) data);
                    SourceStateInfo stateData = getMediaHmiData().getCurrentSourceStateData();
                    if (stateData != null) {
                        int currentSourceType = stateData.getSourceType();
                        int keySenseMuteStatus
                                = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
                        int muteState = getMediaHmiData().getMuteState();
                        mLogUtility.info(MediaHmiLogIds
                                        .MEDIA_LIVE_MODEL_NTFY_EVNT_DEV_CONN_SRC_CRNT_SRC_KEYSENSE_MUTE_STATUS,
                                new Integer[]{sourceType, currentSourceType, keySenseMuteStatus, muteState});
                        if (connectionInfo.getConnectionStatus() == Constants.ConnectionStatus.CONNECTED
                                && sourceType == currentSourceType
                                && (keySenseMuteStatus == Constants.MuteState.ON
                                || muteState == Constants.MuteState.ON)) {
                            updateMuteStatusBar(stateData, Constants.MuteState.ON, MediaConstants.CONST_TRUE);
                        } else {
                            int activeProjectionType = getMediaHmiData().getActiveProjectionType();
                            //Status bar doesn't update when projection is connected.
                            if (!getMediaHmiData().isProjection(stateData.getSourceType())
                                    || connectionInfo.getConnectionStatus() != Constants.ConnectionStatus.CONNECTED
                                    || activeProjectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                                updateStatusBar(stateData);
                            } else {
                                if (mTopActivity == Constants.ScreenName.PROJECTION) {
                                    removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                                    TraceLog.log(TAG, "Projection device connected");
                                }
                            }
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaLiveModel AIDL_NOTIFY_DEVICE_CONNECT stateData");
                    }
                }
                handleSourceConnectionForAppsScreen(sourceType);
                if (sourceType == Constants.SourceType.AA_PROJECTION
                        || sourceType == Constants.SourceType.CP_PROJECTION) {
                    handleProjectionConnectionForAppsScreen(sourceType);
                }
                if (sourceType == Constants.SourceType.USB1
                        || sourceType == Constants.SourceType.USB2) {
                    updateProjectionStatus(connectionInfo.getSourceType());
                }
                TraceLog.log(TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER");
                SiriusxmHmiData siriusxmHmiData = getServiceInterfaceManager().getSiriusHmiData();
                if (siriusxmHmiData.getPopupModalType() == SiriusXmConstants
                        .SiriusxmPopupModalType.POPUP_TYPE_UPSELL && !siriusxmHmiData.getUpsellPopupStatus()) {
                    SiriusxmUpsellModal siriusxmUpsellModal = new SiriusxmUpsellModal(mContext);
                    siriusxmUpsellModal.showPopup(data);
                } else if (siriusxmHmiData.getPopupModalType() == SiriusXmConstants
                        .SiriusxmPopupModalType.POPUP_TYPE_SUBSCRIBE && !siriusxmHmiData
                        .getSubscriptionPopupStatus()) {
                    mSubscriptionModalPopup = new
                            SiriusxmSubscriptionModalPopup(mContext);
                    mSubscriptionModalPopup.showPopup(data);
                } else {
                    TraceLog.log(Log.INFO, TAG, "notifyEvent invalid popup type");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE :
                int  muteState = (int) data;
                TraceLog.log(Log.INFO, TAG, " received AIDL_NOTIFY_VOLUME_MUTE_STATE" + muteState);
                getMediaHmiData().setMuteState(muteState);
                TraceLog.log(TAG, " Current source status "
                        + getMediaHmiData().getCurrentSourceStateData().getSourceStatus());
                int currSourceType = getMediaHmiData().getCurrentSourceStateData().getSourceType();
                TraceLog.log(TAG, " Current source type " + currSourceType);
                initializeStatusBar(mContext, mIsProjection);
                TraceLog.log(Log.INFO, TAG, "  VOLUME_MUTE_STATE mTopActivity: " + mTopActivity);
                boolean isStatusBarUpdateRequested = false;
                if (mTopActivity == Constants.ScreenName.PROJECTION) {
                    if (muteState == Constants.MuteState.OFF) {
                        TraceLog.log(Log.INFO, TAG, " song info status bar removed");
                        mSongInfoStatusBarUpdateHandler.postDelayed(() -> updateStatusBar(muteState),
                                MediaConstants.STATUS_BAR_UPDATE_DELAY);
                        isStatusBarUpdateRequested = true;
                    } else {
                        TraceLog.log(Log.INFO, TAG, " muted");
                    }
                }
                updateMuteStatusBar(getMediaHmiData().getCurrentSourceStateData(), muteState,
                        isStatusBarUpdateRequested);
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_VOLUME_MUTE_STATE " + muteState);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE :
                TraceLog.log(Log.INFO, TAG, " received AIDL_NOTIFY_TRACK_CHANGE");
                TrackInfo trackInfo = (TrackInfo) data;
                // checks whether application is from media HMI
                getMediaHmiData().setCurrentTrackData(trackInfo);
                mStatusBarUpdateHandler.post(() -> {
                    SourceStateInfo stateData = getMediaHmiData().getCurrentSourceStateData();
                    if (stateData != null && (stateData.getSourceType() == Constants.SourceType.ALEXA
                            || getMediaHmiServiceInterface().getConnectionStatus(stateData.getSourceType())
                            == Constants.ConnectionStatus.CONNECTED)) {
                        updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                    }
                });
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS:
                MediaHmiData mediaHmiData = getServiceInterfaceManager().getMediaHmiData();
                int playStatus = (int) data;
                mediaHmiData.setPlayStatus(playStatus);
                // checks whether application is from media HMI and play status is resumed.
                if (playStatus == Constants.PlayStatus.PLAY) {
                    SourceStateInfo stateInfo = getMediaHmiData().getCurrentSourceStateData();
                    if (stateInfo != null && !getMediaHmiServiceInterface()
                            .isProjectionSource(stateInfo.getSourceType())) {
                        updateStatusBar(stateInfo);
                    }
                }
                TraceLog.log(TAG, "Received AIDL_NOTIFY_PLAY_STATUS");
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION :
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_NOTIFICATION);
                int currentActiveSource = ServiceInterfaceManager.getInstance()
                        .getMediaHmiServiceInterface().getCurrentSource();
                int appStatus = getServiceInterfaceManager()
                        .getMediaHmiData().getAppActiveStatus();
                UserMessageInfo userMessageInfo = (UserMessageInfo) data;
                TraceLog.log(TAG, "Received AIDL_NOTIFY_SXM_NOTIFICATION" + userMessageInfo);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_NOTIFICATION,
                    userMessageInfo + "");
                if (currentActiveSource == Constants.SourceType.SIRIUS_XM
                        && appStatus == MediaConstants.ActiveTag.ACTIVE) {
                    mSiriusxmFullScreenNotifications =
                            new SiriusxmFullScreenNotifications(mContext);
                    mSiriusxmFullScreenNotifications.showPopup(userMessageInfo);
                } else {
                    if (sxmPopupApplicationType()) {
                        mSiriusxmToastNotification =
                                new SiriusxmToastNotification(mContext);
                        mSiriusxmToastNotification.showPopup(userMessageInfo);
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(TAG, "Received AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
                Bundle bundle = ((Bundle) data);
                String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                MediaHmiData mediaHmiDataSxm = getServiceInterfaceManager().getMediaHmiData();
                mediaHmiDataSxm.setSxmNotificationScreen(screen);
                String param = bundle.getString(SiriusXmConstants.BUNDLE_PARAM_SXM);
                int siriusxmActiveStatus = getServiceInterfaceManager()
                        .getMediaHmiData().getAppActiveStatus();
                TraceLog.log(TAG, "screen value" + screen);
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT_SCREEN,
                        screen);
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT_PARAM,
                        param);
                TraceLog.log(TAG, "param value" + param);
                if (screen != null) {
                    switch (screen) {
                        case SiriusxmConstants.Screen.NOW_PLAYING:
                        case SiriusxmConstants.Screen.DIRECT_TUNER:
                        case SiriusxmConstants.Screen.LINEAR_TUNER:
                        case SiriusxmConstants.Screen.RECOMMENDED:
                        case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
                        case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                            TraceLog.log(TAG, "siriusxmActiveStatus" + siriusxmActiveStatus);
                            if (siriusxmActiveStatus != MediaConstants.ActiveTag.ACTIVE
                                  && sxmPopupApplicationType()) {
                                Intent navigationIntent = mContext.getPackageManager()
                                        .getLaunchIntentForPackage(MediaConstants.MEDIA_HMI_INIT_BROADCAST_ACTION);
                                mContext.getApplicationContext().startActivity(navigationIntent);
                            }
                            getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
                            break;
                        default :
                            TraceLog.log(TAG, "default case");
                            break;
                    }
                } else {
                    TraceLog.log(TAG, " screen is null");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_COMPLETE received");
                stationInfo = (StationInfo) data;
                TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_TUNE_COMPLETE stationInfo : " + stationInfo.toString());
                getRadioHmiData().setRadioStationInfo(stationInfo);
                updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_SCAN_COMPLETE received");
                stationInfo = getRadioHmiServiceInterface().getCurrentStationInfo();
                TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_TUNE_SCAN_COMPLETE stationInfo : " + stationInfo.toString());
                updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_SEEK_COMPLETE received");
                bundle = (Bundle) data;
                stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                if (stationInfo != null) {
                    TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_RADIO_SEEK_COMPLETE stationInfo : " + stationInfo.toString());
                    getRadioHmiData().setRadioStationInfo(stationInfo);
                    updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                } else {
                    TraceLog.log(Log.INFO, TAG, "stationInfo object is null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_CHANGE_STATE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_VOLUME_CHANGE_STATE received");
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    HashMap<String, Integer> volumeInfo = (HashMap<String, Integer>) data;
                    int volumeGroup = volumeInfo.get(VOLUME_GROUP);
                    int volumeLevel = volumeInfo.get(VOLUME_LEVEL);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_VOL_CHANGE_STATE,
                            new Integer[] {volumeGroup, volumeLevel});
                    if (!TextUtils.equals(mVehicleModel, Constants.VehicleModelString.RU)) {
                        VolumePopupManager.getInstance().showVolumePopup(volumeGroup, volumeLevel);
                    } else {
                        if (volumeGroup != AudioModeManager.VOLUME_GROUP_ENTERTAINMENT) {
                            mVolumePopupHandler.removeCallbacksAndMessages(null);
                            int popupId;
                            if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                    == Constants.MuteState.ON) {
                                popupId = MediaConstants.MediaPopupId.KEY_SENSE_ENT_MUTE;
                            } else {
                                popupId = MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT;
                            }
                            MediaPopupManager.getInstance().hidePopup(popupId);
                            VolumePopupManager.getInstance().showVolumePopup(volumeGroup, volumeLevel);
                        } else {
                            mVolumePopupHandler.postDelayed(() -> {
                                if (MediaKeySenseManager.getInstance().getKeySenseVolumeLimitStatus()
                                        == Constants.KeySenseVolumeLimit.NO_LIMIT
                                        && MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                        != Constants.MuteState.ON) {
                                    VolumePopupManager.getInstance().showVolumePopup(volumeGroup, volumeLevel);
                                }
                            }, MediaConstants.SHOW_VOLUME_POPUP_DELAY);
                        }
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL:
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_POPUP_DATA:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_ALL_VOLUME_LEVEL received");
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    if (data != null) {
                        VolumeData volumeData = (VolumeData) data;
                        int requestId = volumeData.getRequestId();
                        TraceLog.log(Log.INFO, TAG, "requestId :" + requestId);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_ALL_VOL_LEVEL_REQ_ID, requestId);
                        if (requestId == Constants.VolumeRequest.REQ_VOL_POPUP_GET) {
                            int volumeGroup = volumeData.getCurrentVolumeGroup();
                            int[] volumeLevel = volumeData.getVolume();
                            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_VOLUME_GROUP, volumeGroup);
                            boolean navPresence = CONST_FALSE;
                            if (getMediaHmiData().getVehicleConfig() != null) {
                                navPresence = getMediaHmiData().getVehicleConfig().getNavPresence();
                            }
                            boolean isNavAvailable = isProjectionConnected() || navPresence;
                            if (!isNavAvailable
                                    && volumeLevel != null
                                    && volumeLevel.length > AudioModeManager.VOLUME_GROUP_NAVIGATION) {
                                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_VOLUME_LEVEL,
                                        Arrays.toString(volumeLevel));
                                volumeLevel[AudioModeManager.VOLUME_GROUP_NAVIGATION] = ITEM_INVALID;
                            } else {
                                mLogUtility.warn(MediaHmiLogIds.MEDIA_LIVE_MODEL_IS_PROJECTION_ACTIVE,
                                        "isProjectionSourceActive : " + MediaConstants.CONST_TRUE);
                            }
                            VolumePopupManager.getInstance().showExpandedVolumePopup(volumeGroup, volumeLevel);
                        } else {
                            TraceLog.log(Log.WARN, TAG, "Volume data is null");
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "data is null");
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS:
                TraceLog.log(Log.INFO, TAG, "message Received AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS");
                if (isStatusBarUpdateSupported()) {
                    boolean activeStatus = (boolean) data;
                    if (activeStatus) {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_INIT,
                                "From active_status isProjection : " + MediaConstants.CONST_FALSE);
                        initializeStatusBar(mContext, MediaConstants.CONST_TRUE);
                    } else {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_REMOVE, "From active_status");
                        initializeStatusBar(mContext, MediaConstants.CONST_FALSE);
                        SourceStateInfo currentSourceState = getMediaHmiData().getCurrentSourceStateData();
                        if (currentSourceState != null) {
                            int currentSource = currentSourceState.getSourceType();
                            int connectionStatus = getMediaHmiData().getConnectionStatusData(currentSource);
                            if (getMediaHmiServiceInterface().isProjectionSource(currentSource)
                                    && connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_SOURCE_INFO,
                                        "sourceType :" + currentSource);
                                updateNoDeviceStatusBar(mContext);
                            }
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "StatusBar update not supported in this application");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE:
                HashMap ddInfo = (HashMap) data;
                if (ddInfo != null) {
                    int judgementType = (int) ddInfo.get(MediaConstants.KEY_DD_TYPE);
                    int judgementState = (int) ddInfo.get(MediaConstants.KEY_DD_STATUS);
                    getMediaHmiData().setJudgementState(judgementState, judgementType);
                    TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE:"
                            + judgementType + "judgementState:" + judgementState);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_DD_STATE,
                            new Integer[]{judgementState, judgementType});
                    hideDdPopup(judgementType, judgementState);
                    mIsShortcutStatusUpdated = false;
                } else {
                    TraceLog.log(Log.WARN, TAG, "Driver Distraction info null! ");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_CHANGE_WAVE_BAND received");
                stationInfo = ServiceInterfaceManager.getInstance()
                        .getRadioHmiServiceInterface().getCurrentStationInfo();
                if (stationInfo != null) {
                    TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_CHANGE_WAVE_BAND stationInfo: " + stationInfo.toString());
                    mLogUtility.info(DabHmiLogIds.AIDL_NOTIFY_CHANGE_WAVE_BAND_STATION_INFO, stationInfo.toString());
                } else {
                    TraceLog.log(Log.INFO, TAG, "Current Station info is null");
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Current Station info is null");
                }
                updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE:
                int updateStatus = (int) data;
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE "
                        + updateStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_STATUS, updateStatus);
                if (updateStatus == Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED) {
                    if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                        MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface
                                = getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
                        if (mediaHmiSettingsServiceInterface != null) {
                            BalanceFadeValues balanceFadeValues
                                    = mediaHmiSettingsServiceInterface.getBalanceFadeSettings();
                            if (balanceFadeValues != null) {
                                int balanceValue = balanceFadeValues.getBalance();
                                int fadeValue = balanceFadeValues.getFade();
                                mLogUtility.info(MediaHmiLogIds
                                                .MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_VALUES,
                                        new Integer[]{balanceValue, fadeValue});
                                float balancePixelPosition = balanceFadeValues.getBalancePixelPosition();
                                float fadePixelPosition = balanceFadeValues.getFadePixelPosition();
                                mLogUtility.info(MediaHmiLogIds
                                                .MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_OLD_PIXEL_POS,
                                        new Float[]{balancePixelPosition, fadePixelPosition});
                                float newBalancePixelPosition = (float) MediaUtils
                                        .findBalanceCenterPointFromBalanceValue(balanceValue, mContext);
                                float newFadePixelPosition
                                        = (float) MediaUtils.findFadeCenterPointFromFadeValue(fadeValue, mContext);
                                mLogUtility.info(MediaHmiLogIds
                                                .MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_NEW_PIXEL_POS,
                                        new Float[]{newBalancePixelPosition, newFadePixelPosition});
                                balanceFadeValues.setBalancePixelPosition(newBalancePixelPosition);
                                balanceFadeValues.setFadePixelPosition(newFadePixelPosition);
                                mediaHmiSettingsServiceInterface.setBalanceFadeSettings(balanceFadeValues);
                            } else {
                                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaLiveModelImpl"
                                        + " AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE balanceFadeValues");
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaLiveModelImpl"
                                    + " AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE mediaHmiSettingsServiceInterface");
                        }
                    }
                } else {
                    MediaHmiServiceInterface mediaHmiServiceInterface = getServiceInterfaceManager()
                            .getMediaHmiServiceInterface();
                    if (mediaHmiServiceInterface != null) {
                        mIsShortcutStatusUpdated = false;
                        int[] sources = mediaHmiServiceInterface.getSourceItems();
                        removeUnAvailableShortcuts(sources);
                        updateShortcutStatus(sources);
                        int[] favOrder = mediaHmiServiceInterface.getFavoriteSources();
                        getMediaHmiData().setActiveWidgetFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                        updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                        TraceLog.log(Log.INFO, TAG, "Personal account update favOrder: " + Arrays.toString(favOrder));
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE :
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SEEK_CHANGE");
                MediaProgress mediaProgress = (MediaProgress) data;
                getMediaHmiData().setCurrentProgress(mediaProgress);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    boolean phoneCallState = (boolean) data;
                    mLogUtility.info(DabHmiLogIds.PHONE_CALL_STATE_CHANGED,
                            "AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE: " + phoneCallState);
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE received: "
                            + phoneCallState);
                    // Phone is disconnected and announcement was in WAIT status
                    if (!phoneCallState && getMediaHmiData().getAnnouncementWaitStatus()) {
                        getMediaHmiData().setAnnouncementWaitStatus(false);
                        AnnouncementStatusBarManager.getInstance()
                                .updateAnnouncementColor(mContext.getApplicationContext());
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_START_ANNOUNCEMENT :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    AnnouncementInfo announcementInfo = (AnnouncementInfo) data;
                    mLogUtility.info(DabHmiLogIds.DAB_START_ANNOUNCEMENT, "AIDL_NOTIFY_START_ANNOUNCEMENT");
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_START_ANNOUNCEMENT received: " + announcementInfo);
                    getMediaHmiData().setAnnouncementWaitStatus(false);
                    // Add the announcement popup
                    AnnouncementHandler.getInstance().showPopup(announcementInfo, mContext.getApplicationContext());
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    AnnouncementInfo announcementInfo = (AnnouncementInfo) data;
                    mLogUtility.info(DabHmiLogIds.DAB_START_ANNOUNCEMENT, "AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR");
                    TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR received: " + announcementInfo);
                    getMediaHmiData().setAnnouncementWaitStatus(true);
                    // Add the announcement popup
                    AnnouncementHandler.getInstance().showPopup(announcementInfo, mContext.getApplicationContext());
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ADD_PENDING_ANNOUNCEMENT :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    List<AnnouncementInfo> announcements = (List<AnnouncementInfo>) data;
                    mLogUtility.info(DabHmiLogIds.DAB_ADD_PENDING_ANNOUNCEMENT, "AIDL_NOTIFY_ADD_PENDING_ANNOUNCEMENT");
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_ADD_PEND_ANNOUNCEMENT received: " + announcements);
                    // Add the announcement status bar
                    AnnouncementStatusBarManager.getInstance().showPendingAnnouncement(
                            announcements.get(RadioConstants.ZERO_VALUE), mContext.getApplicationContext());
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_END_ANNOUNCEMENT :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    mLogUtility.info(DabHmiLogIds.DAB_END_ANNOUNCEMENT, "AIDL_NOTIFY_END_ANNOUNCEMENT");
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_END_ANNOUNCEMENT received");
                    // Clear the playing announcement from status bar
                    AnnouncementStatusBarManager.getInstance()
                            .clearPlayingAnnouncement(mContext.getApplicationContext());
                    // Close the announcement popup
                    AnnouncementHandler.getInstance().onAnnouncementComplete();
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT :
                if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                    mLogUtility.info(DabHmiLogIds.DAB_END_PENDING_ANNOUNCEMENT, "AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT");
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT received");
                    // Remove the announcement status bar
                    AnnouncementStatusBarManager.getInstance().endPendingAnnouncement();
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE :
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE received");
                boolean isSignalAvailable = (boolean) data;
                getSiriusHmiData().setSignalState(isSignalAvailable);
                if (getSiriusHmiData().getAntennaState() && getSiriusHmiData().getAudioState() && isSignalAvailable) {
                    getSiriusHmiData().setPresetFallbackStatus(false);
                } else {
                    getSiriusHmiData().setPresetFallbackStatus(true);
                }
                int activePopupReceiptNumber = getMediaHmiData().getActivePopupReceiptNumber();
                if (!isSignalAvailable) {
                    TraceLog.log(Log.INFO, TAG, "Signal not Available ");
                    if (mSiriusxmFullScreenNotifications != null) {
                        mSiriusxmFullScreenNotifications.dismissActivePopup(activePopupReceiptNumber);
                        TraceLog.log(Log.INFO, TAG, removePopup);
                    } else {
                        TraceLog.log(Log.INFO, TAG, NO_POPUP);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "signal available");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE received");
                int popupReceiptNumber = getMediaHmiData().getActivePopupReceiptNumber();
                boolean isAntennaAvailable = (boolean) data;
                getSiriusHmiData().setAntennaState(isAntennaAvailable);
                if (getSiriusHmiData().getSignalState() && getSiriusHmiData().getAudioState() && isAntennaAvailable) {
                    getSiriusHmiData().setPresetFallbackStatus(false);
                } else {
                    getSiriusHmiData().setPresetFallbackStatus(true);
                }
                if (!isAntennaAvailable) {
                    TraceLog.log(Log.INFO, TAG, "Antenna not Available ");
                    if (mSiriusxmFullScreenNotifications != null) {
                        mSiriusxmFullScreenNotifications.dismissActivePopup(popupReceiptNumber);
                        TraceLog.log(Log.INFO, TAG, removePopup);
                    } else {
                        TraceLog.log(Log.INFO, TAG, NO_POPUP);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Antenna Available ");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE received");
                if (isStatusBarUpdateSupported()) {
                    ChannelInfo channelInfo = (ChannelInfo) data;
                    getMediaHmiData().setSxmChannelNumber(channelInfo.getChannelNumber());
                    int currentSourceType = getMediaHmiData().getCurrentSourceStateData().getSourceType();
                    if (currentSourceType == Constants.SourceType.SIRIUS_XM) {
                        updateSxmStatusBar(channelInfo.getChannelNumber(), mContext, false);
                    }
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY:
                int audioAvailability = ((Bundle) data)
                        .getInt(SiriusXmConstants.BUNDLE_AUDIO_AVAILABILITY);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_AUDIO_AVAILABILITY audioAvailability:"
                                + audioAvailability);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MIXED_PRESET_ITEM_TUNE_REQUEST_EVENT);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_AUDIO_AVAILABILITY");
                boolean isAudioAvailable = audioAvailability == SiriusxmConstants.Audio.AVAILABLE;
                getSiriusHmiData().setAudioState(isAudioAvailable);
                if (getSiriusHmiData().getSignalState() && isAudioAvailable && getSiriusHmiData().getAntennaState()) {
                    getSiriusHmiData().setPresetFallbackStatus(false);
                } else  {
                    getSiriusHmiData().setPresetFallbackStatus(true);

                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY:
                AsyncTask.execute(() -> {
                    TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SERVICE_STATE_READY");
                    int subscribeStatus;
                    if ((int) data == SiriusxmConstants.ServiceState.READY) {
                        subscribeStatus = ServiceInterfaceManager.getInstance()
                                .getSiriusxmHmiServiceInterface().getSubscriptionStatus();
                        ServiceInterfaceManager.getInstance().getSiriusHmiData()
                                .setSubscriptionStatus(subscribeStatus);
                        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getPresetList();
                        ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()
                                .getSiriusPresetList();
                    }
                    ServiceInterfaceManager.getInstance().getSiriusHmiData().setServiceState((int) data);
                });
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST");
                getSiriusxmHmiServiceInterface().intializeChannelInfoList();
                AsyncTask.execute(() -> {
                    // Fix for CACDF-26985.
                    if (getRadioHmiServiceInterface().getRadioPersonalAccountStatus()) {
                        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getPresetList();
                        ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()
                                .getSiriusPresetList();
                    }
                });
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, XM_TAG, "Received siriusxm AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE:
                DownloadingImageStatus downloadingImageStatus = (DownloadingImageStatus) data;
                int imageState = downloadingImageStatus.getState();
                if (imageState == SiriusxmConstants.ImageState.READY) {
                    TraceLog.log(Log.INFO, XM_TAG, "Received siriusxm AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE");
                } else {
                    TraceLog.log(Log.INFO, XM_TAG, "image update state is not ready" + imageState);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_COVER_ART_PATH");
                String coverArtPath = (String) data;
                getMediaHmiData().setAlbumArtData(coverArtPath);
                break;


            case MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_MSP_LOGO_PATH");
                String mspLogoPath = (String) data;
                getMediaHmiData().setMspLogoData(mspLogoPath);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_EMERGENCY_CALL_STATUS");
                if (data != null) {
                    MediaHmiData hmiData = getMediaHmiData();
                    if (hmiData != null) {
                        int emergencyCallStatus = (int) data;
                        hmiData.setEmergencyCallStatus(emergencyCallStatus);
                        handleBtShortcutOnEmergencyCall(emergencyCallStatus);
                        TraceLog.log(Log.INFO, TAG, "Received emergencycall status" + emergencyCallStatus);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_EMR_CALL_STS, emergencyCallStatus);
                    }
                } else {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_EMR_CALL_DTA_NULL);
                    TraceLog.log(Log.INFO, TAG, "data is null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BT_PROFILE_CHANGED");
                boolean profileStatus = (Boolean) data;
                if (mSubscriptionModalPopup != null) {
                    mSubscriptionModalPopup.notifyProfileStatusChanged(profileStatus);
                } else {
                    TraceLog.log(Log.INFO, TAG, "subscriptionModalPopup null");
                }

                if (mSiriusxmToastNotification != null) {
                    mSiriusxmToastNotification.notifyProfileStatusChanged(profileStatus);
                } else {
                    TraceLog.log(Log.INFO, TAG, "siriusxmToastNotification null");
                }

                if (mSiriusxmFullScreenNotifications != null) {
                    mSiriusxmFullScreenNotifications.notifyProfileStatusChanged(profileStatus);
                } else {
                    TraceLog.log(Log.INFO, TAG, "mSiriusxmFullScreenNotifications null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE:
                String topActivity = (String) data;
                TraceLog.log(Log.INFO, TAG, "topActivity : " + topActivity);
                if (!topActivity.equals(Constants.NORMAL_RVC_ACTIVITY_NAME)) {
                    setTopActivity(topActivity);
                }
                hideProjectionPopup(false);
                if (topActivity.equals(MediaConstants.PHONE_APPLICATION_PACKAGE_NAME)) {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED:
                mRequestedSourceType = (int) data;
                mRequestedShortcutSourceType = (int) data;
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED");
                getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
                getRadioHmiServiceInterface().setPresetHighlightIndex(MediaConstants.INVALID_POSITION);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_A2DP_STATUS_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_A2DP_STATUS_CHANGE received");
                HashMap<String, Integer> a2dpInfo = (HashMap<String, Integer>) data;
                int a2dpSourceType = a2dpInfo.get(A2DP_SOURCE);
                int a2dpStatus = a2dpInfo.get(A2DP_STATUS);
                TraceLog.log(Log.INFO, TAG, "a2dpSourceType :" + a2dpSourceType
                        + " a2dpStatus : " + a2dpStatus);
                getMediaHmiData().setIpodA2dpConnectionStatus(a2dpSourceType, a2dpStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE received");
                if (mSiriusxmToastNotification != null) {
                    mSiriusxmToastNotification.onNotifyIvsmAudioPlayCompleteEvent();
                } else {
                    TraceLog.log(Log.WARN, TAG, "SiriusxmToastNotification is null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_BUTTON_PRESSED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_PRESET_BUTTON_PRESSED");
                int applicationType = getMediaHmiData().getApplicationType();
                boolean isHmi = (applicationType == MediaConstants.ApplicationType.MEDIA_HMI);
                TraceLog.log(Log.INFO, TAG, "ApplicationType: " + applicationType);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_BUTTON_APP_DETAIL, "ApplicationType: " + applicationType);

                if (isHmi) {
                    presetKeyPressed(data);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_BUTTON_NOT_PRESSED);
                }
                TraceLog.exitLog();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT received");
                if (sxmPopupApplicationType()) {
                    NotificationCenterManager.getInstance(mContext).removeNotifications((List<String>) data);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_INBOX_MESSAGES:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_ALL_INBOX_MESSAGES received");
                if (sxmPopupApplicationType()) {
                    // For adding new notifications to Notification center after profile change.
                    NotificationCenterManager.getInstance(mContext).addAllNotifications((List<UserMessageInfo>) data);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP received");
                int visiblePopupReceiptNumber = getMediaHmiData().getActivePopupReceiptNumber();
                if (sxmPopupApplicationType()) {
                    if (mSiriusxmFullScreenNotifications != null) {
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_DISMISS_POPUP_ON_APP_STOP);
                        mSiriusxmFullScreenNotifications.dismissActivePopup(visiblePopupReceiptNumber);
                        TraceLog.log(Log.INFO, TAG, removePopup);
                    } else if (mSiriusxmToastNotification != null) {
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_DISMISS_POPUP_ON_APP_STOP);
                        mSiriusxmToastNotification.dismissActivePopup(visiblePopupReceiptNumber);
                        TraceLog.log(Log.INFO, TAG, "removed  SiriusxmToastNotifications");
                    } else {
                        mLogUtility.info(SiriusxmHmiLogIds.NO_POPUP_AVAILABLE_ON_APP_STOP);
                    }
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE:
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_DELETE:
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED:
                List<PresetInfo> presetInfoList = getRadioHmiServiceInterface().getPresetList();
                getRadioHmiData().setPresetList(presetInfoList);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_STATION_CHANGE received");
                StationInfo stationDataInfo = (StationInfo) data;
                if (stationDataInfo != null) {
                    TraceLog.log(Log.INFO, TAG,
                            "AIDL_NOTIFY_STATION_CHANGE stationInfo :" + stationDataInfo.toString());
                    getRadioHmiData().setRadioStationInfo(stationDataInfo);
                    updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            "Station info is null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO:
                SiriusxmPresetInfo presetInfo = (SiriusxmPresetInfo) data;
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_PRESET_GAME_EVENT_INFO received"
                        + presetInfo.toString());
                int applicationTypeValue = getMediaHmiData().getApplicationType();
                boolean isHmiValue = (applicationTypeValue == MediaConstants.ApplicationType.MEDIA_HMI);
                int frontActivityValue = getMediaHmiServiceInterface().getTopActivityName();
                boolean isFromAllPreset = getMediaHmiData().isSxmAllPresetActive();
                TraceLog.log(Log.INFO, TAG, "ApplicationType: " + applicationTypeValue
                        + "TopActivity: " + frontActivityValue + "isHmiValue: " + isHmiValue
                        + "isFromAllPreset:" + isFromAllPreset);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "ApplicationType" + applicationTypeValue);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "TopActivity" + frontActivityValue);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "isFromAllPreset" + isFromAllPreset);
                if (isHmiValue && (frontActivityValue == Constants.ScreenName.MEDIA
                        || (frontActivityValue == Constants.ScreenName.HOME && isFromAllPreset))) {
                    ServiceInterfaceManager.getInstance().getMediaHmiData()
                            .setSxmAllPresetActive(false);
                    SiriusxmGameScheduledPopup siriusxmGameScheduledPopup
                            = new SiriusxmGameScheduledPopup(mContext);
                    siriusxmGameScheduledPopup.showPopup(presetInfo.getChannelContent());
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "no game popup displayed");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT:
                if (data != null) {
                    HashMap<String, Integer> volumeLimitInfo = (HashMap<String, Integer>) data;
                    int volumeLimitStatus = volumeLimitInfo.get(VOLUME_LIMIT_STATUS);
                    int volumeLimitLevel = volumeLimitInfo.get(VOLUME_LIMIT_LEVEL);
                    MediaKeySenseManager.getInstance().setKeySenseVolumeLimitStatus(volumeLimitStatus);
                    if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_KS_VOL_LIMIT,
                                "volume status:" + volumeLimitStatus + "level:" + volumeLimitLevel);
                        if (volumeLimitStatus == Constants.KeySenseVolumeLimit.LIMIT
                                && MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            VolumePopupManager.getInstance().hideVolumePopup();
                            MediaKeySenseManager.getInstance().showKeySenseVolumeLimitPopup();
                        } else {
                            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT);
                            TraceLog.log(Log.INFO, TAG, "Key Sense Volume limit popup not shown");
                        }
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaLiveModel AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT data");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE:
                if (data != null) {
                    HashMap<String, Integer> sbrInfo = (HashMap<String, Integer>) data;
                    int muteStatus = sbrInfo.get(SBR_MUTE_STATUS);
                    mPresetMuteState = muteStatus;
                    int popupStatus = sbrInfo.get(SBR_POPUP_STATUS);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_NFY_KS_ENTMT_MUTE_STATE,
                            new Integer[]{muteStatus, popupStatus});
                    TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE status: "
                            + muteStatus);
                    MediaKeySenseManager.getInstance().setKeySenseEntertainmentMuteStatus(muteStatus);
                    if (popupStatus == Constants.PopupStatus.SHOW
                            && appType == MediaConstants.ApplicationType.MEDIA_HMI) {
                        if (muteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            VolumePopupManager.getInstance().hideVolumePopup();
                        }
                        MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaLiveModel AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE data");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_AUTH_STATE_CHANGED data");
                if (data != null) {
                    boolean authState = (Boolean) data;
                    getMediaHmiData().setAlexaAuthState(authState);
                    sourceType = Constants.SourceType.ALEXA;
                    ShortcutData shortcutData = getShortcutData(sourceType);
                    if (shortcutData != null) {
                        String shortcutId = shortcutData.getShortcutId();
                        String widgetSize = shortcutData.getWidgetSize();
                        if (shortcutId != null && !shortcutId.isEmpty()) {
                            updateShortcutStatus(sourceType, shortcutId, widgetSize);
                        }
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaLiveModel updateShortcutStatus shortcutData");
                    }
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LOCALE_CHANGE:
                mLogUtility.info(MediaHmiLogIds.MEDIA_NOTIFY_LOCALE_CHANGE_CALLED);
                TraceLog.log(Log.INFO, TAG, " AIDL_NOTIFY_LOCALE_CHANGE updateStatusBar");
                updateStatusBarOnLocaleChange();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_KEYSENSE_POPUP:
                if ((int) data == RadioConstants.KeySenseMuteStatus.MUTE_ON
                        && appType == MediaConstants.ApplicationType.MEDIA_HMI) {
                    mLogUtility.info(DabHmiLogIds.RADIO_KEYSENSE_POPUP_IS_SHOWN);
                    TraceLog.log(Log.INFO, TAG, " RADIO_KEYSENSE_POPUP_IS_SHOWN");
                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
                mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_KEY_SENSE_POPUP, "",
                        "Change list event");
                if ((int) data == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON
                        && appType == MediaConstants.ApplicationType.MEDIA_HMI) {
                    TraceLog.log(Log.INFO, TAG, " RADIO_KEYSENSE_POPUP_IS_SHOWN");
                    mLogUtility.info(SiriusxmHmiLogIds.AIDL_NOTIFY_SIRIUSXM_KEY_SENSE_POPUP_SHOWN);
                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE:
                mLogUtility.info(MediaHmiLogIds.MEDIA_NOTIFY_CONFIGURATION_CHANGE);
                TraceLog.log(Log.INFO, TAG, " AIDL_NOTIFY_CONFIGURATION_CHANGE updateStatusBar");
                updateStatusBarOnLocaleChange();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATUS_BAR_UPDATE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_STATUS_BAR_UPDATE received");
                int channelNumber = (int) data;
                if (isStatusBarUpdateSupported()) {
                    int currentSourceType = getMediaHmiData().getCurrentSourceStateData().getSourceType();
                    if (currentSourceType == Constants.SourceType.SIRIUS_XM) {
                        new Handler().post(() -> updateSxmStatusBar(channelNumber, mContext, true));
                    }
                }
                break;

            default:
                TraceLog.log(TAG, "default case");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide the DD popup.
     */
    private void hideDdPopup(int judgementType, int judgementState) {
        TraceLog.entryLog();
        int currentJudgementType = getMediaHmiData().getJudgementType();
        if (judgementType == currentJudgementType) {
            int applicationType = getMediaHmiData().getApplicationType();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_HIDE_DD_STATE,
                    new Integer[]{applicationType, mTopActivity});
            if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI
                    && judgementState == Constants.JudgmentState.NOT_RESTRICTED) {
                boolean isDdPopupVisible = MediaPopupManager.getInstance().isPopupVisible(
                        MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                TraceLog.log(Log.INFO, TAG, "MediaLiveModel isDdPopupVisible" + isDdPopupVisible
                        + "currentJudgementType" + currentJudgementType);
                if (isDdPopupVisible) {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Judgement type is other than 1 and 4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove all status bars.
     */
    private void removeAllStatusBars() {
        removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
        removeStatusBar(MediaConstants.MediaStatusBarType.ANNOUNCEMENT);
        removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
        removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
        removeStatusBar(MediaConstants.MediaStatusBarType.CARLIFE);
        removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
    }

    /**
     * @brief Method to remove all status bars without checking added status.
     */
    private void removeAllStatusBarsWithoutStatus() {
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.ANNOUNCEMENT);
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.NO_DEVICE);
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.SONG_INFO);
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.CARLIFE);
        removeStatusBarWithoutStatus(MediaConstants.MediaStatusBarType.PROJECTION);
    }

    /**
     * @brief Method to check projection is connected.
     * @return boolean : true if projection connected.
     */
    private boolean isProjectionConnected() {
        TraceLog.entryLog();
        boolean isProjection = false;
        int connectionStatus = Constants.ConnectionStatus.CONNECTED;
        if ((getMediaHmiData().getConnectionStatusData(Constants.SourceType.AA_PROJECTION)
                == connectionStatus)
                || (getMediaHmiData().getConnectionStatusData(Constants.SourceType.CP_PROJECTION)
                == connectionStatus)
                || (getMediaHmiData().getConnectionStatusData(Constants.SourceType.CL_PROJECTION)
                == connectionStatus)) {
            isProjection = true;
        }
        TraceLog.exitLog();
        return  isProjection;
    }

    /**
     * @brief Method to set preset when ExternalInputKey is pressed.
     * @param data : Service event data.
     */
    private void presetKeyPressed(Object data) {
        if (mPresetMuteState == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_MEDIA_LIVE_MODEL_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
        } else {
            PresetInfo presetInfo;
            Bundle bundleData = (Bundle) data;
            int externalKey = bundleData.getInt(MediaConstants.BUNDLE_EXTERNAL_KEY);
            int highlightedindex = getRadioHmiServiceInterface().getPresetHighlightIndex();
            List<PresetInfo> presetManagerInfoList;
            TraceLog.log(Log.INFO, TAG, "Preset hardkey details ExternalKey: " + externalKey
                    + "Highlighted index: " + highlightedindex);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_HARDKEY_INFO, "External key: " + externalKey
                    + "Highlighted index: " + highlightedindex);
            if (getRadioHmiServiceInterface() != null) {
                presetManagerInfoList = getRadioHmiServiceInterface().getPresetList();
                getRadioHmiData().setPresetList(presetManagerInfoList);
            } else {
                presetManagerInfoList = getRadioHmiData().getPresetList();
            }
            // For PresetAdvance/ Right button of SWC.
            if (externalKey == SiriusxmConstants.PresetHardKeys.LEFT) {
                presetInfo = findPreviousPresetItem(highlightedindex, presetManagerInfoList);
            } else {
                presetInfo = findNextPresetItem(highlightedindex, presetManagerInfoList);
            }
            if (presetInfo != null) {
                tunePreset(presetInfo);
            } else {
                TraceLog.log(Log.WARN, TAG, "PresetInfo inside PresetKeyPressed is null");
            }
        }
    }

    /**
     * @brief  This method will call when preset advance button pressed.
     * @param currentPresetIndex : Current index.
     * @param presetInfoList     : List of type PresetInfo.
     * @return PresetInfo        : Object of PresetInfo.
     */
    private PresetInfo findNextPresetItem(int currentPresetIndex, List<PresetInfo> presetInfoList) {
        boolean isPresetSelected = false;
        PresetInfo presetInfo = null;
        if (currentPresetIndex != SiriusxmConstants.INVALID_VALUE && presetInfoList != null) {
            // Adding one plus to int manually because of db variation.
            currentPresetIndex++;

            for (int position = currentPresetIndex; position < presetInfoList.size(); position++) {
                if (presetInfoList.get(position).getSourceType() != SiriusxmConstants.INVALID_VALUE
                        && SiriusxmUtils.handleTeamAndChannelAvailability(presetInfoList.get(position))) {
                    presetInfo = presetInfoList.get(position);
                    getRadioHmiServiceInterface().setPresetHighlightIndex(position);
                    getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(position);
                    isPresetSelected = true;
                    break;
                } else {
                    isPresetSelected = false;
                }
            }
            String presetInfoDetail = (presetInfo != null) ? presetInfo.toString() : null;
            int presetSourceType = (presetInfo != null) ? presetInfo.getSourceType() : MediaConstants.INVALID_POSITION;
            TraceLog.log(Log.INFO, TAG, "Next index: " + currentPresetIndex
                    + "Next presetInfo: " + presetInfoDetail + "Source type: " + presetSourceType);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HARDKEY_NEXT_PRESET, "Next index: " + currentPresetIndex
                    + "Nextpreset: " + presetInfoDetail + "SourceType: " + presetSourceType);
        }
        presetInfo = checkPresetListItemEmpty(isPresetSelected, presetInfoList, presetInfo, true);
        return presetInfo;
    }

    /**
     * @brief  This method will call when IPC left button pressed.
     * @param currentPresetIndex : Current mPresetIndex.
     * @param presetList         : List of type PresetInfo.
     * @return PresetInfo        : Object of PresetInfo.
     */
    private PresetInfo findPreviousPresetItem(int currentPresetIndex, List<PresetInfo> presetList) {
        boolean isPresetSelected = false;
        PresetInfo presetItem = null;
        if (currentPresetIndex != SiriusxmConstants.INVALID_VALUE && presetList != null) {
            currentPresetIndex--;
            if (currentPresetIndex < SiriusxmConstants.ZERO_VALUE) {
                currentPresetIndex = presetList.size() - SiriusxmConstants.ONE_VALUE;
            }
            for (int position = currentPresetIndex; position >= SiriusxmConstants.ZERO_VALUE; position--) {
                if (presetList.get(position).getSourceType() != SiriusxmConstants.INVALID_VALUE
                        && SiriusxmUtils.handleTeamAndChannelAvailability(presetList.get(position))) {
                    presetItem = presetList.get(position);
                    getRadioHmiServiceInterface().setPresetHighlightIndex(position);
                    getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(position);
                    isPresetSelected = true;
                    break;
                } else {
                    isPresetSelected = false;
                }
            }
            String presetInfoDetail = (presetItem != null) ? presetItem.toString() : null;
            int presetSourceType = (presetItem != null) ? presetItem.getSourceType() : MediaConstants.INVALID_POSITION;
            TraceLog.log(Log.INFO, TAG, "Prev index: " + currentPresetIndex
                    + "Prev presetInfo: " + presetInfoDetail + "Source type: " + presetSourceType);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HARDKEY_PREV_PRESET, "Prev index: " + currentPresetIndex
                    + "Prevpreset: " + presetInfoDetail + "SourceType: " + presetSourceType);
        }
        presetItem = checkPresetListItemEmpty(isPresetSelected, presetList, presetItem, false);
        return presetItem;
    }


    /**
     * @brief Method to check first preset item to highlight.
     * @param isPresetSelected  : Flag to check if preset is already selected.
     * @param presetList        : All preset list.
     * @param presetItem        : Next preset item.
     * @param isTraverseRight   : Boolean to check whether to traverse right or left.
     * @return PresetInfo       : Object of presetList.
     */
    private PresetInfo checkPresetListItemEmpty(boolean isPresetSelected, List<PresetInfo> presetList,
                                                PresetInfo presetItem, boolean isTraverseRight) {
        if (!isPresetSelected && presetList != null) {
            int highlightPos;
            int lastPosition = presetList.size() - SiriusxmConstants.ONE_VALUE;
            for (int position = SiriusXmConstants.INDEX_ZERO; position < presetList.size(); position++) {
                if (isTraverseRight) {
                    presetItem = presetList.get(position);
                    highlightPos = position;
                } else {
                    presetItem = presetList.get(lastPosition - position);
                    highlightPos = lastPosition - position;
                }
                int sourceType = presetList.get(highlightPos).getSourceType();
                if (sourceType != SiriusxmConstants.INVALID_VALUE
                        && SiriusxmUtils.handleTeamAndChannelAvailability(presetList.get(highlightPos))) {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CHECKEMPTY_LIST_HIGHLIGHT_POS, highlightPos);
                    getRadioHmiServiceInterface().setPresetHighlightIndex(highlightPos);
                    getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(highlightPos);
                    isPresetSelected = true;
                    break;
                } else {
                    isPresetSelected = false;
                }
            }
        }
        if (!isPresetSelected) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CHECKEMPTY_LIST_HIGHLIGHT_POS_INVALID,
                    MediaConstants.INVALID_POSITION);
            getRadioHmiServiceInterface().setPresetHighlightIndex(MediaConstants.INVALID_POSITION);
            getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(MediaConstants.INVALID_POSITION);
        }
        return presetItem;
    }

    /**
     * @brieg Method to tune preset channel.
     * @param presetInfo : Instance of PresetInfo class.
     */
    private void tunePreset(PresetInfo presetInfo) {
        SourceStateInfo sourceState = getMediaHmiServiceInterface().getCurrentSourceState();
        ChannelContent channelContent;
        if (presetInfo != null && presetInfo.getPresetIndex() > MediaConstants.CONST_ZERO
                && presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
            channelContent = presetInfo.getChannelContent();
            tuneToSiriusPreset(channelContent, sourceState, presetInfo);
            getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(false);
            getRadioHmiData().setLowestIndexPreset(false);
        } else if (presetInfo != null && presetInfo.getPresetIndex() > MediaConstants.CONST_ZERO
                && presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_RADIO && presetInfo.getId() != null) {
            tuneToRadioPreset(sourceState, presetInfo);
        } else {
            TraceLog.log(Log.WARN, TAG, "PresetInfo null");
        }
        sendCallbackToFragment(presetInfo);
    }

    /**
     * @brief Method to tune SiriusXm preset channels.
     * @param channelContent : Instance of ChannelContent.
     * @param sourceState    : Instance of SourceState.
     * @param presetInfo     : Instance of PresetInfo.
     */
    private void tuneToSiriusPreset(ChannelContent channelContent, SourceStateInfo sourceState,
                                    PresetInfo presetInfo) {
        if (channelContent != null && !channelContent.isMature()) {
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                if (currentSource != Constants.SourceType.SIRIUS_XM) {
                    getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
                }
            }
            getSiriusxmHmiServiceInterface().tunePresetWithKey(presetInfo.getPresetKey());
        }
    }

    /**
     * @brief Method to tune Radio preset channels.
     * @param sourceState : Instance of SourceStateInfo.
     * @param presetInfo  : Instance of PresetInfo.
     */
    private void tuneToRadioPreset(SourceStateInfo sourceState, PresetInfo presetInfo) {
        StationIdInfo stationIdInfo = presetInfo.getId();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != stationIdInfo.getBand()) {
                getMediaHmiServiceInterface().switchSource(stationIdInfo.getBand());
            }
        }
        getRadioHmiServiceInterface().tunePreset(presetInfo.getPresetIndex(), stationIdInfo);
    }

    /**
     * @brief Method to send callback to Fragments
     * @param presetInfo : Instance of PresetInfo class.
     */
    private void sendCallbackToFragment(PresetInfo presetInfo) {
        if (presetInfo != null) {
            String message = "index: " + presetInfo.getPresetIndex() + ",stationIdInfo: " + presetInfo.getId()
                    + ",presetKey: " + presetInfo.getPresetKey() + ",band: "
                    + presetInfo.getBand() + ",freq: " + presetInfo.getFrequency()
                    + ",sourceType: " + presetInfo.getSourceType();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HARDKEY_PRESET_DETAILS, message);
            TraceLog.log(Log.INFO, TAG, message);
        }
        if (presetInfo != null && presetInfo.getSourceType() != MediaConstants.INVALID_POSITION) {
            ServiceEventHandler serviceEventHandler = ServiceInterfaceManager.getInstance().getServiceHandler();
            Message msg = serviceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ADVANCE_PRESSED,
                    getRadioHmiData().getHighLightedIndex());
            serviceEventHandler.sendMessage(msg);
        } else {
            // Invalid tone
            getRadioHmiServiceInterface().playConfirmationTone(MediaConstants.ConfirmationTones
                    .CONFIRMATION_TONE_TWO);
        }
    }

    /**
     * @brief Method to update the current connection info to the local model.
     * @param connectionInfo : deviceConnectionInfo.
     */
    private void updateDeviceConnectionInfo(DeviceConnectionInfo connectionInfo) {
        int connectedSourceId = connectionInfo.getSourceType();
        int connectionStatus = connectionInfo.getConnectionStatus();
        // Cancel fast seek or seek, if USB or AUX is connected while auto play mode is on.
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                && (connectedSourceId == Constants.SourceType.USB1
                || connectedSourceId == Constants.SourceType.USB2
                || connectedSourceId == Constants.SourceType.AUX)
                && getServiceInterfaceManager().getMediaHmiSettingsServiceInterface()
                .getAutoPlaySettings() == Constants.AutoPlayStatus.AUTO_PLAY_ON) {
            if (getRadioHmiData().getSeekProgress()) {
                getRadioHmiServiceInterface().cancelSeek();
                getRadioHmiData().setSeekProgress(false);
            }
            if (getRadioHmiData().getFastseekProgress()) {
                getRadioHmiServiceInterface().cancelTuneScan();
                getRadioHmiData().setFastSeekProgress(false);
                getRadioHmiData().setCancelSeek(true);
            }
        }
        // Change the current source state in data class when connection status changes
        SourceStateInfo currentSourceState = getMediaHmiData().getCurrentSourceStateData();
        if (currentSourceState != null) {
            int currentSourceType = currentSourceState.getSourceType();
            if (connectedSourceId == currentSourceType) {
                currentSourceState =
                        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                                .getCurrentSourceState();
                getMediaHmiData().setCurrentSourceStateData(currentSourceState);
                if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                    // clear previous track data
                    getMediaHmiData().setCurrentTrackData(null);
                    getMediaHmiData().setAlbumArtData(MediaConstants.EMPTY_STRING);
                    getMediaHmiData().resetMediaProgressTime();
                } else if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        && connectedSourceId == Constants.SourceType.BTA) {
                    MediaHmiData mediaHmiData = getMediaHmiData();
                    if (mediaHmiData != null) {
                        mediaHmiData.setShuffleStatus(getMediaHmiServiceInterface()
                                .getShuffleStatus());
                        mediaHmiData.setRepeatStatus(getMediaHmiServiceInterface()
                                .getRepeatStatus());
                    } else {
                        TraceLog.log(Log.WARN, TAG, "updateDeviceConnectionInfo:mediaHmiData is null");
                    }

                } else {
                    TraceLog.log(Log.INFO, TAG, "updateDeviceConnectionInfo : not handled ");
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "currentSourceState is null ");
        }
    }

    /**
     * @brief Get instance of live model.
     * @return MediaLiveModelImpl: Instance of MediaLiveModelImpl
     */
    public static synchronized MediaLiveModelImpl getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaLiveModelImpl();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to update added shortcut status after it's added to the widget.
     * @param sourceType : source type.
     * @param context : context of the application.
     * @param shortcutId : shortcut id.
     * @param widgetSize : widgetSize.
     */
    public void updateSourceConnection(int sourceType, Context context, String shortcutId, String widgetSize) {
        TraceLog.entryLog();
        MediaHmiServiceInterface mInterface = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface();
        if (mInterface != null && shortcutId != null && context != null) {
            updateShortcutStatus(sourceType, shortcutId, widgetSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to registers required events for HMI on background.
     */
    private void registerEvents() {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ARTIST_AND_SONG_NOTIFICATION).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_CHANGE_STATE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_VOLUME_LEVEL).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_START_ANNOUNCEMENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ADD_PENDING_ANNOUNCEMENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_END_ANNOUNCEMENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_A2DP_STATUS_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_BUTTON_PRESSED).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_INBOX_MESSAGES).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_POPUP_DATA).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_DELETE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_LOCALE_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_KEYSENSE_POPUP).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE).register(this);
        ServiceInterfaceManager.getInstance().getServiceEventManager().getObservable(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATUS_BAR_UPDATE).register(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise the HMI data class with urgent values
     * @param isMediaInitialized : is media service initialized
     */
    private void initializeHmiData(boolean isMediaInitialized) {
        TraceLog.entryLog();
        if (isMediaInitialized) {
            // Get the urgent status from Service

            MediaHmiServiceInterface mediaHmiServiceInterface =
                    getServiceInterfaceManager().getMediaHmiServiceInterface();
            int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
            if (mediaHmiServiceInterface != null) {
                VehicleConfig vehicleConfig = mediaHmiServiceInterface.getVehicleConfiguration();
                if (vehicleConfig !=  null) {
                    mVehicleModel = vehicleConfig.getVehicleModel();
                    int keySenseMuteStatus = Constants.MuteState.OFF;
                    if (TextUtils.equals(mVehicleModel, Constants.VehicleModelString.RU)) {
                        keySenseMuteStatus = mediaHmiServiceInterface.getKeySenseMuteStatus();
                    }
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LVE_MDL_INT_HMI_DATA_MUTE_STATUS,
                            "Vehicle model:" + mVehicleModel + "MuteStatus:" + keySenseMuteStatus);
                    MediaKeySenseManager.getInstance().setKeySenseEntertainmentMuteStatus(keySenseMuteStatus);
                    if (vehicleConfig.getAlexaPresence() == Constants.AlexaPresence.PRESENT) {
                        getMediaHmiData().setAlexaAuthState(mediaHmiServiceInterface.isAlexaLinked());
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "initializeHmiData vehicleConfig is null");
                }
                emergencyCallStatus = mediaHmiServiceInterface.getEmergencyCallStatus();
                MediaInitData mediaInitData = mediaHmiServiceInterface.getMediaInitData();
                TraceLog.log(Log.INFO, TAG, "mediaInitData : " + mediaInitData);
                TraceLog.log(Log.INFO, TAG, "vehicleConfig : " + vehicleConfig);
                getMediaHmiData().setPhoneCallActive(mediaHmiServiceInterface.isPhoneCallActive());
                getMediaHmiData().setEmergencyCallStatus(emergencyCallStatus);
                getMediaHmiData().setJudgementState(mediaHmiServiceInterface.getJudgementState(
                        Constants.JudgmentType.TYPE_4), Constants.JudgmentType.TYPE_4);
                getMediaHmiData().setJudgementState(mediaHmiServiceInterface.getJudgementState(
                        Constants.JudgmentType.TYPE_1), Constants.JudgmentType.TYPE_1);
                SourceStateInfo sourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
                if (sourceStateInfo != null) {
                    boolean isRadioSource = (sourceStateInfo.getSourceType()
                            == Constants.SourceType.RADIO_AM)
                            || (sourceStateInfo.getSourceType()
                            == Constants.SourceType.RADIO_FM)
                            || (sourceStateInfo.getSourceType()
                            == Constants.SourceType.DAB);
                    if (isRadioSource) {
                        getRadioHmiServiceInterface().getCurrentStationInfo();
                    }
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mediaHmiServiceInterface is null");
            }

            MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface =
                    getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
            if (mediaHmiSettingsServiceInterface != null) {
                MediaSettingsValues mediaSettingsValues = mediaHmiSettingsServiceInterface
                        .getCurrentSettings();
                TraceLog.log(Log.INFO, TAG, "mediaSettingsValues : " + mediaSettingsValues);
            } else {
                TraceLog.log(Log.WARN, TAG, "mediaHmiSettingsServiceInterface is null");
            }
            if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LVE_MDL_INT_HMI_APPS_SCREEN);
                mDisableAppList.clear();
                handleBtShortcutOnEmergencyCall(emergencyCallStatus);
                handleSourceConnectionForAppsScreen(Constants.SourceType.USB1);
                handleSourceConnectionForAppsScreen(Constants.SourceType.USB2);
                handleSourceConnectionForAppsScreen(Constants.SourceType.AUX);
                handleProjectionConnectionForAppsScreen(Constants.SourceType.CP_PROJECTION);
                handleProjectionConnectionForAppsScreen(Constants.SourceType.AA_PROJECTION);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Media service is not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise the sxm HMI data class.
     */
    private void initializeSxmHmiData()  {
        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA);
        int[] fallBackStatus = getSiriusxmHmiServiceInterface().getFallBackStatus();
        try {
            getSiriusHmiData().setCurrentChannelInfo(getSiriusxmHmiServiceInterface().getCurrentChannelInfo());
            // For setting current channel index for direct tune CACDF-113342
            getSiriusHmiData().setCurrentChannelIndex(getSiriusxmHmiServiceInterface().getCurrentChannelIndex());
            // For setting current channel availability for direct tune CACDF-113342
            if (fallBackStatus != null && fallBackStatus.length >= MediaConstants.CONST_FOUR) {
                getSiriusHmiData().setCurrentChannelAvailability(SiriusxmUtils
                        .convertToBoolean(fallBackStatus[MediaConstants.CONST_FOUR]));
            }
            boolean channelAvailability = getSiriusHmiData().getCurrentChannelAvailability();
            int channelIndex =  getSiriusHmiData().getCurrentChannelIndex();
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA_CHANNEL_AVAILABILITY,
                    channelAvailability);
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA_CHANNEL_INDEX,
                    channelIndex);
            getSiriusHmiData().setFilteredChannelList(getServiceInterfaceManager()
                    .getSiriusxmServiceInterface().getChannelList());
            // For setting all channel list to hmi data.
            getSiriusHmiData().setChannelList(getServiceInterfaceManager()
                    .getSiriusxmServiceInterface().getAllChannelList());
            // For setting signal status to hmi data.
            boolean signalAvailability = getServiceInterfaceManager()
                    .getSiriusxmServiceInterface().getCurrentSignalAvailability();
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA_CHANNEL_AVAILABILITY,
                    signalAvailability);
            TraceLog.log(Log.INFO, TAG, "Siriusxm signal availability : " + signalAvailability);
            getSiriusHmiData().setSignalState(signalAvailability);
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "RemoteException "
                    + exception);
        }
        getSiriusHmiData().clearBrowseHmiData();
    }

    /**
     * @brief  Method to get the singleton instance of service interface class.
     * @return ServiceInterfaceManager : Service interface manager singleton instance.
     */
    private ServiceInterfaceManager getServiceInterfaceManager() {
        return ServiceInterfaceManager.getInstance();
    }

    /**
     * @brief  Method return media hmi data instance.
     * @return MediaHmiData : media hmi data instance.
     */
    private MediaHmiData getMediaHmiData() {
        return getServiceInterfaceManager().getMediaHmiData();
    }

    /**
     * @brief  Method return radio hmi data instance.
     * @return RadioHmiData : radio hmi data instance.
     */
    private RadioHmiData getRadioHmiData() {
        return getServiceInterfaceManager().getRadioHmiData();
    }

    /**
     * @brief  Method return sirius hmi data instance.
     * @return RadioHmiData : Sirius hmi data instance.
     */
    private SiriusxmHmiData getSiriusHmiData() {
        return getServiceInterfaceManager().getSiriusHmiData();
    }

    /**
     * @brief  Method return the media service interface.
     * @return MediaHmiServiceInterface : media hmi service interface.
     */
    private MediaHmiServiceInterface getMediaHmiServiceInterface() {
        return getServiceInterfaceManager().getMediaHmiServiceInterface();
    }

    /**
     * @brief  Method return the radio service interface.
     * @return RadioHmiServiceInterface : media hmi service interface.
     */
    private RadioHmiServiceInterface getRadioHmiServiceInterface() {
        return getServiceInterfaceManager().getRadioHmiServiceInterface();
    }

    /**
     * @brief  Method return the radio service interface.
     * @return SiriusxmHmiServiceInterface : siriusxm hmi service interface.
     */
    private SiriusxmHmiServiceInterface getSiriusxmHmiServiceInterface() {
        return getServiceInterfaceManager().getSiriusxmHmiServiceInterface();
    }

    /**
     * @brief Method to  handle BtShortcut On EmergencyCall
     * @param emergencyCallStatus : emergency call status
     */
    private void handleBtShortcutOnEmergencyCall(int emergencyCallStatus) {
        TraceLog.entryLog();
        String shortcutId = getShortcutId(Constants.SourceType.BTA, getShortcutLists());
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_HNDL_BT_SRTCT, applicationType);
        if (shortcutId != null && mContext != null
                && applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            Drawable sourceDrawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_source_shortcut_bluetooth_selector);
            Drawable btShortcutDrawable;
            if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                btShortcutDrawable = MediaUtils.updateDrawableState(sourceDrawable,
                        MediaConstants.CONST_FALSE, MediaConstants.CONST_TRUE);
            } else {
                btShortcutDrawable = MediaUtils.updateDrawableState(sourceDrawable,
                        MediaConstants.CONST_TRUE, MediaConstants.CONST_FALSE);
            }
            chooseShortcutStateOnEmergencyCall(btShortcutDrawable, shortcutId, emergencyCallStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to choose shortcut state on emergency call
     * @param btShortcutDrawable : btShortcutDrawable
     * @param shortcutId : shortcutId
     * @param emergencyCallStatus : emergencyCallStatus
     */
    private void chooseShortcutStateOnEmergencyCall(Drawable btShortcutDrawable, String shortcutId,
                                                    int emergencyCallStatus) {
        if (btShortcutDrawable != null) {
            Icon btShortcutIcon = MediaUtils.getIconFromDrawable(btShortcutDrawable);
            String shortcutName = ShortcutSelectionActionFragment.getShortcutName(Constants
                    .SourceType.BTA, mContext, Constants.DeviceType.NONE);
            if (TextUtils.isDigitsOnly(shortcutId)) {
                int shortcutIdNew = Integer.parseInt(shortcutId);
                if (emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                    MediaShortcutProvider.getInstance().updateShortcut(mContext, shortcutIdNew,
                            shortcutName, btShortcutIcon, Constants.SourceType.BTA,
                            MediaConstants.CONST_TRUE);
                } else {
                    MediaShortcutProvider.getInstance().updateShortcut(mContext, shortcutIdNew,
                            shortcutName, btShortcutIcon, Constants.SourceType.BTA,
                            MediaConstants.CONST_FALSE);
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_SHCT_ID_INVALID);
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_HNDL_BT_SRTCUT_ON_ENCY_CALL,
                    "handleBtShortcutOnEmergencyCall:btShortcutDrawable is null");
            TraceLog.log(TAG, "btShortcutDrawable icon is null");
        }
    }

    /**
     * @brief Method to remove un available short cuts from widget.
     * @param sources : source type list
     */
    private void removeUnAvailableShortcuts(int[] sources) {
        TraceLog.entryLog();
        MediaHmiServiceInterface mediaHmiServiceInterface = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface();
        if (mediaHmiServiceInterface != null) {
            List<ShortcutData> shortcuts = mediaHmiServiceInterface.getShortcuts();
            List<Integer> arrayList = Arrays.stream(sources).boxed().collect(Collectors.toList());
            if (shortcuts != null) {
                for (int i = 0; i < shortcuts.size(); i++) {
                    ShortcutData shortcutData = shortcuts.get(i);
                    if (shortcutData != null && !arrayList.contains(shortcutData.getSourceType())) {
                        deleteShortcuts(shortcutData.getShortcutId());
                        mediaHmiServiceInterface.removeShortcut(shortcutData.getShortcutId());
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove shortcut from widget list.
     */
    private void deleteShortcuts(String shortcutId) {
        TraceLog.entryLog();
        new Handler().post(() -> {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(mContext);
            Bundle bundle = new Bundle();
            bundle.putBoolean(MediaConstants.KEY_DELETE_SHORTCUT, true);
            bundle.putBoolean(MediaConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
            appWidgetManager.updateAppWidgetOptions(Integer.parseInt(shortcutId), bundle);
            appWidgetManager.updateAppWidget(Integer.parseInt(shortcutId), null);
            TraceLog.log(Log.INFO, TAG, "shortcutId :" + shortcutId);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LIVE_MDL_IMPL_DELETED_SHORTCUTS,
                    "shortcutId : " + shortcutId);
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update all shortcut status for enabling and disabling click event.
     * @param sources : source type list
     */
    private void updateShortcutStatus(int... sources) {
        TraceLog.entryLog();
        if (!mIsShortcutStatusUpdated) {
            updateProjectionDevices();
            List<ShortcutData> shortcutLists = getShortcutLists();
            MediaShortcutProvider.getInstance().isDataCorrupted(mContext, shortcutLists);
            for (int source : sources) {
                TraceLog.log(TAG, "source [" + source + " ] ");
                ShortcutData shortcutData = getShortcutData(source);
                if (shortcutData != null) {
                    String shortcutId = shortcutData.getShortcutId();
                    String widgetSize = shortcutData.getWidgetSize();
                    if (shortcutId != null && !shortcutId.isEmpty()) {
                        updateShortcutStatus(source, shortcutId, widgetSize);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaLiveModel updateShortcutStatus shortcutData");
                }
            }
            mIsShortcutStatusUpdated = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update shortcut status for enabling and disabling click event.
     * @param connectionInfo : device connection info.
     */
    private void updateShortcutStatus(DeviceConnectionInfo connectionInfo) {
        TraceLog.entryLog();
        if (connectionInfo != null) {
            int sourceType = connectionInfo.getSourceType();
            ShortcutData shortcutData = getShortcutData(sourceType);
            if (shortcutData != null) {
                String shortcutId = shortcutData.getShortcutId();
                String widgetSize = shortcutData.getWidgetSize();
                if (shortcutId != null && !shortcutId.isEmpty()) {
                    updateShortcutStatus(sourceType, shortcutId, widgetSize);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaLiveModel updateShortcutStatus-connectionInfo shortcutData");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to toggle shortcut status.
     * @param sourceType : source type.
     * @param shortcutId : shortcut id.
     * @param widgetSize : widgetSize.
     */
    private void updateShortcutStatus(int sourceType, String shortcutId, String widgetSize) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        boolean isDisabled = MediaConstants.CONST_FALSE;
        if (shortcutId != null && mContext != null
                && applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            int connectionStatus = getMediaHmiData().getConnectionStatusData(sourceType);
            int emergencyCallStatus = getMediaHmiData().getEmergencyCallStatus();
            boolean isAlexaLinked = getMediaHmiData().isAlexaLinked();
            boolean status = connectionStatus == Constants.ConnectionStatus.CONNECTED;
            if (sourceType == Constants.SourceType.BTA
                    && emergencyCallStatus == Constants.EPhoneCallStatus.STARTED) {
                status = MediaConstants.CONST_TRUE;
                isDisabled = MediaConstants.CONST_TRUE;
            } else if ((sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2)
                    && getMediaHmiData().getProjectionType(sourceType) != Constants.ProjectionType.NONE) {
                status = MediaConstants.CONST_FALSE;
            } else if (sourceType == Constants.SourceType.CP_PROJECTION
                    || sourceType == Constants.SourceType.AA_PROJECTION) {
                status = MediaConstants.CONST_TRUE;
                if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                    isDisabled = CONST_TRUE;
                }
            } else if (sourceType == Constants.SourceType.ALEXA) {
                status = MediaConstants.CONST_TRUE;
                if (!isAlexaLinked) {
                    isDisabled = CONST_TRUE;
                }
            } else if (sourceType == Constants.SourceType.CL_PROJECTION
                    || sourceType == Constants.SourceType.BTA
                    || !MediaUtils.isMediaSource(sourceType)) {
                status = MediaConstants.CONST_TRUE;
            } else if (!getAvailabilityStatus(sourceType)) {
                status = MediaConstants.CONST_TRUE;
            } else {
                TraceLog.log(Log.INFO, TAG, "toggleShortcutAvailability default status updated");
            }
            int judgementType = getMediaHmiData().getJudgementType();
            int state = getMediaHmiData().getJudgementState(judgementType);
            boolean isDriveDistraction = false;
            if (state == Constants.JudgmentState.RESTRICTED) {
                isDriveDistraction = true;
            }
            int deviceType = getMediaHmiData().getConnectedDeviceType(sourceType);
            if (TextUtils.isDigitsOnly(shortcutId)) {
                int newShortcutId = Integer.parseInt(shortcutId);
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(mContext);
                if (isDriveDistraction
                        && MediaShortcutProvider.getInstance().isInEditMode(newShortcutId, appWidgetManager)) {
                    isDisabled = true;
                }
                String sourceName = ShortcutSelectionActionFragment.getShortcutName(sourceType,
                        mContext, deviceType);
                Drawable sourceDrawable = MediaUtils.getShortcutSourceImage(sourceType, deviceType,
                        mContext, status, isDisabled);
                Icon icon = MediaUtils.getIconFromDrawable(sourceDrawable);
                MediaShortcutProvider.getInstance().updateShortcut(mContext,
                        newShortcutId, sourceName, icon, sourceType, status, isDisabled, widgetSize);
            }
            TraceLog.log(Log.INFO, TAG, "toggleShortcutAvailability: sourceType = [" + sourceType + "],"
                    + "shortcutId = [" + shortcutId + "]");
        } else {
            TraceLog.log(Log.INFO, TAG, "toggleShortcutAvailability event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check shortcut availability status.
     * @param source : source type.
     * @return true if shortcut can be toggled.
     */
    private boolean getAvailabilityStatus(int source) {
        return MediaUtils.isMediaSource(source);
    }

    /**
     * @brief Method to get selected shortcut id form source type.
     * @param sourceType : source type.
     * @return shortcut id.
     */
    private String getShortcutId(int sourceType, List<ShortcutData> shortcuts) {
        TraceLog.entryLog();
        String shortcutId = null;
        if (shortcuts != null) {
            for (int i = 0; i < shortcuts.size(); i++) {
                ShortcutData shortcutData = shortcuts.get(i);
                if (sourceType == shortcutData.getSourceType()) {
                    shortcutId = shortcutData.getShortcutId();
                    TraceLog.log(TAG, "getShortcutId sourceType : " + sourceType + " shortcutID : " + shortcutId);
                    break;
                }
            }
        }
        TraceLog.exitLog();
        return shortcutId;
    }

    /**
     * @brief Method to get shortcut data form source type.
     * @param sourceType : source type.
     * @return shortcut data.
     */
    public ShortcutData getShortcutData(int sourceType) {
        TraceLog.entryLog();
        List<ShortcutData> shortcuts = getShortcutLists();
        ShortcutData shortcutData = null;
        if (shortcuts != null) {
            for (int i = MediaConstants.INDEX_ZERO; i < shortcuts.size(); i++) {
                if (sourceType == shortcuts.get(i).getSourceType()) {
                    shortcutData = shortcuts.get(i);
                    TraceLog.log(TAG, "getShortcutData : " + sourceType);
                    break;
                }
            }
        }
        if (shortcutData != null) {
            String widgetSize = shortcutData.getWidgetSize();
            TraceLog.log(Log.INFO, TAG, "getShortcutData widgetSize: " + widgetSize);
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_GET_SHORTCUT_DATA_WIDGET_SIZE, widgetSize);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaLiveModel getShortcutData shortcutData");
        }
        TraceLog.exitLog();
        return shortcutData;
    }

    /**
     * @brief Method to get the current shortcut list.
     * @return list of shortcuts from PA.
     */
    @Nullable
    private List<ShortcutData> getShortcutLists() {
        TraceLog.entryLog();
        MediaHmiServiceInterface mediaHmiServiceInterface = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface();
        List<ShortcutData> shortcuts = null;
        if (mediaHmiServiceInterface != null) {
            shortcuts = mediaHmiServiceInterface.getShortcuts();
        }
        TraceLog.exitLog();
        return shortcuts;
    }

    /**
     * @brief Method update the projection active icon for usb and bt
     */
    private void updateProjectionDevices() {
        TraceLog.entryLog();
        updateProjectionStatus(Constants.SourceType.USB1);
        updateProjectionStatus(Constants.SourceType.USB2);
        updateProjectionStatus(Constants.SourceType.CP_PROJECTION);
        updateProjectionStatus(Constants.SourceType.AA_PROJECTION);
        updateProjectionStatus(Constants.SourceType.CL_PROJECTION);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change projection status of a device.
     * @param sourceType : source type.
     */
    private void updateProjectionStatus(int sourceType) {
        TraceLog.entryLog();
        int projectionType = getMediaHmiData().getProjectionType(sourceType);
        TraceLog.log(TAG, "updateProjectionStatus : sourceType = ["
                + sourceType + "], projectionType = [" + projectionType + "]");
        MediaHmiServiceInterface mediaHmiServiceInterface = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface();
        int applicationType = getMediaHmiData().getApplicationType();
        if (mediaHmiServiceInterface != null && mContext != null
                && applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            ShortcutData shortcutData = getShortcutData(sourceType);
            if (shortcutData != null) {
                String shortcutId = shortcutData.getShortcutId();
                String widgetSize = shortcutData.getWidgetSize();
                if (shortcutId != null && !shortcutId.isEmpty()) {
                    updateShortcutStatus(sourceType, shortcutId, widgetSize);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaLiveModel updateProjectionStatus shortcutData");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check status bar can be updated or not.
     * @return boolean : true if status bar update is possible.
     */
    private boolean isStatusBarUpdateSupported() {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        boolean isStatusBarSupported = (applicationType == MediaConstants.ApplicationType.MEDIA_HMI);
        TraceLog.log(TAG, "isStatusBarUpdateSupported applicationType [" + applicationType
                + "] isStatusBarSupported [" + isStatusBarSupported + " ]");
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_SUPPORTED,
                "isStatusBarUpdateSupported: applicationType [" + applicationType
                        + "] isStatusBarSupported [" + isStatusBarSupported + " ]");
        TraceLog.exitLog();
        return isStatusBarSupported;
    }


    /**
     * @brief Method to update status bar text when mute is enabled.
     * @param sourceStateInfo : sourceStateInfo.
     * @param muteState : mute state.
     * @param isStatusBarUpdateRequested : isStatusBarUpdateRequested.
     */
    private void updateMuteStatusBar(SourceStateInfo sourceStateInfo, int muteState,
                                     boolean isStatusBarUpdateRequested) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "update mute status" + muteState);
        if (isStatusBarUpdateSupported() && sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            int sourceState = sourceStateInfo.getSourceStatus();
            boolean isAlexaLinked = getMediaHmiData().isAlexaLinked();
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_UPDATE_MUTE_STATUSBAR,
                    new Integer[]{sourceType, muteState, sourceState});
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_UPDATE_MUTE_STATUSBAR_REQUESTED,
                    isStatusBarUpdateRequested);
            if (!getAvailabilityStatus(sourceType)
                    || (sourceState == Constants.SourceState.READY
                    && ((sourceType == Constants.SourceType.ALEXA && isAlexaLinked)
                    || getMediaHmiData().getConnectionStatusData(sourceType)
                    == Constants.ConnectionStatus.CONNECTED))) {
                if (muteState == Constants.MuteState.ON) {
                    String statusBarTittle = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_status_bar_audio_muted_text);
                    Drawable drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_speaker_off_statusbar_icon_56);
                    Icon statusBarIcon = MediaUtils.getIconFromDrawable(drawable);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_UPDATE_FOR, "mute status");
                    updateStatusBar(statusBarTittle, statusBarIcon, MediaConstants.CONST_FALSE,
                            MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                } else if (!isStatusBarUpdateRequested) {
                    mSongInfoStatusBarUpdateHandler.postDelayed(() ->
                            updateStatusBar(sourceStateInfo), MediaConstants.STATUS_BAR_UPDATE_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "updateMuteStatusBar action not handled");
                }
            } else {
                if (!isStatusBarUpdateRequested) {
                    mSongInfoStatusBarUpdateHandler.postDelayed(() ->
                            updateStatusBar(sourceStateInfo), MediaConstants.STATUS_BAR_UPDATE_DELAY);
                    if (muteState == Constants.MuteState.OFF) {
                        removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Status Bar update not supported");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar text when new track info received
     * @param trackInfo : track info.
     */
    private void updateTrackInfoStatusBar(TrackInfo trackInfo) {
        TraceLog.entryLog();
        final SourceStateInfo stateInfo = getMediaHmiData().getCurrentSourceStateData();
        if (stateInfo != null) {
            String statusBarTittle = null;
            int statusBarType = MediaConstants.MediaStatusBarType.SONG_INFO;
            boolean isProjection = false;
            boolean isCallActive = false;
            int sourceType = stateInfo.getSourceType();
            int sourceStatus = stateInfo.getSourceStatus();
            int deviceType = getMediaHmiData().getConnectedDeviceType(sourceType);
            if (getMediaHmiData().isProjection(sourceType)) {
                isProjection = true;
                statusBarType = MediaConstants.MediaStatusBarType.PROJECTION;
                isCallActive = getMediaHmiData().getPhoneCallActive();
            }
            String songUrl = null;

            if (sourceType == Constants.SourceType.AUX) {
                statusBarTittle = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_aux_textview_src_short_name);
            } else {
                if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
                    int currentFragment = getMediaHmiData().getTabIndex();
                    int currentWidgetFragment = getMediaHmiData().getActiveWidgetFragment();
                    //Checking whether carlife is device type
                    if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                        if ((mTopActivity == Constants.ScreenName.MEDIA
                                && currentFragment == MediaConstants.TabIndex.PLAYING)
                                || (mTopActivity == Constants.ScreenName.HOME && currentWidgetFragment
                                == MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT)) {
                            statusBarTittle = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_status_bar_carlife_audio_text);
                        } else {
                            statusBarTittle = trackInfo.getMediaMetaData().getAlbumSongName();
                            songUrl = trackInfo.getMediaMetaData().getSongUrl();
                        }
                    } else {
                        statusBarTittle = trackInfo.getMediaMetaData().getAlbumSongName();
                        songUrl = trackInfo.getMediaMetaData().getSongUrl();
                    }
                } else {
                    if (trackInfo == null && sourceType == Constants.SourceType.BTA) {
                        statusBarTittle = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_SOURCE_INFO_TRACK_NULL);
                    } else {
                        if (!isProjection) {
                            statusBarTittle = MediaUtils.getSourceNameUpdate(mContext,
                                    sourceType, deviceType);
                        }
                    }
                }
            }

            //Checking whether the song name is empty or unknown
            if (TextUtils.isEmpty(statusBarTittle)
                    || TextUtils.isEmpty(statusBarTittle.trim())
                    ||  (statusBarTittle != null
                    && statusBarTittle.equals(MediaConstants.UNKNOWN_METADATA))) {
                //checking if song name is unknown need to display the device name as song name in BT.
                //otherwise need to show the song url
                if (isProjection) {

                    TraceLog.log(TAG, "deviceType = [" + deviceType + "]");
                    if (deviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                            || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA) {
                        statusBarTittle = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_projection_button_androidauto);
                    } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                            || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
                        statusBarTittle = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_projection_button_carplay);
                    } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                        statusBarTittle = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_status_bar_carlife_audio_text);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "updateTrackInfoStatusBar invalid projectionType");
                    }
                } else if (sourceType == Constants.SourceType.BTA) {
                    statusBarTittle = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
                } else if (deviceType == Constants.DeviceType.IPOD) {
                    statusBarTittle = MediaUtils.getSourceNameUpdate(mContext,
                            sourceType, deviceType);
                } else if (deviceType == Constants.DeviceType.MTP) {
                    statusBarTittle = MediaUtils.getSourceNameUpdate(mContext,
                            sourceType, deviceType);
                } else if (sourceType == Constants.SourceType.ALEXA) {
                    statusBarTittle = MediaUtils.getSourceNameUpdate(mContext,
                            sourceType, deviceType);
                } else if (songUrl != null) {
                    statusBarTittle = MediaUtils.getFileNameFromUrl(songUrl);
                } else {
                    TraceLog.log(Log.INFO, TAG, "updateTrackInfoStatusBar statusBarTittle not updated");
                }
            }

            int fileError = getMediaHmiServiceInterface().getErrorStatus();
            if (!isProjection) {
                if (fileError == Constants.ErrorStatus.STOP_STATE_ERROR) {
                    statusBarTittle = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.text_stop_state_error);
                } else if (fileError == Constants.ErrorStatus.PRESS_PLAY_MESSAGE) {
                    if (sourceType == Constants.SourceType.BTA) {
                        statusBarTittle = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_press_play);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "updateTrackInfoStatusBar invalid file error");
                }
            }
            final int connectionStatus = getMediaHmiServiceInterface().getConnectionStatus(sourceType);
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                    || sourceType == Constants.SourceType.ALEXA) {
                if (sourceType == Constants.SourceType.BTA
                        && sourceStatus == Constants.SourceState.A2DP_CONNECTION_ERROR) {
                    statusBarTittle = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
                }
                Icon statusBarIcon = getResourceIcon(sourceType, mContext);
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_UPDATE_FOR, "Track info isProjection :"
                        + isProjection + " title : " + statusBarTittle + "callstaus:" + isCallActive);
                TraceLog.log(TAG, "statusBarTittle = [" + statusBarTittle + "]");
                if (!(isProjection && isCallActive)) {
                    updateStatusBar(statusBarTittle, statusBarIcon, isProjection, statusBarType);
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_NOT_UPDATED_IN_TRACKS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar text when new station info received
     * @param stationInfo : Object of StationInfo.
     * @param context : Object of Context.
     */
    private void updateStationInfoStatusBar(StationInfo stationInfo, Context context) {
        TraceLog.entryLog();
        String statusBarTitle = null;
        Icon statusBarIcon = null;
        int sourceType;
        if (!showStatusBar()) {
            TraceLog.log(Log.INFO, TAG, "mStatusBarUpdateRunnable remove");
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_REMOVE_UPDATE_STATION);
            removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
            removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
            removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
        } else if (stationInfo != null && showStatusBar()) {
            TraceLog.log(TAG, "updateStationInfoStatusBar stationInfo: " + stationInfo.toString());
            String radioStationDetails = "";
            sourceType = stationInfo.getBandMode();
            if (getRadioHmiServiceInterface() != null && stationInfo.isServiceLink()
                    && getMediaHmiData().getCurrentSourceStateData().getSourceType()
                    != stationInfo.getBandMode()) {
                MetaInfo metaInfo = getRadioHmiServiceInterface().getLinkMetadataInfo();
                if (metaInfo != null && metaInfo.getStationInfo() != null) {
                    stationInfo = metaInfo.getStationInfo();
                    sourceType = stationInfo.getBandMode();
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "metaInfo is null status bar");
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getRadioHmiServiceInterface is null");
            }
            TraceLog.log(Log.INFO, TAG, "updateStationInfoStatusBar stationInfo: "
                    + stationInfo.toString());
            TraceLog.log(TAG, "stationInfo sourceType: " + sourceType);
            if (sourceType == Constants.SourceType.RADIO_FM) {
                radioStationDetails = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                if (ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea()
                        == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                    radioStationDetails = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                            Double.valueOf(radioStationDetails));
                }
            } else if (sourceType == Constants.SourceType.RADIO_AM) {
                radioStationDetails = String.valueOf(stationInfo.getFrequency());
            } else if (sourceType == Constants.SourceType.DAB) {
                if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                    if (MediaUtils.isSeven(mContext) || (MediaUtils.isEightPointFour(mContext))) {
                        radioStationDetails = String.valueOf(stationInfo.getStationShortName());
                    } else if (MediaUtils.isTenPointTwoFive(mContext) || (MediaUtils.isTenPointOneL(mContext))) {
                        radioStationDetails = stationInfo.getStationName();
                    } else {
                        TraceLog.log(Log.INFO, TAG, "invalid screen variant");
                    }
                } else if (stationInfo.getStationName() != null && !stationInfo.getStationName().isEmpty()) {
                    String stationName;
                    if (stationInfo.getStationName().length() > RadioConstants.STATUS_BAR_DAB_STATION_MAX_LENGTH) {
                        stationName =
                                stationInfo.getStationName().substring(RadioConstants.ZERO_VALUE,
                                        RadioConstants.STATUS_BAR_DAB_STATION_MAX_LENGTH);
                    } else {
                        stationName = stationInfo.getStationName();
                    }
                    radioStationDetails = stationName;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Not handled");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "updateStationInfoStatusBar invalid radio source");
            }
            TraceLog.log(TAG, "stationInfo radioStationDetails: " + radioStationDetails);
            statusBarTitle = String.valueOf(radioStationDetails);
            statusBarIcon = getResourceIcon(sourceType, context);
        } else {
            TraceLog.log(Log.INFO, TAG, "Status bar updation not handled");
        }
        updateStatusBar(statusBarTitle, statusBarIcon, MediaConstants.CONST_FALSE,
                MediaConstants.MediaStatusBarType.SONG_INFO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update sxm status bar
     * @param channelNumber : Sxm channel number.
     * @param context : Instance of Context.
     */
    private void updateSxmStatusBar(long channelNumber, Context context, boolean isTuneKnob) {
        TraceLog.log(TAG, "channelNumber: " + channelNumber);
        String statusBarTitle;
        if (channelNumber > SiriusxmConstants.ZERO_VALUE) {
            statusBarTitle = SiriusXmConstants.SXM + channelNumber;
        } else {
            statusBarTitle = SiriusXmConstants.SXM;
        }
        MediaHmiServiceInterface mediaHmiServiceInterface =
                getServiceInterfaceManager().getMediaHmiServiceInterface();
        Icon statusBarIcon = getResourceIcon(mediaHmiServiceInterface.getCurrentSource(), context);
        if (isTuneKnob) {
            updateStatusBarForTuneKnob(statusBarTitle, statusBarIcon, MediaConstants.CONST_FALSE,
                    MediaConstants.MediaStatusBarType.SONG_INFO);
        } else {
            updateStatusBar(statusBarTitle, statusBarIcon, MediaConstants.CONST_FALSE,
                    MediaConstants.MediaStatusBarType.SONG_INFO);
        }
    }

    /**
     * @brief Method to update status bar text when device not connected
     * @param context : context of application.
     */
    private void updateNoDeviceStatusBar(Context context) {
        TraceLog.entryLog();
        MediaHmiData mediaHmiData = getMediaHmiData();
        SourceStateInfo currentSourceState = mediaHmiData.getCurrentSourceStateData();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            TraceLog.log(TAG, "statusBarInfo :" + currentSourceState.getSourceStatus());
            if (!isStatusBarActiveInTopActivity()) {
                int connectionStatus = getMediaHmiData().getConnectionStatusData(sourceType);
                if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED
                        && getAvailabilityStatus(sourceType)) {
                    removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                    removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
                    removeStatusBar(MediaConstants.MediaStatusBarType.AUDIO_MUTED);
                    removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                }
            } else if (!getMediaHmiServiceInterface().isProjectionSourceActive()) {
                String statusBarTitle = MediaUtils.getSourceNameUpdate(mContext, sourceType,
                        mediaHmiData.getConnectedDeviceType(sourceType));
                Icon statusBarIcon = null;
                int connectionStatus = getMediaHmiData().getConnectionStatusData(sourceType);
                if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED
                        && getAvailabilityStatus(sourceType)) {
                    statusBarTitle = MediaUtils.getStringResource(context,
                            hmi.common.resources.R.string.media_status_bar_no_device_text);
                } else if (sourceType == Constants.SourceType.AUX) {
                    statusBarTitle = MediaUtils.getStringResource(context,
                            hmi.common.resources.R.string.media_aux_textview_src_short_name);
                } else if (sourceType == Constants.SourceType.BTA) {
                    statusBarTitle = MediaUtils.getStringResource(context,
                            hmi.common.resources.R.string.media_bt_textview_metadata_source_name);
                } else {
                    TraceLog.log(Log.INFO, TAG, "updateNoDeviceStatusBar statusBarTitle not updated");
                }
                if (getMediaHmiServiceInterface().isProjectionSource(sourceType)
                        && connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                    statusBarIcon = null;
                } else {
                    statusBarIcon = getResourceIcon(sourceType, context);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_UPDATE_FOR,
                        "updateNoDeviceStatusBar sourceType:" + sourceType + " title : " + statusBarTitle);
                updateStatusBar(statusBarTitle, statusBarIcon, MediaConstants.CONST_FALSE,
                        MediaConstants.MediaStatusBarType.NO_DEVICE);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateNoDeviceStatusBar projection source is active");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateNoDeviceStatusBar currentSourceState is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize remoteView and it's pending intent to launch
     * {@link MediaMainActivity} on status bar click event.
     * @param context : context of application.
     */
    private void initializeStatusBar(Context context, boolean isProjection) {
        TraceLog.entryLog();
        if (isStatusBarUpdateSupported()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_INIT_STATUS_BAR);
            synchronized (mStatusBarLock) {
                if (context != null) {
                    Intent intent = new Intent(context, MediaBroadcastReceiver.class);
                    intent.setAction(MediaConstants.ACTION_LAUNCHER);
                    Bundle bundle = new Bundle();
                    bundle.putBoolean(MediaConstants.EXTRA_STATUS_BAR_PROJECTION_STATUS, isProjection);
                    boolean isMute = isMuteOn();
                    bundle.putBoolean(MediaConstants.EXTRA_STATUS_BAR_MUTE_STATUS, isMute);
                    intent.putExtra(MediaConstants.STATUS_BAR_BUNDLE, bundle);
                    mPendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                            MediaConstants.DIGIT_ONE, intent, PendingIntent.FLAG_UPDATE_CURRENT);
                    if (mMediaStatusBarManager != null) {
                        mMediaStatusBarManager.initStatusBar(mContext);
                    }

                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar based on mute state and projection.
     * @param muteState : mute state.
     */
    private void updateStatusBar(int muteState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " songinfo status bar handler" + muteState
                + " mTopActivity: " + mTopActivity);
        if (mTopActivity == Constants.ScreenName.PROJECTION
                && muteState == Constants.MuteState.OFF) {
            SourceStateInfo stateData = getMediaHmiData().getCurrentSourceStateData();
            if (stateData != null) {
                int sourceType = stateData.getSourceType();
                TraceLog.log(Log.INFO, TAG, " songinfo status bar handler" + sourceType);
                updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param statusBarTitle : status bar title.
     * @param statusBarIcon  : icon for statusBar.
     * @param type           : StatusBar type.
     * @brief Method to update status bar.
     */
    private void updateStatusBar(final String statusBarTitle,
                                 final Icon statusBarIcon,
                                 final boolean isProjection, int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "statusBarTitle: " + statusBarTitle
                + " isProjection: " + isProjection);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_POST_HANDLER,
                "statusBarTitle : " + statusBarTitle + " isProjection " + isProjection);
        mStatusBarTitle = statusBarTitle;
        mStatusBarIcon = statusBarIcon;
        mIsProjection = isProjection;
        mStatusBarType = type;
        mStatusBarUpdateHandler.removeCallbacks(mStatusBarUpdateRunnable);
        if (getRadioHmiServiceInterface().getSeekProgressStatus()) {
            mStatusBarUpdateHandler.post(mStatusBarUpdateRunnable);
        } else {
            if (type == MediaConstants.MediaStatusBarType.AUDIO_MUTED) {
                mStatusBarUpdateHandler.post(mStatusBarUpdateRunnable);
            } else {
                mStatusBarUpdateHandler.postDelayed(mStatusBarUpdateRunnable,
                        MediaConstants.STATUS_BAR_UPDATE_DELAY);
            }
        }
        TraceLog.log(Log.INFO, TAG, "statusBarTitle : " + statusBarTitle);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_TYPE, mStatusBarType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar for the first time after reboot.
     * @param currentSourceState : current source state info.
     */
    public void updateStatusBar(SourceStateInfo currentSourceState) {
        TraceLog.entryLog();
        if (currentSourceState != null && isStatusBarUpdateSupported()) {
            int sourceType = currentSourceState.getSourceType();
            int connectionStatus = getMediaHmiData().getConnectionStatusData(sourceType);
            TraceLog.log(TAG, "connectionStatus [" + connectionStatus + " ] "
                    + " sourceType [" + sourceType + "]");
            TraceLog.log(TAG, "muteState " + getMediaHmiData().getMuteState());
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_SOURCE_INFO,
                    "sourceType :" + sourceType + " connectionStatus " + connectionStatus);
            StationInfo stationInfo = getRadioHmiData().getRadioStationInfo();
            if (isCarlifeStatubarUpdateRequired()) {
                removeStatusBar(MediaConstants.MediaStatusBarType.NO_DEVICE);
                removeStatusBar(MediaConstants.MediaStatusBarType.SONG_INFO);
                removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                updateCarlifeOnStatusbar();
            } else if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED
                    && getAvailabilityStatus(sourceType)) {
                updateNoDeviceStatusBar(mContext);
            } else {
                if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        || sourceType == Constants.SourceType.ALEXA) {
                    if (getAvailabilityStatus(sourceType)) {
                        TrackInfo trackInfo = getMediaHmiData().getCurrentTrackData();
                        updateTrackInfoStatusBar(trackInfo);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "connectionStatus CONNECTED: status bar not updated");
                    }
                } else {
                    if (sourceType == Constants.SourceType.SIRIUS_XM) {
                        TraceLog.log(Log.INFO, TAG, "SIRIUS_XM is sourceType : " + sourceType);
                        long channelNumber = getMediaHmiData().getSxmChannelNumber();
                        TraceLog.log(TAG, "channel number: " + channelNumber);
                        updateSxmStatusBar(channelNumber, mContext, false);
                    } else if (stationInfo != null
                            && (sourceType == Constants.SourceType.RADIO_AM
                            || sourceType == Constants.SourceType.RADIO_FM
                            || sourceType == Constants.SourceType.DAB)) {
                        TraceLog.log(Log.INFO, TAG, "updateStatusBar stationInfo: "
                                + stationInfo.toString());
                        updateStationInfoStatusBar(stationInfo, mContext);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Source is not radio or siriusxm ");
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar for the first time after reboot.
     * @param stationInfo : current station info.
     */
    public void updateStatusBar(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            int sourceType = stationInfo.getId().getBand();
            if (sourceType == Constants.SourceType.RADIO_AM
                    || sourceType == Constants.SourceType.RADIO_FM) {
                TraceLog.log(Log.INFO, TAG, "updateStatusBar : stationInfo not null ");
                updateStationInfoStatusBar(stationInfo, mContext);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar.
     * @param statusBarTitle : status bar title.
     * @param statusBarIcon  : icon for statusBar.
     * @param isProjection   : Projection value.
     * @param type           : StatusBar type.
     */
    private void updateStatusBarForTuneKnob(final String statusBarTitle,
                                            final Icon statusBarIcon,
                                            final boolean isProjection, int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "statusBarTitle: " + statusBarTitle
                + " isProjection: " + isProjection);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_POST_HANDLER,
                "statusBarTitle : " + statusBarTitle + " isProjection " + isProjection);
        mStatusBarTitle = statusBarTitle;
        mStatusBarIcon = statusBarIcon;
        mIsProjection = isProjection;
        mStatusBarType = type;
        mStatusBarUpdateHandler.removeCallbacks(mStatusBarUpdateRunnable);
        mStatusBarUpdateHandler.post(mStatusBarUpdateRunnable);
        TraceLog.log(Log.INFO, TAG, "statusBarTitle : " + statusBarTitle);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_TYPE, mStatusBarType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar from widget.
     * @param currentFragment : current Fragment
     */
    public void updateStatusBarForWidget(int currentFragment) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "currentFragment " + currentFragment);
        getMediaHmiData().setActiveWidgetFragment(currentFragment);
        if (getMediaHmiData().isServiceReady()) {
            updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_WIDGET, currentFragment);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show projection on status bar click.
     */
    public void showProjection() {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().showProjection();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set current screen .
     * @param topActivity : top screen
     */
    public void setTopActivity(String topActivity) {
        TraceLog.entryLog();
        mTopActivity = MediaUtils.getTopActivity(topActivity);
        getMediaHmiData().setTopActivity(mTopActivity);
        TraceLog.log(Log.INFO, TAG, "mTopActivity :" + mTopActivity);
        updateStatusBar(getMediaHmiData().getCurrentSourceStateData());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set if phone call is active.
     * @param isCallActive : is Call Active
     */
    public void setIsPhoneCallActive(boolean isCallActive) {
        TraceLog.entryLog();
        getMediaHmiData().setPhoneCallActive(isCallActive);
        SourceStateInfo sourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            if (getMediaHmiData().isProjection(sourceType)) {
                if (!isCallActive) {
                    boolean isStatusBarUpdateRequested = false;
                    int muteState = getMediaHmiData().getMuteState();
                    updateMuteStatusBar(sourceStateInfo, muteState, isStatusBarUpdateRequested);
                } else {
                    removeStatusBar(MediaConstants.MediaStatusBarType.PROJECTION);
                }
            } else {
                updateStatusBar(sourceStateInfo);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaLiveModel setIsPhoneCallActive sourceStateInfo");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_CALL_ACTIVE, isCallActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current projection screen status.
     * @return boolean is Projection screen
     */
    public boolean isStatusBarActiveInTopActivity() {
        TraceLog.entryLog();
        boolean showStatusBar = false;
        int currentFragment = getMediaHmiData().getTabIndex();
        mTopActivity = getMediaHmiServiceInterface().getTopActivityName();
        getMediaHmiData().setTopActivity(mTopActivity);
        final SourceStateInfo stateInfo = getMediaHmiData().getCurrentSourceStateData();
        int activeProjectionType = getMediaHmiData().getActiveProjectionType();
        TraceLog.log(TAG, "currentFragment " + currentFragment
                + "mTopActivity " + mTopActivity);
        TraceLog.log(TAG, "ActiveWidgetFragment "
                + getMediaHmiData().getActiveWidgetFragment());
        TraceLog.log(TAG, "activeProjectionType "
                + activeProjectionType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_CURRENT_FRAGMENT, currentFragment);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_TOP_ACTIVITY, mTopActivity);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_ACTIVE_PROJ_TYPE, activeProjectionType);
        switch (mTopActivity) {
            case Constants.ScreenName.PROJECTION:
                if (stateInfo != null) {
                    int sourceType = stateInfo.getSourceType();
                    if (getMediaHmiData().isProjection(sourceType)) {
                        showStatusBar = false;
                    } else {
                        showStatusBar = true;
                    }
                } else {
                    showStatusBar = false;
                }
                break;
            case Constants.ScreenName.MEDIA:
                if (currentFragment != MediaConstants.TabIndex.PLAYING) {
                    showStatusBar = true;
                } else {
                    if (activeProjectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                        showStatusBar = true;
                    } else {
                        showStatusBar = false;
                    }
                }
                break;

            case Constants.ScreenName.HOME:
                int currentWidgetFragment = getMediaHmiData().getActiveWidgetFragment();
                //Checks if the fragment is playing else shows status bar.
                if (activeProjectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                    showStatusBar = true;
                } else {
                    showStatusBar = currentWidgetFragment != MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT;
                }

                break;
            default:
                showStatusBar = true;
                break;
        }
        TraceLog.log(TAG, "showStatusBar " + showStatusBar);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_SHOW, showStatusBar);
        TraceLog.exitLog();
        return showStatusBar;
    }

    /**
     * @brief Method to show projection connection popup.
     * @param sourceType : source type.
     */
    private void showProjectionConnectionPopup(int sourceType) {
        TraceLog.entryLog();
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getProjectionPopupTitle(mContext, sourceType));
        mediaPopupInfo.setPopupMessage(MediaUtils.getProjectionPopupSubTitle(mContext, sourceType));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_ok), MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.cancel), });
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP_ID,
                        popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                int projectionType = getMediaHmiData().getProjectionType(sourceType);
                boolean isFromShortcut = mRequestedShortcutSourceType != Constants.SourceType.NONE;
                if (popupId == MediaConstants.MediaPopupId.PROJECTION_CONNECTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.BUTTON1) {
                        if (projectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                            MediaUtils.launchPhoneApplicationToAddCarLife(mContext);
                        } else if (projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                            MediaUtils.launchPhoneApplication(mContext,
                                    MediaConstants.PopupType.CAR_PLAY_CONNECTION_REQUEST, isFromShortcut);
                        } else if (projectionType == Constants.ProjectionType.ANDROID_AUTO) {
                            MediaUtils.launchPhoneApplication(mContext,
                                    MediaConstants.PopupType.ANDROID_AUTO_CONNECTION_REQUEST, isFromShortcut);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "onButtonSelected else case not handled");
                        }
                    } else {
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
                    }
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show function not available popup.
     * @param projectionType : projection type.
     */
    private void showProjectionFunctionNotAvailablePopup(int projectionType) {
        TraceLog.entryLog();
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_projection_function_not_available));
        mediaPopupInfo.setPopupMessage(MediaUtils.getFunctionNotAvailableMessage(mContext, projectionType));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.THREE_SEC_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_ok)});
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_FUNC_NA_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "FUNC_NA_POPUP onPopupTimeout POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_FUNC_NA_POPUP_ID,
                        popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "FUNC_NA_POPUP onButtonSelected POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "FUNC_NA_POPUP onButtonSelected BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_FUNC_NA_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE) {
                    MediaPopupManager.getInstance()
                            .hidePopup(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief to set Bt connection popup
     */
    private void setBtConnectionPopup() {
        TraceLog.entryLog();
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BTA_CONNECTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_no_bt_connected));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_pair_bt));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_yes),
                MediaUtils.getStringResource(mContext, hmi.common.resources.R.string.media_text_popup_no)});
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LVE_MDL_BT_CONN_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LVE_MDL_BT_CONN_POPUP_TIMEOUT, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LVE_MDL_BT_CONN_POPUP_BUTTON_SELECTED,
                        new Integer[]{popupId, buttonId});
                boolean isFromShortcut = mRequestedShortcutSourceType != Constants.SourceType.NONE;
                if (popupId == MediaConstants.MediaPopupId.BTA_CONNECTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.BUTTON1) {
                        MediaUtils.launchBtDeviceManager(mContext, MediaConstants
                                .DeviceManagerScreen.PAIRING_SCREEN, isFromShortcut);
                    } else {
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                    }
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove status bar for playing fragment.
     * @param statusBarType : Media status bar type
     */
    private void removeStatusBar(int statusBarType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "statusBarType = [" + statusBarType + "]");
        synchronized (mStatusBarLock) {
            if (mMediaStatusBarManager != null) {
                if (statusBarType == MediaConstants.MediaStatusBarType.AUDIO_MUTED) {
                    int keySenseMuteStatus = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_RMV_STATUSBAR_TYPE_KEYSENSE_MUTE_STATUS,
                            new Integer[]{statusBarType, keySenseMuteStatus});
                    if (keySenseMuteStatus == Constants.MuteState.ON) {
                        SourceStateInfo currentSourceStateInfo = getMediaHmiData().getCurrentSourceStateData();
                        if (currentSourceStateInfo != null) {
                            int currentSource = currentSourceStateInfo.getSourceType();
                            int connectionStatus = getMediaHmiData().getConnectionStatusData(currentSource);
                            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_RMV_STATUSBAR_SRC_CONN_STATUS,
                                    new Integer[]{currentSource, connectionStatus});
                            if (MediaUtils.isProjectionSource(currentSource)
                                    && connectionStatus != Constants.ConnectionStatus.CONNECTED) {
                                mMediaStatusBarManager.removeStatusBarInfoView(statusBarType);
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaLiveModelImpl removeStatusBar currentSourceStateInfo");
                        }
                    } else {
                        mMediaStatusBarManager.removeStatusBarInfoView(statusBarType);
                    }
                } else {
                    mMediaStatusBarManager.removeStatusBarInfoView(statusBarType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "current remote views is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove status bar for playing fragment without checking is added status.
     * @param statusBarType : Media status bar type
     */
    private void removeStatusBarWithoutStatus(int statusBarType) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "statusBarType = [" + statusBarType + "]");
        synchronized (mStatusBarLock) {
            if (mMediaStatusBarManager != null) {
                if (statusBarType
                        != MediaConstants.MediaStatusBarType.AUDIO_MUTED
                        || MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                        != Constants.MuteState.ON) {
                    mMediaStatusBarManager.removeStatusBarInfoViewWithoutStatus(statusBarType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "current remote views is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if status bar should be shown.
     * @return boolean : should show status bar.
     */
    private boolean showStatusBar() {
        TraceLog.entryLog();
        boolean statusBarShow = true;
        if (mStatusBarType != MediaConstants.MediaStatusBarType.AUDIO_MUTED
                && !isStatusBarActiveInTopActivity()) {
            statusBarShow = false;
        }
        TraceLog.log(TAG, "statusBarShow = " + statusBarShow);
        TraceLog.exitLog();
        return statusBarShow;
    }

    /**
     * @brief Method to check if mute is on.
     * @return boolean : is Mute on.
     */
    private boolean isMuteOn() {
        boolean isMute = MediaConstants.CONST_FALSE;
        SourceStateInfo currentSourceState = getMediaHmiData().getCurrentSourceStateData();
        if (currentSourceState != null && (getMediaHmiData()
                .getConnectionStatusData(currentSourceState.getSourceType())
                == Constants.ConnectionStatus.CONNECTED
                || !getAvailabilityStatus(currentSourceState.getSourceType()))) {
            isMute = getMediaHmiData().getMuteState() == Constants.MuteState.ON;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_ISMUTE, isMute);
        return isMute;
    }

    /**
     * @brief Method to get source icon from resource image.
     * @param sourceType : source type.
     * @param context : context.
     * @return Icon : selected icon.
     */
    private Icon getResourceIcon(int sourceType, Context context) {
        Icon icon;
        TraceLog.entryLog();
        int deviceType = getMediaHmiData().getConnectedDeviceType(sourceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_GET_RESOURCE_ICON,
                "getResourceIcon sourceType :" + sourceType
                    + " deviceType : " + deviceType);
        Drawable drawable = MediaUtils.getSourceImage(sourceType,  deviceType, context);
        icon = MediaUtils.getIconFromDrawable(drawable);
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @brief Method to get browse list handler.
     * @return browse list handler.
     */
    public Handler getBackgroundThreadHandler() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBackgroundThreadHandler;
    }

    /**
     * @brief Method for handling the source connection for apps screen.
     * @param sourceType :    source type.
     */
    private void handleSourceConnectionForAppsScreen(int sourceType) {
        TraceLog.entryLog();
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_SRC_MEDIA_LIVE_MDL_HNL_SRC_CNTN_APP_SCN_SRC_TYPE, sourceType);
            TraceLog.log(TAG, "handleSourceConnectionForAppsScreen sourceType : " + sourceType);
            MediaHmiData hmiData = getMediaHmiData();
            boolean isValidAppScreenSource = (sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2
                    || sourceType == Constants.SourceType.AUX);
            if (hmiData != null && isValidAppScreenSource) {
                int connectionStatus = hmiData.getConnectionStatusData(sourceType);
                TraceLog.log(TAG, "connectStatus : " + connectionStatus);
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_SRC_MEDIA_LIVE_MDL_HNL_SRC_CNTN_APP_SCN_CNTN_STATUS, connectionStatus);
                int projectionType = hmiData.getProjectionType(sourceType);
                updateAppsScreenSource(connectionStatus, sourceType, projectionType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the source connection for apps screen.
     * @param sourceType :    source type.
     */
    private void handleProjectionConnectionForAppsScreen(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER,
                "handleProjectionConnectionForAppsScreen" + getMediaHmiData().getApplicationType());
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            TraceLog.log(Log.INFO, TAG, "handleProjectionConnectionForAppsScreen" + sourceType);
            MediaHmiData hmiData = getMediaHmiData();
            if (hmiData != null) {
                int connectionStatus = hmiData.getConnectionStatusData(sourceType);
                TraceLog.log(TAG, "connectStatus : " + connectionStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER,
                        "connectionStatus" + connectionStatus);
                updateAppsScreenProjectionSource(connectionStatus, sourceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating sources in app screen.
     * @param connectionStatus : connectionStatus
     * @param sourceType : sourceType
     * @param projectionType : projectionType
     */
    private void updateAppsScreenSource(int connectionStatus, int sourceType, int projectionType) {
        TraceLog.entryLog();
        String appName = getApplicationName(sourceType);
        boolean isAppExist = mDisableAppList.contains(appName);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            boolean isConnectedUsbProjection = (sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2)
                    && projectionType == Constants.ProjectionType.NONE;
            if (sourceType == Constants.SourceType.AUX || isConnectedUsbProjection) {
                if (isAppExist) {
                    mDisableAppList.remove(appName);
                }
                enableAppsInDrawer(appName);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_ENABLED_APP_LIST,
                        mDisableAppList.toString());
            }
        } else {
            if (!isAppExist) {
                mDisableAppList.add(appName);
            }
            disableAppInDrawer(appName);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_DISABLED_APP_LIST,
                    mDisableAppList.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating sources in app screen.
     * @param connectionStatus : connectionStatus
     * @param sourceType : sourceType
     */
    private void updateAppsScreenProjectionSource(int connectionStatus, int sourceType) {
        TraceLog.entryLog();
        String appName = getApplicationName(sourceType);
        boolean isAppExist = mDisableAppList.contains(appName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, "updateAppsScreenProjectionSource"
                + sourceType + "connectionStatus" + connectionStatus + "isAppExist" + isAppExist);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (isAppExist) {
                mDisableAppList.remove(appName);
            }
            showAppsInDrawer(appName);
        } else {
            if (!isAppExist) {
                mDisableAppList.add(appName);
            }
            hideAppInDrawer(appName);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the source name
     * @param sourceType : source type
     * @return String : source Name text
     */
    private String getApplicationName(int sourceType) {
        TraceLog.entryLog();
        String sourceName = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.USB1:
                sourceName = ApplicationSupport.PACKAGE_USB_1;
                break;
            case Constants.SourceType.USB2:
                sourceName = ApplicationSupport.PACKAGE_USB_2;
                break;
            case Constants.SourceType.AUX:
                sourceName = ApplicationSupport.PACKAGE_AUX;
                break;
            case Constants.SourceType.BTA:
                sourceName = ApplicationSupport.PACKAGE_BLUETOOTH;
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceName = ApplicationSupport.PACKAGE_AA_MEDIA;
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceName = ApplicationSupport.PACKAGE_CP_MEDIA;
                break;
            default:
                TraceLog.log(TAG, "source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "app drawer app name" + sourceName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, sourceName);
        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief Method to enable application in app drawer
     * @param apps : Application name(s)
     */
    public void enableAppsInDrawer(String... apps) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_APP_DRAWER_ENABLE_APP_TYPE, applicationType);
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (mApplicationSupport != null) {
                int status;
                for (String appPackage : apps) {
                    status = mApplicationSupport.setApplicationEnabledAsync(appPackage, true) ? 1 : 0;
                    TraceLog.log(TAG, "Enable app status : " + status
                            + "setApplicationEnabledAsync appPackage : " + appPackage);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_APP_DRAWER_ENABLE_APP_STATUS, status);
                }
            } else {
                TraceLog.log(TAG, "mApplicationSupport == null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable application in app drawer
     * @param appPackage : Application package
     */
    public void disableAppInDrawer(String appPackage) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_APP_DRAWER_DISABLE_APP_TYPE, applicationType);
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (mApplicationSupport != null) {
                int status = mApplicationSupport.setApplicationEnabledAsync(appPackage, false) ? 1 : 0;
                TraceLog.log(TAG, "Disable app status : " + status
                        + "setApplicationEnabledAsync false appName : " + appPackage);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_APP_DRAWER_DISABLE_APP_STATUS, status);
            } else {
                TraceLog.log(TAG, "mApplicationSupport == null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add application in app drawer
     * @param apps : Application name(s)
     */
    public void showAppsInDrawer(String... apps) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, "showAppsInDrawer" + applicationType);
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (mApplicationSupport != null) {
                int status;
                for (String appPackage : apps) {
                    status = mApplicationSupport.setApplicationAvailable(appPackage, true) ? 1 : 0;
                    TraceLog.log(TAG, "Enable app status : " + status
                            + "setApplicationEnabledAsync appPackage : " + appPackage);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, "showAppsInDrawer");
            } else {
                TraceLog.log(TAG, "mApplicationSupport == null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove application in app drawer
     * @param appPackage : Application package
     */
    public void hideAppInDrawer(String appPackage) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, "hideAppInDrawer" + applicationType);
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (mApplicationSupport != null) {
                int status = mApplicationSupport.setApplicationAvailable(appPackage, false) ? 1 : 0;
                TraceLog.log(TAG, "Disable app status : " + status
                        + "setApplicationEnabledAsync false appName : " + appPackage);
                mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_APP_DRAWER, "hideAppInDrawer status" + status);
            } else {
                TraceLog.log(TAG, "mApplicationSupport == null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar on Locale change.
     */
    public void updateStatusBarOnLocaleChange() {
        boolean isStatusBarUpdateRequested = false;
        int muteState = getMediaHmiData().getMuteState();
        mLogUtility.info(MediaHmiLogIds.MEDIA_UPDATE_STATUS_BAR_ON_LOCALE_CHANGE);
        updateMuteStatusBar(getMediaHmiData().getCurrentSourceStateData(), muteState,
                isStatusBarUpdateRequested);
    }

    /**
     * @brief Method to get lastRequested source.
     * @param sourceType : source type.
     */
    public void setRequestedSourceType(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "setRequestedSourceType sourceType = [" + sourceType + "]");
        getRadioHmiServiceInterface().setNextSourceType(sourceType);
        mRequestedSourceType = sourceType;
        mRequestedShortcutSourceType = Constants.SourceType.NONE;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle function not available popup.
     * @param sourceType : source type.
     */
    public void handleFunctionNotAvailablePopup(int sourceType) {
        TraceLog.entryLog();
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            int judgementType = getMediaHmiData().getJudgementType();
            int judgementState = getMediaHmiData().getJudgementState(judgementType);
            boolean isProjection = getMediaHmiData().isProjection(sourceType);
            int projectionType = getMediaHmiData().getActiveProjectionType();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_HANDLE_FUNC_NA_POPUP,
                    new Integer[] { sourceType, judgementState, projectionType});
            TraceLog.log(TAG, "sourceType = [" + sourceType + "] judgementState = [" + judgementState
                    + "] profileType [" + projectionType + "]");
            if (judgementState != Constants.JudgmentState.RESTRICTED
                    && isProjection && (sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2)) {
                mProjectionHandler.post(() -> showProjectionFunctionNotAvailablePopup(projectionType));
            } else {
                hideProjectionPopup(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the shortcut information in widget.
     * @param shortcutId : shortcut id.
     * @param sourceType : source type.
     * @param isNeedToRecover : needRecovery value.
     * @param widgetSize : widgetSize.
     */
    public void onUpdateShortcut(String shortcutId, int sourceType,
                                 boolean isNeedToRecover, String widgetSize) {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        boolean isServiceReady = getMediaHmiData().isServiceReady();
        if (applicationType == MediaConstants.ApplicationType.MEDIA_HMI && !TextUtils.isEmpty(shortcutId)
                && TextUtils.isDigitsOnly(shortcutId) && isServiceReady) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_IMPL_UPDATE_SHORTCUT_EVENT,
                    "shortcutId :" + shortcutId + "sourceType:" + sourceType
                            + "isNeedToRecover" + isNeedToRecover + " widgetSize: " + widgetSize);
            if (isNeedToRecover) {
                List<ShortcutData> shortcuts = getMediaHmiServiceInterface().getShortcuts();
                ShortcutData shortcutData = null;
                if (shortcuts != null && !shortcuts.isEmpty()) {
                    shortcutData = shortcuts.stream().filter(item ->
                            item.getShortcutId().equals(shortcutId))
                            .findFirst()
                            .orElse(null);
                }
                if (shortcutData == null && !TextUtils.isEmpty(shortcutId)) {
                    getMediaHmiServiceInterface().addShortcut(shortcutId, sourceType, widgetSize);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaLiveModel onUpdateShortcut " + shortcutId
                                    + " shortcutID " + shortcutId);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaLiveMDLImpl UpdateShortcut :isNeedToRecover is false");
            }
            updateWidgetSize(sourceType, shortcutId, widgetSize);
            updateShortcutStatus(sourceType, shortcutId, widgetSize);
        } else if ((applicationType == MediaConstants.DEFAULT_INT_VALUE || !isServiceReady)
                && !TextUtils.isEmpty(shortcutId) && TextUtils.isDigitsOnly(shortcutId)) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_IMPL_UPDATE_SHORTCUT_EVENT,
                    "application type is not set");
            if (isNeedToRecover) {
                storeShortcutFromWidget(shortcutId, sourceType, widgetSize);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onUpdateShortcut else case not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to delete shortcut information.
     * @param shortcutId : shortcut id.
     */
    public void onDelete(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "shortcutId: " + shortcutId);
        getMediaHmiServiceInterface()
                .removeShortcut(shortcutId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store the shortcut data received from framework before media app is ready
     * @param shortcutId : shortcut id.
     * @param sourceType : source type.
     * @param widgetSize : widgetSize.
     */
    private void storeShortcutFromWidget(String shortcutId, int sourceType, String widgetSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_IMPL_UPDATE_SHORTCUT_EVENT, "storeShortcutFromWidget : "
                + "shortcutId :" + shortcutId + "sourceType:" + sourceType
                + " widgetSize: " + widgetSize);
        mWidgetshortcuts.add(new ShortcutData(sourceType, shortcutId, widgetSize));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the application type is hmi or not.
     * @return boolean : true if hmi is application type.
     */
    private boolean sxmPopupApplicationType() {
        TraceLog.entryLog();
        int applicationType = getMediaHmiData().getApplicationType();
        boolean isStatusBarSupported = (applicationType == MediaConstants.ApplicationType.MEDIA_HMI);
        TraceLog.log(TAG, "sxmPopupApplicationType applicationType [" + applicationType
                + "] sxmPopupApplicationType [" + isStatusBarSupported + " ]");
        TraceLog.exitLog();
        return isStatusBarSupported;
    }

    /**
     * @brief Method to do the service ready actions.
     * @param sxmPresence : Check SXM presence is available.
     */
    private void serviceReadyActions(boolean sxmPresence) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MDL_IMPL_SERVICE_READY_ACTIONS,
                "MediaLiveModelImpl Application type : " + getMediaHmiData().getApplicationType());
        mLogUtility.info(SiriusxmHmiLogIds.MEDIA_LIVE_MODEL_SERVICE_ACTION_READY, sxmPresence);
        getServiceInterfaceManager().getMediaHmiData().setServiceReady(true);
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            getMediaHmiServiceInterface().setMediaHmiReady();
        }
        initializeHmiData(true);
        if (sxmPresence) {
            initializeSxmHmiData();
        } else {
            TraceLog.log(Log.INFO, TAG, "No SXM Presence");
        }
        if (isStatusBarUpdateSupported()) {
            initializeStatusBar(mContext,
                    getMediaHmiServiceInterface().isProjectionSourceActive());
            removeAllStatusBarsWithoutStatus();
            updateStatusBarOnLocaleChange();
        }
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            restoreShortcutFromWidget();
        }
        int[] sources = getMediaHmiServiceInterface().getSourceItems();
        removeUnAvailableShortcuts(sources);
        updateShortcutStatus(sources);
        int[] favOrder = getMediaHmiServiceInterface().getFavoriteSources();
        TraceLog.log(Log.INFO, TAG, "serviceReadyActions favOrder : " + Arrays.toString(favOrder));
        TraceLog.exitLog();
    }

    /**
     * @brief restore shortcuts from widget.
     */
    private void restoreShortcutFromWidget() {

        TraceLog.entryLog();
        if (mWidgetshortcuts != null) {
            for (int i = 0; i < mWidgetshortcuts.size(); i++) {
                ShortcutData widgetshortcutData = mWidgetshortcuts.get(i);
                String shortcutId = widgetshortcutData.getShortcutId();
                int sourceType = widgetshortcutData.getSourceType();
                String widgetSize = widgetshortcutData.getWidgetSize();
                onUpdateShortcut(shortcutId, sourceType, true, widgetSize);
            }
            mWidgetshortcuts.clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether carlife is navigating or non navigating.
     * @return boolean : True/false Based on CarLife projection active
     */
    private boolean isCarlifeStatubarUpdateRequired() {
        TraceLog.entryLog();
        final SourceStateInfo stateInfo = getMediaHmiData().getCurrentSourceStateData();
        boolean status = false;
        if (stateInfo != null) {
            int deviceType = getMediaHmiData().getConnectedDeviceType(stateInfo.getSourceType());
            int activeProjectionType = getMediaHmiData().getActiveProjectionType();
            int currentFragment = getMediaHmiData().getTabIndex();
            int currentWidgetFragment = getMediaHmiData().getActiveWidgetFragment();
            TraceLog.log(TAG, "deviceType [" + deviceType + " ] "
                    + " profileType [" + activeProjectionType + "]");
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_PROFILE_INFO,
                    "deviceType : " + deviceType + " profileType " + activeProjectionType);
            TraceLog.log(TAG, "mTopActivity [" + mTopActivity + " ] "
                    + " currentFragment [" + currentFragment + "]" + "currentWidgetFragment ["
                    + currentWidgetFragment + "]");
            if ((deviceType != Constants.DeviceType.PROJECTION_WIRED_CL
                    && activeProjectionType == Constants.ProjectionType.BAIDU_CARLIFE)
                    && ((mTopActivity == Constants.ScreenName.MEDIA
                            && currentFragment == MediaConstants.TabIndex.PLAYING)
                            || (mTopActivity == Constants.ScreenName.HOME && currentWidgetFragment
                            == MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT))) {
                status = true;
            }
        } else {
            TraceLog.log(TAG, "stateinfo is null");
        }

        if (!status) {
            removeStatusBar(MediaConstants.MediaStatusBarType.CARLIFE);
        }

        TraceLog.exitLog();
        TraceLog.log(TAG, "isCarlifeStatubarUpdateRequired" + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_STATUSBAR_CARLIFE_UPDATE_REQUIRED, status);
        return status;
    }

    /**
     * @brief Method to update statubar when  carlife is navigating or non navigating.
     * @return boolean : True/false Based on CarLife projection active
     */
    private void updateCarlifeOnStatusbar() {
        TraceLog.entryLog();
        String statusBarTitle = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_status_bar_carlife_text);
        Drawable drawable = MediaUtils.getSourceImage(Constants.SourceType.CL_PROJECTION,
                Constants.DeviceType.PROJECTION_WIRED_CL, mContext);
        Icon statusBarIcon = MediaUtils.getIconFromDrawable(drawable);
        updateStatusBar(statusBarTitle, statusBarIcon, MediaConstants.CONST_TRUE,
                MediaConstants.MediaStatusBarType.CARLIFE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update projection connection popup.
     * @param previousSourceState : previous source state.
     * @param currentSourceState : current source state.
     */
    private void handleProjectionSourcePopup(SourceStateInfo previousSourceState,
                                             SourceStateInfo currentSourceState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_SOURCE_STATE_PROJ_CONNECTION_POPUP);
        if (getMediaHmiData().isServiceReady()
                && previousSourceState != null && currentSourceState != null
                && previousSourceState.getSourceType() != currentSourceState.getSourceType()) {
            handleProjectionSourcePopup(currentSourceState.getSourceType());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decide whether to display projection connection popup or not.
     * @param sourceType : source type.
     */
    public void handleProjectionSourcePopup(int sourceType) {
        TraceLog.entryLog();
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            int judgementType = getMediaHmiData().getJudgementType();
            int judgementState = getMediaHmiData().getJudgementState(judgementType);
            int connectionStatus = getMediaHmiData().getConnectionStatusData(sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_PROJ_CONNECTION_POPUP,
                    new Integer[] { sourceType, judgementState, connectionStatus});
            TraceLog.log(TAG, "sourceType = [" + sourceType + "] judgementState = [" + judgementState
                    + "] connectionStatus [" + connectionStatus + "]");
            if (judgementState != Constants.JudgmentState.RESTRICTED
                    && (sourceType == Constants.SourceType.CP_PROJECTION
                    || sourceType == Constants.SourceType.AA_PROJECTION
                    || sourceType == Constants.SourceType.CL_PROJECTION)
                    && connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                mProjectionHandler.post(() -> showProjectionConnectionPopup(sourceType));
            } else {
                hideProjectionPopup(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide projection connection popup.
     * @param hideImmediate : true if needed to be hidden immediately.
     */
    private void hideProjectionPopup(boolean hideImmediate) {
        TraceLog.entryLog();
        if (getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_HIDE_FUNC_NA_POPUP, hideImmediate);
            if (!hideImmediate) {
                new Handler().postDelayed(() -> {
                    MediaPopupManager.getInstance()
                            .hidePopup(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
                    MediaPopupManager.getInstance()
                            .hidePopup(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
                }, 300);
            } else {
                MediaPopupManager.getInstance()
                        .hidePopup(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
                MediaPopupManager.getInstance()
                        .hidePopup(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle projection popup connection event.
     * @param connectionInfo : {@link DeviceConnectionInfo}.
     */
    private void hideProjectionPopupOnDeviceConnect(DeviceConnectionInfo connectionInfo) {
        TraceLog.entryLog();
        if (connectionInfo != null
                && getMediaHmiData().getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            int sourceType = connectionInfo.getSourceType();
            int connectionStatus = connectionInfo.getConnectionStatus();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_PROJ_CONNECTION_POPUP,
                    new Integer[] {sourceType, connectionStatus});
            if (!(connectionStatus == Constants.ConnectionStatus.DISCONNECTED
                    && (sourceType == Constants.SourceType.AA_PROJECTION
                    || sourceType == Constants.SourceType.CP_PROJECTION
                    || sourceType == Constants.SourceType.CL_PROJECTION))) {
                hideProjectionPopup(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle bta connection popup.
     */
    public void handleBtSourcePopup() {
        TraceLog.entryLog();
        int connectionStatus = getMediaHmiData().getConnectionStatusData(Constants.SourceType.BTA);
        int applicationType = getMediaHmiData().getApplicationType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_BT_SOURCE_POPUP, "connectionStatus :"
                + connectionStatus + "applicationType :" + applicationType);
        boolean isFromShortcut = mRequestedShortcutSourceType != Constants.SourceType.NONE;
        mRequestedShortcutSourceType = Constants.SourceType.NONE;
        if (getMediaHmiData().isServiceReady() && connectionStatus  == Constants.ConnectionStatus.DISCONNECTED
                && applicationType  == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (getMediaHmiServiceInterface().isBtPairedDeviceAvailable()) {
                MediaUtils.launchBtDeviceManager(mContext, MediaConstants
                        .DeviceManagerScreen.DEVICE_LIST_SCREEN, isFromShortcut);
            } else {
                //get judgement status from DDControl according to judgement type.
                int state = getMediaHmiData().getJudgementState(getMediaHmiData().getJudgementType());
                boolean isDdStateRestricted = (state == Constants.JudgmentState.RESTRICTED);
                if (!isDdStateRestricted) {
                    mBtPopupHandler.post(this::setBtConnectionPopup);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Vehicle is in motion!!!");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update widget size in database.
     * @param sourceType : source type.
     * @param shortcutId : shortcut id.
     * @param widgetSize : widget size.
     */
    private void updateWidgetSize(int sourceType, String shortcutId, String widgetSize) {
        TraceLog.entryLog();
        List<ShortcutData> shortcuts = getMediaHmiServiceInterface().getShortcuts();
        ShortcutData shortcutData = null;
        if (shortcuts != null && !shortcuts.isEmpty()) {
            shortcutData = shortcuts.stream().filter(item ->
                    item.getShortcutId().equals(shortcutId))
                    .findFirst()
                    .orElse(null);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaLiveModel updateWidgetSize shortcuts");
        }
        if (shortcutData != null && shortcutData.getWidgetSize() != null) {
            String shortcutDataWidgetSize = shortcutData.getWidgetSize();
            mLogUtility.info(MediaHmiLogIds.MEDIA_LIVE_MODEL_UPDATE_WIDGET_SIZE_DATA_SIZE, shortcutDataWidgetSize);
            if (!shortcutDataWidgetSize.equals(widgetSize)) {
                getMediaHmiServiceInterface().addShortcut(shortcutId, sourceType, widgetSize);
            } else {
                TraceLog.log(Log.INFO, TAG, "widget sizes are equal: " + widgetSize);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaLiveModel updateWidgetSize shortcutData");
        }
        TraceLog.exitLog();
    }
}
