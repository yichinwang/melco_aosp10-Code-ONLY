/**
 * @file       AnnouncementStatusBarManager.java
 * @brief      AnnouncementStatusBarManager class provides all functionality related to status bar.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar;

import android.content.Context;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Instance for the climate status bar data updater*/

public class AnnouncementStatusBarManager implements StatusBarSupport.OnInitializedListener,
        IStatusUpdater {

    /**
     * Singleton instance of AnnouncementStatusBarManager.
     */
    private static AnnouncementStatusBarManager sStatusBarManager;

    /**
     * Flag to update temp status.
     */
    public boolean mUpdateTempStatus;

    /**
     * Status notification details.
     */
    private StatusBarSupport mNotificationSender;

    /**
     * @breif Instance of the climate util.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * @breif Instance of the View manager class.
     */
    private StatusViewManager mStatusViewManager;

    /**
     * @breif Instance of the View manager class.
     */
    private ComfortSeatServiceManager mSeatServiceManager;

    /**
     * @breif Instance of the View manager class.
     */
    private LogUtility mLogUtility;

    /**
     * @breif Default constructor.
     */
    private AnnouncementStatusBarManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mStatusViewManager = new StatusViewManager();
        mSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
    }

    /**
     * @brief Method to get singleton instance.
     */
    public static synchronized IStatusUpdater getStatusUpdater() {
        TraceLog.entryLog();
        if (sStatusBarManager == null) {
            synchronized (AnnouncementStatusBarManager.class) {
                if (sStatusBarManager == null) {
                    sStatusBarManager = new AnnouncementStatusBarManager();
                }
            }
        }
        TraceLog.exitLog();
        return sStatusBarManager;
    }

    /**
     * @brief Method to set activity instance.
     * @param context : context instance
     */
    @Override
    public void setContext(Context context) {
        TraceLog.entryLog();
        StatusBarSupport.init(context);
        StatusBarSupport.getInstance(this);
        mStatusViewManager.setContext(context);
        TraceLog.exitLog();
    }

    /**
     * @breif Status bar initialization.
     * @param statusBarSupport Instance object.
     */
    @Override
    public void onReady(StatusBarSupport statusBarSupport) {
        mNotificationSender = statusBarSupport;
        if (mUpdateTempStatus) {
            updateTempStatusBar();
        }
    }

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param tempIndex Temp change value.
     * @param powerStatus Current power status. On or Off
     */
    @Override
    public void updateTemp(int zone, int tempIndex, boolean powerStatus) {
        TraceLog.entryLog();
        if (mNotificationSender == null) {
            mUpdateTempStatus = true;
            return;
        }

        int driverSide = mSeatServiceManager.getTempDriverSide();
        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyRightTemp(zone, tempIndex, powerStatus);
            } else {
                notifyLeftTemp(zone, tempIndex, powerStatus);
            }
        } else {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyLeftTemp(zone, tempIndex, powerStatus);
            } else {
                notifyRightTemp(zone, tempIndex, powerStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param status Temp change value.
     */
    @Override
    public void updateHeatedSeat(int zone, int status) {
        TraceLog.entryLog();
        if (mNotificationSender == null) {
            return;
        }

        int driverSide = mSeatServiceManager.getSeatDriverSide();
        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyRightHeatedSeat(zone, status);
            } else {
                notifyLeftHeatedSeat(zone, status);
            }
        } else {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyLeftHeatedSeat(zone, status);
            } else {
                notifyRightHeatedSeat(zone, status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param status Temp change value.
     */
    @Override
    public void updateVentedSeat(int zone, int status) {
        TraceLog.entryLog();
        if (mNotificationSender == null) {

            return;
        }
        int driverSide = mSeatServiceManager.getSeatDriverSide();

        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyRightVentedSeat(zone, status);
            } else {
                notifyLeftVentedSeat(zone, status);
            }
        } else {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyLeftVentedSeat(zone, status);
            } else {
                notifyRightVentedSeat(zone, status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the temp changed.
     * @param status Temp change value.
     */
    @Override
    public void updateHeatedWheel(int status) {
        TraceLog.entryLog();
        if (mNotificationSender == null) {
            return;
        }
        notifyLeftHeatedStaring(status);
    }

    /**
     * @brief Method to add the empty view.
     * @param zone Zone.
     */
    @Override
    public void updateSeatNotAvailable(int zone) {
        if (mNotificationSender == null) {
            return;
        }
        int driverSide = mSeatServiceManager.getTempDriverSide();

        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyRightEmptySeat(zone);
            } else {
                notifyLeftEmptySeat(zone);
            }
        } else {
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                notifyLeftEmptySeat(zone);
            } else {
                notifyRightEmptySeat(zone);
            }
        }
    }

    /**
     * @brief Method to update the temp changed.
     * @param featureId Temp change value.
     */
    @Override
    public void handleFeatureNotAvailable(int featureId) {
        if (mNotificationSender == null) {
            return;
        }
        notifyFeatureNotAvailable(featureId);
    }

    /**
     * @breif Method to add the left side temp view.
     * @param zone Current temp zone to be updated.
     * @param tempIndex Current temp index.
     */
    private void notifyLeftTemp(int zone, int tempIndex, boolean powerStatus) {
        try {
            RemoteViews remoteViews;
            int isValidTemp;
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                isValidTemp = ClimatePopupUtil.getInstance().isValidTemp(
                        HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
            } else {
                isValidTemp = ClimatePopupUtil.getInstance().isValidTemp(
                        HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
            }

            if (!powerStatus || isValidTemp == HvacServiceInterfaceConstants.INVALID_VALUE) {
                remoteViews = mStatusViewManager.createTempOffRemoteView(zone);
            } else if (ClimatePopupUtil.getInstance().getTempStateType()
                    == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
                remoteViews = mStatusViewManager.createManualTempRemoteView(zone, tempIndex);
            } else {
                remoteViews = mStatusViewManager.createTempRemoteView(zone, tempIndex);
            }
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                    StatusBarSupport.SLOT_TEMPERATURE, remoteViews);
            TraceLog.log(ClimatePopUpConstant.TAG, TEMP_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE, TEMP_LEFT_LOG);
        } catch (StatusUpdateException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "Zone " + zone + " temp " + tempIndex + " Power Status " + powerStatus);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     * @param tempIndex Current temp index.
     * @param powerStatus On or off as boolean.
     */
    private void notifyRightTemp(int zone, int tempIndex, boolean powerStatus) {
        TraceLog.entryLog();
        try {
            RemoteViews remoteViews;
            int isValidTemp;
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                isValidTemp = ClimatePopupUtil.getInstance().isValidTemp(
                        HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
            } else {
                isValidTemp = ClimatePopupUtil.getInstance().isValidTemp(
                        HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
            }
            if (!powerStatus || isValidTemp == HvacServiceInterfaceConstants.INVALID_VALUE) {
                remoteViews = mStatusViewManager.createTempOffRemoteView(zone);
            } else if (ClimatePopupUtil.getInstance().getTempStateType()
                    == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
                remoteViews = mStatusViewManager.createManualTempRemoteView(zone, tempIndex);
            } else {
                remoteViews = mStatusViewManager.createTempRemoteView(zone, tempIndex);
            }
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_PASSENGER,
                    StatusBarSupport.SLOT_TEMPERATURE, remoteViews);
            TraceLog.log(ClimatePopUpConstant.TAG, TEMP_RIGHT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE, TEMP_RIGHT_LOG);
        } catch (StatusUpdateException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "Zone " + zone + " temp " + tempIndex + " Power Status " + powerStatus);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     * @param status Current temp index.
     */
    private void notifyLeftHeatedSeat(int zone, int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createHeatedRemoteView(zone, status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                    StatusBarSupport.SLOT_SEAT, views);
            TraceLog.log(ClimatePopUpConstant.TAG, HEATED_SEAT_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    HEATED_SEAT_LEFT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Zone " + zone + " Status " + status);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     * @param status Current temp index.
     */
    private void notifyRightHeatedSeat(int zone, int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createHeatedRemoteView(zone, status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_PASSENGER,
                    StatusBarSupport.SLOT_SEAT, views);
            TraceLog.log(ClimatePopUpConstant.TAG, HEATED_SEAT_RIGHT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    HEATED_SEAT_RIGHT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Zone " + zone + " Status " + status);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     * @param status Current temp index.
     */
    private void notifyLeftVentedSeat(int zone, int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createVentedRemoteView(zone, status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                    StatusBarSupport.SLOT_SEAT, views);
            TraceLog.log(ClimatePopUpConstant.TAG, VENTED_SEAT_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    VENTED_SEAT_LEFT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Zone " + zone + " Status " + status);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     * @param status Current temp index.
     */
    private void notifyRightVentedSeat(int zone, int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createVentedRemoteView(zone, status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_PASSENGER,
                    StatusBarSupport.SLOT_SEAT, views);
            TraceLog.log(ClimatePopUpConstant.TAG, VENTED_SEAT_RIGHT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    VENTED_SEAT_RIGHT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION);
        }
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     */
    private void notifyLeftEmptySeat(int zone) {
        try {
            RemoteViews views = mStatusViewManager.createEmptyRemoteView(zone,
                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
            if (views != null) {
                mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                        StatusBarSupport.SLOT_SEAT, views);
            }
            TraceLog.log(ClimatePopUpConstant.TAG, VENTED_SEAT_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    VENTED_SEAT_LEFT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION);
        }
    }

    /**
     * @breif Method to add the right side temp view.
     * @param zone Current temp zone to be updated.
     */
    private void notifyRightEmptySeat(int zone) {
        try {
            RemoteViews views = mStatusViewManager.createEmptyRemoteView(zone,
                    ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
            if (views != null) {
                mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_PASSENGER,
                        StatusBarSupport.SLOT_SEAT, views);
            }
            TraceLog.log(ClimatePopUpConstant.TAG, VENTED_SEAT_RIGHT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    VENTED_SEAT_RIGHT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Zone " + zone);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param status Current temp index.
     */
    private void notifyLeftHeatedStaring(int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createHeatedStaringRemoteView(status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                    StatusBarSupport.SLOT_WHEEL, views);
            TraceLog.log(ClimatePopUpConstant.TAG, HEATED_STEERING_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    HEATED_STEERING_LEFT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Status " + status);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to add the right side temp view.
     * @param featureId Current temp index.
     */
    private void notifyFeatureNotAvailable(int featureId) {
        try {
            RemoteViews views = mStatusViewManager.createEmptyRemoteView(
                    HvacServiceInterfaceConstants.INVALID_VALUE, featureId);
            if (views != null) {
                mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                        StatusBarSupport.SLOT_WHEEL, views);
            }
            TraceLog.log(ClimatePopUpConstant.TAG, HEATED_STEERING_LEFT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    HEATED_STEERING_LEFT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION);
        }
    }

    /**
     * @breif Method to add the right side temp view.
     * @param status Current temp index.
     */
    private void notifyRightHeatedStaring(int status) {
        TraceLog.entryLog();

        try {
            RemoteViews views = mStatusViewManager.createHeatedStaringRemoteView(status);
            mNotificationSender.addStatusBarView(StatusBarSupport.CATEGORY_DRIVER,
                    StatusBarSupport.SLOT_WHEEL, views);
            TraceLog.log(ClimatePopUpConstant.TAG, HEATED_STEERING_RIGHT_LOG);
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATUS_UPDATE,
                    HEATED_STEERING_RIGHT_LOG);
        } catch (OutOfRangeException e) {
            mLogUtility.info(HvacServiceLogId.HVAC_SERVICE_OUT_OF_RANGE_EXCEPTION,
                    "Status " + status);
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get the status bar temp values.
     */
    private void updateTempStatusBar() {
        int driverTempCtrl = mClimatePopupUtil.getTempIndex(HvacServiceManager.getInstance()
                .getTemperature(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL));
        int passTempCtrl = mClimatePopupUtil.getTempIndex(HvacServiceManager.getInstance()
                .getTemperature(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL));
        boolean powerStatus = ClimatePopUpController.getInstance().isClimateControlOn();
        updateTemp(HvacServiceInterfaceConstants.TempZone.DRIVER, driverTempCtrl, powerStatus);
        updateTemp(HvacServiceInterfaceConstants.TempZone.PASSENGER, passTempCtrl, powerStatus);
        mUpdateTempStatus = false;
    }
}
