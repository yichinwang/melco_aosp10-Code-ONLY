/**
 * @file       ComfortWidgetDetailsPresenter.java
 * @brief      ComfortWidgetDetailsPresenter class manage the communication between the view and model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ComfortWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetDetailsModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IComfortWidgetRightDriverPage;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to handle the communication between the view and model class.
 */
public class ComfortWidgetDetailsPresenter implements IComfortWidgetDetailsPresenter,
        IComfortWidgetDetailsModelNotifier {

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Instance of the IComfortWidgetRightDriverPage.
     */
    private IComfortWidgetRightDriverPage  mViewListener;

    /**
     * Instance for the class IComfortWidgetDetailsModel.
     */
    private IComfortWidgetDetailsModel mComfortDetailsModel;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor.
     * @param pageViewListener Fragment page view listener.
     * @param context Current activity context.
     */
    public ComfortWidgetDetailsPresenter(IComfortWidgetRightDriverPage pageViewListener, Context context) {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mViewListener = pageViewListener;
        mContext = context;
        mComfortDetailsModel = new ComfortWidgetDetailsModel();
        mComfortDetailsModel.addPresenterListener(this);
    }

    /**
     * @breif Method to get the driver seat zone.
     * @return Driver right handed or not.
     */
    @Override
    public boolean isRightHandedDriverSeatZone() {
        return mComfortDetailsModel.getDriverSeatZone()
                == ComfortSeatInterfaceConstants.SeatZone.RIGHT;
    }

    /**
     * @brief Method to load the property image details.
     */
    @Override
    public void updateDriverDetails() {
        TraceLog.entryLog();
        if (mComfortDetailsModel.getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mLogUtility.info(Constants.LOG_CLIMATE_DRIVER_SEAT_LEFT);
            Drawable mDisableVent = Util.getInstance().getDisableVentedLeftSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorVent = Util.getInstance().getDisableIndicatorVentedSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mViewListener.updateDriverVentedSeatDrawable(Util.getInstance()
                            .getVentedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisableVent, mDisableIndicatorVent);
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOnModelBased Vented LEFT called -presenter");
            Drawable mDisabledHeatedDrawable = Util.getInstance()
                    .getDisableHeatedLeftSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorHeat = Util.getInstance()
                    .getDisableIndicatorHeatSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mViewListener.updateDriverHeatedSeatDrawable(Util.getInstance()
                            .getHeatedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisabledHeatedDrawable, mDisableIndicatorHeat);
            TraceLog.log(Log.WARN, TAG, "updateDriverHeatedSeatDrawable Heated LEFT called -presenter");
            /*
             * Passenger drawable details */
            Drawable mPsgDisableVent = Util.getInstance().getDisableVentedRightSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorVentForPassenger = Util.getInstance()
                    .getDisableIndicatorVentedSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mViewListener.updatePassengerVentedSeatDrawable(Util.getInstance()
                            .getVentedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mPsgDisableVent, mDisableIndicatorVentForPassenger);

            Drawable mPsgDisableHeat = Util.getInstance().getDisableHeatedRightSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorHeatForPassenger = Util.getInstance()
                    .getDisableIndicatorHeatSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mViewListener.updatePassengerHeatedSeatDrawable(Util.getInstance()
                            .getHeatedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mPsgDisableHeat, mDisableIndicatorHeatForPassenger);

        } else {

            Drawable mDisabledVentedDrawable = Util.getInstance()
                    .getDisableVentedRightSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorVent = Util.getInstance().getDisableIndicatorVentedSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mViewListener.updateDriverVentedSeatDrawable(Util.getInstance()
                            .getVentedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisabledVentedDrawable, mDisableIndicatorVent);

            Drawable mDisabledHeatedDrawable = Util.getInstance()
                    .getDisableHeatedRightSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            Drawable mDisableIndicatorHeat = Util.getInstance().getDisableIndicatorHeatSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE);
            mViewListener.updateDriverHeatedSeatDrawable(Util.getInstance()
                            .getHeatedRightSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mDisabledHeatedDrawable, mDisableIndicatorHeat);

            /*
             * Passenger drawable details.*/
            Drawable mPsgDisableVent = Util.getInstance().getDisableVentedLeftSeatDrawableOnModelBased(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorVentForPsg = Util.getInstance()
                    .getDisableIndicatorVentedSeatDrawable(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mViewListener.updatePassengerVentedSeatDrawable(Util.getInstance()
                            .getVentedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getVentedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getVentedOptionSelectionDrawable(mContext),
                    Util.getInstance()
                            .getUnSelectionDrawable(mContext), mPsgDisableVent, mDisableIndicatorVentForPsg);

            Drawable mPsgDisableHeat = Util.getInstance()
                    .getDisableHeatedLeftSeatDrawableOnModelBased(mContext,
                            ComfortSeatInterfaceConstants.SeatPosition.PASS);
            Drawable mDisableIndicatorHeatPsg = Util.getInstance().getDisableIndicatorHeatSeatDrawable(mContext,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE);
            mViewListener.updatePassengerHeatedSeatDrawable(Util.getInstance()
                            .getHeatedLeftSeatDrawableOnModelBased(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS),
                    Util.getInstance()
                            .getHeatedIndicatorSeatDrawable(mContext,
                                    ComfortSeatInterfaceConstants.SeatPosition.PASS, Constants.INVALID_DATA_VALUE),
                    Util.getInstance()
                            .getHeatedOptionSelectionDrawable(mContext),
                    Util.getInstance().getUnSelectionDrawable(mContext), mPsgDisableHeat, mDisableIndicatorHeatPsg);
        }

        Drawable disabledWheel = Util.getInstance().getDisableHeatedWheelDrawableOnModelBased(mContext);
        Drawable disabledWheelIndicator = Util.getInstance().getDisabledIndicatorHeatWheelDrawable(mContext,
                Constants.INVALID_DATA_VALUE);
        mViewListener.updateHeatedWhealDrawable(Util.getInstance()
                        .getHeatedWheelDrawableOnModelBased(mContext),
                Util.getInstance().getHeatedWheelIndicatorDrawable(mContext,
                        Constants.INVALID_DATA_VALUE), Util.getInstance()
                        .getWheelOptionSelectionDrawable(mContext),
                Util.getInstance().getUnSelectionDrawable(mContext), disabledWheel, disabledWheelIndicator);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get all the passenger initial property.
     */
    @Override
    public void getAllInitialProperty() {
        mComfortDetailsModel.getAllCurrentStatus();
    }

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setDriverHeatedSeat(int status, int pressStatus) {
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_DRIVER_HEATED_SEAT);
        mComfortDetailsModel.setNewDriverHeatedSeatStatus(status, pressStatus);
    }

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setDriverVentedSeat(int status, int pressStatus) {
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_DRIVER_VENTED_SEAT);
        mComfortDetailsModel.setNewDriverVentedSeatStatus(status, pressStatus);
    }

    /**
     * @brief Method to set the new level of passenger heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setPassengerHeatedSeat(int status, int pressStatus) {
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_PASSENGER_HEATED_SEAT);
        mComfortDetailsModel.setNewPassengerHeatedSeatStatus(status, pressStatus);
    }

    /**
     * @brief Method to set the new level of passenger vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setPassengerVentedSeat(int status, int pressStatus) {
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_PASSENGER_VENTED_SEAT);
        mComfortDetailsModel.setNewPassengerVentedSeatStatus(status, pressStatus);
    }

    /**
     * @brief Method to set the new level of HeatedWheal.
     * @param status new HeatedWheal level.
     * @param pressStatus Button press status.
     */
    @Override
    public void setHeatedWheal(int status, int pressStatus) {
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_HEATED_WHEEL);
        mComfortDetailsModel.setNewHeatedStaringStatus(status, pressStatus);
    }

    /**
     * @brief Method to register the observer.
     */
    @Override
    public void registerObserver() {
        mComfortDetailsModel.startObserving();
    }

    /**
     * @breif Method to unregister observer.
     */
    @Override
    public void unRegisterObserver() {
        mComfortDetailsModel.stopObserving();
        mComfortDetailsModel.addPresenterListener(null);
    }

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     */
    @Override
    public void onUpdateDriverHeatedSeat(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update driver heated seat" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mViewListener.updatedDriverHeatedSeat(status);
        } else {
            mViewListener.hideDriverHeatedSeat();
        }
    }

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     */
    @Override
    public void onUpdateDriverVentedSeat(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update driver vented seat" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mViewListener.updatedDriverVentedSeat(status);
        } else {
            mViewListener.hideDriverVentedSeat();
        }
    }

    /**
     * @brief Method to set the new level of passenger heated seat.
     * @param status new heated level.
     */
    @Override
    public void onUpdatePassengerHeatedSeat(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update passenger heated seat" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mViewListener.updatedPassengerHeatedSeat(status);
        } else {
            mViewListener.hidePassengerHeatedSeat();
        }
    }

    /**
     * @brief Method to set the new level of passenger vented seat.
     * @param status new vented level.
     */
    @Override
    public void onUpdatePassengerVentedSeat(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update passenger vented seat" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mViewListener.updatedPassengerVentedSeat(status);
        } else {
            mViewListener.hidePassengerVentedSeat();
        }
    }

    /**
     * @brief Method to set the new level of HeatedWheal.
     * @param status new HeatedWheal level.
     */
    @Override
    public void onUpdateHeatedWheal(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update wheel" + status);
        if (status != Constants.FEATURE_NOT_AVAILABLE) {
            mViewListener.updatedHeatedWheal(status);
        } else {
            mViewListener.hideHeatedWheal();
        }
    }

    /**
     * @brief Method to hide the heated seat feature.
     */
    @Override
    public void onHeatedSeatWorkingStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update heated seat" + status);
        if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
            mViewListener.enableDriverHeatedSeat();
            mViewListener.enablePassengerHeatedSeat();
            mComfortDetailsModel.requestCurrentDriverHeatedSeatStatus();
            mComfortDetailsModel.requestCurrentPassengerHeatedSeatStatus();
        } else {
            mViewListener.disableDriverHeatedSeat();
            mViewListener.disablePassengerHeatedSeat();
        }
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void onVentedSeatWorkingStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update vented seat" + status);
        if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
            mViewListener.enableDriverVentedSeat();
            mViewListener.enablePassengerVentedSeat();
            mComfortDetailsModel.requestCurrentDriverVentedSeatStatus();
            mComfortDetailsModel.requestCurrentPassengerVentedSeatStatus();
        } else {
            mViewListener.disableDriverVentedSeat();
            mViewListener.disablePassengerVentedSeat();
        }
    }

    /**
     * @brief Method to hide the Heated Wheal feature.
     */
    @Override
    public void onSteeringWorkingStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Update steering heated" + status);
        if (status == Constants.CLIMATE_SEAT_FEATURE_WORKING) {
            mViewListener.enableHeatedWheal();
            mComfortDetailsModel.requestCurrentHeatedSteeringSeatStatus();
        } else {
            mViewListener.disableHeatedWheal();
        }
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void onDriverSeatZoneChange() {
        updateDriverDetails();
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void heatedDrvSeatFailStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
        if (status == Constants.ComfortSeatFailStatus.PRESENT) {
            mViewListener.disableDriverHeatedSeat();
        } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
            mViewListener.enableDriverHeatedSeat();
            mComfortDetailsModel.requestCurrentDriverHeatedSeatStatus();
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
        }
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void heatedPsgSeatFailStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
        if (status == Constants.ComfortSeatFailStatus.PRESENT) {
            mViewListener.disablePassengerHeatedSeat();
        } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
            mViewListener.enablePassengerHeatedSeat();
            mComfortDetailsModel.requestCurrentPassengerHeatedSeatStatus();
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
        }
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void ventedDrvSeatFailStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
        if (status == Constants.ComfortSeatFailStatus.PRESENT) {
            mViewListener.disableDriverVentedSeat();
        } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
            mViewListener.enableDriverVentedSeat();
            mComfortDetailsModel.requestCurrentDriverVentedSeatStatus();
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
        }
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void ventedPsgSeatFailStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
        if (status == Constants.ComfortSeatFailStatus.PRESENT) {
            mViewListener.disablePassengerVentedSeat();
        } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
            mViewListener.enablePassengerVentedSeat();
            mComfortDetailsModel.requestCurrentPassengerVentedSeatStatus();
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
        }
    }

    /**
     * @brief Method will change the driver seat change.
     */
    @Override
    public void heatedSteeringWheelFailStatus(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "Heated seat fail status " + status);
        if (status == Constants.ComfortSeatFailStatus.PRESENT) {
            mViewListener.disableHeatedWheal();
        } else if (status == Constants.ComfortSeatFailStatus.NOT_PRESENT) {
            mViewListener.enableHeatedWheal();
            mComfortDetailsModel.requestCurrentHeatedSteeringSeatStatus();
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Heated seat invalid fail status " + status);
        }
    }

    @Override
    public void showDriverHeatedSeat() {
        if (mViewListener != null) {
            mViewListener.showDriverHeatedSeat();
        }
    }

    @Override
    public void showDriverVentedSeat() {
        if (mViewListener != null) {
            mViewListener.showDriverVentedSeat();
        }
    }

    @Override
    public void showHeatedWheal() {
        if (mViewListener != null) {
            mViewListener.showHeatedWheal();
        }
    }

    @Override
    public void showPassengerHeatedSeat() {
        if (mViewListener != null) {
            mViewListener.showPassengerHeatedSeat();
        }
    }

    @Override
    public void showPassengerVentedSeat() {
        if (mViewListener != null) {
            mViewListener.showPassengerVentedSeat();
        }
    }

    /**
     * @breif Method to get availability of Heated tab.
     */
    @Override
    public boolean isHeatedTabAvailable() {
        return mComfortDetailsModel.isHeatedTabAvailable();
    }

    /**
     * @breif Method to get availability of Vented tab.
     */
    @Override
    public boolean isVentedTabAvailable() {
        return mComfortDetailsModel.isVentedTabAvailable();
    }
}
