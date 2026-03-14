/**
 * @file        PhoneServiceInterface.java
 * @brief       This file contains the phone service interface method implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nimitha
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief   Implementation for PhoneServiceInterface class.
 *          PhoneServiceInterface contains the implementations required for the communication
 *          with service.
 */
public class PhoneServiceInterface {

    /**
     * variable to store object of PhoneServiceInterface
     */
    private static PhoneServiceInterface sPhoneServiceInterface = null;

    /**
     * Repeating message used in tracelog
     */
    private static final String LOG_MSG_SERVICE_NULL = "mPhoneService is null";
    private static final String LOG_MSG_EXCEPTION = "Exception occurred!!";
    private static final String LOG_MSG_CALLDATA_NULL = "callData value is null";
    private static final String LOG_MSG_CALL_ID = "callId: ";
    private static final String LOG_MSG_HOLDCALLNUMBER_NULL = "holdCallNumber is null";

    /**
     * if phone service is connected this flag will became true.
     */
    private static boolean sPhoneServiceConnected = false;

    /**
     * variable to store object of PhoneServiceEventListener
     */
    private final PhoneServiceEventListener mPhoneServiceEventListener;

    /**
     * variable to store object of PhoneServiceVehicleEventListener
     */
    private final PhoneServiceVehicleEventListener mPhoneServiceVehicleListener;

    /**
     * variable to store object of PhoneServiceEventHandler
     */
    private final PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * variable to store object of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mCallbackManager;

    /**
     * Interface instance of IPhone service
     */
    private IPhoneService mPhoneService;

    /**
     * Service connection object to connect the phone
     */
    private PhoneServiceConnection mServiceConnection = null;

    /**
     * Variable for storing list of ContactEntry.
     */
    private List<ContactEntry> mContactsList = new ArrayList<>();

    /**
     * Variable for storing list of RecentData.
     */
    private List<RecentData> mRecentsList = new ArrayList<>();

    /**
     * @brief Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to denote the instance of Context.
     */
    private Context mContext;

    /**
     * Variable to denote bind success or not.
     */
    private boolean mBindSuccess = false;

    /**
     * Variable to denote bind requested or not.
     */
    private boolean mBindRequested = false;

    /**
     * Variable to denote unbind completed or not.
     */
    private boolean mUnbindComplete = false;

    /**
     * Variable to denote status of scroll knob service requested status
     */
    private boolean mIsScrollKnobRegisterReqFailed = false;

    /**
     * @brief Implementation for PhoneServiceConnection class.PhoneServiceConnection contains the
     *        implementations required for interfacing the communication with service.
     */
    private class PhoneServiceConnection implements ServiceConnection {

        /** @brief This function is called when a connection to the Service has been established,
         *         with the of the communication channel to the Service.
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        private void processOnServiceConnected(IBinder service) {
            TraceLog.entryLog();
            mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_ON_SERVICE_CONNECTED,
                    "onServiceConnected!!");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneServiceConnected");
            setPhoneServiceObject(IPhoneService.Stub.asInterface(service));
            setPhoneServiceConnected(true);
            mBindSuccess = true;
            try {
                mPhoneService.registerCallbacks(mPhoneServiceEventListener);
                mPhoneService.registerVehicleCallbacks(mPhoneServiceVehicleListener);
                PhoneBaseModel.getInstance().setProductEnabledStatus(mPhoneService.getProductEnabledStatus());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mUnbindComplete: "
                        + mUnbindComplete);
                mLogUtility.info(PhoneHmiLogIds.PSI_ON_SC_UNBINDCOMPLETE_STATUS, mUnbindComplete);
                if (mUnbindComplete) {
                    notifyRebindStatus();
                    mUnbindComplete = false;
                }

                if (DeviceServiceInterface.getDeviceServiceConnected()) {
                    notifyBindStatus();
                }
                if (mIsScrollKnobRegisterReqFailed) {
                    mPhoneService.registerTuneKnobScrollKey();
                } else {
                    // Do Nothing
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog("processOnServiceConnected:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceConnected!!");
            handleServiceConnection(true, service);
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceDisconnected Device!!");
            handleServiceConnection(false, null);
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         */
        private void processOnServiceDisconnected() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceDisconnected!! Phone");
            mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_ON_SERVICE_DISCONNECTED,
                    "onServiceDisconnected phone service!!");
            try {
                //Added null check as part of crash issue fix.
                if (mPhoneService != null) {
                    mPhoneService.unregisterCallbacks(mPhoneServiceEventListener);
                    mPhoneService.unregisterVehicleCallbacks(mPhoneServiceVehicleListener);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                }
                setPhoneServiceConnected(false);
                mBindSuccess = false;
                mBindRequested = false;
                //setPhoneServiceObject(null);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "trying to rebind  Phone Service");
                //rebinding service
                bindService(mContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("processOnServiceDisconnected:RemoteException", e);
            }
        }

        /**
         * @brief Method to notify bind success
         * @param connectionStatus : PSI service connection status
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        private synchronized void handleServiceConnection(boolean connectionStatus, IBinder service) {
            if (connectionStatus) {
                processOnServiceConnected(service);
                //while service connected update the market area to all the views
                int marketType = getMarketArea();
                HashMap<String, Integer> marketTypeHashMap = new HashMap<>();
                marketTypeHashMap.put(PhoneHmiConstants.KEY_MARKET_TYPE, marketType);
                mCallbackManager.notifyStatus(PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE, marketTypeHashMap);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_MARKET_TYPE_UPDATED, marketType);
            } else {
                processOnServiceDisconnected();
            }
        }

        /**
         * @brief Method to notify bind success
         */
        private void notifyBindStatus() {
            TraceLog.entryLog();

            HashMap<String, Boolean> hashMap = new HashMap<>();
            Boolean bindStatus = true;
            hashMap.put(PhoneHmiConstants.KEY_SERVICE_BIND_DATA, bindStatus);

            Message msg = mPhoneServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS, hashMap);
            mPhoneServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify rebind success
         */
        private void notifyRebindStatus() {
            TraceLog.entryLog();

            HashMap<String, Integer> hashMap = new HashMap<>();
            Integer boundService = PhoneHmiConstants.SERVICE_BIND_PHONE;
            hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, boundService);

