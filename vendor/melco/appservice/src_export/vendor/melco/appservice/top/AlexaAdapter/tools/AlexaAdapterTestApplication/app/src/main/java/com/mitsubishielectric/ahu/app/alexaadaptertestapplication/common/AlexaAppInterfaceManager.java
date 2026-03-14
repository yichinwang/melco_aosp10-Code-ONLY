/**
 * @file       AlexaAppInterfaceManager.java
 * @brief      AlexaAppInterfaceManager will be used to communicate with AlexaAdapter.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.logviewer.LogViewerManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media.AlexaTestAppMediaManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub.AlexaAdapterPhoneListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub.AlexaAppListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub.AlexaMediaListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.stub.AlexaScreenListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaAdapterInterface;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaAppCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaSessionCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaScreenCallback;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterManagerListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;

import java.util.List;

public class AlexaAppInterfaceManager implements IAlexaAdapterInterface {

    private static final String TAG = AlexaAppInterfaceManager.class.getSimpleName();
    private static AlexaAppInterfaceManager sInstance;
    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            //AlexaAdapterLog.log(TAG, "#onServiceConnected()");
            if (!mServiceRegistered) {
                AlexaAdapterManager.setBinder(service);
                AlexaAdapterManager.getInstance()
                        .subscribeAlexaAdapterListener(Constants.ALEXA_TEST_APP_PKG,
                                Constants.MEDIA_BROWSER_SERVICE_CLASS, mAlexaAppListener);
                AlexaAdapterManager.getInstance()
                        .subscribeAlexaAdapterMediaListener(Constants.ALEXA_TEST_APP_PKG,
                                mAlexaMediaListener);
                AlexaAdapterManager.getInstance()
                        .subscribeAlexaAdapterPhoneListener(mAlexaAdapterPhoneListener);
                subscribeAlexaAdapterScreenListener(mAlexaScreenListener);
                mServiceRegistered = true;
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            //AlexaAdapterLog.log(TAG, "AlexaMediaTestManager#onServiceConnected()");
            AlexaAdapterManager.unsetBinder();
            mServiceRegistered = false;
            AlexaAdapterManager.getInstance().unsubscribeAlexaAdapterListener(mAlexaAppListener);
            AlexaAdapterManager.getInstance().unsubscribeAlexaAdapterMediaListener(mAlexaMediaListener);
            AlexaAdapterManager.getInstance().unsubscribeAlexaAdapterPhoneListener(mAlexaAdapterPhoneListener);

        }
    };
    private AlexaAppListener mAlexaAppListener;
    private AlexaMediaListener mAlexaMediaListener;
    private AlexaAdapterPhoneListener mAlexaAdapterPhoneListener;
    private AlexaScreenListener mAlexaScreenListener;
    private boolean mServiceRegistered = false;

    /**
     * @brief Default constructor.
     */
    private AlexaAppInterfaceManager() {
        mAlexaMediaListener = new AlexaMediaListener();
        mAlexaAppListener = new AlexaAppListener();
        mAlexaAdapterPhoneListener = new AlexaAdapterPhoneListener();
        mAlexaScreenListener = new AlexaScreenListener();
    }

    /**
     * @brief  Method to provide instance.
     */
    public static synchronized AlexaAppInterfaceManager getsInstance() {
        if (sInstance == null) {
            sInstance = new AlexaAppInterfaceManager();
        }
        return sInstance;
    }

    public void init(Context context) {
        bindToAlexaAdapter(context);
    }

    /**
     * @brief Method to register callback.
     * @param alexaAppCallback Call.
     */
    public void registerAlexaAppCallback(IAlexaAppCallback alexaAppCallback) {
        if (mAlexaAppListener != null) {
            mAlexaAppListener.register(alexaAppCallback);
        }
    }

    /**
     * @brief Method to register callback.
     * @param alexaScreenCallback Call.
     */
    public void registerAlexaScreenCallback(IAlexaScreenCallback alexaScreenCallback) {
        if (mAlexaScreenListener != null) {
            mAlexaScreenListener.register(alexaScreenCallback);
        }
    }

    /**
     * @brief Method to register media session callback to sent back data.
     * @param mediaSessionCallback : Object of IAlexaMediaSessionCallback.
     */
    public void registerMediaSessionCallbacks(IAlexaMediaSessionCallback mediaSessionCallback) {
        AlexaTestAppMediaManager.getsInstance().registerMediaSessionCallbacks(mediaSessionCallback);
    }

    /**
     * @brief Method to register Media callbacks.
     * @param mediaCallback : Objact of IAlexaMediaCallback.
     */
    public void registerMediaCallbacks(IAlexaMediaCallback mediaCallback) {
        if (mAlexaMediaListener != null) {
            mAlexaMediaListener.register(mediaCallback);
        }
    }

    /**
     * @brief Method called to bind test app with Alexa Adapter.
     * @param context : Context.
     */
    private void bindToAlexaAdapter(Context context) {
        //AlexaAdapterLog.log(TAG, "#bindToAlexaAdapter()");
        if (!mServiceRegistered) {
            Intent intentMedia = new Intent(Constants.ALEXA_ADAPTER_PKG);
            intentMedia.setClassName(Constants.ALEXA_ADAPTER_PKG, Constants.ALEXA_ADAPTER_SRV_CLASS);
            boolean status;
            status = context.bindService(intentMedia, mConnection, Context.BIND_AUTO_CREATE);
            //AlexaAdapterLog.log(TAG, "#bindToAlexaAdapter() Status: " + status);
        }
    }

    /**
     * @brief Method to register callback from AlexaAdapter to AlexaApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    @Override
    public void registerAlexaAppListener(IAlexaAdapterManagerListener listener) {

    }

    /**
     * @brief Method to register callback from AlexaAdapter to MediaApp.
     * @param alexaMediaListener : alexaAdapter event to MediaApp.
     */
    @Override
    public void registerAlexaMediaListener(IAlexaAdapterMediaListener alexaMediaListener) {

    }

    /**
     * @brief Method to register callback from AlexaAdapter to PhoneApp.
     * @param alexaAdapterPhoneListener : alexaAdapter event to PhoneApp.
     */
    @Override
    public void registerAlexaPhoneListener(AlexaAdapterPhoneListener alexaAdapterPhoneListener) {

    }

    /**
     * @brief Interface for requesing AuthState and return void in AIDL.
     */
    @Override
    public void requestAuthState() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "requestAuthState()", "");
        AlexaAdapterManager.getInstance().requestAuthState();
    }

    /**
     * @brief Interface for changing audio source.
     */
    @Override
    public void changeAudioSource() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changeAudioSource()", "");
        AlexaAdapterManager.getInstance().changeAudioSource();
    }

    /**
     * @brief Interface for changing audio source at start IGN ON.
     */
    @Override
    public void forceChangeAudioSource() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "forceChangeAudioSource()", "");
        AlexaAdapterManager.getInstance().forceChangeAudioSource();
    }

    /**
     * @brief Interface for changing the shuffle mode state.
     * @param shuffleMode : thumps up state.
     */
    @Override
    public void changeShuffleMode(boolean shuffleMode) {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changeShuffleMode()", "" + shuffleMode);
        AlexaAdapterManager.getInstance().changeShuffleMode(shuffleMode);
    }

    /**
     * @brief Interface for changing the loop mode state.
     * @param loopMode : thumps up state.
     */
    @Override
    public void changeLoopMode(boolean loopMode) {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changeLoopMode()", "" + loopMode);
        AlexaAdapterManager.getInstance().changeLoopMode(loopMode);
    }

    /**
     * @brief Interface for changing the ThumpsUp state.
     * @param state : thumps up state.
     */
    @Override
    public void changeThumbUpState(boolean state) {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changeThumbUpState()", "" + state);
        AlexaAdapterManager.getInstance().changeThumbUpState(state);
    }

    /**
     * @brief Interface for changing the ThumpsDown state.
     * @param state : thumps up state.
     */
    @Override
    public void changeThumbDownState(boolean state) {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changeThumbDownState()", "" + state);
        AlexaAdapterManager.getInstance().changeThumbDownState(state);
    }

    /**
     * @brief Interface for play next song.
     */
    @Override
    public void playNext() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "playNext()", "");
        AlexaAdapterManager.getInstance().playNext();
    }

    /**
     * @brief Interface for play previous song.
     */
    @Override
    public void playPrevious() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "playPrevious()", "");
        AlexaAdapterManager.getInstance().playPrevious();
    }

    /**
     * @brief Interface for play the song.
     */
    @Override
    public void play() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "play()", "");
        AlexaAdapterManager.getInstance().play();
    }

    /**
     * @brief Interface for pause the song.
     */
    @Override
    public void pause() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "pause()", "");
        AlexaAdapterManager.getInstance().pause();
    }

    /**
     * @brief Interfase for current playback time.
     * @param time : playback time.
     */
    @Override
    public void changePlaybackTime(long time) {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "changePlaybackTime()", Long.toString(time));
    }

    /**
     * @brief Method to request audio source change request.
     * @param audioSource : audio source.
     */
    @Override
    public void requestAudioSource(int audioSource) {
        LogViewerManager.getInstance()
                .showLog(Constants.ALEXA_APP_ALEXA_ADAPTER, "requestAudioSource()",
                        "audioSource: " + audioSource);
        AlexaAdapterManager.getInstance().requestAudioSource(audioSource);
    }

    /**
     * @brief Method to abandon alexa session.
     * @param source : state.
     */
    @Override
    public void abandonAudioSource(int source) {
        LogViewerManager.getInstance()
                .showLog(Constants.ALEXA_APP_ALEXA_ADAPTER, " abandonAudioSource(int source)",
                        "source: " + source);
        AlexaAdapterManager.getInstance().abandonAudioSource(source);
    }

    /**
     * @brief Method to update playback controller.
     * @param controllers : playback controller.
     */
    @Override
    public void updatePlaybackController(List<Controller> controllers) {
        LogViewerManager.getInstance()
                .showControllerListLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                        "updatePlaybackController()", controllers);
        AlexaAdapterManager.getInstance().updatePlaybackController(controllers);
    }

    /**
     * @brief This interface is called when requesting Alexa session interrupt.
     */
    @Override
    public void interruptAlexaSession() {
        LogViewerManager.getInstance()
                .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "interruptAlexaSession()", "");
        AlexaAdapterManager.getInstance().interruptAlexaSession();
    }

    /**
     * @brief This interface is called when requesting Alexa session close.
     */
    @Override
    public void closeAlexaSession() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "closeAlexaSession()", "");
        AlexaAdapterManager.getInstance().closeAlexaSession();
    }

    /**
     * @brief This interface is called when get Started Button Activated.
     */
    @Override
    public void getStartedButtonActivated() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "getStartedButtonActivated()", "");
        AlexaAdapterManager.getInstance().getStartedButtonActivated();
    }

    /**
     * @brief This interface is called when alexa Button Activated.
     */
    @Override
    public void alexaButtonActivated() {
        LogViewerManager.getInstance()
                .showLog(Constants.MEDIA_APP_ALEXA_ADAPTER, "alexaButtonActivated()", "");
        AlexaAdapterManager.getInstance().alexaButtonActivated();
    }

    /**
     * @brief this interface is used to subscribe the alexa screen listeners.
     * @param listener : listener.
     */
    @Override
    public void subscribeAlexaAdapterScreenListener(IAlexaAdapterScreenListener listener) {
        LogViewerManager.getInstance()
                .showLog(Constants.ALEXA_DVM_ADAPTER, "subscribeAlexaAdapterScreenListener()", "");
        AlexaAdapterManager.getInstance().subscribeAlexaAdapterScreenListener(listener);
    }

    /**
     * @brief This interface is used to set display card status.
     * @param status : status.
     */
    @Override
    public void setDisplayCardStatus(boolean status) {
        LogViewerManager.getInstance()
                .showLog(Constants.ALEXA_ADAPTER_DVM, "setDisplayCardStatus()", "status :" + status);
        AlexaAdapterManager.getInstance().setDisplayCardStatus(status);
    }
    
}
