/**
 * @file ComfortShortcutEventHandler.java
 * @brief Class for handling click events from Comfort Shortcut view
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpEventHandler;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for handling shortcut click events.
 */

public class ComfortShortcutEventHandler {

    /**
     * Instance of the class.
     */
    private static ComfortShortcutEventHandler sComfortShortcutEventHandler;

    /**
     * Instance of the ComfortSeatServiceManager.
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Instance of the ClimatePopupUtil.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Default constructor.
     */
    private ComfortShortcutEventHandler() {
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
    }

    /**
     * @brief Default constructor
     * @return Class instance.
     */
    public static ComfortShortcutEventHandler getInstance() {
        synchronized (ClimatePopUpEventHandler.class) {
            if (sComfortShortcutEventHandler == null) {
                sComfortShortcutEventHandler = new ComfortShortcutEventHandler();
            }
            return sComfortShortcutEventHandler;
        }
    }

    /**
     * @brief Method to handle comfort click.
     * @param shortcutFeatureId The Comfort shortcut feature Id
     */
    public void handleComfortShortCutClick(int shortcutFeatureId) {
        entryLog();
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "handleComfortShortCutClick" + shortcutFeatureId);
        switch (shortcutFeatureId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                sendDrvHeatedSeatRequest();
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                sendDrvVentedSeatRequest();
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                sendPsgHeatedSeatRequest();
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                sendPsgVentedSeatRequest();
                break;

            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                sendHeatedWheelRequest();
                break;

            default:
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " Comfort Shortcut Invalid Comfort Seat ");
                break;

        }
        exitLog();

    }

    /**
     * @breif Method to send the driver heated seat request.
     */
    private void sendDrvHeatedSeatRequest() {
        entryLog();
        int seatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
        int maxLevel = mComfortSeatServiceManager
            .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        int seatErrorId = mClimatePopupUtil.getDriverHeatedSeatErrorConstant();
        int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER,
            seatId, seatErrorId);
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "sendDrvHeatedSeatRequest" + seatId + "Maxlevel" + maxLevel);
        if ((ScreenConfig.getInstance().isBevVehicle()
            && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendDrvHeatedSeatRequest");
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendDrvHeatedSeatRequest isGChreokeeVehicle"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if (mUtil.isPNetArchitecture()) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendDrvHeatedSeatRequest PNET");
        } else {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId, status, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "sendDrvHeatedSeatRequest" + status);
        }
        exitLog();
    }

    /**
     * @breif Method to send the passenger heated seat request.
     */
    private void sendPsgHeatedSeatRequest() {
        entryLog();
        int maxLevel = mComfortSeatServiceManager
            .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        int seatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
        int seatErrorId = mClimatePopupUtil.getPassengerHeatedSeatErrorConstant();
        int status = getNextHeatedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS,
            seatId, seatErrorId);
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "sendPsgHeatedSeatRequest" + seatId + "Maxlevel" + maxLevel);
        if (ScreenConfig.getInstance().isBevVehicle()
            && maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendPsgHeatedSeatRequest");
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendPsgHeatedSeatRequest isGChreokeeVehicle"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if (mUtil.isPNetArchitecture()) {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendPsgHeatedSeatRequest PNET");
        } else {
            mComfortSeatServiceManager.setHeatedSeatStatus(seatId, status, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "sendPsgHeatedSeatRequest Psg heat data send"
                + status);
        }
        exitLog();
    }

    /**
     * @breif Method to send the drv vented seat request.
     */
    private void sendDrvVentedSeatRequest() {
        entryLog();
        int seatId = mClimatePopupUtil.getDrvVentedSeatConstant();
        int errorSeatId = mClimatePopupUtil.getDriverVentedSeatErrorConstant();
        int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER,
            seatId, errorSeatId);
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "sendDrvVentedSeatRequest" + seatId + "Status" + status);
        if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "sendDrvVentedSeatRequest isGChreokeeVehicle"
                            + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if (mUtil.isPNetArchitecture()) {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendDrvVentedSeatRequest PNET"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId, status, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "sendDrvVentedSeatRequest send status " + status);
        }
        exitLog();
    }

    /**
     * @breif Method to send the passenger vented seat request.
     */
    private void sendPsgVentedSeatRequest() {
        entryLog();
        int seatId = mClimatePopupUtil.getPsgVentedSeatConstant();
        int seatErrorId = mClimatePopupUtil.getPassengerVentedSeatErrorConstant();
        int status = getNextVentedLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS,
            seatId, seatErrorId);
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "sendPsgVentedSeatRequest" + seatId + "Status" + status);
        if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "sendPsgVentedSeatRequest isGChreokeeVehicle"
                            + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if (mUtil.isPNetArchitecture()) {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId,
                HvacServiceInterfaceConstants.PressStatus.PRESSED, false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendPsgVentedSeatRequest PNET"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else {
            mComfortSeatServiceManager.setVentedSeatStatus(seatId, status, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "sendPsgVentedSeatRequest Psg vent data send" + status);
        }
        exitLog();
    }

    /**
     * @breif Method to send the heated wheel request.
     */
    private void sendHeatedWheelRequest() {
        entryLog();
        if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mComfortSeatServiceManager
                .setHeatedSteeringStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED,
                    false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendHeatedWheelRequest isGChreokeeVehicle"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if (mUtil.isPNetArchitecture()) {
            mComfortSeatServiceManager
                .setHeatedSteeringStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED,
                    false);
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "sendHeatedWheelRequest PNET"
                    + HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else {
            int status = getNextHeatedWheelLevel();
            mComfortSeatServiceManager.setHeatedSteeringStatus(status, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Drv heat wheel data send"
                + status);
        }
        exitLog();
    }


    /**
     * @breif Method to get the next new level of vented seat.
     * @param seatSide For which side level is required.
     * @return New level.
     */
    private int getNextVentedLevel(int seatSide, int seatId, int errorSeatId) {
        entryLog();
        int changedLevel = ComfortSeatServiceConstants.INVALID_INT_VALUE;
        int maxLevel = mComfortSeatServiceManager.getVentedSeatLevel(seatSide);
        int currentStatus = mComfortSeatServiceManager.getVentedSeatStatus(seatId);
        int errorStatus = mComfortSeatServiceManager.getVentedSeatErrorStatus(errorSeatId);
        boolean workingCondition = mComfortSeatServiceManager.getVentedSeatWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                changedLevel = getLevelTwoNextMode(currentStatus);
            } else {
                changedLevel = getLevelOneNextMode(currentStatus);
            }
        } else {
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "updateDrvHeatedSeat" + workingCondition
                + " error: " + errorStatus);
        }
        exitLog();
        return changedLevel;
    }

    /**
     * @breif Method to get the next new level of heated seat.
     * @param seatId For which Zone level is required.
     * @param seatSide For which side level is required.
     * @return New level.
     */
    private int getNextHeatedLevel(int seatSide, int seatId, int seatErrorId) {
        entryLog();
        int changedLevel = ComfortSeatServiceConstants.INVALID_INT_VALUE;
        int maxLevel = mComfortSeatServiceManager.getHeatedSeatLevel(seatSide);
        int errorStatus = mComfortSeatServiceManager.getHeatedSeatErrorStatus(seatErrorId);
        int currentStatus = mComfortSeatServiceManager.getHeatedSeatStatus(seatId);
        boolean workingCondition = mComfortSeatServiceManager.getHeatedSeatWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                changedLevel = getLevelTwoNextMode(currentStatus);
            } else {
                changedLevel = getLevelOneNextMode(currentStatus);
            }
        } else {
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "updateDrvHeatedSeat " + workingCondition
                + " error: " + errorStatus);
        }
        exitLog();
        return changedLevel;
    }

    /**
     * @breif Method to get the next new level of heated wheel seat.
     * @return New level.
     */
    private int getNextHeatedWheelLevel() {
        entryLog();
        int changedLevel = ComfortSeatServiceConstants.INVALID_INT_VALUE;
        int maxLevel = mComfortSeatServiceManager.getHeatedSteeringWheelLevel();
        int currentStatus = mComfortSeatServiceManager.getHeatedSteeringStatus();
        int errorStatus = mComfortSeatServiceManager.getHeatedSteeringErrorStatus();
        boolean workingCondition = mComfortSeatServiceManager.getHeatedSteeringWorkingCondition();
        if (workingCondition == true && errorStatus == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
                || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                changedLevel = getNextMode(currentStatus, maxLevel);
            } else {
                changedLevel = getLevelTwoNextMode(currentStatus);
            }
        } else {
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "updateDrvHeatedSeat" + workingCondition
                + " error: " + errorStatus);
        }
        exitLog();
        return changedLevel;
    }

    /**
     * @breif Method to get the next level for the level 3 and level 1.
     *        Level three case we need to show Off-High-Mid-Low
     *        for level one case Off-On
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getNextMode(int currentMode, int maxLevel) {
        entryLog();
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = maxLevel;
        } else {
            nextMode = currentMode - ComfortSeatInterfaceConstants
                .HeatedSeatStatus.LEVEL_ONE;
        }
        exitLog();
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelTwoNextMode(int currentMode) {
        entryLog();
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
        exitLog();
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelOneNextMode(int currentMode) {
        entryLog();
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.LEVEL_THREE;
        } else {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF;
        }
        exitLog();
        return nextMode;
    }

}
