/**
 * @file      ExternalInputKeyServiceManager.java
 * @brief     Media HMI bind to this class for communicating with the external input key services.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class contains the implementations for registering IPersonalAccountKeyCallbacks.
 */
public class ExternalInputKeyServiceManager {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private static ExternalInputKeyServiceManager sExternalInputKeyServiceManager;

    /**
     * Member variable for keeping array of external input key callback listeners.
     */
    private final RemoteCallbackList<IPersonalAccountKeyCallback> mExternalInputKeyCallbackList
            = new RemoteCallbackList<>();

    /**
     * Variable to store visibility of personal account hmi
     */
    private boolean mIsPersonalAccountHmiVisible = false;

    /**
     * Variable to store visibility of personal account hmi
     */
    private boolean mIsRegisterRequestHasSent = false;

    /**
     * Variable to store subscribed status of back key
     */
    private boolean mIsBackKeySubscribed = false;

    /**
     * Variable to store whether the back key is to be subscribed or not
     */
    private boolean mShouldSubscribeBackKey = false;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    private ExternalInputKeyManager mExtKeyManager = ExternalInputKeyManager.getInstance();

    /**
     * Instance of ExternalInputKeyEventListener.
     */
    private IExternalInputKeyServiceListener mInputKeyEventListener;

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store instance of ISStateChangeListener
     */
    private ISStateChangeListener mIsStateChangeListener;

    /**
     * Variable to store instance of mIsStateWindowChangeListener
     */
    private ISystemUiWindowsListener mIsStateWindowChangeListener;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Variable to store context
     */
    private Context mContext;

