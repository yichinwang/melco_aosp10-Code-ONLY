/**
 * @file ClimatePopUpManager.java
 * @brief ClimatePopUpManager class provides all functionality related to HvacService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupFactory;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModePopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateAlternateRearBlowerPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.DriverNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PassengerNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PopupConfiguration;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatOffPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSyncedPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempAndSeatPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempAndSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavModeWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavSpeedWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavAutoWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavDefrostWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavOffOnWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavTempWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.hvacpopup.ScreenOffHvacPopupManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacDataBuilder;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateDataBuilder;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class to manage the climate pop up, Handel the popup updater
 */
public class ClimatePopUpManager {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "ClimatePopUpManager";

    /**
     * Display time showing in 5 sec.
     */
    public static final int STATUS_RA_DEFAULT_DISPLAY_TIME = 5;

    /**
     * Instance of the class reference
     */
    private static ClimatePopUpManager sClimatePopUpManager;

    /**
     * Constant for Speed
     */
    private static final String SPEED = "Speed ";

    /**
     * Constant for Showing blower popup
     */
    private static final String SHOWING_BLOWER_POPUP = "Showing blower popup : ";

    /**
     * Constant for Auto state
     */
    private static final String AUTO_STATE = "Auto state : ";

    /**
     * Constant for Def type
     */
    private static final String DEF_TYPE = "Def type :";

    /**
     * Constant for Temp status
     */
    private static final String TEMP_STATUS = "Temp status :";

    /**
     * Constant for Index
     */
    private static final String INDEX = "Index :";

    /**
     * Constant for Blower status
     */
    private static final String BLOWER_STATUS = "Blower status :";

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Instance for the context.
     */
    private Context mContext;

    /**
     * Instance to store the last launched pop up.
     */
    private PopupConfiguration mLastLaunchedPopUp = null;

    /**
     * Member variable to hold the value of popup receipt number.
     */
    private int mReceiptNumber = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of LogUtility.
     */
    private Handler mStatusTempHandler;

    /**
     * Instance of the ScreenOffHvacPopupManager.
     */
    private ScreenOffHvacPopupManager mScreenOffHvacPopupManager;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private PopupControlManager mPopupControlManager;

    /**
     * Instance to store the last launched pop up.
     */
    private PopupConfiguration mPopupInstance = null;

