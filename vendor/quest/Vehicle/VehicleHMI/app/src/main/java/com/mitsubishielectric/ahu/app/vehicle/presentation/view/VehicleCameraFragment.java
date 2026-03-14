/**
 * @file       VehicleCameraFragment.java
 * @brief      VehicleCameraFragment to show view of Vehicle Camera.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.ZERO_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.camera.VehicleCameraPresenter;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.camera.IVehicleCameraView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleCameraGridAdapter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsGridItemDecoration;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.TrailerSurroundSettingsFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;

import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief VehicleCameraFragment to show view of Vehicle Camera.
 */
public class VehicleCameraFragment extends Fragment implements IVehicleCameraView,
        IRootUpdater, VehicleCameraGridAdapter.ItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleControlsPresenter.
     */
    private VehicleCameraPresenter mVehicleCameraPresenter =
            new VehicleCameraPresenter(this);

    /**
     * Instance of Recycler View where the Control options are listed.
     */
    private FastScrollRecyclerView mRecyclerViewVehicleCameras;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = VehicleHmiConstants.DISPLACEMENT;

    /**
     * Variable to kind value.
     */
    private int mKind;

    /**
     * Reference to list of Control items.
     */
    private ArrayList<ControlListItem> mCameraItems = new ArrayList<>();

    /**
     * Instance of adapter for recycler view
     */
    private VehicleCameraGridAdapter mVehicleCameraGridAdapter = null;

    /**
     * Instance of GridLayoutManager for recycler view
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Instance of TextView for CameraEmptyFavoriteText
     */
    private TextView mCameraEmptyFavoriteText;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of RelativeLayout for CameraEmptyFavoriteLayout
     */
    private RelativeLayout mCameraEmptyFavoriteLayout;

    /**
     * Instance of List Page Scroller fragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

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
        exitLog();
        // Inflate the layout for this fragment
        View vehicleCameraFragmentView = inflater.inflate(R.layout.fragment_vehicle_camera, container, false);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        mScrollLayout = vehicleCameraFragmentView.findViewById(R.id
                .frame_layout_scroll_bar_list);
        mCameraEmptyFavoriteLayout = vehicleCameraFragmentView.findViewById(R.id.relative_layout_empty_favorite);
        mCameraEmptyFavoriteText = vehicleCameraFragmentView.findViewById(R.id.empty_favorite_txt);
        mCameraEmptyFavoriteText.setText(getResources().getString(
                hmi.common.resources.R.string.vf_text_favorite_camera_system));
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        if (mCameraItems.isEmpty()) {
            mCameraEmptyFavoriteLayout.setVisibility(View.VISIBLE);
            mScrollLayout.setVisibility(View.GONE);

        } else {
            mCameraEmptyFavoriteLayout.setVisibility(View.GONE);
            mScrollLayout.setVisibility(View.VISIBLE);
        }
        showScrollView();
        mRecyclerViewVehicleCameras = vehicleCameraFragmentView
                .findViewById(R.id.rv_camera_list);
        mRecyclerViewVehicleCameras.setPopupBgColor(getColor(VehicleHmiConstants.ColorConst.COLOR_SELECTED));
        mRecyclerViewVehicleCameras.setPopupTextColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleCameras.setThumbColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleCameras.setThumbInactiveColor(getColor(VehicleHmiConstants.ColorConst.COLOR_BASE));
        mRecyclerViewVehicleCameras.setTrackColor(getColor(VehicleHmiConstants.ColorConst.COLOR_DIVIDER));
        BounceViewHelper.addRecyclerView(mRecyclerViewVehicleCameras);
        mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS);
        mVehicleCameraGridAdapter = new VehicleCameraGridAdapter(this);
        initializeScrollView();
        mVehicleCameraPresenter.initialize(getActivity().getApplicationContext());
        exitLog();
        mRecyclerViewVehicleCameras.setLayoutManager(mGridLayoutManager);
        mRecyclerViewVehicleCameras.setAdapter(mVehicleCameraGridAdapter);
        initializeRecyclerView();
        return vehicleCameraFragmentView;
    }

    /**
     * @param colorName : resource name.
     * @return int : resource color value.
     * @brief Method to get the value from ResourceManager.
     */
    private int getColor(String colorName) {
        TraceLog.exitLog();
        int color = 0;
        Util util = new Util();
        try {
            color = util.getColorFromResourceManager(getContext(),
                    colorName);
        } catch (NoSuchFieldError noSuchFieldError) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_NAME_NOT_FOUND_EXCEPTION,
                    String.valueOf(noSuchFieldError));
        }
        TraceLog.exitLog();
        return color;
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

        if (null != mRecyclerViewVehicleCameras) {
            mRecyclerViewVehicleCameras.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (isAdded() && mRecyclerViewVehicleCameras != null) {
                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            if (mScrollerFragment != null && mScrollerFragment.isAdded()) {
                                mDisplacement = mScrollerFragment.onScrollComplete(mRecyclerViewVehicleCameras);
                                mRecyclerViewVehicleCameras.calculatePageCount(mVehicleCameraGridAdapter);
                                mScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                        mVehicleCameraGridAdapter.getItemCount());
                            }
                        } else {
                            if (mListPageScrollerFragment != null && mListPageScrollerFragment.isAdded()) {
                                mRecyclerViewVehicleCameras.calculatePageCount(mVehicleCameraGridAdapter);
                                mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                        mVehicleCameraGridAdapter.getItemCount());
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                    }

                }
            });

            mRecyclerViewVehicleCameras.getViewTreeObserver()
                    .addOnGlobalLayoutListener(() -> {
                        if (isAdded() && getContext() != null) {
                            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                    || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                if (getContext() != null && null != mScrollerFragment &&  mScrollerFragment.isAdded()) {
                                    int initialPosition = mRecyclerViewVehicleCameras.computeVerticalScrollOffset();
                                    if (mDisplacement > ZERO_VALUE) {
                                        mScrollerFragment.initialize(190,
                                                mDisplacement, mRecyclerViewVehicleCameras);
                                    } else {
                                        mScrollerFragment.initialize(190, initialPosition, mRecyclerViewVehicleCameras);
                                        mDisplacement = initialPosition;
                                    }
                                    mRecyclerViewVehicleCameras.calculatePageCount(mVehicleCameraGridAdapter);

                                } else {
                                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                        "Scroll fragment is not added or null");
                                }
                            } else {
                                if (mListPageScrollerFragment != null && mListPageScrollerFragment.isAdded()) {
                                    mListPageScrollerFragment.initialize(mRecyclerViewVehicleCameras.getHeight());
                                    mRecyclerViewVehicleCameras.calculatePageCount(mVehicleCameraGridAdapter);
                                    mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                                            mVehicleCameraGridAdapter.getItemCount());
                                } else {
                                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                        "List Scroll fragment is not added or null");
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Fragment is not attached");
                        }

                    });

            switch (mVehicleTripProperty.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleCameras.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleCameras.addItemDecoration(
                                new VehicleControlsGridItemDecoration(DEFAULT_CONTROLS_COLUMNS,
                                        spacingInPixels, false));
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH);
                    mRecyclerViewVehicleCameras.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForGen2 = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleCameras.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleCameras.addItemDecoration(
                                new VehicleControlsGridItemDecoration(
                                        DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH, spacingInPixelsForGen2,
                                        false));
                    }
                    break;

                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS);
                    mRecyclerViewVehicleCameras.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForEightInch = getResources().getDimensionPixelSize(R.dimen
                            .vf_controls_item_space);
                    if (mRecyclerViewVehicleCameras.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleCameras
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
        mVehicleCameraPresenter.startObserver();
        /*if (mVehicleCameraPresenter.isControlsListEmpty()
                || mVehicleCameraPresenter.isControlsWorkingConditonChanged()) {
            mVehicleCameraPresenter.loadCameraSettingsListItem(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE);
        }*/
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        mVehicleCameraPresenter.stopObserver();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mVehicleCameraPresenter.stopControlsService(getActivity().getApplicationContext());

    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void showScrollView() {
        TraceLog.entryLog();
        if (mCameraItems.size() >= 7) {
            if (mVehicleTripProperty.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mScrollLayout.setVisibility(View.GONE);
            } else {
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize scroll view.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mScrollerFragment = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_list,
                    mScrollerFragment).commitAllowingStateLoss();
            mRecyclerViewVehicleCameras.setFastScrollEnabled(false);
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
    public void setSettingsClickListener(VehicleCameraFragment.SettingsShortcutClickListener settingsClickListener) {
        VehicleCameraFragment.SettingsShortcutClickListener settingsShortcutClickListener = settingsClickListener;
        mVehicleCameraPresenter.setSettingsShortcutClickListener(settingsShortcutClickListener);
    }

    /**
     * @brief Method to update the Controls items.
     * @param controlItems : Array of Control items
     */
    @Override
    public void updateCameraList(ArrayList<ControlListItem> controlItems, int kind) {
        TraceLog.entryLog();
        mKind = kind;
        if (controlItems != null) {
            mCameraItems = (ArrayList<ControlListItem>) controlItems.clone();
            if (mCameraItems != null && mVehicleCameraGridAdapter != null
                    && mVehicleCameraPresenter != null) {
                mVehicleCameraGridAdapter.setControlListItems(mCameraItems, kind);
                mVehicleCameraPresenter.showScrollButton(mCameraItems.size());
            }
            showScrollView();
            if (mCameraItems.isEmpty()) {
                if (kind == VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE) {
                    mCameraEmptyFavoriteLayout.setVisibility(View.VISIBLE);
                } else {
                    mCameraEmptyFavoriteLayout.setVisibility(View.GONE);
                }
                mScrollLayout.setVisibility(View.GONE);
            } else {
                mCameraEmptyFavoriteLayout.setVisibility(View.GONE);
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        } else {
            TraceLog.log(Log.WARN, "CAMERA", "ControlListItems is null");
        }

        TraceLog.exitLog();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mCameraEmptyFavoriteText.setText(getResources().getString(
                hmi.common.resources.R.string.vf_text_favorite_camera_system));
        TraceLog.log(Log.INFO, "onConfigurationChanged :VCF:", "Items" + mCameraItems
                + "KIND" + mKind);
    }

    /**
     * @brief Method to check whether controls list is empty
     */
    @Override
    public boolean isCameraListEmpty() {
        return mVehicleCameraGridAdapter == null || mVehicleCameraGridAdapter.getItemCount() == 0;
    }

    /**
     * @brief Method to update the Controls item status.
     * @param controlItem : Control item that need to be updated
     */
    @Override
    public void updateChangedCameraItem(ControlListItem controlItem) {
        if (controlItem != null) {
            mVehicleCameraGridAdapter.setControlListItem(controlItem);
        }
    }

    @Override
    public void updateCameraMainList() {

    }

    /**
     * @brief Method to launch Rear View Camera
     */
    @Override
    public void loadRearViewCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        Intent sendIntent = new Intent();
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
     * @brief Method to show/hide scroll button in Main List in Controls Tab
     * @param isVisible : boolean.
     */
    @Override
    public void showScrollButtonView(boolean isVisible) {
        TraceLog.entryLog();
        if (mScrollLayout != null) {
            if (mVehicleTripProperty.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                    || !isVisible) {
                mScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
            } else {
                mScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Method to launch Surround View Camera
     */
    @Override
    public void loadSurroundViewCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        Intent sendIntent = new Intent();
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
                    "load360SurroundCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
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
            TraceLog.log(Log.INFO, "VehicleCameraFragment:", "load360SurroundCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View front Camera
     */
    @Override
    public void load360SurroundFrontCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
                    "load360SurroundFrontCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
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
            TraceLog.log(Log.INFO, "VehicleCameraFragment:", "load360SurroundFrontCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View rear Camera
     */
    @Override
    public void load360SurroundRearCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
                    "load360SurroundRearCamera() TRAILER_PROGRAM_STATUS is false");
            pushTrailerSettingsFragment();
        } else if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, "VehicleCameraFragment:",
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
            TraceLog.log(Log.INFO, "VehicleCameraFragment:", "load360SurroundRearCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View left Camera
     */
    @Override
    public void load360SurroundLeftCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
            TraceLog.log(Log.INFO, "VehicleCameraFragment:", "load360SurroundLeftCamera() else invoked");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to launch Trailer 360 Surround View right Camera
     */
    @Override
    public void load360SurroundRightCamera() {
        TraceLog.entryLog();
        getActivity().getIntent().removeExtra(VehicleHmiConstants.EXTRA_SELECT_TRIP_OR_SETTINGS);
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
            TraceLog.log(Log.INFO, "VehicleCameraFragment:", "load360SurroundRightCamera() else invoked");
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

    @Override
    public void loadCameraSettingsView(ArrayList<ControlListItem> controlItems) {

    }

    /**
     * @brief Method for recyclerview click.
     * @param view : Represents the view.
     */
    @Override
    public void onListClick(View view, ControlListItem controlListItem) {
        mVehicleCameraPresenter.onControlViewSelected(controlListItem);
    }

    /**
     * @brief Method to play rejection tone;.
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "mAudioManager is null");
        }
        TraceLog.exitLog();
    }

    @Override
    public void playClickTone() {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "mAudioManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for ListFavoriteClick.
     * @param view : Represents the view.
     * @param position : List clicked position.
     * @param value : favorite status.
     */
    @Override
    public void onListFavoriteClick(View view, int position, boolean value) {
        mVehicleCameraPresenter.onCameraFavoriteStatusChanged(position, value);
    }


    @Override
    public void onViewTouchEvent(View view, int position, boolean status) {

    }

    /**
     * @brief Method for updateEmptyFavoriteText.
     */
    @Override
    public void updateEmptyFavoriteText() {
        mCameraEmptyFavoriteLayout.setVisibility(View.VISIBLE);
        mScrollLayout.setVisibility(View.GONE);
    }

    /**
     * @brief Method to listen scroll
     * @param verticalDisplacement : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();
        if (mListPageScrollerFragment != null && isAdded() && (null != mGridLayoutManager)) {
            if (mGridLayoutManager.findLastVisibleItemPosition()
                    - mGridLayoutManager.findFirstVisibleItemPosition()
                    == mRecyclerViewVehicleCameras.getAdapter().getItemCount() - 1) {
                mRecyclerViewVehicleCameras.smoothScrollToPosition(verticalDisplacement);
            } else {
                mRecyclerViewVehicleCameras.scrollToPosition(verticalDisplacement);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onScrollDone(int verticalDisplacement) from mScrollerFragment is not used.
      it returning wrong value for scroll.
      this method is only used for mListPageScrollerFragment.
     */
    @Override
    public void onScrollDone(int verticalDisplacement, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        if (mScrollerFragment != null && isAdded() && (null != mGridLayoutManager)) {
            if (mGridLayoutManager.findLastVisibleItemPosition()
                    - mGridLayoutManager.findFirstVisibleItemPosition()
                    == mRecyclerViewVehicleCameras.getAdapter().getItemCount() - 1) {
                mRecyclerViewVehicleCameras.smoothScrollToPosition(verticalDisplacement);
            } else {
                mRecyclerViewVehicleCameras.scrollToPosition(verticalDisplacement);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update last mode.
     */
    public void updateToLastMode() {
        entryLog();
        if (mVehicleCameraPresenter.isControlsListEmpty()
                || mVehicleCameraPresenter.isControlsWorkingConditonChanged()) {
            mVehicleCameraPresenter.loadCameraSettingsListItem(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE);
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
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Not an Instance");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }

        TraceLog.exitLog();
    }
}