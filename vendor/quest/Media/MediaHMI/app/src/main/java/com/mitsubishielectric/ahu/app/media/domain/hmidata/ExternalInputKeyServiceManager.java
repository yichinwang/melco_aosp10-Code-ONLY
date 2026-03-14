/**
 * @file      ExternalInputKeyServiceManager.java
 * @brief     Media HMI bind to this class for communicating with the external input key services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Remyamol.V
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class contains the implementations for registering IExternalInputKeyCallbacks.
 */
public class ExternalInputKeyServiceManager {
    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private static ExternalInputKeyServiceManager sExternalInputKeyServiceManager;

    /**
     * Hash map to keep sxm external key runnable
     */
    private final HashMap<Integer, Runnable> mExternalKeyRunnableSxm = new HashMap<>();

    /**
     * Hash map to keep media external key runnable
     */
    private final HashMap<Integer, Runnable> mExternalKeyRunnableMedia = new HashMap<>();


    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    private IExternalInputKeyServiceListener mExtHmiInputKeyServiceListener;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;


    /**
     * Variable to keep instance of handler thread for registering external input keys
     */
    private HandlerThread mKeyHandlerThread;

    /**
     * Variable to keep instance of handler for registering external input keys
     */
    private Handler mKeyHandler;

    /**
     *@brief Variable to store external input key service binder runnable.
     */
    private final Runnable mCheckExternalInputKeyBinderAction = () -> {
        IBinder externalKeyInputServiceBinder = ExtSrvManager.getInstance()
                .getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        setEikServiceBinder(externalKeyInputServiceBinder);
    };

