package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.comfortseat.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IIpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.normalrvc.NormalRvcServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount.PersonalAccountServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.preferancemanager.SharedPreferenceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.tbm.TbmServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vehiclecontrol.VehicleControlManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vsm.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class IpcManagerFormatter implements IIpcManagerFormatter, IIpcCpuComServiceListener {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<IIpcFormatDataChangeNotify> mCallbacks = new
            ArrayList<>();
    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private Map<Integer, Integer> mPropertyValueMap;

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value
     */
    private HashMap<Integer, Integer> mSubCmdMap = PropertyCmdConstant.getInstance()
            .getPropertyValue();

    /**
     * Member variable to hold the current Telematic Kind whose value is requested to change
     */
    private int mTelematicKind = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Telematic kind which is requested to change
     */
    private int mTelematicValue = IpcManagerConstants.INVALID_VALUE;


    /**
     * Member variable to hold the value of mInvalidKindMsg
     */
    private String mInvalidKindMsg = "Invalid Telematic Kind ";

    /**
     * Member variable to hold the instance of TelematicsIpcSettingRequest
     */
    private TelematicsIpcSettingRequest mTelematicsVehicleSettingRequest;

    /**
     * Member variable to hold the instance of TelematicsIpcSettingRequest
     */
    private TelematicsIpcSettingRequestWl mTelematicsVehicleSettingRequestWl;

    /**
     * Member variable to hold the instance of TelematicsIpcSetting2Request
     */
    private TelematicsIpcSetting2Request mTelematicsVehicleSetting2Request;


    /**
     * Member variable to hold the instance of TelematicsIpcSetting3Request
     */
    private TelematicIpcSetting3Request mTelematicIpcSetting3Request;


    /**
     * Member variable to hold the instance of TelematicsIpcSetting4Request
     */
    private TelematicIpcSetting4Request mTelematicIpcSetting4Request;


    /**
     * Member variable to store instance of IpcServiceCpuComManager.
     */
    private IpcServiceCpuComManager mIpcServiceCpuComManager;

    /**
     * instance of Util
     */
    private Util mUtil = Util.getInstance();

    /**
     * Member variable to store Context of IpcManagerService.
     */
    private Context mContext;

    /**
     * Instance of IpcCpuComServiceListener class.
     */
    private IpcCpuComServiceListener mIpcCpuComListener;


    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager;

    /**
     * Integer value to hold the value of number of IPC Setting Reception
     */
    private int mTelematicReceptionCount = IpcServiceManagerConstants.DEFAULT_INT_VALUE;


    /**
     * Integer value to hold the value of number of No_ACK_Required count
     */
    private int mNoAckRequiredCount = IpcServiceManagerConstants.DEFAULT_INT_VALUE;

    /**
     * Instance of VehicleControlManager
     */
    private VehicleControlManager mVehicleControlManager;

    /**
     * Instance of SystemSettingManager
     */
    private SystemSettingManager mSystemSettingManager;

    /**
     * Instance of ComfortSeatServiceManager
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Instance of PersonalAccountServiceManager
     */
    private PersonalAccountServiceManager mPersonalAccountServiceManager;

    /**
     * Member variable to hold the first response received value.
     */
    private boolean mIsFirstResponseRec = false;

    /**
     * Instance of TbmServiceManager.
     */
    private TbmServiceManager mTbmServiceManager;


    /**
     * Instance of VSM ServiceManager
     */
    private VsmServiceManager mVsmServiceManager;

    /**
     * Instance of FeatureSetServiceManager
     */
    private FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Instance of SharedPreferenceManager
     */
    private SharedPreferenceManager mPreferanceManager;



    /**
     * Variable to hold the value of DRL availability.
     */
    private boolean mIsDayTimeRunningLightAvailable;

    /**
     * Member variable to hold the instance of TelematicsIpcSettingRequestDt25 TELEMATIC_FD_1
     */
    private TelematicsIpcSettingRequestDt25 mTelematicsVehicleSettingRequestDt25;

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
            String vehicleModel = mUtil.getVehicleModelName();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_APP_START_RECEIVED, vehicleModel);
            if (mUtil.isVehicleDt25()) {
                mPropertyValueMap = PropertyValueConstant.getInstance()
                        .getPropertyValue();
                mPreferanceManager = SharedPreferenceManager.getInstance(mContext);
                loadStoredValue();
            }
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            String vehicleModel = mUtil.getVehicleModelName();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_APP_RE_START_RECEIVED, vehicleModel);
            if (mUtil.isVehicleDt25()) {
                mPropertyValueMap = PropertyValueConstant.getInstance()
                        .getPropertyValue();
                mPreferanceManager = SharedPreferenceManager.getInstance(mContext);
                loadStoredValue();
            }
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_APP_STOP_RECEIVED);
            if (mUtil.isVehicleDt25()) {
                mTelematicKind = IpcManagerConstants.INVALID_VALUE;
                mPropertyValueMap = PropertyValueConstant.getInstance()
                        .getPropertyValue();
                mPreferanceManager = SharedPreferenceManager.getInstance(mContext);
                saveDataToPreference();
            }
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            String vehicleModel = mUtil.getVehicleModelName();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_APP_RESUME_RECEIVED, vehicleModel);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Telematic HMI Timer used to notify Telematic property value
     */
    private Timer mHmiTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT_MX_BEV) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mHmiTimer.stop();
            mUtil.setIsTelematicAckReceived(true);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(), IpcManagerConstants.IpcRequestResult.FAILURE);
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    notifyTelematicSetupChange(mTelematicKind,
                            mPropertyValueMap.get(mTelematicKind), IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            }
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Telematic HMI Timer used to notify Telematic property
     * value for only SendOnlySignal
     */
    private Timer mHmiSendOnlySignalTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT_SEND_ONLY_SIGNAL) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mHmiSendOnlySignalTimer.stop();
            mUtil.setIsTelematicAckReceived(true);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(), IpcManagerConstants.IpcRequestResult.FAILURE);
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    int value;
                    value = mPropertyValueMap.get(mTelematicKind);
                    notifyTelematicSetupChange(mTelematicKind, value, IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Telematic HMI Timer used to notify Telematic property value for WL
     */
    private Timer mHmiTimerWl = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mHmiTimerWl.stop();
            mUtil.setIsTelematicAckReceived(true);
            mUtil.isCanFailure(false);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                if (mUtil.isVehicleDt25()) {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                            Util.getInstance().getIpcVehicleSetupDT25Data(),
                            IpcManagerConstants.IpcRequestResult.FAILURE);
                } else {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                            Util.getInstance().getIpcVehicleSetupWlData(),
                            IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_IS_PROCESSING_VEHICLE_SETTINGS,
                            " Kind: " + mTelematicKind
                                    + " IsVehicleSettingsProcessing: " + mUtil.getIsVehicleSettingsProcessing());
                    if (mUtil.isValidKindForTelematicFD1(mTelematicKind)) {
                        mUtil.setIsVehicleSettingsProcessing(false);
                    }
                    notifyTelematicSetupChange(mTelematicKind,
                            mPropertyValueMap.get(mTelematicKind), IpcManagerConstants.IpcRequestResult.FAILURE);

                }
            }
            mTelematicKind = IpcManagerConstants.INVALID_VALUE;
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of TelematicSetup2 Timer used to notify
     * TELEMATIC_VEHICLE_SETUP2 signal value
     */
    private Timer mTelematicSetup2Timer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematicSetup2Timer.stop();
            mUtil.setIsTelematicAckReceived(true);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                        Util.getInstance().getIpcVehicleSetup2Data(), IpcManagerConstants.IpcRequestResult.FAILURE);
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    notifyStatus(mTelematicKind, mPropertyValueMap.get(mTelematicKind),
                            IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of TelematicSetup3 Timer used to notify
     * TELEMATIC_VEHICLE_SETUP3 signal value
     */
    private Timer mTelematicSetup3Timer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematicSetup3Timer.stop();
            mUtil.setIsTelematicAckReceived(true);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                        Util.getInstance().getIpcVehicleSetup3Data(), IpcManagerConstants.IpcRequestResult.FAILURE);
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    notifyStatus(mTelematicKind, mPropertyValueMap.get(mTelematicKind),
                            IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of TelematicSetup4 Timer used to notify
     * TELEMATIC_VEHICLE_SETUP4 signal value
     */
    private Timer mTelematicSetup4Timer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematicSetup4Timer.stop();
            mUtil.setIsTelematicAckReceived(true);
            if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
                        Util.getInstance().getIpcVehicleSetup4Data(), IpcManagerConstants.IpcRequestResult.INVALID);
            } else {
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                    notifyStatus(mTelematicKind, mPropertyValueMap.get(mTelematicKind),
                            IpcManagerConstants.IpcRequestResult.INVALID);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Ack timer.
     */
    private Timer mCyclicTimer = new Timer(IpcManagerConstants.CYCLIC_TIMEOUT) {

        @Override
        public void onTimerStopped() {
            entryLog();
            mCyclicTimer.stop();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_CYCLIC_TIMER_ON_STOP_CALLED);
            if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                if (mTelematicKind != IpcManagerConstants.LIST_DATA_KIND) {
                    if (mUtil.isValidKindForTelematicFD1(mTelematicKind)) {
                        mUtil.setIsVehicleSettingsProcessing(false);
                    }
                    notifyTelematicSetupChange(mTelematicKind,
                            mPropertyValueMap.get(mTelematicKind), IpcManagerConstants.IpcRequestResult.FAILURE);
                } else {
                    if (mUtil.isVehicleDt25()) {
                        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                Util.getInstance().getIpcVehicleSetupDT25Data(),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    } else {
                        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                Util.getInstance().getIpcVehicleSetupWlData(),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    }
                }
                notifyStatus(IpcManagerConstants.Kind.TELEMATICSETUPACK,
                        IpcManagerConstants.TelematicAck.NO_ACK_REQUIRED, IpcManagerConstants.IpcRequestResult.FAILURE);
                mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                mUtil.setIsTelematicAckReceived(true);
                mUtil.isCanFailure(false);
                mTelematicKind = IpcManagerConstants.INVALID_VALUE;
            }
            exitLog();
        }
    };

    /**
     * @brief IpcManagerFormatter default constructor
     */
    public IpcManagerFormatter(PropertyValueConstant propertyValueConstant) {
        entryLog();
        mIpcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        mIpcCpuComListener = IpcCpuComServiceListener.getInstance();
        mIpcCpuComListener.addListener(IpcManagerFormatter.this);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mPropertyValueMap = propertyValueConstant.getPropertyValue();
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_VEHICLE_MODEL_NAME,
                mUtil.getVehicleModelName());

        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        setDefaultValuesForDrlEnable();
        mTelematicsVehicleSettingRequest = new TelematicsIpcSettingRequest();
        mTelematicsVehicleSetting2Request = new TelematicsIpcSetting2Request();
        mVehicleControlManager = VehicleControlManager.getInstance();
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mPersonalAccountServiceManager = PersonalAccountServiceManager.getInstance();
        mSystemSettingManager = SystemSettingManager.getInstance();
        mTbmServiceManager = TbmServiceManager.getInstance();
        mVsmServiceManager = VsmServiceManager.getInstance();
        exitLog();
    }


    @Override
    public void setContext(Context context) {
        mContext = context.createDeviceProtectedStorageContext();
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_CONTEXT);
        subscribeVehiclePwrListener();
        subscribeCpuComListener();
    }

    @Override
    public void setStatus(int kind, int propertyValue) {
        Integer[] kindValue = new Integer[]{kind, propertyValue};
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS, kindValue);
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_VEHICLE_MODEL_NAME,
                mUtil.getVehicleModelName());
        String vehicleModel = mUtil.getVehicleModelName();
        switch (vehicleModel) {
            case IpcServiceManagerConstants.VehicleModel.BEV:
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
            case IpcServiceManagerConstants.VehicleModel.DUCATO:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
            case IpcServiceManagerConstants.VehicleModel.PROMASTER:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:

                if (mSubCmdMap.containsKey(kind)) {
                    switch (mSubCmdMap.get(kind)) {
                        case VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ:
                            if (Util.getInstance().isValidForRequestedCarline(
                                    VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ, vehicleModel)) {
                                if (kind != IpcManagerConstants.Kind.RESET_TRIP_A
                                        && kind != IpcManagerConstants.Kind.RESET_TRIP_B) {
                                    if (mUtil.getIsTelematicAckReceived() && mIsFirstResponseRec) {
                                        if (kind == IpcManagerConstants.Kind.LANGUAGE
                                                && vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.TIPO)) {
                                            if (propertyValue < IpcServiceManagerConstants.LANGUAGE_RANGE_VALUE) {
                                                mHmiTimer.start();
                                                mUtil.setIsTelematicAckReceived(false);
                                                sendTelematicSettingRequest(kind, propertyValue);
                                                mIsFirstResponseRec = true;
                                                mTelematicKind = kind;
                                                mTelematicValue = propertyValue;
                                            } else {
                                                mLoggerInstance.info(IpcServiceManagerConstants
                                                        .IPC_FORMATTER_LANGUAGE_INVALID_RANGE, kindValue);
                                                int value = mPropertyValueMap.get(kind);
                                                value = mUtil.getLanguageConstantValue(value);
                                                notifyStatus(kind, value,
                                                        IpcManagerConstants.IpcRequestResult.REJECTION);
                                            }
                                        } else {
                                            if (mUtil.isSendOnlySignal(kind)) {
                                                setSendOnlySignalValue(kind, propertyValue);
                                                if (vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.MX)
                                                    && (kind == IpcManagerConstants.Kind.FL_HS_TLM
                                                        || kind == IpcManagerConstants.Kind.FR_HS_TLM
                                                        || kind == IpcManagerConstants.Kind.HSW_TLM)) {
                                                    notifyStatus(kind, propertyValue,
                                                            IpcManagerConstants.IpcRequestResult.UI_UPDATE);
                                                } else {
                                                    mUtil.setIsTelematicAckReceived(false);
                                                    mHmiSendOnlySignalTimer.start();
                                                }
                                            } else {
                                                mUtil.setIsTelematicAckReceived(false);
                                                mHmiTimer.start();
                                            }
                                            sendTelematicSettingRequest(kind, propertyValue);
                                            mIsFirstResponseRec = true;
                                            mTelematicKind = kind;
                                            mTelematicValue = propertyValue;
                                        }
                                    } else {
                                        mLoggerInstance.info(IpcServiceManagerConstants
                                                .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, kindValue);
                                        int value;
                                        if (!mUtil.isSendOnlySignal(kind)) {
                                            if (kind == mTelematicKind) {
                                                if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                                    value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                                                } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                                    value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                                                } else {
                                                    value = mTelematicValue;
                                                }
                                            } else {
                                                value = mPropertyValueMap.get(kind);
                                            }
                                            if (kind == IpcManagerConstants.Kind.LANGUAGE) {
                                                value = mUtil.getLanguageConstantValue(value);
                                            }
                                        } else {
                                            if (kind == mTelematicKind) {
                                                if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                                    value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                                                } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                                    value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                                                } else {
                                                    value = mTelematicValue;
                                                }
                                            } else {
                                                value = mPropertyValueMap.get(kind);
                                            }
                                        }
                                        notifyStatus(kind, value, IpcManagerConstants.IpcRequestResult.REJECTION);
                                    }
                                } else {
                                    sendTelematicSettingRequest(kind, propertyValue);
                                    mIsFirstResponseRec = true;
                                    mTelematicKind = kind;
                                    mTelematicValue = propertyValue;
                                }
                            }
                            break;
                        case VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ:
                            if (Util.getInstance().isValidForRequestedCarline(
                                    VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ, vehicleModel)) {
                                if (mUtil.getIsTelematicAckReceived()) {
                                    sendTelematicSetting2Request(kind, propertyValue);
                                } else {
                                    mLoggerInstance.info(IpcServiceManagerConstants
                                            .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, kindValue);
                                    notifyStatus(kind, mPropertyValueMap.get(kind),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                                }

                            }
                            break;
                        case VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ:
                            if (Util.getInstance().isValidForRequestedCarline(
                                    VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ, vehicleModel)) {
                                if (mUtil.getIsTelematicAckReceived()) {
                                    sendTelematicSetting3Request(kind, propertyValue);
                                } else {
                                    mLoggerInstance.info(IpcServiceManagerConstants
                                            .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, kindValue);
                                    notifyStatus(kind, mPropertyValueMap.get(kind),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                                }

                            }
                            break;
                        case VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ:
                            if (Util.getInstance().isValidForRequestedCarline(
                                    VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ, vehicleModel)) {
                                if (mUtil.getIsTelematicAckReceived()) {
                                    sendTelematicSetting4Request(kind, propertyValue);
                                } else {
                                    mLoggerInstance.info(IpcServiceManagerConstants
                                            .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, kindValue);
                                    notifyStatus(kind, mPropertyValueMap.get(kind),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                                }
                            }
                            break;
                        default:
                            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_KIND_NOT_HANDLED);
                            break;
                    }
                }
                break;
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
                if (mUtil.getIsTelematicAckReceived()) {
                    if (mUtil.isSendOnlySignal(kind)) {
                        setSendOnlySignalValue(kind, propertyValue);
                    }

                    if (kind != IpcManagerConstants.Kind.CALL_ACTION
                            && kind != IpcManagerConstants.Kind.CALL_REQUEST) {
                        mHmiTimerWl.start();
                        mUtil.setIsTelematicAckReceived(false);
                    }
                    sendTelematicSettingRequestWl(kind, propertyValue);
                    mIsFirstResponseRec = true;
                    mTelematicKind = kind;
                    mTelematicValue = propertyValue;
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED,
                            kindValue);
                    int value;
                    if (!mUtil.isSendOnlySignal(kind)) {
                        if (kind == mTelematicKind) {
                            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                            } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                            } else {
                                value = mTelematicValue;
                            }
                        } else {
                            value = mPropertyValueMap.get(kind);
                        }
                        if (kind == IpcManagerConstants.Kind.LANGUAGE) {
                            value = mUtil.getLanguageConstantValue(value);
                        }
                    } else {
                        if (kind == mTelematicKind) {
                            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                            } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                            } else {
                                value = mTelematicValue;
                            }
                        } else {
                            value = propertyValue;
                        }
                    }
                    notifyStatus(kind, value, IpcManagerConstants.IpcRequestResult.INVALID);
                }
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                if (mUtil.getIsTelematicAckReceived()) {
                    if (mUtil.isSendOnlySignal(kind)) {
                        setSendOnlySignalValue(kind, propertyValue);
                    }

                    if (kind != IpcManagerConstants.Kind.CALL_ACTION
                            && kind != IpcManagerConstants.Kind.CALL_REQUEST) {
                        mHmiTimerWl.start();
                        mUtil.setIsTelematicAckReceived(false);
                    }

                    if (mUtil.isValidKindForTelematicFD1(kind)) {
                        mLoggerInstance.info(IpcServiceManagerConstants.PROCESSING_TELEMATIC_FD1_SETTING,
                                "Vehicle setting start processing for telematic_FD_1, kind:"
                                        + kind + " value:" + propertyValue);
                        mUtil.setIsVehicleSettingsProcessing(true);
                        sendTelematicFD1(kind, propertyValue);
                    } else {
                        sendTelematicSettingRequestWl(kind, propertyValue);
                    }
                    mIsFirstResponseRec = true;

                    mTelematicKind = kind;
                    mTelematicValue = propertyValue;
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED,
                            kindValue);
                    int value;
                    if (!mUtil.isSendOnlySignal(kind)) {
                        if (kind == mTelematicKind) {
                            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                            } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                            } else {
                                value = mTelematicValue;
                            }
                        } else {
                            value = mPropertyValueMap.get(kind);
                        }
                        if (kind == IpcManagerConstants.Kind.LANGUAGE) {
                            value = mUtil.getLanguageConstantValue(value);
                        }
                    } else {
                        if (kind == mTelematicKind) {
                            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                value = mUtil.getPhoneRepetitionResponseValue(mTelematicValue);
                            } else if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                                value = mUtil.getNavRepetitionResponseValue(mTelematicValue);
                            } else {
                                value = mTelematicValue;
                            }
                        } else {
                            value = propertyValue;
                        }
                    }
                    notifyStatus(kind, value, IpcManagerConstants.IpcRequestResult.REJECTION);
                }
                break;
            default:
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_CAR_LINE_NOT_HANDLED);
                break;
        }
    }

    /**
     * @brief Method to set TelematicSettingStatusRequest
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    @Override
    public void setTelematicSettingStatusRequest(TelematicSettingRequest telematicsSettingRequest) {
        entryLog();
        byte [] telematicData;
        int[] comfortSeatFeatureValues;
        telematicData = telematicsSettingRequest.getTelematicData();
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_LIST_DATA_LENGTH,
                telematicData.length);
        String vehicleModel = mUtil.getVehicleModelName();
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType.TELEMATIC_REQ_1) {
            switch (vehicleModel) {
                case IpcServiceManagerConstants.VehicleModel.BEV:
                case IpcServiceManagerConstants.VehicleModel.MX:
                case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
                case IpcServiceManagerConstants.VehicleModel.RENEGADE:
                case IpcServiceManagerConstants.VehicleModel.DUCATO:
                case IpcServiceManagerConstants.VehicleModel.TIPO:
                case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
                case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
                case IpcServiceManagerConstants.VehicleModel.DUV598:
                case IpcServiceManagerConstants.VehicleModel.PROMASTER:
                case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:
                    if (Util.getInstance().isValidForRequestedCarline(
                            VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ, vehicleModel)) {
                        TelematicsIpcSettingRequest telematicsReq
                                = new TelematicsIpcSettingRequest(IpcManagerConstants.INITIAL_VALUE,
                                IpcManagerConstants.INITIAL_VALUE, telematicSettingReq);
                        mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_1,
                                Arrays.toString(telematicsReq.getData()));
                        mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_1_DATA,
                                Arrays.toString(telematicData));
                        if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                                    Util.getInstance().getIpcVehicleSetupData(),
                                    IpcManagerConstants.IpcRequestResult.REJECTION);
                            return;
                        }
                        if (mUtil.getIsTelematicAckReceived()) {
                            mTelematicKind = IpcManagerConstants.LIST_DATA_KIND;
                            if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {

                                comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                                if (comfortSeatFeatureValues != null) {
                                    telematicData[IpcManagerConstants.FL_HS_CMD_POSITION] =
                                            (byte) comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues
                                                    .FLHSTLM];
                                    telematicData[IpcManagerConstants.FR_HS_CMD_POSITION]
                                            = (byte) comfortSeatFeatureValues
                                            [IpcManagerConstants.ComfortSeatFeatureValues.FRHSTLM];
                                    telematicData[IpcManagerConstants.HSW_CMD_POSITION]
                                            = (byte) comfortSeatFeatureValues
                                            [IpcManagerConstants.ComfortSeatFeatureValues.HSWTLM];
                                }
                            }
                            if (mUtil.getVehicleModelName()
                                    .equals(IpcServiceManagerConstants.VehicleModel.RENEGADE)
                                    || mUtil.getVehicleModelName()
                                    .equals(IpcServiceManagerConstants.VehicleModel.TORO_MCA)
                                    || mUtil.getVehicleModelName()
                                    .equals(IpcServiceManagerConstants.VehicleModel.TIPO)) {
                                telematicData[IpcManagerConstants.DYNAMIC_GRID_POSITION]
                                        = ((byte) NormalRvcServiceManager
                                        .getInstance().getGuidelineStatus());
                            }

                            /* if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                                    || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
                                int actualValPhoneRep = mUtil.getPhoneRepetitionResponseValue(
                                        mSystemSettingManager.getStatus(
                                                IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));

                                telematicData[IpcManagerConstants.PHONE_REPETITION] = ((byte) actualValPhoneRep);
                            }*/

                            if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TIPO)
                                    && (int) telematicData[IpcManagerConstants.LANGUAGE_POSITION]
                                    >= IpcServiceManagerConstants.LANGUAGE_RANGE_VALUE) {
                                mLoggerInstance.info(IpcServiceManagerConstants
                                        .IPC_FORMATTER_LANGUAGE_INVALID_RANGE_LIST_DATA);
                                telematicData[IpcManagerConstants.LANGUAGE_POSITION]
                                        = mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE).byteValue();
                            }

                            mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                                    FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
                            if (mUtil.isValidVehicleModelForDrl()) {
                                if (!mIsDayTimeRunningLightAvailable) {
                                    if (mUtil.isVehicleMx()) {
                                        telematicData[IpcManagerConstants.DRLENABLE_POSITION]
                                                = IpcManagerConstants.DRLENABLE_ON;
                                        mLoggerInstance.info(
                                                IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                                                "For MX setTelematicSettingStatusRequest DRLEnable : "
                                                        + telematicData[IpcManagerConstants.DRLENABLE_POSITION]);
                                    } else {
                                        mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                                                IpcManagerConstants.INITIAL_VALUE);
                                        telematicData[IpcManagerConstants.DRLENABLE_POSITION]
                                                = mPropertyValueMap.get(
                                                IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS).byteValue();
                                        mLoggerInstance.info(
                                                IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                                                "setTelematicSettingStatusRequest DRLEnable : "
                                                        + mPropertyValueMap.get(
                                                        IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
                                    }
                                }
                            }

                            mTelematicsVehicleSettingRequest = new TelematicsIpcSettingRequest(telematicData);
                            mHmiTimer.start();
                            mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequest);
                            mIsFirstResponseRec = true;
                            mUtil.setIsTelematicAckReceived(false);
                        } else {
                            mLoggerInstance.info(IpcServiceManagerConstants
                                            .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED,
                                    Arrays.toString(Util.getInstance().getIpcVehicleSetupData()));
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                                    Util.getInstance().getIpcVehicleSetupData(),
                                    IpcManagerConstants.IpcRequestResult.REJECTION);
                        }

                    }
                    break;
                case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
                case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                    TelematicsIpcSettingRequestWl telematicsReq
                            = new TelematicsIpcSettingRequestWl(IpcManagerConstants.INITIAL_VALUE,
                            IpcManagerConstants.INITIAL_VALUE, telematicSettingReq, mUtil.getVehicleModelName());
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_WL,
                            Arrays.toString(telematicsReq.getData()));
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_1_WL_DATA,
                            Arrays.toString(telematicData));
                    if (mUtil.isVehicleDt25()) {
                        mLoggerInstance.info(IpcServiceManagerConstants
                                        .IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_DATE_TIME,
                                "Telematic data setTelematicSettingStatusRequest New array: "
                                        + Arrays.toString(telematicsReq.data));
                        if (Arrays.equals(telematicsReq.data, telematicData)) {
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                    Util.getInstance().getIpcVehicleSetupDT25Data(),
                                    IpcManagerConstants.IpcRequestResult.SUCCESS);
                            return;
                        }
                    } else {
                        if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                    Util.getInstance().getIpcVehicleSetupWlData(),
                                    IpcManagerConstants.IpcRequestResult.SUCCESS);
                            return;
                        }
                    }
                    if (mUtil.getIsTelematicAckReceived()) {
                        mTelematicKind = IpcManagerConstants.LIST_DATA_KIND;
                        if (mUtil.isVehicleDt25()) {
                            telematicData[IpcManagerConstants.FOA_ALERT_SETTINGS] =
                                    (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.FOA_ALERT_TYPE);
                            telematicData[IpcManagerConstants.AUTO_TRAILER_LIGHT_CHECK] =
                                    (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK);
                        } else {
                            comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                            if (comfortSeatFeatureValues != null) {
                                telematicData[IpcManagerConstants.FL_HS_CMD_POSITION_WL] = (byte)
                                        comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FLHSTLM];
                                telematicData[IpcManagerConstants.FL_VS_CMD_POSITION_WL] = (byte)
                                        comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FLVSTLM];
                                telematicData[IpcManagerConstants.FR_HS_CMD_POSITION_WL] = (byte)
                                        comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FRHSTLM];
                                telematicData[IpcManagerConstants.FR_VS_CMD_POSITION_WL] = (byte)
                                        comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FRVSTLM];
                                telematicData[IpcManagerConstants.HSW_CMD_POSITION_WL] = (byte)
                                        comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.HSWTLM];
                            }
                            int mirrorStatus = mVehicleControlManager.getEcMirrorStatus();
                            telematicData[IpcManagerConstants.EC_MIRROR_STATUS] = (byte) mirrorStatus;
                        }
                        int[] personalAccData = mPersonalAccountServiceManager.getPersonalAccData();
                        if (personalAccData != null) {
                            telematicData[IpcManagerConstants.CLEAR_PERSONAL_DATA_POSITION] = (byte)
                                    personalAccData[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA];
                            telematicData[IpcManagerConstants.RESTORE_DEFAULT_SETTING] = (byte)
                                    personalAccData[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING];
                        }
                        int restoreAppValue = mSystemSettingManager
                                .getStatus(IpcManagerConstants.Kind.RESET_RESTORE_APPS);
                        telematicData[IpcManagerConstants.RESET_RESTORE_APPS] = (byte) restoreAppValue;
                        int privacyModeValue = mSystemSettingManager.getStatus(IpcManagerConstants.Kind.PRIVACY_MODE);
                        telematicData[IpcManagerConstants.PRIVACY_MODE] = (byte) privacyModeValue;
                        int callActionValue = mPropertyValueMap.get(IpcManagerConstants.Kind.CALL_ACTION);
                        telematicData[IpcManagerConstants.CALL_ACTION_POSITION] = (byte) callActionValue;
                        int callRequestValue = mPropertyValueMap.get(IpcManagerConstants.Kind.CALL_REQUEST);
                        telematicData[IpcManagerConstants.CALL_REQUEST_POSITION] = (byte) callRequestValue;
                        telematicData[IpcManagerConstants.WIFI_POSITION] = (byte) mTbmServiceManager.getWiFiStatus();
                        telematicData[IpcManagerConstants.EPB_MAINTENANCEMODE_REQ] =
                                (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE);

                        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
                        if (mUtil.isValidVehicleModelForDrl()) {
                            if (!mIsDayTimeRunningLightAvailable) {
                                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                                        IpcManagerConstants.INITIAL_VALUE);
                                telematicData[IpcManagerConstants.DRLENABLE_WL_POSITION]
                                        = mPropertyValueMap.get(
                                        IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS).byteValue();
                                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                                        "setTelematicSettingStatusRequest DRLEnable WL: "
                                                + mPropertyValueMap.get(
                                                IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
                            }
                        }

                        if (mUtil.isVehicleDt25()) {
                            telematicData[IpcManagerConstants.SPAAK] = (byte) IpcManagerConstants.INITIAL_VALUE;
                            mLoggerInstance.info(IpcServiceManagerConstants
                                            .IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_DATE_TIME,
                                    "Telematic data setTelematicSettingStatusRequest : "
                                            + Arrays.toString(telematicData));

                        }
                        mTelematicsVehicleSettingRequestWl = new TelematicsIpcSettingRequestWl(telematicData);
                        mHmiTimerWl.start();
                        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestWl);
                        mIsFirstResponseRec = true;
                        mUtil.setIsTelematicAckReceived(false);
                    } else {
                        if (mUtil.isVehicleDt25()) {
                            mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED, " DT25 : "
                                    + Arrays.toString(Util.getInstance().getIpcVehicleSetupDT25Data()));
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                    Util.getInstance().getIpcVehicleSetupDT25Data(),
                                    IpcManagerConstants.IpcRequestResult.REJECTION);
                        } else {
                            mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED, "WL : "
                                    + Arrays.toString(Util.getInstance().getIpcVehicleSetupWlData()));
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                    Util.getInstance().getIpcVehicleSetupWlData(),
                                    IpcManagerConstants.IpcRequestResult.REJECTION);
                        }
                    }

                    break;
                default:
                    break;
            }
        } else if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType
                .TELEMATIC_REQ_2) {
            if (Util.getInstance().isValidForRequestedCarline(
                    VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ, vehicleModel)) {
                TelematicsIpcSetting2Request telematicsReq
                        = new TelematicsIpcSetting2Request(IpcManagerConstants.INITIAL_VALUE,
                        IpcManagerConstants.INITIAL_VALUE, telematicSettingReq);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_2,
                        Arrays.toString(telematicsReq.getData()));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_2_DATA,
                        Arrays.toString(telematicData));
                if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                            Util.getInstance().getIpcVehicleSetup2Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                    return;
                }

                if (mUtil.getIsTelematicAckReceived()) {
                    comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                    if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
                        if (comfortSeatFeatureValues != null) {
                            telematicData[IpcManagerConstants.FL_VS_CMD_POSITION] = (byte)
                                    comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FLVSTLM];
                            telematicData[IpcManagerConstants.FR_VS_CMD_POSITION] = (byte)
                                    comfortSeatFeatureValues[IpcManagerConstants.ComfortSeatFeatureValues.FRVSTLM];
                        }
                    }
                    mTelematicSetup2Timer.start();
                    mTelematicsVehicleSetting2Request = new TelematicsIpcSetting2Request(telematicData);
                    mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSetting2Request);
                    mUtil.setIsTelematicAckReceived(false);

                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED,
                            Arrays.toString(Util.getInstance().getIpcVehicleSetup2Data()));
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                            Util.getInstance().getIpcVehicleSetup2Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                }
            }

        } else if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType
                .TELEMATIC_REQ_3) {
            if (Util.getInstance().isValidForRequestedCarline(
                    VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ, vehicleModel)) {
                TelematicIpcSetting3Request telematicsReq
                        = new TelematicIpcSetting3Request(IpcManagerConstants.INITIAL_VALUE,
                        IpcManagerConstants.INITIAL_VALUE, telematicSettingReq);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_3,
                        Arrays.toString(telematicsReq.getData()));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_3_DATA,
                        Arrays.toString(telematicData));
                if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                            Util.getInstance().getIpcVehicleSetup3Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                    return;
                }
                if (mUtil.getIsTelematicAckReceived()) {
                    mTelematicSetup3Timer.start();
                    mTelematicIpcSetting3Request = new TelematicIpcSetting3Request(telematicData);
                    mIpcServiceCpuComManager.sendCommand(mTelematicIpcSetting3Request);
                    mUtil.setIsTelematicAckReceived(false);
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED,
                            Arrays.toString(Util.getInstance().getIpcVehicleSetup3Data()));
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                            Util.getInstance().getIpcVehicleSetup3Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                }
            }

        } else if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType
                .TELEMATIC_REQ_4) {
            if (Util.getInstance().isValidForRequestedCarline(
                    VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ, vehicleModel)) {
                TelematicIpcSetting4Request telematicsReq
                        = new TelematicIpcSetting4Request(IpcManagerConstants.INITIAL_VALUE,
                        IpcManagerConstants.INITIAL_VALUE, telematicSettingReq);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_4,
                        Arrays.toString(telematicsReq.getData()));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_4_DATA,
                        Arrays.toString(telematicData));
                if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                            Util.getInstance().getIpcVehicleSetup4Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                    return;
                }
                if (mUtil.getIsTelematicAckReceived()) {
                    mTelematicSetup4Timer.start();
                    mTelematicIpcSetting4Request =
                            new TelematicIpcSetting4Request(telematicData);
                    mIpcServiceCpuComManager.sendCommand(mTelematicIpcSetting4Request);
                    mUtil.setIsTelematicAckReceived(false);
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED,
                            Arrays.toString(Util.getInstance().getIpcVehicleSetup4Data()));
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
                            Util.getInstance().getIpcVehicleSetup4Data(), IpcManagerConstants.IpcRequestResult.INVALID);
                }

            }

        } else if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType
                .TELEMATIC_FD_1) {
            if (Util.getInstance().isValidForRequestedCarline(
                    VCpuCommands.SUBCMD_TELEMATIC_FD_1, vehicleModel)) {
                TelematicsIpcSettingRequestDt25 telematicsReq
                        = new TelematicsIpcSettingRequestDt25(IpcManagerConstants.INITIAL_VALUE,
                        IpcManagerConstants.INITIAL_VALUE, telematicSettingReq);
                mLoggerInstance.info(IpcServiceManagerConstants
                                .IPC_RECEIVED_SAME_AS_STORED_VALUE_TELEMATIC_FD_1_TEL_DT25,
                        Arrays.toString(telematicsReq.getData()));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                        Arrays.toString(telematicData));
                if (Arrays.equals(telematicsReq.getData(), telematicData)) {
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                            Util.getInstance().getIpcVehicleSetup2DT25Data(),
                            IpcManagerConstants.IpcRequestResult.SUCCESS);
                    return;
                }
                if (mUtil.getIsTelematicAckReceived()) {
                    mHmiTimerWl.start();
                    mTelematicsVehicleSettingRequestDt25 =
                            new TelematicsIpcSettingRequestDt25(telematicData);

                    mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestDt25);
                    mUtil.setIsTelematicAckReceived(false);
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED,
                            Arrays.toString(Util.getInstance().getIpcVehicleSetup2DT25Data()));
                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                            Util.getInstance().getIpcVehicleSetup2DT25Data(),
                            IpcManagerConstants.IpcRequestResult.REJECTION);
                }
            }
        } else {
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG, "Telematics Setting Request Type "
                    + telematicsSettingRequest.getRequestType());
        }
        exitLog();
    }

    @Override
    public void setTelematicSettingStatusByteRequest(int signalType, TelematicSettingRequest telematicsSettingRequest) {
        entryLog();
        byte[] receivedTelematicData = telematicsSettingRequest.getTelematicData();
        String vehicleModel = mUtil.getVehicleModelName();
        if (telematicsSettingRequest.getRequestType() == IpcManagerConstants.RequestType.TELEMATIC_FD_1) {
            if (!mUtil.getIsVehicleSettingsProcessing()
                    && !mPropertyValueMap.isEmpty()) {
                if (Util.getInstance().isValidForRequestedCarline(
                        VCpuCommands.SUBCMD_TELEMATIC_FD_1, vehicleModel)) {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_DT25_TIME_DATE_DATA,
                            Arrays.toString(receivedTelematicData));
                    if (signalType == IpcManagerConstants.Kind.TIME_AND_DATE) {
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR1,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.YEAR1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR2,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.YEAR2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR3,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.YEAR3]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR4,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.YEAR4]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MONTH1,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.MONTH1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MONTH2,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.MONTH2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.DAY1,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.DAY1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.DAY2,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.DAY2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.HOUR1,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.HOUR1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.HOUR2,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.HOUR2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MINUTE1,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.MINUTE1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MINUTE2,
                                (int) receivedTelematicData[IpcManagerConstants.DT25Telematics.MINUTE2]);

                        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
                        byte[] vehicleFeatureValues;
                        vehicleFeatureValues = mVehicleControlManager.getVehicleFeatureValues(
                                IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT);
                        if (vehicleFeatureValues != null) {
                            telematicSettingReq.setSelectableTireFillFtAlertPress(vehicleFeatureValues[
                                    IpcManagerConstants.ZERO_INDEX]);
                            telematicSettingReq.setSelectableTireFillRrAlertPress(vehicleFeatureValues[
                                    IpcManagerConstants.FIRST_INDEX]);
                        }
                        mTelematicsVehicleSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(
                                IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE,
                                telematicSettingReq);
                        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestDt25);
                        notifyAllStatus(IpcManagerConstants.Kind.TIME_AND_DATE, receivedTelematicData,
                                IpcManagerConstants.IpcRequestResult.SUCCESS);
                    } else if (signalType == IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT) {
                        byte[] vehicleFeatureValues;
                        vehicleFeatureValues = mVehicleControlManager.getVehicleFeatureValues(
                                IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT);
                        if (vehicleFeatureValues != null) {
                            mPropertyValueMap.put(IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS,
                                    (int) vehicleFeatureValues[
                                            IpcManagerConstants.ZERO_INDEX]);
                            mPropertyValueMap.put(IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS,
                                    (int) vehicleFeatureValues[
                                            IpcManagerConstants.FIRST_INDEX]);
                        }
                        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
                        byte[] systemSettingsFeatureValues;
                        systemSettingsFeatureValues = mSystemSettingManager.getSystemSettingsFeatureValues(
                                IpcManagerConstants.Kind.TIME_AND_DATE);
                        if (systemSettingsFeatureValues != null) {
                            telematicSettingReq.setYear1(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.YEAR1]);
                            telematicSettingReq.setYear2(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.YEAR2]);
                            telematicSettingReq.setYear3(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.YEAR3]);
                            telematicSettingReq.setYear4(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.YEAR4]);
                            telematicSettingReq.setMonth1(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.MONTH1]);
                            telematicSettingReq.setMonth2(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.MONTH2]);
                            telematicSettingReq.setDay1(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.DAY1]);
                            telematicSettingReq.setDay2(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.DAY2]);
                            telematicSettingReq.setHour1(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.HOUR1]);
                            telematicSettingReq.setHour2(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.HOUR2]);
                            telematicSettingReq.setMinute1(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.MINUTE1]);
                            telematicSettingReq.setMinute2(systemSettingsFeatureValues[
                                    IpcManagerConstants.DT25Telematics.MINUTE2]);
                        }

                        mTelematicsVehicleSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(
                                IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE,
                                telematicSettingReq);
                        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestDt25);
                        notifyAllStatus(IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT, receivedTelematicData,
                                IpcManagerConstants.IpcRequestResult.SUCCESS);
                    }


                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_TIME_DATE,
                            " Not valid request for carline: " + mUtil.getVehicleModelName());
                }
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants
                                .IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_TIME_DATE,
                        " IsVehicleSettingsProcessing: " + mUtil.getIsVehicleSettingsProcessing());

            }
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants
                            .IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_TIME_DATE,
                    "Not the required signal type "
                            + telematicsSettingRequest.getRequestType() + ", Signal Value:" + signalType);
        }
        exitLog();
    }

    /**
     * @brief Method to send Telematic Setting Request
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     */
    private void sendTelematicSettingRequest(int settingId, int settingValue) {
        entryLog();
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
            int[] comfortSeatFeatureValues;
            comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
            if (comfortSeatFeatureValues != null) {
                telematicSettingReq.setFlHsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FLHSTLM]);
                telematicSettingReq.setFrHsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FRHSTLM]);
                telematicSettingReq.setHswTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.HSWTLM]);
            }
        }
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.RENEGADE)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TORO_MCA)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TIPO)) {
            telematicSettingReq.setDynamicGrid((byte) NormalRvcServiceManager.getInstance().getGuidelineStatus());
        }
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
            int actualValPhoneRep = mUtil.getPhoneRepetitionResponseValue(
                    mSystemSettingManager.getStatus(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));
            telematicSettingReq.setPhoneRepetition((byte) actualValPhoneRep);
        }

        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)
                && !getDrlEnableProxiValue()) {
            telematicSettingReq.setDrlEnable((byte) IpcManagerConstants.DRLENABLE_ON);
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                    " For MX sendTelematicSettingRequest(id,value) send constant value DRLENABLE : "
                            + telematicSettingReq.getDrlEnable());
        }
        mTelematicsVehicleSettingRequest = new TelematicsIpcSettingRequest(settingId,
                settingValue, telematicSettingReq);
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequest);
        if (settingId == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
            int value =  mUtil.getPhoneRepetitionResponseValue(settingValue);
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else if (settingId == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
            int value = mUtil.getNavRepetitionResponseValue(settingValue);
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else if (settingId == IpcManagerConstants.Kind.LANGUAGE) {
            int value  = mUtil.getLanguageConstantValue(settingValue);
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else {
            notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        }
        exitLog();
    }


    /**
     * @brief Method to send telematic request
     */
    private void sendTelematicSettingRequest() {
        entryLog();
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.RENEGADE)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TIPO)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUV598)) {
            telematicSettingReq.setDynamicGrid((byte) NormalRvcServiceManager.getInstance().getGuidelineStatus());
        }

        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)
                && !getDrlEnableProxiValue()) {
            telematicSettingReq.setDrlEnable((byte) IpcManagerConstants.DRLENABLE_ON);
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                    " For MX sendTelematicSettingRequest() send constant value DRLENABLE : "
                            + telematicSettingReq.getDrlEnable());
        }

        byte[] newTelematicSettingReq = new byte[]{
                telematicSettingReq.getAmbientLightingLevel(),
                telematicSettingReq.getAutoHighBeamEnable(),
                telematicSettingReq.getBsdEnable(),
                telematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                telematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getExternalLightSensorLevel(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getPassiveEntry(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRemoteDoorUnlock(),
                telematicSettingReq.getResetTripA(),
                telematicSettingReq.getResetTripB(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSdwChimeVolume(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getTemperatureUnit(),
                telematicSettingReq.getLanguage(),
                telematicSettingReq.getHourMode(),
                telematicSettingReq.getPamAlertMode(),
                telematicSettingReq.getPamChimeVolumeFront(),
                telematicSettingReq.getPamChimeVolumeRear(),
                telematicSettingReq.getCameraDynamicGrid(),
                telematicSettingReq.getGreetingLightLevel(),
                telematicSettingReq.getAutoParkBrake(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getHswTlm(),
                telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getNavigationRepetition(),
        };

        mTelematicsVehicleSettingRequest = new TelematicsIpcSettingRequest(newTelematicSettingReq);
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequest);
        exitLog();
    }

    /**
     * @brief Method to send Telematic Setting Request for WL/DT25
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    private void sendTelematicSettingRequestWl(int settingId, int settingValue) {
        entryLog();
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        if (mUtil.isVehicleCherokee()) {
            int[] comfortSeatFeatureValues;
            int ecMirrorStatus = mVehicleControlManager.getEcMirrorStatus();
            telematicSettingReq.setEcMirrorStatus((byte) ecMirrorStatus);
            comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
            if (comfortSeatFeatureValues != null) {
                telematicSettingReq.setFlHsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FLHSTLM]);
                telematicSettingReq.setFlVsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FLVSTLM]);
                telematicSettingReq.setFrHsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FRHSTLM]);
                telematicSettingReq.setFrVsTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.FRVSTLM]);
                telematicSettingReq.setHswTlm((byte) comfortSeatFeatureValues[IpcManagerConstants
                        .ComfortSeatFeatureValues.HSWTLM]);
            }
        } else {
            telematicSettingReq.setRearSeatReminder(
                    (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.FOA_ALERT_TYPE));
            telematicSettingReq.setTrailerLightCheck(
                    (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK));

        }
        int[] personalAccData = mPersonalAccountServiceManager.getPersonalAccData();
        if (personalAccData != null) {
            telematicSettingReq.setClearPersonalData((byte)
                    personalAccData[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA]);
            telematicSettingReq.setRestoreDefaultSetting((byte)
                    personalAccData[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING]);
        }
        int restoreAppValue = mSystemSettingManager.getStatus(IpcManagerConstants.Kind.RESET_RESTORE_APPS);
        telematicSettingReq.setRestoreApp((byte) restoreAppValue);
        int privacyModeValue = mSystemSettingManager.getStatus(IpcManagerConstants.Kind.PRIVACY_MODE);
        telematicSettingReq.setPrivacyMode((byte) privacyModeValue);
        telematicSettingReq.setWiFi((byte) mTbmServiceManager.getWiFiStatus());
        telematicSettingReq.setEpbMaintenanceMode(
                (byte) mVsmServiceManager.getStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE));

        mTelematicsVehicleSettingRequestWl = new TelematicsIpcSettingRequestWl(settingId,
                settingValue, telematicSettingReq, mUtil.getVehicleModelName());
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestWl);

        if (settingId == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
            int value =  mUtil.getPhoneRepetitionResponseValue(settingValue);
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else if (settingId == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
            int value =  mUtil.getNavRepetitionResponseValue(settingValue);
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else if (settingId == IpcManagerConstants.Kind.LANGUAGE) {
            int value  = mUtil.getLanguageConstantValue(settingValue);
            notifyStatus(settingId, value,  IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else {
            if (mUtil.isSendOnlySignal(settingId)) {
                notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.SUCCESS);
            } else {
                notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to send Telematic Setting Request for DT25
     * @param kind : Setting Id.
     * @param propertyValue : Setting Value.
     */
    private void sendTelematicFD1(int kind, int propertyValue) {
        entryLog();
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        byte[] systemSettingsFeatureValues;

        systemSettingsFeatureValues = mSystemSettingManager.getSystemSettingsFeatureValues(
                IpcManagerConstants.Kind.TIME_AND_DATE);

        if (systemSettingsFeatureValues != null) {
            telematicSettingReq.setYear1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR1]);
            telematicSettingReq.setYear2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR2]);
            telematicSettingReq.setYear3(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR3]);
            telematicSettingReq.setYear4(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR4]);
            telematicSettingReq.setMonth1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MONTH1]);
            telematicSettingReq.setMonth2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MONTH2]);
            telematicSettingReq.setDay1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.DAY1]);
            telematicSettingReq.setDay2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.DAY2]);
            telematicSettingReq.setHour1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.HOUR1]);
            telematicSettingReq.setHour2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.HOUR2]);
            telematicSettingReq.setMinute1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MINUTE1]);
            telematicSettingReq.setMinute2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MINUTE2]);
        }

        byte[] vehicleFeatureValues;
        vehicleFeatureValues = mVehicleControlManager.getVehicleFeatureValues(
                IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT);
        if (vehicleFeatureValues != null) {
            telematicSettingReq.setSelectableTireFillFtAlertPress(vehicleFeatureValues[
                    IpcManagerConstants.ZERO_INDEX]);
            telematicSettingReq.setSelectableTireFillRrAlertPress(vehicleFeatureValues[
                    IpcManagerConstants.FIRST_INDEX]);

        }


        mTelematicsVehicleSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(kind,
                propertyValue, telematicSettingReq);
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestDt25);

        notifyStatus(kind, propertyValue, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        exitLog();
    }


    /**
     * @brief Method to send Telematic Setting 2 Request
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    private void sendTelematicSetting2Request(int settingId, int settingValue) {
        entryLog();
        if (mUtil.getIsTelematicAckReceived()) {
            if (mUtil.isSendOnlySignal(settingId)) {
                setSendOnlySignalValue(settingId, settingValue);
            }
            TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
            if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
                int[] data = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                if (data != null) {
                    telematicSettingReq.setFlVsTlm((byte) data[IpcManagerConstants
                            .ComfortSeatFeatureValues.FLVSTLM]);
                    telematicSettingReq.setFrVsTlm((byte) data[IpcManagerConstants
                            .ComfortSeatFeatureValues.FRVSTLM]);
                }
            }

            if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
                if (settingId != IpcManagerConstants.Kind.FL_VS_TLM
                        && settingId != IpcManagerConstants.Kind.FR_VS_TLM) {
                    mTelematicSetup2Timer.start();
                    mUtil.setIsTelematicAckReceived(false);
                }
            } else {
                mTelematicSetup2Timer.start();
                mUtil.setIsTelematicAckReceived(false);
            }

            mTelematicsVehicleSetting2Request = new TelematicsIpcSetting2Request(settingId,
                    settingValue, telematicSettingReq);

            mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSetting2Request);
            mTelematicKind = settingId;
            mTelematicValue = settingValue;
            notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants
                    .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, new Integer[]{settingId, settingValue});
            int value;
            if (settingId == mTelematicKind) {
                value = mTelematicValue;
            } else {
                value = mPropertyValueMap.get(settingId);
            }
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.REJECTION);
        }
        exitLog();
    }

    /**
     * @brief Method to send TelematicSetting2Request for those data getting from VCPU
     */
    private void sendTelematicSetting2Request() {
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.BEV)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUCATO)
                || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TIPO)) {
            telematicSettingReq.setFsfcwPlusSetting((byte) IpcServiceManagerConstants.FsfcwPlusSettingReq.AUDIO_BRAKE);
            telematicSettingReq.setTsrEnable((byte) IpcServiceManagerConstants.TsrEnableReq.ACTIVE);
        }
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUV598)) {
            telematicSettingReq.setFsfcwPlusSetting((byte) IpcServiceManagerConstants.FsfcwPlusSettingReq.AUDIO_BRAKE);
            telematicSettingReq.setPedEmBrkWarnAct((byte) IpcServiceManagerConstants.PedEmBrkWarnActReq.ON);
        }
        byte[] newTelematicSetting2Req = new byte[]{
            telematicSettingReq.getAutoUnlockDoorExit(),
            telematicSettingReq.getFlashLightWLock(),
            telematicSettingReq.getHeadlightsOffDelay(),
            telematicSettingReq.getLdwIntensity(),
            telematicSettingReq.getLdwSensibility(),
            telematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getFsfcwPlusSetting(),
            telematicSettingReq.getFsfcwPlusActivationMode(),
            telematicSettingReq.getRemStNrmlStEnbl(),
            telematicSettingReq.getTsrEnable(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getEvConsumptionUnit(),
            telematicSettingReq.getPowerLevel(),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            telematicSettingReq.getFlVsTlm(),
            telematicSettingReq.getFrVsTlm(),
            telematicSettingReq.getAutoFolding(),
            telematicSettingReq.getBackupCamDelay(),
            telematicSettingReq.geteSave(),
            telematicSettingReq.getPedEmBrkWarnAct(),
            telematicSettingReq.getRkeMemoryLinkEnable(),
            telematicSettingReq.getHandsfreeLiftgate(),
            telematicSettingReq.getTrailerLenBldAlert(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getPassiveEntrySelection(),
        };

        mTelematicsVehicleSetting2Request = new TelematicsIpcSetting2Request(newTelematicSetting2Req);
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSetting2Request);
    }

    /**
     * @brief Method to send TelematicSetting3Request for those data getting from VCPU
     */
    private void sendTelematicSetting3Request() {
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();

        byte[] newTelematicSetting3Req = new byte[]{
                telematicSettingReq.getSoundHornLockUnlock(),
                telematicSettingReq.getHeatedSeatFlStatus(),
                telematicSettingReq.getHeatedSeatFrStatus(),
                telematicSettingReq.getVentedSeatFlStatus(),
                telematicSettingReq.getVentedSeatFrStatus(),
                telematicSettingReq.getHeatedSteeringWheelStatus(),
                telematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getAutoHold(),
                telematicSettingReq.getActLaneMgt(),
                telematicSettingReq.getActLaneMgtStrength(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTrafficSignInfo(),
        };

        mTelematicIpcSetting3Request = new TelematicIpcSetting3Request(newTelematicSetting3Req);
        mIpcServiceCpuComManager.sendCommand(mTelematicIpcSetting3Request);
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Telematic Setting 3 Request
     */
    private void sendTelematicSetting3Request(int settingId, int settingValue) {
        entryLog();
        if (mUtil.getIsTelematicAckReceived()) {
            mTelematicSetup3Timer.start();
            mUtil.setIsTelematicAckReceived(false);
            TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
            mTelematicIpcSetting3Request = new TelematicIpcSetting3Request(settingId,
                    settingValue, telematicSettingReq);
            mIpcServiceCpuComManager.sendCommand(mTelematicIpcSetting3Request);
            mTelematicKind = settingId;
            mTelematicValue = settingValue;
            notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.UI_UPDATE);
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants
                    .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, new Integer[]{settingId, settingValue});
            int value;
            if (settingId == mTelematicKind) {
                value = mTelematicValue;
            } else {
                value = mPropertyValueMap.get(settingId);
            }
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.REJECTION);
        }
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Telematic Setting 4 Request
     */
    private void sendTelematicSetting4Request(int settingId, int settingValue) {
        entryLog();
        if (mUtil.getIsTelematicAckReceived()) {
            mTelematicSetup4Timer.start();
            mUtil.setIsTelematicAckReceived(false);
            TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
            mTelematicIpcSetting4Request = new TelematicIpcSetting4Request(settingId,
                    settingValue, telematicSettingReq);
            mIpcServiceCpuComManager.sendCommand(mTelematicIpcSetting4Request);
            mTelematicKind = settingId;
            mTelematicValue = settingValue;
            notifyStatus(settingId, settingValue, IpcManagerConstants.IpcRequestResult.INVALID);
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants
                    .IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED, new Integer[]{settingId, settingValue});
            int value;
            if (settingId == mTelematicKind) {
                value = mTelematicValue;
            } else {
                value = mPropertyValueMap.get(settingId);
            }
            notifyStatus(settingId, value, IpcManagerConstants.IpcRequestResult.INVALID);
        }
        exitLog();
    }


    /**
     * @brief Method to set the telematic setting request.
     * @return TelematicSettingReq : Telematic setting request.
     */
    @Override
    public TelematicSettingReq getTelemticSettingReq() {

        entryLog();

        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();

        telematicSettingReq.setAmbientLightingLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)));
        telematicSettingReq.setAutoHighBeamEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)));
        telematicSettingReq.setBsdEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)));
        telematicSettingReq.setConsumptionUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)));
        telematicSettingReq.setCorneringEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)));
        telematicSettingReq.setDistanceUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_DISTANCE)));
        telematicSettingReq.setDrlEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)));
        telematicSettingReq.setExternalLightSensorLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY)));
        telematicSettingReq.setGreetingLightsEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)));
        telematicSettingReq.setPassiveEntry((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)));
        telematicSettingReq.setRainSensorLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)));
        telematicSettingReq.setRemoteDoorUnlock((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)));
        telematicSettingReq.setResetTripB((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setResetTripA((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setSdw((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SDW_SETTING)));
        telematicSettingReq.setSdwChimeVolume(IpcServiceManagerConstants.BYTE_VALUE_ONE);
        telematicSettingReq.setSoundHornLock((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)));
        telematicSettingReq.setSoundHornRemoteStart((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)));
        telematicSettingReq.setSpeedLockDoorEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)));
        telematicSettingReq.setTemperatureUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)));
        telematicSettingReq.setLanguage((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LANGUAGE)));
        telematicSettingReq.setHourMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)));
        telematicSettingReq.setPamAlertMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PAM_ALERT_MODE)));
        telematicSettingReq.setPamChimeVolumeFront((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)));
        telematicSettingReq.setPamChimeVolumeRear((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)));
        telematicSettingReq.setDynamicGrid((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)));
        telematicSettingReq.setGreetingLightLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL)));
        telematicSettingReq.setAutoParkBrake((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)));

        telematicSettingReq.setActLaneMgt((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)));
        telematicSettingReq.setActLaneMgtStrength((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)));
        telematicSettingReq.setAutoFoldMirr((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)));
        telematicSettingReq.setAutoShowOffRoad((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD)));
        telematicSettingReq.setBackupCamDelay((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)));
        telematicSettingReq.setCallAction((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setCallRequest((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setClearPersonalData((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setDrowsyDriverAlert((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)));
        telematicSettingReq.setEasyExitD((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.EASY_EXIT_D)));
        telematicSettingReq.setEcMirrorStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setEngOffPwrDelay((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)));
        telematicSettingReq.setFlHsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFlVsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFlashLightWLock((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)));
        telematicSettingReq.setFrHsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrVsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFwrdCamGuidelines((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)));
        telematicSettingReq.setHandsfreeLiftgate((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)));
        telematicSettingReq.setHeadlightDip((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP)));
        telematicSettingReq.setHeadLightWipers((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)));
        telematicSettingReq.setHillStartAssist((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)));
        telematicSettingReq.setHpUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HP_UNITS)));
        telematicSettingReq.setHswTlm((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HSW_TLM)));
        telematicSettingReq.setHwaWhlVib((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HWA_WHL_VIB)));
        telematicSettingReq.setIlluminatedApproach((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)));
        telematicSettingReq.setIntAccentLight((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING)));
        telematicSettingReq.setMotorizedBelt((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MOTORIZED_BELT)));
        int actualNavValue = mUtil.getNavRepetitionResponseValue(mPropertyValueMap
                .get(IpcManagerConstants.Kind.NAVIGATION_REPETITION));
        telematicSettingReq.setNavigationRepetition((byte) (actualNavValue));
        telematicSettingReq.setNewSpdZoneInd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)));
        telematicSettingReq.setNightVision((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.NIGHT_VISION)));
        telematicSettingReq.setPaddleShifter((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)));
        telematicSettingReq.setPedEmBrkWarnAct((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)));
        int actualValPhoneRep = mUtil.getPhoneRepetitionResponseValue(mPropertyValueMap
                .get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));
        telematicSettingReq.setPhoneRepetition((byte) (actualValPhoneRep));
        telematicSettingReq.setPlgAlert((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)));
        telematicSettingReq.setPrivacyMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PRIVACY_MODE)));
        telematicSettingReq.setProximityWu((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PROXIMITY_WU)));
        telematicSettingReq.setRdyToDrive((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP)));
        telematicSettingReq.setRearBrkAsst((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PAM_ALERT_MODE)));
        telematicSettingReq.setRestoreApp((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setRestoreDefaultSetting((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setRkeMemoryLinkEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)));
        telematicSettingReq.setSpeedUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_SPEED)));
        telematicSettingReq.setSteerFeel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.STEER_FEEL)));
        telematicSettingReq.setSuspAutoEntExt((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)));
        telematicSettingReq.setSuspAuxMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)));
        telematicSettingReq.setSuspDispMessage((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)));
        telematicSettingReq.setSuspTireJack((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)));
        telematicSettingReq.setSvcDelay((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SVC_DELAY)));
        telematicSettingReq.setSvcGuidelines((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SVC_GUIDELINES)));
        telematicSettingReq.setTheftAlarmNotification((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION)));
        telematicSettingReq.setThirdRowPwRlkt((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT)));
        telematicSettingReq.setTiltMirrRev((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)));
        telematicSettingReq.setTireFillAlert((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)));
        telematicSettingReq.setTorqueUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TORQUE_UNIT)));
        telematicSettingReq.setTrafficSignInfo((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)));
        telematicSettingReq.setTrafficSignWarn((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)));
        telematicSettingReq.setTrafficSignAssist((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)));
        telematicSettingReq.setTrailName((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TRAIL_NAME)));
        telematicSettingReq.setVirtualWall((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.VIRTUAL_WALL)));

        telematicSettingReq.setWindowsWithFob((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB)));

        telematicSettingReq.setAutoUnlockDoorExit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)));
        telematicSettingReq.setFlashLightWLock((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)));
        telematicSettingReq.setHeadlightsOffDelay((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)));
        telematicSettingReq.setLdwIntensity((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)));
        telematicSettingReq.setLdwSensibility((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)));
        telematicSettingReq.setTyrePressureUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_PRESSURE)));
        telematicSettingReq.setFsfcwPlusSetting((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)));
        telematicSettingReq.setFsfcwPlusActivationMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)));
        telematicSettingReq.setRemStNrmlStEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)));
        telematicSettingReq.setTsrEnable((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)));
        telematicSettingReq.setEpbMaintenanceMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE)));
        telematicSettingReq.setEvConsumptionUnit((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION)));
        telematicSettingReq.setPowerLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.POWER_LEVEL)));
        telematicSettingReq.setProfileNumber((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setProfileSaveRecall((byte) IpcManagerConstants.DEFAULT_INT_VALUE);

        telematicSettingReq.setHeatedSeatFlStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS)));
        telematicSettingReq.setHeatedSeatFrStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS)));
        telematicSettingReq.setVentedSeatFlStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS)));
        telematicSettingReq.setVentedSeatFrStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS)));
        telematicSettingReq.setHeatedSteeringWheelStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS)));
        telematicSettingReq.setAutoFolding((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)));
        telematicSettingReq.seteSava((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.E_SAVE)));
        telematicSettingReq.setSignCaptureModeReq((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)));
        telematicSettingReq.setNewSpdZoneInd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)));
        telematicSettingReq.setEchargeSocRange((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE)));
        telematicSettingReq.setTrailerLenBldAlert((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)));
        telematicSettingReq.setWiFi((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.WIFI)));
        telematicSettingReq.setFlHsTlm((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FL_HS_TLM)));
        telematicSettingReq.setFrHsTlm((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FR_HS_TLM)));
        telematicSettingReq.setFlVsTlm((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FL_VS_TLM)));
        telematicSettingReq.setFrVsTlm((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FR_VS_TLM)));
        telematicSettingReq.setEcMirrorStatus((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.EC_MIRROR_STATUS)));
        telematicSettingReq.setCallAction((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.CALL_ACTION)));
        telematicSettingReq.setCallRequest((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.CALL_REQUEST)));
        telematicSettingReq.setPAssiveEntrySelection((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION)));

        //DT25
        telematicSettingReq.setRearSeatReminder((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FOA_ALERT_TYPE)));
        telematicSettingReq.setPowerLevel((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PWRLEV)));
        telematicSettingReq.setSmartPhoneAsKey((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SPAAK)));
        telematicSettingReq.setActive_Park_Mode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE)));
        telematicSettingReq.setActive_Park_Prox_Chime((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME)));
        telematicSettingReq.setTrailerLightCheck((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)));
        telematicSettingReq.setPower_Side_Step((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.POWER_SIDE_STEP)));
        telematicSettingReq.setStaticGrid((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.STATIC_GRID)));
        telematicSettingReq.setSusp_Flsh_Lght_Low((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW)));
        telematicSettingReq.setSusp_Sound_Hrn_Low((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW)));
        telematicSettingReq.setTrailerBrkType((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE)));
        telematicSettingReq.setTrailer_Name((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TRAILER_NAME)));
        telematicSettingReq.setTrailer_Num((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TRAILER_NUMBER)));
        telematicSettingReq.setTrailerDetectionBlindSpot((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)));

        //DT25
        telematicSettingReq.setYear1((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.YEAR1)));
        telematicSettingReq.setYear2((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.YEAR2)));
        telematicSettingReq.setYear3((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.YEAR3)));
        telematicSettingReq.setYear4((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.YEAR4)));
        telematicSettingReq.setMonth1((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MONTH1)));
        telematicSettingReq.setMonth2((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MONTH2)));
        telematicSettingReq.setDay1((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DAY1)));
        telematicSettingReq.setDay2((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.DAY2)));
        telematicSettingReq.setHour1((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HOUR1)));
        telematicSettingReq.setHour2((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.HOUR2)));
        telematicSettingReq.setMinute1((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MINUTE1)));
        telematicSettingReq.setMinute2((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.MINUTE2)));
        telematicSettingReq.setParkSenseSignalView((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW)));

        telematicSettingReq.setSelectableTireFillRrAlertPress((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS)));
        telematicSettingReq.setSelectableTireFillFtAlertPress((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS)));

        telematicSettingReq.setTrafficSignAssistOffsetKph((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TSI_OFFSET_KPH)));
        telematicSettingReq.setTrafficSignAssistOffsetMph((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TSI_OFFSET_MPH)));

        telematicSettingReq.setAux1Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE)));
        telematicSettingReq.setAux2Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE)));
        telematicSettingReq.setAux3Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE)));
        telematicSettingReq.setAux4Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE)));
        telematicSettingReq.setAux5Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE)));
        telematicSettingReq.setAux6Pwrmd((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE)));

        telematicSettingReq.setAux1Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_ONE_TYPE)));
        telematicSettingReq.setAux2Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_TWO_TYPE)));
        telematicSettingReq.setAux3Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_THREE_TYPE)));
        telematicSettingReq.setAux4Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FOUR_TYPE)));
        telematicSettingReq.setAux5Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FIVE_TYPE)));
        telematicSettingReq.setAux6Type((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_SIX_TYPE)));

        telematicSettingReq.setAux1HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE)));
        telematicSettingReq.setAux2HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE)));
        telematicSettingReq.setAux3HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE)));
        telematicSettingReq.setAux4HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE)));
        telematicSettingReq.setAux5HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE)));
        telematicSettingReq.setAux6HlEnbl((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE)));

        telematicSettingReq.setRearGgtWithCargoLights((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT)));
        telematicSettingReq.setEpbServiceMode((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.EPB_SERVICE_MODE)));
        telematicSettingReq.setTurnSignalView((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW)));
        telematicSettingReq.setFuelSaverDisplay((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.FUEL_SAVER_DISP)));
        telematicSettingReq.setDefaultRideHeight((byte) ((int) mPropertyValueMap
                .get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)));

        exitLog();
        return telematicSettingReq;
    }

    @Override
    public void notifyStatus(int kind, int settingValue, int requestResult) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyStatus(kind, settingValue, requestResult);
        }
        exitLog();
    }

    @Override
    public void notifyStatus(int status) {
        entryLog();
        exitLog();
    }

    @Override
    public void setLastReqResult(int requestResult) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).setLastReqResult(requestResult);
        }
        exitLog();
    }

    @Override
    public void notifyAllStatus(int type, byte[] data, int requestResult) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyAllStatus(type, data, requestResult);
        }
        exitLog();
    }

    @Override
    public void subscribeIpcFormatterListener(IIpcFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_MANAGER_SUBSCRIBE_IPC_FORMAT_LISTENER_NULL);
        }
        exitLog();
    }

    @Override
    public void unsubscribeIpcFormatterListener(IIpcFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_MANAGER_UNSUBSCRIBE_IPC_FORMAT_LISTENER_NULL);
        }
        exitLog();
    }

    @Override
    public void notifyWorkingStatus(boolean workingStatus) {
        entryLog();
        exitLog();
    }


    @Override
    public void notifyNavigationStatus(boolean workingStatus) {
        entryLog();
        exitLog();
    }

    @Override
    public void notifyAllData(int kind, byte[] data) {
        if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
            processCommandBasedOnIgnValue(kind, data);
        } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS) {
            processCommand2BasedOnIgnValue(kind, data);
        } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
            if (mUtil.getIsSendRequestAfterIgnOn()) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                        "getting response after IgnOn");
                if (mUtil.checkForValidValue(data, kind)) {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                            "Valid values recieved");
                    mUtil.isCanFailure(false);
                    mIsFirstResponseRec = false;
                    setSettingCommandWl(kind, data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                } else {
                    mTelematicKind = IpcManagerConstants.INVALID_VALUE;
                    mUtil.isCanFailure(true);
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                            Arrays.toString(data));
                    notifyAllStatus(kind, data, IpcManagerConstants.IpcRequestResult.INVALID);
                    setLastReqResult(IpcManagerConstants.IpcRequestResult.INVALID);
                }
            } else {
                if (mUtil.checkForValidValue(data, kind)) {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                            "Valid values recieved");
                    mUtil.isCanFailure(false);
                    setSettingCommandWl(kind, data, IpcManagerConstants.IpcRequestResult.SUCCESS);
                } else {
                    mUtil.isCanFailure(true);
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                            Arrays.toString(data));
                    setSettingCommandWl(kind, data, IpcManagerConstants.IpcRequestResult.FAILURE);
                }

            }
        } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS) {
            if (mUtil.getIsSendRequest3AfterIgnOn()) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                        "getting response after IgnOn for telematic3");
                if (mUtil.checkForValidValue(data, kind)) {
                    if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.PROMASTER)) {
                        notifyAllStatus(kind, data.clone(), IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                        setSetting3Command(kind, data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                        sendTelematicSetting3Request();
                    } else if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.MX)) {
                        notifyAllStatus(kind, data.clone(), IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                        setSetting3Command(kind, data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                    } else {
                        TraceLog.log("Not applicable for other vehicle model");
                    }

                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                            Arrays.toString(data));
                    notifyAllStatus(kind, data, IpcManagerConstants.IpcRequestResult.FAILURE);
                }
            } else {
                if (!mUtil.getIsTelematicAckReceived()) {
                    resetTelematicSetting3Timer();
                    mUtil.setIsTelematicAckReceived(true);
                }
                setSetting3Command(kind, data, IpcManagerConstants.IpcRequestResult.SUCCESS);
            }
        } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS) {
            if (mUtil.getIsSendRequest4AfterIgnOn()) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                        "getting response after IgnOn for telematic4");
                if (mUtil.checkForValidValue(data, kind)) {
                    notifyAllStatus(kind, data.clone(), IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                    setSetting4Command(data);
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                            Arrays.toString(data));
                    notifyAllStatus(kind, data, IpcManagerConstants.IpcRequestResult.INVALID);
                }
            } else {
                if (!mUtil.getIsTelematicAckReceived()) {
                    mUtil.setIsTelematicAckReceived(true);
                    resetTelematicSetting4Timer();
                }
                notifyAllStatus(kind, data.clone(), IpcManagerConstants.IpcRequestResult.INVALID);
                setSetting4Command(data);
            }
        } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23) {
            processCommand2BasedOnIgnValueDt25(kind, data);
        } else {
            TraceLog.log("notifyAllData() Invalid request type");
        }
    }

    /**
     * @brief Method to process the data based on mIsSendRequest2AfterIgnOn  value
     * @param kind subCommand value in int format
     * @param data data received from VCPU in byte[] format
     */
    private void processCommand2BasedOnIgnValue(int kind, byte[] data) {
        String vehicleModel = mUtil.getVehicleModelName();
        if (mUtil.getIsSendRequest2AfterIgnOn()
                && (vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA)
                || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.TIPO)
                || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.BEV)
                || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.DUCATO)
                || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.PROMASTER))) {
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                    "getting responce after IgnOn for telematic2");
            if (mUtil.checkForValidValueForIpc2(data)) {
                setSetting2Command(kind, data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                sendTelematicSetting2Request();
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                        Arrays.toString(data));
                notifyAllStatus(kind, data, IpcManagerConstants.IpcRequestResult.FAILURE);
            }
        } else {
            if (!mUtil.getIsTelematicAckReceived()) {
                resetTelematicSetting2Timer();
                mUtil.setIsTelematicAckReceived(true);
            }

            setSetting2Command(kind, data, IpcManagerConstants.IpcRequestResult.SUCCESS);
        }
    }


    /**
     * @brief Method to process the data based on mIsSendRequest2AfterIgnOn  value
     * @param data data received from VCPU in byte[] format
     */
    private void processCommandBasedOnIgnValue(int kind, byte[] data) {
        String vehicleModel = mUtil.getVehicleModelName();
        if (mUtil.getIsSendRequestAfterIgnOn()) {
            if (mUtil.checkForValidValue(data, kind)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                        "getting response after IgnOn");
                int drlEnableValue = data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS];
                if (vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.RENEGADE)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.TIPO)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.BEV)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.DUCATO)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA)
                        || vehicleModel.equals(IpcServiceManagerConstants.VehicleModel.PROMASTER)) {
                    updateTelematicData(data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                    getSendOnlySignalValues(kind, vehicleModel);
                    sendTelematicSettingRequest();
                    mIsFirstResponseRec = true;
                } else if (mUtil.isVehicleMx() && !getDrlEnableProxiValue()
                        && drlEnableValue == IpcManagerConstants.DRLENABLE_OFF) {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                            " For MX processCommandBasedOnIgnValue() Ignition DRLENABLE OFF : "
                                    + drlEnableValue);
                    mIsFirstResponseRec = false;
                    setSettingCommand(data);
                    sendTelematicSettingRequest();
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                            " For MX processCommandBasedOnIgnValue() Ignition DRLENABLE ON : "
                                    + drlEnableValue);
                    mIsFirstResponseRec = false;
                    setSettingCommand(data);
                }
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                        Arrays.toString(data));
                notifyAllStatus(kind, data, IpcManagerConstants.IpcRequestResult.FAILURE);
            }
        } else {
            setSettingCommand(data);
        }
    }

    @Override
    public void notifyDisplayInfo(byte[] data) {
        entryLog();
        exitLog();
    }

    @Override
    public void startTimer() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Interface to subscribe for VehiclePwrManager notification.
     */
    @Override
    public void subscribeVehiclePwrListener() {
        entryLog();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        exitLog();
    }

    @Override
    public void subscribeCpuComListener() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to notify the status
     * @param data :Received from CpuComService
     */
    private void setSettingCommand(byte[] data) {
        entryLog();
        int ipcTelematicSetupAck;
        if (mIsFirstResponseRec) {
            int ipcReceptionValue = (int) data[IpcManagerConstants.IpcVehicleSettingIndex.NON_RECEPTION_SIGNAL];
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_CMD_NON_RECEPTION_SIGNAL,
                    ipcReceptionValue);
            if (ipcReceptionValue == IpcManagerConstants.IpcReceiptValue.RECEIPT) {
                resetTimer();
                mTelematicReceptionCount = IpcManagerConstants.DEFAULT_INT_VALUE;
                ipcTelematicSetupAck = data[IpcManagerConstants.IpcVehicleSettingIndex.TELEMATIC_SETUP_ACK];
                mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_SETUP_ACK,
                        ipcTelematicSetupAck);
                if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.ACK_OK) {
                    mUtil.setIsTelematicAckReceived(true);
                    mUtil.setmIsInvalidValuesReceived(true);
                    updateTelematicData(data, IpcManagerConstants.IpcRequestResult.SUCCESS);
                } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.ACK_KO) {
                    mUtil.setIsTelematicAckReceived(true);
                    mUtil.setmIsInvalidValuesReceived(true);
                    if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA,
                                Arrays.toString(Util.getInstance().getIpcVehicleSetupData()));
                        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                                Util.getInstance().getIpcVehicleSetupData(),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    } else {
                        if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                            notifyTelematicSetupChange(mTelematicKind,
                                    mPropertyValueMap.get(mTelematicKind),
                                    IpcManagerConstants.IpcRequestResult.FAILURE);
                        }
                    }
                    showSettingErrorPopup(IpcManagerConstants.IpcRequestResult.FAILURE);
                } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.NO_ACK_REQUIRED) {
                    if (!mUtil.getIsTelematicAckReceived() && mUtil.ismIsInvalidValuesReceived()) {
                        mUtil.setIsTelematicAckReceived(true);
                        mUtil.setmIsInvalidValuesReceived(true);
                        if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA,
                                    Arrays.toString(Util.getInstance().getIpcVehicleSetupData()));
                            notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                                    Util.getInstance().getIpcVehicleSetupData(),
                                    IpcManagerConstants.IpcRequestResult.FAILURE);
                        } else {
                            if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                                notifyTelematicSetupChange(mTelematicKind,
                                        mPropertyValueMap.get(mTelematicKind),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                            } else {
                                updateTelematicData(data, IpcManagerConstants.IpcRequestResult.SUCCESS);
                            }
                        }
                    } else {
                        mUtil.setIsTelematicAckReceived(true);
                        mUtil.setmIsInvalidValuesReceived(true);
                        updateTelematicData(data, IpcManagerConstants.IpcRequestResult.SUCCESS);
                    }
                } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.DEFAULT) {
                    if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                            && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND) {
                        notifyStatus(mTelematicKind,
                                IpcManagerConstants.DEFAULT_BYTE_VALUE_FF,
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    }
                    mUtil.setIsTelematicAckReceived(false);
                    mUtil.setmIsInvalidValuesReceived(false);
                } else {
                    TraceLog.log("ipcTelematicSetupAck " + ipcTelematicSetupAck);
                }
            } else if (ipcReceptionValue == IpcManagerConstants.IpcReceiptValue.NOT_RECEIPT) {
                resetTimer();
                mLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_RECEPTION_COUNT, mTelematicReceptionCount);
                mTelematicReceptionCount++;
                if (mTelematicReceptionCount > IpcManagerConstants.DEFAULT_INT_VALUE
                        && mTelematicReceptionCount <= IpcManagerConstants.INITIAL_VALUE_THREE) {
                    mHmiTimer.start();
                    mIpcServiceCpuComManager.sendCommand(getPreviousTelematicRequest());
                } else if (mTelematicReceptionCount == IpcManagerConstants.MAX_IPC_RECEIPT) {
                    showSettingErrorPopup(IpcManagerConstants.IpcRequestResult.INVALID);
                    mUtil.setIsTelematicAckReceived(true);
                    mUtil.setmIsInvalidValuesReceived(true);
                    mTelematicReceptionCount = IpcManagerConstants.DEFAULT_INT_VALUE;
                    if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                            && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND) {
                        notifyStatus(IpcManagerConstants.Kind.TELEMATICSETUPACK,
                                IpcManagerConstants.DEFAULT_BYTE_VALUE_FF,
                                IpcManagerConstants.IpcRequestResult.INVALID);
                        mTelematicKind = IpcManagerConstants.INVALID_VALUE;
                    }
                } else {
                    TraceLog.log("TelematicReceptionCount count " + mTelematicReceptionCount);
                }
            } else {
                TraceLog.log("ipcReceptionValue " + ipcReceptionValue);
            }
        } else {
            ipcTelematicSetupAck = (int) data[IpcManagerConstants.IpcVehicleSettingIndex.TELEMATIC_SETUP_ACK];
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_FIRST_DATA_RECEIVED_TEL_ACK,
                    ipcTelematicSetupAck);
            if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.DEFAULT) {
                mUtil.setIsTelematicAckReceived(false);
                mIsFirstResponseRec = false;
            } else {
                mUtil.setIsTelematicAckReceived(true);
                mIsFirstResponseRec = true;
                updateTelematicData(data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
            }
        }
        exitLog();
    }

    /**
     * @param data          :Received from CpuComService
     * @param requestResult : request result type
     * @brief Method to update Telematic data
     */
    private void updateTelematicData(byte[] data, int requestResult) {
        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                " updateTelematicData() DRLEnable response data : "
                        + (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS]);
        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        if (mUtil.isValidVehicleModelForDrl()) {
            if (!mIsDayTimeRunningLightAvailable) {
                if (mUtil.isVehicleMx()) {
                    data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS]
                            = IpcManagerConstants.DRLENABLE_ON;
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                            " For MX updateTelematicData() Default Value DRLENABLE : "
                                    + (int) data[IpcManagerConstants.IpcVehicleSettingIndex
                                    .LIGHT_DAYTIME_RUNNING_LIGHTS]);
                } else {
                    mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                            IpcManagerConstants.INITIAL_VALUE);
                    data[IpcManagerConstants.IpcVehicleSettingIndex
                            .LIGHT_DAYTIME_RUNNING_LIGHTS]
                            = (byte) ((int) mPropertyValueMap.get(
                            IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                            " updateTelematicData() Default Value DRLENABLE : "
                                    + (int) data[IpcManagerConstants.IpcVehicleSettingIndex
                                    .LIGHT_DAYTIME_RUNNING_LIGHTS]);
                }
            }
        }
        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                data.clone(), requestResult);
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.AMBIENT_LIGHTING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.AMBIENT_LIGHTING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.AMBIENT_LIGHTING]);

            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING),
                    requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_HIGH_BEAMS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_HIGH_BEAMS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_HIGH_BEAMS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS),
                    requestResult);

        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.BSD_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.BSD_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.BSD_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_FUEL_CONSUMPTION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_FUEL_CONSUMPTION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_FUEL_CONSUMPTION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_CORNERING_LIGHTS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_CORNERING_LIGHTS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_CORNERING_LIGHTS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_DISTANCE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_DISTANCE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_DISTANCE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE), requestResult);
        }

        if (mUtil.isValidVehicleModelForDrl() && !mIsDayTimeRunningLightAvailable) {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DRLENABLE_FSS_VALUE,
                    " updateTelematicData() Value of Day Time Flag : " + !mIsDayTimeRunningLightAvailable);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_PROCESS_CHANGE,
                    " updateTelematicData() Process Daytime running light change");
            if (data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS]
                    != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                    && data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS]
                    != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS]);
                notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS), requestResult);
            }
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_HEADLIGHT_SENSITIVITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_HEADLIGHT_SENSITIVITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_HEADLIGHT_SENSITIVITY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_GREETING_LIGHTS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_GREETING_LIGHTS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LIGHT_GREETING_LIGHTS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_PASSIVE_ENTRY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_PASSIVE_ENTRY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_PASSIVE_ENTRY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.MIRROR_RAIN_SENSOR]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.MIRROR_RAIN_SENSOR]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.MIRROR_RAIN_SENSOR]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_REMOTE_DOOR_UNLOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_REMOTE_DOOR_UNLOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_REMOTE_DOOR_UNLOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_SETTING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_SETTING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SDW_SETTING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_SETTING]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SDW_SETTING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_CHIME_VOLUME]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_CHIME_VOLUME]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_CHIME_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.SDW_CHIME_VOLUME]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_CHIME_VOLUME), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_LOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_REMOTE_START]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_REMOTE_START]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_REMOTE_START]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START),
                    requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.SPEED_LOCK_DOOR_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.SPEED_LOCK_DOOR_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.SPEED_LOCK_DOOR_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_TEMPERATURE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_TEMPERATURE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)) {
            mPropertyValueMap.put(
                    IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.UNITS_TEMPERATURE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.LANGUAGE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.LANGUAGE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)) {
            mPropertyValueMap.put(
                    IpcManagerConstants.Kind.LANGUAGE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.LANGUAGE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LANGUAGE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE), requestResult);

        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.HOUR_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.HOUR_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.HOUR_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_FRONT_VOLUME]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_FRONT_VOLUME]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_FRONT_VOLUME]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_REAR_VOLUME]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_REAR_VOLUME]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.PAM_ALERT_REAR_VOLUME]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.PHONE_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.PHONE_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.PHONE_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.AUDIO_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.AUDIO_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUDIO_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUDIO_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.AUDIO_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUDIO_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUDIO_REPETITION), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.GREETING_LIGHTS_LEVEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.GREETING_LIGHTS_LEVEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.GREETING_LIGHTS_LEVEL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL), requestResult);
        }


        if (data[IpcManagerConstants.IpcVehicleSettingIndex.BRAKES_AUTO_PARK_BRAKE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.BRAKES_AUTO_PARK_BRAKE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.BRAKES_AUTO_PARK_BRAKE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.NAVIGATION_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.NAVIGATION_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.NAVIGATION_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_FOLDING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_FOLDING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.AUTO_FOLDING]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex.DYNAMIC_GRID]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex.DYNAMIC_GRID]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex.DYNAMIC_GRID]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID), requestResult);
        }

        if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND
                && mUtil.isSendOnlySignal(mTelematicKind)) {
            notifyTelematicSetupChange(mTelematicKind, mPropertyValueMap.get(mTelematicKind), requestResult);
        }
    }


    /**
     * @param data          :Received from CpuComService
     * @param requestResult : Request result type
     * @brief Method to notify the status
     */
    private void setSetting2Command(int kind, byte[] data, int requestResult) {
        entryLog();
        notifyAllStatus(kind, data.clone(), requestResult);
        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_AUTO_UNLOCK_ON_EXIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_AUTO_UNLOCK_ON_EXIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_AUTO_UNLOCK_ON_EXIT]);
            notifyStatus(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_FLASH_LIGHTS_WITH_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_FLASH_LIGHTS_WITH_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)) {
            mPropertyValueMap.put(
                    IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_FLASH_LIGHTS_WITH_LOCK]);
            notifyStatus(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.LIGHT_HEADLIGHT_OFF_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.LIGHT_HEADLIGHT_OFF_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)) {
            mPropertyValueMap.put(
                    IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.LIGHT_HEADLIGHT_OFF_DELAY]);
            notifyStatus(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_INTENSITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_INTENSITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)) {
            mPropertyValueMap.put(
                    IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_INTENSITY]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_SENSIBILITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_SENSIBILITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.LDW_SENSIBILITY]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE]);
            notifyStatus(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE), requestResult);
        }

        if ((data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_FDBK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_FDBK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_SNA)
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_FDBK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_FDBK]);
            notifyStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_SETTING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_SETTING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_SETTING]);
            notifyStatus(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_ACTIVATION_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_ACTIVATION_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_ACTIVATION_MODE]);
            notifyStatus(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.REM_ST_NRM_ST_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.REM_ST_NRM_ST_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.REM_ST_NRM_ST_ENABLE]);
            notifyStatus(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.TSR_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.TSR_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.TSR_ENABLE]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_MODE]);
            notifyStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_EV_CONSUMPTION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_EV_CONSUMPTION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_EV_CONSUMPTION]);
            notifyStatus(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.POWER_LEVEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.POWER_LEVEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_LEVEL)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.POWER_LEVEL,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.POWER_LEVEL]);
            notifyStatus(IpcManagerConstants.Kind.POWER_LEVEL,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_LEVEL), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.BACKUP_CAM_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.BACKUP_CAM_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.BACKUP_CAM_DELAY]);
            notifyStatus(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.E_SAVE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.E_SAVE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.E_SAVE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.E_SAVE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.E_SAVE]);
            notifyStatus(IpcManagerConstants.Kind.E_SAVE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.E_SAVE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.PED_EM_BRK_WARN_ACT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.PED_EM_BRK_WARN_ACT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.PED_EM_BRK_WARN_ACT]);
            notifyStatus(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.RKE_MEMORY_LINK_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.RKE_MEMORY_LINK_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.RKE_MEMORY_LINK_ENABLE]);
            notifyStatus(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.HANDS_FREE_LIFT_GATE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.HANDS_FREE_LIFT_GATE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.HANDS_FREE_LIFT_GATE]);
            notifyStatus(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex2.TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                    requestResult);
        }

        if (data.length > IpcManagerConstants.IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY]);
            notifyStatus(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR), requestResult);
        }

        if (data.length > IpcManagerConstants.IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION]);
            notifyStatus(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION), requestResult);
        }

        exitLog();
    }


    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    private void setSettingCommandWl(int kind, byte[] data, int requestResult) {
        entryLog();
        int ipcTelematicSetupAck;
        if (mIsFirstResponseRec) {
            ipcTelematicSetupAck = (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK];
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_SETUP_ACK,
                    ipcTelematicSetupAck);
            if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.ACK_OK) {
                resetWlTimer();
                resetCyclicTimer();
                mUtil.setIsTelematicAckReceived(true);
                mUtil.isCanFailure(false);
                mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                if (mUtil.isVehicleDt25()) {
                    updateTelematicDataDt25_A7(data, requestResult);
                } else {
                    updateTelematicDataWl(data);
                }
            } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.ACK_KO) {
                resetWlTimer();
                resetCyclicTimer();
                mUtil.setIsTelematicAckReceived(true);
                mUtil.isCanFailure(false);
                mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                if (mTelematicKind == IpcManagerConstants.LIST_DATA_KIND) {
                    if (mUtil.isVehicleDt25()) {
                        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA_WL,
                                Arrays.toString(Util.getInstance().getIpcVehicleSetupDT25Data()));
                        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                Util.getInstance().getIpcVehicleSetupDT25Data(),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    } else {
                        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA_WL,
                                Arrays.toString(Util.getInstance().getIpcVehicleSetupWlData()));
                        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                                Util.getInstance().getIpcVehicleSetupWlData(),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                    }
                } else {
                    if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                        notifyTelematicSetupChange(mTelematicKind,
                                mPropertyValueMap.get(mTelematicKind),
                                IpcManagerConstants.IpcRequestResult.FAILURE);
                        showSettingErrorPopup(IpcManagerConstants.IpcRequestResult.FAILURE);
                    }
                }
                mTelematicKind = IpcManagerConstants.INVALID_VALUE;
            } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.NO_ACK_REQUIRED) {
                if (!mUtil.getIsTelematicAckReceived()) {
                    mLoggerInstance.debug(IpcServiceManagerConstants
                            .IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_RECEPTION_COUNT, mNoAckRequiredCount);
                    if (mTelematicKind != IpcManagerConstants.INVALID_VALUE) {
                        mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                                "Telematic Kind not invalid");
                        if (mNoAckRequiredCount == IpcManagerConstants.INITIAL_VALUE) {
                            resetWlTimer();
                            resetCyclicTimer();
                            mCyclicTimer.start();
                            mNoAckRequiredCount++;
                        } else if (mNoAckRequiredCount > IpcManagerConstants.INITIAL_VALUE) {
                            resetWlTimer();
                            resetCyclicTimer();
                            mUtil.setIsTelematicAckReceived(true);
                            mUtil.isCanFailure(false);
                            if (mTelematicKind != IpcManagerConstants.LIST_DATA_KIND) {
                                notifyTelematicSetupChange(mTelematicKind, mPropertyValueMap.get(mTelematicKind),
                                        IpcManagerConstants.IpcRequestResult.FAILURE);
                            } else {
                                if (mUtil.isVehicleDt25()) {
                                    mLoggerInstance.debug(
                                            IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA_WL,
                                            Arrays.toString(Util.getInstance().getIpcVehicleSetupDT25Data()));
                                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants
                                                    .IPC_VEHICLE_SETTING_STATUS_WL,
                                            Util.getInstance().getIpcVehicleSetupDT25Data(),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                                } else {
                                    mLoggerInstance.debug(
                                            IpcServiceManagerConstants.IPC_FORMATTER_SET_SETTING_LIST_DATA_WL,
                                            Arrays.toString(Util.getInstance().getIpcVehicleSetupWlData()));
                                    notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants
                                                    .IPC_VEHICLE_SETTING_STATUS_WL,
                                            Util.getInstance().getIpcVehicleSetupWlData(),
                                            IpcManagerConstants.IpcRequestResult.FAILURE);
                                }
                            }
                            mTelematicKind = IpcManagerConstants.INVALID_VALUE;
                            showSettingErrorPopup(IpcManagerConstants.IpcRequestResult.FAILURE);
                            mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                        } else {
                            TraceLog.log("NoAckRequiredCount  " + mNoAckRequiredCount);
                        }
                    } else {
                        resetWlTimer();
                        resetCyclicTimer();
                        mUtil.setIsTelematicAckReceived(true);
                        mUtil.isCanFailure(false);
                        mLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_FORMATTER_TEL_STATUS_ACK_NO_ACK_REQUIRED_REQ_INVALID);
                    }
                } else {
                    mUtil.isCanFailure(false);
                    mLoggerInstance.info(IpcServiceManagerConstants
                                    .IPC_FORMATTER_RECEIVED_CMD_TEL_STATUS_ACK_NO_ACK_REQUIRED,
                            "Received cmd with no request from each AppService has been received..");
                    if (mUtil.isVehicleDt25()) {
                        updateTelematicDataDt25_A7(data, requestResult);
                    } else {
                        updateTelematicDataWl(data);
                    }
                }
            } else if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.DEFAULT) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                        "TelematicACK FF values recieved");
                resetWlTimer();
                resetCyclicTimer();
                mUtil.setIsTelematicAckReceived(false);
                mUtil.isCanFailure(true);
                mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                        && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND) {

                    showSettingErrorPopup(IpcManagerConstants.IpcRequestResult.FAILURE);
                    notifyStatus(mTelematicKind, IpcManagerConstants.DEFAULT_BYTE_VALUE_FF,
                            IpcManagerConstants.IpcRequestResult.FAILURE);
                    mTelematicKind = IpcManagerConstants.INVALID_VALUE;
                }
            } else {
                TraceLog.log("TelematicSetupAck  " + ipcTelematicSetupAck);
            }
        } else {
            getSendOnlySignalValues(kind, mUtil.getVehicleModelName());
            ipcTelematicSetupAck = (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK];
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_FIRST_DATA_RECEIVED_TEL_ACK,
                    ipcTelematicSetupAck);
            if (ipcTelematicSetupAck == IpcManagerConstants.TelematicAck.DEFAULT) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                        "All FF values recieved");
                mUtil.setIsTelematicAckReceived(false);
                mUtil.isCanFailure(true);
                mIsFirstResponseRec = false;
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                        "Valid values recieved");
                resetWlTimer();
                resetCyclicTimer();
                mIsFirstResponseRec = true;
                mUtil.setIsTelematicAckReceived(true);
                mUtil.isCanFailure(false);
                mNoAckRequiredCount = IpcManagerConstants.INITIAL_VALUE;
                if (mUtil.isVehicleDt25()) {
                    setLastReqResult(requestResult);
                    updateTelematicDataDt25_A7(data, requestResult);
                } else {
                    updateTelematicDataWl(data);
                }
            }
        }

    }

    /**
     * @brief Method to update Telematic data for WL
     * @param data :Received from CpuComService
     */
    private void updateTelematicDataWl(byte[] data) {
        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                " updateTelematicDataWl response data DLREnable: "
                        + (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);

        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        if (mUtil.isValidVehicleModelForDrl()) {
            if (!mIsDayTimeRunningLightAvailable) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        IpcManagerConstants.INITIAL_VALUE);
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                        = (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                        " updateTelematicDataWl() Default Value DRLEnable : "
                                + (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            }
        }

        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL, data.clone(),
                IpcManagerConstants.IpcRequestResult.INVALID);
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (!mIsDayTimeRunningLightAvailable) {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DRLENABLE_FSS_VALUE,
                    " updateTelematicDataWl mIsDayTimeRunningLightAvailable: " + !mIsDayTimeRunningLightAvailable);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_PROCESS_CHANGE,
                    " updateTelematicDataWl() Process DRLEnable change");
            if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                    != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                    && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                    != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
                notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS),
                        IpcManagerConstants.IpcRequestResult.INVALID);
            }
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.EASY_EXIT_D,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.EASY_EXIT_D,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.HP_UNITS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.HP_UNITS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.HWA_WHL_VIB,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex
                            .HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.HWA_WHL_VIB,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LANGUAGE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LANGUAGE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MOTORIZED_BELT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MOTORIZED_BELT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MOTORIZED_BELT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MOTORIZED_BELT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.NIGHT_VISION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.NIGHT_VISION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.NIGHT_VISION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.NIGHT_VISION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PROXIMITY_WU,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PROXIMITY_WU,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SDW_SETTING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SDW_SETTING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_SPEED,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_SPEED,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_FEEL)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.STEER_FEEL,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.STEER_FEEL,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_FEEL),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SVC_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SVC_GUIDELINES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.THIRD_ROW_PWR_LKT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.THIRD_ROW_PWR_LKT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.THIRD_ROW_PWR_LKT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TORQUE_UNIT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TORQUE_UNIT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.VIRTUAL_WALL)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.VIRTUAL_WALL,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.VIRTUAL_WALL,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.VIRTUAL_WALL),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }

        if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND
                && mUtil.isSendOnlySignal(mTelematicKind)) {
            notifyTelematicSetupChange(mTelematicKind, mPropertyValueMap.get(mTelematicKind),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to update Telematic data for DT25
     */
    private void updateTelematicDataDt25_A7(byte[] data, int requestResult) {
        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                " updateTelematicDataWl23 response data DLREnable: "
                        + (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);

        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        if (mUtil.isValidVehicleModelForDrl()) {
            if (!mIsDayTimeRunningLightAvailable) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        IpcManagerConstants.INITIAL_VALUE);
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                        = (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                        " updateTelematicDataWl()23 Default Value DRLEnable : "
                                + (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            }
        }

        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                data.clone(), requestResult);
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT),
                    requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_DISTANCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE), requestResult);
        }
        if (!mIsDayTimeRunningLightAvailable) {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_DRLENABLE_FSS_VALUE,
                    " updateTelematicDataWl23 mIsDayTimeRunningLightAvailable: " + !mIsDayTimeRunningLightAvailable);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_PROCESS_CHANGE,
                    " updateTelematicDataWl23() Process DRLEnable change");
            if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                    != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                    && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
                    != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
                notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS), requestResult);
            }
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.EASY_EXIT_D,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.EASY_EXIT_D,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.HP_UNITS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.HP_UNITS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.IPCPROGRAMMED]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.IPCPROGRAMMED]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.IPCPROGRAMMED)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.IPCPROGRAMMED,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.IPCPROGRAMMED]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.IPCPROGRAMMED,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.IPCPROGRAMMED), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.LANGUAGE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.LANGUAGE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PROXIMITY_WU,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PROXIMITY_WU,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_SPEED,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_SPEED,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION),
                    requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES),
                    requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SVC_DELAY,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SVC_GUIDELINES,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TORQUE_UNIT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TORQUE_UNIT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.UNITS_PRESSURE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPAAK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPAAK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SPAAK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SPAAK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPAAK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SPAAK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SPAAK), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_SIDE_STEP)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.POWER_SIDE_STEP,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.POWER_SIDE_STEP,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_SIDE_STEP), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NAME)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_NAME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TRAILER_NAME,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NAME), requestResult);
        }
        if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NUMBER)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_NUMBER,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TRAILER_NUMBER,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NUMBER), requestResult);
        }
        if (data.length >= IpcManagerConstants.SIZE_OF_ARRAY) {
            if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]
                    != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                    && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]
                    != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                        (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]);
                notifyTelematicSetupChange(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT),
                        requestResult);
            }
        }

        if (mTelematicKind != IpcManagerConstants.INVALID_VALUE
                && mTelematicKind != IpcManagerConstants.LIST_DATA_KIND
                && mUtil.isSendOnlySignal(mTelematicKind)) {
            notifyTelematicSetupChange(mTelematicKind, mPropertyValueMap.get(mTelematicKind), requestResult);
        }
        mTelematicKind = IpcManagerConstants.INVALID_VALUE;
    }


    /**
     * @brief Method to notify the status
     * @param data :Received from CpuComService
     * @param requestResult : Request result data type
     */
    private void setSetting3Command(int kind, byte[] data, int requestResult) {
        entryLog();
        notifyAllStatus(kind, data.clone(), requestResult);
        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK]);
            notifyStatus(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.UNITS_SPEED]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.UNITS_SPEED]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_SPEED,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.UNITS_SPEED]);
            notifyStatus(IpcManagerConstants.Kind.UNITS_SPEED,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT]);
            notifyStatus(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.AUTO_HOLD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.AUTO_HOLD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.AUTO_HOLD]);
            notifyStatus(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT]);
            notifyStatus(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH]);
            notifyStatus(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH),
                    requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT_1]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT_1]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT_1]);
            notifyStatus(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.HWA_WHL_VIB]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.HWA_WHL_VIB]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.HWA_WHL_VIB,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.HWA_WHL_VIB]);
            notifyStatus(IpcManagerConstants.Kind.HWA_WHL_VIB,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_DELAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_DELAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_DELAY,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_DELAY]);
            notifyStatus(IpcManagerConstants.Kind.SVC_DELAY,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_GUIDELINES]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_GUIDELINES]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.SVC_GUIDELINES]);
            notifyStatus(IpcManagerConstants.Kind.SVC_GUIDELINES,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingIndex3.SAFETY_TRAFFIC_SIGN_INFORMATION]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingIndex3.SAFETY_TRAFFIC_SIGN_INFORMATION]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    (int) data[IpcManagerConstants.IpcVehicleSettingIndex3.SAFETY_TRAFFIC_SIGN_INFORMATION]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION), requestResult);
        }
        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    private void setSetting4Command(byte[] data) {
        entryLog();
        if (data[IpcManagerConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN]
                        != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    (int) data[IpcManagerConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.Settings4DataPosition.SIGN_CAPTURE_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.Settings4DataPosition.SIGN_CAPTURE_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                    (int) data[IpcManagerConstants.Settings4DataPosition.SIGN_CAPTURE_MODE]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.Settings4DataPosition.NEW_SPEED_ZONE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.Settings4DataPosition.NEW_SPEED_ZONE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    (int) data[IpcManagerConstants.Settings4DataPosition.NEW_SPEED_ZONE]);
            notifyStatus(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        if (data[IpcManagerConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                    (int) data[IpcManagerConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE]);
            notifyStatus(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                        mPropertyValueMap.get(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE),
                    IpcManagerConstants.IpcRequestResult.INVALID);
        }
        exitLog();
    }


    /**
     * @brief This method provides the previous telematic request.
     * @return TelematicsVehicleSettingRequest : Instance of TelematicsVehicleSettingRequest.
     */
    private TelematicsIpcSettingRequest getPreviousTelematicRequest() {
        return mTelematicsVehicleSettingRequest;
    }


    /**
     * @brief This method will show setting error popup
     */
    private void showSettingErrorPopup(int requestResult) {
        notifyStatus(IpcManagerConstants.Kind.SETTING_ERR_POPUP, IpcManagerConstants.TelematicAck.ACK_KO,
                requestResult);
    }



    /**
     * @brief Method to get reset timer
     */
    private void resetTimer() {
        if (mHmiTimer.isRunning()) {
            mHmiTimer.stop();
        }
        if (mHmiSendOnlySignalTimer.isRunning()) {
            mHmiSendOnlySignalTimer.stop();
        }
    }

    /**
     * @brief Method to get reset timer
     */
    private void resetWlTimer() {
        if (mHmiTimerWl.isRunning()) {
            mHmiTimerWl.stop();
        }
    }

    /**
     * @brief Method to get reset timer
     */
    private void resetCyclicTimer() {
        if (mCyclicTimer.isRunning()) {
            mCyclicTimer.stop();
        }
    }

    /**
     * @brief Method to reset TelematicSetting2Timer
     */
    private void resetTelematicSetting2Timer() {
        if (mTelematicSetup2Timer.isRunning()) {
            mTelematicSetup2Timer.stop();
        }
    }

    /**
     * @brief Method to reset TelematicSetting3Timer
     */
    private void resetTelematicSetting3Timer() {
        if (mTelematicSetup3Timer.isRunning()) {
            mTelematicSetup3Timer.stop();
        }
    }

    /**
     * @brief Method to reset TelematicSetting4Timer
     */
    private void resetTelematicSetting4Timer() {
        if (mTelematicSetup4Timer.isRunning()) {
            mTelematicSetup4Timer.stop();
        }
    }

    /**
     * @brief Method to acquiring and save the send only signal values from app services based on vehicle model
     * @param vehicleModel  : vehicleModel
     */
    private void getSendOnlySignalValues(int kind, String vehicleModel) {
        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_GET_SEND_ONLY_SIGNAL_CALLED,
                vehicleModel);
        switch (vehicleModel) {
            case IpcServiceManagerConstants.VehicleModel.MX:
                int[] comfortSeatFeatureValues;
                comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                if (comfortSeatFeatureValues != null) {
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FL_HS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLHSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FR_HS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FRHSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.HSW_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.HSWTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FL_VS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLVSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FR_VS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLVSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                            mSystemSettingManager.getStatus(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));
                }
                break;
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
                mPropertyValueMap.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                        NormalRvcServiceManager.getInstance().getGuidelineStatus());
                break;
            case IpcServiceManagerConstants.VehicleModel.DUV598:
                mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                        mSystemSettingManager.getStatus(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));
                break;
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
                mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                        mVsmServiceManager.getStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE));
                int ecMirrorStatus = mVehicleControlManager.getEcMirrorStatus();
                mPropertyValueMap.put(IpcManagerConstants.Kind.EC_MIRROR_STATUS,
                        ecMirrorStatus);
                comfortSeatFeatureValues = mComfortSeatServiceManager.getComfortSeatFeatureValues();
                if (comfortSeatFeatureValues != null) {
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FL_HS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLHSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FR_HS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FRHSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.HSW_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.HSWTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FL_VS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLVSTLM]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.FR_VS_TLM,
                            comfortSeatFeatureValues[IpcManagerConstants
                                    .ComfortSeatFeatureValues.FLVSTLM]);
                    int[] personalAccData = mPersonalAccountServiceManager.getPersonalAccData();
                    if (personalAccData != null) {
                        mPropertyValueMap.put(IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA,
                                personalAccData[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                                personalAccData[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING]);
                    }
                    mPropertyValueMap.put(IpcManagerConstants.Kind.RESET_RESTORE_APPS,
                            mSystemSettingManager.getStatus(IpcManagerConstants.Kind.RESET_RESTORE_APPS));
                    mPropertyValueMap.put(IpcManagerConstants.Kind.PRIVACY_MODE,
                            mSystemSettingManager.getStatus(IpcManagerConstants.Kind.PRIVACY_MODE));
                    mPropertyValueMap.put(IpcManagerConstants.Kind.WIFI,
                            mTbmServiceManager.getWiFiStatus());
                }
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                        mVsmServiceManager.getStatus(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE));

                int[] personalAccData = mPersonalAccountServiceManager.getPersonalAccData();
                if (personalAccData != null) {
                    mPropertyValueMap.put(IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA,
                            personalAccData[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA]);
                    mPropertyValueMap.put(IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                            personalAccData[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING]);
                }
                mPropertyValueMap.put(IpcManagerConstants.Kind.RESET_RESTORE_APPS,
                        mSystemSettingManager.getStatus(IpcManagerConstants.Kind.RESET_RESTORE_APPS));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PRIVACY_MODE,
                        mSystemSettingManager.getStatus(IpcManagerConstants.Kind.PRIVACY_MODE));
                mPropertyValueMap.put(IpcManagerConstants.Kind.WIFI,
                        mTbmServiceManager.getWiFiStatus());

                int autoTrailerLightCheck = mVsmServiceManager.getStatus(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK);
                mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                        autoTrailerLightCheck);

                if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                    if (mUtil.isVehicleDt25()) {
                        mPropertyValueMap.put(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                                mVsmServiceManager.getStatus(IpcManagerConstants.Kind.FOA_ALERT_TYPE));
                    }
                } else {
                    byte[] systemSettingsFeatureValues;
                    systemSettingsFeatureValues = mSystemSettingManager.getSystemSettingsFeatureValues(
                            IpcManagerConstants.Kind.TIME_AND_DATE);
                    if (systemSettingsFeatureValues != null) {
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR1,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.YEAR1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR2,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.YEAR2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR3,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.YEAR3]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.YEAR4,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.YEAR4]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MONTH1,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.MONTH1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MONTH2,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.MONTH2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.DAY1,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.DAY1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.DAY2,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.DAY2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.HOUR1,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.HOUR1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.HOUR2,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.HOUR2]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MINUTE1,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.MINUTE1]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.MINUTE2,
                                (int) systemSettingsFeatureValues[IpcManagerConstants.DT25Telematics.MINUTE2]);
                    }

                    byte[] vehicleFeatureValues;
                    vehicleFeatureValues = mVehicleControlManager.getVehicleFeatureValues(
                            IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT);
                    if (vehicleFeatureValues != null) {
                        mPropertyValueMap.put(IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS, (int) vehicleFeatureValues[
                                IpcManagerConstants.ZERO_INDEX]);
                        mPropertyValueMap.put(IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS, (int) vehicleFeatureValues[
                                IpcManagerConstants.FIRST_INDEX]);
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to save the send only signal values at the time of change request.
     * @param kind          : kind
     * @param propertyValue : Value
     */
    private void setSendOnlySignalValue(int kind, int propertyValue) {
        int value;
        if (kind != IpcManagerConstants.Kind.RESET_TRIP_A && kind != IpcManagerConstants.Kind.RESET_TRIP_B
                && kind != IpcManagerConstants.Kind.RESET_RESTORE_APPS
                && kind != IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT
                && kind != IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA) {
            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                value = mUtil.getPhoneRepetitionResponseValue(propertyValue);
            }  else {
                value = propertyValue;
            }
            mPropertyValueMap.put(kind, value);
            Integer[] kindValue = new Integer[]{kind, value};
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SEND_ONLY_SIGNAL_SAVED, kindValue);
        }
    }

    /**
     * @brief Method to get IPC_VEHICLE_SETUP_2 data position based on kind value
     * @param kind          : kind
     * @return int : Data position
     */
    private int getIpcVehicleSetup2ResPos(int kind) {
        int returnPosition = -1;
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_AUTO_UNLOCK_ON_EXIT;
                break;
            case IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.DOORS_FLASH_LIGHTS_WITH_LOCK;
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.LIGHT_HEADLIGHT_OFF_DELAY;
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.LDW_INTENSITY;
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.LDW_SENSIBILITY;
                break;
            case IpcManagerConstants.Kind.UNITS_PRESSURE:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_PRESSURE;
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_SETTING;
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.FSFCW_PLUS_ACTIVATION_MODE;
                break;
            case IpcManagerConstants.Kind.AUTO_ON_COMFORT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.REM_ST_NRM_ST_ENABLE;
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.TSR_ENABLE;
                break;
            case IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.EPB_MAINTENANCE_MODE;
                break;
            case IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.UNITS_EV_CONSUMPTION;
                break;
            case IpcManagerConstants.Kind.POWER_LEVEL:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.POWER_LEVEL;
                break;
            case IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.BACKUP_CAM_DELAY;
                break;
            case IpcManagerConstants.Kind.E_SAVE:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.E_SAVE;
                break;
            case IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.PED_EM_BRK_WARN_ACT;
                break;
            case IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.RKE_MEMORY_LINK_ENABLE;
                break;
            case IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.HANDS_FREE_LIFT_GATE;
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT;
                break;
            case IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY;
                break;
            case IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION;
                break;
            default:
                returnPosition = -1;
                break;
        }
        return returnPosition;
    }


    /**
     * @brief Method to get IPC_VEHICLE_SETUP_3 data position based on kind value
     * @param kind          : kind
     * @return int : Data position
     */
    private int getIpcVehicleSetup3ResPos(int kind) {
        int returnPosition = -1;
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK;
                break;
            case IpcManagerConstants.Kind.UNITS_SPEED:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.UNITS_SPEED;
                break;
            case IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT;
                break;
            case IpcManagerConstants.Kind.BRAKES_HOLD_N_GO:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.AUTO_HOLD;
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT;
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH;
                break;
            case IpcManagerConstants.Kind.HWA_WHL_VIB:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.HWA_WHL_VIB;
                break;
            case IpcManagerConstants.Kind.SVC_DELAY:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.SVC_DELAY;
                break;
            case IpcManagerConstants.Kind.SVC_GUIDELINES:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.SVC_GUIDELINES;
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                returnPosition = IpcManagerConstants.IpcVehicleSettingIndex3.SAFETY_TRAFFIC_SIGN_INFORMATION;
                break;
            default:
                returnPosition = -1;
                break;
        }
        return returnPosition;
    }


    /**
     * @brief This method is to notify Telematic kind
     * @param kind  : Ipc kind
     * @param value : Kind value.
     */
    private void notifyTelematicSetupChange(int kind, int value, int requestResult) {
        int changedValue;
        mLoggerInstance.debug(IpcServiceManagerConstants.IPC_FORMATTER_NOTIFY_TEL_SETUP_CHANGE,
                Arrays.toString(new Integer[]{kind, value, mTelematicKind, requestResult}));

        if (kind == IpcManagerConstants.Kind.LANGUAGE) {
            changedValue = mUtil.getLanguageConstantValue(mPropertyValueMap.get(kind));
        } else {
            changedValue = value;
        }
        notifyStatus(kind, changedValue, requestResult);
    }

    /**
     * @brief Method to get DRL MENU Proxi Value
     */
    private boolean getDrlEnableProxiValue() {
        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        return mIsDayTimeRunningLightAvailable;
    }



    /**
     * @brief Method to set Default values for Auto on comfort
     */
    private void setDefaultValuesForDrlEnable() {
        mIsDayTimeRunningLightAvailable = mFeatureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId());
        if (mUtil.isValidVehicleModelForDrl()) {
            if (!mIsDayTimeRunningLightAvailable) {
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        IpcManagerConstants.INITIAL_VALUE);
            }
        }
        mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE,
                " Default Value DRLENABLE : "
                        + mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));

    }

    /**
     * @param data data received from VCPU in byte[] format
     * @brief Method to process the data based on mIsSendRequest2AfterIgnOn  value
     */
    private void processCommand2BasedOnIgnValueDt25(int kind, byte[] data) {
        String vehicleModel = mUtil.getVehicleModelName();
        if (mUtil.getIsSendRequest2AfterIgnOn()) {
            if (mUtil.checkForValidValue(data, kind)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA,
                        "Valid values recieved");
                mUtil.isCanFailure(false);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON,
                        "getting response after IgnOn for DT25");
                updateTelematicDataDt25_B5D5(data, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                setLastReqResult(IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                getSendOnlySignalValues(kind, vehicleModel);
                sendTelematicRequestDT25();
            } else {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                        Util.getInstance().getIpcVehicleSetup2DT25Data(),
                        IpcManagerConstants.IpcRequestResult.INVALID);
                setLastReqResult(IpcManagerConstants.IpcRequestResult.INVALID);
                mUtil.isCanFailure(true);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                        Arrays.toString(data));
            }
        } else {
            resetWlTimer();
            resetCyclicTimer();
            mUtil.setIsTelematicAckReceived(true);
            mLoggerInstance.info(IpcServiceManagerConstants
                            .IPC_FORMATTER_SET_STATUS_IS_PROCESSING_VEHICLE_SETTINGS,
                    " Kind: " + mTelematicKind
                            + " IsVehicleSettingsProcessing: " + mUtil.getIsVehicleSettingsProcessing());
            if (mUtil.checkForValidValue(data, kind)) {
                mUtil.isCanFailure(false);
                updateTelematicDataDt25_B5D5(data, IpcManagerConstants.IpcRequestResult.SUCCESS);
            } else {
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                        Util.getInstance().getIpcVehicleSetup2DT25Data(),
                        IpcManagerConstants.IpcRequestResult.FAILURE);
                mUtil.isCanFailure(true);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA,
                        Arrays.toString(data));
            }
            if (mUtil.isValidKindForTelematicFD1(mTelematicKind)
                    || (mUtil.getIsVehicleSettingsProcessing())) {
                mUtil.setIsVehicleSettingsProcessing(false);
                mTelematicKind = IpcManagerConstants.INVALID_VALUE;
            }
        }
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to update Telematic data DT25
     */
    private void updateTelematicDataDt25_B5D5(byte[] data, int requestResult) {
        notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                data.clone(), requestResult);

        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FOA_ALERT_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]);

            notifyTelematicSetupChange(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FOA_ALERT_TYPE), requestResult);
        }


        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.PARKSENSESIGNALVIEW]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.PARKSENSESIGNALVIEW]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.PARKSENSESIGNALVIEW]);

            notifyTelematicSetupChange(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW), requestResult);
        }

        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_KPH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_KPH), requestResult);

        }

        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_MPH)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_MPH), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.TRAILER_LIGHT_CHECK]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TRAILER_LIGHT_CHECK]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TRAILER_LIGHT_CHECK]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_ONE_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_TWO_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_THREE_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_TYPE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_TYPE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_SIX_TYPE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_TYPE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.EPB_SERVICE_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.EPB_SERVICE_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_SERVICE_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.EPB_SERVICE_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_SERVICE_MODE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.TURNSIGNALVIEW]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TURNSIGNALVIEW]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TURNSIGNALVIEW]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.FUEL_SAVER_DISP)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FUEL_SAVER_DISP), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.POWER_TALIGATE_ENABLE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.POWER_TALIGATE_ENABLE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_TAILGATE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.POWER_TAILGATE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.POWER_TALIGATE_ENABLE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.POWER_TAILGATE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_TAILGATE), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_GUIDANCE_LIGHT_STATUS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_GUIDANCE_LIGHT_STATUS]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_GUIDANCE_LIGHT_STATUS]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT), requestResult);

        }
        if (data[IpcManagerConstants.IpcVehicleSettingWL23Index.BED_LOWERING_MODE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.BED_LOWERING_MODE]
                != mPropertyValueMap.get(IpcManagerConstants.Kind.BED_LOWERING_MODE)) {
            mPropertyValueMap.put(IpcManagerConstants.Kind.BED_LOWERING_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.BED_LOWERING_MODE]);
            notifyTelematicSetupChange(IpcManagerConstants.Kind.BED_LOWERING_MODE,
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BED_LOWERING_MODE), requestResult);

        }
    }

    /**
     * @brief Method to send telematic request  DT25
     */
    private void sendTelematicRequestDT25() {
        TelematicSettingReq telematicSettingReq = getTelemticSettingReq();
        byte[] systemSettingsFeatureValues;
        systemSettingsFeatureValues = mSystemSettingManager.getSystemSettingsFeatureValues(
                IpcManagerConstants.Kind.TIME_AND_DATE);

        if (systemSettingsFeatureValues != null) {
            telematicSettingReq.setYear1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR1]);
            telematicSettingReq.setYear2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR2]);
            telematicSettingReq.setYear3(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR3]);
            telematicSettingReq.setYear4(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.YEAR4]);
            telematicSettingReq.setMonth1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MONTH1]);
            telematicSettingReq.setMonth2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MONTH2]);
            telematicSettingReq.setDay1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.DAY1]);
            telematicSettingReq.setDay2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.DAY2]);
            telematicSettingReq.setHour1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.HOUR1]);
            telematicSettingReq.setHour2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.HOUR2]);
            telematicSettingReq.setMinute1(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MINUTE1]);
            telematicSettingReq.setMinute2(systemSettingsFeatureValues[
                    IpcManagerConstants.DT25Telematics.MINUTE2]);
        }
        byte[] vehicleFeatureValues;
        vehicleFeatureValues = mVehicleControlManager.getVehicleFeatureValues(
                IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT);
        if (vehicleFeatureValues != null) {
            telematicSettingReq.setSelectableTireFillFtAlertPress(vehicleFeatureValues[
                    IpcManagerConstants.ZERO_INDEX]);
            telematicSettingReq.setSelectableTireFillRrAlertPress(vehicleFeatureValues[
                    IpcManagerConstants.FIRST_INDEX]);
        }

        byte[] newTelematicSettingReq = new byte[]{
                telematicSettingReq.getYear1(),
                telematicSettingReq.getYear2(),
                telematicSettingReq.getYear3(),
                telematicSettingReq.getYear4(),
                telematicSettingReq.getMonth1(),
                telematicSettingReq.getMonth2(),
                telematicSettingReq.getDay1(),
                telematicSettingReq.getDay2(),
                telematicSettingReq.getHour1(),
                telematicSettingReq.getHour2(),
                telematicSettingReq.getMinute1(),
                telematicSettingReq.getMinute2(),
                telematicSettingReq.getParkSenseSignalView(),
                telematicSettingReq.getSelectableTireFillFtAlertPress(),
                telematicSettingReq.getSelectableTireFillRrAlertPress(),
                telematicSettingReq.geTrafficSignAssistOffsetKph(),
                telematicSettingReq.getTrafficSignAssistOffsetMph(),
                telematicSettingReq.getAux1Pwrmd(),
                telematicSettingReq.getAux2Pwrmd(),
                telematicSettingReq.getAux3Pwrmd(),
                telematicSettingReq.getAux4Pwrmd(),
                telematicSettingReq.getAux5Pwrmd(),
                telematicSettingReq.getAux6Pwrmd(),
                telematicSettingReq.getAux1Type(),
                telematicSettingReq.getAux2Type(),
                telematicSettingReq.getAux3Type(),
                telematicSettingReq.getAux4Type(),
                telematicSettingReq.getAux5Type(),
                telematicSettingReq.getAux6Type(),
                telematicSettingReq.getAux1HlEnbl(),
                telematicSettingReq.getAux2HlEnbl(),
                telematicSettingReq.getAux3HlEnbl(),
                telematicSettingReq.getAux4HlEnbl(),
                telematicSettingReq.getAux5HlEnbl(),
                telematicSettingReq.getAux6HlEnbl(),
                telematicSettingReq.getRearGgtWithCargoLights(),
                telematicSettingReq.getEpbServiceMode(),
                telematicSettingReq.getTurnSignalView(),
                telematicSettingReq.getFuelSaverDisplay(),
                telematicSettingReq.getDefaultRideHeight(),

        };

        mTelematicsVehicleSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(newTelematicSettingReq);
        mIpcServiceCpuComManager.sendCommand(mTelematicsVehicleSettingRequestDt25);
    }

    /**
     * @brief method to store data in local map to shared preference.
     */
    private void saveDataToPreference() {
        if (mPreferanceManager != null) {
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE);
            HashMap<String, Integer> mapToStore = new HashMap<>();

            //IPC_VEHICLE_SETUP_2
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.FOA_ALERT_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FOA_ALERT_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TSI_OFFSET_KPH),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_KPH));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TSI_OFFSET_MPH),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_MPH));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.EPB_SERVICE_MODE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_SERVICE_MODE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.FUEL_SAVER_DISP),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FUEL_SAVER_DISP));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.POWER_TAILGATE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_TAILGATE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT));

            //IPC_VEHICLE_SETUP_1
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.UNITS_DISTANCE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.EASY_EXIT_D),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TIME_FORMAT_12_24),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.HP_UNITS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.IPCPROGRAMMED),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.IPCPROGRAMMED));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.LANGUAGE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.NAVIGATION_REPETITION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PROXIMITY_WU),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_MODE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.AUTO_ON_COMFORT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.UNITS_SPEED),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SVC_DELAY),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SVC_GUIDELINES),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.UNITS_TEMPERATURE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TIRE_FILL_ALERT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TORQUE_UNIT),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.UNITS_PRESSURE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SPAAK),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SPAAK));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.ACTIVE_PARK_MODE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.POWER_SIDE_STEP),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_SIDE_STEP));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.STATIC_GRID),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.STATIC_GRID));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TRAILER_NAME),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NAME));
            mapToStore.put(String.valueOf(IpcManagerConstants.Kind.TRAILER_NUMBER),
                    mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NUMBER));

            mPreferanceManager.storeDataToPreference(mapToStore);
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE_RETRY);
            if (mContext != null) {
                mPreferanceManager = SharedPreferenceManager.getInstance(mContext);
                saveDataToPreference();
            }

        }

    }

    /**
     * @brief Method to get hashMap from sharedPreference and store to local map which used for signal sending
     */
    private void loadStoredValue() {
        if (mPreferanceManager != null) {
            if (mPreferanceManager.isStoredValuePresent()) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE);
                Map<String, Integer> storedMap = mPreferanceManager.getAllDataFromPreference();

                //IPC_VEHICLE_SETUP_2
                mPropertyValueMap.put(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.FOA_ALERT_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TSI_OFFSET_KPH)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TSI_OFFSET_MPH)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.EPB_SERVICE_MODE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.FUEL_SAVER_DISP)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.POWER_TAILGATE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.POWER_TAILGATE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT)));

                //IPC_VEHICLE_SETUP_1
                mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                        storedMap.get(String.valueOf(IpcManagerConstants
                                .Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.UNITS_DISTANCE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.EASY_EXIT_D,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.EASY_EXIT_D)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TIME_FORMAT_12_24)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.HP_UNITS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.HP_UNITS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                        storedMap.get(String.valueOf(IpcManagerConstants
                                .Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.IPCPROGRAMMED,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.IPCPROGRAMMED)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.LANGUAGE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.LANGUAGE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.NAVIGATION_REPETITION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PROXIMITY_WU,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PROXIMITY_WU)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.PAM_ALERT_MODE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.AUTO_ON_COMFORT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_SPEED,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.UNITS_SPEED)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                        storedMap.get(String.valueOf(IpcManagerConstants
                                .Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_DELAY,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SVC_DELAY)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SVC_GUIDELINES)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.UNITS_TEMPERATURE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TIRE_FILL_ALERT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TORQUE_UNIT,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TORQUE_UNIT)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.UNITS_PRESSURE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SPAAK,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SPAAK)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.ACTIVE_PARK_MODE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.POWER_SIDE_STEP,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.POWER_SIDE_STEP)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.STATIC_GRID,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.STATIC_GRID)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_NAME,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TRAILER_NAME)));
                mPropertyValueMap.put(IpcManagerConstants.Kind.TRAILER_NUMBER,
                        storedMap.get(String.valueOf(IpcManagerConstants.Kind.TRAILER_NUMBER)));
            }

        } else {
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE_RETRY);
            if (mContext != null) {
                mPreferanceManager = SharedPreferenceManager.getInstance(mContext);
                loadStoredValue();
            }
        }
    }
}
