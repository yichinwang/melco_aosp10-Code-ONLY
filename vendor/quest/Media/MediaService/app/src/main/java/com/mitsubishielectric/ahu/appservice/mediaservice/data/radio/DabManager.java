/**
 * @file        DabManager.java
 * @brief       This class is responsible for managing Radio Dab tasks
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.radio;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for Radio Dab.
 *        DabManager class contains the implementations for the playing functionalities of radio Dab
 *        and it extends ISourceBase class.
 */
public class DabManager implements ISourceBase  {

    /**
     * Constant for keeping the Radio Service package name
     */
    public static final String RADIO_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.radioservice";

    /**
     * Constant for keeping the Radio Service class name
     */
    public static final String RADIO_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.radioservice.RadioService";

    /**
     * Constant of wave change delay timeout 500ms
     */
    private static final int RADIO_INIT_DELAY_TIMEOUT = 500;

    /**
     * Member variable is used to represent the device state information.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the device connection status
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;

    /**
     * Member variable is used for for passing notification to Media Service Manager class.
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Variable to keep object of IServiceConnection
     */
    @Nullable
    private IServiceConnection mServiceConnection;

    /**
     * Variable to store object of IRadioServiceCallback.
     */
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the status of DAB presence callback handled status.
     */
    private int mDabState = Constants.DabPresenceValue.DEFAULT;

    /**
     * Variable to store the status of radio service connected state.
     */
    private boolean mIsRadioServiceConnected = Constants.CONST_FALSE;

    /**
     * Variable to store the status of radio service initialized.
     */
    private boolean mIsRadioServiceInitialized = Constants.CONST_FALSE;

    /**
     * Variable to handle radio source switch handler.
     */
    private Handler mRadioSourceSwitchHandler = new Handler();

    /**
     * Variable to change radio's band handler.
     */
    private Handler mRadioStartHandler = new Handler();

    /**
     * Variable to start play handler.
     */
    private Handler mRadioPlayHandler = new Handler();

    /**
     * Runnable to change radio's wave runnable.
     */
    private Runnable mRadioStartRunnable = new Runnable() {
        public void run() {
            try {
                if (mSourceNotifications != null) {
                    if (mRadioServiceInterface != null) {
                        mRadioServiceInterface.changeWaveBand(RadioConstants.Band.BAND_DAB,
                                AudioModeManager.REASON_SOURCE_CHANGE);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_START_WAVE_CHANGE,
                                "DabManager wave change invoked");
                    } else {
                        mRadioStartHandler.postDelayed(mRadioStartRunnable, RADIO_INIT_DELAY_TIMEOUT);
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "DabManager start mRadioServiceInterface");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DabManager start mSourceNotifications");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("start Exception: ", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_EXCEPTN, e.getMessage());
            }
        }
    };

