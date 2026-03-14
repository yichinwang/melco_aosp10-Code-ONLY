/////////////////////////////////////////////////////////////////
/// Copyright © 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file    CarPlayMediaDataManager.java
/// @brief    CarPlayMediaDataManager.
/// @details  CarPlayMediaDataManager.
/// @version 1.0
/// @author  xiongalong
/// @date    2018-09-22
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-22               xiongalong         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

import android.os.Message;
import android.os.Bundle;
import android.os.Looper;
import android.os.Handler;
import android.os.HandlerThread;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;


import java.io.File;
import android.text.TextUtils;

/**
 * CarPlayMediaDataManager module of CarPlay.
 */

public class CarPlayMediaDataManager {

    public static final int IPOD_MEDIALIB_NEW_ITEM = 0x01;
    public static final int PLAY_BACK_SECONDS = 180;
    public static final int SONG_DURATION_SECONDS = 180;
    public static final int SONG_RATINGS = 20;
    private static final String TAG = "CarPlayMediaDataManager";

    public static final int IAP_PLAY = 0x01;
    public static final int IAP_PAUSE = 0x02;
    public static final int CARPLAY_PLAY = 0x02;
    public static final int CARPLAY_PAUSE = 0x01;
    private static final int STATIC_THOUSAND = 1000;

    private int mCarPlayMusicStatus;

    private SubDisplayManager mSubDisplayManager = null;
    private ProjectionMediaMetadata mMediaMetadata = null;
    private IapController mIapController = null;
    private IpodId3Info mIpodId3Info = null;
    private static final String ARTWORK_PATH = "/sdcard/ipod/carplay_album_artwork.jpg";
    private boolean mIsArtWorkAvailable = false;

    /**
     * notify type Type: play progress changed.
     */
    private static final int NOTIFY_TYPE_PLAY_PROGRESS = 1;

    /**
     * CACDF-61630
     * Used for media data ext notify, changed to other thread, in order to block main thread.
     */
    private HandlerThread mHandlerThread;
    private ExtMediaDataNotifyHandler mExtMediaDataNotifyHandler;

    /**
     * constract of CarPlayMediaDataManager.
     */
    public CarPlayMediaDataManager() {
        LogUtil.info(TAG, "CarPlayMediaDataManager Construct method!");
        mSubDisplayManager = SubDisplayManager.getInstance();
        mIapController = IapController.getInstance();

        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mExtMediaDataNotifyHandler =
            new ExtMediaDataNotifyHandler(mHandlerThread.getLooper());

        mIsArtWorkAvailable = false;
        mCarPlayMusicStatus = CARPLAY_PAUSE;
        mMediaMetadata = new ProjectionMediaMetadata();
        clearLocalMediaStatus();
    }

    /**
     * change media status.
     */
    public void changeMediaStatus(int deviceHandle, int playStatus) {
        ProjectionMediaStatus mediaStatus = new ProjectionMediaStatus();
        LogUtil.info(TAG, " changeMediaStatus playStatus = " + playStatus);

        if (playStatus == IAP_PLAY) {
            playStatus = CARPLAY_PLAY;

            mCarPlayMusicStatus = CARPLAY_PLAY;

            notifyMediaMetadata(deviceHandle);
        } else if (playStatus == IAP_PAUSE) {
            playStatus = CARPLAY_PAUSE;

            mCarPlayMusicStatus = CARPLAY_PAUSE;
        }
        mediaStatus.setState(playStatus);
        mediaStatus.setSource(null);
        mediaStatus.setPlaybackSeconds(CarPlayMediaDataManager.PLAY_BACK_SECONDS);
        mediaStatus.setShuffle(true);
        mediaStatus.setRepeat(true);
        mediaStatus.setRepeatOne(true);
        mSubDisplayManager.updateMediaStatus(mediaStatus);
    }

    /**
     * clear local media status.
     */
    public void clearLocalMediaStatus() {
        LogUtil.info(TAG, "clearLocalMediaStatus");

        mMediaMetadata.setSong("");
        mMediaMetadata.setAlbum("");
        mMediaMetadata.setArtist("");
        mMediaMetadata.setComposer(null);
        mMediaMetadata.setGenrel(null);
        mMediaMetadata.setAlbumArt(null);
        mMediaMetadata.setYear(null);
        mMediaMetadata.setArtworkPath(null);
        mMediaMetadata.setDurationSeconds(0);
        mMediaMetadata.setTotalTracks(0);
        mMediaMetadata.setTrackNumber(0);
        mMediaMetadata.setRepeatMode(0);
        mMediaMetadata.setShuffleMode(0);
    }

    /**
     * Check artwork exist.
     * @param path Artwork patch.
     */
    private boolean isFileExists(String path) {
        LogUtil.info(TAG, " isFileExists --- path == " + path);
        boolean isFile = false;
        if (!TextUtils.isEmpty(path)) {
            try {
                File file = new File(path);
                isFile = file.exists();
                LogUtil.info(TAG, " isFileExists --- isFile == " + isFile);
            } catch (Exception excp) {
                LogUtil.error(TAG, " isFileExists --- e == " + excp.toString());
            }
        }
        return isFile;
    }

