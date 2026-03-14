/**
 * @file VehicleMainFragment.java
 * @brief VehicleMainFragment loads the Fragments like Trip, Control, Camera and Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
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
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;

import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.FcaAppInfo;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.VehicleMainPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.fcaapp.VehicleFcaContainerFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.TrailerSurroundSettingsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.VehicleSettingsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.VehicleTripContainerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TabId;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleMainFragment loads the Fragments like Trip, Control, Camera and Settings.
 */
public class VehicleMainFragment extends Fragment implements IVehicleMainView,
        MultiPagerFragment.IPageChangeListener, IRootUpdater, VehicleControlsFragment.SettingsShortcutClickListener,
        MultiPagerFragment.IMultiPagerAddListener {


    /**
     * VehicleMainPresenter instance
     */
    private VehicleMainPresenter mVehicleMainPresenter =
            new VehicleMainPresenter(this);

    /**
     * Pager fragment instance for Tab-View creation
     */
    private MultiPagerFragment mPageGroupViewFragment;

    /**
     * Array to keep the fragments for Pager
     */
    private ArrayList<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * Instance of VehicleTripContainerFragment.
     */
    private VehicleTripContainerFragment mVehicleTripContainerFragment;

    /**
     * Instance of VehicleFcaContainerFragment.
     */
    private ArrayList<VehicleFcaContainerFragment> mVehicleFcaContainerFragmentList;

    /**
     * Instance of VehicleControlsFragment.
     */
    private VehicleControlsFragment mVehicleControlsFragment;

    /**
     * Instance of VehicleCameraContainerFragment.
     */
    private VehicleCameraContainerFragment mVehicleCameraContainerFragment;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of the handler
     */

    private VehicleMainFragmentHandler mHandler = new VehicleMainFragmentHandler();

    /**
     * Instance of VehicleSettingsFragment.
     */
    private VehicleSettingsFragment mVehicleSettingsFragment;

    /**
     * Variable to store setting tab index.
     */
    private int mSettingTabIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store Trip tab index.
     */
    private int mTripTabIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store Controls tab index.
     */
    private int mControlsTabIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store Camera tab index.
     */
    private int mCameraTabIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Boolean variable to store VehicleHmi status.
     */
    private boolean mVehicleHmiStatus = false;

    /**
     * Variable to hold pager view
     */
    private FrameLayout mPagerView;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * Activity instance.
     */
    private Activity mActivity = null;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @brief Invokes when fragment is created.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivity = getActivity();
    }

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleMainFragmentView.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF onCreateView");
        // View to inflate the layout for this fragment
        mData.setmIsRearCameraOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mPageGroupViewFragment = new MultiPagerFragment();
        mVehicleControlsFragment = new VehicleControlsFragment();
        mVehicleControlsFragment.setSettingsClickListener(this);
        mVehicleSettingsFragment = new VehicleSettingsFragment();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

        View vehicleMainFragmentView = inflater.inflate(R.layout.fragment_vehicle_main,
                container, false);
        mPagerView = vehicleMainFragmentView.findViewById(R.id.frame_layout_pgv_holder);
        mPagerView.setVisibility(View.INVISIBLE);
        addPageChangeListener();
        TraceLog.exitLog();
        return vehicleMainFragmentView;
    }

    /**
     * @brief Method to invoke onResume fragment
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-onResume");
        mVehicleHmiStatus = true;
        mVehicleMainPresenter.startObserver();
        initialize();
        initializeTuneKnob();
        if (mSettingTabIndex == getCurrentTabPosition()) {
            ExternalInputKeyServiceInterfaceManager.getInstance().setPageSelected(VsmServiceInterfaceConstants
                    .TabId.SETTINGS_TAB_ID);
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMF-onResume");
        TraceLog.exitLog();
    }

    @Override
    public void onStart() {
        super.onStart();
        TraceLog.log(Log.WARN, "VehicleMainFragment:", "VMF onStart()");
    }

    /**
     * @brief Method to invoke onPause fragment
     */
    @Override
    public void onPause() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-onPause");
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, "VMF-onPause");
        mVehicleHmiStatus = false;
        mVehicleMainPresenter.hideIgnOffPopup();
        unsubcribeTuneKnob();
        mVehicleMainPresenter.stopObserver();
        mData.setSelectedSettingsTab(false);
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            Log.d(VehicleHmiConstants.TAG, "onPause handler called");
            if (mVehicleSettingsFragment != null && mVehicleSettingsFragment.isAdded()) {
                mVehicleSettingsFragment.hidePopup();
            } else {
                Log.d(VehicleHmiConstants.TAG, "mVehicleSettingsFragment is null");
            }
        }, 300);

        if (mVehicleSettingsFragment != null && mVehicleSettingsFragment.isAdded()) {
            mVehicleSettingsFragment.cancelClockHandler();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGS_FRAGMENT_NULL,
                    "mVehicleSettingsFragment is null");
        }
        ExternalInputKeyServiceInterfaceManager.getInstance().setPageSelected(VehicleHmiConstants.VALUE_INVALID);
        super.onPause();
    }

    @Override
    public void onStop() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleMainFragment onStop()");
        super.onStop();
    }

    /**
     * @brief Method will update the tabs in the Control fragment
     */
    @Override
    public void updateControlTabs() {
        TraceLog.entryLog();
        if (mVehicleControlsFragment != null && mVehicleControlsFragment.isAdded()) {
            mVehicleControlsFragment.updateControlTabItems();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_CONTROL_TAB,
                    "mVehicleControlsFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To initialize the VehicleMainPresenter class
     */
    private void initialize() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF initialize");
        mVehicleMainPresenter.initialize(getActivity().getApplicationContext());
    }

    /**
     * @brief To initialize the VehicleMainPresenter class for TuneKnob
     */
    public void initializeTuneKnob() {
        mVehicleMainPresenter.initializeTuneknob(getActivity().getApplicationContext());
    }

    /**
     * @brief To initialize the VehicleMainPresenter class for TuneKnob
     */
    public void unsubcribeTuneKnob() {
        mVehicleMainPresenter.unSubscribeExternalKeyPress();

    }

    /**
     * @param tabList : List of Tabs that need to added in VehicleMainFragment.
     * @brief Method will update the tabs in the main fragment
     */
    @Override
    public void updateTabs(ArrayList<Integer> tabList) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-updateTabs");
        if (mLoggerInstance == null) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        }
        PagerFragment pagerFragment;
        if (mVehicleMainPresenter == null) {
            mVehicleMainPresenter = new VehicleMainPresenter(this);
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CAMERA_TAB_UPDATE, tabList.contains(TabId.CAMERA_TAB_ID));
        if (mPageGroupViewFragment != null
                && mPageGroupViewFragment.getCurrentPageIndex()
                == CommonControlConstants.INVALID_PAGE) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-loadTabItems" + tabList);
            loadTabItems(tabList);
        } else {
            String lstPackageName = mData.getLastActivityName();
            String topActivityName = mData.getTopActivityName();
            if (null != lstPackageName && !lstPackageName
                    .equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
                if (null != topActivityName && !topActivityName
                        .equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
                    showHideMediaTab(true);
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VMF lstPackageName: " + lstPackageName
                            + ",topActivityName: " + topActivityName
                            + "vehicle: " + mVehicleMainPresenter.getVehicleModel());
                    if (topActivityName.equals(VehicleHmiConstants.VEHICLE_PACKAGE_NAME)) {
                        // Contains only settings tab
                        if (mPagerFragments != null) {
                            if ((mVehicleMainPresenter.getVehicleModel() == VsmServiceInterfaceConstants
                                    .VehicleModel.RU)
                                    && (mPagerFragments.size() == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                                mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
                                mData.setSelectedSettingsTab(true);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mPagerFragments is null");
                        }
                    }
                }
            }
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED);

        }
        if (mPagerView != null && !mData.ismIsOpenedFromTripWidget()) {
            mPagerView.setVisibility(View.VISIBLE);
        }
        if (mPagerFragments != null) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-setTabNo" + mPagerFragments.size());
            mVehicleMainPresenter.setTabNo(mPagerFragments.size());
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "setTabNo else "
                    + "- mPagerFragments is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param tabList : List of Tabs that need to added in VehicleMainFragment.
     * @brief Method will load  the tabs in the main fragment
     */
    private void loadTabItems(ArrayList<Integer> tabList) {

        PagerFragment pagerFragment;
        int tabIndex = VehicleHmiConstants.INITIAL_TAB_INDEX;


        if (tabList.contains(TabId.CAMERA_TAB_ID)) {
            mVehicleCameraContainerFragment = new VehicleCameraContainerFragment();
            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(), UiResourceConstant.TAB_CAMERA));
            pagerFragment.setFragment(mVehicleCameraContainerFragment);
            mPagerFragments.add(tabIndex, pagerFragment);
            mCameraTabIndex = tabIndex;
            tabIndex++;
        }

        if (tabList.contains(TabId.TRIP_TAB_ID)) {
            mVehicleTripContainerFragment = new VehicleTripContainerFragment();
            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(),
                            UiResourceConstant.TAB_TRIP));
            pagerFragment.setFragment(mVehicleTripContainerFragment);
            if (mData.ismTripLoadStatus()) {
                mVehicleTripContainerFragment.updateToLastMode();
                mData.setmIsTripTabSelected(false);
            }
            mPagerFragments.add(tabIndex, pagerFragment);
            mTripTabIndex = tabIndex;
            tabIndex++;
        }
        Log.d("HMI_APP", "updateTabs EvTab :" + mData.getEvTabAvailable());
        ArrayList<FcaAppInfo> fcaAppInfoList = mVehicleMainPresenter.getFcaTabAvailability();
        if (fcaAppInfoList != null
                && fcaAppInfoList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {

            mVehicleFcaContainerFragmentList = new ArrayList<>();
            mVehicleFcaContainerFragmentList.add(new VehicleFcaContainerFragment());
            mVehicleFcaContainerFragmentList.add(new VehicleFcaContainerFragment());
            mVehicleFcaContainerFragmentList.add(new VehicleFcaContainerFragment());

            for (int i = 0; i < fcaAppInfoList.size() && i < VehicleHmiConstants.FIFTH_INDEX; i++) {
                pagerFragment = new PagerFragment();
                pagerFragment
                        .setFragmentTabName(fcaAppInfoList.get(i).getTabName());
                pagerFragment.setFragment(mVehicleFcaContainerFragmentList.get(i));
                mVehicleFcaContainerFragmentList.get(i).loadSecondPartyApp(fcaAppInfoList.get(i));
                mPagerFragments.add(tabIndex, pagerFragment);
                tabIndex++;
                mData.setEvTabAvailable(true);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Fca app NA");
        }
        if (tabList.contains(TabId.CONTROLS_TAB_ID)) {
            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(),
                            UiResourceConstant.TAB_CONTROLS));
            pagerFragment.setFragment(mVehicleControlsFragment);
            mPagerFragments.add(tabIndex, pagerFragment);
            mControlsTabIndex = tabIndex;
            tabIndex++;
        }

        if (tabList.contains(TabId.SETTINGS_TAB_ID)) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-SETTINGS_TAB_ID");
            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(),
                            UiResourceConstant.TAB_SETTINGS));
            pagerFragment.setFragment(mVehicleSettingsFragment);
            mPagerFragments.add(tabIndex, pagerFragment);
            mSettingTabIndex = tabIndex;
        }

        mPageGroupViewFragment.setPagerFragments(mPagerFragments);

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "value-"
                + mData.getmLoadTripSettingExtraValu());
        TraceLog.log(Log.INFO, "vehicleMainFragment:", "ThemeModeChanged: "
                + Data.getInstance().getIsThemeModeChanged() + "Tab Pos: "
                + Data.getInstance().getSelectedTabPosition());
        if (Data.getInstance().getIsThemeModeChanged()
                && VehicleTripPropertyPool.getInstance().getObservable(VehicleHmiConstants.ScreenPropertyId
                .SCREEN_SIZE).getData() != CommonControlConstants.ScreenSize.SEVEN_INCH
                && Data.getInstance().getSelectedTabPosition() != VehicleHmiConstants.INVALID_INT_VALUE) {
            if (mTripTabIndex == Data.getInstance().getSelectedTabPosition()) {
                loadTripTab();
            } else if (mCameraTabIndex == Data.getInstance().getSelectedTabPosition()) {
                loadCameraTab();
            } else if (mControlsTabIndex == Data.getInstance().getSelectedTabPosition()) {
                loadControlTab();
            } else if (mSettingTabIndex == Data.getInstance().getSelectedTabPosition()) {
                loadSettingsTab();
            } else {
                TraceLog.log(Log.INFO, "vehicleMainFragment:", "else in auto tab swipe");
            }
        } else if (Data.getInstance().getmIsClockSettingsSelected()) {
            int workingCondition = mVehicleMainPresenter.getIgnStatus();
            if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                Data.getInstance().setmIsClockSettingsSelected(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            }
            mData.setSelectedSettingsTab(true);
            mPageGroupViewFragment.switchTab(mSettingTabIndex);
            mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                .TRIP_A_DETAIL_PAGE || mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants
                .ShortcutPageId.TRIP_B_DETAIL_PAGE) {
            loadTripTab();
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants
                .ShortcutPageId.SETTING_MAIN_LIST) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-loadSettingsTab");
            loadSettingsTab();
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                .VEHICLE_CAMERA_TAB) {
            loadCameraTab();
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                .VEHICLE_CONTROL_TAB) {
            loadControlTab();
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants
                .ShortcutPageId.SETTING_MY_PROFILE_DETAIL_PAGE
                || mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants
                .ShortcutPageId.SETTING_NOTIFICATION_PAGE) {
            int workingCondition = mVehicleMainPresenter.getIgnStatus();
            if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                mData.setmLastUpdatedtabABoolean(VehicleHmiConstants
                        .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
            }
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF- loadTabItems"
                    + " mSettingTabIndex : " + mSettingTabIndex);
            mData.setSelectedSettingsTab(true);
            mPageGroupViewFragment.switchTab(mSettingTabIndex);
            mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
        } else if (mData.getmLoadTripListExtraValue() || mData.ismLoadEvTab()) {
            mData.setSelectedSettingsTab(false);
            mPageGroupViewFragment.switchTab(mTripTabIndex);
            mVehicleMainPresenter.updateLastMode(mTripTabIndex);
            mVehicleMainPresenter.updateSelectedPage(TabId.TRIP_TAB_ID);
        } else {
            if (Data.getInstance().getIsThemeModeChanged()
                    && Data.getInstance().getSelectedTabPosition()
                    == VehicleHmiConstants.INVALID_INT_VALUE) {
                Data.getInstance().setIsThemeModeChanged(false);
            }
            int lastModePosition = mVehicleMainPresenter.getLastModeStatus();
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF- loadTabItems"
                    + " lastModePosition : " + lastModePosition);
            if (lastModePosition != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.switchTab(lastModePosition);
                mVehicleMainPresenter.updateLastMode(lastModePosition);
                if ((mVehicleMainPresenter.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU)
                        && (mPagerFragments.size() == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
                    mData.setSelectedSettingsTab(true);
                } else {
                    mVehicleMainPresenter.updateSelectedPage(getTabIdFromIndex(lastModePosition));
                }
                if (lastModePosition == mSettingTabIndex) {
                    mData.setSelectedSettingsTab(true);
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-default loadTabItems"
                        + " mSettingTabIndex : " + mSettingTabIndex);
                mData.setSelectedSettingsTab(true);
                mPageGroupViewFragment.switchTab(mSettingTabIndex);
                mVehicleMainPresenter.updateLastMode(mSettingTabIndex);
                mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
            }
        }
        double dimension = getResources().getDimension(R.dimen.tab_highlight_width);
        double metrics = getResources().getDisplayMetrics().density;
        double result = dimension / metrics;
        mPageGroupViewFragment.setTabHighlightWidth((int) result);
        if (!getActivity().isFinishing()) {
            getChildFragmentManager().beginTransaction().add(R.id.frame_layout_pgv_holder,
                    mPageGroupViewFragment).commitAllowingStateLoss();
            getChildFragmentManager().executePendingTransactions();
        } else {
            Log.d("HMI_APP", "updateTabs multi pager is not added");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED);
        }

    }

    /**
     * @brief Method to convert tab index to tab id.
     * @param position : Tab index
     * @return Int : Returns tab id.
     */
    private int getTabIdFromIndex(int position) {
        int selectedTab;
        if (position == mTripTabIndex) {
            selectedTab = TabId.TRIP_TAB_ID;
        } else if (position == mCameraTabIndex) {
            selectedTab = TabId.CAMERA_TAB_ID;
        } else if (position == mControlsTabIndex) {
            selectedTab = TabId.CONTROLS_TAB_ID;
        } else if (position == mSettingTabIndex) {
            selectedTab = TabId.SETTINGS_TAB_ID;
        } else {
            selectedTab = VehicleHmiConstants.INVALID_INT_VALUE;
        }
        return selectedTab;
    }

    /**
     * @brief : This method is used to load trip tab.
     */
    private void loadTripTab() {
        mData.setmIsOpenedFromTripWidget(true);
        mData.setSelectedSettingsTab(false);
        mPageGroupViewFragment.switchTab(mTripTabIndex);
        mVehicleMainPresenter.updateLastMode(mTripTabIndex);
        mVehicleMainPresenter.updateSelectedPage(TabId.TRIP_TAB_ID);
    }

    /**
     * @brief : This method is used to load camera tab.
     */
    private void loadCameraTab() {
        mData.setSelectedSettingsTab(false);
        mPageGroupViewFragment.switchTab(mCameraTabIndex);
        mVehicleMainPresenter.updateLastMode(mCameraTabIndex);
        mVehicleMainPresenter.updateSelectedPage(TabId.CAMERA_TAB_ID);
    }

    /**
     * @brief : This method is used to load control tab.
     */
    private void loadControlTab() {
        mData.setSelectedSettingsTab(false);
        mPageGroupViewFragment.switchTab(mControlsTabIndex);
        mVehicleMainPresenter.updateLastMode(mControlsTabIndex);
        mVehicleMainPresenter.updateSelectedPage(TabId.CONTROLS_TAB_ID);
    }

    /**
     * @brief : This method is used to load settings tab.
     */
    private void loadSettingsTab() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF-Main loadSettingsTab"
                + " loadSettingsTab : " + mSettingTabIndex);
        mData.setSelectedSettingsTab(true);
        mPageGroupViewFragment.switchTab(mSettingTabIndex);
        mVehicleMainPresenter.updateLastMode(mSettingTabIndex);
        mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
    }

    /**
     * @brief Method to add page change listener.
     */
    private void addPageChangeListener() {
        mPageGroupViewFragment.addOnPageChangeListener(this);
    }


    public int getLastMode() {
        return mVehicleMainPresenter.getLastModeStatus();
    }

    /**
     * @brief Method to update the last mode according to last action.
     */
    public void updateLastMode() {
        if (!mData.getmIsRearCameraOpened()) {
            if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mCameraTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_CAMERA));
            }

            if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mTripTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_TRIP));
            }
            int adjacentIndex;
            if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE
                    && mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mTripTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mCameraTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mTripTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else {
                adjacentIndex = VehicleHmiConstants.DEFAULT_INT_VALUE;
            }
            ArrayList<FcaAppInfo> fcaAppInfoList = mVehicleMainPresenter.getFcaTabAvailability();
            if (fcaAppInfoList != null
                    && fcaAppInfoList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                for (int i = 0; i < fcaAppInfoList.size()
                        && i < VehicleHmiConstants.FIFTH_INDEX; i++) {
                    mPageGroupViewFragment.setTabTitleAt(i + adjacentIndex,
                            fcaAppInfoList.get(i).getTabName());
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Fca app NA");
            }
            if (mControlsTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mControlsTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_CONTROLS));
            }
            if (mSettingTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mSettingTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_SETTINGS));
            }
            int tabIndex = mVehicleMainPresenter.getLastModeStatus();
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "TabIndex:" + tabIndex);
            if (!mPageGroupViewFragment.getTabTitleAt(tabIndex).equals(Util.getStringResource(getContext(),
                    UiResourceConstant.TAB_TRIP))) {
                mPageGroupViewFragment.switchTab(tabIndex);
                mVehicleSettingsFragment.updateToLastMode();
            } else {
                mPageGroupViewFragment.switchTab(mTripTabIndex);
                if (mVehicleTripContainerFragment != null
                        && mVehicleTripContainerFragment.isAdded()) {
                    mData.setmIsTripTabSelected(false);
                    mVehicleTripContainerFragment.updateToLastMode();
                } else {
                    mData.setmIsTripTabSelected(true);
                }
                mVehicleSettingsFragment.updateToLastMode();
            }
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "updateLastMode "
                    + "tabIndex : " + tabIndex + "mSettingTabIndex : " + mSettingTabIndex);
            int lastMode = mVehicleMainPresenter.getLastModeStatus();
            if (lastMode == mSettingTabIndex) {
                mVehicleMainPresenter.settingTabSelected();
            }
        } else {
            if (!(mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
                mData.setmIsRearCameraOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            }
        }
    }

    /**
     * @param position : Last mode position
     * @return relative position index
     * @brief Method to get the Tab Index
     */
    private int getTabIndex(int position) {
        int returnPosition;
        int fcaAppListSize = mVehicleMainPresenter.getFcaTabAvailability().size();
        List<Integer> availableTabs = mVehicleMainPresenter.getAvailableTabList();
        if (fcaAppListSize > VehicleHmiConstants.DEFAULT_INT_VALUE && position <= fcaAppListSize) {
            returnPosition = position;
        } else {
            if (availableTabs != null) {
                if (position == VsmServiceInterfaceConstants.TabId.CAMERA_TAB_ID && availableTabs
                        .contains(VsmServiceInterfaceConstants.TabId.CAMERA_TAB_ID)) {
                    returnPosition = TabId.CAMERA_TAB_ID;
                } else if (position == VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID && !availableTabs
                        .contains(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID) && availableTabs
                        .contains(TabId.CAMERA_TAB_ID)) {
                    returnPosition = VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID;
                } else if (position == VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID && !availableTabs
                        .contains(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID) && !availableTabs
                        .contains(TabId.CONTROLS_TAB_ID)) {
                    returnPosition = fcaAppListSize + VehicleHmiConstants.TabPosition
                            .SETTINGS_WITHOUT_CONTROL_AND_TRIP;
                } else if (position == TabId.CONTROLS_TAB_ID && availableTabs
                        .contains(TabId.CONTROLS_TAB_ID) && availableTabs
                        .contains(TabId.TRIP_TAB_ID)) {
                    returnPosition = fcaAppListSize + TabId.CONTROLS_TAB_ID;
                } else if (position == TabId.CONTROLS_TAB_ID && !availableTabs
                        .contains(TabId.CONTROLS_TAB_ID) && !availableTabs
                        .contains(TabId.TRIP_TAB_ID)) {
                    returnPosition = fcaAppListSize + VehicleHmiConstants.TabPosition
                            .SETTINGS_WITHOUT_CONTROL_AND_TRIP;
                } else if (position == TabId.SETTINGS_TAB_ID && !availableTabs
                        .contains(TabId.CONTROLS_TAB_ID) && !availableTabs
                        .contains(TabId.TRIP_TAB_ID)) {
                    returnPosition = fcaAppListSize + VehicleHmiConstants.TabPosition
                            .SETTINGS_WITHOUT_CONTROL_AND_TRIP;
                } else {
                    returnPosition = fcaAppListSize + TabId.SETTINGS_TAB_ID;
                }
            } else {
                returnPosition = fcaAppListSize + TabId.SETTINGS_TAB_ID;
            }
        }
        TraceLog.log(Log.INFO, "VehicleMainFragment", "getTabIndex()::getting Position:"
                + position);
        TraceLog.log(Log.INFO, "VehicleMainFragment", "getTabIndex()::Returned Position:"
                + returnPosition);
        return returnPosition;
    }

    /**
     * @brief Method to load Clock and Date setting.
     */
    public void loadClockAndDateSetting() {
        if (mPageGroupViewFragment.getCurrentPageIndex() == mTripTabIndex) {
            VehicleSettingsPropertyPool.getInstance()
                    .setmPreviousScreenId(VehicleHmiConstants.PreviousPageId.TRIP_MAIN_LIST);
        } else if (mPageGroupViewFragment.getCurrentPageIndex() == mControlsTabIndex) {
            VehicleSettingsPropertyPool.getInstance()
                    .setmPreviousScreenId(VehicleHmiConstants.PreviousPageId.CONTROL_MAIN_LIST);
        } else {
            VehicleSettingsPropertyPool.getInstance()
                    .setmPreviousScreenId(VehicleHmiConstants.PreviousPageId.SETTING_MAIN_LIST);
        }
        mPageGroupViewFragment.switchTab(mSettingTabIndex);
        int workingCondition = mVehicleMainPresenter.getIgnStatus();
        if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            Data.getInstance().setmIsClockSettingsSelected(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            mVehicleMainPresenter.settingTabSelected();
            mVehicleSettingsFragment.updateToLastMode();
        } else {
            mVehicleSettingsFragment.loadClockAndDateSetting();
        }
    }

    /**
     * @param shortCutPageId : setting or trip page id.
     * @brief Method to load shortcut trip and setting shortcut.
     */
    public void loadShortcutPage(int shortCutPageId) {
        TraceLog.entryLog();
        switch (shortCutPageId) {
            case VehicleHmiConstants.ShortcutPageId.TRIP_A_DETAIL_PAGE:
                mPagerView.setVisibility(View.INVISIBLE);
                mData.setmIsOpenedFromTripWidget(true);
                mPageGroupViewFragment.switchTab(mTripTabIndex);
                if (mVehicleTripContainerFragment != null
                        && mVehicleTripContainerFragment.isAdded()) {
                    mVehicleTripContainerFragment.loadTripShortcutPage(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
                }
                mVehicleSettingsFragment.updateToLastMode();
                mData.setSelectedSettingsTab(false);
                break;
            case VehicleHmiConstants.ShortcutPageId.TRIP_B_DETAIL_PAGE:
                mPagerView.setVisibility(View.INVISIBLE);
                mData.setmIsOpenedFromTripWidget(true);
                mPageGroupViewFragment.switchTab(mTripTabIndex);
                if (mVehicleTripContainerFragment != null
                        && mVehicleTripContainerFragment.isAdded()) {
                    mVehicleTripContainerFragment.loadTripShortcutPage(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
                }
                mVehicleSettingsFragment.updateToLastMode();
                mData.setSelectedSettingsTab(false);
                break;
            case VehicleHmiConstants.ShortcutPageId.SETTING_MAIN_LIST:
                mPageGroupViewFragment.switchTab(mSettingTabIndex);
                mVehicleSettingsFragment.updateToLastMode();
                mVehicleMainPresenter.settingTabSelected();
                mData.setSelectedSettingsTab(true);
                break;
            case VehicleHmiConstants.ShortcutPageId.VEHICLE_CAMERA_TAB:
                mPageGroupViewFragment.switchTab(mCameraTabIndex);
                mVehicleSettingsFragment.updateToLastMode();
                mData.setSelectedSettingsTab(false);
                break;
            case VehicleHmiConstants.ShortcutPageId.TRIP_MAIN_LIST:
                mPageGroupViewFragment.switchTab(mTripTabIndex);
                if (mVehicleTripContainerFragment != null
                        && mVehicleTripContainerFragment.isAdded()) {
                    mVehicleTripContainerFragment.updateToLastMode();
                }
                mVehicleSettingsFragment.updateToLastMode();
                mData.setSelectedSettingsTab(false);
                break;
            case VehicleHmiConstants.ShortcutPageId.EV_TAB:
                mPageGroupViewFragment.switchTab(mTripTabIndex);
                mVehicleSettingsFragment.updateToLastMode();
                break;
            case VehicleHmiConstants.ShortcutPageId.SETTING_MY_PROFILE_DETAIL_PAGE:
                mPageGroupViewFragment.switchTab(mSettingTabIndex);
                int workingCondition = mVehicleMainPresenter.getIgnStatus();
                if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                    mData.setmLoadTripSettingExtraValu(VehicleHmiConstants
                            .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
                    Data.getInstance().setmTabPosition(TabId.INVALID_TAB_ID);
                    mData.setSelectedSettingsTab(true);
                    mVehicleMainPresenter.settingTabSelected();
                    mVehicleSettingsFragment.updateToLastMode();
                } else {
                    mData.setSelectedSettingsTab(true);
                    mVehicleSettingsFragment.loadMyProfileSetting();
                }
                break;
            case VehicleHmiConstants.ShortcutPageId.SETTING_NOTIFICATION_PAGE:
                mPageGroupViewFragment.switchTab(mSettingTabIndex);
                int workingConditionStatus = mVehicleMainPresenter.getIgnStatus();
                if (workingConditionStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                    mData.setmLoadTripSettingExtraValu(VehicleHmiConstants
                            .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
                    Data.getInstance().setmTabPosition(TabId.INVALID_TAB_ID);
                    mData.setSelectedSettingsTab(true);
                    mVehicleMainPresenter.settingTabSelected();
                    mVehicleSettingsFragment.updateToLastMode();
                } else {
                    mData.setSelectedSettingsTab(true);
                    mVehicleSettingsFragment.loadNotificationSetting();
                }
                break;
            case VehicleHmiConstants.ShortcutPageId.VEHICLE_CONTROL_TAB:
                mPageGroupViewFragment.switchTab(mControlsTabIndex);
                mVehicleControlsFragment.updateToLastMode();
                mVehicleSettingsFragment.updateToLastMode();
                mData.setSelectedSettingsTab(false);
                break;
            case VehicleHmiConstants.ShortcutPageId.VEHICLE_SVC_SETTINGS_PAGE:
                pushTrailerSettingsFragment();
                mData.setSelectedSettingsTab(true);
                Data.getInstance().setmTabPosition(TabId.INVALID_TAB_ID);
                break;
            default:
                mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_LOAD_SHORTCUT_INVALID_INDEX);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when module switch done
     */
    public void moduleSwitchIgnPopup() {
        int workingConditionStatus = mVehicleMainPresenter.getIgnStatus();
        if (workingConditionStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            mVehicleMainPresenter.moduleSwitchPopUp();
        }
    }

    /**
     * @brief This method will be invoked when module opened from installed apps
     */
    public void showCancelableIgnOffPopup() {
        int workingConditionStatus = mVehicleMainPresenter.getIgnStatus();
        if (workingConditionStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            mVehicleMainPresenter.showCancelableIgnOffPopup();
        }
    }

    /**
     * @param position : Position of the selected page.
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        mVehicleMainPresenter.updateLastMode(position);
        Data.getInstance().setSelectedTabPosition(position);
        if (position == mSettingTabIndex) {
            mData.setSelectedSettingsTab(true);
            mVehicleMainPresenter.settingTabSelected();
            mVehicleMainPresenter.updateSelectedPage(TabId.SETTINGS_TAB_ID);
        } else if (position == mTripTabIndex) {
            mData.setSelectedSettingsTab(false);
            mVehicleMainPresenter.updateSelectedPage(TabId.TRIP_TAB_ID);
        } else if (position == mCameraTabIndex) {
            mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.CAMERA_TAB_ID);
            mData.setSelectedSettingsTab(false);
            mVehicleMainPresenter.updateSelectedPage(TabId.CAMERA_TAB_ID);
        } else if (position == mControlsTabIndex) {
            mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.CONTROLS_TAB_ID);
            mData.setSelectedSettingsTab(false);
            mVehicleMainPresenter.updateSelectedPage(TabId.CONTROLS_TAB_ID);
        } else {
            mData.setSelectedSettingsTab(true);
            mVehicleMainPresenter.updateSelectedPage(TabId.INVALID_TAB_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VMF onDestroy");
        mPageGroupViewFragment = null;
        mVehicleSettingsFragment = null;
        mVehicleControlsFragment = null;
        mVehicleCameraContainerFragment = null;
        mVehicleTripContainerFragment = null;
        mHandler = null;
        mVehicleFcaContainerFragmentList = null;
        mScreenSize = null;
        mActivity = null;
        mLoggerInstance = null;
        mPagerFragments = null;
        super.onDestroy();
    }

    /**
     * @param outState : object of Bundle
     * @brief Android life cycle function.
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.clear();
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
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        if (!(mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)
                && (isAdded() && mPageGroupViewFragment != null)) {
            mPageGroupViewFragment.updateViewPager();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @param showHide : Flag to show/hide the tab
     * @brief Method to show/hide Vehicle tab
     */
    public void showHideMediaTab(boolean showHide) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, "VehicleMainFragment:", "hideViewPagerTab(): "
                + showHide);
        if (mPageGroupViewFragment != null && mActivity != null) {
            mActivity.runOnUiThread(() -> {
                if (mPageGroupViewFragment != null) {
                    mPageGroupViewFragment.setMultiPagerTabVisibility(showHide);
                    addMargin();
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove service binding.
     */
    public void removeInitialization() {
        TraceLog.log(Log.INFO, "BIND", "VMF removeInitialization called ");
        if (mVehicleMainPresenter != null) {
            mVehicleMainPresenter.stopInitialize();
        }
    }

    /**
     * @brief Method to add margin to main view
     */
    private void addMargin() {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) mPagerView.getLayoutParams();
        params.setMargins((int) getResources().getDimension(R.dimen.zero_dp),
                (int) getResources().getDimension(R.dimen.zero_dp),
                (int) getResources().getDimension(R.dimen.zero_dp),
                (int) getResources().getDimension(R.dimen.zero_dp));
        mPagerView.setLayoutParams(params);

    }


    /**
     * @brief Method to show main fragment view
     */
    public void showMainView() {
        TraceLog.entryLog();
        mPagerView.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @param tabId : Tab id to select
     * @brief Method to switch tab view.
     */
    @Override
    public void switchTab(int tabId) {
        if (tabId == TabId.SETTINGS_TAB_ID) {
            mPageGroupViewFragment.switchTab(mSettingTabIndex);
        } else if (tabId == TabId.TRIP_TAB_ID) {
            mPageGroupViewFragment.switchTab(mTripTabIndex);
        } else if (tabId == TabId.CONTROLS_TAB_ID) {
            mPageGroupViewFragment.switchTab(mControlsTabIndex);
        } else if (tabId == TabId.CAMERA_TAB_ID) {
            mPageGroupViewFragment.switchTab(mCameraTabIndex);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "switchTab: Unknown TabId");
        }
    }

    /**
     * @brief Method to be invoked when Settings control option is clicked
     */
    @Override
    public void onSettingsClicked() {
        switchTab(TabId.SETTINGS_TAB_ID);
    }

    /**
     * @return VehicleHmiStatus : boolean type
     * @brief Method to check VehicleHmi status.
     */
    @Override
    public boolean isVehicleHmiOpen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mVehicleHmiStatus;
    }

    /**
     * @param newConfig : New Configuration.
     * @brief This method is notified when configuration is changed
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mVehicleMainPresenter.setLanguageChange(true);
        ArrayList<FcaAppInfo> fcaAppInfoList = mVehicleMainPresenter.getFcaTabAvailability();
        if (fcaAppInfoList != null
                && fcaAppInfoList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mCameraTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_CAMERA));
            }

            if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                mPageGroupViewFragment.setTabTitleAt(mTripTabIndex,
                        Util.getStringResource(getContext(), UiResourceConstant.TAB_TRIP));
            }
            int adjacentIndex;
            if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE
                    && mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mTripTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mCameraTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
                adjacentIndex = mTripTabIndex + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else {
                adjacentIndex = VehicleHmiConstants.DEFAULT_INT_VALUE;
            }
            if (fcaAppInfoList != null
                    && fcaAppInfoList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                for (int i = 0; i < fcaAppInfoList.size()
                        && i < VehicleHmiConstants.FIFTH_INDEX; i++) {
                    mPageGroupViewFragment.setTabTitleAt(i + adjacentIndex,
                            fcaAppInfoList.get(i).getTabName());
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fca app NA");
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fca app NA");
        }

        if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
            mPageGroupViewFragment.setTabTitleAt(mTripTabIndex,
                    Util.getStringResource(getContext(), UiResourceConstant.TAB_TRIP));
        }
        if (mSettingTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
            mPageGroupViewFragment.setTabTitleAt(mSettingTabIndex,
                    Util.getStringResource(getContext(), UiResourceConstant.TAB_SETTINGS));
        }
        if (mControlsTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
            mPageGroupViewFragment.setTabTitleAt(mControlsTabIndex,
                    Util.getStringResource(getContext(), UiResourceConstant.TAB_CONTROLS));
        }
        if (mCameraTabIndex != VehicleHmiConstants.INVALID_INT_VALUE) {
            mPageGroupViewFragment.setTabTitleAt(mCameraTabIndex,
                    Util.getStringResource(getContext(), UiResourceConstant.TAB_CAMERA));
        }
    }

    /**
     * @param status : boolean type
     * @brief Enable trip tab based on the Status
     */
    @Override
    public void tripEnableStatus(boolean status) {
        TraceLog.entryLog();
        if (mTripTabIndex != VehicleHmiConstants.INVALID_INT_VALUE && mPageGroupViewFragment != null) {
            if (status == VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "tripEnableStatus FALSE");
                mPageGroupViewFragment.switchTab(mSettingTabIndex);
                mPageGroupViewFragment.setTabState(mTripTabIndex, status);
            } else {
                mPageGroupViewFragment.setTabState(mTripTabIndex, status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param status : boolean type
     * @brief Rear Camera Opened Status
     */
    @Override
    public void rearCameraOpened(boolean status) {
        TraceLog.entryLog();

        if (mData.ismIsVehicleOpened()) {
            mData.setmIsRearCameraOpened(status);
        }

        if (mVehicleSettingsFragment != null && mVehicleSettingsFragment.isAdded()) {
            mVehicleSettingsFragment.hidePopup();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGS_FRAGMENT_NULL,
                    "mVehicleSettingsFragment is null");
        }

        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "rearCameraOpened status : "
                + status + " sIsVehicleOpened : " + mData.ismIsVehicleOpened());
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to finish the app
     */
    @Override
    public void closeIgnPopup() {
        TraceLog.entryLog();
        if (null != getActivity()) {
            if (null != mVehicleMainPresenter) {
                mData.setmIsVehicleResumed(false);
                mVehicleMainPresenter.hideIgnOffPopup();
            }
            if (mData.getmTabPosition() < VehicleHmiConstants.DEFAULT_INT_VALUE) {
                removeInitialization();
                getActivity().finish();
            } else if (mData.getmTabPosition() == TabId.CONTROLS_TAB_ID) {
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                mPageGroupViewFragment.switchTab(mControlsTabIndex);
                                mVehicleControlsFragment.updateToLastMode();
                                mVehicleSettingsFragment.updateToLastMode();
                            }
                        });
                    }
                });
                thread.start();
            } else if (mData.getmTabPosition() == TabId.CAMERA_TAB_ID) {
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                mPageGroupViewFragment.switchTab(mCameraTabIndex);
                                mVehicleSettingsFragment.updateToLastMode();
                            }
                        });
                    }
                });
                thread.start();
            } else {
                TraceLog.log(Log.INFO, "VehicleMainFragment:", "else invoked in closeIgnPopup()");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoke after multipager added.
     */
    @Override
    public void onMultiPagerAdded() {
        TraceLog.entryLog();

        if (isAdded()) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onMultiPagerAdded added");
            mHandler.postDelayed(() -> {
                mVehicleMainPresenter.loadAvailableTabs();
            }, 100);

        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onMultiPager Not added");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to get all the tab positions.
     * @return : Integer array.
     */
    public int [] getTabPositionArray() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new int [] {mTripTabIndex, mCameraTabIndex, mControlsTabIndex, mSettingTabIndex};
    }

    /**
     * @brief : This method is used to get the current page number.
     * @return : Integer value.
     */
    public int getCurrentTabPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        int pageNo = VehicleHmiConstants.DEFAULT_INT_VALUE;
        if (null != mPageGroupViewFragment) {
            pageNo = mPageGroupViewFragment.getCurrentPageIndex();
        }
        return pageNo;
    }

    /**
     * @brief : This method is used to launch trailer settings fragment
     */
    private void pushTrailerSettingsFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, "VehicleMainFragment:", "pushTrailerSettingsFragment() Triggered.");
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        Fragment prev = getFragmentManager().findFragmentByTag("dialog");
        if (prev != null) {
            ft.remove(prev);
        }
        ft.addToBackStack(null);
        // Create and show the dialog.
        TrailerSurroundSettingsFragment newFragment = new TrailerSurroundSettingsFragment();
        newFragment.show(ft, "dialog");
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleMainFragmentHandler class.
     */
    private static class VehicleMainFragmentHandler extends Handler {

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
}