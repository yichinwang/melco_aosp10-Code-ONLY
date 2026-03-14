/**
 * @file        DriverDistractionManager.java
 * @brief       This file handles all Driver Distraction related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class performs Driver Distraction related functionality.
 */
public class DriverDistractionManager {

    /**
     * Singleton instance of DriverDistractionManager
     */
    private static DriverDistractionManager sInstance;

    /**
     * Instance of DdJudgementListener for listening to the callbacks from Driver distraction
     * service
     */
    private final DdJudgementListener mDdJudgementListener = new DdJudgementListener();

    /**
     * Instance of  DdControlServiceManager instance
     */
    private  DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;


    /**
     * @brief Constructor for the class
     */
    private DriverDistractionManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of DriverDistractionManager with parameter
     * @return DriverDistractionManager : DriverDistractionManager instance
     */
    public static synchronized DriverDistractionManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Driver Distraction Manager"
                + "parameterised constructor getInstance");
        if (sInstance == null) {
            sInstance = new DriverDistractionManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        IBinder ddServiceManagerBinder = extSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        if (ddServiceManagerBinder != null) {
            DdControlServiceManager.setBinder(ddServiceManagerBinder);
            try {
                registerDdListener();
            } catch (RemoteException | IllegalStateException exception) {
                TraceLog.exceptionLog(TAG, exception);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager init ddServiceManagerBinder");
        }

        TraceLog.exitLog();
    }

    /**
     * Method to unregister DD listeners
     */
    public void stop() {
        TraceLog.entryLog();
        try {
            unRegisterDdListener();
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(TAG, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register  DdListener listeners
     */
    public void registerDdListener() throws RemoteException {
        TraceLog.entryLog();
        mDdControlServiceManager = DdControlServiceManager.getInstance();
        if (mDdControlServiceManager != null) {
            mDdControlServiceManager.subscribe(EJudgmentType.Type4, mDdJudgementListener);
            mDdControlServiceManager.subscribe(EJudgmentType.Type1, mDdJudgementListener);
        } else {
            TraceLog.log(Log.INFO, TAG, "DdControlServiceManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager registerDdListener ddServiceManagerBinder");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister DdListener  listeners
     */
    public void unRegisterDdListener() throws RemoteException {
        TraceLog.entryLog();
        if (mDdControlServiceManager != null) {
            mDdControlServiceManager.unsubscribe(EJudgmentType.Type1, mDdJudgementListener);
            mDdControlServiceManager.unsubscribe(EJudgmentType.Type4, mDdJudgementListener);
        } else {
            TraceLog.log(Log.INFO, TAG, "DdControlServiceManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager unRegisterDdListener ddServiceManagerBinder");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get judgement state using judgementType.
     */
    public void getJudgementState() {
        TraceLog.entryLog();
        try {
            ERestrictionState restrictionState =
                    DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type1);
            TraceLog.log(Log.INFO, TAG, "getJudgementState : " + restrictionState);
            boolean parked = (ERestrictionState.NOT_RESTRICTED.equals(restrictionState));
            SiriusxmCommonInfo.getInstance().setParkingStatus(parked);
            SiriusxmExtendedServiceManager.getInstance().isVehicleLockout(parked);
            String status = "getJudgementState() Type 1 restrictionState : " + restrictionState + "parked : " + parked;
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, status);
            if (parked) {
                ERestrictionState restrictionStatus =
                        DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type4);
                parked = (ERestrictionState.NOT_RESTRICTED.equals(restrictionStatus));
                status = "getJudgementState() Type 4 restrictionState : " + restrictionStatus + "parked : " + parked;
                mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, status);
                SiriusxmCommonInfo.getInstance().setParkingStatus(parked);
                SiriusxmExtendedServiceManager.getInstance().isVehicleLockout(parked);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getJudgementState exception", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * Implementation of IExternalInputKeyServiceListener.stub
     */
    private class DdJudgementListener extends IJudgmentListener.Stub {

        /**
         * @brief overrided method notify when dd state changed
         * @param judgmentType : Type of Driver distraction
         * @param restrictionState : state of driver distraction
         * @throws RemoteException : override method throws RemoteException
         */
        @Override
        public void onStateChanged(EJudgmentType judgmentType,
                                   ERestrictionState restrictionState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "EJudgmentType : " + judgmentType);
            TraceLog.log(Log.INFO, TAG, "ERestrictionState : " + restrictionState);
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "onStateChanged EJudgmentType : "
                    + judgmentType);
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "onStateChanged ERestrictionState : "
                    + restrictionState);
            // To consider the parking status during manual transmission
            if (EJudgmentType.Type1.equals(judgmentType)) {
                boolean parked = (ERestrictionState.NOT_RESTRICTED.equals(restrictionState));
                mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "onStateChanged() Type1 parked : "
                        + parked + "restrictionState : " + restrictionState);
                if (parked) {
                    ERestrictionState restrictionStatus = DdControlServiceManager.getInstance()
                            .getJudgmentState(EJudgmentType.Type4);
                    parked = (ERestrictionState.NOT_RESTRICTED.equals(restrictionStatus));
                    String status = "onStateChanged() Type 4 restrictionStatus : "
                            + restrictionStatus + " parked : " + parked;
                    mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, status);
                }
                SiriusxmCommonInfo.getInstance().setParkingStatus(parked);
                if (parked) {
                    NotificationQueueManger.getInstance().showPendingMessageFromQueue();
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "dd changed");
                }
                SiriusxmExtendedServiceManager.getInstance().isVehicleLockout(parked);
            } else if (EJudgmentType.Type4.equals(judgmentType)) {
                boolean notRestrictedState = (ERestrictionState.NOT_RESTRICTED.equals(restrictionState));
                SiriusxmExtendedServiceManager.getInstance().isVehicleLockout(notRestrictedState);
                SiriusxmCommonInfo.getInstance().setParkingStatus(notRestrictedState);
                if (notRestrictedState) {
                    NotificationQueueManger.getInstance().showPendingMessageFromQueue();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Judgement type invalid for sxm");
            }
            TraceLog.exitLog();
        }
    }
}