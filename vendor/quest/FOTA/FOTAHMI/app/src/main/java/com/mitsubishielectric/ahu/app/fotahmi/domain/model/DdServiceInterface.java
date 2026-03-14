/**
 * @file      DdServiceInterface.java
 * @brief     Interface class for IDDControlService service calls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Interface class for IDDControlService service calls.
 */
public class DdServiceInterface {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * variable to store object of DdServiceEventListener
     */
    private final DdServiceEventListener mDdServiceEventListener;

    /**
     * @brief DdServiceInterface constructor
     * @param listener : Interface reference to update driver distraction details to DriverDistractionModel
     */
    public DdServiceInterface(IDriverDistractionModel listener) {
        TraceLog.entryLog();
        DdServiceEventHandler ddServiceEventHandler = new DdServiceEventHandler(listener);
        mDdServiceEventListener = new DdServiceEventListener(ddServiceEventHandler);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    }

    /**
     * This method is invoked after Started from VPS or after Service binding is successful.
     *
     * @param service -> IBinder instance
     */
    public void setDdControlServiceBinder(IBinder service) {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_SET_BINDER_FOR_DD);
        if (service != null) {
            try {
                ExtSrvManager.setBinder(service);
                IBinder ddControlManager = ExtSrvManager.getInstance().getService(
                        Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                if (ddControlManager != null) {
                    DdControlServiceManager.setBinder(ddControlManager);
                    mLogUtility.info(FotaHmiLogIds.SW_DD_SERVICE_COUNTRY_CODE,
                            "getCountryCode:" + SoftwareUpdateData.getCountryCode(),
                            FotaHmiConstants.TAG + "getCountryCode:" + SoftwareUpdateData.getCountryCode());
                    if (SoftwareUpdateData.getCountryCode() == FotaHmiConstants.HONG_KONG_COUNTRY_CODE) {
                        DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type1,
                                mDdServiceEventListener);
                        mLogUtility.info(FotaHmiLogIds.SW_DD_CONTROL_SERVICE_SUBSCRIBE,
                                "subscribe type:1",
                                FotaHmiConstants.TAG + "subscribe type:1");
                    } else {
                        DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type4,
                                mDdServiceEventListener);
                        mLogUtility.info(FotaHmiLogIds.SW_DD_CONTROL_SERVICE_SUBSCRIBE,
                                "subscribe type:4",
                                FotaHmiConstants.TAG + "subscribe type:4");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DdServiceInterface onServiceConnected ddControlManager : null",
                            FotaHmiConstants.TAG + " DdServiceInterface onServiceConnected ddControlManager : null");
                }
            } catch (RemoteException e) {
                mLogUtility.error(FotaHmiLogIds.DDSERVICECONNECTED_EXCEPTION,
                        e.getMessage(),
                        FotaHmiConstants.TAG + " RemoteException: " + e.getMessage());
            }
        }
        TraceLog.exitLog();
    }


    /**
     * Method used to unsubscribe listeners
     */
    public void unSubscibeListeners() {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.DDSERVICEDISCONNECTED,
                " Extended service is disconnected",
                FotaHmiConstants.TAG + " Extended service is disconnected");
        try {
            DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type4,
                    mDdServiceEventListener);
            DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type1,
                    mDdServiceEventListener);
        } catch (RemoteException e) {
            mLogUtility.warn(FotaHmiLogIds.DDSERVICEDISCONNECTED_EXCEPTION,
                    " Exception occurred " + e.getMessage(),
                    FotaHmiConstants.TAG + " Exception occurred!! " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get Vehicle Judgement State.
     *
     * @return ERestrictionState : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    public ERestrictionState getVehicleJudgmentState() {
        ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;
        try {
            if (SoftwareUpdateData.getCountryCode() == FotaHmiConstants.HONG_KONG_COUNTRY_CODE) {
                restrictionState = DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type1);
                mLogUtility.info(FotaHmiLogIds.SW_DD_SERVICE_GET_VEHICLE_JUDGMENTSTATE,
                        "HONG_KONG type:1 restrictionState:" + restrictionState,
                        FotaHmiConstants.TAG + "HONG_KONG type:1 restrictionState:" + restrictionState);
            } else {
                restrictionState = DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type4);
                mLogUtility.info(FotaHmiLogIds.SW_DD_SERVICE_GET_VEHICLE_JUDGMENTSTATE,
                        "NONHONG_KONG type:4 restrictionState:" + restrictionState,
                        FotaHmiConstants.TAG + "NONHONG_KONG type:4 restrictionState:" + restrictionState);
            }
        } catch (RemoteException exception) {
            mLogUtility.error(FotaHmiLogIds.DDVEHICLEJUDGEMENT_EXCEPTION,
                    " Exception occurred! " + exception.getMessage(),
                    FotaHmiConstants.TAG + " Exception occurred!! " + exception.getMessage());
        }
        return restrictionState;
    }
}
