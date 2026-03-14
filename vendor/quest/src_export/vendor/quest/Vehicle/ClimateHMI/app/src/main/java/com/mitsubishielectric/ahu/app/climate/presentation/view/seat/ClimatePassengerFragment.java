/**
 * @file        ClimatePassengerFragment.java
 * @brief       ClimatePassengerFragment loads passenger fragment for seat arrangement on left hand
 *              drive and right hand drive.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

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
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimatePassengerPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimatePassengerPresenter;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ClimatePassengerFragment class to provide the view for the passenger seat controller view.
 */
public class ClimatePassengerFragment extends Fragment implements IClimatePassengerView, IBasePager,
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
     * Instance for the ClimatePassengerPresenter.
     */
    private IClimatePassengerPresenter mClimatePassengerPresenter;

    /**
     * Instance for the Vented seat.
     */
    private CustomMultiStateButton mVentedSeat;

    /**
     * Instance for the Heated seat.
     */
    private CustomMultiStateButton mHeatedSeat;

    /**
     * Instance for the View.
     */
    private View mSpaceView;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the handler
     */
    private ScreenConfig mScrConfig;

    /**
     * Initial state
     */
    private boolean mIsInitialized;

    /**
     * @breif Default constrictor.
     */
    public ClimatePassengerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @breif Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment ClimatePassengerFragment.
     */
    public static ClimatePassengerFragment newInstance() {
        return new ClimatePassengerFragment();
    }

    /**
     * @bref Method gets called on create of fragment.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!mIsInitialized) {
            mIsInitialized = true;
            mClimatePassengerPresenter = new ClimatePassengerPresenter(getContext(),
                    this);
        }
    }

    /**
     * @bref Method gets called on fragment view attach.
     * @param inflater View inflater to load a view from layout.
     * @param container View group where view will load.
     * @param savedInstanceState Activity bundle instance.
     * @return View instance.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getPassengerFragmentViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @bref Method gets called on fragment view attached.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
        mClimatePassengerPresenter.startObserving();
        mClimatePassengerPresenter.updatePassengerZone();
        mClimatePassengerPresenter.getAllInitialProperty();
    }

    /**
     * @breif Method to load int the view for the fragment child view.
     * @param view Current view reference.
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

        mVentedSeat = view.findViewById(R.id.vent_passenger_seat);
        mHeatedSeat = view.findViewById(R.id.heat_passenger_seat);
        hideSeatViews();
        if (!mScrConfig.isEightPointFour() || !mScrConfig.isTenPointOne()) {
            if (view.findViewById(R.id.passenger_space_view) != null) {
                mSpaceView = view.findViewById(R.id.passenger_space_view);
            }
        }
        if ((ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData())
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mVentedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
        } else {
            mVentedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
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
                        ResourceConstants.VENTED_PASSENGER_SEAT));
            } else {
                mVentedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.VENTED_PASSENGER_SEAT));
            }
        } else {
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
        }

        mVentedSeat.addClickListener(new MultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {
                mClimatePassengerPresenter.setVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
            }

            @Override
            public void onTouchUp(View view, int mode) {
                mClimatePassengerPresenter.setVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
            }

            @Override
            public void onClick(View view, int mode) {

            }
        });
        mVentedSeat.setOnTouchToneListener(mToneListener);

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
                        ResourceConstants.HEATED_PASSENGER_SEAT));
            } else {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_PASSENGER_SEAT));
            }
        } else {
            if (mScrConfig.isEightPointFour()
                    || mScrConfig.isTenPointTwoFive() || mScrConfig.isTenPointOne()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_SEAT));
            } else if (mScrConfig.isSevenInch()) {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_DRIVER_SEAT));
            } else {
                mHeatedSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.HEATED_PASSENGER_SEAT));
            }
        }
        mHeatedSeat.addClickListener(new MultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {
                mClimatePassengerPresenter.setHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
            }

            @Override
            public void onTouchUp(View view, int mode) {
                mClimatePassengerPresenter.setHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
            }

            @Override
            public void onClick(View view, int mode) {

            }
        });
        mHeatedSeat.setOnTouchToneListener(mToneListener);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option
     */
    @Override
    public void updateVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                         Drawable unSelected, Drawable disabled, Drawable disabledIndicator) {
        mVentedSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disabled, disabledIndicator);
    }

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option
     */
    @Override
    public void updateHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                         Drawable unSelected, Drawable disabled, Drawable disabledIndicator) {
        mHeatedSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disabled, disabledIndicator);
    }

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    @Override
    public void updatedHeatedSeat(int state) {
        try {
            mHeatedSeat.setSeatMode(state);
            mLogUtility.debug(Constants.LOG_CLIMATE_PSG_SEAT_HEATED_MODE, state);
        } catch (ImageNotFoundError e) {
            mLogUtility.debug(Constants.LOG_PSG_COMFORT_SEAT_HEATED_ERROR, e.getMessage());
        }
    }

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    @Override
    public void updatedVentedSeat(int state) {
        try {
            mVentedSeat.setSeatMode(state);
            mLogUtility.debug(Constants.LOG_CLIMATE_PSG_SEAT_VENTED_MODE, state);
        } catch (ImageNotFoundError e) {
            mLogUtility.debug(Constants.LOG_PSG_COMFORT_SEAT_VENTED_ERROR, e.getMessage());
        }
    }

    /**
     * @breif Method will gets called on fragment destroy.
     */
    @Override
    public void onDestroyView() {
        mClimatePassengerPresenter.stopObserving();
        super.onDestroyView();
    }

    /**
     * @brief Method to disable heated seat.
     */
    @Override
    public void disableHeatedSeat() {
        mHeatedSeat.disableView();
    }

    /**
     * @brief Method to enable heated seat.
     */
    @Override
    public void enableHeatedSeat() {
        mHeatedSeat.enableView();
    }

    /**
     * @brief Method to disable the vented seat.
     */
    @Override
    public void disableVentedSeat() {
        mVentedSeat.disableView();
    }

    /**
     * @brief Method to enable vented seat.
     */
    @Override
    public void enableVentedSeat() {
        mVentedSeat.enableView();
    }

    /**
     * @brief Method to hide the heated seat feature.
     */
    @Override
    public void hideHeatedSeat() {
        mHeatedSeat.setVisibility(View.GONE);
        if (!mScrConfig.isEightPointFour() || !mScrConfig.isTenPointOne()) {
            if (mSpaceView != null) {
                mSpaceView.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void hideVentedSeat() {
        mVentedSeat.setVisibility(View.GONE);
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void showHeatedSeat() {
        mHeatedSeat.setVisibility(View.VISIBLE);
        if (!mScrConfig.isEightPointFour() || !mScrConfig.isTenPointOne()) {
            if (mSpaceView != null) {
                mSpaceView.setVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void showVentedSeat() {
        mVentedSeat.setVisibility(View.VISIBLE);
    }

    /**
     * @breif Method gets called on page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "Passenger page selected");
    }

    /**
     * @breif Method gets called on page de-selected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "Passenger page unSelected");
    }

    /**
     * @breif Method gets onTouch of the views.
     */
    @Override
    public boolean onTouched(View view) {
        Log.d("OnTouchImp", "Front View Id " + view.toString());
        return Util.getInstance().playSoundEffect(getContext(), view);
    }

    /**
     * @breif Method to hide the seat views initially.
     */
    private void hideSeatViews() {
        mHeatedSeat.setVisibility(View.GONE);
        mVentedSeat.setVisibility(View.GONE);
    }
}
