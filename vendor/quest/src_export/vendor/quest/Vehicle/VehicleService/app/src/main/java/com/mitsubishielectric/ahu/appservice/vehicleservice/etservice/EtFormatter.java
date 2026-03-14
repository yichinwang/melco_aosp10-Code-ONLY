/**
 * @file       EtFormatter.java
 * @brief      This class interacts with required platform services to get the required data for
 *             External Temperature.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief This class interacts with required platform services to get the required data for
 *        External Temperature.
 */
public class EtFormatter implements IEtFormatter {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Member variable to hold the instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the proxi value of Country Code.
     */
    private int mCountryCodeValue;

    /**
     * Member variable to hold the proxi value of Vehicle Model.
     */
    private String mVehicleModelValue;

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<IEtFormatDataChangeNotify> mCallbacks = new
            ArrayList<>();

    /**
     * Member variable to store the External Temperature value in C.
     */
    private int mExtTempValueC = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;

    /**
     * Member variable to store the External Temperature value in F.
     */
    private int mExtTempValueF = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private boolean mWorkingModeStatus = false;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mExtTempUnit = EtServiceConstants.INVALID_INT_VALUE;

    /**
     * Member for the variable to hold the instance of timer
     */
    private Timer mVisualTimer = new Timer(EtServiceConstants.TIME_OUT_VALUE) {
        /**
         * @brief This method is triggered when timer is timed out.
         */
        @Override
        public void onTimerStopped() {
            mExtTempValueC = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            mExtTempValueF = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
        }
    };

