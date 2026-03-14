package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief This Class provides implementation details of ClimateFrontModelHandler class.
 *        This Class extends Handler class to get the functions of message handling.
 */
public class ClimateFrontModelHandler extends Handler {

    /**
     * Weak reference object*/
    private WeakReference<IClimateFrontModelNotify> mPresenterInstance;

    /**
     * Instance of the log utility.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for Front Model handler.
     */
    ClimateFrontModelHandler() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Method to disable listener.
     */
    void disableListener() {
        mPresenterInstance = null;
    }

    /**
     * @brief Method to enable listener.
     * @param presenter Object of IClimateFrontModelNotify interface.
     */
    void enableListener(IClimateFrontModelNotify presenter) {
        mPresenterInstance = new WeakReference<>(presenter);
    }

    /**
     * @brief Message handler method
     * @param msg  Message from handler
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(KEY_PROPERTY_TYPE);
        int status = bundle.getInt(KEY_STATUS);
        TraceLog.log(Log.INFO, TAG, "propertyType = " + propertyType + " value = " + status);

        mLogUtility.info(Constants.LOG_FRONT_MODEL_HANDLER,  new Integer[]{propertyType, status});
        if (mPresenterInstance == null) {
            return;
        }
        IClimateFrontModelNotify presenterInstance = mPresenterInstance.get();
        if (presenterInstance != null) {

            switch (propertyType) {
                case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                    presenterInstance.onHvacControlAutoStatusChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                    presenterInstance.onAcStatusChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                    presenterInstance.onMaxAcChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                    presenterInstance.onMaxDefrostChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                    presenterInstance.onSyncChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                    presenterInstance.onRecirculationChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                    presenterInstance.onFrontDefrostChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                    presenterInstance.onRearDefrostChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                    presenterInstance.onAutoChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                    presenterInstance.triModeViewController(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
                    presenterInstance.onAirFlowWindShieldChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
                    presenterInstance.onAirFlowPanelChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
                    presenterInstance.onAirFlowFloorChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                    presenterInstance.onFanSpeedChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                    presenterInstance.airflowModeViewController(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                    presenterInstance.onAirFlowFloorChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                    presenterInstance.onAirFlowPanelChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                    presenterInstance.onAirFlowWindShieldChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                    presenterInstance.onAirFlowPanelFloorChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                    presenterInstance.onAirFlowWindshieldFloorChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                    int isValidDrvTemp = ClimatePropertyPool.getInstance()
                            .getObservable(HvacServiceInterfaceConstants.FeatureKind.VALID_DRV_TEMP).getData();
                    if (Util.getInstance().getTempDriverSide()
                            == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            TraceLog.log(TAG, "Feature unavailable hide left Temperature");
                            presenterInstance.hideLeftTemperatureView();
                        } else {
                            try {
                                presenterInstance.onLeftTemperatureChanged(Util
                                        .getInstance().getRelatedTemp(propertyType, status), isValidDrvTemp);
                                TraceLog.log(TAG, "Frature available on left Temperature");
                                presenterInstance.onLeftTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    } else {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            TraceLog.log(TAG, "Feature unavailable hide right Temperature");
                            presenterInstance.hideRightTemperatureView();
                        } else {
                            try {
                                presenterInstance.onRightTemperatureChanged(Util.getInstance()
                                        .getRelatedTemp(propertyType, status), isValidDrvTemp);
                                TraceLog.log(TAG, "Feature available on right Temperature");
                                presenterInstance.onRightTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                    int isValidPsgTemp = ClimatePropertyPool.getInstance()
                            .getObservable(HvacServiceInterfaceConstants.FeatureKind.VALID_PSG_TEMP).getData();
                    if (Util.getInstance().getTempDriverSide()
                            == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            presenterInstance.hideRightTemperatureView();
                        } else {
                            try {
                                presenterInstance.onRightTemperatureChanged(Util.getInstance()
                                        .getRelatedTemp(propertyType, status), isValidPsgTemp);
                                presenterInstance.onRightTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    } else {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            presenterInstance.hideLeftTemperatureView();
                        } else {
                            try {
                                presenterInstance.onLeftTemperatureChanged(Util
                                        .getInstance().getRelatedTemp(propertyType, status), isValidPsgTemp);
                                presenterInstance.onLeftTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    }
                    break;

                case Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED:
                    presenterInstance.onFeatureUpdatedCompleted(status);
                    break;

                default:
                    //do nothing
                    break;
            }
        }
    }

}