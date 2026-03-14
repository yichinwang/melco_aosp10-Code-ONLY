///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    MediaInfoAdapter.java
/// @brief   MediaInfoAdapter.
/// @details This class is used for send the MD media playing info to HU
/// @version 1.0
/// @author  yinyn
/// @date    2019-03-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-03-19                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

import java.util.Arrays;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.MediaInfo;

/**
 * MediaInfoAdapter.
 */
public class MediaInfoAdapter {
    /**
    * TAG.
    */
    private static final String TAG = "MediaInfoAdapter";

    private static MediaInfoAdapter mMediaInfoAdapter;

    private static String mSource;
    private static String mSong;
    private static String mArtist;
    private static String mAlbum;
    private static byte[] mAlbumArt;
    private static String mSongId;
    private static int mDuration;
    private static int mPlaylistNum;
    private static int mMode;
    private static int mProgress;
    private static int mPlayStatus;

    private static final int MEDIA_PAUSE = 0x01;
    private static final int MEDIA_PLAY = 0x02;

    private static final int PLAY_MODE_REPEAT_ONE = 0;
    private static final int PLAY_MODE_SHUFFLE = 1;
    private static final int PLAY_MODE_REPEAT = 2;

    private static final int MSG_MEDIA_INIT = 0x00030001;
    private static final int MSG_MEDIA_STOP = 0x00030002;
    private static final int MSG_MEDIA_PAUSE = 0x00030003;
    private static final int MSG_MEDIA_RESUME_PLAY = 0x00030004;

    private static SubDisplayManager mSubDisplayManager;
    private static ProjectionMediaMetadata mMediaMetadata;
    private static ProjectionMediaStatus mMediaStatus;
    private static final int SONG_DEFAULT_RATINGS = 5;
    private MediaInfoAdapter() {

    }

    /**
     * return instance.
     * @return instance
     */
    public static synchronized MediaInfoAdapter getInstance() {
        if (mMediaInfoAdapter == null) {
            LogUtil.info(TAG, "mMediaInfoAdapter is null");
            mMediaInfoAdapter = new MediaInfoAdapter();
            mSubDisplayManager = SubDisplayManager.getInstance();
        }
        return mMediaInfoAdapter;
    }

    /**
     * clear Media state.
     *
     */
    public void clearMediaStateAndMetaData() {
        LogUtil.verbose(TAG,"clearMediaStateAndMetaData!");
        mPlayStatus = MSG_MEDIA_STOP;
        mMediaMetadata = null;
    }

    public void setProgress(int progress) {
        mProgress = progress;
    }

    public int getProgress() {
        return mProgress;
    }

    /**
     * notify progress changed.
     */
    public void notifyMediaProgressChanged() {
        // LogUtil.info(TAG, "notifyMediaProgressChanged");
        if (mSubDisplayManager == null) {
            LogUtil.info(TAG, "mSubDisplayManager is null");
        } else {
            mSubDisplayManager.notifyMediaProgressChange(mProgress);
            // LogUtil.info(TAG, "notifyMediaProgressChanged " + mProgress);
        }

    }

    /**
     * set media info.
     * @param mediaInfo mediainfo
     */
    public void setMediaInfo(MediaInfo mediaInfo) {
        mSource = mediaInfo.getSource();
        mSong = mediaInfo.getSong();
        mArtist = mediaInfo.getArtist();
        mAlbum = mediaInfo.getAlbum();
        mAlbumArt = mediaInfo.getAlbumArt();
        mSongId = mediaInfo.getSongId();
        mDuration = mediaInfo.getDuration();
        mPlaylistNum = mediaInfo.getPlaylistNum();
        mMode = mediaInfo.getMode();
    }

