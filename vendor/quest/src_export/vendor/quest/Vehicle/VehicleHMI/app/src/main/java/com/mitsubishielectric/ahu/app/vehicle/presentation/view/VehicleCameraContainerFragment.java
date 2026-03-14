/**
 * @file VehicleCameraContainerFragment.java
 * @brief VehicleCameraContainerFragment to show view of Vehicle Camera.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;

import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.camera.VehicleCameraPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.camera.IVehicleCameraView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleCameraContainerFragment to show view of Vehicle Camera.
 */
public class VehicleCameraContainerFragment extends Fragment implements IBasePager, IRootUpdater,
        IVehicleCameraView, BankScroller.IBankScrollerAddListener, View.OnClickListener {

    /**
     * Variable to Store currently selected Item
     */
    private int mCurrentlySelectedSettingsItem = -1;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleControlsPresenter.
     */
    private VehicleCameraPresenter mVehicleCameraPresenter;
    /**
     * Instance of Frame Layout for BankScroll
     */
    private FrameLayout mBankScrollerLayout;

    /**
     * Instance of Frame Layout for Settings container
     */
    private FrameLayout mCameraSettingsContainer;

    /**
     * Instance of LinearLayout for camera header
     */
    private LinearLayout mCameraHeaderLayout;

    /**
     * Instance of TextView for CameraHeaderTitle
     */
    private TextView mCameraHeaderTitle;

    /**
     * Instance of ImageView for CameraAuxIcon
     */
    private ImageView mCameraAuxIcon;

    /**
     * Array map to map key and kind
     */
    private ArrayMap<String, Integer> mSettingsMap;

    /**
     * Instance of BankScroll
     */
    private BankScroller mBankScroller;

    /**
     * Variable to store active Settings View ID
     */
    private int mActiveSettingsViewId = 0;

    /**
     * Instance of list to store ControlListItem.
     */
    private List<ControlListItem> mControlListItems = new ArrayList<>();

    /**
     * Instance of the handler
     */
    private Handler mHandler = new Handler();

    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mVehicleCameraPresenter.initialize(getActivity().getApplicationContext());
        TraceLog.exitLog();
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
        // Inflate the layout for this fragment
        View vehicleCameraFragmentView = inflater.inflate(R.layout.fragment_vehicle_camera_settings_container,
                container, false);
        mBankScrollerLayout = vehicleCameraFragmentView.findViewById(R.id.fragment_bank_scroll_camera_container);
        mCameraSettingsContainer = vehicleCameraFragmentView.findViewById(R.id.fragment_camera_details_container);
        mCameraHeaderLayout = vehicleCameraFragmentView.findViewById(R.id.header_camera);
        mCameraHeaderTitle = vehicleCameraFragmentView.findViewById(R.id.header_camera_sub_title);
        mCameraAuxIcon = vehicleCameraFragmentView.findViewById(R.id.icon_aux_edit);
        mCameraHeaderTitle.setText(Util.getCameraTitleName(getContext(),
                VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE));
        mVehicleCameraPresenter.initialize(getActivity().getApplicationContext());
        exitLog();
        return vehicleCameraFragmentView;
    }

    /**
     * @param view               Contain the view
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method invokes when view is created.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    /**
     * @brief Callback method for BankScroll add
     */
    @Override
    public void onBankScrollerAdded() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "CAMERA", "onBankScrollerAdded ");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update camera main list for bank scroller.
     * @param controlItem : controlItem
     */
    @Override
    public void loadCameraSettingsView(ArrayList<ControlListItem> controlItem) {
        if (controlItem != null) {
            mControlListItems = (List<ControlListItem>) controlItem.clone();
        } else {
            mControlListItems.clear();
        }
        if (null != mControlListItems && isAdded()) {
            updateContainerView();
            generateLookUpTable();
            loadBankScroll();
            setClickListener();
        }
    }

    /**
     * @brief Click listener for Bank scroll
     */
    private void setClickListener() {
        Util util = new Util();
        if (null != mBankScroller) {
            mBankScroller.setClickListener(new BankScroller.ItemClickListener() {
                @Override
                public void onItemClick(String item, int index) {
                    if (util != null && mSettingsMap != null && mSettingsMap.size() > 0) {
                        try {
                            int settingIndex = mSettingsMap.get(item);
                            if (settingIndex >= 0) {
                                mCurrentlySelectedSettingsItem = index;
                                mVehicleCameraPresenter.loadCameraSettingsListItem(settingIndex);
                                mCameraHeaderTitle.setText(Util.getCameraTitleName(getContext(), settingIndex));
                            }
                        } catch (NullPointerException exception) {
                            TraceLog.exceptionLog("VehicleCameraContainerFragment onItemClick ", exception);
                        }
                    } else {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                "VehicleCameraContainerFragment mSettingsMap is null");
                    }
                }

                @Override
                public void onItemClick(String item) {

                }
            });
        }
    }


    /**
     * @brief Keep a look up table to map Settings String and id
     */
    private void generateLookUpTable() {
        mSettingsMap = new ArrayMap<>();
        Util mUtil = new Util();
        for (ControlListItem item : mControlListItems) {
            mSettingsMap.put(mUtil.propertyToString(getActivity().getApplicationContext(), item
                    .getControlId()), item.getControlId());
        }
    }

    /**
     * @brief Load bank scroll
     */
    private void loadBankScroll() {
        if (null != mControlListItems && mControlListItems.size() > 0) {
            mBankScroller = BankScroller.getInstance(getCameraSettingsList(),
                    UiResourceConstant.BANK_SCROLL_ITEM_SELECTOR, UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR, getDisabledButtonIds());
            mBankScroller.setIsStringId(false);
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.fragment_bank_scroll_camera_container, mBankScroller);
            fragmentTransaction.commitAllowingStateLoss();
            holdTillTransaction();
        }
    }

    /**
     * @brief Interface to update the VehicleCameraFragment view.
     */
    private void updateContainerView() {
        TraceLog.entryLog();
        Fragment fragment = new VehicleCameraFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_camera_details_container, fragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to visibility of the layout
     */
    private void holdTillTransaction() {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mHandler.postDelayed(() -> {
            if (mBankScroller.isAdded()) {
                mBankScrollerLayout.setVisibility(View.VISIBLE);
                mCameraSettingsContainer.setVisibility(View.VISIBLE);
                if (null != mBankScroller) {
                    mBankScroller.setButtonDisable(getDisabledButtonIds());
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                        mBankScroller.setBankButtonSelected(getCameraSettingsSelectedId());
                    }
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleCameraContainerFragment "
                        + "holdTillTransaction mBankScroller is not added");
            }
        }, 300);
    }

    /**
     * @brief Get Camera settings selected id
     * @return int -index in Bank scroll
     */
    private int getCameraSettingsSelectedId() {
        int index;
        Util mUtil = new Util();
        String selectedSettings = mUtil.propertyToString(getActivity().getApplicationContext(), mActiveSettingsViewId);
        index = getCameraSettingsList().indexOf(selectedSettings);
        return index;
    }


    /**
     * @brief Get disabled button id
     * @return int -index in Bank scroll
     */
    private ArrayList<Integer> getDisabledButtonIds() {
        ArrayList<Integer> indexes = new ArrayList<>();
        for (ControlListItem item : mControlListItems) {
            if (!item.isEnabled()) {
                indexes.add(mControlListItems.indexOf(item));
            }
        }
        return indexes;
    }

    /**
     * @brief Get camera settings list
     */
    private ArrayList<String> getCameraSettingsList() {
        ArrayList<String> settingsList = new ArrayList<>();
        Util mUtil = new Util();
        for (ControlListItem item : mControlListItems) {
            settingsList.add(mUtil.propertyToString(getActivity().getApplicationContext(), item
                    .getControlId()));
        }
        return settingsList;
    }


    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (null != getActivity()) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (null != fragment) {
                if (((VehicleMainFragment) fragment).getTabPositionArray()[1]
                        == ((VehicleMainFragment) fragment).getCurrentTabPosition()) {
                    Data.getInstance().setSelectedSettingsTab(false);
                    Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.CAMERA_TAB_ID);
                    Data.getInstance().setSelectedTabPosition((((VehicleMainFragment) fragment)
                            .getCurrentTabPosition()));
                }
            }
        }
        if (mBankScrollerLayout.getVisibility() != View.VISIBLE) {
            mBankScrollerLayout.setVisibility(View.VISIBLE);
        }
        if (mCameraSettingsContainer.getVisibility() != View.VISIBLE) {
            mCameraSettingsContainer.setVisibility(View.VISIBLE);
        }
        if (null != mControlListItems && !mControlListItems.isEmpty()) {
            if (null != mBankScroller && mCurrentlySelectedSettingsItem > -1
                    && mCurrentlySelectedSettingsItem <= mControlListItems.size()) {
                mBankScroller.setBankButtonSelected(mCurrentlySelectedSettingsItem);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleCameraContainerFragment"
                    + " onResume mControlListItems is null");
        }
        if (null != mVehicleCameraPresenter) {
            mVehicleCameraPresenter.startObserver();
        } else {
            TraceLog.log(Log.WARN, "Cmera_tab", "mVehicleCameraPresenter is  null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mVehicleCameraPresenter.stopObserver();
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mVehicleCameraPresenter =
                new VehicleCameraPresenter(this);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief : Method used to notify when configuration is changed.
     * @param newConfig : Configuration instance
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        if (null != mControlListItems) {
            generateLookUpTable();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "AudioSettingsContainerFragment"
                    + " onConfigurationChanged mLstAudioSettings is null");
        }
        if (mBankScroller != null && mBankScroller.isAdded()) {
            mBankScroller.updateData(getCameraSettingsList(), UiResourceConstant
                            .BANK_SCROLL_ITEM_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR, mCurrentlySelectedSettingsItem);
            mBankScroller.setButtonDisable(getDisabledButtonIds());
            mBankScroller.setBankButtonSelected(mCurrentlySelectedSettingsItem);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "AudioSettingsContainerFragment"
                    + " onConfigurationChanged mBankScroller is null");
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED,
                "AudioSettingsContainerFragment onConfigurationChanged : " + newConfig.toString());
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
     * @brief Method to update camera list.
     * @param controlItems : controlItems
     */
    @Override
    public void updateCameraList(ArrayList<ControlListItem> controlItems, int kind) {
        Fragment currentFragment = getFragmentManager().findFragmentById(R.id
                .fragment_camera_details_container);
        if (currentFragment instanceof VehicleCameraFragment) {
            IVehicleCameraView cameraSettingsView = (IVehicleCameraView) currentFragment;
            cameraSettingsView.updateCameraList(controlItems, kind);
        }

    }

    /**
     * @brief Method to update camera main list.
     */
    @Override
    public void updateCameraMainList() {
        mVehicleCameraPresenter.loadCameraSettingsListItem(VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST);
    }

    @Override
    public void updateChangedCameraItem(ControlListItem controlItem) {
        TraceLog.log(Log.INFO, "CAMERA", "updateChangedCameraItem");
        if (null != mVehicleCameraPresenter) {
            if (null != mControlListItems && mCurrentlySelectedSettingsItem > -1
                    && mCurrentlySelectedSettingsItem <= mControlListItems.size()
                    && null != mBankScroller && mBankScroller.isAdded()) {
                mVehicleCameraPresenter.updateChangedListAfterWorkingConditionChange(mControlListItems
                        .get(mCurrentlySelectedSettingsItem).getControlId());
            } else {
                TraceLog.log(Log.WARN, "CAMERA", "mCurrentlySelectedSettingsItem < -1 ");
                mVehicleCameraPresenter.loadCameraSettingsListItem(VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mVehicleCameraPresenter is  null");
        }
    }

    @Override
    public void loadRearViewCamera() {

    }

    @Override
    public void showScrollButtonView(boolean isVisible) {

    }

    @Override
    public boolean isCameraListEmpty() {
        return false;
    }

    @Override
    public void loadSurroundViewCamera() {

    }

    @Override
    public void loadFwdFacingCamera() {

    }

    @Override
    public void loadAuxCameraOne() {

    }

    @Override
    public void loadAuxCameraTwo() {

    }

    @Override
    public void loadLeftMirrorView() {

    }

    @Override
    public void loadRightMirrorView() {

    }

    @Override
    public void loadTrgCamera() {

    }

    @Override
    public void loadCargoCamera() {

    }

    @Override
    public void load360SurroundCamera() {

    }

    @Override
    public void load360SurroundFrontCamera() {

    }

    @Override
    public void load360SurroundRearCamera() {

    }

    @Override
    public void load360SurroundLeftCamera() {

    }

    @Override
    public void load360SurroundRightCamera() {

    }

    @Override
    public void loadTopPlusFrontCamera() {

    }

    @Override
    public void loadTopPlusRearCamera() {

    }

    @Override
    public void loadFrontCrossPathCamera() {

    }

    @Override
    public void loadRearCrossPathCamera() {

    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        entryLog();
        Data.getInstance().setmTabPosition(VsmServiceInterfaceConstants.TabId.CAMERA_TAB_ID);
        exitLog();
    }

    /**
     * @brief : This method invokes when page swipe initiated.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "VehicleCameraContainerFragment:", "onPageSwipeInitiated()");
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        entryLog();
        exitLog();
    }

    @Override
    public void onClick(View view) {
        TraceLog.log(Log.INFO, "CAMERA", "Click EDIT triggered : ");
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mVehicleCameraPresenter = null;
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

