///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIapManagerProxyListener.java
/// @brief   The listener of IpodIapManagerProxy.
/// @details The listener of IpodIapManagerProxy.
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

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDataInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;

import java.util.List;

/**
 * The listener of IpodIapManagerProxy.
 */
public interface IpodIapManagerProxyListener {

    /**
     * iPod iAp init successful.
     */
    void onIpodIapInitSuccessful();

    /**
     * iPod iAp init error.
     */
    void onIpodIapInitError();

    /**
     * iPod connect status change callback.
     */
    void onConnectStatusChanged(int connectStatus, IpodDevice device);

    /**
     * iPod track offset change callback ms.
     */
    void onTrackMsOffsetChanged(long trackMsOffset);

    /**
     * iPod track duration callback ms.
     */
    void onTrackMsDuration(long trackMsDuration);

    /**
     * iPod play status change callback.
     */
    void onPlayStatusChanged(int playStatus);

    /**
     * iPod shuffle mode change callback.
     */
    void onShuffleModeChanged(int shuffleMode);

    /**
     * iPod repeat mode change callback.
     */
    void onRepeatModeChanged(int repeatMode);

    /**
     * iPod track index change callback.
     */
    void onTrackIndexChanged();

    /**
     * iPod track count num change callback.
     */
    void onTracksNumChanged(int status);

    /**
     * iPod artwork callback.
     */
    void onGettingArtworkDataSuccess(String path);

    /**
     * Callback when A2DP connect status change.
     */
    void onA2dpConnectStatusChanged(int status, int usbPort);

    /**
     * Get iPod now playing track info success callback.
     */
    void onGettingTrackInfoSuccess(IpodId3Info ipodId3Info);

    /**
     * Get iPod search music list success callback.
     */
    void onGettingSearchListSuccess(IpodMediaInfo ipodMediaInfo);

    /**
     * Media update progress 0 ~ 100.
     */
    void onMediaUpdateProgress(int port, int progress, int count);

    /**
     * Set elapsed time available.
     */
    void onElapsedTimeAvailable(int status);

    /**
     * Notification iPod error info.
     */
    void onIpodErrorNotification(int errorCode);

    /**
     * Artwork changed callback.
     */
    void onIpodArtworkChanged(String path);

    /**
     * Get iPod jump list success callback.
     */
    void onGettingIpodJumpSuccess(List<IpodJumpIndexInfo> ipodJumpIndexList);

    /**
     * iPod event callback.
     */
    void onIpodEvent(int type, long data1, long data2);

    /**
      * iPod app info callback.
      */
    default void onIpodAppInfoChanged(String appName, String appBundleid) {}
}
