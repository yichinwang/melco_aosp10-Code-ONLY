/**
 * @file VehicleControlsFormatter.java
 * @brief This class handles all the functionality related to Vehicle Controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static android.content.Context.MODE_PRIVATE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.TAG;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.EC_CFG_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.EC_CFG_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.INDEX_TWO;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.INITIAL_VALUE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.INITIAL_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.Tgwa1StatusReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.Tgwa1StatusSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport.ApplicationSupportManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyConstantPNet;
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioA2Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioA2StatusSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioA4Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioA4SettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioB3Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RadioB3SettingStatusRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.TelematicFd19Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.TelematicFd19SettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class handles all the functionality related to Vehicle controls feature.
 */
public class VehicleControlsFormatter implements IVehicleControlsFormatter {

    /**
     * Member variable to EC mirror status value 2.
     */
    private static final int EC_MIRROR_STATUS_VALUE_TWO = 2;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private ConcurrentHashMap<Integer, Integer> mPropertyValueMap = VehicleControlsValue.getInstance()
        .getControlValue();
    /**
     * Variable contains reference of LogUtility.
     */
    private final LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private PopupControlManager mPopupControlManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to store instance of VehicleSettingsManager.
     */
    private VsmServiceManager mVsmServiceManager;

    /**
     * Member variable to hold the instance of Body Control3 response structure.
     */
    private BodyCntrl3ResponseStructure mBodyCntrl3ResponseStructure;

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<IVehicleControlsDataChangeNotify> mCallbacks = new ArrayList<>();

    /**
     * Member variable to hold the instance of last request feature id.
     */
    private int mLastRequestFeatureId;

    /**
     * Member variable to hold the profile id
     */
    private String mAccountName;

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold Tire pressure working condition.
     */
    private int mTirePressureWorkingCondition = INVALID_INT_VALUE;

    /**
     * Member variable to hold Tire pressure unit value.
     */
    private int mTirePressureUnit = INVALID_INT_VALUE;

    /**
     * variable to save popup receipt id
     */
    private int mReceiptNumber = VehicleServiceConstants.DEFAULT_INT_VALUE;

    /**
     * Member variable to hold Front Tire placard pressure value.
     */
    private int mFrontTirePlacardPressure = INVALID_INT_VALUE;

    /**
     * Member variable to hold Rear Tire placard pressure value.
     */
    private int mRearTirePlacardPressure = INVALID_INT_VALUE;

    /**
     * Member variable to hold the sttaus of set tire pressure requested.
     */
    private boolean mIsSetTirePressureRequested = false;

    /**
     * Member variable to hold Bed Lowering status value.
     */
    private int mBedLoweringStatus = INVALID_INT_VALUE;

    /**
     * Member variable to hold the instance of PersonalAccountSettingsManager.
     */
    private PersonalAccountSettingsManager mPersonalAccountSettingsManager;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Member variable to hold the instance of ApplicationSupportManager
     */
    private ApplicationSupportManager mApplicationSupportManager;

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdMap = new PropertyConstantPNet()
        .propertyCfgMapConstant();

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value for PNET
     */
    private HashMap<Integer, Integer> mSubCmdMapPnet = new PropertyConstantPNet()
        .propertyCmdMapConstantPNet();


