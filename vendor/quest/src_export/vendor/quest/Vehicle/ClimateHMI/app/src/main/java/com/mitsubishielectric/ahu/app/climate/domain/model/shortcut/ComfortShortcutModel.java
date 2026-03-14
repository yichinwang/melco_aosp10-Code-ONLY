/**
 * @file       ComfortShortcutModel.java
 * @brief      ComfortShortcutModel class manage the communication between the model and service class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin Thomas.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.shortcut;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.ComfortShortCutProvider;
import com.mitsubishielectric.ahu.app.climate.ShortcutCacheManager;
import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut.IComfortShortcutPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the communication between the service and model class.
 */
public class ComfortShortcutModel implements IComfortShortcutModel, IClimatePropertyObserver {

    /**
     * @param propertyType : Climate property type.
     * @param status       : Climate property status.
     * @breif Interface for notify climate property chnage.
     */

    /**
     * Instance of the seat service.
     */
    private ClimateSeatServiceInterfaceManager mSeatServiceManager
            = ClimateSeatServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleControlsShortcutPresenter.
     */
    private IComfortShortcutPresenter mComfortShortcutPresenter;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instnace of the util.
     */
    private IUtil mUtil;

    /**
     * Instance of the feature list.
     */
    private ArrayList<ClimateProperty> mFeatureListData;

    /**
     * @brief Constructor class.
     */
    public ComfortShortcutModel() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mFeatureListData = createFeatureList();
        mUtil = Util.getInstance();
        mSeatServiceManager.addShortcutComfortModelNotifyListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize the Comfort service
     * @param context : Reference to the Context.
     */
    @Override
    public void initializeService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mSeatServiceManager.bindService(mContext, false);
        ExternalInputKeyServiceInterfaceManager.getInstance().bindService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add the instance of IComfortShortcutPresenter.
     * @param comfortShortcutPresenter : Instance of IComfortShortcutPresenter.
     */
    public void addComfortShortcutPresenter(IComfortShortcutPresenter comfortShortcutPresenter) {
        mComfortShortcutPresenter = comfortShortcutPresenter;
    }

    /**
     * Method to set current screen
     * @param screenVisible : Screen visibility.
     */
    @Override
    public void setShortcutScreenVisible(boolean screenVisible) {
        mSeatServiceManager.setShortcutScreenVisible(screenVisible);
    }

    /**
     * @brief Method to set comfortId and widgetId of shortCuts
     * @param comfortId controlId of controlItem
     * @param widgetId  widgetId of added shortCut
     */
    @Override
    public void saveComfortShortCut(int comfortId, int widgetId) {
        mSeatServiceManager.saveComfortShortCut(comfortId, widgetId);
    }

    /**
     * @breif Method to get the current status all driver properties.
     */
    @Override
    public void getAllCurrentStatus() {
        TraceLog.entryLog();
        mSeatServiceManager.updateCurrentStatus(mFeatureListData);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get the current status all driver properties.
     */
    @Override
    public String getScreenTitle() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getTitle(getComfortShortcutItems());
    }

