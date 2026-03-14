/**
 * @file       MediaExternalKeyManager.java
 * @brief      MediaExternalKeyManager class interacts with ExternalInputKeyManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

public class MediaExternalKeyManager {

    /**
     * Member variable to hold the static instance of MediaExternalKeyManager.
     */
    private static MediaExternalKeyManager sInstance;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Variable to store object of tune/scroll key listener object.
     */
    private ExternalInputKeyServiceListener mExternalInputKeyServiceListener;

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
     * Hash map to keep external key runnable for short press
     */
    private final HashMap<Integer, Runnable> mExternalKeyShortPressRunnable = new HashMap<>();

    /**
     * Hash map to keep external key runnable for long press
     */
    private final HashMap<Integer, Runnable> mExternalKeyRunnableLongPress = new HashMap<>();

    /**
     * Variable to store external input key service binder runnable.
     */
    private final Runnable mCheckExternalKeyManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder externalInputKeyService
                    = extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
            setBinder(externalInputKeyService);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager mCheckExternalKeyManagerBinderAction");
        }
    };

    /**
     * @brief Default constructor
     */
    private MediaExternalKeyManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = new Handler();
        mKeyHandlerThread = new HandlerThread("ExternalKeyHandlerThread", Process.THREAD_PRIORITY_BACKGROUND);
        mKeyHandlerThread.start();
        mKeyHandler = new Handler(mKeyHandlerThread.getLooper());
    }

    /**
     * @brief Method to get static instance of MediaExternalKeyManager.
     * @return MediaExternalKeyManager : Instance of MediaExternalKeyManager.
     */
    public static synchronized MediaExternalKeyManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaExternalKeyManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Power Manager
     * @param externalInputKeyServiceListener : key listener object
     */
    public void init(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener
                             externalInputKeyServiceListener) {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder externalInputKeyService
                    = extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
            setBinder(externalInputKeyService);

            //Create and EIK callback listener once
            if (mExternalInputKeyServiceListener == null) {
                mExternalInputKeyServiceListener = new ExternalInputKeyServiceListener();
                mExternalInputKeyServiceListener.registerEikServiceCallbackListener(externalInputKeyServiceListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaExternalKeyManager init extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to register tune scroll key listener.
     * @param eKeyPriority : Received key priority.
     *
     */
    public void registerTuneScrollKeyListener(int eKeyPriority) {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "registerTuneScrollKeyListener");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_REG_START);
            // Registering turn knob rotation with resident priority always.
            KeyPriorityPair scrollKey = new KeyPriorityPair();
            scrollKey.setKeyCode(EKey.TUNE_SCROLL);
            scrollKey.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.TUNE_SCROLL, new KeyRetryAction(scrollKey)));
            TraceLog.log(Log.INFO, Constants.TAG, "TUNE_SCROLL registered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_REG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager registerTuneScrollKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister tune scroll key listener.
     */
    public void unregisterTuneScrollKeyListener() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "unregisterTuneScrollKeyListener");
            removeShortPressExtRetry(EKey.TUNE_SCROLL);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalInputKeyServiceListener);
            TraceLog.log(Log.INFO, Constants.TAG, "TUNE_SCROLL unregistered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_UNREG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager unregisterTuneScrollKeyListener extSrvManager");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to register mode advance key listener.
     * @param eKeyPriority : Received key priority.
     */
    public void registerModeAdvanceKeyListener(int eKeyPriority) {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "registerModeAdvanceKeyListener");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_REG_START);
            // Registering source advance key press with received priority.
            KeyPriorityPair sourceAdvance = new KeyPriorityPair();
            sourceAdvance.setKeyCode(EKey.MODE_ADVANCE);
            sourceAdvance.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.MODE_ADVANCE, new KeyRetryAction(sourceAdvance)));
            TraceLog.log(Log.INFO, Constants.TAG, "MODE_ADVANCE registered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_REG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager registerModeAdvanceKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister mode advance key listener.
     */
    public void unregisterModeAdvanceKeyListener() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "unregisterModeAdvanceKeyListener");
            removeShortPressExtRetry(EKey.MODE_ADVANCE);
            mExtKeyManager.unsubscribeKeyPress(EKey.MODE_ADVANCE, mExternalInputKeyServiceListener);
            TraceLog.log(Log.INFO, Constants.TAG, "MODE_ADVANCE unregistered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_UNREG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager unregisterModeAdvanceKeyListener extSrvManager");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to register seek up/down key listener.
     * @param eKeyPriority : Received key priority.
     */
    public void registerSeekUpDownKeyListener(int eKeyPriority) {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            // Registering seek up key press with received priority.
            TraceLog.log(Log.INFO, Constants.TAG, "registerSeekUpDownKeyListener");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_REG_START);
            KeyPriorityPair seekUp = new KeyPriorityPair();
            seekUp.setKeyCode(EKey.SEEK_UP);
            seekUp.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.SEEK_UP, new KeyRetryAction(seekUp)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.SEEK_UP, new KeyRetryAction(EKey.SEEK_UP)));

            // Registering seek down key press with received priority.
            KeyPriorityPair seekDown = new KeyPriorityPair();
            seekDown.setKeyCode(EKey.SEEK_DOWN);
            seekDown.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.SEEK_DOWN, new KeyRetryAction(seekDown)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.SEEK_DOWN, new KeyRetryAction(EKey.SEEK_DOWN)));
            TraceLog.log(Log.INFO, Constants.TAG, "SEEK_UP/SEEK_DOWN registered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_REG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager registerSeekUpDownKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister seek up/down key listener.
     */
    public void unregisterSeekUpDownKeyListener() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "unregisterSeekUpDownKeyListener");
            removeShortPressExtRetry(EKey.SEEK_UP);
            removeShortPressExtRetry(EKey.SEEK_DOWN);
            removeLongPressExtRetry(EKey.SEEK_UP);
            removeLongPressExtRetry(EKey.SEEK_DOWN);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_UP, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.SEEK_DOWN, mExternalInputKeyServiceListener);
            TraceLog.log(Log.INFO, Constants.TAG, "SEEK_UP/SEEK_DOWN unregistered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_UNREG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager unregisterSeekUpDownKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to register Left/Right/Ok key listener.
     * @param eKeyPriority : Received key priority.
     */
    public void registerLeftRightKeyListener(int eKeyPriority) {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            // Registering left key press with received priority.
            TraceLog.log(Log.INFO, Constants.TAG, "registerLeftRightKeyListener");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_REG_START);
            KeyPriorityPair leftKey = new KeyPriorityPair();
            leftKey.setKeyCode(EKey.LEFT);
            leftKey.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.LEFT, new KeyRetryAction(leftKey)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.LEFT, new KeyRetryAction(EKey.LEFT)));

            // Registering right key press with received priority.
            KeyPriorityPair rightKey = new KeyPriorityPair();
            rightKey.setKeyCode(EKey.RIGHT);
            rightKey.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.RIGHT, new KeyRetryAction(rightKey)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.RIGHT, new KeyRetryAction(EKey.RIGHT)));
            TraceLog.log(Log.INFO, Constants.TAG, "LEFT/RIGHT key registered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_REG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager registerLeftRightKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister seek up/down key listener.
     */
    public void unRegisterLeftRightKeyListener() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "unRegisterLeftRightKeyListener");
            removeShortPressExtRetry(EKey.LEFT);
            removeShortPressExtRetry(EKey.RIGHT);
            removeLongPressExtRetry(EKey.LEFT);
            removeLongPressExtRetry(EKey.RIGHT);
            mExtKeyManager.unsubscribeKeyPress(EKey.LEFT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.RIGHT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.LEFT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyLongPress(EKey.RIGHT, mExternalInputKeyServiceListener);
            TraceLog.log(Log.INFO, Constants.TAG, "LEFT/RIGHT key unregistered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_UNREG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager unregisterLeftRightKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to register mode advance key listener.
     * @param eKeyPriority : Received key priority.
     */
    public void registerOkKeyListener(int eKeyPriority) {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            // Registering OK key press with received priority.
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_OK_KEY_REG_START);
            TraceLog.log(Log.INFO, Constants.TAG, "registerOkKeyListener");
            KeyPriorityPair okKey = new KeyPriorityPair();
            okKey.setKeyCode(EKey.OK);
            okKey.setKeyPrio(eKeyPriority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.OK, new KeyRetryAction(okKey)));
            TraceLog.log(Log.INFO, Constants.TAG, "OK key registered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_OK_KEY_REG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager registerOkKeyListener extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister mode advance key listener.
     */
    public void unregisterOkKeyListener() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "unregisterOkKeyListener");
            removeShortPressExtRetry(EKey.OK);
            mExtKeyManager.unsubscribeKeyPress(EKey.OK, mExternalInputKeyServiceListener);
            TraceLog.log(Log.INFO, Constants.TAG, "OK key unregistered successfully...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_OK_KEY_UNREG_SUCCESS);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaExternalKeyManager unregisterOkKeyListener extSrvManager");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_EXTERNAL_KEY_MNGR_SET_BINDER_NULL);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK External key manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckExternalKeyManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.INFO, TAG, "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckExternalKeyManagerBinderAction);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK External key manager service binder is not null");
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_EXTERNAL_KEY_MNGR_SET_BINDER);
            ExternalInputKeyManager.setBinder(binder);
            mExtKeyManager = ExternalInputKeyManager.getInstance();
            TraceLog.log(Log.INFO, TAG, "ExternalInputKeyManager initialized...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_INIT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store short press external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setShortPressExtRunnable(int key, Runnable runnable) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_HMI_EXT_KEY_MGR_SET_SHT_EXT_RUNN, key);
        TraceLog.log(Log.INFO, TAG, "setShortPressExtRunnable--> " + key);
        if (runnable != null) {
            mExternalKeyShortPressRunnable.put(key, runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setShortPressExtRunnable runnable IS NULL");
        }
        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Function to remove short press external key runnable
     * @param key : external key value
     */
    private void removeShortPressExtRetry(int key) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_HMI_EXT_KEY_MGR_REM_SHT_EXT_RUNN, key);
        TraceLog.log(Log.INFO, TAG, "removeShortPressExtRetry--> " + key);
        Runnable runnable = mExternalKeyShortPressRunnable.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "removeShortPressExtRetry runnable IS NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store long press external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setLongPressExtRunnable(int key, Runnable runnable) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_HMI_EXT_KEY_MGR_SET_LNG_EXT_RUNN, key);
        TraceLog.log(Log.INFO, TAG, "setLongPressExtRunnable--> " + key);
        if (runnable != null) {
            mExternalKeyRunnableLongPress.put(key, runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setLongPressExtRunnable runnable IS NULL");
        }
        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Function to remove long press external key runnable
     * @param key : external key value
     */
    private void removeLongPressExtRetry(int key) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "removeLongPressExtRetry--> " + key);
        mLogUtility.info(MediaServiceLogIds.MEDIA_HMI_EXT_KEY_MGR_REM_LNG_EXT_RUNN, key);
        Runnable runnable = mExternalKeyRunnableLongPress.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "removeLongPressExtRetry runnable IS NULL");
        }
        TraceLog.exitLog();
    }

    private class KeyRetryAction implements Runnable {

        /**
         * Constant for keeping retry threshold value
         */
        private static final int RETRY_THRESHOLD = 10;

        /**
         * Constant for keeping subscribe failed value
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
         * Member variable for keeping the long press Key action.
         */
        private int mLongPressKey;

        /**
         * Variable to keep retry count
         */
        private int mRetryCount;

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(KeyPriorityPair keyPriorityPair) {
            mLongPressKey = Constants.INVALID_VALUE;
            mKeyPriorityPair = keyPriorityPair;
            mRetryCount = Constants.DEFAULT_INT_VALUE_ZERO;
        }

        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(int key) {
            mKeyPriorityPair = null;
            mLongPressKey = key;
            mRetryCount = Constants.DEFAULT_INT_VALUE_ZERO;
        }

        @Override
        public void run() {
            TraceLog.entryLog();
            int result = Constants.DEFAULT_INT_VALUE_ZERO;
            if (mKeyPriorityPair != null) {
                result =  mExtKeyManager.subscribeKeyPress(mKeyPriorityPair, mExternalInputKeyServiceListener);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_PRIORITY_REG,
                        new Integer[]{mKeyPriorityPair.getKeyCode(), result, mRetryCount});
                TraceLog.log(Log.INFO, TAG, "KeyRetryAction::run key:"
                        + mKeyPriorityPair.getKeyCode() + "result :" + result + "count: " + mRetryCount);
            } else if (mLongPressKey != Constants.INVALID_VALUE) {
                result = mExtKeyManager.subscribeKeyLongPress(mLongPressKey, mExternalInputKeyServiceListener);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_LONG_PRESS_REG,
                        new Integer[]{mLongPressKey, result, mRetryCount});
                TraceLog.log(Log.INFO, TAG, "Longpresskey::run key:"
                        + mLongPressKey + "result :" + result + "count: " + mRetryCount);
            } else {
                TraceLog.log(Log.WARN, TAG, "register keys else case not hadled");
            }

            if (result != SUBSCRIBE_SUCCESS && mRetryCount < RETRY_THRESHOLD) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_LONG_PRESS_REG_RETRY,
                        new Integer[]{result, mRetryCount});
                TraceLog.log(Log.INFO, TAG, "KeyRetryAction::run Action posted");
                mKeyHandler.postDelayed(this::run, RETRY_DELAY);
                mRetryCount++;
            } else {
                TraceLog.log(Log.WARN, TAG, "KeyRetryAction::run Action end");
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_EXT_KEY_MGR_RETRY_COUNT,
                    new Integer[]{result, mRetryCount});
            TraceLog.exitLog();
        }
    }
}
