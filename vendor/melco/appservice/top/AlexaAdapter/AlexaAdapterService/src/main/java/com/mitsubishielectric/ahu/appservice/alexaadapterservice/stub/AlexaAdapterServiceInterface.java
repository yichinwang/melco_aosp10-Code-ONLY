/**
 * @file        AlexaAdapterServiceInterface.java
 * Used to updated all events from different API's from Manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterServiceInterface;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.PermissionManager;

import java.util.List;

/**
 * Implementation for IAlexaAdapterServiceInterface.java.
 */

public class AlexaAdapterServiceInterface extends IAlexaAdapterServiceInterface.Stub {

    /**
     * Method to register callback from AlexaAdapter to AlexaTestApp.
     * @param listener : alexaAdapter event to AlexaApp.
     * @param packageName : package name of forward caller.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     *                                     media session.
     */
    @Override
    public void registerAlexaAppListener(String packageName, String mediaBrowserServiceClassName,
                                         IAlexaAppListener listener) {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().registerAlexaAppListener(packageName,
                mediaBrowserServiceClassName, listener);
    }

    /**
     * Method to un-register callback from AlexaAdapter to AlexaApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    @Override
    public void unRegisterAlexaAppListener(IAlexaAppListener listener) {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().unRegisterAlexaAppListener(listener);
    }

    /**
     * Method to register callback from AlexaAdapter to MediaTestApp.
     * @param listener : alexaAdapter event to AlexaApp.
     * @param packageName : package name of forward caller.
     */
    @Override
    public void registerAlexaMediaListener(String packageName, IAlexaMediaListener listener) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().registerAlexaMediaListener(packageName, listener);
    }

    /**
     * Method to un-register callback from AlexaAdapter to MediaApp.
     * @param listener : alexaAdapter event to MediaApp.
     */
    @Override
    public void unRegisterAlexaMediaListener(IAlexaMediaListener listener) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().unRegisterAlexaMediaListener(listener);
    }

    /**
     * Method to register callback from AlexaAdapter to PhoneApp.
     * @param listener : alexaAdapter event to PhoneApp.
     */
    @Override
    public void registerAlexaPhoneListener(IAlexaPhoneListener listener) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().registerAlexaPhoneListener(listener);
    }

    /**
     * Method to un-register callback from AlexaAdapter to PhoneApp.
     * @param listener : alexaAdapter event to PhoneApp.
     */
    @Override
    public void unRegisterAlexaPhoneListener(IAlexaPhoneListener listener) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Interface for requesting AuthState.
     * and return void in AIDL.
     */
    @Override
    public void requestAuthState() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().requestAuthState();
    }

    /**
     * Interface for changing audio source.
     * and return void in AIDL.
     */
    @Override
    public void changeAudioSource() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().changeAudioSource();
    }

    /**
     * Interface for changing audio source at startup(IGN ON).
     * and return void in AIDL.
     */
    @Override
    public void forceChangeAudioSource() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().forceChangeAudioSource();
    }

    /**
     * Interface for changing the shuffle mode state.
     * and return void in AIDL.
     * @param shuffleMode : shuffle.
     */
    @Override
    public void changeShuffleMode(boolean shuffleMode) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().changeShuffleMode(shuffleMode);
    }

    /**
     * Interface for changing the loop mode state.
     * and return void in AIDL.
     * @param loopMode : loop state.
     */
    @Override
    public void changeLoopMode(boolean loopMode) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().changeLoopMode(loopMode);
    }

    /**
     * Interface for changing the ThumpsUp state.
     * and return void in AIDL.
     * @param state : thumps up state.
     */
    @Override
    public void changeThumbUpState(boolean state) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().changeThumbUpState(state);
    }

    /**
     * Interface for changing the ThumpsDown state.
     * and return void in AIDL.
     * @param state : thumps down state.
     */
    public void changeThumbDownState(boolean state) {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().changeThumbDownState(state);
    }

    /**
     * Interface for play next song.
     * and return void in AIDL.
     */
    @Override
    public void playNext() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().playNext();
    }

    /**
     * Interface for play previous song.
     * and return void in AIDL.
     */
    @Override
    public void playPrevious() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().playPrevious();
    }

    /**
     * Interface for play the song.
     * and return void in AIDL.
     */
    @Override
    public void play() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().play();
    }

    /**
     * Interface for pause the song.
     * and return void in AIDL.
     */
    @Override
    public void pause() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().pause();
    }

    /**
     * Method to request audio source change request.
     * @param audioSource : audio source.
     */
    @Override
    public void requestAudioSource(int audioSource) {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().requestAudioSource(audioSource);
    }

    /**
     * Method to abandon the audio source change action.
     * @param source : source.
     */
    @Override
    public void abandonAudioSource(int source) {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().abandonAudioSource(source);
    }

    /**
     * Method to update playback controller.
     * @param controllers : controller state.
     */
    @Override
    public void updatePlaybackController(List<Controller> controllers) {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().updatePlaybackController(controllers);
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    @Override
    public void interruptAlexaSession() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().interruptAlexaSession();
    }

    /**
     * This interface is called when requesting Alexa session close.
     */
    @Override
    public void closeAlexaSession() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().closeAlexaSession();
    }

    /**
    * This api is used to request metadata from alexa app.
    */
    @Override
    public void requestMetadata() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().requestMetadata();
    }

    /**
    * This api is used to request source playback state of from alexa source.
    */
    @Override
    public void requestPlaybackState() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().requestPlaybackState();
    }

    /**
     * This api is used to request get started button action.
     */
    @Override
    public void getStartedButtonActivated() {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().getStartedButtonActivated();
    }

    /**
     * This api is used to request alexa button action.
     */
    @Override
    public void alexaButtonActivated()  {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().alexaButtonActivated();
    }

    /**
     * This api is used to set carplay projection screen hidden status.
     * @param status : status
     * @throws RemoteException : remoteException
     */
    @Override
    public void setDisplayCardStatus(boolean status) throws RemoteException {
        PermissionManager.getInstance().checkForAlexaAppPermission();
        AlexaAdapterServiceManager.getInstance().setDisplayCardStatus(status);
    }

    /**
     * After calling this method, the latest status at the moment is notified.
     * @param listener : listener
     * @throws RemoteException : remoteException
     */
    @Override
    public void subscribeAlexaAdapterScreenListener(IAlexaAdapterScreenListener listener) throws RemoteException {
        PermissionManager.getInstance().checkForMelcoPermission();
        AlexaAdapterServiceManager.getInstance().subscribeAlexaAdapterScreenListener(listener);
    }
}
