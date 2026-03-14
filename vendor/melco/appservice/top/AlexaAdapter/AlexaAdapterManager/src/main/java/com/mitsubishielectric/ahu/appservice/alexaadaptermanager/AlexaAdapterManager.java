/**
 * @file        AlexaAdapterManager.java
 * AlexaAdapter manager implementation.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * AlexaAdapterService IBinder Wrapper Class.
 */
public class AlexaAdapterManager {

    @IntDef({ACTION_START, ACTION_STOP, ACTION_PAUSE, ACTION_RESUME, ACTION_WAIT, ACTION_DENY})
    public @interface Action {
    }
    /**
     * Action for application to start audio playback
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_START = 0;

    /**
     * Action for application to stop audio playback
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_STOP = 1;

    /**
     * Action for application to pause audio playback
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_PAUSE = 2;

    /**
     * Action for application to resume audio playback
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_RESUME = 3;

    /**
     * Action for application to wait audio playback
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_WAIT = 4;

    /**
     * Application's request has been denied
     *
     * @link onAudioSourceActionChange
     */
    public static final int ACTION_DENY = 5;


    @IntDef({WUW, VOICE, MEDIA, CALL, CALL_INCOMING, CALL_OUTGOING})
    public @interface AudioSourceId {
    }

    /**
     * Audio source ID for wake up word
     *
     * @link onAudioSourceActionChange
     */
    public static final int WUW = 0;

    /**
     * Audio source ID for Alexa session
     *
     * @link onAudioSourceActionChange
     */
    public static final int VOICE = 1;

    /**
     * Audio source ID for Alexa streaming audio
     *
     * @link onAudioSourceActionChange
     */
    public static final int MEDIA = 2;

    /**
     * Audio source ID for Alexa call
     *
     * @link onAudioSourceActionChange
     */
    public static final int CALL = 3;

    /**
     * Audio source ID for Alexa call incoming
     *
     * @link onAudioSourceActionChange
     */
    public static final int CALL_INCOMING = 4;

    /**
     * Audio source ID for Alexa call outgoing
     *
     * @link onAudioSourceActionChange
     */
    public static final int CALL_OUTGOING = 5;

    @IntDef({STATE_NONE, STATE_STOPPED, STATE_PAUSED, STATE_PLAYING, STATE_BUFFERING, STATE_ERROR})
    public @interface PlaybackState {
    }

    /**
     * This is the default playback state.
     */
    public static final int STATE_NONE = 0;

    /**
     * PlayState indicating the state stopped.
     */
    public static final int STATE_STOPPED = 1;

    /**
     * PlayState indicating the state paused.
     *
     */
    public static final int STATE_PAUSED = 2;

    /**
     * PlayState indicating the state playing.
     */
    public static final int STATE_PLAYING = 3;

    /**
     * PlayState indicating this item is currently buffering and will begin playing
     * when enough data has buffered.
     */
    public static final int STATE_BUFFERING = 6;

    /**
     * PlayState indicating this item is currently in an error state. The error
     * code should also be set when entering this state.
     */
    public static final int STATE_ERROR = 7;

    /**
     * Variable to store the alexa app package name.
     */
    public static final String ALEXA_APP_PACKAGE_NAME = "com.fca.uconnect.AlexaInVehicleVoiceAssistantLow";

    /**
     * Variable to store the alexa app media browser package name.
     */
    public static final String ALEXA_APP_BROWSER_CLASS_NAME
            = "com.fca.uconnect.AlexaInVehicleVoiceAssistant.service.MediaPlayerService";

    /**
     * Test app package name.
     */
    public static final String TEST_APP_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.alexaadaptertestapplication";

    /**
     * Phone app package name.
     */
    public static final String PHONE_APP_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.phoneservice";

    /**
     * Media app package name.
     */
    public static final String MEDIA_APP_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.mediaservice";

    /**
     * Singleton instance of AlexaAdapterManager.
     */
    @Nullable
    private static AlexaAdapterManager sInstance;

    /**
     * Instance of AlexaAdapterService.
     */
    @Nullable
    private static IAlexaAdapterServiceInterface sService;

    /**
     * Instance of IAlexaAppListener.
     */
    @Nullable
    private AlexaAppListener mAlexaAppListenerCallback;

    /**
     * Instance of IAlexaMediaListener.
     */
    @Nullable
    private AlexaMediaListener mAlexaMediaListenerCallback;

    /**
     * Instance of IAlexaPhoneListener.
     */
    @Nullable
    private AlexaPhoneListener mAlexaPhoneListenerCallback;

    /**
     * Variable to store the alexa app notification listener.
     */
    private final Object mAdapterAppListenerLock = new Object();

