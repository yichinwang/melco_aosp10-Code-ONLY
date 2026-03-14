/**
 * @file        DdControlManager.java
 * @brief       This class interacts with DDService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief This class interacts with DDService.
 */
public class DdControlManager implements  IDdControlManager {

    /**
     * Constant for Message DdControlServiceManager is null
     */
    private static final String DD_CONTROL_SERVICE_MANAGER_NULL = "DdControlServiceManager is null";

    /**
     * Member variable to store static instance of DdControlManager.
     */
    private static DdControlManager sDdControlManager;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the listeners of IDdControlBinderReceiver.
     */
    private ArrayList<IDdServiceListener> mDdServiceListener = new ArrayList<>();

    /**
     * Member variable to store instance of DDService Listener.
     */
    private IJudgmentListener mJudgmentListener = new IJudgmentListener.Stub() {
        @Override
        public void onStateChanged(EJudgmentType ejudgmentType, ERestrictionState erestrictionState)
                throws RemoteException {
            int status = (erestrictionState.equals(ERestrictionState.RESTRICTED))
                    ? VsmServiceInterfaceConstants.JudgmentState.RESTRICTED :
                    VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;

            if (ejudgmentType.equals(EJudgmentType.Type3)) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE_3,
                        status);
                notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                        status);
                notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                        status);

            } else if (ejudgmentType.equals(EJudgmentType.Type4)) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE5,
                        status);
                notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                        status);
                notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                        status);
            } else if (ejudgmentType.equals(EJudgmentType.Type1)) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE1,
                        status);
                notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                        status);
                notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                        status);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DD SERVICE LISTENER VALUE :" + ejudgmentType);
            }
        }
    };

    /**
     * Default constructor
     */
    private DdControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of DDControlManager class.
     * @return DDControlManager: Instance of DDControlManager class.
     */
    public static DdControlManager getInstance() {
        TraceLog.entryLog();
        if (sDdControlManager == null) {
            synchronized (DdControlManager.class) {
                sDdControlManager = new DdControlManager();
            }
        }
        TraceLog.exitLog();
        return sDdControlManager;
    }

    /**
     * @brief Method to subscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    private void subscribe(EJudgmentType judgementType, IJudgmentListener listener) {
        TraceLog.entryLog();
        try {
            if (listener != null) {
                if (DdControlServiceManager.getInstance() != null) {
                    DdControlServiceManager.getInstance().subscribe(judgementType, listener);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            DD_CONTROL_SERVICE_MANAGER_NULL);
                    mLoggerInstance.warn(VehicleServiceLogId.DD_MANAGER_SUBSCRIBE_INSTANCE_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "judgmentListener is null");
                mLoggerInstance.warn(VehicleServiceLogId.DD_MANAGER_SUBSCRIBE_JUDGEMENT_LISTENER_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("DD service subscribe exception", remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.DD_SERVICE_SUBSCRIBE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    private void unsubscribe(EJudgmentType judgementType, IJudgmentListener listener) {
        TraceLog.entryLog();
        try {
            if (listener != null) {
                if (DdControlServiceManager.getInstance() != null) {
                    DdControlServiceManager.getInstance().unsubscribe(judgementType, listener);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            DD_CONTROL_SERVICE_MANAGER_NULL);
                    mLoggerInstance.warn(VehicleServiceLogId.DD_MANAGER_UNSUBSCRIBE_INSTANCE_NULL);
                }

            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "judgmentListener is null");
                mLoggerInstance.warn(VehicleServiceLogId.DD_MANAGER_UNSUBSCRIBE_JUDGEMENT_LISTENER_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("DD service unsubscribe exception", remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.DD_SERVICE_UNSUBSCRIBE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get judgement state using judgementType.
     * @param judgementType : judgementType.
     * @return ERestrictionState : Restriction state.
     */
    @Override
    public ERestrictionState getJudgementState(EJudgmentType judgementType) {
        TraceLog.entryLog();
        ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;
        try {
            if (DdControlServiceManager.getInstance() != null) {
                restrictionState = DdControlServiceManager.getInstance()
                        .getJudgmentState(judgementType);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        DD_CONTROL_SERVICE_MANAGER_NULL);
                mLoggerInstance.warn(VehicleServiceLogId.DD_SERVICE_JUDGEMENT_STATE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getJudgementState exception", remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.DD_SERVICE_JUDGEMENT_STATE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return restrictionState;
    }

    /**
     * @brief Method to set binder of DDService.
     * @param service : Binder instance of DDService.
     */
    @Override
    public void setDdBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            DdControlServiceManager.setBinder(service);
            subscribeJudgementListener();
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "DD service binder is null");
            mLoggerInstance.warn(VehicleServiceLogId.DD_SERVICE_SET_BINDER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method subscribe Judgement Listeners
     */
    private void subscribeJudgementListener() {
        TraceLog.entryLog();
        int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {
            subscribe(EJudgmentType.Type1, mJudgmentListener);

        } else {
            subscribe(EJudgmentType.Type4, mJudgmentListener);
        }
        subscribe(EJudgmentType.Type3, mJudgmentListener);
        getDriverDistractionStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief This interface is used to subscribe for the dd value received.
     * @param ddServiceListener : Instance of IDdServiceListener.
     */
    @Override
    public void subscribeDdListener(IDdServiceListener ddServiceListener) {
        entryLog();
        if (mDdServiceListener != null) {
            mDdServiceListener.add(ddServiceListener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_SUBSCRIBE_DD_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief This interface is used to unsubscribe for the dd value received.
     * @param ddServiceListener : Instance of IDdServiceListener.
     */
    @Override
    public void unSubscribeDdListener(IDdServiceListener ddServiceListener) {
        entryLog();
        if (mDdServiceListener.contains(ddServiceListener)) {
            mDdServiceListener.remove(ddServiceListener);
        }
        exitLog();
    }

    /**
     * @brief Method to notify dd judgement values
     * @param judgementType : judgement type.
     * @param value : judgement value.
     */
    private void notifyValue(int judgementType, int value) {
        entryLog();
        if (mDdServiceListener != null) {
            for (int i = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 i < mDdServiceListener.size(); i++) {
                mDdServiceListener.get(i).onJudgementValueReceived(judgementType, value);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_DD_NOTIFY_DATA);
        }
        exitLog();
    }

    /**
     * @brief Get Driver Distraction Status
     */
    public void getDriverDistractionStatus() {
        TraceLog.entryLog();
        int judgmentType1 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        int judgmentType3 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        int judgmentType4 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        try {

            int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
            if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {

                judgmentType1 = (getJudgementState(EJudgmentType.Type1)
                        .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                        .JudgmentState.RESTRICTED :
                        VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
            } else {

                judgmentType4 = (getJudgementState(EJudgmentType.Type4)
                        .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                        .JudgmentState.RESTRICTED :
                        VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
            }

            judgmentType3 = (getJudgementState(EJudgmentType.Type3)
                    .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED :
                    VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);

        } catch (IllegalStateException ex) {
            TraceLog.exceptionLog("getDriverDistractionStatus() IllegalStateException", ex);
        }


        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE1,
                judgmentType1);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE3,
                judgmentType3);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE_4,
                judgmentType4);

        notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                judgmentType1);
        notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                judgmentType3);
        notifyValue(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                judgmentType4);

        notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                judgmentType1);
        notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                judgmentType3);
        notifyValue(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                judgmentType4);
        TraceLog.exitLog();
    }
}
