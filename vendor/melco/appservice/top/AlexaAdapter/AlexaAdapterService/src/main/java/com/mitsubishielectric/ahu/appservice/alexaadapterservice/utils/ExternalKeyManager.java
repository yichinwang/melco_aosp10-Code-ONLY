/**
 * @file        AlexaExternalKeyManager.java
 * File used for handling external input key events.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

import java.util.HashMap;

/**
 * Single ton class used to manage external input key events.
 */
public class ExternalKeyManager {

    /**
     * Variable to store the singleton instance of {@link ExternalKeyManager}.
     */
    private static ExternalKeyManager sExternalKeyManager;

    /**
     * Variable to store the value of the alexa source priority.
     */
    private static final int ALEXA_PRIORITY = 75;

    /**
     * Variable used to store the instance of external input key manager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of external key service manager.
     */
    private ExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    /**
     * Hash map to keep external key runnable for short press
     */
    private final HashMap<Integer, Runnable> mExternalKeyShortPressRunnable = new HashMap<>();

    /**
     * Hash map to keep external key runnable for long press
     */
    private final HashMap<Integer, Runnable> mExternalKeyRunnableLongPress = new HashMap<>();

    /**
     * Instance of Handler
     */
    private final Handler mHandler;

    /**
     * Variable to keep instance of handler for registering external input keys
     */
    private final Handler mKeyHandler;

    /**
     * Variable to store the instance of log utility.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the value of the HK type.
     */
    private int mHardKeyType = -1;

    /**
     * Variable to handle alexa source subscribe status.
     */
    private boolean mIsAlexaSourceSubscribed = false;

