/**
 * @file EncryptDeviceFragment.java
 * @brief EncryptDeviceFragment implements the functionality to Encrypt Device
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.system.information;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief EncryptDeviceFragment implements the functionality to Encrypt Device
 */
public class EncryptDeviceFragment extends Fragment implements View.OnClickListener, IAudioSettingsView {

    /**
     * Instance of Header Detail text view
     */
    private TextView mHeaderDetailTextView;

    /**
     * Instance of Header text view
     */
    private TextView mHeaderTextView;

    /**
     * Instance of Encrypt Device button
     */
    private Button mEncryptDeviceButton;

    /**
     * Member variable to hold the value of number of Encrypt Device button click
     */
    private int mButtonCount;

    /**
     * Instance of back button Image View
     */
    private ImageView mImageViewBack;

    private Data mData = Data.getInstance();

    /**
     * Member variable to hold the instance of VehicleSettingsDetailPresenter
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_encrypt_device, container, false);

        mHeaderDetailTextView = view.findViewById(R.id.text_view_header);
        mEncryptDeviceButton = view.findViewById(R.id.button_encrypt_phone);
        mImageViewBack = view.findViewById(R.id.image_back_button);
        mHeaderTextView = view.findViewById(R.id.text_settings_item_title);

        mHeaderDetailTextView.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.ENCRYPT_DEVICE_HEADER_1));
        mHeaderTextView.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.ENCRYPT_DEVICE_HEADER_TEXT));
        mEncryptDeviceButton.setOnClickListener(this);
        mImageViewBack.setOnClickListener(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.button_encrypt_phone) {
            mButtonCount = mButtonCount + VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            if (mButtonCount == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                mButtonCount = VehicleHmiConstants.DEFAULT_INT_VALUE;
            } else if (mButtonCount == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                mHeaderDetailTextView.setText(Util.getStringResource(view.getContext(),
                        UiResourceConstant.ENCRYPT_DEVICE_HEADER_2));
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ButtonCount");
            }
        } else if (viewId == R.id.image_back_button) {
            int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "ismIsFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mData.setmIsFromSettingsContainer(true);
            } else {
                mData.setmIsFromSettingsContainer(false);
            }
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the value when notify called from service.
     * @param id : Property Id.
     * @param value : updated value.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "ismIsFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mData.setmIsFromSettingsContainer(true);
        } else {
            mData.setmIsFromSettingsContainer(false);
        }
        mVehicleSettingsDetailPresenter.updateView();
    }
}
