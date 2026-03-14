/**
 * @file       ClimatePopUpController.java
 * @brief      ClimatePopUpController class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar.AnnouncementStatusBarManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar.IStatusUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Method to update the details to the details.
 */
public class ClimatePopUpController implements IClimatePopUpController {

    /**
     * Constant for Feature not available
     */
    private static final String FEATURE_NOT_AVAILABLE = "Feature not available : ";

    /**
     * Constant for status not supported
     */
    private static final String STATUS_NOT_SUPPORTED = " status is not supported";

    /**
     * Constant for Showing climate popup status
     */
    private static final String SHOWING_CLIMATE_POPUP_STATUS = "Climate popup status :";

    /**
     * Constant for Showing climate popup status
     */
    private static final String NOT_EXPECTED_VALUE = "NOT EXPECTED VALUE";

    /**
     * Constant for popup not supported
     */
    private static final String POPUP_NOT_SUPPORTED =
            "Precondition not supported, Not allowed to show popup";

    /**
     * Instance of the class reference.
     */
    private static ClimatePopUpController sClimatePopUpController;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance for climate for ground change.
     */
    private boolean mIsClimateInForGround = false;

    /**
     * Instance for climate for ground change.
     */
    private boolean mIsRearInForGround = false;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Instance for climate for ground change.
     */
    private ClimatePopUpManager mClimatePopUpManager;

    /**
     * Instance of the comfort feature manager.
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Instance for climate for ground change.
     */
    private IStatusUpdater mStatusUpdater;

    /**
     * @breif Instance of the climate util.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * @breif Current context.
     */
    private Context mContext;

    /**
     * Instance of the screen config.
     */
    private ScreenConfig mScreenConfig;

    /**
     * Current HVAC control status.
     */
    private int mHvacControlStatus;

    /**
     * Current statusbar action id
     */
    private int mStatubarActionId;

    /**
     * @breif Default constructor.
     */
    private ClimatePopUpController() {
        TraceLog.entryLog();
        mScreenConfig = ScreenConfig.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mClimatePopUpManager = ClimatePopUpManager.getInstance();
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mStatusUpdater = AnnouncementStatusBarManager.getStatusUpdater();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get the instance of the
     * @return
     */
    public static ClimatePopUpController getInstance() {
        TraceLog.entryLog();
        synchronized (ClimatePopUpController.class) {
            if (sClimatePopUpController == null) {
                sClimatePopUpController = new ClimatePopUpController();
            }
            TraceLog.exitLog();
            return sClimatePopUpController;
        }
    }

    /**
     * @brief Method to app visibility in foreground.
     * @param isVisible Visible or not.
     */
    @Override
    public void setClimateVisibility(boolean isVisible) {
        TraceLog.entryLog();
        mIsClimateInForGround = isVisible;
        if (mIsClimateInForGround) {
            HvacServiceManager.getInstance().updateClimateWidgetVisibility(false);
        }
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HMI_VISIBILITY,
                "HMI visibility state : " + mIsClimateInForGround);
        TraceLog.log(Log.WARN,
                ClimatePopUpConstant.TAG, "HMI visibility state : " + mIsClimateInForGround);
        TraceLog.exitLog();
    }

