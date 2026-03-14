/**
 * @file        ClimateDriverPresenter.java
 * @brief       ClimateDriverPresenter class provide the interface between view and model
 *              for driver view.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.INITIAL_VISIBILITY_UPDATE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;

import  com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateDriverSeatModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateDriverSeatModelInterface;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateDriverSeatModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateDriverView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 *@breif Class to provide the interface between view and model class for the driver view and model
 *       class for the driver view.
 */
public class ClimateDriverPresenter implements IClimateDriverPresenter {

    /**
     * Instance for the IClimateDriverView.
     */
    private IClimateDriverView mClimateDriverView;

    /**
     * Instance for the IClimateDriverSeatModelInterface.
     */
    private IClimateDriverSeatModelInterface mClimateSeatModelInterface;

    /**
     * Instance for the Context.
     */
    private Context mContext;

    /**
     * Instance for the LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Instance for the climate driver seat model notify.
     */
    private IClimateDriverSeatModelNotify mClimateDriverSeatModelNotify = new IClimateDriverSeatModelNotify() {
        /**
         * @breif Method update HeatedSeat status for the driver view.
         */
        @Override
        public void updateHeatedSeat(int mode) {
            TraceLog.log(Log.WARN, TAG, "Update driver heated seat : " + mode);
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATED_DRIVER_HEATED_SEAT, mode);
            if (mode != Constants.FEATURE_NOT_AVAILABLE) {
                if (mode != INITIAL_VISIBILITY_UPDATE) {
                    // only to update initial visibility status, no need to update seat level
                    mClimateDriverView.updatedHeatedSeat(mode);
                }
                mClimateDriverView.showHeatedSeat();
            } else {
                mClimateDriverView.hideHeatedSeat();
            }
        }

