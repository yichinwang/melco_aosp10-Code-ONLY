/**
 * @file ClimateRearPresenter.java
 * @brief ClimateRearPresenter loads the Fragments presenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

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
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearModelNotifier;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the presenter interface for th rear model class and view.
 */
public class ClimateRearPresenter implements IClimateRearPresenter {

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the IClimateRearFragment;
     */
    private IClimateRearFragment mViewNotifier;

    /**
     * Instance of the IClimateRearModel.
     */
    private IClimateRearModel mClimateRearModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Util
     */
    private IUtil mUtil;

    /**
     * Instance of the handler
     */
    private Handler mHandler;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of the climate rear model notifier.
     */
    IClimateRearModelNotifier mClimateRearModelNotifier = new  IClimateRearModelNotifier() {

        /**
         * @param updateStatus Changed sync status.
         * @brief Interface to notify change in Sync status.
         */
        @Override
        public void onFeatureUpdatedCompleted(int updateStatus) {
            int status = mClimateRearModel.getRearHvacPowerStatus();
            if (status == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideOffFeatureView();
            } else {
                mViewNotifier.showOffFeatureView();
                if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
                    mViewNotifier.updateBlowerAutoMode();
                    mClimateRearModel.updateRearAirFlowAutoMode();
                    mViewNotifier.updateOffView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    TraceLog.log(Constants.TAG, "Power status is auto mode auto");
                    mLogUtility.info(Constants.LOG_CLIMATE_POWER_AUTO_MODE_AUTO);
                } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
                    mViewNotifier.updateBlowerAutoMode();
                    mViewNotifier.updateOffView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mClimateRearModel.disableRearAirFlowAutoMode();
                    TraceLog.log(Constants.TAG, "Power status is auto mode man");
                    mLogUtility.info(Constants.LOG_CLIMATE_POWER_AUTO_MODE_MAN);
                } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
                    mViewNotifier.disableBlowerAutoMode();
                    updateBlowerSpeed();
                    mViewNotifier.updateOffView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mClimateRearModel.updateRearAirFlowAutoMode();
                    TraceLog.log(Constants.TAG, "Power status is manual mode auto");
                    mLogUtility.info(Constants.LOG_CLIMATE_POWER_MANUAL_MODE_AUTO);
                } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
                    mViewNotifier.disableBlowerAutoMode();
                    updateBlowerSpeed();
                    mViewNotifier.updateOffView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mClimateRearModel.disableRearAirFlowAutoMode();
                    TraceLog.log(Constants.TAG, "Power status is manual mode man");
                    mLogUtility.info(Constants.LOG_CLIMATE_POWER_MANUAL_MODE_MAN);
                } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                    mViewNotifier.updateOffView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    TraceLog.log(Constants.TAG, "Power status is OFF");
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_POWER_OFF);
                } else {
                    TraceLog.log(Constants.TAG, "Power status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_POWER_STATUS_SNA);
                }
            }

            /*
             * Once the update is completed, checking for animation.*/
            initAnimation();
        }

        /**
         * @brief Method to update the View when model notify Rear HVAC status change.
         * @param status Rear HVAC Control Status.
         */
        @Override
        public void onRearHvacControlAutoStatusChanged(int status) {
            if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
                mViewNotifier.updateBlowerAutoMode();
                mClimateRearModel.updateRearAirFlowAutoMode();
                TraceLog.log(Constants.TAG, " Rear HVAC Power status is auto mode auto");
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_REAR_HVAC_AUTO_MODE_AUTO);
            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
                mViewNotifier.updateBlowerAutoMode();
                mClimateRearModel.disableRearAirFlowAutoMode();
                TraceLog.log(Constants.TAG, " Rear HVAC Power status is auto mode man");
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_REAR_HVAC_AUTO_MODE_MAN);
            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
                mViewNotifier.disableBlowerAutoMode();
                updateBlowerSpeed();
                mClimateRearModel.updateRearAirFlowAutoMode();
                TraceLog.log(Constants.TAG, " Rear HVAC Power status is manual mode auto");
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_REAR_HVAC_MANUAL_MODE_AUTO);

            } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
                mViewNotifier.disableBlowerAutoMode();
                updateBlowerSpeed();
                mClimateRearModel.disableRearAirFlowAutoMode();
                TraceLog.log(Constants.TAG, " Rear HVAC Power status is manual mode man");
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_REAR_HVAC_MANUAL_MODE_MAN);
            }  else {
                TraceLog.log("Rear HVAC Power status is neither manual nor auto");
            }

        }

        /**
         * @param tempString Temp status.
         * @brief method to update the view of the Temperature view.
         * @param isValid temperature is valid or not
         */
        @Override
        public void onUpdateLeftTemperatureStatus(String tempString, int isValid) {
            updateLeftTemperatureStatus(tempString, isValid);
        }

        /**
         * @brief method to update the view of the right Temperature view.
         * @param temperature Temp status.
         */
        @Override
        public void onUpdateLeftTemperatureStatus(int temperature) {
            mViewNotifier.showLeftTemperatureView();
            mViewNotifier.updateLeftTemperatureView(temperature);
        }

        /**
         * @param temperatureString Temp status.
         * @brief method to update the view of the right Temperature view.
         * @param isValid temperature is valid or not
         */
        @Override
        public void onUpdateRightTemperatureStatus(String temperatureString, int isValid) {
            updateRightTemperatureStatus(temperatureString, isValid);
        }

        /**
         * @brief method to update the view of the Temperature view.
         * @param temperature Temp status.
         */
        @Override
        public void onUpdateRightTemperatureStatus(int temperature) {
            mViewNotifier.showRightTemperatureView();
            mViewNotifier.updateRightTemperatureView(temperature);
        }

        /**
         * @param state status value.
         * @brief Method to update the sync status.
         */
        @Override
        public void onSyncStateUpdate(int state) {
            TraceLog.entryLog();
            if (state == Constants.FEATURE_NOT_AVAILABLE) {

                mViewNotifier.hideSyncFeatureView();
            } else {
                mViewNotifier.showSyncFeatureView();
                if (state == HvacServiceInterfaceConstants.SyncStatus.ON) {

                    mViewNotifier.updateSyncView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                    TraceLog.log(TAG, "Sync status is ON");
                    mLogUtility.info(Constants.LOG_CLIMATE_SYNC_STATUS_ON);
                } else if (state == HvacServiceInterfaceConstants.SyncStatus.OFF) {

                    mViewNotifier.updateSyncView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    TraceLog.log(TAG, "Sync status is OFF");
                    mLogUtility.debug(Constants.LOG_CLIMATE_SYNC_STATUS_OFF);
                } else if (state == HvacServiceInterfaceConstants.SyncStatus.BLINK) {

                    TraceLog.log(TAG, "Sync status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_SYNC_STATUS_BLINK);
                } else {

                    TraceLog.log(TAG, "Sync status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_SYNC_STATUS_SNA);
                    mViewNotifier.updateSyncView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @param state status value.
         * @brief Method to update the sync status.
         */
        @Override
        public void onLockStateUpdate(int state) {
            TraceLog.entryLog();
            if (state == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideLockFeatureView();
            } else {
                mViewNotifier.showLockFeatureView();
                if (state == HvacServiceInterfaceConstants.LockedStatus.ON) {
                    TraceLog.log(TAG, "Rear Lock status is ON");
                    mLogUtility.info(Constants.LOG_CLIMATE_REAR_LOCKED_STATUS_ON);
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                    if (!mUtil.isPnetArchitecture()) {
                        try {
                            String resourceName = Util.getInstance().getRearAirFlowResource(state);
                            mViewNotifier.updateModePanelView(
                                    mContext.getResources().getColor(
                                            hmi.common.resources.R.color.highlighte_tertiary, null),
                                    Util.getDrawableResource(mContext, resourceName),
                                    mContext.getResources().getDrawable(
                                            hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                        } catch (OutOfRangeException e) {
                            TraceLog.exceptionLog(TAG, e);
                        }
                    }
                } else if (state == HvacServiceInterfaceConstants.LockedStatus.OFF) {
                    TraceLog.log(TAG, "Rear Lock status is OFF");
                    mLogUtility.info(Constants.LOG_CLIMATE_REAR_LOCKED_STATUS_OFF);
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    if (!mUtil.isPnetArchitecture()) {
                        try {
                            String resourceName = Util.getInstance().getRearAirFlowResource(state);
                            mViewNotifier.updateModePanelView(
                                    mContext.getResources().getColor(
                                            hmi.common.resources.R.color.highlighte_tertiary, null),
                                    Util.getDrawableResource(mContext, resourceName),
                                    mContext.getResources().getDrawable(
                                            hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                        } catch (OutOfRangeException e) {
                            TraceLog.exceptionLog(TAG, e);
                        }
                    }
                } else if (state == HvacServiceInterfaceConstants.LockedStatus.BLINK) {

                    TraceLog.log(TAG, "Rear Lock status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_BLINK);
                } else {
                    TraceLog.log(TAG, "Rear Lock status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LOCK_STATUS_SNA);
                    mViewNotifier.updateLockView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @param state status value.
         * @brief Method to update the Auto status.
         */
        @Override
        public void onAutoStateUpdate(int state) {
            TraceLog.entryLog();
            if (state == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideAutoFeatureView();
            } else {
                mViewNotifier.showAutoFeatureView();
                if (state == HvacServiceInterfaceConstants.AutoTempStatus.ON) {
                    TraceLog.log(TAG, "Rear Auto status is ON");
                    mLogUtility.info(Constants.LOG_CLIMATE_AUTO_STATUS_ON);
                    mViewNotifier.updateAutoView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);
                    mViewNotifier.updateBlowerAutoMode();
                    mClimateRearModel.updateRearAirFlowAutoMode();
                } else if (state == HvacServiceInterfaceConstants.AutoTempStatus.OFF) {
                    TraceLog.log(TAG, "Rear Auto status is OFF");
                    mLogUtility.info(Constants.LOG_CLIMATE_AUTO_STATUS_OFF);
                    mViewNotifier.updateAutoView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    mViewNotifier.disableBlowerAutoMode();
                    updateBlowerSpeed();
                    mClimateRearModel.disableRearAirFlowAutoMode();
                } else if (state == HvacServiceInterfaceConstants.AutoTempStatus.BLINK) {
                    TraceLog.log(TAG, "Rear Auto status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_AUTO_STATUS_BLINK);
                } else {

                    TraceLog.log(TAG, "Rear Auto status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_AUTO_STATUS_SNA);
                    mViewNotifier.updateAutoView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @param status status value.
         * @brief Method to update the BlowerSpeed status.
         */
        @Override
        public void onUpdateBlowerSpeed(int status) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, Constants.TAG, "Rear blower speed :" + status);
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_BLOWER_SPEED, status);

            if (status == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideBlowerSpeedFeatureView();
            } else {
                mViewNotifier.showBlowerSpeedFeatureView();
                if (status == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                    mViewNotifier.updateBlowerAutoMode();
                } else {
                    mViewNotifier.updateBlowerSpeedView(status);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @param status status value.
         * @brief Method to update the RearModeView status.
         */
        @Override
        public void onUpdateRearModeViewStatus(int status) {
            if (status == Constants.FEATURE_NOT_AVAILABLE) {
                mViewNotifier.hideAirFlowModeView();
            } else {
                mViewNotifier.showAirFlowModeView();
                if (status == HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD) {
                    onAirFlowBilevelChanged(Constants.STATUS_ON);
                }
            }
        }

        /**
         * @brief Interface to notify change in Airflow status to Face.
         * @param airFlowStatus Changed Airflow status.
         */
        @Override
        public void onAirFlowBilevelChanged(int airFlowStatus) {
            TraceLog.entryLog();
            try {
                if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                    String resourceName = Util.getInstance().getRearAirFlowResource(airFlowStatus);
                    mViewNotifier.updateModePanelView(
                            mContext.getResources().getColor(
                                    hmi.common.resources.R.color.highlighte_tertiary, null),
                            Util.getDrawableResource(mContext, resourceName),
                            mContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                } else {
                    TraceLog.log(Log.INFO, TAG, "onAirFlowBilevelChanged_Pnet" + airFlowStatus);
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PRESENTER,
                            "onAirFlowBilevelChanged_Pnet" + airFlowStatus);

                    if (mUtil.isPnetArchitecture() && mScrConfig.isSevenInch()) {
                        mViewNotifier.updateModePanelFloorView(Util.getColorResource(mContext,
                                ResourceConstants.HIGHLIGHTE_TERTIARY),
                                Util.getAirflowPanelFloorDrawable(mContext),
                                airFlowStatus == Constants.STATUS_ON);
                    } else {
                        mViewNotifier.updateModePanelView(
                                Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                                Util.getAirflowDashboardDrawable(mContext),
                                true);

                        mViewNotifier.updateModeFloorView(
                                Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                                Util.getAirflowFloorDrawable(mContext),
                                true);
                    }
                }
            } catch (OutOfRangeException outOfRangeException) {
                TraceLog.exceptionLog(TAG, outOfRangeException);
            }
            TraceLog.exitLog();
        }

        /**
         * @param airFlowStatus Changed Airflow status.
         * @brief Interface to notify change in Airflow status to Face.
         */
        @Override
        public void onAirFlowPanelChanged(int airFlowStatus) {
            TraceLog.entryLog();
            try {
                if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                    String resourceName = Util.getInstance().getRearAirFlowResource(airFlowStatus);
                    mViewNotifier.updateModePanelView(
                            mContext.getResources().getColor(
                                    hmi.common.resources.R.color.highlighte_tertiary, null),
                            Util.getDrawableResource(mContext, resourceName),
                            mContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                } else {
                    TraceLog.log(Log.INFO, TAG, "onAirFlowPanelChanged_Pnet" + airFlowStatus);
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PRESENTER,
                            "onAirFlowPanelChanged_Pnet" + airFlowStatus);
                    mViewNotifier.updateModePanelView(
                            Util.getColorResource(mContext,
                                    ResourceConstants.HIGHLIGHTE_TERTIARY),
                            Util.getAirflowDashboardDrawable(mContext),
                            airFlowStatus == Constants.STATUS_ON);
                }

            } catch (OutOfRangeException outOfRangeException) {
                TraceLog.exceptionLog(TAG, outOfRangeException);
            }
            TraceLog.exitLog();
        }

        /**
         * @param airFlowStatus Changed Airflow status.
         * @brief Interface to notify change in Airflow status to Face.
         */
        @Override
        public void onAirFlowFloorChanged(int airFlowStatus) {
            TraceLog.entryLog();
            try {
                if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                    String resourceName = Util.getInstance().getRearAirFlowResource(airFlowStatus);
                    mViewNotifier.updateModeFloorView(
                            mContext.getResources().getColor(
                                    hmi.common.resources.R.color.highlighte_tertiary, null),
                            Util.getDrawableResource(mContext, resourceName),
                            mContext.getResources().getDrawable(
                                    hmi.common.resources.R.drawable.graphics_comfort_windshield, null));
                } else {
                    TraceLog.log(Log.INFO, TAG, "onAirFlowFloorChanged_Pnet" + airFlowStatus);
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PRESENTER,
                            "onAirFlowFloorChanged_Pnet" + airFlowStatus);
                    mViewNotifier.updateModeFloorView(
                            Util.getColorResource(mContext, ResourceConstants.HIGHLIGHTE_TERTIARY),
                            Util.getAirflowFloorDrawable(mContext),
                            airFlowStatus == Constants.STATUS_ON);
                }

            } catch (OutOfRangeException outOfRangeException) {
                TraceLog.exceptionLog(TAG, outOfRangeException);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief hide left temp view.
         */
        @Override
        public void hideLeftTemperatureView() {
            mViewNotifier.hideLeftTemperatureView();
        }

        /**
         * @brief hide right temp view.
         */
        @Override
        public void hideRightTemperatureView() {
            TraceLog.entryLog();
            mViewNotifier.hideRightTemperatureView();
            TraceLog.exitLog();
        }

        /**
         * @breif Method to get left & right temp availability.
         */
        @Override
        public void onAvailabilityReceived(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp) {
            mViewNotifier.onInitViewAnimation(leftTemp, rightTemp, rearZoneTemp);
        }

        /**
         * @brief Interface to notify rear blower increment button status.
         * @param status : status value.
         */
        @Override
        public void onRearBlowerIncrementReceived(int status) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify rear blower decrement button status.
         * @param status : status value.
         */
        @Override
        public void onRearBlowerDecrementReceived(int status) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify rear blower status
         * @param status : status value
         */
        @Override
        public void onRearBlowerStatus(int status) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @breif Method to notify air flow status.
         * @param status : status value
         */
        @Override
        public void onAirflowStatus(int status) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
    };

    /**
     * @param iClimateRearFragment View notifier.
     * @param context              Current context.
     * @brief Default constructor for the class.
     */
    public ClimateRearPresenter(IClimateRearFragment iClimateRearFragment,
                                Context context, ITouchUpdater updater) {
        mScrConfig = ScreenConfig.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mUtil = Util.getInstance();
        this.mContext = context;
        this.mViewNotifier = iClimateRearFragment;
        this.mClimateRearModel = new ClimateRearModel();
        this.mClimateRearModel.addModelNotifier(mClimateRearModelNotifier);
        this.mHandler = new HvacPageTouchHandler(updater);
    }

    /**
     * @brief Method to init the observer.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateRearModel.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get all the properties.
     */
    @Override
    public void updateInitialState() {
        mClimateRearModel.getAllInitialProperty();
    }

    /**
     * @brief Method to update the touch event.
     */
    @Override
    public void onTouchEvent(int viewId, boolean action) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, viewId);
        bundle.putBoolean(Constants.TouchHandler.KEY_STATUS, action);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyPropertyChange: Handler NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the sync state.
     */
    @Override
    public void setSyncState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewSyncState(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Lock state.
     */
    @Override
    public void setLockState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewLockStatus(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the off state.
     * @param pressStatus : Current press status.
     */
    @Override
    public void setOffState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setRearOffState(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the sync state.
     */
    @Override
    public void setAutoState(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setNewAutoState(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Temp dec state.
     */
    @Override
    public void setOnLeftTempDecrease(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.onDecreaseLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Temp inc state.
     */
    @Override
    public void setOnLeftTempIncrease(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.onIncreaseLeftTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Temp dec state.
     */
    @Override
    public void setOnRightTempDecrease(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.onDecreaseRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Temp Inc state.
     */
    @Override
    public void setOnRightTempIncrease(int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.onIncreaseRightTemperature(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @param speed       Blower speed.
     * @param pressStatus Button Press status.
     * @breif Method to update the blower speed.
     */
    @Override
    public void onBlowerSpeedSelected(int speed, int pressStatus) {
        TraceLog.entryLog();
        mClimateRearModel.setBlowerSpeed(HvacServiceInterfaceConstants
                .FeatureKind.REAR_BLOWER_SELECT, speed, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * Method to update Left Temperature select status change to service.
     */
    @Override
    public void onLeftTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateRearModel.selectLeftTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * Method to update Right Temperature select status change to service.
     */
    @Override
    public void onRightTemperatureSelect(int progress) {
        TraceLog.entryLog();
        mClimateRearModel.selectRightTemperature(progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un subscribe the observer.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        mClimateRearModel.stopObserver();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to update panel/floor mixed status
     * @param pressStatus : Pressed status.
     */
    @Override
    public void setPanelFloorState(int pressStatus) {
        mClimateRearModel.setPanelFloorState(pressStatus);
    }


    /**
     * @param pressStatus Button Press status.
     * @brief Method to update panel status.
     */
    @Override
    public void setPanelState(int pressStatus) {
        mClimateRearModel.setPanelState(pressStatus);
    }

    /**
     * @param pressStatus Button Press status.
     * @brief Method to update floor status.
     */
    @Override
    public void setFloorState(int pressStatus) {
        mClimateRearModel.setFloorState(pressStatus);
    }

    /**
     * @brief Method to update Right/Left Temperature status change to service.
     */
    @Override
    public void onStatusTemperatureSelect(int viewId, int progress) {
        TraceLog.entryLog();
        try {
            if (viewId == R.id.rear_li_automatic_left) {
                /* Update temp text on slider progress change */
                int isValid = ClimatePropertyPool.getInstance()
                        .getObservable(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_LEFT_TEMP).getData();
                if (mUtil.isPnetArchitecture()) {
                    updateLeftTemperatureStatus(Util.getInstance().getRelatedTemp(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_ZONE_TEMPERATURE, progress), isValid);
                } else {
                    updateLeftTemperatureStatus(Util.getInstance().getRelatedTemp(HvacServiceInterfaceConstants
                            .FeatureKind.REAR_LEFT_TEMP_CTRL, progress), isValid);
                }
                mClimateRearModel.onLeftTempStatusChange(progress);
            } else {
                int isValid = ClimatePropertyPool.getInstance()
                        .getObservable(HvacServiceInterfaceConstants.FeatureKind.VALID_REAR_RIGHT_TEMP).getData();
                updateRightTemperatureStatus(Util.getInstance().getRelatedTemp(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_RIGHT_TEMP_CTRL, progress), isValid);
                mClimateRearModel.onRightTempStatusChange(progress);
            }
        } catch (OutOfRangeException e) {
            mLogUtility.debug(Constants.LOG_FRONT_TEMP_CHANGE_ERROR, e.getMessage());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get availability state.
     */
    private void initAnimation() {
        mClimateRearModel.getAvailabilityForAnim();
    }

    /**
     * @brief Method to update the View when model notify Blower speed status change.
     */
    private void updateBlowerSpeed() {
        TraceLog.entryLog();
        int fanSpeed = mClimateRearModel.getRearBlowerSpeed();
        if (fanSpeed == Constants.FEATURE_NOT_AVAILABLE) {
            mViewNotifier.hideBlowerSpeedFeatureView();
        } else {
            mViewNotifier.showBlowerSpeedFeatureView();
            if (fanSpeed == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
                mViewNotifier.updateBlowerAutoMode();
                TraceLog.log(Constants.TAG, " Blower fan speed is auto");
                mLogUtility.info(Constants.LOG_CLIMATE_BLOWER_FAN_SPEED_AUTO);
            } else {
                mViewNotifier.updateBlowerSpeedView(fanSpeed);
                mViewNotifier.disableBlowerAutoMode();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param tempString Temp status.
     * @brief method to update the view of the Temperature view.
     * @param isValid temperature is valid or not
     */
    public void updateLeftTemperatureStatus(String tempString, int isValid) {
        TraceLog.entryLog();

        TraceLog.log(Log.DEBUG, Constants.TAG, "Rear left temp :" + tempString);
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_LEFT_TEMP, tempString);

        if (tempString.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || tempString.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            tempString = Util.getStringResource(mContext, tempString);
        }
        mViewNotifier.showLeftTemperatureView();
        mViewNotifier.updateLeftTemperatureView(tempString, isValid);
        TraceLog.exitLog();
    }

    /**
     * @param tempString Temp status.
     * @brief method to update the view of the right Temperature view.
     * @param isValid temperature is valid or not
     */
    public void updateRightTemperatureStatus(String tempString, int isValid) {
        TraceLog.entryLog();

        TraceLog.log(Log.DEBUG, Constants.TAG, "Rear right temp :" + tempString);
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_RIGHT_TEMP, tempString);

        if (tempString.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                || tempString.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
            tempString = Util.getStringResource(mContext, tempString);
        }
        mViewNotifier.showRightTemperatureView();
        mViewNotifier.updateRightTemperatureView(tempString, isValid);
        TraceLog.exitLog();
    }


}
