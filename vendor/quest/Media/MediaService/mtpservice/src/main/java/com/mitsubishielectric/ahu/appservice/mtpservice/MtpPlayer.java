/**
 * @file        MtpPlayer.java
 * @brief       This class is responsible for Mtp play related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for handling Mtp play related tasks.
 */
public class MtpPlayer {

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * Constructor for initialization.
     */
    public MtpPlayer(IMtpServiceNotification mtpServiceNotification) {
        TraceLog.entryLog();
        mMtpServiceNotification = mtpServiceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize MTP player services.
     */
    public boolean initPlayer() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Function to play a media item using BrowseContext.
     * @param itemContext : Browse context.
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mMtpServiceClient.playUsingContext(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from MTP
     */
    public void play() {
        TraceLog.entryLog();
        mMtpServiceClient.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     * @param isStop : status of stop or normal pause
     */
    public void pause(boolean isStop) {
        TraceLog.entryLog();
        mMtpServiceClient.pause(isStop);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media items in given direction.
     * @param skipDirection : Direction to skip
     */
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        mMtpServiceClient.skip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info for seeking in current media item.
     * @param  seekInfo  the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        mMtpServiceClient.seek(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status of media items.
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mMtpServiceClient.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status of media items.
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = mMtpServiceClient.getRepeatStatus();
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set repeat status of media items.
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mMtpServiceClient.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status of media items.
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus = mMtpServiceClient.getShuffleStatus();
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mMtpServiceClient.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        boolean playStatus = mMtpServiceClient.getPlayStatus();
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo: current playing track info
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getCurrentTrackData();
    }

    /**
     * @brief API to get current AlbumArt
     * @return String : current AlbumArt
     */
    public String readAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.readAlbumArt();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getErrorStatus();
    }
}
