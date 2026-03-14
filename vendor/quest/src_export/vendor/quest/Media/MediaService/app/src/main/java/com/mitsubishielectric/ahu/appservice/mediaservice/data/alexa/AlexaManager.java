/**
 * @file       AlexaManager.java
 * @brief      This class is responsible for managing Alexa tasks like fetching song details and
 *             playing.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa;

import static android.app.UiModeManager.MODE_NIGHT_NO;
import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaFileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.IBinder;
import android.os.SharedMemory;
import android.system.ErrnoException;
import android.util.Log;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.AppRestoreManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief AlexaManager contains methods for Alexa handling logic
 */
public class AlexaManager implements IAlexaInterface {

    /**
     * Singleton instance of AlexaManager.
     */
    private static AlexaManager sInstance;

    /**
     * Service class name used for binding with service
     */
    private static final String ALEXA_ADAPTER_SERVICE_CLASS
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterService";

    /**
     * Service package name used for binding with service
     */
    private static final String ALEXA_ADAPTER_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";

    /**
     * Member variable for keeping the instance of AlexaAdapterListener.
     */
    private AlexaAdapterListener mAlexaAdapterListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the metadata.
     */
    @Nullable
    private MediaMetaData mMediaMetaData = null;

    /**
     * Variable to store the controller list.
     */
    private ControllerList mControllerList;

    /**
     * Variable to store current auth state.
     */
    private boolean mAuthState = false;

    /**
     * Variable to store current play status.
     */
    private int mPlayStatus = Constants.PlayStatus.PAUSE;

    /**
     * Member variable for keeping the instance of AlexaAdapterManager.
     */
    private AlexaAdapterManager mAlexaAdapter;

    /**
     * Member variable for keeping the instance of ISourceNotifications.
     */
    @Nullable
    private ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the current source type.
     */
    private int mSourceType;

    /**
     * Member variable to store service type
     */
    private String mServiceType;

    /**
     * Member variable for keeping the instance of SourceStateInfo.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    private IServiceConnection mServiceConnection;

    /**
     * Member variable to store Alexa app installed status.
     */
    private boolean mIsAlexaAppInstalled = false;

    /**
     * Member variable to set the Alexa adapter bind status
     */
    private boolean mIsAlexaAdapterBinded = false;

    /**
     * Member variable for keeping the elapsed time.
     */
    private int mElapsedTime;

    /**
     * Member variable for keeping the total duration.
     */
    private int mTotalDuration;

    /**
     * Variable for keeping application context
     */
    private Context mContext;

    /**
     * Variable to store current album art path.
     */
    private String mAlbumArtPath;

    /**
     * Member variable for keeping Msp Logo day path
     */
    private String mMspLogoDayPath;

    /**
     * Member variable for keeping Msp Logo night path
     */
    private String mMspLogoNightPath;

    /**
     * Member variable for keeping the shuffle status.
     */
    private int mShuffleStatus;

    /**
     * Member variable for keeping the repeat status.
     */
    private int mRepeatStatus;

    /**
     * Member variable for keeping the thumb up state.
     */
    private boolean mThumbUpState;

    /**
     * Member variable for keeping the thumb down state.
     */
    private boolean mThumbDownState;

    /**
     * Variable to store the SourceNotification.
     */
    private final Object mSourceNotificationLock = new Object();

