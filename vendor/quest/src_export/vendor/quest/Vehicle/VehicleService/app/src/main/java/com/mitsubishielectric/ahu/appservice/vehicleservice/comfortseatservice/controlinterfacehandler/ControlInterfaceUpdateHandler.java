/**
 * @file ControlInterfaceUpdateHandler.java
 * @brief ControlInterfaceUpdateHandler class to provide the api detail to update the current details
 *     of the given item, it collect the details from the ComfortSeatServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 * @see com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;

/**
 * @breif Class to provide handle the data update according to the current user action related to
 *     any item changed.{@Note Before updating any change to given by user action, Checking the
 *     working condition related to request item as well as the error status related to that item.
 *     if both are ok, then only updating the data changed.}
 */
class ControlInterfaceUpdateHandler implements IControlInterfaceUpdateHandler {

    /**
     * Constant for seats button press delay
     */
    private static final int SEATS_PRESS_DELAY = 50;

    /**
     * Instance for class reference
     */
    private static IControlInterfaceUpdateHandler sIControlUpdateHandler;

    /**
     * Instance of the manager class.
     */
    private ComfortSeatServiceManager mComfortManager;

    /**
     * Instance of the manager class.
     */
    private VehicleControlServiceManager mVehicleControlManager;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the Util.
     */
    private Util mUtil;

