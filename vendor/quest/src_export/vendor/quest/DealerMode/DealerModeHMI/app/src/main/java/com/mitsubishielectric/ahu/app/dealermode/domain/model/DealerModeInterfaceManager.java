/**
 * @file       DealerModeInterfaceManager.java
 * @brief      DealerModeInterfaceManager This class creates a connection with DealerMode Services
 *             class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceInterface;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 *  @brief  DealerModeInterfaceManager This class creates a connection with DealerMode Services
 *          class
 */
public class DealerModeInterfaceManager extends IDealerModeServiceListener.Stub implements ServiceConnection {

    /**
     * Instance variable for DealerModeInterfaceManager.
     */
    private static DealerModeInterfaceManager sInstance
            = new DealerModeInterfaceManager();

    /**
     * Instance of DealerModeDataSource.
     */
    private DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance of IDealerModeServiceInterface.
     */
    private IDealerModeServiceInterface mDealerModeServiceInterface = null;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of DealerModeDetailModel.
     */
    private DealerModeListModel mDealerModeListModel = null;

    /**
     * Instance of DealerModeMainModel.
     */
    private DealerModeMainModel  mDealerModeMainModel = null;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Member variable to hold service connection status.
     */
    private boolean mIsBounded = false;

    /**
     * @brief Constructor of DealerModeInterfaceManager class.
     */
    private DealerModeInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModeDataStub = DealerModeDataSource.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of DealerModeInterfaceManager.
     * @return Instance of DealerModeInterfaceManager.
     */
    public static DealerModeInterfaceManager getInstance() {

        return sInstance;
    }


    /**
     * @brief Method to Bind with DealerMode service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBounded) {
            mContext = context;
            Intent dealerModeServiceIntent = new Intent();
            dealerModeServiceIntent.setClassName(DealerModeServiceConstants
                            .DEALER_MODE_SERVICE_PACKAGE_NAME,
                    DealerModeServiceConstants.DEALER_MODE_SERVICE_PACKAGE_NAME
                            + DealerModeServiceConstants.DEALER_MODE_SERVICE_CLASS_NAME);
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE, DealerModeServiceConstants
                    .DEALER_MODE_SERVICE_PACKAGE_NAME
                    + DealerModeServiceConstants.DEALER_MODE_SERVICE_CLASS_NAME);
            dealerModeServiceIntent.putExtra(DealerModeServiceConstants.DEALER_MODE_BINDER_TYPE,
                    DealerModeServiceConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(dealerModeServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mIsBounded = true;
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_BIND);
            } else {
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_SERVICE_BIND_FAILED);
            }
        } else {
            mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_SERVICE_ALREADY_INITIALIZED);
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
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_SERVICE_ON_SERVICE_CONNECTED);
        mDealerModeServiceInterface = IDealerModeServiceInterface.Stub.asInterface(service);
        getAllData();
        try {
            mDealerModeServiceInterface.subscribe(this);
            mDealerModeDataStub.onDealerModeServiceConnected();
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_SERVICE_ON_SERVICE_CONNECTED_ERR,
                    remoteException.toString());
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
        mDealerModeServiceInterface = null;
        mLogerInstance.info(DealerModeLogIds
                .DEALER_MODE_INTERFACE_MANAGER_ONSERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief To get notification of DealerMode property changes
     * @param kind : int propertyId
     * @param value : int value of Property
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyStatus(int kind, String value) throws RemoteException {
        TraceLog.entryLog();
        if (kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA
                || kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_END_DATA
                || kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_ERROR_DATA
                || kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA_COUNT
                || kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_TIME_OUT) {
            mDealerModeListModel.notifyResult(kind, value);
        } else if (kind == DealerModeServiceInterfaceConstants.DealerModeKindId.IGNITION_OFF) {
            mDealerModeMainModel.exitDealerMode();
        } else {
            mDealerModeDataStub.setDealerModeStatus(kind, value);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get All the Data
     */
    public void getAllData() {
        try {
            TraceLog.entryLog();
            String huPartNumber = mDealerModeServiceInterface.getStatus(
                    DealerModeServiceInterfaceConstants.DealerModeKindId.HW_PART_NUMBER);
            mDealerModeDataStub.setHuPartNumber(huPartNumber);
            String serialNum = mDealerModeServiceInterface.getStatus(
                    DealerModeServiceInterfaceConstants.DealerModeKindId.SERIAL_NUMBER);
            mDealerModeDataStub.setSerialNum(serialNum);
            String eqVer = mDealerModeServiceInterface.getStatus(
                    DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_VERSION);
            mDealerModeDataStub.setEqVersion(eqVer);
            String swVerNumber = mDealerModeServiceInterface.getStatus(
                    DealerModeServiceInterfaceConstants.DealerModeKindId.SW_VERSION_NUMBER);
            mDealerModeDataStub.setSoftwareVersionNumber(swVerNumber);
            TraceLog.exitLog();
        } catch (RemoteException remoteException) {
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_INTERFACE_GET_ALL_DATA_ERROR,
                    String.valueOf(remoteException.toString()));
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
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_INTERFACE_MANAGER_SET_STATUS, value);
            mDealerModeServiceInterface.setStatus(propertyId, value);
        } catch (RemoteException remoteException) {
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_INTERFACE_MANAGER_SET_STATUS_EXCEPTION,
                    String.valueOf(remoteException.toString()));
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get the Status of DealerMode.
     * @param  dealerModeMainModel : DealerModeMainModel
     */
    public void addMainModelNotifyListener(DealerModeMainModel dealerModeMainModel) {
        TraceLog.entryLog();
        mDealerModeMainModel = dealerModeMainModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of DealerMode.
     * @param  dealerModeListModel : DealerMode List Model
     */
    public void addListModelNotifyListener(DealerModeListModel dealerModeListModel) {
        TraceLog.entryLog();
        mDealerModeListModel = dealerModeListModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        try {
            if (mIsBounded) {
                if (mDealerModeServiceInterface != null) {
                    mDealerModeServiceInterface.unsubscribe(this);
                }
                mIsBounded = false;
                mDealerModeServiceInterface = null;
                if (context != null) {
                    context.unbindService(this);
                }
            }
        } catch (RemoteException remoteException) {
            String exception = "Service connection error" + remoteException;
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_SERVICE_UNSUBSCRIBE_EXCEPTION,
                    exception);
            TraceLog.exceptionLog("Service connection error", remoteException);
        }
        TraceLog.exitLog();
    }
}
