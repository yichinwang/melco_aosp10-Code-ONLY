/**
 * @file       SiriusxmServiceInterfaceManager.java
 * @brief      SiriusxmServiceInterfaceManager This class creates a connection with Siriusxm
 *             service class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.siriusxm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeDetailModel;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModePropertyPool;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SiriusxmServiceInterfaceManager extends ISiriusxmDiagnosticCallback.Stub
        implements ISiriusxmServiceManager, ServiceConnection {


    /**
     * Member variable to hold the static instance of SiriusxmServiceInterfaceManager.
     */
    private static SiriusxmServiceInterfaceManager sSiriusxmServiceInterfaceManager;

    /**
     * @brief Variable contains reference of ISiriusxmServiceManager.
     */
    private ISiriusxmServiceInterface mSiriusxmServiceInterface = null;

    /**
     * @brief Variable contains reference of ISiriusxmDiagnosticInterface.
     */
    private ISiriusxmDiagnosticInterface mSiriusxmDiagInterface = null;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogerInstance;

    /**
     * Member to store SDAR Values.
     */
    private Map<Integer, String> mSdarValues = null;

    /**
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private DealerModeProperty mChangedDealerModeId;

    private boolean mIsFirstEngModeDataRec = false;

    /**
     * Memeber variable to store the EngMode started status
     */
    private boolean mIsEngModeStared = false;

    private DealerModeDetailModel mDealerModeDetailModel;

    private String mIsUartEnabled = "0";

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * @brief Constructor of SiriusxmServiceInterfaceManager class.
    */
    public SiriusxmServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mDealerModePropertyPool != null) {
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(DealerModeHmiConstants
                    .DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .SIRIUSXM_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get static instance of LogDogServiceInterfaceManager.
     * @return LogDogServiceInterfaceManager : Instance of LogDogServiceInterfaceManager.
     */
    public static SiriusxmServiceInterfaceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (sSiriusxmServiceInterfaceManager == null) {
            sSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        }
        return sSiriusxmServiceInterfaceManager;
    }


    /**
     * @param sdarProxyValue : SDAR Proxy Value
     * @brief Method to load the sdarValues to map.
     */
    public void loadSdarMap(int sdarProxyValue) {

        String sdarAllInitValue;
        if (sdarProxyValue == DealerModeHmiConstants.PROXI_PRESENCE
                || sdarProxyValue == DealerModeHmiConstants.PROXI_PRESENCE_2) {
            sdarAllInitValue = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
        } else {
            sdarAllInitValue = DealerModeHmiConstants.DEALER_MODE_NOT_PRESENT_VALUE;
        }
        mSdarValues = new HashMap<>();


        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40, sdarAllInitValue);
        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_FIRMWARE_VER_X40, sdarAllInitValue);
        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28, sdarAllInitValue);
        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28, sdarAllInitValue);
    }


    /**
     * @return mSdarValues : Sdar values map.
     * @brief Method to get sdarValue Map.
     */
    public Map<Integer, String> getSdarValueMap(int sdarProxyValue) {
        if (mSdarValues == null || mSdarValues.isEmpty()) {
            loadSdarMap(sdarProxyValue);
        }
        return mSdarValues;
    }

    /**
     * @brief Method to get RadioID
     * @return String : RadioID.
     */
    public String getRadioId() {
        String retValue = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
        try {
            retValue = mSiriusxmDiagInterface.getRadioId();
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_GET_EMMA_RADIO_ID_VALUE, retValue);
        } catch (RemoteException exception) {
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_GET_RADIO_ID_REMOTE_EXCEPTION, exception.getMessage());
        }
        return retValue;
    }


    /**
     * @brief  Method to bind LogDogService.
     * @param context : context of the Fragment Activity
     */
    @Override
    public void bindSiriusxmService(Context context) {
        TraceLog.entryLog();
        if (mIsBound) {
            return;
        }
        if (mSiriusxmServiceInterface == null) {

            Intent siriusxmSrvMngIntent = new Intent();
            //bind to logdog service with package and class name
            siriusxmSrvMngIntent.setClassName(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME,
                    SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);

            siriusxmSrvMngIntent.putExtra(DealerModeServiceConstants.DEALER_MODE_BINDER_TYPE,
                    DealerModeServiceConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(siriusxmSrvMngIntent, this,
                    Context.BIND_AUTO_CREATE)) {
                mLogerInstance.info(DealerModeLogIds
                        .SIRIUSXM_INTERFACE_MANAGER_BINDING_SUCCESSFUL);
                mIsBound = true;
            } else {
                mLogerInstance.warn(DealerModeLogIds
                        .SIRIUSXM_INTERFACE_MANAGER_BINDING_FAILED);
            }
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .SIRIUSXM_INTERFACE_MANAGER_BINDING_SIRIUSXMSERVICE_ALREADY_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        if (!mIsBound) {
            return;
        }
        mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
        if (mSiriusxmServiceInterface != null) {
            try {
                mLogerInstance.info(DealerModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTERED_DIAG_CALLBACK);
                mSiriusxmDiagInterface = mSiriusxmServiceInterface.getSiriusxmDiagnosticInterface();
                if (mSiriusxmDiagInterface != null) {
                    mSiriusxmDiagInterface.registerDiagnosticsCallback(this);
                    mLogerInstance.info(DealerModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTER_SIRIUSXM_DIAG_CALLBACK_DONE);
                } else {
                    mLogerInstance.info(DealerModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTER_SIRIUSXM_DIAG_INTERFACE_IS_NULL);
                }
            } catch (RemoteException remoteException) {
                String exception = "Service interface not found" + remoteException;
                mLogerInstance.warn(DealerModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_INTERFACE_NOTFOUND, exception);
            }
        } else {
            String message = "Null binder received";
            mLogerInstance.info(DealerModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_BINDER_RECEIVED, message);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mSiriusxmServiceInterface = null;
        TraceLog.exitLog();

    }


    /**
     * @brief Method to de-initialize Context
     * @param context : context of the Fragment Activity
     */
    public void unBindSiriusxmService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            return;
        }
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmDiagInterface != null) {
                mSiriusxmDiagInterface.stopEngMode();
                mSiriusxmDiagInterface.unRegisterDiagnosticsCallback(this);
            }
            mLogerInstance.info(DealerModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_UNREGISTER_SXM_CALLBACK);
            context.unbindService(this);
            mSiriusxmServiceInterface = null;
            mIsFirstEngModeDataRec = false;
            mIsBound = false;
        } catch (RemoteException remoteException) {
            mLogerInstance.warn(DealerModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_UNBIND_SXM_SERVICE_EXCEPTION,
                    remoteException.toString());
            TraceLog.exceptionLog("unBindSiriusxmService remoteException", remoteException);
        }

        mLogerInstance.info(DealerModeLogIds
                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_UNBIND_SXM_SERVICE);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get ModuleVersionInfo
     */
    public ModuleVersionInfo getModuleVersionInfo() {
        TraceLog.entryLog();
        ModuleVersionInfo moduleVersionInfo = null;
        if (mSiriusxmDiagInterface != null) {
            try {
                moduleVersionInfo = mSiriusxmDiagInterface.getModuleVersionInfo();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getModuleVersionInfo RemoteException", e);
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_SERVICE_GET_MODULE_VER_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return moduleVersionInfo;
    }

    @Override
    public void onNotifyEngModeParamsUpdate(EngModeInfo engModeInfo) throws RemoteException {
        mLogerInstance.info(DealerModeLogIds
                .SIRIUSXM_SERVICE_ON_NOTIFIFY_DEALER_MODE_PARAMS_UPDATE);
        if (engModeInfo != null) {
            List<DealerModeListItem> detailList = mDealerModePropertyPool
                    .getDealerModeDetailList();
            if (!mIsFirstEngModeDataRec) {
                updateSdarInfoValues(engModeInfo);

                switch (detailList.get(0).getPropertyId()) {
                    case DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40:
                        updateSdarInfoList(detailList);
                        break;

                    default:
                        break;
                }
                mIsFirstEngModeDataRec = true;
            } else {
                switch (detailList.get(0).getPropertyId()) {
                    case DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40:
                        updateSdarInfoValues(engModeInfo);
                        updateSdarInfoList(detailList);
                        break;
                    default:
                        break;
                }
            }

        } else {
            mLogerInstance.info(DealerModeLogIds
                    .SIRIUSXM_SERVICE_ON_NOTIFIFY_DEALER_MODE_PARAMS_UPDATE_VALUE_NULL);
        }
    }

    @Override
    public void onNotifyBaselineResetComplete(boolean status) throws RemoteException {
        mDealerModeDetailModel.notifyBaselineResetComplete(status);

    }

    @Override
    public void onNotifyResetIvsm(boolean status) throws RemoteException {
        mDealerModeDetailModel.notifyResetIvsm(status);


    }

    @Override
    public void onNotifyUartConnectionEnabled(boolean status) throws RemoteException {
        if (status) {
            mIsUartEnabled = DealerModeHmiConstants.TOGGLE_STATUS_ENABLE;
            updateData(DealerModeServiceInterfaceConstants.DealerModeKindId.UART_CONNECTION,
                    DealerModeHmiConstants.TOGGLE_STATUS_ENABLE);
            mLogerInstance.info(DealerModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_NOTIFY_UART_CONNECTION_ENABLED_VALUE_TRUE,
                    DealerModeHmiConstants.TOGGLE_STATUS_ENABLE);
        } else {
            mIsUartEnabled = DealerModeHmiConstants.TOGGLE_STATUS_DISABLE;
            updateData(DealerModeServiceInterfaceConstants.DealerModeKindId.UART_CONNECTION,
                    DealerModeHmiConstants.TOGGLE_STATUS_DISABLE);
            mLogerInstance.info(DealerModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_NOTIFY_UART_CONNECTION_ENABLED_VALUE_FALSE,
                    DealerModeHmiConstants.TOGGLE_STATUS_DISABLE);
        }
    }


    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyId, String propertyValue) {
        List<DealerModeListItem> detailList = mDealerModePropertyPool
                .getDealerModeDetailList();
        boolean isIdFound = false;
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyId) {
                detailList.get(i).setPropertyValue(propertyValue);
                isIdFound = true;
                break;
            }
        }
        if (isIdFound) {
            mDealerModePropertyPool.setDealerModeDetailList(detailList);
            mChangedDealerModeId.setPropertyData(propertyId);
        }
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarInfoList(List<DealerModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28:
                    detailList.get(i).setPropertyValue(mSdarValues.get(DealerModeHmiConstants
                            .DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28));
                    break;
                case DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28:
                    detailList.get(i).setPropertyValue(mSdarValues.get(DealerModeHmiConstants
                            .DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28));
                    break;
                default:
                    break;
            }
        }
        mDealerModePropertyPool.setDealerModeDetailList(detailList);
        mChangedDealerModeId.setPropertyData(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SdarInfo values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarInfoValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                (engModeInfo.getCopfwVersionA() + "." + engModeInfo.getCopfwVersionB()
                        + "." + engModeInfo.getCopfwVersionC()));
        mSdarValues.put(DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                String.valueOf(engModeInfo.getCapfwVersion()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call startDealerMode method
     */
    public void startEngMode() {
        if (mSiriusxmDiagInterface != null && !mIsEngModeStared)  {
            try {
                mSiriusxmDiagInterface.startEngMode();
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_SERVICE_START_ENG_MODE);
                mIsEngModeStared = true;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("startEngMode RemoteException", e);
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_SERVICE_START_ENG_MODE_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
    }

    /**
     * @brief Method to DealerMode to get onNotifyEngModeParamsUpdate callback
     */
    public void stopEngMode() {
        if (mSiriusxmDiagInterface != null && mIsEngModeStared) {
            try {
                mSiriusxmDiagInterface.stopEngMode();
                mIsEngModeStared = false;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("stopEngMode RemoteException", e);
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_SERVICE_STOP_ENG_MODE_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(DealerModeLogIds
                    .DEALER_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
    }


}
