/**
 * @file        UsbMusicPlayer.java
 * @brief       This class is an implementation of {@link android.media.MediaPlayer} for playing
 *              USB songs.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MAX_VOLUME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MIN_VOLUME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SEEK_SKIP_TIME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;

/**
 * @brief This class is an implementation of {@link android.media.MediaPlayer} for
 *        playing USB songs.
 */
public class UsbMusicPlayer extends MediaPlayer implements MediaPlayer.OnErrorListener,
        MediaPlayer.OnPreparedListener, MediaPlayer.OnCompletionListener  {

    /**
     * Member variable for keeping the instance of MediaPlayer.
     */
    @Nullable
    private MediaPlayer mMediaPlayer;

    /**
     * Member variable for keeping the instance of Handler.
     */
    private final Handler mHandler = new Handler();

    /**
     * Member variable for keeping the IEventListener
     */
    private IEventListener mEventListener;

    /**
     * Member variable for checking whether the task is running.
     */
    private boolean mIsRunning;

    /**
     * Member variable for checking whether the source is set or not
     */
    private boolean mIsSourceSet;

    /**
     * Member variable for checking whether the fast seeking is active or not.
     */
    private boolean mIsFastSeeking;

    /**
     * Member variable for keeping the current progress of the song.
     */
    private int mCurrentProgress;

    /**
     * Member variable for keeping the total elapsed progress of the all songs played.
     */
    private int mTotalElapsedProgress;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for checking whether the pause state requested or not.
     */
    private boolean mIsPauseActionPending;

    /**
     * @brief Class to notify the seek change to media HMi and Widget
     */
    private final Runnable mUpdateTask = new Runnable() {

        @Override
        public void run() {
            TraceLog.entryLog();
            if (mIsRunning) {
                mCurrentProgress = getElapsedTime();
                mTotalElapsedProgress += Constants.DEFAULT_INT_VALUE_ONE;
                mEventListener.notifySeekChange(mCurrentProgress);
                mHandler.postDelayed(mUpdateTask, Constants.CONVERT_TO_SECOND);
            }
            TraceLog.exitLog();
        }
    };
    private int mSeekDirection;

    /**
     * @brief Runnable that fast forwards and rewinds the track
     */
    private final Runnable mFastSeek = new Runnable() {

        @Override
        public void run() {
            TraceLog.entryLog();
            if (mIsFastSeeking) {
                mCurrentProgress = getElapsedTime();
                if (mSeekDirection == Constants.SeekDirection.FAST_FORWARD) {
                    mCurrentProgress += SEEK_SKIP_TIME;
                } else if (mSeekDirection == Constants.SeekDirection.FAST_REWIND) {
                    mCurrentProgress -= SEEK_SKIP_TIME;
                } else {
                    mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_INVALID_SEEK_DIR);
                }
                seekToValue(mCurrentProgress);
                if (mCurrentProgress > getSongDuration() || mCurrentProgress < 0) {
                    resetSpeed();
                }
                mHandler.postDelayed(mFastSeek, Constants.CONVERT_TO_SECOND);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Default constructor.
     */
    public UsbMusicPlayer() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to set audio attributes
     * @param audioAttributes : audio attributes
     */
    public void setAudioAttributes(AudioAttributes audioAttributes) {
        TraceLog.entryLog();
        try {
            if (audioAttributes != null) {
                if (mMediaPlayer != null) {
                    mMediaPlayer.setAudioAttributes(audioAttributes);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setAudioAttributes mMediaPlayer ");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbMusicPlayer setAudioAttributes audioAttributes");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("setAudioAttributes: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SET_AUD_ATTR_PL_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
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
        boolean isErrorHandled = false;
        TraceLog.log(Log.INFO, TAG, "onError: extra " + extra);
        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_ERR_EXTRA, extra);
        switch (extra) {
            case Constants.MEDIA_ERROR_FILE_FORMAT_ERROR:
            case MediaPlayer.MEDIA_ERROR_UNSUPPORTED:
                errorType = Constants.FILE_NOT_SUPPORT_ERROR;
                TraceLog.log(Log.INFO, TAG, "IO media error");
                break;
            case MediaPlayer.MEDIA_ERROR_IO:
            case MediaPlayer.MEDIA_ERROR_MALFORMED:
            case MediaPlayer.MEDIA_ERROR_TIMED_OUT:
                errorType = Constants.UNKNOWN_ERROR;
                break;
            default:
                errorType = Constants.UNKNOWN_ERROR;
                TraceLog.log(Log.WARN, TAG, "IO media error" + errorType);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "onError: error type " + errorType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_ERR_TYPE, errorType);
        if (mEventListener != null) {
            mEventListener.onError(errorType);
            stopRepeatingTask();
            isErrorHandled = true;
        }
        TraceLog.exitLog();
        return isErrorHandled;
    }

    /**
     * @brief The result event of preparedAsync
     * @param mediaPlayer : Media player object
     */
    @Override
    public void onPrepared(MediaPlayer mediaPlayer) {
        TraceLog.entryLog();
        mIsSourceSet = true;
        startPlayer();
        startRepeatingTask();
        TraceLog.log(Log.INFO, TAG, "onPrepared: mEventListener " + mEventListener);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_ON_PREPARE_EVENT_LSNR);
        //Handle pause request if triggered before starting the player
        TraceLog.log(Log.INFO, TAG, "onPrepared: mIsPauseActionPending " + mIsPauseActionPending);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_ON_PREPARE_IS_PAUSE_ACTN_PENDNG, mIsPauseActionPending);
        if (mEventListener != null && mediaPlayer != null) {
            mEventListener.onPrepared();
            try {
                mEventListener.notifySeekChange(mediaPlayer.getCurrentPosition());
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("onPrepared: IllegalStateException ", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_PRE_PLYR_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mediaPlayer ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function will invoke after completion of an audio
     * @param mediaPlayer : Media player object
     */
    @Override
    public void onCompletion(MediaPlayer mediaPlayer) {
        TraceLog.entryLog();
        try {
            if (mEventListener != null && mMediaPlayer != null) {
                mCurrentProgress = mMediaPlayer.getCurrentPosition();
                mEventListener.notifySeekChange(mCurrentProgress);
                stopRepeatingTask();
                mIsSourceSet = false;
                mEventListener.onCompleted();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onCompletion mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("onCompletion: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_ON_CMPLT_PL_EXCEPTN, e.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to return current progress
     * @return int : current media player progress
     */
    public int getCurrentProgress() {
        return mCurrentProgress;
    }

    /**
     * @brief This function sets the current progress
     * @param currentProgress : current time position of song
     */
    public void setCurrentProgress(int currentProgress) {
        mCurrentProgress = currentProgress;
        TraceLog.log(Log.INFO, TAG, "setCurrentProgress mCurrentProgress " + mCurrentProgress);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_START_PLYR_CUR_PROGRESS, mCurrentProgress);
    }

    /**
     * @brief Method to seek audio.
     * @param seekTime : Seek value.
     * @throws IllegalStateException : Handles unhandled IllegalStateException.
     */
    public void seekToValue(int seekTime) {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.seekTo(seekTime);
                if (mIsSourceSet && !getPlayStatus()) {
                    mMediaPlayer.start();
                    if (!mIsFastSeeking) {
                        startRepeatingTask();
                    }
                    mEventListener.onPrepared();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "seekToValue mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("seekToValue: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SEEK_TO_VALUE_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function pause audio
     */
    public void pausePlayer() {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                if (mIsSourceSet) {
                    if (mIsFastSeeking) {
                        resetSpeed();
                    }
                    mMediaPlayer.pause();
                    stopRepeatingTask();
                    mIsPauseActionPending = false;
                } else {
                    mIsPauseActionPending = true;
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "pausePlayer mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("pausePlayer: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_PAUSE_PLYR_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to resume play
     */
    public void resume() {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                TraceLog.log(Log.INFO, TAG, "resume mCurrentProgress " + mCurrentProgress);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_START_PLYR_CUR_PROGRESS, mCurrentProgress);
                mMediaPlayer.seekTo(mCurrentProgress);
                mMediaPlayer.start();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "resume mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("resume: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_RESUME_EXCEPTN, e.getMessage());
        }
        startRepeatingTask();
        mEventListener.onPrepared();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to stop audio
     */
    public void stopPlayer() {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                mIsSourceSet = false;
                mIsPauseActionPending = false;
                mMediaPlayer.setOnErrorListener(null);
                mMediaPlayer.stop();
                stopRepeatingTask();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stopPlayer mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("stopPlayer: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_STOP_PLYR_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to reset media player
     */
    public void setPlayer() {

        TraceLog.entryLog();
        try {
            mIsSourceSet = false;
            if (mMediaPlayer == null) {
                mMediaPlayer = new MediaPlayer();
                mMediaPlayer.setOnErrorListener(this);
            } else {
                TraceLog.log(Log.INFO, TAG, "Player already created ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SET_PLYR_ALRD_CRTD);
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("resetPlayer: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_RESET_PLYR_EXCEPTN, e.getMessage());
        }
        stopRepeatingTask();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to release media player object
     */
    public void releasePlayer() {

        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                mIsSourceSet = false;
                mIsPauseActionPending = false;
                mMediaPlayer.release();
                mMediaPlayer = null;
                stopRepeatingTask();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "releasePlayer mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("releasePlayer: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_RELEASE_PLYR_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set the input audio file to media player.
     * @param songPath : The file Uri
     * @return boolean : status of source set to player
     */
    public boolean setSourceToPlayer(String songPath) {

        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SONG_PATH, songPath);
        boolean status = false;
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.setDataSource(songPath);
                status = true;
            }  else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setSourceToPlayer mMediaPlayer ");
            }
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException for path: " + songPath, e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SET_SRC_TO_PLYR_SET_DATA_SRC_IO_EXCEPTN,
                    e.getMessage());
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("IllegalStateException: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SET_SRC_TO_PLYR_SET_DATA_SRC_ILLEGAL_EXCEPTN,
                    e.getMessage());

        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to get play status
     * @return boolean : play status
     */
    public boolean getPlayStatus() {

        TraceLog.entryLog();
        boolean playStatus = false;
        try {
            if (mMediaPlayer != null) {
                playStatus = mMediaPlayer.isPlaying();
                TraceLog.log(Log.INFO, TAG, "getPlayStatus: is play status  " + playStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_GET_PL_STATUS, playStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getPlayStatus mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("getPlayStatus: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_GET_PL_STATUS_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Function to prepare media player for play
     */
    public void prepareForPlay() {

        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                boolean playStatus = mMediaPlayer.isPlaying();
                TraceLog.log(Log.INFO, TAG, "play status: " + playStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_PREPARE_FOR_PL_STATUS, playStatus);
                if (!playStatus) {
                    TraceLog.log(Log.INFO, TAG, "prepareForPlay: in for play ");
                    mMediaPlayer.prepareAsync();
                    mMediaPlayer.setOnPreparedListener(this);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "prepareForPlay mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("prepareForPlay: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_PREPARE_FOR_PL_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check if media player source is already set
     * @return boolean : player status
     */
    public boolean isSourceSet() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsSourceSet;
    }

    /**
     * @brief To get duration of audio
     * @return int : duration of audio
     */
    public int getSongDuration() {
        TraceLog.entryLog();
        int duration = DEFAULT_INT_VALUE_ZERO;
        try {
            if (mMediaPlayer != null) {
                duration = mMediaPlayer.getDuration();
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("getSongDuration: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_GET_SONG_DUR_PL_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
        return duration;
    }

    /**
     * @brief This function will invoke after completion of an audio
     * @param listener : IEventListener
     */
    public void setEventListener(IEventListener listener) {
        TraceLog.entryLog();
        mEventListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief This function sets the play back speed according to play back direction
     * @param playbackDirection : direction in which playback speed need to be set
     */
    public void setPlayBackSpeed(int playbackDirection) {
        TraceLog.entryLog();
        mIsFastSeeking = true;
        mSeekDirection = playbackDirection;
        if (!mIsRunning) {
            startRepeatingTask();
        }
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.setVolume(MIN_VOLUME, MIN_VOLUME);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setPlayBackSpeed mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("setPlayBackSpeed: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_SET_PB_SPEED_EXCEPTN, e.getMessage());
        }

        Thread fastThread = new Thread(mFastSeek);
        fastThread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief This function resets the play back speed back to normal
     */
    public void resetSpeed() {
        TraceLog.entryLog();
        mIsFastSeeking = false;
        mHandler.removeCallbacks(mFastSeek);
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.setVolume(MAX_VOLUME, MAX_VOLUME);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "resetSpeed mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("resetSpeed: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_RESET_SPEED_EXCEPTN, e.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Start the thread to notify seek change
     */
    private void startRepeatingTask() {
        TraceLog.entryLog();
        mIsRunning = true;
        Thread myThread = new Thread(mUpdateTask);
        myThread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Stop the thread to notify seek change
     */
    private void stopRepeatingTask() {
        TraceLog.entryLog();
        mIsRunning = false;
        mHandler.removeCallbacks(mUpdateTask);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current position of currently  playing audio
     * @return int : Current position
     */
    private int getElapsedTime() {
        TraceLog.entryLog();
        int currentPosition = -1;
        try {
            if (mMediaPlayer != null) {
                currentPosition = mMediaPlayer.getCurrentPosition();
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("getElapsedTime: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_GET_ELASPSED_TIME_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
        return currentPosition;
    }

    /**
     * @brief Function to start playing audio
     */
    private void startPlayer() {
        TraceLog.entryLog();
        try {
            if (mMediaPlayer != null) {
                mMediaPlayer.start();
                TraceLog.log(Log.INFO, TAG, "startPlayer mCurrentProgress " + mCurrentProgress);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_START_PLYR_CUR_PROGRESS, mCurrentProgress);
                mMediaPlayer.seekTo(mCurrentProgress);
                mMediaPlayer.setOnCompletionListener(this);
                TraceLog.log(Log.INFO, TAG, "media play status: " + mMediaPlayer.isPlaying());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_START_PLYR_PLAYING, mMediaPlayer.isPlaying());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "startPlayer mMediaPlayer ");
            }
        } catch (IllegalStateException e) {
            TraceLog.exceptionLog("startPlayer: IllegalStateException ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_PLYR_START_PLYR_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to reset Total Elapsed Time
     */
    public void resetTotalElapsedTime() {
        mTotalElapsedProgress = DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Function to get Total Elapsed Time
     */
    public int getTotalElapsedTime() {
        return mTotalElapsedProgress;
    }

    /**
     * @brief Function to get pause pending action
     */
    public boolean isPauseActionPending() {
        return mIsPauseActionPending;
    }
}