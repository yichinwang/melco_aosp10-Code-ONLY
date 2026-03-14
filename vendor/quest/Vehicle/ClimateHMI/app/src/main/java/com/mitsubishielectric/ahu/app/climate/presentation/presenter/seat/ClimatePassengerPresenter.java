/**
 * @file        ClimatePassengerPresenter.java
 * @brief       ClimatePassengerPresenter class to provide the interface between the passenger view
 *              and the model class for the passenger controller view.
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
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimatePassengerSeatModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimatePassengerModelNotify;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimatePassengerSeatModelInterface;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimatePassengerView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Presenter class for the passenger view, Provide the interface between model and view.
 */
public class ClimatePassengerPresenter implements  IClimatePassengerPresenter {

    /**
     * Instance of the IClimatePassengerView.
     */
    private IClimatePassengerView mClimatePassengerView;

    /**
     * Instance of the IClimatePassengerSeatModelInterface.
     */
    private IClimatePassengerSeatModelInterface mIClmPassengerSeatModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the climate passenger model notify.
     */
    private IClimatePassengerModelNotify mClimatePassengerModelNotify = new IClimatePassengerModelNotify() {
        /**
         * @breif Method to update the new level of vented seat.
         * @param mode new vented level.
         */
        @Override
        public void updateHeatedSeat(int mode) {
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_UPDATED_HEATED_SEAT, mode);
            if (mode != Constants.FEATURE_NOT_AVAILABLE) {

                /* Constant INITIAL_VISIBILITY_UPDATE is only to update initial visibility status to VISIBLE,
                no need to update seat level for disabled conditions */
                if (mode != INITIAL_VISIBILITY_UPDATE) {
                    mClimatePassengerView.updatedHeatedSeat(mode);
                }
                mClimatePassengerView.showHeatedSeat();
            } else {
                mClimatePassengerView.hideHeatedSeat();
            }
        }
        /**
         * @breif Method to update the new level of vented seat.
         * @param mode new vented level.
         */

