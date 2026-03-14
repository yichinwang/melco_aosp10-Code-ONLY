/**
 * @file ExternalInputKeyServiceInterfaceManager.java
 * @brief ExternalInputKeyServiceInterfaceManager This class creates a connection with Extended
 * service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jyothi  Anna Johny
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ExternalInputKeyServiceInterfaceManager class creates a connection with
 *        Extended Service class.
 */
public final class ExternalInputKeyServiceInterfaceManager extends
        IExternalInputKeyServiceListener.Stub implements ServiceConnection {

    /**
     * Instance variable for ExternalInputKeyServiceInterfaceManager.
     */
    private static ExternalInputKeyServiceInterfaceManager sInstance
            = null;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of ClimatePropertyPool.
     */
    private ClimatePropertyPool mClimatePropertyPool;

    /**
     * Instance of ClimateProperty.
     */
    private ClimateProperty mExternalKeyInput;

    /**
     * Variable to keep the status of external input key event listener.
     */
    private boolean mIsExternalBackFirstTime = false;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mExtServiceBindStatus = false;


    /**
     * @brief Constructor of ExternalInputKeyServiceInterfaceManager class.
     */
    private ExternalInputKeyServiceInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mClimatePropertyPool = ClimatePropertyPool.getInstance();
        if (mClimatePropertyPool != null) {
            mExternalKeyInput = mClimatePropertyPool.getSeatObservable(Constants.EXTERNAL_BACK_KEY_PRESS);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG,
                    "ClimatePropertyPool not initialized.");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of ExternalInputKeyServiceInterfaceManager.
     * @return Instance of ExternalInputKeyServiceInterfaceManager.
     */
    public static ExternalInputKeyServiceInterfaceManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ExternalInputKeyServiceInterfaceManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }


    /**
     * @brief Method to Bind with Extended service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (mExtSrvManager == null) {
            mContext = context;
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(Constants.BINDER_TYPE, Constants.BINDER_TYPE_VALUE);
            if (context.bindService(extSrvMngIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mExtServiceBindStatus = true;
            } else {
                TraceLog.log(Log.WARN, Constants.TAG,
                        "bind Service not successful.");
            }
        } else {
            if (ScreenConfig.getInstance().isBackHkAllowed()) {
                subscribeExternalKeyPress();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Un Subscribe with External Key Press.
     */
    public void unSubscribeExternalKeyPress() {
        TraceLog.entryLog();
        if (mExtKeyManager != null) {
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Subscribe with External Key Press.
     */
    public void subscribeExternalKeyPress() {
        entryLog();
        KeyPriorityPair backKey = new KeyPriorityPair();
        if (ScreenConfig.getInstance().isBackHkAllowed()) {
            backKey.setKeyCode(EKey.BACK);
            backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);
        }

        // Registering all the key events to external input key library.
        if (mExtKeyManager != null) {
            Runnable subscribeExternalKeysTask = () -> {
                mExtKeyManager.subscribeKeyPress(backKey,
                        ExternalInputKeyServiceInterfaceManager.this);
            };
            Thread subscribeExternalKeysThread = new Thread(subscribeExternalKeysTask);
            subscribeExternalKeysThread.start();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "mExtKeyManager is  null ");
        }
        exitLog();
    }


    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        ExtSrvManager.setBinder(service);
        mExtSrvManager = ExtSrvManager.getInstance();

        IBinder externalKeyInputServiceBinder =
                mExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (externalKeyInputServiceBinder != null) {
            ExternalInputKeyManager.setBinder(externalKeyInputServiceBinder);
            mExtKeyManager = ExternalInputKeyManager.getInstance();
            if (ScreenConfig.getInstance().isBackHkAllowed()) {
                subscribeExternalKeyPress();
            }

        } else {
            TraceLog.log(Log.WARN, Constants.TAG,
                    "externalKeyInputServiceBinder is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief     Listener method for getting external input key press notifications.
     * @param     key : Pressed key name.
     * @param     value : Pressed key action.
     * @param     priority : pressed key priority.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "onKeyCB key "
                + key + " value " + value + " priority " + priority);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_KEYCB, "onKeyCB key "
                + key + " value " + value + " priority " + priority);
        switch (key) {
            case EKey.BACK:
                handleBackKey(value);
                break;
            default:
                TraceLog.log(Log.WARN, Constants.TAG, "External input key event not handled");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     Listener method for getting external input long key press notifications.
     * @param     key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief     Listener method for getting external input short key press notifications.
     * @param     key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind service
     */
    public void unBindService() {
        TraceLog.entryLog();
        if (mContext != null && mExtServiceBindStatus) {
            try {
                mExtSrvManager = null;
                mContext.unbindService(this);
                mExtServiceBindStatus = false;
            } catch (IllegalArgumentException ex) {
                mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_SERVICE_NOT_REGISTERED,
                        "ExternalInputKeyServiceManager");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle mute state on OK key pressed.
     * @param value : value
     */
    public void handleBackKey(int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "handlBackKey value : " + value);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_BACKKEY, value);
        if (value == EKeyAction.SHORT_PRESS || value == EKeyAction.LONG_PRESS) {
            if (mExternalKeyInput != null) {
                mExternalKeyInput.setData(Constants.EXTERNAL_BACK_KEY_PRESS);
            }
        } else if (value == EKeyAction.RELEASE) {
            TraceLog.log(Log.INFO, Constants.TAG, "Key action is RELEASE");
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_BACKKEY, "Key action is RELEASE");
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Key action is PRESS");
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_BACKKEY, "Key action is PRESS");

        }
        TraceLog.exitLog();
    }

}


