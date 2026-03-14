/**
 * @file DdServiceInterface.java
 * @brief Interface class for IDDControlService service calls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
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
     * variable to store object of DdServiceEventListener
     */
    private final DdServiceEventListener mDdServiceEventListener;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief DdServiceInterface constructor
     * @param listener : Interface reference to update driver distraction details to DriverDistractionModel
     */
    public DdServiceInterface(IDriverDistractionModel listener) {
        TraceLog.entryLog();
        DdServiceEventHandler ddServiceEventHandler = new DdServiceEventHandler(listener);
        mDdServiceEventListener = new DdServiceEventListener(ddServiceEventHandler);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    }

    /**
     * This method is invoked after Started from VPS or after Service binding is successful.
     *
     * @param service -> IBinder instance
     */
    public void setDdControlServiceBinder(IBinder service) {
        TraceLog.entryLog();
        mLogUtility.info(RovFotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_SET_BINDER_FOR_DD);
        if (service != null) {
            try {
                ExtSrvManager.setBinder(service);
                IBinder ddControlManager = ExtSrvManager.getInstance().getService(
                        Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                if (ddControlManager != null) {
                    DdControlServiceManager.setBinder(ddControlManager);
                    DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type4,
                            mDdServiceEventListener);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DdServiceInterface onServiceConnected ddControlManager : null",
                            RovFotaHmiConstants.TAG + " DdServiceInterface onServiceConnected ddControlManager : null");
                }
            } catch (RemoteException e) {
                mLogUtility.error(RovFotaHmiLogIds.DDSERVICECONNECTED_EXCEPTION,
                        e.getMessage(),
                        RovFotaHmiConstants.TAG + " RemoteException: " + e.getMessage());
            }
        }
        TraceLog.exitLog();
    }


    /**
     * Method used to unsubscribe listeners
     */
    public void unSubscibeListeners() {
        TraceLog.entryLog();
        mLogUtility.info(RovFotaHmiLogIds.DDSERVICEDISCONNECTED,
                " Extended service is disconnected",
                RovFotaHmiConstants.TAG + " Extended service is disconnected");
        try {

            DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type4,
                    mDdServiceEventListener);
        } catch (RemoteException e) {
            mLogUtility.warn(RovFotaHmiLogIds.DDSERVICEDISCONNECTED_EXCEPTION,
                    " Exception occurred " + e.getMessage(),
                    RovFotaHmiConstants.TAG + " Exception occurred!! " + e.getMessage());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used to get Vehicle Judgement State.
     * @return ERestrictionState : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    public ERestrictionState getVehicleJudgmentState() {
        ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;
        try {
            restrictionState = DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type4);
        } catch (RemoteException exception) {
            mLogUtility.error(RovFotaHmiLogIds.DDVEHICLEJUDGEMENT_EXCEPTION,
                    " Exception occurred! " + exception.getMessage(),
                    RovFotaHmiConstants.TAG + " Exception occurred!! " + exception.getMessage());
        }
        return restrictionState;
    }
}
