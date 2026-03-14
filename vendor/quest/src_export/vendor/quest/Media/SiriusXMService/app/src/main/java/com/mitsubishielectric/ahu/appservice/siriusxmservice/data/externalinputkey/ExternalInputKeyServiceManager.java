/**
 * @file      ExternalInputKeyServiceManager.java
 * @brief     Media HMI bind to this class for communicating with the external input key services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.Context;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IExtendedServiceNotification;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmInfotainmentStateManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class contains the implementations for registering IExternalInputKeyCallbacks.
 */
public class ExternalInputKeyServiceManager implements IExtendedServiceNotification {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private static ExternalInputKeyServiceManager sExternalInputKeyServiceManager;

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    private IExternalInputKeyServiceListener mExtSiriusInputKeyServiceListener;

    /**
     * Member variable for keeping array of external input key callback listeners.
     */
    private final RemoteCallbackList<ISiriusxmExternalInputKeyCallback> mSiriusxmExternalInputKeyCallbackList
            = new RemoteCallbackList<>();

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Member variable for keeping the broadcast connection status.
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the broadcast count.
     */
    private int mBroadCastCount;

    /**
     * Member variable to store object of Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mKeyHandler;

    /**
     *@brief This is the default constructor for ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager() {
        TraceLog.entryLog();
        mKeyHandler = new Handler(Looper.getMainLooper());
        ExternalInputKeyServiceHandler externalInputKeyServiceHandler = new ExternalInputKeyServiceHandler(this);
        // Initializing ExternalInputKeyEventListener.
        ExternalInputKeyEventListener keyListenerSirius =
                new ExternalInputKeyEventListener(externalInputKeyServiceHandler, this);
        // Getting the instance of Siriusxm IExternalInputKeyServiceListener
        mExtSiriusInputKeyServiceListener = keyListenerSirius.getExtInputKeyServiceListener();
        // Getting the instance of Siriusxm IAvailabilityChangeListener
        mAvailabilityChangeListener = keyListenerSirius.getInfotainmentServiceListener();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     *@brief This method using for setting the context.
     *@param context : passing the context of service.
     */
    public void setContext(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the ExternalInputKeyServiceManager instance.
     * @return ExternalInputKeyServiceManager : return the ExternalInputKeyServiceManager instance.
     */
    public static synchronized ExternalInputKeyServiceManager getInstance() {
        TraceLog.entryLog();
        if (sExternalInputKeyServiceManager == null) {
            synchronized (SiriusxmServiceManager.class) {
                if (sExternalInputKeyServiceManager == null) {
                    sExternalInputKeyServiceManager = new ExternalInputKeyServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmServiceManager instance is not null");
        }
        TraceLog.exitLog();
        return sExternalInputKeyServiceManager;
    }

    /**
     * @brief This method is called when the extended service connected.
     * @param externalInputBinder : passing the instance of IBinder.
     */
    public void setExternalInputKeyServiceBinder(IBinder externalInputBinder) {
        TraceLog.entryLog();
        ExternalInputKeyManager.setBinder(externalInputBinder);
        mExtKeyManager = ExternalInputKeyManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the extended service connected.
     * @param extSrvManager : passing the instance of ExtSrvManager.
     */
    @Override
    public void onExtendedServiceConnected(ExtSrvManager extSrvManager) {
        TraceLog.log(Log.DEBUG, TAG, "Extended service is connected");
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_SRV_CONNECTED,
                "Extended service connected");
        // Creating external input key service manager binding.
        IBinder externalKeyInputServiceBinder = extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        setExternalInputKeyServiceBinder(externalKeyInputServiceBinder);
        SiriusxmInfotainmentStateManager.getInstance()
                .init(mContext, new SiriusxmInfotainmentStateManager.ISiriusxmInfotainmentStateManagerListener() {
                    /**
                     * @brief Service connected callback.
                     */
                    @Override
                    public void onConnected() {
                        SiriusxmInfotainmentStateManager.getInstance()
                                .subscribeAvailability(mAvailabilityChangeListener);
                    }
                });
    }

    /**
     * @brief This method is called when the extended service disconnected.
     */
    @Override
    public void onExtendedServiceDisConnected() {
        TraceLog.log(Log.DEBUG, TAG, "Extended service is disconnected");
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_SRV_DISCONNECTED,
                "Extended service disconnected");
        // Unregister radio external input key.
        unRegisterSiriusExtKeyInputService();
    }

    /**
     * @brief This method is called to get extended service notification.
     */
    public IExtendedServiceNotification getIExtendedServiceNotifications() {
        return this;
    }

    /**
     * @brief This method is using to connect with external input key service of radio service.
     */
    public void registerSiriusExtKeyInputService() {
        TraceLog.entryLog();

        // Registering seek up key press with background priority.
        KeyPriorityPair seekUp = new KeyPriorityPair();
        seekUp.setKeyCode(EKey.SEEK_UP);
        seekUp.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering seek down key press with background priority.
        KeyPriorityPair seekDown = new KeyPriorityPair();
        seekDown.setKeyCode(EKey.SEEK_DOWN);
        seekDown.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering preset advance key press with background priority.
        KeyPriorityPair presetAdvance = new KeyPriorityPair();
        presetAdvance.setKeyCode(EKey.PRESET);
        presetAdvance.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering turn knob rotation with background priority.
        KeyPriorityPair scrollKey = new KeyPriorityPair();
        scrollKey.setKeyCode(EKey.TUNE_SCROLL);
        scrollKey.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering left key press with background priority.
        KeyPriorityPair presetLeft = new KeyPriorityPair();
        presetLeft.setKeyCode(EKey.LEFT);
        presetLeft.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering right key press with background priority.
        KeyPriorityPair presetRight = new KeyPriorityPair();
        presetRight.setKeyCode(EKey.RIGHT);
        presetRight.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        // Registering all the key events to external input key library.
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, TAG, "Siriusxm external input key service connected");
            mKeyHandler.post(new KeyRetryAction(seekUp));
            mKeyHandler.post(new KeyRetryAction(seekDown));
            mKeyHandler.post(new KeyRetryAction(presetAdvance));
            mKeyHandler.post(new KeyRetryAction(EKey.SEEK_UP));
            mKeyHandler.post(new KeyRetryAction(EKey.SEEK_DOWN));
            mKeyHandler.post(new KeyRetryAction(scrollKey));
            // Left or right SWC keys are supported only for WL/MX/D-UV.
            if (isLeftRightKeySupported()) {
                mKeyHandler.post(new KeyRetryAction(presetLeft));
                mKeyHandler.post(new KeyRetryAction(presetRight));
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Left or Right key is not supported");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm external input key service not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister with external input key service of radio service.
     */
    public void unRegisterSiriusExtKeyInputService() {
        // Unregister all the key events to external input key library.
        if (mKeyHandler != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "unRegisterSxmExtKeyInputService");
            mKeyHandler.removeCallbacksAndMessages(null);
        }
        if (mExtKeyManager != null) {
            TraceLog.log(Log.DEBUG, TAG, "Siriusxm external input key service disconnected");
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExtSiriusInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExtSiriusInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PRESET, mExtSiriusInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_UP, mExtSiriusInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_DOWN, mExtSiriusInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExtSiriusInputKeyServiceListener);
            // Left or right SWC keys are supported only for WL/MX/D-UV.
            if (isLeftRightKeySupported()) {
                mExtKeyManager.unsubscribeKeyPress(EKey.LEFT, mExtSiriusInputKeyServiceListener);
                mExtKeyManager.unsubscribeKeyPress(EKey.RIGHT, mExtSiriusInputKeyServiceListener);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Right or left is not supported");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm external input key service not disconnected");
        }
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     */
    public void registerAsyncExternalInputKeyCallBack(ISiriusxmExternalInputKeyCallback keyCallback) {
        mSiriusxmExternalInputKeyCallbackList.register(keyCallback);
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     */
    public void unregisterAsyncExternalInputKeyCallBack(ISiriusxmExternalInputKeyCallback keyCallback) {
        TraceLog.entryLog();
        if (keyCallback != null) {
            mSiriusxmExternalInputKeyCallbackList.unregister(keyCallback);
            TraceLog.log(Log.DEBUG, TAG, "AIDL param is not null");
        } else {
            mSiriusxmExternalInputKeyCallbackList.kill();
            mLogUtility.info(SiriusServiceLogIds.AIDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method called for begin broadcast.
     * @return int : returns registered broadcast count.
     */
    int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mSiriusxmExternalInputKeyCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mSiriusxmExternalInputKeyCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<ISiriusxmExternalInputKeyCallback> getExternalInputKeyCallbackList() {
        return mSiriusxmExternalInputKeyCallbackList;
    }

    /**
     * @brief This method will call when seek up button pressed.
     */
    public void onSeekUpPressed() {
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_SEEKUP_PRESSED);
        SiriusxmServiceManager.getInstance()
                .tuneChannelWithDirectionBackground(SiriusxmConstants.HardKeyDirection.NEXT);
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_SEEK_UP_PRESSED);
    }

    /**
     * @brief This method will call when seek down button pressed.
     */
    public void onSeekDownPressed() {
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_SEEKDOWN_PRESSED);
        SiriusxmServiceManager.getInstance()
                .tuneChannelWithDirectionBackground(SiriusxmConstants.HardKeyDirection.PREVIOUS);
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_SEEK_DOWN_PRESSED);
    }

    /**
     * @brief This method will call when tune knob scroll right button pressed.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrollRight(int stepSize) {
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNALTUNERIGHT_PRESSED);
        SiriusxmServiceManager.getInstance()
                .tuneChannelWithStepBackground(SiriusxmConstants.HardKeyDirection.NEXT, stepSize);
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_TUNE_KNOB_SCROLL_RIGHT);
    }

    /**
     * @brief This method will call when tune knob scroll left button pressed.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrollLeft(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_TUNELEFT_PRESSED);
        SiriusxmServiceManager.getInstance()
                .tuneChannelWithStepBackground(SiriusxmConstants.HardKeyDirection.PREVIOUS, stepSize);
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_MNGR_TUNE_KNOB_SCROLL_LEFT);
        TraceLog.exitLog();
    }

    /**
     * @brief This method to call unmute the audio while tune frequency.
     */
    public void unMuteAudio() {
        if (SiriusxmAudioManager.getSiriusxmAudioManagerInstance().requestSiriusXmMuteState()
                == SiriusxmConstants.SiriusXmMuteState.MUTE_ON) {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance()
                    .changeSiriusXmMute(SiriusxmConstants.SiriusXmMuteState.MUTE_OFF);
            mLogUtility.info(SiriusServiceLogIds.SXM_UNMUTE_SUCCESS);
        }
    }

    /**
     * @brief Method to identify whether left/right SWC key supported or not.
     * @return boolean : Returns true if SWC key supported else false.
     */
    private boolean isLeftRightKeySupported() {
        TraceLog.entryLog();
        boolean isKeySupported = false;
        boolean isVehicleDT25 = IpcSiriusxmServiceManager.getInstance().isVehicleDT25();
        SiriusxmServiceManager siriusxmServiceManager = SiriusxmServiceManager.getInstance();
        int vehicleModel = siriusxmServiceManager.getVehicleModel();
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_VEHICLE_MODEL, vehicleModel);
        if (vehicleModel == SiriusxmConstants.VehicleLineConfiguration.WL
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.DUV
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.COMPASS_M1
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.COMPASS_MV
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.COMPASS_MP
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.COMPASS_M4
                || vehicleModel == SiriusxmConstants.VehicleLineConfiguration.COMPASS_M6
                || isVehicleDT25) {
            isKeySupported = true;
        }
        TraceLog.exitLog();
        return isKeySupported;
    }

    /**
     * @brief Class for handling runnable method.
     */
    private class KeyRetryAction implements Runnable {

        /**
         * Member variable for keeping the KeyPriorityPair instance.
         */
        private KeyPriorityPair mKeyPriorityPair;

        /**
         * Member variable for keeping the Key.
         */
        private int mKey;

        /**
         * Member variable for keeping the retry count.
         */
        private int mRetryCount;

        /**
         * Member variable for keeping the delay time.
         */
        private int mDelay = SiriusxmConstants.EIK_DELAY;

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(KeyPriorityPair keyPriorityPair) {
            mKey = SiriusxmConstants.INVALID_VALUE;
            mKeyPriorityPair = keyPriorityPair;
            mRetryCount = SiriusxmConstants.ZERO_VALUE;
        }

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(int key) {
            mKeyPriorityPair = null;
            mKey = key;
            mRetryCount = SiriusxmConstants.ZERO_VALUE;
        }

        /**
         * @brief This method is called when the handler is started.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            int result;
            if (mKeyPriorityPair != null) {
                result = mExtKeyManager.subscribeKeyPress(mKeyPriorityPair, mExtSiriusInputKeyServiceListener);
                int keyPriorityCode = mKeyPriorityPair.getKeyCode();
                mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_SUB, keyPriorityCode);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "KeyRetryAction::run key:" + keyPriorityCode
                                + " result :" + result
                                + " count: " + mRetryCount);
            } else if (mKey != SiriusxmConstants.INVALID_VALUE) {
                result = mExtKeyManager.subscribeKeyLongPress(mKey, mExtSiriusInputKeyServiceListener);
                mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_LONG_SUB, mKey);
            } else {
                result = SiriusxmConstants.ZERO_VALUE;
            }

            mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_SUB_RESULT, result);
            if (result != SiriusxmConstants.ZERO_VALUE && mRetryCount < SiriusxmConstants.EIK_RETRY_COUNT) {
                mKeyHandler.postDelayed(KeyRetryAction.this, mDelay);
                mRetryCount++;
                mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_SUB_RETRY, mRetryCount);
            } else {
                if (mKeyPriorityPair != null) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_SUB, mKeyPriorityPair.getKeyCode());
                } else {
                    mLogUtility.info(SiriusServiceLogIds.SXM_EIK_KEY_LONG_SUB, mKey);
                }
            }
            TraceLog.exitLog();
        }
    }
}