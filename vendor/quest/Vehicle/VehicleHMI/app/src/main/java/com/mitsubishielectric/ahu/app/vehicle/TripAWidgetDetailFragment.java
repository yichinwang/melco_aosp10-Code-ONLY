/**
 * @file      TripAWidgetDetailFragment.java
 * @brief     This is the fragment class for trip a widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripAWidgetDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripAWidgetDetail;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;






/**
 * @brief TripAWidgetDetailFragment loads view for trip a widget detail.
 */
public class TripAWidgetDetailFragment extends MeaaFragment implements ITripAWidgetDetail, View
        .OnClickListener, IRootUpdater {

    /**
     * Member variable to hold the instance of parent widget
     */
    TripAWidgetFragment mTripAFragmentView;

    /**
     * Member variable for the instance of text view holding trip name
     */
    private TextView mTripNameTextView;

    /**
     * Member variable for the instance of text view holding AvgConsumption
     */
    private TextView mTripAvgConsumptionTextView;

    /**
     * Member variable for the instance of text view holding AvgSpeed
     */
    private TextView mTripAvgSpeedTextView;

    /**
     * Member variable for the instance of text view holding Distance
     */
    private TextView mTripDistanceTextView;

    /**
     * Member variable for the instance of text view holding Time Travel Hour
     */
    private TextView mTripTimeTravelTextView1;

    /**
     * Member variable for the instance of text view holding Time Travel Minute
     */
    private TextView mTripTimeTravelTextView2;

    /**
     * Member variable for the instance of text view holding Time Travel Second
     */
    private TextView mTripTimeTravelTextView3;

    /**
     * Member variable for the instance of text view holding min and sec divider text
     */
    private TextView mTripTimeTravelTextViewDivider2;

    /**
     * Member variable for the instance of Reset Button
     */
    private Button mResetButton;

    /**
     * Member variable for the instance of Widget View.
     */
    private View mWidgetView;

    /**
     * Member variable for the instance of TripAWidgetDetailPresenter
     */
    private TripAWidgetDetailPresenter mTripAWidgetPresenter = new TripAWidgetDetailPresenter(this);

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Variable to hold reset button status.
     */
    private Boolean mIsResetTripButtonActive = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store width of view.
     */
    private int mWidth;
    /**
     * Variable to store height of view.
     */
    private int mHeight;

    /**
     * Member variable to hold the instance of widget title
     */
    private TextView mWidgetTitle;

    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Method invokes when view is created.
     * @param inflater  inflater object that can be used to inflate any views  in the fragment
     * @param container Contains the view to be attached
     * @return TripWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View mView = null;
        mTripAFragmentView = (TripAWidgetFragment) getParentFragment();
        if (mTripAFragmentView != null) {
            int width = mTripAFragmentView.getWidth();
            int height = mTripAFragmentView.getHeight();
            mWidth = width;
            mHeight = height;
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_WIDTH_DETAIL_FRAGMENT_WIDTH, mWidth);
            if (Util.isTenPointOneP(getActivity())
                    && mWidth == VehicleHmiConstants.WIDGET_ONE_FULL_WIDTH_POTRAIT) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_LAYOUT_25_50);
                mView = inflater.inflate(R.layout.fragment_trip_a_fifty_widget, container, false);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_LAYOUT_100_50);
                mView = inflater.inflate(R.layout.fragment_trip_a_widget,
                        container, false);
            }
        }

        mScreenResolution = ScreenResolution.getInstance(getActivity());
        if (mView != null) {
            mTripAvgConsumptionTextView = mView
                    .findViewById(R.id.text_view_trip_average_consumption_value);
            mTripAvgSpeedTextView = mView
                    .findViewById(R.id.text_view_param_trip_average_speed_value);
            mTripDistanceTextView = mView
                    .findViewById(R.id.text_view_trip_distance_value);
            mTripTimeTravelTextView1 = mView
                    .findViewById(R.id.text_view_trip_travel_hour_value);
            mTripTimeTravelTextView2 = mView
                    .findViewById(R.id.text_view_trip_travel_min_value);
            mTripTimeTravelTextView3 = mView
                    .findViewById(R.id.text_view_trip_travel_sec_value);
            mTripTimeTravelTextViewDivider2 = mView
                    .findViewById(R.id.text_view_trip_travel_min_sec_divider);
            mResetButton = mView
                    .findViewById(R.id.vehicle_trip_a_button_trip_reset);
            mWidgetTitle = mView
                    .findViewById(R.id.text_view_trip_widget_title);
            mWidgetView = mView.findViewById(R.id.relative_layout_widget_view);

            mResetButton.setOnClickListener(this);
            mWidgetTitle.setOnClickListener(this);

            if (getContext() != null) {
                mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
                if (mScreenResolution.getScreenSize() != CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTripNameTextView = mView.findViewById(R.id.text_view_trip_header);
                    mTripNameTextView.setText(Util.getStringResource(getContext(), UiResourceConstant.TRIP_A));
                }
                mWidgetTitle.setText(Util.getStringResource(getContext(), UiResourceConstant.TRIP_A));
                mResetButton.setText(Util.getStringResource(getContext(), UiResourceConstant
                        .TRIP_RESET_A));

                mTripAWidgetPresenter.loadTripDetails(getContext());
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getContext is null");
            }
        }
        TraceLog.exitLog();
        return mView;
    }


    /**
     * @brief Method invokes when view is removed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mTripAWidgetPresenter.removeTripListener();
        mAudioManager = null;
        mTripAWidgetPresenter = null;
        mTripAFragmentView = null;
    }

    /**
     * @brief Method to invoke reset button and next button click event
     * @param v View element
     */
    @Override
    public void onClick(View v) {
        entryLog();
        if (v.getId() == R.id.vehicle_trip_a_button_trip_reset) {
            if (mIsResetTripButtonActive) {
                mTripAWidgetPresenter.resetTrip();
            } else {
                if (mAudioManager != null) {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "FX_KEYPRESS_INVALID_Widget");
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "mAudioManager is null");
                }
            }
        } else if (v.getId() == R.id.text_view_trip_widget_title) {
            Intent intent = getContext().getPackageManager()
                    .getLaunchIntentForPackage(VehicleHmiConstants.VEHICLE_PACKAGE_NAME);
            intent.putExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS,
                    VehicleHmiConstants.ShortcutPageId.TRIP_A_DETAIL_PAGE);
            startActivity(intent);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown event");
        }
        exitLog();
    }


    /**
     * @brief Method to handle reset button event for particular trips
     */
    @Override
    public void updateResetButtonVisibility(boolean status) {
        entryLog();
        if (mResetButton != null && getContext() != null) {
            mIsResetTripButtonActive = status;
            mResetButton.setSoundEffectsEnabled(status);
            int mScreenSize = mScreenResolution.getScreenSize();
            if (status) {
                mResetButton.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_TEXT_WHITE));
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mResetButton.setBackgroundColor(Util.getColorFromResourceManager(getContext(),
                            VehicleHmiConstants.ColorConst.COLOR_SELECTED));
                } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mResetButton.setBackground(getContext().getResources().getDrawable(
                            hmi.common.resources.R.drawable.trip_reset_background, null));
                } else {
                    mResetButton.setBackground(getContext().getResources().getDrawable(
                            hmi.common.resources.R.drawable.popup_generic_single_dark_bt_bg, null));
                }
            } else {
                mResetButton.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_TUNE_TEXT_GREY));
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mResetButton.setBackgroundColor(VehicleHmiConstants.DEFAULT_INT_VALUE);

                } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mResetButton.setBackground(getContext().getResources().getDrawable(
                            hmi.common.resources.R.drawable.trip_reset_bg_disable, null));
                } else {
                    mResetButton.setBackground(getContext().getResources().getDrawable(
                            hmi.common.resources.R.drawable.popup_generic_single_dark_bt_bg_disabled, null));
                }
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getContext is null");
        }
        exitLog();
    }

    /**
     * @brief Method invoke for updating average consumption
     * @param value String : Trip Average Consumption.
     */
    @Override
    public void updateAverageConsumption(String value) {
        entryLog();
        if (mTripAvgConsumptionTextView != null) {
            mTripAvgConsumptionTextView.setText(Util.unicodeWrap(value));
        }
        exitLog();
    }


    /**
     * @brief  Method invoke for updating Average speed
     * @param value String : Trip Average Speed.
     */
    @Override
    public void updateAverageSpeed(String value) {
        entryLog();
        TraceLog.log(Log.INFO, "TripAWidgetDetailFragment", "updateAverageSpeed " + value);
        if (mTripAvgSpeedTextView != null) {
            mTripAvgSpeedTextView.setText(Util.unicodeWrap(value));
        }
        exitLog();
    }

    /**
     * @brief Method invoke for updating Travel time
     * @param value String : Trip TravelTime.
     */
    @Override
    public void updateTravelTime(String value) {
        entryLog();

        String travelTime = VehicleHmiConstants.DASH + VehicleHmiConstants.BLANK_STRING_VALUE;
        if (mTripTimeTravelTextView1 != null && mTripTimeTravelTextView2 != null && mTripTimeTravelTextView3 != null) {
            try {
                if (value.equals(travelTime)) {
                    mTripTimeTravelTextView1.setText(Util.unicodeWrap(VehicleHmiConstants.DASH));
                    mTripTimeTravelTextView2.setText(Util.unicodeWrap(VehicleHmiConstants.DASH));
                    mTripTimeTravelTextView3.setText(Util.unicodeWrap(VehicleHmiConstants.DASH));

                } else {
                    String[] mTravelTimeStringArray = value.split(":");
                    String stringHour = mTravelTimeStringArray[VehicleHmiConstants.TRIP_HOUR_VALUE_INDEX];
                    if (stringHour != VehicleHmiConstants.DASH && (Integer.parseInt(stringHour)
                            < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME)) {
                        stringHour = VehicleHmiConstants.ZERO_INDEX + stringHour;
                        mTripTimeTravelTextView1.setText(Util.unicodeWrap(stringHour));
                    } else {
                        mTripTimeTravelTextView1.setText(Util.unicodeWrap(stringHour));
                    }
                    String stringMinute = mTravelTimeStringArray[VehicleHmiConstants.TRIP_MINUTE_VALUE_INDEX];
                    if (stringMinute != VehicleHmiConstants.DASH && (Integer.parseInt(stringMinute)
                            < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME)) {
                        stringMinute = VehicleHmiConstants.ZERO_INDEX + stringMinute;
                        mTripTimeTravelTextView2.setText(Util.unicodeWrap(stringMinute));
                    } else {
                        mTripTimeTravelTextView2.setText(Util.unicodeWrap(stringMinute));
                    }

                    if (mTravelTimeStringArray.length > VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                        mTripTimeTravelTextViewDivider2.setVisibility(View.VISIBLE);
                        mTripTimeTravelTextView3.setVisibility(View.VISIBLE);
                        String stringSecond = mTravelTimeStringArray[VehicleHmiConstants.TRIP_SECOND_VALUE_INDEX];
                        if (stringSecond != VehicleHmiConstants.DASH && Integer.parseInt(stringSecond)
                                < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME) {
                            stringSecond = VehicleHmiConstants.ZERO_INDEX + stringSecond;
                            mTripTimeTravelTextView3.setText(Util.unicodeWrap(stringSecond));
                        } else {
                            mTripTimeTravelTextView3.setText(Util.unicodeWrap(stringSecond));
                        }
                    } else {
                        mTripTimeTravelTextViewDivider2.setVisibility(View.GONE);
                        mTripTimeTravelTextView3.setVisibility(View.GONE);
                    }
                }
            } catch (ArrayIndexOutOfBoundsException exception) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SYS_CONNECTION_EXCEPTION, exception.getMessage());
                TraceLog.exceptionLog("updateTravelTime", exception);
            } catch (NumberFormatException exception) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT, exception.getMessage());
                mTripTimeTravelTextView1.setText(Util.unicodeWrap(value));
                mTripTimeTravelTextView2.setText(Util.unicodeWrap(VehicleHmiConstants.DASH));
                mTripTimeTravelTextView3.setText(Util.unicodeWrap(VehicleHmiConstants.DASH));
            }
        }

        exitLog();
    }

    /**
     * @brief Method invoke for updating the Distance
     * @param value String : Trip  Distance.
     */
    @Override
    public void updateDistance(String value) {
        entryLog();
        if (mTripDistanceTextView != null) {
            mTripDistanceTextView.setText(Util.unicodeWrap(value));
        }
        exitLog();
    }

    /**
     * @brief Method to make widget view visible.
     */
    @Override
    public void showWidgetView() {
        entryLog();
        if (mWidgetView != null) {
            mWidgetView.setVisibility(View.VISIBLE);
        }
        exitLog();
    }

    /**
     * @brief Method invokes  when fragment is on Resume state
     */
    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            mTripAWidgetPresenter.loadTripDetails(getContext());
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getContext is null");
        }
    }

    /**
     * @brief  Method to get string resource from ResourceManager class.
     * @param  context : instance of application context.
     * @param  resourceValue : value of resource defined in MediaStringConstants.
     * @return String: string resource from resource handler class.
     */
    public static String getStringResource(Context context, String resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        stringResource = Util.getStringResource(context, resourceValue);
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }

        TraceLog.exitLog();
    }

}
