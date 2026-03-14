/**
 * @file ControlNotificationManager.java
 * @brief ControlNotificationManager class handle the register and un register method for listener
 *     and the data changed related to the common api class to notified the data details to the
 *     handler class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the data changed details and the data modification
 *        provide api to update the changed details.
 */
public class ControlNotificationManager implements INotificationHandler, IControlNotificationManager {

    /**
     * Class instance.
     */
    private static ControlNotificationManager sNotificationHandler;

    /**
     * Instance of handler.
     */
    private NotificationHandler mHandler;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the manager class.
     */
    private ComfortSeatServiceManager mComfortManager;

    /**
     * Instance of the manager class.
     */
    private VehicleControlServiceManager mVehicleControlManager;

    /**
     * Instance for working status.
     */
    private boolean mHeatedWorkingStatus = true;

    /**
     * Instance for working status.
     */
    private boolean mVentedWorkingStatus = true;

    /**
     * Instance for working status.
     */
    private boolean mHeatedWheelWorkingStatus = true;

    /**
     * Instance for working status.
     */
    private boolean mEcWorkingStatus = true;

    /**
     * Instance for error status.
     */
    private int mLeftHeatedSeatErrorSts = ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;

    /**
     * Instance for error status.
     */
    private int mRightHeatedSeatErrorSts = ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;

    /**
     * Instance for error status.
     */
    private int mLeftVentedSeatErrorSts = ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;

    /**
     * Instance for error status.
     */
    private int mRightVentedSeatErrorSts = ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;

    /**
     * Instance for error status.
     */
    private int mHeatedSteeringWheelErrorSts = ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;