        /**
         * @breif Method update VentedSeat status for the driver view.
         */
        @Override
        public void updateVentedSeat(int mode) {
            TraceLog.log(Log.INFO, Constants.TAG, "Update driver vented seat" + mode);
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATED_VENTED_SEAT, mode);
            if (mode != Constants.FEATURE_NOT_AVAILABLE) {
                if (mode != INITIAL_VISIBILITY_UPDATE) {
                    mClimateDriverView.updatedVentedSeat(mode);
                }
                mClimateDriverView.showVentedSeat();
            } else {
                mClimateDriverView.hideVentedSeat();
            }
        }

        /**
         * @breif Method update heated steering status for the driver view.
         */
        @Override
        public void updateHeatedStaringWheal(int mode) {
            TraceLog.log(Log.INFO, Constants.TAG, "Update steering heated seat" + mode);
            mLogUtility.info(Constants.LOG_UPDATED_STEERING_WHEEL, mode);
            if (mode != Constants.FEATURE_NOT_AVAILABLE) {
                if (mode != INITIAL_VISIBILITY_UPDATE) {
                    mClimateDriverView.updatedHeatedSteering(mode);
                }
                mClimateDriverView.showHeatedSteeringWheel();
            } else {
                mClimateDriverView.hideHeatedSteeringWheel();
            }
        }
        /**
         * @brief Method to update the heated seat working status.
         * @param status Working status.
         */

        @Override
        public void heatedSeatWorkingStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Update steering heated seat" + status);
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATED_HEATED_SEAT, status);
            if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                mClimateDriverView.enableHeatedSeat();
                mClimateSeatModelInterface.requestCurrentHeatedStatus();
            } else {
                mClimateDriverView.disableHeatedSeat();
            }
        }

        /**
         * @brief Method to update the vented seat working status.
         * @param status Working status.
         */
        @Override
        public void ventedSeatWorkingStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Update steering vented seat" + status);
            mLogUtility.info(Constants.LOG_CLIMATE_VENTED_SEAT_STATUS, status);
            if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                mClimateDriverView.enableVentedSeat();
                mClimateSeatModelInterface.requestCurrentVentedStatus();
            } else {
                mClimateDriverView.disableVentedSeat();
            }
        }

        /**
         * @brief Method to update the heated steering working status.
         * @param status Working status.
         */
        @Override
        public void heatedSteeringWheelWorkingStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Update steering  wheel" + status);
            mLogUtility.info(Constants.LOG_CLIMATE_HEATED_STEERING_WHEEL, status);
            if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                mClimateDriverView.enableSteeringWheel();
                mClimateSeatModelInterface.requestCurrentHeatedSteeringStatus();
            } else {
                mClimateDriverView.disableSteeringWheel();
            }
        }


        /**
         * @brief Method to update the heated steering fail status.
         * @param status Working status.
         */
        @Override
        public void heatedSeatFailStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_HEATED_SEAT_FAIL_STATUS, status);
            if (status == Constants.ComfortSeatFailStatus.PRESENT) {
                mClimateDriverView.disableHeatedSeat();
            } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
                mClimateDriverView.enableHeatedSeat();
                mClimateSeatModelInterface.requestCurrentHeatedStatus();
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
            }
        }

        /**
         * @brief Method to update the heated steering fail status.
         * @param status Working status.
         */
        @Override
        public void ventedSeatFailStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Vented seat fail status " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_VENTED_SEAT_FAIL_STATUS, status);
            if (status == Constants.ComfortSeatFailStatus.PRESENT) {
                mClimateDriverView.disableVentedSeat();
            } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
                mClimateDriverView.enableVentedSeat();
                mClimateSeatModelInterface.requestCurrentVentedStatus();
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Vented seat invalid fail status " + status);
            }
        }

        /**
         * @brief Method to update the heated steering fail status.
         * @param status Working status.
         */
        @Override
        public void heatedSteeringWheelFailStatus(int status) {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated wheel fail status " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_HEATED_STEERING_WHEEL_FAIL_STATUS, status);
            if (status == Constants.ComfortSeatFailStatus.PRESENT) {
                mClimateDriverView.disableSteeringWheel();
            } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
                mClimateDriverView.enableSteeringWheel();
                mClimateSeatModelInterface.requestCurrentHeatedSteeringStatus();
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "Heated wheel invalid fail status " + status);
            }
        }
    };

    /**
     * @breif Constructor for the presenter class.
     * @param context Current activity context.
     * @param climateDriverView view interface instance.
     */
    public ClimateDriverPresenter(Context context, IClimateDriverView climateDriverView) {
        mContext = context;
        mClimateDriverView = climateDriverView;
        mClimateSeatModelInterface = new ClimateDriverSeatModel();
        mClimateSeatModelInterface.addPresenterListener(mClimateDriverSeatModelNotify);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to start observer.
     */
    @Override
    public void startObserving() {
        mClimateSeatModelInterface.startObserving();
    }

    /**
     * @brief Method to start observer.
     */
    @Override
    public void stopObserving() {
        mClimateSeatModelInterface.stopObserving();
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public void updateDriverZone() {
        TraceLog.entryLog();
        if (mClimateSeatModelInterface.getDriverSeatZone()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            Drawable mDisableVent = Util.getInstance().getDisableVentedLeftSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorVent = Util.getInstance().getDisableIndicatorVentedSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimateDriverView.updateVentedSeatDrawable(
                    Util.getInstance().getVentedLeftSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance().getVentedIndicatorSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext), mDisableVent, mDisableIndicatorVent);

            Drawable mDisabledHeatedDrawable = Util.getInstance()
                    .getDisableHeatedLeftSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorHeat = Util.getInstance()
                    .getDisableIndicatorHeatSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimateDriverView.updateHeatedSeatDrawable(Util.getInstance()
                            .getHeatedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance().getHeatedIndicatorSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext),
                    mDisabledHeatedDrawable, mDisableIndicatorHeat);
        } else {
            Drawable mDisabledVentedDrawable = Util.getInstance()
                    .getDisableVentedRightSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorVent = Util.getInstance()
                    .getDisableIndicatorVentedSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimateDriverView.updateVentedSeatDrawable(Util.getInstance()
                            .getVentedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance().getVentedIndicatorSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext),
                    mDisabledVentedDrawable, mDisableIndicatorVent);

            Drawable mDisabledHeatedDrawable = Util.getInstance()
                    .getDisableHeatedRightSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorHeat = Util.getInstance().getDisableIndicatorHeatSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimateDriverView.updateHeatedSeatDrawable(Util.getInstance()
                            .getHeatedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance().getHeatedIndicatorSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext),
                    mDisabledHeatedDrawable, mDisableIndicatorHeat);
        }
        Drawable disabledHeatedWheelDrawable = Util.getInstance()
                .getDisableHeatedWheelDrawableOnModelBased(mContext);
        Drawable disabledIndicatorHeatedWheel = Util.getInstance()
                .getDisabledIndicatorHeatWheelDrawable(mContext, Constants.INVALID_DATA_VALUE);
        mClimateDriverView.updateHeatedSteeringDrawable(Util.getInstance()
                        .getHeatedWheelDrawableOnModelBased(mContext),
                Util.getInstance().getHeatedWheelIndicatorDrawable(mContext, Constants.INVALID_DATA_VALUE),
                Util.getInstance().getHeatedOptionSelectionDrawable(mContext),
                Util.getInstance().getUnSelectionDrawable(mContext),
                disabledHeatedWheelDrawable, disabledIndicatorHeatedWheel);

        TraceLog.exitLog();

    }

    /**
     * @breif Method to get current status of all the properties.
     */
    @Override
    public void getCurrentStatus() {
        mClimateSeatModelInterface.updateCurrentStatus();
    }

    /**
     * @breif Method set HeatedSeat status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void onUpdateHeatedSeat(int status, int pressStatus) {
        TraceLog.entryLog();
        mClimateSeatModelInterface.setNewHeatedSeatStatus(status, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method set VentedSeat status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void onUpdateVentedSeat(int status, int pressStatus) {
        TraceLog.entryLog();
        mClimateSeatModelInterface.setNewVentedSeatStatus(status, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method set heated Steering status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    @Override
    public void onUpdateHeatedStaringWheal(int status, int pressStatus) {
        TraceLog.entryLog();
        mClimateSeatModelInterface.setNewHeatedStaringStatus(status, pressStatus);
        TraceLog.exitLog();
    }







}
