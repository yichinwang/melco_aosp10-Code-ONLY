/**
 * @file ControlInterfaceUtil.java
 * @brief ControlInterfaceUtil class to provide common method details ot the required class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @breif Class to provide the common method required to handle the validation and data changed.
 */
class ControlInterfaceUtil implements IUtil {

    /**
     * Instance of class.
     */
    private static IUtil sUtil;

    /**
     * @breif Default constructor.
     */
    private ControlInterfaceUtil() {

    }

    /**
     * @breif Method to get the current class reference.
     * @return Class reference.
     */
    public static synchronized IUtil getInstance() {
        if (sUtil == null) {
            sUtil = new ControlInterfaceUtil();
        }
        return sUtil;
    }

    /**
     * @breif Method to get the next level for the level 3 and level 1.
     *        Level three case we need to show Off-High-Mid-Low
     *        for level one case Off-On
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    @Override
    public int getNextMode(int currentMode, int maxLevel) {
        TraceLog.entryLog();
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = maxLevel;
        } else {
            nextMode = currentMode - ComfortSeatInterfaceConstants
                .HeatedSeatStatus.LEVEL_ONE;
        }
        TraceLog.exitLog();
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    @Override
    public int getLevelTwoNextMode(int currentMode) {
        TraceLog.entryLog();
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
        TraceLog.exitLog();
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    @Override
    public int getLevelOneNextMode(int currentMode) {
        TraceLog.entryLog();
        int nextMode;
        if (currentMode <= ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF) {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.LEVEL_THREE;
        } else {
            nextMode = ComfortSeatInterfaceConstants.HeatedSeatStatus.OFF;
        }
        TraceLog.exitLog();
        return nextMode;
    }

    /**
     * @breif Method to provide the value details according to different working condition.
     * @param isAvailable Feature is available or not.
     * @param isEnable Feature is enable or not.
     * @param status Current feature status.
     * @return Evaluated status value.
     */
    @Override
    public int reEvaluateStatus(boolean isAvailable, boolean isEnable, int status) {
        TraceLog.entryLog();
        int currentStatus;
        TraceLog.log(Log.INFO, "reEvaluateStatus", "isAvailable:" + isAvailable
                + " isEnable " + isEnable + " status" + status);
        if (isAvailable) {
            if (isEnable) {
                currentStatus = status;

            } else {
                currentStatus = ControlInterfaceConstant.CurrentState.INACTIVE;
            }

        } else {
            currentStatus = ControlInterfaceConstant.CurrentState.HIDDEN;
        }
        TraceLog.exitLog();
        return currentStatus;
    }

    /**
     * @breif Method to prepare the message body with the given input.
     * @param controlItemId Control item id.
     * @param controlLevel Control max level.
     * @param currentStatus Current status.
     * @param seatPosition Driver seat position.
     */
    @Override
    public Message createMessageBody(int controlItemId, int controlLevel,
                                     int currentStatus, int seatPosition) {
        TraceLog.entryLog();
        Bundle data = new Bundle();
        data.putInt(Constant.CONTROL_ITEM, controlItemId);
        data.putInt(Constant.CONTROL_LEVEL, controlLevel);
        data.putInt(Constant.CONTROL_STATUS, currentStatus);
        data.putInt(Constant.SEAT_POSITION, seatPosition);
        Message message = new Message();
        message.setData(data);
        TraceLog.exitLog();
        return message;
    }

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    @Override
    public boolean controlAvailability() {
        TraceLog.entryLog();
        boolean isAvailable = false;
        for (VehicleControlOption details : VehicleControlServiceManager.getInstance()
            .getControlFunctions()) {
            if (details.getOptionType() == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                isAvailable = details.isAvailable();
            } else if (details.getOptionType() == VsmServiceInterfaceConstants
                    .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
                isAvailable = details.isAvailable();
            } else {
                TraceLog.log(Log.INFO, "controlAvailability", "isAvailable" + isAvailable);
            }
        }
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    @Override
    public boolean controlWorkingStatus() {
        TraceLog.entryLog();
        int workingCondition = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        for (VehicleControlOption details : VehicleControlServiceManager.getInstance()
            .getControlFunctions()) {
            if (details.getOptionType() == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                workingCondition = details.getWorkingConditionStatus();
                break;
            } else if (details.getOptionType() == VsmServiceInterfaceConstants
                    .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {

                workingCondition = details.getWorkingConditionStatus();

            } else {
                TraceLog.log(Log.INFO, "controlWorkingStatus",
                        "getWorkingConditionStatus" + details.getWorkingConditionStatus());
            }

        }
        boolean isWorking;
        isWorking = workingCondition != VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
        TraceLog.exitLog();
        return isWorking;
    }


    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    @Override
    public boolean checkHeatedSeatEnableStatus(int zone) {
        TraceLog.entryLog();
        boolean isEnable;
        isEnable = ComfortSeatServiceManager.getInstance().getHeatedSeatWorkingCondition()
            && ComfortSeatServiceManager.getInstance().getHeatedSeatErrorStatus(zone)
            == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        TraceLog.exitLog();
        return isEnable;
    }

    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    @Override
    public boolean checkVentedSeatEnableStatus(int zone) {
        TraceLog.entryLog();
        boolean isEnable;
        isEnable = ComfortSeatServiceManager.getInstance().getVentedSeatWorkingCondition()
            && ComfortSeatServiceManager.getInstance().getVentedSeatErrorStatus(zone)
            == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        TraceLog.exitLog();
        return isEnable;
    }

    /**
     * @brief Method to  check the feature is enable or not.
     * @return True or false.
     */
    @Override
    public boolean checkStaringEnableStatus() {
        boolean isEnable;
        isEnable = ComfortSeatServiceManager.getInstance().getHeatedSteeringWorkingCondition()
            && ComfortSeatServiceManager.getInstance().getHeatedSteeringErrorStatus()
            == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        return isEnable;
    }

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    @Override
    public boolean checkComfortAvailability(int featureId) {
        TraceLog.entryLog();
        boolean isAvailable = false;
        for (ComfortFeature details : ComfortSeatServiceManager.getInstance()
            .getComfortFeatureAvailability()) {
            if (details.getFeatureKind() == featureId) {
                isAvailable = details.getAvailabilityStatus();
                break;
            }
        }
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     */
    @Override
    public boolean isValidSeatImageStatus(int status, int maxLevel) {
        boolean statusData;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            statusData = true;
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                statusData = false;
            } else {
                statusData = true;
            }
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO
                || status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                statusData = false;
            } else {
                statusData = true;
            }
        } else {
            statusData = false;
        }
        return statusData;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     */
    @Override
    public boolean isValidSteeringImageStatus(int status, int maxLevel) {
        boolean statusData;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
            || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            statusData = true;
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                statusData = false;
            } else {
                statusData = true;
            }
        } else {
            statusData = false;
        }
        return statusData;
    }
}