    /**
     * Variable to handle Alexa vr subscribe status.
     */
    private boolean mIsAlexaVrSubscribed = false;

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
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "EXTERNAL KEY extSrvManager object is null");
        }
    };

    /**
     * Constructor of ExternalKeyManager.
     */
    private ExternalKeyManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
        HandlerThread keyHandlerThread = new HandlerThread("ExternalKeyHandlerThread",
                Process.THREAD_PRIORITY_BACKGROUND);
        keyHandlerThread.start();
        mKeyHandler = new Handler(keyHandlerThread.getLooper());
        mHandler = new Handler(keyHandlerThread.getLooper());
    }

    /**
     * Method used to get the singleton instance of {@link ExternalKeyManager}
     * @return single ton instance of {@link ExternalKeyManager}
     */
    public static synchronized ExternalKeyManager getInstance() {
        if (sExternalKeyManager == null) {
            sExternalKeyManager = new ExternalKeyManager();
        }
        return sExternalKeyManager;
    }

    /**
     * Method to initialize Media Power Manager
     */
    public void init(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener inputKeyServiceListener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_INIT);
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder externalInputKeyService
                    = extSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
            setBinder(externalInputKeyService);
            //Create and EIK callback listener once
            if (mExternalInputKeyServiceListener == null) {
                mExternalInputKeyServiceListener = new ExternalInputKeyServiceListener();
                mExternalInputKeyServiceListener.registerEikServiceCallbackListener(inputKeyServiceListener);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "ExternalKeyManager init inputKeyServiceListener");
        }
    }

    /**
     * Method used to set the binder object of ExternalInputKeyManager.
     * @param binder : binder object.
     */
    public void setBinder(IBinder binder) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_SET_BINDER);
        if (binder == null) {
            if (mHandler != null) {
                mHandler.postDelayed(mCheckExternalKeyManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "mHandler is null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "ExternalKeyManager setBinder null");
            mHandler.removeCallbacks(mCheckExternalKeyManagerBinderAction);
            ExternalInputKeyManager.setBinder(binder);
            mExtKeyManager = ExternalInputKeyManager.getInstance();
        }
    }

    /**
     * Method used to subscribe key press.
     */
    public void subscribePhoneKeyPress(boolean isAlexaSessionActive) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_SUBSCRIBE_PHONE_KEY_PRESS);
        if (mExtKeyManager != null) {
            KeyPriorityPair pair = new KeyPriorityPair();
            pair.setKeyCode(EKey.PHONE_ANSWER);
            int priority = isAlexaSessionActive ? EKeyPriority.PRIORITY_INTERRUPT
                    : EKeyPriority.PRIORITY_RESIDENT;
            pair.setKeyPrio(priority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.PHONE_ANSWER, new KeyRetryAction(pair)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.PHONE_ANSWER, new KeyRetryAction(EKey.PHONE_ANSWER)));
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "ExternalKeyManager subscribeKeyPress mExtKeyManager");
        }
    }

    /**
     * Method used to subscribe key press.
     */
    public void subscribeVoiceRecognitionKeyPress(boolean isAlexaSessionActive) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_SUBSCRIBE_VOICE_KEY_PRESS);
        if (mExtKeyManager != null) {
            KeyPriorityPair seekUp = new KeyPriorityPair();
            seekUp.setKeyCode(EKey.VOICE_RECOGNITION);
            int priority = isAlexaSessionActive ? EKeyPriority.PRIORITY_RESIDENT
                    : EKeyPriority.PRIORITY_INTERRUPT;
            seekUp.setKeyPrio(priority);
            mKeyHandler.post(setShortPressExtRunnable(EKey.VOICE_RECOGNITION, new KeyRetryAction(seekUp)));
            mKeyHandler.post(setLongPressExtRunnable(EKey.VOICE_RECOGNITION,
                    new KeyRetryAction(EKey.VOICE_RECOGNITION)));
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "ExternalKeyManager subscribeVoiceRecognitionKeyPress mExtKeyManager");
        }
    }

    /**
     * Method to subscribe to the browse external key events.
     */
    public void subscribeHardKeyForAlexaSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_SUBSCRIBE_HK_FOR_ALEXA_SOURCE,
                mIsAlexaSourceSubscribed);
        if (!mIsAlexaSourceSubscribed) {
            mIsAlexaSourceSubscribed = true;
            int priority = EKeyPriority.PRIORITY_RESIDENT;
            subscribeToKey(EKey.TUNE_SCROLL, priority);
            subscribeToKey(EKey.PRESET, priority);
            subscribeToKey(EKey.SEEK_UP, priority);
            subscribeToKey(EKey.SEEK_DOWN, priority);
            subscribeToKey(EKey.LEFT, priority);
            subscribeToKey(EKey.RIGHT, priority);
        }
    }

    /**
     * Method to subscribe to the browse external key events.
     */
    public void unSubscribeHardKeyForAlexaSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_UNSUBSCRIBE_HK_FOR_ALEXA_SOURCE,
                mIsAlexaSourceSubscribed);
        removeShortPressExtRetry(EKey.TUNE_SCROLL);
        removeShortPressExtRetry(EKey.PRESET);
        removeShortPressExtRetry(EKey.SEEK_UP);
        removeShortPressExtRetry(EKey.SEEK_DOWN);
        removeShortPressExtRetry(EKey.LEFT);
        removeShortPressExtRetry(EKey.RIGHT);
        if (mExtKeyManager != null) {
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PRESET, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.LEFT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.RIGHT, mExternalInputKeyServiceListener);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "ExternalInputKeyManager unSubscribeHardKeyForAlexaSource is null");
        }
        mIsAlexaSourceSubscribed = false;
    }

    /**
     * Method to handle alexa vr HK subscription.
     */
    public void subscribeHardKeyForAlexaVr() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_SUBSCRIBE_HK_FOR_ALEXA_VR,
                mIsAlexaVrSubscribed);
        if (!mIsAlexaVrSubscribed) {
            mIsAlexaVrSubscribed = true;
            unSubscribeHardKeyForAlexaSource();
            int priority = EKeyPriority.PRIORITY_INTERRUPT;
            subscribeToKey(EKey.BACK, priority);
            subscribeToKey(EKey.BROWSE_ENTER, priority);
            subscribeToKey(EKey.MODE_ADVANCE, priority);
            mHandler.post(() -> {
                subscribeToKey(EKey.TUNE_SCROLL, priority);
                subscribeToKey(EKey.PRESET, priority);
                subscribeToKey(EKey.SEEK_UP, priority);
                subscribeToKey(EKey.SEEK_DOWN, priority);
                subscribeToKey(EKey.LEFT, priority);
                subscribeToKey(EKey.RIGHT, priority);
            });
            int lowInterruptPriority = priority - 10;
            subscribeToKey(EKey.PHONE_HANGUP, lowInterruptPriority);
            subscribeToKey(EKey.PHONE, lowInterruptPriority);
            if (getHybridKeyType() != Constants.INVALID_VALUE) {
                subscribeToKey(getHybridKeyType(), lowInterruptPriority);
            }
        }
    }


    /**
     * Method to handle alexa vr HK unSubscription.
     * @param subscribeHybridButton : true if subscribe hybrid button event.
     */
    public void unSubscribeHardKeyForAlexaVr(boolean subscribeHybridButton) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_UNSUBSCRIBE_HK_FOR_ALEXA_VR,
                mIsAlexaVrSubscribed);
        removeShortPressExtRetry(EKey.BACK);
        removeShortPressExtRetry(EKey.TUNE_SCROLL);
        removeShortPressExtRetry(EKey.BROWSE_ENTER);
        removeShortPressExtRetry(EKey.PRESET);
        removeShortPressExtRetry(EKey.MODE_ADVANCE);
        removeShortPressExtRetry(EKey.SEEK_UP);
        removeShortPressExtRetry(EKey.SEEK_DOWN);
        removeShortPressExtRetry(EKey.LEFT);
        removeShortPressExtRetry(EKey.RIGHT);
        removeShortPressExtRetry(EKey.PHONE_HANGUP);
        removeShortPressExtRetry(EKey.PHONE);
        if (getHybridKeyType() != Constants.INVALID_VALUE) {
            removeShortPressExtRetry(getHybridKeyType());
        }
        if (mExtKeyManager != null) {
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PRESET, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.MODE_ADVANCE, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_UP, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.SEEK_DOWN, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.LEFT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.RIGHT, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PHONE_HANGUP, mExternalInputKeyServiceListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.PHONE, mExternalInputKeyServiceListener);
            if (getHybridKeyType() != Constants.INVALID_VALUE) {
                mExtKeyManager.unsubscribeKeyPress(getHybridKeyType(), mExternalInputKeyServiceListener);
            }
        }
        if (subscribeHybridButton) {
            mKeyHandler.post(() -> {
                subscribePhoneAndVoice();
                if (AlexaAudioModeManager.getInstance().isAlexaSourceActive()) {
                    subscribeHardKeyForAlexaSource();
                }
            });
        }
        mIsAlexaVrSubscribed = false;
    }

    /**
     * Method to subscribe to a key pair.
     * @param key : key for EIK.
     * @param priority : priority.
     */
    private void subscribeToKey(int key, int priority) {
        KeyPriorityPair priorityPair = new KeyPriorityPair();
        priorityPair.setKeyCode(key);
        priorityPair.setKeyPrio(priority);
        mKeyHandler.post(setShortPressExtRunnable(key, new KeyRetryAction(priorityPair)));
    }

    /**
     * Function to store short press external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setShortPressExtRunnable(int key, Runnable runnable) {
        if (runnable != null) {
            mExternalKeyShortPressRunnable.put(key, runnable);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "setShortPressExtRunnable runnable is null");
        }
        return runnable;
    }

    /**
     * Function to store long press external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setLongPressExtRunnable(int key, Runnable runnable) {
        if (runnable != null) {
            mExternalKeyRunnableLongPress.put(key, runnable);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "setLongPressExtRunnable runnable is null");
        }
        return runnable;
    }

    /**
     * @brief Function to remove short press external key runnable
     * @param key : external key value
     */
    private void removeShortPressExtRetry(int key) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EXT_KEY_MGR_REM_SHT_EXT_RUNN, key);
        Runnable runnable = mExternalKeyShortPressRunnable.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "removeShortPressExtRetry runnable IS NULL");
        }
    }

    /**
     * Method to subscribe to the phone answer and voice recognition.
     */
    public void subscribePhoneAndVoice() {
        if (getHybridKeyType() != Constants.INVALID_VALUE) {
            subscribeToKey(getHybridKeyType(), ALEXA_PRIORITY);
        }
    }

    /**
     * Method to get the current hard key type.
     * @return type of the HK.
     */
    private int getHybridKeyType() {
        int key = EKey.VOICE_RECOGNITION;
        if (mHardKeyType == -1) {
            AlexaVehicleConfigManager vehicleConfigManager = AlexaVehicleConfigManager.getInstance();
            VehicleConfig vehicleConfig = vehicleConfigManager.getVehicleConfiguration();
            String vehicleModel = "";
            if (vehicleConfig != null) {
                boolean isUniqueCoreSteeringWheel = vehicleConfig.isIsUniqueCoreSteeringWheel();
                int modelYear = vehicleConfig.getModelYear();
                vehicleModel = vehicleConfig.getVehicleModel();
                if (modelYear == Constants.MODEL_YEAR_25) {
                    //code for Gen5 25 model
                    if (isUniqueCoreSteeringWheel
                            || Constants.VehicleModelString.DT.equals(vehicleModel)) {
                        key = EKey.PHONE_ANSWER;
                    }
                } else if (isUniqueCoreSteeringWheel) {
                    key = EKey.PHONE_ANSWER;
                } else {
                    AlexaAdapterLog.log("getHybridKeyType :", vehicleModel
                            + "isUniqueCoreSteeringWheel" + isUniqueCoreSteeringWheel);
                }
                mHardKeyType = key;
            } else {
                key = Constants.INVALID_VALUE;
            }
        } else {
            key = mHardKeyType;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_GET_HYBRID_KEY_TYPE, key);
        return key;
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
         * This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(KeyPriorityPair keyPriorityPair) {
            mLongPressKey = Constants.INVALID_VALUE;
            mKeyPriorityPair = keyPriorityPair;
            mRetryCount = Constants.DEFAULT_INT_VALUE_ZERO;
        }

        /**
         * This is the default constructor for KeyRetryAction.
         */
        public KeyRetryAction(int key) {
            mKeyPriorityPair = null;
            mLongPressKey = key;
            mRetryCount = Constants.DEFAULT_INT_VALUE_ZERO;
        }

        @Override
        public void run() {
            int result = Constants.DEFAULT_INT_VALUE_ZERO;
            if (mKeyPriorityPair != null) {
                result =  mExtKeyManager.subscribeKeyPress(mKeyPriorityPair, mExternalInputKeyServiceListener);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                        "KeyRetryAction::run key:"
                        + mKeyPriorityPair.getKeyCode() + "result :" + result + "count: " + mRetryCount);
            } else if (mLongPressKey != Constants.INVALID_VALUE) {
                result = mExtKeyManager.subscribeKeyLongPress(mLongPressKey, mExternalInputKeyServiceListener);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                        "Longpresskey::run key:"
                        + mLongPressKey + "result :" + result + "count: " + mRetryCount);
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                        "register keys else case not hadled");
            }

            if (result != SUBSCRIBE_SUCCESS && mRetryCount < RETRY_THRESHOLD) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                        "KeyRetryAction::run Action posted");
                mKeyHandler.postDelayed(this, RETRY_DELAY);
                mRetryCount++;
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                        "KeyRetryAction::run Action end");
            }
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_EIK_MANAGER_RUNNABLE_ACTION,
                    "KeyRetryAction retry count" + mRetryCount + "result" + result);
        }
    }
}
