
/**
 * @file        PersonalAccountPopupModel.java
 * @brief       Implementation of IPersonalAccountPopupModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Implementation of IPersonalAccountPopupModel.
 */
public class PersonalAccountPopupModel implements IPersonalAccountPopupModel {

    /**
     * Instance of PersonalAccountPopupModel.
     */
    private static PersonalAccountPopupModel sInstance;

    /**
     * Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of PopupServiceConnection.
     */
    private PopupServiceConnection mPopupServiceConnection = new PopupServiceConnection();

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mIsEntryPoup = false;

    /**
     * Instance of HashMap.
     */
    private ConcurrentHashMap<Integer, Integer> mPopupStatusList = new ConcurrentHashMap<>();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of BroadcastReceiver for Framework service restart event
     */
    private final BroadcastReceiver mFwServicesRestartBroadcastReceiver = new BroadcastReceiver() {

        /**
         * @brief Invoked when a broadcast is received.
         * @param   context : context of the calling application.
         * @param   intent : intent received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            mLogUtility.info(LogUtilityConstants.PA_RECEIVER_ON_FW_RESTART_INTENT,
                    intent.getAction());
            rebindRestartedFwService(intent);
        }
    };



    /**
     * @brief Constructor for PersonalAccountPopupModel.
     * @param context : Instance of Context.
     */
    private PersonalAccountPopupModel(Context context) {
        mContext = context;
    }

    /**
     * @brief To get the instance of PersonalAccountPopupModel
     * @param context : Instance of Context.
     * @return PersonalAccountPopupModel : PersonalAccountPopupModel instance
     */
    public static synchronized PersonalAccountPopupModel getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PersonalAccountPopupModel(context);
        }
        return sInstance;
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     */
    @Override
    public int showPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
                    ExtPopupNotificationListener popupNotificationListener) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_SHOW_POPUP_POPUP_TYPE, popupType);
        int status = UiConstants.DEFAULT_SHOWING_STATUS;
        if (popupType == UiConstants.POPUP_TYPE_WELCOME_ON_START) {
            mIsEntryPoup = true;
        } else {
            mIsEntryPoup = false;
        }
        mReqInfo = reqInfo;
        mPopupNotificationListener = popupNotificationListener;
        if (!mBindStatus) {
            bindPopupService();

        } else {
            status = handlePopUpDisplay(popupType);
        }
        return status;
    }

    /**
     * @brief Method used to handle different popups.
     * @param popupType : Type of Popup to be displayed.
     * @return int : Status.
     */
    private int handlePopUpDisplay(int popupType) {
        int status = UiConstants.DEFAULT_SHOWING_STATUS;
        mLogUtility.info(LogUtilityConstants.PA_POPUP_MODEL_HANDLE_POPUP_DISPLAY_POPUP_TYPE, popupType);
        switch (popupType) {
            case UiConstants.POPUP_TYPE_WELCOME_ON_START:
                if (mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME_ON_START) != null) {
                    dismissPopup(mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME_ON_START));
                }
                status = show(popupType, mReqInfo, mPopupNotificationListener);
                break;

            case UiConstants.POPUP_TYPE_WELCOME:
                if (mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME) != null) {
                    dismissPopup(mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME));
                }
                if (PersonalAccountServiceInterfaceManager.getInstance().getValetModeStatus()
                        != PersonalAccountConstants.VALET_MODE_ACTIVE) {
                    status = show(popupType, mReqInfo, mPopupNotificationListener);
                }
                break;

            case UiConstants.POPUP_TYPE_LOADING:
                if (mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME) != null) {
                    dismissPopup(mPopupStatusList.get(UiConstants.POPUP_TYPE_WELCOME));
                }
                if (mPopupStatusList.get(UiConstants.POPUP_TYPE_LOADING) != null) {
                    dismissPopup(mPopupStatusList.get(UiConstants.POPUP_TYPE_LOADING));
                }
                status = show(popupType, mReqInfo, mPopupNotificationListener);
                break;

            case UiConstants.POPUP_DRIVER_DISTRACTION:
            case UiConstants.POPUP_TYPE_CANCEL_WELCOME:
            case UiConstants.POPUP_TYPE_CONFIRM_CANCEL:
            case UiConstants.POPUP_TYPE_VALET_MODE_ENTRY:
            case UiConstants.POPUP_TYPE_VALET_MODE_NOT_ACTIVATED:
            case UiConstants.POPUP_TYPE_VALET_MODE_PIN_CONDITION:
            case UiConstants.POPUP_TYPE_VALET_MODE_ACTIVATED:
            case UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATED:
            case UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY:
            case UiConstants.POPUP_TYPE_PREFERENCE_POPUP:
            case UiConstants.POPUP_DELETE_PROFILE:
            case UiConstants.POPUP_TYPE_PASSENGER_MEMORY_SEAT_POPUP:
                if (mPopupStatusList.get(UiConstants.POPUP_TYPE_VALET_MODE_ENTRY) != null) {
                    dismissPopup(mPopupStatusList.get(UiConstants.POPUP_TYPE_VALET_MODE_ENTRY));
                }
                status = show(popupType, mReqInfo, mPopupNotificationListener);
                break;
            default:
                mLogUtility.info(LogUtilityConstants.PA_POPUP_MODEL_HANDLE_POPUP_DISPLAY_INVALID);
                break;
        }
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber) {
        boolean status = false;
        try {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_POPUP_RECEIPT_NUMBER, mPopUpReceiptNumber);
            status = PopupManager.getInstance().cancel(mPopUpReceiptNumber, true);
        } catch (RemoteException exception) {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_POPUP_EXCEPTION, exception.getMessage());
        }
        mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_POPUP_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to show the popup.
     * @param popupType : Type popup displaying.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     */
    private int show(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        int status = UiConstants.DEFAULT_SHOWING_STATUS;
        mLogUtility.info(LogUtilityConstants.PA_POPUP_SHOW_POPUP_TYPE, popupType);
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
            mLogUtility.info(LogUtilityConstants.PA_POPUP_SHOW_POPUP_TYPE_STATUS, status);
        } catch (RemoteException exception) {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_SHOW_POPUP_TYPE_EXCEPTION, status);
        }
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public synchronized void dismissAllPopup() {
        if (mPopupStatusList != null) {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_ALL);
            synchronized (mPopupStatusList) {
                Iterator iterator = mPopupStatusList.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry pair = (Map.Entry) iterator.next();
                    try {
                        int popupReceiptNumber = (int) pair.getValue();
                        int popupType = (int) pair.getKey();
                        boolean excludeLoadingPopup = false;
                        if (popupType == UiConstants.POPUP_TYPE_LOADING ||
                                popupType == UiConstants.POPUP_TYPE_WELCOME) {
                            excludeLoadingPopup = PersonalAccountUtilities.isOnConfigChanges();
                        }
                        if (!excludeLoadingPopup && popupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
                            boolean status = PopupManager.getInstance().cancel(popupReceiptNumber, true);
                            mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_ALL_RECEIPT_NUMBER,
                                    popupReceiptNumber);
                            mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_ALL_STATUS, status);
                            if (status) {
                                iterator.remove();
                            }
                        }
                    } catch (RemoteException exception) {
                        mLogUtility.info(LogUtilityConstants.PA_POPUP_DISMISS_ALL_EXCEPTION, exception.getMessage());
                    }
                }
            }
        }
    }

    /**
     * @brief Method used ti register intents for receiver.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_REGISTER_INTENT, popupReceiptNumber);
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
    }

    /**
     * @brief Method to dismiss popup with type
     * @param popupType : Type of popup
     * @return boolean : Status of operation
     */
    @Override
    public boolean dismissWithType(int popupType) {
        mLogUtility.info(LogUtilityConstants.PA_DISMISS_WITH_TYPE_ENTRY);
        boolean cancelStatus = false;
        if (mPopupStatusList != null) {
            if (mPopupStatusList.containsKey(popupType)) {
                mLogUtility.info(LogUtilityConstants.PA_POPUP_LIST_CONTAINS_KEY);
                int receiptNumber = mPopupStatusList.get(popupType);
                mLogUtility.info(LogUtilityConstants.PA_POPUP_LIST_CONTAINS_KEY_RECEIPT_NUMBER, receiptNumber);
                try {
                    cancelStatus = PopupManager.getInstance().cancel(receiptNumber, true);
                    mLogUtility.info(LogUtilityConstants.PA_POPUP_CANCEL_WITH_TYPE_STATUS, cancelStatus);
                    if (cancelStatus) {
                        mPopupStatusList.remove(popupType);
                    }

                } catch (RemoteException exception) {
                    mLogUtility.info(LogUtilityConstants.PA_POPUP_CANCEL_WITH_TYPE_EXCEPTION, exception.toString());
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_POPUP_LIST_NOT_CONTAINS_KEY);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_CANCEL_WITH_TYPE_LIST_NULL);
            mLogUtility.info(LogUtilityConstants.PA_DISMISS_WITH_TYPE_LIST_EMPTY);
        }
        mLogUtility.info(LogUtilityConstants.PA_DISMISS_WITH_TYPE_EXIT);
        return cancelStatus;
    }

    /**
     * Method to return popup Service Connection status
     * @return
     */
    @Override
    public boolean isPopupServiceConnected() {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_SERVICE_IS_CONNECTED, mBindStatus);
        return mBindStatus;
    }

    /**
     * @brief Method used to force remove popup showStatus.
     */
    @Override
    public void onForceRemovePopupShowStatus(int popupType) {
        if (mPopupStatusList != null && mPopupStatusList.get(popupType) != null) {
            mPopupStatusList.remove(popupType);
        }
    }

    /**
     * @brief Method used to bind popup service.
     */
    public void bindPopupService() {
        mLogUtility.info(LogUtilityConstants.PA_BIND_POPUP_SERVICE_ENTRY);
        try {
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (mContext.getApplicationContext().bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(LogUtilityConstants.PA_BIND_POPUP_SERVICE_SUCCESS);

            } else {
                mLogUtility.info(LogUtilityConstants.PA_BIND_POPUP_SERVICE_FAILED);
            }
        } catch (SecurityException exception) {
            mLogUtility.info(LogUtilityConstants.PA_BIND_POPUP_SERVICE_EXCEPTION, exception.toString());
        }
        mLogUtility.info(LogUtilityConstants.PA_BIND_POPUP_SERVICE_EXIT);
    }

    /**
     * Method for update receipt number to list
     * @param type : value of type
     * @param receiptNumber : value of receipt number
     */
    public void updateReceiptNumber(int type, int receiptNumber) {
        if (mPopupStatusList != null) {
            mLogUtility.info(LogUtilityConstants.PA_UPDATE_RECEIPT_NUMBER_TYPE, type);
            mLogUtility.info(LogUtilityConstants.PA_UPDATE_RECEIPT_NUMBER_R_NUMBER, receiptNumber);
            mPopupStatusList.put(type, receiptNumber);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_MODEL_UPDATE_RECEIPT_NUMBER_STATUS_LIST_NULL);
        }
    }

    /**
     * @brief Method to get popup display status
     * @param popupType : Type of popup
     * @return boolean : Popup display status
     */
    public boolean getPopupDisplayStatus(int popupType) {
        boolean popupDisplayStatus = false;
        if (mPopupStatusList.get(popupType) != null) {
            popupDisplayStatus = true;
        }
        mLogUtility.info(LogUtilityConstants.PA_POPUP_DISPLAY_STATUS, popupDisplayStatus);
        return popupDisplayStatus;
    }

    /**
     * @brief Method to remove popup status from the PopupStatusList
     * @param popupType : Type of popup
     */
    public void removePopupStatus(int popupType) {
        if (mPopupStatusList.get(popupType) != null) {
            mPopupStatusList.remove(popupType);
            mLogUtility.info(LogUtilityConstants.PA_POPUP_REMOVE_POPUP_STATUS, popupType);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_MODEL_REMOVE_POPUP_STATUS_NULL);
        }
    }


    /**
     * @brief PopupServiceConnection class used to handle service connection events.
     */
    class PopupServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                mLogUtility.info(LogUtilityConstants
                        .PA_EXTENDED_SERVICE_CONNECTED);
                ExtSrvManager.setBinder(service);
                IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
                if (popupManager != null) {
                    mLogUtility.info(LogUtilityConstants
                            .PA_EXTENDED_SERVICE_BINDER_IS_NOT_NULL);
                    PopupManager.setBinder(popupManager);
                    registerFwServiceReceiver();
                    mBindStatus = true;
                    mLogUtility.info(LogUtilityConstants
                            .PA_EXTENDED_SERVICE_BINDER_IS_ENTRY_POPUP, mIsEntryPoup);
                    if (mIsEntryPoup) {
                        showPopup(UiConstants.POPUP_TYPE_WELCOME_ON_START, mReqInfo, mPopupNotificationListener);
                    }
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_EXTENDED_SERVICE_BINDER_IS_NULL);
                }
            }
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(LogUtilityConstants
                    .PA_EXTENDED_SERVICE_DISCONNECTED);
            unRegisterFwServiceReceiver();
            mBindStatus = false;
        }

        /**
         * @brief Method to unregister receiver
         */
        private void unRegisterFwServiceReceiver() {
            mLogUtility.info(LogUtilityConstants
                    .PA_REBIND_UNREGISTER_FW_RESTART_ENTRY);
            if (mContext != null) {
                mContext.unregisterReceiver(mFwServicesRestartBroadcastReceiver);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_REBIND_UNREGISTER_FW_RESTART_CONTEXT_NULL);
            }
            mLogUtility.info(LogUtilityConstants
                    .PA_REBIND_UNREGISTER_FW_RESTART_EXIT);
        }

        /**
         * @brief Method to register receiver
         */
        private void registerFwServiceReceiver() {
            mLogUtility.info(LogUtilityConstants
                    .PA_REBIND_REGISTER_FW_RESTART_ENTRY);
            IntentFilter filter = new IntentFilter();
            filter.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
            if (mContext != null) {
                mContext.registerReceiver(mFwServicesRestartBroadcastReceiver, filter, Const.ACCESS_MELCO_SERVICES,
                        null);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_REBIND_REGISTER_FW_RESTART_CONTEXT_NULL);
            }
            mLogUtility.info(LogUtilityConstants
                    .PA_REBIND_REGISTER_FW_RESTART_EXIT);
        }
    }


    /**
     * Method for rebind restarted Fw Service
     *
     * @param intent instance of intent
     */
    private void rebindRestartedFwService(Intent intent) {
        mLogUtility.info(LogUtilityConstants
                .PA_REBIND_RESTART_FW_SERVICE_ENTRY);
        if (intent != null) {
            mLogUtility.info(LogUtilityConstants
                    .PA_POPUP_SERVICE_BINDER_INTENT_IS_NOT_NULL);
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                IBinder popupservice = bundle.getBinder(Const.POPUP_SERVICE);
                if (popupservice != null) {
                    mLogUtility.info(LogUtilityConstants.PA_POP_UP_BINDER_NOT_NULL);
                    PopupManager.setBinder(popupservice);
                }
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_POPUP_SERVICE_BINDER_IS_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_POPUP_SERVICE_BINDER_INTENT_IS_NULL);
        }
        mLogUtility.info(LogUtilityConstants
                .PA_REBIND_RESTART_FW_SERVICE_EXIT);
    }
}


