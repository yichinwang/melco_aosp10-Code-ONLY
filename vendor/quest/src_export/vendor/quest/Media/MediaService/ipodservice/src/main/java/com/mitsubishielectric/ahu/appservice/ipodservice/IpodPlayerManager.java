/**
 * @file        IpodPlayerManager.java
 * @brief       Class for ipod player manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_TRACK_COUNT_INCREMENT_VALUE;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.STOP_NOTIFY_TRACKMS_TIMEOUT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for ipod player manager.
 */
public class IpodPlayerManager  {

    /**
     * Constant for ipod callback event
     */
    private static final int IPOD_CALLBACK_TYPE = 0x2000;

    /**
     * Constant for ipod active
     */
    private static final int IPOD_ACTIVE = 1;

    /**
     * Member variable for keeping the instance of IipodServiceNotification.
     */
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Member variable for keeping the value of indexing progress value.
     */
    private int mIndexingProgress;

    /**
     * Member variable for keeping the value of indexing status.
     */
    private MediaIndexingStatus mIndexingStatus;

    /**
     * Member variable to store Error status.
     */
    private int mErrorStatus = Constants.ErrorStatus.NO_ERROR;

    /**
     * Member variable for keeping the value of current cover art path.
     */
    private String mCurrentCoverArtPath = null;

    /**
     * Member variable for keeping the value of total track duration.
     */
    private int mTotalTrackDuration = 0;

    /**
     * Member variable for keeping the value of track offset.
     */
    private int mTrackOffset = 0;

    /**
     * Member variable to stop notifyOnTrackMsOffsetChanged.
     */
    private boolean mStopNotifyTrackMs = false;

    /**
     * Member variable to hold the handler instance.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Member variable to hold the action;
     */
    private Runnable mAction;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold tracks count
     */
    private int mTrackCount;

    /**
     * Member variable to hold tracks count
     */
    private int mCurrentTrack;

    /**
     * Member variable to keep the current metadata
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable to keep progress bar visibility status.
     */
    private boolean mIsProgressVisible = false;

    /**
     *  Instance variable to keep the trackinfo details.
     */
    private TrackInfo mIpodTrackInfo;

    /**
     * Member variable to keep port number.
     */
    private int mUsbPort = Constants.INVALID_VALUE;

    /**
     * Member variable to keep media type value.
     */
    private int mMediaType = Constants.MediaType.MUSIC;

