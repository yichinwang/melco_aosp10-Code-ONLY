/**
 * @file       ClimateWidgetMessageHandler.java
 * @brief      ClimateWidgetMessageHandler class to provide message handler class to manage the widget
 *             model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the handler class to manage the message queue of
 *        android handler class.
 */
public class ClimateWidgetMessageHandler extends Handler {

    /**
     * Instance for the IClimateWidgetDetailsModelNotifier class */
    private IClimateWidgetDetailsModelNotifier mPresenterInstance;


    /**
     * Instance of log utility.
     */
    private LogUtility mLogUtility;


    /**
     * Instance of log utility.
     */
    private int mTriModeWindshieldStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mTriModePanelStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mTriModeFloorStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mAirflowModeWindshieldStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mAirflowModePanelStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mAirflowModeFloorStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mAirflowModeBilviStatus = Constants.INVALID_MODE_DATA_VALUE;

    /**
     * Instance of log utility.
     */
    private int mAirflowModeMixStatus = Constants.INVALID_MODE_DATA_VALUE;

    private IUtil mUtil;

    /**
     * @brief Parameterized constructor for Front Model handler.
     * @param presenter Object of IClimateWidgetDetailsModelNotifier interface.
     */
    ClimateWidgetMessageHandler(IClimateWidgetDetailsModelNotifier presenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mUtil = Util.getInstance();
        mPresenterInstance = presenter;
    }

    /**
     * @brief Message handler method
     * @param msg  Message from handler
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(Constants.KEY_PROPERTY_TYPE);
        int status = bundle.getInt(Constants.KEY_STATUS);
        TraceLog.log(Log.INFO, Constants.TAG,
                "handleMessage_climate_widget" + propertyType + "Status" + status);
        mLogUtility.info(Constants.LOG_WIDGET_HANDLER, "propertyType: " + propertyType + "status: " + status);
        if (mPresenterInstance != null) {

            switch (propertyType) {

                case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                    mPresenterInstance.onMaxAcViewChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                    mPresenterInstance.onSyncViewChanged(status);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                    mPresenterInstance.onAutoViewChanged(status);
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
                    if (mTriModeWindshieldStatus != status && !mUtil.isPnetArchitecture()) {
                        mTriModeWindshieldStatus = status;
                        mPresenterInstance.onAirFlowWindShieldChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
                    if (mTriModePanelStatus != status) {
                        mTriModePanelStatus = status;
                        mPresenterInstance.onAirFlowPanelChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
                    if (mTriModeFloorStatus != status) {
                        mTriModeFloorStatus = status;
                        mPresenterInstance.onAirFlowFloorChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                    if (mAirflowModeFloorStatus != status) {
                        mAirflowModeFloorStatus = status;
                        mPresenterInstance.onAirFlowFloorChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                    if (mAirflowModePanelStatus != status) {
                        mAirflowModePanelStatus = status;
                        mPresenterInstance.onAirFlowPanelChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                    if (mAirflowModeWindshieldStatus != status && !mUtil.isPnetArchitecture()) {
                        mAirflowModeWindshieldStatus = status;
                        mPresenterInstance.onAirFlowWindShieldChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                    if (mAirflowModeBilviStatus != status) {
                        mAirflowModeBilviStatus = status;
                        mPresenterInstance.onAirFlowPanelFloorChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                    if (mAirflowModeMixStatus != status) {
                        mAirflowModeMixStatus = status;
                        mPresenterInstance.onAirFlowWindshieldFloorChanged(status);
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                    if (Util.getInstance().getTempDriverSide()
                            == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            mPresenterInstance.hideLeftTemperatureView();
                        } else {
                            mPresenterInstance.showLeftTemperatureView();
                            try {
                                mPresenterInstance.onLeftTemperatureChanged(Util
                                        .getInstance().getRelatedTemp(propertyType, status));
                                mPresenterInstance.onLeftTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    } else {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            mPresenterInstance.hideRightTemperatureView();
                        } else {
                            mPresenterInstance.showRightTemperatureView();
                            try {
                                mPresenterInstance.onRightTemperatureChanged(Util.getInstance()
                                        .getRelatedTemp(propertyType, status));
                                mPresenterInstance.onRightTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    }
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                    if (Util.getInstance().getTempDriverSide()
                            == HvacServiceInterfaceConstants.DriverSide.LEFT) {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            mPresenterInstance.hideRightTemperatureView();
                        } else {
                            mPresenterInstance.showRightTemperatureView();
                            try {
                                mPresenterInstance.onRightTemperatureChanged(Util.getInstance()
                                        .getRelatedTemp(propertyType, status));
                                mPresenterInstance.onRightTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    } else {
                        if (status == Constants.FEATURE_NOT_AVAILABLE) {
                            mPresenterInstance.hideLeftTemperatureView();
                        } else {
                            mPresenterInstance.showLeftTemperatureView();
                            try {
                                mPresenterInstance.onLeftTemperatureChanged(Util
                                        .getInstance().getRelatedTemp(propertyType, status));
                                mPresenterInstance.onLeftTemperatureChanged(status);
                            } catch (OutOfRangeException e) {
                                mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
                            }
                        }
                    }
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                    mPresenterInstance.onPowerStatusChanged(status);
                    break;
                case Constants.CLIMATE_FRONT_STATUS_UPDATE_COMPLETED:
                    mPresenterInstance.onFeatureUpdatedCompleted(status);
                    break;
                default:
                    //do nothing
                    break;
            }
        }
    }
}