/**
 * @file ClimatePopUpEventHandler.java
 * @brief This is class for the passenger temp view only.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the popup view for passenger seat.
 */
public class ClimatePopUpEventHandler {

    /**
     * Constant for Temp data send
     */
    private static final String TEMP_DATA_SEND = "Temp data send";

    /**
     * Constant for DRV vent data send
     */
    private static final String DRV_VENT_DATA_SEND = "Drv vent data send";

    /**
     * Constant for delay added before not_pressed request
     */
    private static final int NOT_PRESSED_DELAY = 20;

    /**
     * Constant for seats button press delay
     */
    private static final int SEATS_PRESS_DELAY = 50;

    /**
     * Constant for Error
     */
    private static final String ERROR = "Error :";

    /**
     * Constant for Error status present.
     */
    private static final String ERROR_STATUS_PRESENT = "Error status present.";

    /**
     * Instance of the class.
     */
    private static ClimatePopUpEventHandler sClimatePopUpEventHandler;

    /**
     * Instance of the controller.
     */
    private ClimatePopUpController mClimatePopUpController;

    /**
     * Instance of the ClimatePopupUtil.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * Instance of Util.
     */
    private Util mUtil;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Variable to store seats button pressed.
     */
    private String mBtnPressItem;

    /**
     * Runnable to set Not Press status.
     * mSeatId : variable to steat ID.
     */
    private final Runnable mButtonPressRunnable = new Runnable() {
        int mSeatId;

        @Override
        public void run() {

            switch (mBtnPressItem) {
                case "DVS":
                    mSeatId = mClimatePopupUtil.getDrvVentedSeatConstant();
                    ComfortSeatServiceManager.getInstance().setVentedSeatStatus(mSeatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "DVS updateDrvVentedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_DRIVER_VENT_RUNNABLE, mSeatId);
                    break;
                case "DHS":
                    mSeatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
                    ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(mSeatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "DHS updateDrvHeatedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_DRIVER_HEAT_RUNNABLE, mSeatId);
                    break;
                case "HSW":
                    ComfortSeatServiceManager.getInstance()
                        .setHeatedSteeringStatus(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED,
                            false);
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "HSW updateHeatedSTeeringWheel Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_HEATED_WHEEL_RUNNABLE);
                    break;
                case "PVS":
                    mSeatId = mClimatePopupUtil.getPsgVentedSeatConstant();
                    ComfortSeatServiceManager.getInstance().setVentedSeatStatus(mSeatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "PVS updatePsgVentedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_PASSENGER_VENT_RUNNABLE, mSeatId);
                    break;
                case "PHS":
                    mSeatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
                    ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(mSeatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "PHS updatePsgHeatedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_PASSENGER_HEAT_RUNNABLE, mSeatId);
                    break;
                default:
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Unknown type");
            }
        }
    };

    /**
     * Instance of Handler used for power request
     */
    private Handler mPowerHandler = new Handler();

    /**
     * Instance of HandlerThread used for power request
     */
    private HandlerThread mHandlerThread;

    /**
     * @brief Default constructor.
     */
    private ClimatePopUpEventHandler() {
        mHandlerThread = new HandlerThread(ClimatePopUpConstant.HVAC_POWER_HANDLER_THREAD) {
            @Override
            protected void onLooperPrepared() {
                mPowerHandler = new Handler(getLooper());
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                    "HandlerThread onLooperPrepared called");
            }
        };
        mHandlerThread.start();
        mClimatePopUpController = ClimatePopUpController.getInstance();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
        mUtil = new Util();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * @return Class instance.
     * @brief Default constructor
     */
    public static ClimatePopUpEventHandler getInstance() {
        synchronized (ClimatePopUpEventHandler.class) {
            if (sClimatePopUpEventHandler == null) {
                sClimatePopUpEventHandler = new ClimatePopUpEventHandler();
            }
            return sClimatePopUpEventHandler;
        }
    }

    /**
     * @param data Bundle data.
     * @breif Method to handle the event created by the user action in climate popup
     */
    public void handleActionData(Intent data) {
        if (data == null) {
            return;
        }

        int actionCode = data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.INVALID_DATA_VALUE);

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
            "Notified Action code : " + actionCode);
        mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_ACTION_STATUS,
            "Notified Action code : " + actionCode);

        switch (actionCode) {
            case ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE:
                closePopup();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.DRV_TEMP_INC:
                increaseDriverTemp();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.DRV_TEMP_DEC:
                decreaseDriverTemp();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.DRV_HEATED_SEAT:
                updateDrvHeatedSeat();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.DRV_VENTED_SEAT:
                updateDrvVentedSeat();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL:
                int status = data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
                    ClimatePopUpConstant.INVALID_DATA_VALUE);
                if (status != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
                    updateHeatedWheel();
                }
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.PSG_TEMP_INC:
                increasePassengerTemp();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.PSG_TEMP_DEC:
                decreasePassengerTemp();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.PSG_HEATED:
                updatePsgHeatedSeat();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.PSG_VENTED:
                updatePsgVentedSeat();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.TEMP_SYNC:
                syncStatus();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON:
                updateClimatePowerStatus();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED:
                updateClimateBlowerStatus(data);
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED:
                updateClimatePowerStatus();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED:
                updateClimateBlowerModeStatus(data);
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_AUTO_CLICKED:
                updateClimateAutoStatus();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MAX_DEFROST_CLICKED:
                updateMaxDefrostStatus();
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE1_CLICKED:
                handleAirFlowBiLvl(data);
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE2_CLICKED:
                handleAirFlowPanel(data);
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_REAR_YES_CLICKED:
                handleRearComfortPopup(data);
                break;

            case ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_REAR_UNLOCK_CLICKED:
                handleRearLockStatus(data);
                break;

            default:
                break;
        }
    }

