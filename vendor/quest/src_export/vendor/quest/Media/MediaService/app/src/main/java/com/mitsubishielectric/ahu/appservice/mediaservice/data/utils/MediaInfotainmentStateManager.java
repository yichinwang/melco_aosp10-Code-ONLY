/**
 * @file       MediaInfotainmentStateManager.java
 * @brief      MediaInfotainmentStateManager class interacts with InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Media config manager is common interface for communicating with infotainement state manager
 */
public class MediaInfotainmentStateManager {

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Singleton instance of MediaInfotainmentStateManager
     */
    private static MediaInfotainmentStateManager sInstance;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IMediaInfotainmentStateListener.
     */
    private IMediaInfotainmentStateListener mMediaInfotainmentStateListener;

    /**
     * Variable to store object of audio mode changes callback listener.
     */
    private IAudioModeChangeListener mAudioModeChangeListener = new IAudioModeChangeListener.Stub() {
        /**
         * @brief Audio mode changes callback
         * @param eAudioMode : audio mode
         * @throws RemoteException : remote exception
         */
        @Override
        public void onAudioModeChange(EAudioMode eAudioMode) throws RemoteException {
            TraceLog.entryLog();
            mMediaInfotainmentStateListener.onAudioModeChange(eAudioMode);
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to store object of system state change callback listener.
     */
    private ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        /**
         * @brief System state change callback
         * @param eSystemState : system state
         * @throws RemoteException : remote exception
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            TraceLog.entryLog();
            mMediaInfotainmentStateListener.onSystemStateChange(eSystemState);
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to store object of EIS state change callback listener.
     */
    private ISStateChangeListener mStateChangeListener = new ISStateChangeListener.Stub() {
        @Override
        public void onISStateChange(EISState eisState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "EIS State : " + eisState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_IS_STATE_CHNG_LISTNR, eisState.name());
            mMediaInfotainmentStateListener.onEisStateChange(eisState);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of ISM service connection.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the infotainment state service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, TAG, "ISM service connected");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD);
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            try {
                mInfotainmentStateManagerService.subscribeAudioMode(mAudioModeChangeListener);
                mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                mInfotainmentStateManagerService.subscribeSMState(mStateChangeListener);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("onServiceConnected : ", exception);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_ON_SRV_CONNECTD_EXCEPTN,
                        exception.getMessage());
            }
            if (mMediaInfotainmentStateListener != null) {
                mMediaInfotainmentStateListener.notifyServiceConnected();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the ISM service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.DEBUG, TAG, "Infotainment state service disconnected");
            unBindService();
            mInfotainmentStateManagerService = null;
        }
    };

    /**
     * @brief MediaInfotainmentStateManager constructor
     */
    private MediaInfotainmentStateManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of MediaInfotainmentStateManager
     * @return MediaInfotainmentStateManager : MediaInfotainmentStateManager instance
     */
    public static synchronized MediaInfotainmentStateManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaInfotainmentStateManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : application context
     * @param mediaInfotainmentStateListener : Infotainment service callback listener
     */
    public void init(Context context, IMediaInfotainmentStateListener mediaInfotainmentStateListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "ISM service binding init");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_INIT);
        mMediaInfotainmentStateListener = mediaInfotainmentStateListener;
        mContext = context;
        if (mInfotainmentStateManagerService == null) {
            bindService();
        } else {
            if (mMediaInfotainmentStateListener != null) {
                mMediaInfotainmentStateListener.notifyServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding ISM service.
     */
    private void bindService() {
        TraceLog.entryLog();
        Intent intentIsmService = new Intent(ISM_PACKAGE_NAME);
        intentIsmService.setClassName(ISM_PACKAGE_NAME, ISM_CLASS_NAME);
        if (mContext.bindService(intentIsmService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "ISM service binding success");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS);

        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind ISM service.
     */
    private void unBindService() {
        TraceLog.entryLog();
        mContext.unbindService(mServiceConnection);
        TraceLog.exitLog();
    }

    /**
     * Listener interface to be implemented for Infotainment state callbacks
     */
    public interface IMediaInfotainmentStateListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();

        /**
         * @brief Function to notify audio mode change
         * @param eAudioMode : audio mode
         */
        void onAudioModeChange(EAudioMode eAudioMode);

        /**
         * @brief Function to notify system state
         * @param eSystemState : system state
         */
        void onSystemStateChange(ESystemState eSystemState);

        /**
         * @brief Function to notify IS State Change
         * @param eisState : EIS state
         */
        void onEisStateChange(EISState eisState);
    }
}