    /**
     * Member variable to hold the instance of Ack timer.
     */
    private Timer mAckTimer = new Timer(VehicleControlServiceConstants.CONTROL_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mAckTimer.stop();
            if (mPropertyValueMap != null && mPropertyValueMap.containsKey(mLastRequestFeatureId)) {
                handleAcknowledgeTimerNotify(mLastRequestFeatureId, mPropertyValueMap
                        .get(mLastRequestFeatureId));
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "VehicleControlsFormatter mPropertyValueMap not contain mLastRequestFeatureId: "
                                + mLastRequestFeatureId);
            }
            mLastRequestFeatureId = INITIAL_VALUE;
            exitLog();
        }
    };

    /**
     * Member variable to store instance of DDService Listener.
     */
    private IDdServiceListener mDdServiceListener = new IDdServiceListener() {
        @Override
        public void onJudgementValueReceived(int judgementType, int value) {
            TraceLog.log(Log.INFO, "VehicleControlsFormatter:",
                "onJudgementValueReceived:" + judgementType + ":" + value);
            if (judgementType == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                || judgementType == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) {

                if (value == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DD_POPUP_STATUS, value);
                    if (!mCallbacks.isEmpty()) {
                        for (int index = 0; index < mCallbacks.size(); index++) {
                            mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants
                                .Kind.DD_POPUP_ON_SHORTCUT_CONFIRM, value);
                        }
                    } else {
                        TraceLog.log(Log.INFO, "VehicleControlsFormatter:", "call back is null");
                    }
                    VehicleControlServiceManager.getInstance().updateShortcutItemStatus();
                } else if (value == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DD_POPUP_STATUS, value);
                    if (!mCallbacks.isEmpty()) {
                        for (int index = 0; index < mCallbacks.size(); index++) {
                            mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants
                                    .Kind.DD_POPUP_ON_SHORTCUT_CONFIRM, value);
                        }
                    } else {
                        TraceLog.log(Log.WARN, "VehicleControlsFormatter:new", "call back is null");
                    }
                    VehicleControlServiceManager.getInstance().updateShortcutItemEnableStatus();
                } else {
                    VehicleControlServiceManager.getInstance().updateShortcutItemEnableStatus();
                }

            }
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

            if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.WORKING_CONDITION) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_WORKING_CONDITION,
                    value);
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "working condition kind is invalid");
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
            if (kind == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_UNITS_PRESSURE,
                    value);
                mPropertyValueMap.put(kind, value);
            } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION
                || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                mPropertyValueMap.put(kind, value);
                TraceLog.log("notifyData:Kind- " + kind + " Value: " + value);
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyThirdrowHeadRestStatus(
                        kind, value);
                }
            } else {
                TraceLog.log("notifyData:Kind- " + kind + " Value: " + value);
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
            if (mUtil.isPNetArchitecture()) {
                if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.GW_C_I_13_SETTING_STATUS) {
                    mTirePressureWorkingCondition = value[INDEX_TWO];
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STFA_WORKING_CONDITION,
                        mTirePressureWorkingCondition);
                    notifyTirePressureWorkingCondition(mTirePressureWorkingCondition);
                } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.PSSM_A1_STATUS) {
                    setPowerSideStepStatus(value[1]);
                } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_I1_STATUS) {
                    setBodyCntrl3Command(value);
                } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS) {
                    updateGwLinCI2Status(value);
                } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I5_STATUS) {
                    setGwLinCI5Command(value);
                } else {
                    TraceLog.log("notifyData:Kind- " + kind);
                }
            } else {
                if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.BODY_CNTRL3_SETTING_STATUS) {
                    setBodyCntrl3Command(value);
                } else if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.GW_B_1_SETTING_STATUS) {
                    mTirePressureWorkingCondition = value[INITIAL_VALUE];
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STFA_WORKING_CONDITION,
                        mTirePressureWorkingCondition);
                    notifyTirePressureWorkingCondition(mTirePressureWorkingCondition);
                } else if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.GW_B_4_SETTING_STATUS) {
                    int frontTirePlacardPressure = mUtil.getConvertedByteValue(value[VehicleControlServiceConstants
                            .GWB_4_FT_TR_PLACARD_PRESS_BSM],
                        value[VehicleControlServiceConstants.GWB_4_FT_TR_PLACARD_PRESS_LSM]);
                    int rearTirePlacardPressure = mUtil.getConvertedByteValue(value[VehicleControlServiceConstants
                            .GWB_4_RR_TR_PLACARD_PRESS_BSM],
                        value[VehicleControlServiceConstants.GWB_4_RR_TR_PLACARD_PRESS_LSM]);

                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_FRONT_TIRE_PRESS_DATA,
                        frontTirePlacardPressure);
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_REAR_TIRE_PRESS_DATA,
                        rearTirePlacardPressure);

                    mFrontTirePlacardPressure = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TIRE_PRESSURE_FRONT_AXLE);
                    mRearTirePlacardPressure = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TIRE_PRESSURE_REAR_AXLE);

                    TraceLog.log(Log.INFO, TAG, "notifyData Tires Placard kind : " + kind
                        + " frontTirePlacardPressure : " + frontTirePlacardPressure
                        + " rearTirePlacardPressure : " + rearTirePlacardPressure
                        + " mFrontTirePlacardPressure : " + mFrontTirePlacardPressure
                        + " mRearTirePlacardPressure : " + mRearTirePlacardPressure);

                    int index = VsmServiceInterfaceConstants.PresetIndex.INVALID_INDEX;
                    if (frontTirePlacardPressure >= VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
                            frontTirePlacardPressure);
                        mFrontTirePlacardPressure = frontTirePlacardPressure;
                    }

                    if (rearTirePlacardPressure >= VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
                            rearTirePlacardPressure);
                        mRearTirePlacardPressure = rearTirePlacardPressure;
                    }
                    TraceLog.log(Log.INFO, TAG, "notifyData final data mFrontTirePlacardPressure : "
                        + mFrontTirePlacardPressure + " mRearTirePlacardPressure : " + mRearTirePlacardPressure);
                    if (frontTirePlacardPressure == mFrontTirePlacardPressure
                        || rearTirePlacardPressure == mRearTirePlacardPressure) {
                        notifyTirePlacardPressure(index, mFrontTirePlacardPressure, mRearTirePlacardPressure);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "not sending notifyData as same tires data received");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "notifyData NOT EXPECTED VALUE : " + kind);
                }
            }
            exitLog();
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
            TraceLog.log(Log.INFO, TAG, "VehiclePwrServiceListener  notifyAppStart received in VehicleControls");

            mVehicleCpuComManager.getControlsNotification();
            mVehiclePwrManager.notifyStartComplete();
            setPowerSideStepOnStart();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mVehicleCpuComManager.getControlsNotification();
            setPowerSideStepOnStart();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE)
                    && mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE)) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE,
                        VsmServiceInterfaceConstants.INVALID_VALUE);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE,
                        VsmServiceInterfaceConstants.INVALID_VALUE);
            }
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mVehicleCpuComManager.getControlsNotification();
            setPowerSideStepOnStart();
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
            if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL) {
                mPropertyValueMap.put(configConstant, value);
            }
            if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE) {
                TraceLog.log(Log.INFO, "VehicleControlsFormatter: ",
                    "Can architecure change value status: " + value);
                mPropertyValueMap.put(configConstant, value);
            }
            if (!mUtil.isDT25()) {
                if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE) {
                    mFrontTirePlacardPressure = value;

                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_FRONT_TIRE_PRESS_DATA,
                            mFrontTirePlacardPressure);

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
                            mFrontTirePlacardPressure);


                /*int index = VsmServiceInterfaceConstants.PresetIndex.INVALID_INDEX;
                notifyTirePlacardPressure(index, mFrontTirePlacardPressure, mPropertyValueMap.get(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE));*/
                    for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                         index++) {
                        mCallbacks.get(index).notifyStatus(
                                VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
                                mFrontTirePlacardPressure);
                    }
                }

                if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_MAX_LOAD_PRESSURE_REAR_TIRE) {
                    mRearTirePlacardPressure = value;

                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_REAR_TIRE_PRESS_DATA,
                            mRearTirePlacardPressure);

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
                            mRearTirePlacardPressure);
                /*int index = VsmServiceInterfaceConstants.PresetIndex.INVALID_INDEX;
                notifyTirePlacardPressure(index, mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TIRE_PRESSURE_FRONT_AXLE), mRearTirePlacardPressure);*/

                    for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                         index++) {
                        mCallbacks.get(index).notifyStatus(
                                VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
                                mRearTirePlacardPressure);
                    }
                }
            }

            if (configConstant == VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL, value);
                for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                     index++) {
                    mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL,
                        value);
                }
            }
            exitLog();
        }

        /**
         * @param configConstant : Config constant.
         * @param value          : Config value.
         * @brief Interface to notify the received config value.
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

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyData(int kind, int value) {
            entryLog();

            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param data : Telematic data.
         */
        @Override
        public void notifyData(int kind, byte[] data) {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_IPC_NOTIFY_DATA,
                    kind);
            if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS) {
                if (data.length > IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE) {
                    int tirePressureUnit = data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE];
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_IPC_NOTIFY_UNITS_PRESS,
                            tirePressureUnit);
                    if (mTirePressureUnit != tirePressureUnit) {
                        mTirePressureUnit = tirePressureUnit;
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, mTirePressureUnit);
                        for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                             index++) {
                            mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                                    mTirePressureUnit);
                        }
                    }
                }
            } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT) {
                    int tirePressureUnit = data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT];
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_IPC_NOTIFY_UNITS_PRESS_WL,
                            tirePressureUnit);
                    if (mTirePressureUnit != tirePressureUnit) {
                        mTirePressureUnit = tirePressureUnit;
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, mTirePressureUnit);
                        for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                             index++) {
                            mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                                    mTirePressureUnit);
                        }
                    }
                }
            } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23) {
                /*The condition check is based on placeholder variable. make appropriate changes
                when ipc patch is created
                The length should be greater than 31 and index for value is 30*/
                if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.BED_LOWERING_MODE) {
                    TraceLog.log(Log.WARN, TAG,
                            "notifyData bedLoweringstatus data length : " + data.length);
                    int bedLoweringStatus = data[IpcManagerConstants.IpcVehicleSettingWL23Index.BED_LOWERING_MODE];
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_BED_LOWERING_MODE_STATUS,
                            bedLoweringStatus);
                    if (mBedLoweringStatus != bedLoweringStatus) {
                        TraceLog.log(Log.WARN, TAG, "notifyData previous bedLoweringstatus : "
                                + mBedLoweringStatus);
                        mBedLoweringStatus = bedLoweringStatus;
                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE, mBedLoweringStatus);

                        if (!mAckTimer.isRunning()) {
                            TraceLog.log(Log.WARN, TAG, "notifyData new bedLoweringstatus "
                                    + mBedLoweringStatus);
                            for (int index = VehicleControlServiceConstants.INITIAL_VALUE;
                                 index < mCallbacks.size(); index++) {
                                mCallbacks.get(index).notifyBedLoweringModeStatus(mBedLoweringStatus);
                                mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants
                                                .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                                        mBedLoweringStatus);
                            }
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "notifyData NOT EXPECTED kind : " + kind);
            }
            exitLog();
        }
    };

    /**
     * @brief VehicleControlsFormatter default constructor
     */
    public VehicleControlsFormatter() {
        entryLog();
        mPersonalAccountSettingsManager
            = PersonalAccountSettingsManager.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mVsmServiceManager = VsmServiceManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mBodyCntrl3ResponseStructure = new BodyCntrl3ResponseStructure();
        exitLog();
    }

    /**
     * @param context : Context.
     * @brief Method to set application context.
     */
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        subscribeVehicleConfigListener();
        subscribeVehiclePwrListener();
        subscribeCpuComListener();
        subscribeIpcListener();
        subscribeDdListener();
        subscribePopupControlListener();
        mPersonalAccountSettingsManager.addVehicleControlPersonalAccountListener(this);

        mApplicationSupportManager = ApplicationSupportManager.getInstance();
        mApplicationSupportManager.setContext(mContext);
        exitLog();
    }

    /**
     * @param listener : Instance of IVehicleControlsDataChangeNotify.
     * @brief Method to subscribes the listener of IVehicleControlsDataChangeNotify.
     */
    public void subscribeControlsDataChangeListener(IVehicleControlsDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            TraceLog.log("ControlsFormatListener is null");
        }
        exitLog();
    }

    /**
     * @param listener : Instance of IVehicleControlsDataChangeNotify.
     * @brief Method to unsubscribe the listener of IVehicleControlsDataChangeNotify.
     */
    public void unsubscribeControlsDataChangeListener(IVehicleControlsDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "Invalid ControlsServiceListener");
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for VehiclePwrManager notification.
     */
    private void subscribeVehicleConfigListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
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
     * @brief Method to subscribe to the listeners of Ipc.
     */
    public void subscribeIpcListener() {
        entryLog();
        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
        mIpcInterfaceManager.bindIpcManagerService(mContext);
        exitLog();
    }

    /**
     * @return Instance of TelematicSettingReq
     * @brief Method to get the TelematicsSettingRequest
     */
    public TelematicSettingReq getTelematicSettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = mVsmServiceManager.getTelemtaicSettingReq();
        telematicSettingReq.setEcMirrorStatus((byte) ((int) mPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)));
        telematicSettingReq.setTireFillAlert((byte) ((int) mPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT)));
        log(Log.INFO, VehicleControlServiceConstants.TAG, "Telematic Request...");
        exitLog();
        return telematicSettingReq;
    }

    /**
     * @param optionId : feature id.
     * @param status   : status value.
     * @brief Method to handle notify status on Acknowledge timer finished.
     */
    private void handleAcknowledgeTimerNotify(int optionId, int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG,
            "send not changed request, as we didn't acknowledgement with in 30sec");
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_ACK_TIMER_NOTIFY,
            optionId);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_ACK_TIMER_NOTIFY_VALUE,
            status);
        switch (optionId) {
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyEcMirrorStatus(status);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyBedLoweringModeStatus(status);
                    mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE, status);
                }
                break;
            default:
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyStatus(optionId, status);
                }
                break;
        }
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the Body Control3 status notification.
     */
    public void setBodyCntrl3Command(byte[] data) {
        entryLog();
        int position = INITIAL_VALUE;
        if (mUtil.isPNetArchitecture()) {
            position = VehicleControlServiceConstants.BodyCntrl3DataPosition.EC_MIRROR_PNET_STATUS;
        } else {
            position = VehicleControlServiceConstants.BodyCntrl3DataPosition.EC_MIRROR_STATUS;
        }
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_EC_MIRROR_DATA,
            data[position]);
        if ((data[position] == VsmServiceInterfaceConstants.EpbMaintenanceMode.OFF
            || data[position] == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON
            || data[position] == EC_MIRROR_STATUS_VALUE_TWO)
            && data[position] != mBodyCntrl3ResponseStructure.getEcMirrorStatus()) {
            mBodyCntrl3ResponseStructure.setEcMirrorStatus(data[position]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                .EC_MIRROR_STATUS, (int) data[position]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .EC_MIRROR_STATUS, (int) data[position]);
            log(Log.INFO, VehicleControlServiceConstants.TAG, "setBodyCntrl3Command()"
                + (int) data[position]);
            if (!mAckTimer.isRunning()) {
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyEcMirrorStatus((int) data[position]);
                }
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Acknowledgement timer is running");
            }
        }
        exitLog();
    }


    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the Body Control3 status notification.
     */
    public void setGwLinCI5Command(byte[] data) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_BED_LOWERING_MODE_STATUS,
            data[VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]);
        if ((data[VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]
            == VehicleControlServiceInterfaceConstants.BedLoweringModeStatus.OFF
            || data[VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]
            == VehicleControlServiceInterfaceConstants.BedLoweringModeStatus.ON)) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                (int) data[VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]);

            if (!mAckTimer.isRunning()) {
                for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                     index < mCallbacks.size(); index++) {
                    mCallbacks.get(index).notifyBedLoweringModeStatus((int) data[
                        VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]);
                    mCallbacks.get(index).notifyStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                        (int) data[VehicleControlServiceConstants.GwLinCI5DataPosition.BDL_ENBL]);
                }
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Acknowledgement timer is running");
            }
        }
        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the PSSMA_A1 status notification.
     */
    public void setPowerSideStepStatus(byte data) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_EC_MIRROR_DATA,
            data);
        SharedPreferences pref = mContext.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        if (data == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
            || data == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION, INITIAL_VALUE_ONE);
            editor.putInt(VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_STATUS,
                VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING);
            editor.putInt(VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_WORKING_CONDITION,
                INITIAL_VALUE_ONE);
            for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                 index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                    VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING);
            }

        } else if (data == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_DEPLOYING
            || data == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_DEPLOYED
            || data == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_IP_STATE) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_DEPLOYED);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION, INITIAL_VALUE_ONE);
            editor.putInt(VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_STATUS,
                VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_DEPLOYED);
            editor.putInt(VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_WORKING_CONDITION,
                INITIAL_VALUE_ONE);
            for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                 index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                    VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_DEPLOYED);
            }
        } else if (data == VsmServiceInterfaceConstants.PowerSideStepStatus.RESERVED_ZERO
            || data == VsmServiceInterfaceConstants.PowerSideStepStatus.RESERVED_SIX
            || data == VsmServiceInterfaceConstants.PowerSideStepStatus.SNA) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION,
                VsmServiceInterfaceConstants.PowerSideStepStatus.SNA);
            editor.putInt(VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_WORKING_CONDITION,
                VsmServiceInterfaceConstants.PowerSideStepStatus.SNA);
            for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                 index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                    VsmServiceInterfaceConstants.PowerSideStepStatus.SNA);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "POWER SIDE STEP NOT EXPECTED VALUE : " + (int) data);
        }
        editor.commit();
        exitLog();
    }

    /**
     * @param status : value of the Power Side Step status.
     * @brief Method to the set Power Side Step status.
     */
    public void setPowerSideStepStatus(int status, boolean timeout) {
        entryLog();
        RadioA2Request radioA2Request = new RadioA2Request();
        radioA2Request.setPowerSideStepReq((byte) status);
        mVehicleCpuComManager.sendCommand(new RadioA2StatusSettingRequest(radioA2Request));
        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_LIN_C_I2_STATUS status
     */
    private void updateGwLinCI2Status(byte[] data) {
        TraceLog.entryLog();
        if (data[VehicleControlServiceConstants.GwLinCI2DataPosition.PRESSURE_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VehicleControlServiceConstants.GwLinCI2DataPosition.PRESSURE_UNIT) {
            int tirePressureUnit = data[VehicleControlServiceConstants.GwLinCI2DataPosition.PRESSURE_UNIT];
            if (mTirePressureUnit != tirePressureUnit) {
                mTirePressureUnit = tirePressureUnit;
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, mTirePressureUnit);
                for (int index = VehicleControlServiceConstants.INITIAL_VALUE; index < mCallbacks.size();
                     index++) {
                    mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                        mTirePressureUnit);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify working condition.
     */
    public void notifyWorkingCondition(int kind, int status) {
        entryLog();
        for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
             index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyWorkingCondition(kind, status);
        }
        exitLog();
    }

    /**
     * @brief Method to notify STFA working condition.
     */
    public void notifyTirePressureWorkingCondition(int status) {
        entryLog();
        for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
             index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyTirePressureWorkingCondition(status);
        }
        exitLog();
    }

    /**
     * @brief Method to notify tire placard pressure.
     */
    public void notifyTirePlacardPressure(int index, int frontPlacardPressure, int rearPlacardPressure) {
        entryLog();
        for (int i = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
             i < mCallbacks.size(); i++) {
            mCallbacks.get(i).notifyPlacardTirePressure(index,
                new PlacardTirePressure(frontPlacardPressure, rearPlacardPressure));
        }
        exitLog();
    }

    /**
     * @param settingId    : setting id to store in Profile Db.
     * @param settingValue : setting value to respective id to store in Db.
     * @brief Method to insert values in Profile DB using Personal Account Manager.
     */
    private void insertDataToProfileDb(int settingId, int settingValue) {
        entryLog();
        mPersonalAccountSettingsManager.setDataToPersonalAccountDb(settingId, settingValue);
        exitLog();
    }

    /**
     * @param kind  : Setting Kind value.
     * @param value : Setting value.
     * @brief Method to send CFG request.
     */
    private void sendCfgRequest(int kind, int value) {
        if (mSubCmdMapPnet.containsKey(kind)) {
            TraceLog.log(Log.INFO, "sendCfgRequest", "Kind:" + kind + "val" + value);
            int actualValue = mUtil.getActualValue(kind, value);
            sendCfgSettingsRequest(kind, actualValue);
        } else {
            TraceLog.log(Log.INFO, "Kind is not in cfg map", "Kind:" + kind);
        }
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request
     */
    private void sendCfgSettingsRequest(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC4_REQ,
            new Integer[]{settingId, settingValue});
        //ToDo :-Start timer here
        //ToDo Create object for CFG request POJO class to fill data in each byte position
        //ToDo Create object of CFG request class that extends AbstractCommand and set values.
        //ToDo Send Command
        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(mCfgFeatureIdMap.get(settingId).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        exitLog();
    }


    /**
     * @param status : value of the EC Mirror status.
     * @brief Method to the notify Ec Mirror status notification.
     */
    public void setEcMirrorStatus(int status) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_EC_MIRROR_STATUS,
            status);
        if (mUtil.isPNetArchitecture()) {

            if (mUtil.isCfgRequest(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)) {
                int statusCfg = INITIAL_VALUE;
                if (status == INITIAL_VALUE) {
                    statusCfg = EC_CFG_VALUE_ONE;
                } else {
                    statusCfg = EC_CFG_VALUE_TWO;
                }
                mLastRequestFeatureId = VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS;
                mAckTimer.start();
                sendCfgRequest(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS, statusCfg);
                TraceLog.log(Log.INFO, "VehicleControlsFormatter", "CFG Request..." + statusCfg);
            }

        } else {
            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE) {
                mVsmServiceManager.setStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS, status);
            } else if (mUtil.isDT25()) {
                mLastRequestFeatureId = VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS;
                mAckTimer.start();
            } else {
                mLastRequestFeatureId = VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS;
                TelematicSettingReq telematicSettingReq = mVsmServiceManager.getTelemtaicSettingReq();
                telematicSettingReq.setEcMirrorStatus((byte) status);
                mVehicleCpuComManager.sendCommand(
                        new TelematicsVehicleSettingRequest(telematicSettingReq, mPropertyValueMap
                                .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)));
                mAckTimer.start();
            }

            mVehicleCpuComManager.sendCommand(new TelematicVehicleSetupBh((byte) status));
        }
        exitLog();
    }

    /**
     * @param status : value of the Bed Lowering Mode status.
     * @brief Method to the set Bed Lowering Mode status.
     */
    public void setBedLoweringModeStatus(int status) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_BED_LOWERING_MODE_STATUS,
                status);
        mLastRequestFeatureId = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE;
        if (mUtil.isPNetArchitecture()) {
            TraceLog.log(Log.WARN, "VehicleControlsFormatter", "PNet Bed lowering status" + status);
            mAckTimer.start();
            sendCfgRequest(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE, status);
        } else {
            if (mUtil.isDT25()) {
                TelematicFd19Request telematicFd19Request = new TelematicFd19Request();
                telematicFd19Request.setBedLoweringStatus((byte) status);
                TelematicFd19SettingRequest telematicFd19SettingRequest =
                        new TelematicFd19SettingRequest(telematicFd19Request);
                mAckTimer.start();
                mVehicleCpuComManager.sendCommand(telematicFd19SettingRequest);
                TraceLog.log(Log.WARN, "VehicleControlsFormatter", "DT25 Bed lowering status" + status);
            }
        }
        exitLog();
    }


    /**
     * @param status : value of the Third Row HeadRest status.
     * @brief Method to the set Third Row HeadRest status.
     */
    public void setThirdRowHeadRestStatus(int status, boolean timeout) {
        entryLog();
        Tgwa1StatusReq tgwA1Request = new Tgwa1StatusReq();
        TraceLog.log("setThirdRowHeadRestStatus " + status);
        tgwA1Request.setThirdHeadRestReq((byte) status);
        Tgwa1StatusSettingRequest tgwa1StatusSettingRequest = new Tgwa1StatusSettingRequest();
        tgwa1StatusSettingRequest.assignRequestData(tgwA1Request);
        mVehicleCpuComManager.sendCommand(tgwa1StatusSettingRequest);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST, status);
        SharedPreferences pref = mContext.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(VehicleControlServiceConstants.SharedPref.THIRD_ROW_HEAD_REST, status);
        editor.commit();
        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST, status);
        notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST, status);
        exitLog();
    }

    /**
     * @param status : Kind value
     * @brief set Thirdrow Headrest status
     */

    public void setThirdRowHeadRestStatus(int status) {
        entryLog();
        RadioB3Request radioB3Request = new RadioB3Request();
        TraceLog.log("setThirdRowHeadRestStatus " + status);
        radioB3Request.setThirdHeadRestReq((byte) VsmServiceConstants.FIRST_INDEX);
        RadioB3SettingStatusRequest radioB3StatusSettingRequest = new RadioB3SettingStatusRequest();
        radioB3StatusSettingRequest.assignRequestData(radioB3Request);
        mVehicleCpuComManager.sendCommand(radioB3StatusSettingRequest);
        TraceLog.log("send command for thirdrow headrest " + radioB3StatusSettingRequest.data);
        exitLog();

    }

    /**
     * @param controlId : controlId.
     * @param favStatus : favStatus.
     * @brief Method to the set camera favorite status.
     */
    public void setCameraFavoriteStatus(int controlId, boolean favStatus) {
        entryLog();

        if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
            mAccountName = String.valueOf(PersonalAccountSettingsManager.getInstance().getAccountId());
            // Shared pref for getting vehicle favorite pref file
            TraceLog.log(Log.WARN, VehicleControlServiceConstants.TAG, "Account ID " + mAccountName);
            SharedPreferences pref = mContext.getSharedPreferences(
                VehicleControlServiceConstants.VEHICLE_FAVORITE_PREFS_FILE, MODE_PRIVATE);
            Map<String, ?> stringFavoriteMap = null;
            stringFavoriteMap = pref.getAll();

            if (null != stringFavoriteMap && stringFavoriteMap.containsKey(mAccountName)) {
                // to check Profile id present in the hashmap
                Set<String> favoriteCamList = new HashSet<String>(pref.getStringSet(mAccountName,
                        new HashSet<String>()));

                //favoriteCamList = (Set<String>) stringFavoriteMap.get(String.valueOf(mAccouentId));
                if (favoriteCamList.size() > VehicleServiceConstants.INITIAL_VALUE) {
                    if (favStatus) {
                        if (!favoriteCamList.contains(String.valueOf(controlId))) {
                            favoriteCamList.add(String.valueOf(controlId));
                            //stringFavoriteMap.put(String.valueOf(mAccountName), favoriteCamList);
                        }
                    } else {
                        // to check Profile id present in the hashmap
                        if (favoriteCamList.contains(String.valueOf(controlId))) {
                            favoriteCamList.remove(String.valueOf(controlId));
                            //stringFavoriteMap.put(String.valueOf(mAccountName), favoriteCamList);
                        }
                    }
                    addFavoriteData(pref, mAccountName, favoriteCamList);
                } else {
                    if (favStatus) {
                        Set<String> controlList = new HashSet<>();
                        controlList.add(String.valueOf(controlId));
                        addFavoriteData(pref, mAccountName, controlList);
                    }
                }

            } else {
                if (favStatus) {
                    Set<String> controlList = new HashSet<>();
                    controlList.add(String.valueOf(controlId));
                    addFavoriteData(pref, mAccountName, controlList);
                }
            }

        } else {

            String packageId = mUtil.getCameraPackageName(controlId);
            if (null != packageId) {
                mApplicationSupportManager.setApplicationFavoriteStatus(packageId, favStatus);
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "VCF setCameraFavoriteStatus() CameraId : "
                    + controlId + "packageId : " + packageId + "favStatus : " + favStatus);
            } else {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "setCameraFavoriteStatus() Camera PackageId is null");
            }
        }
        exitLog();
    }

    /**
     * @param preferences : preference
     * @param favoriteSet : favourite set
     * @brief : this method is used to add favourite data.
     */
    private void addFavoriteData(SharedPreferences preferences, String profileId,
                                 Set<String> favoriteSet) {
        if (preferences != null) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.remove(profileId);
            editor.putStringSet(profileId, favoriteSet);
            editor.commit();
        } else {
            TraceLog.log(Log.WARN, "VehiclecontrolsFormatter:", "Pref null");
        }
    }

    /**
     * @param cameraId : cameraId.
     * @return boolean : camera favorite status
     * @brief Method to the get camera favorite status from App Drawer.
     */
    public boolean getCameraFavoriteStatus(int cameraId) {
        entryLog();
        exitLog();
        boolean favStatus = false;
        String packageId = mUtil.getCameraPackageName(cameraId);
        if (null != packageId) {
            favStatus = mApplicationSupportManager.getApplicationFavoriteStatus(mUtil.getCameraPackageName(cameraId));
        } else {
            TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                "getCameraFavoriteStatus() Camera PackageId is null");
        }
        return favStatus;
    }

    /**
     * @param value : value of the tire pressure.
     * @brief Method to the set the tire pressure value to V-CPU.
     */
    public int setTirePressureValue(TirePressureValue value, boolean saveToDb) {
        entryLog();
        int index = 0;
        mIsSetTirePressureRequested = true;
        int stfaFtAlertPsi = getPressureInPsi(value.getFrontAxle());
        int stfaRrAlertPsi = getPressureInPsi(value.getRearAxle());
        TraceLog.log(Log.INFO, "VehicleControlsFormattor: ",
            "setTirePressureValue() : isPnetArchitecture:" + mUtil.isPNetArchitecture());
        if (mUtil.isPNetArchitecture()) {
            RadioA4Request radioA4Request = new RadioA4Request();
            radioA4Request.setStfaFtAlertPress((byte) stfaFtAlertPsi);
            radioA4Request.setStfaRrAlertPress((byte) stfaRrAlertPsi);
            mVehicleCpuComManager.sendCommand(new RadioA4SettingRequest(radioA4Request));
        } else {
            TelematicFd1Request telematicFd1Request = new TelematicFd1Request();
            telematicFd1Request.setStfaFtAlertPress((byte) stfaFtAlertPsi);
            telematicFd1Request.setStfaRrAlertPress((byte) stfaRrAlertPsi);

            if (mUtil.isWL23() || mUtil.isDT25()) {
                byte[] telematicFd1SettingData = new byte[]{telematicFd1Request.getStfaFtAlertPress(),
                        telematicFd1Request.getStfaRrAlertPress()};
                mIpcInterfaceManager.setTelematicSettingStatusByteRequest(
                        VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_ALERT_PRESS_WL23,
                        IpcManagerConstants.RequestType.TELEMATIC_FD_1, telematicFd1SettingData);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE,
                        stfaFtAlertPsi);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE,
                        stfaRrAlertPsi);
            } else {
                mVehicleCpuComManager.sendCommand(new TelematicFd1SettingRequest(telematicFd1Request));
            }
        }
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_SET_FRONT_TIRE_PRESSURE,
                stfaFtAlertPsi);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_SET_REAR_TIRE_PRESSURE,
                stfaRrAlertPsi);

        if (saveToDb) {
            index = insertPlacardPressureToDb(value.getFrontAxle(), value.getRearAxle());
        } else {
            index = INVALID_INT_VALUE;
        }
        exitLog();
        return index;
    }

    /**
     * @param pressure pressure value.
     * @return : converted tire pressure value into Kpa
     * @brief Method to convert Tire Pressure to Kpa.
     */
    public int getPressureInPsi(int pressure) {
        float convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, " pressure : "
            + pressure + " psi convertedPressure : " + convertedPressure);
        return Math.round(convertedPressure);
    }

    /**
     * @param controlId : controlId of item.
     * @param widgetId  : widgetId of shortCut.
     * @brief Method to the save the short cut value to personal profile DB.
     */
    public void saveShortCut(int controlId, int widgetId) {
        entryLog();
        mPropertyValueMap.put(controlId, widgetId);
        mPersonalAccountSettingsManager.setIsNeedToUpdateShortcutFromProfile(false);
        insertDataToProfileDb(controlId, widgetId);
        exitLog();
    }

    /**
     * @param controlId : controlId of item.
     * @brief Method to delete the shortcut saved in profile db.
     */
    public void deleteShortCut(int controlId) {
        entryLog();
        insertDataToProfileDb(controlId, VsmServiceInterfaceConstants.INVALID_VALUE);
        mPropertyValueMap.put(controlId, VsmServiceInterfaceConstants.INVALID_VALUE);
        exitLog();
    }

    /**
     * @param index : index of the tire pressure preset.
     * @brief Method to the set the tire pressure value to V-CPU.
     */
    public PlacardTirePressure deleteTirePressureValue(int index) {
        entryLog();
        PlacardTirePressure placardTirePressure = null;
        if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_1) {
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            placardTirePressure = new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        } else if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_2) {
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            placardTirePressure = new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        } else {
            TraceLog.log(Log.INFO, TAG, "NOT EXPECTED VALUE : " + index);
        }
        exitLog();
        return placardTirePressure;
    }

    /**
     * @return boolean : Controls tab availability
     * @brief Method to get availability of controls
     */
    public boolean getControlsTabAvailability() {
        boolean status = VehicleControlServiceInterfaceConstants.FALSE;
        int vehicleConfig = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        if (mPropertyValueMap.contains(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION)) {
            vehicleConfig = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
        }
        if (mPropertyValueMap.contains(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
            vehicleConfig = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        }
        log(" Vehicle Config model " + vehicleConfig);
        if (vehicleConfig != VsmServiceInterfaceConstants.INITIAL_VALUE
            && vehicleConfig != VsmServiceInterfaceConstants.VehicleLineConfiguration.TORO
            && vehicleConfig != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
            status = true;
        }
        return status;
    }

    /**
     * @return int : working status.
     * @brief Method to get Tire pressure working condition.
     */
    public int getTirePressureWorkingCondition() {
        entryLog();
        exitLog();
        return mTirePressureWorkingCondition;
    }

    /**
     * @return boolean : availability status.
     * @brief Method to get Tire pressure availability status.
     */
    public boolean getTirePressureAvailability() {
        entryLog();
        exitLog();
        return FeatureSetServiceManager.getInstance().isControlFunctionAvailable(
            VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT);
    }

    /**
     * @return boolean : camera availability status.
     * @brief Method to get camera tab availability status.
     */
    public boolean getCameraTabFuncAvailability() {
        entryLog();
        exitLog();
        return FeatureSetServiceManager.getInstance().isCameraTabFunctionalityAvailable(
            FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId());
    }

    /**
     * @brief : This method is used to close DD popup.
     */
    public void dismissDdPopupInShortcut() {
        if (mPopupControlManager != null) {
            mPopupControlManager.dismissDdPopupInShortcut();
        }
    }

    /**
     * @brief : This method is used to show DD popup.
     */
    public void showDdPopupInShortcut() {
        AudioManager audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

        views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, Utils
                        .getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.POPUP_CONTENT_DATA));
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
        reqInfo.setShowPriority(VehicleServiceConstants.DD_POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);

        int[] ids = {R.id.button_one, R.id.image_view_icon_close};
        reqInfo.setOperationEnabled(true);
        reqInfo.setOperationEnabledParts(ids);
        reqInfo.setCanceledOnTouchOutside(true);
        mReceiptNumber = mPopupControlManager
                .show(VehicleServiceConstants.PopUpId.SHORTCUT_DD_POPUP, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(onClickIntent);
        intentList.add(onClickIntent2);
        if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFormatter:", "Invalid Receipt no");
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
        }
    }

    /**
     * @param kind  : Kind value
     * @param value : Setting value
     * @brief Notify status for requested property
     */
    @Override
    public void notifyStatus(int kind, int value) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STATUS_KIND,
            kind);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STATUS_VALUE,
            value);
        mPropertyValueMap.put(kind, value);
        if (mCallbacks != null) {
            for (int index = 0; index < mCallbacks.size(); index++) {
                if (kind != VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                    mCallbacks.get(index).notifyStatus(kind, value);
                } else {
                    mCallbacks.get(index).notifyEcMirrorStatus(value);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief : This Method is used for subscribe the dd listener.
     */
    @Override
    public void subscribeDdListener() {
        entryLog();
        DdControlManager.getInstance().subscribeDdListener(mDdServiceListener);
        exitLog();
    }

    /**
     * Method to update Tire Pressure value to Db
     *
     * @param frontTirePlacardPressure : Front axle tire pressure
     * @param rearTirePlacardPressure  : Rear axle tire pressure
     */
    private int insertPlacardPressureToDb(int frontTirePlacardPressure, int rearTirePlacardPressure) {
        int index = INVALID_INT_VALUE;
        if (mIsSetTirePressureRequested) {
            mIsSetTirePressureRequested = false;
            if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1)
                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1)
                == VehicleControlServiceInterfaceConstants.INVALID_VALUE) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
                    frontTirePlacardPressure);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
                    rearTirePlacardPressure);
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
                    frontTirePlacardPressure);
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
                    rearTirePlacardPressure);
                index = VsmServiceInterfaceConstants.PresetIndex.PRESET_1;

            } else if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2)
                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2)
                == VehicleControlServiceInterfaceConstants.INVALID_VALUE) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
                    frontTirePlacardPressure);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                    rearTirePlacardPressure);
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
                    frontTirePlacardPressure);
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                    rearTirePlacardPressure);
                index = VsmServiceInterfaceConstants.PresetIndex.PRESET_2;
            } else {
                TraceLog.log(Log.INFO, TAG,
                    "insertPlacardPressureToDb NOT EXPECTED VALUE ");
            }
        }
        return index;
    }

    /**
     * @brief Method to set Power Side Step state on start & restart.
     */
    public void setPowerSideStepOnStart() {
        entryLog();
        SharedPreferences pref = mContext.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, MODE_PRIVATE);
        int powerSideStepStatus = pref.getInt(
            VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_STATUS, INITIAL_VALUE);
        int powerSideStepWorkingCondition = pref.getInt(
            VehicleControlServiceConstants.SharedPref.POWER_SIDE_STEP_STATUS, INITIAL_VALUE);
        setPowerSideStepStatus((byte) powerSideStepStatus);
        if (powerSideStepWorkingCondition == VsmServiceInterfaceConstants.PowerSideStepStatus.SNA) {
            for (int index = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                 index < mCallbacks.size(); index++) {
                mCallbacks.get(index).notifyStatus(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_POWER_SIDE_STEP, VehicleControlServiceConstants.CONSTANT_VALUE_EIGHT);
            }
        }
        int thirdRowHeadRest = pref.getInt(
            VehicleControlServiceConstants.SharedPref.THIRD_ROW_HEAD_REST, INITIAL_VALUE);
        TraceLog.log("shared_preference_value: " + thirdRowHeadRest);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST, thirdRowHeadRest);
        notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST, thirdRowHeadRest);
        exitLog();
    }

    /**
     * @brief Method to check shortcut is saved for current profile.
     * @param controlId : Control Id of item
     */
    public boolean isShortcutSavedForCurrentProfile(int controlId) {
        entryLog();
        boolean isAvailable = false;
        if (mPropertyValueMap.containsKey(controlId)
            && mPropertyValueMap.get(controlId) != VsmServiceInterfaceConstants.INVALID_VALUE) {
            isAvailable = true;
        } else {
            TraceLog.log(Log.WARN, "vehiclecontrolsformatter",
                "isShortcutSavedForCurrentProfile() else");
        }
        TraceLog.log(Log.WARN, "vehiclecontrolsformatter",
            "isShortcutSavedForCurrentProfile() called" + controlId + "available" + isAvailable);
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_IS_SHORTCUT_SAVED_FOR_CURRENT_PROFILE,
                "controlid : " + controlId + " available : " + isAvailable);
        exitLog();
        return  isAvailable;
    }

}
