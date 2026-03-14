///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    RemoteCallbackExecutor.java
/// @brief   The callback for IpodIapPlayer.
/// @details The callback for IpodIapPlayer to IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-07-03
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-21                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.IIpodIapServiceListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDataInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MusicList;

import java.util.List;

public class RemoteCallbackExecutor {

    private static final String TAG = RemoteCallbackExecutor.class.getSimpleName();
    private RemoteCallbackList<IIpodIapServiceListener> mListeners;
    private Handler mHandler;
    HandlerThread mHandlerThread;


    public RemoteCallbackExecutor(RemoteCallbackList<IIpodIapServiceListener> listeners) {
        this.mListeners = listeners;
        init();
    }

    /**
     * Init.
     */
    private void init() {
        mHandlerThread = new HandlerThread("iPodIapPlayer");
        mHandlerThread.start();
        mHandler = new Handler(mHandlerThread.getLooper());
    }

    /**
     * quit.
     */
    public void quit() {
        if (mHandlerThread != null) {
            mHandlerThread.quitSafely();
        }
    }


    /**
     * iPod connect status change callback.
     *
     * @param connectStatus Connect status.
     * @param device iPod device.
     */
    public void onConnectStatusChanged(int connectStatus, IpodDevice device) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onConnectStatusChanged(connectStatus, device);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();

        });
    }

    /**
     * iPod track offset change callback ms.
     *
     * @param trackMsOffset Offset MS.
     */
    public void onTrackMsOffsetChanged(long trackMsOffset) {
        LogUtil.info(TAG, "===================onTrackMsOffsetChanged trackMsOffset : "
                + trackMsOffset);
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onTrackMsOffsetChanged(trackMsOffset);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod track duration callback ms.
     *
     * @param trackMsDuration Duration MS.
     */
    public void onTrackMsDuration(long trackMsDuration) {
        LogUtil.info(TAG, "===================onTrackMsDuration trackMsDuration : "
                + trackMsDuration);
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onTrackMsDuration(trackMsDuration);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod play status change callback.
     *
     * @param playStatus Play status.
     */
    public void onPlayStatusChanged(int playStatus) {
        LogUtil.info(TAG, "onPlayStatusChanged");
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onPlayStatusChanged(playStatus);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod shuffle mode change callback.
     *
     * @param shuffleMode Shuffle mode.
     */
    public void onShuffleModeChanged(int shuffleMode) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onShuffleModeChanged(shuffleMode);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod repeat mode change callback.
     *
     * @param repeatMode Repeat mode.
     */
    public void onRepeatModeChanged(int repeatMode) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onRepeatModeChanged(repeatMode);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod track index change callback.
     */
    public void onTrackIndexChanged() {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onTrackIndexChanged();
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod track count num change callback.
     *
     * @param status Status is update.
     */
    public void onTracksNumChanged(int status) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onTracksNumChanged(status);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Get iPod artwork callback.
     *
     * @param path Artwork.
     */
    public void onGettingArtworkDataSuccess(String path) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onGettingArtworkDataSuccess(path);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Artwork changed callback.
     *
     * @param path Artwork path.
     */
    public void onIpodArtworkChanged(String path) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onIpodArtworkChanged(path);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Get track info success callback.
     *
     * @param ipodId3Info Track ID3 info.
     */
    public void onGettingTrackInfoSuccess(IpodId3Info ipodId3Info) {
        LogUtil.info(TAG,"onGettingTrackInfoSuccess");
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onGettingTrackInfoSuccess(ipodId3Info);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Callback on bluetooth component information.
     *
     * @param data1 data.
     * @param data2 data.
     */
    public void onBtComponentInformation(int data1, int data2) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onBtComponentInformation(data1, data2);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Callback on bluetooth connection updat.
     *
     * @param data1 data.
     * @param data2 data.
     */
    public void onBtConnectionUpdate(int data1, int data2) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onBtConnectionUpdate(data1, data2);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }


    /**
     * Callback iPod search music list success.
     *
     * @param ipodMediaInfo list info.
     */
    public void onGettingSearchListSuccess(IpodMediaInfo ipodMediaInfo) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onGettingSearchListSuccess(ipodMediaInfo);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Media update progress 0 ~ 100.
     *
     * @param progress progress.
     */
    public void onMediaUpdateProgress(int port, int progress, int count) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onMediaUpdateProgress(port, progress, count);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Set elapsed time available.
     *
     * @param status progress.
     */
    public void onElapsedTimeAvailable(int status) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onElapsedTimeAvailable(status);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Notification iPod error info.
     *
     * @param errorCode error code.
     */
    public void onIpodErrorNotification(int errorCode) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onIpodErrorNotification(errorCode);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * Get iPod jump list success callback.
     */
    public void onGettingIpodJumpSuccess(List<IpodJumpIndexInfo> ipodJumpIndexList) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onGettingIpodJumpSuccess(ipodJumpIndexList);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod event callback.
     */
    public void onIpodEvent(int type, long data1, long data2) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onIpodEvent(type, data1, data2);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }

    /**
     * iPod event callback.
     */
    public void onIpodAppInfoChanged(String appName, String appBundleid) {
        mHandler.post(() -> {
            int num = mListeners.beginBroadcast();
            for (int i = 0; i < num; i++) {
                try {
                    ((IIpodIapServiceListener) (mListeners.getBroadcastItem(i)))
                            .onIpodAppInfoChanged(appName, appBundleid);
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        });
    }
}