    @Override
    public void setRearScreenVisibility(boolean isVisible) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "setRearScreenVisibility : " + isVisible
                + " isScreenoff:" + mClimatePopUpManager.isScreenOff());
        if (mClimatePopUpManager.isScreenOff()) {
            mIsRearInForGround = false;
        } else {
            mIsRearInForGround = isVisible;
        }
    }

    /**
     * @brief Method to set the context.
     * @param context Context value*/
    @Override
    public void setContext(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mClimatePopUpManager.setContext(context);
        mStatusUpdater.setContext(context);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_CURRENT_CONTEXT,
                "Climate current Context value : " + context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the climate power status.
     * @param hvacPowerZone Current power zone.
     * @param status Power status.
     * @param lastHvacPowerStatus Last Power status
     */
    @Override
    public void onClimatePowerStatusChanged(int hvacPowerZone, int status,
                                            int lastHvacPowerStatus) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Power state : " + status);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_POWER_STATE,
                "Power state : " + status);
        if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER) {
            mHvacControlStatus = status;
            updateTempStatusBar(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                    ClimatePopUpConstant.INVALID_DATA_VALUE);
            updateTempStatusBar(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                    ClimatePopUpConstant.INVALID_DATA_VALUE);

            /*
             * Checking the driver seat side.*/
            boolean isDrvHeatedEnable = checkHeatedSeatEnableStatus(ClimatePopupUtil.getInstance()
                    .getDriverHeatedSeatErrorConstant());
            boolean isDrvVentedEnable = checkVentedSeatEnableStatus(ClimatePopupUtil.getInstance()
                    .getDriverVentedSeatErrorConstant());
            int driverSide = ClimatePopupUtil.getInstance().getDriverSeatPosition();
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                        isDrvHeatedEnable, isDrvVentedEnable);
            } else {
                updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                        isDrvHeatedEnable, isDrvVentedEnable);
            }

            /*
             * Checking the driver seat side.*/
            boolean isPsgHeatedEnable = checkHeatedSeatEnableStatus(ClimatePopupUtil.getInstance()
                    .getPassengerHeatedSeatErrorConstant());
            boolean isPsgVentedEnable = checkVentedSeatEnableStatus(ClimatePopupUtil.getInstance()
                    .getPassengerVentedSeatErrorConstant());
            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                        isPsgHeatedEnable, isPsgVentedEnable);
            } else {
                updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                        isPsgHeatedEnable, isPsgVentedEnable);
            }
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if ((!isStatusBarPopup() && !isFromClimateWidgetAllowed()) || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         *If current open popup support the change the update the change there
         *or else open new popup.*/
        boolean isSupported =
                getIsSupported(ClimatePopUpConstant.ValueType.CLIMATE_POWER_STATE_CHANGED);
        if (isSupported) {
            mClimatePopUpManager.updatePowerStatus(status);
        } else if (isStatusBarPopup()) {
            if (!isClimateControlOn() && !isOpenedStatusBarOffPopup()) {
                if (ComfortSeatServiceManager.getInstance().getDrvAvailability()
                        && ComfortSeatServiceManager.getInstance().getPsgAvailability()) {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Opened status " + "bar off " + status);
                    ClimatePopUpController.getInstance().openStatusClimateOffPopUp(mStatubarActionId);
                }
            } else if (isClimateControlOn() && isOpenedStatusBarOffPopup()) {
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Opened status "
                        + "bar last action popup " + status);
                manageStatusPopup(mStatubarActionId);
            } else {
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Opened popup supported "
                        + "power status" + status);
            }
        } else if (isPowerStatusChanged(lastHvacPowerStatus, status)) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "PowerStatusChanged isPowerStatusChanged "
                    + "mIsRearInForGround:" + mIsRearInForGround + "status:" + status);
            if (((status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                    || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) && mIsRearInForGround)) {
                return;
            } else {
                /*
                 * Checking screen is for wl, Then opening the other wl (8.4 and 10.1) related popup.
                 */
                if (mScreenConfig.isBottomMenuBar() && !ScreenConfig.getInstance().isTenPointOneInchP()) {
                    mClimatePopUpManager.openNavBarClimatePowerWlPopUp(status);
                } else {
                    mClimatePopUpManager.openNavBarClimatePowerPopUp(status);
                }
            }
        } else {
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Unknown type ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update blower mode.
     */
    @Override
    public void onBlowerModeChanged(int zone, int mode, int speed) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG,
                "Blower mode state : " + mode + "Speed value :" + speed);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_MODE_STATE,
                "Blower mode state : " + mode + "Speed value :" + speed);

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isFromClimateWidgetAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         *If current open popup support the change the update the change there
         *or else open new popup.*/
        boolean isSupported =
                getIsSupported(ClimatePopUpConstant.ValueType.BLOWER_MODE_STATE_CHANGED);

        int blowerSpeed = speed;
        if (isClimateControlAutoOn()) {
            blowerSpeed = HvacServiceInterfaceConstants.INVALID_VALUE;
        }
        /* Checking screen is for wl, Then opening the other wl (8.4 and 10.1) related popup.*/
        if (mScreenConfig.isEightPointFourInch() || mScreenConfig.isTenPointOneInchL()) {
            if (isSupported) {
                mClimatePopUpManager.updateBlowerZoneAndMode(zone, mode);
            } else {
                if ((mUtil.isPNetArchitecture() && mode !=  HvacServiceInterfaceConstants.ModeStatus.DEFROST)
                        || !mUtil.isPNetArchitecture()) {
                    mClimatePopUpManager.openNaveBarWlBlowerModePopUp(zone, mode);
                }
            }
        } else {
            // Open or update 7", 10.25" or 10.1P related popup with respect to blower mode change.
            if (isSupported) {
                mClimatePopUpManager.updateBlowerModeAndSpeedBitmap(mode, blowerSpeed);
            } else {
                if ((mUtil.isPNetArchitecture() && mode !=  HvacServiceInterfaceConstants.ModeStatus.DEFROST)
                        || !mUtil.isPNetArchitecture()) {
                    mClimatePopUpManager.openNaveBarBlowerModePopUp(mode, blowerSpeed);
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @breif Method to update the auto status.
     * @param status int status.
     */
    @Override
    public void onAutoStatusChanged(int zone, int status) throws StatusUpdateException {
        TraceLog.entryLog();

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Auto state : " + status);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_AUTO_STATE,
                "Auto state : " + status);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(zone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isFromClimateWidgetAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         * Checking screen is for wl, Then opening the other wl (8.4 and 10.1) related popup.
         * if wl then collecting the power zone.*/
        if (mScreenConfig.isBottomMenuBar() && !ScreenConfig.getInstance().isTenPointOneInchP()) {
            int powerZone;
            if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE
                    || zone == HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT) {
                powerZone = HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER;
            } else  {
                powerZone = HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER;
            }
            int powerStatus = HvacServiceManager.getInstance().getHvacPowerStatus(powerZone);
            mClimatePopUpManager.openNavBarAutoWlPopUp(status, powerStatus);
        } else {
            mClimatePopUpManager.openNavBarAutoPopUp(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to show the max pop up change status.
     * @param type Max def type.
     */
    @Override
    public void onMaxDefStatusChanged(int type) throws StatusUpdateException {
        TraceLog.entryLog();

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Def change type:" + type);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_DEF_STATE,
                "Def change type:" + type);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(type)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + type);
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isFromClimateWidgetAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         * Checking screen is for wl, Then opening the other wl (8.4 and 10.1) related popup.*/
        if (mScreenConfig.isBottomMenuBar()) {
            int powerZone;
            if (type == HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {
                powerZone = HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER;
            } else  {
                powerZone = HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER;
            }
            int powerStatus = HvacServiceManager.getInstance().getHvacPowerStatus(powerZone);
            mClimatePopUpManager.openNavBarDefWlPopUp(type, powerStatus);
        } else {
            mClimatePopUpManager.openNavBarDefPopUp(type);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    @Override
    public void onTempChanged(int zone, int temp, boolean isPopupNotRequired) throws StatusUpdateException {
        TraceLog.entryLog();
        //get the current sync status.
        int syncStatus = getCurrentSyncStatus();
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Temp change zone:"
                + zone + "Index value : " + temp + " isLanguageChanged "
                + isPopupNotRequired +  "onTempChanged - syncStatus : " + syncStatus);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TEMP_STATE, "Temp change zone:"
                + zone + "Index value : " + temp  + " onTempChanged - syncStatus : "
                + syncStatus);

        boolean isDrvPopupOpen = false;

        int changedType;
        int popupZone;
        boolean isRear;

        if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_LEFT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_LEFT;
            isRear = true;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_RIGHT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_RIGHT;
            isRear = true;
        } else {
            /*Not supported type return.*/
            throw new StatusUpdateException("Not supported zone : " + zone);
        }

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(zone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
        }
        /*
         * If change is from rear tab then no need to update to status bar.*/
        if (!isRear) {
            updateTempStatusBar(zone, temp);
        }

        int lastLaunchedPopupType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        boolean isWidgetVisible = HvacServiceManager.getInstance().getClimateWidgetVisibility();
        if (mClimatePopUpManager.getLastLaunchedPopUp() != null) {
            lastLaunchedPopupType = mClimatePopUpManager.getLastLaunchedPopUp().getPopUpType();
        }
        if (!isPopupNotRequired && (mIsClimateInForGround || isWidgetVisible)) {
            if (ClimatePopupUtil.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                isPopupNotRequired = ((lastLaunchedPopupType == ClimatePopUpConstant.PopupType.DRIVER_TEMP_SEAT
                        && changedType != ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED)
                        || (lastLaunchedPopupType == ClimatePopUpConstant.PopupType.PASSENGER_TEMP_SEAT
                        && changedType != ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED));
            } else {
                isPopupNotRequired = ((lastLaunchedPopupType == ClimatePopUpConstant.PopupType.DRIVER_TEMP_SEAT
                        && changedType == ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED)
                        || (lastLaunchedPopupType == ClimatePopUpConstant.PopupType.PASSENGER_TEMP_SEAT
                        && changedType == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED));

            }
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if ((!isStatusBarPopup() && !isFromClimateWidgetAllowed())
                || isPopupNotAllowed() || isPopupNotRequired
                || temp == ClimatePopUpConstant.INVALID_DATA_VALUE) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "changedType status: "
                + changedType + " popupZone: " + popupZone);

        int isValidTemp = ClimatePopupUtil.getInstance().isValidTemp(zone);

        // There is no PopUp expected, When user changes settings using Rear Hard Controls.
        if (!isRear && isValidTemp == HvacServiceInterfaceConstants.VALID_VALUE) {
            /*
            *If current open popup support the change the update the change there
            *or else open new popup.*/
            if (getIsSupported(changedType)) {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "isSupported true");
                mClimatePopUpManager.updateTemperature(popupZone, temp, false);
            } else {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onTempChanged "
                       + mClimatePopUpManager.isScreenOff());
                if (popupZone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                    openClimateTempView(HvacServiceInterfaceConstants.TempZone.DRIVER, true);
                } else if (popupZone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                    isDrvPopupOpen = getIsSupported(ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED);
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "isDrvPopupOpen: "
                           + isDrvPopupOpen);
                    if (syncStatus == HvacServiceInterfaceConstants.SyncStatus.ON && isDrvPopupOpen) {
                        return;
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Open PSR popup");
                        openClimateTempView(HvacServiceInterfaceConstants.TempZone.PASSENGER, true);
                    }
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "notSupportedZone"
                           + popupZone);
                }
            }
        } else {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "No Popup for Rear hard controls");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the unit change changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    @Override
    public void onUnitChanged(int zone, int temp) throws StatusUpdateException {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Temp change zone:"
                + zone + "Index value : " + temp);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TEMP_STATE, "Temp change zone:"
                + zone + "Index value : " + temp);

        int changedType;
        int popupZone;
        boolean isRear;

        if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_LEFT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_LEFT;
            isRear = true;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_RIGHT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_RIGHT;
            isRear = true;
        } else {
            /*Not supported type return.*/
            throw new StatusUpdateException("Not supported zone : " + zone);
        }

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(zone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
        }

        /*
         * If change is from rear tab then no need to update to status bar.*/
        if (!isRear) {
            updateTempStatusBar(zone, temp);
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         *If current open popup support the change the update the change there
         *or else open new popup.*/
        if (getIsSupported(changedType) && !isRear) {
            mClimatePopUpManager.updateTemperature(popupZone, temp, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the sync status.
     * @param status Status.
     */
    @Override
    public void onSyncStateChange(int status) throws StatusUpdateException {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Sync state : " + status);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SYNC_STATE,
                "Sync state : " + status);

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if ((!isStatusBarPopup() && !isAllowed()) || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        boolean isSupported =
                getIsSupported(ClimatePopUpConstant.ValueType.SYNC_CHANGED);
        if (isSupported) {
            mClimatePopUpManager.updateSyncState(status);
        } else {
            Log.d(VehicleServiceConstants.TAG, "Last opened popup not supported");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower speed pop up.
     * @param speed blower speed.
     */
    @Override
    public void onBlowerSpeedChanged(int zone, int speed) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Blower speed : " + speed);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SPEED_STATE,
                "Blower speed : " + speed);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(zone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
        }

        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isAllowed() || isPopupNotAllowed() || speed == HvacServiceConstants.INITIAL_VALUE) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         *If current open popup support the change the update the change there
         *or else open new popup.*/
        boolean isSupported =
                getIsSupported(ClimatePopUpConstant.ValueType.BLOWER_SPEED_STATE_CHANGED);
        int powerStatus = HvacServiceManager.getInstance()
                .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        if (isSupported) {
            mClimatePopUpManager.updateBlowerSpeedBitmap(speed, powerStatus);
        } else {
            if (mScreenConfig.isBottomMenuBar()) {
                mClimatePopUpManager.openNaveBlowerSpeedWlPopUp(speed, powerStatus);
            } else {
                mClimatePopUpManager.openNaveBlowerSpeedPopUp(speed, powerStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     * @param isPopupRequired : Value to show popup.
     */
    @Override
    public void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus,
                                       boolean isPopupRequired) throws StatusUpdateException {
        TraceLog.entryLog();
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, "Heated seat zone :"
                + seatZone + "Status value : " + heatedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone)) {
            mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, "comfort not available");
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        boolean showPopup =  (!(isSeatPopupNotAllowed() || isPopupNotAllowed()) && isPopupRequired);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
                "notifyHeatedSeatStatus showPopup:" + showPopup);

        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            updateLeftHeatedSeat(heatedSeatStatus, isHeatedEnable, isVentedEnable, showPopup);
        } else {
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            updateRightHeatedSeat(heatedSeatStatus, isHeatedEnable, isVentedEnable, showPopup);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatErrorZone : seat zone.
     * @param errorStatus : Value of the status.
     */
    @Override
    public void notifyHeatedSeatErrorStatus(int seatErrorZone,
                                            int errorStatus) throws StatusUpdateException {
        /*
         * Collecting seat side according tho the error status.*/
        int seatZone;
        int ventedErrorZone;
        if (seatErrorZone == ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS) {
            seatZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
            ventedErrorZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
        } else {
            seatZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
            ventedErrorZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
        }

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        /*
         * Checking working condition and fail status
         */
        boolean isHeatedEnable = checkHeatedSeatEnableStatus(seatErrorZone);
        int currentStatus = mComfortSeatServiceManager.getHeatedSeatStatus(seatZone);
        boolean isVentedEnable = checkVentedSeatEnableStatus(ventedErrorZone);

        if (!isHeatedEnable) {
            currentStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         * Checking the driver seat side.*/
        int driverSide = ClimatePopupUtil.getInstance().getDriverSeatPosition();
        int changedType;
        if ((driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT
                && seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT)
                || (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT
                && seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT)) {
            changedType = ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED;
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                    isHeatedEnable, isVentedEnable);

            /*
             * Handling the error status for opened popup.*/
            if (getIsSupported(changedType)) {
                mClimatePopUpManager.updateDriverSeatHeatedStatus(currentStatus);
            }

        } else {
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED;
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                    isHeatedEnable, isVentedEnable);
            /*
             * Handling the error status for opened popup.*/
            if (getIsSupported(changedType)) {
                mClimatePopUpManager.updatePsgSeatHeatedStatus(currentStatus);
            }
        }

        TraceLog.log(ClimatePopUpConstant.TAG, "Comfort Error update details " + currentStatus);
    }

    /**
     * @brief This interface notify the change in vented sat status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyHeatedSeatWorkingStatus(boolean isWorking) {
        boolean isLeftHeatSeatEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
        boolean isRightHeatSeatEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
        boolean isLeftVentedSeatEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
        boolean isRightVentedSeatEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
        /*
         *Updating heated status in status bar according to driver side.*/
        int driverSide = ClimatePopupUtil.getInstance().getDriverSeatPosition();
        if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                    isLeftHeatSeatEnable, isLeftVentedSeatEnable);
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                    isRightHeatSeatEnable, isRightVentedSeatEnable);
        } else {
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                    isRightHeatSeatEnable, isRightVentedSeatEnable);
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                    isLeftHeatSeatEnable, isLeftVentedSeatEnable);

        }
    }

    /**
     * @breif Method to update the left seat heated status.
     * @param heatedSeatStatus Status of the heat.
     */
    private void updateLeftHeatedSeat(int heatedSeatStatus, boolean isHeatedEnable,
                                      boolean isVentedEnable, boolean isPopupUpdate) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateLeftHeatedSeat status:"
                + heatedSeatStatus + " enable:" + isHeatedEnable + ":" + isVentedEnable + ":" + isPopupUpdate);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, "updateLeftHeatedSeat status:"
                + heatedSeatStatus + " enable:" + isHeatedEnable + ":" + isVentedEnable + ":" + isPopupUpdate);
        int statusBarZone;
        boolean isDriverSide;
        int popupSide;
        int changedType;
        if (ClimatePopupUtil.getInstance().getDriverSeatPosition()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isDriverSide = true;
            popupSide = ComfortSeatServiceConstants.DriverSide.LEFT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED;
        } else {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isDriverSide = false;
            popupSide = ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED;
        }

        /*
         * Updating to status bar.*/
        updateSeatStatusBar(statusBarZone, isHeatedEnable, isVentedEnable);

        /*
         * Checking and opening the popup or updating the popup.*/
        if (isPopupUpdate) {
            if (isDriverSide) {
                if (getIsSupported(changedType)) {
                    mClimatePopUpManager.updateDriverSeatHeatedStatus(heatedSeatStatus);
                } else if (isHeatedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext)
                        || ClimatePopupUtil.getInstance().isBevScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
                            " updateLeftHeatedSeat openDrvComfortPopUp");
                    mClimatePopUpManager.openDrvComfortPopUp(popupSide, changedType, heatedSeatStatus,
                            isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            } else {
                if (getIsSupported(changedType)) {
                    mClimatePopUpManager.updatePsgSeatHeatedStatus(heatedSeatStatus);
                } else if (isHeatedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext)
                        || ClimatePopupUtil.getInstance().isBevScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
                            " updateLeftHeatedSeat openPsgComfortPopUp");
                    mClimatePopUpManager.openPsgComfortPopUp(popupSide, changedType, heatedSeatStatus,
                            isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            }
        }
    }

    /**
     * @breif Method to update the right seat heated status.
     * @param heatedSeatStatus Status of the heat.
     */
    private void updateRightHeatedSeat(int heatedSeatStatus, boolean isHeatedEnable,
                                       boolean isVentedEnable, boolean isPopupUpdate) {
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, " updateRightHeatedSeat"
                + heatedSeatStatus + ":" + isHeatedEnable + ":" + isVentedEnable + ":" + isPopupUpdate);
        int statusBarZone;
        boolean isDriverSide;
        int popupSide;
        int changedType;
        if (ClimatePopupUtil.getInstance().getDriverSeatPosition()
                == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isDriverSide = true;
            popupSide = ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED;
        } else {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isDriverSide = false;
            popupSide = ComfortSeatServiceConstants.DriverSide.LEFT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED;
        }

        /*
         * Updating to status bar.*/
        updateSeatStatusBar(statusBarZone, isHeatedEnable, isVentedEnable);

        /*
         * Checking and opening the popup or updating the popup.*/
        if (isPopupUpdate) {
            if (isDriverSide) {
                if (getIsSupported(changedType)) {
                    mClimatePopUpManager.updateDriverSeatHeatedStatus(heatedSeatStatus);
                } else if (isHeatedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext)
                        || ClimatePopupUtil.getInstance().isBevScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
                            " updateRightHeatedSeat openDrvComfortPopUp");
                    mClimatePopUpManager.openDrvComfortPopUp(popupSide, changedType, heatedSeatStatus,
                            isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            } else {
                if (getIsSupported(changedType)) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "update right heat popup");
                    mClimatePopUpManager.updatePsgSeatHeatedStatus(heatedSeatStatus);
                } else if (isHeatedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext)
                        || ClimatePopupUtil.getInstance().isBevScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE,
                            " updateRightHeatedSeat openPsgComfortPopUp");
                    mClimatePopUpManager.openPsgComfortPopUp(popupSide, changedType, heatedSeatStatus,
                            isControlPopupInScreen());
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Open right heat popup");
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            }
        }
    }

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : value of the status.
     * @param isPopupRequired : Value to show popup
     */
    @Override
    public void notifyVentedSeatStatus(int seatZone, int ventedSeatStatus,
                                       boolean isPopupRequired) throws StatusUpdateException {

        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Vented seat zone :"
                + seatZone + "Status : " + ventedSeatStatus);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "Vented seat zone :"
                + seatZone + "Status : " + ventedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone)) {
            mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE,
                    "comfort not available");
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        boolean showPopup =  (!(isSeatPopupNotAllowed() || isPopupNotAllowed()) && isPopupRequired);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE,
                "notifyVentedSeatStatus showPopup:" + showPopup);

        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            updateVentedLeftSeat(ventedSeatStatus, isHeatedEnable, isVentedEnable, showPopup);
        } else {
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            updateVentedRightSeat(ventedSeatStatus, isHeatedEnable, isVentedEnable, showPopup);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatErrorZone : seat zone.
     * @param errorStatus : value of the status.
     */
    @Override
    public void notifyVentedSeatErrorStatus(int seatErrorZone, int errorStatus) throws StatusUpdateException {
        /*
         * Collecting seat side according tho the error status.*/
        int seatZone;
        int heatedErrorZone;
        if (seatErrorZone == ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS) {
            seatZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
            heatedErrorZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS;
        } else {
            seatZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
            heatedErrorZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS;
        }

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        /*
         * Checking working condition and fail status*/
        boolean isVentedEnable = checkVentedSeatEnableStatus(seatErrorZone);
        int currentStatus = mComfortSeatServiceManager.getVentedSeatStatus(seatZone);
        boolean isHeatedEnable = checkHeatedSeatEnableStatus(heatedErrorZone);

        if (!isHeatedEnable) {
            currentStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         * Checking the driver seat side.*/
        int driverSide = ClimatePopupUtil.getInstance().getDriverSeatPosition();
        int changedType;
        if ((driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT
                && seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT)
                || (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT
                && seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT)) {
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.DRIVER,
                    isHeatedEnable, isVentedEnable);
            changedType = ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED;
            /*
             * Handling the error status for opened popup.*/
            if (getIsSupported(changedType)) {
                mClimatePopUpManager.updateDriverSeatVentedStatus(currentStatus);
            }
        } else {
            updateSeatStatusBar(HvacServiceInterfaceConstants.TempZone.PASSENGER,
                    isHeatedEnable, isVentedEnable);
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED;
            /*
             * Handling the error status for opened popup.*/

            if (getIsSupported(changedType)) {
                mClimatePopUpManager.updatePsgSeatVentedStatus(currentStatus);
            }
        }

        TraceLog.log(ClimatePopUpConstant.TAG, "Comfort Error update "
                + currentStatus + " " + isVentedEnable + "Heated enable : " + isHeatedEnable);
    }

    /**
     * @brief This interface notify the change in vented sat status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyVentedSeatWorkingStatus(boolean isWorking) {
        //Already updated in heated working status update.
    }


    /**
     * @brief This interface notify the change in vented seat to Status bar only.
     * @param seatZone         : seat zone.
     * @param ventedSeatStatus : value of the status.
     */
    @Override
    public void notifyStatusBarVentedSeatStatus(int seatZone, int ventedSeatStatus) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Vented seat zone :"
                + seatZone + "Status : " + ventedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone) || isSeatPopupNotAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            updateVentedLeftSeat(ventedSeatStatus, isHeatedEnable, isVentedEnable, false);
        } else {
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            updateVentedRightSeat(ventedSeatStatus, isHeatedEnable, isVentedEnable, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated seat status to status Bar only.
     * @param seatZone         : seat zone.
     * @param heatedSeatStatus : Value of the status.
     */
    @Override
    public void notifyStatusBarHeatedSeatStatus(int seatZone, int heatedSeatStatus) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Heated seat zone :"
                + seatZone + "Status data : " + heatedSeatStatus);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, "Heated seat zone :"
                + seatZone + "Status value : " + heatedSeatStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(seatZone) || isSeatPopupNotAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + seatZone);
        }

        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
            updateLeftHeatedSeat(heatedSeatStatus, isHeatedEnable, isVentedEnable, false);
        } else {
            boolean isHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
            boolean isVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
            updateRightHeatedSeat(heatedSeatStatus, isHeatedEnable, isVentedEnable, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the when alternate rear blower is available.
     */
    @Override
    public void notifyAlternateRearBlowerAvailability() throws StatusUpdateException {
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_ALTERNATE_REAR_BLOWER_AVAILABILITY);
        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if (!isAllowed() || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }
        mClimatePopUpManager.openRearComfortActivationPopup();

    }

    /**
     * @breif Method to update the left seat vented status.
     * @param ventedSeatStatus Status of the heat.
     */
    private void updateVentedLeftSeat(int ventedSeatStatus, boolean isHeatedEnable,
                                      boolean isVentedEnable, boolean isPopupUpdate) {
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "updateVentedLeftSeat"
                + ventedSeatStatus + ":" + isHeatedEnable + ":" + isVentedEnable + ":" + isPopupUpdate);
        int statusBarZone;
        boolean isDriverSide;
        int popupSide;
        int changedType;
        if (ClimatePopupUtil.getInstance().getDriverSeatPosition()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isDriverSide = true;
            popupSide = ComfortSeatServiceConstants.DriverSide.LEFT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED;
        } else {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isDriverSide = false;
            popupSide = ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED;
        }
        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_CPC_UPDATE_LEFT_VENTED_SEAT, isDriverSide);
        /*
         * Updating to status bar.*/
        updateSeatStatusBar(statusBarZone, isHeatedEnable, isVentedEnable);

        /*
         * Checking and opening the popup or updating the popup.*/
        if (isPopupUpdate) {
            if (isDriverSide) {
                if (getIsSupported(changedType)) {
                    mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_CPC_UPDATE_DRIVER_SEAT_VENTED_POPUP);
                    mClimatePopUpManager.updateDriverSeatVentedStatus(ventedSeatStatus);
                } else if (isVentedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "openDrvComfortPopUp");
                    mClimatePopUpManager.openDrvComfortPopUp(popupSide, changedType,
                            ventedSeatStatus, isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            } else {
                if (getIsSupported(changedType)) {
                    mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_CPC_UPDATE_PSR_SEAT_VENTED_POPUP);
                    mClimatePopUpManager.updatePsgSeatVentedStatus(ventedSeatStatus);
                } else if (isVentedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "openPsgComfortPopUp");
                    mClimatePopUpManager.openPsgComfortPopUp(popupSide, changedType, ventedSeatStatus,
                            isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            }
        }
    }

    /**
     * @breif Method to update the right seat vented status.
     * @param ventedSeatStatus Status of the heat.
     */
    private void updateVentedRightSeat(int ventedSeatStatus, boolean isHeatedEnable,
                                       boolean isVentedEnable, boolean isPopupUpdate) {
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "updateVentedRightSeat"
                + ventedSeatStatus + ":" + isHeatedEnable + ":" + isVentedEnable + ":" + isPopupUpdate);
        int statusBarZone;
        boolean isDriverSide;
        int popupSide;
        int changedType;
        if (ClimatePopupUtil.getInstance().getDriverSeatPosition()
                == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isDriverSide = true;
            popupSide = ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED;
        } else {
            statusBarZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isDriverSide = false;
            popupSide = ComfortSeatServiceConstants.DriverSide.LEFT_SIDE;
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED;
        }

        /*
         * Updating to status bar.*/
        updateSeatStatusBar(statusBarZone, isHeatedEnable, isVentedEnable);

        /*
         * Checking and opening the popup or updating the popup.*/
        if (isPopupUpdate) {
            if (isDriverSide) {
                if (getIsSupported(changedType)) {
                    mClimatePopUpManager.updateDriverSeatVentedStatus(ventedSeatStatus);
                } else if (isVentedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "openDrvComfortPopUp");
                    mClimatePopUpManager.openDrvComfortPopUp(popupSide, changedType,
                            ventedSeatStatus, isControlPopupInScreen());
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            } else {
                if (getIsSupported(changedType)) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "update right vent popup");
                    mClimatePopUpManager.updatePsgSeatVentedStatus(ventedSeatStatus);
                } else if (isVentedEnable && (mUtil.isPNetArchitecture()
                    || ClimatePopupUtil.getInstance().isWlScreen(mContext))
                        && isFromSetWidgetAllowed()) {
                    mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_VENTED_SEAT_STATE, "openPsgComfortPopUp");
                    mClimatePopUpManager.openPsgComfortPopUp(popupSide, changedType,
                            ventedSeatStatus, isControlPopupInScreen());
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Open right vent popup");
                } else {
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, NOT_EXPECTED_VALUE);
                }
            }
        }
    }


    /**
     * @brief This interface notify the change in heated steering status.
     * @param heatedSteeringStatus : status value.
     * @param isPopupRequired : Value to show popup.
     */
    @Override
    public void notifyHeatedSteeringStatus(int heatedSteeringStatus,
                                           boolean isPopupRequired) throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "HeatedSteering status :"
                + heatedSteeringStatus);

        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_STEERING_STATE, "HeatedSteering status :"
                + heatedSteeringStatus);

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL)) {
            mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_STEERING_STATE,
                    "checkComfortAvailability not available");
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + " Heated wheel ");
        }
        boolean isEnable = checkStaringEnableStatus();

        /*Updating to the status bar. */
        updateHeatedSteeringStatusBar(heatedSteeringStatus, isEnable);

        boolean showPopup =  (!(isSeatPopupNotAllowed() || isPopupNotAllowed()) && isPopupRequired);

        if (getIsSupported(ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED)) {
            mClimatePopUpManager.updateHeatedSteeringStatus(heatedSteeringStatus);
        } else if (showPopup && isEnable && (mUtil.isPNetArchitecture()
                || ClimatePopupUtil.getInstance().isWlScreen(mContext))
                && isFromSetWidgetAllowed()) {
            mClimatePopUpManager.openDrvComfortPopUp(ClimatePopupUtil.getInstance().getDriverSeatPosition(),
                    ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED,
                    heatedSteeringStatus, isControlPopupInScreen());
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, "Comfort Heated wheel"
                    + STATUS_NOT_SUPPORTED + isEnable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface notify the change in heated steering status.
     * @param errorStatus : status value.
     */
    @Override
    public void notifyHeatedSteeringErrorStatus(int errorStatus) throws StatusUpdateException {

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkComfortAvailability(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + " Heated wheel ");
        }

        /*
         * Checking working condition and fail status*/
        boolean isEnable = checkStaringEnableStatus();
        int currentStats = mComfortSeatServiceManager.getHeatedSteeringStatus();
        if (!isEnable) {
            currentStats = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }
        updateHeatedSteeringStatusBar(currentStats, isEnable);
        if (getIsSupported(ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED)) {
            mClimatePopUpManager.updateHeatedSteeringStatus(currentStats);
        }
        TraceLog.log(ClimatePopUpConstant.TAG, "Comfort Error update "
                + currentStats + " " + isEnable);
    }

    /**
     * @brief This interface notify the change in vented sat status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyHeatedSteeringWorkingStatus(boolean isWorking) {
        if (isWorking) {
            boolean isHeatedWheelEnable =  checkStaringEnableStatus();
            int heatedWheelStatus = mComfortSeatServiceManager.getHeatedSteeringStatus();
            updateHeatedSteeringStatusBar(heatedWheelStatus, isHeatedWheelEnable);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Working status true");
        } else {
            updateHeatedSteeringStatusBar(ClimatePopUpConstant.DEFAULT_LEVEL_POSITION, false);
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Working status false");
        }
    }

    /**
     * @brief This method checks whether Power status changed
     * @param lastHvacPowerStatus : Last Hvac power status
     * @param newStatus   New status
     * @return Whether power status changed
     */
    private boolean isPowerStatusChanged(int lastHvacPowerStatus, int newStatus) {
        /* Show Climate power status popup only if status change occurred,
             Or mode changed happened.*/
        boolean isPowerStatusChanged
                = (lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA)
                && (newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN);

        if (!isPowerStatusChanged) {
            isPowerStatusChanged
                    = (lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                    || lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                    || lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                    || lastHvacPowerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN)
                    && (newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                    || newStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA);
        }

        return isPowerStatusChanged;
    }

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    @Override
    public void notifyHvacWorkingStatus(boolean isWorking) {
        //Handle HVAC working status.
    }

    /**
     * @breif Method to update the current temp status to the status bar.
     * @param zone Current zone, Driver or passenger.
     * @param index Current index..
     */
    private void updateTempStatusBar(int zone, int index) {
        TraceLog.entryLog();
        try {
            /* Checking feature is available or not, if not then no need to proceed.
             * return.*/
            if (!checkHvacAvailability(zone)) {
                throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
            }

            if (index == ClimatePopUpConstant.INVALID_DATA_VALUE) {
                index = mClimatePopupUtil.getTempIndex(HvacServiceManager.getInstance()
                        .getTemperature(zone));
            }
            int statusZone;
            if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                statusZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            } else {
                statusZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            }
            mStatusUpdater.updateTemp(statusZone, index, isClimateControlOn());
        } catch (StatusUpdateException e) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the seat status in status bra.
     *        Before updating checking for the heated and vented seat status, which is on.
     *        (In reality when heated seat os on, then time vented seat will goes off, Automatically)
     *        and reverse way also. So , we will get notification for the service. One is for vented off
     *       and heated on, or reverse way. Here we are checking whose status is greater, and considering
     *       that one as on, updating that one. before doing all these, we are checking the availability and
     *       enable status, failed status as pre-condition check to go for that and seat side.
     *
     */
    private void updateSeatStatusBar(int zone, boolean heatedEnable, boolean ventedEnable) {
        TraceLog.entryLog();
        boolean isVentedAvailable;
        boolean isHeatedAvailable;
        int heatedSts = ClimatePopUpConstant.DEFAULT_LEVEL_POSITION;
        int ventedSts = ClimatePopUpConstant.DEFAULT_LEVEL_POSITION;
        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            isHeatedAvailable = checkComfortAvailability(mClimatePopupUtil
                    .getDrvHeatedSeatConstant());
            isVentedAvailable = checkComfortAvailability(mClimatePopupUtil
                    .getDrvVentedSeatConstant());
            heatedSts = mComfortSeatServiceManager
                    .getHeatedSeatStatus(mClimatePopupUtil.getDrvHeatedSeatConstant());
            ventedSts = mComfortSeatServiceManager
                    .getVentedSeatStatus(mClimatePopupUtil.getDrvVentedSeatConstant());
        } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
            isHeatedAvailable = checkComfortAvailability(mClimatePopupUtil
                    .getPsgHeatedSeatConstant());
            isVentedAvailable = checkComfortAvailability(mClimatePopupUtil
                    .getPsgVentedSeatConstant());
            heatedSts = mComfortSeatServiceManager
                    .getHeatedSeatStatus(mClimatePopupUtil.getPsgHeatedSeatConstant());
            ventedSts = mComfortSeatServiceManager
                    .getVentedSeatStatus(mClimatePopupUtil.getPsgVentedSeatConstant());
        } else {
            isHeatedAvailable = false;
            isVentedAvailable = false;
        }

        /*
         * Check which one is available.*/
        if (isHeatedAvailable && isVentedAvailable) {
            handleBothCase(zone, heatedSts, ventedSts, heatedEnable, ventedEnable);
        } else if (isHeatedAvailable) {
            updateHeatedStatus(zone, heatedSts, heatedEnable);
        } else if (isVentedAvailable) {
            updateVentedStatus(zone, ventedSts, ventedEnable);
        } else if (!isHeatedAvailable && !isVentedAvailable) {
            mStatusUpdater.updateSeatNotAvailable(zone);
        } else {
            TraceLog.log(Log.WARN, "Status update", "Seat Feature not available " + zone);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to handle the both available case cinario.
     * @param zone Current zone, driver or passenger.
     * @param heatedSts Current heated seat status.
     * @param ventedSts Current vented seat status.
     * @param heatedEnable Heated seat enable status.
     * @param ventedEnable Vented seat enable status.
     */
    private void handleBothCase(int zone, int heatedSts, int ventedSts,
                                boolean heatedEnable, boolean ventedEnable) {
        TraceLog.entryLog();
        if (heatedEnable && ventedEnable || (!heatedEnable && !ventedEnable)) {
            if (ventedSts > heatedSts) {
                updateVentedStatus(zone, ventedSts, ventedEnable);
            } else {
                updateHeatedStatus(zone, heatedSts, heatedEnable);
            }
        } else if (heatedEnable) {
            updateHeatedStatus(zone, heatedSts, heatedEnable);
        } else {
            updateVentedStatus(zone, ventedSts, ventedEnable);
        }
        TraceLog.exitLog();
    }

    /**
     * @param zone Current zone, driver or passenger.
     * @param status Current vented seat status.
     * @param isEnable Vented seat enable status.
     */
    private void updateVentedStatus(int zone, int status, boolean isEnable) {
        TraceLog.entryLog();
        /*
         * Updating off state, Because it is not enable.*/
        if (!isEnable) {
            status = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }
        mStatusUpdater.updateVentedSeat(zone, status);
        TraceLog.exitLog();
    }

    /**
     * @param zone Current zone, driver or passenger.
     * @param status Current heated seat status.
     * @param isEnable Heated seat enable status.
     */
    private void updateHeatedStatus(int zone, int status, boolean isEnable) {
        TraceLog.entryLog();
        /*
         * Updating off state, Because it is not enable.*/
        if (!isEnable) {
            status = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }
        mStatusUpdater.updateHeatedSeat(zone, status);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the headed Steering status in status bar.
     * @param heatedSteeringStatus current heated status.
     * @param  isEnable Updating status enable or not.
     */
    private void updateHeatedSteeringStatusBar(int heatedSteeringStatus, boolean isEnable) {
        TraceLog.entryLog();
        boolean isFeatureAvailable = checkComfortAvailability(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        if (!isFeatureAvailable) {
            TraceLog.log(Log.WARN, "Status update", "Heat Steering "
                    + "Feature not available ");
            mStatusUpdater.handleFeatureNotAvailable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
            return;
        }

        if (isEnable) {
            mStatusUpdater.updateHeatedWheel(heatedSteeringStatus);
        } else {
            /*
             * Updating off state, Because it is not enable.*/
            mStatusUpdater.updateHeatedWheel(ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel all climate pop up.
     */
    @Override
    public void cancelClimatePopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Cancel all popup");
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_CANCEL_POPUP, "Cancel all popup");
        mClimatePopUpManager.cancelPopUp();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the drv and temp view.
     */
    @Override
    public void openStatusClimateOffPopUp(int zone) {

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Climate off pop up");
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_OFF_POPUP,
                "Climate off pop up");
        /*
         *Collecting the driver comfort details  */
        int drvHeatedStatus = getCurrentHeatedSeatStatus(mClimatePopupUtil
                .getDrvHeatedSeatConstant());
        boolean isDrvHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
        if (!isDrvHeatedEnable && drvHeatedStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            drvHeatedStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int drvVentedStatus = getCurrentVentedSeatStatus(mClimatePopupUtil
                .getDrvVentedSeatConstant());
        boolean isDrvVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
        if (!isDrvVentedEnable && drvVentedStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            drvVentedStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int staringStatus = getCurrentSteeringStatus();
        boolean isSteeringEnable = checkStaringEnableStatus();
        if (!isSteeringEnable && staringStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            staringStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         *Collecting the passenger comfort details  */
        int psgHeatedSeat = getCurrentHeatedSeatStatus(mClimatePopupUtil
                .getPsgHeatedSeatConstant());
        boolean isPsgrHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
        if (!isPsgrHeatedEnable && psgHeatedSeat != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            psgHeatedSeat = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int psgVentedSeat = getCurrentVentedSeatStatus(mClimatePopupUtil
                .getPsgVentedSeatConstant());
        boolean isPsgrVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
        if (!isPsgrVentedEnable && psgVentedSeat != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            psgVentedSeat = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         *Collecting the comfort status details  */
        int heatedLevel = mComfortSeatServiceManager
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        int ventedLevel = mComfortSeatServiceManager
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        int staringLevel = mComfortSeatServiceManager.getHeatedSteeringWheelLevel();
        int drvSide = mComfortSeatServiceManager.getSeatDriverSide();

        /* Method to get the current sync status.*/
        int syncStatus = getCurrentSyncStatus();
        boolean psgTempAvail = checkHvacAvailability(HvacServiceInterfaceConstants
                .FeatureKind.PASS_TEMP_CTRL);

        String msg = "Heated seat level : " + heatedLevel
                + " Vented seat level : " + ventedLevel + "Staring level : " + staringLevel
                + "Drv : " + drvHeatedStatus + ":" + drvVentedStatus + ":" + staringStatus
                + "Psg Details : " + psgHeatedSeat + ":" + psgVentedSeat + ", syncStatus :"
                + syncStatus + ", zone :" + zone + ", psgTempAvail :" + psgTempAvail;
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, msg);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_COMFORT_OFF_DETAILS_POPUP, msg);

        mClimatePopUpManager.openStatusClimateOffPopUp(drvSide, heatedLevel,
                ventedLevel, staringLevel, drvHeatedStatus, drvVentedStatus, staringStatus,
                psgHeatedSeat, psgVentedSeat, syncStatus, zone, psgTempAvail);
    }

    /**
     * @breif Method to open the climate temp view on the given
     *        temp zone.
     * @param zone for the zone where temp pop up will appear, (Driver or passenger).
     * @param isHardkey : flag to check call is from hard key or from status bar.
     */
    @Override
    public void openClimateTempView(int zone, boolean isHardkey) {
        TraceLog.entryLog();

        /*
         * Method to get the current sync status.*/
        int syncStatus = getCurrentSyncStatus();

        /*
         * Method to get the current drv temp index.*/
        int psgTemp = getCurrentTempIndex(HvacServiceInterfaceConstants
                .FeatureKind.PASS_TEMP_CTRL);

        int drvSide = mComfortSeatServiceManager.getTempDriverSide();

        /*
         * Method to get the current drv temp index.*/
        int drvTemp = getCurrentTempIndex(HvacServiceInterfaceConstants
                .FeatureKind.DRIVER_TEMP_CTRL);
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Status ClimateTempView zone"
                + zone + "Sync : " + syncStatus + " DrvTemp : " + drvSide + " Psg Temp : " + psgTemp);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TEMP_VIEW_POPUP,
                "Status ClimateTempView zone" + zone + "Sync : " + syncStatus
                        + " DrvTemp : " + drvSide + " Psg Temp : " + psgTemp);

        if (syncStatus == HvacServiceInterfaceConstants.SyncStatus.ON && isHardkey) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Status ClimateTempView sync ON");
            // CACDF-95398 - Need to show driver side temperature popup when sync is ON.
            mClimatePopUpManager.openDrvTempPopUp(drvSide, drvTemp, syncStatus);
        } else {
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openDrvTempPopUp called");
                mClimatePopUpManager.openDrvTempPopUp(drvSide, drvTemp, syncStatus);
            } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openPsgTempPopUp called");
                mClimatePopUpManager.openPsgTempPopUp(drvSide, psgTemp, syncStatus);
            } else {
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG,
                        "NOT EXPECTED VALUE : " + zone);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to open the climate temp view on the given
     *        temp zone.
     * @param zone Current driver zone.
     */
    @Override
    public void openComfortDetailsPager(int zone) {
        TraceLog.entryLog();
        /*
         * Method to get the current sync status.*/
        int syncStatus = getCurrentSyncStatus();

        /*
         *Collecting the driver comfort details  */
        int drvHeatedStatus = getCurrentHeatedSeatStatus(mClimatePopupUtil
                .getDrvHeatedSeatConstant());
        boolean isDrvHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS);
        if (!isDrvHeatedEnable && drvHeatedStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            drvHeatedStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int drvVentedStatus = getCurrentVentedSeatStatus(mClimatePopupUtil
                .getDrvVentedSeatConstant());
        boolean isDrvVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS);
        if (!isDrvVentedEnable && drvVentedStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            drvVentedStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int staringStatus = getCurrentSteeringStatus();
        boolean isSteeringEnable = checkStaringEnableStatus();
        if (!isSteeringEnable && staringStatus != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            staringStatus = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         *Collecting the passenger comfort details  */
        int psgHeatedSeat = getCurrentHeatedSeatStatus(mClimatePopupUtil
                .getPsgHeatedSeatConstant());
        boolean isPsgrHeatedEnable = checkHeatedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS);
        if (!isPsgrHeatedEnable && psgHeatedSeat != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            psgHeatedSeat = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        int psgVentedSeat = getCurrentVentedSeatStatus(mClimatePopupUtil
                .getPsgVentedSeatConstant());
        boolean isPsgrVentedEnable = checkVentedSeatEnableStatus(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS);
        if (!isPsgrVentedEnable && psgVentedSeat != ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            psgVentedSeat = ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS;
        }

        /*
         *Collecting the comfort status details  */
        int heatedLevel = mComfortSeatServiceManager.getHeatedSeatLevel(zone);
        int ventedLevel = mComfortSeatServiceManager.getVentedSeatLevel(zone);
        int staringLevel = mComfortSeatServiceManager.getHeatedSteeringWheelLevel();
        int drvSide = mComfortSeatServiceManager.getSeatDriverSide();
        int tempZone = mComfortSeatServiceManager.getTempDriverSide();

        /*
         * Method to get the current drv temp index.*/
        int drvTemp = getCurrentTempIndex(HvacServiceInterfaceConstants
                .FeatureKind.DRIVER_TEMP_CTRL);
        /*
         * Method to get the current drv temp index.*/
        int psgTemp = getCurrentTempIndex(HvacServiceInterfaceConstants
                .FeatureKind.PASS_TEMP_CTRL);

        String msg = "Zone : " + zone + "DrvTemp : "
                + drvTemp + "PsgTemp : " + psgTemp + "Heated seat level : " + heatedLevel
                + " Vented seat level : " + ventedLevel + "Staring level : " + staringLevel
                + "Drv : " + drvHeatedStatus + ":" + drvVentedStatus + ":" + staringStatus
                + "Psg Details : " + psgHeatedSeat + ":" + psgVentedSeat + "temp zone" + tempZone;
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, msg);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_COMFORT_DETAILS_POPUP, msg);

        if (drvHeatedStatus == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE
                && drvVentedStatus == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE
                && staringStatus == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            openClimateTempView(zone, true);
        } else {
            // CACDF-102571 - If sync is enabled or not , DRV temp popup will be
            // displayed on touching DRV temperature in status bar.
            // PSR temp popup will display while touching PSR temperature in status bar.
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openStatusDriverDetailsPopUp called");
                if (tempZone == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    mClimatePopUpManager.openStatusDriverDetailsPopUp(drvSide, drvTemp, syncStatus,
                            heatedLevel, ventedLevel, staringLevel,
                            drvHeatedStatus, drvVentedStatus, staringStatus);
                } else {
                    mClimatePopUpManager.openStatusDriverDetailsPopUp(drvSide, psgTemp, syncStatus,
                            heatedLevel, ventedLevel, staringLevel,
                            drvHeatedStatus, drvVentedStatus, staringStatus);
                }

            } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openStatusPsgDetailsPopUp called");
                if (tempZone == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    mClimatePopUpManager.openStatusPsgDetailsPopUp(drvSide, psgTemp, syncStatus, heatedLevel,
                            ventedLevel, psgHeatedSeat, psgVentedSeat,
                            staringLevel, staringStatus);
                } else {
                    mClimatePopUpManager.openStatusPsgDetailsPopUp(drvSide, drvTemp, syncStatus, heatedLevel,
                            ventedLevel, psgHeatedSeat, psgVentedSeat,
                            staringLevel, staringStatus);
                }
            } else {
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "NOT EXPECTED VALUE " + zone);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Comfort completed.
     */
    @Override
    public void notifyComfortAvailabilityComplete() {
        TraceLog.log(ClimatePopUpConstant.TAG, "Updating comfort status bar");
        new Handler(Looper.getMainLooper())
                .postDelayed(() -> {
                    notifyHeatedSeatWorkingStatus(mComfortSeatServiceManager
                            .getHeatedSeatWorkingCondition());
                    notifyVentedSeatWorkingStatus(mComfortSeatServiceManager
                            .getVentedSeatWorkingCondition());
                    notifyHeatedSteeringWorkingStatus(mComfortSeatServiceManager
                            .getHeatedSteeringWorkingCondition());
                }, ClimatePopUpConstant.INITIAL_STATUS_UPDATE_WAIT_TIME);
    }

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    @Override
    public void onStatusTempChanged(int zone, int temp) throws StatusUpdateException {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Temp change zone:"
                + zone + "Index value : " + temp);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TEMP_STATE, "Temp change zone:"
                + zone + "Index value : " + temp);
        int changedType;
        int popupZone;
        boolean isRear;

        if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.DRIVER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.PASSENGER;
            isRear = false;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_LEFT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_LEFT;
            isRear = true;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL) {
            changedType = ClimatePopUpConstant.ValueType.REAR_RIGHT_TEMP_CHANGED;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_RIGHT;
            isRear = true;
        } else if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE) {
            changedType = ClimatePopUpConstant.ValueType.REAR_ZONE_TEMPERATURE;
            popupZone = HvacServiceInterfaceConstants.TempZone.REAR_LEFT;
            isRear = true;
        } else {
            /*Not supported type return.*/
            throw new StatusUpdateException("Not supported zone : " + zone);
        }

        /*
         * Checking feature is available or not, if not then no need to proceed.
         * return.*/
        if (!checkHvacAvailability(zone)) {
            throw new StatusUpdateException(FEATURE_NOT_AVAILABLE + zone);
        }

        /*
         * If change is from rear tab then no need to update to status bar.*/
        if (!isRear) {
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "!isRear");
            updateTempStatusBar(zone, temp);
        } else {
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "isRear");
        }
        /*
         * Checking all the precondition to open popup is available and allowed.
         * if not then no need to show the popup and return.*/
        if ((!isStatusBarPopup() && !isAllowed()) || isPopupNotAllowed()) {
            throw new StatusUpdateException(POPUP_NOT_SUPPORTED);
        }

        /*
         *If current open popup support the change the update the change there*/
        if (getIsSupported(changedType)) {
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "isSupported true");
            mClimatePopUpManager.updateTemperature(popupZone, temp, true);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the change type supported for the last opened pop up , if it is not
     *        yet closed.
     * @param changeType Type of change from hard control.
     * @return Boolean
     */
    private boolean getIsSupported(int changeType) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "mClimatePopUpManager.getLastLaunchedPopUp()  :"
                + mClimatePopUpManager.getLastLaunchedPopUp());
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                "Data change supported type :" + changeType);


        boolean isSupported = false;
        if (mClimatePopUpManager.getLastLaunchedPopUp() != null) {
            isSupported = mClimatePopUpManager.getLastLaunchedPopUp()
                    .isSupportedValueType(changeType);
        }
        mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                "Data change supported type :" + changeType + "isSupported:" + isSupported);
        TraceLog.exitLog();

        return isSupported;
    }

    /**
     * @brief Method to check is allowed or not.
     * @return allowed or not.
     */
    private boolean isAllowed() {
        TraceLog.exitLog();
        boolean isAllowed = false;
        boolean isScreenState;
        if (mClimatePopUpManager.isScreenOff()) {
            isScreenState = false;
        } else {
            isScreenState = mIsClimateInForGround;
        }
        isAllowed = !isScreenState && !ClimateCallProperty
                .getInstance().isPopupInitialCall();
        TraceLog.exitLog();

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, SHOWING_CLIMATE_POPUP_STATUS
                + isAllowed);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_SHOWING_STATUS,
                SHOWING_CLIMATE_POPUP_STATUS + isAllowed + ", mIsClimateInForGround " + mIsClimateInForGround
                        + ", isPopupInitialCall " + ClimateCallProperty.getInstance().isPopupInitialCall()
                        + ", isScreenOff " + mClimatePopUpManager.isScreenOff());

        return isAllowed;
    }

    /**
     * @brief Method to check is allowed or not.
     * @return allowed or not.
     */
    private boolean isFromClimateWidgetAllowed() {
        // Popup need to be displayed when comfort widget is added and HU is in screen Off state.
        //boolean isNotInitialCall = !ClimateCallProperty.getInstance().isPopupInitialCall();
        boolean isAllowed;
        boolean isWidgetVisible = HvacServiceManager.getInstance().getClimateWidgetVisibility();
        boolean isAllowedScreenState;
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "isFromClimateWidgetAllowed isWidgetVisible : " + isWidgetVisible
                        + "mIsClimateInForGround : " + mIsClimateInForGround + " isScreenOff "
                        + mClimatePopUpManager.isScreenOff());

        if (mClimatePopUpManager.isScreenOff()) {
            isAllowedScreenState = true;
            mIsRearInForGround = false;
        } else if (!mClimatePopUpManager.isScreenOff()
                && !mIsClimateInForGround && !isWidgetVisible) {
            isAllowedScreenState = true;
        } else {
            isAllowedScreenState = false;
        }
        isAllowed = isAllowedScreenState && !ClimateCallProperty
                .getInstance().isPopupInitialCall();

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "isFromClimateWidgetAllowed isAllowed : " + isAllowed);
        TraceLog.exitLog();
        return isAllowed;
    }

    /**
     * @brief Method to check is allowed or not.
     * @return allowed or not.
     */
    private boolean isFromSetWidgetAllowed() {
        // Seat Popup need to be displayed when comfort widget is added and HU is in screen Off state.
        boolean status;
        boolean isSeatWidgetVisible = ComfortSeatServiceManager.getInstance()
                .getSeatWidgetVisibility();
        boolean isAllowedScreenState;
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "isFromSeatWidgetAllowed isWidgetVisible : " + isSeatWidgetVisible
                        + "mIsClimateInForGround : " + mIsClimateInForGround + " isScreenOff "
                        + mClimatePopUpManager.isScreenOff());
        if (mClimatePopUpManager.isScreenOff()) {
            isAllowedScreenState = true;
        } else if (!mClimatePopUpManager.isScreenOff() && !isSeatWidgetVisible) {
            isAllowedScreenState = true;
        } else {
            isAllowedScreenState = false;
        }
        status = isAllowedScreenState && !ClimateCallProperty
                .getInstance().isPopupInitialCall();

        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "isFromClimateWidgetAllowed isAllowed : " + status);
        return status;
    }

    /**
     * @brief Method to check is allowed or not.
     * @return allowed or not.
     */
    private boolean isSeatPopupNotAllowed() {
        boolean isAllowed = ClimateCallProperty
                .getInstance().isPopupInitialCall();
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                "isSeatPopupNotAllowed: " + isAllowed);
        return isAllowed;
    }

    /**
     * @brief Method to check is allowed or not.
     * @return allowed or not.
     */
    private boolean isComfortAllowed() {
        TraceLog.exitLog();
        boolean isAllowed;
        isAllowed = !ClimateCallProperty.getInstance().isPopupInitialCall();
        TraceLog.exitLog();

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, SHOWING_CLIMATE_POPUP_STATUS
                + isAllowed);
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_POPUP_SHOWING_STATUS,
                SHOWING_CLIMATE_POPUP_STATUS + isAllowed);

        return isAllowed;
    }

    /**
     * @breif Method to check the feature availability.
     * @return Available or not.
     */
    private boolean checkHvacAvailability(int featureId) {
        TraceLog.entryLog();
        boolean isAvailable = false;
        for (HvacSubfunction details : HvacServiceManager.getInstance().getHvacSubfunction()) {
            if (details.getFunctionType() == featureId) {
                isAvailable = details.getAvailabilityStatus();
                break;
            }
        }
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    private boolean checkComfortAvailability(int featureId) {
        boolean isAvailable = false;
        for (ComfortFeature details : mComfortSeatServiceManager.getComfortFeatureAvailability()) {
            if (details.getFeatureKind() == featureId) {
                isAvailable = details.getAvailabilityStatus();
                break;
            }
        }
        return isAvailable;
    }

    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    private boolean checkHeatedSeatEnableStatus(int zone) {
        boolean isEnable;
        isEnable = mComfortSeatServiceManager.getHeatedSeatWorkingCondition() && mComfortSeatServiceManager
                .getHeatedSeatErrorStatus(zone) == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                " checkHeatedSeatEnableStatus" + mComfortSeatServiceManager.getHeatedSeatWorkingCondition() + ":"
                        + mComfortSeatServiceManager.getHeatedSeatErrorStatus(zone));
        return isEnable;
    }

    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    private boolean checkVentedSeatEnableStatus(int zone) {
        boolean isEnable;
        isEnable = mComfortSeatServiceManager.getVentedSeatWorkingCondition() && mComfortSeatServiceManager
                .getVentedSeatErrorStatus(zone) == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                " checkVentedSeatEnableStatus" + mComfortSeatServiceManager.getVentedSeatWorkingCondition()
                        + ":" + mComfortSeatServiceManager.getVentedSeatErrorStatus(zone));
        return isEnable;
    }

    /**
     * @brief Method to  check the feature is enable or not.
     * @return True or false.
     */
    private boolean checkStaringEnableStatus() {
        boolean isEnable;
        isEnable = mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()
                && mComfortSeatServiceManager.getHeatedSteeringErrorStatus()
                == ClimatePopUpConstant.FAIL_STATUS_NOT_PRESENT;
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_TYPE_SUPPORTED_POPUP,
                " checkStaringEnableStatus" + mComfortSeatServiceManager.getHeatedSteeringWorkingCondition() + ":"
                        + mComfortSeatServiceManager.getHeatedSteeringErrorStatus());
        return isEnable;
    }

    /**
     * @breif Method to get control popup in screen.
     * @return Method will return control popup is in screen or not.
     */
    private boolean isControlPopupInScreen() {
        boolean isInScreen;
        isInScreen = mIsClimateInForGround && ClimateCallProperty
                .getInstance().showInScreen();
        return isInScreen;
    }

    /**
     * @brief Method to get the temp index
     * @param zone Temp zone.
     * @return Temp index value.
     */
    private int getCurrentTempIndex(int zone) {
        int tempIndex;
        if (checkHvacAvailability(zone)) {
            tempIndex = mClimatePopupUtil.getTempIndex(HvacServiceManager.getInstance()
                    .getTemperature(zone));
            if (tempIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE) {
                tempIndex = ClimatePopUpConstant.CLIMATE_TEMP_MIN_VALUE;
            }
        } else {
            tempIndex = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }
        return tempIndex;
    }

    /**
     * @brief Method to get the current sync status
     * @return Current sync status.
     */
    public int getCurrentSyncStatus() {
        int syncStatus;
        if (checkHvacAvailability(HvacServiceInterfaceConstants.FeatureKind.SYNC)) {
            syncStatus = HvacServiceManager.getInstance()
                    .getSyncStatus(HvacServiceInterfaceConstants.FeatureKind.SYNC);
        } else {
            syncStatus = ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE;
        }
        return syncStatus;
    }

    /**
     * @brief Method to get heated seat status
     * @param zone Current seat zone.
     * @return seat status.
     */
    private int getCurrentHeatedSeatStatus(int zone) {
        int heatedStatus;
        if (checkComfortAvailability(zone)) {
            heatedStatus = mComfortSeatServiceManager.getHeatedSeatStatus(zone);
        } else {
            heatedStatus = ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE;
        }
        return heatedStatus;
    }

    /**
     * @brief Method to get the vented seat status
     * @param zone Current seat zone.
     * @return seat status.
     */
    private int getCurrentVentedSeatStatus(int zone) {
        int ventedStatus;
        if (checkComfortAvailability(zone)) {
            ventedStatus = mComfortSeatServiceManager.getVentedSeatStatus(zone);
        } else {
            ventedStatus = ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE;
        }
        return ventedStatus;
    }

    /**
     * @brief Method to get the steering status
     * @return seat status.
     */
    private int getCurrentSteeringStatus() {
        int staringStatus;
        if (checkComfortAvailability(ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL)) {
            staringStatus = mComfortSeatServiceManager.getHeatedSteeringStatus();
        } else {
            staringStatus = ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE;
        }
        return staringStatus;
    }

    /**
     * @brief Method to check whether currently showing popup is statusbar popup or not
     * @return popup displayType.
     */
    public boolean isOpenedStatusBarOffPopup() {
        TraceLog.entryLog();
        boolean isStatusBarOffPopup = false;
        if (mClimatePopUpManager.getLastLaunchedPopUp() != null) {
            isStatusBarOffPopup = mClimatePopUpManager.getLastLaunchedPopUp().getPopUpType()
                    == ClimatePopUpConstant.PopupType.DRIVER_PASSENGER_TEMP_SEAT_OFF;
        }
        TraceLog.exitLog();
        return isStatusBarOffPopup;
    }


    /**
     * @brief Method to check whether currently showing popup is statusbar popup or not
     * @return popup displayType.
     */
    public boolean isStatusBarPopup() {
        TraceLog.entryLog();
        boolean isStatusBarPopup = false;
        if (mClimatePopUpManager.getLastLaunchedPopUp() != null) {
            isStatusBarPopup = mClimatePopUpManager.getLastLaunchedPopUp().getPopupDisplayType()
                    == ClimatePopUpConstant.PopupDisplayType.STATUS_POPUP;
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "isStatusBarPopup :" + isStatusBarPopup);
        return isStatusBarPopup;
    }

    /**
     * @brief Method to check whether currently showing popup is Seat statusbar popup or not
     * @return true if popup is statatubar popup .
     */
    public boolean isSeatStatusBarPopup() {
        TraceLog.entryLog();
        boolean isStatusBarPopup = false;
        if (mClimatePopUpManager.getLastLaunchedPopUp() != null) {
            isStatusBarPopup = (mClimatePopUpManager.getLastLaunchedPopUp().getPopupId()
                    == ClimatePopUpConstant.PopupId.STATUS_DRV_PSG_TEMP_AND_SEAT
                    || mClimatePopUpManager.getLastLaunchedPopUp().getPopupId()
                    == ClimatePopUpConstant.PopupId.STATUS_PSG_TEMP_AND_SEAT
                    || mClimatePopUpManager.getLastLaunchedPopUp().getPopupId()
                    == ClimatePopUpConstant.PopupId.STATUS_DRV_TEMP_AND_SEAT
                    || mClimatePopUpManager.getLastLaunchedPopUp().getPopupId()
                    == ClimatePopUpConstant.PopupId.STATUS_DRV_TEMP_SEAT_OFF);
        }
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "isStatusBarPopup :" + isStatusBarPopup);
        TraceLog.exitLog();
        return isStatusBarPopup;
    }

    /**
     * @brief Method to get the ignition status.
     * @param ignStatus : OperationModeStatus.
     */
    public void notifyCurrentIgnitionStatus(boolean ignStatus) {
        TraceLog.log(Log.INFO, "ClimatePopup", "Ignition Off Status: " + ignStatus);
    }

    /**
     * @brief Method to get the ignition status.
     * @param systemStateStatus : OperationModeStatus.
     */
    public void notifyCurrentSystemStateStatus(boolean systemStateStatus) {
        TraceLog.log(Log.INFO, "ClimatePopup", "Ignition Off Status: " + systemStateStatus);
        if (systemStateStatus) {
            ClimateCallProperty.getInstance().resetTimerDuringIgnition();
        }
    }

    /**
     * @brief Method to set statusbar action id of the popup
     * @param actionId : Action id of the statusbar popup
     */
    public void setStatusbarActionId(int actionId) {
        TraceLog.entryLog();
        mStatubarActionId = actionId;
        TraceLog.exitLog();
    }

    /**
     * @breif Method to check the HVAC control status is on or not.
     * @return True if on or else false.
     */
    public boolean isClimateControlOn() {
        TraceLog.entryLog();
        boolean status;
        status = mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN;
        TraceLog.exitLog();
        return status;
    }

    /**
     * @breif Method to check the HVAC control status is Auto or not.
     * @return True if on or else false.
     */
    private boolean isClimateControlAutoOn() {
        boolean status;
        status = mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || mHvacControlStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN;
        return status;
    }

    /**
     * @breif Method to check the Ignition cycle performed.
     * @return True if ignition cycle performed or else false.
     */
    private boolean isPopupNotAllowed() {
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_POPUP_ALLOWED_STATUS,
                "isPopupNotAllowed AppStatus " + VehiclePwrManager.getInstance().onAppStopReceived() + " isSplash "
                        + IsmManager.getInstance().isSplashScreen() + " Feature avail " + !isFeatureAvailable());
        TraceLog.log(Log.WARN, "ClimatePopup", "isPopupNotAllowed AppStatus "
                + VehiclePwrManager.getInstance().onAppStopReceived() + " isSplash "
                + IsmManager.getInstance().isSplashScreen()  + " Feature avail " + isFeatureAvailable()
                + " IsmManager.getInstance().isValidSystemState() " + IsmManager.getInstance().isValidSystemState());
        return (VehiclePwrManager.getInstance().onAppStopReceived()
                || IsmManager.getInstance().isSplashScreen() || !isFeatureAvailable()
                || !IsmManager.getInstance().isValidSystemState());
    }

    /**
     * @breif Method to check the availability of feature from FeatureSetService.
     * @return True if feature available or else false.
     */
    private boolean isFeatureAvailable() {
        return FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(
                HvacServiceInterfaceConstants.FeatureKind.COMFORT);
    }

    /**
     * @breif Method to handle the action created from the status bar
     * @param actionId Current action id.
     */
    private void manageStatusPopup(int actionId) {
        switch (actionId) {
            case ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP:
                if (ClimatePopupUtil.getInstance().getTempDriverSide()
                        == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    if (ComfortSeatServiceManager.getInstance().getDrvAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP DT openComfortDetailsPager");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);

                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "MSP DT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.DRIVER, false);
                    }
                } else {
                    if (ComfortSeatServiceManager.getInstance().getPsgAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP DT openComfortDetailsPager RHD");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);

                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "MSP DT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.DRIVER, false);
                    }
                }
                break;

            case ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP:
                if (ClimatePopupUtil.getInstance().getTempDriverSide()
                        == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    if (ComfortSeatServiceManager.getInstance().getPsgAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openComfortDetailsPager");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.PASSENGER, false);
                    }
                } else {
                    if (ComfortSeatServiceManager.getInstance().getDrvAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openComfortDetailsPager RHD");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.PASSENGER, false);
                    }
                }
                break;
            case ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT:
                openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                break;

            case ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT:
                openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                break;

            case ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT:
                if (ClimatePopupUtil.getInstance().getDriverSide() == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP SW openComfortDetailsPager");
                    ClimatePopUpController.getInstance()
                            .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                } else {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP SW openComfortDetailsPager");
                    ClimatePopUpController.getInstance()
                            .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                }
                break;

            default:
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG,
                        "Action not supported : " + actionId);
        }
    }

    /**
     * @breif Method to handle the action comfort activation change.
     */
    public void onRearComfortActivationStatusChanged() throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onRearComfortActivationStatusChanged ");
        if (isAltRearBlowerFeatureAvailable()) {
            mClimatePopUpManager.openRearComfortActivationPopup();
        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Feature not available");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to handle the action comfort unlock.
     */
    public void onRearComfortLockStatusChanged() throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onRearComfortLockStatusChanged ");
        if (isAltRearBlowerFeatureAvailable()) {
            mClimatePopUpManager.openRearComfortUnlockPopup();
        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Feature not available");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to handle the action created from the rear comfort popup.
     */
    public void onRearClimateStatusChanged() throws StatusUpdateException {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onRearClimateStatusChanged ");
        if (isAltRearBlowerFeatureAvailable()) {
            mClimatePopUpManager.openRearClimateModePopup();
        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Feature not available");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to check the availability of feature from FeatureSetService.
     * @return True if feature available or else false.
     */
    private boolean isAltRearBlowerFeatureAvailable() {
        return FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(
                HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS);
    }

}
