/**
 * @file       EngModeInterfaceManager.java
 * @brief      EngModeInterfaceManager This class creates a connection with EngMode Services
 *             class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.REMOTE_EXCEPTION;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.components.EngModePropertyKindType;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants.EngModeKindId;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceInterface;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 *  @brief  EngModeInterfaceManager This class creates a connection with EngMode Services
 *          class
 */
public class EngModeInterfaceManager extends IEngModeServiceListener.Stub implements ServiceConnection {

    /**
     * Instance variable for EngModeInterfaceManager.
     */
    private static EngModeInterfaceManager sInstance = new EngModeInterfaceManager();
    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModeDataSource.
     */
    private EngModeDataSource mEngModeDataStub;

    /**
     * Instance of IEngModeServiceInterface.
     */
    private IEngModeServiceInterface mEngModeServiceInterface = null;

    /**
     * Instance of EngModePropertyKindType.
     */
    private EngModePropertyKindType mEngModePropertyKindType = new EngModePropertyKindType();

    /**
     * Instance of EngModeMainModel.
     */
    private EngModeMainModel mEngModeMainModel = null;

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * Instance of EngModeMainModel.
     */
    private EngModeDetailModel mEngModeDetailModel = null;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * @brief Constructor of EngModeInterfaceManager class.
     */
    private EngModeInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModeDataStub = EngModeDataSource.getInstance();
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of EngModeInterfaceManager.
     * @return Instance of EngModeInterfaceManager.
     */
    public static EngModeInterfaceManager getInstance() {
        return sInstance;
    }


    /**
     * Method to Bind with engMode service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            Intent engModeServiceIntent = new Intent();
            engModeServiceIntent.setClassName(EngModeHmiConstants.ENG_MODE_SERVICE_PACKAGE_NAME,
                    EngModeHmiConstants.ENG_MODE_SERVICE_PACKAGE_NAME
                            + EngModeHmiConstants.ENG_MODE_SERVICE_CLASS_NAME);
            engModeServiceIntent.putExtra(EngModeHmiConstants.ENG_MODE_BINDER_TYPE,
                    EngModeHmiConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(engModeServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mIsBound = true;
                mLogerInstance.info(EngModeLogIds
                                .ENG_MODE_ENGMODEINTERFACE_MANAGER_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_ENGMODEINTERFACE_MANAGER_SERVICE_BINDING_FAILED);
            }
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_ENGMODEINTERFACE_MANAGER_NOT_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        String componentName = "Component name" + name + "-" + service;
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_ENGMODEINTERFACE_MANAGER_ONSERVICECONNECTED_COMPONENTNAME_SERVICE,
                componentName);
        if (mIsBound && service != null) {
            mEngModeServiceInterface = IEngModeServiceInterface.Stub.asInterface(service);
            try {
                mEngModeServiceInterface.subscribe(this);
            } catch (RemoteException remoteException) {
                String exception = "Service interface not found" + remoteException;
                mLogerInstance.debug(EngModeLogIds
                                .ENG_MODE_ENGMODEINTERFACE_MANAGER_ONSERVICECONNECTED_EXCEPTION,
                        exception);
                TraceLog.exceptionLog("Service interface not found", remoteException);
            }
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
        mEngModeServiceInterface = null;
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_ENGMODEINTERFACE_MANAGER_ONSERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief To get notification of EngMode property changes
     * @param kind : int propertyId
     * @param value : int value of Property
     */
    @Override
    public void notifyStatus(int kind, String value) throws RemoteException {
        if (kind == EngModeKindId.DTC_DATA_RECEIVE || kind == EngModeKindId.DTC_DATA_END
                || kind == EngModeKindId.DTC_ERROR_DATA || kind == EngModeKindId.DTC_DATA_COUNT
                || kind == EngModeKindId.DTC_TIME_OUT) {
            mEngModeDetailModel.notifyDtcData(kind, value);

        } else if (kind == EngModeKindId.IGNITION_STATUS_OFF) {
            mEngModeMainModel.exitEngMode();
        } else if (mEngModePropertyKindType.isEngModePropertyKind(kind)) {
            updatePropertyValue(kind, value);
        } else {
            mEngModeDataStub.setEngModeStatus(kind, value);
        }
    }

    /**
     * @brief Method to update Property Pool
     * @param kind : int propertyId
     * @param value : int value of Property
     */
    private void updatePropertyValue(int kind, String value) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == kind) {
                detailList.get(i).setPropertyValue(value);
                break;
            }
        }
        if (mEngModePropertyKindType.isEngModePropertyKind(kind)) {
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(kind);
        }
    }

    /**
     * @brief Method to set the Toggle Button Status.
     * @param propertyId : int -  propertyId.
     * @param value : int - value.
     */
    public void setStatus(int propertyId, int value) {
        TraceLog.entryLog();
        try {
            mEngModeServiceInterface.setStatus(propertyId, value);
        } catch (RemoteException remoteException) {
            String exception = REMOTE_EXCEPTION + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODEINTERFACE_MANAGER_SETSTATUS_EXCEPTION, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeMainModel : EngModeMainModel - engModeMainModel
     */
    public void addMainModelNotifyListener(EngModeMainModel engModeMainModel) {
        TraceLog.entryLog();
        mEngModeMainModel = engModeMainModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeDetailModel : EngModeMainModel - engModeMainModel
     */
    public void addMainDetailNotifyListener(EngModeDetailModel engModeDetailModel) {
        TraceLog.entryLog();
        mEngModeDetailModel = engModeDetailModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of engmode.
     * @return String : System status
     */
    public String getStatus(int kind) {
        TraceLog.entryLog();
        String status = "";
        try {
            status =  mEngModeServiceInterface.getStatus(kind);
        } catch (RemoteException remoteException) {
            String exception = REMOTE_EXCEPTION + remoteException;
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_ENGMODEINTERFACE_MANAGER_GETSTATUS_EXCEPTION, exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param vehicleDataDownloadProxy : int -  propertyId.
     * @param proxyData : byte[] proxy data.
     */
    public void setByteArray(String vehicleDataDownloadProxy, byte[] proxyData) {
        TraceLog.entryLog();
        EngModeServiceManager.getInstance().setByteArray(vehicleDataDownloadProxy, proxyData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();

        try {
            if (mIsBound) {
                if (mEngModeServiceInterface != null) {
                    mEngModeServiceInterface.unsubscribe(this);
                }
                mEngModeServiceInterface = null;
                mLogerInstance.info(EngModeLogIds.ENGMODE_INTERFACE_MANAGER_UNREGISTERED_CALLBACKS);
                context.unbindService(this);
                mIsBound = false;
            }
        } catch (RemoteException remoteException) {
            String exception = "Service connection error" + remoteException.toString();
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_UNSUBSCRIBE_EXCEPTION,
                    exception);
            TraceLog.exceptionLog("Service connection error", remoteException);
        }
        TraceLog.exitLog();
    }
}