    /**
     * @brief Default constructor.
     */
    private ControlNotificationManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mComfortManager = ComfortSeatServiceManager.getInstance();
        mVehicleControlManager = VehicleControlServiceManager.getInstance();
        mHandler = new NotificationHandler(Looper.getMainLooper());
    }

    /**
     * @brief Method to get the current instance of the class.
     * @return Class instance.
     */
    static synchronized IControlNotificationManager getInstance() {
        if (sNotificationHandler == null) {
            sNotificationHandler = new ControlNotificationManager();
        }
        return sNotificationHandler;
    }

    /**
     * @brief Method to get the current instance of the class.
     * @return Class instance.
     */
    public static synchronized INotificationHandler getNotifier() {
        if (sNotificationHandler == null) {
            TraceLog.log(Log.INFO, Constant.TAG, "INotificationHandler" + "null");
        }
        return sNotificationHandler;
    }

    /**
     * @brief Method to register the listener.
     * @param listener Current listener reference.
     */
    @Override
    public void registerListener(IComfortControlListener listener) {
        mHandler.subscribe(listener);
    }

    /**
     * @brief Method to remove the listener.
     * @param listener Current listener reference.
     */
    @Override
    public void unRegisterListener(IComfortControlListener listener) {
        mHandler.unSubscribe(listener);
    }

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     */
    @Override
    public void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, Constant.TAG, Constant.HEATED_SEAT_ZONE
            + seatZone + Constant.STATUS_VALUE + heatedSeatStatus);
        mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
            Constant.HEATED_SEAT_ZONE + seatZone + Constant.STATUS_VALUE + heatedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatZone);

        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
            boolean isEnable = ControlInterfaceUtil.getInstance()
                .checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            int status = ControlInterfaceUtil.getInstance()
                .reEvaluateStatus(isFeatureAvailable, isEnable, heatedSeatStatus);
            updateLeftHeatedSeat(status);
        } else {
            boolean isEnable = ControlInterfaceUtil.getInstance()
                .checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            int status = ControlInterfaceUtil.getInstance()
                .reEvaluateStatus(isFeatureAvailable, isEnable, heatedSeatStatus);
            updateRightHeatedSeat(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the left seat heated status. Here When it is going for
     *       else condition means the driver seat position is in Right side. Seat position
     *       contains the driver seat position.
     * @param currentStatus Status of the heat.
     */
    private void updateLeftHeatedSeat(int currentStatus) {
        TraceLog.entryLog();
        if (mComfortManager.getSeatDriverSide()
            == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT;
            int controlLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }

        } else {
            int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT;
            int controlLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the right seat heated status. Here When it is going for
     *        else condition means the driver seat position is in LEFT side. Seat position
     *        contains the driver seat position.
     * @param currentStatus Status of the heat.
     */
    private void updateRightHeatedSeat(int currentStatus) {
        TraceLog.entryLog();
        if (mComfortManager.getSeatDriverSide()
            == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT;
            int controlLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        } else {
            int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT;
            int controlLevel = mComfortManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : value of the status.
     */
    @Override
    public void notifyVentedSeatStatus(int seatZone, int ventedSeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, Constant.VENTED_SEAT_ZONE
            + seatZone + Constant.STATUS_VALUE + ventedSeatStatus);
        mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE,
            Constant.VENTED_SEAT_ZONE + seatZone + Constant.STATUS_VALUE + ventedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(seatZone);
        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            boolean isEnable = ControlInterfaceUtil.getInstance()
                .checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            int status = ControlInterfaceUtil.getInstance()
                .reEvaluateStatus(isFeatureAvailable, isEnable, ventedSeatStatus);
            updateVentedLeftSeat(status);
        } else {
            boolean isEnable = ControlInterfaceUtil.getInstance()
                .checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            int status = ControlInterfaceUtil.getInstance()
                .reEvaluateStatus(isFeatureAvailable, isEnable, ventedSeatStatus);
            updateVentedRightSeat(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the left seat vented status. Here When it is going for
     *        else condition means the driver seat position is in Right side. Seat position
     *        contains the driver seat position.
     * @param currentStatus Status of the vent.
     */
    private void updateVentedLeftSeat(int currentStatus) {
        TraceLog.entryLog();
        if (mComfortManager.getSeatDriverSide()
            == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT;
            int controlLevel = mComfortManager
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        } else {
            int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT;
            int controlLevel = mComfortManager
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the right seat vented status. Here When it is going for
     *        else condition means the driver seat position is in LEFT side. Seat position
     *        contains the driver seat position.
     * @param currentStatus Status of the vent.
     */
    private void updateVentedRightSeat(int currentStatus) {
        TraceLog.entryLog();
        if (mComfortManager.getSeatDriverSide()
            == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            int controlItemId = ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT;
            int controlLevel = mComfortManager
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        } else {
            int controlItemId = ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT;
            int controlLevel = mComfortManager
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int seatPosition = ComfortSeatInterfaceConstants.SeatZone.LEFT;
            if (ControlInterfaceUtil.getInstance()
                .isValidSeatImageStatus(currentStatus, controlLevel)) {
                Message message = ControlInterfaceUtil.getInstance()
                    .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
                update(message);
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatErrorZone : seat zone.
     * @param errorStatus : value of the status.
     */
    @Override
    public void notifyVentedSeatErrorStatus(int seatErrorZone, int errorStatus) {
        TraceLog.entryLog();
        /*
         * Collecting seat side according tho the error status.*/
        if (seatErrorZone == ComfortSeatInterfaceConstants
            .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS) {
            int seatZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
            if (mLeftVentedSeatErrorSts != errorStatus) {
                mLeftVentedSeatErrorSts = errorStatus;
                notifyVentedSeatStatus(seatZone, mComfortManager.getVentedSeatStatus(seatZone));
            }
        } else {
            int seatZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
            if (mRightVentedSeatErrorSts != errorStatus) {
                mRightVentedSeatErrorSts = errorStatus;
                notifyVentedSeatStatus(seatZone, mComfortManager.getVentedSeatStatus(seatZone));
            }
        }

        TraceLog.log(ClimatePopUpConstant.TAG, Constant.VENTED_ERROR_UPDATE_ZONE
            + errorStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatErrorZone : seat zone.
     * @param errorStatus : Value of the status.
     */
    @Override
    public void notifyHeatedSeatErrorStatus(int seatErrorZone, int errorStatus) {
        TraceLog.entryLog();
        /*
         * Collecting seat side according tho the error status.*/
        if (seatErrorZone == ComfortSeatInterfaceConstants
            .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS) {
            int seatZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
            if (mLeftHeatedSeatErrorSts != errorStatus) {
                mLeftHeatedSeatErrorSts = errorStatus;
                notifyHeatedSeatStatus(seatZone, mComfortManager.getHeatedSeatStatus(seatZone));
            }
        } else {
            int seatZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
            if (mRightHeatedSeatErrorSts != errorStatus) {
                mRightHeatedSeatErrorSts = errorStatus;
                notifyHeatedSeatStatus(seatZone, mComfortManager.getHeatedSeatStatus(seatZone));
            }
        }
        TraceLog.log(ClimatePopUpConstant.TAG, Constant.HEATED_ERROR_UPDATE_ZONE
            + errorStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyHeatedSeatWorkingCondition(boolean isWorking) {
        TraceLog.entryLog();
        if (mHeatedWorkingStatus != isWorking) {
            mHeatedWorkingStatus = isWorking;
            int leftHeatedSeat = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
            int leftHeatStatus = mComfortManager.getHeatedSeatStatus(leftHeatedSeat);
            notifyHeatedSeatStatus(leftHeatedSeat, leftHeatStatus);

            int rightHeatedSeat = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
            int rightHeatStatus = mComfortManager.getHeatedSeatStatus(rightHeatedSeat);
            notifyHeatedSeatStatus(rightHeatedSeat, rightHeatStatus);
        }
        TraceLog.log(ClimatePopUpConstant.TAG, Constant.WORKING_STATUS_UPDATE
            + isWorking);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyVentedSeatWorkingCondition(boolean isWorking) {
        TraceLog.entryLog();
        if (mVentedWorkingStatus != isWorking) {
            mVentedWorkingStatus = isWorking;
            int leftVentedSeat = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
            int leftVentStatus = mComfortManager.getVentedSeatStatus(leftVentedSeat);
            notifyVentedSeatStatus(leftVentedSeat, leftVentStatus);

            int rightVentedSeat = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
            int rightVentStatus = mComfortManager.getVentedSeatStatus(rightVentedSeat);
            notifyVentedSeatStatus(rightVentedSeat, rightVentStatus);
        }
        TraceLog.log(ClimatePopUpConstant.TAG, Constant.WORKING_STATUS_UPDATE
            + isWorking);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering wheel.
     * @param currentStatus : value of the status.
     */
    @Override
    public void notifyHeatedSteeringStatus(int currentStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, Constant.HEATED_STEERING_SEND_MSG
            + currentStatus);
        mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE,
            Constant.HEATED_STEERING_SEND_MSG + currentStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance()
            .checkComfortAvailability(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        boolean isEnable = ControlInterfaceUtil.getInstance().checkStaringEnableStatus();
        int maxLevel = mComfortManager.getHeatedSteeringWheelLevel();
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE
            && currentStatus == ControlInterfaceConstant.ControlLevel.LEVEL_1) {
            currentStatus = ControlInterfaceConstant.ControlLevel.LEVEL_3;
        }
        int status = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isEnable, currentStatus);
        updateHeatedSteeringWheel(status);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering wheel.
     * @param errorStatus : Value of the status.
     */
    @Override
    public void notifyHeatedSteeringErrorStatus(int errorStatus) {
        TraceLog.entryLog();
        /*
         * Collecting heated steering wheel error status.*/
        if (mHeatedSteeringWheelErrorSts != errorStatus) {
            mHeatedSteeringWheelErrorSts = errorStatus;
            notifyHeatedSteeringStatus(mComfortManager.getHeatedSteeringStatus());
        }
        TraceLog.log(ClimatePopUpConstant.TAG, Constant.HEATED_STEERING_SEND_MSG
            + errorStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyHeatedSteeringWorkingCondition(boolean isWorking) {
        TraceLog.entryLog();
        if (mHeatedWheelWorkingStatus != isWorking) {
            mHeatedWheelWorkingStatus = isWorking;
            notifyHeatedSteeringStatus(mComfortManager.getHeatedSteeringStatus());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface provides sets the value for EC Mirror status.
     * @param status : Value for EC Mirror status
     */
    @Override
    public void notifyEcMirrorStatus(int status) {
        int controlItemId = ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER;
        int controlLevel = Constant.DEFAULT_INDEX;
        int seatPosition = mComfortManager.getSeatDriverSide();
        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
        boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isWorking, status);
        Message message = ControlInterfaceUtil.getInstance()
            .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
        update(message);
    }

    /**
     * @brief This interface provides sets the value for EC Mirror status.
     * @param status : Value for EC Mirror status
     */
    @Override
    public void notifyEcMirrorWorkingStatus(boolean status) {
        if (mEcWorkingStatus != status) {
            mEcWorkingStatus = status;
            notifyEcMirrorStatus(mVehicleControlManager.getEcMirrorStatus());
        }
    }

    @Override
    public void notifyBedLoweringModeStatus(int status) {
        int controlItemId = ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE;
        int controlLevel = Constant.DEFAULT_INDEX;
        int seatPosition = mComfortManager.getSeatDriverSide();
        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        boolean isFeatureAvailable = ControlInterfaceUtil.getInstance().controlAvailability();
        boolean isWorking = ControlInterfaceUtil.getInstance().controlWorkingStatus();
        TraceLog.log(Log.INFO, "notifyBedLoweringModeStatus", "isFeatureAvailable:" + isFeatureAvailable
                + " isWorking " + isWorking + " status" + status);
        int currentStatus = ControlInterfaceUtil.getInstance()
            .reEvaluateStatus(isFeatureAvailable, isWorking, status);
        Message message = ControlInterfaceUtil.getInstance()
            .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
        update(message);
    }

    /**
     * @breif Method to update the right seat vented status. Here When it is going for
     *        else condition means the driver seat position is in LEFT side. Seat position
     *        contains the driver seat position.
     * @param currentStatus Status of the vent.
     */
    private void updateHeatedSteeringWheel(int currentStatus) {
        TraceLog.entryLog();
        int controlItemId = ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL;
        int controlLevel = mComfortManager.getHeatedSteeringWheelLevel();
        int seatPosition = mComfortManager.getSeatDriverSide();
        if (ControlInterfaceUtil.getInstance()
            .isValidSteeringImageStatus(currentStatus, controlLevel)) {
            Message message = ControlInterfaceUtil.getInstance()
                .createMessageBody(controlItemId, controlLevel, currentStatus, seatPosition);
            update(message);
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, Constant.INVALID_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to send the message.
     * @param message Message body.
     */
    private void update(Message message) {
        TraceLog.entryLog();
        if (null != mHandler && null != message) {
            mHandler.sendMessage(message);
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, Constant.NULL_AVAILABLE);
            throw new IllegalArgumentException(ClimatePopUpConstant.TAG + Constant.NULL_AVAILABLE);
        }
        TraceLog.exitLog();
    }
}
