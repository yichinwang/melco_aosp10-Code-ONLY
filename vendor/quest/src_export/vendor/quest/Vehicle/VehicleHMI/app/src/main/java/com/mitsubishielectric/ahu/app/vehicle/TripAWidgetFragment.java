/**
 * @file TripAWidgetFragment.java
 * @brief This is the fragment class for trip widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle;

import android.content.Context;
import android.content.Intent;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripAWidgetPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This is the fragment class for trip widget.
 */
public class TripAWidgetFragment extends MeaaFragment implements ITripWidgetBaseView, IRootUpdater {

    /**
     * Instance of View.
     */
    View mView;

    /**
     * R1TextView to show loading text
     */
    private TextView mLoadingText;

    /**
     * R1FrameLayout to show trip detail View
     */
    private FrameLayout mTripDetailView;

    /**
     * Member variable to hold the status of trip widget loading
     */
    private boolean mTripLoaded = false;

    /**
     * Variable to keep the object of OnLayoutChangeListener.
     */
    private View.OnLayoutChangeListener mLayoutChangeListener;
    /**
     * Variable to store width of view.
     */
    private int mWidth;
    /**
     * Variable to store height of view.
     */
    private int mHeight;

    /**
     * Instance of TripAWidgetModel class.
     */
    private Data mData = Data.getInstance();

    /**
     * Member variable for the instance of TripAWidgetPresenter
     */
    private TripAWidgetPresenter mTripAWidgetPresenter = new TripAWidgetPresenter(this);

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mTripLoadTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "TripA ismTripLoadStatus : " + mData.ismTripLoadStatus());
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_IS_TRIP_LOADED, "mTripLoaded : " + mTripLoaded);
            if (mData.ismTripLoadStatus() && (!mTripLoaded)) {
                addBaseFragment();
            } else {
                mLoggerInstance.info(VehicleHmiLogId
                    .VEHICLE_HMI_TRIP_LOAD_STATUS, mData.ismTripLoadStatus());
            }
            if (!mTripLoaded && mTripLoadTimer != null) {
                mTripLoadTimer.start();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "mTripLoadTimer is null");
            }
        }
    };

    /**
     * @brief Default Constructor
     */
    public TripAWidgetFragment() {
        super();
    }

    /**
     * @return int : View type
     * @brief: Function returns the Width value.
     */
    public int getWidth() {
        return mWidth;
    }

    /**
     * @return int : View type
     * @brief: Function returns the Height value.
     */
    public int getHeight() {
        return mHeight;
    }
    /**
     * @param layoutInflater : LayoutInflater object that can be used to inflate any views fragment
     * @param viewGroup      : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     * @brief Method invokes when view is created.
     */

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup) {
        TraceLog.entryLog();
        View tripAWidgetFragmentView = layoutInflater.inflate(R.layout.fragment_trip_widget,
            viewGroup, false);
        mView = tripAWidgetFragmentView;
        mLayoutChangeListener = (View v, int left, int top, int right, int bottom, int oldLeft, int oldTop,
                                 int oldRight, int oldBottom) -> {
            int height = bottom - top;
            int width = right - left;
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_FRAGMENT_WIDTH_HEIGHT,
                new Integer[]{width, height});
            if (height > 0 && width > 0) {
                boolean widthChanged = (right - left) != (oldRight - oldLeft);
                boolean heightChanged = (bottom - top) != (oldBottom - oldTop);
                if (widthChanged || heightChanged) {
                    mWidth = width;
                    mHeight = height;
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "TripAmWidth = [" + mWidth + "], mHeight = [" + mHeight + "]");
                    if (mData.ismTripLoadStatus()) {
                        if (mTripLoaded) {
                            refreshFragment();
                        } else {
                            addBaseFragment();
                        }
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_SERVICE_NOT_CONNECTED);
                    }
                }
            }
        };
        mView.addOnLayoutChangeListener(mLayoutChangeListener);
        mLoadingText = tripAWidgetFragmentView.findViewById(R.id.loading_text_media_widget);
        mTripDetailView = tripAWidgetFragmentView.findViewById(R.id.frame_layout_trip_widget_fragment);
        showProgressBar(true);
        if (getContext() != null) {
            mTripAWidgetPresenter.initialize(getContext());
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "onCreateView: getContext is null");
        }
        mTripLoadTimer.start();
        TraceLog.exitLog();
        return tripAWidgetFragmentView;
    }


    /**
     * @brief Invoke when activity Resumed.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onDestroyView method
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mTripAWidgetPresenter.unInitializeService(getContext());
        mView.removeOnLayoutChangeListener(mLayoutChangeListener);
        mTripAWidgetPresenter = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add TripAWidgetDetailFragment to the view.
     */
    @Override
    public void addBaseFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "TripA TripLoad value:" + mTripLoaded);

        if (!mTripLoaded && getContext() != null) {
            mTripLoadTimer.stop();
            mTripLoaded = true;
            if (isAdded()) {
                Fragment fragment = new TripAWidgetDetailFragment();
                FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.frame_layout_trip_widget_fragment, fragment, null);
                transaction.commitAllowingStateLoss();
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_FRAG_NOT_ATTACHED);
            }
            showProgressBar(false);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GET_CONTEXT_NULL_TRIP_LOAD_VALUE, mTripLoaded);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reload the fragment
     */
    private void refreshFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
            "A refreshFragment called");
        Fragment fragment = new TripAWidgetDetailFragment();
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.frame_layout_trip_widget_fragment, fragment, null);
        transaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called when FullScreen Icon is clicked from widget.
     */
    @Override
    public void onFullScreenMode() {
        super.onFullScreenMode();
        if (getContext() != null) {
            Intent intent = getContext().getPackageManager()
                .getLaunchIntentForPackage(VehicleHmiConstants.VEHICLE_PACKAGE_NAME);
            intent.putExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS,
                VehicleHmiConstants.ShortcutPageId.TRIP_A_DETAIL_PAGE);
            startActivity(intent);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getContext is null");
        }
    }

    /**
     * @return boolean :
     * @brief This method give the status of widget to support Full Screen
     */
    @Override
    public boolean isFullScreenSupported() {
        return true;
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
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
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        super.onDetach();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @param isVisible : to toggle visibility of progress bar
     * @brief To show progress bar
     */
    private void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (isVisible) {
                mLoadingText.setVisibility(View.VISIBLE);
                mTripDetailView.setVisibility(View.GONE);
            } else {
                mLoadingText.setVisibility(View.GONE);
                mTripDetailView.setVisibility(View.VISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

}