    /**
     * Variable to store the instance of IRestoreCallback.
     */
    private final AppRestoreManager.IRestoreCallback mRestoreCallback = status -> {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_APP_RESTORE_CALLBACK,
                "status : " + status);
        TraceLog.log(Log.INFO, TAG, "AlexaManager mRestoreCallback status: " + status);
        if (status) {
            boolean installedStatus = isAlexaAppInstalled();
            mIsAlexaAppInstalled = installedStatus;
            if (installedStatus) {
                MediaConfigManager.getInstance().setAlexaPresence(Constants.AlexaPresence.PRESENT);
                if (!AlexaAdapterManager.isSetBinder()) {
                    bindAlexaAdapter(mContext);
                } else {
                    if (mAlexaAdapter == null) {
                        mAlexaAdapter = AlexaAdapterManager.getInstance();
                    }
                    serviceConnectionInitialize();
                }
            } else {
                MediaConfigManager.getInstance().setAlexaPresence(Constants.AlexaPresence.ABSENT);
            }
            PersonalAccountManager.getInstance().updateSourcesAndFavoritesBasedOnAlexaPresence();
        }
        TraceLog.exitLog();
    };

    /**
     * Member variable is used to keep the instance of ServiceConnection for Alexa adapter
     */
    private ServiceConnection mAlexaAdapterConnection = new ServiceConnection() {
        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name    : The concrete component name of the service that has been connected
         * @param binder : The IBinder of the Service's communication channel,
         *                which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            TraceLog.entryLog();
            AlexaAdapterManager.setBinder(binder);
            mAlexaAdapter = AlexaAdapterManager.getInstance();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_SRV_CONNECTED);
            registerAlexaAdapterListener();
            serviceConnectionInitialize();
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            AlexaAdapterManager.unsetBinder();
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected - "
                    + " MediaAlexaAdapterManagerServiceConnection");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_SRV_DISCONNECTED);
            unRegisterAlexaAdapterListener();
            TraceLog.exitLog();
        }
    };

    /**
     * @brief AlexaManager constructor
     * @param sourceType : source type
     * @param serviceType : service type
     */
    public AlexaManager(int sourceType, String serviceType) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mAlexaAdapterListener = new AlexaAdapterListener(this);
        mSourceType = sourceType;
        mServiceType = serviceType;
        mSourceStateInfo = new SourceStateInfo(mSourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current active source
     * @return int : current active source
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceType;
    }

    /**
     * @brief Source start logic will be handled here
     * @param sourceNotifications : interface to notify HMI about service updates.
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        synchronized (mSourceNotificationLock) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_START);
            if (mSourceNotifications == null) {
                mSourceNotifications = sourceNotifications;
                MediaCommonData.getMediaCommonData().setCurrentSource(mSourceType);
                notifySourceState();
                startAlexa();
            } else {
                TraceLog.log(Log.INFO, TAG, "Valid SourceNotification already exists!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_START_SRC_NOTIF_ALREADY_EXISTS);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_START_END);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get static instance of AlexaManager.
     * @return AlexaManager : Instance of AlexaManager.
     */
    public static synchronized AlexaManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new AlexaManager(Constants.SourceType.ALEXA,
                    Constants.ServiceType.ALEXA);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize AlexaManager
     * @param context : Application context
     * @param serviceConnection : interface to notify MediaServiceManager
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mServiceConnection = serviceConnection;
        mContext = context;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_INIT);
        registerAppRestoreCallback();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when service destroy
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_DESTROY_BIND_STATUS, mIsAlexaAdapterBinded);
        if (mContext != null && mIsAlexaAdapterBinded) {
            mContext.unbindService(mAlexaAdapterConnection);
            mIsAlexaAdapterBinded = false;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Alexa adapter destroy still bound");
        }
        if (mServiceConnection != null) {
            mServiceConnection.onServiceDeinitialized(mServiceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on Alexa source stops
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        synchronized (mSourceNotificationLock) {
            if (mSourceNotifications != null) {
                mSourceNotifications = null;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_STOP);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change source to Alexa.
     */
    @Override
    public void changeAudioSource() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_CHANGE_AUDIO_SOURCE);
            mAlexaAdapter.changeAudioSource();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request auth state from AlexaAdapter.
     */
    public void requestAuthState() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mAlexaAdapter.requestAuthState();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register Alexa adapter listener
     */
    public void registerAlexaAdapterListener() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_RGSTR_LISTR);
            mAlexaAdapter.subscribeAlexaAdapterMediaListener(mAlexaAdapterListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister Alexa adapter listener
     */
    public void unRegisterAlexaAdapterListener() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_UN_RGSTR_LISTR);
            mAlexaAdapter.unsubscribeAlexaAdapterMediaListener(mAlexaAdapterListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind Alexa adapter.
     * @param context : context.
     */
    private void bindAlexaAdapter(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            //Intent is created and then bind to the Alexa Adapter.
            Intent intentMedia = new Intent(ALEXA_ADAPTER_SERVICE_PACKAGE);
            intentMedia.setClassName(ALEXA_ADAPTER_SERVICE_PACKAGE, ALEXA_ADAPTER_SERVICE_CLASS);
            mIsAlexaAdapterBinded = context.bindService(intentMedia,
                    mAlexaAdapterConnection, Context.BIND_AUTO_CREATE);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_SRV_BIND, mIsAlexaAdapterBinded);
            TraceLog.log(Log.INFO, TAG, "AlexaManager bindAlexaAdapter mIsAlexaAdapterBinded: "
                    + mIsAlexaAdapterBinded);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to register app register manager callback.
     */
    private void registerAppRestoreCallback() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_REGISTER_APP_RESTORE_CALLBACK);
        AppRestoreManager.getInstance().init(mContext, mRestoreCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize service connection
     */
    private void serviceConnectionInitialize() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_SRV_CONN_INITIALIZE);
        if (mServiceConnection != null) {
            mServiceConnection.onServiceInitialized(mServiceType);
        }
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
        requestAuthState();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Alexa source state change event.
     */
    private void notifySourceState() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSourceNotifications is null on notifySourceStateInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start initial process for Alexa.
     */
    private void startAlexa() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mAlexaAdapter.requestAuthState();
            mAlexaAdapter.requestPlaybackState();
            mAlexaAdapter.requestMetadata();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mAlexaAdapter is null on startAlexa");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the Alexa getStarted button click
     */
    @Override
    public void getStartedButtonActivated() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_GET_STARTED);
            mAlexaAdapter.getStartedButtonActivated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the alexaButtonActivated button click
     */
    @Override
    public void alexaButtonActivated() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mAlexaAdapter.alexaButtonActivated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify music service provider logo when theme changed.
     * @param themeMode : themeMode from system.
     */
    @Override
    public void changeMspLogoOnTheme(int themeMode) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            String mspLogoPath;
            if (themeMode == MODE_NIGHT_NO) {
                TraceLog.log(Log.INFO, TAG, "Writing Msp Logo Day Alexa");
                mspLogoPath = mMspLogoDayPath;
            } else {
                TraceLog.log(Log.INFO, TAG, "Writing Msp Logo Night Alexa");
                mspLogoPath = mMspLogoNightPath;
            }
            TraceLog.log(Log.INFO, TAG, "Msp Logo path" + mspLogoPath);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_SAVE_IMG_MSP_LOGO_PATH,
                    mspLogoPath);
            mSourceNotifications.notifyMspLogoChange(mspLogoPath);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_PLAY);
            mAlexaAdapter.play();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pause
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_PAUSE);
            mAlexaAdapter.pause();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     * @param skipCount : skip count
     */
    @Override
    public void skip(int skipDirection, int skipCount) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_SKIP_DETAILS,
                new Integer[]{skipCount, skipDirection});
        if (mAlexaAdapter != null) {
            if (skipDirection == Constants.SkipDirection.NEXT) {
                for (int i = 0; i < skipCount; i++) {
                    mAlexaAdapter.playNext();
                }
            } else if (skipDirection == Constants.SkipDirection.PREV) {
                for (int i = 0; i < skipCount; i++) {
                    mAlexaAdapter.playPrevious();
                }
            } else {
                TraceLog.log(TAG, "Invalid skip direction" + skipDirection);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to force change audio source after Ign & Profile switch.
     */
    @Override
    public void forceChangeAudioSource() {
        TraceLog.entryLog();
        if (mAlexaAdapter != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_FORCE_CHANGE_AUDIO_SOURCE);
            mAlexaAdapter.forceChangeAudioSource();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify thumbs down button status.
     * @param state : thumbs down state true if enabled.
     */
    public void onThumbDownChanged(boolean state) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_THUMB_DOWN_CHANGED, state);
        if (mSourceNotifications != null) {
            mThumbDownState = state;
            mSourceNotifications.notifyThumbDownState(mThumbDownState);
            updateControllerList(Constants.ControllerItemType.THUMBS_DOWN, state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify thumbs up button status.
     * @param state : thumbs up button state true if enabled.
     */
    public void onThumbUpChanged(boolean state) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_THUMB_UP_CHANGED, state);
        if (mSourceNotifications != null) {
            mThumbUpState = state;
            mSourceNotifications.notifyThumbUpState(mThumbUpState);
            updateControllerList(Constants.ControllerItemType.THUMBS_UP, state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify shuffle mode status.
     * @param shuffleMode : shuffle mode status true enabled else false.
     */
    public void onShuffleModeChanged(boolean shuffleMode) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_SHUFFLE_MODE_CHANGED, shuffleMode);
        if (mSourceNotifications != null) {
            if (shuffleMode) {
                mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
            } else {
                mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
            }
            mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
            updateControllerList(Constants.ControllerItemType.SHUFFLE, shuffleMode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify repeat mode status.
     * @param loopMode : loop status true enabled else false.
     */
    public void onLoopModeChanged(boolean loopMode) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_LOOP_MODE_CHANGED, loopMode);
        if (mSourceNotifications != null) {
            if (loopMode) {
                mRepeatStatus = Constants.RepeatStatus.REPEAT_ONE;
            } else {
                mRepeatStatus = Constants.RepeatStatus.REPEAT_OFF;
            }
            mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
            updateControllerList(Constants.ControllerItemType.LOOP, loopMode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify play state.
     * @param playState : play state .
     */
    public void onPlayStateChanged(int playState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_PLAY_STATE_CHANGED, playState);
        if (playState == AlexaAdapterManager.STATE_PLAYING) {
            mPlayStatus = Constants.PlayStatus.PLAY;
        } else if (playState == AlexaAdapterManager.STATE_PAUSED
                || playState == AlexaAdapterManager.STATE_STOPPED) {
            mPlayStatus = Constants.PlayStatus.PAUSE;
        } else {
            TraceLog.log(Log.INFO, TAG, "ignore other play states from alexa app");
        }
        if (mPlayStatus == Constants.PlayStatus.PLAY
                && MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
            mPlayStatus = Constants.PlayStatus.PAUSE;
            pause();
        }
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyPlayStatus(mPlayStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSourceNotifications is null on notifyPlayStatus");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Alexa authentication status.
     * @param authState : Alexa authentication state.
     */
    public void onAuthStateChanged(boolean authState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_ON_AUTH_STATE_CHANGED, authState);
        if (mAuthState != authState) {
            mAuthState = authState;
            MediaServiceManager.getMediaServiceManager().onAuthStateChanged(authState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_ON_AUTH_STATE_CHANGED_RECEIVED, authState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify all play control status.
     * @param controllers : list of controllers.
     */
    public void onControllerChanged(List<Controller> controllers) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_ON_CONTROLLER_CHANGED, controllers.toString());
        if (mSourceNotifications != null) {
            mControllerList = extractController(controllers);
            if (isAlexaLinked()) {
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyControllerChanged(mControllerList);
                }
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_ACC_LKD_PLAY_CNTRL_UPDATED);
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_ACC_NOT_LKD_PLAY_CNTRL_NOT_UPDATED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify current song progress time.
     * @param time : time.
     */
    public void onPlaybackTimeChanged(long time) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mElapsedTime = (int) time;
            TraceLog.log(TAG, " progress : " + mElapsedTime);
            TraceLog.log(TAG, " totalDuration : " + mTotalDuration);
            mSourceNotifications.notifyProgressUpdate(mElapsedTime, mTotalDuration);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify album art change to media.
     * @param coverArt : cover-art.
     */
    public void onAlbumCoverArtChanged(SharedMemory coverArt) {
        TraceLog.entryLog();
        synchronized (mSourceNotificationLock) {
            if (mSourceNotifications != null) {
                TraceLog.log(Log.INFO, TAG, "artWork:" + coverArt);
                mAlbumArtPath = null;
                if (coverArt != null) {
                    Bitmap bitmap = readFromSharedMemory(coverArt);
                    mAlbumArtPath = saveImage(bitmap, Constants.MEDIA_COVER_ART);
                }
                TraceLog.log(Log.INFO, TAG, "Album Art path" + mAlbumArtPath);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_SAVE_IMG_ALBUM_ART_PATH,
                        mAlbumArtPath);
                mSourceNotifications.notifyArtWorkChange(mAlbumArtPath);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify music service provider logo change.
     * @param sharedMemoryDay : light theme logo.
     * @param sharedMemoryNight : dark theme logo.
     */
    public void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight) {
        TraceLog.entryLog();
        synchronized (mSourceNotificationLock) {
            if (mSourceNotifications != null) {
                Bitmap mspLogoBitmap;
                String mspLogoPath;
                TraceLog.log(Log.INFO, TAG, "mspLogoDay:" + sharedMemoryDay);
                TraceLog.log(Log.INFO, TAG, "mspLogoNight:" + sharedMemoryNight);
                if (sharedMemoryDay != null) {
                    mspLogoBitmap = readFromSharedMemory(sharedMemoryDay);
                    mMspLogoDayPath = saveImage(mspLogoBitmap, Constants.MEDIA_MSP_LOGO_DAY);
                }
                if (sharedMemoryNight != null) {
                    mspLogoBitmap = readFromSharedMemory(sharedMemoryNight);
                    mMspLogoNightPath = saveImage(mspLogoBitmap, Constants.MEDIA_MSP_LOGO_NIGHT);
                }
                int themeModeValue = MediaCommonData.getMediaCommonData().getThemeModeValue();
                if (themeModeValue == MODE_NIGHT_NO) {
                    mspLogoPath = mMspLogoDayPath;
                } else {
                    mspLogoPath = mMspLogoNightPath;
                }
                TraceLog.log(Log.INFO, TAG, "Msp Logo path" + mspLogoPath);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_SAVE_IMG_MSP_LOGO_PATH,
                        mspLogoPath);
                mSourceNotifications.notifyMspLogoChange(mspLogoPath);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send metadata to media application.
     * @param alexaMetadata : Alexa metadata.
     */
    public void onMetadataChanged(MediaMetadata alexaMetadata) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mMediaMetaData = extractMetadata(alexaMetadata);
            TrackInfo trackInfo = new TrackInfo(mMediaMetaData,
                    DEFAULT_INT_VALUE_ZERO, DEFAULT_INT_VALUE_ZERO);
            mSourceNotifications.notifyTrackChange(trackInfo);
            TraceLog.log(TAG, " progress : " + mElapsedTime);
            TraceLog.log(TAG, " totalDuration : " + mTotalDuration);
            if (mElapsedTime < DEFAULT_INT_VALUE_ZERO || mElapsedTime > mTotalDuration) {
                mElapsedTime = DEFAULT_INT_VALUE_ZERO;
            }
            mSourceNotifications.notifyProgressUpdate(mElapsedTime, mTotalDuration);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MGR_NTFY_TRK_HMI);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return saved authentication state of Alexa to HMI.
     * @return boolean : auth state.
     */
    public boolean isAlexaLinked() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAuthState;
    }

    /**
     * @brief Method to get already saved playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo trackInfo = new TrackInfo(mMediaMetaData,
                DEFAULT_INT_VALUE_ZERO, DEFAULT_INT_VALUE_ZERO);
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to get already saved album art path
     * @return String : Album art path
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAlbumArtPath;
    }

    /**
     * @brief Function to get already saved msp logo path
     * @return String : Msp logo path
     */
    @Override
    public String getCurrentMspLogo() {
        TraceLog.entryLog();
        int themeModeValue = MediaCommonData.getMediaCommonData().getThemeModeValue();
        String mspLogoPath;
        if (themeModeValue == MODE_NIGHT_NO) {
            mspLogoPath = mMspLogoDayPath;
        } else {
            mspLogoPath = mMspLogoNightPath;
        }
        TraceLog.exitLog();
        return mspLogoPath;
    }

    /**
     * @brief API to get current already saved play status
     * @return boolean : current play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mPlayStatus == Constants.PlayStatus.PLAY);
    }

    /**
     * @brief Function to get already saved current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceStateInfo;
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Alexa repeat status: " + mRepeatStatus);
        TraceLog.exitLog();
        return mRepeatStatus;
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Alexa shuffle status: " + mShuffleStatus);
        TraceLog.exitLog();
        return mShuffleStatus;
    }

    /**
     * @brief Function to get thumb down state
     * @return boolean : Thumb down state
     */
    @Override
    public boolean getThumbDownState() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Alexa thumb down state: " + mThumbDownState);
        TraceLog.exitLog();
        return mThumbDownState;
    }

    /**
     * @brief Function to get thumb up state
     * @return boolean : Thumb up state
     */
    @Override
    public boolean getThumbUpState() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Alexa thumb up state: " + mThumbUpState);
        TraceLog.exitLog();
        return mThumbUpState;
    }

    /**
     * @brief Function to get controller list
     * @return ControllerList : Controller list
     */
    @Override
    public ControllerList getControllerList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Alexa controller list: " + mControllerList);
        TraceLog.exitLog();
        return mControllerList;
    }

    /**
     * @brief Method for set Alexa repeat status.
     * @param repeatStatus : repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mAlexaAdapter.changeLoopMode(repeatStatus == Constants.RepeatStatus.REPEAT_ONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Alexa shuffle status.
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mAlexaAdapter.changeShuffleMode(shuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Alexa thumb down state.
     * @param thumbDownState : thumb down state
     */
    @Override
    public void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        mAlexaAdapter.changeThumbDownState(thumbDownState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Alexa thumb up state.
     * @param thumbUpState : thumb up state
     */
    @Override
    public void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        mAlexaAdapter.changeThumbUpState(thumbUpState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if alexa application is installed.
     * @return true if alexa application is installed.
     */
    private boolean isAlexaAppInstalled() {
        TraceLog.entryLog();
        boolean isAlexaAppInstalled;
        isAlexaAppInstalled = isAppInstalled(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_RESTORE_MNGR_IS_ALEXA_APP_INSTALLED,
                isAlexaAppInstalled);
        TraceLog.log(Log.INFO, TAG, "isAlexaAppInstalled : " + isAlexaAppInstalled);
        TraceLog.exitLog();
        return isAlexaAppInstalled;
    }

    /**
     * @brief Method to check application for the given package exists or not.
     * @param packageName : package name.
     * @return true if package name exists else false.
     */
    private boolean isAppInstalled(String packageName) {
        TraceLog.entryLog();
        boolean isAppInstalled;
        try {
            PackageManager packageManager = mContext.getPackageManager();
            PackageInfo info = packageManager.getPackageInfo(packageName, 0);
            isAppInstalled = info != null;
            TraceLog.log(Log.INFO, TAG, "isAppInstalled packageName : " + packageName
                    + " info : " + info);
        } catch (PackageManager.NameNotFoundException e) {
            isAppInstalled = false;
        }
        TraceLog.exitLog();
        return isAppInstalled;
    }

    /**
     * @brief Method to extract metadata
     * @param alexaMetadata : Alexa metadata
     */
    private MediaMetaData extractMetadata(MediaMetadata alexaMetadata) {
        TraceLog.entryLog();
        //Code to extract metadata.
        MediaMetaData mediaMetaData = new MediaMetaData();
        if (alexaMetadata != null) {
            mediaMetaData.setAlbumName(alexaMetadata.getAlbum());
            mediaMetaData.setArtist(alexaMetadata.getArtist());
            mediaMetaData.setAlbumSongName(alexaMetadata.getTitle());
            mediaMetaData.setAlbumSongDuration(String.valueOf(alexaMetadata.getDuration()));
            TraceLog.log(TAG, "getDuration : " + alexaMetadata.getDuration());
            mTotalDuration = Math.toIntExact(alexaMetadata.getDuration());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_EXTRACT_METADATA_INFO,
                    mediaMetaData.toString());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAlexaAdapterManager extractMetadata alexaMetadata");
        }
        TraceLog.exitLog();
        return mediaMetaData;
    }

    /**
     * @brief Method to extract controllers
     * @param controllers : Alexa playback controllers
     */
    private ControllerList extractController(List<Controller> controllers) {
        TraceLog.entryLog();
        ControllerList controllerList;
        List<ControllerItem> controllerItemList = new ArrayList<>();
        for (Controller controller : controllers) {
            int controlType = DEFAULT_INT_VALUE_ZERO;
            switch (controller.getControlType()) {
                case PLAY_PAUSE:
                    controlType = Constants.ControllerItemType.PLAY_PAUSE;
                    break;
                case NEXT:
                    controlType = Constants.ControllerItemType.NEXT;
                    break;
                case PREVIOUS:
                    controlType = Constants.ControllerItemType.PREVIOUS;
                    break;
                case SHUFFLE:
                    controlType = Constants.ControllerItemType.SHUFFLE;
                    if (controller.isSelected()) {
                        mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
                    } else {
                        mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
                    }
                    break;
                case LOOP:
                    controlType = Constants.ControllerItemType.LOOP;
                    if (controller.isSelected()) {
                        mRepeatStatus = Constants.RepeatStatus.REPEAT_ONE;
                    } else {
                        mRepeatStatus = Constants.RepeatStatus.REPEAT_OFF;
                    }
                    break;
                case THUMBS_UP:
                    controlType = Constants.ControllerItemType.THUMBS_UP;
                    mThumbUpState = controller.isSelected();
                    break;
                case THUMBS_DOWN:
                    controlType = Constants.ControllerItemType.THUMBS_DOWN;
                    mThumbDownState = controller.isSelected();
                    break;
                case PROGRESS_BAR:
                    controlType = Constants.ControllerItemType.PROGRESS_BAR;
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "controller type not recognised");
                    break;
            }
            if (controlType != DEFAULT_INT_VALUE_ZERO) {
                controllerItemList.add(
                        new ControllerItem(controlType, controller.isEnabled(), controller.isSelected()));
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ALEXA_MNGR_EXTRACT_CONTROLLER_LIST,
                controllerItemList.toString());
        controllerList = new ControllerList(controllerItemList);
        TraceLog.exitLog();
        return controllerList;
    }

    /**
     * @brief  Method to update controller list when shuffle, loop, thumbs up/down state changed.
     * @param  controllerItem : controller item.
     * @param  mode : selected state.
     */
    private void updateControllerList(int controllerItem, boolean mode) {
        TraceLog.entryLog();
        if (mControllerList != null) {
            List<ControllerItem> controllerItemList = mControllerList.getControllerItemList();
            for (int i = 0; i < controllerItemList.size(); i++) {
                if (controllerItemList.get(i).getControlType() == controllerItem) {
                    mControllerList.getControllerItemList().get(i).setIsSelected(mode);
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to retrieve bitmap from SharedMemory.
     * @param  sharedMemory : shared memory.
     * @exception ErrnoException : If read/write from sharedMemory is not successful
     *                             then this exception is thrown.
     * @return Return bitmap.
     */
    private Bitmap readFromSharedMemory(SharedMemory sharedMemory) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        try {
            ByteBuffer buffer = sharedMemory.mapReadWrite();
            byte[] imageBytes = new byte[buffer.remaining()];
            buffer.get(imageBytes);
            bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
        } catch (ErrnoException e) {
            e.printStackTrace();
        }
        TraceLog.exitLog();
        return bitmap;
    }

    /**
     * @brief Function that saves image on the file system
     * @param bitmap : generated bitmap
     * @param fileName : file name to store image
     * @return String: image path
     * @exception FileNotFoundException : If file/directory creation is not successful
     *                                    then this exception is thrown.
     * @exception IOException           : If there was an error in streaming to a file
     *                                    this exception is thrown.
     */
    private String saveImage(Bitmap bitmap, String fileName) {
        TraceLog.entryLog();
        String imagePath = null;
        if (bitmap != null) {
            Bitmap lowBitmap = bitmap;
            File directory = new File(mContext.getFilesDir().getPath()
                    + Constants.PATH_DELIMITER + Constants.MEDIA_COVER_ART_DIR);
            if (!directory.exists()) {
                TraceLog.log(Log.INFO, TAG, "creating new directory Alexa");
                directory.mkdirs();
            }
            File tempMediaFile = new File(directory, Constants.MEDIA_COVER_ART_TEMP);
            File mediaFile = new File(directory, fileName);
            try (FileOutputStream stream = new FileOutputStream(tempMediaFile)) {
                lowBitmap.compress(Bitmap.CompressFormat.PNG, Constants.ALBUM_ART_QUALITY,
                        stream);
            } catch (FileNotFoundException e) {
                TraceLog.exceptionLog("FileNotFoundException", e);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
            }
            try {
                Files.move(tempMediaFile.toPath(), mediaFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
            }
            //changing to uri for sharing the internal file
            Uri contentUri = getUriForFile(mContext, Constants.MEDIA_AUTHORITY_FILE_PROVIDER, mediaFile);
            imagePath = getAlbumArtUriPath(mContext, contentUri);
            TraceLog.log(Log.INFO, TAG, "Image path Alexa" + imagePath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "AlexaManager saveImage bitmap");
        }
        TraceLog.exitLog();
        return imagePath;
    }

    /**
     * @brief Method to album art uri path.
     * @param context : current context.
     * @param uri : file uri.
     * @return album art uri path of the current song.
     */
    private String getAlbumArtUriPath(Context context, Uri uri) {
        TraceLog.entryLog();
        String coverArtUriPath = null;
        if (context != null && uri != null) {
            context.grantUriPermission(Constants.MEDIA_PACKAGE_NAME, uri,
                    FLAG_GRANT_READ_URI_PERMISSION);
            context.grantUriPermission(Constants.MEDIA_WIDGET_PACKAGE_NAME,
                    uri, FLAG_GRANT_READ_URI_PERMISSION);
            coverArtUriPath = uri.toString();
        }
        TraceLog.exitLog();
        return coverArtUriPath;
    }
}