    /**
     * @breif Method to handle the temperature progress jump value.
     */
    void handleDrvTemperatureProgress(int status) {
        try {
            TemperatureValue tempValue = mClimatePopupUtil.getTempValueFromIndex(status);
            tempValue.setValidTemp(ClimatePopupUtil.getInstance().isValidTemp(HvacServiceInterfaceConstants
                    .FeatureKind.DRIVER_TEMP_CTRL));
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                .FeatureKind.FRONT_TEMPERATURE_SELECT, status, tempValue);
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onActualDrvProgressError :"
                + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }


    /**
     * @param status Data change type.
     * @breif Method to handle the temperature progress jump value.
     */
    void handlePsgTemperatureProgress(int status) {
        try {
            TemperatureValue tempValue = mClimatePopupUtil.getTempValueFromIndex(status);
            tempValue.setValidTemp(ClimatePopupUtil.getInstance().isValidTemp(HvacServiceInterfaceConstants
                    .FeatureKind.PASS_TEMP_CTRL));
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                .FeatureKind.FRONT_TEMPERATURE_SELECT, status, tempValue);
        } catch (OutOfRangeException e) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onActualPsgProgressError :"
                + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to close pop up.
     */
    private void closePopup() {
        mClimatePopUpController.cancelClimatePopup();
    }

