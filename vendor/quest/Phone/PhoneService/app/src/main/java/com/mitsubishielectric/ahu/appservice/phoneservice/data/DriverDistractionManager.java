/**
 * @file        DriverDistractionManager.java
 * @brief       This file handles all Driver Distraction related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class performs Driver Distraction related functionality.
 */
public class DriverDistractionManager implements IDdControlManager {
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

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
     * Variable used to store judgement type
     */
    private EJudgmentType mJudgmentType;

    /**
     * Variable used to store countryCode
     */
    private int mCountryCode;

    /**
     * @brief Constructor for the class
     * @param judgmentType : Type of Driver distraction.
     * @param countryCode : Country code.
     *
     */
    private DriverDistractionManager(EJudgmentType judgmentType, int countryCode) {
        mJudgmentType = judgmentType;
        mCountryCode = countryCode;
    }

    /**
     * @brief To get the instance of DriverDistractionManager with parameter
     * @return DriverDistractionManager : DriverDistractionManager instance
     */
    public static synchronized DriverDistractionManager getInstance(
            EJudgmentType eJudgmentType, int countryCode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Driver Distraction Manager"
                + "parameterised constructor getInstance");
        if (sInstance == null) {
            sInstance = new DriverDistractionManager(eJudgmentType, countryCode);
        }
        sLogerInstance.info(PhoneServiceLogIds
                        .PHONE_SERVICE_DRIVER_DISTRACTION_MANAGER_PARAMETERISED_CONSTRUCTOR_GET_INSTANCE,
                "parameterised constructor getInstance",
                "Driver Distraction Manager parameterised constructor getInstance");
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Function to set the IDdListener implemented class instance
     * @param listener : IDdListener instance
     */
    public void setDdListener(IDdListener listener) {
        TraceLog.entryLog();
        mIdListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register  DdListener listeners
     */
    public void registerDdListener() throws RemoteException {
        TraceLog.entryLog();
        mDdControlServiceManager = DdControlServiceManager.getInstance();
        if (mDdControlServiceManager != null) {
            mDdControlServiceManager.subscribe(mJudgmentType, mDdListener);
        } else {
            TraceLog.log(Log.INFO, TAG, "DdControlServiceManager is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister DdListener  listeners
     */
    public void unRegisterDdListener() throws RemoteException {
        TraceLog.entryLog();
        if (mDdControlServiceManager != null) {
            mDdControlServiceManager.unsubscribe(mJudgmentType, mDdListener);
        } else {
            TraceLog.log(Log.INFO, TAG,  "DdControlServiceManager is null");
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
            restrictionState = DdControlServiceManager.getInstance()
                    .getJudgmentState(judgementType);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getJudgementState : " + restrictionState);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getJudgementState exception", remoteException);
            sLogerInstance.warn(PhoneServiceLogIds.PS_DDM_GET_JUDGEMENT_STATE_REMOTE_EXCEPTION,
                    remoteException.getMessage(),
                    "getJudgementState exception" + remoteException);
        }
        TraceLog.exitLog();
        return restrictionState;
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
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "EJudgmentType : " + judgmentType);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "ERestrictionState : " + restrictionState);
            sLogerInstance.info(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_JUDGMENT_TYPE, judgmentType.toString());
            sLogerInstance.info(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_RESTRICTION_STATE,
                    restrictionState.toString());
            sLogerInstance.info(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_COUNTRY_CODE, mCountryCode);

            // CACAQ-8483, Change for ensuring the Type1 distraction for Hong-Kong country only
            if (mJudgmentType.compareTo(EJudgmentType.Type1) == PhoneServiceConstants.DD_DEFAULT_VALUE
                    && mCountryCode != ECallEmergencyConstants.COUNTRY_CODE_HONG_KONG) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "judgementType1 but invalid country");
                sLogerInstance.info(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_INVALID_COUNTRY);
            } else {
                if (mJudgmentType.compareTo(judgmentType) == PhoneServiceConstants.DD_DEFAULT_VALUE) {
                    if (mIdListener != null) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Inside condition ERestrictionState : " + restrictionState);
                        mIdListener.notifyERestrictionStateChanged(judgmentType.ordinal(),
                                (ERestrictionState.RESTRICTED.compareTo(restrictionState)
                                        == PhoneServiceConstants.DD_DEFAULT_VALUE)
                                        ? PhoneConstants.JudgmentState.RESTRICTED :
                                        PhoneConstants.JudgmentState.NOT_RESTRICTED);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mDdListener is NULL");
                        sLogerInstance.warn(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_LISTENER_NULL);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "wrong mJudgmentType");
                    sLogerInstance.warn(PhoneServiceLogIds.DRIVER_DISTRACTION_MANAGER_WRONG_JUDGE_TYPE);
                }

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
         * @breif Function is invoked when a hard key is pressed
         */
        void notifyERestrictionStateChanged(int judgementType,
                                            int restrictionState);

    }
}
