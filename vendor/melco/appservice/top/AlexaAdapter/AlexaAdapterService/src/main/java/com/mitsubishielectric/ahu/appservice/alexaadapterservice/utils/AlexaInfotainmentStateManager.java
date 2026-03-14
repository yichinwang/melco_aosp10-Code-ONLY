/**
 * @file       AlexaInfotainmentStateManager.java
 * AlexaInfotainmentStateManager class interacts with InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

/**
 * Alexa config manager is common interface for communicating with infotainement state manager
 */
public class AlexaInfotainmentStateManager {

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
     * Singleton instance of AlexaInfotainmentStateManager
     */
    private static AlexaInfotainmentStateManager sInstance;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IAlexaInfotainmentStateListener.
     */
    private InfotainmentStateListener mAlexaInfotainmentStateListener;

    /**
     * Variable to store object of display state.
     */
    private ERearCameraDisplayState mDisplayState = ERearCameraDisplayState.UNKNOWN;

    /**
     * Variable to store object of audio mode changes callback listener.
     */
    private final IAudioModeChangeListener mAudioModeChangeListener = new IAudioModeChangeListener.Stub() {
        /**
         * Audio mode changes callback
         * @param eAudioMode : audio mode
         */
        @Override
        public void onAudioModeChange(EAudioMode eAudioMode) {
            mAlexaInfotainmentStateListener.onAudioModeChange(eAudioMode);
        }
    };

    /**
     * Variable to store object of system state change callback listener.
     */
    private final ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        /**
         * System state change callback
         * @param eSystemState : system state
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            mAlexaInfotainmentStateListener.onSystemStateChange(eSystemState);
        }
    };

    /**
     * Variable to store object of EIS state change callback listener.
     */
    private final ISStateChangeListener mStateChangeListener = new ISStateChangeListener.Stub() {
        @Override
        public void onISStateChange(EISState eisState) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_IS_STATE_CHNG_LISTNR, eisState.name());
            mAlexaInfotainmentStateListener.onEisStateChange(eisState);
        }
    };

    /**
     * Variable to store object of Rear camera change listener.
     */
    private final IRearCameraDisplayStateListener mIRearCameraStateListener
            = new IRearCameraDisplayStateListener.Stub() {
                @Override
                public void onRearCameraDisplayStateChanged(ERearCameraDisplayState displayState) {
                    mDisplayState = displayState;
                    mAlexaInfotainmentStateListener.onRearCameraDisplayStateChanged(displayState);
                }
            };

    /**
     * Member variable for the instance of ISM service connection.
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * This method is called when the the infotainment state service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD);
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            try {
                mInfotainmentStateManagerService.subscribeAudioMode(mAudioModeChangeListener);
                mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                mInfotainmentStateManagerService.subscribeSMState(mStateChangeListener);
                mInfotainmentStateManagerService.subscribeRearCameraDisplayState(mIRearCameraStateListener);
                mDisplayState = mInfotainmentStateManagerService.getRearCameraDisplayState();
            } catch (RemoteException exception) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_ON_SRV_CONNECTD_EXCEPTN,
                        exception.getMessage());
            }
            if (mAlexaInfotainmentStateListener != null) {
                mAlexaInfotainmentStateListener.notifyServiceConnected();
            }
        }

        /**
         * This method is called when the ISM service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            unBindService();
            mInfotainmentStateManagerService = null;
        }

        /**
         * Method to unbind ISM service.
         */
        private void unBindService() {
            mContext.unbindService(mServiceConnection);
        }
    };

    /**
     * MediaInfotainmentStateManager constructor
     */
    private AlexaInfotainmentStateManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * To get the instance of MediaInfotainmentStateManager
     * @return MediaInfotainmentStateManager : MediaInfotainmentStateManager instance
     */
    public static synchronized AlexaInfotainmentStateManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaInfotainmentStateManager();
        }
        return sInstance;
    }

    /**
     * Class initialisation logic will be handled here.
     * @param context : application context
     * @param infotainmentStateListener : Infotainment service callback listener
     */
    public void init(Context context, InfotainmentStateListener infotainmentStateListener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_ISM_SRV_INIT);
        mAlexaInfotainmentStateListener = infotainmentStateListener;
        mContext = context;
        if (mInfotainmentStateManagerService == null) {
            bindService();
        } else {
            if (mAlexaInfotainmentStateListener != null) {
                mAlexaInfotainmentStateListener.notifyServiceConnected();
            }
        }
    }

    /**
     * Method to get the current display state.
     * @return display state.
     */
    public ERearCameraDisplayState getDisplayState() {
        if (mInfotainmentStateManagerService != null) {
            try {
                mDisplayState = mInfotainmentStateManagerService.getRearCameraDisplayState();
            } catch (RemoteException remoteException) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_IS_STATE_CHNG_LISTNR,
                        "remoteException : " + remoteException);
            }
        }
        return mDisplayState;
    }

    /**
     * Method for binding ISM service.
     */
    private void bindService() {
        Intent intentIsmService = new Intent(ISM_PACKAGE_NAME);
        intentIsmService.setClassName(ISM_PACKAGE_NAME, ISM_CLASS_NAME);
        if (mContext.bindService(intentIsmService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS);

        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED);
        }
    }

    /**
     * Listener interface to be implemented for Infotainment state callbacks
     */
    public interface InfotainmentStateListener {
        /**
         * Function which will be invoked when service is connected
         */
        void notifyServiceConnected();

        /**
         * Function to notify audio mode change
         * @param eAudioMode : audio mode
         */
        void onAudioModeChange(EAudioMode eAudioMode);

        /**
         * Function to notify system state
         * @param eSystemState : system state
         */
        void onSystemStateChange(ESystemState eSystemState);

        /**
         * Function to notify IS State Change
         * @param eisState : EIS state
         */
        void onEisStateChange(EISState eisState);

        /**
         * Function to notify camera state.
         */
        void onRearCameraDisplayStateChanged(ERearCameraDisplayState cameraDisplayState);
    }
}