    /**
     * notify media metadata.
     */
    public void notifyMediaMetadata(int deviceHandle) {
        mIpodId3Info = mIapController.iap_getTrackInfo(deviceHandle, 0);
        if (mIpodId3Info != null) {
            LogUtil.info(TAG, "getTrackInfo mIpodId3Info : " + mIpodId3Info.toString());
        } else {
            LogUtil.info(TAG, "getTrackInfo mIpodId3Info : null");
        }

        // CACDF-31872.
        // mIpodId3Info need null judge.
        if (mIpodId3Info != null) {
            mMediaMetadata.setSong(mIpodId3Info.getTitle());
            LogUtil.info(TAG, "getMediaMetadata getTitle = "
                + mIpodId3Info.getTitle());

            mMediaMetadata.setAlbum(mIpodId3Info.getAlbum());
            mMediaMetadata.setArtist(mIpodId3Info.getArtist());
            mMediaMetadata.setComposer(mIpodId3Info.getComposer());
            mMediaMetadata.setGenrel(mIpodId3Info.getGenre());
        }

        // following two are not supported.
        mMediaMetadata.setAlbumArt(null);
        mMediaMetadata.setYear(null);

        if (mIsArtWorkAvailable) {
            long size = mIapController.iap_getArtworkSize(deviceHandle);
            if (isFileExists(ARTWORK_PATH)) {
                LogUtil.info(TAG, "getArtworkData FileExists");
                mMediaMetadata.setArtworkPath(ARTWORK_PATH);
            } else {
                mMediaMetadata.setArtworkPath(null);
            }
        } else {
            mMediaMetadata.setArtworkPath(null);
        }

        int dur = ((int)mIapController.iap_getSongDuration(deviceHandle)) / STATIC_THOUSAND;
        mMediaMetadata.setDurationSeconds(dur);

        mMediaMetadata.setTotalTracks((int)mIapController.iap_getNumPlayingTracks(deviceHandle));

        mMediaMetadata.setTrackNumber((int)mIapController.iap_getNowPlayingTrackIndex(deviceHandle));

        int repeatMode = mIapController.iap_getRepeat(deviceHandle);
        mMediaMetadata.setRepeatMode(repeatMode);

        int shuffleMode = mIapController.iap_getShuffle(deviceHandle);
        mMediaMetadata.setShuffleMode(shuffleMode);

        updateMediaMetaData();
    }

    /**
     * update Media meta data to external module.
     * CACDF-26126.
     * send media info to ipc after audio focus gained or HU started/ign on or media info updated.
     */
    public void updateMediaMetaData() {
        LogUtil.verbose(TAG, "updateMediaMetaData mMediaMetadata:"
            + (mMediaMetadata == null));

        synchronized (this) {
            ProjectionMediaMetadata metaData;
            if (mMediaMetadata != null) {
                metaData = mMediaMetadata;
            } else {
                metaData = new ProjectionMediaMetadata();
                metaData.setSong("");
                metaData.setAlbum("");
                metaData.setArtist("");
                metaData.setAlbumArt(null);
                metaData.setArtworkPath(null);
                metaData.setPlaylist("");
                metaData.setDurationSeconds(0);
                metaData.setRatings(0);
                metaData.setProgress(0);
            }
            if (mSubDisplayManager != null) {
                mSubDisplayManager.notifyMediaMetadataChange(metaData);
            }
        }
    }

    /**
     * get media metadata.
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        return mMediaMetadata;
    }

    /**
     * update media metadata.
     */
    public void updateMediaMetadata(int deviceHandle) {
        LogUtil.info(TAG, "updateMediaMetadata");

        notifyMediaMetadata(deviceHandle);
    }

    /**
     * update artwork status.
     */
    public void updateArtworkStatus(int deviceHandle, String path) {
        LogUtil.info(TAG, "updateArtworkStatus path = " + path);
        if ((path != null) && (path.length() > 0)) {
            mIsArtWorkAvailable = true;
        } else {
            mIsArtWorkAvailable = false;
        }
        notifyMediaMetadata(deviceHandle);
    }

    /**
     * update artwork status.
     */
    public void updateShuffleMode(int deviceHandle, int mode) {
        LogUtil.info(TAG, "updateShuffleMode mode = " + mode);
        notifyMediaMetadata(deviceHandle);
    }

    /**
     * update artwork status.
     */
    public void updateRepeatMode(int deviceHandle, int mode) {
        LogUtil.info(TAG, "updateRepeatMode mode = " + mode);
        notifyMediaMetadata(deviceHandle);
    }

    /**
     * change media status.
     */
    public void changeMediaProgress(int progress) {
        // LogUtil.info(TAG, "changeMediaProgress progress : " + progress);
        int pro = progress / STATIC_THOUSAND;

        Message msg = new Message();
        msg.what = NOTIFY_TYPE_PLAY_PROGRESS;
        msg.arg1 = pro;
        mExtMediaDataNotifyHandler.sendMessage(msg);
    }

    private class ExtMediaDataNotifyHandler extends Handler {
        public ExtMediaDataNotifyHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void dispatchMessage(Message msg) {
            super.dispatchMessage(msg);
            switch (msg.what) {
                case NOTIFY_TYPE_PLAY_PROGRESS:
                    int pro = msg.arg1;
                    mSubDisplayManager.notifyMediaProgressChange(pro);
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * judge current music is playing or not.
     */
    public boolean isCarPlayMusicPlaying() {
        LogUtil.info(TAG, "isCarPlayMusicPlaying : " + mCarPlayMusicStatus);
        if (mCarPlayMusicStatus == CARPLAY_PLAY) {
            return true;
        }

        return false;
    }


    /**
     * In order to aviod artwork flicker, need to clear hmi artwork when changed to ipod.
     */
    public void appStateChangedTo(int deviceHandle, ResourceConst.AppType appType) {
        if (appType == ResourceConst.AppType.NATIVE_IPOD) {
            // CACDF-35463 block iap access before iap inited ok.
            if (!CarPlayConnect.getInstance().checkIsIapSessionAvailable()) {
                return;
            }

            boolean tempValue = mIsArtWorkAvailable;
            mIsArtWorkAvailable = false;
            notifyMediaMetadata(deviceHandle);
            mIsArtWorkAvailable = tempValue;
        }
    }
}
