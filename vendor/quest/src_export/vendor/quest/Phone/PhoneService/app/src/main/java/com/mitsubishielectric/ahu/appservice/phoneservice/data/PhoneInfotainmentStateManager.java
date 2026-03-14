/**
 * @file        PhoneInfotainmentStateManager.java
 * @brief       Manager class to bind with InfotainmentStateManagerService and handle power mode functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Manager class to bind with InfotainmentStateManagerService and handle power mode functionality
 */
public class PhoneInfotainmentStateManager {

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_PHONEINFOTAINMENT_CONSTRUCTOR = "PhoneInfotainmentStateManager constructor";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_PHONEINFOTAINMENT_BINDING_SUCESSS = "PhoneInfotainmentStateManager binding success";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_SERVICE_CONNECTION_NULL = "mServiceConnection == null or mContext == null";

    /**
     * Constant String for Trcelog.
     */
    private static final String LOG_INFOTAINMENT_CALL_STATE_NULL =
            "mInfotainmentStateManagerService == null phoneCallState == null";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_INFOTAINMENT_DISPLAYSTATE_NULL =
            "mInfotainmentStateManagerService == null phoneDisplayState == null";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_INFOTAINMENT_POWERSTATE_NULL =
            "mInfotainmentStateManagerService == null powerOffState == null";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_PH_UNSUBSCRIBE_AVAILABILITY =
            "PhoneInfotainmentStateManager - unSubscribeToAvailabilityChangeListener";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_INFOTAINMENT_AVAILABILITY_CHANGE =
            " - mInfotainmentStateManagerService or availabilityChangeListener null";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_UNSUBSCRIBE_AUDIO_MODE_CHANGE =
            "PhoneInfotainmentStateManager - unSubscribeToAudioModeChangeListener";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_SERVICE_NULL = "service == null";

    /**
     * Constant String for RemoteException.
     */
    private static final String LOG_REMOTE_EXCEPTION = "RemoteException has occurred";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_STATE_MANAGER_NULL = "mInfotainmentStateManagerService is null or";

    /**
     * Singleton instance of PhoneInfotainmentStateManager
     */
    private static PhoneInfotainmentStateManager sInstance = null;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of ESystemState to keep current state of System
     */
    ESystemState mSystemState = ESystemState.UNKNOWN;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Instance of PhoneServiceUtilities
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Instance of SystemPowerOffStateListener
     */
    private SystemPowerOffStateListener mSystemPowerOffStateListener;

    /**
     * Instance of PhoneInfotainmentServiceConnection
     */
    private PhoneInfotainmentServiceConnection mServiceConnection;

    /**
     * Instance of PhoneInfotainmentServiceConnection
     */
    private SystemStateListener mSystemStateListener;

    /**
     * Instance of AvailabilityChangeListener
     */
    private AvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Contains the screen on status
     */
    private boolean mIsScreenOn = true;

    /**
     * Contains the audio state
     */
    private boolean mIsAudioModeEnabled = false;

    /**
     * Instance of IAudioStateListener
     */
    private IAudioStateListener mAudioStateListener;

    /**
     * Instance of AudioModeChangeListener
     */
    private AudioModeChangeListener mAudioModeChangeListener;

    /**
     * Instance to keep last updated state of call
     */
    private EPhoneCallState mLastUpdatedPhoneCallState = EPhoneCallState.UNKNOWN;

    /**
     * Instance to keep last updated state of phone display
     */
    private EPhoneDisplayState mLastUpdatedPhoneDisplayState = EPhoneDisplayState.UNKNOWN;

    /**
     * Variable to keep state of screen during call
     */
    private boolean mScreenOffAfterCallEnd = false;

    /**
     * Instance of PhoneServiceManager
     */
    private IPhoneServiceManager mPhoneServiceManager;

    /**
     * Variable to store exception Message.
     */
    private String mExceptionMessage;

