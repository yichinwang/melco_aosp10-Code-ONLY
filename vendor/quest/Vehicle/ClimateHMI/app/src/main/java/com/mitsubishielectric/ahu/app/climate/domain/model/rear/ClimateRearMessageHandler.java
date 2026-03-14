/**
 * @file        ClimateRearMessageHandler.java
 * @brief       ClimateRearMessageHandler handler class to handle the continuous message update.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Class to handle the message update from the model class to the presenter on continuous
 *         way.
 */
public class ClimateRearMessageHandler extends Handler {

    /**
     * Weak reference object*/
    private WeakReference<IClimateRearModelNotifier> mPresenterInstance;

    /**
     * Log utility details.
     */
    private LogUtility mLogUtility;

    /**
     * @breif Default constructor.
     * @param notifier Instance for the notifier.
     */
    ClimateRearMessageHandler(IClimateRearModelNotifier notifier) {
        mPresenterInstance = new WeakReference<>(notifier);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Method will gets called on receive of the new message.
     * @param msg Current new message.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(KEY_PROPERTY_TYPE);
        int status = bundle.getInt(KEY_STATUS);
        TraceLog.log(Log.WARN, TAG, "propertyType = " + propertyType + " value = " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_MESSAGE_HANDLER);
        IClimateRearModelNotifier mModelNotifier = mPresenterInstance.get();
        if (mModelNotifier != null) {

            switch (propertyType) {
                case Constants.CLIMATE_REAR_STATUS_UPDATE_COMPLETED:
                    mModelNotifier.onFeatureUpdatedCompleted(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                    mModelNotifier.onRearHvacControlAutoStatusChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                    mModelNotifier.onSyncStateUpdate(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                    mModelNotifier.onAutoStateUpdate(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                    mModelNotifier.onLockStateUpdate(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
                case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                    if (status == Constants.FEATURE_NOT_AVAILABLE) {
                        mModelNotifier.hideLeftTemperatureView();
                    } else {
                        int isValid = ClimatePropertyPool.getInstance()
                                .getObservable(HvacServiceInterfaceConstants.FeatureKind
                                        .VALID_REAR_LEFT_TEMP).getData();
                        try {
                            mModelNotifier.onUpdateLeftTemperatureStatus(Util.getInstance()
                                    .getRelatedTemp(propertyType, status), isValid);
                            mModelNotifier.onUpdateLeftTemperatureStatus(status);
                        } catch (OutOfRangeException e) {
                            mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                        }
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                    if (status == Constants.FEATURE_NOT_AVAILABLE) {
                        mModelNotifier.hideRightTemperatureView();
                    } else {
                        int isValid = ClimatePropertyPool.getInstance()
                                .getObservable(HvacServiceInterfaceConstants.FeatureKind
                                        .VALID_REAR_RIGHT_TEMP).getData();
                        try {
                            mModelNotifier.onUpdateRightTemperatureStatus(Util.getInstance()
                                    .getRelatedTemp(propertyType, status), isValid);
                            mModelNotifier.onUpdateRightTemperatureStatus(status);
                        } catch (OutOfRangeException e) {
                            mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                        }
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:
                    mModelNotifier.onUpdateBlowerSpeed(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                    mModelNotifier.onUpdateRearModeViewStatus(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL:
                    mModelNotifier.onAirFlowPanelChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR:
                    mModelNotifier.onAirFlowFloorChanged(status);
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_BILVL:
                    mModelNotifier.onAirFlowBilevelChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                    mModelNotifier.onRearBlowerStatus(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                    mModelNotifier.onAirflowStatus(status);
                    break;

                default:
                    TraceLog.log(Log.DEBUG, TAG, " Unable to handel the property :"
                            + propertyType + " " + "and data: " + status);

            }
        }
        TraceLog.exitLog();
    }
}
