/**
 * @file      ComfortShortCutUpdateViewReceiver.java
 * @brief     ComfortShortCutUpdateViewReceiver is to manage updates from Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.DEFAULT_INDEX_VALUE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Receiver class for Comfort Seats Shortcut update.
 */
public class ComfortShortCutUpdateViewReceiver extends BroadcastReceiver {

    /**
     * Instance fo the sUtil.
     */
    private  static  ComfortShortCutUpdateViewReceiver sShortCutUpdateViewReceiver;

    /**
     * Instance for is registered value
     */
    private boolean mIsRegistered = false;

    /**
     * LogDog instance.
     */
    private LogUtility mLoggerInstance;

    /**
     * Constructor which initialize logdog instance.
     */
    public ComfortShortCutUpdateViewReceiver() {
        this.mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to provide the current class instance.
     * @return Current class instance.
     */
    public static ComfortShortCutUpdateViewReceiver getInstance() {
        synchronized (ComfortShortCutUpdateViewReceiver.class) {
            if (sShortCutUpdateViewReceiver == null) {
                sShortCutUpdateViewReceiver = new ComfortShortCutUpdateViewReceiver();
            }
        }
        return sShortCutUpdateViewReceiver;
    }

    /**
     * @brief register receiver
     * @param context - Context
     * @param filter - Intent Filter
     * @return see Context.registerReceiver(BroadcastReceiver,IntentFilter)
     */
    public Intent register(Context context, IntentFilter filter) {
        try {
            return !mIsRegistered
                    ? context.registerReceiver(this, filter)
                    : null;
        } finally {
            mIsRegistered = true;
        }
    }

    /**
     * @brief Broadcast onReceive method.
     * @param context : Context.
     * @param intent : Intent with bundle.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getAction() != null) {
            TraceLog.log(Log.WARN, TAG, "HmiReceiver-onReceive intent.getAction()" + intent.getAction());
            if (intent.getAction().equals(
                    ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW)) {
                Bundle bundle = intent.getBundleExtra(Constants.BROADCAST_HMI_EXTRA);
                if (bundle != null) {
                    String action = bundle.getString(ComfortSeatInterfaceConstants.KEY_COMFORT_UPDATE_ACTION);
                    mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT, " Shortcut broadcast action : "
                            + action);
                    TraceLog.log(Log.WARN, TAG, "HmiReceiver-onReceive" + action);
                    switch (action) {
                        case ComfortSeatInterfaceConstants.ACTION_COMFORT_INIT_COMPLETED:
                            ComfortShortCutProvider.getInstance().cancelWaitingForList();
                            updateVehicleModel(bundle);
                            updateDriverSide(bundle);
                            initShortcutData(context, bundle);
                            int[] appwidgetids = bundle.getIntArray(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS);
                            ComfortShortCutProvider.getInstance().executeShortcutUpdateViews(context, appwidgetids);
                            break;
                        case ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_LIST:
                            updateVehicleModel(bundle);
                            updateDriverSide(bundle);
                            ComfortShortCutProvider.getInstance().cancelWaitingForList();
                            int[] appWidgetIds = bundle.getIntArray(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS);
                            ArrayList<ComfortShortcutOption> comfortShortcutOptions = bundle.getParcelableArrayList(
                                    ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST);
                            if (appWidgetIds != null && appWidgetIds.length > 0 && comfortShortcutOptions != null
                                    && !comfortShortcutOptions.isEmpty()) {
                                ComfortShortCutProvider.getInstance().updateShortcutViews(context, appWidgetIds,
                                        comfortShortcutOptions);
                            }
                            break;
                        case ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_ITEM:
                            updateVehicleModel(bundle);
                            updateDriverSide(bundle);
                            int maxLevel = bundle.getInt(ComfortSeatInterfaceConstants.KEY_COMFORT_MAX_LEVEL,
                                    Constants.DEFAULT_INDEX_VALUE);
                            boolean isDriverDistractionStatus = bundle.getBoolean(ComfortSeatInterfaceConstants
                                            .KEY_COMFORT_SHORTCUT_IS_DD_STATUS,
                                    Constants.BUNDLE_CONST_FALSE);
                            ComfortShortcutOption comfortShortcutOption = bundle.getParcelable(
                                    ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST_ITEM);
                            if (comfortShortcutOption != null) {
                                TraceLog.log(Log.WARN, TAG, "Shortcut item" + comfortShortcutOption.getComfortId());
                                ComfortShortCutProvider.getInstance().updateShortcutViewStatus(context,
                                        comfortShortcutOption, maxLevel, isDriverDistractionStatus);
                            }
                            break;
                        default:
                            TraceLog.log(Log.WARN, TAG, "HmiReceiver-onReceive unhandled action");
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "HmiReceiver-onReceive Shortcut broadcast bundle is NULL");
                    mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                            " Shortcut broadcast bundle is NULL");
                }
            }  else {
                TraceLog.log(Log.DEBUG, Constants.TAG, "HmiReceiver-onReceive" + "Neither list nor item updated");
                mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                        " Shortcut remote view notify complete ");
                TraceLog.log(Log.WARN, TAG,
                        "HmiReceiver-onReceive intent.getAction() Shortcut remote view notify complete ");
            }
        }
    }

    /**
     * @param bundle : Bundle data containing list
     * @brief Method to initialise shortcut data list.
     */
    private void initShortcutData(Context context, Bundle bundle) {
        ArrayList<ComfortShortcutOption> comfortShortcutOptions = bundle.getParcelableArrayList(
                ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST);
        if (comfortShortcutOptions != null
                && !comfortShortcutOptions.isEmpty()) {
            ComfortShortCutProvider.getInstance().saveComfortShortcutList(context, comfortShortcutOptions);
            mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_INIT_DATA, " Shortcut init completed model "
                    + " size : " + comfortShortcutOptions.size());
        }
    }

    /**
     * @param bundle : Bundle containing the vehicle model.
     * @brief Method to update the vehicle model.
     */
    private void updateVehicleModel(Bundle bundle) {
        int vehicleModel = bundle.getInt(
                ComfortSeatInterfaceConstants.KEY_VEHICLE_MODEL,
                Constants.DEFAULT_INDEX_VALUE);
        if (vehicleModel != DEFAULT_INDEX_VALUE) {
            ScreenConfig.getInstance().setVehicleModel(vehicleModel);
        }
        mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_INIT_DATA,
                "updateVehicleModel: " + vehicleModel);
        TraceLog.log(Log.WARN, TAG, "updateVehicleModel: " + vehicleModel);
    }

    /**
     * @param bundle : Bundle containing the driver side value
     * @brief Method to update the driver side
     */
    private void updateDriverSide(Bundle bundle) {
        int driverSide = bundle.getInt(
                ComfortSeatInterfaceConstants.KEY_DRIVER_SIDE,
                Constants.DEFAULT_INDEX_VALUE);
        if (driverSide != DEFAULT_INDEX_VALUE) {
            ScreenConfig.getInstance().setDriverSide(driverSide);
            ClimatePropertyPool.getInstance().getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE)
                    .setData(driverSide);
        }
        mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_INIT_DRIVER,
                "updateDriverSide: " + driverSide);
    }

    /**
     * @brief unregister received
     * @param context - context
     * @return true if was registered else false
     */
    public boolean unregister(Context context) {
        return mIsRegistered
                && unregisterInternal(context);
    }

    /**
     * @brief unregister received
     * @param context - context
     * @return true if was registered else false
     */
    private boolean unregisterInternal(Context context) {
        context.unregisterReceiver(this);
        mIsRegistered = false;
        return true;
    }

}
