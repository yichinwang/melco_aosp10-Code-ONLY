package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.DialogInterface;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ITrailerTypeView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;

public class TrailerTypeFragment extends DialogFragment implements View.OnClickListener,
        ITrailerTypeView, IRootUpdater {

    /**
     * Reference of a textview to display trailer type.
     */
    private TextView mTextViewHeaderTitle;

    /**
     * Reference of a radio button to show conventional
     */
    private RadioButton mRadioButtonConventional;

    /**
     * Reference of a radio button to show gooseneck.
     */
    private RadioButton mRadioButtonGooseneck;

    /**
     * R1TextView for trailer type image.
     */
    private ImageView mImageViewTrailerType;

    /**
     * Variable to store back button image.
     */
    private LinearLayout mLinarLayoutBackButtonContainer;

    /**
     * Variable is used to keep the instance of DialogInterface.
     */
    private DialogInterface.OnDismissListener mOnPopupDismissListener;


    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);

    public TrailerTypeFragment() {
        // Required empty public constructor
    }

    /**
     * @brief Lifecycle method onStart.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (getDialog() == null) {
            return;
        }
        int width = ViewGroup.LayoutParams.MATCH_PARENT;
        int height = ViewGroup.LayoutParams.MATCH_PARENT;
        getDialog().getWindow().setLayout(width, height);
        getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        TraceLog.exitLog();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * @brief Lifecycle method onCreateView
     * @param inflater : inflater
     * @param container : container
     * @param savedInstanceState : savedInstanceState
     * @return view
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_trailer_type, container, false);
        initView(view);

        TraceLog.exitLog();
        return view;
    }

    /**
     * @param view : view
     * @brief This method is used to initialize the view objects
     */
    private void initView(View view) {
        TraceLog.entryLog();
        mTextViewHeaderTitle = view.findViewById(R.id.text_view_header_title);
        mLinarLayoutBackButtonContainer = view.findViewById(R.id.linar_layout_back_button_container);
        mRadioButtonConventional = view.findViewById(R.id.radio_button_conventional);
        mRadioButtonGooseneck = view.findViewById(R.id.radio_button_gooseneck);
        mImageViewTrailerType = view.findViewById(R.id.imageview_camera_place_holder
        );

        mRadioButtonConventional.setButtonDrawable(Util.getImageFromResourceManager(view.getContext(),
                UiResourceConstant.TOGGLE_BUTTON_STATES));
        mRadioButtonGooseneck.setButtonDrawable(Util.getImageFromResourceManager(view.getContext(),
                UiResourceConstant.TOGGLE_BUTTON_STATES));

        mLinarLayoutBackButtonContainer.setOnClickListener(this);
        mRadioButtonConventional.setOnClickListener(this);
        mRadioButtonGooseneck.setOnClickListener(this);
        updateView();
        TraceLog.exitLog();
    }

    /**
     * This method is used to set the listener instance.
     *
     * @param mOnPopupDismissListener : instance of DialogInterface.
     */
    public void setOnPopupDismissListener(DialogInterface.OnDismissListener mOnPopupDismissListener) {
        this.mOnPopupDismissListener = mOnPopupDismissListener;
    }

    /**
     * @brief life cycle method of onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.startObserver();
        TraceLog.exitLog();

    }

    /**
     * @brief life cycle method of onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update trailer settings view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewHeaderTitle != null) {
            mTextViewHeaderTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TRAILER_SETTINGS_TRAILER_TYPE));
            if (SystemSettingsInterfaceManager.getInstance().getStatus(
                    SysInterfaceConstant.Kind.TRAILER_TYPE) == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                TraceLog.log(Log.INFO, "TrailerTypeFragment:", "Trailer type:- conventional");
                mRadioButtonConventional.setChecked(true);
                mRadioButtonGooseneck.setChecked(false);
                mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_TRAILER_CONVENTIONAL));
            } else if (SystemSettingsInterfaceManager.getInstance().getStatus(
                    SysInterfaceConstant.Kind.TRAILER_TYPE) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                TraceLog.log(Log.INFO, "TrailerTypeFragment:", "Trailer type:- gooseneck");
                mRadioButtonConventional.setChecked(false);
                mRadioButtonGooseneck.setChecked(true);
                mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_TRAILER_GOOSENECK));
            } else {
                TraceLog.log(Log.WARN, "TrailerTypeFragment:", "None of the button selected");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update trailer type view auto update.
     */
    public void notifyTrailerType(int id, int value) {
        TraceLog.entryLog();

        if (value == VehicleHmiConstants.TrailerTypeValue.CONVENTIONAL) {
            TraceLog.log(Log.INFO, "TrailerTypeFragment:", "Trailer type:- conventional");
            mRadioButtonConventional.setChecked(true);
            mRadioButtonGooseneck.setChecked(false);
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_CONVENTIONAL));
        } else if (value == VehicleHmiConstants.TrailerTypeValue.GOOSNECK) {
            TraceLog.log(Log.INFO, "TrailerTypeFragment:", "Trailer type:- gooseneck");
            mRadioButtonConventional.setChecked(false);
            mRadioButtonGooseneck.setChecked(true);
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_GOOSENECK));
        } else {
            TraceLog.log(Log.WARN, "TrailerTypeFragment:", "None of the button selected" + id);
        }

        TraceLog.exitLog();
    }

    /**
     * @param view : view
     * @brief Method to handle click listener of views.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int btnId = view.getId();
        if (btnId == R.id.linar_layout_back_button_container) {
            onBackButtonPressed();
        } else if (btnId == R.id.radio_button_conventional) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onClick conventional radio button");
            mRadioButtonConventional.setChecked(true);
            mRadioButtonGooseneck.setChecked(false);
            mVehicleSettingsDetailPresenter.updateTrailerSurroundCameraData(
                    SysInterfaceConstant.Kind.TRAILER_TYPE, VehicleHmiConstants.DEFAULT_INT_VALUE);
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_CONVENTIONAL));
        } else if (btnId == R.id.radio_button_gooseneck) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onClick gooseneck radio button");
            mRadioButtonConventional.setChecked(false);
            mRadioButtonGooseneck.setChecked(true);
            mVehicleSettingsDetailPresenter.updateTrailerSurroundCameraData(SysInterfaceConstant.Kind.TRAILER_TYPE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            mImageViewTrailerType.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_TRAILER_GOOSENECK));

        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "onClick else executed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling back button press.
     */
    private void onBackButtonPressed() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "Trailer Type Fragment:", "Back button pressed");
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Lifecycle method onStop()
     */
    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        TraceLog.exitLog();
    }

    /**
     * @param showHide : show or hide
     * @brief Method is used to set the visibility of control tab
     */
    private void hideViewPagerTab(boolean showHide) {
        TraceLog.entryLog();
        Fragment fragment = Objects.requireNonNull(getActivity()).getSupportFragmentManager()
                .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
        if (fragment instanceof VehicleMainFragment) {
            ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "TrailerTypeFragment:", "onRootViewUpdate()");
        TraceLog.exitLog();

    }

    /**
     * @param dialog : reference of DialogInterface.
     * @brief This method is used to notify on popup close.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        if (mOnPopupDismissListener != null) {
            mOnPopupDismissListener.onDismiss(dialog);
        }
    }

}