    /**
     * @brief  This interface to get the widget id.
     * @param  comfortId : comfort Id of item.
     * @return int : widget Id of item with given comfort Id.
     */
    public int getCurrentComfortStatus(int comfortId) {
        TraceLog.entryLog();
        int currentStatus = ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE;
        int errorStatus = ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE;
        int workingCondition = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        switch (comfortId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                currentStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT).getData();
                errorStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS).getData();
                workingCondition = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS).getData();
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                currentStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT).getData();
                errorStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS).getData();
                workingCondition = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS).getData();
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                currentStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT).getData();
                errorStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS).getData();
                workingCondition = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS).getData();
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                currentStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT).getData();
                errorStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS).getData();
                workingCondition = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS).getData();
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                currentStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL).getData();
                errorStatus = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS).getData();
                workingCondition = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS).getData();
                break;
            default:
                TraceLog.log(Constants.TAG, " Invalid Comfort Shortcut Id");

        }
        TraceLog.log(Log.INFO, Constants.TAG,
                "currentStatus" + currentStatus + "errorStatus"
                        + errorStatus + "workingCondition" + workingCondition);
        mLoggerInstance.warn(Constants.LOG_CLIMATE_GET_SHORTCUT_INDEX, workingCondition);

        if (errorStatus == ComfortSeatInterfaceConstants.ErrorStatus.PRESENT
            || workingCondition == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
            currentStatus = ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
        }
        TraceLog.exitLog();
        return currentStatus;
    }

    /**
     * @brief Method to unbind the Vehicle service
     */
    @Override
    public void unbindService() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort Shortcut model unbind "
                + "Service called mContext : " + mContext);
        if (mContext != null) {
            mSeatServiceManager.unBindService(mContext);
            ExternalInputKeyServiceInterfaceManager.getInstance().unBindService();
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Interface to be invoked when Comfort Service is Connected.
     */
    @Override
    public void onComfortServiceConnected() {
        TraceLog.entryLog();
        mComfortShortcutPresenter.getAllInitialProperty();
        mComfortShortcutPresenter.loadComfortShortcuts();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update title based on available Seats option
     * @param comfortShortcutListItems List of Shortcut items
     */
    private String getTitle(ArrayList<ComfortShortcutListItem> comfortShortcutListItems) {
        TraceLog.entryLog();
        String title;
        if (comfortShortcutListItems != null && !comfortShortcutListItems.isEmpty()
                && !isWheelAvailable(comfortShortcutListItems)) {
            title = Utils.getStringResource(mContext, ResourceConstants.SHORTCUT_TITLE_SEATS);
        } else {
            title = Utils.getStringResource(mContext, ResourceConstants.SHORTCUT_TITLE_SEATS_WHEEL);
        }
        TraceLog.exitLog();
        return title;
    }

    /**
     * @breif Method to check Wheel availability
     * @param shortcutListItems List of Comfort shortcut items
     */
    private boolean isWheelAvailable(ArrayList<ComfortShortcutListItem> shortcutListItems) {
        boolean isWheelAvailable = false;
        for (ComfortShortcutListItem shortcutListItem : shortcutListItems) {
            if (shortcutListItem.getComfortId() == ComfortSeatInterfaceConstants
                    .ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {
                isWheelAvailable = true;
            }
        }
        return isWheelAvailable;
    }

    /**
     * @breif Method to get the comfort shortcut list.
     */
    @Override
    public ArrayList<ComfortShortcutListItem> getComfortShortcutItems() {
        ArrayList<ComfortShortcutListItem> comfortShortcutListItems = new ArrayList<>();
        if (mSeatServiceManager != null && mContext != null) {
            comfortShortcutListItems = getShortcutComfortItems(mSeatServiceManager
                    .getComfortShortcutList());
            if (!comfortShortcutListItems.isEmpty()) {
                comfortShortcutListItems = ComfortShortCutProvider.getInstance()
                        .filterValidShortcuts(mContext, comfortShortcutListItems);
            }
            ShortcutCacheManager.getInstance().saveShortcutList(comfortShortcutListItems);
            TraceLog.log(Log.INFO, Constants.TAG, "Comfort ShortCut List item size "
                    + comfortShortcutListItems.size());
            mLoggerInstance.warn(Constants.LOG_CLIMATE_GET_SHORTCUT_ITEMS, "Comfort ShortCut List item size "
                    + comfortShortcutListItems.size());
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "mSeatServiceManager is null ");
        }
        return comfortShortcutListItems;
    }

    /**
     * @brief Method to get driver distraction status
     */
    @Override
    public boolean getDriverDistractionStatus() {
        return mSeatServiceManager.getDriverDistractionStatus();
    }


    /**
     * @brief Method to build a list of options from available Comfort option ids
     * @param availableComfortList array of control option ids
     * @return array of ControlListItem objects
     */
    private ArrayList<ComfortShortcutListItem> getShortcutComfortItems(
            List<ComfortShortcutOption> availableComfortList) {
        entryLog();
        ArrayList<ComfortShortcutListItem> shortcutComfortListItems = new ArrayList<>();

        if (availableComfortList != null) {
            for (ComfortShortcutOption comfortShortcutOption : availableComfortList) {
                ComfortShortcutListItem item = null;
                String shortcutTitle;
                switch (comfortShortcutOption.getComfortId()) {
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                        } else {
                            shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                        }
                        item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                comfortShortcutOption.getWorkingConditionStatus()
                                        == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                Constants.WIDGET_SIZE_H100_W50);
                        shortcutComfortListItems.add(item);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                        } else {
                            shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                        }
                        item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                comfortShortcutOption.getWorkingConditionStatus()
                                        == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                Constants.WIDGET_SIZE_H100_W50);
                        shortcutComfortListItems.add(item);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                        } else {
                            shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                        }
                        item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                comfortShortcutOption.getWorkingConditionStatus()
                                        == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                Constants.WIDGET_SIZE_H100_W50);
                        shortcutComfortListItems.add(item);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                            shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                        } else {
                            shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                        }
                        item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                comfortShortcutOption.getWorkingConditionStatus()
                                        == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                Constants.WIDGET_SIZE_H100_W50);
                        shortcutComfortListItems.add(item);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                        item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                ResourceConstants.SHORTCUT_HEATED_STEERING_WHEEL,
                                comfortShortcutOption.getComfortStatus(),
                                comfortShortcutOption.getWorkingConditionStatus()
                                        == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                Constants.WIDGET_SIZE_H100_W50);
                        shortcutComfortListItems.add(item);
                        break;
                    default:
                        TraceLog.log(" Invalid Controls option");
                        break;
                }
            }
        }
        exitLog();
        return shortcutComfortListItems;
    }

    /**
     * @brief Method used to Subscribe Back Hk.
     */
    @Override
    public void subscribeBackButtonHk() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_MODEL_SUBSCRIBE_EXTERNAL_KEY);
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeExternalKeyPress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to Unsubscribe Back Hk.
     */
    @Override
    public void unSubscribeBackButtonHk() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_MODEL_UNSUBSCRIBE_EXTERNAL_KEY);
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_MODEL_START_OBSERVING);
        ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.EXTERNAL_BACK_KEY_PRESS).registerObserver(this);
        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants.SCREEN_OFF)
                .registerObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.registerObserver(this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_MODEL_STOP_OBSERVING);
        TraceLog.entryLog();
        ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.EXTERNAL_BACK_KEY_PRESS).unRegisterObserver(this);
        ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants.SCREEN_OFF)
                .unRegisterObserver(this);
        for (ClimateProperty property : mFeatureListData) {
            if (property != null) {
                property.unRegisterObserver(this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to press back hk.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_MODEL_BACK_BUTTON_CLICKED);
        mComfortShortcutPresenter.onBackButtonPressed();
        TraceLog.exitLog();
    }

    /**
         * @breif Method to create feature list.
         */
    private ArrayList<ClimateProperty> createFeatureList() {
        TraceLog.entryLog();
        ArrayList<ClimateProperty> mFeatureList = new ArrayList<>();
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                Constants.CLIMATE_DRIVER_SEAT_ZONE));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
        mFeatureList.add(ClimatePropertyPool.getInstance().getSeatObservable(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4));
        TraceLog.exitLog();
        return mFeatureList;
    }

    /**
     * Climate property change notification
     * @param propertyType : Climate property type.
     * @param status : Climate property status.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "ComfortShortcutmodel  notifyPropertyChange " + propertyType + ":" + status);
        if (propertyType == Constants.EXTERNAL_BACK_KEY_PRESS) {
            onBackButtonPressed();
        } else if (propertyType == ComfortSeatInterfaceConstants.SCREEN_OFF
                && ScreenConfig.getInstance().isBackHkAllowed()) {
            if (status == ComfortSeatInterfaceConstants.ScreenOffStatus.ON) {
                subscribeBackButtonHk();
            } else {
                unSubscribeBackButtonHk();
            }
        } else if ((propertyType == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId
                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                || propertyType == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId
                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4)
                && status == ComfortSeatInterfaceConstants.JudgmentState.RESTRICTED) {
            mComfortShortcutPresenter.notifyDriverDistraction();
        } else {
            TraceLog.log(Log.INFO,  Constants.TAG, "propertyType is not expected one ");
        }
        TraceLog.exitLog();
    }
}