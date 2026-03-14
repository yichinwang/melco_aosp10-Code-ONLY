/**
 * @file       IAlexaAdapterInterface.java
 * @brief      Interfaces for AlexaAdapter.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub.AlexaAdapterPhoneListener;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterManagerListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;

import java.util.List;

public interface IAlexaAdapterInterface {

    /**
     * @brief Method to register callback from AlexaAdapter to AlexaApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    void registerAlexaAppListener(IAlexaAdapterManagerListener listener);

    /**
     * @brief Method to register callback from AlexaAdapter to MediaApp.
     * @param alexaMediaListener : alexaAdapter event to MediaApp.
     */
    void registerAlexaMediaListener(IAlexaAdapterMediaListener alexaMediaListener);

    /**
     * @brief Method to register callback from AlexaAdapter to PhoneApp.
     * @param alexaAdapterPhoneListener : alexaAdapter event to PhoneApp.
     */
    void registerAlexaPhoneListener(AlexaAdapterPhoneListener alexaAdapterPhoneListener);

    /**
     * @brief Interface for requesing AuthState and return void in AIDL.
     */
    void requestAuthState();

    /**
     * @brief Interface for changing audio source.
     */
    void changeAudioSource();

    /**
     * @brief Interface for changing audio source at start IGN ON.
     */
    void forceChangeAudioSource();

    /**
     * @brief Interface for changing the shuffle mode state.
     * @param shuffleMode : thumps up state.
     */
    void changeShuffleMode(boolean shuffleMode);

    /**
     * @brief Interface for changing the loop mode state.
     * @param loopMode : thumps up state.
     */
    void changeLoopMode(boolean loopMode);

    /**
     * @brief Interface for changing the ThumpsUp state.
     * @param state : thumps up state.
     */
    void changeThumbUpState(boolean state);

    /**
     * @brief Interface for changing the ThumpsDown state.
     * @param state : thumps up state.
     */
    void changeThumbDownState(boolean state);

    /**
     * @brief Interface for play next song.
     */
    void playNext();

    /**
     * @brief Interface for play previous song.
     */
    void playPrevious();

    /**
     * @brief Interface for play the song.
     */
    void play();

    /**
     * @brief Interface for pause the song.
     */
    void pause();

    /**
     * @brief Interfase for current playback time.
     * @param time : playback time.
     */
    void changePlaybackTime(long time);

    /**
     * @brief Method to request audio source change request.
     * @param audioSource : audio source.
     */
    void requestAudioSource(int audioSource);

    /**
     * @brief Method to abandon alexa session.
     * @param source : state.
     */
    void abandonAudioSource(int source);

    /**
     * @brief Method to update playback controller.
     * @param controllers : playback controller.
     */
    void updatePlaybackController(List<Controller> controllers);

    /**
     * @brief This interface is called when requesting Alexa session interrupt.
     */
    void interruptAlexaSession();

    /**
     * @brief This interface is called when requesting Alexa session close.
     */
    void closeAlexaSession();

    /**
     * @brief This interface is called when get Started Button Activated.
     */
    void getStartedButtonActivated();

    /**
     * @brief This interface is called when alexa Button Activated.
     */
    void alexaButtonActivated();

    /**
     * @brief this interface is used to subscribe the alexa screen listeners.
     * @param listener : listener.
     */
    void subscribeAlexaAdapterScreenListener(IAlexaAdapterScreenListener listener);
    /**
     * @brief This interface is used to set display card status.
     * @param status : status.
     */
    void setDisplayCardStatus(boolean status);
    
}