    /**
     * Default constrictor
     */
    ClimatePopUpManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mStatusTempHandler = new StatusTempProgressHandler();
        mScreenOffHvacPopupManager = ScreenOffHvacPopupManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
    }

    /**
     * @return Class reference
     * @breif Method to get the instance of the ClimatePopUpManager class
     */
    public static ClimatePopUpManager getInstance() {
        TraceLog.entryLog();
        if (sClimatePopUpManager == null) {
            synchronized (ClimatePopUpManager.class) {
                sClimatePopUpManager = new ClimatePopUpManager();
            }
        }
        TraceLog.exitLog();
        return sClimatePopUpManager;
    }

    /**
     * @param context Current context.
     * @breif Method to set the Context.
     */
    void setContext(Context context) {
        mContext = context;
        mScreenOffHvacPopupManager.init(mContext);
    }

    /**
     * @breif Method to get last opened pop up.
     */
    PopupConfiguration getLastLaunchedPopUp() {
        return mPopupInstance;
    }

    /**
     * .
     *
     * @brief This method removes the data of cancelled popup id
     */
    public void resetLastPopup() {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "resetLastPopup");
        mLastLaunchedPopUp = null;
        mPopupInstance = null;
    }

    /**
     * .
     *
     * @brief This method removes the data of cancelled popup id
     */
    public void initializePopup() {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "initializePopup");
        mPopupInstance = mLastLaunchedPopUp;
    }

    /**
     * .
     *
     * @brief This method removes the data of cancelled popup id
     */
    public void updateProgressChange(int progress, int resourceId) {
        boolean isRightSeekBar = resourceId == R.id.right_climate_popup_seekbar;
        TemperatureValue temperatureValue;
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "ProgressChange [" + progress + "] isRightSeekBar[" + isRightSeekBar + "]");
        int popupType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        if (mPopupInstance != null) {
            popupType =  mPopupInstance.getPopUpType();
        }
        if (isRightSeekBar) {
            Bundle bundle = new Bundle();
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateProgressChange Passenger");
            if (ClimatePopupUtil.getInstance().getTempDriverSide() == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION
                    || popupType == ClimatePopUpConstant.PopupType.PASSENGER_TEMP) {
                updateTemperature(HvacServiceInterfaceConstants.TempZone.PASSENGER, progress, true);
                try {
                    temperatureValue = ClimatePopupUtil.getInstance().getTempValueFromIndex(progress);
                    temperatureValue.setValidTemp(ClimatePopupUtil.getInstance()
                            .isValidTemp(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL));
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                                    .FeatureKind.FRONT_PROGRESS_STATUS_TEMP,
                                    VehicleServiceConstants.INITIAL_VALUE_ONE, temperatureValue);
                } catch (OutOfRangeException e) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                }
                bundle.putInt(StatusTempProgressHandler.ZONE,
                        HvacServiceInterfaceConstants.TempZone.PASSENGER);

            } else {
                updateTemperature(HvacServiceInterfaceConstants.TempZone.DRIVER, progress, true);

                try {
                    temperatureValue = ClimatePopupUtil.getInstance()
                            .getTempValueFromIndex(progress);
                    temperatureValue.setValidTemp(ClimatePopupUtil.getInstance()
                            .isValidTemp(HvacServiceInterfaceConstants
                            .FeatureKind.DRIVER_TEMP_CTRL));
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                                    .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, VehicleServiceConstants.INITIAL_VALUE_ONE,
                            temperatureValue);
                } catch (OutOfRangeException e) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                }
                bundle.putInt(StatusTempProgressHandler.ZONE,
                        HvacServiceInterfaceConstants.TempZone.DRIVER);
            }
            bundle.putInt(StatusTempProgressHandler.STATUS, progress);
            Message msg = new Message();
            msg.setData(bundle);
            mStatusTempHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateProgressChange Driver");
            Bundle bundle = new Bundle();

            if (ClimatePopupUtil.getInstance().getTempDriverSide()
                    == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION
                    || popupType == ClimatePopUpConstant.PopupType.DRIVER_TEMP) {
                updateTemperature(HvacServiceInterfaceConstants.TempZone.DRIVER, progress, true);

                try {
                    temperatureValue = ClimatePopupUtil.getInstance()
                            .getTempValueFromIndex(progress);
                    temperatureValue.setValidTemp(ClimatePopupUtil.getInstance()
                            .isValidTemp(HvacServiceInterfaceConstants
                            .FeatureKind.DRIVER_TEMP_CTRL));
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.DRIVER_TEMP_CTRL, HvacServiceInterfaceConstants
                                    .FeatureKind.FRONT_PROGRESS_STATUS_TEMP, VehicleServiceConstants.INITIAL_VALUE_ONE,
                            temperatureValue);
                } catch (OutOfRangeException e) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                }
                bundle.putInt(StatusTempProgressHandler.ZONE,
                        HvacServiceInterfaceConstants.TempZone.DRIVER);
            } else {
                updateTemperature(HvacServiceInterfaceConstants.TempZone.PASSENGER, progress, true);
                try {
                    temperatureValue = ClimatePopupUtil.getInstance()
                            .getTempValueFromIndex(progress);
                    temperatureValue.setValidTemp(ClimatePopupUtil.getInstance()
                            .isValidTemp(HvacServiceInterfaceConstants
                            .FeatureKind.PASS_TEMP_CTRL));
                    HvacServiceManager.getInstance().setTemperature(HvacServiceInterfaceConstants
                                    .FeatureKind.PASS_TEMP_CTRL, HvacServiceInterfaceConstants
                                    .FeatureKind.FRONT_PROGRESS_STATUS_TEMP,
                            VehicleServiceConstants.INITIAL_VALUE_ONE, temperatureValue);
                } catch (OutOfRangeException e) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                }
                bundle.putInt(StatusTempProgressHandler.ZONE,
                        HvacServiceInterfaceConstants.TempZone.PASSENGER);
            }
            bundle.putInt(StatusTempProgressHandler.STATUS, progress);
            Message msg = new Message();
            msg.setData(bundle);
            mStatusTempHandler.sendMessage(msg);
        }
    }

    /**
     * @breif Method to provide the power class.
     */
    void openNavBarClimatePowerPopUp(int status) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();
        try {
            ClimateNavOffOnPopupBuilder lastLaunchedPopup = ClimatePopupFactory.Builder
                .createClimateNavOff(mContext)
                .setPowerStatus(status)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarClimatePowerPopUp ");
            int x = lastLaunchedPopup.getDisplayPosition().x;
            int y = lastLaunchedPopup.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopup.getReqInfo().getContent();

            mScreenOffHvacPopupManager.showPopup((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_width), (int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_height), x, y, view,
                    lastLaunchedPopup.getButtonsInfo(), lastLaunchedPopup.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopup;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, SHOWING_BLOWER_POPUP + status);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_POWER_POPUP,
                "OpenClimatepowerpopup");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_BLOWER_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to provide the power class.
     */
    void openNavBarClimatePowerWlPopUp(int status) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }
        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavOffOnWlPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateWlNavOff(mContext)
                .setPowerStatus(status)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarClimatePowerWlPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, SHOWING_BLOWER_POPUP + status);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_POWER_POPUP,
                    "OpenClimatepowerpopup");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_BLOWER_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param status Auto status.
     * @brief Method to open auto pop up.
     */
    void openNavBarAutoPopUp(int status) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavAutoPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavAuto(mContext)
                .setAutoStatus(status)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarAutoPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_height))
                .setWidth((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_width))
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, AUTO_STATE + status);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_AUTO_POPUP,
                AUTO_STATE + status);
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_AUTO_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param status Auto status.
     * @brief Method to open auto pop up.
     */
    void openNavBarAutoWlPopUp(int status, int powerStatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavAutoWlPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateWlNavAuto(mContext)
                .setAutoStatus(status)
                .setPowerStatus(powerStatus)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarAutoWlPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, AUTO_STATE + status);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_AUTO_POPUP,
                AUTO_STATE + status);
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_AUTO_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param type Auto status.
     * @brief Method to open auto pop up.
     */
    void openNavBarDefPopUp(int type) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavDefrostPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavDefMode(mContext)
                .setDefType(type)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarDefPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_height))
                .setWidth((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_width))
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, DEF_TYPE + type);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_DEF_POPUP,
                DEF_TYPE + type);

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DEF_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param type Auto status.
     * @brief Method to open auto pop up.
     */
    void openNavBarDefWlPopUp(int type, int powerStatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavDefrostWlPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateWlNavDefMode(mContext)
                .setDefType(type)
                .setPowerStatus(powerStatus)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNavBarDefWlPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, DEF_TYPE + type);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_DEF_POPUP,
                DEF_TYPE + type);

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DEF_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the temp.
     */
    void openNaveBarTempPopUp(int zone, int tempIndex) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavTempPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavTemp(mContext)
                .setTempStatus(tempIndex)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBarTempPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_height))
                .setWidth((int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_width))
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_STATUS
                    + zone + INDEX + tempIndex);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_TEMP_POPUP,
                TEMP_STATUS + zone + INDEX + tempIndex);

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the temp.
     */
    void openNaveBarTempWlPopUp(int zone, int tempIndex, int powerStatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            ClimateNavTempWlPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateWlNavTemp(mContext)
                .setTempStatus(tempIndex)
                .setPowerStatus(powerStatus)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBarTempWlPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, TEMP_STATUS
                + zone + INDEX + tempIndex);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_TEMP_POPUP,
                TEMP_STATUS + zone + INDEX + tempIndex);

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param mode  current blower mode.
     * @param speed Blower speed.
     * @brief Method to open the blower mode change pop up.
     */
    void openNaveBarBlowerModePopUp(int mode, int speed) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            BlowerNavModePopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavBlowerMode(mContext)
                .setBlowerMode(mode)
                .setBlowerSpeed(speed)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBarBlowerModePopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG,
                    BLOWER_STATUS + mode + SPEED + speed);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_MODE_POPUP,
                BLOWER_STATUS + mode + SPEED + speed);
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_MODE_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param zone Current zone.
     * @param mode current blower mode.
     * @brief Method to open the blower mode change pop up.
     */
    void openNaveBarWlBlowerModePopUp(int zone, int mode) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            BlowerNavModeWlPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavBlowerWlMode(mContext)
                .setBlowerMode(mode)
                .setModeZone(zone)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBarWlBlowerModePopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            HvacData hvacData = new HvacDataBuilder()
                .setHeight(lastLaunchedPopUp.getPopUpHeight())
                .setWidth(lastLaunchedPopUp.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setmButtonsIds(lastLaunchedPopUp.getButtonsInfo())
                .setSeekBarResourceIds(lastLaunchedPopUp.getSeekbarInfo())
                .setRemoteViews(view)
                .createHvacData();
            mScreenOffHvacPopupManager.showPopup(hvacData);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG,
                    BLOWER_STATUS + zone + SPEED + mode);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_MODE_POPUP,
                    BLOWER_STATUS + zone + SPEED + mode);
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_MODE_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param speed Blower speed.
     * @brief Method to open the blower mode change pop up.
     */
    void openNaveBlowerSpeedPopUp(int speed, int powerStatus) {

        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            BlowerNavSpeedPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateNavBlowerSpeed(mContext)
                .setBlowerStatus(speed)
                .setPowerStatus(powerStatus)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBlowerSpeedPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            if (ScreenConfig.getInstance().isSevenInch()) {
                mScreenOffHvacPopupManager.showPopup(174, 719, new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            } else if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                mScreenOffHvacPopupManager.showPopup(174, 674, new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            } else {
                mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                    lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            }
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Blower speed : " + speed);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_BLOWER_SPEED_POPUP,
                    "Blower speed : " + speed);
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_BLOWER_SPEED_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param speed Blower speed.
     * @brief Method to open the blower mode change pop up for bottom menu bar.
     */
    void openNaveBlowerSpeedWlPopUp(int speed, int powerStatus) {

        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            BlowerNavSpeedWlPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateWlNavBlowerSpeed(mContext)
                .setBlowerStatus(speed)
                .setPowerStatus(powerStatus)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openNaveBlowerSpeedWlPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Blower speed : " + speed);
            mLoggerInstance.info(ClimatePopUpConstant.LOG_CLIMATE_OPEN_BLOWER_SPEED_POPUP,
                "Blower speed : " + speed);
        } catch (PopupBuilderException exception) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, exception);
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_BLOWER_SPEED_POPUP,
                exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openStatusDriverDetailsPopUp(int zone, int tempIndex, int syncStatus, int heatedLevel,
                                      int ventedLevel, int wheelLevel, int heated, int vented, int staring) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusDrvTempAndSeatPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createDriverTemSeat(mContext)
                .setSyncStatus(syncStatus)
                .setDriverPosition(zone)
                .setDriverTemp(tempIndex)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedWheelLevel(wheelLevel)
                .setHeatedStatus(heated)
                .setVentedStatus(vented)
                .setStaringStatus(staring)
                .build();

            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openNaveBlowerSpeedWlPopUp");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openStatusDriverDetailsPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_STATUS_SHOWING_DRV_DETAILS_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openStatusPsgDetailsPopUp(int zone, int tempIndex, int syncStatus, int heatedLevel,
                                   int ventedLevel, int psgHeated, int pagVented,
                                   int wheelLevel, int wheelstatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusPsgTempAndSeatPopUp lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createPsgTemSeat(mContext)
                .setDriverPosition(zone)
                .setPassengerTemp(tempIndex)
                .setSyncStatus(syncStatus)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedStatus(psgHeated)
                .setVentedStatus(pagVented)
                .setHeatedWheelLevel(wheelLevel)
                .setHeatedWheelStatus(wheelstatus)
                .build();

            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " openStatusPsgDetailsPopUp");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_PSG_DETAILS_POPUP,
                "openStatusPsgDetailsPopUp ");

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openStatusPsgDetailsPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_PSG_DETAILS_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openDrvPsgSyncedTempPopUp(int zone, int drvTempIndex, int psgTempIndex, int syncStatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusDrvPsgTempSyncedPopUp lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createDrvPsgSyncedTemp(mContext)
                .setDriverPosition(zone)
                .setDriverTemp(drvTempIndex)
                .setPassengerTemp(psgTempIndex)
                .setSyncStatus(syncStatus)
                .build();
            TraceLog.log(ClimatePopUpConstant.TAG, "openDrvPsgSyncedTempPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_DRV_PSG_TEMP_POPUP,
                "openDrvPsgSyncedTempPopUp ");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openDrvPsgSyncedTempPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_STATUS_SHOWING_DRV_PSG_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the driver and passenger  mode change pop up.
     */
    void openDrvPsgDetailsPopUp(int zone, int sync, int drvTemp, int psgTemp, int heatedLevel, int ventedLevel,
                                int staringLevel, int drvHeated, int drvVented, int staring,
                                int psgHeated, int psgVented) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusDrvPsgTempSeatPopUp lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createDriverPassengerTempSeat(mContext)
                .setDriverPosition(zone)
                .setSyncStatus(sync)
                .setDriverTemp(drvTemp)
                .setPassengerTemp(psgTemp)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedWheelLevel(staringLevel)
                .setDrvHeatedStatus(drvHeated)
                .setDrvVentedStatus(drvVented)
                .setHeatedWheelStatus(staring)
                .setPsgHeatedStatus(psgHeated)
                .setPsgVentedStatus(psgVented)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openDrvPsgDetailsPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_DRV_PSG_POPUP, "openDrvPsgDetailsPopUp");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openDrvPsgDetailsPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_STATUS_SHOWING_DRV_PSG_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the driver and passenger  mode change pop up.
     */
    void openStatusClimateOffPopUp(int drvSide, int heatedLevel, int ventedLevel, int steeringLevel,
                                   int drvHeatedStatus, int drvVentedStatus, int steeringStatus,
                                   int psgHeatedSeat, int psgVentedSeat, int sync, int zone,
                                   boolean psgTempAvail) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusDrvPsgTempSeatOffPopUp lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createDriverPassengerTempSeatOff(mContext)
                .setDriverPosition(drvSide)
                .setDriverHeatedLevel(heatedLevel)
                .setDriverVentedLevel(ventedLevel)
                .setPassengerHeatedLevel(heatedLevel)
                .setPassengerVentedLevel(ventedLevel)
                .setHeatedSteeringWheelLevel(steeringLevel)
                .setDriverHeatedStatus(drvHeatedStatus)
                .setDriverVentedStatus(drvVentedStatus)
                .setHeatedSteeringWheelStatus(steeringStatus)
                .setPassengerHeatedStatus(psgHeatedSeat)
                .setPassengerVentedStatus(psgVentedSeat)
                .setSync(sync)
                .setZone(zone)
                .setPsgTempAvail(psgTempAvail)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openStatusClimateOffPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_CLIMATE_OFF_POPUP, "openStatusClimateOffPopUp");

        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openStatusClimateOffPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_STATUS_SHOWING_CLIMATE_OFF_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openDrvTempPopUp(int zone, int drvTempIndex, int syncStatus) {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusDrvTempPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createDriverTemp(mContext)
                .setDriverPosition(zone)
                .setDriverTemp(drvTempIndex)
                .setSyncStatus(syncStatus)
                .build();

            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " openDrvTempPopUp");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_DRV_TEMP_POPUP, "openDrvTempPopUp");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openDrvTempPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openPsgTempPopUp(int zone, int psgTempIndex, int syncStatus) {
        TraceLog.entryLog();

        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            StatusPsgTempPopUp lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createPassengerTemp(mContext)
                .setDriverPosition(zone)
                .setPassengerTemp(psgTempIndex)
                .setSyncStatus(syncStatus)
                .build();

            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " openPsgTempPopUp");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_PSG_TEMP_POPUP, "openPsgTempPopUp");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openPsgTempPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_PSG_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openDrvComfortPopUp(int zone, int type, int level, boolean isAppFront) {
        TraceLog.entryLog();
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP,
            " openDrvComfortPopUp mContext:" + mContext + ":" + zone + ":" + type + ":" + level + ":" + isAppFront);
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            DriverNavComfortPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createComfortDrvPopup(mContext)
                .setDriverPosition(zone)
                .setChangeType(type)
                .setLevelStatus(level)
                .setAppState(isAppFront)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openDrvComfortPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP,
                " openDrvComfortPopUp showPopup x:" + x + " y" + y);
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_DRV_TEMP_POPUP, "openDrvComfortPopUp");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openDrvComfortPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open the blower mode change pop up.
     */
    void openPsgComfortPopUp(int zone, int type, int level, boolean isAppFront) {
        TraceLog.entryLog();
        mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP,
            " openPsgComfortPopUp mContext:" + mContext + ":" + zone + ":" + type + ":" + level + ":" + isAppFront);
        if (mContext == null) {
            return;
        }

        //Closing last opened popup.
        mScreenOffHvacPopupManager.closePopup();

        try {
            PassengerNavComfortPopUpBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createComfortPsgPopup(mContext)
                .setDriverPosition(zone)
                .setChangeType(type)
                .setLevelStatus(level)
                .setAppState(isAppFront)
                .build();

            TraceLog.log(ClimatePopUpConstant.TAG, "openPsgComfortPopUp ");
            int x = lastLaunchedPopUp.getDisplayPosition().x;
            int y = lastLaunchedPopUp.getDisplayPosition().y;
            RemoteViews view = lastLaunchedPopUp.getReqInfo().getContent();
            mLoggerInstance.debug(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP,
                " openPsgComfortPopUp showPopup x:" + x + " y " + y);
            mScreenOffHvacPopupManager.showPopup(lastLaunchedPopUp.getPopUpWidth(),
                lastLaunchedPopUp.getPopUpHeight(), new Point(x, y), view,
                    lastLaunchedPopUp.getButtonsInfo(), lastLaunchedPopUp.getSeekbarInfo());
            mLastLaunchedPopUp = lastLaunchedPopUp;
            mLoggerInstance.info(ClimatePopUpConstant.LOG_OPEN_PSG_TEMP_POPUP, "openPsgComfortPopUp");
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            TraceLog.log(Log.WARN, "openPsgComfortPopUp", e.getMessage());
            mLoggerInstance.warn(ClimatePopUpConstant.LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @param zone      Temp zone.
     * @param tempIndex current temp index.
     * @breif Method to update the temp.
     */
    void updateTemperature(int zone, int tempIndex, boolean isFromProgress) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> progressMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateTempUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;

                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;


                IClimateTempUpdater climateTempPopup = (IClimateTempUpdater) mLastLaunchedPopUp;
                if (!isFromProgress) {
                    Bundle bundleProgress = climateTempPopup.updateClimateTempProgress(zone, tempIndex);
                    if (bundleProgress != null) {
                        progressMap = new HashMap<>();
                        for (String key : bundleProgress.keySet()) {
                            progressMap.put(Integer.parseInt(key), bundleProgress.getInt(key));
                        }
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "bundleProgress is null");
                    }

                    /*
                     * Updating text data.*/
                    Bundle bundleText = climateTempPopup.updateClimateTempText(zone, tempIndex);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                    if (!ClimatePopUpController.getInstance().isStatusBarPopup()) {
                        showTextUpdateOnScreenOff(bundleText);
                    } else {
                        HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                            .setHeight(lastLaunchedPopup.getPopUpHeight())
                            .setWidth(lastLaunchedPopup.getPopUpWidth())
                            .setPositionX(x)
                            .setPositionY(y)
                            .setTextMap(textMap)
                            .setProgressMap(progressMap)
                            .setIsTimeoutUpdate(true)
                            .createHvacUpdateData();
                        mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
                    }

                } else {
                    /*
                     * Updating text data.*/
                    Bundle bundleText = climateTempPopup.updateClimateTempText(zone, tempIndex);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                    if (!ClimatePopUpController.getInstance().isStatusBarPopup()) {
                        showTextUpdateOnScreenOff(bundleText);
                    } else {
                        HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                            .setHeight(lastLaunchedPopup.getPopUpHeight())
                            .setWidth(lastLaunchedPopup.getPopUpWidth())
                            .setPositionX(x)
                            .setPositionY(y)
                            .setTextMap(textMap)
                            .setProgressMap(progressMap)
                            .setIsTimeoutUpdate(true)
                            .createHvacUpdateData();
                        mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param status Current status.
     * @breif Method to update the power status.
     */
    void updatePowerStatus(int status) {
        HashMap<Integer, String> textMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IPowerStatusUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IPowerStatusUpdater climateTempPopup = (IPowerStatusUpdater) mLastLaunchedPopUp;
                Bundle bundleText = climateTempPopup.updateClimatePowerStatusText(status);
                if (null != bundleText) {
                    textMap = new HashMap<>();
                    for (String key : bundleText.keySet()) {
                        textMap.put(Integer.parseInt(key), bundleText.getString(key));
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                    .setIsTimeoutUpdate(true)
                    .setPositionY(y)
                    .setPositionX(x)
                    .setHeight(lastLaunchedPopup.getPopUpHeight())
                    .setWidth(lastLaunchedPopup.getPopUpWidth())
                    .setTextMap(textMap)
                    .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
    }

    /**
     * @param mode Current mode.
     * @param zone Current zone
     * @brief Method to update the Blower mode.
     */
    void updateBlowerMode(int mode, int zone) {
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateBlowerModeUpdater) {
                IClimateBlowerModeUpdater updater = (IClimateBlowerModeUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateBlowerModeBitmap(mode, zone);
                HashMap<Integer, Integer> imageMap = new HashMap<>();
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;

                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = null;
                if (mUtil.isPNetArchitecture()) {
                    HashMap<Integer, Integer> visibiltyMap = (HashMap<Integer, Integer>) bundleMode
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP);
                    HashMap<Integer, Integer> bgResourceMap = (HashMap<Integer, Integer>) bundleMode
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_BACKGROUND_MAP);
                    hvacUpdateData = new HvacUpdateDataBuilder()
                        .setIsTimeoutUpdate(true)
                        .setPositionY(y)
                        .setPositionX(x)
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setVisibilityMap(visibiltyMap)
                        .setImageMap(bgResourceMap)
                        .createHvacUpdateData();
                } else {
                    if (null != bundleMode) {
                        for (String key : bundleMode.keySet()) {
                            imageMap.put(Integer.parseInt(key), bundleMode.getInt(key));
                            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "updateBlowerMode");
                        }
                    }
                    hvacUpdateData = new HvacUpdateDataBuilder()
                        .setIsTimeoutUpdate(true)
                        .setPositionY(y)
                        .setPositionX(x)
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setImageMap(imageMap)
                        .createHvacUpdateData();
                }
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
    }

    /**
     * @param zone Current zone.
     * @brief Method to update the Blower mode.
     */
    void updateZone(int zone) {
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateZoneUpdater) {
                IClimateZoneUpdater updater = (IClimateZoneUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateZone(zone);
                showTextUpdateOnScreenOff(bundleMode);
            }
        }
    }

    /**
     * @param speed       Blower speed.
     * @param powerStatus Current power status
     * @brief Method to update the Blower speed.
     */
    void updateBlowerSpeedBitmap(int speed, int powerStatus) {
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IBlowerSpeedUpdater) {
                IBlowerSpeedUpdater updater = (IBlowerSpeedUpdater) mLastLaunchedPopUp;
                PopupConfiguration lastLaunchPopup = mLastLaunchedPopUp;
                Bundle bundleSpeed = updater.updateBlowerSpeedBitmap(speed, powerStatus);
                if (bundleSpeed != null) {
                    int x = lastLaunchPopup.getDisplayPosition().x;
                    int y = lastLaunchPopup.getDisplayPosition().y;
                    int width;
                    int height;
                    if (ScreenConfig.getInstance().isSevenInch()) {
                        width = 174;
                        height = 719;
                    } else if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                        width = 174;
                        height = 674;
                    } else {
                        width = lastLaunchPopup.getPopUpWidth();
                        height = lastLaunchPopup.getPopUpHeight();
                    }

                    HashMap<Integer, String> textMap = (HashMap<Integer, String>) bundleSpeed
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_TEXT_MAP);
                    HashMap<Integer, Integer> visibiltyMap = (HashMap<Integer, Integer>) bundleSpeed
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP);
                    HashMap<Integer, Integer> bgResourceMap = (HashMap<Integer, Integer>) bundleSpeed
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_BACKGROUND_MAP);
                    HashMap<Integer, Integer> textColorMap = (HashMap<Integer, Integer>) bundleSpeed
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_COLOR_MAP);
                    HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                        .setHeight(height)
                        .setWidth(width)
                        .setPositionX(x)
                        .setPositionY(y)
                        .setTextMap(textMap)
                        .setVisibilityMap(visibiltyMap)
                        .setBackgroundMap(bgResourceMap)
                        .setTextColorMap(textColorMap)
                        .setIsTimeoutUpdate(true)
                        .createHvacUpdateData();
                    mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);

                }
            }
        }
    }

    /**
     * @param zone Current zone.
     * @param mode Current mode.
     * @brief Method to update the Blower speed.
     */
    void updateBlowerZoneAndMode(int zone, int mode) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> textColorMap = null;
        HashMap<Integer, Integer> visibiltyMap = null;
        HashMap<Integer, Integer> bgResourceMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateZoneUpdater) {
                IClimateZoneUpdater updater = (IClimateZoneUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateZone(zone);
                if (null != bundleMode) {
                    textMap = new HashMap<>();
                    for (String key : bundleMode.keySet()) {
                        textMap.put(Integer.parseInt(key), bundleMode.getString(key));
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateBlowerZone");
                    }
                }
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "updateBlowerZone");

            }
        }

        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateBlowerModeUpdaterinterface) {
                IClimateBlowerModeUpdaterinterface updater = (IClimateBlowerModeUpdaterinterface) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateColor(mode, zone);
                if (null != bundleMode) {
                    textColorMap = new HashMap<>();
                    for (String key : bundleMode.keySet()) {
                        textColorMap.put(Integer.parseInt(key), bundleMode.getInt(key));
                    }
                }
            }
        }


        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateBlowerModeUpdaterinterface) {
                IClimateBlowerModeUpdaterinterface updater = (IClimateBlowerModeUpdaterinterface) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateIconColor(mode);
                if (null != bundleMode) {
                    colorMap = new HashMap<>();
                    for (String key : bundleMode.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleMode.getBoolean(key));
                    }
                }
            }
        }

        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateBlowerModeUpdater) {
                IClimateBlowerModeUpdater updater = (IClimateBlowerModeUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateBlowerModeBitmap(mode, zone);
                if (null != bundleMode) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "updateBlowerMode  image updation");
                    visibiltyMap = (HashMap<Integer, Integer>) bundleMode
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_VISIBILITY_MAP);
                    bgResourceMap = (HashMap<Integer, Integer>) bundleMode
                        .getSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_BACKGROUND_MAP);
                }
            }
        }
        PopupConfiguration lastLaunchedPopup  =  mLastLaunchedPopUp;
        if (lastLaunchedPopup != null) {
            int x = lastLaunchedPopup.getDisplayPosition().x;
            int y = lastLaunchedPopup.getDisplayPosition().y;
            HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                .setHeight(lastLaunchedPopup.getPopUpHeight())
                .setWidth(lastLaunchedPopup.getPopUpWidth())
                .setPositionX(x)
                .setPositionY(y)
                .setTextMap(textMap)
                .setVisibilityMap(visibiltyMap)
                .setImageMap(bgResourceMap)
                .setTextColorMap(textColorMap)
                .setEnabledMap(colorMap)
                .setIsTimeoutUpdate(true)
                .createHvacUpdateData();
            mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
        }
        TraceLog.exitLog();
    }

    /**
     * @param mode  Current mode.
     * @param speed Blower speed.
     * @brief Method to update the Blower speed.
     */
    void updateBlowerModeAndSpeedBitmap(int mode, int speed) {
        TraceLog.entryLog();
        if (mLastLaunchedPopUp != null) {
            RemoteViews remoteViews = mLastLaunchedPopUp.getReqInfo().getContent();
            PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
            if (mLastLaunchedPopUp instanceof IClimateBlowerModeUpdater) {
                IClimateBlowerModeUpdater updater = (IClimateBlowerModeUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateBlowerModeBitmap(mode, speed);
                if (null != bundleMode) {
                    for (String key : bundleMode.keySet()) {
                        remoteViews.setImageViewResource(Integer.parseInt(key), bundleMode.getInt(key));
                        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "updateBlowerMode");
                    }
                }
            }
            if (mLastLaunchedPopUp instanceof IBlowerSpeedUpdater) {
                IBlowerSpeedUpdater updater = (IBlowerSpeedUpdater) mLastLaunchedPopUp;
                Bundle bundleMode = updater.updateBlowerSpeedBitmap(speed, HvacServiceInterfaceConstants.INVALID_VALUE);
                if (null != bundleMode) {
                    for (String key : bundleMode.keySet()) {
                        if (bundleMode.getInt(key) == HvacServiceInterfaceConstants.INVALID_VALUE) {
                            remoteViews.setViewVisibility(Integer.parseInt(key), View.INVISIBLE);
                            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Hide BlowerSpeed");
                        } else {
                            remoteViews.setViewVisibility(Integer.parseInt(key), View.VISIBLE);
                            remoteViews.setImageViewResource(Integer.parseInt(key), bundleMode.getInt(key));
                        }
                        TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "updateBlowerSpeed");
                    }
                }
            }

            if (lastLaunchedPopup != null) {
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                mScreenOffHvacPopupManager.showPopup(lastLaunchedPopup.getPopUpWidth(),
                        lastLaunchedPopup.getPopUpHeight(), x, y, remoteViews, lastLaunchedPopup.getButtonsInfo(),
                        lastLaunchedPopup.getSeekbarInfo());
                mLastLaunchedPopUp = lastLaunchedPopup;

            }
        }
    }

    /**
     * @param level vented level.
     * @brief Method to update the driver vented status
     */
    void updateDriverSeatVentedStatus(int level) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> imageMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IComfortDriverVentedUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IComfortDriverVentedUpdater updater = (IComfortDriverVentedUpdater) lastLaunchedPopup;
                Bundle bundleSpeed = updater.updateDriverVentedSeat(level);

                if (null != bundleSpeed) {
                    imageMap = new HashMap<>();
                    for (String key : bundleSpeed.keySet()) {
                        imageMap.put(Integer.parseInt(key), bundleSpeed.getInt(key));
                    }
                }

                Bundle bundleColor = updater.updateDriverVentedColorSeat(level);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getBoolean(key));
                    }
                }
                if (mLastLaunchedPopUp instanceof ISeatLevelTextUpdater) {
                    ISeatLevelTextUpdater updaterText = (ISeatLevelTextUpdater) mLastLaunchedPopUp;
                    Bundle bundleText = updaterText.updateSeatLevelText(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                } else {
                    Bundle bundleText = updater.updateDriverVentedTextSeat(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setPositionX(x)
                        .setPositionY(y)
                        .setTextMap(textMap)
                        .setImageMap(imageMap)
                        .setEnabledMap(colorMap)
                        .setIsTimeoutUpdate(true)
                        .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param level vented level.
     * @brief Method to update the driver vented status
     */
    void updateDriverSeatHeatedStatus(int level) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> imageMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IComfortDriverHeatedUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IComfortDriverHeatedUpdater updater = (IComfortDriverHeatedUpdater) lastLaunchedPopup;
                Bundle bundleSpeed = updater.updateDriverHeatedSeat(level);

                if (null != bundleSpeed) {
                    imageMap = new HashMap<>();
                    for (String key : bundleSpeed.keySet()) {
                        imageMap.put(Integer.parseInt(key), bundleSpeed.getInt(key));
                    }
                }

                Bundle bundleColor = updater.updateDriverHeatedColorSeat(level);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getBoolean(key));
                    }
                }
                if (mLastLaunchedPopUp instanceof ISeatLevelTextUpdater) {
                    ISeatLevelTextUpdater updaterText = (ISeatLevelTextUpdater) mLastLaunchedPopUp;
                    Bundle bundleText = updaterText.updateSeatLevelText(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                } else {
                    Bundle bundleText = updater.updateDriverHeatedTextSeat(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setPositionX(x)
                        .setPositionY(y)
                        .setTextMap(textMap)
                        .setImageMap(imageMap)
                        .setEnabledMap(colorMap)
                        .setIsTimeoutUpdate(true)
                        .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param level vented level.
     * @brief Method to update the driver vented status
     */
    void updatePsgSeatVentedStatus(int level) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> imageMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IComfortPsgVentedUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IComfortPsgVentedUpdater updater = (IComfortPsgVentedUpdater) lastLaunchedPopup;
                Bundle bundleSpeed = updater.updatePassengerVentedSeat(level);
                if (null != bundleSpeed) {
                    imageMap = new HashMap<>();
                    for (String key : bundleSpeed.keySet()) {
                        imageMap.put(Integer.parseInt(key), bundleSpeed.getInt(key));
                    }
                }

                Bundle bundleColor = updater.updatePassengerVentedColorSeat(level);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getBoolean(key));
                    }
                }
                if (mLastLaunchedPopUp instanceof ISeatLevelTextUpdater) {
                    ISeatLevelTextUpdater updaterText = (ISeatLevelTextUpdater) mLastLaunchedPopUp;
                    Bundle bundleText = updaterText.updateSeatLevelText(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                } else {
                    Bundle bundleText = updater.updatePassengerVentedTextSeat(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setPositionX(x)
                        .setPositionY(y)
                        .setTextMap(textMap)
                        .setImageMap(imageMap)
                        .setEnabledMap(colorMap)
                        .setIsTimeoutUpdate(true)
                        .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param level vented level.
     * @brief Method to update the driver vented status
     */
    void updatePsgSeatHeatedStatus(int level) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> imageMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IComfortPsgHeatedUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IComfortPsgHeatedUpdater updater = (IComfortPsgHeatedUpdater) lastLaunchedPopup;
                Bundle bundleSpeed = updater.updatePassengerHeatedSeat(level);
                if (null != bundleSpeed) {
                    imageMap = new HashMap<>();
                    for (String key : bundleSpeed.keySet()) {
                        imageMap.put(Integer.parseInt(key), bundleSpeed.getInt(key));
                    }
                }

                Bundle bundleColor = updater.updatePassengerHeatedColorSeat(level);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getBoolean(key));
                    }
                }
                if (mLastLaunchedPopUp instanceof ISeatLevelTextUpdater) {
                    ISeatLevelTextUpdater updaterText = (ISeatLevelTextUpdater) mLastLaunchedPopUp;
                    Bundle bundleText = updaterText.updateSeatLevelText(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                } else {
                    Bundle bundleText = updater.updatePassengerHeatedTextSeat(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                    .setHeight(lastLaunchedPopup.getPopUpHeight())
                    .setWidth(lastLaunchedPopup.getPopUpWidth())
                    .setPositionX(x)
                    .setPositionY(y)
                    .setTextMap(textMap)
                    .setImageMap(imageMap)
                    .setEnabledMap(colorMap)
                    .setIsTimeoutUpdate(true)
                    .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param level Blower speed.
     * @brief Method to update the Blower speed.
     */
    void updateHeatedSteeringStatus(int level) {
        TraceLog.entryLog();
        HashMap<Integer, String> textMap = null;
        HashMap<Integer, Integer> imageMap = null;
        HashMap<Integer, Boolean> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IComfortDriverWheelUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IComfortDriverWheelUpdater updater = (IComfortDriverWheelUpdater) lastLaunchedPopup;
                Bundle bundleSpeed = updater.updateHeatedWheal(level);
                if (null != bundleSpeed) {
                    imageMap = new HashMap<>();
                    for (String key : bundleSpeed.keySet()) {
                        imageMap.put(Integer.parseInt(key), bundleSpeed.getInt(key));
                    }
                }

                Bundle bundleColor = updater.updateHeatedColorWheal(level);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getBoolean(key));
                    }
                }
                if (mLastLaunchedPopUp instanceof ISeatLevelTextUpdater) {
                    ISeatLevelTextUpdater updaterText = (ISeatLevelTextUpdater) mLastLaunchedPopUp;
                    Bundle bundleText = updaterText.updateSeatLevelText(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                } else {
                    Bundle bundleText = updater.updateHeatedTextWheal(level);
                    if (null != bundleText) {
                        textMap = new HashMap<>();
                        for (String key : bundleText.keySet()) {
                            textMap.put(Integer.parseInt(key), bundleText.getString(key));
                        }
                    }
                }
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                    .setHeight(lastLaunchedPopup.getPopUpHeight())
                    .setWidth(lastLaunchedPopup.getPopUpWidth())
                    .setPositionX(x)
                    .setPositionY(y)
                    .setTextMap(textMap)
                    .setImageMap(imageMap)
                    .setEnabledMap(colorMap)
                    .setIsTimeoutUpdate(true)
                    .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param status Blower speed.
     * @brief Method to update the Blower speed.
     */
    void updateSyncState(int status) {
        TraceLog.entryLog();
        HashMap<Integer, Integer> colorMap = null;
        if (mLastLaunchedPopUp != null) {
            if (mLastLaunchedPopUp instanceof IClimateSyncStateUpdater) {
                PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
                IClimateSyncStateUpdater updater = (IClimateSyncStateUpdater) mLastLaunchedPopUp;
                Bundle bundleColor = updater.updateSyncState(status);
                if (null != bundleColor) {
                    colorMap = new HashMap<>();
                    for (String key : bundleColor.keySet()) {
                        colorMap.put(Integer.parseInt(key), bundleColor.getInt(key));
                    }
                }

                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                HvacUpdateData hvacUpdateData = new HvacUpdateDataBuilder()
                        .setHeight(lastLaunchedPopup.getPopUpHeight())
                        .setWidth(lastLaunchedPopup.getPopUpWidth())
                        .setPositionX(x)
                        .setPositionY(y)
                        .setTextColorMap(colorMap)
                        .setIsTimeoutUpdate(true)
                        .createHvacUpdateData();
                mScreenOffHvacPopupManager.updateLastPopup(hvacUpdateData);

            }
            TraceLog.exitLog();
        }
    }

    /**
     * @breif Method to provide the power class.
     */
    void openRearComfortActivationPopup() {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_2);

        views.setCharSequence(R.id.text_view_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .ALTERNATE_REAR_ACTIVATION_TITLE));
        views.setCharSequence(R.id.text_view_two,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .ALTERNATE_REAR_ACTIVATION_SUB_TITLE));
        String buttonOk = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.REAR_COMFORT_UNLOCK_POPUP_BTN_YES);
        views.setCharSequence(R.id.button_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
        views.setImageViewResource(R.id.image_view_icon, ClimatePopupUtil.getInstance()
            .getComfortResource(mContext, VehicleServiceConstants.IC_POPUP_COMFORT));

        final Intent onClickIntent = mPopupControlManager.createIntent();
        onClickIntent.setClass(mContext, PopupReceiver.class);
        onClickIntent.setAction(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION);
        onClickIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_REAR_YES_CLICKED);
        final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent1);

        final Intent onClickIntent2 = mPopupControlManager.createIntent();
        onClickIntent2.setClass(mContext, PopupReceiver.class);
        onClickIntent2.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent2);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
            .setDisplayTime(STATUS_RA_DEFAULT_DISPLAY_TIME)
            .setContent(views)
            .setDisplayPosition(new Point(0, 0), true)
            .setUserOperation(true);

        TraceLog.log(Log.WARN, VsmServiceConstants.TAG, "openRearComfortActivationPopup");

        int[] ids = {R.id.button_one, R.id.image_view_icon_close};
        reqInfo.setOperationEnabled(true);
        reqInfo.setOperationEnabledParts(ids);

        mReceiptNumber = mPopupControlManager
            .show(VehicleServiceConstants.PopUpId.ALTERNATE_REAR_COMFORT_ACTIVATION, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
            .VSM_FORMAT_SHOW_RAER_ACTIVATION_POPUP_RECEIPT_NUMBER, mReceiptNumber);

        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(onClickIntent);
        intentList.add(onClickIntent2);
        if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
        }
    }

    /**
     * @breif Method to provide the power class.
     */
    public void openRearComfortUnlockPopup() {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_2);

        views.setCharSequence(R.id.text_view_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .REAR_COMFORT_UNLOCK_POPUP_TITLE));
        views.setCharSequence(R.id.text_view_two,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME,
            Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .REAR_COMFORT_UNLOCK_POPUP_SUB_TITLE));
        String buttonOk = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.REAR_COMFORT_UNLOCK_POPUP_BTN_TEXT);
        views.setCharSequence(R.id.button_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
        views.setImageViewResource(R.id.image_view_icon, ClimatePopupUtil.getInstance()
            .getComfortResource(mContext, VehicleServiceConstants.IC_POPUP_COMFORT));

        final Intent onClickIntent = mPopupControlManager.createIntent();
        onClickIntent.setClass(mContext, PopupReceiver.class);
        onClickIntent.setAction(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION);
        onClickIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_REAR_UNLOCK_CLICKED);
        final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent1);

        final Intent onClickIntent2 = mPopupControlManager.createIntent();
        onClickIntent2.setClass(mContext, PopupReceiver.class);
        onClickIntent2.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent2);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(VehicleServiceConstants.POPUP_PRIORITY)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
            .setDisplayTime(STATUS_RA_DEFAULT_DISPLAY_TIME)
            .setContent(views)
            .setDisplayPosition(new Point(0, 0), true)
            .setUserOperation(true);

        TraceLog.log(Log.WARN, VsmServiceConstants.TAG, "openRearComfortUnlockPopup");

        int[] ids = {R.id.button_one, R.id.image_view_icon_close};
        reqInfo.setOperationEnabled(true);
        reqInfo.setOperationEnabledParts(ids);

        mReceiptNumber = mPopupControlManager
            .show(VehicleServiceConstants.PopUpId.REAR_COMFORT_UNLOCK, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
            .VSM_FORMAT_SHOW_RAER_ACTIVATION_POPUP_RECEIPT_NUMBER, mReceiptNumber);

        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(onClickIntent);
        intentList.add(onClickIntent2);
        if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
        }
    }

    /**
     * @brief Method to open the rear blower airflow pop up.
     */
    void openRearClimateModePopup() {

        if (mContext == null) {
            return;
        }

        try {
            ClimateAlternateRearBlowerPopupBuilder lastLaunchedPopUp = ClimatePopupFactory.Builder
                .createClimateAlternateRearWarningPopup(mContext)
                .build();

            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "openRearBlowerAirflowPopUp ");
            mReceiptNumber = mPopupControlManager
                .show(VehicleServiceConstants.PopUpId.REAR_COMFORT_MODE_POPUP, lastLaunchedPopUp.getReqInfo());
            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_SHOW_RAER_ACTIVATION_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            mLastLaunchedPopUp = lastLaunchedPopUp;
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(lastLaunchedPopUp.getIntentList(), mReceiptNumber);
            }
        } catch (PopupBuilderException e) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            mLoggerInstance
                .warn(ClimatePopUpConstant.LOG_CLIMATE_ALTERNATE_REAR_BLOWER_AIRFLOW_MODE_POPUP, e.getMessage());
        }
    }

    /**
     * @param bundle : Instance of Bundle.
     * @brief Method to update the TextValues for HVAC popup during ScreenOff.
     */
    private void showTextUpdateOnScreenOff(Bundle bundle) {
        if (null != bundle) {
            PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
            if (lastLaunchedPopup != null) {
                RemoteViews remoteViews = lastLaunchedPopup.getReqInfo().getContent();
                for (String key : bundle.keySet()) {
                    remoteViews.setTextViewText(Integer.parseInt(key), bundle.getString(key));
                }
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "showTextUpdateOnScreenOff:");
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                mScreenOffHvacPopupManager.showPopup(lastLaunchedPopup.getPopUpWidth(),
                    lastLaunchedPopup.getPopUpHeight(), x, y, remoteViews,
                        lastLaunchedPopup.getButtonsInfo(), lastLaunchedPopup.getSeekbarInfo());
                mLastLaunchedPopUp = lastLaunchedPopup;
            }

        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "showTextUpdateOnScreenOff: Bundle is null");
        }
    }

    /**
     * @param bundle : Instance of Bundle.
     * @brief Method to update the Bitmap for HVAC popup during ScreenOff.
     */
    private void showBitmapUpdateOnScreenOff(Bundle bundle) {
        if (null != bundle) {
            PopupConfiguration lastLaunchedPopup = mLastLaunchedPopUp;
            if (lastLaunchedPopup != null) {
                RemoteViews remoteViews = lastLaunchedPopup.getReqInfo().getContent();
                for (String key : bundle.keySet()) {
                    remoteViews.setImageViewBitmap(Integer.parseInt(key), bundle.getParcelable(key));
                }
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "showBitmapUpdateOnScreenOff");
                int x = lastLaunchedPopup.getDisplayPosition().x;
                int y = lastLaunchedPopup.getDisplayPosition().y;
                mScreenOffHvacPopupManager.showPopup(lastLaunchedPopup.getPopUpWidth(),
                    lastLaunchedPopup.getPopUpHeight(), new Point(x, y), remoteViews,
                    lastLaunchedPopup.getButtonsInfo(), lastLaunchedPopup.getSeekbarInfo());
                mLastLaunchedPopUp = lastLaunchedPopup;
            }

        } else {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
                "showBitmapUpdateOnScreenOff: Bundle is null");
        }
    }

    /**
     * @brief Method to update the temp details.
     */
    void cancelPopUp() {
        mScreenOffHvacPopupManager.closePopup();
    }

    /**
     * @return boolean : Screen off/on Status.
     * @brief Method to get the status of Screen On/Off.
     */
    boolean isScreenOff() {
        TraceLog.entryLog();
        boolean isScreenOff = false;
        if (mScreenOffHvacPopupManager != null) {
            isScreenOff = mScreenOffHvacPopupManager.getScreenOnOffStatus();
        }
        TraceLog.exitLog();
        return isScreenOff;
    }

}