    /**
     * Member for the variable to hold the instance of working condition timer
     */
    private Timer mWorkingConditionVisualTimer = new Timer(EtServiceConstants.TIME_OUT_VALUE) {
        /**
         * @brief This method is triggered when timer is timed out.
         */
        @Override
        public void onTimerStopped() {
            mExtTempValueC = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            mExtTempValueF = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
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
            mLoggerInstance.info(VehicleServiceLogId.ET_APP_START_RECEIVED);
            mVehicleCpuComManager.getEtNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.ET_APP_RESTART_RECEIVED);
            mVehicleCpuComManager.getEtNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.ET_APP_STOP_RECEIVED);
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.ET_APP_RESUME_RECEIVED);
            mVehicleCpuComManager.getEtNotification();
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

            if (configConstant.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.COUNTRY_CODE)) {
                mCountryCodeValue = value;
                notifyConfigValue(VehicleServiceConstants.VehicleProxy.COUNTRY_CODE, value);
            } else if (mVehicleModelValue.equalsIgnoreCase(VsmServiceInterfaceConstants
                    .VehicleModelString.G_CHEROKEE) || mUtil.isDT25() || mUtil.isPNetArchitecture()) {
                if (configConstant.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY)) {
                    notifyConfigValue(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY, value);
                }
            } else {
                if (configConstant.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR)) {
                    notifyConfigValue(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR, value);
                }
            }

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
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, String value) {
            entryLog();
            if (configConstant.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.VEHICLE_MODEL)) {
                mVehicleModelValue = value;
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
            if (kind == EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION) {
                if (value != mWorkingModeStatus) {
                    mWorkingModeStatus = value;
                    if (mVehicleModelValue.equalsIgnoreCase(VsmServiceInterfaceConstants
                            .VehicleModelString.G_CHEROKEE) || mUtil.isDT25()
                            || mUtil.isPNetArchitecture()) {
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    } else {
                        if (!mWorkingModeStatus) {
                            mWorkingConditionVisualTimer.start();
                        } else {
                            mWorkingConditionVisualTimer.stop();
                            notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                        }
                    }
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
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_VCPU,
                    new Integer[]{kind, value});
            if (kind == EtServiceConstants.EtCpuComKindConstants.ET_VALUE_C) {

                if (value != EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE) {
                    startVisualizationTimer(kind);
                    if (mExtTempValueC != value) {
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_C,
                                new Integer[]{mExtTempValueC, value});
                        mExtTempValueC = value;
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    }
                } else {
                    mExtTempValueC = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_NOTIFY_DATA_INVALID_VAL_IN_C);
                }
            } else if (kind == EtServiceConstants.EtCpuComKindConstants.ET_VALUE_F) {
                if (value != EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE) {
                    startVisualizationTimer(kind);
                    if (mExtTempValueF != value) {
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_F,
                                new Integer[]{mExtTempValueF, value});
                        mExtTempValueF = value;
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    }
                } else {
                    mExtTempValueF = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_NOTIFY_DATA_INVALID_VAL_IN_F);
                }
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_ET_FORMATTER_FAHRENHEIT_VAL, kind);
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
            if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS) {
                if (value.length > 4) {
                    int tempValue = value[4];
                    if (mExtTempUnit != tempValue) {
                        setTemperatureUnit(tempValue);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_UNIT);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    }
                }
            }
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
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_IPC);
            if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
                if (data.length > EtServiceInterfaceConstants.TEMPERATURE_UNIT_POSITION) {
                    int tempValue = data[EtServiceInterfaceConstants.TEMPERATURE_UNIT_POSITION];
                    if (mExtTempUnit != tempValue) {
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_IPC_UNIT,
                                new Integer[]{mExtTempUnit, tempValue});
                        setTemperatureUnit(tempValue);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_UNIT);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    }
                }
            } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT) {
                    int tempValue = data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT];
                    if (mExtTempUnit != tempValue) {
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_DATA_IPC_UNIT,
                                new Integer[]{mExtTempUnit, tempValue});
                        setTemperatureUnit(tempValue);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_UNIT);
                        notifyKind(EtServiceInterfaceConstants.Kind.ET_VALUE);
                    }
                }
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_ET_FORMATTER_NOTIFY_DATA_KIND, kind);
            }
            exitLog();
        }
    };

    /**
     * Default Constructor
     */
    public EtFormatter() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        exitLog();
    }

    /**
     * @brief Method to start Visualization timer
     * @param kind : Et kind
     */
    private void startVisualizationTimer(int kind) {
        entryLog();
        if ((mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_CELSIUS
                && kind == EtServiceConstants.EtCpuComKindConstants.ET_VALUE_C)
                || (mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT
                && kind == EtServiceConstants.EtCpuComKindConstants.ET_VALUE_F)) {
            mVisualTimer.start();
        }
        exitLog();
    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        subscribeVehiclePwrListener();
        subscribeVehicleCfgListener();
        subscribeCpuComListener();
        subscribeIpcInterfaceListener();
        exitLog();
    }

    /**
     * @brief Method to subscribe for VehiclePwrManager notification.
     */
    @Override
    public void subscribeVehiclePwrListener() {
        entryLog();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for VehicleCfgManager notification.
     */
    @Override
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of CpuComService.
     */
    @Override
    public void subscribeCpuComListener() {
        entryLog();
        mVehicleCpuComManager.subscribeVehicleCpuComListener(mVehicleCpuComServiceListener);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of IpcInterfaceManager.
     */
    @Override
    public void subscribeIpcInterfaceListener() {
        entryLog();
        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
        exitLog();
    }

    /**
     * @brief  This interface subscribes the listener of IEtFormatDataChangeNotify.
     * @param  listener : Instance of IEtFormatDataChangeNotify.
     */
    @Override
    public void subscribeEtFormatListener(IEtFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_SUBSCRIBE_ET_FORMAT);
        }
        exitLog();
    }

    /**
     * @brief  This interface unsubscribes the listener of IEtFormatDataChangeNotify.
     * @param  listener : Instance of IEtFormatDataChangeNotify.
     */
    @Override
    public void unsubscribeEtFormatListener(IEtFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_UNSUBSCRIBE_ET_FORMAT);
        }
        exitLog();
    }

    /**
     * @brief This interface notifies the change in value.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     */
    @Override
    public void notifyStatus(int kind, int value) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyStatus(kind, value);
        }
        exitLog();
    }

    /**
     * @brief This interface notifies config value.
     * @param kind : Proxi kind.
     * @param value : Proxi value.
     */
    @Override
    public void notifyConfigValue(String kind, int value) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyConfigValue(kind, value);
        }
        exitLog();
    }

    /**
     * @brief This method redirects to notify listeners for the change in value
     * @param kind : EtService Kind Constant.
     */
    private void notifyKind(int kind) {
        entryLog();
        int value = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_ET_FORMATTER_NOTIFY_KIND,
                new Integer[]{mExtTempUnit, kind, getTemperatureValue()});
        if (kind == EtServiceInterfaceConstants.Kind.ET_UNIT) {
            value = mExtTempUnit;
            notifyStatus(EtServiceInterfaceConstants.Kind.ET_VALUE, getTemperatureValue());
        } else if (kind == EtServiceInterfaceConstants.Kind.ET_VALUE) {
            value = getTemperatureValue();
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_KIND_VALUE, kind);

        }
        notifyStatus(kind, value);
        exitLog();
    }

    /**
     * @brief This method provides temperature value
     * @return int : External temperature value
     */
    private int getTemperatureValue() {
        int value = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        entryLog();
        if (mWorkingModeStatus) {
            if (mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_CELSIUS) {
                value = mExtTempValueC;
            } else if (mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT) {
                value = mExtTempValueF;
            } else {
                mLoggerInstance.debug(VehicleServiceLogId
                        .VEHICLE_SERVICE_DEFAULT_EXT_TEMP_UNIT, mExtTempUnit);

                int mTempunit = VsmServiceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants
                                .Kind.UNITS_TEMPERATURE);

                if (mTempunit == VehicleServiceConstants.TemperatureUnitId.CELSIUS) {
                    value = mExtTempValueC;
                    mExtTempUnit = EtServiceInterfaceConstants.Unit.UNIT_CELSIUS;
                } else if (mTempunit == VehicleServiceConstants.TemperatureUnitId.FAHRENHEIT) {
                    value = mExtTempValueF;
                    mExtTempUnit = EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT;
                } else {
                    value = mExtTempValueC;
                    mExtTempUnit = EtServiceInterfaceConstants.Unit.UNIT_CELSIUS;
                }

                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "mTempunit: " + mTempunit
                        + " mExtTempValueC " + mExtTempValueC + " mExtTempValueF " + mExtTempValueF);
            }


        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_WORKING_MODE_FALSE);
        }
        exitLog();
        return value;
    }



    /**
     * @brief This method set temperature unit
     * @param data : Temperature unit byte data from IPC notification command.
     */
    private void setTemperatureUnit(int data) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TEMPERATURE_UNIT_BYTE_DATA, data);
        if (data == EtServiceInterfaceConstants.Unit.UNIT_CELSIUS || data
                == EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT) {
            mExtTempUnit = data;
        } else {
            mLoggerInstance.debug(VehicleServiceLogId
                    .VEHICLE_SERVICE_INVALID_TEMPERATURE_UNIT_BYTE_DATA, data);
        }
        exitLog();
    }

    /**
     * @brief Method to get Vehicle Model
     * @return String
     */
    public String getVehicleModel() {
        return mVehicleModelValue;
    }


}