    /**
     * Runnable to play DAB runnable.
     */
    private Runnable mRadioPlayRunnable = new Runnable() {
        public void run() {
            try {
                if (mSourceNotifications != null) {
                    if (mRadioServiceInterface != null) {
                        mRadioServiceInterface.setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PLAY);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_PLAY, "DabManager play invoked");
                    } else {
                        mRadioPlayHandler.postDelayed(mRadioPlayRunnable, RADIO_INIT_DELAY_TIMEOUT);
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "DabManager play mRadioServiceInterface");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DabManager play mSourceNotifications");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("play Exception: ", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_EXCEPTN, e.getMessage());
            }
        }
    };

    /**
     * @brief Service connection object for radio.
     */
    private ServiceConnection mRadioSyncConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback for radio.
         * @param name    : Name of the component.
         * @param service : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mRadioServiceInterface = IRadioServiceInterface.Stub.asInterface(service);
            TraceLog.log(TAG, "onServiceConnected: Radio Service connection success");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_SRV_CONNECTD);
            try {
                mRadioServiceInterface.addRadioMediaCallback(mRadioMediaCallback);
                mRadioServiceInterface.requestDabPresence();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceConnected", e);
            }
            mIsRadioServiceConnected = true;
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for radio.
         * @param name : Name of the component
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.DEBUG, TAG, "onServiceDisconnected : "
                    + "Radio Service disconnected ");
            mIsRadioServiceConnected = false;
            mIsRadioServiceInitialized = false;
            try {
                if (mRadioServiceInterface != null) {
                    mRadioServiceInterface.removeRadioMediaCallback(mRadioMediaCallback);
                    mRadioServiceInterface = null;
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceDisconnected", e);
            }
        }
    };

    /**
     * Variable to keep the callback instance of IRadioMediaCallback.
     */
    private IRadioMediaCallback mRadioMediaCallback = new IRadioMediaCallback.Stub() {
        /**
         * @brief  Callback from radio to change the band.
         * @param  band : radio band.
         * @throws RemoteException ; remote exception.
         */
        @Override
        public void onRequestBandChange(int band) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "band : " + band);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_REQ_BAND_CNG_BAND, band);
            if (band == RadioConstants.Band.BAND_DAB) {
                MediaServiceManager.getMediaServiceManager().switchSource(Constants.SourceType.DAB);
            } else {
                TraceLog.log(Log.WARN, TAG, "Band change Request not handled" + band);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is to send Dab presence to MediaService.
         * @param hasDabPresence : current dab presence.
         */
        @Override
        public void onDabPresenceChange(boolean hasDabPresence) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(TAG, "hasDabPresence = [" + hasDabPresence + "]"
                    + "mDabState"  + mDabState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_PRESENCE_CHANGE, hasDabPresence);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_PRESENCE_STATUS, mDabState);
            if (mDabState == Constants.DabPresenceValue.DEFAULT
                    || (mDabState == Constants.DabPresenceValue.PRESENT && !hasDabPresence)
                    || (mDabState == Constants.DabPresenceValue.ABSENT && hasDabPresence)) {
                if (hasDabPresence) {
                    mDabState = Constants.DabPresenceValue.PRESENT;
                } else {
                    mDabState = Constants.DabPresenceValue.ABSENT;
                }
                MediaConfigManager.getInstance().setDabPresence(hasDabPresence);
                PersonalAccountManager.getInstance().updateSourcesAndFavoritesBasedOnDabPresence();
            } else {
                TraceLog.log(Log.WARN, TAG, "DAB presence already handled");
            }
            if (mServiceConnection != null && mIsRadioServiceConnected
                    && !mIsRadioServiceInitialized) {
                mIsRadioServiceInitialized = Constants.CONST_TRUE;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_INITIALIZED);
                mServiceConnection.onServiceInitialized(Constants.ServiceType.DAB);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_PRESENCE_CONNECT, mIsRadioServiceConnected);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_PRESENCE_INITIALZ, mIsRadioServiceInitialized);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor of DabManager class which sets the Source Type.
     */
    public DabManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.DAB);
    }

    /**
     * @brief This method is called when a device is connected
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        //deviceAttached API is not supported for DAB.
    }

    /**
     * @brief This method is called when a device is disconnected
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        //deviceDetached API is not supported for DAB.
    }

    /**
     * @brief This method is called to play the Dab source
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_PLAY_EIS_ABNORMAL_STATE);
        } else {
            if (mRadioServiceInterface != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_RADIO_SRV_MNGR, "DAB play");
                mRadioSourceSwitchHandler.post(mRadioPlayRunnable);
            } else {
                mRadioPlayHandler.postDelayed(mRadioPlayRunnable, RADIO_INIT_DELAY_TIMEOUT);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DabManager play mRadioServiceInterface");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to pause the Radio Dab source
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DabManager pause mRadioServiceInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("pause Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_PAUSE_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play next or previous station
     * @param direction : skip direction either backward of forward
     */
    @Override
    public void skip(int direction, int skipCount) {
        //skip API is not supported for DAB.
    }

    /**
     * @brief This method is called to jump to a particular position
     * @param seekTime : position to which the song to be seek
     */
    @Override
    public void jumpToPosition(int seekTime) {
        //jumpToPosition API is not supported for DAB.
    }

    /**
     * @brief Method to get the source's play status
     * @return boolean : returns the play status
     */
    @Override
    public boolean getPlayStatus() {
        //getPlayStatus API is not supported for DAB.
        return false;
    }

    /**
     * @brief Method to get the active device number
     * @return int : Radio Dab id
     */
    @Override
    public int getCurrentSource() {
        return Constants.SourceType.DAB;
    }

    /**
     * @brief This function will be called when service stop
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        mIsRadioServiceConnected = false;
        mIsRadioServiceInitialized = false;
        if (mServiceConnection != null) {
            mServiceConnection.onServiceDeinitialized(Constants.ServiceType.DAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief DabManager class initialisation logic will be handled here
     * @param context           : Context of application
     * @param serviceConnection : IServiceConnection interface.
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mServiceConnection = serviceConnection;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
        if (mRadioServiceInterface == null) {
            bindRadioService(context);
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_RADIO_INSTANCE_ALREADY_PRESENT);
            if (mServiceConnection != null) {
                mServiceConnection.onServiceInitialized(Constants.ServiceType.DAB);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Source start logic will be handled here
     * @param sourceNotifications : interface to notify HMI about service updates.
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mSourceNotifications = sourceNotifications;
        MediaCommonData.getMediaCommonData().setCurrentSource(Constants.SourceType.DAB);
        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_START_EIS_ABNORMAL_STATE);
        } else if (mRadioServiceInterface != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_RADIO_SRV_MNGR, "DAB start");
            mRadioSourceSwitchHandler.post(mRadioStartRunnable);
        } else {
            mRadioStartHandler.postDelayed(mRadioStartRunnable, RADIO_INIT_DELAY_TIMEOUT);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabManager start mRadioServiceInterface");
        }
        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method will be called before switching to other source for
     *        stopping the Radio Dab source
     */
    @Override
    public void stop(int reason) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications = null;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_STOP);
            mRadioSourceSwitchHandler.removeCallbacksAndMessages(null);
            mRadioStartHandler.removeCallbacks(mRadioStartRunnable);
            mRadioPlayHandler.removeCallbacks(mRadioPlayRunnable);
            try {
                if (mRadioServiceInterface != null) {
                    mRadioServiceInterface.changeWaveBand(RadioConstants.Band.NONE, reason);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DabManager stop mRadioServiceInterface");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("stop Exception: ", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_STOP_EXCEPTN, e.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get device availability status.
     * @return int : Availability status
     */
    @Override
    public int getAvailabilityStatus() {
        return Constants.AvailabilityStatus.AVAILABLE;
    }

    /**
     * @brief Method for getting the device connection status
     * @return int : Returns the device connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        return mConnectionStatus;
    }

    /**
     * @brief Method for getting album art
     * @return String : path to album art file
     */
    @Override
    public String getCurrentAlbumArt() {
        return null;
    }

    /**
     * @brief Method to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        return null;
    }

    /**
     * @brief Function to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        return mSourceStateInfo;
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Current indexing status object
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        return null;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() {
        //getErrorStatus API is not implemented for DAB.
        return Constants.ErrorStatus.NO_ERROR;
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        //getShuffleStatus API is not implemented for DAB.
        return 0;
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        //setShuffleStatus API is not implemented for DAB.
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() {
        //getRepeatStatus API is not implemented for DAB.
        return 0;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        //getDeviceName API is not supported for DAB.
        return null;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        //setRepeatStatus API is not implemented for DAB.
    }

    /**
     * @brief Function that provides seek info
     * @param seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        //seek API is not implemented for DAB.
    }

    /**
     * @brief This function is to show EIS State Change
     * @param eisState : EIS State
     */
    @Override
    public void onEisStateChange(EISState eisState) {
        TraceLog.log(Log.INFO, TAG, "EIS State : " + eisState);
        if (eisState != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_EIS_STATE_CHANGE, eisState.name());
            if (eisState == EISState.Abnormal) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                }
            }
        }
    }

    /**
     * @brief Function to get ISourceBrowse interface
     * @return ISourceBrowse : Instance of ISourceBrowse
     */
    @Nullable
    @Override
    public ISourceBrowse getSourceBrowse() {
        // This function is for browse so return null
        return null;
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        //updateElapsedTimeToDb API is not implemented for DAB.
        TraceLog.exitLog();
        return INVALID_VALUE;
    }

    /**
     * @brief This method will get invoked when service need to force stopped in cases like IGN_OFF.
     */
    @Override
    public void forceStopService() {
        TraceLog.entryLog();
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume action from AMM
     */
    @Override
    public void resume() {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setAudioState(RadioConstants.AudioState.AUDIO_STATUS_RESUME);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DabManager resume mRadioServiceInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("resume Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_RESUME_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function will be called for sending mute status for Radio sources
     * @param muteState : mute state
     */
    @Override
    public void radioMute(int muteState) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DabManager radioMute mRadioServiceInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("radioMute Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_PAUSE_EXCEPTN, "radioMute " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind Radio service.
     * @param context : context object.
     */
    private void bindRadioService(Context context) {
        TraceLog.entryLog();
        //Intent is created and then bind to the Radio service.
        Intent intentRadio = new Intent(RADIO_SERVICE_PACKAGE_NAME);
        intentRadio.setClassName(RADIO_SERVICE_PACKAGE_NAME, RADIO_SERVICE_CLASS_NAME);
        context.bindService(intentRadio, mRadioSyncConnection, Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }
}
