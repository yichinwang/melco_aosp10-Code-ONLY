/**
 * @file        AlexaMediaManager.java
 * Class used to handle all media related alexa operations.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.media;

import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.EMPTY_STRING;

import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SharedMemory;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaUtils;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.IpcServiceManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Class used to handle all media related alexa operations.
 */
public class AlexaMediaManager {

    /**
     * Variable check if media browser service is initialized.
     */
    private boolean  mIsServiceInitialized = false;

    /**
     * Variable to store the value of MediaBrowserServiceClassName.
     */
    private final String mMediaBrowserServiceClassName;

    /**
     * Variable to store the value of Media browser PackageName.
     */
    private final String mPackageName;

    /**
     * Variable to store the value of media manager type.
     */
    private final String mMediaMgrType;

    /**
     * Instance of media browser compact.
     */
    @Nullable
    private MediaBrowserCompat mMediaBrowserCompat;

    /**
     * Instance of media notification.
     */
    private final AlexaMediaNotification mAlexaMediaNotification = new AlexaMediaNotification();

    /**
     * Instance of media controller compact.
     */
    private MediaControllerCompat mMediaControllerCompat;

    /**
     * Variable to keep the value of elapsed duration.
     */
    private long mElapsedTime = Constants.INVALID_VALUE;

    /**
     * Variable to keep the value of current play state.
     */
    private int mCurrentPlaybackState = PlaybackStateCompat.STATE_NONE;

    /**
     * Variable to store the object of media metadata.
     */
    private MediaMetadata mMediaMetadata = null;

    /**
     * Variable to store the instance of context.
     */
    private Context mContext;

    /**
     * Variable to store the object of log utility.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of controllers.
     */
    private final HashMap<ControlType, Controller> mControllers = new HashMap<>();

    /**
     * Variable to store the object of auth state.
     */
    private boolean mIsAuthenticated = false;

    /**
     * Variable to store the object of change audio source flag.
     */
    private boolean mChangeAudioSourceOnStartup = false;

    /**
     * Variable to store the alexa app notification listener.
     */
    private final Object mMediaManagerSyncObject = new Object();

