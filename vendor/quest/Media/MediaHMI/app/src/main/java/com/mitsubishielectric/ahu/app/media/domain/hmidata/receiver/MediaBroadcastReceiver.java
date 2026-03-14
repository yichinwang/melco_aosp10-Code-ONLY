/**
 * @file       MediaBroadcastReceiver.java
 * @brief      This file contains implementation of MediaBroadcastReceiver class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.receiver;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.BUNDLE_WIDGET_SOURCE;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains implementation of for MediaBroadcastReceiver
 *        and this will enable HMI in the background events.
 */
public class MediaBroadcastReceiver extends BroadcastReceiver {

    /**
     * Media HMI trace log tag.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to to get source information from the bundle.
     */
    private static final String EXTRA = "source";
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep the instance of MediaLiveModelImpl
     */
    private MediaLiveModelImpl mMediaLiveModel;

    /**
     * Member variable to keep the Context
     */
    private Context mContext;

    /**
     * variable to get the ServiceInterfaceManager.
     */
    private  ServiceInterfaceManager mServiceInterfaceManager = ServiceInterfaceManager.getInstance();
    /**
     * Member variable to keep the Intent
     */
    private Intent mIntent;

    /**
     * @brief Default constructor
     */
    public MediaBroadcastReceiver() {
        mMediaLiveModel = MediaLiveModelImpl.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to receive broadcast receiver
     * @param context The Context in which the receiver is running.
     * @param intent The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV, "Received");
        if (intent != null) {
            final PendingResult result = goAsync();
            Thread thread = new Thread(() -> {
                synchronized (this) {
                    mContext = context;
                    mIntent = intent;
                    String action = intent.getAction();
                    TraceLog.log(Log.INFO, TAG, "Intent received: action :" + action);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV_ACTION, action);
                    if (action != null && (action.equals(MediaConstants.ACTION_LAUNCHER)
                        || action.equals(Constants.MEDIA_SERVICE_BROADCAST_ACTION))) {
                        if (startLiveModel()) {
                            handleIntentExtra();
                        } else {
                            if (mIntent != null && mIntent.getExtras() != null
                                    && mIntent.hasExtra(MediaConstants.WIDGET_BROADCAST_EXTRA)) {
                                int screen = mIntent.getIntExtra(MediaConstants.WIDGET_BROADCAST_EXTRA,
                                        MediaConstants.CONST_ZERO);
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_WIDGET,
                                        " Service not ready");
                                mMediaLiveModel.updateStatusBarForWidget(screen);
                            }
                        }
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV, "finished");
                    }
                    result.finish();
                }
            });
            thread.start();
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start live model
     * @return boolean : live model start requested status
     */
    private boolean startLiveModel() {
        TraceLog.entryLog();
        boolean status = false;
        if (!mServiceInterfaceManager.getMediaHmiData().isServiceReady()) {
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_BROADCAST_RECEIVER_START_LIVE_MODEL);
            mMediaLiveModel.startMediaLiveModel(mContext.getApplicationContext(),
                            MediaConstants.ApplicationType.MEDIA_HMI);
        } else {
            status = true;
            TraceLog.log(Log.INFO, TAG, "Service is ready");
            mLogUtility.info(SiriusxmHmiLogIds.MEDIA_BROADCAST_RECEIVER_START_LIVE_MODEL_SERVICE_READY);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to handle intent extra
     */
    private void handleIntentExtra() {
        TraceLog.entryLog();
        if (mIntent != null && mIntent.getExtras() != null) {
            if (mIntent.hasExtra(MediaConstants.WIDGET_BROADCAST_EXTRA)) {
                TraceLog.log(Log.INFO, TAG, "Intent received: WIDGET_BROADCAST_EXTRA");
                int screen = mIntent.getIntExtra(MediaConstants.WIDGET_BROADCAST_EXTRA, MediaConstants.CONST_ZERO);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_WIDGET);
                mMediaLiveModel.updateStatusBarForWidget(screen);
            } else if (mIntent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)) {
                TraceLog.log(Log.INFO, TAG, "Intent received: STATUS_BAR_CLICK");
                Bundle bundle = mIntent.getBundleExtra(MediaConstants.STATUS_BAR_BUNDLE);
                boolean isProjection = bundle.getBoolean(MediaConstants.EXTRA_STATUS_BAR_PROJECTION_STATUS);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE);
                int topActivity = Constants.ScreenName.HOME;
                int projectionType = Constants.ProjectionType.NONE;
                MediaHmiData hmiData = mServiceInterfaceManager.getMediaHmiData();
                int currentFragment = MediaConstants.TabIndex.INVALID;
                int currentWidgetFragment = MediaConstants.FragmentsTag.DEFAULT_FRAGMENT;
                int sourceState = -1;
                if (hmiData != null) {
                    isProjection = hmiData.isProjection(hmiData.getCurrentSourceStateData().getSourceType());
                    topActivity = hmiData.getTopActivity();
                    projectionType = hmiData.getActiveProjectionType();
                    currentFragment = hmiData.getTabIndex();
                    currentWidgetFragment = hmiData.getActiveWidgetFragment();
                    sourceState = hmiData.getCurrentSourceStateData().getSourceStatus();
                } else {
                    TraceLog.log(Log.WARN, TAG, "HMIData is null");
                }
                boolean isMute = bundle.getBoolean(MediaConstants.EXTRA_STATUS_BAR_MUTE_STATUS);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BUNDLE_CLICK,
                        "isMute: " + isMute + " topActivity: " + topActivity
                                + " projectionType: " + projectionType);
                if (!isMute || sourceState == Constants.SourceState.NO_MEDIA_FILES) {
                    AudioManager audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
                    audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    if (isProjection || (projectionType == Constants.ProjectionType.BAIDU_CARLIFE
                            && topActivity == Constants.ScreenName.MEDIA
                            && currentFragment == MediaConstants.TabIndex.PLAYING)
                            || (projectionType == Constants.ProjectionType.BAIDU_CARLIFE
                            && topActivity == Constants.ScreenName.HOME
                            && currentWidgetFragment == MediaConstants.FragmentsTag.WIDGET_PLAYING_FRAGMENT)) {
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE_SHW_PRCTN);
                        mMediaLiveModel.showProjection();
                    } else {
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE_START_ACTIVITY);
                        Intent activityIntent = new Intent(mContext, MediaMainActivity.class);
                        activityIntent.putExtra(MediaConstants.STATUS_BAR_BUNDLE_SWTCH_PLAYING_TAB,
                                MediaConstants.CONST_SWITCH_TO_PLAY_TAB);
                        activityIntent.putExtra(MediaConstants.STATUS_BAR_BUNDLE, new Bundle());
                        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        mContext.startActivity(activityIntent);
                    }
                }
                TraceLog.log(Log.INFO, TAG, "currentFragment" + currentFragment + "CW" + currentWidgetFragment);
            } else if (mIntent.hasExtra(Constants.BROADCAST_HMI_EXTRA)) {
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_HMI_EXTRA);
                Bundle bundle = mIntent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA);
                if (bundle.containsKey(Constants.PHONE_CALL_BUNDLE_KEY)) {
                    TraceLog.log(Log.INFO, TAG, "Intent received: PHONE_CALL_BUNDLE_KEY");
                    boolean isCallActive = bundle.getBoolean(Constants.PHONE_CALL_BUNDLE_KEY);
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_HMI_EXTRA_PHN_ACTV, isCallActive);
                    mMediaLiveModel.setIsPhoneCallActive(isCallActive);
                } else if (bundle.containsKey(EXTRA)) {
                    int source = bundle.getInt(EXTRA);
                    if (source == Constants.SourceType.BTA) {
                        mMediaLiveModel.handleBtSourcePopup();
                    } else {
                        mMediaLiveModel.handleProjectionSourcePopup(source);
                    }
                } else {
                    TraceLog.log(TAG, "handleIntentExtra: BROADCAST_HMI_EXTRA not handled");
                }
            }  else if (mIntent.hasExtra(BUNDLE_WIDGET_SOURCE)) {
                int source = mIntent.getIntExtra(BUNDLE_WIDGET_SOURCE, MediaConstants.DEFAULT_INT_VALUE_INVALID);
                mMediaLiveModel.handleFunctionNotAvailablePopup(source);
            } else {
                TraceLog.log(Log.INFO, TAG, "Intent received: Not handled");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Intent received is null");
        }
        TraceLog.exitLog();
    }
}
