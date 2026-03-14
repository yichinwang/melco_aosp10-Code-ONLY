///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IPodIapManager.java
/// @brief   The manager of iPod.
/// @details The manager of iPod.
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

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.IIpodIapPlayer;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.IIpodIapServiceListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The manager of iPod.
 */
public class IpodIapManager {


    private static final String TAG = IpodIapManager.class.getSimpleName();
    private static final int DELAY_MS = 250;
    private static final int RECONNECT_MESSAGE_WHAT = 0;
    private Context mContext;
    private IIpodIapPlayer mIIpodIapPlayer;
    private static IpodIapManager mInstance;
    private boolean mIsServiceBinded = false;
    private List<IpodIapManagerListener> mListeners = new ArrayList<IpodIapManagerListener>();

    /**
     * Get IpodIapManager instance.
     *
     * @param context  The context object.
     * @param listener The IpodIapManagerListener.
     * @return IpodIapManager instance.
     */
    public static synchronized IpodIapManager getInstance(Context context,
                                             IpodIapManagerListener listener) {
        LogUtil.info(TAG, "getInstance volatile ");
        if (mInstance == null) {
            mInstance = new IpodIapManager(context);
        }
        mInstance.registerIpodIapManagerListener(listener);
        return mInstance;
    }

    private IpodIapManager(Context context) {
        LogUtil.info(TAG, "IpodIapManager");
        mContext = context;
    }

    /**
     * Bind to IpodIapService.
     */
    private void bindToIpodIapService() {
        LogUtil.info(TAG, "bindToIpodIapService before mIsServiceBinded : "
                + mIsServiceBinded + " mContext : " + mContext);
        if (!mIsServiceBinded && mContext != null) {
            Intent intent = new Intent();
            intent.setAction(IpodIapConst.ACTION_IPOD_IAP);
            intent.setPackage(IpodIapConst.PACKAGE_NAME);
            mIsServiceBinded = mContext.bindService(intent, mServiceConnection,
                    Context.BIND_AUTO_CREATE);
        }
        if (!mIsServiceBinded) {
            mReconnectServiceHandler.removeMessages(RECONNECT_MESSAGE_WHAT);
            mReconnectServiceHandler.sendEmptyMessageDelayed(RECONNECT_MESSAGE_WHAT, DELAY_MS);
        }
        LogUtil.info(TAG, "bindToIpodIapService after mIsServiceBinded : "
                + mIsServiceBinded + " mContext : " + mContext);
    }

    /**
     * Unbind to IpodIapService.
     */
    private void unbindToIpodIapService() {
        LogUtil.info(TAG, "unbindToIpodIapService mContext : " + mContext);
        if (mContext != null) {
            mContext.unbindService(mServiceConnection);
            mIsServiceBinded = false;
        }
    }