    /**
     * @breif Method to increase driver temp.
     */
    private void increaseDriverTemp() {
        TemperatureValue tempValue = mClimatePopupUtil
            .getNextTempTemp(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        if (tempValue != null) {
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_TEMPERATURE_INCREASE,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, tempValue);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                            .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_TEMPERATURE_INCREASE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, tempValue);
                }
            }, NOT_PRESSED_DELAY);

            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());

            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_TEMP_FR_CL, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());

        }
    }

    /**
     * @breif Method to decrease driver temp.
     */
    private void decreaseDriverTemp() {
        TemperatureValue tempValue = mClimatePopupUtil
            .getPrevTempValue(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
        if (tempValue != null) {
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_TEMPERATURE_DECREASE,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, tempValue);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                            .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_TEMPERATURE_DECREASE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, tempValue);
                }
            }, NOT_PRESSED_DELAY);


            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_TEMP_FR_CL, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());
        }
    }

    /**
     * @brief Method to update the sync status
     *     details.
     */
    private void syncStatus() {
        HvacServiceManager.getInstance().setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
            HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance().setSyncPressStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }, NOT_PRESSED_DELAY);
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_DATA_SEND);
        mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_TEMP_FR_CL, TEMP_DATA_SEND);
    }

    /**
     * @breif Method to update the driver vented.
     */
    private void updateDrvVentedSeat() {
        mLogUtility.info(ClimatePopUpConstant.LOG_UPDATE_DRIVER_VENT_ENTRY);
        try {
            int seatId = mClimatePopupUtil.getDrvVentedSeatConstant();
            int errorSeatId = mClimatePopupUtil.getDriverVentedSeatErrorConstant();
            int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER,
                seatId, errorSeatId);
            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else if (mUtil.isPNetArchitecture()) {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, DRV_VENT_DATA_SEND + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_DRV_SEAT_POSITION,
                    DRV_VENT_DATA_SEND + status);
            }
        } catch (StatusUpdateException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_DRV_SEAT_POSITION,
                ERROR + e.getMessage());
        }
    }

    /**
     * @breif Method to update the driver vented.
     */
    private void updateDrvHeatedSeat() {
        mLogUtility.info(ClimatePopUpConstant.LOG_UPDATE_DRIVER_HEAT_ENTRY);
        try {
            int maxLevel = ComfortSeatServiceManager.getInstance()
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
            int seatErrorId = mClimatePopupUtil.getDriverHeatedSeatErrorConstant();
            int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER,
                seatId, seatErrorId);
            if ((ScreenConfig.getInstance().isBevVehicle()
                && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "updateDrvHeatedSeat isGChreokeeVehicle"
                            + HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, NOT_PRESSED_DELAY);
            } else if (mUtil.isPNetArchitecture()) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "updateDrvHeatedSeat" + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_DRV_SEAT_POSITION,
                    "Drv heat data send" + status);
            }
        } catch (StatusUpdateException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_DRV_SEAT_POSITION,
                ERROR + e.getMessage());
        }
    }

    /**
     * @breif Method to update the driver vented.
     */
    private void updateHeatedWheel() {
        mLogUtility.info(ClimatePopUpConstant.LOG_UPDATE_HEATED_WHEEL_ENTRY);
        try {
            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                ComfortSeatServiceManager.getInstance()
                    .setHeatedSteeringStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED,
                        false);
            } else if (mUtil.isPNetArchitecture()) {
                boolean workingCondition = ComfortSeatServiceManager.getInstance().getHeatedSteeringWorkingCondition();
                int errorStatus = ComfortSeatServiceManager.getInstance().getHeatedSteeringErrorStatus();
                if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                    ComfortSeatServiceManager.getInstance()
                            .setHeatedSteeringStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED,
                                    false);
                } else {
                    throw new StatusUpdateException(ERROR_STATUS_PRESENT);
                }
            } else {
                int status = getNextHeatedWheelLevel();
                ComfortSeatServiceManager.getInstance().setHeatedSteeringStatus(status, false);
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Drv heat wheel data send"
                    + status);
            }
        } catch (StatusUpdateException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to increase passenger temp.
     */
    private void increasePassengerTemp() {
        TemperatureValue tempValue = mClimatePopupUtil
            .getNextTempTemp(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
        if (tempValue != null) {
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_TEMPERATURE_INCREASE,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, tempValue);

            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                            .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_TEMPERATURE_INCREASE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, tempValue);
                }
            }, NOT_PRESSED_DELAY);

            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());
        }

    }

    /**
     * @brief Method to decrease the passenger temp.
     */
    private void decreasePassengerTemp() {
        TemperatureValue tempValue = mClimatePopupUtil
            .getPrevTempValue(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
        if (tempValue != null) {
            HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                    .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_TEMPERATURE_DECREASE,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, tempValue);
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                            .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                            .FeatureKind.FRONT_TEMPERATURE_DECREASE,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, tempValue);
                }
            }, NOT_PRESSED_DELAY);

            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_DATA_SEND
                + tempValue.getCelsius() + tempValue.getFahrenheit());
        }
    }

    /**
     * @breif Method to update the driver vented.
     */
    private void updatePsgVentedSeat() {
        mLogUtility.info(ClimatePopUpConstant.LOG_UPDATE_PASSENGER_VENT_ENTRY);
        try {
            int seatId = mClimatePopupUtil.getPsgVentedSeatConstant();
            int seatErrorId = mClimatePopupUtil.getPassengerVentedSeatErrorConstant();
            int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS,
                seatId, seatErrorId);
            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else if (mUtil.isPNetArchitecture()) {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else {
                ComfortSeatServiceManager.getInstance().setVentedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Psg vent data send" + status);
            }
        } catch (StatusUpdateException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the driver vented.
     */
    private void updatePsgHeatedSeat() {
        mLogUtility.info(ClimatePopUpConstant.LOG_UPDATE_PASSENGER_HEAT_ENTRY);
        try {
            int maxLevel = ComfortSeatServiceManager.getInstance()
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
            int seatErrorId = mClimatePopupUtil.getPassengerHeatedSeatErrorConstant();
            int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS,
                seatId, seatErrorId);
            if ((ScreenConfig.getInstance().isBevVehicle()
                && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
                //CACDF-103446 - Adding timeout delay of 20msec  to send "Not Pressed" status.
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                            HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
                    }
                }, NOT_PRESSED_DELAY);
            } else if (mUtil.isPNetArchitecture()) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            } else {
                ComfortSeatServiceManager.getInstance().setHeatedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Psg heat data send"
                    + status);
            }
        } catch (StatusUpdateException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @param seatSide For which side level is required.
     * @return New level.
     * @breif Method to get the next new level of vented seat.
     */
    private int getNextVentedLevel(int seatSide, int seatId, int errorSeatId) throws StatusUpdateException {
        int changedLevel;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        int currentStatus = ComfortSeatServiceManager.getInstance().getVentedSeatStatus(seatId);
        int errorStatus = ComfortSeatServiceManager.getInstance().getVentedSeatErrorStatus(errorSeatId);
        boolean workingCondition = ComfortSeatServiceManager.getInstance().getVentedSeatWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                changedLevel = getLevelTwoNextMode(currentStatus);
            } else {
                changedLevel = getLevelOneNextMode(currentStatus);
            }
        } else {
            throw new StatusUpdateException(ERROR_STATUS_PRESENT);
        }
        return changedLevel;
    }

    /**
     * @param seatId   For which Zone level is required.
     * @param seatSide For which side level is required.
     * @return New level.
     * @breif Method to get the next new level of heated seat.
     */
    private int getNextHeatedLevel(int seatSide, int seatId, int seatErrorId) throws StatusUpdateException {
        int changedLevel;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        int errorStatus = ComfortSeatServiceManager.getInstance().getHeatedSeatErrorStatus(seatErrorId);
        int currentStatus = ComfortSeatServiceManager.getInstance().getHeatedSeatStatus(seatId);
        boolean workingCondition = ComfortSeatServiceManager.getInstance().getHeatedSeatWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                changedLevel = getLevelTwoNextMode(currentStatus);
            } else {
                changedLevel = getLevelOneNextMode(currentStatus);
            }
        } else {
            throw new StatusUpdateException(ERROR_STATUS_PRESENT);
        }
        return changedLevel;
    }

    /**
     * @return New level.
     * @breif Method to get the next new level of heated wheel seat.
     */
    private int getNextHeatedWheelLevel() throws StatusUpdateException {
        int changedLevel;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        int currentStatus = ComfortSeatServiceManager.getInstance().getHeatedSteeringStatus();
        int errorStatus = ComfortSeatServiceManager.getInstance().getHeatedSteeringErrorStatus();
        boolean workingCondition = ComfortSeatServiceManager.getInstance().getHeatedSteeringWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
                || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else {
                changedLevel = getLevelTwoNextMode(currentStatus);
            }
        } else {
            throw new StatusUpdateException(ERROR_STATUS_PRESENT);
        }
        return changedLevel;
    }

    /**
     * @param currentMode Current mode.
     * @return Next selected mode.
     * @breif Method to get the next level for the level 3 and level 1.
     *     Level three case we need to show Off-High-Mid-Low
     *     for level one case Off-On
     */
    private int getNextMode(int currentMode, int maxLevel) {
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = maxLevel;
        } else {
            nextMode = currentMode - ComfortSeatInterfaceConstants
                .HeatedSeatStatus.LEVEL_ONE;
        }
        return nextMode;
    }

    /**
     * @param currentMode Current mode.
     * @return Next selected mode.
     * @breif Method to get the next level for the level 2.
     *     Level two case we need to show Off-High-Low
     */
    private int getLevelTwoNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.LEVEL_THREE;
        } else {
            if (currentMode == ComfortSeatInterfaceConstants.HeatedSeatStatus.LEVEL_THREE) {
                nextMode = currentMode - ComfortSeatInterfaceConstants
                    .HeatedSeatStatus.LEVEL_TWO;
            } else {
                nextMode = currentMode - ComfortSeatInterfaceConstants
                    .HeatedSeatStatus.LEVEL_ONE;
            }
        }
        return nextMode;
    }

    /**
     * @param currentMode Current mode.
     * @return Next selected mode.
     * @breif Method to get the next level for the level 2.
     *     Level two case we need to show Off-High-Low
     */
    private int getLevelOneNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.LEVEL_THREE;
        } else {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF;
        }
        return nextMode;
    }

    /**
     * @breif Method to set climate power to ON
     */
    private void updateClimatePowerStatus() {
        TraceLog.entryLog();
        if (mPowerHandler != null) {
            sendHvacPowerPressStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED);
            sendHvacPowerPressStatus(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        } else {
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "mPowerHandler is NULL ");
            mLogUtility.debug(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPowerHandler");
        }
        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "updateClimatePowerStatus");
        TraceLog.exitLog();
    }

    /**
     * @param pressedState : Pressed state HvacServiceInterfaceConstants.PressStatus
     * @breif This method is used to send power request to hvac.
     */
    private void sendHvacPowerPressStatus(int pressedState) {
        mPowerHandler.post(() -> {
            try {
                Thread.sleep(ClimatePopUpConstant.POWER_PRESSED_DELAY);
            } catch (InterruptedException exception) {
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, exception);
            }
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "sendHvacPowerPressStatus: " + pressedState);
            HvacServiceManager.getInstance().setHvacPowerPressStatus(
                HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                pressedState);
        });
    }

    /**
     * @breif Method to set climate power to ON
     */
    private void updateClimateBlowerStatus(Intent data) {
        TraceLog.entryLog();
        int status = data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.INVALID_DATA_VALUE);
        if (status != ClimatePopUpConstant.INVALID_DATA_VALUE) {
            HvacServiceManager.getInstance().setBlowerPressStatus(HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_BLOWER_SELECT, HvacServiceInterfaceConstants
                    .BlowerButtonType.SELECT,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, status);
            mHandler.postDelayed(() -> {
                HvacServiceManager.getInstance().setBlowerPressStatus(HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_BLOWER_SELECT, HvacServiceInterfaceConstants
                        .BlowerButtonType.SELECT,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, status);
            }, NOT_PRESSED_DELAY);
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateClimateBlowerPressStatus");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set climate Auto
     */
    private void updateClimateAutoStatus() {
        TraceLog.entryLog();
        HvacServiceManager.getInstance().setAutoTempContPressStatus(HvacServiceInterfaceConstants
                .FeatureKind.FRONT_AUTO_TEMPERATURE,
            HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance().setAutoTempContPressStatus(HvacServiceInterfaceConstants
                    .FeatureKind.FRONT_AUTO_TEMPERATURE,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }, NOT_PRESSED_DELAY);
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateClimateAutoPressStatus");
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set climate Auto
     */
    private void updateMaxDefrostStatus() {
        TraceLog.entryLog();
        HvacServiceManager.getInstance().setDefrostPressStatus(HvacServiceInterfaceConstants
                .FeatureKind.MAX_DEFROST,
            HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance().setDefrostPressStatus(HvacServiceInterfaceConstants
                    .FeatureKind.MAX_DEFROST,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }, NOT_PRESSED_DELAY);
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateClimateMaxDefrostPressStatus");
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set climate power to ON
     */
    private void updateClimateBlowerModeStatus(Intent data) {
        TraceLog.entryLog();
        int status = data.getIntExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.INVALID_DATA_VALUE);
        int actualStatus = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD;
        if (status == ClimatePopUpConstant.INVALID_DATA_VALUE) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateClimateBlowerModePressStatus invalid");
            return;
        }

        if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
            .FeatureKind.TRI_MODE)) {
            switch (status) {
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_WINDSHILD:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD;
                    break;
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_FACE:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL;
                    break;
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_FEET:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR;
                    break;
                default:
                    TraceLog.log(ClimatePopUpConstant.TAG, "status : " + status);
            }
            HvacServiceManager.getInstance().setTriModePressStatus(actualStatus,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
            int finalActualStatus = actualStatus;
            mHandler.postDelayed(() -> {
                HvacServiceManager.getInstance().setTriModePressStatus(finalActualStatus,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }, NOT_PRESSED_DELAY);
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "updateClimateBlowerTriModePressStatus" + actualStatus);

        } else if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
            .FeatureKind.AIR_FLOW_MODE)) {
            switch (status) {
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_WINDSHILD:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD;
                    break;
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_FACE:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL;
                    break;
                case ClimatePopUpConstant.BlowerModeRequestCode.MODE_FEET:
                    actualStatus = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR;
                    break;
                default:
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Unknown type");
            }
            HvacServiceManager.getInstance().setAirflowModePressStatus(actualStatus,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
            int finalActualStatus1 = actualStatus;
            mHandler.postDelayed(() -> {
                HvacServiceManager.getInstance().setAirflowModePressStatus(finalActualStatus1,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }, NOT_PRESSED_DELAY);
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "updateClimateBlowerAirModePressStatus" + actualStatus);
        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateClimateBlowerModeStatus invalid featureId");
        }
        TraceLog.exitLog();
    }

    /**
     * @param data : Intent data.
     * @breif Method to handle panel airflow selection.
     */
    private void handleAirFlowPanel(Intent data) {
        TraceLog.entryLog();
        HvacServiceManager.getInstance()
            .setAirflowModePressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance()
                .setAirflowModePressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            dismissPopup(data);
        }, NOT_PRESSED_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @param data : Intent data.
     * @breif Method to handle the BiLvl mode selection.
     */
    private void handleAirFlowBiLvl(Intent data) {
        TraceLog.entryLog();
        HvacServiceManager.getInstance()
            .setAirflowModePressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance()
                .setAirflowModePressStatus(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            dismissPopup(data);
        }, NOT_PRESSED_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @param data : Intent data.
     * @breif Method to handle the rear comfort selection.
     */
    private void handleRearComfortPopup(Intent data) {
        TraceLog.entryLog();
        HvacServiceManager.getInstance()
            .setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance()
                .setHvacPowerPressStatus(HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            dismissPopup(data);
        }, NOT_PRESSED_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @param data : Intent data.
     * @breif Method to handle the rear lock selection.
     */
    private void handleRearLockStatus(Intent data) {
        TraceLog.entryLog();
        HvacServiceManager.getInstance()
            .setRearLockStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mHandler.postDelayed(() -> {
            HvacServiceManager.getInstance()
                .setRearLockStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            dismissPopup(data);
        }, NOT_PRESSED_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @param intent : Intent data.
     * @breif Method to handle to dismiss the popup.
     */
    private void dismissPopup(Intent intent) {
        int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
        try {
            boolean ret = PopupManager.getInstance().cancel(receiptNumber, true);
            if (ret == false && receiptNumber == VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                PopupControlManager.getInstance().cancelActivePopup();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
        }
    }
}
