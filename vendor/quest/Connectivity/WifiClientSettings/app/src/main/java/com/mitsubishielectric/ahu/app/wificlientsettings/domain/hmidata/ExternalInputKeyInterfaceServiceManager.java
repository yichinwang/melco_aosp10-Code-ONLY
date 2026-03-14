/**
 * @file ExternalInputKeyServiceManager.java
 * @brief Wificlientsettings HMI bind to this class for communicating with the external input key services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu O T
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.util.Log;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class contains the implementations for registering IExternalInputKeyCallbacks.
 */
public class ExternalInputKeyInterfaceServiceManager {
    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private static ExternalInputKeyInterfaceServiceManager sExternalInputKeyServiceManager;
    /**
     * Instance of ExternalKeyRunnableWC
     */
    private final HashMap<Integer, Runnable> mExternalKeyRunnableWc = new HashMap<>();
    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    private IExternalInputKeyServiceListener mExtHmiInputKeyServiceListener;
    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExternalInputKeyManager;
    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Variable to store service bind reference counter.
     */
    private boolean mScreenOnHkUnSub = false;
    /**
     * Variable to store service bind reference counter.
     */
    private boolean mRegHkBtnStatus = false;
    /**
     * Variable to keep instance of handler thread for registering external input keys
     */
    private HandlerThread mKeyHandlerThread;
    /**
     * Variable to keep instance of handler for registering external input keys
     */
    private Handler mKeyHandler;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Instance of WiFiDetailsModel
     */
    private WiFiDetailsModel mWiFiDetailsModel = null;

    /**
     * Variable to store isHkSupportedVehicle boolean value.
     */
    private boolean mSupportedVehicle;

