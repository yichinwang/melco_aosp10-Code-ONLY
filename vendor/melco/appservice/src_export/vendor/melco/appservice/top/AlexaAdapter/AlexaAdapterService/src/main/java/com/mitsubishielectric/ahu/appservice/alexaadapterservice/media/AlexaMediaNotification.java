/**
 * @file        AlexaMediaNotification.java
 * Interface used to to send data to send broadcast to alexa media application.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import android.os.Bundle;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

import java.util.List;

/**
 * Interface used to to send data to send broadcast to alexa media application.
 */

public class AlexaMediaNotification implements IAlexaMediaNotification {

    /**
     * Variable to store the list of alexa app listeners.
     */
    private final RemoteCallbackList<IAlexaMediaListener> mAlexaMediaListeners = new RemoteCallbackList<>();

    /**
     * Variable to store the object of app service event listener.
     */
    private final MediaServiceEventHandler mHandler;

    /**
     * Constructor
     */
    public AlexaMediaNotification() {
        HandlerThread thread = new HandlerThread(AlexaMediaNotification.class.getName());
        thread.start();
        mHandler = new MediaServiceEventHandler(this, thread.getLooper());
    }

    /**
     * Method to begin the broadcast for alexa app listener.
     * @return remote callback list.
     */
    public int beginBroadcast() {
        return mAlexaMediaListeners.beginBroadcast();
    }

    /**
     * Method to finish broadcast the alexa app listener.
     */
    public void finishBroadcast() {
        mAlexaMediaListeners.finishBroadcast();
    }

    /**
     * Method to get the broadcast item the alexa app listener.
     * @return : broadcast item.
     */
    public IAlexaMediaListener getBroadcastItem(int item) {
        return mAlexaMediaListeners.getBroadcastItem(item);
    }

    /**
     * Method to register alexa media listener.
     * @param listener : listener
     */
    public void registerAlexaMediaListener(IAlexaMediaListener listener) {
        mAlexaMediaListeners.register(listener);
    }

    /**
     * Method to un-register alexa media listener.
     * @param listener : listener
     */
    public void unRegisterAlexaMediaListener(IAlexaMediaListener listener) {
        mAlexaMediaListeners.unregister(listener);
    }

    /**
     * Method to thumps down button status.
     *
     * @param state : thumps down state true if enabled.
     */
    @Override
    public void onThumbDownChanged(boolean state) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.THUMB_DOWN_CHANGED,
                state);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to thumps up button status.
     *
     * @param state : thumps up button state true if enabled.
     */
    @Override
    public void onThumbUpChanged(boolean state) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.THUMB_UP_CHANGED,
                state);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify shuffle mode status.
     *
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    @Override
    public void onShuffleModeChanged(boolean shuffleMode) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.SHUFFLE_MODE_CHANGED,
                shuffleMode);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify repeat mode status.
     *
     * @param loopMode : loop status true enabled else false.
     */
    @Override
    public void onLoopModeChanged(boolean loopMode) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.LOOP_MODE_CHANGED,
                loopMode);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify play state.
     *
     * @param playState : play state .
     */
    @Override
    public void onPlayStateChanged(int playState) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.PLAY_STATE_CHANGED,
                playState);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify authentication status.
     *
     * @param authState : authentication state.
     */
    @Override
    public void onAuthStateChanged(boolean authState) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.AUTH_STATE_CHANGED,
                authState);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify all play control status.
     *
     * @param controllers : list of cover-art.
     */
    @Override
    public void onControllerChanged(List<Controller> controllers) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.CONTROLLER_CHANGED,
                controllers);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify current song progress time.
     *
     * @param time : time.
     */
    @Override
    public void onPlaybackTimeChanged(long time) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.PLAYBACK_TIME_CHANGED,
                time);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify album art change to media.
     *
     * @param coverArt : cover-art.
     */
    @Override
    public void onAlbumCoverArtChanged(SharedMemory coverArt) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.ALBUM_COVER_ART_CHANGED,
                coverArt);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to notify music service provider logo change.
     *
     * @param sharedMemoryDay   : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    @Override
    public void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.MSP_LOGO_CHANGED);
        Bundle bundle = new Bundle();
        bundle.putParcelable(Constants.ARGUMENT1, sharedMemoryDay);
        bundle.putParcelable(Constants.ARGUMENT2, sharedMemoryNight);
        msg.setData(bundle);
        mHandler.sendMessage(msg);
    }

    /**
     * Method to send metadata to media application.
     * @param mediaMetadata : media metadata.
     */
    @Override
    public void onMetadataChanged(MediaMetadata mediaMetadata) {
        Message msg = mHandler.obtainMessage(Constants.AidlMediaNotifications.METADATA_CHANGED,
                mediaMetadata);
        mHandler.sendMessage(msg);
    }
}
