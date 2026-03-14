/**
 * @file        SiriusxmManager.java
 * @brief       This class is responsible for managing Siriusxm tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.siriusxm;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for Siriusxm.
 *        SiriusxmManager class contains the implementations for playing functionalities of Siriusxm
 *        and it extends ISourceBase class.
 */
public class SiriusxmManager implements ISourceBase  {

    /**
     * Member variable is used to represent the device state information.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the device connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;

    /**
     * Member variable is used for for passing notification to Media Service Manager class.
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep object of IServiceConnection
     */
    @Nullable
    private IServiceConnection mServiceConnection;

    /**
     * Variable to store object of ISiriusxmServiceInterface.
     */
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;

    /**
     * @brief Service connection object for siriusxm.
     */
    private ServiceConnection mSiriusxmSyncConnection = new ServiceConnection() {
        /**
         * @brief Service connected callback for radio.
         * @param name : name of the component.
         * @param service : service object.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
            TraceLog.log(TAG, "onServiceConnected: Siriusxm Service connection success ");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_SRV_CONN_SUCCESS);
            if (mServiceConnection != null) {
                mServiceConnection.onServiceInitialized(Constants.ServiceType.SIRIUSXM);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for radio.
         * @param name : name of the component
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.DEBUG, TAG, "onServiceDisconnected : "
                    + "Siriusxm Service disconnected ");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_SRV_DISCONN);
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface = null;
            }
        }
    };

    /**
     * @brief Constructor of SiriusxmManager class which sets the Source Type.
     */
    public SiriusxmManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.SIRIUS_XM);
    }

    /**
     * @brief Method for getting the device connection status.
     * @return int : returns the device connection status.
     */
    @Override
    public int getConnectionStatus(Context context) {
        return mConnectionStatus;
    }

    /**
     * @brief Method for getting album art.
     * @return String : path to album art file.
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SiriusxmManager getCurrentTrackInfo not implemented");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get current source state info.
     * @return SourceStateInfo : Current source state info.
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        return mSourceStateInfo;
    }

    /**
     * @brief SiriusxmManagerManager class initialisation logic will be handled here.
     *        {@link MediaServiceManager} class
     * @param context : Context of application
     * @param serviceConnection : IServiceConnection interface.
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();

        mServiceConnection = serviceConnection;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
        if (mSiriusxmServiceInterface == null) {
            bindSiriusxmService(context);
        } else {
            if (mServiceConnection != null) {
                mServiceConnection.onServiceInitialized(Constants.ServiceType.SIRIUSXM);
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
        MediaCommonData.getMediaCommonData().setCurrentSource(Constants.SourceType.SIRIUS_XM);
        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        try {
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
                TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_START_EIS_ABNORMAL_STATE);
            } else if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.changeSource(Constants.SourceType.SIRIUS_XM);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmManager start mSiriusxmServiceInterface");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("start Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_START_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to show EIS State Change
     * @param state : EIS State
     */
    @Override
    public void onEisStateChange(EISState state) {
        TraceLog.log(Log.INFO, TAG, "EIS State : " + state);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SIRIUSXM_MGR_EIS_STATE_CHANGE, state.name());
        if (state == EISState.Abnormal) {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            }
        }
    }

    /**
     * @brief Method will be called before switching to other source for
     *        stopping the siriusxm source.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications = null;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_STOP);
            try {
                if (mSiriusxmServiceInterface != null) {
                    mSiriusxmServiceInterface.changeSource(Constants.SourceType.NONE);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "SiriusxmManager stop mSiriusxmServiceInterface");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("stop Exception: ", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get device availability status.
     * @return int : availability status.
     */
    @Override
    public int getAvailabilityStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.AvailabilityStatus.AVAILABLE;
    }

    /**
     * @brief This method is called when a device is connected.
     * @param serialNumber : Serial number of device.
     */
    @Override
    public void deviceAttached(String serialNumber) {
        // This function is only for wired sources
    }

    /**
     * @brief This method is called when a device is disconnected.
     * @param serialNumber : Serial number of device.
     */
    @Override
    public void deviceDetached(String serialNumber) {
        // This function is only for wired sources
    }

    /**
     * @brief Function to get current error status.
     * @return int : Current current error status.
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.ErrorStatus.NO_ERROR;
    }

    /**
     * @brief Function to get current indexing status.
     * @return MediaIndexingStatus : Current indexing status object.
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SiriusxmManager getIndexingStatus not implemented");
        //getIndexingStatus API is not implemented for AM.
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get ISourceBrowse interface
     * @return ISourceBrowse : Instance of ISourceBrowse
     */
    @Nullable
    @Override
    public ISourceBrowse getSourceBrowse() {
        TraceLog.entryLog();
        // This function is for browse so return null
        TraceLog.log(Log.INFO, TAG, "SiriusxmManager getSourceBrowse not implemented");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     * @return int : elapsed time
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        //updateElapsedTimeToDb API is not implemented for AM.
        TraceLog.exitLog();
        return INVALID_VALUE;
    }

    /**
     * @brief Function to get shuffle status.
     * @return int : shuffle status.
     */
    @Override
    public int getShuffleStatus() {
        return 0;
    }

    /**
     * @brief Function to set shuffle status.
     * @param shuffleStatus : Shuffle status.
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        // Siriusxm source doesn't support shuffle functionality
    }

    /**
     * @brief Function to get repeat status.
     * @return int : Repeat status.
     */
    @Override
    public int getRepeatStatus() {
        return 0;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        //getDeviceName API is not implemented for AM.
        return null;
    }

    /**
     * @brief Function to set repeat status.
     * @param repeatStatus : Repeat status.
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        // Siriusxm source doesn't support repeat functionality
    }

    /**
     * @brief Function that provides seek info.
     * @param seekInfo : the seek info.
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        //seek API is not implemented for AM.
    }

    /**
     * @brief This method is called to play the Siriusxm source.
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        try {
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
                TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_START_EIS_ABNORMAL_STATE);
                return;
            }
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PLAY);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmManager play mSiriusxmServiceInterface");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("play Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_PLAY_EXCEPTN, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to pause the siriusxm source.
     */
    @Override
    public void pause() {
        TraceLog.entryLog();

        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PAUSE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmManager pause mSiriusxmServiceInterface");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("pause Exception: ", e);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SXM_MGR_PAUSE_EXCEPTN, e.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play next or previous song.
     * @param direction : skip direction either backward of forward.
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        //skip API is not implemented for AM.
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to jump to a particular position.
     * @param seekTime : position to which the song to be seek.
     */
    @Override
    public void jumpToPosition(int seekTime) {
        // Siriusxm source doesn't support seek functionality
    }

    /**
     * @brief Method to get the source's play status.
     * @return boolean : returns the play status.
     */
    @Override
    public boolean getPlayStatus() {
        return true;
    }

    /**
     * @brief Method to get the active device number
     * @return int : Siriusxm id.
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        //getCurrentSource API is not implemented for AM.
        TraceLog.exitLog();
        return Constants.SourceType.SIRIUS_XM;
    }

    /**
     * @brief This function will be called when service stop
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        if (mServiceConnection != null) {
            mServiceConnection.onServiceDeinitialized(Constants.ServiceType.SIRIUSXM);
        }
        TraceLog.exitLog();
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
        //resume API is not implemented for AM.
    }

    /**
     * @brief Method to bind media service.
     * @param context : context object.
     */
    private void bindSiriusxmService(Context context) {
        TraceLog.entryLog();
        // Intent is created and then bind to the Siriusxm service.
        Intent intentSiriusxm = new Intent(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME);
        intentSiriusxm.setClassName(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME,
                SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
        context.bindService(intentSiriusxm, mSiriusxmSyncConnection, Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }
}