    /**
     * @brief Constructor method of PhoneInfotainmentStateManager
     * @param context : Instance of Context
     */
    private PhoneInfotainmentStateManager(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_PHONEINFOTAINMENT_CONSTRUCTOR);
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_GET_INSTANCE,
                LOG_PHONEINFOTAINMENT_CONSTRUCTOR,
                LOG_PHONEINFOTAINMENT_CONSTRUCTOR);
        if (context != null) {
            mContext = context;
            mSystemPowerOffStateListener = new SystemPowerOffStateListener();
            mPhoneServiceUtilities = new PhoneServiceUtilities(context);
            mSystemStateListener = new SystemStateListener();
            mAvailabilityChangeListener = new AvailabilityChangeListener();
            mAudioModeChangeListener = new AudioModeChangeListener();
            bindInfotainmentService();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PhoneInfotainmentStateManager"
                    + " constructor context == null");
            sLogerInstance.warn(PhoneServiceLogIds.PISM_CONSTRUCTOR_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of PhoneInfotainmentStateManager
     * @param context : Instance of context
     * @return singleton instance of PhoneInfotainmentStateManager
     */
    public static synchronized PhoneInfotainmentStateManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PhoneInfotainmentStateManager(context);
        }
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_GET_INSTANCE,
                "PhoneInfotainmentStateManager getInstance");
        return sInstance;
    }

    /**
     * @brief Listener for audio change notifications from ISM
     */
    public void setListener(IAudioStateListener audioStateListener) {
        mAudioStateListener = audioStateListener;
    }

    /**
     * @brief Method to bind phone service with ISM
     */
    private void bindInfotainmentService() {
        TraceLog.entryLog();
        mServiceConnection = new PhoneInfotainmentServiceConnection();
        Intent intent = new Intent(PhoneServiceConstants.ISM_PACKAGE_NAME);
        intent.setClassName(PhoneServiceConstants.ISM_PACKAGE_NAME, PhoneServiceConstants.ISM_SERVICE_NAME);
        if (mContext != null) {
            if (mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        LOG_PHONEINFOTAINMENT_BINDING_SUCESSS);
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_ISM_BIND_SERVICE_SUCCESS,
                        LOG_PHONEINFOTAINMENT_BINDING_SUCESSS,
                        LOG_PHONEINFOTAINMENT_BINDING_SUCESSS);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PhoneInfotainmentStateManager binding failed");
                sLogerInstance.info(PhoneServiceLogIds.PS_ISM_BIND_SERVICE_FAILED);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PhoneInfotainmentStateManager bindInfotainmentService - context == null");
            sLogerInstance.warn(PhoneServiceLogIds.PISM_BIS_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set phone call state to ISM
     * @param phoneCallState : Phone Call state
     */
    public void setPhoneCallStateToIsm(EPhoneCallState phoneCallState, boolean isCallStatusTerminated) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && phoneCallState != null && !isCallStatusTerminated) {
            try {
                // update phone call status to ISM only if there is real change in status.
                // avoid duplicate status updates
                if (phoneCallState != mLastUpdatedPhoneCallState) {
                    mInfotainmentStateManagerService.phoneCallStateChanged(phoneCallState);
                    mLastUpdatedPhoneCallState = phoneCallState;
                    boolean currentScreenStatus = getCurrentScreenStatus();
                    if (!isAnyProjectionActive()) {
                        if (phoneCallState == EPhoneCallState.ACTIVE && !currentScreenStatus) {
                            // check the screenoff state when new call is received and turn screen ON
                            // if the screen is already OFF
                            mScreenOffAfterCallEnd = true;
                            mInfotainmentStateManagerService.setDeviceMirroringRunning(true);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mScreenOffAfterCallEnd = "
                                    + mScreenOffAfterCallEnd);
                            sLogerInstance.info(PhoneServiceLogIds
                                    .PS_ISM_CALL_STATUS_TURNING_SCREEN_ON, mScreenOffAfterCallEnd);
                        } else if (phoneCallState == EPhoneCallState.NOT_ACTIVE
                                && mScreenOffAfterCallEnd) {
                            // when the call ends, turn the screen OFF
                            mInfotainmentStateManagerService.setDeviceMirroringRunning(false);
                            mScreenOffAfterCallEnd = false;
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mScreenOffAfterCallEnd = "
                                    + mScreenOffAfterCallEnd);
                            sLogerInstance.info(PhoneServiceLogIds
                                    .PS_ISM_CALL_STATUS_TURNING_SCREEN_OFF, mScreenOffAfterCallEnd);
                        } else {
                            //Do nothing.
                        }
                    } else {
                        // setDeviceMirroringRunning is not required when projection is active
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                " projection is active");
                        sLogerInstance.info(PhoneServiceLogIds
                                .PS_ISM_CALL_STATUS_PROJECTION_ACTIVE);
                    }

                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneCallStateToIsm : "
                            + phoneCallState.toString());
                    sLogerInstance.info(PhoneServiceLogIds
                            .PS_ISM_CALL_STATUS_UPDATED_TO_ISM, phoneCallState.toString());
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "already updated same call status : " + phoneCallState);
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PS_ISM_CALL_STATUS_ALREADY_UPDATED);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_ISM_REMOTE_EXCEPTION, "setPhoneCallStateToIsm: " + exception);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "setPhoneCallStateToIsm "
                    + LOG_INFOTAINMENT_CALL_STATE_NULL);
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_SPCSTI_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PHN_CALL_STATE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether any active projection is available
     * @return boolean : status of projection
     */
    private boolean isAnyProjectionActive() {
        TraceLog.entryLog();
        boolean projectionStatus = false;
        if (mPhoneServiceManager != null) {
            if (mPhoneServiceManager.isAnyProjectionActive()) {
                projectionStatus = true;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mPhoneServiceManager is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_IS_ANY_PROJECTION_ACTIVE_PSM_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds
                .PS_ISM_IS_ANY_PROJECTION_ACTIVE, projectionStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "projectionStatus " + projectionStatus);
        TraceLog.exitLog();
        return projectionStatus;
    }

    /**
     * @brief Method to set phone display state to ISM
     * @param phoneDisplayState : Phone display state
     */
    public void setPhoneDisplayStateToIsm(EPhoneDisplayState phoneDisplayState) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && phoneDisplayState != null) {
            try {
                if (!isAnyProjectionActive()) {
                    // update phone display status to ISM only if there is real change in status.
                    // avoid duplicate status updates
                    if (phoneDisplayState != mLastUpdatedPhoneDisplayState) {
                        mInfotainmentStateManagerService.phoneDisplayStateChanged(phoneDisplayState);
                        mLastUpdatedPhoneDisplayState = phoneDisplayState;

                        if (phoneDisplayState == EPhoneDisplayState.HIDE) {
                            // CACAQ-5897 - ScreenOff during call
                            // when user switch from phone hmi, the HU screen should be kept ON
                            mScreenOffAfterCallEnd = false;
                        }

                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneDisplayStateToIsm : "
                                + phoneDisplayState.toString());
                        sLogerInstance.info(PhoneServiceLogIds
                                .PS_ISM_PHONE_DISPLAY_STATUS_UPDATED_TO_ISM, phoneDisplayState.toString());
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "display status already updated : " + phoneDisplayState);
                        sLogerInstance.info(PhoneServiceLogIds
                                .PS_ISM_PHN_DISPLAY_STATUS_ALREADY_UPDATED);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "setPhoneDisplayStateToIsm >> Projection Active ");
                    sLogerInstance.info(PhoneServiceLogIds.PS_ISM_PHN_DPLY_PRJTN_ACTIVE);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_ISM_REMOTE_EXCEPTION, "setPhDispStateToIsm: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "setPhoneDisplayStateToIsm "
                    + LOG_INFOTAINMENT_DISPLAYSTATE_NULL);
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_SPDSTI_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PHN_DSPLY_STATE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set system power off state to ISM
     * @param powerOffState : Power off sate
     */
    public void setSystemPowerOffStateChange(EPowerOffState powerOffState) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && powerOffState != null) {
            try {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setSystemPowerOffStateChange : "
                        + powerOffState.toString());
                mInfotainmentStateManagerService.systemPowerOffStateChanged(powerOffState);
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_POWER_OFF_STATUS_UPDATED_TO_ISM, powerOffState.toString());
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_ISM_REMOTE_EXCEPTION, "setSystPwrOffStateChng: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "setSystemPowerOffStateChange "
                    + LOG_INFOTAINMENT_POWERSTATE_NULL);
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_SSPOSC_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PWR_OFF_STATE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe for power off state events from ISM
     * @param iSystemPowerOffStateListener : System power off state listener
     */
    public void subscribeToSystemPowerOffState(ISystemPowerOffStateListener iSystemPowerOffStateListener) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && iSystemPowerOffStateListener != null) {
            try {
                mInfotainmentStateManagerService.subscribeSystemPowerOffState(iSystemPowerOffStateListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribed to SystemPowerOffState");
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_SUBSCRIBED_TO_POWER_OFF_STATE_LISTENER);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_ISM_REMOTE_EXCEPTION, "subToSysPwrOffState: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mInfotainmentStateManagerService == null or "
                    + "iSystemPowerOffStateListener == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_STSPOS_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_ISYSTM_PWR_OFF_STATE_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe for power off state events from ISM
     * @param systemPowerOffStateListener : System power off state listener
     */
    public void unSubscribeToSystemPowerOffState(ISystemPowerOffStateListener systemPowerOffStateListener) {
        if (mInfotainmentStateManagerService != null && systemPowerOffStateListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSystemPowerOffState(systemPowerOffStateListener);
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_UNSUBSCRIBED_FROM_POWER_OFF_STATE_LISTENER);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_REMOTE_EXCEPTION,
                        "unsubToSysPwrOffState: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PhoneInfotainmentStateManager - "
                    + "unSubscribeToSystemPowerOffState - mInfotainmentStateManagerService == null or "
                    + "systemPowerOffStateListener == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_USTSPOS_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_PWR_OFF_STATE_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to subscribe for system state events from ISM
     * @param systemStateListener : System State listener
     */
    public void subscribeToSystemStateListener(ISystemStateListener systemStateListener) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && systemStateListener != null) {
            try {
                mInfotainmentStateManagerService.subscribeSystemState(systemStateListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribed to systemStateListener");
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_SUBSCRIBED_TO_SYSTEM_STATE_LISTENER);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_ISM_REMOTE_EXCEPTION, "subToSysStateLstnr: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mInfotainmentStateManagerService == null "
                    + "or systemStateListener == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_STSSL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_STATE_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe for System state events from ISM
     * @param systemStateListener : System state listener
     */
    public void unSubscribeToSystemStateListener(ISystemStateListener systemStateListener) {
        if (mInfotainmentStateManagerService != null && systemStateListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSystemState(systemStateListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "UnSubscribed from systemStateListener");
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_ISM_UNSUBSCRIBED_FROM_SYSTEM_STATE_LISTENER);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_REMOTE_EXCEPTION,
                        "unsubToSysStateLstnr: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PhoneInfotainmentStateManager - "
                    + "unSubscribeToSystemStateListener - mInfotainmentStateManagerService == null , "
                    + " or systemStateListener == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_USTSSL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_STATE_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to get the current system state
     * @return Current state of system
     */
    public ESystemState getCurrentSystemState() {
        if (mSystemState != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getCurrentSystemState mSystemState : "
                    + mSystemState.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_ISM_GETCURRENTSYSTEMSTATE, mSystemState.toString());
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mSystemState is null");
        }
        return mSystemState;
    }

    /**
     * @brief Method to get the current screen status
     * @return Current screen status of system
     */
    public boolean getCurrentScreenStatus() {
        return mIsScreenOn;
    }

    /**
     * @brief Method to get the audio mode status
     * @return Current audio availability status of system
     */
    public boolean isAudioModeEnabled() {
        sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_IS_ENABLED, mIsAudioModeEnabled);
        return mIsAudioModeEnabled;
    }

    /**
     * @brief Listener for audio change notifications from ISM
     */
    public void setAudioStateListener(IAudioStateListener audioStateListener) {
        mAudioStateListener = audioStateListener;
    }

    /**
     * @brief Method to set phone service manager instance
     */
    public void setPhoneServiceManager(IPhoneServiceManager phoneServiceManager) {
        mPhoneServiceManager = phoneServiceManager;
    }

    /**
     * @brief Method to subscribe for audio change listener ISM
     * @param audioModeChangeListener : System audio change listener
     */
    public void subscribeToAudioModeChangeListener(IAudioModeChangeListener audioModeChangeListener) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && audioModeChangeListener != null) {
            try {
                mInfotainmentStateManagerService.subscribeAudioMode(audioModeChangeListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribed to audioChangeState");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_SUB_AVAILABILITY_REMOTE_EXCEPTION,
                        "subToaudioChgState: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    LOG_STATE_MANAGER_NULL
                            + " audioChangeState is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_STAMCL_MINFTMNT_STATE_MNGR_SRVC_OR_AUDIO_MODE_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param audioModeChangeListener : System availability change listener
     * @brief Method to unsubscribe for availability change listener from ISM
     */
    public void unSubscribeToAudioModeChangeListener(IAudioModeChangeListener audioModeChangeListener) {
        if (mInfotainmentStateManagerService != null && audioModeChangeListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeAudioMode(audioModeChangeListener);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_UNSUB_AVAILABILITY_REMOTE_EXCEPTION,
                        "audioChngLstnr : " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    LOG_UNSUBSCRIBE_AUDIO_MODE_CHANGE
                            + " - unSubscribeToAudioModeChangeListener or availabilityChangeListener null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_USTAMCL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_AUDIO_MODE_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to get audio mode from ISM
     * @return True if audio mode is true otherwise false
     */
    public boolean getAudioMode() {
        if (mInfotainmentStateManagerService != null) {
            if (isAudioModeEnabled()) {
                mIsAudioModeEnabled = true;
            } else {
                try {
                    EAudioMode audioMode = mInfotainmentStateManagerService.getAudioMode();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EAudioMode audioMode: "
                            + audioMode.toString());
                    sLogerInstance.info(PhoneServiceLogIds
                            .PISM_GETAUDIOMODE_AUDIOMODE_FROM_ISM, audioMode.toString());
                    if (audioMode == EAudioMode.OnExEnt || audioMode == EAudioMode.On) {
                        mIsAudioModeEnabled = true;
                    } else {
                        mIsAudioModeEnabled = false;
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PISM_AUDIO_MODE_ISM_EXCEPTION, exception.getMessage());
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mInfotainmentStateManagerService is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_GETAUDIOMODE_MINFOTAINMENT_STATEMANAGER_SERVICE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIsAudioModeEnabled from ISM : "
                + mIsAudioModeEnabled);
        sLogerInstance.warn(PhoneServiceLogIds
                .PISM_GETAUDIOMODE_MISAUDIOMODEENABLED, mIsAudioModeEnabled);
        return mIsAudioModeEnabled;
    }

    /**
     * @brief Listener class for Audio mode change events.
     */
    private class AudioModeChangeListener extends IAudioModeChangeListener.Stub {
        /**
         * @brief     Listener method for getting audio status notifications.
         * @param     mode : Audio event received.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAudioModeChange(EAudioMode mode) throws RemoteException {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "EAudioMode : " + mode);
            sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE,
                    "EAudioMode : " + mode);
            if (mode == EAudioMode.OnExEnt || mode == EAudioMode.On) {
                mIsAudioModeEnabled = true;
                sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_ENABLED, mIsAudioModeEnabled);
            } else {
                mIsAudioModeEnabled = false;
                sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_NOTENABLED,
                        mIsAudioModeEnabled);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "Audio status not available");
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OAMC_UNHNDLD_EAUDIO_MODE_NULL);
            }

            if (mAudioStateListener != null && mode != null) {
                mAudioStateListener.audioStateChangeListener(mode);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "mAudioStateListener or mode not available");
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OAMC_MAUDIO_STATE_LSTNR_NULL);
            }
        }
    }



    /**
     * @brief Class to listen for system power off notifications from ISM
     */
    private class SystemPowerOffStateListener extends ISystemPowerOffStateListener.Stub {

        /**
         * @brief Constructor method of SystemPowerOffStateListener
         */
        public SystemPowerOffStateListener() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "SystemPowerOffStateListener constructor ");
            TraceLog.exitLog();
        }

        /**
         * @brief Callback method to notify the Power mode events from ISM
         * @param state : System power off state
         * @throws RemoteException : Exception thrown
         */
        @Override
        public void onSystemPowerOffStateChange(ESystemPowerOffState state) throws RemoteException {
            TraceLog.entryLog();
            int eventType = PhoneConstants.PowerModePopupType.UNKNOWN;
            if (state == ESystemPowerOffState.BLOCKED) {
                // if ISM notify with ESystemPowerOffState.BLOCKED event, show can't power off popup
                eventType = PhoneConstants.PowerModePopupType.CANT_POWER_OFF;
            } else if (state == ESystemPowerOffState.NOT_BLOCKED) {
                // if ISM notify with ESystemPowerOffState.NOT_BLOCKED event, show power off popup
                eventType = PhoneConstants.PowerModePopupType.POWER_OFF;
            } else {
                //Do nothing.
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "SystemPowerOffStateListener : "
                    + "onSystemPowerOffStateChange : eventType - " + eventType);
            sLogerInstance.info(PhoneServiceLogIds
                    .PS_ISM_SYS_PWR_OFF_STATE_LISTENER_TYPE, eventType);
            broadcastPowerOffEvent(eventType);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to send power off state event to HMI
         * @param eventType Type of Power mode event
         */
        private void broadcastPowerOffEvent(int eventType) {
            TraceLog.entryLog();
            if (mPhoneServiceUtilities != null) {
                Bundle bundle = new Bundle();
                bundle.putInt((DeviceConstants.BUNDLE_POPUP_TYPE), DeviceConstants.PopupType.POWER_MODE);
                bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE, eventType);

                Intent intent = new Intent();
                intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                intent.putExtras(bundle);
                mPhoneServiceUtilities.sendIntentToHmi(intent, bundle);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneInfotainmentStateManager : "
                        + "broadcast sent to HMI");
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PhoneInfotainmentStateManager : "
                        + "broadcastPowerOffEvent : mPhoneServiceUtilities is null");
                sLogerInstance.warn(PhoneServiceLogIds.PISM_SPOSL_BRDCST_PWR_OFF_EVNT_MPHN_SRVC_UTLTS_NULL);
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Class to listen for system state events from ISM
     */
    private class SystemStateListener extends ISystemStateListener.Stub {

        /**
         * @brief Constructor method of SystemStateListener
         */
        public SystemStateListener() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "SystemStateListener constructor ");
            TraceLog.exitLog();
        }

        /**
         * @brief Callback method to notify current system state events from ISM
         * @param eSystemState : Instance of System state
         * @throws RemoteException : Remote exception
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Previous state:" + eSystemState.toString()
                    + ", New State:" + eSystemState.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SYS_PWR_STS_CHANGED_PRVS_STATE, eSystemState.toString());
            //CACDF-30604 - Interrupt is triggered for system state IDLE to FULL
            PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
            if (eSystemState == ESystemState.FULL && mSystemState == ESystemState.IDLE) {
                phoneAudioManager.checkForRecallSwitchAudioFocus();
            }
            mSystemState = eSystemState;
            sLogerInstance.info(PhoneServiceLogIds
                    .PS_ISM_SERVICE_CURRENT_SYS_STATE, "eSystemState = " + eSystemState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "eSystemState = " + eSystemState);
            if (mAudioStateListener != null) {
                mAudioStateListener.systemPowerStateChanged(eSystemState);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "mAudioStateListener or eSystemState not available");
                sLogerInstance.warn(PhoneServiceLogIds.PISM_SSL_MAUDIO_STATE_LSTNR_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to subscribe for availability change listener ISM
     * @param availabilityChangeListener : System availability change listener
     */
    public void subscribeToAvailabilityChangeListener(IAvailabilityChangeListener availabilityChangeListener) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && availabilityChangeListener != null) {
            try {
                mInfotainmentStateManagerService.subscribeAvailability(availabilityChangeListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribed to availabilityChangeState");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_SUB_AVAILABILITY_REMOTE_EXCEPTION,
                        "subAvailChngState: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    LOG_STATE_MANAGER_NULL
                            + " availabilityChangeState is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_STACL_MINFTMNT_STATE_MNGR_SRVC_OR_AVLBLTY_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe for audio change listener ISM
     * @param phoneCallStateListener : System audio change listener
     */
    public void subscribeToPhoneCallStateListener(IPhoneCallStateListener phoneCallStateListener) {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null && phoneCallStateListener != null) {
            try {
                mInfotainmentStateManagerService.subscribePhoneCallState(phoneCallStateListener);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Subscribed to audioChangeState");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_SUB_AVAILABILITY_REMOTE_EXCEPTION,
                        "subToPhCallState : " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    LOG_STATE_MANAGER_NULL
                            + " audioChangeState is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_STPCSL_MINFTMNT_STATE_MNGR_SRVC_OR_PHN_CALL_STATE_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe for availability change listener from ISM
     * @param availabilityChangeListener : System availability change listener
     */
    public void unSubscribeToAvailabilityChangeListener(
            IAvailabilityChangeListener availabilityChangeListener) {
        if (mInfotainmentStateManagerService != null && availabilityChangeListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeAvailability(availabilityChangeListener);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_ISM_UNSUB_AVAILABILITY_REMOTE_EXCEPTION,
                        "unSubToAvailChngLstnr: " + exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    LOG_PH_UNSUBSCRIBE_AVAILABILITY
                            + LOG_INFOTAINMENT_AVAILABILITY_CHANGE);
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_USTACL_MINFTMNT_STATE_MNGR_SRVC_OR_AVLBLTY_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     *        This will notify screen off / on notifications.
     */
    private class AvailabilityChangeListener extends IAvailabilityChangeListener.Stub {
        /**
         * @brief     Listener method for getting screen on / off notifications.
         * @param     eAvailabilityType : Key event type.
         * @param     action : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
                throws RemoteException {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "action handle : "
                    + action + "eAvailabilityType : " + eAvailabilityType);
            sLogerInstance.info(
                    PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AVAILABILITY_CHANGE_ACTION, action);

            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                mIsScreenOn = action;
                //screen on/off status is notified to HMI to subscribe/unsubscribe tune knob accordingly.
                if (mIsScreenOn) {
                    mPhoneServiceManager.notifyScreenOffStatus(PhoneServiceConstants.SCREEN_STATUS_ON);
                } else {
                    mPhoneServiceManager.notifyScreenOffStatus(PhoneServiceConstants.SCREEN_STATUS_OFF);
                    //CACDF-90992 : Fix for Reset last update display state
                    mLastUpdatedPhoneDisplayState = EPhoneDisplayState.UNKNOWN;
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "Unhandled eAvailabilityType : " + eAvailabilityType);
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OAC_UNHNDLD_EAVLBLTY_TYPE);
            }
        }
    }

    /**
     * @brief Method to set audio mode status.
     * @param mode : current mode status.
     */
    private void setAudioModeStatus(EAudioMode mode) {
        TraceLog.entryLog();
        if (mode == EAudioMode.On || mode == EAudioMode.OnExEnt) {
            mIsAudioModeEnabled = true;
            sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_ENABLED, mIsAudioModeEnabled);
        } else {
            mIsAudioModeEnabled = false;
            sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_NOTENABLED,
                    mIsAudioModeEnabled);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "Audio status not available");
            sLogerInstance.warn(PhoneServiceLogIds.PISM_SAMS_UNHNDLD_EAUDIO_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class to handle service connection with ISM Service
     */
    class PhoneInfotainmentServiceConnection implements ServiceConnection {

        /**
         * @brief This method is called when the ISM service is connected.
         * @param componentName : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ISM onServiceConnected");
                if (mInfotainmentStateManagerService != null) {
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PS_ISM_SERVICE_CONN_CONNECTED,
                            "PhoneInfotainmentStateManager PhoneInfotainmentServiceConnection onServiceConnected",
                            "PhoneInfotainmentStateManager PhoneInfotainmentServiceConnection onServiceConnected");

                    if (mSystemStateListener != null) {
                        subscribeToSystemStateListener(mSystemStateListener);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MSYSTM_STATE_LSTNR_NULL);
                    }

                    if (mSystemPowerOffStateListener != null) {
                        subscribeToSystemPowerOffState(mSystemPowerOffStateListener);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MSYSTM_PWR_OFF_STATE_LSTNR_NULL);
                    }

                    if (mAvailabilityChangeListener != null) {
                        subscribeToAvailabilityChangeListener(mAvailabilityChangeListener);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PISM_OSC_MAVLBLTY_CHNG_LSTNR_NULL);
                    }

                    if (mAudioModeChangeListener != null) {
                        try {
                            setAudioModeStatus(mInfotainmentStateManagerService.getAudioMode());
                        } catch (RemoteException exception) {
                            sLogerInstance.warn(PhoneServiceLogIds.PS_PISM_AUDIO_MODE_EXCEPTION,
                                    exception.getMessage());
                        }
                        subscribeToAudioModeChangeListener(mAudioModeChangeListener);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PISM_OSC_MAUDIO_MODE_CHNG_LSTNR_NULL);
                    }

                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mInfotainmentStateManagerService == null");
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MINFTMNT_STATE_MNGR_SRVC_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_SERVICE_NULL);
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_SRVC_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the ISM service is disconnected.
         * @param componentName : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "InfotainmentStateManager "
                    + "onServiceDisconnected");
            if (mSystemPowerOffStateListener != null) {
                unSubscribeToSystemPowerOffState(mSystemPowerOffStateListener);
            }
            if (mSystemStateListener != null) {
                unSubscribeToSystemStateListener(mSystemStateListener);
            }
            if (mAvailabilityChangeListener != null) {
                unSubscribeToAvailabilityChangeListener(mAvailabilityChangeListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OSD_MAVLBLTY_CHNG_LSTNR_NULL);
            }

            if (mAudioModeChangeListener != null) {
                unSubscribeToAudioModeChangeListener(mAudioModeChangeListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PISM_OSD_MAUDIO_MODE_CHNG_LSTNR_NULL);
            }
            sLogerInstance.info(PhoneServiceLogIds
                            .PS_ISM_SERVICE_CONN_DISCONNECTED,
                    "PhoneInfotainmentStateManager PhoneInfotainmentServiceConnection onServiceDisconnected",
                    "PhoneInfotainmentStateManager PhoneInfotainmentServiceConnection onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to resubscribe to ISM
     */
    public void reSubscribe() {
        TraceLog.entryLog();
        if (mInfotainmentStateManagerService != null) {
            sLogerInstance.info(PhoneServiceLogIds
                            .PS_ISM_RE_SUBSCRIBE_SERVICE_CONN_CONNECTED);

            if (mSystemStateListener != null) {
                subscribeToSystemStateListener(mSystemStateListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PISM_PHN_INFTMNT_SRVC_RE_SUBSCRIBE_SYSTM_STATE_LSTNR_NULL);
            }
            if (mSystemPowerOffStateListener != null) {
                subscribeToSystemPowerOffState(mSystemPowerOffStateListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PISM_PHN_INFTMNT_SRVC_RE_SUBSCRIBE_SYSTM_PWR_OFF_STATE_LSTNR_NULL);
            }
            if (mAvailabilityChangeListener != null) {
                subscribeToAvailabilityChangeListener(mAvailabilityChangeListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PISM_RE_SUBSCRIBE_AVLBLTY_CHNG_LSTNR_NULL);
            }
            if (mAudioModeChangeListener != null) {
                subscribeToAudioModeChangeListener(mAudioModeChangeListener);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PISM_RE_SUBSCRIBE_AUDIO_MODE_CHNG_LSTNR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mInfotainmentStateManagerService == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PISM_PHN_INFTMNT_SRV_RE_SUBSCRIBE_CNCTN_MINFTMNT_STATE_MNGR_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

}
