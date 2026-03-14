/**
 * @file ComfortSeatFormatter.java
 * @brief This class handles all the functionality related to Comfort seat features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.EngRunStat;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.EngineSts;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.EssEngSt;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.EssEngStat;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.HybridType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.OperationModeStatus;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.StatusCswmDataPosition;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.IDdServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.IPopupControlListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.TelematicsClimateReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.TelematicsClimateSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSetting3Req;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting3Request;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.ComfortSeatFeatureId;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief ComfortSeatFormatter provides all functionality related to Comfort seat Service.
 */
public class ComfortSeatFormatter implements IComfortSeatsFormatter {

    /**
     * Constant for Message Vehicle model not match
     */
    private static final String VEHICLE_MODEL_NOT_MATCH = "Vehicle model not matched.";

    /**
     * Member variable holds judgement type
     */
    int mDistractionJudgementType;

    /**
     * Member variable holds distraction value
     */
    int mDistractionValue;

    /**
     * Member variable to hold the status of comfort seat feature working or not.
     */
    private boolean mFeatureWorkingStatus;

    /**
     * Member variable to hold the last status of comfort seat feature working or not.
     */
    private boolean mLastFeatureWorkingStatus;

    /**
     * Member variable to hold the last status of shortcut working condition .
     */
    private boolean mIsNotified;

    /**
     * Member variable to hold the last status of distraction status
     */
    private boolean mLastDistractionStatus;

    /**
     * Member variable to hold the status of shortcutscreen display
     */
    private boolean mShortcutScreenVisible;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance of vehicle model.
     */
    private int mVehicleModel;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Member variable holds list of mapping data
     * between property name and corresponding property
     * value of Comfort seat Features.
     */
    private final ComfortSeatCache mSeatCache = ComfortSeatCache.getInstance();

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mWorkingModeStatus = ComfortSeatServiceConstants.INDEX_ZERO;

    /**
     * Member variable to store the instance of Power mode status.
     */
    private int mPowerModeStatus;

    /**
     * Member variable to store the instance of EngineSts.
     */
    private int mEngineSts;

    /**
     * Member variable to store the instance of Ess_eng_St.
     */
    private int mEssEngSt;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private PopupControlManager mPopupControlManager;

    /**
     * Member variable to store the instance of Sp_St_Prsnt
     */
    private int mSpStPrsnt;

    /**
     * Member variable to store the instance of EngRun_Stat.
     */
    private int mEngRunStat;

    /**
     * Member variable to store the instance of ESS_ENG_ST.
     */
    private int mEssEngStat;

    /**
     * Member variable to store the value of Front left heated Seat.
     */
    private int mFrontLeftHeatedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to store the value of Front right heated Seat.
     */
    private int mFrontRightHeatedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to store the value of Front left vented Seat.
     */
    private int mFrontLeftVentedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to store the value of Front right vented Seat.
     */
    private int mFrontRightVentedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to store the value of HSW.
     */
    private int mHeatedSteeringWheelReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to store instance of HvacFormatter.
     */
    private DdControlManager mDdControlManager;


    /**
     * Member variable to store the instance of list of Comfort seat data change notify.
     */
    private final ArrayList<IComfortSeatDataChangeNotify> mCallbacks = new
        ArrayList<>();

    /**
     * Member variable to hold the instance of status CSWM response structure.
     */
    private StatusCswmResponseStructure mStatusCswmResponseStructure;

    /**
     * Member variable to hold the instance of status CSWM_A1 response structure.
     */
    private Cswma1StatusResponseStructure mCswma1StatusResponseStructure;

    /**
     * Member variable to hold the instance of TelematicsClimateSettingRequest.
     */
    private TelematicsClimateSettingRequest mTelematicsClimateRequest;

    /**
     * Member variable to hold the instance of Tgwa1StatusSettingRequest.
     */
    private Tgwa1StatusSettingRequest mTgwa1StatusSettingRequest;

    /**
     * Member variable to hold the instance of TelematicsVehicleSetting3Request.
     */
    private TelematicsVehicleSetting3Request mTelematicVehicleSetting3Request;


    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of PersonalAccountSettingsManager.
     */
    private PersonalAccountSettingsManager mPersonalAccountSettingsManager;

    /**
     * variable to save popup receipt id
     */
    private int mReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
        .getProprtyValue();