    /**
     * Variable to store the alexa media notification listener.
     */
    private final Object mAdapterMediaListenerLock = new Object();

    /**
     * Variable to store the alexa phone notification listener.
     */
    private final Object mAdapterPhoneListenerLock = new Object();

    /**
     * Constructor.
     * private.
     */
    private AlexaAdapterManager() {

    }

    /**
     * Returns AlexaAdapterManager instance.
     *
     * @return AlexaAdapterManager instance
     */
    @NonNull
    public static synchronized AlexaAdapterManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaAdapterManager();
        }
        return sInstance;
    }

    /**
     * Set IBinder for AlexaAdapterService.
     *
     * @param binder IBinder for AlexaAdapterService.
     */
    public static void setBinder(@NonNull IBinder binder) {
        sService = IAlexaAdapterServiceInterface.Stub.asInterface(binder);
    }

    /**
     * unset IBinder for AlexaAdapterService.
     * It is necessary to call this API when IBinder that is set by.
     * {@link #setBinder} is unavailable.
     */
    public static void unsetBinder() {
        sService = null;
    }

    /**
     * Returns whether IBinder for AlexaAdapterService is set or not.
     *
     * @return whether IBinder for AlexaAdapterService is set or not.
     */
    public static boolean isSetBinder() {
        return sService != null;
    }

    /**
     * Subscribe to {@link IAlexaAdapterManagerListener}.
     *
     * <p>After calling this method, the latest status at the moment is notified.
     *
     * @param listener Listener.
     * @param packageName : package name.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     *                                     media session.
     */
    public void subscribeAlexaAdapterListener(String packageName,
                                              String mediaBrowserServiceClassName,
                                              final IAlexaAdapterManagerListener listener) {
        synchronized (mAdapterAppListenerLock) {
            if (listener != null) {
                boolean listenersEmpty = isAllAlexaAdapterAppListenersEmpty();
                if (listenersEmpty) {
                    registerAlexaAppListener(packageName, mediaBrowserServiceClassName, listener);
                }
                if (mAlexaAppListenerCallback != null && !listenersEmpty) {
                    mAlexaAppListenerCallback.addAdapterListener(listener);
                }
            }
        }
    }

    /**
     * Subscribe to {@link IAlexaAdapterManagerListener}.
     *
     * <p>After calling this method, the latest status at the moment is notified.
     *
     * @param listener Listener.
     */
    public void subscribeAlexaAdapterListener(@NonNull final IAlexaAdapterManagerListener listener) {
        subscribeAlexaAdapterListener(ALEXA_APP_PACKAGE_NAME, ALEXA_APP_BROWSER_CLASS_NAME, listener);
    }

    /**
     * Unsubscribe {@link IAlexaAdapterManagerListener}.
     *
     * @param listener Listener.
     */
    public void unsubscribeAlexaAdapterListener(@NonNull final IAlexaAdapterManagerListener listener) {
        synchronized (mAdapterAppListenerLock) {
            if (mAlexaAppListenerCallback != null) {
                mAlexaAppListenerCallback.removeAdapterListener(listener);
            }
            if (isAllAlexaAdapterAppListenersEmpty() && sService != null && mAlexaAppListenerCallback != null) {
                try {
                    sService.unRegisterAlexaAppListener(mAlexaAppListenerCallback);
                } catch (RemoteException e) {
                    // exception
                }
            }
        }
    }

    /**
     * Subscribe to {@link IAlexaAdapterMediaListener}.
     *
     * <p>After calling this method, the latest status at the moment is notified.
     *
     * @param listener Listener.
     */
    public void subscribeAlexaAdapterMediaListener(@NonNull final IAlexaAdapterMediaListener listener) {
        subscribeAlexaAdapterMediaListener(MEDIA_APP_PACKAGE_NAME, listener);
    }

    /**
     * Subscribe to {@link IAlexaAdapterMediaListener}.
     *
     * <p>After calling this method, the latest status at the moment is notified.
     *
     * @param listener Listener.
     * @param packageName : package name of forward caller.
     */
    public void subscribeAlexaAdapterMediaListener(String packageName,
                                                   final IAlexaAdapterMediaListener listener) {
        synchronized (mAdapterMediaListenerLock) {
            if (listener != null) {
                boolean listenersEmpty = isAllAlexaAdapterMediaListenersEmpty();
                if (listenersEmpty) {
                    registerAlexaMediaListener(packageName, listener);
                }
                if (mAlexaMediaListenerCallback != null && !listenersEmpty) {
                    mAlexaMediaListenerCallback.addMediaListener(listener);
                }
            }
        }
    }

    /**
     * Unsubscribe {@link IAlexaAdapterMediaListener}.
     *
     * @param listener Listener.
     */
    public void unsubscribeAlexaAdapterMediaListener(final IAlexaAdapterMediaListener listener) {
        synchronized (mAdapterMediaListenerLock) {
            if (mAlexaMediaListenerCallback != null) {
                mAlexaMediaListenerCallback.removeMediaListener(listener);
            }
            if (isAllAlexaAdapterMediaListenersEmpty() && sService != null && mAlexaMediaListenerCallback != null) {
                try {
                    sService.unRegisterAlexaMediaListener(mAlexaMediaListenerCallback);
                } catch (RemoteException e) {
                    //exception.
                }
            }
        }
    }

    /**
     * Subscribe to {@link IAlexaAdapterPhoneListener}.
     *
     * <p>After calling this method, the latest status at the moment is notified.
     *
     * @param listener Listener.
     */
    public void subscribeAlexaAdapterPhoneListener(final IAlexaAdapterPhoneListener listener) {
        synchronized (mAdapterPhoneListenerLock) {
            if (listener != null) {
                boolean listenersEmpty = isAllAlexaAdapterPhoneListenersEmpty();
                if (listenersEmpty) {
                    registerAlexaPhoneListener(listener);
                }
                if (mAlexaPhoneListenerCallback != null && !listenersEmpty) {
                    mAlexaPhoneListenerCallback.addPhoneListener(listener);
                }
            }
        }
    }

    /**
     * Unsubscribe {@link IAlexaAdapterPhoneListener}.
     *
     * @param listener Listener.
     */
    public void unsubscribeAlexaAdapterPhoneListener(@NonNull final IAlexaAdapterPhoneListener listener) {
        synchronized (mAdapterPhoneListenerLock) {
            if (mAlexaPhoneListenerCallback != null) {
                mAlexaPhoneListenerCallback.removePhoneListener(listener);
            }
            if (isAllAlexaAdapterPhoneListenersEmpty() && sService != null && mAlexaPhoneListenerCallback != null) {
                try {
                    sService.unRegisterAlexaPhoneListener(mAlexaPhoneListenerCallback);
                } catch (RemoteException e) {
                    // exception
                }
            }
        }
    }

    /**
    * Interface for requesting AuthState.
    * and return void in AIDL.
    */
    public void requestAuthState() {
        if (sService != null) {
            try {
                sService.requestAuthState();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for changing audio source.
    * and return void in AIDL.
    */
    public void changeAudioSource() {
        if (sService != null) {
            try {
                sService.changeAudioSource();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * Interface for changing audio source at startup(IGN ON).
     * and return void in AIDL.
     */
    public void forceChangeAudioSource() {
        if (sService != null) {
            try {
                sService.forceChangeAudioSource();
            } catch (RemoteException e) {
                //exception
            }
        }
    }


    /**
    * Interface for changing the shuffle mode state.
    * and return void in AIDL.
    * @param shuffleMode : thumps up state.
    */
    public void changeShuffleMode(boolean shuffleMode) {
        if (sService != null) {
            try {
                sService.changeShuffleMode(shuffleMode);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for changing the loop mode state.
    * and return void in AIDL.
    * @param loopMode : thumps up state.
    */
    public void changeLoopMode(boolean loopMode) {
        if (sService != null) {
            try {
                sService.changeLoopMode(loopMode);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for changing the ThumpsUp state.
    * and return void in AIDL.
    * @param state : thumps up state.
    */
    public void changeThumbUpState(boolean state) {
        if (sService != null) {
            try {
                sService.changeThumbUpState(state);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for changing the ThumpsDown state.
    * and return void in AIDL.
    * @param state : thumps up state.
    */
    public void changeThumbDownState(boolean state) {
        if (sService != null) {
            try {
                sService.changeThumbDownState(state);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for play next song.
    * and return void in AIDL.
    */
    public void playNext() {
        if (sService != null) {
            try {
                sService.playNext();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for play previous song.
    * and return void in AIDL.
    */
    public void playPrevious() {
        if (sService != null) {
            try {
                sService.playPrevious();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for play the song.
    * and return void in AIDL.
    */
    public void play() {
        if (sService != null) {
            try {
                sService.play();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
    * Interface for pause the song.
    * and return void in AIDL.
    */
    public void pause() {
        if (sService != null) {
            try {
                sService.pause();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * update the play control buttons on Media Player screen.
     * @param controllers List of play controllers.
     *        The play controls that does not exist in this list is not rendered on Media Player screen.
     */
    public void updatePlaybackController(@NonNull final List<Controller> controllers) {
        if (sService != null) {
            try {
                sService.updatePlaybackController(controllers);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * The Alexa app uses the AudioSourceID to request the Alexa adapter to get the audio source.
     *
     * @param audioSourceId The ID to get the AudioSource.
     */
    public void requestAudioSource(int audioSourceId) {
        if (sService != null) {
            try {
                sService.requestAudioSource(audioSourceId);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * The Alexa app uses the AudioSourceID to notify the Alexa adapter that it has abandoned the audio source.
     *
     * @param source The ID to abandon the AudioSource.
     */
    public void abandonAudioSource(int source) {
        if (sService != null) {
            try {
                sService.abandonAudioSource(source);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    public void interruptAlexaSession() {
        if (sService != null) {
            try {
                sService.interruptAlexaSession();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    public void closeAlexaSession() {
        if (sService != null) {
            try {
                sService.closeAlexaSession();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This api is used to request metadata from alexa app.
     */
    public void requestMetadata() {
        if (sService != null) {
            try {
                sService.requestMetadata();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This api is used to request source playback state of from alexa source.
     */
    public void requestPlaybackState() {
        if (sService != null) {
            try {
                sService.requestPlaybackState();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This api is used to request get started button action.
     */
    public void getStartedButtonActivated() {
        if (sService != null) {
            try {
                sService.getStartedButtonActivated();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This api is used to request alexa button action.
     */
    public void alexaButtonActivated() {
        if (sService != null) {
            try {
                sService.alexaButtonActivated();
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * This api is called when requesting setDisplayCardStatus from AlexaApp.
     */
    public void setDisplayCardStatus(boolean status) {
        if (sService != null) {
            try {
                sService.setDisplayCardStatus(status);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * After calling this method, the latest status at the moment is notified.
     * @param listener : listener
     */
    public void subscribeAlexaAdapterScreenListener(IAlexaAdapterScreenListener listener) {
        if (sService != null) {
            try {
                sService.subscribeAlexaAdapterScreenListener(listener);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * Method to check if all alexa app listeners are empty.
     * @return true if all items are empty.
     */
    private boolean isAllAlexaAdapterAppListenersEmpty() {
        return mAlexaAppListenerCallback == null
                || mAlexaAppListenerCallback.isAppListEmpty();
    }

    /**
     * Method to check if all alexa media listeners are empty.
     * @return true if all items are empty.
     */
    private boolean isAllAlexaAdapterMediaListenersEmpty() {
        return mAlexaMediaListenerCallback == null
                || mAlexaMediaListenerCallback.isMediaListEmpty();
    }

    /**
     * Method to check if all alexa phone listeners are empty.
     * @return true if all items are empty.
     */
    private boolean isAllAlexaAdapterPhoneListenersEmpty() {
        return mAlexaPhoneListenerCallback == null
                || mAlexaPhoneListenerCallback.isPhoneListEmpty();
    }

    /**
     * Method to register and send AlexaAdapter calls to PhoneApp.
     * @param listener : listener.
     */
    private void registerAlexaPhoneListener(IAlexaAdapterPhoneListener listener) {
        if (sService != null) {
            try {
                mAlexaPhoneListenerCallback = new AlexaPhoneListener();
                mAlexaPhoneListenerCallback.addPhoneListener(listener);
                sService.registerAlexaPhoneListener(mAlexaPhoneListenerCallback);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * Method to register and send AlexaAdapter calls to MediaApp.
     * @param packageName : package name of forward caller.
     * @param listener : listener.
     */
    private void registerAlexaMediaListener(String packageName, IAlexaAdapterMediaListener listener) {
        if (sService != null) {
            try {
                mAlexaMediaListenerCallback = new AlexaMediaListener(mAdapterMediaListenerLock);
                mAlexaMediaListenerCallback.addMediaListener(listener);
                sService.registerAlexaMediaListener(packageName, mAlexaMediaListenerCallback);
            } catch (RemoteException e) {
                //exception
            }
        }
    }

    /**
     * Method to register and send AlexaAdapter calls to AlexaApp.
     * @param packageName : package name.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     * @param listener : listener.
     */
    private void registerAlexaAppListener(String packageName,
                                          String mediaBrowserServiceClassName,
                                          IAlexaAdapterManagerListener listener) {
        if (sService != null) {
            try {
                mAlexaAppListenerCallback = new AlexaAppListener(mAdapterAppListenerLock);
                mAlexaAppListenerCallback.addAdapterListener(listener);
                sService.registerAlexaAppListener(packageName,
                        mediaBrowserServiceClassName, mAlexaAppListenerCallback);
            } catch (RemoteException e) {
                //exception
            }
        }
    }
}
