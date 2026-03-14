/**
 * @file ControlCurrentStatus.java
 * @brief ControlCurrentStatus class to provide the api detail to collect the current details
 *     of the given item, it collect the details from the ComfortSeatServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 * @see com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the details of the current required item id.
 *        {@Note Before collecting the current status, Checking the current error status
 *         related to the current item as well as teh working condition, if both are ok, then
 *         providing the current status or else sending the default status as OFF}.
 */
class ControlCurrentStatus implements IControlCurrentStatus {

    /**
     * Instance of the current class reference.
     */
    private static IControlCurrentStatus sControlCurrentStatus;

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
     * Instance of the ClimatePopupUtil.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * @breif Default constructor.
     */
    private ControlCurrentStatus() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehicleControlManager = VehicleControlServiceManager.getInstance();
        mComfortManager = ComfortSeatServiceManager.getInstance();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
    }

    /**
     * @breif Method to provide the class reference.
     * @return Current reference of class.
     */
    public static synchronized IControlCurrentStatus getInstance() {
        if (sControlCurrentStatus == null) {
            sControlCurrentStatus = new ControlCurrentStatus();
        }
        return sControlCurrentStatus;
    }

    /**
     * @breif Method to collect the current details of the given item.
     * @param controlId Current item which details is required.
     * @return Details related item id.
     */
    @Override
    public ControlItem getControlItemDetails(int controlId) {
        ControlItem mControlItem = null;
        TraceLog.log(Log.INFO, "getControlItemDetails", "controlId:" + controlId);

        switch (controlId) {
            case ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT:
                mControlItem = driverHeatedSeatStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT:
                mControlItem = driverVentedSeatStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT:
                mControlItem = passengerHeatedSeatStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT:
                mControlItem = passengerVentedSeatStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER:
                mControlItem = getEcMirrorStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL:
                mControlItem = heatedSteeringWheelStatus();
                break;
            case ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE:
                mControlItem = getBedLowering();
                break;
            default:
                TraceLog.log(Log.DEBUG, Constant.TAG,
                    Constant.DEFAULT_CASE + controlId);
                break;
        }
        return mControlItem;
    }

    /**
     * @breif Method to get the driver heated seat status.
     *        Before getting check the driver position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem driverHeatedSeatStatus() {
        int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT;
        int controlLevel = mComfortManager
            .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        int seatPosition = mComfortManager.getSeatDriverSide();
        int errorSeatId = mClimatePopupUtil.getDriverHeatedSeatErrorConstant();
        boolean isEnable = ControlInterfaceUtil.getInstance()
            .checkHeatedSeatEnableStatus(errorSeatId);
        int seatId = mClimatePopupUtil.getDrvHeatedSeatConstant();
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatId);
        int heatedStatus = mComfortManager.getHeatedSeatStatus(seatId);

        /*
         * Re-Evaluating the status.*/
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, heatedStatus);
        String msg = Constant.STATUS_DETAILS + Constant.STATUS_LEVEL + controlLevel
            + Constant.STATUS_POSITION + seatPosition + Constant.CURRENT_STATUS
            + currentStatus + Constant.CURRENT_WORKING_STATUS + isEnable
            + Constant.CURRENT_ERROR_STATUS + isEnable
            + Constant.CURRENT_CONTROL_ID + controlItemId;
        mLogUtility.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);
        TraceLog.log(Log.DEBUG, Constant.TAG,
            Constant.DRV_HEATED_ERROR_MSG + msg);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Method to get the driver vented seat status.
     *        Before getting check the driver position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem driverVentedSeatStatus() {
        int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT;
        int controlLevel = mComfortManager
            .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        int seatPosition = mComfortManager.getSeatDriverSide();
        int errorSeatId = mClimatePopupUtil.getDriverVentedSeatErrorConstant();
        boolean isEnable = ControlInterfaceUtil.getInstance()
            .checkVentedSeatEnableStatus(errorSeatId);
        int seatId = mClimatePopupUtil.getDrvVentedSeatConstant();
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatId);
        int ventedStatus = mComfortManager.getVentedSeatStatus(seatId);

        /*
         * Re-Evaluating the status.*/
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, ventedStatus);
        String msg = Constant.STATUS_DETAILS + Constant.STATUS_LEVEL + controlLevel
            + Constant.STATUS_POSITION + seatPosition + Constant.CURRENT_STATUS
            + currentStatus + Constant.CURRENT_WORKING_STATUS + isEnable
            + Constant.CURRENT_ERROR_STATUS + isEnable
            + Constant.CURRENT_CONTROL_ID + controlItemId;
        mLogUtility.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);
        TraceLog.log(Log.DEBUG, Constant.TAG,
            Constant.DRV_HEATED_ERROR_MSG + msg);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Method to get the passenger heated seat status.
     *        Before getting check the passenger position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem passengerHeatedSeatStatus() {
        int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT;
        int controlLevel = mComfortManager
            .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        int seatPosition = mComfortManager.getSeatDriverSide();
        int errorSeatId = mClimatePopupUtil.getPassengerHeatedSeatErrorConstant();
        boolean isEnable = ControlInterfaceUtil.getInstance()
            .checkHeatedSeatEnableStatus(errorSeatId);
        int seatId = mClimatePopupUtil.getPsgHeatedSeatConstant();
        int heatedStatus = mComfortManager.getHeatedSeatStatus(seatId);
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatId);
        /*
         * Re-Evaluating the status.*/
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, heatedStatus);
        String msg = Constant.STATUS_DETAILS + Constant.STATUS_LEVEL + controlLevel
            + Constant.STATUS_POSITION + seatPosition + Constant.CURRENT_STATUS
            + currentStatus + Constant.CURRENT_WORKING_STATUS + isEnable
            + Constant.CURRENT_ERROR_STATUS + isEnable
            + Constant.CURRENT_CONTROL_ID + controlItemId;
        mLogUtility.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);
        TraceLog.log(Log.DEBUG, Constant.TAG,
            Constant.DRV_HEATED_ERROR_MSG + msg);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Method to get the passenger vented seat status.
     *        Before getting check the passenger position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem passengerVentedSeatStatus() {
        int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT;
        int controlLevel = mComfortManager
            .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        int seatPosition = mComfortManager.getSeatDriverSide();
        int errorSeatId = mClimatePopupUtil.getPassengerVentedSeatErrorConstant();
        boolean isEnable = ControlInterfaceUtil.getInstance()
            .checkVentedSeatEnableStatus(errorSeatId);
        int seatId = mClimatePopupUtil.getPsgVentedSeatConstant();
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatId);
        int ventedStatus = mComfortManager.getVentedSeatStatus(seatId);

        /*
         * Re-Evaluating the status.*/
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, ventedStatus);
        String msg = Constant.STATUS_DETAILS + Constant.STATUS_LEVEL + controlLevel
            + Constant.STATUS_POSITION + seatPosition + Constant.CURRENT_STATUS
            + currentStatus + Constant.CURRENT_WORKING_STATUS + isEnable
            + Constant.CURRENT_ERROR_STATUS + isEnable
            + Constant.CURRENT_CONTROL_ID + controlItemId;
        mLogUtility.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);
        TraceLog.log(Log.DEBUG, Constant.TAG,
            Constant.DRV_HEATED_ERROR_MSG + msg);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Get instance of the Ec mirror current status.
     * @return Control item status.
     */
    private ControlItem getEcMirrorStatus() {
        int status = mVehicleControlManager.getEcMirrorStatus();
        int controlItemId = ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER;
        int controlLevel = Constant.DEFAULT_INDEX;
        int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
        boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isWorking, status);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Method to get the driver heated seat status.
     *        Before getting check the driver position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem heatedSteeringWheelStatus() {
        int controlItemId = ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL;
        int controlLevel = mComfortManager.getHeatedSteeringWheelLevel();
        int seatPosition = mComfortManager.getSeatDriverSide();
        boolean isEnable = ControlInterfaceUtil.getInstance().checkStaringEnableStatus();
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        int heatedWheelStatus = mComfortManager.getHeatedSteeringStatus();
        if (controlLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE
            && heatedWheelStatus == ControlInterfaceConstant.ControlLevel.LEVEL_1) {
            heatedWheelStatus = ControlInterfaceConstant.ControlLevel.LEVEL_3;
        }

        /*
         * Re-Evaluating the status.*/
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, heatedWheelStatus);
        String msg = Constant.STATUS_DETAILS + Constant.STATUS_LEVEL + controlLevel
            + Constant.STATUS_POSITION + seatPosition + Constant.CURRENT_STATUS
            + currentStatus + Constant.CURRENT_WORKING_STATUS + isEnable
            + Constant.CURRENT_ERROR_STATUS + isEnable
            + Constant.CURRENT_CONTROL_ID + controlItemId;
        mLogUtility.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);
        TraceLog.log(Log.DEBUG, Constant.TAG,
            Constant.DRV_HEATED_ERROR_MSG + msg);
        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }

    /**
     * @breif Method to get the driver heated seat status.
     *        Before getting check the driver position, it is left or write
     *        and provide the seat and status details to manager class.
     */
    private ControlItem getBedLowering() {

        int status = mVehicleControlManager.getBedLoweringModeStatus();
        int controlItemId = ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE;
        int controlLevel = Constant.DEFAULT_INDEX;
        int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
        boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
        TraceLog.log(Log.INFO, "getBedLowering", "controlItemId:"
                + controlItemId + "controlLevel" + controlLevel + "status" + status);
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isWorking, status);

        return new ControlItem(controlItemId, controlLevel,
            currentStatus, seatPosition);
    }


}