    /**
     * Member variable to hold the instance of seat heat left timer.
     */
    private Timer mSeatHeatLeftTimer = new Timer(ComfortSeatServiceConstants.COMFORT_SEAT_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatLeftTimer stop called");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_ACK_TIMER_STOPPED);
            mSeatHeatLeftTimer.stop();
            handleAcknowledgeTimerNotify(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT));
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of seat heat right timer.
     */
    private Timer mSeatHeatRightTimer = new Timer(ComfortSeatServiceConstants.COMFORT_SEAT_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatRightTimer stop called");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_ACK_TIMER_STOPPED);
            mSeatHeatRightTimer.stop();
            handleAcknowledgeTimerNotify(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT));
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of seat vent left timer.
     */
    private Timer mSeatVentLeftTimer = new Timer(ComfortSeatServiceConstants.COMFORT_SEAT_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatVentLeftTimer stop called");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_ACK_TIMER_STOPPED);
            mSeatVentLeftTimer.stop();
            handleAcknowledgeTimerNotify(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of seat vent Right timer.
     */
    private Timer mSeatVentRightTimer = new Timer(ComfortSeatServiceConstants.COMFORT_SEAT_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatVentRightTimer stop called");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_ACK_TIMER_STOPPED);
            mSeatVentRightTimer.stop();
            handleAcknowledgeTimerNotify(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of steering wheel timer.
     */
    private Timer mSteeringTimer = new Timer(ComfortSeatServiceConstants.COMFORT_SEAT_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSteeringTimer stop called");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_ACK_TIMER_STOPPED);
            mSteeringTimer.stop();
            handleAcknowledgeTimerNotify(ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL));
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
            if (kind == ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.WORKING_CONDITION) {
                if (mWorkingModeStatus != value) {
                    mWorkingModeStatus = value;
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
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.STATUS_CSWM_A1_NOTIFICATION:
                    handleReceivedStatusFromCpuComManager(value);
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.STATUS_CSWM_NOTIFICATION:
                    handleReceivedStatusFromCpuCom(value);
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.BH_BCM2_NOTIFICATION:
                    if (value.length > ComfortSeatServiceConstants.COMMAND_IGNITION_STS
                        && value[ComfortSeatServiceConstants.COMMAND_IGNITION_STS]
                        != mPowerModeStatus) {
                        mPowerModeStatus = value[ComfortSeatServiceConstants.COMMAND_IGNITION_STS];
                        getWorkingCondition();
                    }
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.GW_C_I2_NOTIFICATION:
                    if (value.length > ComfortSeatServiceConstants.SP_ST_PRSNT_POSITION) {
                        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "GW_C_I2_Case"
                            + kind + " value " + value);
                        mSpStPrsnt = value[ComfortSeatServiceConstants.SP_ST_PRSNT_POSITION];
                        getWorkingCondition();
                    }
                    break;

                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.STATUS_CCAN3_NOTFICATION:
                    if (value.length > ComfortSeatServiceConstants.ESS_ENG_STAT_POSITION) {
                        mEngineSts = value[ComfortSeatServiceConstants.ENGINE_STS_POSITION];
                        mEssEngSt = value[ComfortSeatServiceConstants.ESS_ENG_STAT_POSITION];
                        getWorkingCondition();
                    }
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.GW_C_I_10_NOTIFICATION:
                    if (value.length > ComfortSeatServiceConstants.ENG_RUN_STAT_POSITION) {
                        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "GW_C_I_10_Case"
                            + kind + " value " + value);
                        mEngRunStat = value[ComfortSeatServiceConstants.ENG_RUN_STAT_POSITION];
                        getWorkingCondition();

                    }
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.GW_C_I7_NOTIFICATION:
                    if (value.length > ComfortSeatServiceConstants.ESS_ENG_ST_POSITION) {
                        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "GW_C_I7__Case"
                            + kind + " value " + value);
                        mEssEngStat = value[ComfortSeatServiceConstants.ESS_ENG_ST_POSITION];
                        getWorkingCondition();
                    }
                    break;
                case ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.HYBRID_POWER_TRAIN1_NOTIFICATION:
                    if (value.length > ComfortSeatServiceConstants.PROPULSION_SYSTEM_ACTIVE_POSITION) {
                        getWorkingCondition();
                    }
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
            if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_HEATED_SEAT_LEVELS
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_HEATED_STEERING_LEVELS
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL
                || configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE) {
                mSeatCache.put(configConstant, value);
                if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL) {
                    mVehicleModel = value;
                    log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "Vehicle Model " + mVehicleModel);
                    ScreenConfig.getInstance().setVehicleModel(value);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Config is not related to vehicle model.");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_CONFIG_NOT_RELATED_TO_VEHICLE_MODEL, configConstant);
                }
            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "Config not matched to Comfort seat.");
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_CONFIG_NOT_MATCHED_TO_COMFORT_SEAT, configConstant);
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

        // One more notify will come with parameters as string, string. On External temperature
        // patch merged , we will getting vehicle model and set to global variable mVehicleModel.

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
            mVehicleCpuComManager.getComfortSeatNotification();
            mVehiclePwrManager.notifyStartComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mVehicleCpuComManager.getComfortSeatNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mVehicleCpuComManager.getComfortSeatNotification();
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
            exitLog();
        }
    };

    /**
     * Member variable to store instance of DDService Listener.
     */
    private IDdServiceListener mDdServiceListener = new IDdServiceListener() {
        @Override
        public void onJudgementValueReceived(int judgementType, int value) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "onJudgementValueReceived:"
                + judgementType + ":" + value + ":" + mShortcutScreenVisible);
            mDistractionJudgementType = judgementType;
            mDistractionValue = value;
            if (judgementType == ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                || judgementType ==  ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) {
                    TraceLog.log(Log.WARN, "ComfortSeatFormatter:", "value : " + value);
                if (mShortcutScreenVisible && value
                        == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                        showDriverDistractionPopup();
                } else {
                    mPopupControlManager.cancel(mReceiptNumber, true);
                }

                if (value == ComfortSeatInterfaceConstants.JudgmentState.RESTRICTED) {
                    notifyShortcutWorkingCondition(mFeatureWorkingStatus,
                            VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE);
                } else {
                    notifyShortcutWorkingCondition(mFeatureWorkingStatus,
                            VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE);
                }
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants
                        .COMFORT_SEAT_TAG, "onJudgementValueReceived mFeatureWorkingStatus : "
                        + mFeatureWorkingStatus);
            } else {
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "IDdServiceListener NOT EXPECTED VALUE : " + judgementType);
            }
        }
    };

    /**
     * Member variable to hold the instance of IPopupControlListener.
     */
    private IPopupControlListener mPopupControlListener = new IPopupControlListener() {
        /**
         * @brief Interface to notify on popup state change.
         * @param displayStatus : Display status
         * @param extInfo : Exit Information
         * @param receiptNumber : Receipt Number.
         */
        @Override
        public void onPopupStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            entryLog();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "onPopupStateChanged displayStatus:" + displayStatus + ":" + receiptNumber + ":" + mReceiptNumber);
            if (displayStatus == ComfortSeatServiceConstants.DISPLAY_STATUS_DISPOSE
                    && receiptNumber == mReceiptNumber) {
                mReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
            } else {
                //do nothing
            }
            exitLog();
        }

    };

    /**
     * @brief ComfortSeatFormatter default constructor
     */
    ComfortSeatFormatter() {
        entryLog();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mStatusCswmResponseStructure = new StatusCswmResponseStructure();
        mCswma1StatusResponseStructure = new Cswma1StatusResponseStructure();
        mTelematicsClimateRequest = new TelematicsClimateSettingRequest();
        mTgwa1StatusSettingRequest = new Tgwa1StatusSettingRequest();
        mTelematicVehicleSetting3Request = new TelematicsVehicleSetting3Request();
        mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
        mDdControlManager = DdControlManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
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
        subscribePopupControlListener();
        subscribeVehicleCfgListener();
        subscribeDdListener();
        mPersonalAccountSettingsManager.addComfortSeatsPersonalAccountListener(this);
        exitLog();
    }

    /**
     * @brief Method to subscribe the listener of IComfortSeatDataChangeNotify.
     * @param listener : Instance of IComfortSeatDataChangeNotify.
     */
    public void subscribeComfortSeatDataChangeListener(IComfortSeatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Invalid ComfortSeatServiceListener");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_INVALID_COMFORT_SEAT_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe the listener of IComfortSeatDataChangeNotify.
     * @param listener : Instance of IComfortSeatDataChangeNotify.
     */
    public void unsubscribeComfortSeatDataChangeListener(IComfortSeatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Invalid ComfortSeatServiceListener");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_INVALID_COMFORT_SEAT_LISTENER);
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
        mPopupControlManager.subscribePopupControlListener(mPopupControlListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for Dd manager notification.
     */
    @Override
    public void subscribeDdListener() {
        entryLog();
        mDdControlManager.subscribeDdListener(mDdServiceListener);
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
     * @brief Interface to subscribe for VehicleCfgManager notification.
     */
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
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
     * to get driver distraction status
     * @return true if distraction is active
     */
    public boolean getDriverDistractionStatus() {
        boolean distractionAvailable = false;
        ERestrictionState state;
        int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {
            state = mDdControlManager.getJudgementState(EJudgmentType.Type1);
        } else {
            state = mDdControlManager.getJudgementState(EJudgmentType.Type4);
        }
        if (state == ERestrictionState.RESTRICTED) {
            showDriverDistractionPopup();
            distractionAvailable = true;
        } else {
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.cancel(mReceiptNumber, true);
            }
        }
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "getDriverDistractionStatus:" + distractionAvailable);
        return distractionAvailable;
    }

    /**
     * @brief Method to set current screen
     */
    public void setShortcutScreenVisible(boolean screenVisible) {
        mShortcutScreenVisible = screenVisible;
    }


    /**
     * function for showing distraction popup
     */
    private void showDriverDistractionPopup() {
        AudioManager audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);

        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

        views.setCharSequence(R.id.text_view_title,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext,
                VehicleServiceConstants.BLANK_STRING));
        views.setCharSequence(R.id.text_view_message,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant.POPUP_CONTENT_COM));
        String buttonOk = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.BUTTON_OK);
        views.setCharSequence(R.id.button_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

        final Intent onClickIntent = mPopupControlManager.createIntent();
        onClickIntent.setClass(mContext, PopupReceiver.class);
        onClickIntent.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

        final Intent onClickIntent2 = mPopupControlManager.createIntent();
        onClickIntent2.setClass(mContext, PopupReceiver.class);
        onClickIntent2.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
            PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(ComfortSeatServiceConstants.DRIVER_DISTRACTION_POPUP_TIMEOUT)
                .setContent(views)
                .setCanceledOnTouchOutside(true)
                .setUserOperation(true)
                .setOperationEnabled(true);

        int[] ids = {R.id.button_one, R.id.image_view_icon_close};
        reqInfo.setOperationEnabledParts(ids);
        mReceiptNumber = mPopupControlManager.show(VehicleServiceConstants.PopUpId
            .DRIVER_DISTRACTION_COMFORT_POPUP, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);
        notifyDriverDistractionStatus();
        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(onClickIntent);
        intentList.add(onClickIntent2);
        if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
        }

    }

    /**
     * @brief Method to handle the pressed and not presses type of signal.
     * @param seatZone Current seat status zone.
     * @param status   Pressed 01 or Not presses 00 signal
     */
    public void setHeatedPressedNotPressed(int seatZone, int status) {
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedPressedNotPressed" + status);
        if (mUtil.isPNetArchitecture()) {
            Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();
            if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedPressedNotPressed" + seatZone);
                tgwa1StatusReq.setHeatedSeatFl((byte) status);
            } else {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedPressedNotPressed" + seatZone);
                tgwa1StatusReq.setHeatedSeatFr((byte) status);
            }
            mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
            mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);

            if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                if (mSeatHeatLeftTimer.isRunning()) {
                    mSeatHeatLeftTimer.stop();
                }
                mSeatHeatLeftTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatLeftTimer START");
            } else {
                if (mSeatHeatRightTimer.isRunning()) {
                    mSeatHeatRightTimer.stop();
                }
                mSeatHeatRightTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatRightTimer START");
            }
        } else {
            if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.BEV) {
                TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    telematicsClimateReq.setHeatedSeatFl((byte) status);
                } else {
                    telematicsClimateReq.setHeatedSeatFr((byte) status);
                }
                mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
            }
            if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                mSeatHeatLeftTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatLeftTimer START");
            } else {
                mSeatHeatRightTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatRightTimer START");
            }
        }

    }

    /**
     * @brief Method to handle the pressed and not pressed type of signal.
     * @param seatZone Current seat status zone.
     * @param status   Pressed 01 or Not presses 00 signal
     */
    public void setVentedPressedNotPressed(int seatZone, int status) {
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVenttedPressedNotPressed" + status);
        Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();

        if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedPressedNotPressed" + seatZone);
            tgwa1StatusReq.setVentedSeatFl((byte) status);
        } else {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedPressedNotPressed" + seatZone);
            tgwa1StatusReq.setVentedSeatFr((byte) status);
        }
        mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
        mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);
        if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            if (mSeatVentLeftTimer.isRunning()) {
                mSeatVentLeftTimer.stop();
            }
            mSeatVentLeftTimer.start();
        } else {
            if (mSeatVentRightTimer.isRunning()) {
                mSeatVentRightTimer.stop();
            }
            mSeatVentRightTimer.start();
        }
    }

    /**
     * @brief Method to handle the pressed and not pressed type of signal.
     * @param steeringStatus : heated steering status.
     * @param isAckRequired  required callback for the ack.
     */
    public void setHeatedSteeringWheelPressedNotPressed(int steeringStatus, boolean isAckRequired) {
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "setHeatedSteeringWheelPressedNotPressed" + steeringStatus);
        Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();
        tgwa1StatusReq.setHeatedSteeringWheel((byte) steeringStatus);
        mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
        mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);

        if (mSteeringTimer.isRunning()) {
            mSteeringTimer.stop();
        }
        mSteeringTimer.start();
    }


    /**
     * @brief Method to set heated seat status.
     * @param seatZone : sent zone.
     * @param status : heated seat status.
     * @param isAckRequired required callback for the ack.
     */
    void setHeatedSeatStatus(int seatZone, int status, boolean isAckRequired) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "setHeatedSeatStatus seatZone:" + seatZone + " mSeatHeatLeftTimer.isRunning():"
                + mSeatHeatLeftTimer.isRunning());

        if ((seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT && !mSeatHeatLeftTimer.isRunning())
            || (seatZone == ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT && !mSeatHeatRightTimer.isRunning())) {
            if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE) {
                TelematicSetting3Req telematicSetting3Req = new TelematicSetting3Req();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    telematicSetting3Req.setHeatedSeatFl((byte) status);
                } else {
                    telematicSetting3Req.setHeatedSeatFr((byte) status);
                }
                mTelematicVehicleSetting3Request.assignRequestData(telematicSetting3Req);
                mVehicleCpuComManager.sendCommand(mTelematicVehicleSetting3Request);
            } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.BEV) {
                TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    telematicsClimateReq.setHeatedSeatFl((byte) status);
                } else {
                    telematicsClimateReq.setHeatedSeatFr((byte) status);
                }
                mTelematicsClimateRequest.assignRequestData(telematicsClimateReq);
                mVehicleCpuComManager.sendCommand(mTelematicsClimateRequest);
            } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.COMPASS) {
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    mFrontLeftHeatedSeatReqStatus = status;
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FL_HS_TLM, status);
                } else {
                    mFrontRightHeatedSeatReqStatus = status;
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FR_HS_TLM, status);
                }
            } else if (mUtil.isPNetArchitecture()) {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedSeatStatus" + status);
                Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedSeatStatus" + seatZone);
                    tgwa1StatusReq.setHeatedSeatFl((byte) status);
                } else {
                    TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setHeatedSeatStatus" + seatZone);
                    tgwa1StatusReq.setHeatedSeatFr((byte) status);
                }
                mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
                mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);
            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, VEHICLE_MODEL_NOT_MATCH);
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_SET_HEATED_SEAT_VEHICLE_MODEL_NOT_MATCHED);
            }
            if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                mSeatHeatLeftTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatLeftTimer START");
            } else {
                mSeatHeatRightTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mSeatHeatRightTimer START");
            }
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Set heated seat acknowledge time running.");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_SET_HEATED_SEAT_ACKNOWLEDGE_TIMER_RUNNING);
            if (isAckRequired) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    IComfortSeatDataChangeNotify callback = mCallbacks.get(index);
                    if (callback != null) {
                        callback.notifyHeatedSeatStatus(seatZone, mSeatCache.get(seatZone), false, true);
                        callback.notifyShortcutHeatedSeatStatus(seatZone, mSeatCache.get(seatZone), false);
                    }
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set vented seat status.
     * @param seatZone : seat zone.
     * @param status : vented seat status.
     * @param isAckRequired required callback for the ack.
     */
    void setVentedSeatStatus(int seatZone, int status, boolean isAckRequired) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedSeatStatus seatZone:"
            + seatZone + " mSeatVentLeftTimer.isRunning():" + mSeatVentLeftTimer.isRunning());

        if ((seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT && !mSeatVentLeftTimer.isRunning())
            || (seatZone == ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT && !mSeatVentRightTimer.isRunning())) {
            if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE) {
                TelematicSetting3Req telematicSetting3Req = new TelematicSetting3Req();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                    telematicSetting3Req.setVentedSeatFl((byte) status);
                } else {
                    telematicSetting3Req.setVentedSeatFr((byte) status);
                }
                mTelematicVehicleSetting3Request.assignRequestData(telematicSetting3Req);
                mVehicleCpuComManager.sendCommand(mTelematicVehicleSetting3Request);
            } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.COMPASS) {
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                    mFrontLeftVentedSeatReqStatus = status;
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FL_VS_TLM, status);
                } else {
                    mFrontRightVentedSeatReqStatus = status;
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FR_VS_TLM, status);
                }
            } else if (mUtil.isPNetArchitecture()) {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedSeatStatus" + status);
                Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();
                if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                    TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedSeatStatus" + seatZone);
                    tgwa1StatusReq.setVentedSeatFl((byte) status);
                } else {
                    TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "setVentedSeatStatus" + seatZone);
                    tgwa1StatusReq.setVentedSeatFr((byte) status);
                }
                mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
                mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);
            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, VEHICLE_MODEL_NOT_MATCH);
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_SET_VENTED_SEAT_VEHICLE_MODEL_NOT_MATCHED);
            }
            if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                mSeatVentLeftTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, " mSeatVentLeftTimer START");
            } else {
                mSeatVentRightTimer.start();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, " mSeatVentRightTimer START");
            }
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Set vented seat acknowledge time running.");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_SET_VENTED_SEAT_ACKNOWLEDGE_TIMER_RUNNING);
            if (isAckRequired) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    IComfortSeatDataChangeNotify callback = mCallbacks.get(index);
                    if (callback != null) {
                        callback.notifyVentedSeatStatus(seatZone, mSeatCache.get(seatZone), false, true);
                        callback.notifyShortcutVentedSeatStatus(seatZone, mSeatCache.get(seatZone), false);
                    }
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set Heated steering status.
     * @param steeringStatus : heated steering status.
     * @param isAckRequired  required callback for the ack.
     */
    void setHeatedSteeringStatus(int steeringStatus, boolean isAckRequired) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            " mSteeringTimer.isRunning():" + mSteeringTimer.isRunning());
        if (!mSteeringTimer.isRunning()) {
            if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE) {
                TelematicSetting3Req telematicSetting3Req = new TelematicSetting3Req();
                telematicSetting3Req.setHeatedSteering((byte) steeringStatus);
                mTelematicVehicleSetting3Request.assignRequestData(telematicSetting3Req);
                mVehicleCpuComManager.sendCommand(mTelematicVehicleSetting3Request);
            } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.COMPASS) {
                mHeatedSteeringWheelReqStatus = steeringStatus;
                mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.HSW_TLM, steeringStatus);
            } else if (mUtil.isPNetArchitecture()) {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "setHeatedSteeringStatus" + steeringStatus);
                Tgwa1StatusReq tgwa1StatusReq = new Tgwa1StatusReq();
                tgwa1StatusReq.setHeatedSteeringWheel((byte) steeringStatus);
                mTgwa1StatusSettingRequest.assignRequestData(tgwa1StatusReq);
                mVehicleCpuComManager.sendCommand(mTgwa1StatusSettingRequest);
            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    VEHICLE_MODEL_NOT_MATCH);
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_SET_HEATED_STEERING_VEHICLE_MODEL_NOT_MATCHED);
            }
            mSteeringTimer.start();
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, " mSteeringTimer START");
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Set heated steering wheel acknowledge time running.");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_SET_HEATED_STEERING_ACKNOWLEDGE_TIMER_RUNNING);
            if (isAckRequired) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    IComfortSeatDataChangeNotify callback = mCallbacks.get(index);
                    if (callback != null) {
                        callback.notifyHeatedSteeringStatus(mSeatCache.get(ComfortSeatFeatureId
                            .HEATED_STEERING_WHEEL), true);
                        callback.notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                            .HEATED_STEERING_WHEEL, mSeatCache.get(ComfortSeatFeatureId
                            .HEATED_STEERING_WHEEL), false);
                    }
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to handle the received cpu com response.
     * @param data : byte array with values.
     */
    private void handleReceivedStatusFromCpuComManager(byte[] data) {
        entryLog();
        boolean notifyFrontLeftHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontLeftVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;

        if (!mFeatureWorkingStatus) {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "As Feature is not working, we will not notify to HMI." + mFeatureWorkingStatus);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_HANDLE_CPU_COM_RESPONSE_ACK_TIMER_NOT_RUNNING);
        }

        if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_HS_STAT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_HS_STAT]
            != mCswma1StatusResponseStructure.getHeatedSeatFlStatus()) {
            if (mSeatHeatLeftTimer.isRunning()) {
                mSeatHeatLeftTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuComManager Heated Left Seat TIMER stop called");
            }
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "handle_FL_HS_STAT" + data);
            mCswma1StatusResponseStructure.setHeatedSeatFlStatus(data[
                ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_HS_STAT]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                (int) data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_HS_STAT]);
            notifyFrontLeftHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_HS_STAT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_HS_STAT]
            != mCswma1StatusResponseStructure.getHeatedSeatFrStatus()) {
            if (mSeatHeatRightTimer.isRunning()) {
                mSeatHeatRightTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuComManager Heated Right Seat TIMER stop called");
            }
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "handle_FR_HS_STAT" + data);
            mCswma1StatusResponseStructure.setHeatedSeatFrStatus(data[
                ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_HS_STAT]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                (int) data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_HS_STAT]);
            notifyFrontRightHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;

        }

        if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_VS_STAT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_VS_STAT]
            != mCswma1StatusResponseStructure.getVentedSeatFlStatus()) {
            if (mSeatVentLeftTimer.isRunning()) {
                mSeatVentLeftTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuComManager Vent Left Seat TIMER stop called");
            }
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "handle_FL_VS_STAT" + data);
            mCswma1StatusResponseStructure.setVentedSeatFlStatus(data[
                ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_VS_STAT]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                (int) data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FL_VS_STAT]);
            notifyFrontLeftVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;

        }

        if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_VS_STAT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_VS_STAT]
            != mCswma1StatusResponseStructure.getVentedSeatFrStatus()) {
            if (mSeatVentRightTimer.isRunning()) {
                mSeatVentRightTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuComManager Vent Right Seat TIMER stop called");
            }
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "handle_FR_VS_STAT" + data);
            mCswma1StatusResponseStructure.setVentedSeatFrStatus(data[
                ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_VS_STAT]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                (int) data[ComfortSeatServiceConstants.StatusCswma1DataPosition.FR_VS_STAT]);
            notifyFrontRightVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;

        }
        if (ScreenConfig.getInstance().isDsVehicle() || ScreenConfig.getInstance().isRuVehicle()) {
            if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT]
                    != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                    && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT]
                    != mCswma1StatusResponseStructure.getHeatedSteeringStatus()) {

                if (mSteeringTimer.isRunning()) {
                    mSteeringTimer.stop();
                    TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " handleReceivedStatusFromCpuComManager HSW_STAT TIMER stop called");
                }
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "handle_HSW_Stat" + data);
                mCswma1StatusResponseStructure.setHeatedSteeringStatus(data[
                        ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT]);
                mSeatCache.put(ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                        (int) data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT]);
                if (mFeatureWorkingStatus) {
                    boolean isPopupRequired;
                    int nxtLvlSteeringStatus = ComfortSeatServiceManager.getInstance()
                            .getNextLevelSeatValue(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                    int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                    if (nxtLvlSteeringStatus != cachedSeatStatus) {
                        isPopupRequired = true;
                    } else {
                        isPopupRequired = false;
                        ComfortSeatServiceManager.getInstance()
                                .setNextLevelSeatValue(ComfortSeatFeatureId.HEATED_STEERING_WHEEL, -1);
                    }
                    mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_FRONT_HEATED_STEERING_POPUP_RQRD,
                            new Integer[]{nxtLvlSteeringStatus, cachedSeatStatus});
                    for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyHeatedSteeringStatus(
                            mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), isPopupRequired);
                        mCallbacks.get(index).notifyShortcutSteeringWheelStatus(
                            ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                            mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), false);
                    }
                }
            }
        } else {
            if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT_2]
                    != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                    && data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT_2]
                    != mCswma1StatusResponseStructure.getHeatedSteeringStatus2()) {
                if (data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT_2]
                        == ComfortSeatServiceConstants.HswStat2.OFF
                        || data[ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT_2]
                        == ComfortSeatServiceConstants.HswStat2.HSW_HIGH) {

                    if (mSteeringTimer.isRunning()) {
                        mSteeringTimer.stop();
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " handleReceivedStatusFromCpuCom HSW_Stat_2 TIMER stop called");
                    }
                    TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "handle_HSW_Stat_2" + data);
                    mCswma1StatusResponseStructure.setHeatedSteeringStatus2(data[
                            ComfortSeatServiceConstants.StatusCswma1DataPosition.HSW_STAT_2]);
                    int heatedSteeringWheelStatus2 = data[ComfortSeatServiceConstants
                            .StatusCswma1DataPosition.HSW_STAT_2];


                    //In HDCC, HSW_Stat_2 value 3 is high and 0 is off
                    if (heatedSteeringWheelStatus2 == ComfortSeatServiceConstants.HswStat2.HSW_HIGH) {
                        heatedSteeringWheelStatus2 = ComfortSeatServiceConstants.HswStat2.HSW_LO;
                    }
                    mSeatCache.put(ComfortSeatFeatureId.HEATED_STEERING_WHEEL, heatedSteeringWheelStatus2);
                    if (mFeatureWorkingStatus) {
                        boolean isPopupRequired;
                        int nxtLvlSteeringStatus = ComfortSeatServiceManager.getInstance()
                                .getNextLevelSeatValue(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                        int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                        if (nxtLvlSteeringStatus != cachedSeatStatus) {
                            isPopupRequired = true;
                        } else {
                            isPopupRequired = false;
                            ComfortSeatServiceManager.getInstance()
                                    .setNextLevelSeatValue(ComfortSeatFeatureId.HEATED_STEERING_WHEEL, -1);
                        }
                        mLoggerInstance.warn(ComfortSeatServiceLogId
                                .COMFORT_SEAT_SERVICE_FRONT_HEATED_STEERING_POPUP_RQRD,
                                new Integer[]{nxtLvlSteeringStatus, cachedSeatStatus});
                        for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                            mCallbacks.get(index).notifyHeatedSteeringStatus(
                                mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), isPopupRequired);
                            mCallbacks.get(index).notifyShortcutSteeringWheelStatus(
                                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                                mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), false);
                        }
                    }
                }
            }
        }

        if (notifyFrontLeftHeatedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontLeftHeatedSeat && notifyFrontLeftVentedSeat;
            boolean isPopupRequired;
            int nxtLvlFlHeatedStatus = ComfortSeatServiceManager.getInstance()
                    .getNextLevelSeatValue(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
            int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
            if (nxtLvlFlHeatedStatus != cachedSeatStatus) {
                isPopupRequired = true;
            } else {
                isPopupRequired = false;
                ComfortSeatServiceManager.getInstance()
                        .setNextLevelSeatValue(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT, -1);
            }
            mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_FRONT_LEFT_HEATED_SEAT_POPUP_RQRD,
                    new Integer[]{nxtLvlFlHeatedStatus, cachedSeatStatus});
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT),
                        isHeatandVentChanged, isPopupRequired);
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT), false);
            }
        }

        if (notifyFrontRightHeatedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontRightHeatedSeat && notifyFrontRightVentedSeat;
            boolean isPopupRequired;
            int nxtLvlFrHeatedStatus = ComfortSeatServiceManager.getInstance()
                    .getNextLevelSeatValue(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT);
            int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT);
            if (nxtLvlFrHeatedStatus != cachedSeatStatus) {
                isPopupRequired = true;
            } else {
                isPopupRequired = false;
                ComfortSeatServiceManager.getInstance()
                        .setNextLevelSeatValue(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT, -1);
            }
            mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_FRONT_RIGHT_HEATED_SEAT_POPUP_RQRD,
                    new Integer[]{nxtLvlFrHeatedStatus, cachedSeatStatus});
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT),
                        isHeatandVentChanged, isPopupRequired);
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT), false);
            }
        }
        if (notifyFrontLeftVentedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontLeftHeatedSeat && notifyFrontLeftVentedSeat;
            boolean isPopupRequired;
            int nxtLvlFlVentedStatus = ComfortSeatServiceManager.getInstance()
                    .getNextLevelSeatValue(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
            int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
            if (nxtLvlFlVentedStatus != cachedSeatStatus) {
                isPopupRequired = true;
            } else {
                isPopupRequired = false;
                ComfortSeatServiceManager.getInstance()
                        .setNextLevelSeatValue(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT, -1);
            }
            mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_FRONT_LEFT_VENTED_SEAT_POPUP_RQRD,
                    new Integer[]{nxtLvlFlVentedStatus, cachedSeatStatus});
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT),
                        isHeatandVentChanged, isPopupRequired);
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT), false);
            }
        }

        if (notifyFrontRightVentedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontRightHeatedSeat && notifyFrontRightVentedSeat;
            boolean isPopupRequired;
            int nxtLvlFrVentedStatus = ComfortSeatServiceManager.getInstance()
                    .getNextLevelSeatValue(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT);
            int cachedSeatStatus = mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT);
            if (nxtLvlFrVentedStatus != cachedSeatStatus) {
                isPopupRequired = true;
            } else {
                isPopupRequired = false;
                ComfortSeatServiceManager.getInstance()
                        .setNextLevelSeatValue(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT, -1);
            }
            mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_FRONT_RIGHT_VENTED_SEAT_POPUP_RQRD,
                    new Integer[]{nxtLvlFrVentedStatus, cachedSeatStatus});
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT),
                        isHeatandVentChanged, isPopupRequired);
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT), false);
            }
        }
        if (ClimateCallProperty.getInstance().isSeatInitialCall()) {
            //Notify initialisation complete to HMI
            ComfortSeatServiceManager.getInstance().updateInitialListToHmi();
            ClimateCallProperty.getInstance().resetSeatInitialCallStatus();
        }
        exitLog();
    }

    /**
     * @brief Method to handle the recived cpu com response.
     * @param data : byte array with values.
     */
    private void handleReceivedStatusFromCpuCom(byte[] data) {
        entryLog();
        boolean notifyFrontLeftHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontLeftVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontLeftHeatedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightHeatedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontLeftVentedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        boolean notifyFrontRightVentedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;

        boolean isFailStatusApplicable = !ScreenConfig.getInstance().isGChreokeeVehicle();

        if (!mFeatureWorkingStatus) {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "As Feature is not working, we will not notify to HMI." + mFeatureWorkingStatus);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_FEATURE_NOT_WORKING, mFeatureWorkingStatus);
        }

        if (data[StatusCswmDataPosition.HEATED_SEAT_FL_STATUS] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_SEAT_FL_STATUS]
            != mStatusCswmResponseStructure.getHeatedSeatFlStatus()) {

            if (mSeatHeatLeftTimer.isRunning()) {
                mSeatHeatLeftTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Heated Left Seat TIMER stop called");
            }

            if (isFailStatusApplicable) {
                if (data[StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.ABSENT) {

                    /* CACAQ-16288 Seat Handshake sequence */
                    if (ScreenConfig.getInstance().isCompassVehicle()) {
                        int status = (int) data[StatusCswmDataPosition.HEATED_SEAT_FL_STATUS];
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " Handshake mFrontLeftHeatedSeatReqStatus " + mFrontLeftHeatedSeatReqStatus
                                + " status " + status);
                        if (mFrontLeftHeatedSeatReqStatus != status) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FL_HS_TLM, status);
                        }
                        mFrontLeftHeatedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;
                    }

                    mStatusCswmResponseStructure.setHeatedSeatFlStatus(data[
                        StatusCswmDataPosition.HEATED_SEAT_FL_STATUS]);
                    mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                        (int) data[StatusCswmDataPosition.HEATED_SEAT_FL_STATUS]);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Heated seat fl response failed");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_HEATED_SEAT_FL_RESPONSE_FAILED);
                }
            } else {
                mStatusCswmResponseStructure.setHeatedSeatFlStatus(data[
                    StatusCswmDataPosition.HEATED_SEAT_FL_STATUS]);
                mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                    (int) data[StatusCswmDataPosition.HEATED_SEAT_FL_STATUS]);
            }
            notifyFrontLeftHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (isFailStatusApplicable && (data[StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]
            != mStatusCswmResponseStructure.getHeatedSeatFlFailStatus())) {

            if (mSeatHeatLeftTimer.isRunning()) {
                mSeatHeatLeftTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Heated Left Seat TIMER stop called");
            }

            mStatusCswmResponseStructure.setHeatedSeatFlFailStatus(data[
                StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                (int) data[StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]);
            notifyFrontLeftHeatedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (data[StatusCswmDataPosition.HEATED_SEAT_FR_STATUS] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_SEAT_FR_STATUS]
            != mStatusCswmResponseStructure.getHeatedSeatFrStatus()) {

            if (mSeatHeatRightTimer.isRunning()) {
                mSeatHeatRightTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Heated Right Seat TIMER stop called");
            }

            if (isFailStatusApplicable) {
                if (data[StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.ABSENT) {

                    /* CACAQ-16288 Seat Handshake sequence */
                    if (ScreenConfig.getInstance().isCompassVehicle()) {
                        int status = (int) data[StatusCswmDataPosition.HEATED_SEAT_FR_STATUS];
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " Handshake mFrontRightHeatedSeatReqStatus " + mFrontRightHeatedSeatReqStatus
                                + " status " + status);
                        if (mFrontRightHeatedSeatReqStatus != status) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FR_HS_TLM, status);
                        }
                        mFrontRightHeatedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;
                    }

                    mStatusCswmResponseStructure.setHeatedSeatFrStatus(data[
                        StatusCswmDataPosition.HEATED_SEAT_FR_STATUS]);
                    mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                        (int) data[StatusCswmDataPosition.HEATED_SEAT_FR_STATUS]);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Heated seat fr response failed");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_HEATED_SEAT_FR_RESPONSE_FAILED);
                }
            } else {
                mStatusCswmResponseStructure.setHeatedSeatFrStatus(data[
                    StatusCswmDataPosition.HEATED_SEAT_FR_STATUS]);
                mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                    (int) data[StatusCswmDataPosition.HEATED_SEAT_FR_STATUS]);
            }
            notifyFrontRightHeatedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (isFailStatusApplicable && (data[StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS]
            != mStatusCswmResponseStructure.getHeatedSeatFrFailStatus())) {

            if (mSeatHeatRightTimer.isRunning()) {
                mSeatHeatRightTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Heated Right Seat TIMER stop called");
            }

            mStatusCswmResponseStructure.setHeatedSeatFrFailStatus(data[StatusCswmDataPosition
                .HEATED_SEAT_FR_FAIL_STATUS]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                (int) data[StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS]);
            notifyFrontRightHeatedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (data[StatusCswmDataPosition.VENTED_SEAT_FL_STATUS] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.VENTED_SEAT_FL_STATUS]
            != mStatusCswmResponseStructure.getVentedSeatFlStatus()) {

            if (mSeatVentLeftTimer.isRunning()) {
                mSeatVentLeftTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Vent Left Seat TIMER stop called");
            }

            if (isFailStatusApplicable) {
                if (data[StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.ABSENT) {

                    /* CACAQ-16288 Seat Handshake sequence */
                    if (ScreenConfig.getInstance().isCompassVehicle()) {
                        int status = (int) data[StatusCswmDataPosition.VENTED_SEAT_FL_STATUS];
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " Handshake mFrontLeftVentedSeatReqStatus " + mFrontLeftVentedSeatReqStatus
                                + " status " + status);
                        if (mFrontLeftVentedSeatReqStatus != status) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FL_VS_TLM, status);
                        }
                        mFrontLeftVentedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;

                    }

                    mStatusCswmResponseStructure.setVentedSeatFlStatus(data[
                        StatusCswmDataPosition.VENTED_SEAT_FL_STATUS]);
                    mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                        (int) data[StatusCswmDataPosition.VENTED_SEAT_FL_STATUS]);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Vented seat fl response failed");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_VENTED_SEAT_FL_RESPONSE_FAILED);
                }
            } else {
                mStatusCswmResponseStructure.setVentedSeatFlStatus(data[
                    StatusCswmDataPosition.VENTED_SEAT_FL_STATUS]);
                mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                    (int) data[StatusCswmDataPosition.VENTED_SEAT_FL_STATUS]);
            }
            notifyFrontLeftVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (isFailStatusApplicable && (data[StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]
            != mStatusCswmResponseStructure.getVentedSeatFlFailStatus())) {

            if (mSeatVentLeftTimer.isRunning()) {
                mSeatVentLeftTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Vent Left Seat TIMER stop called");
            }

            mStatusCswmResponseStructure.setVentedSeatFlFailStatus(data[
                StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                (int) data[StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]);
            notifyFrontLeftVentedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (data[StatusCswmDataPosition.VENTED_SEAT_FR_STATUS] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.VENTED_SEAT_FR_STATUS]
            != mStatusCswmResponseStructure.getVentedSeatFrStatus()) {

            if (mSeatVentRightTimer.isRunning()) {
                mSeatVentRightTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Vent Right Seat TIMER stop called");
            }

            if (isFailStatusApplicable) {
                if (data[StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.ABSENT) {

                    /* CACAQ-16288 Seat Handshake sequence */
                    if (ScreenConfig.getInstance().isCompassVehicle()) {
                        int status = (int) data[StatusCswmDataPosition.VENTED_SEAT_FR_STATUS];
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " Handshake mFrontRightVentedSeatReqStatus " + mFrontRightVentedSeatReqStatus
                                + " status " + status);
                        if (mFrontRightVentedSeatReqStatus != status) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FR_VS_TLM, status);
                        }
                        mFrontRightVentedSeatReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;
                    }

                    mStatusCswmResponseStructure.setVentedSeatFrStatus(data[
                        StatusCswmDataPosition.VENTED_SEAT_FR_STATUS]);
                    mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                        (int) data[StatusCswmDataPosition.VENTED_SEAT_FR_STATUS]);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Vented seat fr response failed");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_VENTED_SEAT_FR_RESPONSE_FAILED);
                }
            } else {
                mStatusCswmResponseStructure.setVentedSeatFrStatus(data[
                    StatusCswmDataPosition.VENTED_SEAT_FR_STATUS]);
                mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                    (int) data[StatusCswmDataPosition.VENTED_SEAT_FR_STATUS]);
            }
            notifyFrontRightVentedSeat = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (isFailStatusApplicable && (data[StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]
            != mStatusCswmResponseStructure.getVentedSeatFrFailStatus())) {

            if (mSeatVentRightTimer.isRunning()) {
                mSeatVentRightTimer.stop();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom Vent Right Seat TIMER stop called");
            }

            mStatusCswmResponseStructure.setVentedSeatFrFailStatus(data[
                StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]);
            mSeatCache.put(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                (int) data[StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]);
            notifyFrontRightVentedSeatFail = VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE;
        }

        if (notifyFrontLeftVentedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontLeftHeatedSeat && notifyFrontLeftVentedSeat;
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT), isHeatandVentChanged, true);
                mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_CSF_NOTIFY_VENTED_SEAT_INVOCK_STATUS);

                boolean shortcutErrorStatus = data[StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT;
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_CSF_NOTIFY_VENTED_SEAT_SHORTCUT_STATUS, shortcutErrorStatus);
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "notifyVentedSeatStatus shortcutErrorStatus:" + shortcutErrorStatus
                            + "notifyVentedSeatStatus "
                                + "invoked status:" + mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT));
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                    shortcutErrorStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT), false);
            }
        }

        if (notifyFrontLeftVentedSeatFail && mFeatureWorkingStatus) {
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatErrorStatus(ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS));
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "notifyVentedSeatErrorStatus invoked status:"
                        + mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS));
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS), false);
            }
        }

        if (notifyFrontLeftHeatedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontLeftHeatedSeat && notifyFrontLeftVentedSeat;
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT), isHeatandVentChanged, true);
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "notifyHeatedSeatStatus invoked status:"
                        + mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT));
                boolean shortcutErrorStatus = isFailStatusApplicable
                    && (data[StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                    shortcutErrorStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT), false);
            }
        }

        if (notifyFrontLeftHeatedSeatFail && mFeatureWorkingStatus) {
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatErrorStatus(ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS));
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "notifyHeatedSeatErrorStatus invoked status:"
                        + mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS));
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS), false);
            }
        }

        if (notifyFrontRightVentedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontRightHeatedSeat && notifyFrontRightVentedSeat;
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatStatus(
                        ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT), isHeatandVentChanged, true);
                boolean shortcutErrorStatus = isFailStatusApplicable
                    && data[StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT;
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                        .FRONT_RIGHT_VENTED_SEAT,
                    shortcutErrorStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT), false);

            }
        }

        if (notifyFrontRightVentedSeatFail && mFeatureWorkingStatus) {
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyVentedSeatErrorStatus(
                    ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS));
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(
                    ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS), false);
            }
        }

        if (notifyFrontRightHeatedSeat && mFeatureWorkingStatus) {
            boolean isHeatandVentChanged = notifyFrontRightHeatedSeat && notifyFrontRightVentedSeat;
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                        mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT), isHeatandVentChanged, true);
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "notifyHeatedSeatStatus invoked status:"
                        + mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT));
                boolean shortcutErrorStatus = isFailStatusApplicable
                    && data[StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT;
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                    shortcutErrorStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT), false);
            }
        }

        if (notifyFrontRightHeatedSeatFail && mFeatureWorkingStatus) {
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatErrorStatus(ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS));
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "notifyHeatedSeatErrorStatus invoked status:" + mSeatCache.get(ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS));
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                    mSeatCache.get(ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS), false);
            }
        }

        if (data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]
            != mStatusCswmResponseStructure.getHeatedSteeringStatus()) {

            if (mSteeringTimer.isRunning()) {
                mSteeringTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom HSW TIMER stop called");
            }

            if (isFailStatusApplicable) {
                if (data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS]
                    == ComfortSeatInterfaceConstants.ErrorStatus.ABSENT) {

                    /* CACAQ-16288 Seat Handshake sequence */
                    if (ScreenConfig.getInstance().isCompassVehicle()) {
                        int status = (int) data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS];
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            " Handshake mHeatedSteeringWheelReqStatus " + mHeatedSteeringWheelReqStatus
                                + " status " + status);
                        if (mHeatedSteeringWheelReqStatus != status) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.HSW_TLM, status);
                        }
                        mHeatedSteeringWheelReqStatus = ComfortSeatServiceConstants.INVALID_INT_VALUE;
                    }

                    mStatusCswmResponseStructure.setHeatedSteeringStatus(data[
                        StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]);
                    mSeatCache.put(ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                        (int) data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]);
                } else {
                    log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Heated steering response failed");
                    mLoggerInstance.info(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_HEATED_STEERING_RESPONSE_FAILED);
                }
            } else {
                mStatusCswmResponseStructure.setHeatedSteeringStatus(data[
                    StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]);
                mSeatCache.put(ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                    (int) data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS]);
            }
            if (mFeatureWorkingStatus) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyHeatedSteeringStatus(
                        mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), true);
                    TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "notifyHeatedSteeringStatus invoked status:"
                            + mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL));
                    boolean shortcutErrorStatus = isFailStatusApplicable && data[StatusCswmDataPosition
                        .HEATED_STEERING_WHEEL_FAIL_STATUS]
                        == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT;
                    mCallbacks.get(index).notifyShortcutSteeringWheelStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                        shortcutErrorStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                            : mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), false);
                }
            }
        }

        if (isFailStatusApplicable && (data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS]
            != mStatusCswmResponseStructure.getHeatedSteeringFailStatus())) {

            if (mSteeringTimer.isRunning()) {
                mSteeringTimer.stop();
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " handleReceivedStatusFromCpuCom HSW TIMER stop called");
            }

            mStatusCswmResponseStructure.setHeatedSteeringFailStatus(data[
                StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS]);
            mSeatCache.put(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS,
                (int) data[StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS]);

            if (mFeatureWorkingStatus) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyHeatedSteeringErrorStatus(
                        mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS));
                    mCallbacks.get(index).notifyShortcutSteeringWheelStatus(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS,
                        mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS), false);
                }
            }
        }
        if (ClimateCallProperty.getInstance().isSeatInitialCall()) {
            //Notify initialisation complete to HMI
            ComfortSeatServiceManager.getInstance().updateInitialListToHmi();
            ClimateCallProperty.getInstance().resetSeatInitialCallStatus();
        }
        exitLog();
    }

    /**
     * @brief Method to handle notify status on Acknowledge timer finished.
     * @param featureId : feature id.
     * @param status : status value.
     */
    private void handleAcknowledgeTimerNotify(int featureId, int status) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "notify after acknowledge timer end.");
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_HANDLE_ACK_TIMER_NOTIFY);
        switch (featureId) {
            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                if (featureId == ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
                    for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyStatusBarVentedSeatStatus(ComfortSeatFeatureId
                                .FRONT_LEFT_VENTED_SEAT,
                            (int) mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT));
                    }
                } else {
                    for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyStatusBarVentedSeatStatus(ComfortSeatFeatureId
                                .FRONT_RIGHT_VENTED_SEAT,
                            (int) mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT));
                    }
                }
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyHeatedSeatStatus(featureId, status, false, true);
                    mCallbacks.get(index).notifyShortcutHeatedSeatStatus(featureId, status, false);

                }
                break;
            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                if (featureId == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                    for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyStatusBarHeatedSeatStatus(ComfortSeatFeatureId
                                .FRONT_LEFT_HEATED_SEAT,
                            (int) mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT));
                    }
                } else {
                    for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                        mCallbacks.get(index).notifyStatusBarHeatedSeatStatus(ComfortSeatFeatureId
                                .FRONT_RIGHT_HEATED_SEAT,
                            (int) mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT));
                    }
                }
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyVentedSeatStatus(featureId, status, false, true);
                    mCallbacks.get(index).notifyShortcutVentedSeatStatus(featureId, status, false);

                }
                break;
            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyHeatedSteeringStatus(status, true);
                    mCallbacks.get(index).notifyShortcutSteeringWheelStatus(featureId, status, false);
                }
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method to get the working condition for all Comfort seat features.
     * @return boolean : working status of all.
     */
    private void getWorkingCondition() {
        entryLog();
        mFeatureWorkingStatus = true;
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "getWorkingCondition vehicleModel " + mVehicleModel
                        + "  mEngRunStat " + mEngRunStat + " PROXI_HYBRID_TYPE "
                        + mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE)
                        + "isPNetArch " + mUtil.isPNetArchitecture());
        mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_WORKING_CONDITION,
                "getWorkingCondition vehicleModel " + mVehicleModel
                        + "  mEngRunStat " + mEngRunStat + " PROXI_HYBRID_TYPE "
                        + mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE)
                        + "isPNetArch " + mUtil.isPNetArchitecture());
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "getWorkingCondition_Pnet");
            if (mWorkingModeStatus != ComfortSeatServiceConstants.CmdIgnStsPnet.IGN_RUN) {
                mFeatureWorkingStatus = false;
            } else {
                if (mSpStPrsnt == ComfortSeatServiceConstants.SpStPrsnt.PRESENT) {
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "getWorkingCondition_Pnet_1" + mSpStPrsnt);
                    mLoggerInstance.warn(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_WORKING_CONDITION_STOP_START, mSpStPrsnt);
                    if (mEssEngStat != EssEngSt.SNA) {
                        if (mEngRunStat != EngRunStat.IDBL_STBL
                            && mEngRunStat != EngRunStat.UNLIMITED
                            && mEngRunStat != EngRunStat.LIMITED) {
                            if (mEssEngStat != EssEngStat.ENS_DSBL) {
                                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                                    "getWorkingCondition_Pnet_2" + mEngRunStat + "ESS" + mEssEngStat);
                                mFeatureWorkingStatus = true;
                            } else {
                                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                                    "getWorkingCondition_Pnet_3" + mEngRunStat + "ESS" + mEssEngStat);
                                mFeatureWorkingStatus = false;
                            }
                        }

                        if (mEngRunStat == EngRunStat.IDBL_STBL
                            || mEngRunStat == EngRunStat.UNLIMITED
                            || mEngRunStat == EngRunStat.LIMITED) {
                            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                                "getWorkingCondition_Pnet_4" + mEngRunStat);
                            mFeatureWorkingStatus = true;
                        }
                    } else {
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            "getWorkingCondition_EngRunStat_Not_SNA");
                        if ((mEngRunStat != EngRunStat.IDBL_STBL
                            && mEngRunStat != EngRunStat.UNLIMITED
                            && mEngRunStat != EngRunStat.LIMITED)
                            && mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE)
                            != HybridType.PHEV) {
                            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                                "getWorkingCondition_Pnet_5" + mEngRunStat);
                            mFeatureWorkingStatus = false;
                        }
                    }
                } else {
                    mLoggerInstance.warn(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_WORKING_CONDITION_NO_STOP_START, mSpStPrsnt);
                    if ((mEngRunStat != EngRunStat.IDBL_STBL
                        && mEngRunStat != EngRunStat.UNLIMITED
                        && mEngRunStat != EngRunStat.LIMITED)
                        && mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE) != HybridType.PHEV) {
                        mFeatureWorkingStatus = false;
                    } else {
                        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            "getWorkingCondition_Pnet_else_true");
                        mFeatureWorkingStatus = true;
                    }
                }
            }
            mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_WORKING_CONDITION,
                    "NotifyWorkingCondition mFeatureWorkingStatus : " + mFeatureWorkingStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "NotifyWorkingCondition" + mFeatureWorkingStatus);
            notifyShortcutWorkingCondition(mFeatureWorkingStatus, false);
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyVentedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyHeatedSteeringWorkingCondition(mFeatureWorkingStatus);
            }
        } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.G_CHEROKEE) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "getWorkingCondition  G_CHEROKEE");

            if (mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG)
                == ComfortSeatServiceConstants.CommonProxy.PRESENT) {
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "getWorkingCondition  G_CHEROKEE mEngineSts= [" + mEngineSts
                        + "], mEssEngSt = [" + mEssEngSt + "]");
                if (mEngineSts != EngineSts.ENGINE_ON && mEssEngSt != EssEngSt.ENS_DISABLED
                    && mEssEngSt != EssEngSt.SNA) {
                    mFeatureWorkingStatus = true;
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "getWorkingCondition  mFeatureWorkingStatus_if1 true");
                }

                if (mEngineSts != EngineSts.ENGINE_ON && mEssEngSt == EssEngSt.ENS_DISABLED) {
                    mFeatureWorkingStatus = false;
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "getWorkingCondition  mFeatureWorkingStatus_if2 false");
                }

                if (mEngineSts == EngineSts.ENGINE_ON) {
                    mFeatureWorkingStatus = true;
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "getWorkingCondition  mFeatureWorkingStatus_if3 true");
                }

                if (mEssEngSt == EssEngSt.SNA) {
                    if (mEngineSts != EngineSts.ENGINE_ON && mSeatCache.get(
                        VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE) != HybridType.PHEV) {
                        mFeatureWorkingStatus = false;
                        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            "getWorkingCondition  EssEngSt.SNA ");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "getWorkingCondition  G_CHEROKEE else part mEngineSts= [" + mEngineSts
                        + "]");
                if (mEngineSts != EngineSts.ENGINE_ON && mSeatCache.get(
                    VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE) != HybridType.PHEV) {
                    mFeatureWorkingStatus = false;
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "getWorkingCondition  mFeatureWorkingStatus false else part");
                }
            }


            if (mPowerModeStatus != ComfortSeatServiceConstants.CmdIgnSts.RUN) {
                mFeatureWorkingStatus = false;
            }
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyVentedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyHeatedSteeringWorkingCondition(mFeatureWorkingStatus);
            }
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "workingconditon in VS-Gerokke" + mFeatureWorkingStatus);
            notifyShortcutWorkingCondition(mFeatureWorkingStatus, false);
        } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.COMPASS) {
            if (mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG)
                == ComfortSeatServiceConstants.CommonProxy.PRESENT && (mWorkingModeStatus
                == OperationModeStatus.IGNITION_ON
                || mWorkingModeStatus == OperationModeStatus.IGNITION_ON_ENG_ON)) {
                if (mEngineSts == EngineSts.ENGINE_OFF && mEssEngSt != EssEngSt.ENS_DISABLED) {
                    mFeatureWorkingStatus = true;
                }

                if (mEngineSts == EngineSts.ENGINE_OFF && mEssEngSt == EssEngSt.ENS_DISABLED) {
                    mFeatureWorkingStatus = false;
                }

                if (mEngineSts == EngineSts.ENGINE_ON) {
                    mFeatureWorkingStatus = true;
                }
            } else {
                if (mWorkingModeStatus == OperationModeStatus.IGNITION_OFF || mWorkingModeStatus
                    == OperationModeStatus.IGNITION_ON || mWorkingModeStatus
                    == OperationModeStatus.IGNITION_ON_ENG_ON || mWorkingModeStatus
                    == OperationModeStatus.IGNITION_PRE_OFF) {
                    mFeatureWorkingStatus = true;
                } else {
                    mFeatureWorkingStatus = false;
                }
            }
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyVentedSeatWorkingCondition(mFeatureWorkingStatus);
                mCallbacks.get(index).notifyHeatedSteeringWorkingCondition(mFeatureWorkingStatus);
            }
            notifyShortcutWorkingCondition(mFeatureWorkingStatus, false);
        } else if (mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.BEV) {
            if (mWorkingModeStatus == OperationModeStatus.IGNITION_OFF || mWorkingModeStatus
                == OperationModeStatus.IGNITION_ON || mWorkingModeStatus
                == OperationModeStatus.IGNITION_ON_ENG_ON || mWorkingModeStatus
                == OperationModeStatus.IGNITION_PRE_OFF) {
                mFeatureWorkingStatus = true;
            } else {
                mFeatureWorkingStatus = false;
            }
            for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyHeatedSeatWorkingCondition(mFeatureWorkingStatus);
            }
            notifyShortcutWorkingCondition(mFeatureWorkingStatus, false);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "vehicle model is not matched.");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_WORKING_CONDITION_VEHICLE_MODEL_NOT_MATCHED, mVehicleModel);
        }
        exitLog();
    }

    /**
     * @brief Method to notify the working condition for all Comfort seat Shortcut features.
     * @return boolean : working status of all.
     */
    private void notifyShortcutWorkingCondition(boolean featureWorkingStatus, boolean isDriverDistractionStatus) {

        if ((mLastDistractionStatus != isDriverDistractionStatus) || (mLastFeatureWorkingStatus
                != featureWorkingStatus) || (!mIsNotified)) {
            mLastFeatureWorkingStatus = featureWorkingStatus;
            mLastDistractionStatus = isDriverDistractionStatus;
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "Shortcut Working Condition No change - featureWorkingStatus:"
                            + featureWorkingStatus);
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_SHORTCUT_WORKING_CONDITION_NOTIFIED,
                    "Shortcut Working Condition No change - featureWorkingStatus:"
                            + featureWorkingStatus + " ," +  mIsNotified
                    + "," + mLastFeatureWorkingStatus + "distraction status" + isDriverDistractionStatus);
            return;
        }
        if (!ComfortSeatServiceManager.getInstance().isSeatsShortcutsEmpty()) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " notifyShortcutWorkingCondition featureWorkingStatus: " + featureWorkingStatus
                            + " isDriverDistractionStatus " + isDriverDistractionStatus);
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_SHORTCUT_WORKING_CONDITION_NOTIFIED, "Working Condition "
                    + featureWorkingStatus + "isDriverDistractionStatus" + isDriverDistractionStatus);
            if (featureWorkingStatus) {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_LEFT_HEATED_SEAT,
                            mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT), isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_RIGHT_HEATED_SEAT,
                            mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT), isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_LEFT_VENTED_SEAT,
                            mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT), isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_RIGHT_VENTED_SEAT,
                            mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT), isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                                    .HEATED_STEERING_WHEEL,
                            mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), isDriverDistractionStatus);
                    mIsNotified = true;
                }
            } else {
                for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                            ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE, isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                            ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE, isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                            ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE, isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutVentedSeatStatus(ComfortSeatFeatureId
                                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                            ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE, isDriverDistractionStatus);
                    mCallbacks.get(index).notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                                    .HEATED_STEERING_ERROR_STATUS,
                            ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE, isDriverDistractionStatus);
                    mIsNotified = true;
                }
            }
        } else {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_EMPTY, "Valid shortcuts empty");
        }
    }

    /**
     * @brief This interface will notify the availability complete.
     */
    public void notifyComfortAvailabilityComplete() {
        entryLog();
        VehicleCpuComManager.getInstance().getComfortSeatNotification();
        Thread vehicleConfigThread = new Thread(() -> {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "" + Thread.currentThread().getId());
            if (VehicleConfigManager.getInstance() != null) {
                log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "getVehicleConfig called");
                VehicleCfgManager.getInstance().getVehicleConfig();
            }
        });
        vehicleConfigThread.start();
        exitLog();
    }

    /**
     * @brief Method to get working condition.
     * @return int : heated seat working condition.
     */
    public boolean getFeatureWorkingStatus() {
        return mFeatureWorkingStatus;
    }

    /**
     * @brief Method to insert values in Profile DB using Personal Account Manager.
     * @param settingId : setting id to store in Profile Db.
     * @param settingValue : setting value to respective id to store in Db.
     */
    private void insertDataToProfileDb(int settingId, int settingValue) {
        entryLog();
        mPersonalAccountSettingsManager.setComfortSeatsDataToPersonalAccountDb(settingId, settingValue);
        exitLog();
    }

    /**
     * @brief Method to the save the comfort short cut .
     * @param comfortId : comfort Id of item.
     * @param widgetId : widget Id of shortCut.
     */
    public void saveComfortShortCut(int comfortId, int widgetId) {
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "saveComfortShortCut :comfortId :" + comfortId + " widgetId : " + widgetId);
        mSeatCache.put(comfortId, widgetId);
        insertDataToProfileDb(comfortId, widgetId);
    }

    /**
     * @brief Method to delete the shortcut saved in profile db.
     * @param controlId : controlId of item.
     */
    public void deleteComfortShortCut(int controlId) {
        entryLog();
        insertDataToProfileDb(controlId, ComfortSeatInterfaceConstants.INVALID_VALUE);
        mSeatCache.put(controlId, ComfortSeatInterfaceConstants.INVALID_VALUE);
        exitLog();
    }

    /**
     * @brief Notify status for requested property
     * @param kind         : setting type
     * @param settingValue : setting value
     */
    @Override
    public void notifyStatus(int kind, int settingValue) {
        entryLog();
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, " kind "
            + kind + " settingValue " + settingValue);

        mSeatCache.put(kind, settingValue);
        for (int index = ComfortSeatServiceConstants.INDEX_ZERO; index < mCallbacks.size(); index++) {
            if (kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT) {

                boolean shortcutDisabledStatus = !mFeatureWorkingStatus
                        || (mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS)
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(
                    ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
                    shortcutDisabledStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT), false);

            } else if (kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT) {

                boolean shortcutDisabledStatus = !mFeatureWorkingStatus
                        || (mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS)
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(
                    ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                    shortcutDisabledStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT), false);

            } else if (kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT) {

                boolean shortcutDisabledStatus = !mFeatureWorkingStatus
                        || (mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS)
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutHeatedSeatStatus(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
                    shortcutDisabledStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT), false);

            } else if (kind == ComfortSeatInterfaceConstants
                    .ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT) {

                boolean shortcutDisabledStatus = !mFeatureWorkingStatus
                        || (mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS)
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutVentedSeatStatus(
                    ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                    shortcutDisabledStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT), false);

            } else if (kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {

                boolean shortcutDisabledStatus = !mFeatureWorkingStatus
                        || (mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS)
                    == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT);
                mCallbacks.get(index).notifyShortcutSteeringWheelStatus(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL,
                    shortcutDisabledStatus ? ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL), false);

            } else {
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "case not handled");
            }
        }
        exitLog();
    }

    /**
     * Method to check timer running status
     */
    public boolean getTimerStatus(int zone) {
        boolean timerStatus = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
        switch (zone) {
            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                timerStatus = mSeatHeatLeftTimer.isRunning();
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                timerStatus = mSeatHeatRightTimer.isRunning();
                break;
            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                timerStatus = mSeatVentLeftTimer.isRunning();
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                timerStatus = mSeatVentRightTimer.isRunning();
                break;
            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                timerStatus = mSteeringTimer.isRunning();
                break;
            default:
                break;
        }
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "getTimerStatus timerStatus:" + timerStatus + " zone:" + zone);
        return timerStatus;
    }

    /**
     * @brief : Method to notify driver distraction status
     */
    private void notifyDriverDistractionStatus() {
        for (int index = ComfortSeatServiceConstants.INDEX_ZERO;
             index < mCallbacks.size(); index++) {
            IComfortSeatDataChangeNotify callback = mCallbacks.get(index);
            if (callback != null) {
                callback.notifyDriverDistractionStatus(mDistractionJudgementType, mDistractionValue);
            }
        }
    }
}
