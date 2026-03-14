/**
 * @file TripFormatter.java
 * @brief This class handles all the functionality related to Trip feature.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.IPopupControlListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.constant.TripServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class handles all the functionality related to Trip feature.
 */
public class TripFormatter implements ITripFormatter {


    /**
     * Constant to store X position.
     */
    private static final int X_POSITION = 0;

    /**
     * Constant to store Y position.
     */
    private static final int Y_POSITION = 0;

    /**
     * Constant for Message remoteViews is null
     */
    private static final String REMOTE_VIEW_NULL = "remoteViews is null";

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager = VehicleCfgManager.getInstance();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehiclePwrManager mVehiclePwrManager = VehiclePwrManager.getInstance();

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private final VehicleCpuComManager mVehicleCpuComManager = VehicleCpuComManager.getInstance();

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager = IpcInterfaceManager.getInstance();

    /**
     * Member variable to store instance of VehicleSettingsManager.
     */
    private final VsmServiceManager mVsmServiceManager = VsmServiceManager.getInstance();

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<ITripFormatDataChangeNotify> mCallbacks = new ArrayList<>();

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the instance of current trip details.
     */
    private String[] mCurrentTripData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of fuel trip details.
     */
    private String[] mFuelTripData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of Trip A details.
     */
    private String[] mTripAData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to hold the instance of Trip B details.
     */
    private String[] mTripBData = new String[]{
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE,
        TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE, };

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private boolean mWorkingModeStatus = false;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private final PopupControlManager mPopupControlManager = PopupControlManager.getInstance();

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance of distance unit
     */
    private int mDistanceUnit = TripServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the instance of distance unit
     */
    private int mConsumptionUnit = TripServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the count value for Trip A reset status.
     */
    private int mResetTripACount;

    /**
     * Member variable to hold the count value for Trip B reset status.
     */
    private int mResetTripBCount;

    /**
     * Instance of VsmNotificationHandler.
     */
    private TripFormatter.TripFormatNotificationHandler mHandler = new TripFormatter.TripFormatNotificationHandler();

