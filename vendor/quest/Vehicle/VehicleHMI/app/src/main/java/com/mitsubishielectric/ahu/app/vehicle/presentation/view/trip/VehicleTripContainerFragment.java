/**
 * @file VehicleTripContainerFragment.java
 * @brief VehicleTripContainerFragment switches the fragments between VehicleTripListFragment
 * and VehicleTripDetailFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripContainerPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief VehicleTripContainerFragment switches the fragments between VehicleTripListFragment
 *        and VehicleTripDetailFragment.
 */
public class VehicleTripContainerFragment extends Fragment implements IBasePager,
        IVehicleTripContainerView, IRootUpdater {

    /**
     * Instance of VehicleTripContainerPresenter
     */
    private VehicleTripContainerPresenter mVehicleTripContainerPresenter;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of Frame Layout
     */
    private FrameLayout mFrameLayout;

    private Data mData = Data.getInstance();


    /**
     * Instance of the handler
     */
    private Handler mHandler = new Handler();

    /**
     * Variable for View
     */
    private View mVehicleTripContainerFragmentView;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

    /**
     * Variable of FrameLayout.
     */
    private FrameLayout mMainFramelayout;

    /**
     * @brief Method invokes when fragment is created
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        entryLog();
        super.onCreate(savedInstanceState);
        exitLog();
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleMainFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        // View to inflate the layout for this fragment
        mVehicleTripContainerFragmentView = inflater.inflate(
                R.layout.fragment_vehicle_trip_container, container, false);
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mMainFramelayout = mVehicleTripContainerFragmentView
                    .findViewById(R.id.frame_layout_trip_main_container);
        }
        mVehicleTripContainerPresenter.loadTripView();
        exitLog();

        return mVehicleTripContainerFragmentView;
    }

    /**
     * @brief Method invokes when view is created.
     * @param view  Contain the view
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mFrameLayout = view.findViewById(R.id.frame_layout_trip_container);
    }

    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        entryLog();
        super.onResume();
        if (null != getActivity()) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (null != fragment) {
                if (((VehicleMainFragment) fragment).getTabPositionArray()[0]
                        == ((VehicleMainFragment) fragment).getCurrentTabPosition()) {
                    Data.getInstance().setSelectedSettingsTab(false);
                    Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID);
                    Data.getInstance().setSelectedTabPosition((((VehicleMainFragment) fragment)
                            .getCurrentTabPosition()));
                }
            }
        }
        mFrameLayout.setVisibility(View.VISIBLE);
        mVehicleTripContainerPresenter.startObserver();
        exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment
     */
    @Override
    public void onPause() {
        entryLog();
        mFrameLayout.setVisibility(View.INVISIBLE);
        mVehicleTripContainerPresenter.stopObserver();
        super.onPause();
        exitLog();
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        entryLog();
        TraceLog.log("ScreenSize : " + mScreenSize.getData());
        Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID);
        switch (mScreenSize.getData()) {
            case CommonControlConstants.ScreenSize.SEVEN_INCH:
                int activeScreen = mVehicleTripContainerPresenter.getActiveScreen();
                if (activeScreen == VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW) {
                    hideViewPagerTab(true);
                } else if (activeScreen == VehicleHmiConstants.TripViewId.TRIP_DETAIL_VIEW) {
                    hideViewPagerTab(false);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "onPageSelected: Unknown TripViewId");
                }
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_PAGE_SELECTED, "Page Selected");
                break;
            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                hideViewPagerTab(true);
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_PAGE_UNSELECTED, "Page Unselected");
        exitLog();
    }

    /**
     * @brief Method to change the view to VehicleTripDetailFragment.
     */
    /**
     * @brief Method to change the view to VehicleTripDetailFragment.
     */
    @Override
    public void updateTripDetailsView() {
        entryLog();
        TraceLog.log("updateTripDetailsView : " + mScreenSize.getData());
        switch (mScreenSize.getData()) {
            case CommonControlConstants.ScreenSize.SEVEN_INCH:
                setDetailViewForGen1();
                break;
            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                if (mMainFramelayout != null) {
                    if (mData.ismIsDatilViewId()) {
                        mMainFramelayout.setVisibility(View.GONE);
                        setDetailViewForGen2FullScreen();
                    } else {
                        mMainFramelayout.setVisibility(View.VISIBLE);
                        setDetailViewForGen2();
                    }
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MAIN_FRAME_LAYOUT_NOT_INITIALIZED);
                }
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method to set the Detail trip page for Gen2 device
     */
    private void setDetailViewForGen1() {
        Fragment fragment = new VehicleTripDetailFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_trip_container, fragment)
                .commitAllowingStateLoss();
        holdTillTransaction();
        if (mFrameLayout != null) {
            mFrameLayout.setVisibility(View.GONE);
        }
        hideViewPagerTab(false);
    }

    /**
     * @brief Method to set the Detail trip page for Gen2 device
     */
    private void setDetailViewForGen2() {
        Fragment fragment = new VehicleTripDetailContainerFragment();
        FragmentTransaction detailContainerfragmentTransaction =
                getFragmentManager().beginTransaction();
        detailContainerfragmentTransaction.replace(
                R.id.frame_layout_trip_detail_container, fragment)
                .commitAllowingStateLoss();

    }

    /**
     * @brief Method to set the Detail full screen for Gen2 device
     */
    private void setDetailViewForGen2FullScreen() {
        Fragment fragment = new VehicleTripDetailFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_trip_detail_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
    }


    /**
     * @brief Method to change the view to VehicleTripListFragment.
     */
    @Override
    public void updateTripListView() {
        entryLog();
        TraceLog.log("updateTripListView : " + mScreenSize.getData());
        Fragment fragment = new VehicleTripListFragment();
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager != null) {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            switch (mScreenSize.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    fragmentTransaction.replace(R.id.frame_layout_trip_container, fragment)
                            .commitAllowingStateLoss();
                    hideViewPagerTab(true);
                    holdTillTransaction();
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                    fragmentTransaction.replace(R.id.frame_layout_trip_main_container, fragment)
                            .commitAllowingStateLoss();
                    hideViewPagerTab(true);
                    holdTillTransaction();
                    break;
                default:
                    break;
            }
        }
        exitLog();
    }


    /**
     * @brief Method to update last mode.
     */
    public void updateToLastMode() {

        mVehicleTripContainerPresenter.resetToMain();
        mVehicleTripContainerPresenter.loadTripView();
    }

    /**
     * @brief Method to load shortcut page.
     * @param tripId : Trip page id.
     */
    public void loadTripShortcutPage(int tripId) {
        mVehicleTripContainerPresenter.updateTripShortcutDetails(tripId);
        mVehicleTripContainerPresenter.loadTripView();
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mVehicleTripContainerPresenter =
                new VehicleTripContainerPresenter(this);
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
     * @brief Method to show/hide Vehicle tab
     * @param showHide : Flag to show/hide the tab
     */
    private void hideViewPagerTab(boolean showHide) {
        entryLog();
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity is null");
        }
        exitLog();
    }

    /**
     * @brief Method to visibility of the layout
     */
    private void holdTillTransaction() {
        mHandler.postDelayed(() -> mFrameLayout.setVisibility(View.VISIBLE), 300);
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        mVehicleTripContainerPresenter = null;
        mLoggerInstance = null;
        super.onDestroy();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mHandler.removeCallbacksAndMessages(null);
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        TraceLog.exitLog();
    }

}