    /**
     *@brief This is the default constructor for ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mHandler = new Handler();
        mKeyHandlerThread = new HandlerThread("ExternalKeyHandlerHmiThread", Process.THREAD_PRIORITY_BACKGROUND);
        mKeyHandlerThread.start();
        mKeyHandler = new Handler(mKeyHandlerThread.getLooper());
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the ExternalInputKeyServiceManager instance.
     * @return ExternalInputKeyServiceManager : return the ExternalInputKeyServiceManager instance.
     */
    public static synchronized ExternalInputKeyServiceManager getInstance() {
        TraceLog.entryLog();
        if (sExternalInputKeyServiceManager == null) {
            sExternalInputKeyServiceManager = new ExternalInputKeyServiceManager();
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "RadioServiceManager instance is not null");
        }
        TraceLog.exitLog();
        return sExternalInputKeyServiceManager;
    }

    /**
     * @brief This method is called when the extended service connected.
     */
    public void onExtendedServiceConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, MediaConstants.TAG, "CHECK Extended service is connected");
        mLogUtility.info(MediaHmiLogIds.EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_CONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the extended service disconnected.
     */
    public void onExtendedServiceDisConnected() {
        TraceLog.log(Log.DEBUG, MediaConstants.TAG, "Extended service is disconnected");
        mLogUtility.info(MediaHmiLogIds.EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_DISCONNECTED);
        // Unregister hmi external input key.
        unRegisterHmiExtKeyInputService();
    }

    /**
     * @brief This method is called when the extended service connected.
     * @param serviceEventHandler : passing the instance of ExtSrvManager.
     */
    public void setServiceEventHandler(ServiceEventHandler serviceEventHandler) {
        // Initializing ExternalInputKeyEventListener.
        ExternalInputKeyEventListener keyListenerHmi =
                new ExternalInputKeyEventListener(serviceEventHandler, this);
        // Getting the instance of hmi IExternalInputKeyServiceListener
        mExtHmiInputKeyServiceListener = keyListenerHmi.getExtInputKeyServiceListener();
    }

    /**
     * @brief This method is using to connect with external input key service of media hmi.
     */
    public void registerHmiExtKeyInputService() {
        TraceLog.entryLog();

        // Registering browse enter key press with background priority.
        KeyPriorityPair browseEnterKey = new KeyPriorityPair();
        browseEnterKey.setKeyCode(EKey.BROWSE_ENTER);
        browseEnterKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        // Registering turn knob rotation with background priority.
        KeyPriorityPair scrollKey = new KeyPriorityPair();
        scrollKey.setKeyCode(EKey.TUNE_SCROLL);
        scrollKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        // Registering all the key events to external input key library.
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Media HMI external input key service connected");
            mLogUtility.info(MediaHmiLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_CONNECTED);
            mKeyHandler.post(setMediaExtRunnable(EKey.BROWSE_ENTER, new KeyRetryAction(browseEnterKey)));
            mKeyHandler.post(setMediaExtRunnable(EKey.TUNE_SCROLL, new KeyRetryAction(scrollKey)));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ExternalInputKeyServiceManager registerHmiExtKeyInputService");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister with external input key service of media hmi.
     */
    public void unRegisterHmiExtKeyInputService() {
        // Unregister all the key events to external input key library.
        if (mExtKeyManager != null) {
            TraceLog.log(Log.DEBUG, MediaConstants.TAG, "Media HMI external input key service disconnected");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "unRegisterHmiExtKeyInputService");
            removeMediaExtRetry(EKey.BROWSE_ENTER);
            removeMediaExtRetry(EKey.TUNE_SCROLL);
            mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mExtHmiInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExtHmiInputKeyServiceListener);
            mLogUtility.info(MediaHmiLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_DISCONNECTED);

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ExternalInputKeyServiceManager unRegisterHmiExtKeyInputService");
        }
    }

    /**
     * @brief This method is to register external inputkey SeekUp/SeekDown.
     */
    public void registerSiriusXmSeekKeys() {
        TraceLog.entryLog();
        // Registering seek up press with foreground priority.
        KeyPriorityPair seekUpKey = new KeyPriorityPair();
        seekUpKey.setKeyCode(EKey.SEEK_UP);
        seekUpKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        // Registering seek down press with foreground priority.
        KeyPriorityPair seekDownKey = new KeyPriorityPair();
        seekDownKey.setKeyCode(EKey.SEEK_DOWN);
        seekDownKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        if (mExtKeyManager == null) {
            mExtKeyManager = ExternalInputKeyManager.getInstance();
        }
        if (mExtHmiInputKeyServiceListener != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "registerSiriusXmSeekKeys");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_REG_SXM_KEY);
            mKeyHandler.post(setSxmRunnable(EKey.SEEK_UP, new KeyRetryAction(seekUpKey)));
            mKeyHandler.post(setSxmRunnable(EKey.SEEK_DOWN, new KeyRetryAction(seekDownKey)));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ExternalInputKeyServiceManager registerSiriusXmSeekKeys");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to unregister external inputkey SeekUp/SeekDown.
     */
    public void unRegisterSiriusXmSeekKeys() {
        TraceLog.entryLog();
        if (mExtKeyManager == null) {
            mExtKeyManager = ExternalInputKeyManager.getInstance();
        }
        if (mExtHmiInputKeyServiceListener != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "unRegisterSiriusXmSeekKeys");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_UN_REG_SXM_KEY);
            removeSxmRetry(EKey.SEEK_UP);
            removeSxmRetry(EKey.SEEK_DOWN);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExtHmiInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExtHmiInputKeyServiceListener);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ExternalInputKeyServiceManager unRegisterSiriusXmSeekKeys");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to register/subscribe the back button key
     */
    public void registerHmiBackButton() {
        TraceLog.entryLog();
        if (MediaUtils.isBackBtnSupportedVehicle()) {
            // Registering back button with foreground priority.
            KeyPriorityPair backKey = new KeyPriorityPair();
            backKey.setKeyCode(EKey.BACK);
            backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

            if (mExtKeyManager != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "registerHmiBackButton");
                mLogUtility.info(MediaHmiLogIds.MEDIA_EXT_KEY_BACK_BUTTON_REGISTERED, "registerHmiBackButton");
                mKeyHandler.post(setMediaExtRunnable(EKey.BACK, new KeyRetryAction(backKey)));
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ExternalInputKeyServiceManager registerHmiBackButton");
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Unsupported vehicle");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to unregister the back button
     */
    public void unRegisterHmiBackButton() {
        TraceLog.entryLog();
        if (MediaUtils.isBackBtnSupportedVehicle()) {
            if (mExtKeyManager != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Media HMI external input key service disconnected");
                removeMediaExtRetry(EKey.BACK);
                mExtKeyManager.unsubscribeKeyPress(EKey.BACK, mExtHmiInputKeyServiceListener);
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_EXT_KEY_BACK_BUTTON_UNREGISTERED);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "unRegisterHmiBackButton");
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ExternalInputKeyServiceManager unRegisterHmiExtKeyInputService");
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Unsupported vehicle");
        }
    }

    /**
     * @brief method to set EIK service binder
     * @param binder : binder object
     */
    public void setEikServiceBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {
            mLogUtility.info(MediaHmiLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_SET_EIK_SRV_BINDER_NULL);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "CHECK external key input service binder is null");
            mHandler.postDelayed(mCheckExternalInputKeyBinderAction,
                    MediaConstants.EXTENDED_SERVICE_BINDER_HANDLER_DELAY);
        } else {
            mHandler.removeCallbacks(mCheckExternalInputKeyBinderAction);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "CHECK external key input service binder is not null");
            mLogUtility.info(MediaHmiLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_SET_EIK_SRV_BINDER_SET_BINDER);
            ExternalInputKeyManager.setBinder(binder);
            mExtKeyManager = ExternalInputKeyManager.getInstance();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store media external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setMediaExtRunnable(int key, Runnable runnable) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_SET_MED_EXT_RUNN, key);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setMediaExtRunnable--> " + key);
        if (runnable != null) {
            mExternalKeyRunnableMedia.put(key, runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setMediaExtRunnable runnable IS NULL");
        }
        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Function to remove media external key retry
     * @param key : external key value
     */
    private void removeMediaExtRetry(int key) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_REM_MED_EXT_RUNN, key);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "removeMediaExtRetry--> " + key);
        Runnable runnable = mExternalKeyRunnableMedia.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "removeMediaExtRetry runnable IS NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store sxm runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setSxmRunnable(int key, Runnable runnable) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_SET_SXM_EXT_RUNN, key);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setSxmRunnable--> " + key);
        if (runnable != null) {
            mExternalKeyRunnableSxm.put(key, runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setSxmRunnable runnable IS NULL");
        }
        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Function to remove sxm retry
     * @param key : external key value
     */
    private void removeSxmRetry(int key) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_REM_SXM_EXT_RUNN, key);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "removeSxmRetry--> " + key);
        Runnable runnable = mExternalKeyRunnableSxm.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "removeSxmRetry runnable IS NULL");
        }
        TraceLog.exitLog();
    }

    private class KeyRetryAction implements Runnable {

        /**
         * Constant for keeping retry threshold value
         */
        private static final int RETRY_THRESHOLD = 10;

        /**
         * Constant for keeping subscribe success value
         */
        private static final int SUBSCRIBE_SUCCESS = 0;

        /**
         * Constant for keeping retry delay value
         */
        private static final int RETRY_DELAY = 100;

        /**
         * Variable to keep key priority pair
         */
        private KeyPriorityPair mKeyPriorityPair;

        /**
         * Variable to keep retry count
         */
        private int mRetryCount;

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(KeyPriorityPair keyPriorityPair) {
            mKeyPriorityPair = keyPriorityPair;
            mRetryCount = Constants.DEFAULT_INT_VALUE_ZERO;
        }

        @Override
        public void run() {
            TraceLog.entryLog();
            int result = mExtKeyManager.subscribeKeyPress(mKeyPriorityPair, mExtHmiInputKeyServiceListener);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_PRIORITY_REG,
                    new Integer[]{mKeyPriorityPair.getKeyCode(), result, mRetryCount});
            TraceLog.log(Log.INFO, MediaConstants.TAG, "KeyRetryAction::run key:"
                    + mKeyPriorityPair.getKeyCode() + "result :" + result + "count: " + mRetryCount);
            if (result != SUBSCRIBE_SUCCESS && mRetryCount < RETRY_THRESHOLD) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXT_KEY_MGR_PRIORITY_REG_RETRY);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "KeyRetryAction::run Action posted");
                mKeyHandler.postDelayed(this::run, RETRY_DELAY);
                mRetryCount++;
            }
            TraceLog.exitLog();
        }
    }
}