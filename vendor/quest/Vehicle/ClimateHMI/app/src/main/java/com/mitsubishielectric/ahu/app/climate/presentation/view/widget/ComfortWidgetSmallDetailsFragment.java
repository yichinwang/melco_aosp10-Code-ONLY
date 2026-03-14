/**
 * @file ComfortWidgetSmallDetailsFragment.java
 * @brief ComfortWidgetSmallDetailsFragment class manage comfort seat details data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Aswathi Gopinath
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomWidgetMultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.MultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.WidgetMultiStateButton;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ComfortWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IComfortWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief A simple {@link androidx.fragment.app.Fragment} subclass.
 *        Use the {@link ComfortWidgetSmallDetailsFragment} factory method to
 *        create an instance of this fragment.
 */

public class ComfortWidgetSmallDetailsFragment extends MeaaFragment
        implements IComfortWidgetRightDriverPage, View.OnClickListener {

    /**
     * Constant for  sync button pressed delay
     */
    private static final int PRESS_DELAY = 20;

    /**
     * Instance of the Text for Heat.
     */
    private TextView mHeat;
    /**
     * Instance of the textview Vent.
     */
    private TextView mVent;

    /**
     * Instance of the Linear layout for Heat.
     */
    private LinearLayout mLinearLayoutHeat;
    /**
     * Instance of the Linear layout Vent.
     */
    private LinearLayout mLinearLayoutVent;

    /**
     * Instance of the wheel vented seat.
     */
    private CustomWidgetMultiStateButton mVentedPassenger;
    /**
     * Instance of the Passenger heated seat.
     */
    private CustomWidgetMultiStateButton mHeatedPassengerSeat;
    /**
     * Instance of the driver vented seat.
     */
    private CustomWidgetMultiStateButton mVentDriverSeat;
    /**
     * Instance of the driver heated seat.
     **/
    private CustomWidgetMultiStateButton mHeatedDriverSeat;
    /**
     * Instance of the heated wheel seat.
     */
    private CustomWidgetMultiStateButton mHeatedWheel;
    /**
     * Instance for the root view.
     */
    private View mRootView;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /*
     * View for Title view
     */
    private CustomTextView mTitleView;

    /**
     * Instance for Linearlayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * Instance of the IComfortWidgetDetailsPresenter class.
     */
    private IComfortWidgetDetailsPresenter mComfortWidgetDetailsPresenter;
    private View.OnClickListener mVentClickListener;
    private View.OnClickListener mHeatClickListener;

    /**
     * Instance of Handler
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * @brief constructor.
     *
     */
    public ComfortWidgetSmallDetailsFragment() {
        /*
         * Required empty public constructor
         * */
    }

    /**
     * @brief Method gets called on fragment creation.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mComfortWidgetDetailsPresenter
                = new ComfortWidgetDetailsPresenter(this, getContext());
    }

    /**
     * @brief Method get called on fragment view creation. Method will load the view view according to the
     *        current driver seating position, If Right handed driver then load the right handed driver view
     *        or it will load the left handed driver view.
     * @param inflater Current activity inflater.
     * @param container View to be inflated in the page.
     * @return Current fragment view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {

        /*
       Loading the layout according to the driver position.*/
        View view;
        if (mComfortWidgetDetailsPresenter.isRightHandedDriverSeatZone()) {
            view = inflater.inflate(R.layout.fragment_comfort_widget_right_driver_small,
                    container, false);
        } else {
            view = inflater.inflate(R.layout.fragment_comfort_widget_left_driver_small,
                    container, false);
        }
        return view;
    }

    /**
     * @brief Method gets called on view crated in fragment.
     *  @param view Current fragment view instance.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
        mComfortWidgetDetailsPresenter.registerObserver();
        updateDetails();
        mComfortWidgetDetailsPresenter.updateDriverDetails();

    }

    @Override
    public void onResume() {
        // CACDF-137479 Bug fix Theme seat button issue fix.
        mComfortWidgetDetailsPresenter.updateDriverDetails();
        super.onResume();
    }

    /**
     * @brief Method to init the layout view instance.
     */
    public void updateDetails() {
        if (mComfortWidgetDetailsPresenter != null) {
            mComfortWidgetDetailsPresenter.getAllInitialProperty();
        }
    }

    /**
     * @brief Method to init the layout view instance.
     * @param view Current fragment view instance.
     */
    @Override
    public void init(View view) {

        ITouchToneListener toneListener = null;
        Fragment parentFragment = getParentFragment();
        toneListener = (ITouchToneListener) parentFragment;

        mRootView = view.findViewById(R.id.root_view);
        mVent = view.findViewById(R.id.text_widget_vent);
        mHeat = view.findViewById(R.id.text_widget_heat);
        mLinearLayoutHeat = view.findViewById(R.id.ll_heatseats);
        mLinearLayoutVent = view.findViewById(R.id.ll_ventseats);
        TraceLog.log(Log.INFO, Constants.TAG, "ComfortWidgetSmallDetailsFragment entry");
        mLogUtility.info(Constants.LOG_COMFORT_SMALL_DETAILS_FRAGMENT);
        mTitleView = view.findViewById(R.id.text_widget_title);
        mTitleView.setOnClickListener(this);

        // CACDF-137479 fix : widget title and bg refresh with activity context
        mWidgetTitle = view.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mTitleView.setTextColor(Util.getColorResource(getActivity(), ResourceConstants.WIDGET_TITLE_TEXTCOLOR));

        mHeat.setBackgroundColor(getActivity().getResources()
                .getColor(hmi.common.resources.R.color.color_selected));
        mLinearLayoutHeat.setVisibility(View.VISIBLE);
        mLinearLayoutVent.setVisibility(View.GONE);

        mVentClickListener = v -> {
            mLinearLayoutHeat.setVisibility(View.GONE);
            mLinearLayoutVent.setVisibility(View.VISIBLE);
            mVent.setBackgroundColor(getActivity().getResources()
                    .getColor(hmi.common.resources.R.color.color_selected));
            mHeat.setBackgroundColor(getActivity().getResources()
                    .getColor(hmi.common.resources.R.color.transparent));
        };

        mHeatClickListener = v -> {
            mLinearLayoutHeat.setVisibility(View.VISIBLE);
            mLinearLayoutVent.setVisibility(View.GONE);
            mHeat.setBackgroundColor(getActivity().getResources()
                    .getColor(hmi.common.resources.R.color.color_selected));
            mVent.setBackgroundColor(getActivity().getResources()
                    .getColor(hmi.common.resources.R.color.transparent));
        };

        mHeat.setOnClickListener(mHeatClickListener);
        mVent.setOnClickListener(mVentClickListener);

        mVentedPassenger = view.findViewById(R.id.vent_wheel);
        mVentedPassenger.setOnTouchToneListener(toneListener);


        mVentedPassenger.setType(MultiStateButton.Type.SEAT);
        mVentedPassenger.setAction(MultiStateButton.Action.CLICK);
        mVentedPassenger.setSeatName(Util.getStringResource(getContext(),
                ResourceConstants.PASSENGER));

        mVentedPassenger.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Touch up on view");

            }

            @Override
            public void onClick(View view, int mode) {
                mComfortWidgetDetailsPresenter.setPassengerVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mComfortWidgetDetailsPresenter.setPassengerVentedSeat(mode,
                                ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, PRESS_DELAY);
            }
        });


        mHeatedPassengerSeat = view.findViewById(R.id.heat_passenger_seat);
        mHeatedPassengerSeat.setOnTouchToneListener(toneListener);

        mHeatedPassengerSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedPassengerSeat.setAction(MultiStateButton.Action.CLICK);
        mHeatedPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                ResourceConstants.PASSENGER));

        mHeatedPassengerSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Touch up on view");


            }

            @Override
            public void onClick(View view, int mode) {
                mComfortWidgetDetailsPresenter.setPassengerHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mComfortWidgetDetailsPresenter.setPassengerHeatedSeat(mode,
                                ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, PRESS_DELAY);
            }
        });

        mVentDriverSeat = view.findViewById(R.id.vent_driver_seat);
        mVentDriverSeat.setOnTouchToneListener(toneListener);

        mVentDriverSeat.setType(MultiStateButton.Type.SEAT);
        mVentDriverSeat.setAction(MultiStateButton.Action.CLICK);
        mVentDriverSeat.setSeatName(Util.getStringResource(getContext(),
                ResourceConstants.DRIVER));
        mVentDriverSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Touch up on view");


            }

            @Override
            public void onClick(View view, int mode) {
                mComfortWidgetDetailsPresenter.setDriverVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mComfortWidgetDetailsPresenter.setDriverVentedSeat(mode,
                                ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, PRESS_DELAY);
            }
        });

        mHeatedDriverSeat = view.findViewById(R.id.heat_driver_seat);
        mHeatedDriverSeat.setOnTouchToneListener(toneListener);

        mHeatedDriverSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedDriverSeat.setAction(MultiStateButton.Action.CLICK);
        mHeatedDriverSeat.setSeatName(Util.getStringResource(getContext(),
                ResourceConstants.DRIVER));

        mHeatedDriverSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Touch up on view");

            }

            @Override
            public void onClick(View view, int mode) {
                mComfortWidgetDetailsPresenter.setDriverHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mComfortWidgetDetailsPresenter.setDriverHeatedSeat(mode,
                                ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, PRESS_DELAY);
            }
        });

        mHeatedWheel = view.findViewById(R.id.wheal_seat);
        mHeatedWheel.setOnTouchToneListener(toneListener);

        mHeatedWheel.setType(MultiStateButton.Type.STEERING);
        mHeatedWheel.setAction(MultiStateButton.Action.CLICK);
        mHeatedWheel.setSeatName(Util.getStringResource(getContext(),
                ResourceConstants.WHEEL));

        mHeatedWheel.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Touch up on view");

            }

            @Override
            public void onClick(View view, int mode) {
                mComfortWidgetDetailsPresenter.setHeatedWheal(mode,
                        ComfortSeatInterfaceConstants.PressStatus.PRESSED);
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mComfortWidgetDetailsPresenter.setHeatedWheal(mode,
                                ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
                    }
                }, PRESS_DELAY);
            }
        });
        if ((ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData())
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mVentedPassenger.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mVentDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedWheel.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
        } else {
            mVentedPassenger.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mVentDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedWheel.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
        }

        updateTabVisibility();
        //CACDF-137479 Workaround fix for seat background theme issue fix.
        mHeatedDriverSeat.refreshBackground(getActivity());
        mVentDriverSeat.refreshBackground(getActivity());
        mHeatedPassengerSeat.refreshBackground(getActivity());
        mVentedPassenger.refreshBackground(getActivity());
        mHeatedWheel.refreshBackground(getActivity());
    }


    /**
     * @brief Method gets called on fragment on on pause.
     *        On Pause method unbinding the current service connection.
     */
    @Override
    public void onDestroy() {
        mComfortWidgetDetailsPresenter.unRegisterObserver();
        mComfortWidgetDetailsPresenter = null;
        mHeatClickListener = null;
        mVentClickListener = null;
        super.onDestroy();
    }

    /**
     * @brief Method gets called on fragment on on pause.
     *        On Pause method unbinding the current service connection.
     */
    @Override
    public void onDestroyView() {
        destroyView();
        super.onDestroyView();
    }

    /**
     * @brief Method to remove all view references on destroy */
    private void destroyView() {
        if (mHeatedDriverSeat != null) {
            mHeatedDriverSeat.addClickListener(null);
            mHeatedDriverSeat.setOnTouchToneListener(null);
        }
        if (mHeatedPassengerSeat != null) {
            mHeatedPassengerSeat.addClickListener(null);
            mHeatedPassengerSeat.setOnTouchToneListener(null);
        }
        if (mVentDriverSeat != null) {
            mVentDriverSeat.addClickListener(null);
            mVentDriverSeat.setOnTouchToneListener(null);
        }
        if (mVentedPassenger != null) {
            mVentedPassenger.addClickListener(null);
            mVentedPassenger.setOnTouchToneListener(null);
        }
        if (mHeatedWheel != null) {
            mHeatedWheel.addClickListener(null);
            mHeatedWheel.setOnTouchToneListener(null);
        }
        if (mTitleView != null) {
            mTitleView.setOnClickListener(null);
            mTitleView = null;
        }

        mHeat = null;
        mVent = null;
        mLinearLayoutHeat = null;
        mLinearLayoutVent = null;
    }

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     */
    @Override
    public void updateDriverVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                               Drawable selected, Drawable unSelected,
                                               Drawable disable, Drawable disableIndicator) {
        mVentDriverSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disable, disableIndicator);
    }

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    @Override
    public void updateDriverHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                               Drawable selected, Drawable unSelected,
                                               Drawable disable, Drawable disableIndicator) {
        mHeatedDriverSeat.setImageList(drawables, indicatorDrawables, selected, unSelected, disable, disableIndicator);
    }

    /**
     * @brief Method to update the Heated wheal Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    @Override
    public void updateHeatedWhealDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                          Drawable unSelected, Drawable disable, Drawable disableIndicator) {
        mHeatedWheel.setImageList(drawables, indicatorDrawables, selected, unSelected, disable, disableIndicator);
    }

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    @Override
    public void updatedDriverHeatedSeat(int state) {
        TraceLog.entryLog();
        try {
            mHeatedDriverSeat.setSeatMode(state);
            mHeatedDriverSeat.setVisibility(View.VISIBLE);
        } catch (ImageNotFoundError imageNotFoundError) {
            TraceLog.log(Log.DEBUG, Constants.TAG, imageNotFoundError.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    @Override
    public void updatedDriverVentedSeat(int state) {
        TraceLog.entryLog();
        try {
            mVentDriverSeat.setSeatMode(state);
            mVentDriverSeat.setVisibility(View.VISIBLE);
        } catch (ImageNotFoundError imageNotFoundError) {
            TraceLog.log(Log.DEBUG, Constants.TAG, imageNotFoundError.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the new heated wheal.
     * @param state New heated wheal level.
     */
    @Override
    public void updatedHeatedWheal(int state) {
        TraceLog.entryLog();
        try {
            mHeatedWheel.setSeatMode(state);
            mHeatedWheel.setVisibility(View.VISIBLE);
        } catch (ImageNotFoundError imageNotFoundError) {
            TraceLog.log(Log.DEBUG, Constants.TAG, imageNotFoundError.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable heated seat.
     */
    @Override
    public void disableDriverHeatedSeat() {
        mHeatedDriverSeat.disableView();
    }

    /**
     * @brief Method to enable heated seat.
     */
    @Override
    public void enableDriverHeatedSeat() {
        mHeatedDriverSeat.enableView();
    }

    /**
     * @brief Method to disable the vented seat.
     */
    @Override
    public void disableDriverVentedSeat() {
        mVentDriverSeat.disableView();
    }

    /**
     * @brief Method to enable vented seat.
     */
    @Override
    public void enableDriverVentedSeat() {
        mVentDriverSeat.enableView();
    }

    /**
     * @brief Method to disable the heated wheal.
     */
    @Override
    public void disableHeatedWheal() {
        mHeatedWheel.disableView();
    }

    /**
     * @brief Method to enable heated wheal seat.
     */
    @Override
    public void enableHeatedWheal() {
        mHeatedWheel.enableView();
    }

    /**
     * @brief Method to hide the heated seat feature.
     */
    @Override
    public void hideDriverHeatedSeat() {
        mHeatedDriverSeat.setVisibility(View.GONE);
    }

    @Override
    public void showDriverHeatedSeat() {
        if (mHeatedDriverSeat != null) {
            mHeatedDriverSeat.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void hideDriverVentedSeat() {
        mVentDriverSeat.setVisibility(View.GONE);
    }

    @Override
    public void showDriverVentedSeat() {
        if (mVentDriverSeat != null) {
            mVentDriverSeat.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the heated wheal feature.
     */
    @Override
    public void hideHeatedWheal() {
        mHeatedWheel.setVisibility(View.GONE);
    }

    @Override
    public void showHeatedWheal() {
        if (mHeatedWheel != null) {
            mHeatedWheel.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     */
    @Override
    public void updatePassengerVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                                  Drawable selected, Drawable unSelected,
                                                  Drawable disable, Drawable disabledIndicator) {
        mVentedPassenger.setImageList(drawables, indicatorDrawables, selected, unSelected, disable, disabledIndicator);
    }

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    @Override
    public void updatePassengerHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                                  Drawable selected, Drawable unSelected,
                                                  Drawable disable, Drawable disabledIndicator) {
        mHeatedPassengerSeat.setImageList(drawables, indicatorDrawables, selected, unSelected,
                disable, disabledIndicator);
    }

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    @Override
    public void updatedPassengerHeatedSeat(int state) {
        TraceLog.entryLog();
        try {
            mHeatedPassengerSeat.setSeatMode(state);
            mHeatedPassengerSeat.setVisibility(View.VISIBLE);
        } catch (ImageNotFoundError imageNotFoundError) {
            TraceLog.log(Log.DEBUG, Constants.TAG, imageNotFoundError.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    @Override
    public void updatedPassengerVentedSeat(int state) {
        TraceLog.entryLog();
        try {
            mVentedPassenger.setSeatMode(state);
            mVentedPassenger.setVisibility(View.VISIBLE);
        } catch (ImageNotFoundError imageNotFoundError) {
            TraceLog.log(Log.DEBUG, Constants.TAG, imageNotFoundError.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable heated seat.
     */
    @Override
    public void disablePassengerHeatedSeat() {
        mHeatedPassengerSeat.disableView();
    }

    /**
     * @brief Method to enable heated seat.
     */
    @Override
    public void enablePassengerHeatedSeat() {
        mHeatedPassengerSeat.enableView();
    }

    /**
     * @brief Method to disable the vented seat.
     */
    @Override
    public void disablePassengerVentedSeat() {
        mVentedPassenger.disableView();
    }

    /**
     * @brief Method to enable vented seat.
     */
    @Override
    public void enablePassengerVentedSeat() {
        mVentedPassenger.enableView();
    }

    /**
     * @brief Method to hide the heated seat feature.
     */
    @Override
    public void hidePassengerHeatedSeat() {
        mHeatedPassengerSeat.setVisibility(View.GONE);
    }

    @Override
    public void showPassengerHeatedSeat() {
        if (mHeatedPassengerSeat != null) {
            mHeatedPassengerSeat.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void hidePassengerVentedSeat() {
        mVentedPassenger.setVisibility(View.GONE);
    }

    @Override
    public void showPassengerVentedSeat() {
        if (mVentedPassenger != null) {
            mVentedPassenger.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to update tabs visibility based on availability
     */
    private void updateTabVisibility() {
        if (!mComfortWidgetDetailsPresenter.isHeatedTabAvailable()) {
            mHeat.setVisibility(View.GONE);
            mLinearLayoutHeat.setVisibility(View.GONE);
            mLinearLayoutVent.setVisibility(View.VISIBLE);
            mVent.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            mVent.setBackgroundColor(getContext().getResources()
                    .getColor(hmi.common.resources.R.color.color_selected));
        }
        if (!mComfortWidgetDetailsPresenter.isVentedTabAvailable()) {
            mVent.setVisibility(View.GONE);
            mLinearLayoutVent.setVisibility(View.GONE);
            mLinearLayoutHeat.setVisibility(View.VISIBLE);
            mHeat.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            mHeat.setBackgroundColor(getContext().getResources()
                    .getColor(hmi.common.resources.R.color.color_selected));
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.text_widget_title) {
            TraceLog.log(Log.INFO, Constants.TAG, "onClick entry");
            super.onFullScreenMode();
            mLogUtility.info(Constants.LOG_COMFORT_SMALL_DETAILS_FRAGMENT, "onClick entry");
            Intent intent = getApplicationContext().getPackageManager()
                    .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
            intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX, Constants.COMFORT_TAB_INDEX);
            startActivity(intent);
        }
    }
}

