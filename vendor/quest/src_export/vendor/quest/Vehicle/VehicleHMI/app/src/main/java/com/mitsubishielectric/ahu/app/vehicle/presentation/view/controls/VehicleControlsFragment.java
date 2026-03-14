/**
 * @file VehicleControlsFragment.java
 * @brief VehicleControlsFragment to show view of Vehicle Controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.SCREEN_OFF_ACTION_NAME;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.TirePressureMonitorActivity;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleControlsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.TrailerSurroundSettingsFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief VehicleControlsFragment to show view of Vehicle Controls.
 */
public class VehicleControlsFragment extends Fragment implements IBasePager, IVehicleControlsView,
        IRootUpdater, VehicleControlsGridAdapter.ItemClickListener,
        ScrollBarFragment.ScrollFragmentInteractionListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener {


    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleControlsPresenter.
     */
    private VehicleControlsPresenter mVehicleControlsPresenter =
            new VehicleControlsPresenter(this);

    /**
     * Instance of Recycler View where the Control options are listed.
     */
    private FastScrollRecyclerView mRecyclerViewVehicleControls;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Progress Bar for loading delay
     */
    private RelativeLayout mProgressBar;

    /**
     * Variable to know the status of Recycler View load
     */
    private boolean mIsRecyclerViewLoaded = false;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = VehicleHmiConstants.DISPLACEMENT;

    /**
     * Reference to list of Control items.
     */
    private ArrayList<ControlListItem> mControlItems = new ArrayList<>();

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private VehicleControlsGridAdapter mVehicleControlsGridAdapter = null;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private GridLayoutManager mGridLayoutManager;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mClickTimer = new Timer(VehicleHmiConstants.MIN_CLICK_TIME_GAP) {
        @Override
        public void onTimerStopped() {
            mClickTimer.stop();
        }
    };

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mVehicleTripProperty = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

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
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        View vehicleControlsFragmentView = inflater.inflate(R.layout.fragment_vehicle_controls,
                container, false);
        mScrollLayout = vehicleControlsFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_list);
        mProgressBar = vehicleControlsFragmentView.findViewById(R.id.progress_bar_indicator_layout);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mRecyclerViewVehicleControls = vehicleControlsFragmentView
                .findViewById(R.id.rv_controls_list);
        BounceViewHelper.addRecyclerView(mRecyclerViewVehicleControls);
        mGridLayoutManager = new GridLayoutManager(getContext().getApplicationContext(), DEFAULT_CONTROLS_COLUMNS);
        mVehicleControlsGridAdapter = new VehicleControlsGridAdapter(this);
        initializeScrollView();
        if (getActivity() != null) {
            mVehicleControlsPresenter.initialize(getActivity().getApplicationContext());
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Activity_NULL_in_onCreateView");
        }
        exitLog();
        mRecyclerViewVehicleControls.setLayoutManager(mGridLayoutManager);
        mRecyclerViewVehicleControls.setAdapter(mVehicleControlsGridAdapter);
        ((DefaultItemAnimator) mRecyclerViewVehicleControls.getItemAnimator()).setSupportsChangeAnimations(false);
        initializeRecyclerView();
        return vehicleControlsFragmentView;
    }

    /**
     * @brief Method invokes when fragment is created.
     * @param savedInstanceState instance of previous state
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * @brief Method to initialize recycler view .
     */
    private void initializeRecyclerView() {

        if (null != mRecyclerViewVehicleControls) {

            if (mVehicleTripProperty == null) {
                mVehicleTripProperty = VehicleTripPropertyPool.getInstance().getObservable(
                        VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
            }
            switch (mVehicleTripProperty.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleControls.addItemDecoration(
                                new VehicleControlsGridItemDecoration(DEFAULT_CONTROLS_COLUMNS,
                                        spacingInPixels, false));
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                    mGridLayoutManager = new GridLayoutManager(getContext().getApplicationContext(),
                        DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH);
                    mRecyclerViewVehicleControls.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForGen2 = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleControls.addItemDecoration(
                                new VehicleControlsGridItemDecoration(
                                        DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH, spacingInPixelsForGen2,
                                        false));
                    }
                    break;

                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    mGridLayoutManager = new GridLayoutManager(getContext()
                        .getApplicationContext(), DEFAULT_CONTROLS_COLUMNS);
                    mRecyclerViewVehicleControls.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForEightInch = getResources().getDimensionPixelSize(R.dimen
                            .vf_controls_item_space);
                    if (mRecyclerViewVehicleControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleControls
                                .addItemDecoration(new VehicleControlsGridItemDecoration(
                                        DEFAULT_CONTROLS_COLUMNS, spacingInPixelsForEightInch,
                                        false));
                    }
                    break;

                default:

                    break;
            }
        }

    }

    /**
     * @brief Method invokes when vehicle line config value properly updated.
     */
    public void updateControlTabItems() {
        entryLog();
        if (isAdded()) {
            if (mVehicleControlsPresenter != null) {
                mVehicleControlsPresenter.loadControlsItemList();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL,
                    "updateControlTabItems : mVehicleControlsPresenter is NULL");
            }

        }
        exitLog();
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        entryLog();
        Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.CONTROLS_TAB_ID);
        if (null != mVehicleControlsPresenter && (mVehicleControlsPresenter.isControlsListEmpty()
                || mVehicleControlsPresenter.isControlsWorkingConditonChanged())) {
            new Handler().postDelayed(() -> {
                if (null != mVehicleControlsPresenter) {
                    mVehicleControlsPresenter.loadControlsItemList();
                }
            }, 100);
        }
        if (getActivity() != null) {
            ((VehicleMainActivity) getActivity()).showHideMultiPager(true);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Activity_NULL_in_onPageSelected");
        }
        exitLog();

    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        entryLog();
        exitLog();
    }

    /**
     * @brief : This method invokes when page swipe initiated.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "VehicleControlFragment:", "onPageSwipeInitiated()");
        TraceLog.exitLog();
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
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (null != getActivity()) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (null != fragment) {
                if (((VehicleMainFragment) fragment).getTabPositionArray()[2]
                        == ((VehicleMainFragment) fragment).getCurrentTabPosition()) {
                    mData.setSelectedSettingsTab(false);
                    Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.CONTROLS_TAB_ID);
                    Data.getInstance().setSelectedTabPosition((((VehicleMainFragment) fragment)
                            .getCurrentTabPosition()));
                }
            }
        }
        mVehicleControlsPresenter.startObserver();
        new Handler().postDelayed(() -> {
            if (mVehicleControlsPresenter != null && (mVehicleControlsPresenter.isControlsListEmpty()
                    || mVehicleControlsPresenter.isControlsWorkingConditonChanged())) {
                mProgressBar.setVisibility(View.VISIBLE);
                mVehicleControlsPresenter.loadControlsItemList();
            } else {
                int controlItemId = VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS;
                ControlListItem controlListItem = getUpdatedControlListItem(controlItemId);

                if (mVehicleControlsGridAdapter != null && controlListItem != null) {
                    mVehicleControlsGridAdapter.setControlListItem(controlListItem);
                }
                TraceLog.log("VCFragment", "onResume");
            }
        }, 100);
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        mVehicleControlsPresenter.stopObserver();
        mVehicleTripProperty = null;
        super.onPause();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        if (getActivity() != null) {
            mVehicleControlsPresenter.stopControlsService(getActivity().getApplicationContext());
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity is null_in_onDestroy");
        }
        if (mOnGlobalLayoutListener != null) {
            mRecyclerViewVehicleControls.getViewTreeObserver()
                    .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        }
        if (mScrollListener != null) {
            mRecyclerViewVehicleControls.removeOnScrollListener(mScrollListener);
        }
        if (mVehicleControlsGridAdapter != null) {
            mVehicleControlsGridAdapter.nullifyInstance();
        }
        mListPageScrollerFragment = null;
        mRecyclerViewVehicleControls = null;
        mVehicleControlsGridAdapter = null;
        mVehicleControlsPresenter = null;
        mAudioManager = null;
        mOnGlobalLayoutListener = null;
        mScrollListener = null;
        mScrollLayout = null;
        mData = null;
        mProgressBar = null;
        mLoggerInstance = null;
        mControlItems = null;
        mScrollerFragment = null;
        mGridLayoutManager = null;
        super.onDestroy();
    }

    /**
     * @brief Android life cycle function.
     * @param outState : object of Bundle
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.clear();
    }

    /**
     * @brief Method to play rejection tone;.
     */
    @Override
    public void playRejectionTone(int kind) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " play rejection tone");
        if (!mVehicleControlsPresenter.isTrailerCameraSettings(kind)) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            if (!mVehicleControlsPresenter.validateConnection()) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            } else {
                TraceLog.log(Log.WARN, "VehicleControlFragment:", "trailer connection status is in enable state");
            }
        }
    }

    /**
     * @brief Method to Initialize Scroll View.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollerFragment = new ScrollBarFragment();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VehiclecontrolsFragment initializeScrollView 8.4");
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                        mScrollerFragment).commitAllowingStateLoss();
            mRecyclerViewVehicleControls.setFastScrollEnabled(false);
            mScrollerFragment.addScrollFragmentInteractionListener(this);

        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Settings shortcut click listener.
     * @param settingsClickListener : Instance of SettingsShortcutClickListener
     */
    public void setSettingsClickListener(SettingsShortcutClickListener settingsClickListener) {
        SettingsShortcutClickListener settingsShortcutClickListener = settingsClickListener;
        mVehicleControlsPresenter.setSettingsShortcutClickListener(settingsShortcutClickListener);
    }

    /**
     * @brief Method to update the Controls items.
     * @param controlItems : Array of Control items
     */
    @Override
    public void updateControlsList(ArrayList<ControlListItem> controlItems) {
        TraceLog.entryLog();
        if (mData != null) {
            if (!mData.getMovedOtherApps()) {
                if (controlItems != null && mRecyclerViewVehicleControls != null) {
                    mControlItems = (ArrayList<ControlListItem>) controlItems.clone();
                    if (mVehicleControlsGridAdapter != null) {
                        mVehicleControlsGridAdapter.setControlListItems(mControlItems);
                    } else {
                        mVehicleControlsGridAdapter = new VehicleControlsGridAdapter(this);
                        mVehicleControlsGridAdapter.setControlListItems(mControlItems);
                        if (null == mGridLayoutManager) {
                            mGridLayoutManager = new GridLayoutManager(getContext()
                                    .getApplicationContext(), DEFAULT_CONTROLS_COLUMNS);
                        }
                        mRecyclerViewVehicleControls.setLayoutManager(mGridLayoutManager);
                        mRecyclerViewVehicleControls.setAdapter(mVehicleControlsGridAdapter);
                    }
                    if (mScrollListener == null) {
                        mScrollListener = new RecyclerView.OnScrollListener() {
                            /**
                             * @param recyclerView : Object of the recycler view.
                             * @param dx           : Horizontal displacement.
                             * @param dy           : Vertical displacement.
                             * @brief Method notifies the Scroll Bar that the scroll view has changed.
                             */
                            @Override
                            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                                super.onScrolled(recyclerView, dx, dy);
                                if (isAdded() && mVehicleControlsGridAdapter != null) {
                                    if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                            || mScreenSize.getData()
                                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                            || mScreenSize.getData()
                                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                        if (mScrollerFragment != null && mScrollerFragment.isAdded()) {
                                            mDisplacement = mScrollerFragment
                                                    .onScrollComplete(mRecyclerViewVehicleControls);
                                            mRecyclerViewVehicleControls
                                                    .calculatePageCount(mVehicleControlsGridAdapter);
                                            mScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                                    mVehicleControlsGridAdapter.getItemCount());
                                        }
                                    } else {
                                        if (mListPageScrollerFragment != null && mListPageScrollerFragment.isAdded()) {
                                            mRecyclerViewVehicleControls
                                                    .calculatePageCount(mVehicleControlsGridAdapter);
                                            mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                                    mVehicleControlsGridAdapter.getItemCount());
                                        }
                                    }
                                } else {
                                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                                }

                            }
                        };
                        mRecyclerViewVehicleControls.addOnScrollListener(mScrollListener);
                    }
                    // Vertical ScrollBar initialization.
                    mOnGlobalLayoutListener = () -> {
                        if (isAdded() && getContext() != null) {
                            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                if (getContext() != null
                                        && !mIsRecyclerViewLoaded
                                        && null != mScrollerFragment
                                        && mScrollerFragment.isAdded()) {
                                    mIsRecyclerViewLoaded = true;
                                    final int current = mRecyclerViewVehicleControls
                                            .computeVerticalScrollOffset();
                                    int initialPosition = 0;
                                    if (mDisplacement > 0) {
                                        mScrollerFragment.initialize((int) getContext().getResources()
                                                        .getDimension(R.dimen.vf_controls_item_height), mDisplacement,
                                                mRecyclerViewVehicleControls);
                                    } else {
                                        mScrollerFragment.initialize((int) getContext().getResources()
                                                        .getDimension(R.dimen.vf_controls_item_height),
                                                initialPosition, mRecyclerViewVehicleControls);
                                        mDisplacement = initialPosition;
                                    }
                                    mRecyclerViewVehicleControls.getViewTreeObserver()
                                            .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
                                    mRecyclerViewVehicleControls
                                            .calculatePageCount(mVehicleControlsGridAdapter);
                                    mScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                            mVehicleControlsGridAdapter.getItemCount());
                                    mDisplacement = current;
                                } else {
                                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                            "Scroll fragment is not added or null");
                                }
                            } else {
                                if (mListPageScrollerFragment != null
                                        && mListPageScrollerFragment.isAdded()) {
                                    mListPageScrollerFragment.initialize(mRecyclerViewVehicleControls.getHeight());
                                    mRecyclerViewVehicleControls.calculatePageCount(mVehicleControlsGridAdapter);
                                    mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                            mVehicleControlsGridAdapter.getItemCount());
                                } else {
                                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                            "List Scroll fragment is not added or null");
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                        }
                    };
                    mRecyclerViewVehicleControls.getViewTreeObserver()
                            .addOnGlobalLayoutListener(mOnGlobalLayoutListener);
                    mVehicleControlsPresenter.showScrollButton(mControlItems.size());
                } else {
                    TraceLog.log("ControlListItems is null");
                }
            } else {
                mData.setmIsMovedOtherApps(false);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "UpdateControlsList - mData is null");
        }
        TraceLog.exitLog();
    }


    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (!mData.getMovedOtherApps()) {
            if (mVehicleControlsGridAdapter != null) {
                mVehicleControlsGridAdapter
                    .setControlListItems(mVehicleControlsPresenter.getControlList());
                TraceLog.log("VCFragmentOncreate",
                    "onConfigurationChanged_LISt" + mVehicleControlsPresenter.getControlList());
                mVehicleControlsGridAdapter.notifyDataSetChanged();
                TraceLog.log("VCFragmentOncreate", "onConfigurationChanged__notifyDataSetChanged");

            } else {
                TraceLog.log("VehicleControlsGridAdapter is null");
            }
        }  else {
            mData.setmIsMovedOtherApps(false);
        }
    }

    /**
     * @brief Method to check whether controls list is empty
     */
    @Override
    public boolean isControlListEmpty() {
        return mVehicleControlsGridAdapter == null || mVehicleControlsGridAdapter.getItemCount() == 0;
    }

    /**
     * @brief Method to update the Controls item status.
     * @param controlItem : Control item that need to be updated
     */
    @Override
    public void updateChangedControlsItem(ControlListItem controlItem) {
        if (mData != null) {
            if (!mData.getMovedOtherApps()) {
                if (mVehicleControlsGridAdapter != null && controlItem != null) {
                    mVehicleControlsGridAdapter.setControlListItem(controlItem);
                    TraceLog.log("VCFragment", "updateChangedControlsItem" + controlItem);
                }
            } else {
                mData.setmIsMovedOtherApps(false);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mData is null");
        }
    }

    /**
     * @brief Method to launch Rear View Camera
     */
    @Override
    public void loadRearViewCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        mData.setmIsMovedOtherApps(true);
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.REAR_VIEW_CAMERA_DIGITAL);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to switch off screen display on option select.
     */
    @Override
    public void switchScreenOff() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent(SCREEN_OFF_ACTION_NAME);
        Objects.requireNonNull(getContext()).sendBroadcast(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Tire pressure monitor alert.
     *
     */
    @Override
    public void loadTirePressureMonitorAlert() {
        entryLog();
        //Invoke activity
        Intent sendIntent = new Intent(getContext().getApplicationContext(), TirePressureMonitorActivity.class);
        startActivity(sendIntent);
        exitLog();
    }

    /**
     * @brief Method to show/hide scroll button in Main List in Controls Tab
     * @param isVisible : boolean.
     */
    @Override
    public void showScrollButtonView(boolean isVisible) {
        TraceLog.entryLog();
        if (mScrollLayout != null) {
            if (mVehicleTripProperty == null) {
                mVehicleTripProperty = VehicleTripPropertyPool.getInstance().getObservable(
                        VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
            }
            if (mVehicleTripProperty.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mScrollLayout.setVisibility(View.GONE);
            } else {
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleControlsFragment showScrollButtonView mScrollLayout is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Surround View Camera
     */
    @Override
    public void loadSurroundViewCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        mData.setmIsMovedOtherApps(true);
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.SURROUND_VIEW_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Forward facing Camera
     */
    @Override
    public void loadFwdFacingCamera() {
        TraceLog.entryLog();
        mData.setmIsMovedOtherApps(true);
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.FORWARD_FACING_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to launch Aux Camera One
     */
    @Override
    public void loadAuxCameraOne() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.AUX_CAMERA_1);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to launch Aux Camera Two
     */
    @Override
    public void loadAuxCameraTwo() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.AUX_CAMERA_2);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to launch Left Mirror View
     */
    @Override
    public void loadLeftMirrorView() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.LEFT_MIRROR_VIEW);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to launch Right Mirror View
     */
    @Override
    public void loadRightMirrorView() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.RIGHT_MIRROR_VIEW);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer Reverse Guidance Camera
     */
    @Override
    public void loadTrgCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.TRG);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to launch Cargo Camera
     */
    @Override
    public void loadCargoCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.CARGO_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View Camera
     */
    @Override
    public void load360SurroundCamera() {
        TraceLog.entryLog();
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundCamera() TRAILER_PROGRAM_STATUS is true");
            Intent sendIntent = new Intent();
            sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                    VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                    VehicleHmiConstants.CameraType.TRAILER_SURROUND_CAM);
            startActivity(sendIntent);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_CONTROLS_FRAGMENT_LOAD_360_SURROUND_CAMERA_ELSE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View front Camera
     */
    @Override
    public void load360SurroundFrontCamera() {
        TraceLog.entryLog();
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundFrontCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundFrontCamera() TRAILER_PROGRAM_STATUS is true");
            Intent sendIntent = new Intent();
            sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                    VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                    VehicleHmiConstants.CameraType.TRAILER_SURROUND_FRONT_VIEW);
            startActivity(sendIntent);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_FRAGMENT_LOAD_360_SURROUND_FRONT_CAMERA_ELSE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View rear Camera
     */
    @Override
    public void load360SurroundRearCamera() {
        TraceLog.entryLog();
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundRearCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehiclecontrolsFragment:",
                    "load360SurroundRearCamera() TRAILER_PROGRAM_STATUS is true");
            Intent sendIntent = new Intent();
            sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                    VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                    VehicleHmiConstants.CameraType.TRAILER_SURROUND_REAR_VIEW);
            startActivity(sendIntent);
        } else {
            TraceLog.log(Log.WARN, "VehiclecontrolsFragment:", "load360SurroundRearCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View left Camera
     */
    @Override
    public void load360SurroundLeftCamera() {
        TraceLog.entryLog();
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            Intent sendIntent = new Intent();
            sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                    VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                    VehicleHmiConstants.CameraType.TRAILER_SURROUND_LEFT_VIEW);
            startActivity(sendIntent);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_FRAGMENT_LOAD_360_SURROUND_LEFT_CAMERA_ELSE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View right Camera
     */
    @Override
    public void load360SurroundRightCamera() {
        TraceLog.entryLog();
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            Intent sendIntent = new Intent();
            sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                    VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                    VehicleHmiConstants.CameraType.TRAILER_SURROUND_RIGHT_VIEW);
            startActivity(sendIntent);
        } else {
            TraceLog.log(Log.WARN, "VehiclecontrolsFragment:", "load360SurroundRightCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Top Plus Front Camera
     */
    @Override
    public void loadTopPlusFrontCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.TOP_PLUS_FRONT_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Top Plus Rear Camera
     */
    @Override
    public void loadTopPlusRearCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.TOP_PLUS_REAR_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Front Cross Path Camera
     */
    @Override
    public void loadFrontCrossPathCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.FRONT_CROSS_PATH_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Rear Cross Path Camera
     */
    @Override
    public void loadRearCrossPathCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE,
                VehicleHmiConstants.CameraType.REAR_CROSS_PATH_CAMERA);
        startActivity(sendIntent);
        TraceLog.exitLog();
    }


    /**
     * @brief : This method is used to retry to load control list.
     */
    @Override
    public void tryToReloadControlList() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mVehicleControlsPresenter != null && (mVehicleControlsPresenter.isControlsListEmpty()
                        || mVehicleControlsPresenter.isControlsWorkingConditonChanged())) {
                    if (null != mProgressBar) {
                        mProgressBar.setVisibility(View.VISIBLE);
                    }
                    if (null != mVehicleControlsPresenter) {
                        mVehicleControlsPresenter.loadControlsItemList();
                    }
                } else {
                    if (null != mProgressBar) {
                        mProgressBar.setVisibility(View.GONE);
                    }
                }
            }
        }, 200);
    }

    /**
     * @brief : This method is used to dismiss progressbar.
     */
    @Override
    public void dismissProgressBar() {
        if (null != mProgressBar && mProgressBar.getVisibility() == View.VISIBLE) {
            mProgressBar.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method for recyclerview click.
     * @param view : Represents the view.
     * @param position : List clicked position.
     */
    @Override
    public void onListClick(View view, int position) {
        if (!mClickTimer.isRunning()) {
            mClickTimer.start();
            if (null != mControlItems && mControlItems.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                if (mControlItems.get(position).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                    int status = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
                    mControlItems.get(position).setCurrentValue(status);
                    mControlItems.get(position).setStatus(status);
                    mVehicleControlsGridAdapter.setControlListItem(mControlItems.get(position));
                } else if (mControlItems.get(position).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
                    int status = mVehicleControlsPresenter.getStatus(
                            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE
                            ? VehicleHmiConstants.DEFAULT_INT_VALUE_ONE :
                            VehicleHmiConstants.DEFAULT_INT_VALUE;
                    mControlItems.get(position).setDrawableId(status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            ? UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED :
                            UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED);
                    mVehicleControlsGridAdapter.setControlListItem(mControlItems.get(position));
                } else if (mControlItems.get(position).getControlId()
                        == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {

                    if (mControlItems.get(position).isEnabled()) {
                        int status = mControlItems.get(position).getStatus()
                                == VehicleHmiConstants.DEFAULT_INT_VALUE
                                ? VehicleHmiConstants.DEFAULT_INT_VALUE_ONE :
                                VehicleHmiConstants.DEFAULT_INT_VALUE;
                        mControlItems.get(position).setDrawableId(status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                ? UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON :
                                UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF);
                        mControlItems.get(position).setStatus(status);
                        mControlItems.get(position).setCurrentValue(status);

                        mVehicleControlsGridAdapter.setControlListItem(mControlItems.get(position));
                    }

                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_ID,
                            "VehicleControlsFragment control ID : " + mControlItems.get(position)
                                    .getControlId());
                }
                mVehicleControlsPresenter.onControlViewSelected(mControlItems.get(position));
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "ControlFragment onListClick()"
                    + " REJECTING CLICK already selected one item...");
        }

    }

    /**
     * @brief Method to play rejection tone;.
     */
    @Override
    public void onViewTouchEvent(View view, int position, boolean status) {
        if (mControlItems.get(position).getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
            mVehicleControlsPresenter.onControlViewChanged(mControlItems.get(position), status);
        }
    }


    /**
     * @brief Method to listen scroll
     * @param verticalDisplacement : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();
        if (mListPageScrollerFragment != null && mRecyclerViewVehicleControls != null) {
            mRecyclerViewVehicleControls.stopScroll();
            mRecyclerViewVehicleControls.scrollBy(mDisplacement, verticalDisplacement);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VehiclecontrolsFragment nScrollDone stop ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onScrollDone(int verticalDisplacement) from mScrollerFragment is not used.
     *     This method is used for mListPageScrollerFragment.
     */
    @Override
    public void onScrollDone(int verticalDisplacement, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "VehiclecontrolsFragment nScrollDone ");
        if (mScrollerFragment != null && mGridLayoutManager.findLastVisibleItemPosition()
                - mGridLayoutManager.findFirstVisibleItemPosition()
                == mRecyclerViewVehicleControls.getAdapter().getItemCount() - 1) {
            mRecyclerViewVehicleControls.smoothScrollToPosition(verticalDisplacement);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VehiclecontrolsFragment nScrollDone 8.4 ");
        } else {
            mRecyclerViewVehicleControls.scrollToPosition(verticalDisplacement);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update last mode.
     */
    public void updateToLastMode() {
        entryLog();
        if (null != mVehicleControlsPresenter && (mVehicleControlsPresenter.isControlsListEmpty()
                || mVehicleControlsPresenter.isControlsWorkingConditonChanged())) {
            mVehicleControlsPresenter.loadControlsItemList();
            hideViewPagerTab(true);
        }
        exitLog();
    }


    /**
     * Interface for settings shortcut selected
     */
    public interface SettingsShortcutClickListener {

        /**
         * Interface for settings option click
         */
        void onSettingsClicked();
    }

    /**
     * @brief : This method is used to launch trailer settings fragment
     */
    private void pushTrailerSettingsFragment() {
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        Fragment prev = getFragmentManager().findFragmentByTag("dialog");
        if (prev != null) {
            ft.remove(prev);
        }
        ft.addToBackStack(null);
        // Create and show the dialog.
        TrailerSurroundSettingsFragment newFragment = new TrailerSurroundSettingsFragment();
        newFragment.show(ft, "dialog");
    }

    /**
     * @brief Method to show/hide Vehicle tab
     * @param showHide : Flag to show/hide the tab
     */
    private void hideViewPagerTab(boolean showHide) {
        TraceLog.log(Log.INFO, "VehicleControlFragment:", "showHideMediaTab(): " + showHide);
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity is null");
        }
    }

    /**
     * @brief Method to get control list when there is any update in current value compared with property pool.
     *        This method is written to update control item when module switch is performed before 1.5sec timeout.
     * @param controlItemId : Control Item Id.
     * @return Returns updated control item
     */
    private ControlListItem getUpdatedControlListItem(int controlItemId) {
        List<ControlListItem> propertyPoolList = VehicleControlsPropertyPool.getInstance().getVehicleControlList();
        ControlListItem controlListItem = null;
        ControlListItem poolControlListItem = null;
        ControlListItem updatedControlListItem = null;

        if (mControlItems != null && !mControlItems.isEmpty()) {
            for (ControlListItem item : mControlItems) {
                if (item.getControlId() == controlItemId) {
                    controlListItem = item;
                    break;
                }
            }
        }

        if (propertyPoolList != null && !propertyPoolList.isEmpty()) {
            for (ControlListItem item : propertyPoolList) {
                if (item != null) {
                    if (item.getControlId() == controlItemId) {
                        poolControlListItem = item;
                        break;
                    }
                }
            }
        }

        if (controlListItem != null && poolControlListItem != null
                && controlListItem.getCurrentValue() != poolControlListItem.getCurrentValue()) {
            updatedControlListItem = poolControlListItem;
        }
        return updatedControlListItem;
    }
}