    /**
     * get carlife media meta data.
     * @return  media meta data
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        // LogUtil.info(TAG, "getMediaMetadata");
        return mMediaMetadata;
    }

    /**
     * notify media meta data changed.
     */
    public void notifyMediaMetadataChange() {
        LogUtil.info(TAG, "notifyMediaMetadataChange");
        if (mSubDisplayManager == null) {
            LogUtil.info(TAG, "mSubDisplayManager is null");
        } else {
            mMediaMetadata = new ProjectionMediaMetadata();
            mMediaMetadata.setSong(mSong);
            mMediaMetadata.setAlbum(mAlbum);
            mMediaMetadata.setArtist(mArtist);
            mMediaMetadata.setAlbumArt(mAlbumArt);
            mMediaMetadata.setArtworkPath(null);
            mMediaMetadata.setPlaylist(null);
            mMediaMetadata.setDurationSeconds(mDuration);
            mMediaMetadata.setRatings(SONG_DEFAULT_RATINGS);
            mMediaMetadata.setTotalTracks(mPlaylistNum);
            mSubDisplayManager.notifyMediaMetadataChange(mMediaMetadata);
            LogUtil.info(TAG, "notifyMediaMetadataChange "
                         + " song " + mMediaMetadata.getSong()
                         + " album " + mMediaMetadata.getAlbum()
                         + " artist " + mMediaMetadata.getArtist()
                         + " artworkpath " + mMediaMetadata.getArtworkPath()
                         + " playerlist " + mMediaMetadata.getPlaylist()
                         + " duration " + mMediaMetadata.getDurationSeconds()
                         + " totalTracks " + mMediaMetadata.getTotalTracks()
                         + " ratings " + mMediaMetadata.getRatings());
            LogUtil.info(TAG, "notifyMediaMetadataChange  albumArt " + Arrays.toString(mMediaMetadata.getAlbumArt()));

            //when switch play mode between
            // PLAY_MODE_REPEAT_ONE = 0;
            // PLAY_MODE_SHUFFLE = 1;
            // PLAY_MODE_REPEAT = 2;
            //MD carlife will not call updateMediaPlayStatus,but will call
            //notifyMediaMetadataChange,so we must call updateMediaPlayStatus our self
            updateMediaPlayStatus();
        }
    }

    public void setMediaPlayStatus(int status) {
        mPlayStatus = status;
    }

    /**
     * get media play status.
     * @return playStatus media play status
     */
    public int getMediaPlayStatus() {
        LogUtil.info(TAG, "getMediaPlayStatus mPlayStatus " + mPlayStatus);
        int playStatus = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        switch (mPlayStatus) {
            case MSG_MEDIA_INIT:
            case MSG_MEDIA_RESUME_PLAY:
                playStatus = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal();
                break;
            case MSG_MEDIA_STOP:
            case MSG_MEDIA_PAUSE:
                playStatus = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PAUSED.ordinal();
                break;
            default:
                LogUtil.info(TAG, "updateMediaPlayStatus error play status:" + mPlayStatus);
                break;
        }
        return playStatus;
    }

    /**
     * update media play status.
     */
    public void updateMediaPlayStatus() {
        if (mSubDisplayManager == null) {
            LogUtil.info(TAG, "mSubDisplayManager is null");
        } else {
            LogUtil.info(TAG, "updateMediaPlayStatus input mPlayStatus " + mPlayStatus);

            int playStatus = MEDIA_PAUSE;
            switch (mPlayStatus) {
                case MSG_MEDIA_INIT:
                case MSG_MEDIA_RESUME_PLAY:
                    playStatus = MEDIA_PLAY;
                    break;
                case MSG_MEDIA_STOP:
                case MSG_MEDIA_PAUSE:
                    playStatus = MEDIA_PAUSE;
                    break;
                default:
                    LogUtil.info(TAG, "updateMediaPlayStatus error play status:" + mPlayStatus);
                    break;
            }

            mMediaStatus = new ProjectionMediaStatus();
            mMediaStatus.setState(playStatus);
            mMediaStatus.setSource(mSource);
            mMediaStatus.setPlaybackSeconds(mDuration);
            mMediaStatus.setShuffle(false);
            mMediaStatus.setRepeat(false);
            mMediaStatus.setRepeatOne(false);

            switch (mMode) {
                case PLAY_MODE_REPEAT_ONE:
                    mMediaStatus.setRepeatOne(true);
                    break;
                case PLAY_MODE_SHUFFLE:
                    mMediaStatus.setShuffle(true);
                    break;
                case PLAY_MODE_REPEAT:
                    mMediaStatus.setRepeat(true);
                    break;
                default:
                    LogUtil.info(TAG, "updateMediaPlayStatus error play mMode:" + mMode);
                    break;
            }

            mSubDisplayManager.updateMediaStatus(mMediaStatus);

            LogUtil.info(TAG, "updateMediaPlayStatus "
                         + " state " + mMediaStatus.getState()
                         + " source " + mMediaStatus.getSource()
                         + " playbackseconds " + mMediaStatus.getPlaybackSeconds()
                         + " Shuffle " + mMediaStatus.isShuffle()
                         + " repeat " + mMediaStatus.isRepeat()
                         + " RepeatOne " + mMediaStatus.isRepeatOne()
                         );
        }
    }
}
