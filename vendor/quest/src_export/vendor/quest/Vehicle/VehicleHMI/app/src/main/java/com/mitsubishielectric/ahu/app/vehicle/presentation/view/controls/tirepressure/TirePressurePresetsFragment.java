package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleTirePressurePresetsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

public class TirePressurePresetsFragment extends Fragment implements ITirePressurePresetsView, IRootUpdater,
        View.OnClickListener {

    /**
     * Instance of the ImageView for back button.
     */
    private ImageView mImgBtnBack;

    /**
     * Rear left tire image of Preset1.
     */
    private ImageView mPreset1RearLeftTireImg;

    /**
     * Rear right tire image of Preset1.
     */
    private ImageView mPreset1RearRightTireImg;

    /**
     * Rear left tire image of Preset2.
     */
    private ImageView mPreset2RearLeftTireImg;

    /**
     * Rear right tire image of Preset2.
     */
    private ImageView mPreset2RearRightTireImg;

    /**
     * Instance of the TextView to show rear axle pressure.
     */
    private TextView mPreset1RearPressureTxt;

    /**
     * Instance of the TextView to show rear axle pressure.
     */
    private TextView mPreset1RearPressureTxtLeft;

    /**
     * Instance of the TextView to show front axle pressure.
     */
    private TextView mPreset1FrontPressureTxt;

    /**
     * Instance of the TextView to show front axle pressure.
     */
    private TextView mPreset1FrontPressureLeftTxt;

    /**
     * Instance of the R1Button for apply preset.
     */
    private Button mPreset1ApplyPreset;

    /**
     * Instance of the R1Button for delete preset.
     */
    private Button mPreset1DeletePreset;

    /**
     * Instance of the TextView to show rear axle pressure.
     */
    private TextView mPreset2RearPressureTxt;

    /**
     * Instance of the TextView to show rear axle pressure.
     */
    private TextView mPreset2RearPressureTxtLeft;

    /**
     * Instance of the TextView to show front axle pressure.
     */
    private TextView mPreset2FrontPressureTxt;

    /**
     * Instance of the TextView to show front axle pressure.
     */
    private TextView mPreset2FrontPressureTxtLeft;

    /**
     * Instance of the R1Button for apply preset.
     */
    private Button mPreset2ApplyPreset;

    /**
     * Instance of the R1Button for delete preset.
     */
    private Button mPreset2DeletePreset;

    /**
     * Instance of the TextView to show empty preset title.
     */
    private TextView mEmptyTitleTxt;

    /**
     * Instance of the TextView to show empty preset title.
     */
    private TextView mEmptyTitleTwoTxt;

    /**
     * Instance of the TextView to show empty preset title.
     */
    private TextView mEmptyTitleThreeTxt;

    /**
     * Instance of the TextView to show preset header.
     */
    private TextView mPresetsHeaderTxt;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Presets list container view.
     */
    private ConstraintLayout mTirePressurePresetsView;

    /**
     * Presets empty container view.
     */
    private ConstraintLayout mTirePressureEmptyView;

    /**
     * Presets 1 empty container view.
     */
    private ConstraintLayout mPreset1EmptyView;

    /**
     * Presets 2 empty container view.
     */
    private ConstraintLayout mPreset2EmptyView;

    /**
     * Preset 1 view.
     */
    private ConstraintLayout mPreset1View;

    /**
     * Preset 2 view.
     */
    private ConstraintLayout mPreset2View;

    /**
     * Instance of VehicleTirePressureFillAlertPresenter.
     */
    private VehicleTirePressurePresetsPresenter mVehicleTirePressurePresetsPresenter =
            new VehicleTirePressurePresetsPresenter(this);


    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return TirePressureFillAlertFragment.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        // View to inflate the layout for this fragment
        View tirePressurePresetsFragmentView = inflater.inflate(R.layout.fragment_tire_pressure_presets,
                container, false);

        mImgBtnBack = tirePressurePresetsFragmentView.findViewById(R.id
                .vehicle_tire_pressure_image_button_back);
        mImgBtnBack.setImageDrawable(Util.getImageFromResourceManager(getContext().getApplicationContext(),
                UiResourceConstant.IC_ARROW_BACK));
        mImgBtnBack.setOnClickListener(this);

        mPreset1RearLeftTireImg = tirePressurePresetsFragmentView.findViewById(
                R.id.tire_rear_left);
        mPreset1RearRightTireImg = tirePressurePresetsFragmentView.findViewById(
                R.id.tire_rear_right);
        mPreset2RearLeftTireImg = tirePressurePresetsFragmentView.findViewById(
                R.id.tire_rear_left_2);
        mPreset2RearRightTireImg = tirePressurePresetsFragmentView.findViewById(
                R.id.tire_rear_right_2);

        mPreset1RearPressureTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_tire_pressure_text_rear);
        mPreset1RearPressureTxtLeft = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_tire_pressure_text_rear_left);
        mPreset1FrontPressureTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_tire_pressure_text_front);
        mPreset1FrontPressureLeftTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_tire_pressure_text_front_left);

        mPreset1ApplyPreset = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_button_apply_preset);
        mPreset1ApplyPreset.setOnClickListener(this);

        mPreset1DeletePreset = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_button_delete_preset);
        mPreset1DeletePreset.setOnClickListener(this);

        mPreset2RearPressureTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_tire_pressure_text_rear);
        mPreset2RearPressureTxtLeft = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_tire_pressure_text_rear_left);
        mPreset2FrontPressureTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_tire_pressure_text_front);
        mPreset2FrontPressureTxtLeft = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_tire_pressure_text_front_left);

        mPreset2ApplyPreset = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_button_apply_preset);
        mPreset2ApplyPreset.setOnClickListener(this);

        mPreset2DeletePreset = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_button_delete_preset);
        mPreset2DeletePreset.setOnClickListener(this);

        mTirePressurePresetsView = tirePressurePresetsFragmentView.findViewById(R.id
                .tire_pressure_presets_list_container);
        mTirePressureEmptyView = tirePressurePresetsFragmentView.findViewById(R.id
                .tire_pressure_presets_list_empty_container);

        mPreset1EmptyView = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_empty_view);

        mPreset2EmptyView = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_empty_view);

        mPreset1View = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_1_container);

        mPreset2View = tirePressurePresetsFragmentView.findViewById(R.id
                .preset_2_container);

        mEmptyTitleTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .tv_empty_header);

        mEmptyTitleTwoTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .tv_preset_2_empty);

        mEmptyTitleThreeTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .tv_preset_1_empty_view);

        mPresetsHeaderTxt = tirePressurePresetsFragmentView.findViewById(R.id
                .text_view_tire_pressure_presets_header);

        mVehicleTirePressurePresetsPresenter.loadTirePressurePresetList();
        mVehicleTirePressurePresetsPresenter.loadRearTireImage();
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.TIRE_PRESSURE_PRESET);

        exitLog();
        return tirePressurePresetsFragmentView;
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        refreshText();
        Data.getInstance().setStfaDdResumed(true);
        mVehicleTirePressurePresetsPresenter.startObserver();
        ExternalInputKeyServiceInterfaceManager.getInstance()
                .setHardKeyBackPress(VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_PRESET);
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        Data.getInstance().setStfaDdResumed(false);
        int popupStatus = mVehicleTirePressurePresetsPresenter.getStatus(VsmServiceInterfaceConstants
                .Kind.DD_POPUP_STATUS);
        if (popupStatus != VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            mVehicleTirePressurePresetsPresenter.stopObserver();
        }
        super.onPause();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mVehicleTirePressurePresetsPresenter.unBindService(getContext());
        super.onDestroy();
    }


    /**
     * @brief Interface to update RootView.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onRootViewUpdate: ");
    }

    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     */
    @Override
    public void onClick(View view) {
        entryLog();
        if (view.getId() == R.id.vehicle_tire_pressure_image_button_back) {
            getActivity().getSupportFragmentManager().popBackStack();
        } else if (view.getId() == R.id.preset_1_button_apply_preset) {
            mVehicleTirePressurePresetsPresenter.onApplySelected(VsmServiceInterfaceConstants.PresetIndex.PRESET_1);
        } else if (view.getId() == R.id.preset_1_button_delete_preset) {
            mVehicleTirePressurePresetsPresenter.onDeleteSelected(VsmServiceInterfaceConstants.PresetIndex.PRESET_1);
        } else if (view.getId() == R.id.preset_2_button_apply_preset) {
            mVehicleTirePressurePresetsPresenter.onApplySelected(VsmServiceInterfaceConstants.PresetIndex.PRESET_2);
        } else if (view.getId() == R.id.preset_2_button_delete_preset) {
            mVehicleTirePressurePresetsPresenter.onDeleteSelected(VsmServiceInterfaceConstants.PresetIndex.PRESET_2);
        } else if (view.getId() == R.id.button_presets_max) {
            mVehicleTirePressurePresetsPresenter.loadTirePressurePresetList();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
        }
        exitLog();
    }

    @Override
    public void updatePresetPressures(int index, String frontAxle, String rearAxle) {
        TraceLog.log(Log.INFO, "TirePressurePresetFragment:",
                "updatePresetPressures() " + index + ", " + frontAxle + ", " + rearAxle);
        if (mTirePressureEmptyView.getVisibility() == View.VISIBLE) {
            showPresetsView();
        }
        if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_1) {
            mPreset1FrontPressureTxt.setText(frontAxle);
            mPreset1FrontPressureLeftTxt.setText(frontAxle);
            mPreset1RearPressureTxt.setText(rearAxle);
            mPreset1RearPressureTxtLeft.setText(rearAxle);
        } else if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_2) {
            mPreset2FrontPressureTxt.setText(frontAxle);
            mPreset2FrontPressureTxtLeft.setText(frontAxle);
            mPreset2RearPressureTxt.setText(rearAxle);
            mPreset2RearPressureTxtLeft.setText(rearAxle);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updatePresetPressures: Unknown Preset Index");
        }
    }

    /**
     * @brief Method to update the Presets pressure view.
     */
    @Override
    public void showPresetsView() {
        mTirePressureEmptyView.setVisibility(View.GONE);
        mTirePressurePresetsView.setVisibility(View.VISIBLE);
    }


    /**
     * @brief Method to update the empty Presets pressure view.
     */
    @Override
    public void loadEmptyPresetsView() {
        mTirePressureEmptyView.setVisibility(View.VISIBLE);
        mTirePressurePresetsView.setVisibility(View.GONE);
    }

    @Override
    public void loadEmptyPresetItemView(int index) {
        if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_1) {
            mPreset1View.setVisibility(View.GONE);
            mPreset1EmptyView.setVisibility(View.VISIBLE);
        } else if (index == VsmServiceInterfaceConstants.PresetIndex.PRESET_2) {
            mPreset2View.setVisibility(View.GONE);
            mPreset2EmptyView.setVisibility(View.VISIBLE);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "loadEmptyPresetItemView: Unknown Preset Index");
        }

    }

    /**
     * @param dualRearWheelStatus DualRearWheel status
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     */
    @Override
    public void updateDualRearWheelStatus(int dualRearWheelStatus) {
        entryLog();
        if (dualRearWheelStatus == VehicleHmiConstants.DualRearWheel.ABSENT) {
            mPreset1RearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
            mPreset1RearRightTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
            mPreset2RearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
            mPreset2RearRightTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
        } else if (dualRearWheelStatus == VehicleHmiConstants.DualRearWheel.PRESENT) {
            mPreset1RearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
            mPreset1RearRightTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
            mPreset2RearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
            mPreset2RearRightTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext()
                            .getApplicationContext(),
                    UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid DualRearWheel status - "
                    + dualRearWheelStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to handle back button.
     */
    @Override
    public void onBackKeyPress() {
        if (getActivity() != null && getActivity().getSupportFragmentManager() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getActivity is null");
        }

    }

    /**
     * @brief : This method is used to trigger dd popup.
     */
    @Override
    public void updateDdChangeForStfa() {
        TraceLog.entryLog();
        if (Data.getInstance().getStfaDdResumed()) {
            mVehicleTirePressurePresetsPresenter
                    .showDdPopupForStfa(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT,
                            VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to finish the activity state.
     */
    @Override
    public void actionOnDdPopupclose() {
        TraceLog.entryLog();
        mVehicleTirePressurePresetsPresenter
                .dismissDdPopupForStfa(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE,
                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        mVehicleTirePressurePresetsPresenter.stopObserver();
        if (getActivity() != null) {
            getActivity().finish();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh text. Used to reflect language change.
     */
    private void refreshText() {
        if (getContext() != null) {
            if (mPreset2DeletePreset != null) {
                mPreset2DeletePreset
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_PRESET_DELETE_BTN));
            }
            if (mEmptyTitleTxt != null) {
                mEmptyTitleTxt.setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_NO_PRESET_TITLE));
            }
            if (mEmptyTitleTwoTxt != null) {
                mEmptyTitleTwoTxt
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_NO_PRESET_TITLE));
            }
            if (mEmptyTitleThreeTxt != null) {
                mEmptyTitleThreeTxt
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_NO_PRESET_TITLE));
            }
            if (mPreset2ApplyPreset != null) {
                mPreset2ApplyPreset
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_APPLY_PRESET_BTN));
            }
            if (mPreset1ApplyPreset != null) {
                mPreset1ApplyPreset
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_APPLY_PRESET_BTN));
            }
            if (mPreset1DeletePreset != null) {
                mPreset1DeletePreset
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_PRESET_DELETE_BTN));
            }
            if (mPresetsHeaderTxt != null) {
                mPresetsHeaderTxt
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_HEADER_TXT));
            }

        }
    }
}
