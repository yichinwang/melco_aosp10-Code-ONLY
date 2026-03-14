/**
 * @file        PopupServiceModel.java
 * @brief       Popup model class used to bind service and show Popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This model class used to bind Popup service and Show popup.
 */
public class PopupServiceModel implements IPopupServiceModel, IPhoneModel.IInitializeFinished {

    /**
     * Service package name used for binding with Extended service
     */
    public static final String EXTENDED_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    /**
     * Service class name used for binding with EXTENDED service
     */
    public static final String EXTENDED_SERVICE_CLASS = EXTENDED_SERVICE_PACKAGE
            + ".ExtSrvMngService";
    /**
     * Instance of IPopupServiceModel
     */
    private static IPopupServiceModel sPopupModel;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static ConcurrentHashMap<Integer, String> sReceiptCancelMap = new ConcurrentHashMap<>();
    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Hashmap holding connected device Id and name
     */
    private static HashMap<String, String> sShownDeviceDataMap = new HashMap<>();

    /**
     * Instance of IPhoneModel
     */
    private IPhoneModel mPhoneModel;
    /**
     * Instance of Context
     */
    private Context mContext;
    /**
     * Instance of PopupManager
     */
    private PopupManager mPopupManager;

    /**
     * Variable to denote bind requested or not.
     */
    private boolean mBindRequested = false;
    /**
     * List of pending Popup requests.
     */
    private CopyOnWriteArrayList<PopupObject> mPopupRequestList = new CopyOnWriteArrayList<>();

    /**
     * Boolean to denote popup bind status.
     */
    private boolean mPopupBindStatus = false;

    /**
     * Instance of HashMap to handle pairing sequence popups.
     */
    private ConcurrentHashMap<Integer, Integer> mPairingPopupStatusList = new ConcurrentHashMap<>();

    /**
     * Instance of HashMap to handle other popups.
     */
    private ConcurrentHashMap<Integer, Integer> mPopupStatusList = new ConcurrentHashMap<>();

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     *@brief Variable to store popup service binder runnable.
     */
    private final Runnable mCheckPopupServiceBinderAction = () -> {
        IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        setPopupServiceBinder(mContext, popupManager);

    };

