/**
 * @file        DriverDistractionManager.java
 * @brief       This file handles all Driver Distraction related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class performs Driver Distraction related functionality.
 */
public class DriverDistractionManager implements IDdControlManager {

    /**
     * Singleton instance of DriverDistractionManager
     */
    private static DriverDistractionManager sInstance;

    /**
     * Instance of DdJudgementListener for listening to the callbacks from Driver distraction
     * service
     */
    private final DdJudgementListener mDdListener = new DdJudgementListener();

    /**
     * Instance of IDdListener for notify the eRestriction state changed
     */
    private IDdListener mIdListener;

    /**
     * Instance of  DdControlServiceManager instance
     */
    private  DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Variable to store driver distraction manager binder runnable.
     */
    private final Runnable mCheckDriverDistractionManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder ddServiceManagerBinder =  extSrvManager
                    .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
            setBinder(ddServiceManagerBinder);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager mCheckDriverDistractionManagerBinderAction");
        }
    };

    /**
     * @brief Constructor for the class
     */
    private DriverDistractionManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = new Handler();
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
     * @param listener callback for restriction status change in driver distraction
     */
    public void init(IDdListener listener) {
        TraceLog.entryLog();
        mIdListener = listener;
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder ddServiceManagerBinder =  extSrvManager
                    .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
            setBinder(ddServiceManagerBinder);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager init extSrvManager");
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
        if (mDdControlServiceManager != null) {
            mDdControlServiceManager.subscribe(EJudgmentType.Type4, mDdListener);
            mDdControlServiceManager.subscribe(EJudgmentType.Type1, mDdListener);
        } else {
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
            mDdControlServiceManager.unsubscribe(EJudgmentType.Type4, mDdListener);
            mDdControlServiceManager.unsubscribe(EJudgmentType.Type1, mDdListener);
        } else {
            TraceLog.log(Log.INFO, TAG, "DdControlServiceManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DriverDistractionManager unRegisterDdListener ddServiceManagerBinder");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get judgement state using judgementType.
     * @param judgementType : judgementType.
     * @return judgementType : EJudgmentType.
     */
    @Override
    public ERestrictionState getJudgementState(EJudgmentType judgementType) {
        TraceLog.entryLog();
        ERestrictionState restrictionState = null;
        try {
            if (mDdControlServiceManager != null) {
                restrictionState = mDdControlServiceManager.getJudgmentState(judgementType);
                TraceLog.log(Log.INFO, TAG,
                        "getJudgementState : " + restrictionState);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DD_MGR_GET_JUDGEMENT_STATE_RESTRICTION_STATE,
                        restrictionState.name());
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getJudgementState exception", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DD_MGR_GET_JUDGEMENT_STATE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return restrictionState;
    }

    /**
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_DRIVER_DISTRACTION_MNGR_SET_BINDER_NULL);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK Driver Distraction manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckDriverDistractionManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.INFO, TAG, "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckDriverDistractionManagerBinderAction);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK Driver Distraction manager service binder is not null");
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_DRIVER_DISTRACTION_MNGR_SET_BINDER);
            DdControlServiceManager.setBinder(binder);
            try {
                mDdControlServiceManager = DdControlServiceManager.getInstance();
                registerDdListener();
            } catch (RemoteException | IllegalStateException exception) {
                TraceLog.exceptionLog(TAG, exception);
            }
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
            TraceLog.log(Log.INFO, TAG,
                    "EJudgmentType : " + judgmentType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_JUDGE_TYPE,
                    judgmentType.toString());
            TraceLog.log(Log.INFO, TAG,
                    "ERestrictionState : " + restrictionState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_RESTRICTION_STATE,
                    restrictionState.name());
            if (mIdListener != null) {
                if (EJudgmentType.Type4.compareTo(judgmentType) == Constants.DD_DEFAULT_VALUE) {
                    TraceLog.log(Log.INFO, TAG,
                            "Inside condition ERestrictionState : " + restrictionState);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_INSIDE_RESTRICTION_STATE,
                            restrictionState.toString());
                    mIdListener.notifyERestrictionStateChanged(Constants
                                    .JudgmentType.TYPE_4,
                            (ERestrictionState.RESTRICTED.compareTo(restrictionState)
                                    == Constants.DD_DEFAULT_VALUE)
                                    ? Constants.JudgmentState.RESTRICTED :
                                    Constants.JudgmentState.NOT_RESTRICTED);
                } else if (EJudgmentType.Type1.compareTo(judgmentType) == Constants.DD_DEFAULT_VALUE) {
                    TraceLog.log(Log.INFO, TAG,
                            "Inside condition type 1 ERestrictionState : " + restrictionState);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_INSIDE_RESTRICTION_STATE,
                            restrictionState.toString());
                    mIdListener.notifyERestrictionStateChanged(Constants
                                    .JudgmentType.TYPE_1,
                            (ERestrictionState.RESTRICTED.compareTo(restrictionState)
                                    == Constants.DD_DEFAULT_VALUE)
                                    ? Constants.JudgmentState.RESTRICTED :
                                    Constants.JudgmentState.NOT_RESTRICTED);
                } else {
                    TraceLog.log(Log.INFO, TAG, "onStateChanged invalid judgmentType");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mDdListener is NULL");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DriverDistractionManager onStateChanged mDdListener");
            }
        }
    }

    /**
     * Listener interface to be implemented for onState change notifications
     */
    public interface IDdListener {

        /**
         * @param judgementType : judgement Type
         * @param restrictionState : State of Driver Distraction restricted/ non restricted
         * @brief Function is invoked when a hard key is pressed
         */
        void notifyERestrictionStateChanged(int judgementType,
                                            int restrictionState);

    }
}