    /**
     * @brief Parametizied constructor of IpodPlayerManager
     * @param ipodServiceNotification : ipod service notification instance.
     * @param ipodIapManagerProxy : IpodIapManagerProxy instance
     */
    public IpodPlayerManager(IipodServiceNotification ipodServiceNotification,
                             IpodIapManagerProxy ipodIapManagerProxy) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mIipodServiceNotification = ipodServiceNotification;
        mIpodIapManagerProxy = ipodIapManagerProxy;
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the shuffle status of ipod device.
     * @return int : shuffleStatus
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodIapManagerProxy.getShuffleMode();
    }

    /**
     * @brief This method returns the play status of ipod device.
     * @return boolean : playStatus
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        int status = mIpodIapManagerProxy.getPlayStatus();
        boolean playStatus = false;
        switch (status) {
            case IpodIapConst.PlayStatus.PB_ST_EX_PLAY:
                playStatus = true;
                break;
            case IpodIapConst.PlayStatus.PB_ST_EX_PAUSE:
                TraceLog.log(Log.INFO, Constants.TAG, "getPlayStatus PB_ST_EX_PAUSE");
                break;
            default://Do nothing for play status other than play/pause
                TraceLog.log(Log.WARN, Constants.TAG, "play status other than play/pause");
                mLogUtility.warn(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_STATUS_DEFAULT);
                break;
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_GET_PL_STATUS, status);
        TraceLog.log(Log.INFO, TAG, "play status: " + status);
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief This method returns the repeat status of ipod device.
     * @return int : repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodIapManagerProxy.getRepeatMode();
    }

    /**
     * @brief Method to get the indexing status.
     * @return MediaIndexingStatus : Indexing status
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIndexingStatus;
    }

    /**
     * @brief Method to get the current cover art.
     * @return String : path to album art file
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, Constants.TAG, "CoverArtPath: " + mCurrentCoverArtPath);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_COVER_ART_PATH, mCurrentCoverArtPath);
        mIpodIapManagerProxy.getArtworkData();
        TraceLog.exitLog();
        return mCurrentCoverArtPath;
    }

    /**
     * @brief Method which call iPod device play.
     */
    public void play() {
        TraceLog.entryLog();
        mIpodIapManagerProxy.play();
        releaseKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call iPod device play.
     */
    public void play(int pressState) {
        TraceLog.entryLog();
        if (pressState == Constants.KEY_PRESS_DOWN) {
            mIpodIapManagerProxy.play();
        } else {
            releaseKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call iPod device pause.
     */
    public void pause() {
        TraceLog.entryLog();
        mIpodIapManagerProxy.pause();
        releaseKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call iPod device pause.
     */
    public void pause(int pressState) {
        TraceLog.entryLog();
        if (pressState == Constants.KEY_PRESS_DOWN) {
            mIpodIapManagerProxy.pause();
        } else {
            releaseKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call iPod device pause.
     * @return int : Size
     */
    public int getMediaCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (int) mIpodIapManagerProxy.getNumPlayingTracks();
    }

    /**
     * @brief Method which call iPod device skip
     * @param direction : next/previous direction
     */
    public void skip(int direction) {
        TraceLog.entryLog();
        if (direction == Constants.SkipDirection.NEXT) {
            mIpodIapManagerProxy.next();
        } else {
            mIpodIapManagerProxy.previous();
        }
        releaseKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call ipod device jump To Position
     * @param seekTime : seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mStopNotifyTrackMs = true;
        mIpodIapManagerProxy.seek(seekTime);
        mHandlerInstance.removeCallbacks(mAction);
        mAction = new Runnable() {
            @Override
            public void run() {
                mStopNotifyTrackMs = false;
                TraceLog.log(Log.INFO, TAG, "Progress filtering finished");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_FINISHED_PROGRESS_FILTERING);
            }
        };
        mHandlerInstance.postDelayed(mAction, STOP_NOTIFY_TRACKMS_TIMEOUT);
        play();
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call ipod device shuffle
     * @param shuffleStatus : shuffle status
     */
    public void shuffle(int shuffleStatus) {
        TraceLog.entryLog();
        // Since IAP service doesn't need any shuffle status. We ignore the shuffle status
        mIpodIapManagerProxy.shuffle();
        releaseKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call ipod device shuffle
     * @param shuffleStatus : shuffle status
     */
    public void shuffle(int shuffleStatus, int pressState) {
        TraceLog.entryLog();
        // Since IAP service doesn't need any shuffle status. We ignore the shuffle status
        if (pressState == Constants.KEY_PRESS_DOWN) {
            mIpodIapManagerProxy.shuffle();
        } else {
            releaseKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call ipod device set Repeat Status
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        // Since IAP service doesn't need any repeat status. We ignore the repeat status
        mIpodIapManagerProxy.repeat();
        releaseKey();
        TraceLog.exitLog();
    }


    /**
     * @brief Method which call ipod device set Repeat Status
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus, int pressState) {
        TraceLog.entryLog();
        // Since IAP service doesn't need any repeat status. We ignore the repeat status
        if (pressState == Constants.KEY_PRESS_DOWN) {
            mIpodIapManagerProxy.repeat();
        } else {
            releaseKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which call iPod device get Current TrackInfo
     * @return TrackInfo : track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        int currentTracks = (int) mIpodIapManagerProxy.getNowPlayingTrackIndex()
                + IPOD_TRACK_COUNT_INCREMENT_VALUE;
        int totalTracks = Constants.DEFAULT_INT_VALUE_ZERO;
        if (mTrackCount > Constants.DEFAULT_INT_VALUE_ZERO) {
            totalTracks = (int) mIpodIapManagerProxy.getNumPlayingTracks();
        }
        //Track info will be sent passed ass a call back.
        TrackInfo curTrackInfo = new TrackInfo(mMediaMetaData, currentTracks, totalTracks, mIsProgressVisible);
        mIpodIapManagerProxy.getTrackInfo();
        TraceLog.exitLog();
        return curTrackInfo;
    }

    /**
     * @brief Method is seek current media.
     * @param seekInfo : seek info
     */
    public void seekMedia(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_START) {
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_SEEK_START_SEEK);
            switch (seekInfo.getSeekDirection()) {
                case Constants.SeekDirection.FAST_FORWARD:
                    mIpodIapManagerProxy.startFastForward();
                    break;
                case Constants.SeekDirection.FAST_REWIND:
                    mIpodIapManagerProxy.startRewind();
                    break;
                default:
                    TraceLog.log(Log.WARN, Constants.TAG, "Default case");
                    mLogUtility.warn(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_SEEK_MEDIA_DEFAULT_CASE);
                    break;
            }
        } else {
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_SEEK_STOP_SEEK);
            mIpodIapManagerProxy.stopFastForwardOrRewind();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        int seekTime;
        TraceLog.log(Log.INFO, TAG, "forwardRewindSkip mTrackMSoffset:" + mTrackOffset);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_FWD_REW_SKIP,
                "mTrackMSoffset:" + mTrackOffset + "Direction:" + skipDirection);
        if (skipDirection == Constants.SkipDirection.FORWARD) {
            seekTime = mTrackOffset + Constants.FWD_REW_SEEK_TIME;
            TraceLog.log(Log.INFO, TAG, "forward seekTime:" + seekTime);
            if (seekTime < mTotalTrackDuration) {
                mIpodIapManagerProxy.seek(seekTime);
            } else {
                mIpodIapManagerProxy.seek(mTotalTrackDuration);
            }
        } else {
            seekTime = mTrackOffset - Constants.FWD_REW_SEEK_TIME;
            TraceLog.log(Log.INFO, TAG, "RewindSkip seekTime:" + seekTime);
            if (seekTime <= Constants.DEFAULT_OFFSET) {
                mIpodIapManagerProxy.seek(Constants.DEFAULT_OFFSET);
            } else {
                mIpodIapManagerProxy.seek(seekTime);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call back method when a track is changed.
     */
    public void onTrackIndexChanged() {
        TraceLog.entryLog();
        //Not applicable since track change is already available by default
        mCurrentTrack = (int) mIpodIapManagerProxy.getNowPlayingTrackIndex()
                + IPOD_TRACK_COUNT_INCREMENT_VALUE;
        TraceLog.log(Log.INFO, TAG, "mCurrentTrack:" + mCurrentTrack);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify play status changed
     * @param playStatus : play status
     */
    public void onPlayStatusChanged(int playStatus) {
        TraceLog.entryLog();
        if (playStatus == IpodIapConst.PlayStatus.PB_ST_EX_PLAY
                || playStatus == IpodIapConst.PlayStatus.PB_ST_EX_PAUSE) {
            mIipodServiceNotification.notifyPlayStatus(playStatus, mUsbPort);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_PLAY,
                    new Integer[]{playStatus, mUsbPort});
            if (mErrorStatus == IpodServiceConstants.IpodErrorStatus.STOP_STATE) {
                mErrorStatus = IpodServiceConstants.IpodErrorStatus.NO_ERROR;
                notifyError(IpodServiceConstants.IpodErrorStatus.NO_ERROR);
            }
        } else if (playStatus == IpodIapConst.PlayStatus.PB_ST_EX_STOP) {
            mErrorStatus = IpodServiceConstants.IpodErrorStatus.STOP_STATE;
            notifyError(IpodServiceConstants.IpodErrorStatus.STOP_STATE);
        } else {
            TraceLog.log(Log.DEBUG, TAG, "onPlayStatusChanged invalid playstatus");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify repeat mode changed
     * @param repeatMode : repeat mode
     */
    public void onRepeatModeChanged(int repeatMode) {
        TraceLog.entryLog();
        mIipodServiceNotification.notifyRepeatStatus(repeatMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Call back method for ipod app change event.
     * @param appName : application name
     * @param appBundleId : application id
     */
    public void onIpodAppInfoChanged(String appName, String appBundleId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onIpodAppInfoChanged :" + mMediaType);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_ON_APP_INFO_CHNG,
                "mMediaType:" + mMediaType);
        if (TextUtils.equals(appName, Constants.IpodAppName.PODCAST)
                || TextUtils.equals(appBundleId, Constants.IpodAppBundleId.PODCAST)) {
            mMediaType = Constants.MediaType.PODCAST;
            notifyTrackOnAppChange(Constants.MediaType.PODCAST);
        } else if (TextUtils.equals(appName, Constants.IpodAppName.AUDIOBOOK)
                || TextUtils.equals(appBundleId, Constants.IpodAppBundleId.AUDIOBOOK)) {
            mMediaType = Constants.MediaType.AUDIOBOOK;
        } else {
            notifyTrackOnAppChange(Constants.MediaType.MUSIC);
            mMediaType = Constants.MediaType.MUSIC;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call back method for total track duration change.
     * @param duration : total track duration.
     */
    public void onTrackTotalDurationChanged(long duration) {
        TraceLog.entryLog();
        mTotalTrackDuration = (int) duration;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify track info offset value.
     * @param trackMSoffset : track off set
     */
    public void onTrackMsOffsetChanged(int trackMSoffset) {
        TraceLog.entryLog();
        mTrackOffset = trackMSoffset;
        TraceLog.log(Log.DEBUG, TAG, "currDuration:" + mTotalTrackDuration);
        TraceLog.log(Log.DEBUG, TAG, "trackMSoffset:" + trackMSoffset);
        mLogUtility.warn(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_CRNT_DURATION_AND_TRK_MS_OFFSET,
                new Integer[]{mTotalTrackDuration, trackMSoffset});
        if (!mStopNotifyTrackMs) {
            mIipodServiceNotification.notifyOnTrackMsOffsetChanged(trackMSoffset, mTotalTrackDuration);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the track info change.
     * @param ipodId3Info : iPod track info
     */
    public void onTrackInfoChanged(IpodId3Info ipodId3Info) {
        TraceLog.entryLog();
        mStopNotifyTrackMs = false;
        extractIpodTrackInfo(ipodId3Info);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify shuffle mode changed.
     * @param shuffleMode : shuffle mode
     */
    public void onShuffleModeChanged(int shuffleMode) {
        TraceLog.entryLog();
        mIipodServiceNotification.notifyShuffleStatus(shuffleMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify scan progress.
     * @param port : port number
     * @param progress : scan progress
     * @param count  : media files count
     */
    public void onMediaUpdateProgress(int port, int progress, int count) {
        TraceLog.entryLog();
        switch (progress) {
            case IpodServiceConstants.MEDIA_PROGRESS_START:
                mIndexingProgress = Constants.IndexingStatus.STARTED;
                notifyIndexingStatus(port, count);
                break;
            case IpodServiceConstants.MEDIA_PROGRESS_COMPLETE:
                if (mIndexingProgress != Constants.IndexingStatus.COMPLETED) {
                    mIndexingProgress = Constants.IndexingStatus.COMPLETED;
                    notifyIndexingStatus(port, count);
                }
                break;
            default:
                if (progress > IpodServiceConstants.MEDIA_PROGRESS_START
                        && progress < IpodServiceConstants.MEDIA_PROGRESS_COMPLETE
                        && mIndexingProgress != Constants.IndexingStatus.IN_PROGRESS) {
                    mIndexingProgress = Constants.IndexingStatus.IN_PROGRESS;
                    notifyIndexingStatus(port, count);
                } else if (progress > IpodServiceConstants.MEDIA_PROGRESS_COMPLETE
                        && mIndexingProgress != Constants.IndexingStatus.COMPLETED) {
                    mIndexingProgress = Constants.IndexingStatus.COMPLETED;
                    notifyIndexingStatus(port, count);
                } else {
                    TraceLog.log(Log.DEBUG, TAG, "onMediaUpdateProgress invalid progress status");
                }
                TraceLog.log(Log.INFO, Constants.TAG, "Progress other than 1 or 100");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_MEDIA_PROGRESS_OTHER_THAN_ONE_OR_HUNDRED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify cover art changed.
     * @param coverArtPath : cover art path
     */
    public void onIpodArtworkChanged(String coverArtPath) {
        TraceLog.entryLog();
        mCurrentCoverArtPath = coverArtPath;
        mIipodServiceNotification.notifyArtWorkChange(mCurrentCoverArtPath);
        TraceLog.exitLog();
    }

    /**
     * @brief Function notifies the indexing status.
     */
    public void notifyIndexingStatus(int port, int count) {
        TraceLog.entryLog();
        mIndexingStatus = new MediaIndexingStatus(mIndexingProgress,
                count);
        mIndexingStatus.setPort(port);
        if (mIndexingProgress != Constants.IndexingStatus.NOT_AVAILABLE) {
            mIipodServiceNotification.notifyIndexingStatus(mIndexingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method that returns the error status.
     * @return  int : error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mErrorStatus;
    }

    /**
     * @brief Method is used for execute Start Audio Sequence
     * @param ipodDeviceId : ipod id
     */
    public void executeStartPlaySequence(int ipodDeviceId) {
        TraceLog.entryLog();
        mMediaMetaData = null;
        mIpodIapManagerProxy.startPlayAudio();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used for execute Stop Play Sequence
     */
    public void executeStopPlaySequence() {
        TraceLog.entryLog();
        mIpodIapManagerProxy.pause();
        releaseKey();
        mIpodIapManagerProxy.stopPlayAudio();
        mIndexingProgress = Constants.IndexingStatus.NOT_AVAILABLE;
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the iPod errors.
     * @param ipodError : IAP error code
     */
    public void handleIpodError(int ipodError) {
        TraceLog.entryLog();
        notifyError(mapToIpodError(ipodError));
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify iPod error status.
     * @param errorStatus : error status
     */
    public void notifyError(int errorStatus) {
        TraceLog.entryLog();
        mIipodServiceNotification.notifyError(errorStatus);
        mErrorStatus = errorStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify tracks number change.
     * @param trackCount : tracks count
     */
    public void onTracksNumChanged(int trackCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " onTracksNumChanged:" + trackCount);
        mTrackCount = trackCount;
        TraceLog.log(Log.INFO, TAG, "mCurrentTrack:" + mCurrentTrack);
        TraceLog.log(Log.INFO, TAG, "totalTracks:" + mTrackCount);
        if (mTrackCount > Constants.DEFAULT_INT_VALUE_ZERO) {
            TrackInfo ipodTrackInfo = new TrackInfo(mMediaMetaData, mCurrentTrack, mTrackCount, mIsProgressVisible);
            TraceLog.log(Log.INFO, TAG, "ProgressbarVisible:" + mIsProgressVisible);
            mIipodServiceNotification.notifyTrackChange(ipodTrackInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify track changes.
     * @param ipodId3Info : iPod track info
     */
    private void extractIpodTrackInfo(IpodId3Info ipodId3Info) {
        TraceLog.entryLog();
        mMediaMetaData = new MediaMetaData();
        int totaltracks = Constants.DEFAULT_INT_VALUE_ZERO;
        mTotalTrackDuration = (int) (mIpodIapManagerProxy.getCurTrackDuration());
        int currentTrack = (int) mIpodIapManagerProxy.getNowPlayingTrackIndex()
                + IPOD_TRACK_COUNT_INCREMENT_VALUE;
        if (mTrackCount > Constants.DEFAULT_INT_VALUE_ZERO) {
            totaltracks = (int) mIpodIapManagerProxy.getNumPlayingTracks();
        }
        TraceLog.log(Log.INFO, TAG, "currentTracks:" + currentTrack);
        TraceLog.log(Log.INFO, TAG, "totalTracks:" + totaltracks);
        TraceLog.log(Log.INFO, TAG, "ProgressbarVisible:" + mIsProgressVisible);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_CRNT_TRK_AND_TOTAL_TRKS,
                new Integer[]{currentTrack, totaltracks});

        mMediaMetaData.setId(ipodId3Info.getPid());
        mMediaMetaData.setAlbumId(ipodId3Info.getPid().hashCode());
        mMediaMetaData.setAlbumName(ipodId3Info.getAlbum());
        mMediaMetaData.setAlbumSongName(ipodId3Info.getTitle());
        mMediaMetaData.setArtist(ipodId3Info.getArtist());
        mMediaMetaData.setComposer(ipodId3Info.getComposer());
        mMediaMetaData.setGenre(ipodId3Info.getGenre());
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_EXT_TRK_IPOD_INFO,
                "media type:" + ipodId3Info.getMediaType() + "mMediaType" + mMediaType);
        TraceLog.log(Log.INFO, TAG, " extractIpodTrackInfo mMediaType:" + mMediaType);
        if (mMediaType == Constants.MediaType.PODCAST) {
            mMediaMetaData.setMediatype(Constants.MediaType.PODCAST);
        } else if (mMediaType == Constants.MediaType.AUDIOBOOK
                && ipodId3Info.getMediaType() != Constants.MediaType.AUDIOBOOK) {
            mMediaMetaData.setMediatype(Constants.MediaType.AUDIOBOOK);
        } else {
            mMediaMetaData.setMediatype(ipodId3Info.getMediaType());
        }
        mIpodTrackInfo = new TrackInfo(mMediaMetaData, currentTrack, totaltracks, mIsProgressVisible);
        mIipodServiceNotification.notifyTrackChange(mIpodTrackInfo);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_EXT_TRK_IPOD_INFO,
                "extractIpodTrackInfo mediametadata:" + mMediaMetaData.toString());
        TraceLog.log(Log.INFO, Constants.TAG, "progress value: " + mIpodTrackInfo.getIsProgressbarVisible());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify OnAppChange track changes.
     * @param mediaType : media type
     */
    private void notifyTrackOnAppChange(int mediaType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyTrackOnAppChange mediaType" + mediaType);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_ON_APP_INFO_CHNG,
                "notifyTrackOnAppChange mediaType:" + mediaType);
        if (mIpodTrackInfo != null && mIpodTrackInfo.getMediaMetaData() != null) {
            mIpodTrackInfo.getMediaMetaData().setMediatype(mediaType);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_PL_ON_APP_INFO_CHNG,
                    "notifyTrackOnAppChange mediametadata:" + mIpodTrackInfo.getMediaMetaData().toString());
            mIipodServiceNotification.notifyTrackChange(mIpodTrackInfo);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyTrackOnAppChange mediametadata is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to call releaseKey to IAP service.
     */
    private void releaseKey() {
        TraceLog.entryLog();
        mIpodIapManagerProxy.releaseKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method maps the iPod play status to MediaService play status
     * @param ipodPlayStatus : ipod play status
     * @return int : play status
     */
    public int mapToMediaPlayStatus(int ipodPlayStatus) {
        TraceLog.entryLog();
        int playStatus = Constants.PlayStatus.STOP;
        switch (ipodPlayStatus) {
            case IpodServiceConstants.IpodPlayStatus.PLAY:
                playStatus = Constants.PlayStatus.PLAY;
                break;
            case IpodServiceConstants.IpodPlayStatus.PAUSE:
                playStatus = Constants.PlayStatus.PAUSE;
                break;
            case IpodServiceConstants.IpodPlayStatus.FAST_FORWARD:
                playStatus = Constants.PlayStatus.FFWD;
                break;
            case IpodServiceConstants.IpodPlayStatus.REWIND:
                playStatus = Constants.PlayStatus.FRWD;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "mapToMediaPlayStatus default not handled");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_MAP_TO_MEDIA_PL_STATUS_DEFAULT_CASE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "mapToMediaPlayStatus mapped play status" + playStatus);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_MAP_TO_MEDIA_PL_STATUS_MAPPED_PL_STATUS, playStatus);
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Method maps the IAP error status to Ipod error.
     * @param errorStatus : IAP error code
     * @return int : iPod error code
     */
    public int mapToIpodError(int errorStatus) {
        TraceLog.entryLog();
        int ipodErrorStatus = IpodServiceConstants.IpodErrorStatus.INVALID;
        switch (errorStatus) {
            case IpodServiceConstants.IpodDeviceError.IPOD_DEVICE_CONNECT_ERROR:
                ipodErrorStatus = IpodServiceConstants.IpodErrorStatus.CONNECT_ERROR;
                break;
            case IpodServiceConstants.IpodDeviceError.IPOD_DEVICE_UNKNOWN_ERROR:
                ipodErrorStatus = IpodServiceConstants.IpodErrorStatus.UNKNOWN_ERROR;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "mapToIpodError default not handled");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_MAP_TO_IPOD_ERR_DEFAULT_CASE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "mapToIpodError mapped Error status" + ipodErrorStatus);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_MAP_TO_IPOD_ERR_STATUS, ipodErrorStatus);
        TraceLog.exitLog();
        return ipodErrorStatus;
    }

    /**
     * @brief Method to notify ipod A2dp connection status
     * @param status : A2dp connection status.
     * @param usbPort : Port number
     */
    public void notifyA2dpConnectionStatus(int status, int usbPort) {
        TraceLog.entryLog();
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_A2_DP_STATUS, status);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_A2_DP_USB_PORT, status);
        mIipodServiceNotification.notifyA2dpConnectionStatus(status, usbPort);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod elapsed time availability status.
     * @param status : Elapsed time availability status
     */
    public void onElapsedTimeAvailable(int status) {
        TraceLog.entryLog();
        final boolean isProgressVissible =  mIsProgressVisible;
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_ELAPSED_TIME_CHANGED_LAST_PROGRESS_VISIBLE,
                isProgressVissible);
        TraceLog.log(Log.INFO, TAG, " onElapsedTimeChanged" + status);
        mIsProgressVisible = (status == IpodServiceConstants.ElapsedTimeAvailbilityStatus.NOT_AVAILBLE) ? false : true;
        if ((isProgressVissible != mIsProgressVisible) && (mIpodTrackInfo != null)) {
            mIpodTrackInfo.setIsProgressbarVisible(mIsProgressVisible);
            mIipodServiceNotification.notifyTrackChange(mIpodTrackInfo);
            TraceLog.log(Log.INFO, TAG, " onElapsedTimeChanged notifyTrackChange");
        }
        TraceLog.log(Log.INFO, TAG, "progressbar visibility status" + mIsProgressVisible);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_ELAPSED_TIME_CHANGED_PROGRESS_VISIBLE,
                mIsProgressVisible);
        TraceLog.exitLog();
    }


    /**
     * @brief Call back method ipod event.
     * @param type : Callback type
     * @param data1 : Reserved parameter
     * @param data2 : Reserved parameter
     */
    public void onIpodEvent(int type, long data1, long data2) {
        TraceLog.entryLog();
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_CALLBACK_TYPE, type);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_DATA1, (int) data1);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_DATA2, (int) data2);
        if (type == IPOD_CALLBACK_TYPE && data2 == IPOD_ACTIVE) {
            mUsbPort = (int) data1;
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_PORT, mUsbPort);
        TraceLog.exitLog();
    }
}