    /**
     * @brief Receiver class used to handle broadcasts from external service.
     */
    private BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            fwServiceCrashReceiver(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor used to initialize service instance.
     * @param context : Instance of Context.
     */
    private PopupServiceModel(Context context) {
        TraceLog.entryLog();
        mPhoneModel = PhoneBaseModel.getInstance();
        mContext = context;
        mHandler = new Handler();
        setListener(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            sLogUtility.info(PhoneHmiLogIds.PSM_FW_CRASH_RECEIVER_INTENT, intent.getExtras().toString());
            TraceLog.log(PhoneHmiConstants.TAG, "PSM_FW Crash Receiver Intent: "
                    + intent.getExtras().toString());
            if (intent.hasExtra(Const.POPUP_SERVICE)) {
                /*Reset the popupbindstatus variables so that PhoneHMI will rebind with Popupservice
                after popservice died. Also unregister FW crash receiver since it will registered
                again after rebinding with PhoneHMI. It is done to avoid multiple register.*/
                mPopupBindStatus = false;
                mBindRequested = false;
                unRegisterEsmFwReceiver();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FW_Crash intent is null");
            sLogUtility.warn(PhoneHmiLogIds.PSM_FW_CRASH_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to unregister ESM FwService Receiver.
     */
    private void unRegisterEsmFwReceiver() {
        TraceLog.entryLog();
        if (mContext != null && mEsmBroadcastReceiver != null) {
            sLogUtility.info(PhoneHmiLogIds.PSM_UNREGISTER_FW_CRASH_RECEIVER);
            mContext.unregisterReceiver(mEsmBroadcastReceiver);
        } else {
            TraceLog.log(PhoneHmiConstants.TAG, "mEsmBroadcastReceiver object is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method used to set listener.
     * @param  context : Instance of Context
     */
    private void setListener(Context context) {
        TraceLog.entryLog();
        if (mPhoneModel != null) {
            mPhoneModel.setInitializeFinishedListener(this);
            mPhoneModel.initialize(context);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneModel is null");
            sLogUtility.warn(PhoneHmiLogIds.PSM_PSM_MPHN_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of IPopupServiceModel
     * @param context : Instance of {@link Context}
     * @return IPopupServiceModel : Instnce of IPopupServiceModel.
     */
    public static synchronized IPopupServiceModel getInstance(Context context) {
        TraceLog.entryLog();
        if (sPopupModel == null) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sPopupModel is null");
            sPopupModel = new PopupServiceModel(context);
            sLogUtility.warn(PhoneHmiLogIds.PSM_GI_SPOPUP_MODEL_NULL);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sPopupModel is not null");
        }
        TraceLog.exitLog();
        return sPopupModel;
    }

    /**
     * @brief Overridden method notified when bind success of DeviceManagerService and PhoneService.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        bindPopupService();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        //Do Nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind PopupService.
     */
    private void bindPopupService() {
        TraceLog.entryLog();
        PopupServiceConnection serviceConnection;
        try {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bindPopupService()");
            sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_BIND_POPUP_SERVICE);

            if (mContext != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mBindRequested : " + mBindRequested);
                sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED,
                        mBindRequested);
                if (!mBindRequested) {
                    serviceConnection = new PopupServiceConnection();
                    Intent extSrvMngIntent = new Intent();
                    extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                    mBindRequested = true;
                    mContext.bindService(extSrvMngIntent, serviceConnection, Context.BIND_AUTO_CREATE);
                } else {
                    // Do nothing
                }

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
                sLogUtility.warn(PhoneHmiLogIds.PSM_BPS_MCONTEXT_NULL);
            }
        } catch (SecurityException exception) {
            TraceLog.exceptionLog("SecurityException", exception);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "BindPopupService Exception : "
                    + exception.getMessage());
            sLogUtility.error(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUPSERVICE_EXCEPTION, exception.getMessage(),
                    "BindPopupService Exception : " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param popupObject : Instance of PopupObject
     * @return int : Receipt number of Popup.
     */
    @Override
    public int showPopup(@NonNull PopupObject popupObject) {
        TraceLog.entryLog();
        int receiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        if (popupObject != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupObject.getPopupId() "
                    + popupObject.getPopupId());
            sLogUtility.info(PhoneHmiLogIds
                            .POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_ID, popupObject.getPopupId(),
                    "popupObject.getPopupId() = " + popupObject.getPopupId());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupBindStatus "
                    + mPopupBindStatus);
            sLogUtility.info(PhoneHmiLogIds
                            .POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_BIND_STATUS, mPopupBindStatus,
                    "mPopupBindStatus = " + mPopupBindStatus);
            if (!mPopupBindStatus) {
                checkAndAddPopupToPendingList(popupObject);
                //fix for CACDF-63827
                //if PopupService is not connected after requesting to connect, then clear the
                //request variable and bind again.
                mBindRequested = false;
                bindPopupService();
            } else {
                if (mPopupManager != null) {
                    //to check whether the current popup is pairing sequence popup or not.
                    if (popupObject.getPairingSequencePopupStatus()) {
                        // Fix for CACDF-56074
                        // for pairing popups , receiptnumber was not properly returned.
                        receiptNumber = handleDevicePairingPopupSequence(popupObject);
                    } else {
                        IPhonePresenter phoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
                        ConcurrentHashMap<Integer, Integer> popupList = phoneFragmentPresenter
                                .getPopupList();

                        if (popupList != null) {
                            Integer currentReceiptNumber = popupList.get(popupObject.getPopupId());
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentReceiptNumber = "
                                    + currentReceiptNumber);
                            if (currentReceiptNumber != null) {
                                sLogUtility.info(PhoneHmiLogIds
                                                .POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_CURRENT_RECEIPT_NO,
                                        currentReceiptNumber,
                                        "currentReceiptNumber = " + currentReceiptNumber);
                            }

                            if (currentReceiptNumber == null) {
                                // Initially receiptNumber will be null, then show the popup.
                                receiptNumber = getReceiptNumberAndShowPopup(popupObject);
                                popupList.put(popupObject.getPopupId(), receiptNumber);
                                if (popupObject.getPopupId() != PhoneHmiConstants
                                        .PhonePopupIds.INCOMING_CALL_POPUP) {
                                    mPopupStatusList.put(popupObject.getPopupId(), receiptNumber);
                                }
                                phoneFragmentPresenter.setPopupList(popupList);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "PopupServiceModel_showPopup()_receiptNumber = " + receiptNumber);
                                sLogUtility.info(PhoneHmiLogIds
                                                .POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER, receiptNumber,
                                        "PopupServiceModel_showPopup()_receiptNumber : " + receiptNumber);
                            } else if (currentReceiptNumber == PhoneHmiConstants.INVALID_RECEIPT) {
                                // If receiptNumber is invalid, then no need to show the popup again.
                            } else {
                                // If receipt number is valid, then cancel the current popup and
                                // trigger call
                                // to show new popup.
                                Integer popUpIdFromPopUpList = popupList.get(popupObject.getPopupId());
                                if (popUpIdFromPopUpList != null) {
                                    sLogUtility.info(PhoneHmiLogIds.PH_PPSM_POPUP_ID, popUpIdFromPopUpList);
                                    boolean cancelStatus = cancelPopup(popUpIdFromPopUpList);
                                    sLogUtility.info(PhoneHmiLogIds.PH_PPSM_CANCEL_STATUS, cancelStatus);
                                    if (!cancelStatus) {
                                        if (sReceiptCancelMap == null) {
                                            updateReceiptCancelMap(new ConcurrentHashMap<>());
                                        }
                                        sReceiptCancelMap.put(popUpIdFromPopUpList, PhoneHmiConstants.CANCEL_POPUP);
                                    }
                                }
                                receiptNumber = getReceiptNumberAndShowPopup(popupObject);
                                popupList.put(popupObject.getPopupId(), receiptNumber);
                                mPopupStatusList.put(popupObject.getPopupId(), receiptNumber);
                                phoneFragmentPresenter.setPopupList(popupList);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "PopupServiceModel_showPopup()_receiptNumber : " + receiptNumber);
                            }
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupManager is null");
                    sLogUtility.warn(PhoneHmiLogIds.POPUP_MANAGER_IS_NULL,
                            "PopupServiceModel->showPopup.mPopupManager is null");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupObject is null");
        }
        sLogUtility.info(PhoneHmiLogIds
                        .POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER, receiptNumber);
        TraceLog.exitLog();
        return receiptNumber;

    }

    /**
     * @brief This function used to set cancel failed popups list.
     * @param receiptCancelMap : Contains the popup list.
     */
    private static void updateReceiptCancelMap(ConcurrentHashMap<Integer, String> receiptCancelMap) {
        TraceLog.entryLog();
        sReceiptCancelMap = receiptCancelMap;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get cancel failed popups list.
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     */
    @NonNull
    @Override
    public ConcurrentHashMap<Integer, String> getReceiptCancelMapList() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PPSM_GET_RECEIPT_CANCEL_MAP,
                String.valueOf(sReceiptCancelMap));
        TraceLog.exitLog();
        return sReceiptCancelMap;
    }

    /**
     * @brief Overridden function used to set cancel failed popups list.
     * @param receiptCancelMap : Contains the popup list.
     */
    @Override
    public void setReceiptCancelMapList(@NonNull ConcurrentHashMap<Integer, String> receiptCancelMap) {
        TraceLog.entryLog();
        updateReceiptCancelMap(receiptCancelMap);
        sLogUtility.info(PhoneHmiLogIds.PH_PPSM_SET_RECEIPT_CANCEL_MAP,
                String.valueOf(sReceiptCancelMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the popup is already shown or not
     * @param bundle : Instance of Bundle.
     * @return boolean : true if popup is shown
     */
    @Override
    public boolean isSamePopupShown(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        boolean status = false;
        String deviceId = bundle.getString(DeviceConstants.BUNDLE_CONNECTED_PHONE_ID);
        if (sShownDeviceDataMap != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sShownDeviceDataMap size : "
                    + sShownDeviceDataMap.size());
            if (sShownDeviceDataMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (deviceId != null && sShownDeviceDataMap.containsKey(deviceId)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sShownDeviceDataMap DeviceId : "
                            + deviceId);
                    status = sShownDeviceDataMap.containsKey(deviceId);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceConnectionErrorHandler."
                        + "sReceiptInstanceMap.size = 0");
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAlreadyShown : " + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_ALREADY_SHOWN, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Overridden function used to set device ID and device name on list.
     * @param deviceId    : Paired device Id.
     * @param deviceName : Paired device Name.
     */
    @Override
    public void setShownDeviceDataMapList(@NonNull String deviceId, @NonNull String deviceName) {
        TraceLog.entryLog();
        if (sShownDeviceDataMap != null) {
            sShownDeviceDataMap.put(deviceId, deviceName);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove device id from list.
     * @param deviceId : Paired device Id.
     */
    @Override
    public void removeShownDeviceDataMapList(@NonNull String deviceId) {
        TraceLog.entryLog();
        if (sShownDeviceDataMap != null && sShownDeviceDataMap.size()
                > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            sShownDeviceDataMap.remove(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set popup service binder
     * @param context : Context object
     * @param binder : IBinder object
     */
    @Override
    public void setPopupServiceBinder(Context context, IBinder binder) {
        TraceLog.entryLog();
        mContext = context;
        if (binder == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupService binder is null");
            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_IS_NULL);
            if (mHandler != null) {
                mHandler.postDelayed(mCheckPopupServiceBinderAction,
                        PhoneHmiConstants.EXTENDED_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mHandler null");
            }
        } else {
            mHandler.removeCallbacks(mCheckPopupServiceBinderAction);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CHECK PopupService binder is not null");
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_SET_BINDER);
            PopupManager.setBinder(binder);
            mBindRequested = false;
            bindPopupService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle popups in pairing sequence.
     * @param popupObject : Instance of PopupObject.
     * @return int : Receipt number of Popup.
     */
    private int handleDevicePairingPopupSequence(@NonNull PopupObject popupObject) {
        TraceLog.entryLog();
        int receiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        int popupType = popupObject.getPopupId();
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "popup type" + popupType);
        if (popupType != PhoneHmiConstants.INVALID_TYPE) {
            boolean status = checkForOtherPairingPopupShowing();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel status for pairing popup: "
                    + status);
            try {
                if (mPopupManager != null) {
                    receiptNumber = mPopupManager.show(popupObject.getExtPopupReqInfo(),
                            popupObject.getExtPopupNotificationListener());
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "PopupServiceModel_handleDevicePairingPopupSequence()_popup manager is null");
                    sLogUtility.warn(PhoneHmiLogIds.PSM_HDPPS_SHOW_POPUP_MPOPUP_MNGR_NULL);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Remote exptn:", exception);
            }
            mPairingPopupStatusList.put(popupObject.getPopupId(), receiptNumber);
            popupObject.getPopupHandlerLister().onPopupShowComplete(receiptNumber);
        }
        sLogUtility.info(PhoneHmiLogIds
                .PSM_PAIRING_POPUP_RECEIPT_NUMBER, receiptNumber);
        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * Method used to handle if other pairing popups are shown.
     * @return boolean : status.
     */
    private boolean checkForOtherPairingPopupShowing() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPairingPopupStatusList != null && mPairingPopupStatusList.size() > PhoneHmiConstants
                .DEFAULT_INDEX_ZERO && !mPairingPopupStatusList.containsKey(PhoneHmiConstants
                .PairingPopupType.TYPE_PAIRING_COMPLETE)) {

            Iterator iterator = mPairingPopupStatusList.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry pair = (Map.Entry) iterator.next();
                int popupReceiptNumber = (int) pair.getValue();
                if (popupReceiptNumber > PhoneHmiConstants.INVALID_RECEIPT) {
                    try {
                        if (mPopupManager != null) {
                            status = mPopupManager.cancel(popupReceiptNumber, true);
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "PopupServiceModel_checkForOtherPairingPopupShowing()_popup manager is null");
                            sLogUtility.warn(PhoneHmiLogIds.PSM_CHK_FOR_PAIRING_POPUP,
                                    "checkForOtherPairingPopupShowing mPopupManager null");
                        }
                    } catch (RemoteException exception) {
                        TraceLog.exceptionLog("PopupServiceModel_checkForOtherPairingPopupShowing()"
                                + "_RemoteException :", exception);
                        sLogUtility.warn(PhoneHmiLogIds
                                .POPUP_SERVICE_MODEL_POPUP_CHK_FOR_PAIRING_POPUP_EXCEPTION, exception
                                .getMessage(), "exception in checkForOtherPairingPopupShowing ");
                    }
                }
                iterator.remove();
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_CHK_FOR_PAIRING_POPUP,
                    "no popup or pairing complete popup triggered");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no popup or pairing complete popup triggered");
        }
        TraceLog.exitLog();

        return status;
    }

    /**
     * Method used to check and close all pairing popups if showing.
     * @return boolean : status.
     */
    private boolean checkAndCloseAllPairingPopups() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPairingPopupStatusList != null && mPairingPopupStatusList.size() > PhoneHmiConstants
                .DEFAULT_INDEX_ZERO) {

            Iterator iterator = mPairingPopupStatusList.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry pair = (Map.Entry) iterator.next();
                int popupReceiptNumber = (int) pair.getValue();
                if (popupReceiptNumber > PhoneHmiConstants.INVALID_RECEIPT) {
                    try {
                        if (mPopupManager != null) {
                            status = mPopupManager.cancel(popupReceiptNumber, true);
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "PopupServiceModel_checkAndCloseAllPairingPopups()_popup manager is null");
                            sLogUtility.warn(PhoneHmiLogIds.PSM_CHK_AND_CLOSE_ALL_PAIRING_POPUPS,
                                    "checkAndCloseAllPairingPopups mPopupManager null");
                        }
                    } catch (RemoteException exception) {
                        TraceLog.exceptionLog("PopupServiceModel_checkAndCloseAllPairingPopups()"
                                + "_RemoteException =", exception);
                        sLogUtility.warn(PhoneHmiLogIds
                                .POPUP_SERVICE_MODEL_POPUP_CHK_AND_CLOSE_ALL_PAIRING_POPUPS_EXCEPTION, exception
                                .getMessage(), "exception in checkAndCloseAllPairingPopups ");
                    }
                }
                iterator.remove();
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PSM_CHK_AND_CLOSE_ALL_PAIRING_POPUPS_NO_POPUP);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "checkAndCloseAllPairingPopups no popups to handle");
        }
        TraceLog.exitLog();

        return status;
    }

    /**
     * Method used to handle any other popups showing.
     * @return boolean : status.
     */
    private boolean checkForOtherPopupShowing() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPopupStatusList != null && mPopupStatusList.size() > PhoneHmiConstants
                .DEFAULT_INDEX_ZERO) {

            Iterator iterator = mPopupStatusList.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry pair = (Map.Entry) iterator.next();
                int popupReceiptNumber = (int) pair.getValue();
                if (popupReceiptNumber > PhoneHmiConstants.INVALID_RECEIPT) {
                    try {
                        //CACDF-86687 : Unwanted switch notification popup dismissal.
                        int popupId = (int) pair.getKey();
                        sLogUtility.info(PhoneHmiLogIds.PSM_CHK_FOR_OTHER_POPUP_POPUP_ID, popupId);

                        if (mPopupManager != null
                                && popupId != PhoneHmiConstants
                                .PhonePopupIds.PROJECTION_SWITCH_NOTIFICATION_POPUP) {
                            status = mPopupManager.cancel(popupReceiptNumber, true);
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "PopupServiceModel_checkForOtherPopupShowing()_popup manager is null");
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "mPopupManager is null or switch notification popup showing");
                            sLogUtility.warn(PhoneHmiLogIds.PSM_CHK_FOR_OTHER_POPUP, "checkForOtherPairingPopupShowing"
                                    + "mPopupManager null");
                        }
                    } catch (RemoteException exception) {
                        TraceLog.exceptionLog("PopupServiceModel_checkForOtherPopupShowing()_RemoteException is:",
                                exception);
                        sLogUtility.warn(PhoneHmiLogIds
                                .POPUP_SERVICE_MODEL_POPUP_CHK_FOR_OTHER_POPUP_EXCEPTION, exception
                                .getMessage(), "exception in checkForOtherPopupShowing ");
                    }
                }
                iterator.remove();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no popups to handle");
        }
        sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_CHK_FOR_OTHER_POPUP_STATUS,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Overridden method to show popup.
     * @param receiptNo : receipt no of the popup that needs to be canceled
     * @return boolean : Cancel status
     */
    @Override
    public boolean cancelPopup(int receiptNo) {
        TraceLog.entryLog();
        boolean cancelStatus = false;

        if (mPopupManager != null) {
            try {
                cancelStatus = mPopupManager.cancel(receiptNo, true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel status = " + cancelStatus);
                sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS,
                        cancelStatus, "cancel status = " + cancelStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
                TraceLog.exceptionLog("exception in cancelPopUp ", exception);
                sLogUtility.warn(PhoneHmiLogIds
                        .POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS_EXCEPTION, exception
                        .getMessage(), "exception in cancelPopUp ");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupManager is null, ");
            sLogUtility.warn(PhoneHmiLogIds.PSM_CP_MPOPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
        return cancelStatus;
    }

    /**
     * @brief Method to update popup
     * @param receiptNo : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : update status
     */
    @Override
    public boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo) {
        boolean updateStatus = false;
        if (mPopupManager != null) {
            try {
                updateStatus = mPopupManager.update(receiptNo, popupUpdateInfo);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "update status = " + updateStatus);
                sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS, updateStatus,
                        "update status = " + updateStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
                TraceLog.exceptionLog("exception in updatePopUp ", exception);
                sLogUtility.warn(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS_EXCEPTION,
                        exception.getMessage(), "exception in updatePopUp ");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupManager is null, ");
            sLogUtility.warn(PhoneHmiLogIds.PSM_UP_MPOPUP_MNGR_NULL);
        }
        return updateStatus;
    }

    /**
     * @brief Method to cancel all pairing popups.
     * @return boolean : status of canceling pairing popup.
     */
    @Override
    public boolean cancelAllPairingPopups() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Cancel All pairing popups called");
        sLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_MODEL_CANCEL_PAIRING_POPUPS_CALLED);
        return checkAndCloseAllPairingPopups();
    }

    /**
     * @brief Overridden function used to check and clear the pairing popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    @Override
    public void clearPairingPopupId(int popupId, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupId : "
                + popupId + " receiptNumber : " + receiptNumber);
        sLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_MODEL_CLEAR_POPUP_ID, new Integer[]{popupId, receiptNumber},
                "popupId_" + popupId + "_receiptNumber" + receiptNumber);
        if (mPairingPopupStatusList != null && mPairingPopupStatusList.containsKey(popupId)
                && mPairingPopupStatusList.get(popupId) == receiptNumber) {
            mPairingPopupStatusList.remove(popupId);
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel all popups
     */
    @Override
    public void cancelAllPopups() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Cancel All popups called");
        sLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_MODEL_CANCEL_ALL_POPUPS_CALLED);
        checkAndCloseAllPairingPopups();
        checkForOtherPopupShowing();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check and add popup to the pending list.
     * @param requestPopupObject : Instance of PopupObject
     */
    private void checkAndAddPopupToPendingList(@NonNull PopupObject requestPopupObject) {
        TraceLog.entryLog();
        if (requestPopupObject != null && mPopupRequestList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PopupServiceModel_checkAndAddPopupToPendingList()_pending popups = "
                            + mPopupRequestList
                            .size());
            sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_CHECK_AND_ADD_PENDING_LIST, mPopupRequestList
                    .size(), "PopupServiceModel_checkAndAddPopupToPendingList()_pending popups : "
                    + mPopupRequestList.size());
            if (!mPopupRequestList.isEmpty()) {
                for (PopupObject popupObject : mPopupRequestList) {
                    if (popupObject != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupObject.getPopupId() :"
                                + popupObject.getPopupId() + " requestPopupObject.getPopupId"
                                + "() : " + requestPopupObject.getPopupId());
                        sLogUtility.info(PhoneHmiLogIds.POPUP_MODEL_CHECK_PENDING_LIST_POPUP_ID,
                                new Integer[]{popupObject.getPopupId(), requestPopupObject
                                        .getPopupId()}, "popupObject.getPopupId()_" + popupObject
                                        .getPopupId() + "_requestPopupObject.getPopupId()"
                                        + requestPopupObject.getPopupId());
                        if (popupObject.getPopupId() == requestPopupObject.getPopupId()) {
                            mPopupRequestList.remove(popupObject);
                            mPopupRequestList.add(requestPopupObject);
                            break;
                        } else {
                            // Do nothing
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "popupObject is null");
                        sLogUtility.warn(PhoneHmiLogIds.PSM_CAAPTPL_POPUP_OBJ_NULL);
                    }
                }
            } else {
                mPopupRequestList.add(requestPopupObject);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "request added to the list");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "requestPopupObject is null, ");
            sLogUtility.warn(PhoneHmiLogIds.PSM_CAAPTPL_RQST_POPUP_OBJ_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the receipt number and then showing the popup.
     * @param popupObject : Instance of PopupObject.
     * @return int : Returns the receipt number.
     */
    private int getReceiptNumberAndShowPopup(PopupObject popupObject) {
        TraceLog.entryLog();
        int receiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

        if (popupObject != null && mPopupManager != null) {
            try {
                receiptNumber = mPopupManager.show(popupObject.getExtPopupReqInfo(), popupObject
                        .getExtPopupNotificationListener());
            } catch (IllegalArgumentException exception) {
                TraceLog.exceptionLog("IllegalArgumentException", exception);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IllegalArgumentException "
                        + exception.getMessage());
                sLogUtility.error(PhoneHmiLogIds
                        .POPUP_SERVICE_MODEL_POPUP_ILLEGAL_ARGUMENT_EXCEPTION, exception
                        .getMessage(), "IllegalArgumentException " + exception.getMessage());
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("RemoteException", exception);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RemoteException " + exception
                        .getMessage());
                sLogUtility.warn(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_REMOTE_EXCEPTION,
                        exception.getMessage(), "RemoteException " + exception.getMessage());
            }
            popupObject.getPopupHandlerLister().onPopupShowComplete(receiptNumber);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PopupServiceModel_showPopup()_receiptNumber = " + receiptNumber);
            sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER,
                    receiptNumber, "PopupServiceModel_showPopup()_receiptNumber : " + receiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "popupObject is null, ");
            sLogUtility.warn(PhoneHmiLogIds.PSM_GRNASP_POPUP_OBJ_NULL);
        }
        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * @brief Method to check whether any pairing popups are visible or not.
     * @return boolean : Status of pairing sequence popup.
     */
    public boolean getPairingPopupShowStatus() {
        TraceLog.entryLog();
        boolean isPairingPopupShowing = false;
        if (mPairingPopupStatusList != null && mPairingPopupStatusList.size() > PhoneHmiConstants
                .DEFAULT_INDEX_ZERO) {
            isPairingPopupShowing = true;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPairingPopupStatusList is null or size zero!");
            sLogUtility.warn(PhoneHmiLogIds.PSM_GET_PAIRING_POPUP_OBJ_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPairingPopupShowing" + isPairingPopupShowing);
        sLogUtility.info(PhoneHmiLogIds.PSM_GET_PAIRING_POPUP_SHOW_STATUS, isPairingPopupShowing);
        TraceLog.exitLog();
        return isPairingPopupShowing;
    }

    /**
     * @brief This class handles PopupService Connection callbacks.
     */
    private class PopupServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established,with the
         *        of the communication channel to the Service.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            ExtSrvManager.setBinder(service);
            IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
            if (popupManager != null) {
                PopupManager.setBinder(popupManager);
                mPopupManager = PopupManager.getInstance();
                mPopupBindStatus = true;
                checkPendingPopups();
                registerEsmFwReceiver();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "popupManager is null");
                sLogUtility.warn(PhoneHmiLogIds.PSM_OSC_POPUP_MNGR_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to check pending popup requests.
         */
        private void checkPendingPopups() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PopupServiceModel_checkPendingPopups()_pending popups = " + mPopupRequestList.size());
            sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_PENDING_POPUPS, mPopupRequestList.size(),
                    "PopupServiceModel_checkPendingPopups()_pending popups : " + mPopupRequestList.size());
            if (mPopupManager != null && !mPopupRequestList.isEmpty()) {
                Iterator<PopupObject> iterator = mPopupRequestList.iterator();
                while (iterator.hasNext()) {
                    PopupObject popupObject = iterator.next();
                    showPopup(popupObject);
                    mPopupRequestList.remove(popupObject);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mObjectList cleared");
                sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_PENDING_POPUPS_CLEARED, mPopupRequestList.size(),
                        "mObjectList cleared");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupManager is null or mObjectList.isEmpty()");
                sLogUtility.warn(PhoneHmiLogIds.PSM_CPP_MPOPUP_MNGR_NULL_OR_MOBJ_LIST_EMPTY);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mPopupBindStatus = false;
            mBindRequested = false;
            unRegisterEsmFwReceiver();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupServiceConnection : onServiceDisconnected");
            sLogUtility.info(PhoneHmiLogIds.POPUP_SERVICE_MODEL_POPUP_SERVICE_DISCONNECTED,
                    "PopupServiceConnection : onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method to register ESM FwService Receiver.
     */
    private void registerEsmFwReceiver() {
        TraceLog.entryLog();
        IntentFilter intent = new IntentFilter();
        intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intent.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        mContext.registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        sLogUtility.info(PhoneHmiLogIds.PSM_REGISTER_FW_CRASH_RECEIVER);
        TraceLog.exitLog();
    }

}