            Message msg = mPhoneServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE, hashMap);
            mPhoneServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief PhoneServiceInterface constructor
     */
    private PhoneServiceInterface() {
        mCallbackManager = PhoneCallbackManagerModel.getInstance();
        mPhoneServiceEventHandler = new PhoneServiceEventHandler(mCallbackManager);
        mPhoneServiceEventListener = new PhoneServiceEventListener(mPhoneServiceEventHandler);
        mPhoneServiceVehicleListener = new PhoneServiceVehicleEventListener(mPhoneServiceEventHandler);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get the singleton instance of service interface class
     * @return ServiceInterfaceManager : service interface manager singleton instance
     */
    public static synchronized PhoneServiceInterface getInstance() {
        TraceLog.entryLog();
        if (sPhoneServiceInterface == null) {
            sPhoneServiceInterface = new PhoneServiceInterface();
        }
        TraceLog.exitLog();
        return sPhoneServiceInterface;
    }

    /**
     * @brief Method to setPhoneServiceConnected status
     * @param status : Boolean connected status
     */
    private void setPhoneServiceConnected(boolean status) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_CONNECTION_STATUS, status);
        sPhoneServiceConnected = status;
    }

    /**
     * @brief Method to getPhoneServiceConnected status
     * @return boolean : phone service connected status
     */
    public static boolean getPhoneServiceConnected() {
        return sPhoneServiceConnected;
    }

    /**
     * @brief Method to set phone service object
     * @param phoneService : phone service instance
     */
    private synchronized void setPhoneServiceObject(IPhoneService phoneService) {
        TraceLog.entryLog();
        mPhoneService = phoneService;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind phone service
     * @param context : context
     */
    private void processBindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mContext != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mBindRequested : " + mBindRequested);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED,
                        mBindRequested);
                if (!mBindRequested) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "binding-PhoneSI, binding service");

                    mServiceConnection = new PhoneServiceConnection();
                    ComponentName componentName = new ComponentName(PhoneHmiConstants.PHONE_SERVICE_PACKAGE,
                            PhoneHmiConstants.PHONE_SERVICE_CLASS);
                    Intent intent = new Intent().setComponent(componentName);
                    mBindRequested = true;
                    mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
                } else {
                    // Do nothing
                }

            } catch (SecurityException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind device service
     * @param context : context
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        handleBindToService(true, context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind device service
     */
    public void unbindService() {
        TraceLog.entryLog();
        handleBindToService(false, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind device service
     */
    private synchronized void handleBindToService(boolean bindAction, Context context) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PSI_BIND_ACTION_STATUS, bindAction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bindAction :: " + bindAction);
        if (bindAction) {
            processBindService(context);
        } else {
            processUnbindService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind phone service
     */
    private void processUnbindService() {
        TraceLog.entryLog();
        mBindRequested = false;
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SERVICE_UNBIND_BIND_STATUS,
                    mBindSuccess);
        if (mContext != null && mBindSuccess) {
            try {
                mUnbindComplete = true;
                if (mServiceConnection != null) {
                    mContext.unbindService(mServiceConnection);
                }
                setPhoneServiceConnected(false);
                if (mPhoneService != null) {
                    mPhoneService.unregisterCallbacks(mPhoneServiceEventListener);
                    mPhoneService.unregisterVehicleCallbacks(mPhoneServiceVehicleListener);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                }
            } catch (IllegalArgumentException exception) {
                TraceLog.exceptionLog("Illegal argument exception", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_SERVICE_UNBIND_EXCEPTION,
                    "Service may not be registered");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Remote exception", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to dial the phone number.
     * @param phoneNumber : Contains the number to be dialed
     * @param deviceId :    Contains the bluetooth device address
     */
    public void dial(String phoneNumber, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "phoneNumber: " + phoneNumber + "  deviceId:" + deviceId);
        if (mPhoneService != null) {
            try {
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_DIAL_NUMBER,
                        phoneNumber, Log.INFO);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_DIAL_ON_DEVICE_ID,
                        deviceId);
                mPhoneService.dial(phoneNumber, deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_DIAL_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details
     */
    public List<CallData> getCurrentCalls() {
        TraceLog.entryLog();
        List<CallData> callDataList = null;
        if (mPhoneService != null) {
            try {
                callDataList = mPhoneService.getCurrentCalls();
                if (callDataList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callDataList.size() " + callDataList.size());
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GCC_CALLDATA_VALUE_NULL);
                }
            } catch (RemoteException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCC_MPHN_SRVC_NULL, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Method to get vehicle model
     * @return int : Vehicle model will be returned.
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        int vehicleModel = PhoneHmiConstants.INVALID_TYPE;
        if (mPhoneService != null) {
            try {
                vehicleModel = mPhoneService.getVehicleModelVariant();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "vehicleModel " + vehicleModel);

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GVM_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to get vehicle variant
     * @return int : Returns value Nafta/Non-Nafta
     */
    public int getVehicleVariant() {
        TraceLog.entryLog();
        int vehicleModel = PhoneHmiConstants.INVALID_TYPE;
        if (mPhoneService != null) {
            try {
                vehicleModel = mPhoneService.getVehicleVariant();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "vehicleModel " + vehicleModel);

            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, remoteException);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        remoteException.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GVV_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to get variant country code
     * @return int : Variant country code will be returned.
     */
    public int getVariantCountryCode() {
        TraceLog.entryLog();
        int variantCountryCode = PhoneHmiConstants.INVALID_TYPE;
        if (mPhoneService != null) {
            try {
                variantCountryCode = mPhoneService.getCountryCode();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "countryCode " + variantCountryCode);

                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_VARIANT_COUNTRY_CODE,
                        "variantCountryCode " + variantCountryCode);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GVCC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return variantCountryCode;
    }

    /**
     * @brief Overridden function used to terminate the active call.
     * @param callData : object of CallData class for the call
     */
    public void terminateCall(CallData callData) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_ID + callData.getCallId());
                try {
                    String terminateCallNumber = callData.getCallNumber();
                    if (terminateCallNumber != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                        .PHONE_SERVICE_INTERFACE_TERMINATE_CALL_NUMBER_AND_ID,
                                callData.callDataValues(), Log.INFO);
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_TERMINATE_CALL_DATA, callData.toString());

                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "terminateCallNumber is null");
                        mLogUtility.warn(PhoneHmiLogIds.PSI_TC_TERMINATE_CALL_NMBR_NULL);
                    }
                    mPhoneService.terminateCall(callData);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_TC_CALLDATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_TC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for terminating car play call.
     * @param touchEvent : touch event.
     */
    public void terminateCarPlayCall(int touchEvent) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "touchEvent: " + touchEvent);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_SERVICE_INTERFACE_TERMINATE_CAR_PLAY_TOUCH_EVENT, touchEvent);
            try {
                mPhoneService.terminateCarPlayCall(touchEvent);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_TCPC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to hold an active call
     * @param callData : object of CallData class for the call
     */
    public void holdCall(CallData callData) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_ID + callData.getCallId());
                try {
                    String holdCallNumber = callData.getCallNumber();
                    if (holdCallNumber != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER,
                                holdCallNumber, Log.INFO);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_HOLDCALLNUMBER_NULL);
                        mLogUtility.warn(PhoneHmiLogIds.PSI_HC_HOLD_CALL_NMBR_NULL);
                    }
                    mPhoneService.holdCall(callData);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_HC_CALLDATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_HC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to unHold an active call
     * @param callData : object of CallData class for the call
     */
    public void unHoldCall(CallData callData) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_ID + callData.getCallId());
                try {
                    String unHoldCallNumber = callData.getCallNumber();
                    if (unHoldCallNumber != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                        .PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER, unHoldCallNumber, Log.INFO);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unHoldCallNumber is null");
                        mLogUtility.warn(PhoneHmiLogIds.PSI_UHC_UNHOLD_CALL_NMBR_NULL);
                    }
                    mPhoneService.unHoldCall(callData);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_UHC_CALLDATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_UHC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unhold carplay call.
     * @param callData : call details.
     * @param touchEvent : touch event.
     */
    public void unHoldCarPlayCall(CallData callData, int touchEvent) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_ID + callData.getCallId());
                try {
                    String holdCallNumber = callData.getCallNumber();
                    if (holdCallNumber != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY, holdCallNumber, Log.INFO);
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY_TOUCH, touchEvent);
                        mLogUtility.info(PhoneHmiLogIds
                                .PS_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY_CALL_ID, callData.getCallId());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_HOLDCALLNUMBER_NULL);
                        mLogUtility.warn(PhoneHmiLogIds.PSI_UHCPC_HOLD_CALL_NMBR_NULL);
                    }
                    mPhoneService.unHoldCarPlayCall(callData, touchEvent);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_UHCPC_CALLDATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_UHCPC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hold carplay call.
     * @param callData : call details.
     * @param touchEvent : touch event.
     */
    public void holdCarPlayCall(CallData callData, int touchEvent) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_ID + callData.getCallId()
                        + "touchEvent" + touchEvent);
                try {
                    String holdCallNumber = callData.getCallNumber();
                    if (holdCallNumber != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER_CAR_PLAY, holdCallNumber, Log.INFO);
                        mLogUtility.info(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER_CAR_PLAY_TOUCH, touchEvent);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_HOLDCALLNUMBER_NULL);
                        mLogUtility.warn(PhoneHmiLogIds.PSI_HCPC_HOLD_CALL_NMBR_NULL);
                    }
                    mPhoneService.holdCarPlayCall(callData, touchEvent);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_HCPC_CALLDATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_HCPC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to merge two calls to make a conference
     * @param callData1 : object of CallData class of the first call
     * @param callData2 : object of CallData class of the second call
     */
    public void makeConference(CallData callData1, CallData callData2) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            if (callData1 != null && callData2 != null) {
                try {
                    mPhoneService.makeConference(callData1, callData2);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                            exception.getLocalizedMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callData1 or callData2 "
                        + "value is null");
                mLogUtility.warn(PhoneHmiLogIds.PSI_MC_CALLDATA1_OR_CALLDATA2_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_MC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set mute status an active call
     * @param status : Status true or false
     */
    public void setMuteStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Mute status : " + status);
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SET_MUTE_STATUS, status);
                mPhoneService.setMuteStatus(status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_SMS_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for mic mute car play call.
     * @param touchEvent : touch event.
     */
    public void muteCarPlayCall(int touchEvent) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SET_MUTE_STATUS_CAR_PLAY_EVENT, touchEvent);
                mPhoneService.muteCarPlayCall(touchEvent);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_MCPC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the mute status of active call
     * @return boolean : Status true or false
     */
    public Boolean getMuteStatus() {
        Boolean muteStatus = null;
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                muteStatus = mPhoneService.getMuteStatus();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Mute status : " + muteStatus);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_MUTE_STATUS,  muteStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GMS_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return muteStatus;
    }

    /**
     * @brief Function used to send call details to service when call is accepted.
     * @param callData : Contains the call details
     */
    public void acceptIncomingCall(CallData callData) {
        if (mPhoneService != null) {
            try {
                String incomingCallNumber = callData.getCallNumber();
                if (incomingCallNumber != null) {
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_ACCEPT_INCOMING_CALL_NUMBER,
                            incomingCallNumber, Log.INFO);
                }
                mPhoneService.acceptIncomingCall(callData);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_AIC_MPHN_SRVC_NULL);
        }
    }

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    public void setIsIncomingCallOpen(boolean isIncomingOpen) {
        if (mPhoneService != null) {
            try {
                mPhoneService.setIsIncomingCallOpen(isIncomingOpen);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.SET_INCOMING_CALL_OPEN_MPHONESERVICE_NULL);
        }
    }

    /**
     * @brief Function used to send call details to service when call rejected.
     * @param callData : Contains the call details
     */
    public void rejectIncomingCall(CallData callData) {
        if (mPhoneService != null) {
            try {
                String rejectCallNumber = callData.getCallNumber();
                if (rejectCallNumber != null) {
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds
                            .PHONE_SERVICE_INTERFACE_REJECT_INCOMING_CALL_NUMBER, rejectCallNumber, Log.INFO);
                }
                mPhoneService.rejectIncomingCall(callData);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_RIC_MPHN_SRVC_NULL);

        }
    }

    /**
     * @brief Function used to play DTMF tone.
     * @param callData : Contains call information
     * @param digit : The digit corresponding to the tone.
     */
    public void playDtmfTone(CallData callData, char digit) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mPhoneService.playDtmfTone(callData, digit);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("playDtmfTone:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_PDT_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the contact data.
     * @param deviceId : Represents device id.
     */
    public void deleteContactsData(String deviceId) {
        TraceLog.entryLog();

        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_DELETE_CONTACTDATA_ON_DEVICE_ID, deviceId);
                mPhoneService.deleteContactsData(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_DCD_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the recent data.
     * @param deviceId : Represents device id.
     */
    public void deleteRecentsData(String deviceId) {
        TraceLog.entryLog();

        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_DELETE_RECENTS_ON_DEVICE_ID, deviceId);
                mPhoneService.deleteRecentsData(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_DRD_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the recents list based on device id.
     * @param deviceId : Represents the device id.
     * @param startIndex : Represents the start index.
     * @param count : Represents the count.
     * @return List&lt;RecentData&gt; : Returns the list of RecentData.
     */
    public List<RecentData> getRecentsList(String deviceId, int startIndex, int count) {
        TraceLog.entryLog();

        if (mPhoneService != null) {
            try {
                mRecentsList = mPhoneService.getRecentsList(deviceId, startIndex, count);
                if (mRecentsList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recents mRecentsList: "
                            + mRecentsList.size());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_RECENTS_LIST_SIZE,
                            mRecentsList.size());
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GRL_MRCNTS_LIST_NULL);
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mRecentsList = new ArrayList<>();
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GRL_MPHN_SRVC_NULL);
        }
        List<RecentData> recentsList;
        if (mRecentsList == null) {
            recentsList = new ArrayList<>();
        } else {
            recentsList = new ArrayList<>(mRecentsList);
        }
        TraceLog.exitLog();
        return recentsList;
    }

    /**
     * @brief To get the contacts list based on device id.
     * @param deviceId : Represents the device id.
     * @param startIndex : Represents the start index.
     * @param count : Represents the count.
     * @return List&lt;ContactEntry&gt; : Returns the list of ContactEntry.
     */
    public List<ContactEntry> getContactsList(String deviceId, int startIndex, int count) {
        TraceLog.entryLog();

        if (mPhoneService != null) {
            try {
                mContactsList = mPhoneService.getContactsList(deviceId, startIndex, count);
                if (mContactsList != null) {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_CONTACT_LIST_SIZE,
                            mContactsList.size());
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GCL_MCONTACTS_LIST_NULL);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mContactsList = new ArrayList<>();
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCL_MPHN_SRVC_NULL);
        }
        List<ContactEntry> contactsList;
        if (mContactsList == null) {
            contactsList = new ArrayList<>();
        } else {
            contactsList = new ArrayList<>(mContactsList);
        }
        TraceLog.exitLog();
        return contactsList;
    }

    /**
     * @brief Method used for getting contact list count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contact list count.
     */
    public int getContactsListCount(String deviceId) {
        TraceLog.entryLog();

        int contactsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (mPhoneService != null && deviceId != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_CONTACT_COUNT_ON_DEVICE_ID,
                        deviceId);
                contactsCount = mPhoneService.getContactsListCount(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contacts count: " + contactsCount);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCLC_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
        return contactsCount;
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the recents list count.
     */
    public int getRecentsListCount(String deviceId) {
        TraceLog.entryLog();

        int recentsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_RECENTS_COUNT_ON_DEVICE_ID,
                        deviceId);
                recentsCount = mPhoneService.getRecentsListCount(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GRLC_MPHN_SRVC_NULL);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recents count: " + recentsCount);
        TraceLog.exitLog();
        return recentsCount;
    }

    /**
     * @brief Method used for getting recents list count by type.
     * @param deviceId : Represents the device id.
     * @param callType : Type of recent list loaded in UI (Incoming, Outgoing, Missed).
     * @return int : Returns the recents list count.
     */
    public int getRecentsListCountByType(String deviceId, int callType) {
        TraceLog.entryLog();

        int recentsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (mPhoneService != null) {
            try {
                recentsCount = mPhoneService.getRecentsListCountByType(deviceId, callType);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                                  exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GRLCBT_MPHN_SRVC_NULL);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recents count by type: " + recentsCount);
        TraceLog.exitLog();
        return recentsCount;
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = PhoneHmiConstants.DEFAULT_MARKET_TYPE;

        if (mPhoneService != null) {
            try {
                marketType = mPhoneService.getMarketArea();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GMA_MPHN_SRVC_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_MARKET_TYPE, marketType);
        return marketType;
    }



    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        boolean isAddPossible = false;
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                isAddPossible = mPhoneService.addFavoriteContact(favoriteContactData);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_IS_ADD_POSSIBLE,
                        isAddPossible);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("addFavoriteContact:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_AFC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return isAddPossible;

    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mPhoneService.removeFavoriteContact(favoriteContactData);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("removeFavoriteContact:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_RFC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    public void changeFavoriteContactListPosition(int newPosition, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mPhoneService.changeFavoriteContactListPosition(newPosition, favoriteContactData);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("changeFavoriteContactListPosition:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_CFCLP_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch all favorite contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    public List<FavoriteContactData> getFavoriteContacts(String deviceId, String profileId) {
        TraceLog.entryLog();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_GET_FAVORITE_CONTACTS_ON_DEVICE_ID, deviceId);
                favoriteContactDataList = mPhoneService.getFavoriteContacts(deviceId, profileId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("getFavoriteContacts:RemoteException", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_GFC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return favoriteContactDataList;

    }

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type. 0 for keypad and 1 for keyboard search.
     */
    public void requestSearch(String deviceId, String searchText, int searchType) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds
                    .PHONE_SERVICE_INTERFACE_REQUEST_SEARCH_ON_DEVICE_ID, deviceId);
                mPhoneService.requestSearch(deviceId, searchText, searchType);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_RS_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for searching the shortcut contacts from phone service.
     * @param deviceId : Represents the device id.
     * @param number : Represents the search text.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Nullable
    public ContactEntry getContactEntryForShortcut(String deviceId, String number) {
        TraceLog.entryLog();
        ContactEntry contactData = null;
        if (mPhoneService != null) {
            try {
                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                        .PHN_SRV_INTERFACE_GET_SHORTCUT_CONTACTS,
                        "deviceId :" + deviceId + "number :" + number, Log.INFO);
                contactData = mPhoneService.getContactDataFromNumberForShortcut(deviceId, number);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCDFN_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return contactData;
    }

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param number : Represents the search text.
     * @return ContactEntry : Instance of ContactEntry.
     */
    public ContactEntry getContactDataFromNumber(String deviceId, String number) {
        TraceLog.entryLog();
        ContactEntry contactData = null;
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_CONTACTDATA_ON_DEVICE_ID,
                        "deviceId :" + deviceId);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_CONTACTDATA_ON_NUMBER,
                         "number :" + number, Log.INFO);
                contactData = mPhoneService.getContactDataFromNumber(deviceId, number);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCDFN_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return contactData;
    }

    /**
     *  @brief To get the search list based on search text.
     *  @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     *  @param searchType : Represents the type of search.
     *  @param startIndex : Represents the start index.
     *  @param count : Represents the count.
     *  @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    public List<ContactEntry> getSearchList(String deviceId, String searchText, int searchType, int startIndex,
                                            int count) {
        TraceLog.entryLog();

        List<ContactEntry> searchList = new ArrayList<>();
        if (mPhoneService != null) {
            try {
                searchList = mPhoneService.getSearchList(deviceId, searchText, searchType, startIndex, count);
                if (searchList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchList.size() " + searchList.size());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchList is null");
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GSL_SEARCH_LIST_NULL);
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GSL_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return searchList;
    }


    /**
     * @brief This method returns the current state of Driver Distraction.
     */
    public int getJudgementState() {
        int restrictionState = PhoneConstants.DEFAULT_INITIALIZE_VALUE;
        if (mPhoneService != null) {
            try {
                restrictionState = mPhoneService.getJudgementState();
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_RESTRICTION_TYPE, restrictionState);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(PhoneHmiConstants.TAG, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GJS_MPHN_SRVC_NULL);
        }
        return restrictionState;
    }

    /**
     * @brief     Method for register the external input keys.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void registerTuneKnobScrollKey() {
        try {
            if (mPhoneService != null) {
                mPhoneService.registerTuneKnobScrollKey();
                mIsScrollKnobRegisterReqFailed = false;
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_REGISTER_TUNE_KNOB, "registerTuneKnobScrollKey");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mIsScrollKnobRegisterReqFailed = true;
                mLogUtility.warn(PhoneHmiLogIds.PSI_RTKSK_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("registerManageExtInputKey Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
    }

    /**
     * @brief Method for subscribing hard back key
     */
    public void subscribeForBackButtonHk() {
        TraceLog.entryLog();
        try {
            if (mPhoneService != null
                    && PhoneUtilities.getScreenSize(mContext)
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                mPhoneService.subscribeBackButton();
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_SUBSCRIBE_BACK_BUTTON, "subscribeForBackButtonHk");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SUBSCRIBE_BACK_BUTTON_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("subscribeForBackButtonHk Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for un-subscribing hard back key
     */
    public void unSubscribeFromBackButtonHk() {
        TraceLog.entryLog();
        try {
            if (mPhoneService != null && PhoneUtilities.getScreenSize(mContext)
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                mPhoneService.unSubscribeBackButton();
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_UNSUBSCRIBE_BACK_BUTTON,
                        "unSubscribeFromBackbuttonHk");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_UNSUBSCRIBE_BACK_BUTTON_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("unSubscribeFromBackButtonHk Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset Bind Request Status
     */
    public void resetBindRequestStatus() {
        TraceLog.entryLog();
        mBindRequested = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PSI resetBindRequestStatus false");
        mLogUtility.info(PhoneHmiLogIds.PSI_RESET_BIND_REQUEST_STATUS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    public void userConnectedDevices(String deviceId, boolean status) {
        try {
            if (mPhoneService != null) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_USER_CONNECTED_DEVICE_ID, deviceId);
                mPhoneService.userConnectedDevices(deviceId, status);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_UCD_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("userConnectedDevices Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
    }

    /**
     * @brief     Method for unregister the external input keys.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void unregisterTuneKnobScrollKey() {
        try {
            if (mPhoneService != null) {
                mPhoneService.unregisterTuneKnobScrollKey();
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_UNREGISTER_TUNE_KNOB,
                        "UnregisterTuneKnobScrollKey");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_URTKSK_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("unregisterManageExtInputKey Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
    }

    /**
     * @brief This method is used to stop voice recognition
     */
    public void stopVoiceRecognition() {
        TraceLog.entryLog();
        try {
            if (mPhoneService != null) {
                mPhoneService.cancelVoiceRecognition();
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_STOP_VOICE_RECOGNITION,
                        "stopVoiceRecognition");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_SVR_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("stopVoiceRecognition Exception:  ", exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting search result count.
     * @param searchText : Represents the search text.
     * @return int : Returns the search list count.
     */
    public int getSearchResultCount(String searchText) {
        TraceLog.entryLog();

        int searchListCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (mPhoneService != null) {
            try {
                searchListCount = mPhoneService.getSearchResultCount(searchText);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SEARCH_RESULT_COUNT,
                        searchListCount);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Search list count: " + searchListCount);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GSRC_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
        return searchListCount;
    }

    /**
     * @brief This method request to play bonk tone.
     */
    public void playBonkTone() {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mPhoneService.playBonkTone();
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_PLAY_BONK_TONE, "playBonkTone");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_PBT_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method request to play rejection tone.
     */
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_PLAY_REJECTION_TONE,
                        "playRejectionTone");
                mPhoneService.playRejectionTone();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_PRT_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact list count from provider.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contact list count.
     */
    public int getContactsCountFromProvider(String deviceId) {
        TraceLog.entryLog();

        int contactsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (mPhoneService != null) {
            try {
                contactsCount = mPhoneService.getContactsCountFromProvider(deviceId);
                mLogUtility.info(PhoneHmiLogIds
                                .PHONE_SERVICE_INTERFACE_GET_CONTACT_COUNT_FROM_PROVIDER, contactsCount);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contacts count: " + contactsCount);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCCFP_MPHN_SRVC_NULL);
        }

        TraceLog.exitLog();
        return contactsCount;
    }

    /**
     *  @brief Method to get emergency/tow numbers.
     *  @return List&lt;String&gt; : Returns list of emergency/tow numbers.
     */
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();

        List<String> stringList = new ArrayList<>();
        try {
            if (mPhoneService != null) {
                stringList = mPhoneService.getEmergencyNumbers();
                if (stringList != null) {
                    String emergencyData = stringList.toString();
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_EMERGENCY_NUMBERS,
                            emergencyData, Log.INFO);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_GEN_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
        return stringList;
    }


    /**
     * @brief Function used to set ringtone mute status of incoming call
     * @param status : Status true or false
     */
    public void setRingtoneMuteStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ringtone Mute status : " + status);
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SET_RINGTONE_MUTE, status);
                mPhoneService.setRingtoneMuteStatus(status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_SRMS_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the ringtone mute status of incoming call
     * @return boolean : Status true or false
     */
    public boolean getRingtoneMuteStatus() {
        boolean ringtoneMuteStatus = false;
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                ringtoneMuteStatus = mPhoneService.getRingtoneMuteStatus();
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_RINGTONE_MUTE, ringtoneMuteStatus);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ringtone Mute status : " + ringtoneMuteStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GRMS_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return ringtoneMuteStatus;
    }

    /**
     * @brief Function is used to reset emergency/tow number.
     * @param callType : calltype emergency/tow.
     */
    public void resetEmergencyNumber(int callType) {
        TraceLog.entryLog();
        try {
            if (mPhoneService != null) {
                mPhoneService.resetEmergencyNumber(callType);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_RESEET_EMERGENCY_INDEX, callType);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PSI_REN_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to update emergency/tow number.
     * @param callType : calltype emergency/tow.
     * @param number : emergency/tow number.
     */
    public void updateEmergencyTowNumber(int callType, String number) {
        TraceLog.entryLog();
        try {
            if (mPhoneService != null) {
                mPhoneService.setEmergencyNumbers(callType, number);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_UPDATE_EMERGENCY_INDEX, callType);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_NEW_EMERGENCY_NUMBER, number, Log.INFO);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_UETN_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shortcut data.
     * @param shortcutId : Id of shortcut.
     * @return FavoriteContactData : Shortcut data.
     */
    public FavoriteContactData getShortcut(String shortcutId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_SHORTCUT_SHORTCUT_ID,
                "Shortcut id" + shortcutId);
        FavoriteContactData favoriteContactData = null;
        if (mPhoneService != null) {
            try {
                favoriteContactData = mPhoneService.getShortcut(shortcutId);
            } catch (RemoteException | IllegalStateException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_SHORTCUT_EXCEPTION,
                        exception.getLocalizedMessage(), exception.getLocalizedMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_GS_MPHN_SRVC_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return favoriteContactData;
    }

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : Id of shortcut to be deleted.
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOVE_SHORTCUT_SHORTCUT_ID,
                "Shortcut id" + shortcutId);
        if (mPhoneService != null) {
            try {
                mPhoneService.removeShortcut(shortcutId);
            } catch (RemoteException | IllegalStateException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOVE_SHORTCUT_EXCEPTION,
                        exception.getLocalizedMessage(), exception.getLocalizedMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_RMVS_MPHN_SRVC_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for checking whether the contacts are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contacts are already downloaded
     */
    public boolean getPhoneDataDownloadStatus(String deviceId) {
        boolean downloadStatus = false;
        if (mPhoneService != null) {
            try {
                downloadStatus = mPhoneService.getPhoneDataDownloadStatus(deviceId)
                        == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END;
            } catch (RemoteException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS_EXCEPTION,
                        exception.getLocalizedMessage(), exception.getLocalizedMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS_REFERENCE_NULL,
                    LOG_MSG_SERVICE_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS,
                  downloadStatus);
        return downloadStatus;
    }

    /**
     * @brief Method used for checking whether the recents are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if recents are already downloaded
     */
    public boolean getRecentsDataDownloadStatus(String deviceId) {
        boolean downloadStatus = false;
        if (mPhoneService != null) {
            try {
                downloadStatus = (mPhoneService.getRecentsDataDownloadStatus(deviceId)
                        == DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("PSIgetRecentsDataDownloadStatus exception", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PSI getRecentsDataDownloadStatus:" + downloadStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_RECENTS_DWNLD_STATUS,
                downloadStatus);
        return downloadStatus;
    }

    /**
     * @brief Method to get next available characters of contact names based on the search text
     * @param deviceId : Device address of connected device
     * @param searchText : The search text
     * @return char[] : an array of characters
     */
    public char[] requestNextAvailableKeys(String deviceId, String searchText) {
        TraceLog.entryLog();
        char[] keys = null;
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REQUEST_KEYS_FOR_DEVICE, deviceId);
                keys = mPhoneService.getNextAvailableKeys(deviceId, searchText);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("RemoteException requestNextAvailableKeys", exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_RNAK_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return keys;
    }

    /**
     * @brief Method to notify phone service about the user action on power off popup
     * @param powerOffState : Power off state based on user action on power off popup
     */
    public void setPowerOffState(int powerOffState) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_NOTIFY_POWER_OFF_STATE, powerOffState);
        try {
            if (mPhoneService != null) {
                mPhoneService.setPowerOffStateToIsm(powerOffState);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_SPOS_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote setPhoneDisplayStateException", exception);
            mLogUtility.warn(PhoneHmiLogIds.PS_INTERFACE_PWR_OFF_STATE_REMOTE_EXCEPTION, exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify phone service about the display state of phone screen
     * @param displayState : display state of phone screen
     */
    public void setPhoneDisplayState(int displayState) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_NOTIFY_PWR_MODE_DISPLAY_STATE, displayState);
        try {
            if (mPhoneService != null) {
                mPhoneService.setPhoneDisplayStateToIsm(displayState);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_SPDS_MPHN_SRVC_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("RemoteException", e);
            mLogUtility.warn(PhoneHmiLogIds.PS_INTERFACE_DISPLAY_STATE_REMOTE_EXCEPTION, e.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch all shortcut contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of shortcut contacts.
     */
    public List<FavoriteContactData> getShortcutContacts(String deviceId) {
        TraceLog.entryLog();
        List<FavoriteContactData> shortcutContactDataList = new ArrayList<>();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_SHORTCUT_FOR_DEVICE,
                        deviceId);
                shortcutContactDataList = mPhoneService.getShortcutContacts(deviceId);
            } catch (RemoteException | IllegalStateException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_SHORTCUT_CONTACTS_EXCEPTION,
                        exception.getLocalizedMessage(), exception.getLocalizedMessage());
                TraceLog.exceptionLog("getShortcutContacts:RemoteException", exception);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_GSC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return shortcutContactDataList;

    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    public void setCurrentHmiScreen(int screenId) {
        try {
            if (mPhoneService != null) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_SET_CURRENT_HMI_SCREEN_ID, screenId);
                mPhoneService.setCurrentHmiScreen(screenId);
            } else  {
                mLogUtility.warn(PhoneHmiLogIds.PSI_SCHS_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SET_HMI_SCREEN_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    public int getCurrentHmiScreen() {
        int screenId = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        try {
            if (mPhoneService != null) {
                screenId = mPhoneService.getCurrentHmiScreen();
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_GET_CURRENT_HMI_SCREEN_ID, screenId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_GCHS_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_HMI_SCREEN_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        return screenId;
    }


    /**
     * @brief To get the list position for contact id.
     * @return int  : contact position in list.
     */
    public int getContactListPosition(int contactId) {
        int contactPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        try {
            if (mPhoneService != null) {
                contactPosition = mPhoneService.getContactListPosition(contactId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_GCLP_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_HMI_SCREEN_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        return contactPosition;
    }

    /**
     * @brief To get the list position for contact id.
     * @return int  : contact position in list.
     */
    public int[] getRecentPositionList(int contactId) {
        int[] positionList = new int[]{};
        try {
            positionList = mPhoneService.getRecentPositionList(contactId);
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_HMI_SCREEN_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        return positionList;
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    public List<AbcSectionIndex> getAbcSectionIndex(String deviceId) {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        try {
            if (mPhoneService != null && deviceId != null) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_FOR_DEVICE_ID, deviceId);
                indexList = mPhoneService.getAvailableCharacters(deviceId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PSI_GAC_MPHN_SRVC_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_SRV_INTERFACE_GET_SECTION_INDEX_SIZE,
                indexList.size());
        return indexList;
    }

    /**
     * @brief Method to get the recents list based on device id.
     * @param deviceId : Represents the device id.
     * @param startIndex : Represents the start index.
     * @param count : Represents the count.
     * @param type : Represents the type.
     * @return List&lt;RecentData&gt; : Returns the list of RecentData.
     */
    public List<RecentData> getRecentsListByType(String deviceId, int startIndex, int count, int type) {
        TraceLog.entryLog();

        if (mPhoneService != null) {
            try {
                mRecentsList = mPhoneService.getRecentListByCallType(deviceId, startIndex, count, type);
                if (mRecentsList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recents mRecentsList: "
                            + mRecentsList.size());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_RECENTS_LIST_SIZE,
                                     mRecentsList.size());
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GRLBT_MRCNTS_LIST_NULL);
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                                  exception.getLocalizedMessage());
            }
        } else {
            mRecentsList = new ArrayList<>();
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GRLBT_MPHN_SRVC_NULL);
        }
        List<RecentData> recentsList;
        if (mRecentsList == null) {
            recentsList = new ArrayList<>();
        } else {
            recentsList = new ArrayList<>(mRecentsList);
        }
        TraceLog.exitLog();
        return recentsList;
    }

    /**
     *  @brief To get system settings status of a given type
     *  @param type : represents the kind of settings
     *  @return boolean : returns TRUE, if system settings is enabled.
     */
    public boolean getSystemSettingsValue(int type) {
        boolean systemSettings = false;
        if (mPhoneService != null) {
            try {
                systemSettings = mPhoneService.getSystemSettingsValue(type);
            } catch (RemoteException exception) {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_HMI_SCREEN_EXCEPTION,
                        exception.getLocalizedMessage(), exception.getLocalizedMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PSI_GSSV_MPHN_SRVC_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PS_INTERFACE_GET_SYSTEMS_SETTINGS_TYPE, type);
        mLogUtility.info(PhoneHmiLogIds.PS_INTERFACE_GET_SYSTEMS_VALUE, systemSettings);
        return systemSettings;
    }

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    public int getTbmConnectionStatus() {
        TraceLog.entryLog();
        int tbmStatus = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        try {
            if (mPhoneService != null) {
                tbmStatus = mPhoneService.getTbmConnectionStatus();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_SERVICE_INSTANCE_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_GET_TBM_STATUS_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_TBM_STATUS, tbmStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tbm Status : " + tbmStatus);

        TraceLog.exitLog();

        return tbmStatus;
    }

    /**
     * @brief Method to get available characters for abc jump keyboard
     * @param deviceId : Represents the device id
     * @return {@List 0f String} : List of characters
     */
    public List<String> getAbcKeyboardCharList(String deviceId) {
        TraceLog.entryLog();
        List<String> characterList = new ArrayList<>();
        try {
            if (mPhoneService != null && deviceId != null) {
                mLogUtility.info(PhoneHmiLogIds
                        .PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_FOR_DEVICE_ID, deviceId);
                characterList = mPhoneService.getAvailableCharactersList(deviceId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SRV_INTERFACE_GET_AVAILABLE_CHARACTERS_NULL);
            }
        } catch (RemoteException exception) {
            mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_EXCEPTION,
                    exception.getLocalizedMessage(), exception.getLocalizedMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_SRV_INTERFACE_GET_AVAILABLE_CHARACTERS_SIZE,
                characterList.size());
        TraceLog.exitLog();
        return characterList;
    }

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    public List<FavoriteContactData> getCpFavoriteList() {
        TraceLog.entryLog();
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mPhoneService != null) {
            try {
                favoriteContactDataList = mPhoneService.getCpFavoriteList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("getCpFavoriteList:RemoteException", exception);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PSI_CP_FAVORITE_LIST_PS_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PSI_CP_FAVORITE_LIST,
                favoriteContactDataList.size());
        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    public List<RecentData> getCpRecentList() {
        TraceLog.entryLog();
        List<RecentData> recentDataList = new ArrayList<>();
        if (mPhoneService != null) {
            try {
                recentDataList = mPhoneService.getCpRecentList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("getCpRecentList:RemoteException", exception);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PSI_CP_RECENT_LIST_PS_NULL);
        }
        mLogUtility.info(PhoneHmiLogIds.PSI_CP_RECENT_LIST,
                recentDataList.size());
        TraceLog.exitLog();
        return recentDataList;
    }

    /**
     * @brief method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PSI_CP_CALL);
                mPhoneService.startCpPhoneCallFromWidget(type, row);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("startCpPhoneCallFromWidget:RemoteException", exception);
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PSI_CP_CALL_PS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify contact sharing denial
     * @param activeDeviceId : Active Device Id
     */
    public void notifyContactAccessDenied(String activeDeviceId) {
        TraceLog.entryLog();
        if (mPhoneService != null && activeDeviceId != null) {
            try {
                mLogUtility.info(PhoneHmiLogIds.PSI_CONTACT_ACCESS_DENIED, activeDeviceId);
                mPhoneService.notifyContactAccessDenied(activeDeviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PSI_NOTIFY_CONTACT_DENY_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    public boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        boolean isDecryptionCompleted = false;
        if (mPhoneService != null) {
            try {
                isDecryptionCompleted = mPhoneService.getDbDecryptionStatus();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.GET_DB_DECRYPTION_STATUS_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
        return isDecryptionCompleted;
    }

    /**
     * @brief Method to get the default emergency number.
     * @return String : return the default emergency number.
     */
    @Nullable
    public String getDefaultEmergencyNumber() {
        TraceLog.entryLog();
        String defaultEmergencyNumber = null;
        if (mPhoneService != null) {
            try {
                defaultEmergencyNumber = mPhoneService.getDefaultEmergencyNumber();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.GET_DEF_EMER_NUM_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
        return defaultEmergencyNumber;
    }

    /**
     * @brief Method to get the default towing number.
     * @return String : return the default towing number.
     */
    @Nullable
    public String getDefaultTowingAssistanceNumber() {
        TraceLog.entryLog();
        String defaultTowingNumber = null;
        if (mPhoneService != null) {
            try {
                defaultTowingNumber = mPhoneService.getDefaultTowingAssistanceNumber();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.GET_DEF_TOWING_NUM_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
        return defaultTowingNumber;
    }

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        if (mPhoneService != null) {
            try {
                mPhoneService.removeAllShortcuts();
            } catch (RemoteException | IllegalStateException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.REMOVE_SHORTCUT_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @param deviceId : Represents device id of corresponding shortcut
     * @param contactId : Represents contact id of corresponding shortcut
     * @return boolean : return true if specific contact is available
     */
    public boolean isValidShortcut(String deviceId, int contactId) {
        TraceLog.entryLog();
        boolean isValid = false;
        if (mPhoneService != null && deviceId != null && contactId != PhoneHmiConstants.CONSTANT_ZERO) {
            try {
                isValid = mPhoneService.isValidShortcut(deviceId, contactId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.VALID_SHORTCUT_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
        TraceLog.exitLog();
        return isValid;
    }

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutIdsForRecreation : represents shortcut ids from db insertion
     */
    public void addShortcuts(List<FavoriteContactData> shortcutIdsForRecreation) {
        if (mPhoneService != null) {
            try {
                mPhoneService.addShortcuts(shortcutIdsForRecreation);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.SHORTCUT_SYNC_EXCEPTION,
                        PhoneHmiConstants.STRING_EMPTY + exception);
            }
        }
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details from map
     */
    @Nullable
    public List<CallData> getCurrentCallsFromMap() {
        TraceLog.entryLog();
        List<CallData> callDataList = null;
        if (mPhoneService != null) {
            try {
                callDataList = mPhoneService.getCurrentCallsFromMap();
                if (callDataList != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callDataList.size() " + callDataList.size());
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALLDATA_NULL);
                    mLogUtility.warn(PhoneHmiLogIds.PSI_GCC_CALLDATA_VALUE_NULL);
                }
            } catch (Exception exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            mLogUtility.warn(PhoneHmiLogIds.PSI_GCC_MPHN_SRVC_NULL);
        }
        TraceLog.exitLog();
        return callDataList;
    }
}
