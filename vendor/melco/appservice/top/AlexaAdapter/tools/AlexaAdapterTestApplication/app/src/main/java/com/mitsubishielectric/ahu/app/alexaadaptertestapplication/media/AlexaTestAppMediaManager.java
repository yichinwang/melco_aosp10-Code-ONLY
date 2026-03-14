/**
 * @file       AlexaTestAppMediaManager.java
 * @brief      AlexaTestAppMediaManager will handle media related functionalities.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.RemoteException;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import androidx.annotation.Nullable;
import androidx.media.MediaBrowserServiceCompat;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.AlexaAppInterfaceManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.logviewer.LogViewerManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaSessionCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.MediaFragment;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;

import java.util.ArrayList;
import java.util.List;


public class AlexaTestAppMediaManager {

    private static final String TAG = AlexaTestAppMediaManager.class.getSimpleName();
    private static final String MEDIA_SESSION_TAG = "media_session_tag";
    private static final String ALEXA_LINK_STATUS = "KEY_ACCOUNT_LINKED";
    private static AlexaTestAppMediaManager sInstance;
    private Context mContext;
    private MediaSessionCompat mMediaSessionCompat;
    private MediaSessionCompat.Callback mMediaSessionCallback;
    @Nullable
    private IAlexaMediaSessionCallback mAlexaAdapterMediaCallbacks = null;
    private MediaControllerCompat mMediaControllerCompat;
    private final float mPlayBackSpeed = 1.0f;
    private long mPlayBackTime = 0;

    private AlexaTestAppMediaManager() {
    }

    /**
     * Method to get the instance of test app manager.
     * @return instance.
     */
    public static synchronized AlexaTestAppMediaManager getsInstance() {
        if (sInstance == null) {
            sInstance = new AlexaTestAppMediaManager();
        }
        return sInstance;
    }

    /**
     * @brief Method to initialise media session when MediaBrowserServiceCompat is ready.
     * @param context : Context object.
     * @param mediaBrowserServiceCompat : MediaBrowserServiceCompat object.
     */
    public void init(Context context, MediaBrowserServiceCompat mediaBrowserServiceCompat) {
        mContext = context;
        initMediaSession(mediaBrowserServiceCompat);
    }

    /**
     * @brief Method to register media session callback.
     * @param alexaAdapterMediaCallback : Object of IAlexaMediaSessionCallback.
     */
    public void registerMediaSessionCallbacks(IAlexaMediaSessionCallback alexaAdapterMediaCallback) {
        mAlexaAdapterMediaCallbacks = alexaAdapterMediaCallback;
    }

    /**
     * @brief Method for playing media.
     */
    public void play() {
        //AlexaAdapterLog.log(TAG, "#play");
        if (mMediaSessionCompat != null) {
            LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                    "MediaSessionCompat.setPlaybackState", "Playstate: 3 (STATE_PLAYING)");
            mMediaSessionCompat.setActive(true);
            setMediaPlaybackState(PlaybackStateCompat.STATE_PLAYING);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaSessionCompat NULL ");
        }
    }

    /**
     * @brief Method for pausing media.
     */
    public void pause() {
        //AlexaAdapterLog.log(TAG, "#pause");
        if (mMediaSessionCompat != null) {
            LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                    "MediaSessionCompat.setPlaybackState", "Playstate: 2 (STATE_PAUSED)");
            mMediaSessionCompat.setActive(true);
            setMediaPlaybackState(PlaybackStateCompat.STATE_PAUSED);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaSessionCompat NULL ");
        }
    }


    /**
     * @brief Interface for changing the shuffle mode state.
     * @param shuffleMode : thumps up state.
     */
    public void changeShuffleMode(boolean shuffleMode) {
        if (mMediaControllerCompat != null) {
            List<Controller> controllerList = getControllerList(shuffleMode,
                    Constants.PlayControllerAction.SHUFFLE_ACTION);
            AlexaAppInterfaceManager.getsInstance().updatePlaybackController(controllerList);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaControllerCompat NULL ");
        }
    }

    /**
     * @brief Interface for changing the loop mode state.
     * @param loopMode : thumps up state.
     */
    public void changeLoopMode(boolean loopMode) {
        if (mMediaControllerCompat != null) {
            List<Controller> controllerList = getControllerList(loopMode,
                    Constants.PlayControllerAction.LOOP_ACTION);
            AlexaAppInterfaceManager.getsInstance().updatePlaybackController(controllerList);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaControllerCompat NULL ");
        }
    }

    /**
     * @brief Interface for changing the ThumpsUp state.
     * @param state : thumps up state.
     */
    public void changeThumbsUpMode(boolean state) {
        if (mMediaControllerCompat != null) {
            List<Controller> controllerList = getControllerList(state,
                    Constants.PlayControllerAction.THUMPS_UP_ACTION);
            AlexaAppInterfaceManager.getsInstance().updatePlaybackController(controllerList);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaControllerCompat NULL ");
        }
    }

    /**
     * @brief Interface for changing the ThumpsDown state.
     * @param state : thumps up state.
     */
    public void changeThumbsDownMode(boolean state) {
        if (mMediaControllerCompat != null) {
            List<Controller> controllerList = getControllerList(state,
                    Constants.PlayControllerAction.THUMPS_DOWN_ACTION);
            AlexaAppInterfaceManager.getsInstance().updatePlaybackController(controllerList);
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaControllerCompat NULL ");
        }
    }

    /**
     * @brief Method to set playback time.
     * @param time : time in long format.
     */
    public void changePlayBackTime(long time) {
        LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                "MediaSessionCompat.setPlaybackState", "" + time);
        PlaybackStateCompat.Builder playbackStateBuilder = new PlaybackStateCompat.Builder();
        playbackStateBuilder.setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE | PlaybackStateCompat.ACTION_PAUSE);
        playbackStateBuilder.setState(PlaybackStateCompat.STATE_PLAYING, time, mPlayBackSpeed);
        mPlayBackTime = time;
        mMediaSessionCompat.setPlaybackState(playbackStateBuilder.build());
    }

    /**
     * @brief Method to initialise media session and related objects.
     * @param mediaBrowserServiceCompat : Object of MediaBrowserServiceCompat.
     */
    private void initMediaSession(MediaBrowserServiceCompat mediaBrowserServiceCompat) {
        //AlexaAdapterLog.log(TAG, "#initMediaSession");
        if (mMediaSessionCallback == null) {

            mMediaSessionCallback = new MediaSessionCompat.Callback() {
                @Override
                public void onCustomAction(String action, Bundle extras) {
                    super.onCustomAction(action, extras);
                    //AlexaAdapterLog.log(TAG, "#onCustomAction:" + action);
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onCustomAction(action, extras);
                    }
                }

                @Override
                public void onPlay() {
                    super.onPlay();
                    //AlexaAdapterLog.log(TAG, "#onPlay");
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onPlay();
                    }
                }

                @Override
                public void onPause() {
                    super.onPause();
                    //AlexaAdapterLog.log(TAG, "#onPause");
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onPause();
                    }
                }

                @Override
                public void onStop() {
                    super.onStop();
                    //AlexaAdapterLog.log(TAG, "#onStop");
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onStop();
                    }
                }

                @Override
                public void onSkipToNext() {
                    super.onSkipToNext();
                    //AlexaAdapterLog.log(TAG, "#onSkipToNext");
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onSkipToNext();
                    }
                }

                @Override
                public void onSkipToPrevious() {
                    super.onSkipToPrevious();
                    //AlexaAdapterLog.log(TAG, "#onSkipToPrevious");
                    if (mAlexaAdapterMediaCallbacks != null) {
                        mAlexaAdapterMediaCallbacks.onSkipToPrevious();
                    }
                }
            };

            mMediaSessionCompat = new MediaSessionCompat(mContext, TAG);
            mMediaSessionCompat.setCallback(mMediaSessionCallback);
            mMediaSessionCompat.setFlags(
                    MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS
                            | MediaSessionCompat.FLAG_HANDLES_QUEUE_COMMANDS
                            | MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS);

            mediaBrowserServiceCompat.setSessionToken(mMediaSessionCompat.getSessionToken());
            try {
                mMediaControllerCompat = new MediaControllerCompat(mContext,
                        mMediaSessionCompat.getSessionToken());
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            setMetadata(MediaFragment.sArtist,
                    MediaFragment.sAlbum, MediaFragment.sTitle,
                    MediaFragment.sDuration, true);
        }
    }

    /**
     * @brief Method to set media playback state(Play/Pause).
     * @param state : value representing state.
     */
    private void setMediaPlaybackState(int state) {
        //AlexaAdapterLog.log(TAG, "#setMediaPlaybackState : " + state);
        PlaybackStateCompat.Builder playbackStateBuilder = new PlaybackStateCompat.Builder();
        if (state == PlaybackStateCompat.STATE_PLAYING) {
            playbackStateBuilder.setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE
                    | PlaybackStateCompat.ACTION_PAUSE);
        } else if (state == PlaybackStateCompat.STATE_PAUSED) {
            playbackStateBuilder.setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE
                    | PlaybackStateCompat.ACTION_PLAY);
        }
        playbackStateBuilder.setState(state, mPlayBackTime, mPlayBackSpeed);
        mMediaSessionCompat.setPlaybackState(playbackStateBuilder.build());
    }

    /**
     * @brief Method set meta data of playing media.
     * @param artist : Artist name.
     * @param album : Album name.
     * @param title : Title name.
     * @param duration : Duration.
     * @param mAlbumArtChanged : album art change.
     */
    public void setMetadata(String artist, String album, String title, long duration, boolean mAlbumArtChanged) {
        if (mMediaSessionCompat != null) {
            MediaMetadataCompat.Builder builder = new MediaMetadataCompat.Builder();
            builder.putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist);
            builder.putString(MediaMetadataCompat.METADATA_KEY_ALBUM, album);
            if (mAlbumArtChanged) {
                builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART,
                        BitmapFactory.decodeResource(mContext.getResources(), R.drawable.music_logo_dark));
            }
            builder.putString(MediaMetadataCompat.METADATA_KEY_TITLE, title);
            builder.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, duration);
            LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                    "MediaSessionCompat#setMetadata(MediaMetadataCompat.Builder builder)",
                    "Set Value METADATA_KEY_ARTIST, METADATA_KEY_ALBUM, METADATA_KEY_ALBUM_ART,"
                            + " METADATA_KEY_TITLE,METADATA_KEY_DURATION as ",
                    artist, album, String.valueOf(mAlbumArtChanged), title, Long.toString(duration));
            mMediaSessionCompat.setMetadata(builder.build());
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaSessionCompat NULL ");
        }
    }

    /**
     * @brief Method to set account link status.
     * @param status true of ON and false if OFF.
     */
    public void setAccountLinkStatus(boolean status) {
        if (mMediaSessionCompat != null) {
            MediaMetadataCompat.Builder builder = new MediaMetadataCompat.Builder();
            builder.putString(ALEXA_LINK_STATUS, String.valueOf(status));
            LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                    "MediaSessionCompat#setMetadata(MediaMetadataCompat.Builder builder)",
                    "AlexaConstant.KEY_ACCOUNT_LINKED : " + status);
            mMediaSessionCompat.setMetadata(builder.build());
        } else {
            //AlexaAdapterLog.log(TAG, "mMediaSessionCompat NULL ");
        }
    }

    /**
     * Method to send custom play controller action.
     * @param status : status.
     * @param action : action.
     * @return list of controllers.
     */
    private List<Controller> getControllerList(boolean status, String action) {
        ControlType type;
        switch (action) {
            case Constants.PlayControllerAction.SHUFFLE_ACTION :
                type = ControlType.SHUFFLE;
                break;
            case Constants.PlayControllerAction.THUMPS_UP_ACTION :
                type = ControlType.THUMBS_UP;
                break;
            case Constants.PlayControllerAction.THUMPS_DOWN_ACTION :
                type = ControlType.THUMBS_DOWN;
                break;
            case Constants.PlayControllerAction.LOOP_ACTION :
                type = ControlType.LOOP;
                break;
            default:
                type = ControlType.PLAY_PAUSE;
                break;
        }
        Controller controller = new Controller(type, true, status);
        ArrayList<Controller> controllers = new ArrayList<>();
        controllers.add(controller);
        return controllers;
    }

    /**
     * @brief  Method to set media transport controller.
     * @return If not empty will return false.
     */
    private boolean isMediaControllerNotEmpty() {
        boolean isEmpty = mMediaControllerCompat != null
                && mMediaControllerCompat.getTransportControls() != null;
        //AlexaAdapterLog.log(TAG, "#isMediaControllerNotEmpty : " + isEmpty);
        return isEmpty;
    }

    /**
     * @brief Method to set playback state.
     * @param state : playback state.
     */
    public void changePlayBackState(int state) {
        if(mMediaSessionCompat != null) {
            LogViewerManager.getInstance().showLog(Constants.ALEXA_APP_ALEXA_ADAPTER,
                    "MediaSessionCompat.setPlaybackState", "state : " + state);
            PlaybackStateCompat.Builder playbackStateBuilder = new PlaybackStateCompat.Builder();
            playbackStateBuilder.setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE | PlaybackStateCompat.ACTION_PAUSE);
            playbackStateBuilder.setState(state, mPlayBackTime, mPlayBackSpeed);
            mMediaSessionCompat.setPlaybackState(playbackStateBuilder.build());
        }
    }

}


