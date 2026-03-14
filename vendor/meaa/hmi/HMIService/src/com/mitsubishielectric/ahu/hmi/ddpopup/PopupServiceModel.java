/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class PopupServiceModel implements IPopupServiceModel {

    public static final String TAG = PopupServiceModel.class.getSimpleName();
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.extendedservicemanager";
    public static final String ESM_SERVICE = "com.mitsubishielectric.ahu.efw.extendedservicemanager.ExtSrvMngService";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static ConcurrentHashMap<Integer, String> sReceiptCancelMap = new ConcurrentHashMap<>();
    private static IPopupServiceModel sPopupModel;
    /**
     * Variable to denote bind requested or not.
     */
    private boolean mBindRequested = false;
    /**
     * List of pending Popup requests.
     */
    private CopyOnWriteArrayList<PopupDataWrapper> mPopupRequestList = new CopyOnWriteArrayList<>();
    /**
     * Boolean to denote popup bind status.
     */
    private boolean mPopupBindStatus = false;
    private Context mContext;
    private PopupManager mPopupManager;
    private ConcurrentHashMap<Integer, Integer> mPopupStatusList = new ConcurrentHashMap<>();
    private Handler mHandler;
    private ConcurrentHashMap<Integer, Integer> mPopupList = new ConcurrentHashMap<>();
    /**
     * @brief Variable to store popup service binder runnable.
     */

    private final Runnable mCheckPopupServiceBinderAction = () -> {
        IBinder popupManager = ExtSrvManager.getInstance().getService(POPUP_SERVICE);
        setPopupServiceBinder(mContext, popupManager);
    };

    /**
     * @param context : Instance of Context.
     * @brief Constructor used to initialize service instance.
     */
    private PopupServiceModel(Context context) {
        mContext = context;
        mHandler = new Handler();
    }

    /**
     * @param context : Instance of {@link Context}
     * @return IPopupServiceModel : Instnce of IPopupServiceModel.
     * @brief Method to get instance of IPopupServiceModel
     */
    public static synchronized IPopupServiceModel getInstance(Context context) {
        if (sPopupModel == null) {
            GLog.d(TAG, "sPopupModel is null");
            sPopupModel = new PopupServiceModel(context);
        } else {
            GLog.d(TAG, "sPopupModel is not null");
        }
        return sPopupModel;
    }

    /**
     * @brief Method used to bind PopupService.
     */
    private void bindPopupService() {
        PopupServiceConnection serviceConnection;
        try {
            GLog.d(TAG, "bindPopupService()");

            if (mContext != null) {
                GLog.d(TAG,
                        "mBindRequested : " + mBindRequested);
                if (!mBindRequested) {
                    serviceConnection = new PopupServiceConnection();
                    Intent extSrvMngIntent = new Intent();
                    extSrvMngIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
                    mBindRequested = true;
                    mContext.bindService(extSrvMngIntent, serviceConnection, Context.BIND_AUTO_CREATE);
                }
            } else {
                GLog.d(TAG, "mContext is null");
            }
        } catch (SecurityException exception) {
            GLog.d(TAG, "BindPopupService Exception : "
                    + exception.getMessage());
        }
    }

    @Override
    public int showPopup(@NonNull PopupDataWrapper popupDataWrapper) {
        int receiptNumber = Constants.INVALID_RECEIPT;
        if (popupDataWrapper != null) {
            GLog.d(TAG, "popupObject.getPopupId() " + popupDataWrapper.getPopupId());
            GLog.d(TAG, "mPopupBindStatus " + mPopupBindStatus);
            if (!mPopupBindStatus) {
                checkAndAddPopupToPendingList(popupDataWrapper);
                mBindRequested = false;
                bindPopupService();
            } else {
                if (mPopupManager != null) {
                    Integer popUpIdFromPopUpList = mPopupList.get(popupDataWrapper.getPopupId());
                    if (popUpIdFromPopUpList != null) {
                        boolean cancelStatus = cancelPopup(popUpIdFromPopUpList);
                        if (!cancelStatus) {
                            if (sReceiptCancelMap == null) {
                                updateReceiptCancelMap(new ConcurrentHashMap<>());
                            }
                            sReceiptCancelMap.put(popUpIdFromPopUpList, Constants.CANCEL_POPUP);
                        }
                    }
                    receiptNumber = getReceiptNumberAndShowPopup(popupDataWrapper);
                    mPopupList.put(popupDataWrapper.getPopupId(), receiptNumber);
                    mPopupStatusList.put(popupDataWrapper.getPopupId(), receiptNumber);
                    GLog.d(TAG, "showPopup receiptNumber: " + receiptNumber);
                } else {
                    GLog.d(TAG, "mPopupManager is null");
                }
            }
        } else {
            GLog.d(TAG, "popupObject is null");
        }
        return receiptNumber;
    }

    /**
     * @param receiptCancelMap : Contains the popup list.
     * @brief This function used to set cancel failed popups list.
     */
    private static void updateReceiptCancelMap(ConcurrentHashMap<Integer, String> receiptCancelMap) {
        sReceiptCancelMap = receiptCancelMap;
    }

    /**
     * @return ConcurrentHashMap&lt;Integer, String&gt; : Returns the popup list.
     * @brief Overridden function used to get cancel failed popups list.
     */
    @NonNull
    @Override
    public ConcurrentHashMap<Integer, String> getReceiptCancelMapList() {
        return sReceiptCancelMap;
    }

    /**
     * @param receiptCancelMap : Contains the popup list.
     * @brief Overridden function used to set cancel failed popups list.
     */
    @Override
    public void setReceiptCancelMapList(@NonNull ConcurrentHashMap<Integer, String> receiptCancelMap) {
        updateReceiptCancelMap(receiptCancelMap);
    }

    /**
     * @param context : Context object
     * @param binder  : IBinder object
     * @brief method to set popup service binder
     */
    @Override
    public void setPopupServiceBinder(Context context, IBinder binder) {
        mContext = context;
        if (binder == null) {
            GLog.d(TAG, "PopupService binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckPopupServiceBinderAction,
                        Constants.EXTENDED_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                GLog.d(TAG, "mHandler null");
            }
        } else {
            mHandler.removeCallbacks(mCheckPopupServiceBinderAction);
            GLog.d(TAG, "CHECK PopupService binder is not null");
            PopupManager.setBinder(binder);
            mBindRequested = false;
            bindPopupService();
        }
    }

    /**
     * @param receiptNo : receipt no of the popup that needs to be canceled
     * @return boolean : Cancel status
     * @brief Overridden method to show popup.
     */
    @Override
    public boolean cancelPopup(int receiptNo) {
        boolean cancelStatus = false;
        if (mPopupManager != null) {
            try {
                cancelStatus = mPopupManager.cancel(receiptNo, true);
                GLog.d(TAG, "cancel status = " + cancelStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
            }
        } else {
            GLog.d(TAG, "mPopupManager is null, ");
        }

        return cancelStatus;
    }

    /**
     * @param receiptNo       : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : update status
     * @brief Method to update popup
     */
    @Override
    public boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo) {
        boolean updateStatus = false;
        if (mPopupManager != null) {
            try {
                updateStatus = mPopupManager.update(receiptNo, popupUpdateInfo);
                GLog.d(TAG, "update status = " + updateStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
            }
        } else {
            GLog.d(TAG, "mPopupManager is null, ");
        }
        return updateStatus;
    }

    /**
     * @param requestPopupDataWrapper : Instance of PopupObject
     * @brief Method used to check and add popup to the pending list.
     */
    private void checkAndAddPopupToPendingList(@NonNull PopupDataWrapper requestPopupDataWrapper) {
        if (requestPopupDataWrapper != null && mPopupRequestList != null) {
            GLog.d(TAG,
                    "PopupServiceModel_checkAndAddPopupToPendingList()_pending popups = "
                            + mPopupRequestList
                            .size());
            if (!mPopupRequestList.isEmpty()) {
                for (PopupDataWrapper popupDataWrapper : mPopupRequestList) {
                    if (popupDataWrapper != null) {
                        GLog.d(TAG, "popupObject.getPopupId() :"
                                + popupDataWrapper.getPopupId() + " requestPopupObject.getPopupId"
                                + "() : " + requestPopupDataWrapper.getPopupId());
                        if (popupDataWrapper.getPopupId() == requestPopupDataWrapper.getPopupId()) {
                            mPopupRequestList.remove(popupDataWrapper);
                            mPopupRequestList.add(requestPopupDataWrapper);
                            break;
                        } else {
                            // Do nothing
                        }
                    } else {
                        GLog.d(TAG, "popupObject is null");
                    }
                }
            } else {
                mPopupRequestList.add(requestPopupDataWrapper);
                GLog.d(TAG, "request added to the list");
            }
        } else {
            GLog.d(TAG, "requestPopupObject is null, ");
        }
    }

    /**
     * @param popupDataWrapper : Instance of PopupObject.
     * @return int : Returns the receipt number.
     * @brief Method used for getting the receipt number and then showing the popup.
     */
    private int getReceiptNumberAndShowPopup(PopupDataWrapper popupDataWrapper) {
        int receiptNumber = Constants.INVALID_RECEIPT;
        if (popupDataWrapper != null && mPopupManager != null) {
            try {
                receiptNumber = mPopupManager.show(popupDataWrapper.getExtPopupReqInfo(), popupDataWrapper
                        .getExtPopupNotificationListener());
            } catch (IllegalArgumentException exception) {
                GLog.d(TAG, "IllegalArgumentException " + exception.getMessage());
            } catch (RemoteException exception) {
                GLog.d(TAG, "RemoteException " + exception.getMessage());
            }
            popupDataWrapper.getPopupHandlerLister().onPopupShowComplete(receiptNumber);
            GLog.d(TAG, "PopupServiceModel_showPopup()_receiptNumber = " + receiptNumber);
        } else {
            GLog.d(TAG, "Ivalid data");
        }
        return receiptNumber;
    }


    private class PopupServiceConnection implements ServiceConnection {
        /**
         * @param name    : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *                now make calls on.
         * @brief This function is called when a connection to the Service has been established,with the
         * of the communication channel to the Service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ExtSrvManager.setBinder(service);
            IBinder popupManager = ExtSrvManager.getInstance().getService(POPUP_SERVICE);
            if (popupManager != null) {
                PopupManager.setBinder(popupManager);
                mPopupManager = PopupManager.getInstance();
                mPopupBindStatus = true;
                checkPendingPopups();
            } else {
                GLog.d(TAG, "onServiceConnected failed: IBinder = null");
            }
        }

        /**
         * @brief Method to check pending popup requests.
         */
        private void checkPendingPopups() {
            if (mPopupManager != null && !mPopupRequestList.isEmpty()) {
                Iterator<PopupDataWrapper> iterator = mPopupRequestList.iterator();
                while (iterator.hasNext()) {
                    PopupDataWrapper popupDataWrapper = iterator.next();
                    showPopup(popupDataWrapper);
                    mPopupRequestList.remove(popupDataWrapper);
                }
            } else {
                GLog.d(TAG, "checkPendingPopups: mPopupManager = " + mPopupManager);
            }
        }

        /**
         * @param name : The concrete component name of the service.
         * @brief This function is called when a connection to the Service has been lost.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mPopupBindStatus = false;
            mBindRequested = false;
        }
    }
}