        @Override
        public void updateVentedSeat(int mode) {
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_UPDATED_VENTED_SEAT, mode);
            if (mode != Constants.FEATURE_NOT_AVAILABLE) {

                /* Constant INITIAL_VISIBILITY_UPDATE is only to update initial visibility status to VISIBLE,
                no need to update seat level for disabled conditions */
                if (mode != INITIAL_VISIBILITY_UPDATE) {
                    mClimatePassengerView.updatedVentedSeat(mode);
                }
                mClimatePassengerView.showVentedSeat();
            } else {
                mClimatePassengerView.hideVentedSeat();
            }
        }

        /**
         * @brief Method to update the heated seat working status.
         * @param status Working status.
         */
        @Override
        public void heatedSeatWorkingStatus(int status) {
            TraceLog.log(Log.INFO, TAG, "Update heated seat" + status);
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_HEATED_SEAT_STATUS,
                    status);
            if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                mClimatePassengerView.enableHeatedSeat();
                mIClmPassengerSeatModel.requestCurrentHeatedStatus();
            } else {
                mClimatePassengerView.disableHeatedSeat();
            }
        }
        /**
         * @brief Method to update the vented seat working status.
         * @param status Working status.
         */

        @Override
        public void ventedSeatWorkingStatus(int status) {
            TraceLog.log(Log.INFO, TAG, "Update vented seat" + status);
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_VENTED_SEAT_STATUS,
                    status);
            if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
                mClimatePassengerView.enableVentedSeat();
                mIClmPassengerSeatModel.requestCurrentVentedStatus();
            } else {
                mClimatePassengerView.disableVentedSeat();
            }
        }

        /**
         * @brief Method to update the vented seat fail status.
         * @param status Working status.
         */
        @Override
        public void heatedSeatFailStatus(int status) {
            TraceLog.log(Log.INFO, TAG, "Heated seat fail status " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_HEATED_SEAT_FAIL,
                    status);
            if (status == Constants.ComfortSeatFailStatus.PRESENT) {
                mClimatePassengerView.disableHeatedSeat();
            } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
                mClimatePassengerView.enableHeatedSeat();
                mIClmPassengerSeatModel.requestCurrentHeatedStatus();
            } else {
                TraceLog.log(Log.INFO, TAG, "Heated seat invalid fail status " + status);
            }
        }



        /**
         * @brief Method to update the vented seat fail status.
         * @param status Working status.
         */
        @Override
        public void ventedSeatFailStatus(int status) {
            TraceLog.log(Log.INFO, TAG, "Vented seat fail status " + status);
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_VENTED_SEAT_FAIL,
                    status);
            if (status == Constants.ComfortSeatFailStatus.PRESENT) {
                mClimatePassengerView.disableVentedSeat();
            } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
                mClimatePassengerView.enableVentedSeat();
                mIClmPassengerSeatModel.requestCurrentVentedStatus();
            } else {
                TraceLog.log(Log.INFO, TAG, "Vented seat invalid fail status " + status);
            }
        }
    };

    /**
     * @breif Constrictor for the presenter class.
     * @param context Activity context.
     * @param climatePassengerView View interface of the passenger fragment.
     */
    public ClimatePassengerPresenter(Context context, IClimatePassengerView climatePassengerView) {
        mContext = context;
        mClimatePassengerView = climatePassengerView;
        mIClmPassengerSeatModel = new ClimatePassengerSeatModel();
        mIClmPassengerSeatModel.addPresenterListener(mClimatePassengerModelNotify);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to start observer.
     */
    @Override
    public void startObserving() {
        mIClmPassengerSeatModel.startObserving();
    }

    /**
     * @brief Method to start observer.
     */
    @Override
    public void stopObserving() {
        mIClmPassengerSeatModel.stopObserving();
    }

    /**
     * @breif Method load the passenger seat view according to the seat zone.
     */
    @Override
    public void updatePassengerZone() {
        TraceLog.entryLog();
        if (mIClmPassengerSeatModel.getPassengerSeatZone()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mLogUtility.info(Constants.LOG_CLIMATE_PASSENGER_SEAT_ZONE_LEFT);
            Drawable mDisableVent = Util.getInstance().getDisableVentedLeftSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorVent = Util.getInstance().getDisableIndicatorVentedSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mClimatePassengerView.updateVentedSeatDrawable(Util.getInstance()
                            .getVentedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext), mDisableVent, mDisableIndicatorVent);

            Drawable mDisabledHeatedLeft = Util.getInstance().getDisableHeatedLeftSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorHeat = Util.getInstance().getDisableIndicatorHeatSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimatePassengerView.updateHeatedSeatDrawable(Util.getInstance()
                            .getHeatedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisabledHeatedLeft, mDisableIndicatorHeat);
        } else {
            Drawable mDisableVentedRight = Util.getInstance()
                    .getDisableVentedRightSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorVent = Util.getInstance().getDisableIndicatorVentedSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mClimatePassengerView.updateVentedSeatDrawable(Util.getInstance()
                            .getVentedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisableVentedRight, mDisableIndicatorVent);

            Drawable mDisableHeatedRight = Util.getInstance()
                    .getDisableHeatedRightSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorHeat = Util.getInstance().getDisableIndicatorHeatSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mClimatePassengerView.updateHeatedSeatDrawable(Util.getInstance()
                            .getHeatedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance().getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisableHeatedRight, mDisableIndicatorHeat);
        }
    }

    /**
     * @brief Method to get all the passenger initial property.
     */
    @Override
    public void getAllInitialProperty() {
        mIClmPassengerSeatModel.updateInitialState();
    }

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setHeatedSeat(int status, int pressStatus) {
        mIClmPassengerSeatModel.setNewHeatedSeatStatus(status, pressStatus);
    }

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setVentedSeat(int status, int pressStatus) {
        mIClmPassengerSeatModel.setNewVentedSeatStatus(status, pressStatus);
    }
}