    /**
     * @brief  This method is called for getting the ExternalInputKeyServiceManager instance.
     * @return ExternalInputKeyServiceManager : return the ExternalInputKeyServiceManager instance.
     */
    public static synchronized ExternalInputKeyServiceManager getInstance() {
        if (sExternalInputKeyServiceManager == null) {
            synchronized (PersonalAccountManager.class) {
                if (sExternalInputKeyServiceManager == null) {
                    sExternalInputKeyServiceManager = new ExternalInputKeyServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.WARN, PersonalAccountServiceConstants.TAG, "personal account service manager instance"
                    + " is not null");
        }
        return sExternalInputKeyServiceManager;
    }

    /**
     * @brief Method to set context
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     *@brief This method is called to set external input key listener
     */
    public void setExternalInputKeyListener() {
        ExternalInputKeyServiceHandler externalInputKeyServiceHandler = new
                ExternalInputKeyServiceHandler(this);
        ExternalInputKeyEventListener externalInputKeyEventListener
                = new ExternalInputKeyEventListener(externalInputKeyServiceHandler, this);
        mInputKeyEventListener = externalInputKeyEventListener.getExternalInputKeyServiceListener();
        mAvailabilityChangeListener = externalInputKeyEventListener.getInfotainmentServiceListener();
        mIsStateChangeListener = externalInputKeyEventListener.getIsStateChangeListener();
        mIsStateWindowChangeListener = externalInputKeyEventListener.getIsWindowChangeListener();
        PersonalAccountInfotainmentStateManager.getInstance().init(mContext,
                new PersonalAccountInfotainmentStateManager.IPersonalAccountInfotainmentStateManagerListener() {
                    /**
                     * @brief Service connected callback.
                     */
                    @Override
                    public void onConnected() {
                        PersonalAccountInfotainmentStateManager.getInstance()
                                .subscribeAvailability(mAvailabilityChangeListener);
                        PersonalAccountInfotainmentStateManager.getInstance()
                                .subscribeStateChange(mIsStateChangeListener);
                        PersonalAccountInfotainmentStateManager.getInstance()
                                .subscribeSystemUiWindowChange(mIsStateWindowChangeListener);

                    }
                });
    }

    /**
     * @brief This method is using to connect with external input key service.
     */
    public void registeringExternalKeyInputService() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_REGISTER_ENTRY);
        if (!mIsRegisterRequestHasSent) {
            mIsRegisterRequestHasSent = true;
            int maxNumberOfRetry = 3;

            // Registering browse enter key press with max priority.
            KeyPriorityPair browseEnterKey = new KeyPriorityPair();
            browseEnterKey.setKeyCode(EKey.BROWSE_ENTER);
            browseEnterKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

            // Registering turn knob rotation with max priority.
            KeyPriorityPair scrollKey = new KeyPriorityPair();
            scrollKey.setKeyCode(EKey.TUNE_SCROLL);
            scrollKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

            // Registering all the key events to external input key library.
            if (mExtKeyManager != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTNL_INPUT_MNGR_REGISTER_SERVICE_CONNECTED);

                trySubscribeKey(browseEnterKey, maxNumberOfRetry);
                trySubscribeKey(scrollKey, maxNumberOfRetry);

            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTNL_INPUT_MNGR_REGISTER_SERVICE_DISCONNECTED);
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_REGISTER_EXTRNL_KEY_INPUT_TUNR_KNOB_REGSTR_REQ_HAS_SENT);
        }
    }

    /**
     * @brief This method is using to connect with back key service.
     */
    public void registeringBackKeyInputService() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_REGISTER_ENTRY);
        int maxNumberOfRetry = 3;

        // Registering back key press with max priority.
        KeyPriorityPair backKey = new KeyPriorityPair();
        backKey.setKeyCode(EKey.BACK);
        backKey.setKeyPrio(EKeyPriority.PRIORITY_FOREGROUND);

        // Registering back key events to external input key library.
        if (mExtKeyManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTNL_INPUT_MNGR_REGISTER_SERVICE_CONNECTED);
            trySubscribeKey(backKey, maxNumberOfRetry);
            mIsBackKeySubscribed = true;
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_EXTNL_INPUT_MNGR_REGISTER_SERVICE_DISCONNECTED);
        }
    }

    /**
     * @brief Method to try subscribe key
     * @param keyPriorityPair : Instance of keyPriorityPair
     * @param numberOfRetry : Number of max retry
     */
    private void trySubscribeKey(KeyPriorityPair keyPriorityPair, int numberOfRetry) {
        int subscribeStatus = mExtKeyManager.subscribeKeyPress(keyPriorityPair, mInputKeyEventListener);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_STATUS, subscribeStatus);
        mLogUtility
                .info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_RETRY_COUNT, numberOfRetry);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_PAIR,
                keyPriorityPair.getKeyCode());
        if (subscribeStatus == Error.ERR_SUCCESS) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_SUCCESS,
                    keyPriorityPair.getKeyCode());
        } else if (subscribeStatus == Error.ERR_FAILED) {
            if ((numberOfRetry <= 0)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_FAILED,
                        keyPriorityPair.getKeyCode());
            } else {
                numberOfRetry--;
                trySubscribeKey(keyPriorityPair, numberOfRetry);
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_RETRY);
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_EXTNL_INPUT_MNGR_TRY_SUBS_KEY_INVALID);
        }
    }

    /**
     * @brief This method is using to unregister with external input key service.
     */
    public void unRegisteringExternalKeyInputService() {
        // Unregister all the key events to external input key library.
        if (mExtKeyManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_SERVICE_DISCONNECTED);
            mExtKeyManager.unsubscribeKeyPress(EKey.BROWSE_ENTER, mInputKeyEventListener);
            mExtKeyManager.unsubscribeKeyPress(EKey.TUNE_SCROLL, mInputKeyEventListener);
            mIsRegisterRequestHasSent = false;
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_SERVICE_NOT_DISCONNECTED);
        }
    }

    /**
     * @brief This method is using to unregister with back key service.
     */
    public void unRegisteringBackKeyInputService() {
        // Unregister back key events to external input key library.
        if (mExtKeyManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_SERVICE_DISCONNECTED);
            mExtKeyManager.unsubscribeKeyPress(EKey.BACK, mInputKeyEventListener);
            mIsBackKeySubscribed = false;
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_SERVICE_NOT_DISCONNECTED);
        }
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  keyCallback : instance of IPersonalAccountKeyCallback.
     */
    public void registerAsyncExternalInputKeyCallBack(IPersonalAccountKeyCallback keyCallback) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_EXTNL_INPUT_MNGR_REGISTER_ASYNC_CALLBACK_ENTRY);
        mExternalInputKeyCallbackList.register(keyCallback);
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  keyCallback : instance of IPersonalAccountKeyCallback.
     */
    public void unregisterAsyncExternalInputKeyCallBack(IPersonalAccountKeyCallback keyCallback) {
        if (keyCallback != null) {
            mExternalInputKeyCallbackList.unregister(keyCallback);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_ASYNC_CALLBACK_AIDL_PARM_NOT_NULL);
        } else {
            mExternalInputKeyCallbackList.kill();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_UNREGISTER_ASYNC_CALLBACK_AIDL_PARM_NULL);
        }
    }

    /**
     * @brief  This method called for begin broadcast.
     * @return int : returns registered broadcast count.
     */
    int beginBroadcast() {
        return mExternalInputKeyCallbackList.beginBroadcast();
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishBroadcast() {
        mExternalInputKeyCallbackList.finishBroadcast();
    }

    /**
     * @brief This method is called to set the personal account hmi status.
     */
    public void setPersonalAccountHmiStatus(boolean isPersonalAccountHmiVisible) {
        mIsPersonalAccountHmiVisible = isPersonalAccountHmiVisible;
    }

    /**
     * @brief This method will call when screen on.
     */
    public void onScreenOnEvent() {
        // Checking the method status whether personal account hmi is visible or not.
        if (mIsPersonalAccountHmiVisible) {
            registeringExternalKeyInputService();
        }
        // Checking if the back key needs to be subscribed or not.
        if (mShouldSubscribeBackKey) {
            registeringBackKeyInputService();
            mShouldSubscribeBackKey = false;
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_SCREEN_ONEVENT_NO_NEED_TO_SUBS_BACK_KEY);
        }
    }

    /**
     * @brief This method will call when screen off.
     */
    public void onScreenOffEvent() {
        mLogUtility.warn(PersonalAccountLogUtilityConstants
                .EXTNL_INPUT_KEY_SERVICE_MNGR_SCREEN_OFF_EVENT_PAHMI_VISIBLE, mIsPersonalAccountHmiVisible);
        // Checking the method status whether personal account hmi is visible or not.
        if (mIsPersonalAccountHmiVisible) {
            unRegisteringExternalKeyInputService();
        }
        // Checking the subscribed status of back key.
        if (mIsBackKeySubscribed) {
            unRegisteringBackKeyInputService();
            mShouldSubscribeBackKey = true;
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_EXTNL_INPUT_MNGR_SCREEN_OFF_EVENT_BACK_KEY_NOT_SUBS);
        }
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IPersonalAccountKeyCallback> getExternalInputKeyCallbackList() {
        return mExternalInputKeyCallbackList;
    }
}
