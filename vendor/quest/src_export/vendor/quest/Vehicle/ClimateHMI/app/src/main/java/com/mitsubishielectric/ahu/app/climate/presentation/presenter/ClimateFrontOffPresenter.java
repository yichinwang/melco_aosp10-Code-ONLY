/**
 * @file ClimateFrontOffPresenter.java
 * @brief ClimateFrontOffPresenter class act as a interface between climate front off view
 * and climate front off model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontOffModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontOffModelInterface;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontOffModelNotify;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontOffView;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief ClimateFrontOffPresenter class act as a interface between climate
 *        front off view and climate front off model.
 */
public class ClimateFrontOffPresenter implements IClimateFrontOffPresenter {

    /**
     * Instance of Climate front off fragment interface.
     */
    private IClimateFrontOffView mClimateFrontOffView;

    /**
     * Instance of Climate front off model interface.
     */
    private IClimateFrontOffModelInterface mClimateFrontOffModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the handler
     */
    private Handler mHandler;

    /**
     * Instnace of the util.
     */
    private IUtil mUtil;

    /**
     * Instnace of the climate front off model notify.
     */
    private IClimateFrontOffModelNotify mClimateFrontOffModelNotify = new IClimateFrontOffModelNotify() {
        @Override
        public void onMaxDefrostChanged(int maxDefrostStatus) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, Constants.TAG, "Max Defrost :" + maxDefrostStatus);
            mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS, maxDefrostStatus);

            if (maxDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
                mClimateFrontOffView.hideMaxDefrostView();

            } else {
                mClimateFrontOffView.showMaxDefrostView();

                if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                    mClimateFrontOffView.updateMaxDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);

                } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                    mClimateFrontOffView.updateMaxDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);

                } else if (maxDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                    TraceLog.log(TAG, "Max defrost status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_BLINK);

                } else {
                    TraceLog.log(TAG, "Max defrost status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS_SNA);
                    mClimateFrontOffView.updateMaxDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

        @Override
        public void onFrontDefrostChanged(int frontDefrostStatus) {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, Constants.TAG, "Max Defrost :" + frontDefrostStatus);
            mLogUtility.debug(Constants.LOG_CLIMATE_MAX_DEFROST_STATUS, frontDefrostStatus);

            if (frontDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
                mClimateFrontOffView.hideFrontDefrostView();

            } else {
                mClimateFrontOffView.showFrontDefrostView();

                if (frontDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                    mClimateFrontOffView.updateFrontDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);

                } else {
                    mClimateFrontOffView.updateFrontDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

        @Override
        public void onRearDefrostChanged(int rearDefrostStatus) {
            TraceLog.entryLog();
            if (rearDefrostStatus == Constants.FEATURE_NOT_AVAILABLE) {
                mClimateFrontOffView.hideRearDefrostView();

            } else {
                mClimateFrontOffView.showRearDefrostView();
                if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                    mClimateFrontOffView.updateRearDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.HIGHLIGHTE_TERTIARY), true);

                } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                    mClimateFrontOffView.updateRearDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);

                } else if (rearDefrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK) {
                    mClimateFrontOffView.updateRearDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                    TraceLog.log(TAG, "Rear defrost status is BLINK");
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_BLINK);

                } else {
                    TraceLog.log(TAG, "Rear defrost status is SNA");
                    mLogUtility.debug(Constants.LOG_CLIMATE_REAR_DEFROST_STATUS_SNA);
                    mClimateFrontOffView.updateRearDefrostView(Util.getColorResource(mContext,
                            ResourceConstants.COLOR_DEFAULT), false);
                }
            }
            TraceLog.exitLog();
        }

    };

    /**
     * @brief Constructor of ClimateFrontOffPresenter.
     * @param climateFrontOffView object of IClimateFrontOffView.
     */
    public ClimateFrontOffPresenter(Context context,
                                    IClimateFrontOffView climateFrontOffView, ITouchUpdater updater) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mContext = context;
        mUtil = Util.getInstance();
        mClimateFrontOffView = climateFrontOffView;
        mClimateFrontOffModel = new ClimateFrontOffModel();
        mClimateFrontOffModel.addPresenterListener(mClimateFrontOffModelNotify);
        mHandler = new HvacPageTouchHandler(updater);
        TraceLog.exitLog();
    }

    /**
     * @brief Collecting all the initial property.
     */
    @Override
    public void getAllProperty() {
        mClimateFrontOffModel.updateInitialState();
    }

    /**
     * @brief Method to load component values in Climate Front Off Fragment.
     */
    @Override
    public void start() {
        TraceLog.entryLog();
        mClimateFrontOffModel.startObserving();
        TraceLog.exitLog();
    }

    /**+
     * @brief Method to update Max Defrost status to the Service.
     * @param pressStatus : max defrost pressed status.
     */
    @Override
    public void onMaxDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontOffModel.toggleMaxDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**+
     * @brief Method to update front Defrost status to the Service.
     * @param pressStatus : front defrost pressed status.
     */
    @Override
    public void onFrontDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontOffModel.toggleFrontDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Rear Defrost status to the Service.
     * @param pressStatus : rear defrost pressed status.
     */
    @Override
    public void onRearDefrostViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontOffModel.toggleRearDefrost(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the action of the touch event.
     * @param id Current view id.
     * @param action Current user action the view.
     */
    @Override
    public void onViewTouchEvent(int id, boolean action) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, id);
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
     * @brief Method to update Climate power status to the Service.
     * @param pressStatus : power pressed status.
     */
    @Override
    public void onClimateStatusViewChanged(int pressStatus) {
        TraceLog.entryLog();
        mClimateFrontOffModel.toggleClimatePowerStatus(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif collecting the remaining the wl details.
     */
    @Override
    public void collectWlDetails() {
        ArrayList<ClimateProperty> features = mClimateFrontOffModel.getWlPropertyDetails();
        for (ClimateProperty property : features) {
            switch (property.getPropertyType()) {
                case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                    mClimateFrontOffView.updateWlSyncFeature(property.getAvailability(),
                            property.getData());
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                    mClimateFrontOffView.updateWlBlowerFeature(property.getAvailability(),
                            property.getData());
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                    mClimateFrontOffView.updateWlAutoFeature(property.getAvailability(),
                            property.getData());
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                    mClimateFrontOffView.updateWlRecirculationFeature(property.getAvailability(),
                            property.getData());
                    try {
                        mClimateFrontOffView.updateRecirculationDrawable(property.getAvailability(),
                                mUtil.getDisableRecirculationImage(mContext));
                    } catch (ImageNotFoundError e) {
                        mLogUtility.debug(Constants.LOG_CLIMATE_RECIRCULATION_STATUS_SNA, e.getMessage());
                        TraceLog.log(TAG, e.getMessage());
                    }
                    break;

                default:
                    TraceLog.log(Log.DEBUG, Constants.TAG, "Feature not available");
                    break;
            }
        }
    }

    /**
     * @brief Method to update Max Defrost status to the View.
     */
    @Override
    public boolean getLeftTempAvailability() {
        return mClimateFrontOffModel.getLeftTempAvailability();
    }

    /**
     * @brief Method to update Max Defrost status to the View.
     */
    @Override
    public boolean getRightTempAvailability() {
        return mClimateFrontOffModel.getRightTempAvailability();
    }

    /**
     * Method to update the stop of the fragment.
     */
    @Override
    public void stop() {
        mClimateFrontOffModel.stopObserving();
        mLogUtility.debug(Constants.LOG_CLIMATE_OFF_UNREGISTER);
    }
}