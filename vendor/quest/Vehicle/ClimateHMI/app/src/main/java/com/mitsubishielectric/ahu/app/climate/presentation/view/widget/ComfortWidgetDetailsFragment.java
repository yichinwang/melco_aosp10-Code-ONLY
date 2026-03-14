/**
 * @file       ComfortWidgetDetailsFragment.java
 * @brief      ComfortWidgetDetailsFragment class manage comfort seat details data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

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
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ComfortWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IComfortWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief A simple {@link Fragment} subclass.
 *        Use the {@link ComfortWidgetDetailsFragment} factory method to
 *        create an instance of this fragment.
 */
public class ComfortWidgetDetailsFragment extends MeaaFragment
        implements IComfortWidgetRightDriverPage, View.OnClickListener {

    /**
     * Constant for  sync button pressed delay
     */
    private static final int PRESS_DELAY = 20;

    /**
     * Instance of the Passenger vented seat.
     */
    private CustomWidgetMultiStateButton mVentPassengerSeat;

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
     */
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
     * Instance of the IComfortWidgetDetailsPresenter class.
     */
    private IComfortWidgetDetailsPresenter mComfortWidgetDetailsPresenter;

    /*
     * View for Title view
     */
    private CustomTextView mTitleView;

    /**
     * Instance of Handler
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Instance for Linearlayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * @brief Default constructor.
     */
    public ComfortWidgetDetailsFragment() {
        /*
         * Required empty public constructor*/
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
         * Loading the layout according to the driver position.*/
        View view;
        if (mComfortWidgetDetailsPresenter.isRightHandedDriverSeatZone()) {
            view = inflater.inflate(R.layout.fragment_comfort_widget_right_driver,
                    container, false);
        } else {
            view = inflater.inflate(R.layout.fragment_comfort_widget_left_driver,
                    container, false);
        }
        return view;
    }

    /**
     * @brief Method gets called on view crated in fragment.
     * @param view Current fragment view instance.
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
        ScreenConfig.getInstance().setScreenSize(ScreenResolution
                .getInstance(getContext()).getScreenSize());

        ITouchToneListener toneListener = null;
        Fragment parentFragment = getParentFragment();
        toneListener = (ITouchToneListener) parentFragment;

        mRootView = view.findViewById(R.id.root_view);
        mVentPassengerSeat = view.findViewById(R.id.vent_passenger_seat);
        mVentPassengerSeat.setOnTouchToneListener(toneListener);

        mHeatedPassengerSeat = view.findViewById(R.id.heat_passenger_seat);
        mHeatedPassengerSeat.setOnTouchToneListener(toneListener);

        mVentDriverSeat = view.findViewById(R.id.vent_driver_seat);
        mVentDriverSeat.setOnTouchToneListener(toneListener);

        mHeatedDriverSeat = view.findViewById(R.id.heat_driver_seat);
        mHeatedDriverSeat.setOnTouchToneListener(toneListener);

        mHeatedWheel = view.findViewById(R.id.wheal_seat);
        mHeatedWheel.setOnTouchToneListener(toneListener);

        TraceLog.log(Log.INFO, Constants.TAG, "ComfortWidgetDetailsFragment entry");
        mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "ComfortWidgetDetailsFragment entry");

        mTitleView = view.findViewById(R.id.text_widget_title);
        mTitleView.setOnClickListener(this);
        // CACDF-137479 fix : widget title and bg refresh with activity context
        mWidgetTitle = view.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mTitleView.setTextColor(Util.getColorResource(getActivity(), ResourceConstants.WIDGET_TITLE_TEXTCOLOR));


        if ((ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData())
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            mVentPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mVentDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedWheel.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
        } else {
            mVentPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mHeatedPassengerSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_RIGHT);
            mVentDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedDriverSeat.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
            mHeatedWheel.setIndicatorPosition(Constants.INDICATOR_POSITION_LEFT);
        }

        mVentPassengerSeat.setType(MultiStateButton.Type.SEAT);
        mVentPassengerSeat.setAction(MultiStateButton.Action.CLICK);
        int screenSize = ScreenResolution.getInstance(getContext()).getScreenSize();
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mVentPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_VENTED_PASSENGER_SEAT));
            } else {
                mVentPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_PSGR_VENT_TEXT));
            }
        } else {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mVentPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_VENTED_DRIVER_SEAT));
            } else {
                mVentPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_DVR_VENT_TEXT));
            }
        }
        mVentPassengerSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.INFO, Constants.TAG, "Touch up on view PassengerVentedSeat");
                mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "Touch up on view PassengerVentedSeat");
                mComfortWidgetDetailsPresenter.setPassengerVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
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

        mHeatedPassengerSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedPassengerSeat.setAction(MultiStateButton.Action.CLICK);
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mHeatedPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_HEATED_PASSENGER_SEAT));
            } else {
                mHeatedPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_PSGR_HEAT_TEXT));
            }
        } else {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mHeatedPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_HEATED_DRIVER_SEAT));
            } else {
                mHeatedPassengerSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_DVR_HEAT_TEXT));
            }
        }
        mHeatedPassengerSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.INFO, Constants.TAG, "Touch up on view PassengerHeatedSeat");
                mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "Touch up on view PassengerHeatedSeat");
                mComfortWidgetDetailsPresenter.setPassengerHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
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

        mVentDriverSeat.setType(MultiStateButton.Type.SEAT);
        mVentDriverSeat.setAction(MultiStateButton.Action.CLICK);
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mVentDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_VENTED_DRIVER_SEAT));
            } else {
                mVentDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_DVR_VENT_TEXT));
            }
        } else {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mVentDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_VENTED_PASSENGER_SEAT));
            } else {
                mVentDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_PSGR_VENT_TEXT));
            }
        }


        mVentDriverSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.INFO, Constants.TAG, "Touch up on view DriverVentedSeat");
                mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "Touch up on view DriverVentedSeat");
                mComfortWidgetDetailsPresenter.setDriverVentedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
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

        mHeatedDriverSeat.setType(MultiStateButton.Type.SEAT);
        mHeatedDriverSeat.setAction(MultiStateButton.Action.CLICK);
        if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mHeatedDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_HEATED_DRIVER_SEAT));
            } else {
                mHeatedDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_DVR_HEAT_TEXT));
            }
        } else {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mHeatedDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.WIDGET_HEATED_PASSENGER_SEAT));
            } else {
                mHeatedDriverSeat.setSeatName(Util.getStringResource(getContext(),
                        ResourceConstants.COMFORT_WIDGET_PSGR_HEAT_TEXT));
            }
        }
        mHeatedDriverSeat.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.INFO, Constants.TAG, "Touch up on view DriverHeatedSeat");
                mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "Touch up on view DriverHeatedSeat");
                mComfortWidgetDetailsPresenter.setDriverHeatedSeat(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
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

        mHeatedWheel.setType(MultiStateButton.Type.STEERING);
        mHeatedWheel.setAction(MultiStateButton.Action.CLICK);
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mHeatedWheel.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.WIDGET_HEATED_STEERING_WHEEL));
        } else {
            mHeatedWheel.setSeatName(Util.getStringResource(getContext(),
                    ResourceConstants.COMFORT_WIDGET_HEATED_WHEEL_TEXT));
        }
        mHeatedWheel.addClickListener(new WidgetMultiStateButton.OnClickCallback() {
            @Override
            public void onTouchIn(View view, int mode) {

            }

            @Override
            public void onTouchUp(View view, int mode) {
                TraceLog.log(Log.INFO, Constants.TAG, "Touch up on view HeatedWheel");
                mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "Touch up on view HeatedWheel");
                mComfortWidgetDetailsPresenter.setHeatedWheal(mode,
                        ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED);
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

        View [] views = {mVentPassengerSeat, mHeatedPassengerSeat,
            mVentDriverSeat, mHeatedDriverSeat, mHeatedWheel};
        setLongClickListener(views);
        // CACDF-137479 Bug fix Theme seat button background issue fix.
        mHeatedDriverSeat.refreshBackground(getActivity());
        mVentDriverSeat.refreshBackground(getActivity());
        mHeatedPassengerSeat.refreshBackground(getActivity());
        mVentPassengerSeat.refreshBackground(getActivity());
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

        View [] views = {mVentPassengerSeat, mHeatedPassengerSeat,
            mVentDriverSeat, mHeatedDriverSeat, mHeatedWheel};
        removeLongClickListener(views);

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
        if (mVentPassengerSeat != null) {
            mVentPassengerSeat.addClickListener(null);
            mVentPassengerSeat.setOnTouchToneListener(null);
        }
        if (mHeatedWheel != null) {
            mHeatedWheel.addClickListener(null);
            mHeatedWheel.setOnTouchToneListener(null);
        }
        if (mTitleView != null) {
            mTitleView.setOnClickListener(null);
            mTitleView = null;
        }
    }

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     */
    @Override
    public void updateDriverVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                               Drawable selected, Drawable unSelected,
                                               Drawable disable, Drawable disabledIndicator) {
        mVentDriverSeat.setImageList(drawables, indicatorDrawables, selected, unSelected,
                disable, disabledIndicator);
        TraceLog.log(Log.WARN, TAG, "updateDriverVentedSeatDrawable called -view");

    }

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    @Override
    public void updateDriverHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                               Drawable selected, Drawable unSelected,
                                               Drawable disable, Drawable disabledIndicator) {
        mHeatedDriverSeat.setImageList(drawables, indicatorDrawables, selected, unSelected,
                disable, disabledIndicator);
        TraceLog.log(Log.WARN, TAG, "updateDriverHeatedSeatDrawable called -view");

    }

    /**
     * @brief Method to update the Heated wheal Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    @Override
    public void updateHeatedWhealDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                          Drawable selected, Drawable unSelected,
                                          Drawable disable, Drawable disabledIndicator) {
        mHeatedWheel.setImageList(drawables, indicatorDrawables, selected, unSelected,
                disable, disabledIndicator);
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
        if (mHeatedDriverSeat != null) {
            mHeatedDriverSeat.disableView();
        }
    }

    /**
     * @brief Method to enable heated seat.
     */
    @Override
    public void enableDriverHeatedSeat() {
        if (mHeatedDriverSeat != null) {
            mHeatedDriverSeat.enableView();
        }
    }

    /**
     * @brief Method to disable the vented seat.
     */
    @Override
    public void disableDriverVentedSeat() {
        if (mVentDriverSeat != null) {
            mVentDriverSeat.disableView();
        }
    }

    /**
     * @brief Method to enable vented seat.
     */
    @Override
    public void enableDriverVentedSeat() {
        if (mVentDriverSeat != null) {
            mVentDriverSeat.enableView();
        }
    }

    /**
     * @brief Method to disable the heated wheal.
     */
    @Override
    public void disableHeatedWheal() {
        if (mHeatedWheel != null) {
            mHeatedWheel.disableView();
        }
    }

    /**
     * @brief Method to enable heated wheal seat.
     */
    @Override
    public void enableHeatedWheal() {
        if (mHeatedWheel != null) {
            mHeatedWheel.enableView();
        }
    }

    /**
     * @brief Method to hide the heated seat feature.
     */
    @Override
    public void hideDriverHeatedSeat() {
        if (mHeatedDriverSeat != null) {
            mHeatedDriverSeat.setVisibility(View.GONE);
        }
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
        if (mVentDriverSeat != null) {
            mVentDriverSeat.setVisibility(View.GONE);
        }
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
        if (mHeatedWheel != null) {
            mHeatedWheel.setVisibility(View.GONE);
        }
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
        mVentPassengerSeat.setImageList(drawables, indicatorDrawables, selected, unSelected,
                disable, disabledIndicator);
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
            mVentPassengerSeat.setSeatMode(state);
            mVentPassengerSeat.setVisibility(View.VISIBLE);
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
        mVentPassengerSeat.disableView();
    }

    /**
     * @brief Method to enable vented seat.
     */
    @Override
    public void enablePassengerVentedSeat() {
        mVentPassengerSeat.enableView();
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
        mHeatedPassengerSeat.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the vented seat feature.
     */
    @Override
    public void hidePassengerVentedSeat() {
        mVentPassengerSeat.setVisibility(View.GONE);
    }

    @Override
    public void showPassengerVentedSeat() {
        mVentPassengerSeat.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to set dummy long click listener to avoid inherit clickable effect.
     */
    public void setLongClickListener(View [] views) {
        for (View view:views) {
            view.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    return false;
                }
            });
        }
    }

    /**
     * @brief Method to remove long click listeners registered
     */
    public void removeLongClickListener(View [] views) {
        for (View view:views) {
            if (null != view) {
                view.setOnLongClickListener(null);
            }
        }
    }

    /**
     * Method to handle click events
     * @param view : view
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.text_widget_title) {
            TraceLog.log(Log.INFO, Constants.TAG, "onClick entry");
            mLogUtility.info(Constants.LOG_COMFORT_WIDGET_DETAILS_FRAGMENT, "onClick entry");
            super.onFullScreenMode();
            Intent intent = getApplicationContext().getPackageManager()
                    .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
            intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX, Constants.COMFORT_TAB_INDEX);
            startActivity(intent);
        }
    }
}
