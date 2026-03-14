/**
 * @file        InbandSupportManager.java
 * @brief       This class is used to handle ringtone play for non inband supported devices
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abins Shaji
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;

/**
 * @breif This class is used to support ringtone play for inband non-compatible devices/
 */
public class InbandSupportManager implements MediaPlayer.OnPreparedListener,
        MediaPlayer.OnErrorListener {

    /**
     * Instance of InbandSupportManager
     */
    private static InbandSupportManager sInstance = null;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Instance of mediaplayer
     */
    private MediaPlayer mMediaPlayer;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Default ringtone play status.
     */
    private boolean mDefaultRingtonePlayStatus = false;

    /**
     * Default ringtone play status.
     */
    private boolean mRingtonePlayStatus = false;

    /**
     * MediaPlay create status.
     */
    private boolean mIsMediaPlayCreateStatus = false;

    /**
     * @brief constructor
     * @param context : context
     */
    private InbandSupportManager(Context context) {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        this.mContext = context;

    }

    /**
     * @brief This method is used to get the singleton instance of InbandSupportManager.
     * @param context : Context instance.
     * @return sInstance : Instance of InbandSupportManager
     */
    public static synchronized InbandSupportManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null && context != null) {
            sInstance = new InbandSupportManager(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to setup ringtone.
     * @param audioAttributes : Audio attribute
     */
    public void setUpRingtone(AudioAttributes audioAttributes) {
        TraceLog.entryLog();
        if (mContext != null) {
            Uri ringtoneUri = RingtoneManager.getActualDefaultRingtoneUri(mContext, RingtoneManager.TYPE_RINGTONE);
            if (ringtoneUri != null) {
                try {
                    mMediaPlayer = new MediaPlayer();
                    mMediaPlayer.setAudioAttributes(audioAttributes);
                    mMediaPlayer.setDataSource(mContext, ringtoneUri);
                    mMediaPlayer.prepareAsync();
                    mMediaPlayer.setOnErrorListener(this);
                    mMediaPlayer.setOnPreparedListener(this);
                    mIsMediaPlayCreateStatus = true;
                    mLogerInstance.info(PhoneServiceLogIds
                            .SETUP_RINGTONE_MEDIAPLAYERCREATESTATUS, mIsMediaPlayCreateStatus);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Media Player created");
                    mLogerInstance.info(PhoneServiceLogIds.MEDIAPLAYER_CREATED, "media player created");
                } catch (IllegalStateException | IOException e) {
                    TraceLog.exceptionLog(" setUpRingtone exception :  ", e);
                    mLogerInstance.error(PhoneServiceLogIds.SETUP_RINGTONE_EXCEPTION, e.getMessage());
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ringtoneUri is null");
                mLogerInstance.warn(PhoneServiceLogIds.RINGTONE_URI_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mContext is null");
            mLogerInstance.warn(PhoneServiceLogIds.CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start ringtone play.
     */
    public void startRingtonePlay() {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.setLooping(true);
                mLogerInstance.info(PhoneServiceLogIds
                        .START_RINGTONEPLAY_MEDIAPLAYERCREATESTATUS, mIsMediaPlayCreateStatus);
                //CACDF-88854 - Fix for Ringtone issue
                if (!mMediaPlayer.isPlaying() && mIsMediaPlayCreateStatus) {
                    mMediaPlayer.start();
                    mRingtonePlayStatus = true;
                    mLogerInstance.info(PhoneServiceLogIds.INBAND_RINGTONE_PLAY_START,
                            "ringtone Play started");
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mMediaPlayer is playing");
                    mLogerInstance.info(PhoneServiceLogIds.MEDIAPLAYER_ISPLAYING, "media player is playing");

                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mMediaPlayer is null");
                mLogerInstance.warn(PhoneServiceLogIds.PS_IBSM_MEDIA_PLAYER_NULL);
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("  startRingtonePlay :  ", e);
            mLogerInstance.warn(PhoneServiceLogIds.START_RINGTONE_PLAY_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop ringtone play.
     */
    public void stopRingtonePlay() {
        TraceLog.entryLog();
        mIsMediaPlayCreateStatus = false;
        mRingtonePlayStatus = false;
        TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "stopRingtonePlay entry : ");
        try {
            if (mMediaPlayer != null) {
                mDefaultRingtonePlayStatus = false;
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "stopRingtonePlay mMediaPlayer.stop() start");
                mMediaPlayer.stop();
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "stopRingtonePlay mMediaPlayer.stop() exit");
                mMediaPlayer.setOnErrorListener(null);
                mMediaPlayer.release();
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "stopRingtonePlay mMediaPlayer.release() exit");
                mMediaPlayer = null;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "  MediaPlayer stopped");
                mLogerInstance.info(PhoneServiceLogIds.INBAND_RINGTONE_PLAY_STOP,
                        "ringtone Play stop");
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " mMediaPlayer is not  playing");
                mLogerInstance.warn(PhoneServiceLogIds.MEDIAPLAYER_IS_NOT_PLAYING, "media player is not playing");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog(" stopRingtonePlay : ", e);
            mLogerInstance.warn(PhoneServiceLogIds.STOP_RINGTONE_PLAY_EXCEPTION, e.getMessage());
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mIsMediaPlayCreateStatus"
                + mIsMediaPlayCreateStatus);
        mLogerInstance.info(PhoneServiceLogIds.MEDIAPLAYER_CREATE_STATUS, mIsMediaPlayCreateStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check ringtone play.
     * @return isPlaying : ringtone is playing or not.
     */
    public boolean isRingtonePlaying() {
        TraceLog.entryLog();
        boolean isPlaying = false;
        TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "isRingtonePlaying before : ");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mRingtonePlayStatus " + mRingtonePlayStatus);
        if (mMediaPlayer != null && mRingtonePlayStatus) {
            isPlaying = mMediaPlayer.isPlaying();
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "isRingtonePlaying inside loop : " + isPlaying);
            mLogerInstance.info(PhoneServiceLogIds.PS_IBSM_IS_RINGTONE_PLAYING_FROM_MEDIAPLAYER, isPlaying);
        }
        TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "isRingtonePlaying after :  "  + isPlaying);
        mLogerInstance.info(PhoneServiceLogIds.PS_IBSM_IS_RINGTONE_PLAYING, isPlaying);
        TraceLog.exitLog();
        return isPlaying;

    }

    /**
     * @brief Callback when media player is created
     * @param mediaPlayer : mediaPlayer object.
     */
    @Override
    public void onPrepared(MediaPlayer mediaPlayer) {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "IBSM onPrepared :  " + mDefaultRingtonePlayStatus);
        mLogerInstance.info(PhoneServiceLogIds.PS_IBSM_ONPREPARED_RINGTONE_PLAY_STATUS, mDefaultRingtonePlayStatus);
        if (mDefaultRingtonePlayStatus) {
            startRingtonePlay();
        } else {
            if (isRingtonePlaying()) {
                stopRingtonePlay();
            }
        }
    }

    /**
     * @brief Method to set default ringtone is playing.
     * @param status : True if default ringtone play.
     */
    public void setDefaultRingtonePlaying(boolean status) {
        this.mDefaultRingtonePlayStatus = status;
    }

    /**
     * @brief when an error occurred this function get called
     * @param mediaPlayer : Instance of media player
     * @param what        : The type of error occurred.
     * @param extra       : More  details about occurred error
     * @return boolean : True if the method handled the error, false if it didn't.
     */
    @Override
    public boolean onError(MediaPlayer mediaPlayer, int what, int extra) {
        TraceLog.entryLog();
        int errorType;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                " onError: extra " + extra);
        mLogerInstance.info(PhoneServiceLogIds.PS_IBSM_ONERROR_EXTRA, extra);
        mMediaPlayer = mediaPlayer;
        switch (extra) {
            case PhoneServiceConstants.MEDIA_ERROR_FILE_FORMAT_ERROR:
            case MediaPlayer.MEDIA_ERROR_UNSUPPORTED:
                errorType = PhoneServiceConstants.FILE_NOT_SUPPORT_ERROR;
                break;
            case MediaPlayer.MEDIA_ERROR_IO:
            case MediaPlayer.MEDIA_ERROR_MALFORMED:
            case MediaPlayer.MEDIA_ERROR_TIMED_OUT:
                errorType = PhoneServiceConstants.UNKNOWN_ERROR;
                break;
            default:
                errorType = PhoneServiceConstants.UNKNOWN_ERROR;
                break;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "onError: error type " + errorType);
        mLogerInstance.info(PhoneServiceLogIds.PS_IBSM_ONERROR_ERROR_TYPE, errorType);
        if (mMediaPlayer != null) {
            mMediaPlayer.release();
            mMediaPlayer = null;
        }
        TraceLog.exitLog();
        return true;
    }
}
