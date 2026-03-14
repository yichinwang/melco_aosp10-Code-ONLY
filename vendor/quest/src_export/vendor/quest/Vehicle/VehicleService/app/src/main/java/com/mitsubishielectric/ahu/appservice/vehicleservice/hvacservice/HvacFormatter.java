/**
 * @file       HvacFormatter.java
 * @brief      This class handles all the functionality related to Hvac feature.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants.Climate1DataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants.Climate2DataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants.FtHvacIcsStatDataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants.HvacA1DataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants.RHvacIcsStatDataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon.ITimerHandler;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon.TimerManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @brief HvacFormatter provides all functionality related to HvacService.
 */
public class HvacFormatter {

    /**
     * Constant for press status
     */
    private static final String PRESS_STATUS = "PressStatus is Pressed";

    /**
     * Constant for Timer Acknowledgement
     */
    private static final String TIMER_ACKNOWLEDGEMENT = "Acknowledgement timer is running";

    /**
     * Constant for Invalid Zone
     */
    private static final String INVALID_ZONE = "Invalid Zone";

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Member variable to hold the instance of VehiclePwrManager.
     */
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private boolean mWorkingModeStatus;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mVehicleOperationMode = HvacServiceInterfaceConstants.INDEX_ZERO;

    /**
     * Member variable to store the instance of System state Mode Status.
     */
    private int mSystemStateStatus = HvacServiceInterfaceConstants.INDEX_ZERO;

    /**
     * Member variable to store the instance of System state Mode Status.
     */
    private int mPreviousSystemState = HvacServiceConstants.SystemStateNewConstants.SLEEP;

    /**
     * Member variable to store the instance of System state Mode Status.
     */
    private int mPreviousIgnitionStatus = HvacServiceInterfaceConstants.INDEX_ZERO;

    /**
     * Member variable to store the instance of tlm status.
     */
    private boolean mTlmStatus;

    /**
     * Member variable to hold the instance of Climate1 response structure.
     */
    private Climate1ResponseStructure mClimate1ResponseStructure;

    /**
     * Member variable to hold the instance of Climate2 response structure.
     */
    private Climate2ResponseStructure mClimate2ResponseStructure;

    /**
     * Member variable to hold the instance of Hvac_A1 response structure.
     */
    private HvacA1ResponseStructure mHvacA1ResponseStructure;

    /**
     * Member variable to hold the instance of Ft_Hvac_Ics_Stat response structure.
     */
    private FtHvacIcsStatResponseStructure mFtHvacIcsStatResponseStructure;

    /**
     * Member variable to hold the instance of Climate3 response structure.
     */
    private Climate3ResponseStructure mClimate3ResponseStructure;

    /**
     * Member variable to hold the instance of Climate8 response structure.
     */
    private Climate8ResponseStructure mClimate8ResponseStructure;

    /**
     * Member variable to hold the instance of R_Hvac_Ics_Stat response structure.
     */
    private RHvacIcsStatResponseStructure mRHvacIcsStatResponseStructure;

    /**
     * Member variable to hold the instance of Climate8 response structure.
     */
    private ClimateBcmResponseStructure mClimateBcmResponseStructure;

    /**
     * Member variable holds list of mapping data
     * between property name and corresponding property
     * value of Climate Features.
     */
    private final HvacCache mHvacCache = HvacCache.getInstance();

    /**
     * Member variable holds the instance of HvacUtil.
     */
    private HvacUtil mHvacUtil = new HvacUtil();

    /**
     * Member variable to store the instance of list of Hvac data change notify.
     */
    private final ArrayList<IHvacDataChangeNotify> mCallbacks = new
            ArrayList<>();

    /**
     * Member variable to hold the instance of TelematicsClimateSettingRequest.
     */
    private TelematicsClimateSettingRequest mTelematicsClimateRequest = new TelematicsClimateSettingRequest();

    /**
     * Member variable to hold the instance of TgwHvacCtrlSettingRequest.
     */
    private TgwHvacCtrlSettingRequest mTgwHvacCtrlRequest = new TgwHvacCtrlSettingRequest();

    /**
     * Member variable to hold the instance of TelematicsRadioB7SettingRequest.
     */
    private TelematicsRadioB7SettingRequest mTelematicsRadioB7SettingRequest = new TelematicsRadioB7SettingRequest();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold request ids list.
     */
    private ArrayList<Integer> mRequestIds = new ArrayList<>();


    /**
     * Member variable to hold the temperature unit.
     */
    private int mTempUnit;

    /**
     * Member variable to hold the Temp Button Type.
     */
    private int mTempButtonType;

    /**
     * Member variable to hold the Temp Button Type.
     */
    private int mTempZone;


    /**
     * Member variable to hold the Press Status.
     */
    private int mPressStatus;

    /**
     * Member variable to hold the TemperatureValue value.
     */
    private TemperatureValue mTempValue;

    /**
     * Member variable to hold the Last TriModeBtnType request value.
     */
    private int mLastRequestTriModeBtnType;

    /**
     * Member variable to hold the Last TriModeBtnType request value.
     */
    private int mNewTriModeBtnType;

    /**
     * Member variable to hold the Last AirflowModeBtnType request value.
     */
    private int mLastRequestAirflowModeBtnType;

    /**
     * Member variable to hold the Last AirflowModeBtnType request value.
     */
    private int mNewAirflowModeBtnType;

    /**
     * Member variable to hold the Last RearModeBtnType request value.
     */
    private int mLastRequestRearModeBtnType;

    /**
     * Member variable to hold the Last RearModeBtnType request value.
     */
    private int mNewRearModeBtnType;

    /**
     * Member variable to hold the Temp Press Status.
     */
    private int mTempPressCount = HvacServiceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the status of Hvac availability complete.
     */
    private int mHvacAvailabilityComplete = HvacServiceConstants.INITIAL_VALUE;

    /**
     * Instance that hold previous climate status.
     */
    private int mLastHvacOnStatus = HvacServiceInterfaceConstants.PowerIndicationStatus.INVALID;

    /**
     * Instance that hold previous climate status for showing popup.
     */
    private int mLastPowerStatus = HvacServiceInterfaceConstants.PowerIndicationStatus.OFF;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of the Timer Manager.
     */
    private TimerManager mRequestTimerManger;

    /**
     * Instance of the Timer Manager.
     */
    private TimerManager mResponseTimerManger;

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the SharedPreferences.
     */
    private SharedPreferences mSharedPreferences;

    /**
     * Variable contains Rear Lock Status.
     */
    private int mRearBlowerLockStatus;
    /**
     * Variable contains hold Rear Mode Status.
     */
    private int mRearBlowerModeStatus;

    /**
     * Variable contains hold Rear Comfort Popup flag.
     */
    private int mRearComfortPopupFlag = VehicleServiceConstants.POPUP_FLAG_OFF;


    /**
     * @brief ITlmStatusNotify is the interface to notify tlm status.
     */
    public interface ITlmStatusNotify {

        /**
         * @brief  This interface notify the change in tlm status.
         * @param  tlmStatus : tlm status.
         */
        void notifyTlmStatus(boolean tlmStatus);
    }