    /**
     * Member variable to hold the instance of Trip A timer1.
     */
    private Timer mResetTripATimer1 = new Timer(TripServiceConstants.TIMEOUT_ONE) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mResetTripATimer1.stop();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip A timer3.
     */
    private Timer mResetTripATimer3 = new Timer(TripServiceConstants.TIMEOUT_THREE) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mResetTripATimer3.stop();
            if (mResetTripACount > TripServiceConstants.DEFAULT_INT_VALUE) {
                mResetTripACount = TripServiceConstants.DEFAULT_INT_VALUE;
                mResetTripATimer1.stop();
                showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TIPO
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA) {
                    log(Log.INFO, VehicleServiceConstants.TAG,
                        "Vehicle Model is Tipo TripATimer timeout set not active");
                    mLoggerInstance.info(VehicleServiceLogId.TRIP_A_TIMEOUT_SET_NOT_ACTIVE);
                    setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_A,
                        TripServiceConstants.TRIP_NOT_ACTIVE_RESET_BYTE);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip A timer2.
     */
    private Timer mTripATimer2 = new Timer(TripServiceConstants.TIMEOUT_TWO) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTripATimer2.stop();
            setDefaultValue(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            notifyData(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip A timer4.
     */
    private Timer mTripATimer4 = new Timer(TripServiceConstants.TIMEOUT_FOUR) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTripATimer4.stop();
            mTripATimer2.start();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip B timer1.
     */
    private Timer mResetTripBTimer1 = new Timer(TripServiceConstants.TIMEOUT_ONE) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mResetTripBTimer1.stop();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip B timer3.
     */
    private Timer mResetTripBTimer3 = new Timer(TripServiceConstants.TIMEOUT_THREE) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mResetTripBTimer3.stop();
            if (mResetTripBCount > TripServiceConstants.DEFAULT_INT_VALUE) {
                mResetTripBCount = TripServiceConstants.DEFAULT_INT_VALUE;
                mResetTripBTimer1.stop();
                showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
                if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TIPO
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA) {
                    log(Log.INFO, VehicleServiceConstants.TAG,
                        "Vehicle Model is Tipo TripBTimer timeout set not active ");
                    mLoggerInstance.info(VehicleServiceLogId.TRIP_B_TIMEOUT_SET_NOT_ACTIVE);
                    setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_B,
                        TripServiceConstants.TRIP_NOT_ACTIVE_RESET_BYTE);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip B timer2.
     */
    private Timer mTripBTimer2 = new Timer(TripServiceConstants.TIMEOUT_TWO) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTripBTimer2.stop();
            setDefaultValue(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            notifyData(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Trip B timer4.
     */
    private Timer mTripBTimer4 = new Timer(TripServiceConstants.TIMEOUT_FOUR) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTripBTimer4.stop();
            mTripBTimer2.start();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Current Trip timer2.
     */
    private Timer mCurrentTripTimer2 = new Timer(TripServiceConstants.TIMEOUT_TWO) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mCurrentTripTimer2.stop();
            setDefaultValue(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
            notifyData(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Fuel Trip timer2.
     */
    private Timer mFuelTripTimer2 = new Timer(TripServiceConstants.TIMEOUT_TWO) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mFuelTripTimer2.stop();
            setDefaultValue(VsmServiceInterfaceConstants.TripId.FUEL_ID);
            notifyData(VsmServiceInterfaceConstants.TripId.FUEL_ID);
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Current Trip timer4.
     */
    private Timer mCurrentTripTimer4 = new Timer(TripServiceConstants.TIMEOUT_FOUR) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mCurrentTripTimer4.stop();
            mCurrentTripTimer2.start();
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Fuel Trip timer4.
     */
    private Timer mFuelTripTimer4 = new Timer(TripServiceConstants.TIMEOUT_FOUR) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mFuelTripTimer4.stop();
            mFuelTripTimer2.start();
            exitLog();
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
            notifyConfigValue(configConstant, value);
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
            exitLog();
        }
    };

    /**
     * Instance of IVehicleCpuComServiceListener.
     */
    private IVehicleCpuComServiceListener mVehicleCpuComServiceListener = new
        IVehicleCpuComServiceListener() {
            /**
             * @brief Interface to notify data.
             * @param kind : Kind Constant
             * @param value : CpuCom data.
             */
            @Override
            public void notifyData(int kind, boolean value) {
                entryLog();
                if (kind == TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION) {
                    if (mWorkingModeStatus != value) {
                        mWorkingModeStatus = value;
                        if (!mWorkingModeStatus) {
                            notifyDefaultValueData();
                        } else {
                            notifyAllData();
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
                switch (kind) {
                    case TripServiceConstants.TripCpuComKindConstants.RESET_TRIP_A_ACK:
                        onTripAResetAckReceived(value);
                        break;
                    case TripServiceConstants.TripCpuComKindConstants.RESET_TRIP_B_ACK:
                        onTripBResetAckReceived(value);
                        break;
                    case TripServiceConstants.TripCpuComKindConstants.IPC_ACK:
                        onTelematicAckReceived(value);
                        break;
                    default:
                        break;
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
                switch (kind) {
                    case TripServiceConstants.TripCpuComKindConstants.TRIP_A:
                        setDataTripA(value);
                        break;
                    case TripServiceConstants.TripCpuComKindConstants.TRIP_B:
                        setDataTripB(value);
                        break;
                    case TripServiceConstants.TripCpuComKindConstants.TRIP_A_B:
                        setDataCurrentTrip(value);
                        break;
                    case TripServiceConstants.TripCpuComKindConstants.FUEL_TRIP:
                        setDataFuelTrip(value);
                        break;
                    default:
                        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_CPU_COM_STRING_ARRAY_KIND);
                        break;
                }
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

                if (data[TripServiceConstants.DISTANCE_UNIT_POSITION]
                    != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                    && mDistanceUnit != (int) data[TripServiceConstants.DISTANCE_UNIT_POSITION]) {
                    mDistanceUnit = (int) data[TripServiceConstants.DISTANCE_UNIT_POSITION];
                    notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_UNIT,
                        mUtil.convertToString(getDistancePropertyUnitId()));
                    notifyStatus(TripServiceInterfaceConstants.Kind.SPEED_UNIT,
                        mUtil.convertToString(getSpeedPropertyUnitId()));
                }

                if (data[TripServiceConstants.CONSUMPTION_UNIT_POSITION]
                    != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                    && mConsumptionUnit != (int) data[TripServiceConstants.CONSUMPTION_UNIT_POSITION]) {
                    mConsumptionUnit = (int) data[TripServiceConstants.CONSUMPTION_UNIT_POSITION];
                    notifyStatus(TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT,
                        mUtil.convertToString(getConsumptionPropertyUnitId()));
                }

                if (data.length > TripServiceConstants.TELEMATIC_ACK_POSITION
                    && data[TripServiceConstants.TELEMATIC_ACK_POSITION]
                    != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    onTelematicAckReceived(data[TripServiceConstants.TELEMATIC_ACK_POSITION]);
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
            mLoggerInstance.info(VehicleServiceLogId.TRIP_APP_START_RECEIVED);
            mVehicleCpuComManager.getTripNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.TRIP_APP_RESTART_RECEIVED);
            mVehicleCpuComManager.getTripNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.TRIP_APP_STOP_RECEIVED);
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.TRIP_APP_RESUME_RECEIVED);
            mVehicleCpuComManager.getTripNotification();
            exitLog();
        }
    };

    /**
     * Default Constructor
     */
    public TripFormatter() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        subscribeVehicleCfgListener();
        subscribeVehicleCpuComListener();
        subscribeIpcInterfaceListener();
        subscribeVehiclePwrListener();
        subscribePopupControlListener();
        exitLog();
    }

    /**
     * @param data : CpuCommand data containing reset Trip A ack status.
     * @brief This method implements logic which should be triggered when reset Trip A ack is
     *     received.
     */
    private void onTripAResetAckReceived(int data) {
        entryLog();
        if (mResetTripATimer1.isRunning() || mResetTripATimer3.isRunning()) {
            if (data == CpuComServiceConstants.ResetTripAAck.ACK_KO1
                || data == CpuComServiceConstants.ResetTripAAck.ACK_KO2) {
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NEGATIVE_RESET_TRIP_A_ACK_RECEIVED);
                mResetTripATimer1.stop();
                mResetTripATimer3.stop();
                mResetTripACount = TripServiceConstants.DEFAULT_INT_VALUE;
                showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            } else if (data == CpuComServiceConstants.ResetTripAAck.ACK_OK) {
                mResetTripATimer1.stop();
                mResetTripATimer3.stop();
                mResetTripACount = TripServiceConstants.DEFAULT_INT_VALUE;
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_POSITIVE_RESET_TRIP_A_ACK_RECEIVED);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "onTripAResetAckReceived : " + data);
            }
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TIPO
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.B_UV
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA) {
                log(Log.INFO, VehicleServiceConstants.TAG,
                    "Vehicle Model is Tipo TripA set not active ");
                mLoggerInstance.info(VehicleServiceLogId.TRIP_A_ACK_RECEIVED_SET_NOT_ACTIVE);
                setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_A,
                    TripServiceConstants.TRIP_NOT_ACTIVE_RESET_BYTE);
            }
        }
        exitLog();
    }

    /**
     * @param data : CpuCommand data containing reset Trip B ack status.
     * @brief This method implements logic which should be triggered when reset Trip B ack is
     *     received.
     */
    private void onTripBResetAckReceived(int data) {
        entryLog();
        if (mResetTripBTimer1.isRunning() || mResetTripBTimer3.isRunning()) {
            if (data == CpuComServiceConstants.ResetTripBAck.ACK_KO1
                || data == CpuComServiceConstants.ResetTripBAck.ACK_KO2) {
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NEGATIVE_RESET_TRIP_B_ACK_RECEIVED);
                mResetTripBTimer1.stop();
                mResetTripBTimer3.stop();
                mResetTripBCount = TripServiceConstants.DEFAULT_INT_VALUE;
                showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            } else if (data == CpuComServiceConstants.ResetTripBAck.ACK_OK) {
                mResetTripBTimer1.stop();
                mResetTripBTimer3.stop();
                mResetTripBCount = TripServiceConstants.DEFAULT_INT_VALUE;
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_POSITIVE_RESET_TRIP_B_ACK_RECEIVED);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "onTripBResetAckReceived : " + data);
            }
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TIPO
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.B_UV
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA) {
                log(Log.INFO, VehicleServiceConstants.TAG,
                    "Vehicle Model is Tipo TripB set not active ");
                mLoggerInstance.info(VehicleServiceLogId.TRIP_B_ACK_RECEIVED_SET_NOT_ACTIVE);
                setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_B,
                    TripServiceConstants.TRIP_NOT_ACTIVE_RESET_BYTE);
            }
        }
        exitLog();
    }

    /**
     * @param tripId : Trip id.
     * @brief Method to show trip reset error popup
     */
    private void showPopupTripFailure(int tripId) {
        entryLog();
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID) {
            showPopup(VehicleServiceConstants.PopUpId.TRIP_A_RESET_FAILURE,
                Utils.getStringResource(mContext, VehicleServiceConstants
                    .PopupConstant.TRIP_ERROR_TITLE), Utils
                    .getStringResource(mContext, VehicleServiceConstants
                        .PopupConstant.TRIPA_ERROR_CONTENT), VehicleServiceConstants
                    .PopupType.TWO_BUTTON_POPUP);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            showPopup(VehicleServiceConstants.PopUpId.TRIP_B_RESET_FAILURE,
                Utils.getStringResource(mContext, VehicleServiceConstants
                    .PopupConstant.TRIP_ERROR_TITLE), Utils
                    .getStringResource(mContext, VehicleServiceConstants
                        .PopupConstant.TRIPB_ERROR_CONTENT), VehicleServiceConstants
                    .PopupType.TWO_BUTTON_POPUP);
        } else {
            log(Log.WARN, VehicleServiceConstants.TAG, "Invalid Trip Id received " + tripId);
        }
        exitLog();
    }

    /**
     * @brief Method to show trip short click reset error popup
     */
    private void showPopupTripReset() {
        entryLog();
        TraceLog.log(Log.WARN, "TripId",
            "TripFormatter showPopupTripReset : " + VehicleServiceConstants.PopupType.INFORMATION_POPUP);
        showPopup(VehicleServiceConstants.PopUpId.TRIP_RESET_SHORT_CLICK_POPUP,
            Utils.getStringResource(mContext, VehicleServiceConstants
                .PopupConstant.TRIP_ERROR_TITLE_SHORT_CLICK), Utils
                .getStringResource(mContext, VehicleServiceConstants
                    .PopupConstant.TRIP_ERROR_CONTENT_SHORT_CLICK), VehicleServiceConstants
                .PopupType.INFORMATION_POPUP);
        exitLog();
    }

    /**
     * @param data : CpuCommand data containing IPC ack status.
     * @brief This method implements logic which should be triggered when IPC ack is received.
     */
    public void onTelematicAckReceived(int data) {
        entryLog();
        if (mResetTripATimer1.isRunning() || mResetTripATimer3.isRunning() || mResetTripBTimer1
            .isRunning() || mResetTripBTimer3.isRunning()) {
            //If negative ack is received
            if (data == CpuComServiceConstants.TelematicSetupAck.ACK_KO) {
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NEGATIVE_IPC_ACK_RECEIVED);
                if (mResetTripACount > TripServiceConstants.DEFAULT_INT_VALUE
                    && mResetTripACount < TripServiceConstants.RETRY_COUNT) {
                    mResetTripATimer3.stop();
                    mResetTripATimer1.stop();
                    setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_A,
                        TripServiceConstants.TRIP_ACTIVE_RESET_BYTE);
                } else if (mResetTripACount >= TripServiceConstants.RETRY_COUNT) {
                    mResetTripATimer3.stop();
                    mResetTripATimer1.stop();
                    mResetTripACount = TripServiceConstants.DEFAULT_INT_VALUE;
                    showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "onTelematicAckReceived mResetTripACount : " + mResetTripACount);
                }

                if (mResetTripBCount > TripServiceConstants.DEFAULT_INT_VALUE && mResetTripBCount
                    < TripServiceConstants.RETRY_COUNT) {
                    mResetTripBTimer3.stop();
                    mResetTripBTimer1.stop();
                    setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_B,
                        TripServiceConstants.TRIP_ACTIVE_RESET_BYTE);
                } else if (mResetTripBCount >= TripServiceConstants.RETRY_COUNT) {
                    mResetTripBTimer3.stop();
                    mResetTripBTimer1.stop();
                    mResetTripBCount = TripServiceConstants.DEFAULT_INT_VALUE;
                    showPopupTripFailure(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "onTelematicAckReceived mResetTripBCount : " + mResetTripBCount);
                }
            } else if (data == CpuComServiceConstants.TelematicSetupAck.ACK_OK) {
                if (mResetTripATimer1.isRunning()) {
                    mResetTripATimer1.stop();
                }

                if (mResetTripBTimer1.isRunning()) {
                    mResetTripBTimer1.stop();
                }
            } else {
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_POSITIVE_IPC_ACK_RECEIVED);
            }
        }
        exitLog();
    }

    /**
     * @param kind : Kind constant of trip which is to be reset.
     * @brief This method reset trip details.
     */
    private void setStatus(int kind, byte value) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SET_STATUS_KINDVALUE,
            kind);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SET_STATUS_VALUE,
            value);

        if (kind == TripServiceInterfaceConstants.Kind.RESET_TRIP_A) {
            if (value == TripServiceConstants.TRIP_ACTIVE_RESET_BYTE) {
                mResetTripACount++;
                mResetTripATimer1.start();
                mResetTripATimer3.start();
            } else {
                log(Log.WARN, VehicleServiceConstants.TAG, "TripA not active set " + value);
            }
            mVsmServiceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_TRIP_A, value);

        } else if (kind == TripServiceInterfaceConstants.Kind.RESET_TRIP_B) {
            if (value == TripServiceConstants.TRIP_ACTIVE_RESET_BYTE) {
                mResetTripBCount++;
                mResetTripBTimer1.start();
                mResetTripBTimer3.start();
            } else {
                log(Log.WARN, VehicleServiceConstants.TAG, "TripB not active set " + value);
            }
            mVsmServiceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_TRIP_B, value);

        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "setStatus NOT EXPECTED VALUE : " + kind);
        }
        exitLog();
    }

    /**
     * @brief This interface is to reset Trip A/B short click
     */
    @Override
    public void resetTrip() {
        entryLog();
        TraceLog.log(Log.WARN, "TripId", " TripFormatter resetTrip : " + "resetTrip");
        showPopupTripReset();
        exitLog();
    }


    /**
     * @brief This interface is to reset Trip A.
     */
    @Override
    public void resetTripA() {
        entryLog();
        if (mResetTripATimer1.isRunning() == false && mResetTripATimer3.isRunning() == false) {
            mResetTripACount = TripServiceConstants.DEFAULT_INT_VALUE;
            setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_A,
                TripServiceConstants.TRIP_ACTIVE_RESET_BYTE);
        }
        exitLog();
    }

    /**
     * @brief This interface is to reset Trip B.
     */
    @Override
    public void resetTripB() {
        entryLog();
        if (mResetTripBTimer1.isRunning() == false && mResetTripBTimer3.isRunning() == false) {
            mResetTripBCount = TripServiceConstants.DEFAULT_INT_VALUE;
            setStatus(TripServiceInterfaceConstants.Kind.RESET_TRIP_B,
                TripServiceConstants.TRIP_ACTIVE_RESET_BYTE);
        }
        exitLog();
    }

    /**
     * @return int : value.
     * @brief This interface provides value for Feature kind.
     */
    @Override
    public int getStatus(int featureId) {
        int status = TripServiceConstants.INVALID_INT_VALUE;
        if (featureId == TripServiceInterfaceConstants.Kind.TRIP_AVAILABILITY) {
            status = FeatureSetServiceManager.getInstance().getTripIntFeature(featureId);
        }
        return status;
    }

    /**
     * @return boolean : Trip reset process status
     * @brief Method to check Trip Reset is in progress
     */
    @Override
    public boolean isTripResetOngoing() {
        entryLog();
        boolean status = false;
        if (mResetTripATimer1.isRunning() || mResetTripATimer3.isRunning() || mResetTripBTimer1
            .isRunning() || mResetTripBTimer3.isRunning()) {
            status = true;
        }
        mLoggerInstance.info(VehicleServiceLogId.TRIP_SERVICE_RESET_PROGRESS, status);
        exitLog();
        return status;
    }

    /**
     * @param listener : Instance of ITripFormatDataChangeNotify.
     * @brief This interface subscribes the listener of ITripFormatDataChangeNotify.
     */
    @Override
    public void subscribe(ITripFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_TRIP_SUBSCRIBE_LISTENER);
        }
        exitLog();
    }

    /**
     * @param listener : Instance of ITripServiceListener.
     * @brief This interface subscribes the ITripFormatDataChangeNotify of ITripFormatDataChangeNotify.
     */
    @Override
    public void unsubscribe(ITripFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_TRIP_UNSUBSCRIBE_LISTENER);
        }
        exitLog();
    }

    /**
     * @param kind  : Kind constant of TripService.
     * @param value : Change kind value.
     * @brief This interface notifies the change in kind value.
     */
    @Override
    public void notifyStatus(int kind, String value) {
        entryLog();
        float notifyValue = Float.parseFloat(value);

        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putFloat("value", notifyValue);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_HANDLER);
        }
        exitLog();
    }

    /**
     * @param kind  : Proxi kind
     * @param value : Proxi value.
     * @brief This interface notifies vehicle config value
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
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip A details.
     */
    private void setDataTripA(String[] data) {
        entryLog();
        TraceLog.log(Log.WARN, "TripId TripFormatter ", "setDataTripA");

        if (data.length == TripServiceConstants.TRIP_STRING_LENGTH) {
            mTripATimer4.start();
            if (mTripATimer2.isRunning()) {
                mTripATimer2.stop();
            }

            final String avgFuelConsumption = data[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION];
            final String avgSpeed = data[TripServiceConstants.AVG_SPEED_STRING_POSITION];
            final String partialOdometer = data[TripServiceConstants.DISTANCE_STRING_POSITION];
            final String travelTimeHour = data[TripServiceConstants.TT_HOUR_STRING_POSITION];
            final String travelTimeMinute = data[TripServiceConstants.TT_MINUTE_STRING_POSITION];
            final String travelTimeSecond = data[TripServiceConstants.TT_SECOND_STRING_POSITION];

            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_AVGFUELCONSUMPTION,
                avgFuelConsumption
                    + "--" + mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);

            if (!avgFuelConsumption.equals(mTripAData[TripServiceConstants
                .AVG_CONSUMPTION_STRING_POSITION])) {
                mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION] = avgFuelConsumption;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE,
                        avgFuelConsumption);
                }
            }

            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_AVGSPEED,
                avgSpeed
                    + "--" + mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
            if (!avgSpeed.equals(mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION])) {
                mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION] = avgSpeed;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE, avgSpeed);
                }
            }

            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_PARTIALODOMETER,
                partialOdometer
                    + "--" + mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION]);
            if (!partialOdometer.equals(mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION])) {
                mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION] = partialOdometer;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE, partialOdometer);
                }
            }

            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_TRAVELTIME,
                travelTimeHour
                    + "--" + mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
            if (!travelTimeHour.equals(mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION])) {
                mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION] = travelTimeHour;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE, travelTimeHour);
                }
            }

            if (!travelTimeMinute.equals(mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION])) {
                mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION] = travelTimeMinute;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE, travelTimeMinute);
                }
            }

            if (!travelTimeSecond.equals(mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION])) {
                mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION] = travelTimeSecond;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE, travelTimeSecond);
                }
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip B details.
     */
    private void setDataTripB(String[] data) {
        entryLog();
        TraceLog.log(Log.WARN, "TripId TripFormatter ", "setDataTripB");

        if (data.length == TripServiceConstants.TRIP_STRING_LENGTH) {
            mTripBTimer4.start();
            if (mTripBTimer2.isRunning()) {
                mTripBTimer2.stop();
            }

            final String avgFuelConsumption = data[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION];
            final String avgSpeed = data[TripServiceConstants.AVG_SPEED_STRING_POSITION];
            final String partialOdometer = data[TripServiceConstants.DISTANCE_STRING_POSITION];
            final String travelTimeHour = data[TripServiceConstants.TT_HOUR_STRING_POSITION];
            final String travelTimeMinute = data[TripServiceConstants.TT_MINUTE_STRING_POSITION];
            final String travelTimeSecond = data[TripServiceConstants.TT_SECOND_STRING_POSITION];

            if (!avgFuelConsumption.equals(mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION])) {
                mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION] = avgFuelConsumption;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE,
                        avgFuelConsumption);
                }
            }

            if (!avgSpeed.equals(mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION])) {
                mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION] = avgSpeed;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE, avgSpeed);
                }
            }

            if (!partialOdometer.equals(mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION])) {
                mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION] = partialOdometer;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE, partialOdometer);
                }
            }

            if (!travelTimeHour.equals(mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION])) {
                mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION] = travelTimeHour;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE, travelTimeHour);
                }
            }

            if (!travelTimeMinute.equals(mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION])) {
                mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION] = travelTimeMinute;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE, travelTimeMinute);
                }
            }

            if (!travelTimeSecond.equals(mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION])) {
                mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION] = travelTimeSecond;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE, travelTimeSecond);
                }
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Current Trip details.
     */
    private void setDataCurrentTrip(String[] data) {
        TraceLog.log(Log.WARN, "TripId TripFormatter ", "setDataCurrentTrip");

        entryLog();
        if (data.length == TripServiceConstants.CURRENT_TRIP_STRING_LENGTH) {
            mCurrentTripTimer4.start();
            if (mCurrentTripTimer2.isRunning()) {
                mCurrentTripTimer2.stop();
            }

            final String autonomyDistance = data[TripServiceConstants.RANGE_STRING_POSITION];
            final String fuelConsumption1 = getCurrentFuelConsumption(data[TripServiceConstants
                .FUEL_CONSUMPTION_1_STRING_POSITION], data[TripServiceConstants
                .FUEL_CONSUMPTION_2_STRING_POSITION], data[TripServiceConstants
                .FUEL_CONSUMPTION_3_STRING_POSITION]);
            final String totalOdometer = data[TripServiceConstants.TOTAL_ODOMETER_STRING_POSITION];

            if (!autonomyDistance.equals(mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION])) {
                mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION] = autonomyDistance;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE, autonomyDistance);
                }
            }

            if (!fuelConsumption1.equals(mCurrentTripData[TripServiceConstants
                .CURRENT_FUEL_CONSUMPTION_STRING_POSITION])) {
                mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION] = fuelConsumption1;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B, fuelConsumption1);
                }
            }

            if (!totalOdometer.equals(mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION])) {
                mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION] = totalOdometer;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B, totalOdometer);
                }
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Fuel Trip details.
     */
    private void setDataFuelTrip(String[] data) {
        entryLog();
        TraceLog.log(Log.WARN, "TripId TripFormatter ", "setDataFuelTrip ");
        if (data.length == TripServiceConstants.FUEL_TRIP_STRING_LENGTH) {
            mFuelTripTimer4.start();
            if (mFuelTripTimer2.isRunning()) {
                mFuelTripTimer2.stop();
            }

            final String autonomyDistance = data[TripServiceConstants.RANGE_FUEL_STRING_POSITION];
            final String currentFuelConsumption1 = getCurrentFuelConsumption(data[TripServiceConstants
                .CURRENT_ECONOMY_1_STRING_POSITION], data[TripServiceConstants
                .CURRENT_ECONOMY_2_STRING_POSITION], data[TripServiceConstants
                .CURRENT_ECONOMY_3_STRING_POSITION]);
            final String avgFuelConsumption = data[TripServiceConstants.AVG_ECONOMY_1_STRING_POSITION];
            final String totalOdometer = data[TripServiceConstants.TOTAL_ODOMETER_FUEL_STRING_POSITION];

            if (!autonomyDistance.equals(mFuelTripData[TripServiceConstants.FUEL_RANGE_STRING_POSITION])) {
                mFuelTripData[TripServiceConstants.FUEL_RANGE_STRING_POSITION] = autonomyDistance;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE, autonomyDistance);
                }
            }

            if (!currentFuelConsumption1.equals(mFuelTripData[TripServiceConstants
                .FUEL_CURRENT_ECONOMY_STRING_POSITION])) {
                mFuelTripData[TripServiceConstants.FUEL_CURRENT_ECONOMY_STRING_POSITION] = currentFuelConsumption1;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE,
                        currentFuelConsumption1);
                }
            }

            if (!avgFuelConsumption.equals(mFuelTripData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION])) {
                mFuelTripData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION] = avgFuelConsumption;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE,
                        avgFuelConsumption);
                }
            }

            if (!totalOdometer.equals(mFuelTripData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION])) {
                mFuelTripData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION] = totalOdometer;
                if (mWorkingModeStatus == true) {
                    notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL, totalOdometer);
                }
            }
        }
        exitLog();
    }

    /**
     * @param tripId : Trip Id.
     * @brief Method to notify data based on trip id.
     */
    private void notifyData(int tripId) {
        entryLog();
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID) {
            notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE,
                mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE,
                mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE,
                mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE,
                mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE,
                mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE,
                mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B,
                mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE,
                mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION]);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE,
                mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE,
                mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE,
                mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE,
                mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE,
                mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE,
                mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID) {
            notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B,
                mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE,
                mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B,
                mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION]);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.FUEL_ID) {
            notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE,
                mFuelTripData[TripServiceConstants.FUEL_RANGE_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE,
                mFuelTripData[TripServiceConstants.FUEL_CURRENT_ECONOMY_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE,
                mFuelTripData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION]);
            notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL,
                mFuelTripData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION]);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                " notifyData NOT EXPECTED VALUE : " + tripId);
        }
        exitLog();
    }

    /**
     * @return String : Speed unit id.
     * @brief Method to get speed unit id.
     */
    private int getSpeedPropertyUnitId() {
        entryLog();
        int speedUnit;
        switch (mDistanceUnit) {
            case TripServiceConstants.DistanceUnit.DISTANCE_KM:
                speedUnit = TripServiceInterfaceConstants.Unit.UNIT_SPEED_KPH;
                break;
            case TripServiceConstants.DistanceUnit.DISTANCE_MI:
                speedUnit = TripServiceInterfaceConstants.Unit.UNIT_SPEED_MPH;
                break;
            default:
                speedUnit = TripServiceInterfaceConstants.Unit.INVALID;
                break;
        }
        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SPEED_UNITS,
            speedUnit);
        return speedUnit;
    }

    /**
     * @return String : Distance unit id.
     * @brief Method to get distance unit id.
     */
    private int getDistancePropertyUnitId() {
        entryLog();
        int tripDistanceUnit;
        switch (mDistanceUnit) {
            case TripServiceConstants.DistanceUnit.DISTANCE_KM:
                tripDistanceUnit = TripServiceInterfaceConstants.Unit.UNIT_DISTANCE_KM;
                break;
            case TripServiceConstants.DistanceUnit.DISTANCE_MI:
                tripDistanceUnit = TripServiceInterfaceConstants.Unit.UNIT_DISTANCE_MI;
                break;
            default:
                tripDistanceUnit = TripServiceInterfaceConstants.Unit.INVALID;
                break;
        }
        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_DISTANCE_UNITS,
            tripDistanceUnit);
        return tripDistanceUnit;
    }

    /**
     * @return String : Consumption unit id.
     * @brief Method to get Consumption unit id.
     */
    private int getConsumptionPropertyUnitId() {
        entryLog();
        int tripConsumptionUnit;
        switch (mConsumptionUnit) {
            case TripServiceConstants.ConsumptionUnit.CONSUMPTION_KM_PER_LITER:
                tripConsumptionUnit = TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_KM_PER_LITER;
                break;
            case TripServiceConstants.ConsumptionUnit.CONSUMPTION_LITER_PER_HUNDRED_KM:
                tripConsumptionUnit = TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_LITER_PER_HUNDRED_KM;
                break;
            case TripServiceConstants.ConsumptionUnit.CONSUMPTION_MPG_UK:
                tripConsumptionUnit = TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_MPG;
                break;
            case TripServiceConstants.ConsumptionUnit.CONSUMPTION_MPG_US:
                tripConsumptionUnit = TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_MPG;
                break;
            default:
                tripConsumptionUnit = TripServiceInterfaceConstants.Unit.INVALID;
                break;
        }
        mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_TRIP_CONSUMPTION_UNIT,
            tripConsumptionUnit);
        return tripConsumptionUnit;
    }

    /**
     * @brief Method to notify default data
     */
    private void notifyAllData() {
        entryLog();
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE,
            mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE,
            mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE,
            mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE,
            mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE,
            mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE,
            mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE,
            mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE,
            mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE,
            mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE,
            mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE,
            mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE,
            mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B,
            mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE,
            mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B,
            mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE,
            mFuelTripData[TripServiceConstants.FUEL_RANGE_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE,
            mFuelTripData[TripServiceConstants.FUEL_CURRENT_ECONOMY_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE,
            mFuelTripData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION]);
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL,
            mFuelTripData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION]);
        exitLog();
    }

    /**
     * @brief Method to notify default data
     */
    private void notifyDefaultValueData() {
        entryLog();
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        notifyStatus(TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL, TripServiceInterfaceConstants
            .NO_INFORMATION_AVAILABLE_VALUE);
        exitLog();
    }

    /**
     * @param popUpId   : popup Id.
     * @param title     : popup title.
     * @param content   : popup content.
     * @param popUpType : popup type.
     * @brief Method to create remote view and show Popup.
     */
    public void showPopup(int popUpId, String title, String content, int popUpType) {
        entryLog();
        if (popUpType == VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP) {
            RemoteViews views;
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_with_one_message);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup);
            }

            views.setCharSequence(R.id.text_view_title, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                title);
            views.setCharSequence(R.id.text_view_message1, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                content);

            String buttonYes = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_YES);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonYes);
            String buttonNo = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_NO);
            views.setCharSequence(R.id.button_two,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonNo);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

            final Intent onClickIntent3 = mPopupControlManager.createIntent();
            onClickIntent3.setClass(mContext, PopupReceiver.class);
            onClickIntent3.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            intentList.add(onClickIntent3);
            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.debug(VehicleServiceLogId
                .VEHICLE_SERVICE_3_BUTTON_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                .one_button_popup);

            views.setCharSequence(R.id.text_view_title, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                TripServiceConstants.BLANK_STRING);
            views.setCharSequence(R.id.text_view_message, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                content);

            String buttonOk = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent2);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER,
                "ReceiptNumber " + mReceiptNumber);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == VehicleServiceConstants.PopupType.INFORMATION_POPUP) {
            TraceLog.log(Log.WARN, "TripId",
                " TripFormatter showPopup : " + VehicleServiceConstants.PopupType.INFORMATION_POPUP);
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_1);
            setRemoteViewText(views, title, content);
            setRemoteImageBackground(views);
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext.getApplicationContext(), PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId++, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(VehicleServiceConstants.SETTING_SAVED_POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(VehicleServiceConstants.DRIVER_DISTRACTION_POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);
            int[] buttonIds = {R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(new Point(X_POSITION, Y_POSITION), true);
            reqInfo.setCanceledOnTouchOutside(true);
            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(onClickIntent, mReceiptNumber);
            }
        } else {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_without_close);

            views.setCharSequence(R.id.text_view_title, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                title);
            views.setCharSequence(R.id.text_view_message, VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
                content);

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

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);
            int[] ids = {R.id.button_one};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        }
        exitLog();
    }

    /**
     * @param remoteViews : Instance of RemoteViews
     * @brief Method to set popup view text.
     */
    private void setRemoteViewText(RemoteViews remoteViews, String title, String content) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            remoteViews.setTextViewText(R.id.text_view_one, title);
            remoteViews.setTextViewText(R.id.text_view_two, content);

        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, REMOTE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param remoteViews : Instance of RemoteViews.
     * @brief Method to set popup view images.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            int alert = mContext.getResources().getIdentifier(VehicleServiceConstants.IC_POPUP_NOTIFICATION_ALERT,
                "drawable",
                "hmi.common.resources");
            remoteViews.setImageViewResource(R.id.image_view_icon, alert);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, REMOTE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to VehiclePwrManager.
     */
    @Override
    public void subscribeVehiclePwrListener() {
        entryLog();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for the notification related to VehicleCpuComManager.
     */
    @Override
    public void subscribeVehicleCpuComListener() {
        entryLog();
        mVehicleCpuComManager.subscribeVehicleCpuComListener(mVehicleCpuComServiceListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for the notification related to Telematic request.
     */
    @Override
    public void subscribeIpcInterfaceListener() {
        entryLog();
        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
        exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to VehicleCfgManager.
     */
    @Override
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
        exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to PopupControlManager.
     */
    @Override
    public void subscribePopupControlListener() {
        entryLog();
        mPopupControlManager.subscribePopupControlListener(mPopupControlListener);
        exitLog();
    }

    /**
     * @param tripId : Trip ID.
     * @brief Method to set default trip value based on trip ID.
     */
    private void setDefaultValue(int tripId) {
        entryLog();
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID) {
            mTripAData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripAData[TripServiceConstants.AVG_SPEED_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripAData[TripServiceConstants.DISTANCE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripAData[TripServiceConstants.TT_HOUR_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripAData[TripServiceConstants.TT_MINUTE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripAData[TripServiceConstants.TT_SECOND_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            mTripBData[TripServiceConstants.AVG_CONSUMPTION_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripBData[TripServiceConstants.AVG_SPEED_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripBData[TripServiceConstants.DISTANCE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripBData[TripServiceConstants.TT_HOUR_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripBData[TripServiceConstants.TT_MINUTE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mTripBData[TripServiceConstants.TT_SECOND_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
        } else if (tripId == VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID) {
            mCurrentTripData[TripServiceConstants.CURRENT_RANGE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mCurrentTripData[TripServiceConstants.CURRENT_FUEL_CONSUMPTION_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mCurrentTripData[TripServiceConstants.CURRENT_TOTAL_ODOMETER_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
        } else if (tripId == VsmServiceInterfaceConstants.TripId.FUEL_ID) {
            mFuelTripData[TripServiceConstants.FUEL_RANGE_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mFuelTripData[TripServiceConstants.FUEL_CURRENT_ECONOMY_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mFuelTripData[TripServiceConstants.FUEL_AVERAGE_ECONOMY_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;
            mFuelTripData[TripServiceConstants.FUEL_TOTAL_ODOMETER_STRING_POSITION] = TripServiceConstants
                .NO_INFORMATION_AVAILABLE_VALUE;

        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "setDefaultValue NOT EXPECTED VALUE : " + tripId);
        }
        exitLog();
    }

    /**
     * @param fuelConsumption1 : Fuel Consumption 1.
     * @param fuelConsumption2 : Fuel Consumption 2.
     * @param fuelConsumption3 : Fuel Consumption 3.
     * @return float : fuel Consumption value
     * @brief This method  will get the Current fuel Consumption value
     */
    public String getCurrentFuelConsumption(String fuelConsumption1, String fuelConsumption2,
                                            String fuelConsumption3) {
        entryLog();
        String finalCurrentConsumptionValue;
        if (fuelConsumption1.equals(TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE)
            || fuelConsumption2.equals(TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE)
            || fuelConsumption3.equals(TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE)) {
            finalCurrentConsumptionValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        } else {
            double currentConsumption1 = (Double.parseDouble(fuelConsumption1)) * 100;
            double currentConsumption2 = (Double.parseDouble(fuelConsumption2)) * 10;
            double currentConsumption3 = (Double.parseDouble(fuelConsumption3));

            finalCurrentConsumptionValue = String.valueOf((currentConsumption1
                + currentConsumption2 + currentConsumption3) / 10);
        }
        exitLog();
        return finalCurrentConsumptionValue;
    }

    /**
     * @brief Handler class for VSM Notification
     */
    private static class TripFormatNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<ArrayList<ITripFormatDataChangeNotify>> mCallback;

        /**
         * @param callback : IVsmServiceListener callback list.
         * @brief Method to set callback reference of list of IVsmServiceListener.
         */
        public void setCallbackListener(ArrayList<ITripFormatDataChangeNotify> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @param msg : Inastance of message bundle.
         * @breif This method executes handler specified task
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            float value = bundle.getFloat("value");

            ArrayList<ITripFormatDataChangeNotify> callback = mCallback.get();
            if (callback != null) {
                for (int index = 0; index < callback.size(); index++) {
                    callback.get(index).notifyStatus(kind, value);
                }
            }
        }
    }
}