    /**
     * Instance of media controller compact callback.
     */
    private final MediaControllerCompat.Callback mMediaControllerCompatCallback = new MediaControllerCompat.Callback() {

        /**
         * Override to handle changes in playback state.
         * @param state The new playback state of the session
         */
        @Override
        public void onPlaybackStateChanged(PlaybackStateCompat state) {
            super.onPlaybackStateChanged(state);
            if (state != null) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAYBACK_STATE_EVENT,
                        state.getState());
                handlePlaybackState(state);
                long elapsedTime = state.getPosition();
                if (elapsedTime != mElapsedTime) {
                    mElapsedTime = elapsedTime;
                    AlexaAdapterLog.log("AlexaMediaManager onPlaybackStateChanged",
                            "elapsedTime : " + mElapsedTime);
                    mAlexaMediaNotification.onPlaybackTimeChanged(mElapsedTime);
                }
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager onPlaybackStateChanged");
            }
        }

        /**
         * Override to handle changes to the current metadata.
         * @param metadata The current metadata for the session or null if none.
         * @see MediaMetadataCompat
         */
        @Override
        public void onMetadataChanged(MediaMetadataCompat metadata) {
            super.onMetadataChanged(metadata);
            if (metadata != null) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_METADATA_CHANGE);
                if (isAuthStateExists(metadata) && isNotifyAuthStateRequired(metadata)) {
                    sendAuthentication(metadata);
                }
                if (isMetaDataExists(metadata)) {
                    mMediaMetadata = handleMetadata(metadata);
                    showIpcInfo(mMediaMetadata);
                }
                if (isAlbumArtExists(metadata)) {
                    sendCoverArtNotification();
                }
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager onMetadataChanged");
            }
        }

        /**
         * checking for AuthState change status notifying for media
         * Sending changed status, if there is change from current status
         * This check avoid media flickering when metadata changed
         * @param metadata : metadata
         * @return boolean
         */
        private boolean isNotifyAuthStateRequired(MediaMetadataCompat metadata) {
            Bundle bundle = metadata.getBundle();
            boolean authState = mIsAuthenticated;
            boolean isNotifyAuthStateRequired = false;
            if (bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY)) {
                String status = bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY);
                authState = Boolean.parseBoolean(status);
            }
            isNotifyAuthStateRequired = authState != mIsAuthenticated;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_IS_AUTH_STATE_EXISTS,
                    "isNotifyAuthStateRequired : " + isNotifyAuthStateRequired
                            + ", newAuthState :" + authState
                            + ", mIsAuthenticated:" + mIsAuthenticated);
            return (isNotifyAuthStateRequired);
        }

        /**
         * Method used to send alexa authenticated action.
         * @param metadata : metadata.
         */
        private void sendAuthentication(MediaMetadataCompat metadata) {
            Bundle bundle = metadata.getBundle();
            if (bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY)) {
                String status = bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY);
                boolean authState = Boolean.parseBoolean(status);
                mIsAuthenticated = authState;
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_ACCOUNT_LINKED, authState);
                mAlexaMediaNotification.onAuthStateChanged(authState);
            }
        }

        /**
         * Method used to handle metadata change.
         * @param metadata : media metadata.
         */
        private MediaMetadata handleMetadata(MediaMetadataCompat metadata) {
            MediaMetadata mediaMetadata = null;
            if (metadata != null) {
                Bundle bundle = metadata.getBundle();
                String album = bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM);
                String artist = bundle.getString(MediaMetadataCompat.METADATA_KEY_ARTIST);
                String title = bundle.getString(MediaMetadataCompat.METADATA_KEY_TITLE);
                long duration = bundle.getLong(MediaMetadataCompat.METADATA_KEY_DURATION);
                mediaMetadata = new MediaMetadata(artist, album, title, duration);
                mAlexaMediaNotification.onMetadataChanged(mediaMetadata);
                AlexaAdapterLog.log("AlexaMediaManager handleMetadata",
                        mediaMetadata.toString());
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager handleMetadata mediaMetadata null");
            }
            return mediaMetadata;
        }
    };

    /**
    * Variable to to store the instance of connection callback.
    */
    private final MediaBrowserCompat.ConnectionCallback mConnectionCallback
        = new MediaBrowserCompat.ConnectionCallback() {

            /**
             * Method invoked after {@link MediaBrowserCompat#connect()} when the request has successfully
             * completed.
             */
            @Override
            public void onConnected() {
                synchronized (mMediaManagerSyncObject) {
                    super.onConnected();
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_BROW_CONNECTED);
                    if (mMediaBrowserCompat != null) {
                        try {
                            if (!mIsServiceInitialized) {
                                mMediaBrowserCompat.disconnect();
                            } else {
                                if (mMediaBrowserCompat.isConnected()) {
                                    mMediaControllerCompat = new MediaControllerCompat(mContext,
                                            mMediaBrowserCompat.getSessionToken());
                                    mMediaControllerCompat.registerCallback(mMediaControllerCompatCallback);
                                    extractMetadata();
                                    mAlexaMediaNotification.onAuthStateChanged(mIsAuthenticated);
                                    if (mChangeAudioSourceOnStartup) {
                                        AlexaAdapterServiceManager.getInstance()
                                                .changeAudioSourceOnStartup();
                                    }
                                } else {
                                    mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_BROWSER_NOT_CONNECTED);
                                }
                            }
                        } catch (RemoteException | IllegalStateException e) {
                            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_BROW_CONNECTED_CONTROLLER_EXCEPTION,
                                    "AlexaMediaManager ConnectionCallback#onConnected", e);
                        }
                    } else {
                        mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                                "AlexaMediaManager MediaBrowserCompat null");
                    }
                }
            }

            /**
             * Method to extract metadata information.
             */
            private void extractMetadata() {
                MediaMetadataCompat metadata = mMediaControllerCompat.getMetadata();
                if (metadata != null) {
                    Bundle bundle = metadata.getBundle();
                    if (isMetaDataExists(metadata)) {
                        String album = bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM);
                        String artist = bundle.getString(MediaMetadataCompat.METADATA_KEY_ARTIST);
                        String title = bundle.getString(MediaMetadataCompat.METADATA_KEY_TITLE);
                        long duration = bundle.getLong(MediaMetadataCompat.METADATA_KEY_DURATION);
                        mMediaMetadata = new MediaMetadata(artist, album, title, duration);
                        mAlexaMediaNotification.onMetadataChanged(mMediaMetadata);
                        showIpcInfo(mMediaMetadata);
                        AlexaAdapterLog.log("AlexaMediaManager",
                                "extractMetadata" + mMediaMetadata);
                    } else {
                        mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_EXTRACT_METADATA,
                                "extractMetadata isMetaDataExists false");
                    }
                    if (isAuthStateExists(metadata)) {
                        if (bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY)) {
                            String status = bundle.getString(Constants.ALEXA_ACCOUNT_LINKED_KEY);
                            boolean authState = Boolean.parseBoolean(status);
                            mIsAuthenticated = authState;
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_ACCOUNT_LINKED, authState);
                        } else {
                            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_EXTRACT_METADATA,
                                    "extractMetadata account link key not found");
                        }
                    } else {
                        mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_EXTRACT_METADATA,
                                "extractMetadata isAuthStateExists false");
                    }
                    if (isAlbumArtExists(metadata)) {
                        sendCoverArtNotification();
                    }
                } else {
                    mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                            "AlexaMediaManager extractMetadata mediaMetadata null");
                }
            }

            /**
             * Method invokes when the client is disconnected from the media browser.
             */
            @Override
            public void onConnectionSuspended() {
                super.onConnectionSuspended();
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_BROW_SUSPENDED);
            }

            /**
             * Method invokes when the connection to the media browser failed.
             */
            @Override
            public void onConnectionFailed() {
                super.onConnectionFailed();
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_BROW_FAILED);
            }
        };

    /**
     * constructor for {@link AlexaMediaManager}
     * @param mediaBrowserServiceClassName : class name of browser.
     * @param packageName : package name of the class.
     * @param type : type of media application.
     */
    public AlexaMediaManager(String mediaBrowserServiceClassName,
                             String packageName, String type) {
        mLogUtility = AlexaAdapterLog.getLogInstance();
        mMediaBrowserServiceClassName = mediaBrowserServiceClassName;
        mPackageName = packageName;
        mMediaMgrType = type;
    }

    /**
     * Method to initiate the media browser connection.
     * @param context : context of application.
     */
    public void init(Context context) {
        mContext = context;
        synchronized (mMediaManagerSyncObject) {
            if (!mIsServiceInitialized) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_INIT);
                new Handler(Looper.getMainLooper())
                        .post(() -> {
                            if (mMediaBrowserCompat == null) {
                                mMediaBrowserCompat = new MediaBrowserCompat(context, new ComponentName(mPackageName,
                                        mMediaBrowserServiceClassName),
                                        mConnectionCallback, null);
                            }
                            mMediaBrowserCompat.connect();
                        });
                mChangeAudioSourceOnStartup = true;
                mIsServiceInitialized = true;
            } else {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_INIT_NOT_SERVICE);
            }
        }
    }

    /**
     * Method to register callback from AlexaAdapter to MediaTestApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    public void registerAlexaMediaListener(IAlexaMediaListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_REG_MED_LIST);
        mAlexaMediaNotification.registerAlexaMediaListener(listener);
    }

    /**
     * Interface for changing audio source.
     */
    public void changeAudioSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_CHANGE_AUD_SOURCE);
        play();
    }

    /**
     * Interface for changing audio source at startup(IGN ON).
     */
    public void forceChangeAudioSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_FORCE_CHANGE_AUD_SOURCE);
        play();
    }

    /**
     * Interface for changing the shuffle mode state.
     * @param shuffleMode : thumps up state.
     */
    public void changeShuffleMode(boolean shuffleMode) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_CHANGE_SHUFFLE_MODE, shuffleMode);
        if (isMediaControllerNotEmpty()) {
            sendCustomAction(shuffleMode, Constants.AlexaCustomAction.SHUFFLE_ACTION);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager changeShuffleMode mMediaControllerCompat null");
        }
    }

    /**
     * Interface for changing the loop mode state.
     * @param loopMode : thumps up state.
     */
    public void changeLoopMode(boolean loopMode) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_CHANGE_LOOP_MODE, loopMode);
        if (isMediaControllerNotEmpty()) {
            sendCustomAction(loopMode, Constants.AlexaCustomAction.LOOP_ACTION);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager changeLoopMode mMediaControllerCompat null");
        }
    }

    /**
     * Interface for changing the ThumpsUp state.
     * @param state : thumps up state.
     */
    public void changeThumbUpState(boolean state) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_CHANGE_THUMB_UP_STATE, state);
        if (isMediaControllerNotEmpty()) {
            sendCustomAction(state, Constants.AlexaCustomAction.THUMBS_UP_ACTION);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager changeThumbUpState mMediaControllerCompat null");
        }
    }

    /**
     * Interface for changing the ThumpsDown state.
     * @param state : thumps up state.
     */
    public void changeThumbDownState(boolean state) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_CHANGE_THUMB_DOWN_STATE, state);
        if (isMediaControllerNotEmpty()) {
            sendCustomAction(state, Constants.AlexaCustomAction.THUMBS_DOWN_ACTION);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager changeThumbDownState mMediaControllerCompat null");
        }
    }

    /**
     * Interface for play next song.
     */
    public void playNext() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAY_NEXT);
        if (isMediaControllerNotEmpty()) {
            mMediaControllerCompat.getTransportControls().skipToNext();
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager playNext mMediaControllerCompat null");
        }
    }

    /**
     * Interface for play previous song.
     */
    public void playPrevious() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAY_PREVIOUS);
        if (isMediaControllerNotEmpty()) {
            mMediaControllerCompat.getTransportControls().skipToPrevious();
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager playPrevious mMediaControllerCompat null");
        }
    }

    /**
     * Interface for play the song.
     */
    public void play() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAY);
        if (isMediaControllerNotEmpty()) {
            mMediaControllerCompat.getTransportControls().play();
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager play mMediaControllerCompat null");
        }
    }

    /**
     * Interface for pause the song.
     */
    public void pause() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PAUSE);
        if (isMediaControllerNotEmpty()) {
            mMediaControllerCompat.getTransportControls().stop();
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager pause mMediaControllerCompat null");
        }
    }

    /**
     * Method to update playback controller.
     * @param controllers : playback controller.
     * @param isRequestMetadata : is request metadata.
     */
    public void updatePlaybackController(List<Controller> controllers, boolean isRequestMetadata) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_UPDATE_PLAYBACK_CONTROLLER);
        if (controllers != null && !controllers.isEmpty()) {
            if (controllers.size() == Constants.DIGIT_ONE) {
                setControllerChangeAction(controllers);
            } else {
                mAlexaMediaNotification.onControllerChanged(controllers);
            }
            if (!isRequestMetadata) {
                updatePlayControllerStates(controllers);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager updatePlaybackController" + controllers);
        }
    }

    /**
     * Method to un-register callback from AlexaAdapter to MediaApp.
     * @param listener : alexaAdapter event to MediaApp.
     */
    public void unRegisterAlexaMediaListener(IAlexaMediaListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_UN_REGISTER_ALEXA_MEDIA_LISTENER);
        mAlexaMediaNotification.unRegisterAlexaMediaListener(listener);
    }

    /**
     * Method to get the shared memory instance of cover art.
     * @return cover art.
     */
    @Nullable
    public SharedMemory getCoverArt() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_GET_COVER_ART);
        return AlexaAdapterServiceManager.getInstance().getCoverArt();
    }

    /**
     * Method to get the shared memory instance of msp Logo Day.
     * @return msp logo day.
     */
    @Nullable
    public SharedMemory getMspLogoDay() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_GET_MSP_LOGO_DAY);
        return AlexaAdapterServiceManager.getInstance().getMspLogoDay();
    }

    /**
     * Method to get the shared memory instance of msp Logo Night.
     * @return msp logo night.
     */
    @Nullable
    public SharedMemory getMspLogoNight() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_GET_MSP_LOGO_NIGHT);
        return AlexaAdapterServiceManager.getInstance().getMspLogoNight();
    }

    /**
     * Method to ge the media manager type.
     * @return type of manager.
     */
    public String getMediaMgrType() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_GET_MEDIA_MGR_TYPE, mMediaMgrType);
        return mMediaMgrType;
    }

    /**
     * This api is used to request metadata from alexa app.
     */
    public void requestMetadata() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_REQUEST_METADATA);
        mMediaMetadata = getMediaMetadata();
        if (mMediaMetadata != null) {
            mAlexaMediaNotification.onMetadataChanged(mMediaMetadata);
            sendCoverArtNotification();
            ArrayList<Controller> list = new ArrayList<>(mControllers.values());
            updatePlaybackController(list, true);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager requestMetadata mMediaControllerCompat null");
        }
    }

    /**
     * This interface used to request auth state.
     */
    public void requestAuthState() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_MGR_REQ_AUTH_STATE);
        mAlexaMediaNotification.onAuthStateChanged(mIsAuthenticated);
    }

    /**
     * This api is used to request source playback state of from alexa source.
     */
    public void requestPlaybackState() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_REQUEST_PLAYBACK_STATE);
        if (mCurrentPlaybackState != PlaybackStateCompat.STATE_NONE) {
            mAlexaMediaNotification.onPlayStateChanged(mCurrentPlaybackState);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAYBACK_STATE, mCurrentPlaybackState);
        } else if (mMediaControllerCompat != null) {
            PlaybackStateCompat playbackState = mMediaControllerCompat.getPlaybackState();
            if (playbackState != null) {
                handlePlaybackState(playbackState);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager requestPlaybackState mMediaControllerCompat null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager requestPlaybackState mMediaControllerCompat null");
        }
    }

    /**
     * Method to de init media browser.
     */
    public void deInit() {
        synchronized (mMediaManagerSyncObject) {
            if (mIsServiceInitialized && mMediaBrowserCompat != null) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_INIT, "deInit ");
                mIsServiceInitialized = false;
                mElapsedTime = Constants.INVALID_VALUE;
                mCurrentPlaybackState = AlexaAdapterManager.STATE_NONE;
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager deInit mMediaBrowserCompat mIsServiceInitialized :" + mIsServiceInitialized);
            }
        }
    }

    /**
     * Function to notify audio mode change
     * @param eAudioMode : audio mode
     */
    public void onAudioModeChange(EAudioMode eAudioMode) {
        String mode = eAudioMode != null ? eAudioMode.name() : null;
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_ON_AUDIO_MODE_CHANGE, mode);
        if (AlexaAudioModeManager.getInstance().isAlexaSourceActive()) {
            MediaMetadata trackInfo = getMediaMetadata();
            showIpcInfo(trackInfo);
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_ON_AUDIO_MODE_CHANGE_SERVICE_NOT_READY);
        }
    }

    /**
     * Function to notify system state
     * @param eSystemState : system state
     */
    public void onSystemStateChange(ESystemState eSystemState) {
        String state = eSystemState != null ? eSystemState.name() : null;
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_ON_SYSTEM_STATE_CHANGE, state);
        if (AlexaAudioModeManager.getInstance().isAlexaSourceActive()
                && eSystemState == ESystemState.FULL) {
            MediaMetadata trackInfo = getMediaMetadata();
            showIpcInfo(trackInfo);
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MED_MGR_ON_SYSTEM_STATE_CHANGE_SERVICE_NOT_READY);
        }
    }

    /**
     * Function to notify IS State Change
     * @param eisState : EIS state
     */
    public void onEisStateChange(EISState eisState) {
        String state = eisState != null ? eisState.name() : null;
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_ON_EISSTATE_CHANGE, state);
    }

    /**
     * Method to handle device language change event.
     */
    public void deviceLanguageChanged() {
        if (AlexaAudioModeManager.getInstance().isAlexaSourceActive()) {
            MediaMetadata trackInfo = getMediaMetadata();
            if (trackInfo != null) {
                showIpcInfo(trackInfo);
            }
        }
    }

    /**
     * This api is used to request get started button action.
     */
    public void getStartedButtonActivated() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_GET_STARTED_BUTTON_ACTIVATED);
        if (isMediaControllerNotEmpty()) {
            sendCustomAction(Constants.AlexaCustomAction.GET_STARTED);
        }
    }

    /**
     * Method to set media transport controller.
     * @return if not empty will return false.
     */
    private boolean isMediaControllerNotEmpty() {
        boolean controllerNotNull = mMediaControllerCompat != null;
        if (controllerNotNull) {
            controllerNotNull = mMediaControllerCompat.getTransportControls() != null;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_IS_CONTROLLER_NOT_EMPTY,
                controllerNotNull);
        return controllerNotNull;
    }


    /**
     * Method to send custom play controller action.
     * @param action : action.
     */
    private void sendCustomAction(String action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_SEND_CUSTOM_ACTION,
                "action :" + action);
        Bundle args = new Bundle();
        mMediaControllerCompat.getTransportControls()
                .sendCustomAction(action, args);
    }

    /**
     * Method to send custom play controller action.
     * @param status : status.
     * @param action : action.
     */
    private void sendCustomAction(boolean status, String action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_SEND_CUSTOM_ACTION,
                "action :" + action + " status :" + status);
        String onOffStatus = (status ? Constants.ON : Constants.OFF);
        Bundle args = new Bundle();
        args.putString(Constants.STATUS, onOffStatus);
        mMediaControllerCompat.getTransportControls()
                .sendCustomAction(action, args);
    }

    /**
     * Method to handle playback state.
     * @param state : playback state.
     */
    private void handlePlaybackState(PlaybackStateCompat state) {
        if (state != null) {
            int playbackState = state.getState();
            if (mCurrentPlaybackState != playbackState) {
                mCurrentPlaybackState = playbackState;
                mAlexaMediaNotification.onPlayStateChanged(mCurrentPlaybackState);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_PLAYBACK_STATE, mCurrentPlaybackState);
            }
        } else {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager handlePlaybackState PlaybackStateCompat null");
        }
    }

    /**
     * Method to set controller change notifications.
     * @param controllers : controllers.
     */
    private void setControllerChangeAction(List<Controller> controllers) {
        if (controllers.size() == Constants.DIGIT_ONE) {
            Controller controller = controllers.get(Constants.DIGIT_ZERO);
            ControlType controlType = controller.getControlType();
            boolean isEnabled = controller.isEnabled();
            boolean isSelected = controller.isSelected();
            if (isEnabled) {
                if (controlType == ControlType.LOOP) {
                    mAlexaMediaNotification.onLoopModeChanged(isSelected);
                } else if (controlType == ControlType.SHUFFLE) {
                    mAlexaMediaNotification.onShuffleModeChanged(isSelected);
                } else if (controlType == ControlType.THUMBS_DOWN) {
                    mAlexaMediaNotification.onThumbDownChanged(isSelected);
                } else if (controlType == ControlType.THUMBS_UP) {
                    mAlexaMediaNotification.onThumbUpChanged(isSelected);
                } else {
                    mAlexaMediaNotification.onControllerChanged(controllers);
                }
            } else {
                mAlexaMediaNotification.onControllerChanged(controllers);
            }
        }
    }

    /**
     * Method to check if auth state is exists in the object.
     * @param metadata : metadata object
     * @return true if exists auth state.
     */
    private boolean isAuthStateExists(MediaMetadataCompat metadata) {
        boolean isAuthStateKeyExists = false;
        if (metadata != null) {
            Bundle bundle = metadata.getBundle();
            isAuthStateKeyExists = bundle.containsKey(Constants.ALEXA_ACCOUNT_LINKED_KEY);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager isAuthStateExists mediaMetadata null");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_IS_AUTH_STATE_EXISTS,
                isAuthStateKeyExists);
        return isAuthStateKeyExists;
    }

    /**
     * Method to check if metadata key album art is updated .
     * @param metadata : metadata object
     * @return true if updated.
     */
    private boolean isAlbumArtExists(MediaMetadataCompat metadata) {
        boolean isAlbumArtExists = false;
        if (metadata != null) {
            Bundle bundle = metadata.getBundle();
            isAlbumArtExists = bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM_ART);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager isMetaDataExists mediaMetadata null");
        }
        return isAlbumArtExists;
    }

    /**
     * Method check if metadata exists or ot.
     * @param metadataCompat : metadataCompat.
     * @return true if metadata exists.
     */
    private boolean isMetaDataExists(MediaMetadataCompat metadataCompat) {
        boolean isMetadataExists = false;
        if (metadataCompat != null) {
            Bundle bundle = metadataCompat.getBundle();
            isMetadataExists = bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)
                    || bundle.containsKey(MediaMetadataCompat.METADATA_KEY_ARTIST)
                    || bundle.containsKey(MediaMetadataCompat.METADATA_KEY_TITLE)
                    || bundle.containsKey(MediaMetadataCompat.METADATA_KEY_DURATION);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager isMetaDataExists mediaMetadata null");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_IS_METADATA_EXISTS,
                isMetadataExists);
        return isMetadataExists;
    }

    /**
     * Method used to send cover-art and logo info.
     */
    private void sendCoverArtNotification() {
        mAlexaMediaNotification.onAlbumCoverArtChanged(getCoverArt());
        mAlexaMediaNotification.onMspLogoChanged(getMspLogoDay(), getMspLogoNight());
    }

    /**
     * Method used to update the current controller state.
     * @param controllers : controller.
     */
    private void updatePlayControllerStates(List<Controller> controllers) {
        if (controllers != null && !controllers.isEmpty()) {
            for (Controller controller : controllers) {
                mControllers.put(controller.getControlType(), controller);
            }
        }
    }

    /**
     * Method to show ipc info.
     * @param trackInfo : track info.
     */
    private void showIpcInfo(MediaMetadata trackInfo) {
        if (AlexaAudioModeManager.getInstance().isAlexaSourceActive()) {
            sendIpcTrackInfoForVehicleModel(trackInfo);
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_SHOW_IPC_INFO);
    }

    /**
     * Function to send track info for different vehicle model
     * @param mediaMetadata : mediaMetadata
     */
    private void sendIpcTrackInfoForVehicleModel(MediaMetadata mediaMetadata) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_SND_IPC_TRACK_INFO);
        if (AlexaVehicleConfigManager.getInstance()
                .validateVehicleModel(Constants.getGen4BaseModels())) {
            String sourceName = AlexaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.cluster_alexa_text);
            IpcServiceManager.getInstance().notifyAudioStatus(sourceName,
                    getArtistName(mediaMetadata), getTrackName(mediaMetadata));
        }
    }

    /**
     * Method to get the track name according to the metadata information
     * @param mediaMetadata : Current Track information
     * @return String : Track name of playing song.
     */
    private String getTrackName(MediaMetadata mediaMetadata) {
        String trackName = null;
        if (mediaMetadata != null) {
            trackName = mediaMetadata.getTitle();
            if (trackName == null || trackName.equals(EMPTY_STRING)) {
                trackName = handleIpcSongTitleNotAvailable();
            }
        }
        AlexaAdapterLog.log("AlexaMediaManager getTrackName :",
                trackName);
        return trackName;
    }

    /**
     * Method to get the artist name according to the metadata information
     * @param mediaMetadata : Current Track information
     * @return String : Artist name of playing song.
     */
    private String getArtistName(MediaMetadata mediaMetadata) {
        String artistName = null;
        if (mediaMetadata != null) {
            artistName = mediaMetadata.getArtist();
            if (artistName == null
                    || artistName.equals(EMPTY_STRING)) {
                artistName = AlexaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_unknown_text);
            }
        }
        AlexaAdapterLog.log("AlexaMediaManager getArtistName :",
                artistName);
        return artistName;
    }

    /**
     * Method to get the current song metadata object.
     * @return media metadata object.
     */
    @Nullable
    private MediaMetadata getMediaMetadata() {
        if (mMediaMetadata != null) {
            AlexaAdapterLog.log("AlexaMediaManager getMediaMetadata",
                    mMediaMetadata.toString());
        } else if (mMediaControllerCompat != null) {
            MediaMetadataCompat metadata = mMediaControllerCompat.getMetadata();
            if (isMetaDataExists(metadata)) {
                Bundle bundle = metadata.getBundle();
                String album = bundle.getString(MediaMetadataCompat.METADATA_KEY_ALBUM);
                String artist = bundle.getString(MediaMetadataCompat.METADATA_KEY_ARTIST);
                String title = bundle.getString(MediaMetadataCompat.METADATA_KEY_TITLE);
                long duration = bundle.getLong(MediaMetadataCompat.METADATA_KEY_DURATION);
                mMediaMetadata = new MediaMetadata(artist, album, title, duration);
                AlexaAdapterLog.log("AlexaMediaManager getMediaMetadata",
                        mMediaMetadata.toString());
            }  else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaMediaManager requestMetadata metadata null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaMediaManager requestMetadata mMediaControllerCompat null");
        }
        return mMediaMetadata;
    }

    /**
     * Function to handle ipc song title not available
     * @return string : track name based on vehicle model
     */
    private String handleIpcSongTitleNotAvailable() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MED_MGR_HNL_IPC_TRACK_TLE_NOT_AVL);
        return AlexaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.cluster_unknown_text);
    }
}