    /**
     * Get IpodIapService.
     */
    private void getIpodIapService(IBinder binder) {
        LogUtil.info(TAG, "getIpodIapService iBinder : " + binder);
        mIIpodIapPlayer = IIpodIapPlayer.Stub.asInterface(binder);
        LogUtil.info(TAG, "getIpodIapService mIIpodIapPlayer : " + mIIpodIapPlayer);
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getIpodIapService mIIpodIapPlayer : null");
            return;
        }
        try {
            mIIpodIapPlayer.registerIpodIapServiceListener(mIIpodIapServiceListener);
            //ipodInit();
            for (IpodIapManagerListener listener : mListeners) {
                listener.onIpodIapInitSuccessful();
            }
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }

    }

    /**
     * Register iPod iAp manager listener.
     */
    public void registerIpodIapManagerListener(IpodIapManagerListener listener) {
        LogUtil.info(TAG, "registerIpodIapManagerListener");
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
     * Unregister iPod iAp manager listener.
     */
    public void unregisterIpodIapManagerListener(IpodIapManagerListener listener) {
        LogUtil.info(TAG, "unregisterIpodIapManagerListener");
        if (listener != null) {
            synchronized (mListeners) {
                if (mListeners.contains(listener)) {
                    mListeners.remove(listener);
                }
            }
        }
    }

    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LogUtil.info(TAG, "onServiceConnected name : " + name);

            if (name.equals(new ComponentName(IpodIapConst.PACKAGE_NAME,
                    IpodIapConst.SERVICE_CLASS_NAME))) {
                mIIpodIapPlayer = IIpodIapPlayer.Stub.asInterface(service);
                if (mIIpodIapPlayer != null) {
                    try {
                        mIIpodIapPlayer.registerIpodIapServiceListener(mIIpodIapServiceListener);
                        //ipodInit();
                        for (IpodIapManagerListener listener : mListeners) {
                            listener.onIpodIapInitSuccessful();
                        }
                    } catch (RemoteException excp) {
                        excp.printStackTrace();
                    }
                }
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected name = " + name);

            if (name.equals(new ComponentName(IpodIapConst.PACKAGE_NAME,
                    IpodIapConst.SERVICE_CLASS_NAME))) {
                try {
                    mIIpodIapPlayer.unregisterIpodIapServiceListener(mIIpodIapServiceListener);
                    mIIpodIapPlayer = null;
                    for (IpodIapManagerListener listener : mListeners) {
                        listener.onIpodIapInitError();
                    }
                } catch (RemoteException excp) {
                    excp.printStackTrace();
                }

                //Auto connect remote service
                mIsServiceBinded = false;
                mReconnectServiceHandler.sendEmptyMessageDelayed(RECONNECT_MESSAGE_WHAT, DELAY_MS);
            }
        }
    };

    //The handler for auto connect remote service if service disconnected.
    Handler mReconnectServiceHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            LogUtil.info(TAG, "mReconnectServiceHandler---handleMessage");
            super.handleMessage(msg);
            bindToIpodIapService();
        }
    };

    /**
     * Check bind service is successful.
     *
     * @return true is successful.
     */
    public boolean isServiceConnected() {
        return (mIIpodIapPlayer != null);
    }

    /**
     * init.
     */
    public void init(IBinder binder) {
        LogUtil.info(TAG, "init");
        //if (!mInstance.mIsServiceBinded) {
        //mInstance.bindToIpodIapService();
        //}
        if (mInstance != null) {
            mInstance.getIpodIapService(binder);
        }


    }

    /**
     * ipodInit.
     */
    private void ipodInit() {
        LogUtil.info(TAG, "ipodInit");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "ipodInit mIIpodIapPlayer == null");
            return;
        }
        //try {
        //    mIIpodIapPlayer.init();
        //} catch (RemoteException excp) {
        //    excp.printStackTrace();
        //}
    }

    /**
     * deinit.
     */
    public void deinit() {
        LogUtil.info(TAG, "deinit");
        if (mIIpodIapPlayer != null) {
            LogUtil.info(TAG, "deinit mIIpodIapPlayer == null");
            try {
                mIIpodIapPlayer.unregisterIpodIapServiceListener(mIIpodIapServiceListener);
                //ipodDeinit();
            } catch (RemoteException excp) {
                excp.printStackTrace();
            }
        }
        mListeners.clear();
        //if (mIsServiceBinded) {
        //unbindToIpodIapService();
        //}
        mIIpodIapPlayer = null;
        mInstance = null;
        mContext = null;
    }

    /**
     * ipodDeinit.
     */
    private void ipodDeinit() {
        LogUtil.info(TAG, "ipodDeinit");
        try {
            mIIpodIapPlayer.deinit();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    /**
     * Play iPod music.
     */
    public int play() {
        LogUtil.info(TAG, "play");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "play mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.play();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Pause iPod music.
     */
    public int pause() {
        LogUtil.info(TAG, "pause");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "pause mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.pause();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play or pause iPod music.
     */
    public int playOrPause() {
        LogUtil.info(TAG, "playOrPause");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playOrPause mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playOrPause();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play previous iPod music.
     */
    public int previous() {
        LogUtil.info(TAG, "previous");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "previous mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.previous();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play next iPod music.
     */
    public int next() {
        LogUtil.info(TAG, "next");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "next mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.next();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * repeat mode.
     */
    public int repeat() {
        LogUtil.info(TAG, "repeat");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "repeat mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.repeat();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * shuffle mode.
     */
    public int shuffle() {
        LogUtil.info(TAG, "shuffle");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "shuffle mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.shuffle();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * release play/pause/playOrPause/previous/next/repeat/shuffle key.
     */
    public int releaseKey() {
        LogUtil.info(TAG, "releaseKey");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "releaseKey mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.releaseKey();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Fast for ward iPod music.
     */
    public int startFastForward() {
        LogUtil.info(TAG, "startFastForward");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "startFastForward mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.startFastForward();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Rewind iPod music.
     */
    public int startRewind() {
        LogUtil.info(TAG, "startRewind");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "startRewind mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.startRewind();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Stop fast for ward or rewind iPod music.
     */
    public int stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "stopFastForwardOrRewind mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.stopFastForwardOrRewind();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play selection iPod music.
     */
    public int playCurrentSelection(int index) {
        LogUtil.info(TAG, "playCurrentSelection");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playCurrentSelection mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playCurrentSelection(index);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Start iPod audio.
     */
    public boolean startPlayAudio() {
        LogUtil.info(TAG, "startPlayAudio");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "startPlayAudio mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.startPlayAudio();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Stop iPod audio.
     */
    public boolean stopPlayAudio() {
        LogUtil.info(TAG, "stopPlayAudio");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "stopPlayAudio mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.stopPlayAudio();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Start update iPod info.
     */
    public boolean startNowPlayingUpdates() {
        LogUtil.info(TAG, "startNowPlayingUpdates");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "startNowPlayingUpdates mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.startNowPlayingUpdates();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Stop update iPod info.
     */
    public boolean stopNowPlayingUpdates() {
        LogUtil.info(TAG, "stopNowPlayingUpdates");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "stopNowPlayingUpdates mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.stopNowPlayingUpdates();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Switch iPod device.
     */
    public boolean switchIpodDevice(IpodDevice device) {
        LogUtil.info(TAG, "switchIpodDevice");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "switchIpodDevice mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.switchIpodDevice(device);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Get current track info.
     */
    public void getTrackInfo() {
        LogUtil.info(TAG, "getTrackInfo");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getTrackInfo mIIpodIapPlayer == null");
            return;
        }
        try {
            mIIpodIapPlayer.getTrackInfo();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    /**
     * Get play status.
     */
    public int getPlayStatus() {
        LogUtil.info(TAG, "getPlayStatus");
        int res = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getPlayStatus mIIpodIapPlayer == null");
            return res;
        }
        try {
            res = mIIpodIapPlayer.getPlayStatus();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return res;
    }

    /**
     * Jump to position.
     */
    public void seek(long milliseconds) {
        LogUtil.info(TAG, "seek");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "seek mIIpodIapPlayer == null");
            return;
        }
        try {
            mIIpodIapPlayer.seek(milliseconds);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    /**
     * Get current track duration.
     */
    public long getCurTrackDuration() {
        LogUtil.info(TAG, "getCurTrackDuration");
        long res = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getCurTrackDuration mIIpodIapPlayer == null");
            return res;
        }
        try {
            res = mIIpodIapPlayer.getCurTrackDuration();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return res;
    }

    /**
     * Get shuffle mode.
     */
    public int getShuffleMode() {
        LogUtil.info(TAG, "getShuffleMode");
        int res = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getShuffleMode mIIpodIapPlayer == null");
            return res;
        }
        try {
            res = mIIpodIapPlayer.getShuffleMode();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return res;
    }

    /**
     * Get repeat mode.
     */
    public int getRepeatMode() {
        LogUtil.info(TAG, "getRepeatMode");
        int res = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getRepeatMode mIIpodIapPlayer == null");
            return res;
        }
        try {
            res = mIIpodIapPlayer.getRepeatMode();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return res;
    }

    /**
     * Search.
     */
    public int searchDbRecord(String searchKey) {
        LogUtil.info(TAG, "SearchDbRecord");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "SearchDbRecord mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.searchDbRecord(searchKey);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Search track.
     */
    public int searchTrackDbRecord(String searchKey, IpodMediaInfo ipodMediaInfo) {
        LogUtil.info(TAG, "searchTrackDbRecord");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "searchTrackDbRecord mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.searchTrackDbRecord(searchKey, ipodMediaInfo);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Smart to find key word.
     */
    public List<String> findCategoryKeywordSearchCharacterCandidates(String keyword) {
        LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates"
                    + " mIIpodIapPlayer == null");
            return null;
        }
        try {
            return mIIpodIapPlayer.findCategoryKeywordSearchCharacterCandidates(keyword);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return null;
    }

    /**
     * Get iPod device info list.
     */
    public List<IpodDevice> getIpodDevices() {
        LogUtil.info(TAG, "getIpodDevice");
        List<IpodDevice> list = null;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getIpodDevice mIIpodIapPlayer == null");
            return list;
        }
        try {
            list = mIIpodIapPlayer.getIpodDevices();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return list;
    }

    /**
     * Get iPod artwork data.
     */
    public void getArtworkData() {
        LogUtil.info(TAG, "getArtworkData");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getArtworkData mIIpodIapPlayer == null");
            return;
        }
        try {
            mIIpodIapPlayer.getArtworkData();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    /**
     * Reset media list.
     * @return int size in the list.
     */
    public int resetMediaList() {
        LogUtil.info(TAG, "resetMediaList");
        int size = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "resetMediaList mIIpodIapPlayer == null");
            return size;
        }
        try {
            size = mIIpodIapPlayer.resetMediaList();
            LogUtil.info(TAG, "resetMediaList return size : " + size);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return size;
    }

    /**
     * Select media list.
     * @param index The item index(index start from 0) of list.
     * @param level The level(-1) of list.
     * @return int size in the list.
     */
    public int selectMediaList(int index,int level) {
        LogUtil.info(TAG, "selectMediaList index : " + index + " level : " + level);
        int size = -1;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "selectMediaList mIIpodIapPlayer == null");
            return size;
        }
        try {
            size = mIIpodIapPlayer.selectMediaList(index, level);
            LogUtil.info(TAG, "selectMediaList return size : " + size);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return size;
    }

    /**
     * Get media list.
     * @param start Get list from start.
     * @param count Get item number.
     * @return IpodMediaInfo Media info.
     */
    public IpodMediaInfo getMediaList(int start, int count) {
        LogUtil.info(TAG, "getMediaList start : " + start + " count : " + count);
        IpodMediaInfo mediaInfo = null;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getMediaList mIIpodIapPlayer == null");
            return mediaInfo;
        }
        try {
            mediaInfo = mIIpodIapPlayer.getMediaList(start, count);
            if (mediaInfo != null && mediaInfo.getMusicList() != null) {
                LogUtil.info(TAG, "getMediaList return IpodMediaInfo : " + mediaInfo.toString());
            }
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return mediaInfo;
    }

    /**
     * Get now playing list.
     * @param start Get list from start.
     * @param count Get item number.
     * @return IpodMediaInfo Media info.
     */
    public IpodMediaInfo getCurPlayingList(int start, int count) {
        LogUtil.info(TAG, "getCurPlayingList start : " + start + " count : " + count);
        IpodMediaInfo mediaInfo = null;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getCurPlayingList mIIpodIapPlayer == null");
            return mediaInfo;
        }
        try {
            mediaInfo = mIIpodIapPlayer.getCurPlayingList(start, count);
            if (mediaInfo != null && mediaInfo.getMusicList() != null) {
                LogUtil.info(TAG, "getCurPlayingList return IpodMediaInfo : "
                        + mediaInfo.toString());
            }
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return mediaInfo;
    }

    /**
     * Play song by index.
     */
    public int playSongByTrackIndex(int index) {
        LogUtil.info(TAG, "playSongByTrackIndex "
                + " index : " + index);
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playSongByTrackIndex mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playSongByTrackIndex(index);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Get iPod connect status.
     */
    public boolean getIpodConnectStatus() {
        LogUtil.info(TAG, "getIpodConnectStatus");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getIpodConnectStatus mIIpodIapPlayer == null");
            return false;
        }
        try {
            return mIIpodIapPlayer.getIpodConnectStatus();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return false;
    }

    /**
     * Get now playing iPod music index.
     */
    public long getNowPlayingTrackIndex() {
        LogUtil.info(TAG, "getNowPlayingTrackIndex");
        long trackIndex = 0;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getNowPlayingTrackIndex mIIpodIapPlayer == null");
            return trackIndex;
        }
        try {
            trackIndex = mIIpodIapPlayer.getNowPlayingTrackIndex();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        LogUtil.info(TAG, "getNowPlayingTrackIndex trackIndex : " + trackIndex);
        return trackIndex;
    }

    /**
     * Get now playing iPod music playlist number.
     */
    public long getNumPlayingTracks() {
        LogUtil.info(TAG, "getNumPlayingTracks");
        long total = 0;
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getNumPlayingTracks mIIpodIapPlayer == null");
            return total;
        }
        try {
            total = mIIpodIapPlayer.getNumPlayingTracks();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        LogUtil.info(TAG, "getNowPlayingTrackIndex total : " + total);
        return total;
    }

    /**
     * Get iPod jump list.
     */
    public int getIpodJumpList() {
        LogUtil.info(TAG, "getIpodJumpList");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getNumPlayingTracks mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.getIpodJumpList();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play song list.
     */
    public int playSongList(int trackIndex, String[] pidlist) {
        LogUtil.info(TAG, "playSongList");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playSongList mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playSongList(trackIndex, pidlist);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play song by PID.
     */
    public int playSongByPid(int trackPid) {
        LogUtil.info(TAG, "playSongByPid "
                + " trackPid : " + trackPid);
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playSongByPid mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playSongByPid(trackPid);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Play current all songs.
     */
    public int playCurrentAllSongs(int bchangeMode) {
        LogUtil.info(TAG, "playCurrentAllSongs");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "playCurrentAllSongs mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.playCurrentAllSongs(bchangeMode);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Shuffle Play current all song.
     */
    public int shufflePlayCurrentAllSongs(int bchangeMode) {
        LogUtil.info(TAG, "shufflePlayCurrentAllSongs");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "shufflePlayCurrentAllSongs mIIpodIapPlayer == null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        try {
            return mIIpodIapPlayer.shufflePlayCurrentAllSongs(bchangeMode);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    /**
     * Get sub contents info.
     */
    public IpodMediaInfo getSubContentsAllMediaItems(int startIndex, int count) {
        LogUtil.info(TAG, "getSubContentsAllMediaItems");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getSubContentsAllMediaItems mIIpodIapPlayer == null");
            return null;
        }
        try {
            return mIIpodIapPlayer.getSubContentsAllMediaItems(startIndex, count);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return null;
    }

    /**
     * Get device name.
     */
    public String getDeviceName() {
        LogUtil.info(TAG, "getDeviceName");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "getDeviceName mIIpodIapPlayer == null");
            return null;
        }
        try {
            return mIIpodIapPlayer.getDeviceName();
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
        return null;
    }

    /**
     * Register iPod Listener.
     */
    public void registerIpodIapServiceListener(IIpodIapServiceListener listener) {
        LogUtil.info(TAG, "registerIpodIapServiceListener");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "addIpodIapServiceListener mIIpodIapPlayer == null");
            return;
        }
        try {
            mIIpodIapPlayer.registerIpodIapServiceListener(listener);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    /**
     * Unregister iPod Listener.
     */
    public void unregisterIpodIapServiceListener(IIpodIapServiceListener listener) {
        LogUtil.info(TAG, "unregisterIpodIapServiceListener");
        if (mIIpodIapPlayer == null) {
            LogUtil.info(TAG, "removeIpodIapServiceListener mIIpodIapPlayer == null");
            return;
        }
        try {
            mIIpodIapPlayer.unregisterIpodIapServiceListener(listener);
        } catch (RemoteException excp) {
            excp.printStackTrace();
        }
    }

    private IIpodIapServiceListener mIIpodIapServiceListener = new IIpodIapServiceListener.Stub() {


        @Override
        public void onConnectStatusChanged(int connectStatus, IpodDevice device) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onConnectStatusChanged(connectStatus, device);
            }
        }

        @Override
        public void onTrackMsOffsetChanged(long trackMsOffset) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onTrackMsOffsetChanged(trackMsOffset);
            }
        }

        @Override
        public void onTrackMsDuration(long trackMsDuration) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onTrackMsDuration(trackMsDuration);
            }
        }

        @Override
        public void onPlayStatusChanged(int playStatus) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onPlayStatusChanged(playStatus);
            }
        }

        @Override
        public void onShuffleModeChanged(int shuffleMode) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onShuffleModeChanged(shuffleMode);
            }
        }

        @Override
        public void onRepeatModeChanged(int repeatMode) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onRepeatModeChanged(repeatMode);
            }
        }

        @Override
        public void onTrackIndexChanged() {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onTrackIndexChanged();
            }
        }

        @Override
        public void onTracksNumChanged(int status) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onTracksNumChanged(status);
            }
        }

        @Override
        public void onGettingArtworkDataSuccess(String path) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onGettingArtworkDataSuccess(path);
            }
        }

        @Override
        public void onBtComponentInformation(int data1, int data2) {
        }

        @Override
        public void onBtConnectionUpdate(int data1, int data2) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onA2dpConnectStatusChanged(data1, data2);
            }
        }

        @Override
        public void onGettingTrackInfoSuccess(IpodId3Info ipodId3Info) {
            LogUtil.info(TAG,"onGettingTrackInfoSuccess");
            for (IpodIapManagerListener listener : mListeners) {
                listener.onGettingTrackInfoSuccess(ipodId3Info);
            }
        }

        @Override
        public void onGettingSearchListSuccess(IpodMediaInfo ipodMediaInfo) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onGettingSearchListSuccess(ipodMediaInfo);
            }
        }

        @Override
        public void onMediaUpdateProgress(int port, int progress, int count) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onMediaUpdateProgress(port, progress, count);
            }
        }

        @Override
        public void onElapsedTimeAvailable(int status) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onElapsedTimeAvailable(status);
            }
        }

        @Override
        public void onIpodErrorNotification(int errorCode) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onIpodErrorNotification(errorCode);
            }
        }

        @Override
        public void onIpodArtworkChanged(String path) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onIpodArtworkChanged(path);
            }
        }

        @Override
        public void onGettingIpodJumpSuccess(List<IpodJumpIndexInfo> ipodJumpIndexList) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onGettingIpodJumpSuccess(ipodJumpIndexList);
            }
        }

        @Override
        public void onIpodEvent(int type, long data1, long data2) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onIpodEvent(type, data1, data2);
            }
        }

        @Override
        public void onIpodAppInfoChanged(String appName, String appBundleid) {
            for (IpodIapManagerListener listener : mListeners) {
                listener.onIpodAppInfoChanged(appName, appBundleid);
            }
        }
    };


}