    /**
     * Member variable to hold the instance of tlm status notify.
     */
    ITlmStatusNotify mTlmStatusNotify = new ITlmStatusNotify() {
        @Override
        public void notifyTlmStatus(boolean tlmStatus) {
            entryLog();
            mTlmStatus = tlmStatus;
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "HVAC Tlm working status :"
                    + mTlmStatus);
            getWorkingCondition();
            exitLog();
        }
    };

    /**
     * Member variable to the listener of timer.
     */
    private ITimerHandler mRequestTimerAck = new ITimerHandler() {

        @Override
        public void onTick(long millisLeft, int tag) {}

        @Override
        public void onFinish(int tag) {
            entryLog();
            sendNotPressedRequest(tag);
            exitLog();
        }
    };

    /**
     * Member variable to the listener of timer.
     */
    private ITimerHandler mResponseTimerAck = new ITimerHandler() {

        @Override
        public void onTick(long millisLeft, int tag) {}

        @Override
        public void onFinish(int tag) {
            entryLog();
            handleTimeoutAcknowledgeNotify(tag);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Request timer.
     */
    private Timer mLongPressTimer = new Timer(HvacServiceConstants.HVAC_LNGPRSS_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTempPressCount = mTempPressCount + 1;
            if (mPressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                mLongPressTimer.stop();
            } else {
                mLongPressTimer.start();
            }
            sendTempRequest();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Request timer.
     */
    private Timer mTempTimer = new Timer(HvacServiceConstants.HVAC_TEMP_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            if (mUtil.isPNetArchitecture()) {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "onTimerStopped");
                mTempTimer.stop();
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                if (mTempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT) {
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                            "onTimerStopped_rear" + mTempButtonType);
                    tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                            .TempBlowerPressStatusPnet.NO_FUNC_RQ);
                } else {
                    tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                            .TempBlowerPressStatus.NO_FUNCTION);
                }
                tgwHvacCtrlReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                mVehicleCpuComManager.sendCommand(mTgwHvacCtrlRequest);
            } else {
                mTempTimer.stop();
                TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                        .TempBlowerPressStatus.NO_FUNCTION);
                telematicsClimateReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
            }
            exitLog();
        }
    };

    /**
     * Instance of IVehicleCpuComServiceListener.
     */
    private IVehicleCpuComServiceListener mVehicleCpuComServiceListener = new IVehicleCpuComServiceListener() {
        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, boolean value) {
            entryLog();
            if (kind == HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION) {
                if (mWorkingModeStatus != value) {
                    mWorkingModeStatus = value;
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "HVAC ign working status :"
                            + mWorkingModeStatus);
                    getWorkingCondition();
                }
            }
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, int value) {
            entryLog();
            TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "Kind " + kind + " Value " + value);
            switch (kind) {
                case HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION:
                    if (mVehicleOperationMode != value) {
                        mVehicleOperationMode = value;
                        getOperationMode();
                        resetRearComfortPopupFlag();
                    }
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.SYSTEM_STATE_STATUS:
                    if (mSystemStateStatus != value) {
                        mSystemStateStatus = value;
                        getSystemStateModeStatus();
                    }
                    break;
                default: break;
            }
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, String[] value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, byte[] value) {
            entryLog();
            switch (kind) {
                case HvacServiceConstants.HvacCpuComKindConstants.CLIMATE1_SETTING_STATUS:
                    setClimate1Command(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.CLIMATE2_SETTING_STATUS:
                    setClimate2Command(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.CLIMATE3_SETTING_STATUS:
                    setClimate3Command(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.CLIMATE8_SETTING_STATUS:
                    setClimate8Command(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.CLIMATE_BCM_SETTING_STATUS:
                    setClimateBcmCommand(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.HVACA1_SETTING_STATUS:
                    setHvacA1Command(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.FT_HVAC_ICS_STAT_SETTING_STATUS:
                    setFtHvacIcsStatCommand(value);
                    break;
                case VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS:
                    setTemperatureUnitCommand(value);
                    break;
                case HvacServiceConstants.HvacCpuComKindConstants.R_HVAC_ICS_STAT_SETTING_STATUS:
                    setRHvacIcsStatCommand(value);
                    break;
                default:
                    break;
            }
            exitLog();
        }
    };

    /**
     * Instance of IVehicleCfgServiceListener.
     */
    private IVehicleCfgServiceListener mVehicleCfgServiceListener = new IVehicleCfgServiceListener() {

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, int value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(int configConstant, int value) {
            entryLog();
            if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE) {
                mHvacCache.put(configConstant, value);
                TraceLog.log(Log.WARN, "Config_Value", "onConfigValueReceived" + configConstant + ",value: " + value);
                mLoggerInstance.info(HvacServiceLogId
                        .HVAC_SERVICE_CONFIG_MATCHED_TO_CAN_ARCHITECHTURE, configConstant);
            } else {
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Config not matched to CanArchtechture.");
            }
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, String value) {
            entryLog();

            exitLog();
        }
    };

    /**
     * Instance of IIpcInterfaceManagerListener.
     */
    private IIpcInterfaceManagerListener mIpcInterfaceManagerListener = new IIpcInterfaceManagerListener() {

        @Override
        public void notifyData(int kind, int value) {
            entryLog();
            exitLog();
        }

        @Override
        public void notifyData(int kind, byte[] data) {
            entryLog();
            if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
                if (data.length > EtServiceInterfaceConstants.TEMPERATURE_UNIT_POSITION) {
                    int tempValue = data[EtServiceInterfaceConstants.TEMPERATURE_UNIT_POSITION];
                    if (mTempUnit != tempValue && tempValue != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                        mTempUnit = tempValue;
                        mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                                .TEMP_UNIT, mTempUnit);
                        if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                            handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind
                                    .TEMP_UNIT, mTempUnit);
                        }
                    }
                }
            } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT) {
                    int tempValue = data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT];
                    if (mTempUnit != tempValue && tempValue != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                        mTempUnit = tempValue;
                        mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                                .TEMP_UNIT, mTempUnit);
                        if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                            handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind
                                    .TEMP_UNIT, mTempUnit);
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NOTIFY DATA, VALUE :" + kind);
            }
        }
    };

    /**
     * Instance of IVehiclePwrServiceListener.
     */
    private IVehiclePwrServiceListener mVehiclePwrServiceListener = new IVehiclePwrServiceListener() {
        /**
         * @brief Interface to notify App Start notification.
         */
        @Override
        public void notifyAppStart() {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "HvacFormatter notifyAppStart mHvacAvailabilityComplete "
                    + mHvacAvailabilityComplete);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_APP_START, mHvacAvailabilityComplete);
            InfotainmentStateManager.getInstance().subscribe();
            if (mHvacAvailabilityComplete
                    == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                mVehicleCpuComManager.getHvacNotification();
            } else {
                /* Retry initial availability fetching*/
                FeatureSetServiceManager.getInstance().requestFeaturesAvailability();
                FeatureSetServiceManager.getInstance().requestComfortFeatureAvailability();
            }
            mRearComfortPopupFlag = VehicleServiceConstants.POPUP_FLAG_OFF;
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "notifyAppStart " + mRearComfortPopupFlag);
            getRearBlowerPreference();
            mVehiclePwrManager.notifyStartComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "HvacFormatter notifyAppRestart mHvacAvailabilityComplete "
                    + mHvacAvailabilityComplete);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_APP_RESTART, mHvacAvailabilityComplete);
            InfotainmentStateManager.getInstance().subscribe();
            if (mHvacAvailabilityComplete
                    == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                mVehicleCpuComManager.getHvacNotification();
            } else {
                /* Retry initial availability fetching*/
                FeatureSetServiceManager.getInstance().requestFeaturesAvailability();
                FeatureSetServiceManager.getInstance().requestComfortFeatureAvailability();
            }
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "notifyAppRestart " + mRearComfortPopupFlag);
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "HvacFormatter notifyAppStop mHvacAvailabilityComplete "
                    + mHvacAvailabilityComplete);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_APP_STOP, mHvacAvailabilityComplete);
            updateRearBlowerPreference();
            saveTemperatureValueToPreference();
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            log(Log.WARN, HvacServiceConstants.TAG, "HvacFormatter notifyAppResume mHvacAvailabilityComplete "
                    + mHvacAvailabilityComplete);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_APP_RESUME, mHvacAvailabilityComplete);
            InfotainmentStateManager.getInstance().subscribe();
            if (mHvacAvailabilityComplete
                    == HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE) {
                mVehicleCpuComManager.getHvacNotification();
            } else {
                /* Retry initial availability fetching*/
                FeatureSetServiceManager.getInstance().requestFeaturesAvailability();
                FeatureSetServiceManager.getInstance().requestComfortFeatureAvailability();
            }
            exitLog();
        }
    };

    /**
     * @brief HvacFormatter default constructor
     */
    public HvacFormatter() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mRequestTimerManger = new TimerManager(HvacServiceConstants.HVAC_REQUEST_TIMEOUT,
                mRequestTimerAck);
        mResponseTimerManger = new TimerManager(HvacServiceConstants.HVAC_ACK_TIMEOUT,
                mResponseTimerAck);
        mClimate1ResponseStructure = new Climate1ResponseStructure();
        mClimate2ResponseStructure = new Climate2ResponseStructure();
        mHvacA1ResponseStructure = new HvacA1ResponseStructure();
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mClimate3ResponseStructure = new Climate3ResponseStructure();
        mClimate8ResponseStructure = new Climate8ResponseStructure();
        mRHvacIcsStatResponseStructure = new RHvacIcsStatResponseStructure();
        mClimateBcmResponseStructure = new ClimateBcmResponseStructure();
        InfotainmentStateManager.getInstance().setTlmStatusNotifyInterface(mTlmStatusNotify);
        exitLog();
    }

    /**
     * @brief Method to set application context.
     */
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        subscribeVehiclePwrListener();
        subscribeCpuComListener();
        subscribeIpcInterfaceListener();
        subscribePopupControlListener();
        subscribeVehicleCfgListener();
        createRearBlowerPreference();
        exitLog();
    }

    /**
     * @brief Method to subscribes the listener of IHvacDataChangeNotify.
     * @param listener : Instance of IHvacDataChangeNotify.
     */
    public void subscribeHvacDataChangeListener(IHvacDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Invalid HvacServiceListener");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SUBSCRIBE_DATA_CHANGE_LISTENER_INVALID);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribes the listener of IHvacDataChangeNotify.
     * @param listener : Instance of IHvacDataChangeNotify.
     */
    public void unsubscribeHvacDataChangeListener(IHvacDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Invalid HvacServiceListener");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_UNSUBSCRIBE_DATA_CHANGE_LISTENER_INVALID);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for VehiclePwrManager notification.
     */
    public void subscribeVehiclePwrListener() {
        entryLog();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to PopupControlManager.
     */
    public void subscribePopupControlListener() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to subscribe to the listeners of VehicleCpuComService.
     */
    public void subscribeCpuComListener() {
        entryLog();
        mVehicleCpuComManager.subscribeVehicleCpuComListener(mVehicleCpuComServiceListener);
        exitLog();
    }

    /**
     * @brief Method to subscribe to the listeners of VehicleCpuComService.
     */
    public void subscribeIpcInterfaceListener() {
        entryLog();
        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for VehicleCfgManager notification.
     */
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
        exitLog();
    }

    /**
     * @brief Method to create Shared Preference for Rear Blower.
     */
    private void createRearBlowerPreference() {
        if (null != mContext) {
            mSharedPreferences = mContext.getSharedPreferences(HvacServiceConstants.COMFORT_PREF,
                    Context.MODE_PRIVATE);
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "sharedPreferences is created");
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "mContext is null");
        }
    }

    /**
     * @brief Method to update Shared Preference for Rear Blower.
     */
    private void updateRearBlowerPreference() {
        if (null != mSharedPreferences) {
            SharedPreferences.Editor prefEditor = mSharedPreferences.edit();
            int rearBlowerModeStatus = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind
                    .AIR_FLOW_MODE);
            int rearBlowerLockStatus = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_LOCK);
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "RearPref Mode " + rearBlowerModeStatus
                    + " Lock " + rearBlowerLockStatus);
            prefEditor.putInt(HvacServiceConstants.REAR_BLOWER_MD_STS, rearBlowerModeStatus);
            prefEditor.putInt(HvacServiceConstants.REAR_BLOWER_LOCK_STS, rearBlowerLockStatus);
            prefEditor.apply();
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "RearPref obj is null");
        }
    }

    /**
     * @brief Method to get data from Shared Preference.
     */
    private void getRearBlowerPreference() {
        if (null != mSharedPreferences) {
            mRearBlowerModeStatus = mSharedPreferences.getInt(
                    HvacServiceConstants.REAR_BLOWER_MD_STS, VehicleServiceConstants.INITIAL_VALUE);
            mRearBlowerLockStatus = mSharedPreferences.getInt(
                    HvacServiceConstants.REAR_BLOWER_LOCK_STS, VehicleServiceConstants.INITIAL_VALUE);
        }
    }

    /**
     * @brief Method to set status of Air Condition.
     * @param airCondType : Air Condition type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setAirCondPressStatus(int airCondType, int pressStatus, boolean isTimeOut) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            if (airCondType == HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION) {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setAirCondPressStatus" + airCondType + "pressstatus" + pressStatus);
                tgwHvacCtrlReq.setAirCondition((byte) pressStatus);
            } else {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setAirCondPressStatus" + airCondType + "presstatus" + pressStatus);
                TraceLog.log(Log.INFO, HvacServiceConstants.TAG,
                        "setAirCondPressStatus setAirCondPressStatus" + airCondType
                                + "presstatus" + pressStatus);
                tgwHvacCtrlReq.setMaxAirCondition((byte) pressStatus);
            }
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTgwHvacCtrlRequest, airCondType);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTgwHvacCtrlRequest, airCondType, isTimeOut);
            } else {
                //Not handled
            }
        } else {
            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            if (airCondType == HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION) {
                telematicsClimateReq.setAirCondition((byte) pressStatus);
            } else {
                telematicsClimateReq.setMaxAirCondition((byte) pressStatus);
            }
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTelematicsClimateRequest, airCondType);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTelematicsClimateRequest, airCondType, isTimeOut);
            } else {
                //Not handled
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set status to AUTO Temperature zone.
     * @param autoTempContZone : AUTO Temperature zone.
     * @param pressStatus : Value of the pressed status.
     */
    public void setAutoTempContPressStatus(int autoTempContZone, int pressStatus, boolean isTimeOut) {
        entryLog();
        int tag;
        if (mUtil.isPNetArchitecture()) {
            if (autoTempContZone == HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE) {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setAutoTempContPressStatus" + autoTempContZone + " pressstatus" + pressStatus);
                tag = HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE;
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setAuto((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, tag);
                } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, tag, isTimeOut);
                } else {
                    //Not handled
                }
            } else {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setRearAutoTempContPressStatus" + autoTempContZone + " pressstatus" + pressStatus);
                tag = HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE;
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setRearAuto((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, tag);
                } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, tag, isTimeOut);
                } else {
                    //Not handled
                }
            }
        } else {
            if (autoTempContZone == HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE) {
                tag = HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE;
                TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                telematicsClimateReq.setAuto((byte) pressStatus);
                mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTelematicsClimateRequest, tag);
                } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    handleNotPressedRequest(mTelematicsClimateRequest, tag, isTimeOut);
                } else {
                    //Not handled
                }
            } else {
                tag = HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE;
                TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();
                telematicsRadioB7Req.setRearAuto((byte) pressStatus);
                mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTelematicsRadioB7SettingRequest, tag);
                } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    handleNotPressedRequest(mTelematicsRadioB7SettingRequest, tag, isTimeOut);
                } else {
                    //Not handled
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set status to Recirculation.
     * @param recirc : Defrost Type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setRecirculationPressStatus(int recirc, int pressStatus, boolean isTimeOut) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setRecirculationPressStatus" + recirc + " pressstatus" + pressStatus);
            int tag = HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION;
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            tgwHvacCtrlReq.setRecirc((byte) pressStatus);
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTgwHvacCtrlRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTgwHvacCtrlRequest, tag, isTimeOut);
            } else {
                //Not handled
            }
        } else {
            int tag = HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION;
            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            telematicsClimateReq.setRecirc((byte) pressStatus);
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTelematicsClimateRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTelematicsClimateRequest, tag, isTimeOut);
            } else {
                //Not handled
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set status to Tri-Mode.
     * @param triModeButtonType : tri mode button type
     * @param pressStatus : Value of the pressed status.
     */
    public void setTriModePressStatus(int triModeButtonType, int pressStatus, boolean isTimeOut) {
        entryLog();
        int tag = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
        TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
        if (triModeButtonType == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD) {
            telematicsClimateReq.setModeDefrost((byte) pressStatus);
        } else if (triModeButtonType == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL) {
            telematicsClimateReq.setModePanel((byte) pressStatus);
        } else {
            telematicsClimateReq.setModeFloor((byte) pressStatus);
        }
        mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
            mNewTriModeBtnType = triModeButtonType;
            handlePressedRequest(mTelematicsClimateRequest, tag);
        } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            handleNotPressedRequest(mTelematicsClimateRequest, tag, isTimeOut);
        } else {
            //Not handled
        }
        exitLog();
    }

    /**
     * @brief Method to set status to Air flow mode.
     * @param airflowModeButtonType : air flow mode button type
     * @param pressStatus : Value of the pressed status.
     */
    public void setAirflowModePressStatus(int airflowModeButtonType, int pressStatus, boolean isTimeOut) {
        entryLog();
        int tag;
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setAirflowModePressStatus" + airflowModeButtonType + " pressstatus" + pressStatus);
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.FEATURE_ALTERNATE_TRI_MODE)) {
                tag = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
            } else {
                tag = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE;
            }
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            int buttonStatus = pressStatus;
            switch (airflowModeButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.PANEL;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.FLOOR;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.MIX;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.BILVI;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.DEFROST;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                default:
                    break;
            }
            tgwHvacCtrlReq.setModeReq((byte) buttonStatus);
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                log(Log.WARN, HvacServiceConstants.TAG, PRESS_STATUS);
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_PRESS_STATUS_IS_PRESSED);
                if (tag == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
                    mNewTriModeBtnType = airflowModeButtonType;
                } else {
                    mNewAirflowModeBtnType = airflowModeButtonType;
                }
                handlePressedRequest(mTgwHvacCtrlRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTgwHvacCtrlRequest, tag, isTimeOut);
            } else {
                //Not handled
            }
        } else {
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.FEATURE_ALTERNATE_TRI_MODE)) {
                tag = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
            } else {
                tag = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE;
            }

            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            int buttonStatus = pressStatus;
            switch (airflowModeButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.PANEL;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.FLOOR;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.MIX;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.BILVI;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                    if (buttonStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.DEFROST;
                    } else {
                        buttonStatus = HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE;
                    }
                    break;
                default:
                    break;
            }
            telematicsClimateReq.setModeReq((byte) buttonStatus);
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                log(Log.WARN, HvacServiceConstants.TAG, PRESS_STATUS);
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_PRESS_STATUS_IS_PRESSED);
                if (tag == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
                    mNewTriModeBtnType = airflowModeButtonType;
                } else {
                    mNewAirflowModeBtnType = airflowModeButtonType;
                }
                handlePressedRequest(mTelematicsClimateRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTelematicsClimateRequest, tag, isTimeOut);
            } else {
                //Not handled
            }
        }
    }

    /**
     * @brief Method to set blower control.
     * @param blowerZone : blower zone.
     * @param blowerButtonType : blower button type.
     * @param pressStatus : press status.
     * @param blowerFanSpeed : blower speed value.
     */
    public void setBlowerPressStatus(int blowerZone, int blowerButtonType, int pressStatus,
                                     int blowerFanSpeed) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setBlowerPressStatus" + blowerZone + " pressstatus" + pressStatus);
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                switch (blowerZone) {
                    case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT:
                        tgwHvacCtrlReq.setJumpVal((byte) blowerFanSpeed);
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .FT_BLW_JUMP);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT:
                        tgwHvacCtrlReq.setJumpVal((byte) blowerFanSpeed);
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_JUMP);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE:
                        tgwHvacCtrlReq.setJumpVal((byte) blowerFanSpeed);
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_INC);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE:
                        tgwHvacCtrlReq.setJumpVal((byte) blowerFanSpeed);
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_DEC);
                        break;
                    default:
                        tgwHvacCtrlReq.setJumpVal((byte) blowerFanSpeed);
                        tgwHvacCtrlReq.setFuncReq((byte) blowerButtonType);
                        break;
                }
            } else {
                tgwHvacCtrlReq.setJumpVal((byte) HvacServiceInterfaceConstants.BlowerFanSpeed.OFF);
                tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION);
            }
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            mVehicleCpuComManager.sendCommand(mTgwHvacCtrlRequest);
        } else {
            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                switch (blowerZone) {
                    case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .FT_BLW_JUMP);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_INCREASE:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .FT_BLW_INC);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_DECREASE:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .FT_BLW_DEC);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_JUMP);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_INC);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus
                                .RR_BLW_DEC);
                        break;
                    default:
                        telematicsClimateReq.setJumpVal((byte) blowerFanSpeed);
                        telematicsClimateReq.setFuncReq((byte) blowerButtonType);
                        break;
                }
            } else {
                telematicsClimateReq.setJumpVal((byte) HvacServiceInterfaceConstants.BlowerFanSpeed.OFF);
                telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION);
            }
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
        }
        exitLog();
    }

    /**
     * @brief Method to set status to Defrost Type.
     * @param defrostType : Defrost Type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setDefrostPressStatus(int defrostType, int pressStatus, boolean isTimeOut) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setDefrostPressStatus" + defrostType + " pressstatus" + pressStatus);
            if (defrostType == HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {
                TraceLog.log(Log.INFO, HvacServiceConstants.TAG,
                        "setDefrostPressStatus" + defrostType
                                + " setRearDefrost pressstatus" + pressStatus);
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setRearDefrost((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, defrostType);
                } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, defrostType, isTimeOut);
                } else {
                        //Not handled
                }
            } else if (defrostType == HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST) {
                TraceLog.log(HvacServiceConstants.TAG,
                    "setDefrostPressStatus_front" + defrostType + " pressstatus" + pressStatus);
                //In Pnet vehicle models front defrost softkey is working same as defrost airflowmode.
                setAirflowModePressStatus(
                            HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD, pressStatus, isTimeOut);
            } else {
                TraceLog.log(HvacServiceConstants.TAG, "setDefrostPressStatus" + defrostType);
            }
        } else {
            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            int vehicleModel = mUtil.getVehicleModel();
            TraceLog.log(Log.WARN, "setDefrostPressStatus ", "VehicleModel : " + vehicleModel
                    + " defrostType : " +  defrostType);
            switch (defrostType) {
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                    telematicsClimateReq.setFrontDefrost((byte) pressStatus);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                    telematicsClimateReq.setRearDefrost((byte) pressStatus);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                    TraceLog.log(Log.WARN, "setDefrostPressStatus ", " MAX_DEFROST");
                    // For BEV models, on Max Defrost SK press, sent Pressed/Not_Pressed in "HVACFrontDef_Req"[Data4]
                    // of TELEMATIC_CLIMATE_SETUP request.
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV) {
                        telematicsClimateReq.setFrontDefrost((byte) pressStatus);
                        TraceLog.log(Log.WARN, "setFrontDefrost ", " to HVACFrontDef_Req");
                    } else {
                        telematicsClimateReq.setMaxDefrost((byte) pressStatus);
                        TraceLog.log(Log.WARN, "setMaxDefrost ", " to HVACMaxDef_Req");
                    }
                    break;
                default:
                    break;
            }
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTelematicsClimateRequest, defrostType);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTelematicsClimateRequest, defrostType, isTimeOut);
            } else {
                //Not handled
            }
        }
        exitLog();
    }

    /**
     * @brief  Method is used to set status to Rear Mode status.
     * @param rearModeButtonType : Rear mode button type.
     * @param pressStatus : value of Press status
     */
    public void setRearModePressStatus(int rearModeButtonType, int pressStatus, boolean isTimeOut) {
        entryLog();
        int tag = HvacServiceInterfaceConstants.FeatureKind.REAR_MODE;
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setRearModePressStatus" + rearModeButtonType + " pressstatus" + pressStatus);
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            int buttonPressStatus = pressStatus;
            switch (rearModeButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL:
                    buttonPressStatus = HvacServiceInterfaceConstants.RearModePressStatus.PANEL;
                    tgwHvacCtrlReq.setRearModeReq((byte) buttonPressStatus);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR:
                    buttonPressStatus = HvacServiceInterfaceConstants.RearModePressStatus.FLOOR;
                    tgwHvacCtrlReq.setRearModeReq((byte) buttonPressStatus);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL:
                    buttonPressStatus = HvacServiceInterfaceConstants.RearModePressStatus.BILVL;
                    tgwHvacCtrlReq.setRearModeReq((byte) buttonPressStatus);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    break;
                default:
                    break;
            }
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                mNewRearModeBtnType = rearModeButtonType;
                handlePressedRequest(mTgwHvacCtrlRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                buttonPressStatus = HvacServiceInterfaceConstants.RearModePressStatus.NO_CHANGE;
                tgwHvacCtrlReq.setRearModeReq((byte) buttonPressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                handleNotPressedRequest(mTgwHvacCtrlRequest, tag, isTimeOut);
            } else {
                //Not handled
            }

        } else {
            TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();
            switch (rearModeButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL:
                    telematicsRadioB7Req.setRearModePanel((byte) pressStatus);
                    mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR:
                    telematicsRadioB7Req.setRearModeFloor((byte) pressStatus);
                    mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
                    break;

                default:
                    break;
            }
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                mNewRearModeBtnType = rearModeButtonType;
                handlePressedRequest(mTelematicsRadioB7SettingRequest, tag);
            } else if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                handleNotPressedRequest(mTelematicsRadioB7SettingRequest, tag, isTimeOut);
            } else {
                //Not handled
            }
        }
        exitLog();
    }

    /**
     * @brief This Method is used to set temperature.
     * @param tempZone : temp zone
     * @param tempButtonType : temp button type.
     * @param pressStatus : press status
     * @param tempValue :temp value.
     */
    public void setTemperature(int tempZone, int tempButtonType, int pressStatus, TemperatureValue tempValue) {
        entryLog();
        mTempZone = tempZone;
        mTempButtonType = tempButtonType;
        mPressStatus = pressStatus;
        mTempValue = tempValue;
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                "tempButtonType " + tempButtonType + " Press Status " + pressStatus);
        if (tempButtonType == HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT
                || tempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT) {

            if (mTempTimer.isRunning()) {
                mTempTimer.stop();
                if (mUtil.isPNetArchitecture()) {
                    TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                    if (tempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT) {
                        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "setTemperature_Pnet" + tempButtonType);
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatusPnet.NO_FUNC_RQ);
                    } else {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.NO_FUNCTION);
                    }
                    tgwHvacCtrlReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    mVehicleCpuComManager.sendCommand(mTgwHvacCtrlRequest);
                } else {
                    TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                    telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                            .TempBlowerPressStatus.NO_FUNCTION);
                    telematicsClimateReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                    mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                    mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
                }
            }
            sendTempRequest();
            mTempTimer.start();

        } else if (tempButtonType != HvacServiceInterfaceConstants.FeatureKind.FRONT_PROGRESS_STATUS_TEMP
                && tempButtonType != HvacServiceInterfaceConstants.FeatureKind.REAR_PROGRESS_STATUS_TEMP) {

            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                sendTempRequest();
                Log.d("CACDF-HvacFormatter", "setTemperature PRESSED ");
            } else {
                if (mUtil.isPNetArchitecture()) {
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                            "setTemperature_1" + tempButtonType + " pressstatus" + pressStatus);
                    TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                    if (tempButtonType != HvacServiceInterfaceConstants.FeatureKind.REAR_PROGRESS_STATUS_TEMP) {
                        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "setTemperature_2" + tempButtonType);
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatusPnet.NO_FUNC_RQ);
                    } else {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.NO_FUNCTION);
                    }
                    tgwHvacCtrlReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    mVehicleCpuComManager.sendCommand(mTgwHvacCtrlRequest);
                    mTempPressCount = HvacServiceConstants.INITIAL_VALUE;
                } else {
                    TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                    telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                            .TempBlowerPressStatus.NO_FUNCTION);
                    telematicsClimateReq.setJumpVal((byte) HvacServiceConstants.INITIAL_VALUE);
                    mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                    mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
                    mTempPressCount = HvacServiceConstants.INITIAL_VALUE;
                }
                Log.d("CACDF-HvacFormatter", "setTemperature NOT_PRESSED ");
            }
        } else {
            TraceLog.log(HvacServiceConstants.TAG,
                    "tempButtonType" + tempButtonType);
        }

        if (tempButtonType == HvacServiceInterfaceConstants.FeatureKind.FRONT_PROGRESS_STATUS_TEMP
                || tempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_PROGRESS_STATUS_TEMP
                || tempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT
                || tempButtonType == HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT) {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, " setTemperature notifying zone "
                    + tempZone + " with " + mTempValue);
            for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyStatusTemperature(tempButtonType, tempZone, mTempValue);
            }
        }
        exitLog();
    }

    /**
     * @breif Method to send the pressed request for the each event and mange the timer for  pressed
     *        request.
     * @param request Request command.
     * @param tag Tag for the command to be sent.
     */
    private synchronized void handlePressedRequest(AbstractCommand request, int tag) {
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "handlePressedRequest " + tag);
        if (!mRequestTimerManger.isTimerRunning(tag)) {
            mRequestTimerManger.startTimer(tag);
            mVehicleCpuComManager.sendCommand(request);
            if (tag == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
                mLastRequestTriModeBtnType = mNewTriModeBtnType;
            } else if (tag == HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE) {
                mLastRequestAirflowModeBtnType = mNewAirflowModeBtnType;
            } else if (tag == HvacServiceInterfaceConstants.FeatureKind.REAR_MODE) {
                mLastRequestRearModeBtnType = mNewRearModeBtnType;
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "handlePressedRequest " + tag);
            }
        } else {
            Log.d("HvacFormatter", "Pressed request is"
                    + " already sent for the request : " + tag);
        }
    }

    /**
     * @breif Method to send the pressed request for the each event and mange the timer for  pressed
     *        request.
     * @param request Request command.
     * @param tag Tag for the command to be sent.
     */
    private synchronized void handleNotPressedRequest(AbstractCommand request,
                                         int tag, boolean isTimeOut) {
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "handleNotPressedRequest " + tag);
        if (isTimeOut || mRequestTimerManger.isTimerRunning(tag)) {
            mRequestTimerManger.cancel(tag);
            mVehicleCpuComManager.sendCommand(request);
            if (tag == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE
                    || tag == HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE
                    || tag == HvacServiceInterfaceConstants.FeatureKind.REAR_MODE) {
                mResponseTimerManger.cancel(tag);
            }
            mResponseTimerManger.startTimer(tag);
        } else {
            Log.d("HvacFormatter", "Not Pressed request is"
                    + " already sent for the request : " + tag);
        }
    }

    /**
     * @brief Method to notify the Climate1 status notification.
     * @param data :Received from CpuComService
     */
    private void setClimate1Command(byte[] data) {
        entryLog();
        if (data[Climate1DataPosition.MAX_DEF] != mClimate1ResponseStructure.getMaxDefrost()) {
            mClimate1ResponseStructure.setMaxDefrost(data[Climate1DataPosition.MAX_DEF]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .MAX_DEFROST, (int) data[Climate1DataPosition.MAX_DEF]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                        (int) data[Climate1DataPosition.MAX_DEF]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Max Defrost");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MAX_DEF_ACK_RECEIVED);
        }
        exitLog();
    }

    /**
     * @brief Method to get the Hvac feature availability complete status.
     * @return int : Position of the driver.
     */
    public int getHvacAvailabilityComplete() {
        entryLog();
        exitLog();
        return mHvacAvailabilityComplete;
    }

    /**
     * @brief Method to notify the HVACA1 status notification.
     * @param data :Received from CpuComService
     */
    private void setHvacA1Command(byte[] data) {
        entryLog();
        if (data[HvacA1DataPosition.AC_STAT] != mHvacA1ResponseStructure.getAirCondition()) {
            mHvacA1ResponseStructure.setAirCondition(data[HvacA1DataPosition.AC_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .AIR_CONDITION, (int) data[HvacA1DataPosition.AC_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                        (int) data[HvacA1DataPosition.AC_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for AC in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AC_ACK_RECEIVED);
        }

        if (data[HvacA1DataPosition.MAX_ACSTS] != mHvacA1ResponseStructure.getMaxAirCondition()) {
            mHvacA1ResponseStructure.setMaxAirCondition(data[HvacA1DataPosition.MAX_ACSTS]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .MAX_AIR_CONDITION, (int) data[HvacA1DataPosition.MAX_ACSTS]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                        (int) data[HvacA1DataPosition.MAX_ACSTS]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Max AC in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MAX_AC_ACK_RECEIVED);
        }

        if (data[HvacA1DataPosition.AUTO_STAT] != mHvacA1ResponseStructure.getFrontAutoTemperature()) {
            mHvacA1ResponseStructure.setFrontAutoTemperature(data[HvacA1DataPosition.AUTO_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_AUTO_TEMPERATURE, (int) data[HvacA1DataPosition.AUTO_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                        (int) data[HvacA1DataPosition.AUTO_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG,
                    "Acknowledgement received for front auto temperature in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_AUTO_ACK_RECEIVED);
        }

        if (data[HvacA1DataPosition.EBL_STAT] != mHvacA1ResponseStructure.getRearDefrost()) {
            mHvacA1ResponseStructure.setRearDefrost(data[HvacA1DataPosition.EBL_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_DEFROST, (int) data[HvacA1DataPosition.EBL_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                        (int) data[HvacA1DataPosition.EBL_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG,
                    "Acknowledge received for Rear Defrost in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_DEF_ACK_RECEIVED);
        }

        if (data[HvacA1DataPosition.RECIRC_STAT] != mHvacA1ResponseStructure.getRecirculation()) {
            mHvacA1ResponseStructure.setRecirculation(data[HvacA1DataPosition.RECIRC_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .RECIRCULATION, (int) data[HvacA1DataPosition.RECIRC_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                        (int) data[HvacA1DataPosition.RECIRC_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG,
                    "Acknowledgement received for Recirculation status in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_RECIRCULATION_ACK_RECEIVED);
        }

        if (data[HvacA1DataPosition.SYNC_STAT] != mHvacA1ResponseStructure.getSyncStatus()) {
            mHvacA1ResponseStructure.setSyncStatus(data[HvacA1DataPosition.SYNC_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                    (int) data[HvacA1DataPosition.SYNC_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
                    (int) data[HvacA1DataPosition.SYNC_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                        (int) data[HvacA1DataPosition.SYNC_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge received for Sync in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SYNC_ACK_RECEIVED);
        }
        exitLog();
    }


    /**
     * @brief Method to notify the Ft_Hvac_Ics_Stat status notification.
     * @param data :Received from CpuComService
     */
    private void setFtHvacIcsStatCommand(byte[] data) {
        entryLog();
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_ICSSTAT_CMD,
                (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_PREV_MODESTAT,
                (int) mFtHvacIcsStatResponseStructure.getModeSts());
        if (data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT] != mFtHvacIcsStatResponseStructure.getModeSts()) {
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE)) {
                mFtHvacIcsStatResponseStructure.setModeSts(data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .TRI_MODE, (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE,
                            (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for Ft HVAC Tri mode in Pnet");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TRIIMODE_MODE_ACK_RECEIVED);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Tri mode is not available in Pnet");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_TRI_MODE_NOT_AVAILABLE);
            }
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE)) {
                mFtHvacIcsStatResponseStructure.setModeSts(data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .AIR_FLOW_MODE, (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE,
                            (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT]);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for Airflow mode in Pnet");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AIRFLOW_MODE_ACK_RECEIVED);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Air flow mode is not available in Pnet");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_AIR_FLOW_MODE_NOT_AVAILABLE);
            }

            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_DEFROST)) {
                int defrostStatus = (int) data[FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT];
                if (defrostStatus != HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                    defrostStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                }
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, defrostStatus);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST,
                            defrostStatus);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for Front Defrost in Pnet");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_DEFROST_ACK_RECEIVED,
                        "FtHvacIcsStat " + defrostStatus);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Front defrost is not available in Pnet");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_FRONT_DEFROST_NOT_AVAILABLE);
            }

        }


        if (data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT] != mFtHvacIcsStatResponseStructure.getHvacPower()) {
            mFtHvacIcsStatResponseStructure.setHvacPower(data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                        (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]);
            }
            mLastPowerStatus = (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT];
            if ((int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                    || (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                    || (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                    || (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
                mLastHvacOnStatus = (int) data[FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT];
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for HVAC Power in Pnet");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_POWER_ACK_RECEIVED_HVAC_POWER, mLastPowerStatus);
        }

        if (data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP] != mFtHvacIcsStatResponseStructure.getFrontBlowerSpeed()
                && ((int) data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP]
                != HvacServiceInterfaceConstants.BlowerFanSpeed.DEFAULT)) {
            mFtHvacIcsStatResponseStructure.setFrontBlowerSpeed(data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_BLOWER_CONTROL, (int) data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL,
                        data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP]);
            }
            if (data[FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP]
                    == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                mHvacA1ResponseStructure.setFrontAutoTemperature((byte) HvacServiceInterfaceConstants
                        .AutoTempStatus.ON);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.AutoTempStatus.ON);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.AutoTempStatus.ON);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for HVAC Auto Front Blower ON in Pnet");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_POWER_ACK_RECEIVED_HVAC_AUTO_FRONT_BLOWER);
            }
        }

        if (ClimatePopupUtil.getInstance().getTempStateType()
                == HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_PREV_DRVTEMP,
                    (int) mFtHvacIcsStatResponseStructure.getDriverTemp());
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_PREV_PSGTEMP,
                    (int) mFtHvacIcsStatResponseStructure.getPassTemp());
            if (data[FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP] != mFtHvacIcsStatResponseStructure.getDriverTemp()) {
                int drvAtc;
                int tempValid;
                if (data[FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA
                        && data[FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    drvAtc = (int) data[FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP];
                    tempValid = HvacServiceInterfaceConstants.VALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "driver ATC" + drvAtc);
                    ClimatePopupUtil.getInstance().setValidDrvTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, drvAtc);
                    saveTemperatureValueToPreference();
                } else {
                    drvAtc = getValueFromSharedPreference(HvacServiceConstants.DRV_TEMP);
                    tempValid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "driver ATC" + drvAtc);
                    ClimatePopupUtil.getInstance().setValidDrvTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, HvacServiceConstants
                            .INITIAL_VALUE);
                }
                mFtHvacIcsStatResponseStructure.setDriverTemp(data[FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                            drvAtc);
                }
                log(Log.WARN, HvacServiceConstants.TAG, "valid" + tempValid);

            }

            if (data[FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP] != mFtHvacIcsStatResponseStructure.getPassTemp()) {
                int psgAtc;
                int tempValid;
                if (data[FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA
                        && data[FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    psgAtc = (int) data[FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP];
                    tempValid = HvacServiceInterfaceConstants.VALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "pas ATC" + psgAtc);
                    ClimatePopupUtil.getInstance().setValidPsgTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, psgAtc);
                    saveTemperatureValueToPreference();
                } else {
                    psgAtc = getValueFromSharedPreference(HvacServiceConstants.PSG_TEMP);
                    tempValid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "pas ATC" + psgAtc);
                    ClimatePopupUtil.getInstance().setValidPsgTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, HvacServiceConstants
                            .INITIAL_VALUE);
                }
                mFtHvacIcsStatResponseStructure.setPassTemp(data[FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                            psgAtc);
                }

                log(Log.WARN, HvacServiceConstants.TAG, "valid" + tempValid);
            }
        } else {

            if (data[FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP] != mFtHvacIcsStatResponseStructure.getMtcDriverTemp()) {
                int drvMtc;
                int tempValid;
                if (data[FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA
                        && data[FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    drvMtc = (int) data[FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP];
                    tempValid = HvacServiceInterfaceConstants.VALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidDrvTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, drvMtc);
                    saveTemperatureValueToPreference();
                } else {
                    drvMtc = getValueFromSharedPreference(HvacServiceConstants.DRV_TEMP);
                    tempValid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "driver MTC" + drvMtc);
                    ClimatePopupUtil.getInstance().setValidDrvTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                            HvacServiceConstants.INITIAL_VALUE);
                }
                mFtHvacIcsStatResponseStructure.setMtcDriverTemp(data[FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, drvMtc);
                }
                log(Log.WARN, HvacServiceConstants.TAG, "valid" + tempValid);
            }

            if (data[FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP]
                    != mFtHvacIcsStatResponseStructure.getMtcPassengerTemp()) {
                int psgMtc;
                int tempValid;
                if (data[FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA
                        && data[FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    psgMtc = (int) data[FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP];
                    tempValid = HvacServiceInterfaceConstants.VALID_VALUE;
                    log(Log.WARN, HvacServiceConstants.TAG, "psg MTC" + psgMtc);
                    ClimatePopupUtil.getInstance().setValidPsgTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, psgMtc);
                    saveTemperatureValueToPreference();
                } else {
                    tempValid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    psgMtc = getValueFromSharedPreference(HvacServiceConstants.PSG_TEMP);
                    log(Log.WARN, HvacServiceConstants.TAG, "psg MTC" + psgMtc);
                    ClimatePopupUtil.getInstance().setValidPsgTemp(tempValid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                            HvacServiceConstants.INITIAL_VALUE);
                }
                mFtHvacIcsStatResponseStructure.setMtcPassengerTemp(data[FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, psgMtc);
                }

                log(Log.WARN, HvacServiceConstants.TAG, "valid" + tempValid);
            }
        }

        /*
         * Checking if rear hvac power not available means, Rear feature is not there,
         * So, Rear signal value will not come,Update completed from here.*/
        if (!FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER)) {
            if (ClimateCallProperty.getInstance().ismIsInitialCall()) {
                updatingInitialCallCompleted();
            }
        }
        exitLog();
    }

    /**
     * @brief Method to notify the Temperature Unit status notification for Pnet.
     * @param data :Received from CpuComService
     */
    private void setTemperatureUnitCommand(byte[] data) {
        entryLog();
        if (data.length > HvacServiceConstants.TEMP_UNIT_DATA_POSITION) {
            int tempValue = data[HvacServiceConstants.TEMP_UNIT_DATA_POSITION];
            if (mTempUnit != tempValue && tempValue != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                mTempUnit = tempValue;
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .TEMP_UNIT, mTempUnit);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind
                            .TEMP_UNIT, mTempUnit);
                }
            }
        }
        exitLog();
    }


    /**
     * @brief Method to notify the Climate2 status notification.
     * @param data :Received from CpuComService
     */
    private void setClimate2Command(byte[] data) {
        entryLog();
        if (data[Climate2DataPosition.AC] != mClimate2ResponseStructure.getAirCondition()) {
            mClimate2ResponseStructure.setAirCondition(data[Climate2DataPosition.AC]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .AIR_CONDITION, (int) data[Climate2DataPosition.AC]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                        (int) data[Climate2DataPosition.AC]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for AC");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AC_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.MAX_AC] != mClimate2ResponseStructure.getMaxAirCondition()) {
            mClimate2ResponseStructure.setMaxAirCondition(data[Climate2DataPosition.MAX_AC]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .MAX_AIR_CONDITION, (int) data[Climate2DataPosition.MAX_AC]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                        (int) data[Climate2DataPosition.MAX_AC]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Max AC");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MAX_AC_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.AUTO] != mClimate2ResponseStructure.getFrontAutoTemperature()) {
            mClimate2ResponseStructure.setFrontAutoTemperature(data[Climate2DataPosition.AUTO]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_AUTO_TEMPERATURE, (int) data[Climate2DataPosition.AUTO]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                        (int) data[Climate2DataPosition.AUTO]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for front suto temperature");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_AUTO_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.FT_HVAC_MD_STAT] != mClimate2ResponseStructure.getModeSts()) {
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.TRI_MODE)) {
                // CACDF-132310 - Response structure and cache data need to update same time.
                mClimate2ResponseStructure.setModeSts(data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .TRI_MODE, (int) data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE,
                            (int) data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                }
                log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Ft HVAC Tri mode");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TRIIMODE_MODE_ACK_RECEIVED);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Tri mode is not available");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_TRI_MODE_NOT_AVAILABLE);
            }
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.AIR_FLOW_MODE)) {
                // CACDF-132310 - Response structure and cache data need to update same time.
                mClimate2ResponseStructure.setModeSts(data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                log(Log.WARN, HvacServiceConstants.TAG, "Response structure updated for AIR_FLOW_MODE");
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .AIR_FLOW_MODE, (int) data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                mRearBlowerModeStatus = (int) data[Climate2DataPosition.FT_HVAC_MD_STAT];
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE,
                            (int) data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                }
                log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Airflow mode");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AIRFLOW_MODE_ACK_RECEIVED);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Air flow mode is not available");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_AIR_FLOW_MODE_NOT_AVAILABLE);
            }
            if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_DEFROST)) {
                int defrostStatus = (int) data[Climate2DataPosition.FT_HVAC_MD_STAT];
                if (defrostStatus != HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                    defrostStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                }
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, defrostStatus);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST,
                            (int) data[Climate2DataPosition.FT_HVAC_MD_STAT]);
                }
                log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Front Defrost");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_DEFROST_ACK_RECEIVED,
                        "Climate2Data " + defrostStatus);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Front defrost is not available");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_FRONT_DEFROST_NOT_AVAILABLE);
            }
        }

        if (data[Climate2DataPosition.RECRIC] != mClimate2ResponseStructure.getRecirculation()) {
            mClimate2ResponseStructure.setRecirculation(data[Climate2DataPosition.RECRIC]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .RECIRCULATION, (int) data[Climate2DataPosition.RECRIC]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                        (int) data[Climate2DataPosition.RECRIC]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for Recirculation status");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_RECIRCULATION_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.REAR_DEF] != mClimate2ResponseStructure.getRearDefrost()) {
            mClimate2ResponseStructure.setRearDefrost(data[Climate2DataPosition.REAR_DEF]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_DEFROST, (int) data[Climate2DataPosition.REAR_DEF]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                        (int) data[Climate2DataPosition.REAR_DEF]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge received for Rear Defrost");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_DEF_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.SYNC] != mClimate2ResponseStructure.getSyncStatus()) {
            mClimate2ResponseStructure.setSyncStatus(data[Climate2DataPosition.SYNC]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                    (int) data[Climate2DataPosition.SYNC]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
                    (int) data[Climate2DataPosition.SYNC]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                        (int) data[Climate2DataPosition.SYNC]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge received for Sync");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SYNC_ACK_RECEIVED);
        }

        if (data[Climate2DataPosition.FRONT_BLOWER] != mClimate2ResponseStructure.getFrontBlowerSpeed()) {
            mClimate2ResponseStructure.setFrontBlowerSpeed(data[Climate2DataPosition.FRONT_BLOWER]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_BLOWER_CONTROL, (int) data[Climate2DataPosition.FRONT_BLOWER]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL,
                        data[Climate2DataPosition.FRONT_BLOWER]);
            }

            if (data[Climate2DataPosition.FRONT_BLOWER] == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                mClimate2ResponseStructure.setFrontAutoTemperature((byte) HvacServiceInterfaceConstants
                        .AutoTempStatus.ON);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .FRONT_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.AutoTempStatus.ON);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.AutoTempStatus.ON);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for HVAC Auto Front Blower");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_POWER_ACK_RECEIVED_HVAC_AUTO_FRONT_BLOWER);
            }
        }

        if (data[Climate2DataPosition.HVAC_POWER] != mClimate2ResponseStructure.getHvacPower()) {
            mClimate2ResponseStructure.setHvacPower(data[Climate2DataPosition.HVAC_POWER]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .HVAC_POWER, (int) data[Climate2DataPosition.HVAC_POWER]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                        (int) data[Climate2DataPosition.HVAC_POWER]);
            }

            mLastPowerStatus = (int) data[Climate2DataPosition.HVAC_POWER];
            if ((int) data[Climate2DataPosition.HVAC_POWER]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                    || (int) data[Climate2DataPosition.HVAC_POWER]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                    || (int) data[Climate2DataPosition.HVAC_POWER]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                    || (int) data[Climate2DataPosition.HVAC_POWER]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
                mLastHvacOnStatus = (int) data[Climate2DataPosition.HVAC_POWER];
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement received for HVAC Power");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FRONT_POWER_ACK_RECEIVED_HVAC_POWER);
        }

        exitLog();
    }

    /**
     * @brief Method to notify the Climate3 status notification.
     * @param data :Received from CpuComService
     */
    private void setClimate3Command(byte[] data) {
        entryLog();
        mLoggerInstance.info(HvacServiceLogId.SET_CLIMATE3COMMAND_NOTIFICATION_RECEIVED);
        synchronized (this) {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "setClimate3Command" + data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP]);
            if (data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP]
                    != mClimate3ResponseStructure.getDriverTemp()) {
                int drvTemp;
                int validTemp;
                if (data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseData.SNA
                        && data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    drvTemp = (int) data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP];
                    validTemp = HvacServiceInterfaceConstants.VALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidDrvTemp(validTemp);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, drvTemp);
                    saveTemperatureValueToPreference();
                } else {
                    drvTemp = getValueFromSharedPreference(HvacServiceConstants.DRV_TEMP);
                    validTemp = HvacServiceInterfaceConstants.INVALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidDrvTemp(validTemp);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, HvacServiceConstants
                            .INITIAL_VALUE);
                }
                mClimate3ResponseStructure.setDriverTemp(data[HvacServiceConstants.Climate3DataPosition.DRIVER_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, drvTemp);
                }
            }
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "setClimate3Command" + data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP]);
            if (data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP] != mClimate3ResponseStructure.getPassTemp()) {
                int psgTemp;
                int validTemp;
                if (data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseData.SNA
                        && data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    psgTemp = (int) data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP];
                    validTemp = HvacServiceInterfaceConstants.VALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidPsgTemp(validTemp);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, psgTemp);
                    saveTemperatureValueToPreference();
                } else {
                    psgTemp = getValueFromSharedPreference(HvacServiceConstants.PSG_TEMP);
                    validTemp = HvacServiceInterfaceConstants.INVALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidPsgTemp(validTemp);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, HvacServiceConstants
                            .INITIAL_VALUE);
                }
                mClimate3ResponseStructure.setPassTemp(data[HvacServiceConstants.Climate3DataPosition.PASS_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, psgTemp);
                }
            }

            /*
             * Checking if rear hvac power not available means, Rear feature is not there,
             * So, Rear signal value will not come,Update completed from here.*/
            if (!FeatureSetServiceManager.getInstance()
                    .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER)) {
                mLoggerInstance.warn(HvacServiceLogId.CLIMATE3COMMAND_REAR_HVAC_POWER_AVAILABLE);
                if (ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_IS_INITIAL_CALL);
                    updatingInitialCallCompleted();
                } else {
                    mLoggerInstance.warn(HvacServiceLogId.CLIMATE3COMMAND_INITIALCALL_STATUS_FALSE);
                }
            } else {
                mLoggerInstance.warn(HvacServiceLogId.CLIMATE3COMMAND_REAR_HVAC_POWER_NOT_AVAILABLE);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to notify the Climate8 status notification.
     * @param data :Received from CpuComService
     */
    private void setClimate8Command(byte[] data) {
        entryLog();
        mLoggerInstance.warn(HvacServiceLogId.SET_CLIMATE8COMMAND_NOTIFICATION_RECEIVED);
        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_CTRL_STAT]
                != mClimate8ResponseStructure.getRearHvacCtrlStat()) {
            mClimate8ResponseStructure.setRearHvacCtrlStat(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_CTRL_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                    (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_CTRL_STAT]);

            if ((int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.IndicationStatus.ON);
            } else {
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.IndicationStatus.OFF);
            }

            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                        (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_CTRL_STAT]);
                if ((int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_CTRL_STAT]
                        == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.IndicationStatus.ON);
                } else if ((int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_AUTO_STAT]
                        != HvacServiceInterfaceConstants.AutoTempStatus.ON) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.IndicationStatus.OFF);
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "Rear Auto status ON");
                }
            }

            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge timer received for HVAC Rear control");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_CTRL_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_MD_STAT]
                != mClimate8ResponseStructure.getRearHvacMdStat()) {
            mClimate8ResponseStructure.setRearHvacMdStat(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_MD_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_MODE, (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_MD_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
                        (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_MD_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear mode");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_MODE_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_BLW]
                != mClimate8ResponseStructure.getRearBlower()) {
            mClimate8ResponseStructure.setRearBlower(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_BLW]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_BLOWER_CONTROL, (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_BLW]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL,
                        (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_BLW]);
            }
        }

        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LEFT_TEMP]
                != mClimate8ResponseStructure.getRearLeftTemp()) {
            int rearLeft;
            int tempvalid;
            if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LEFT_TEMP] != HvacCpuComServiceConstants
                    .TemperatureCpuComResponseData.SNA && data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_LEFT_TEMP]
                    != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                rearLeft = (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LEFT_TEMP];
                tempvalid = HvacServiceInterfaceConstants.VALID_VALUE;
                ClimatePopupUtil.getInstance().setValidRearLeftTemp(tempvalid);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_LEFT_TEMP_CTRL, (int) data[HvacServiceConstants
                        .Climate8DataPosition.REAR_HVAC_LEFT_TEMP]);
                saveTemperatureValueToPreference();
            } else {
                rearLeft = getValueFromSharedPreference(HvacServiceConstants.REAR_LEFT);
                tempvalid = HvacServiceInterfaceConstants.INVALID_VALUE;
                ClimatePopupUtil.getInstance().setValidRearLeftTemp(tempvalid);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
                        HvacServiceConstants.INITIAL_VALUE);
            }
            mClimate8ResponseStructure.setRearLeftTemp(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_LEFT_TEMP]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
                        rearLeft);
            }
        }

        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_RIGHT_TEMP]
                != mClimate8ResponseStructure.getRearRightTemp()) {
            int rearRight;
            int tempvalid;
            if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_RIGHT_TEMP]
                    != HvacCpuComServiceConstants.TemperatureCpuComResponseData.SNA
                    && data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_RIGHT_TEMP]
                    != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                rearRight = (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_RIGHT_TEMP];
                tempvalid = HvacServiceInterfaceConstants.VALID_VALUE;
                ClimatePopupUtil.getInstance().setValidRearRightTemp(tempvalid);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_RIGHT_TEMP_CTRL, rearRight);
                saveTemperatureValueToPreference();
            } else {
                rearRight = getValueFromSharedPreference(HvacServiceConstants.REAR_RIGHT);
                tempvalid = HvacServiceInterfaceConstants.INVALID_VALUE;
                ClimatePopupUtil.getInstance().setValidRearRightTemp(tempvalid);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_RIGHT_TEMP_CTRL, HvacServiceConstants.INITIAL_VALUE);
            }
            mClimate8ResponseStructure.setRearRightTemp(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_RIGHT_TEMP]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL,
                        rearRight);
            }
        }


        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LOCK]
                != mClimate8ResponseStructure.getRearLock()) {
            mClimate8ResponseStructure.setRearLock(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_LOCK]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_LOCK, (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LOCK]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                        (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_LOCK]);
            }
        }

        if (data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_AUTO_STAT]
                != mClimate8ResponseStructure.getRearAutoStat()) {
            mClimate8ResponseStructure.setRearAutoStat(data[HvacServiceConstants
                    .Climate8DataPosition.REAR_HVAC_AUTO_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_HVAC_AUTO_STAT, (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_AUTO_STAT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT,
                        (int) data[HvacServiceConstants.Climate8DataPosition.REAR_HVAC_AUTO_STAT]);
            }
        }

        log(Log.INFO, HvacServiceConstants.TAG, "setClimate8Command() update end");
        /*
         * Checking weather it is from initial call or not.*/
        if (ClimateCallProperty.getInstance().ismIsInitialCall()) {
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_IS_INITIAL_CALL);
            updatingInitialCallCompleted();
        }
        exitLog();
    }

    /**
     * @brief Method to notify the Climate BCM status notification.
     * @param data :Received from CpuComService
     */
    private void setClimateBcmCommand(byte[] data) {
        if (data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_DECREMENT_BTN]
                != mClimateBcmResponseStructure.getRearBlowerDecrementBtn()) {
            mClimateBcmResponseStructure.setRearBlowerDecrementBtn(data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_DECREMENT_BTN]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_BLOWER_DECREMENT, (int) data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_DECREMENT_BTN]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT,
                        data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_DECREMENT_BTN]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear blower");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_DECREMENT_BTN_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_INCREMENT_BTN]
                != mClimateBcmResponseStructure.getRearBlowerIncrementBtn()) {
            mClimateBcmResponseStructure.setRearBlowerIncrementBtn(data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_INCREMENT_BTN]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_BLOWER_INCREMENT, (int) data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_INCREMENT_BTN]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREMENT,
                        data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_INCREMENT_BTN]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear mode");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_INCREMENT_BTN_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_STATUS]
                != mClimateBcmResponseStructure.getRearBlowerStatus()) {
            mClimateBcmResponseStructure.setRearBlowerStatus(data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_STATUS]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                    (int) data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_STATUS]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                        data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_STATUS]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear mode");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_STATUS_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS]
                != mClimateBcmResponseStructure.getRearBlowerLockStatus()) {
            mClimateBcmResponseStructure.setRearBlowerLockStatus(data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_LOCK, (int) data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS]);
            mRearBlowerLockStatus = (int) data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS];
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                        data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear mode");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_LOCK_STATUS_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_SPEED]
                != mClimateBcmResponseStructure.getRearBlowerSpeed()) {
            mClimateBcmResponseStructure.setRearBlowerSpeed(data[HvacServiceConstants
                    .ClimateBcmDataPosition.REAR_BLOWER_SPEED]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_BLOWER_CONTROL, (int) data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_SPEED]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL,
                        data[HvacServiceConstants.ClimateBcmDataPosition.REAR_BLOWER_SPEED]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledgement timer eceived for HVAC rear mode");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_SPEED_ACK_TIMER_RECEIVED);
        }
    }

    /**
     * @breif Method to acknowledge that the initial status update is done, before updating method will populate teh
     *        data changes to every changes.
     *        then add property field as updating is completed.
     */
    private void updatingInitialCallCompleted() {
        try {
            final HashMap<Integer, Boolean> mList = FeatureSetServiceManager.getInstance()
                    .getHvacSubfunctionMap();
            for (Map.Entry<Integer, Boolean> entry : mList.entrySet()) {
                boolean isAvailable = entry.getValue();
                int featureId = entry.getKey();
                int status = mHvacCache.get(featureId);
                log(Log.INFO, HvacServiceConstants.TAG, "updatingInitialCallCompleted details :"
                        + isAvailable + " " + featureId + " " + status);
                mLoggerInstance.info(HvacServiceLogId.UPDATING_INITIAL_CALL_DETAILS,
                        " isAvailable: " + isAvailable + "featureId: " + featureId + "status: " + status);
                if (isAvailable) {
                    log(Log.INFO, HvacServiceConstants.TAG, "updating :" + featureId);
                    handleAcknowledgeNotify(featureId, status);
                }
            }
        } catch (NullPointerException e) {
            log(Log.INFO, HvacServiceConstants.TAG, "updatingInitialCallCompleted Null exception");
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }

        log(Log.INFO, HvacServiceConstants.TAG, " Intial updatingInitialCallCompleted");
        mLoggerInstance.info(HvacServiceLogId.UPDATING_INITIAL_CALL_COMPLETED);
        ClimateCallProperty.getUpdater().updateInitialCall(false);
        mHvacAvailabilityComplete = HvacServiceInterfaceConstants.HVAC_AVAILABILITY_COMPLETE;
        for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyHvacAvailabilityComplete(mHvacAvailabilityComplete);
        }
        //Notify initialisation complete to HMI
        ComfortSeatServiceManager.getInstance().updateInitialListToHmi();
    }

    /**
     * @brief Method to the notify Sync status notification.
     * @param syncZone : sync zone.
     * @param pressStatus : value of the pressed state.
     */
    public void setSyncPressStatus(int syncZone, int pressStatus, boolean isTimeOut) {
        entryLog();
        TraceLog.log(HvacServiceConstants.TAG,
                "setSyncPressStatus" + syncZone + " pressstatus" + pressStatus);
        if (syncZone == HvacServiceInterfaceConstants.FeatureKind.SYNC) {
            if (mUtil.isPNetArchitecture()) {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setSyncPressStatus" + syncZone + " pressstatus" + pressStatus);
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setSync((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, syncZone);
                } else {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, syncZone, isTimeOut);
                }

            } else {
                TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                telematicsClimateReq.setSync((byte) pressStatus);
                mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTelematicsClimateRequest, syncZone);
                } else {
                    handleNotPressedRequest(mTelematicsClimateRequest, syncZone, isTimeOut);
                }
            }
        } else {
            if (mUtil.isPNetArchitecture()) {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setSyncPressStatus" + syncZone + " pressstatus" + pressStatus);
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setRearSyncReq((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, syncZone);
                } else {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, syncZone, isTimeOut);
                }
            } else {
                TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();
                telematicsRadioB7Req.setRearSync((byte) pressStatus);
                mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTelematicsRadioB7SettingRequest, syncZone);
                } else {
                    handleNotPressedRequest(mTelematicsRadioB7SettingRequest, syncZone, isTimeOut);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set the rear lock status.
     * @param rearLock : rear lock id.
     * @param pressStatus : value of the pressed state.
     */
    public void setRearLockStatus(int rearLock, int pressStatus, boolean isTimeOut) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(HvacServiceConstants.TAG,
                    "setRearLockStatus" + rearLock + " pressstatus" + pressStatus);
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            tgwHvacCtrlReq.setRearLock((byte) pressStatus);
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTgwHvacCtrlRequest, rearLock);
            } else {
                handleNotPressedRequest(mTgwHvacCtrlRequest, rearLock, isTimeOut);
            }
        } else {
            TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();
            telematicsRadioB7Req.setRearLock((byte) pressStatus);
            mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                handlePressedRequest(mTelematicsRadioB7SettingRequest, rearLock);
            } else {
                handleNotPressedRequest(mTelematicsRadioB7SettingRequest, rearLock, isTimeOut);
            }
        }
        exitLog();
    }

    /**
     * @brief This interface is used to set HVAC Power status.
     * @param  hvacPowerZone : HVAC Power Zone.
     * @param pressStatus : Value of the pressed
     */
    public void setHvacPowerPressStatus(int hvacPowerZone, int pressStatus, boolean isTimeOut) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER) {
                TraceLog.log(HvacServiceConstants.TAG,
                        "setHvacPowerPressStatus" + hvacPowerZone + " pressstatus" + pressStatus);
                TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                tgwHvacCtrlReq.setHvacPower((byte) pressStatus);
                mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    handlePressedRequest(mTgwHvacCtrlRequest, hvacPowerZone);
                } else {
                    handleNotPressedRequest(mTgwHvacCtrlRequest, hvacPowerZone, isTimeOut);
                }
            } else {
                if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER) {
                    TraceLog.log(HvacServiceConstants.TAG,
                            "setRearHvacPowerPressStatus" + hvacPowerZone + " pressstatus" + pressStatus);
                    TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
                    tgwHvacCtrlReq.setRearPower((byte) pressStatus);
                    mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
                    if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        handlePressedRequest(mTgwHvacCtrlRequest, hvacPowerZone);
                    } else {
                        handleNotPressedRequest(mTgwHvacCtrlRequest, hvacPowerZone, isTimeOut);
                    }
                }
            }
        } else {
            switch (hvacPowerZone) {
                case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                    TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                    telematicsClimateReq.setHvacPower((byte) pressStatus);
                    mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                    if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        handlePressedRequest(mTelematicsClimateRequest, hvacPowerZone);
                    } else {
                        handleNotPressedRequest(mTelematicsClimateRequest, hvacPowerZone, isTimeOut);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                    TelematicsRadioB7Req telematicsRadioB7Req = new TelematicsRadioB7Req();
                    telematicsRadioB7Req.setRearHvacSwRq((byte) pressStatus);
                    mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsRadioB7Req);
                    if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                        handlePressedRequest(mTelematicsRadioB7SettingRequest, hvacPowerZone);
                    } else {
                        handleNotPressedRequest(mTelematicsRadioB7SettingRequest, hvacPowerZone, isTimeOut);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                    if (mRearBlowerModeStatus != HvacServiceInterfaceConstants.ModeStatus.PANEL
                            && mRearBlowerModeStatus != HvacServiceInterfaceConstants.ModeStatus.BILVI) {
                        for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                            mCallbacks.get(index).notifyRearComfortPopup();
                        }
                    } else {
                        TelematicsRadioB7Req telematicsAltRadioB7Req = new TelematicsRadioB7Req();
                        telematicsAltRadioB7Req.setRearHvacSwRq((byte) pressStatus);
                        mTelematicsRadioB7SettingRequest.assignRadioB7RequestData(telematicsAltRadioB7Req);
                        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                            handlePressedRequest(mTelematicsRadioB7SettingRequest, hvacPowerZone);
                        } else {
                            handleNotPressedRequest(mTelematicsRadioB7SettingRequest, hvacPowerZone, isTimeOut);
                        }
                    }
                    break;
                default:
                    break;
            }
        }
        exitLog();
    }

    /**
     * @brief Method to handle notify status on Acknowledge timer finished.
     */
    private synchronized void handleTimeoutAcknowledgeNotify(int featureId) {
        entryLog();
        try {
            int status = mHvacCache.get(featureId);
            updateTimeOutAcknowledgeNotify(featureId, status);
        } catch (NullPointerException e) {
            log(Log.INFO, HvacServiceConstants.TAG, "notify for loop error Feature id: " + featureId);
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief Method to handle notify status on Acknowledge timer finished.
     */
    private void handleAcknowledgeNotify(int featureId, int status) {
        entryLog();
        try {
            //Canceling the ack timer
            cancelAckTimer(featureId);

            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_ACKNOWLEDGE_NOTIFY,
                    new Integer[]{featureId, status});
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "handleAcknowledgeNotify" + featureId);
            switch (featureId) {
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyBlowerFanSpeed(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyRearHvacAutoStat(status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                    TemperatureValue temperatureValue = new TemperatureValue();
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        if (mUtil.isPNetArchitecture()) {
                            temperatureValue = mHvacUtil.getIndicationValueOfCpuComPnet((byte) status);
                        } else {
                            temperatureValue = mHvacUtil.getIndicationValueOfCpuCom((byte) status);
                        }
                        temperatureValue.setValidTemp(ClimatePopupUtil.getInstance().isValidTemp(featureId));
                        TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                                "Feature_Rear_Zone_Temp" + featureId + "TempValue" + temperatureValue);
                        mCallbacks.get(index).notifyTemperature(featureId, temperatureValue);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyTempUnit(mTempUnit);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyAirCondStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyAutoTempContStatus(featureId, status, true);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyDefrostStatus(featureId, status, true);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyDefrostStatus(HvacServiceInterfaceConstants
                                .FeatureKind.FRONT_DEFROST, status, true);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyRecirculationStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyHvacPowerStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifySyncStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyTriModeStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyAirflowModeStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyRearModeStatus(featureId, status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyRearLockStatus(status);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREMENT:
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyRearBlowerIncrementDecrement(featureId, status,
                                mRearBlowerModeStatus, mRearBlowerLockStatus);
                    }
                    break;
                default:
                    break;
            }
        } catch (NullPointerException e) {
            log(Log.INFO, HvacServiceConstants.TAG, "notify after Error timer with Feature id: "
                    + featureId + " Status :" + status);
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief Method to handle notify status on Acknowledge timer finished.
     */
    private synchronized void updateTimeOutAcknowledgeNotify(int featureId, int status) {
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_ACKNOWLEDGE_TIMER_NOTIFY,
                new Integer[]{featureId, status});
        switch (featureId) {
            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyAirCondStatus(featureId, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyAutoTempContStatus(featureId, status, true);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
            case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyDefrostStatus(featureId, status, true);
                }
                if (FeatureSetServiceManager.getInstance()
                        .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE)) {
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyAirflowModeStatus(HvacServiceInterfaceConstants
                                        .FeatureKind.TRI_MODE,
                                mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE));
                    }
                } else {
                    for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyAirflowModeStatus(HvacServiceInterfaceConstants
                                        .FeatureKind.AIR_FLOW_MODE,
                                mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE));
                    }
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyDefrostStatus(HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_DEFROST, status, true);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyRecirculationStatus(featureId, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyHvacPowerStatus(featureId, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifySyncStatus(featureId, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyTriModeStatus(HvacServiceInterfaceConstants
                            .FeatureKind.TRI_MODE, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyAirflowModeStatus(HvacServiceInterfaceConstants
                            .FeatureKind.AIR_FLOW_MODE, status);
                }
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyDefrostStatus(HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_DEFROST, mHvacCache
                            .get(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST), true);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyRearModeStatus(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_MODE, status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyRearLockStatus(status);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREMENT:
                for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyRearBlowerIncrementDecrement(featureId, status,
                            mRearBlowerModeStatus, mRearBlowerLockStatus);
                }
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method to cancel the timer.
     * @param tag Timer tag
     */
    private void cancelAckTimer(int tag) {
        mResponseTimerManger.cancel(tag);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "cancelAckTimer ");
    }

    /**
     * @brief Method to send temperature request.
     */
    private void sendTempRequest() {
        entryLog();
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "sendTempRequest");
        if (mUtil.isPNetArchitecture()) {
            entryLog();
            TgwHvacCtrlReq tgwHvacCtrlReq = new TgwHvacCtrlReq();
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                    "TempButtonType " + mTempButtonType + "TempZone" + mTempZone);
            switch (mTempButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_INCREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_INC);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_INC);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_DECREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_DEC);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_DEC);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_JUMP);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        tgwHvacCtrlReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_JUMP);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    int tempUnit = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
                    int isAutomatic;
                    if (FeatureSetServiceManager.getInstance()
                            .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE)) {
                        isAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
                    } else {
                        isAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
                    }
                    tgwHvacCtrlReq.setJumpVal(mHvacUtil
                            .getTemperatureValueToSendCpuComRequest(isAutomatic, tempUnit, mTempValue));
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_INCREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE) {
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatusPnet.INC_RR_TEMP);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_DECREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE) {
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatusPnet.DEC_RR_TEMP);
                        tgwHvacCtrlReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE) {
                        tgwHvacCtrlReq.setRearFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatusPnet.RR_TEMP_JUMP);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    int reartempUnit = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
                    int isrearAutomatic;
                    if (FeatureSetServiceManager.getInstance()
                            .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE)) {
                        isrearAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
                    } else {
                        isrearAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
                    }
                    tgwHvacCtrlReq.setJumpVal(mHvacUtil
                            .getTemperatureValueToSendCpuComRequest(isrearAutomatic, reartempUnit, mTempValue));
                    break;

                default:
                    break;
            }
            mTgwHvacCtrlRequest.assignRequestData(tgwHvacCtrlReq);
            mVehicleCpuComManager.sendCommand(mTgwHvacCtrlRequest);
            exitLog();
        } else {
            TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
            switch (mTempButtonType) {
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_INCREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_INC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_INC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_DECREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_DEC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_DEC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_INCREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_DRV_INC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_PASS_INC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_DECREASE:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_DRV_DEC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_PASS_DEC);
                        telematicsClimateReq.setJumpVal((byte) 0);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT:
                    if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_DRV_TEMP_JUMP);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.FT_PSN_TEMP_JUMP);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_DRV_JUMP);
                    } else if (mTempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
                        telematicsClimateReq.setFuncReq((byte) HvacServiceInterfaceConstants
                                .TempBlowerPressStatus.RR_TEMP_PASS_JUMP);
                    } else {
                        log(Log.INFO, HvacServiceConstants.TAG, INVALID_ZONE);
                    }
                    int tempUnit = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
                    int isAutomatic;
                    if (FeatureSetServiceManager.getInstance()
                            .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE)) {
                        isAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
                    } else {
                        isAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
                    }
                    telematicsClimateReq.setJumpVal(mHvacUtil
                            .getTemperatureValueToSendCpuComRequest(isAutomatic, tempUnit, mTempValue));
                    break;
                default:
                    break;
            }
            mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
            mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);

            TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                    "setTemperature() called with: tempZone = [" + mTempZone + "], "
                            + "tempButtonType = [" + mTempButtonType + "],"
                            + " pressStatus = [" + mPressStatus + "],"
                            + " tempValue = [" + mTempValue.getCelsius() + "," + mTempValue.getFahrenheit() + "]");
        }
        exitLog();
    }

    /**
     * @brief Method to send not pressed request.
     */
    private synchronized void sendNotPressedRequest(int mLastRequestFeatureId) {
        entryLog();
        log(Log.WARN, HvacServiceConstants.TAG,
                "send not_pressed request, as we didn't receive not_pressed request with in 30sec");
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SEND_NOT_PRESSED_REQUEST, mLastRequestFeatureId);
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, " sendNotPressedRequest : mLastRequestFeatureId "
                + mLastRequestFeatureId);
        switch (mLastRequestFeatureId) {
            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                setAirCondPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                setAutoTempContPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                setDefrostPressStatus(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                setRecirculationPressStatus(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                setTriModePressStatus(mLastRequestTriModeBtnType,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                setAirflowModePressStatus(mLastRequestAirflowModeBtnType,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                setRearModePressStatus(mLastRequestRearModeBtnType,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                setRearLockStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, true);
                break;

            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief  This interface will notify the availability complete.
     */
    public void notifyHvacAvailabilityComplete() {
        entryLog();
        VehicleCpuComManager.getInstance().getHvacNotification();
        exitLog();
    }

    /**
     * @brief Method to notify the working status based on ignition and tlm status.
     */
    public void getWorkingCondition() {
        entryLog();
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "HVAC working status :"
                + " mWorkingModeStatus" + mWorkingModeStatus + " mTlmStatus" + mTlmStatus);
        for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyWorkingCondition(mWorkingModeStatus && mTlmStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to notify the last On Control power status
     */
    public int getLastHvacOnStatus() {
        entryLog();
        exitLog();
        return mLastHvacOnStatus;
    }

    /**
     * @brief Method to notify the last On Control power status
     */
    public int getRearComfortPopupFlag() {
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "getRearComfortPopupFlag " + mRearComfortPopupFlag);
        return mRearComfortPopupFlag;
    }

    /**
     * @brief Method to notify the last On Control power status
     */
    public void setRearComfortPopupFlag(int flag) {
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "setRearComfortPopupFlag " + flag);
        mRearComfortPopupFlag = flag;
    }

    /**
     * @brief Method to notify the working status based on ignition status.
     */
    private void getOperationMode() {
        entryLog();

        boolean mIsIgnitionOff = mVehicleOperationMode == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_OFF
                || mVehicleOperationMode == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_PRE_OFF;
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_OPERATION_MODE_STATUS,
                "Operation mode " + mVehicleOperationMode);
        TraceLog.log(Log.INFO, "HvacFormatter", "getOperationMode " + mVehicleOperationMode);
        for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyWorkingStatus(mIsIgnitionOff);
        }

        exitLog();
    }

    /**
     * @brief Method to notify the working status based on ignition status.
     */
    private void resetRearComfortPopupFlag() {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ComFortPopup Prev: " + mPreviousIgnitionStatus
                + " Current " + mVehicleOperationMode);
        if ((mPreviousIgnitionStatus == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_ON
                || mPreviousIgnitionStatus == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_PRE_START
                || mPreviousIgnitionStatus == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_START
                || mPreviousIgnitionStatus == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_CRANKING
                || mPreviousIgnitionStatus == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON)
                && (mVehicleOperationMode == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_PRE_OFF
                || mVehicleOperationMode == ComfortSeatServiceConstants.OperationModeStatus.IGNITION_OFF)) {
            mRearComfortPopupFlag = VehicleServiceConstants.POPUP_FLAG_OFF;
        }
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "resetRearComfortPopupFlag " + mRearComfortPopupFlag);

        mPreviousIgnitionStatus = mVehicleOperationMode;

        exitLog();
    }

    /**
     * @brief Method to notify the system state mode status.
     */
    private void getSystemStateModeStatus() {
        entryLog();

        boolean systemStateStatus;

        if ((mPreviousSystemState == HvacServiceConstants.SystemStateNewConstants.TIMED
                || mPreviousSystemState == HvacServiceConstants.SystemStateNewConstants.STANDBY)
                && (mSystemStateStatus == HvacServiceConstants.SystemStateNewConstants.FULL
                || mSystemStateStatus == HvacServiceConstants.SystemStateNewConstants.IDLE)) {
            systemStateStatus = true;
            mPreviousSystemState = mSystemStateStatus;
        } else if ((mPreviousSystemState == HvacServiceConstants.SystemStateNewConstants.FULL
                || mPreviousSystemState == HvacServiceConstants.SystemStateNewConstants.IDLE)
                && (mSystemStateStatus == HvacServiceConstants.SystemStateNewConstants.TIMED
                || mSystemStateStatus == HvacServiceConstants.SystemStateNewConstants.STANDBY)) {
            systemStateStatus = true;
            mPreviousSystemState = mSystemStateStatus;
        } else {
            systemStateStatus = false;
            mPreviousSystemState = mSystemStateStatus;
        }

        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SYSTEM_STATE_STATUS,
                "System State mode " + mSystemStateStatus);
        TraceLog.log(Log.INFO, "HvacFormatter", "getSystemStateModeStatus " + mSystemStateStatus);
        for (int index = HvacServiceInterfaceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifySystemStateStatus(systemStateStatus);
        }

        exitLog();
    }

    /**
     * @brief Method to notify the R_Hvac_Ics_Stat status notification.
     * @param data :Received from CpuComService
     */
    private void setRHvacIcsStatCommand(byte[] data) {
        TraceLog.entryLog();
        if (data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                != mRHvacIcsStatResponseStructure.getRearHvacCtrlStat()) {

            mRHvacIcsStatResponseStructure.setRearHvacCtrlStat(data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                    (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]);

            mRHvacIcsStatResponseStructure.setRearAuto(data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]);

            if ((int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                    || (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                    || (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                    == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.IndicationStatus.ON);
            } else {
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                        HvacServiceInterfaceConstants.IndicationStatus.OFF);
            }

            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                            (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]);
                if ((int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                        == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                        || (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                                == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                        || (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT]
                                == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.IndicationStatus.ON);

                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge timer received for HVAC Rear control OFF");
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.IndicationStatus.OFF);
                }
            }

            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge timer received for HVAC Rear control");
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_CTRL_ACK_TIMER_RECEIVED);
        }

        if (data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP]
                != mRHvacIcsStatResponseStructure.getFanSpeed()) {
            mRHvacIcsStatResponseStructure.setFanSpeed(data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                    .REAR_BLOWER_CONTROL, (int) data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL,
                        (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP]);
            }

            if (data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP]
                    == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                mRHvacIcsStatResponseStructure.setRearAuto((byte) HvacServiceInterfaceConstants
                        .AutoTempStatus.ON);
                mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind
                        .REAR_AUTO_TEMPERATURE, HvacServiceInterfaceConstants.AutoTempStatus.ON);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                            HvacServiceInterfaceConstants.AutoTempStatus.ON);
                }
                log(Log.INFO, HvacServiceConstants.TAG,
                        "Acknowledgement received for HVAC Auto Rear Blower");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_CTRL_ACK_TIMER_RECEIVED);
            }

        }

        if (data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_LKOUT]
                != mRHvacIcsStatResponseStructure.getRearLock()) {
            mRHvacIcsStatResponseStructure.setRearLock(data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_LKOUT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                    (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_LKOUT]);
            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                        (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_LKOUT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge received for Rear lock");
        }

        if (data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_MD_STAT]
                != mRHvacIcsStatResponseStructure.getRearMode()) {
            mRHvacIcsStatResponseStructure.setRearMode(data[HvacServiceConstants
                    .RHvacIcsStatDataPosition.REAR_HVAC_MD_STAT]);
            mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
                    (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_MD_STAT]);

            if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
                        (int) data[HvacServiceConstants.RHvacIcsStatDataPosition.REAR_HVAC_MD_STAT]);
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Acknowledge received for Rear mode");
        }

        if (ClimatePopupUtil.getInstance().getRearTempStateType()
                == HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC) {
            if (data[RHvacIcsStatDataPosition.REAR_ATC_TEMP] != mRHvacIcsStatResponseStructure.getRearAtcTemp()) {
                int temp;
                int valid;
                if (data[RHvacIcsStatDataPosition.REAR_ATC_TEMP]
                        != HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA
                        && data[RHvacIcsStatDataPosition.REAR_ATC_TEMP] != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    temp = (int) data[RHvacIcsStatDataPosition.REAR_ATC_TEMP];
                    valid = HvacServiceInterfaceConstants.VALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidRearLeftTemp(valid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, temp);
                    saveTemperatureValueToPreference();
                    log(Log.WARN, HvacServiceConstants.TAG, "Acknowledge received for Rear atc temp");
                } else {
                    temp = getValueFromSharedPreference(HvacServiceConstants.REAR_LEFT);
                    valid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidRearLeftTemp(valid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceConstants
                            .INITIAL_VALUE);
                }

                mRHvacIcsStatResponseStructure.setRearAtcTemp(data[RHvacIcsStatDataPosition.REAR_ATC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, temp);
                }

                log(Log.WARN, HvacServiceConstants.TAG, "rear temp" + temp);
                log(Log.WARN, HvacServiceConstants.TAG, "valid" + valid);
            }

        } else {

            if (data[RHvacIcsStatDataPosition.REAR_MTC_TEMP] != mRHvacIcsStatResponseStructure.getRearMtcTemp()) {
                int temp;
                int valid;
                if (data[RHvacIcsStatDataPosition.REAR_MTC_TEMP] != HvacCpuComServiceConstants
                        .TemperatureCpuComResponseDataPnet.SNA && data[RHvacIcsStatDataPosition.REAR_MTC_TEMP]
                        != HvacServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    valid = HvacServiceInterfaceConstants.VALID_VALUE;
                    temp = (int) data[RHvacIcsStatDataPosition.REAR_MTC_TEMP];
                    ClimatePopupUtil.getInstance().setValidRearLeftTemp(valid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, temp);
                    saveTemperatureValueToPreference();
                    log(Log.WARN, HvacServiceConstants.TAG, "Acknowledge received for Rear temp");
                } else {
                    temp = getValueFromSharedPreference(HvacServiceConstants.REAR_LEFT);
                    valid = HvacServiceInterfaceConstants.INVALID_VALUE;
                    ClimatePopupUtil.getInstance().setValidRearLeftTemp(valid);
                    mHvacCache.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, HvacServiceConstants
                            .INITIAL_VALUE);
                }
                mRHvacIcsStatResponseStructure.setRearMtcTemp(data[RHvacIcsStatDataPosition.REAR_MTC_TEMP]);
                if (!ClimateCallProperty.getInstance().ismIsInitialCall()) {
                    handleAcknowledgeNotify(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE, temp);
                }

                log(Log.WARN, HvacServiceConstants.TAG, "rear MTC" + temp);
                log(Log.WARN, HvacServiceConstants.TAG, "valid" + valid);
            }
        }

        /*
         * Checking weather it is from initial call or not.*/
        if (ClimateCallProperty.getInstance().ismIsInitialCall()) {
            updatingInitialCallCompleted();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the last Hvac Power status.
     */
    public int getPreviousPowerStatus() {
        return mLastPowerStatus;
    }

    /**
     * @brief Method to get the last mode status.
     */
    public int getAltRearModeStatus() {
        return mRearBlowerModeStatus;
    }

    /**
     * @brief Method to save the value to sharedpreference .
     */
    private void saveTemperatureValueToPreference() {
        if (null != mSharedPreferences) {
            SharedPreferences.Editor prefEditor = mSharedPreferences.edit();
            int drvTemp = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
            int psgTemp = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
            int reaLeft = HvacServiceConstants.INITIAL_VALUE;
            int rearRight = HvacServiceConstants.INITIAL_VALUE;
            if (ClimatePopupUtil.getInstance().getValidDrvTemp() == HvacServiceInterfaceConstants.VALID_VALUE) {
                prefEditor.putInt(HvacServiceConstants.DRV_TEMP, drvTemp);
                mLoggerInstance.info(HvacServiceLogId.PREF_DRV_TEMP, "driver temp :" + drvTemp);
            }
            if (ClimatePopupUtil.getInstance().getValidPsgTemp() == HvacServiceInterfaceConstants.VALID_VALUE) {
                prefEditor.putInt(HvacServiceConstants.PSG_TEMP, psgTemp);
                mLoggerInstance.info(HvacServiceLogId.PREF_PSG_TEMP, "psgTemp:" + psgTemp);
            }

            if (ClimatePopupUtil.getInstance().getValidRearLeftTemp()
                    == HvacServiceInterfaceConstants.VALID_VALUE) {

                if (mUtil.isPNetArchitecture()) {
                    reaLeft = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE);
                } else {
                    reaLeft = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL);
                }
                prefEditor.putInt(HvacServiceConstants.REAR_LEFT, reaLeft);
                mLoggerInstance.info(HvacServiceLogId.PREF_REAR_LEFT_TEMP, "rearLeft:" + reaLeft);
            }

            if (ClimatePopupUtil.getInstance().getValidRearRightTemp()
                    == HvacServiceInterfaceConstants.VALID_VALUE) {
                rearRight = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL);
                prefEditor.putInt(HvacServiceConstants.REAR_RIGHT, rearRight);
                mLoggerInstance.info(HvacServiceLogId.PREF_REAR_RIGHT_TEMP, "rearReft:" + rearRight);
            }
            log(Log.WARN, HvacServiceConstants.TAG, "driver temp :" + drvTemp + "psgTemp:" + psgTemp
                    + "rearLeft:" + reaLeft + "rearRight" + rearRight);
            prefEditor.apply();
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "ComfortPref obj is null");
        }
    }

    /**
     * @brief Method to get the value to sharedpreference .
     * @param key   : key used to store the value
     */
    public int getValueFromSharedPreference(String key) {
        int value = HvacServiceConstants.INITIAL_VALUE;
        if (null != mSharedPreferences) {
            value = mSharedPreferences.getInt(key, VehicleServiceConstants.INITIAL_VALUE);
        }
        mLoggerInstance.info(HvacServiceLogId.GET_PREF_KEY, key);
        mLoggerInstance.info(HvacServiceLogId.GET_PREF_VALUE, value);
        return value;
    }
}