    /**
     * Instance of the ClimatePopupUtil.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * Variable to store seats button pressed.
     */
    private String mBtnPressItem;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Runnable to set Not Press status.
     */
    private final Runnable mButtonPressRunnable = new Runnable() {
        int mSeatId;

        @Override
        public void run() {

            switch (mBtnPressItem) {
                case "DVS":
                    mSeatId = mClimatePopupUtil.getDrvVentedSeatConstant();
                    mComfortManager.setVentedSeatStatus(mSeatId,
                            ControlInterfaceConstant.ControlState.RELEASED, false);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "DVS updateDrvVentedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_DRIVER_VENT_RUNNABLE, mSeatId);
                    break;
                case "DHS":
                    mSeatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
                    mComfortManager.setHeatedSeatStatus(mSeatId,
                            ControlInterfaceConstant.ControlState.RELEASED, false);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "DHS updateDrvHeatedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_DRIVER_HEAT_RUNNABLE, mSeatId);
                    break;
                case "HSW":
                    mComfortManager.setHeatedSteeringStatus(
                        ControlInterfaceConstant.ControlState.RELEASED, false);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "HSW updateHeatedSTeeringWheel Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_HEATED_WHEEL_RUNNABLE);
                    break;
                case "PVS":
                    mSeatId = mClimatePopupUtil.getPsgVentedSeatConstant();
                    mComfortManager.setVentedSeatStatus(mSeatId,
                            ControlInterfaceConstant.ControlState.RELEASED, false);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "PVS updatePsgVentedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_PASSENGER_VENT_RUNNABLE, mSeatId);
                    break;
                case "PHS":
                    mSeatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
                    mComfortManager.setHeatedSeatStatus(mSeatId,
                            ControlInterfaceConstant.ControlState.RELEASED, false);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "PHS updatePsgHeatedSeat Pnet");
                    mLogUtility.info(ClimatePopUpConstant.LOG_SET_PASSENGER_HEAT_RUNNABLE, mSeatId);
                    break;
                default:
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Invalid item");
                    break;
            }
        }
    };

    /**
     * @breif Default constructor.
     */
    private ControlInterfaceUpdateHandler() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
        mUtil = new Util();
        mVehicleControlManager = VehicleControlServiceManager.getInstance();
        mComfortManager = ComfortSeatServiceManager.getInstance();
        mHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * @return Current instance.
     * @breif Method to provide the current instance of the class.
     */
    public static synchronized IControlInterfaceUpdateHandler getInstance() {
        if (sIControlUpdateHandler == null) {
            sIControlUpdateHandler = new ControlInterfaceUpdateHandler();
        }
        return sIControlUpdateHandler;
    }

    /**
     * @param controlItemId Current control item id.
     * @param pressStatus   Current button press status.
     * @breif Method to update the control state changed details to Comfort manager class.
     */
    @Override
    public void updateControlItemStatus(int controlItemId, int pressStatus) {
        switch (controlItemId) {
            case ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT:
                handleDriverHeatedSeatUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT:
                handleDriverVentedSeatUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT:
                handlePassengerHeatedSeatUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT:
                handlePassengerVentedSeatUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER:
                handleEcMirrorUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL:
                handleHeatedSteeringWheelUpdate();
                break;
            case ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE:
                TraceLog.log(Log.INFO, "BED_LOWERING_MODE", "updateControlItemStatus");

                handleBedLoweringModeUpdate();
                break;
            default:
                TraceLog.log(Log.DEBUG, Constant.TAG,
                    Constant.DEFAULT_CASE + controlItemId);
        }
    }

    /**
     * @breif Method to update the driver heated seat status.
     *     Before updating check the driver position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handleDriverHeatedSeatUpdate() {
        try {

            /*
             *Checking the working condition*/
            boolean workingStatus = mComfortManager.getHeatedSeatWorkingCondition();
            if (!workingStatus) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT);
            }

            /*
             *Checking the error status*/
            int errorSeatId = mClimatePopupUtil.getDriverHeatedSeatErrorConstant();
            int errorStatus = mComfortManager.getHeatedSeatErrorStatus(errorSeatId);
            if (errorStatus != ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                throw new ControlInterfaceError(Constant.ERROR_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT);
            }

            /*
             * Updating the details*/
            int maxLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
            int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER, seatId);

            if ((ScreenConfig.getInstance().isBevVehicle()
                && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)
                || mUtil.isPNetArchitecture()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.RELEASED, false);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.DRV_SEND_MSG);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_HEAT,
                    Constant.DRV_SEND_MSG + status);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
            } else if (mUtil.isPNetArchitecture()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
            } else {
                mComfortManager.setHeatedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.DRV_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_HEAT,
                    Constant.DRV_SEND_MSG + status);
            }
        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG,
                Constant.DRV_HEATED_ERROR_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_HEAT,
                Constant.DRV_HEATED_ERROR_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the driver vented seat status.
     *     Before updating check the driver position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handleDriverVentedSeatUpdate() {
        try {

            /*
             *Checking the working condition*/
            boolean workingStatus = mComfortManager.getVentedSeatWorkingCondition();
            if (!workingStatus) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT);
            }

            /*
             *Checking the error status*/
            int errorSeatId = mClimatePopupUtil.getDriverVentedSeatErrorConstant();
            int errorStatus = mComfortManager.getVentedSeatErrorStatus(errorSeatId);
            if (errorStatus != ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                throw new ControlInterfaceError(Constant.ERROR_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT);
            }

            /*
             * Updating the details*/
            int seatId = mClimatePopupUtil.getDrvVentedSeatConstant();
            int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER, seatId);

            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mComfortManager.setVentedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.DRV_VENTED_SEND_MSG);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_VENT,
                    Constant.DRV_VENTED_SEND_MSG);
            } else if (mUtil.isPNetArchitecture()) {
                mComfortManager.setVentedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.DRV_VENTED_SEND_MSG + status);
                mLogUtility.info(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_VENT,
                    Constant.DRV_VENTED_SEND_MSG);
            } else {
                mComfortManager.setVentedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.DRV_VENTED_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_VENT,
                    Constant.DRV_VENTED_SEND_MSG + status);
            }
        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.DRV_VENTED_ERROR_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_DRV_VENT,
                Constant.DRV_VENTED_ERROR_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the passenger heated seat status.
     *     Before updating check the passenger position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handlePassengerHeatedSeatUpdate() {
        try {

            /*
             *Checking the working condition*/
            boolean workingStatus = mComfortManager.getHeatedSeatWorkingCondition();
            if (!workingStatus) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT);
            }

            /*
             *Checking the error status*/
            int errorSeatId = mClimatePopupUtil.getPassengerHeatedSeatErrorConstant();
            int errorStatus = mComfortManager.getHeatedSeatErrorStatus(errorSeatId);
            if (errorStatus != ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                throw new ControlInterfaceError(Constant.ERROR_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT);
            }

            /*
             * Updating the details*/
            int maxLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
            int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS, seatId);

            if ((ScreenConfig.getInstance().isBevVehicle()
                && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)
                || mUtil.isPNetArchitecture()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.RELEASED, false);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.PSG_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_HEAT,
                    Constant.PSG_SEND_MSG + status);
            } else if (mUtil.isPNetArchitecture()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mComfortManager.setHeatedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
            } else {
                mComfortManager.setHeatedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_HEAT,
                    Constant.PSG_SEND_MSG + status);
            }
        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_HEATED_ERROR_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_HEAT,
                Constant.PSG_SEND_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the passenger vented seat status.
     *     Before updating check the passenger position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handlePassengerVentedSeatUpdate() {
        try {

            /*
             *Checking the working condition*/
            boolean workingStatus = mComfortManager.getVentedSeatWorkingCondition();
            if (!workingStatus) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT);
            }

            /*
             *Checking the error status*/
            int errorSeatId = mClimatePopupUtil.getPassengerVentedSeatErrorConstant();
            int errorStatus = mComfortManager.getVentedSeatErrorStatus(errorSeatId);
            if (errorStatus != ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                throw new ControlInterfaceError(Constant.ERROR_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT);
            }

            /*
             * Updating the details*/
            int seatId = mClimatePopupUtil.getPsgVentedSeatConstant();
            int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS, seatId);

            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mComfortManager.setVentedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_VENTED_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_VENT,
                    Constant.PSG_VENTED_SEND_MSG + status);
            } else if (mUtil.isPNetArchitecture()) {
                mComfortManager.setVentedSeatStatus(seatId,
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.PSG_VENTED_SEND_MSG + status);
                mLogUtility.info(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_VENT,
                    Constant.PSG_VENTED_SEND_MSG + status);
            } else {
                mComfortManager.setVentedSeatStatus(seatId, status, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_VENTED_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_VENT,
                    Constant.PSG_VENTED_SEND_MSG + status);
            }
        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_VENTED_ERROR_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_PSG_VENT,
                Constant.PSG_VENTED_SEND_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the passenger vented seat status.
     *     Before updating check the passenger position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handleEcMirrorUpdate() {
        try {
            /*
             *Checking the working condition*/
            boolean isAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
            if (!isAvailable) {
                throw new ControlInterfaceError(Constant.DEFAULT_CASE
                    + ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER);
            }

            /*
             *Checking the working condition*/
            boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
            if (!isWorking) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER);
            }

            int oldStatus = mVehicleControlManager.getEcMirrorStatus();
            int currentStatus;
            if (oldStatus == VehicleControlServiceInterfaceConstants.EcMirrorStatus.OFF) {
                currentStatus = VehicleControlServiceInterfaceConstants.EcMirrorStatus.LEVEL1;
            } else {
                currentStatus = VehicleControlServiceInterfaceConstants.EcMirrorStatus.OFF;
            }

            /*
             * Updating the mirror status.*/
            mVehicleControlManager.setEcMirrorStatus(currentStatus, true);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_EC_MIRROR,
                Constant.EC_MIRROR_SEND_MSG + currentStatus);

        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.PSG_VENTED_ERROR_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_EC_MIRROR,
                Constant.EC_MIRROR_SEND_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the Bed Lowering Mode status.
     *     Before updating check the passenger position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handleBedLoweringModeUpdate() {
        try {
            /*
             *Checking the availability condition*/
            boolean isAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
            if (!isAvailable) {
                throw new ControlInterfaceError(Constant.DEFAULT_CASE
                    + ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE);
            }

            /*
             *Checking the working condition*/
            boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
            if (!isWorking) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE);
            }

            int oldStatus = mVehicleControlManager.getBedLoweringModeStatus();
            int currentStatus;
            if (oldStatus == VehicleControlServiceInterfaceConstants.BedLoweringModeStatus.OFF) {
                currentStatus = VehicleControlServiceInterfaceConstants.BedLoweringModeStatus.ON;
            } else {
                currentStatus = VehicleControlServiceInterfaceConstants.BedLoweringModeStatus.OFF;
            }

            /*
             * Updating the Bed Lowering Mode status.*/
            mVehicleControlManager.setBedLoweringModeStatus(currentStatus);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CONTROL_BED_LOWERING_MODE,
                Constant.BED_LOWERING_MODE_SEND_MSG + currentStatus);

        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.BED_LOWERING_MODE_SEND_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CONTROL_BED_LOWERING_MODE,
                Constant.BED_LOWERING_MODE_SEND_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to update the passenger vented seat status.
     *     Before updating check the passenger position, it is left or write
     *     and provide the seat and status details to manager class.
     */
    private void handleHeatedSteeringWheelUpdate() {
        try {

            /*
             *Checking the working condition*/
            boolean workingStatus = mComfortManager.getHeatedSeatWorkingCondition();
            if (!workingStatus) {
                throw new ControlInterfaceError(Constant.FAILED_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL);
            }

            /*
             *Checking the error status*/
            int errorStatus = mComfortManager.getHeatedSteeringErrorStatus();
            if (errorStatus != ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
                throw new ControlInterfaceError(Constant.ERROR_WORKING_STATUS
                    + ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL);
            }

            /*
             * Updating the details*/
            if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mComfortManager.setHeatedSteeringStatus(
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                TraceLog.log(Log.DEBUG, Constant.TAG, Constant.HEATED_STEERING_SEND_MSG);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_STEERING,
                    Constant.HEATED_STEERING_SEND_MSG);
            } else if (mUtil.isPNetArchitecture()) {
                mComfortManager.setHeatedSteeringStatus(
                    ControlInterfaceConstant.ControlState.PRESSED, false);
                mLogUtility.info(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_STEERING,
                    Constant.HEATED_STEERING_SEND_MSG);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.HEATED_STEERING_SEND_MSG);
            } else {
                int status = getNextHeatedWheelLevel();
                mComfortManager.setHeatedSteeringStatus(status, false);
                TraceLog.log(Log.WARN, Constant.TAG, Constant.HEATED_STEERING_SEND_MSG + status);
                mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_STEERING,
                    Constant.HEATED_STEERING_SEND_MSG + status);
            }
        } catch (ControlInterfaceError e) {
            TraceLog.log(Log.DEBUG, Constant.TAG, Constant.HEATED_STEERING_SEND_MSG + e.getMessage());
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_CONTROL_STEERING,
                Constant.HEATED_STEERING_SEND_MSG + e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @param seatSide For which side level is required.
     * @return New level.
     * @breif Method to get the next new level of vented seat.
     */
    private int getNextVentedLevel(int seatSide, int seatId) {
        int changedLevel;
        int maxLevel = mComfortManager.getVentedSeatLevel(seatSide);
        int currentStatus = mComfortManager.getVentedSeatStatus(seatId);
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            changedLevel = ControlInterfaceUtil.getInstance().getNextMode(currentStatus, maxLevel);
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            changedLevel = ControlInterfaceUtil.getInstance().getLevelTwoNextMode(currentStatus);
        } else {
            changedLevel = ControlInterfaceUtil.getInstance().getLevelOneNextMode(currentStatus);
        }
        return changedLevel;
    }

    /**
     * @param seatId   For which Zone level is required.
     * @param seatSide For which side level is required.
     * @return New level.
     * @breif Method to get the next new level of heated seat.
     */
    private int getNextHeatedLevel(int seatSide, int seatId) {
        int changedLevel;
        int maxLevel = mComfortManager.getHeatedSeatLevel(seatSide);
        int currentStatus = mComfortManager.getHeatedSeatStatus(seatId);
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            changedLevel = ControlInterfaceUtil.getInstance().getNextMode(currentStatus, maxLevel);
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            changedLevel = ControlInterfaceUtil.getInstance().getLevelTwoNextMode(currentStatus);
        } else {
            changedLevel = ControlInterfaceUtil.getInstance().getLevelOneNextMode(currentStatus);
        }
        return changedLevel;
    }

    /**
     * @return New level.
     * @breif Method to get the next new level of heated wheel seat.
     */
    private int getNextHeatedWheelLevel() {
        int changedLevel;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        int currentStatus = ComfortSeatServiceManager.getInstance().getHeatedSteeringStatus();
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
            || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            changedLevel = ControlInterfaceUtil.getInstance().getNextMode(currentStatus, maxLevel);
        } else {
            changedLevel = ControlInterfaceUtil.getInstance().getLevelTwoNextMode(currentStatus);
        }
        return changedLevel;
    }


}