    /**
     *@brief This is the default constructor for ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyInterfaceServiceManager() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, WifiClientSettingsStringConstants.TAG,
                "ExternalInputKeyInterfaceServiceManager entry");
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mKeyHandlerThread = new HandlerThread("ExternalKeyHandlerHmiThread", Process.THREAD_PRIORITY_BACKGROUND);
        mKeyHandlerThread.start();
        mKeyHandler = new Handler(mKeyHandlerThread.getLooper());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting the ExternalInputKeyServiceManager instance.
     * @return ExternalInputKeyServiceManager : return the ExternalInputKeyServiceManager instance.
     */
    public static synchronized ExternalInputKeyInterfaceServiceManager getInstance() {
        TraceLog.entryLog();
        if (sExternalInputKeyServiceManager == null) {
            sExternalInputKeyServiceManager = new ExternalInputKeyInterfaceServiceManager();
        } else {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG, "RadioServiceManager instance is not null");
        }
        TraceLog.exitLog();
        return sExternalInputKeyServiceManager;
    }

    /**
     * @brief This method is called when the extended service connected.
     */
    public void setServiceEventHandler() {
        EikServiceEventHandler eikServiceEventHandler = new EikServiceEventHandler(mWiFiDetailsModel);
        // Initializing ExternalInputKeyEventListener.
        mExtHmiInputKeyServiceListener = new ExternalInputKeyEventListener(eikServiceEventHandler,
                sExternalInputKeyServiceManager);
    }

    /**
     * @brief This method is using to connect with external input key service of Wificlientsettings hmi.
     */
    public void registerHkBackBtn() {
        TraceLog.entryLog();
        mLogUtility.warn(WifiClientSettingsLogIds.WC_EIK_REGISTER_HK,
                WifiClientSettingsHmiConstants.TAG,
                "EIK registerHK");
        // Registering back button action with max priority.
        KeyPriorityPair backKey = new KeyPriorityPair();
        backKey.setKeyCode(EKey.BACK);
        backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        if (mExternalInputKeyManager == null) {
            mExternalInputKeyManager = ExternalInputKeyManager.getInstance();
        }
        // Registering all the key events to external input key library.
        if (mExternalInputKeyManager != null && isHkSupportedVehicle()) {
            mKeyHandler.post(setHkExtRunnable(EKey.BACK, new KeyRetryAction(backKey)));
            mRegHkBtnStatus = true;
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_REGISTER_HKBACKBTN,
                    WifiClientSettingsHmiConstants.TAG,
                    WifiClientSettingsHmiConstants.TAG + "EIKserviceMagr registerHkBackBtn");
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_REGISTER_HKBACKBTN_ETRNL_KEY_NOTCONNECTED,
                    WifiClientSettingsHmiConstants.TAG,
                    "Wificlientsettings HMI external input key service not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to unregister with external input key service of Wificlientsettings hmi.
     */
    public void unRegisterHkBackBtn() {
        //isHkSupportedVehicle();
        // Unregister all the key events to external input key library.
        if (mExternalInputKeyManager != null && isHkSupportedVehicle()) {
            mExternalInputKeyManager.unsubscribeKeyPress(EKey.BACK, mExtHmiInputKeyServiceListener);
            removeHkExtRetry(EKey.BACK);
            mRegHkBtnStatus = false;
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_UNREGISTER_HKBACKBTN,
                    "EIKserviceMagr unRegisterHkBackBtn",
                    WifiClientSettingsHmiConstants.TAG + "EIKserviceMagr unRegisterHkBackBtn");
            mLogUtility.info(WifiClientSettingsLogIds
                    .EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_DISCONNECTED);

        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_UNREGISTER_HKBACKBTN_ETRNL_KEY_NOTCONNECTED,
                    WifiClientSettingsHmiConstants.TAG,
                    "Wificlientsettings HMI external input key service not disconnected");
        }
    }

    /**
     * @brief This method is using to notifyScreenOffStatus
     */
    public void notifyScreenOffStatus(boolean screenStatus) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "notifyScreenOffStatus " + screenStatus,
                WifiClientSettingsHmiConstants.TAG + "notifyScreenOffStatus " + screenStatus);
        if (!screenStatus) {
            if (mRegHkBtnStatus) {
                getInstance().unRegisterHkBackBtn();
                mScreenOnHkUnSub = true;
            }
        } else {
            if (mScreenOnHkUnSub) {
                getInstance().registerHkBackBtn();
                mScreenOnHkUnSub = false;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is using to notifyScreenOffStatus
     */
    public void onExtServiceConnected(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "onExtServiceConnected setcontext",
                WifiClientSettingsHmiConstants.TAG + "onExtServiceConnected setcontext");
        TraceLog.exitLog();
    }

    /**
     * @brief Get Instance of WiFiDetailsModel
     * @param mWifiDetailsModel : Instance of WiFiDetailsModel.
     */
    public void addMainModelNotifyListener(WiFiDetailsModel mWifiDetailsModel) {
        TraceLog.entryLog();
        mWiFiDetailsModel = mWifiDetailsModel;
        setServiceEventHandler();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get HK supported vehicle status
     */
    private boolean isHkSupportedVehicle() {
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "VehicleModel,SceeenSize" + WifiClientSettingsUtilities.getVehicleModel()
                        + "," + WifiClientSettingsUtilities.getScreenSize(mContext),
                WifiClientSettingsHmiConstants.TAG + "VehicleModel,SceeenSize"
                        + WifiClientSettingsUtilities.getVehicleModel()
                        + "," + WifiClientSettingsUtilities.getScreenSize(mContext));
        if (WifiClientData.getVehicleModel().equals("")) {
            WifiClientData.setVehicleModel(WifiClientSettingsUtilities.getVehicleModel());
        } else {
            // Do Nothing
        }
        if (WifiClientData.getVehicleModel().equals(WifiClientSettingsHmiConstants.VEHICLE_DS)
                && WifiClientSettingsUtilities.getScreenSize(mContext)
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    "EIKserviceMagr isHkSupportedVehicle true",
                    WifiClientSettingsHmiConstants.TAG
                            + "EIKserviceMagr isHkSupportedVehicle true");
            mSupportedVehicle = true;
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    "EIKserviceMagr isHkSupportedVehicle false",
                    WifiClientSettingsHmiConstants.TAG
                            + "EIKserviceMagr isHkSupportedVehicle false");
            mSupportedVehicle = false;
        }
        return mSupportedVehicle;
    }

    /**
     * @brief Function to store WC external key runnable
     * @param key : external key value
     * @param runnable : instance of runnable to be stored
     * @return : stored instance of runnable
     */
    private Runnable setHkExtRunnable(int key, Runnable runnable) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_SET_HKEXT_RUNNABLE,
                "setHkExtRunnable",
                WifiClientSettingsHmiConstants.TAG
                        + "setHkExtRunnable--> " + key);
        if (runnable != null) {
            mExternalKeyRunnableWc.put(key, runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setHkExtRunnable runnable IS NULL");
        }
        TraceLog.exitLog();
        return runnable;
    }

    /**
     * @brief Function to remove media external key retry
     * @param key : external key value
     */
    private void removeHkExtRetry(int key) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_REMOVE_HKEXT_RETRY,
                "removeHkExtRetry",
                WifiClientSettingsHmiConstants.TAG
                        + "removeHkExtRetry--> " + key);
        Runnable runnable = mExternalKeyRunnableWc.get(key);
        if (runnable != null) {
            mKeyHandler.removeCallbacks(runnable);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "removeHkExtRetry runnable IS NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to key retry action
     */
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
            mRetryCount = 0;
        }

        @Override
        public void run() {
            TraceLog.entryLog();
            int result = mExternalInputKeyManager.subscribeKeyPress(mKeyPriorityPair,
                    mExtHmiInputKeyServiceListener);
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_KEYRETRY_ACTION,
                    "retry",
                    WifiClientSettingsHmiConstants.TAG
                            + "retry"
                            + mKeyPriorityPair.getKeyCode() + " ," + result + mRetryCount);
            mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_KEYRETRY_ACTION_RUNKEY,
                    "KeyRetryAction::run key",
                    WifiClientSettingsHmiConstants.TAG
                            + "KeyRetryAction::run key:"
                            + mKeyPriorityPair.getKeyCode() + "result :" + result + "count: " + mRetryCount);
            if (result != SUBSCRIBE_SUCCESS && mRetryCount < RETRY_THRESHOLD) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_EIK_KEYRETRY_ACTION_RUN_ACTION_POSTED,
                        WifiClientSettingsHmiConstants.TAG,
                        "KeyRetryAction::run Action posted");
                mKeyHandler.postDelayed(this::run, RETRY_DELAY);
                mRetryCount++;
            }
            TraceLog.exitLog();
        }
    }
}