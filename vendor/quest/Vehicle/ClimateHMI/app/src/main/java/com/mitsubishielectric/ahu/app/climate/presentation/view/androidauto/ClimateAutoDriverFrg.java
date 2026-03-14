/**
 * @file        ClimateAutoDriverFrg.java
 * @brief       ClimateAutoDriverFrg loads driver fragment for seat arrangement on left hand
 *              drive and right hand drive.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.MultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateDriverPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateDriverPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateDriverView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the driver seat feature.
 */
public class ClimateAutoDriverFrg extends MeaaFragment implements IClimateDriverView {

    /**
     * Instance for the Climate driver presenter.
     */
    private IClimateDriverPresenter mClimateDriverPresenter;

    /**
     * Instance for the Vented seat.
     */
    private MultiStateButton mVentedSeat;

    /**
     * Instance for the Heated seat.
     */
    private MultiStateButton mHeatedSeat;

    /**
     * Instance for the Wheal seat.
     */
    private MultiStateButton mSteering;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the LogUtil.
     */
    private ScreenConfig mScrConfig;

    /**
     * Initial state
     */
    private boolean mIsInitialized;

    /**
     * Default constructor.
     */
    public ClimateAutoDriverFrg() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @breif Method will get called on onCreate of the fragment.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!mIsInitialized) {
            mIsInitialized = true;
            mClimateDriverPresenter = new ClimateDriverPresenter(getContext(), this);
        }
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views fragment
     * @param container : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        return inflater.inflate(R.layout.fragment_climate_driver, container, false);
    }

    /**
     * @breif Method will get called on fragment view attached.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
        mClimateDriverPresenter.startObserving();
        mClimateDriverPresenter.updateDriverZone();
        mClimateDriverPresenter.getCurrentStatus();

    }

    /**
     * @breif Method to init view interface.
     * @param view current view instance.
     */
    @Override
    public void init(View view) {
        TraceLog.entryLog();

        mVentedSeat = view.findViewById(R.id.vent_seat);
        mHeatedSeat = view.findViewById(R.id.heat_seat);
        mSteering = view.findViewById(R.id.wheal_seat);

        if ((ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData())
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mVentedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mSteering.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
        } else {
            mVentedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mSteering.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
        }

        mVentedSeat.setType(MultiStateButton.Type.SEAT);
        mVentedSeat.setAction(MultiStateButton.Action.TOUCH);
        if (Util.getInstance().getTempDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (mScrConfig.isEightPointFour()
                    || mScrConfig.isTenPointTwoFive() || mScrConfig.isTenPointOne()) {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_SEAT));
            } else if (mScrConfig.isSevenInch()) {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_DRIVER_SEAT));
            } else {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_DRIVER_SEAT));
            }
        } else {
            if (mScrConfig.isEightPointFour()
                    || mScrConfig.isTenPointTwoFive() || mScrConfig.isTenPointOne()) {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_SEAT));
            } else if (mScrConfig.isSevenInch()) {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_PASSENGER_SEAT));
            } else {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_PASSENGER_SEAT));
            }
        }
        mVentedSeat.addClickListener(new MultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {
                mClimateDriverPresenter.onUpdateVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
            }

            @Override
            public void onTouchUp(View view, int mode) {
                mClimateDriverPresenter.onUpdateVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
            }

            @Override
            public void onClick(View view, int mode) {

            }
        });

        mHeatedSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedSeat.setAction(MultiStateButton.Action.TOUCH);
        if (Util.getInstance().getTempDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (mScrConfig.isEightPointFour()
                    || mScrConfig.isTenPointTwoFive() || mScrConfig.isTenPointOne()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_SEAT));
            } else if (mScrConfig.isSevenInch()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_DRIVER_SEAT));
            } else {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_SEAT));
            }
        } else {
            if (mScrConfig.isEightPointFour()
                    || mScrConfig.isTenPointTwoFive() || mScrConfig.isTenPointOne()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_SEAT));
            } else if (mScrConfig.isSevenInch()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_PASSENGER_SEAT));
            } else {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_SEAT));
            }
        }
        mHeatedSeat.addClickListener(new MultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {
                mClimateDriverPresenter.onUpdateHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
            }

            @Override
            public void onTouchUp(View view, int mode) {
                mClimateDriverPresenter.onUpdateHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
            }

            @Override
            public void onClick(View view, int mode) {

            }
        });

        mSteering.setType(MultiStateButton.Type.STEERING);
        mSteering.setAction(MultiStateButton.Action.TOUCH);
        if (mScrConfig.isSevenInch()) {
            mSteering.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.HEATED_STEERING_WHEEL));
        }
        mSteering.addClickListener(new MultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {
                mClimateDriverPresenter.onUpdateHeatedStaringWheal(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
            }

            @Override
            public void onTouchUp(View view, int mode) {
                mClimateDriverPresenter.onUpdateHeatedStaringWheal(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
            }

            @Override
            public void onClick(View view, int mode) {

            }
        });


        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the drawable for VentedSeat According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option
     */
    @Override
    public void updateVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                         Drawable selected, Drawable unSelected,
                                         Drawable disabled, Drawable indicatorDisabled) {
        if (isAdded()) {
            mVentedSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disabled, indicatorDisabled);
        }
    }

    /**
     * @breif Method to update the drawable for heated seat According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option
     */
    @Override
    public void updateHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                         Drawable selected, Drawable unSelected,
                                         Drawable disabled, Drawable indicatorDisabled) {
        if (isAdded()) {
            mHeatedSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disabled, indicatorDisabled);
        }

    }

    /**
     * @breif Method to update the drawable for heated Steering According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option
     */
    @Override
    public void updateHeatedSteeringDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                             Drawable selected, Drawable unSelected,
                                             Drawable disabled, Drawable indicatorDisabled) {
        if (isAdded()) {
            mSteering.setImageList(drawables, null, selected, unSelected, disabled, null);
        }
    }

    /**
     * @breif Method to update the heated seat status.
     * @param mode heated seat mode.
     */
    @Override
    public void updatedHeatedSeat(int mode) {
        TraceLog.entryLog();
        try {
            mHeatedSeat.setSeatMode(mode);
            mLogUtility.info(Constants.LOG_CLIMATE_DRIVER_SEAT_HEATED_MODE, mode);
        } catch (ImageNotFoundError e) {
            mLogUtility.info(Constants.LOG_DRIVER_COMFORT_SEAT_HEATED_ERROR, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Vented seat status.
     * @param mode Vented seat mode.
     */
    @Override
    public void updatedVentedSeat(int mode) {
        TraceLog.entryLog();
        try {
            mVentedSeat.setSeatMode(mode);
            mLogUtility.debug(Constants.LOG_CLIMATE_DRIVER_SEAT_VENTED_MODE, mode);
        } catch (ImageNotFoundError e) {
            mLogUtility.info(Constants.LOG_DRIVER_COMFORT_SEAT_VENTED_ERROR, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Steering status.
     * @param mode heated Steering mode.
     */
    @Override
    public void updatedHeatedSteering(int mode) {
        TraceLog.entryLog();
        try {
            mSteering.setSeatMode(mode);
            mLogUtility.debug(Constants.LOG_CLIMATE_STEERING_MODE, mode);
        } catch (ImageNotFoundError e) {
            mLogUtility.info(Constants.LOG_DRIVER_COMFORT_HEATED_WHEEL_ERROR,
                    e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method will gets called on fragment destroy.
     */
    @Override
    public void onDestroyView() {
        mClimateDriverPresenter.stopObserving();
        super.onDestroyView();
    }

    /**
     * @brief Method to disable the heated seat feature
     *        if the working status will changed to not working.
     */
    @Override
    public void disableHeatedSeat() {
        mHeatedSeat.disableView();
    }

    /**
     * @brief Method to enable the heated seat feature
     *        if the working status will changed to not working.
     */
    @Override
    public void enableHeatedSeat() {
        mHeatedSeat.enableView();
    }

    /**
     * @brief Method to disable the vented seat feature
     *        if the working status will changed to not working.
     */
    @Override
    public void disableVentedSeat() {
        mVentedSeat.disableView();
    }

    /**
     * @brief Method to enable the vented seat feature
     *        if the working status will changed to not working.
     */
    @Override
    public void enableVentedSeat() {
        mVentedSeat.enableView();
    }

    /**
     * @brief Method to disable the heated steering wheel feature
     *        if the working status will changed to not working.
     */
    @Override
    public void disableSteeringWheel() {
        mSteering.disableView();
    }

    /**
     * @brief Method to enable the heated steering wheel feature
     *        if the working status will changed to not working.
     */
    @Override
    public void enableSteeringWheel() {
        mSteering.enableView();
    }

    /**
     * @brief Method to hide the heated seat feature if that feature is not
     *        available.
     */
    @Override
    public void hideHeatedSeat() {
        mHeatedSeat.setVisibility(View.GONE);
    }

    /**
     * @brief Method to hide the vented seat feature if that feature is not
     *        available.
     */
    @Override
    public void hideVentedSeat() {
        mVentedSeat.setVisibility(View.GONE);
    }

    /**
     * @brief Method to hide the heated steering wheel feature if that feature is not
     *        available.
     */
    @Override
    public void hideHeatedSteeringWheel() {
        mSteering.setVisibility(View.GONE);
    }

    /**
     * @brief Method to hide the heated seat feature if that feature is not
     *        available.
     */
    @Override
    public void showHeatedSeat() {
        mHeatedSeat.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the heated seat feature if that feature is not
     *        available.
     */
    @Override
    public void showVentedSeat() {
        mVentedSeat.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the heated seat feature if that feature is not
     *        available.
     */
    @Override
    public void showHeatedSteeringWheel() {
        mSteering.setVisibility(View.VISIBLE);
    }
}