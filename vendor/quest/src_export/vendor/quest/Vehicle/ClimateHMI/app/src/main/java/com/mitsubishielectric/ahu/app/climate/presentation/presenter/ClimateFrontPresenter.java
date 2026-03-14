/**
 * @file ClimateFrontPresenter.java
 * @brief ClimateFrontPresenter class act as a interface between climate front view and front model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontModelInterface;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontModelNotify;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontView;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ClimateFrontPresenter class act as a interface between climate front view and front model.
 */
public class ClimateFrontPresenter implements IClimateFrontPresenter, IClimateFrontModelNotify {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of Climate front view interface.
     */
    private IClimateFrontView mClimateFrontView;

    /**
     * Instance of Climate Front Model interface.
     */
    private IClimateFrontModelInterface mClimateFrontModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the handler
     */
    private Handler mHandler;

    /**
     * Instance of the handler
     */
    private ScreenConfig mScrConfig;

    /**
     * Variable to check whether Reset needed on Fragment switch
     */
    private boolean mPowerResetRequired = false;

    /**
     * Instnace of the util.
     */
    private IUtil mUtil;

    /**
     * @brief Constructor of ClimateFrontPresenter.
     *
     * @param climateFrontView : object of IClimateFrontView.
     */
    public ClimateFrontPresenter(Context context, IClimateFrontView climateFrontView,
                                 ITouchUpdater updater) {
        TraceLog.entryLog();
        mScrConfig = ScreenConfig.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mContext =  context;
        mUtil = Util.getInstance();
        mClimateFrontView = climateFrontView;
        mClimateFrontModel = new ClimateFrontModel();
        mClimateFrontModel.addPresenterListener(this);
        mHandler = new HvacPageTouchHandler(updater);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init observer.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateFrontModel.startObserving();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for loading front view.
     */
    @Override
    public void updateCurrentStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Climate Front page updateCurrentStatus");
        mClimateFrontModel.updateInitialState();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Touch Event.
     * @param id Current touched view.
     * @param action User event on view.
     */
    @Override
    public void onViewTouchEvent(int id, boolean action) {
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, id);
        bundle.putBoolean(Constants.TouchHandler.KEY_STATUS, action);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyPropertyChange: Handler NULL");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_HANDLER_NULL);
        }
    }

    /**
     * @brief Method to update Sync status change to service.
     */
    @Override
    public void onSyncViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleSync(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update AC status change to service.
     * @param pressStatus Button press status.
     */
    @Override
    public void onAcViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAc(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Climate status change to service.
     */
    @Override
    public void onClimateStatusViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mPowerResetRequired = (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED);
        mClimateFrontModel.toggleClimateStatus(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the air Flow defrost.
     * @param pressStatus Press status.
     */
    @Override
    public void onAirflowWindshieldChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAirFlowWindshield(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the air FlowFace.
     * @param pressStatus Press status.
     */
    @Override
    public void onAirFlowPanelViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAirFlowPanel(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the air floor mode.
     * @param pressStatus Press status.
     */
    @Override
    public void onAirFlowFloortViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAirFlowFloor(pressStatus);
        TraceLog.exitLog();
    }

    @Override
    public void onAirFlowPanelFloorViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAirFlowPanelFloor(pressStatus);
        TraceLog.exitLog();
    }

    @Override
    public void onAirFlowWindshieldFloorViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleAirFlowWindshieldFloor(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Max AC status change to service.
     * @param pressStatus Button press status.
     */
    @Override
    public void onMaxAcViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleMaxAc(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Max Defrost status change to service.
     * @param pressStatus Button press status.
     */
    @Override
    public void onMaxDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleMaxDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Rear Defrost status change to service.
     */
    @Override
    public void onRearDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleRearDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Front Defrost status change to service.
     */
    @Override
    public void onFrontDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleFrontDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Recirculation status change to service.
     */
    @Override
    public void onRecirculationViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleRecirculation(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Auto status change to service.
     */
    @Override
    public void onAutoStatusViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.toggleFrontAuto(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the blower speed.
     * @param speed Blower speed.
     * @param pressStatus Button Press status.
     */
    @Override
    public void onBlowerSpeedSelected(int speed, int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontModel.setBlowerSpeed(HvacServiceInterfaceConstants
                        .BlowerButtonType.SELECT, speed, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Left Temperature Down status change to service.
     */
    @Override
    public void onLeftTemperatureDown(int pressStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onLeftTemperatureDown" + pressStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_DOWN_PRESS_STATUS, pressStatus);
        mClimateFrontModel.decrementLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Left Temperature Up status change to service.
     */
    @Override
    public void onLeftTemperatureUp(int pressStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onLeftTemperatureUp" + pressStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_UP_PRESS_STATUS, pressStatus);
        mClimateFrontModel.incrementLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right Temperature Down status change to service.
     */
    @Override
    public void onRightTemperatureDown(int pressStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRightTemperatureDown" + pressStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_DOWN_PRESS_STATUS, pressStatus);
        mClimateFrontModel.decrementRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * Method to update Left Temperature select status change to service.
     */
    @Override
    public void onLeftTemperatureSelect(int progress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onLeftTemperatureSelect" + progress);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_SELECTED_STATUS, progress);
        mClimateFrontModel.selectLeftTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * Method to update Right Temperature select status change to service.
     */
    @Override
    public void onRightTemperatureSelect(int progress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRightTemperatureSelect" + progress);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_SELECTED_STATUS, progress);
        mClimateFrontModel.selectRightTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right Temperature Up status change to service.
     */
    @Override
    public void onRightTemperatureUp(int pressStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRightTemperatureUp" + pressStatus);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_UP_PRESS_STATUS, pressStatus);
        mClimateFrontModel.incrementRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Right/Left Temperature status change to service.
     */
    @Override
    public void onStatusTemperatureSelect(int viewId, int progress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onStatusTemperatureSelect" + progress);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_STATUS_TEMP_SELECTED, progress);
        if (viewId == R.id.li_automatic_left) {
            mClimateFrontModel.onLeftTempStatusChange(progress);
        } else {
            mClimateFrontModel.onRightTempStatusChange(progress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify SYNC status change.
     * @param completed SYNC Status.
     */
    @Override
    public void onFeatureUpdatedCompleted(int completed) {
        TraceLog.entryLog();
        int status = mClimateFrontModel.getFrontHvacPowerStatus();
        if (status == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideClimateStatusFeatureView();
        } else {
            mClimateFrontView.showClimateStatusFeatureView();
            TraceLog.log(Constants.TAG, "onFeatureUpdatedCompleted" + status);
            if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
                mClimateFrontView.updateBlowerSpeedAutoMode();
                mClimateFrontModel.updateAirFlowAutoMode();
                mClimateFrontView.updateClimateStatusView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
                mClimateFrontView.updateBlowerSpeedAutoMode();
                mClimateFrontModel.disableAirFlowAutoMode();
                mClimateFrontView.updateClimateStatusView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
                mClimateFrontView.disableBlowerSpeedAutoMode();
                updateBlowerSpeed();
                mClimateFrontModel.updateAirFlowAutoMode();
                mClimateFrontView.updateClimateStatusView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
                mClimateFrontView.disableBlowerSpeedAutoMode();
                updateBlowerSpeed();
                mClimateFrontModel.disableAirFlowAutoMode();
                mClimateFrontView.updateClimateStatusView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                mClimateFrontView.updateClimateStatusView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
            } else {
                TraceLog.log(Constants.TAG, "Power status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_POWER_STATUS_SNA);
            }
        }

        /*
         * Loading the temp details*/
        mClimateFrontModel.getAvailabilityForAnim();
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_PAGE_ANIMATION);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify HVAC status change.
     * @param status HVAC Control Status.
     */
    @Override
    public void onHvacControlAutoStatusChanged(int status) {
        TraceLog.log(Log.INFO, TAG, "onHVACControlAutoStatusChanged() called with: "
                + "status = [" + status + "]");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_HVACCONTROL_CHANGED_STATUS, status);

        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
            mClimateFrontView.updateBlowerSpeedAutoMode();
            mClimateFrontModel.updateAirFlowAutoMode();
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
            mClimateFrontView.updateBlowerSpeedAutoMode();
            mClimateFrontModel.disableAirFlowAutoMode();
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
            mClimateFrontView.disableBlowerSpeedAutoMode();
            updateBlowerSpeed();
            mClimateFrontModel.updateAirFlowAutoMode();
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            mClimateFrontView.disableBlowerSpeedAutoMode();
            updateBlowerSpeed();
            mClimateFrontModel.disableAirFlowAutoMode();
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Power indication status is invalid or SNA or Off");
        }
    }

    /**
     * @brief Method to update the View when model notify Blower speed status change.
     */
    private void updateBlowerSpeed() {
        TraceLog.entryLog();
        int status = getPowerStatus();
        int fanSpeed = mClimateFrontModel.getFrontBlowerSpeed();
        TraceLog.log(Log.INFO, TAG, "BlowerFanSpeed " + fanSpeed + ", status: " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATED_BLOWER_SPEED_STATUS,  new Integer[]{status, fanSpeed});
        if (fanSpeed == Constants.FEATURE_NOT_AVAILABLE
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            mClimateFrontView.hideBlowerSpeedFeatureView();
        } else {
            if (fanSpeed == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                TraceLog.log(Log.INFO, TAG, "BlowerFanSpeed is Auto");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_AUTO);
                mClimateFrontView.updateBlowerSpeedAutoMode();
            } else {
                TraceLog.log(Log.INFO, TAG, "BlowerFanSpeed is manual");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_MANUAL);
                mClimateFrontView.showBlowerSpeedFeatureView();
                mClimateFrontView.disableBlowerSpeedAutoMode();
                mClimateFrontView.updateBlowerSpeedView(fanSpeed);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify SYNC status change.
     * @param syncStatus SYNC Status.
     */
    @Override
    public void onSyncChanged(int syncStatus) {
        TraceLog.entryLog();
        if (syncStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideSyncFeatureView();
        } else {
            mClimateFrontView.showSyncFeatureView();

            if (syncStatus == HvacServiceInterfaceConstants.SyncStatus.ON) {
                mClimateFrontView.updateSyncView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);

            } else if (syncStatus == HvacServiceInterfaceConstants.SyncStatus.OFF) {
                mClimateFrontView.updateSyncView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (syncStatus == HvacServiceInterfaceConstants.SyncStatus.BLINK) {
                TraceLog.log(TAG, "Sync status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_SYNC_STATUS_BLINK);

            } else {
                TraceLog.log(TAG, "Sync status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_SYNC_STATUS_SNA);
                mClimateFrontView.updateSyncView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AC status change.
     * @param acStatus AC status.
     */
    @Override
    public void onAcStatusChanged(int acStatus) {
        TraceLog.entryLog();
        if (acStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideAcFeatureView();
        } else {
            mClimateFrontView.showAcFeatureView();

            if (acStatus == HvacServiceInterfaceConstants.AirCondStatus.ON) {
                mClimateFrontView.updateAcStatus(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                mClimateFrontView.enableAcView();

            } else if (acStatus == HvacServiceInterfaceConstants.AirCondStatus.OFF) {
                mClimateFrontView.updateAcStatus(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.enableAcView();

            } else if (acStatus == HvacServiceInterfaceConstants.AirCondStatus.BLINK) {
                TraceLog.log(TAG, "Ac status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_AC_STATUS_BLINK);
                mClimateFrontView.updateAcStatus(Util.getColorResource(mContext,
                        ResourceConstants.DISABLED), false);
                mClimateFrontView.disableAcView();

            } else {
                TraceLog.log(TAG, "Ac status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_AC_STATUS_SNA);
                mClimateFrontView.updateAcStatus(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.enableAcView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AUTO status change.
     * @param autoStatus Auto feature status.
     */
    @Override
    public void onAutoChanged(int autoStatus) {
        TraceLog.entryLog();
        if (autoStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideAutoFeatureView();
        } else {
            mClimateFrontView.showAutoFeatureView();
            if (autoStatus == HvacServiceInterfaceConstants.AutoTempStatus.ON) {
                mClimateFrontView.updateAutoView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                TraceLog.log(TAG, "Auto status is ON");
                mClimateFrontView.updateBlowerSpeedAutoMode();
                mClimateFrontModel.updateAirFlowAutoMode();
                mClimateFrontView.enableAutoView();
            } else if (autoStatus == HvacServiceInterfaceConstants.AutoTempStatus.OFF
                    || autoStatus == HvacServiceInterfaceConstants.AutoTempStatus.SNA) {
                TraceLog.log(TAG, "Auto status is " + autoStatus);
                mClimateFrontView.updateAutoView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.disableBlowerSpeedAutoMode();
                updateBlowerSpeed();
                mClimateFrontModel.disableAirFlowAutoMode();
                mClimateFrontView.enableAutoView();
            } else if (autoStatus == HvacServiceInterfaceConstants.AutoTempStatus.BLINK) {
                TraceLog.log(TAG, "Auto status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_AUTO_STATUS_BLINK);
                mClimateFrontView.updateAutoView(Util.getColorResource(mContext,
                        ResourceConstants.DISABLED), false);
                mClimateFrontView.disableBlowerSpeedAutoMode();
                updateBlowerSpeed();
                mClimateFrontModel.disableAirFlowAutoMode();
                mClimateFrontView.disableAutoView();

            } else {
                TraceLog.log(TAG, "Auto status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_AUTO_STATUS_SNA);
                mClimateFrontView.updateAutoView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.enableAutoView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify REAR DEFOGGER status change.
     * @param rearDefrostStatus Rear Defrost Status.
     */
    @Override
    public void onRearDefrostChanged(int rearDefrostStatus) {
        TraceLog.entryLog();
        if (rearDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideRearDefrostView();
        } else {
            mClimateFrontView.showRearDefrostView();
            if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                mClimateFrontView.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), Util.getDrawableResource(mContext,
                        ResourceConstants.REAR_DEFROST_ON_ICON), true);
                mClimateFrontView.enableRearDefrostView();
            } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                mClimateFrontView.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), Util.getDrawableResource(mContext,
                        ResourceConstants.REAR_DEFROST_OFF_ICON), false);
                mClimateFrontView.enableRearDefrostView();
            } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                mClimateFrontView.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.DISABLED), Util.getDrawableResource(mContext,
                        ResourceConstants.REAR_DEFROST_BLINK_ICON), false);
                mClimateFrontView.disableRearDefrostView();
            } else {
                TraceLog.log(TAG, "Rear defrost status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_SNA);
                mClimateFrontView.updateRearDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), Util.getDrawableResource(mContext,
                        ResourceConstants.REAR_DEFROST_OFF_ICON), false);
                mClimateFrontView.enableRearDefrostView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify MAX AC status change.
     * @param maxAcStatus Max AC status.
     */
    @Override
    public void onMaxAcChanged(int maxAcStatus) {
        TraceLog.entryLog();
        if (maxAcStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideMaxAcFeatureView();
        } else {
            mClimateFrontView.showMaxAcFeatureView();
            if (maxAcStatus == HvacServiceInterfaceConstants.AirCondStatus.ON) {
                mClimateFrontView.updateMaxAcView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                mClimateFrontView.enableMaxAcView();

            } else if (maxAcStatus == HvacServiceInterfaceConstants.AirCondStatus.OFF) {
                mClimateFrontView.updateMaxAcView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.enableMaxAcView();

            } else if (maxAcStatus == HvacServiceInterfaceConstants.AirCondStatus.BLINK) {
                TraceLog.log(TAG, "Max Ac status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_MAX_AC_STATUS_BLINK);
                mClimateFrontView.updateMaxAcView(Util.getColorResource(mContext,
                        ResourceConstants.DISABLED), false);
                mClimateFrontView.disableMaxAcView();

            } else {
                TraceLog.log(TAG, "Max Ac status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_MAX_AC_STATUS_SNA);
                mClimateFrontView.updateMaxAcView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
                mClimateFrontView.enableMaxAcView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify MAX DEFOGGER status change.
     * @param maxDefrostStatus Max DEFOGGER status.
     */
    @Override
    public void onMaxDefrostChanged(int maxDefrostStatus) {
        TraceLog.entryLog();
        if (maxDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideMaxDefrostStatusView();
        } else {
            mClimateFrontView.showMaxDefrostStatusView();
            if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                mClimateFrontView.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);

            } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                mClimateFrontView.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);

            } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                TraceLog.log(TAG, "Max defrost status is BLINK");
                mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_BLINK);

            } else {
                TraceLog.log(TAG, "Max defrost status is SNA");
                mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_SNA);
                mClimateFrontView.updateMaxDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify front defrost status change.
     * @param frontDefrostStatus front defrost status.
     */
    @Override
    public void onFrontDefrostChanged(int frontDefrostStatus) {
        TraceLog.entryLog();
        if (frontDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideFrontDefrostStatusView();
        } else {
            mClimateFrontView.showFrontDefrostStatusView();
            if (frontDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                mClimateFrontView.updateFrontDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.HIGHLIGHTE_TERTIARY), true);
            } else {
                mClimateFrontView.updateFrontDefrostView(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT), false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify RECIRCULATION status change.
     * @param recirculationStatus Recirculation Status.
     */
    @Override
    public void onRecirculationChanged(int recirculationStatus) {
        TraceLog.entryLog();
        if (recirculationStatus == Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.hideRecirculationFeatureView();
        } else {
            mClimateFrontView.showRecirculationFeatureView();
            try {
                if (recirculationStatus == HvacServiceInterfaceConstants.RecricStatus.ON) {
                    mClimateFrontView.updateRecirculationView(mUtil
                            .getSelectedRecirculationImage(mContext), true);
                    mClimateFrontView.enableRecirculationView();
                } else if (recirculationStatus == HvacServiceInterfaceConstants.RecricStatus.OFF) {
                    mClimateFrontView.updateRecirculationView(mUtil
                            .getActiveRecirculationImage(mContext), false);
                    mClimateFrontView.enableRecirculationView();
                } else if (recirculationStatus == HvacServiceInterfaceConstants.RecricStatus.BLINK) {
                    TraceLog.log(TAG, "Recirculation status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_RECIRCULATION_STATUS_BLINK);
                    mClimateFrontView.updateRecirculationView(mUtil
                            .getDisableRecirculationImage(mContext), false);
                    mClimateFrontView.disableRecirculationView();
                } else {
                    TraceLog.log(TAG, "Recirculation status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_RECIRCULATION_STATUS_SNA);
                    mClimateFrontView.updateRecirculationView(mUtil
                            .getActiveRecirculationImage(mContext), false);
                    mClimateFrontView.enableRecirculationView();
                }
            } catch (ImageNotFoundError e) {
                mLogUtility.debug(Constants.LOG_CLIMATE_RECIRCULATION_STATUS_SNA,
                        e.getMessage());
                TraceLog.log(TAG, e.getMessage());
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify RIGHT TEMPERATURE change.
     * @param temperature Left Temperature value.
     * @param isValid temperature is valid or not
     */
    @Override
    public void onLeftTemperatureChanged(String temperature, int isValid) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onLeftTemperatureChanged" + temperature);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_CHANGED, temperature);
        if (temperature.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || temperature.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            temperature = Util.getStringResource(mContext, temperature);
        }
        mClimateFrontView.showLeftTemperatureFeatureView();
        mClimateFrontView.updateLeftTemperatureView(temperature, isValid);

        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    @Override
    public void onLeftTemperatureChanged(int temperature) {
        TraceLog.entryLog();
        mClimateFrontView.showLeftTemperatureFeatureView();
        mClimateFrontView.updateLeftTemperatureView(temperature);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify LEFT TEMPERATURE change.
     * @param temperature Right Temperature value.
     * @param isValid temperature is valid or not
     */
    @Override
    public void onRightTemperatureChanged(String temperature, int isValid) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRightTemperatureChanged" + temperature);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_CHANGED, temperature);
        if (temperature.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || temperature.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            temperature = Util.getStringResource(mContext, temperature);
        }
        mClimateFrontView.showRightTemperatureFeatureView();
        mClimateFrontView.updateRightTemperatureView(temperature, isValid);

        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    @Override
    public void onRightTemperatureChanged(int temperature) {
        TraceLog.log(Log.INFO, TAG, "onRightTemperatureChanged" + temperature);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_CHANGED, temperature);
        mClimateFrontView.showRightTemperatureFeatureView();
        mClimateFrontView.updateRightTemperatureView(temperature);
    }

    /**
     * @brief Method to hide the Left temp view. */
    @Override
    public void hideLeftTemperatureView() {
        TraceLog.entryLog();
        mClimateFrontView.hideLeftTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide the Right temp view. */
    @Override
    public void hideRightTemperatureView() {
        TraceLog.entryLog();
        mClimateFrontView.hideRightTemperatureFeatureView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify FAN SPEED change.
     * @param fanSpeed Fan Speed value.
     */
    @Override
    public void onFanSpeedChanged(int fanSpeed) {
        TraceLog.entryLog();
        int status = getPowerStatus();
        TraceLog.log(Log.INFO, Constants.TAG, "onFanSpeedChanged " + fanSpeed + "Climate Power Status " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_ON_FAN_SPEED_CHANGED,  new Integer[]{fanSpeed, status});

        if (fanSpeed == Constants.FEATURE_NOT_AVAILABLE
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            mClimateFrontView.hideBlowerSpeedFeatureView();
        } else {
            TraceLog.log(Constants.TAG, "onFanSpeedChanged" + fanSpeed);
            if (fanSpeed == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                mClimateFrontView.updateBlowerSpeedAutoMode();
            } else {
                mClimateFrontView.showBlowerSpeedFeatureView();
                mClimateFrontView.disableBlowerSpeedAutoMode();
                mClimateFrontView.updateBlowerSpeedView(fanSpeed);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO WINDSHIELD status change.
     * @param airFlowStatus Status of the Airflow to Windshield.
     */
    @Override
    public void onAirFlowWindShieldChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG,  "Air flow mode " + airFlowStatus + " isPnet " + mUtil.isPnetArchitecture());
        try {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                String resourceName = Util.getInstance().getFrontTriModeResource(airFlowStatus);
                if (!mUtil.isPnetArchitecture()) {
                    mClimateFrontView.updateAirFlowWindShieldView(
                        mContext.getResources().getColor(
                                hmi.common.resources.R.color.highlighte_tertiary, null),
                        Util.getDrawableResource(mContext, resourceName),
                        mContext.getResources().getDrawable(
                                hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                } else {
                    TraceLog.log(Log.INFO, Constants.TAG, "No windshield mode in Pnet");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_NO_WINDSHIELD_IN_PNET);
                }
            } else {
                if (!mUtil.isPnetArchitecture()) {
                    mClimateFrontView.updateAirFlowWindShieldView(
                            Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                            Util.getAirflowWindshieldDrawable(mContext), airFlowStatus == Constants.STATUS_ON);
                } else {
                    TraceLog.log(Log.INFO, Constants.TAG, "No windshield mode in Pnet");
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_NO_WINDSHIELD_IN_PNET);
                }
            }

        } catch (OutOfRangeException outOfRageException) {
            TraceLog.exceptionLog(TAG, outOfRageException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FACE status change.
     * @param airFlowStatus Status of the Airflow to face.
     */
    @Override
    public void onAirFlowPanelChanged(int airFlowStatus) {
        TraceLog.entryLog();
        try {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                String resourceName = Util.getInstance().getFrontTriModeResource(airFlowStatus);
                mClimateFrontView.updateAirFlowPanelView(
                        mContext.getResources().getColor(
                                hmi.common.resources.R.color.highlighte_tertiary, null),
                        Util.getDrawableResource(mContext, resourceName),
                        mContext.getResources().getDrawable(
                                hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
            } else {
                TraceLog.log(Log.INFO, TAG, "onAirFlowPanelChanged_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_PANEL_CHANGED_IN_PNET, airFlowStatus);
                mClimateFrontView.updateAirFlowPanelView(
                        Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                        Util.getAirflowDashboardDrawable(mContext), airFlowStatus == Constants.STATUS_ON);

            }

        } catch (OutOfRangeException outOfRangeException) {
            TraceLog.exceptionLog(TAG, outOfRangeException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FEET status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        try {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                String resourceName = Util.getInstance().getFrontTriModeResource(airFlowStatus);
                mClimateFrontView.updateAirFlowFloorView(
                        mContext.getResources().getColor(
                                hmi.common.resources.R.color.highlighte_tertiary, null),
                        Util.getDrawableResource(mContext, resourceName),
                        mContext.getResources().getDrawable(
                                hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
            } else {
                TraceLog.log(Log.INFO, TAG, "onAirFlowFloorChanged_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_FLOOR_CHANGED_IN_PNET, airFlowStatus);
                mClimateFrontView.updateAirFlowFloorView(
                        Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                        Util.getAirflowFloorDrawable(mContext), airFlowStatus == Constants.STATUS_ON);
            }

        } catch (OutOfRangeException outOfRangeException) {
            TraceLog.exceptionLog(TAG, outOfRangeException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO FEET/PANEL status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowPanelFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAirFlowPanelFloorChanged_Pnet" + airFlowStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_PANEL_FLOOR_CHANGED_IN_PNET, airFlowStatus);
        mClimateFrontView.updateAirFlowPanelFloorView(
                Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                Util.getAirflowPanelFloorDrawable(mContext), airFlowStatus == Constants.STATUS_ON);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the View when model notify AIR FLOW TO WINDSHIELD/FEET status change.
     * @param airFlowStatus Status of the Airflow to Feet.
     */
    @Override
    public void onAirFlowWindshieldFloorChanged(int airFlowStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAirFlowWindshieldFloorChanged_Pnet" + airFlowStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_FLOOR_CHANGED_IN_PNET, airFlowStatus);
        mClimateFrontView.updateAirFlowWindshieldFloorView(
                Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                Util.getAirflowWindshieldFloorDrawable(mContext), airFlowStatus == Constants.STATUS_ON);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Tri mode view.
     * @param status View status.
     */
    @Override
    public void triModeViewController(int status) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "Tri flow mode" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.showAirFlowPanelView();
            mClimateFrontView.showAirFlowFloorView();
            if (mUtil.isPnetArchitecture()) {
                mClimateFrontView.hideAirFlowWindshieldView();
            } else {
                /*CACDF-165516 Remove View of windshield [front defrost]
                mClimateFrontView.showAirFlowWindshieldView();*/
            }
            mClimateFrontView.hideAirFlowPanelFloorView();
            mClimateFrontView.hideAirFlowWindshieldFloorView();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Airflow mode view.
     * @param status View status.
     */
    @Override
    public void airflowModeViewController(int status) {
        TraceLog.entryLog();
        boolean isPnet = mUtil.isPnetArchitecture();
        TraceLog.log(Constants.TAG, "Air flow mode " + status + " isPnet " + isPnet);

        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mClimateFrontView.showAirFlowPanelView();
            mClimateFrontView.showAirFlowFloorView();
            mClimateFrontView.showAirFlowPanelFloorView();
            mClimateFrontView.showAirFlowWindshieldFloorView();
            if (isPnet) {
                mClimateFrontView.hideAirFlowWindshieldView();
            } else {
                /*CACDF-165516 Remove View of windshield [front defrost]
                mClimateFrontView.showAirFlowWindshieldView();*/
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get left & right temp availability.
     */
    @Override
    public void onAvailabilityReceived(boolean leftTemp, boolean rightTemp) {
        mClimateFrontView.onInitViewAnimation(leftTemp, rightTemp);
    }

    /**
     * Method to update the stop of the fragment.
     */
    @Override
    public void stop() {
        mClimateFrontModel.stopObserving();
    }

    /**
     * @brief Method to enable or disable listener.
     */
    @Override
    public void enableListener(boolean isEnabled) {
        if (isEnabled) {
            mClimateFrontModel.addPresenterListener(this);
        } else {
            mClimateFrontModel.disableListener();
        }
    }

    /**
     * @breif Method to reset power Press status on state change
     */
    @Override
    public void resetPowerStatus() {
        if (mPowerResetRequired) {
            mPowerResetRequired = false;
            mClimateFrontModel.toggleClimateStatus(HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }
    }

    /**
     * @brief Method to disable air flow mode.
     */
    @Override
    public void disableAirflow() {
        mClimateFrontModel.disableAirFlowAutoMode();
    }

    /**
     * @breif Method to check power status,
     *        if it mismatch then update the power status.
     */
    @Override
    public int getPowerStatus() {
        int climateStatus = mClimateFrontModel.getLastSavedPowerStatus();
        int tempStatus;
        if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            tempStatus = Constants.STATUS_ON;
        } else if (climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                || climateStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            tempStatus = Constants.STATUS_OFF;
        } else {
            TraceLog.log(Constants.TAG, "Power status is SNA");
            mLogUtility.debug(Constants.LOG_CLIMATE_POWER_STATUS_SNA);
            tempStatus = Constants.STATUS_OFF;
        }
        return tempStatus;
    }
}
