///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIapManagerProxy.java
/// @brief   The proxy of IpodIapManager.
/// @details The proxy of IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-25                   haifeng-zhang                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The manager proxy of iPod.
 */
public class IpodIapManagerProxy {

    private static final String TAG = IpodIapManagerProxy.class.getSimpleName();
    private static IpodIapManagerProxy mInstance;
    private IpodIapManager mIpodIapManager;
    private Context mContext;
    private List<IpodIapManagerProxyListener> mListeners = new ArrayList<>();


    /**
     * Get IpodManagerProxy instance.
     *
     * @param context The context object.
     * @return IpodIapManagerProxy instance.
     */
    public static synchronized IpodIapManagerProxy getInstance(Context context) {
        LogUtil.info(TAG, "getInstance volatile");
        if (mInstance == null) {
            mInstance = new IpodIapManagerProxy(context);
        }
        return mInstance;
    }

    private IpodIapManagerProxy(Context context) {
        LogUtil.info(TAG, "IpodIapManagerProxy");
        mIpodIapManager = IpodIapManager.getInstance(context, mIpodIapManagerListener);
        mContext = context;
    }

    /**
     * init.
     */
    public void init(IBinder binder) {
        LogUtil.info(TAG, "init");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"init mIpodIapManager : null");
            return;
        }
        mIpodIapManager.init(binder);
    }

    /**
     * uninit.
     */
    public void uninit() {
        LogUtil.info(TAG, "uninit");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"uninit mIpodIapManager : null");
            return;
        }
        mIpodIapManager.unregisterIpodIapManagerListener(mIpodIapManagerListener);
        mIpodIapManager.deinit();
        mIpodIapManager = null;
        mInstance = null;
        mContext = null;
        mListeners.clear();
    }

    /**
     * Play iPod music.
     */
    public int play() {
        LogUtil.info(TAG, "play");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"play mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.play();
    }

    /**
     * Pause iPod music.
     */
    public int pause() {
        LogUtil.info(TAG, "pause");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"pause mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.pause();
    }

    /**
     * Play or pause iPod music.
     */
    public int playOrPause() {
        LogUtil.info(TAG, "playOrPause");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"playOrPause mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.playOrPause();
    }

    /**
     * Play previous iPod music.
     */
    public int previous() {
        LogUtil.info(TAG, "previous");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"previous mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.previous();
    }

    /**
     * Play next iPod music.
     */
    public int next() {
        LogUtil.info(TAG, "next");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"next mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.next();
    }

    /**
     * repeat mode.
     */
    public int repeat() {
        LogUtil.info(TAG, "repeat");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"repeat mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.repeat();
    }

    /**
     * shuffle mode.
     */
    public int shuffle() {
        LogUtil.info(TAG, "shuffle");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"shuffle mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.shuffle();
    }

    /**
     * release play/pause/playOrPause/previous/next/repeat/shuffle key.
     */
    public int releaseKey() {
        LogUtil.info(TAG, "releaseKey");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"releaseKey mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.releaseKey();
    }

    /**
     * Fast for ward iPod music.
     */
    public int startFastForward() {
        LogUtil.info(TAG, "startFastForward");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"startFastForward mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.startFastForward();
    }

    /**
     * Rewind iPod music.
     */
    public int startRewind() {
        LogUtil.info(TAG, "startRewind");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"startRewind mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.startRewind();
    }

    /**
     * Stop fast for ward or rewind iPod music.
     */
    public int stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"stopFastForwardOrRewind mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.stopFastForwardOrRewind();
    }

    /**
     * Play selection iPod music.
     */
    public int playCurrentSelection(int index) {
        LogUtil.info(TAG, "playCurrentSelection : " + "index");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"playCurrentSelection mIpodIapManager : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.playCurrentSelection(index);
    }

    /**
     * Start iPod audio.
     */
    public boolean startPlayAudio() {
        LogUtil.info(TAG, "startPlayAudio");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"startPlayAudio mIpodIapManager : null");
            return false;
        }
        return mIpodIapManager.startPlayAudio();
    }

    /**
     * Stop iPod audio.
     */
    public boolean stopPlayAudio() {
        LogUtil.info(TAG, "stopPlayAudio");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"stopPlayAudio mIpodIapManager : null");
            return false;
        }
        return mIpodIapManager.stopPlayAudio();
    }

    /**
     * Start update iPod info.
     */
    public boolean startNowPlayingUpdates() {
        LogUtil.info(TAG, "startNowPlayingUpdates");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"startNowPlayingUpdates mIpodIapManager : null");
            return false;
        }
        return mIpodIapManager.startNowPlayingUpdates();
    }

    /**
     * Stop update iPod info.
     */
    public boolean stopNowPlayingUpdates() {
        LogUtil.info(TAG, "stopNowPlayingUpdates");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"stopNowPlayingUpdates mIpodIapManager : null");
            return false;
        }
        return mIpodIapManager.stopNowPlayingUpdates();
    }

    /**
     * Change iPod device.
     */
    public boolean switchIpodDevice(IpodDevice device) {
        LogUtil.info(TAG, "switchIpodDevice");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"switchIpodDevice mIpodIapManager : null");
            return false;
        }
        return mIpodIapManager.switchIpodDevice(device);
    }

    /**
     * Get current track info.
     */
    public void getTrackInfo() {
        LogUtil.info(TAG, "getTrackInfo");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"getTrackInfo mIpodIapManager : null");
            return;
        }
        mIpodIapManager.getTrackInfo();
    }

    /**
     * Get play status.
     */
    public int getPlayStatus() {
        LogUtil.info(TAG, "getPlayStatus");
        int res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"getPlayStatus mIpodIapManager : null");
            return res;
        }
        res = mIpodIapManager.getPlayStatus();
        return res;
    }

    /**
     * Jump to position.
     */
    public void seek(long milliseconds) {
        LogUtil.info(TAG, "seek milliseconds : " + "milliseconds");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG,"seek mIpodIapManager : null");
            return;
        }
        mIpodIapManager.seek(milliseconds);
    }

    /**
     * Get current track duration.
     */
    public long getCurTrackDuration() {
        LogUtil.info(TAG, "getCurTrackDuration");
        long res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getCurTrackDuration mIpodIapManager == null");
            return res;
        }
        res = mIpodIapManager.getCurTrackDuration();
        return res;
    }

    /**
     * Get shuffle mode.
     */
    public int getShuffleMode() {
        LogUtil.info(TAG, "getShuffleMode");
        int res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getShuffleMode mIpodIapManager == null");
            return res;
        }
        res = mIpodIapManager.getShuffleMode();
        return res;
    }

    /**
     * Get repeat mode.
     */
    public int getRepeatMode() {
        LogUtil.info(TAG, "getRepeatMode");
        int res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getRepeatMode mIpodIapManager == null");
            return res;
        }
        res = mIpodIapManager.getRepeatMode();
        return res;
    }

    /**
     * Search.
     */
    public int searchDbRecord(String searchKey) {
        LogUtil.info(TAG, "SearchDbRecord");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "SearchDbRecord mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.searchDbRecord(searchKey);
    }

    /**
     * Search track.
     */
    public int searchTrackDbRecord(String searchKey, IpodMediaInfo ipodMediaInfo) {
        LogUtil.info(TAG, "searchTrackDbRecord");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "searchTrackDbRecord mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.searchTrackDbRecord(searchKey, ipodMediaInfo);
    }

    /**
     * Smart to find key word.
     */
    public List<String> findCategoryKeywordSearchCharacterCandidates(String keyword) {
        LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates"
                    + " mIpodIapManager == null");
            return null;
        }
        return mIpodIapManager.findCategoryKeywordSearchCharacterCandidates(keyword);
    }

    /**
     * Get iPod device info list.
     */
    public List<IpodDevice> getIpodDevices() {
        LogUtil.info(TAG, "getIpodDevice");
        List<IpodDevice> list = null;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getIpodDevice mIpodIapManager == null");
            return list;
        }
        list = mIpodIapManager.getIpodDevices();
        return list;
    }

    /**
     * Get iPod artwork data.
     */
    public void getArtworkData() {
        LogUtil.info(TAG, "getArtworkData");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getArtworkData mIpodIapManager == null");
            return;
        }
        mIpodIapManager.getArtworkData();
    }

    /**
     * Reset media list.
     * @return int size in the list.
     */
    public int resetMediaList() {
        LogUtil.info(TAG, "resetMediaList");
        int res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "resetMediaList mIpodIapManager == null");
            return res;
        }
        res = mIpodIapManager.resetMediaList();
        return res;
    }

    /**
     * Select media list.
     * @param index The item index(index start from 0) of list.
     * @param level The level(-1) of list.
     * @return int size in the list.
     */
    public int selectMediaList(int index,int level) {
        LogUtil.info(TAG, "selectMediaList");
        int res = -1;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "selectMediaList mIpodIapManager == null");
            return res;
        }
        res = mIpodIapManager.selectMediaList(index, level);
        return res;
    }

    /**
     * Get media list.
     * @param start Get list from start.
     * @param count Get item number.
     * @return IpodMediaInfo Media info.
     */
    public IpodMediaInfo getMediaList(int start, int count) {
        LogUtil.info(TAG, "getMediaList");
        IpodMediaInfo mediaInfo = null;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getMediaList mIpodIapManager == null");
            return mediaInfo;
        }
        mediaInfo = mIpodIapManager.getMediaList(start, count);
        return mediaInfo;
    }

    /**
     * Get now playing list.
     * @param start Get list from start.
     * @param count Get item number.
     * @return IpodMediaInfo Media info.
     */
    public IpodMediaInfo getCurPlayingList(int start, int count) {
        LogUtil.info(TAG, "getCurPlayingList");
        IpodMediaInfo mediaInfo = null;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getCurPlayingList mIpodIapManager == null");
            return mediaInfo;
        }
        mediaInfo = mIpodIapManager.getCurPlayingList(start, count);
        return mediaInfo;
    }

    /**
     * Play song by index.
     */
    public int playSongByTrackIndex(int index) {
        LogUtil.info(TAG, "playSongByTrackIndex "
                + " index : " + index);
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "playSongByTrackIndex mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.playSongByTrackIndex(index);
    }

    /**
     * Get iPod connect status.
     */
    public boolean getIpodConnectStatus() {
        LogUtil.info(TAG, "getIpodConnectStatus");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getIpodConnectStatus mIpodIapManager == null");
            return false;
        }
        return mIpodIapManager.getIpodConnectStatus();
    }

    /**
     * Get now playing iPod music index.
     */
    public long getNowPlayingTrackIndex() {
        LogUtil.info(TAG, "getNowPlayingTrackIndex");
        long trackIndex = 0;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getNowPlayingTrackIndex mIpodIapManager == null");
            return trackIndex;
        }
        trackIndex = mIpodIapManager.getNowPlayingTrackIndex();
        LogUtil.info(TAG, "getNowPlayingTrackIndex trackIndex : " + trackIndex);
        return trackIndex;
    }

    /**
     * Get now playing iPod music playlist number.
     */
    public long getNumPlayingTracks() {
        LogUtil.info(TAG, "getNumPlayingTracks");
        long total = 0;
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getNumPlayingTracks mIpodIapManager == null");
            return total;
        }
        total = mIpodIapManager.getNumPlayingTracks();
        LogUtil.info(TAG, "getNowPlayingTrackIndex total : " + total);
        return total;
    }

    /**
     * Get iPod jump list.
     */
    public int getIpodJumpList() {
        LogUtil.info(TAG, "getIpodJumpList");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getNumPlayingTracks mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.getIpodJumpList();
    }

    /**
     * Play song list.
     */
    public int playSongList(int trackIndex, String[] pidlist) {
        LogUtil.info(TAG, "playSongList");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "playSongList mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.playSongList(trackIndex, pidlist);
    }

    /**
     * Play song by PID.
     */
    public int playSongByPid(int trackPid) {
        LogUtil.info(TAG, "playSongByPid "
                + " trackPid : " + trackPid);
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "playSongByPid mIpodIapManager == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        return mIpodIapManager.playSongByPid(trackPid);
    }

    /**
     * Get sub contents info.
     */
    public IpodMediaInfo getSubContentsAllMediaItems(int startIndex, int count) {
        LogUtil.info(TAG, "getSubContentsAllMediaItems");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getSubContentsAllMediaItems mIpodIapManager == null");
            return null;
        }
        return mIpodIapManager.getSubContentsAllMediaItems(startIndex, count);
    }

    /**
     * Get device name.
     */
    public String getDeviceName() {
        LogUtil.info(TAG, "getDeviceName");
        if (mIpodIapManager == null) {
            LogUtil.info(TAG, "getDeviceName mIpodIapManager == null");
            return null;
        }
        return mIpodIapManager.getDeviceName();
    }

    /**
     * Add iPod Listener.
     */
    public void registerIpodIapManagerProxyListener(IpodIapManagerProxyListener listener) {
        LogUtil.info(TAG, "registerIpodIapManagerProxyListener");
        if (listener != null) {
            synchronized (mListeners) {
                if (mListeners.contains(listener)) {
                    return;
                }
                mListeners.add(listener);
            }
        }
    }

    /**
     * Remove iPod Listener.
     */
    public void unregisterIpodIapManagerProxyListener(IpodIapManagerProxyListener listener) {
        LogUtil.info(TAG, "unregisterIpodIapManagerProxyListener");
        if (listener != null) {
            synchronized (mListeners) {
                if (mListeners.contains(listener)) {
                    mListeners.remove(listener);
                }
            }
        }
    }

    private IpodIapManagerListener mIpodIapManagerListener = new IpodIapManagerListener() {
        @Override
        public void onIpodIapInitSuccessful() {
            LogUtil.info(TAG, "onIpodIapInitSuccessful");
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onIpodIapInitSuccessful();
            }
        }

        @Override
        public void onIpodIapInitError() {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onIpodIapInitError();
            }
        }

        @Override
        public void onConnectStatusChanged(int connectStatus, IpodDevice device) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onConnectStatusChanged(connectStatus, device);
            }
        }

        @Override
        public void onTrackMsOffsetChanged(long trackMsOffset) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onTrackMsOffsetChanged(trackMsOffset);
            }
        }

        @Override
        public void onTrackMsDuration(long trackMsDuration) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onTrackMsDuration(trackMsDuration);
            }
        }

        @Override
        public void onPlayStatusChanged(int playStatus) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onPlayStatusChanged(playStatus);
            }
        }

        @Override
        public void onShuffleModeChanged(int shuffleMode) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onShuffleModeChanged(shuffleMode);
            }
        }

        @Override
        public void onRepeatModeChanged(int repeatMode) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onRepeatModeChanged(repeatMode);
            }
        }

        @Override
        public void onTrackIndexChanged() {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onTrackIndexChanged();
            }
        }

        @Override
        public void onTracksNumChanged(int status) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onTracksNumChanged(status);
            }
        }

        @Override
        public void onGettingArtworkDataSuccess(String path) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onGettingArtworkDataSuccess(path);
            }
        }

        @Override
        public void onA2dpConnectStatusChanged(int status, int usbPort) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onA2dpConnectStatusChanged(status, usbPort);
            }
        }

        @Override
        public void onGettingTrackInfoSuccess(IpodId3Info ipodId3Info) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onGettingTrackInfoSuccess(ipodId3Info);
            }
        }

        @Override
        public void onGettingSearchListSuccess(IpodMediaInfo ipodMediaInfo) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onGettingSearchListSuccess(ipodMediaInfo);
            }
        }

        @Override
        public void onMediaUpdateProgress(int port, int progress, int count) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onMediaUpdateProgress(port, progress, count);
            }
        }

        @Override
        public void onElapsedTimeAvailable(int status) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onElapsedTimeAvailable(status);
            }
        }

        @Override
        public void onIpodErrorNotification(int errorCode) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onIpodErrorNotification(errorCode);
            }
        }

        @Override
        public void onIpodArtworkChanged(String path) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onIpodArtworkChanged(path);
            }
        }

        @Override
        public void onGettingIpodJumpSuccess(List<IpodJumpIndexInfo> ipodJumpIndexList) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onGettingIpodJumpSuccess(ipodJumpIndexList);
            }
        }

        @Override
        public void onIpodEvent(int type, long data1, long data2) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                listener.onIpodEvent(type, data1, data2);
            }
        }

        @Override
        public void onIpodAppInfoChanged(String appName, String appBundleid) {
            for (IpodIapManagerProxyListener listener : mListeners) {
                LogUtil.info(TAG, "onIpodAppInfoChanged appName : " + appName + " appBundleid : " + appBundleid);
                listener.onIpodAppInfoChanged(appName, appBundleid);
            }
        }


    };

}
