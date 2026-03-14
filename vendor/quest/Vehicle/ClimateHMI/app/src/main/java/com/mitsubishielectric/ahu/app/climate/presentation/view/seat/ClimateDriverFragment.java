/**
 * @file        ClimateDriverFragment.java
 * @brief       ClimateDriverFragment loads driver fragment for seat arrangement on left hand
 *              drive and right hand drive.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomMultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.MultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateDriverPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateDriverPresenter;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateDriverFragment class load the driver view and handel functionality
 *        related to drive view.
 */
public class ClimateDriverFragment extends Fragment implements IClimateDriverView, IBasePager,
        ITouchToneListener {

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Instance for the Climate driver presenter.
     */
    private IClimateDriverPresenter mClimateDriverPresenter;

    /**
     * Instance for the Vented seat.
     */
    private CustomMultiStateButton mVentedSeat;

    /**
     * Instance for the Heated seat.
     */
    private CustomMultiStateButton mHeatedSeat;

    /**
     * Instance for the Wheal seat.
     */
    private CustomMultiStateButton mSteering;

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
    public ClimateDriverFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief  Use this factory method to create a new instance of
     *         this fragment using the provided parameters.
     * @return A new instance of fragment ClimateDriverFragment.
     */
    public static ClimateDriverFragment newInstance() {
        return  new ClimateDriverFragment();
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
     * @breif Method will get called on fragment view attachment.
     * @param inflater Activity inflater for the view inflate.
     * @param container Activity container where fragment will launched.
     * @param savedInstanceState Activity bundle instance.
     * @return View instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getDriverFragmentViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @breif Method will get called on fragment view attached.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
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

        mToneListener = null;
        if (!ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mParentFragment = getParentFragment();
            mToneListener = (ITouchToneListener) mParentFragment;
        } else {
            mToneListener = (ITouchToneListener) this;
        }


        mVentedSeat = view.findViewById(R.id.vent_seat);
        mHeatedSeat = view.findViewById(R.id.heat_seat);
        mSteering = view.findViewById(R.id.wheal_seat);
        hideSeatViews();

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
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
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
        mVentedSeat.setOnTouchToneListener(mToneListener);

        mHeatedSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedSeat.setAction(MultiStateButton.Action.TOUCH);
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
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
        mHeatedSeat.setOnTouchToneListener(mToneListener);

        mSteering.setType(MultiStateButton.Type.STEERING);
        mSteering.setAction(MultiStateButton.Action.TOUCH);
        if (mScrConfig.isSevenInch()) {
            mSteering.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.HEATED_STEERING_WHEEL));
        } else if (mScrConfig.isEightPointFour()) {
            // CACDF-133916 - Components inside HMI Screen should be confirmed by Zeplin provided by FCA.
            // So need to show text
            mSteering.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.WHEEL));
        } else if (mScrConfig.isTenPointOne()) {
            // CACDF-133916 - Components inside HMI Screen should be confirmed by Zeplin provided by FCA.
            // So need to show text
            mSteering.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.WHEEL));
        } else {
            TraceLog.log(TAG, "Invalid case:");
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
        mSteering.setOnTouchToneListener(mToneListener);

        TraceLog.exitLog();
    }

    /**
     * @breif Method to hide the seat views initially.
     */
    private void hideSeatViews() {
        mHeatedSeat.setVisibility(View.GONE);
        mVentedSeat.setVisibility(View.GONE);
        mSteering.setVisibility(View.GONE);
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
        TraceLog.log(TAG, "ClimateDriverFragment updateHeatedSeatDrawable :" + isAdded());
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
            mSteering.setImageList(drawables, indicatorDrawables, selected, unSelected, disabled, indicatorDisabled);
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
            TraceLog.log(Log.INFO, Constants.TAG, "ClimateDriverFragment updatedHeatedSeat : " + mode);
            mHeatedSeat.setSeatMode(mode);
            mLogUtility.debug(Constants.LOG_CLIMATE_DRIVER_SEAT_HEATED_MODE, mode);
        } catch (ImageNotFoundError e) {
            mLogUtility.debug(Constants.LOG_DRIVER_COMFORT_SEAT_HEATED_ERROR, e.getMessage());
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
            mLogUtility.debug(Constants.LOG_DRIVER_COMFORT_SEAT_VENTED_ERROR, e.getMessage());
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
            mLogUtility.debug(Constants.LOG_DRIVER_COMFORT_HEATED_WHEEL_ERROR,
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

    /**
     * @brief Method gets called on page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "Driver page selected");
    }

    /**
     * @brief Method gets called on page de-selected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "Driver page unSelected");
    }

    /**
     * @breif Method gets onTouch of the views.
     */
    @Override
    public boolean onTouched(View view) {
        Log.d("OnTouchImp", "Front View Id " + view.toString());
        return Util.getInstance().playSoundEffect(getContext(), view);
    }
}
