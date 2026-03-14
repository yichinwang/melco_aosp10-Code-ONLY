/**
 * @file VehicleSettingsInfoFragment.java
 * @brief VehicleSettingsInfoFragment loads information view for Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.INumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.NumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.UserProfileKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Objects;

/**
 * @brief VehicleSettingsInfoFragment loads information view for Settings.
 */
public class VehicleSettingsInfoFragment extends DialogFragment implements View.OnClickListener, INumberPicker {

    /**
     * Instance of VehicleTripListAdapter;
     */
    private static VehicleSettingsDetailAdapter sVehicleSettingsDetailAdapter;

    /**
     * Instance of IUtil class.
     */
    private static Util sUtil = new Util();

    /**
     * Member variable to hold the instance of title text
     */
    TextView mTitle;

    /**
     * Member variable to hold the instance of message text
     */
    TextView mMessage;

    /**
     * Member variable to hold the instance of description text
     */
    TextView mDesc;

    /**
     * Member variable to hold the instance of selector linear layout
     */
    LinearLayout mLinearLayoutSelector;

    /**
     * Member variable to hold the instance of radio linear layout
     */
    LinearLayout mLinearLayoutRadio;

    /**
     * Member variable to hold the instance of check box linear layout
     */
    LinearLayout mLinearLayoutCheck;

    /**
     * Instance of VehicleSettingsDetailAdapter.ItemClickListener
     */
    VehicleSettingsDetailAdapter.ItemClickListener mListener;

    /**
     * Instance of AlertDialog
     */
    AlertDialog.Builder mBuilder;


    /**
     * RadioGroup for grouping Radio buttons.
     */
    private RadioGroup mRadioGroup;

    /**
     * RadioButtons for selecting first radio button.
     */
    private RadioButton mRadioButtonFirst;

    /**
     * RadioButtons for selecting second radio button.
     */
    private RadioButton mRadioButtonSecond;

    /**
     * RadioButtons for selecting third radio button.
     */
    private RadioButton mRadioButtonThird;

    /**
     * Instance of NumberPicker.
     */
    private NumberPicker mNumberPicker;

    /**
     * Instance of ToggleButton.
     */
    private ToggleButton mToggleButton;

    /**
     * List OF Radio Buttons
     */
    private ArrayList<RadioButton> mRadioButtonArrayList = new ArrayList<>();

    /**
     * Instance of close button image view
     */
    private ImageView mImageViewCloseButton;

    /**
     * Instance of Setting list item
     */
    private SettingsListItem mSettingsListItem;

    private int mAdapterPostion;

    /**
     * Instance of user image view
     */
    private ImageView mUserImage;

    /**
     * Outer ConstraintLayout for touch area highlights.
     */
    private ConstraintLayout mSelectView;

    /**
     * Inner ConstraintLayout for touch area highlights
     */
    private ConstraintLayout mSelectSubView;


    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of VehicleSettingsDetailModel class.
     */
    private VehicleSettingsDetailModel mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();

    /**
     * Instance of SettingsListItem arraylist.
     */
    private ArrayList<SettingsListItem> mSettingDetailListItems = new ArrayList<>();


    private IVehicleSettingsInfoListener mVehicleSettingsInfoListener
        = new IVehicleSettingsInfoListener() {
            @Override
        public void notify(int value) {
                if (mSettingsListItem.getSettingPossibleValues() != null) {
                    int buttonType = sUtil.getButtonType(mSettingsListItem.getSettingId(),
                        mSettingsListItem.getSettingPossibleValues());
                    if (buttonType == VsmServiceInterfaceConstants.ButtonType.RADIO
                        || buttonType == VsmServiceInterfaceConstants.ButtonType.ARROW) {
                            if (value < mRadioButtonArrayList.size()) {
                            mRadioButtonArrayList.get(value).setChecked(true);
                            mSettingsListItem.setSettingValue(value);
                        }
                    } else if (buttonType == VsmServiceInterfaceConstants.ButtonType.SELECTOR) {
                        mNumberPicker.setNumberPickerCurrentValue(value);
                    } else if (buttonType == VsmServiceInterfaceConstants.ButtonType.TOGGLE
                           || buttonType == VsmServiceInterfaceConstants.ButtonType.SELECT
                        || buttonType == VsmServiceInterfaceConstants.ButtonType.TOGGLE_TEXT) {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "InfoPopup : "
                            + buttonType + " value : " + value);
                        if (value == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            mToggleButton.setChecked(true);
                            mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.CHECKBOX_ON));
                        } else {
                            mToggleButton.setChecked(false);
                            mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.CHECKBOX_OFF));
                        }
                    } else {
                        TraceLog.log(Log.INFO, "VSIF notify", "Notify VehicleSettingsInfoFragment else");
                    }

                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid button type");
                }
            }
        };

    /**
     * Default Constructor
     */
    public VehicleSettingsInfoFragment() {

    }

    /**
     * @param settingItem : Setting Item
     * @return VehicleSettingsInfoFragment : Instance of VehicleSettingsInfoFragment
     * @brief Method to create the instance of the Fragment
     */
    public static VehicleSettingsInfoFragment newInstance(SettingsListItem settingItem) {
        VehicleSettingsInfoFragment fragment = new VehicleSettingsInfoFragment();
        Bundle args = new Bundle();
        args.putParcelable("setting_item", settingItem);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     * @brief Method to set listener
     */
    public void setListener(VehicleSettingsDetailAdapter.ItemClickListener listener,
                            int settingId, int position) {
        mListener = listener;
        mAdapterPostion = position;
        mListener.onInfoFragListener(settingId, mVehicleSettingsInfoListener);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setStyle(DialogFragment.STYLE_NO_FRAME, R.style.FullScreenDialog);
        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.FullScreenDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout
            .fragment_vehicle_settings_info, container);

        mSettingsListItem = (SettingsListItem) getArguments().getParcelable("setting_item");
        mScreenResolution = ScreenResolution.getInstance(getContext());
        mTitle = view.findViewById(R.id.text_view_title);
        mMessage = view.findViewById(R.id.text_view_message1);
        mDesc = view.findViewById(R.id.text_view_mess);
        mImageViewCloseButton = view.findViewById(R.id.image_view_icon_close);
        mLinearLayoutSelector = view.findViewById(R.id.linear_layout_selector);
        mLinearLayoutRadio = view.findViewById(R.id.linear_layout_radio);
        mLinearLayoutCheck = view.findViewById(R.id.linear_layout_check);
        mRadioGroup = view.findViewById(R.id.radio_group_display_setting);
        mRadioButtonFirst = view.findViewById(R.id.radio_button_label1);
        mRadioButtonSecond = view.findViewById(R.id.radio_button_label2);
        mRadioButtonThird = view.findViewById(R.id.radio_button_label3);
        mNumberPicker = view.findViewById(R.id.number_picker_display_setting);
        mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
        mUserImage = view.findViewById(R.id.image_view_icon_user);
        sVehicleSettingsDetailAdapter.sIsInfoPopupOpen = false;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mSettingsListItem.getSettingId() : "
            + mSettingsListItem.getSettingId());

        if (isThirdLevelSettingDetail(mSettingsListItem.getSettingId())) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Three radio button ");
            mRadioButtonArrayList.add(mRadioButtonFirst);
            mRadioButtonArrayList.add(mRadioButtonSecond);
            mRadioButtonArrayList.add(mRadioButtonThird);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Two radio button ");
            mRadioButtonArrayList.add(mRadioButtonThird);
            mRadioButtonArrayList.add(mRadioButtonSecond);
            mRadioButtonArrayList.add(mRadioButtonFirst);
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "InfoPopupsize1 : "
            + mRadioButtonArrayList.size());

        mRadioButtonFirst.setOnClickListener(this);
        mRadioButtonSecond.setOnClickListener(this);
        mRadioButtonThird.setOnClickListener(this);
        mToggleButton.setOnClickListener(this);
        mRadioGroup.setOnClickListener(this);
        mNumberPicker.addPresenterListener(this);

        mRadioButtonFirst.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
            Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                UiResourceConstant.TOGGLE_BUTTON_STATES), null);
        mRadioButtonSecond.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
            Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                UiResourceConstant.TOGGLE_BUTTON_STATES), null);
        mRadioButtonThird.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
            Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                UiResourceConstant.TOGGLE_BUTTON_STATES), null);

        mRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_button_label1) {
                //mRadioButtonFirst.setSelected(true);
                mRadioButtonSecond.setSelected(false);
                mRadioButtonThird.setSelected(false);
                mRadioButtonFirst.setClickable(false);
                mRadioButtonSecond.setClickable(true);
                mRadioButtonThird.setClickable(true);
            } else if (checkedId == R.id.radio_button_label2) {
                mRadioButtonFirst.setSelected(false);
                //mRadioButtonSecond.setSelected(true);
                mRadioButtonFirst.setClickable(true);
                mRadioButtonSecond.setClickable(false);
                mRadioButtonThird.setClickable(true);
                mRadioButtonThird.setSelected(false);
            } else if (checkedId == R.id.radio_button_label3) {
                mRadioButtonFirst.setSelected(false);
                mRadioButtonSecond.setSelected(false);
                //mRadioButtonThird.setSelected(true);
                mRadioButtonFirst.setClickable(true);
                mRadioButtonSecond.setClickable(true);
                mRadioButtonThird.setClickable(false);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VehicleSettingsInfoFragment RB CheckedId");
            }
        });

        int buttonType = sUtil.getButtonType(mSettingsListItem.getSettingId(),
            mSettingsListItem.getSettingPossibleValues());
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "VehicleSettingsInfoFragment buttonType = " + buttonType);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "VehicleSettingsInfoFragment Setting ID = " + mSettingsListItem.getSettingId()
                + " mSettingsListItem.getSettingPossibleValues()"
                + mSettingsListItem.getSettingPossibleValues());
        int mScreenSize = mScreenResolution.getScreenSize();
        if ((isThirdLevelSettingDetail(mSettingsListItem.getSettingId()))
            && (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)
            && (buttonType == VsmServiceInterfaceConstants.ButtonType.ARROW)) {
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsInfoDetailList(mSettingsListItem.getSettingId());
            SettingsListItem mmSettingsListItem;

            for (int i = mSettingDetailListItems.size() - 1; i >= 0; i--) {
                mmSettingsListItem = mSettingDetailListItems.get(i);
                mRadioButtonArrayList.get(i).setVisibility(View.VISIBLE);
                mRadioButtonArrayList.get(i).setText(sUtil
                    .propertyToString(getContext(), mmSettingsListItem.getSettingId()));

                if (mmSettingsListItem.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                    mRadioButtonArrayList.get(i).setChecked(true);
                }
            }
            if (mSettingsListItem.getSettingId() == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                int getAutoOnDriverComfort = mVehicleSettingsDetailModel.getAutoOnDriverComfort();
                String settingPropertyName;
                settingPropertyName = getAutoOnDriverSettingName(getAutoOnDriverComfort);
                mTitle.setText(settingPropertyName);

            } else {

                mTitle.setText(sUtil.propertyToString(getContext(), mSettingsListItem.getSettingId()));

            }

            String description = sUtil.getStringResource(getContext(), UiResourceConstant
                .PROFILE_SETTING_CONFIRMATION_TEXT);
            mDesc.setText(description);
            mMessage.setText(sUtil.getSettingDescriptionMessage(getContext(),
                mSettingsListItem.getSettingId()));
            mImageViewCloseButton.setOnClickListener(this);

        } else {

            if (buttonType == VsmServiceInterfaceConstants.ButtonType.RADIO) {
                if (mSettingsListItem.getSettingPossibleValues() != null) {
                    for (int i = 0; i < mSettingsListItem.getSettingPossibleValues().length; i++) {
                        mRadioButtonArrayList.get(i).setVisibility(View.VISIBLE);
                        mRadioButtonArrayList.get(i).setText(sUtil.checkBoxToString(getContext(),
                            mSettingsListItem.getSettingPossibleValues()[i]));
                        if (i == mSettingsListItem.getSettingValue()) {
                            mRadioButtonArrayList.get(i).setChecked(true);
                        }
                    }

                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "InfoPopup : values"
                        + mSettingsListItem.getSettingPossibleValues().length);
                    if (mSettingsListItem.getSettingPossibleValues().length
                        == VehicleHmiConstants.MAX_RADIO_INDEX_CHECKED) {
                        mRadioButtonArrayList.get(VehicleHmiConstants.MAX_RADIO_INDEX_CHECKED)
                            .setVisibility(View.GONE);
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "InfoPopup : 3rd Rg hiddedn");
                    }
                    mLinearLayoutSelector.setVisibility(View.GONE);
                    mLinearLayoutRadio.setVisibility(View.VISIBLE);
                    mLinearLayoutCheck.setVisibility(View.GONE);

                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "InfoPopup : getSettingPossibleValues are null");
                }

            } else if (buttonType == VsmServiceInterfaceConstants.ButtonType.SELECTOR) {
                boolean applyStepBasisIncrement;

                switch (mSettingsListItem.getSettingId()) {
                    case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                    case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY:
                    case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                    case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY:
                    case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                    case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                    case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                        applyStepBasisIncrement = true;
                        break;
                    default:
                        applyStepBasisIncrement = false;
                        break;
                }

                if (applyStepBasisIncrement) {
                    mNumberPicker.setMinMaxBasedOnIndex(mSettingsListItem.getSettingPossibleValues());
                } else {
                    mNumberPicker.setMinMax(mSettingsListItem.getSettingPossibleValues());
                }

                if (mSettingsListItem.getSettingUnit() != null) {
                    mNumberPicker.setArrayOfNumPickerUnit(
                        sUtil.getUnit(mSettingsListItem.getSettingUnit()));
                }

                mNumberPicker.setNumberPickerCurrentValue(mSettingsListItem.getSettingValue());
                mLinearLayoutSelector.setVisibility(View.VISIBLE);
                mLinearLayoutRadio.setVisibility(View.GONE);
                mLinearLayoutCheck.setVisibility(View.GONE);
            } else if (buttonType == VsmServiceInterfaceConstants.ButtonType.TOGGLE
                || buttonType == VsmServiceInterfaceConstants.ButtonType.SELECT
                || buttonType == VsmServiceInterfaceConstants.ButtonType.TOGGLE_TEXT) {
                mToggleButton.setText(sUtil.propertyToString(getContext(),
                    mSettingsListItem.getSettingId()));
                if (mSettingsListItem.getSettingValue() == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    mToggleButton.setChecked(true);
                    mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.CHECKBOX_ON));
                } else {
                    mToggleButton.setChecked(false);
                    mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.CHECKBOX_OFF));
                }
                mLinearLayoutSelector.setVisibility(View.GONE);
                mLinearLayoutRadio.setVisibility(View.GONE);
                mLinearLayoutCheck.setVisibility(View.VISIBLE);
            } else if (buttonType == VsmServiceInterfaceConstants.ButtonType.ARROW) {
                mLinearLayoutSelector.setVisibility(View.GONE);
                mLinearLayoutRadio.setVisibility(View.GONE);
                mLinearLayoutCheck.setVisibility(View.GONE);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid buttonType");
            }

            if (mSettingsListItem.getSettingId() == VsmServiceInterfaceConstants.Kind.SET_DATE) {
                String title = sUtil.propertyToString(getContext(), mSettingsListItem
                    .getSettingId());
                title = sUtil.getFormattedDate(title, mSettingsListItem
                    .getSettingPossibleValues());
                mTitle.setText(title);
            } else if (mSettingsListItem.getSettingId() == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                int getAutoOnDriverComfort = mVehicleSettingsDetailModel.getAutoOnDriverComfort();
                String settingPropertyName;
                settingPropertyName = getAutoOnDriverSettingName(getAutoOnDriverComfort);
                mTitle.setText(settingPropertyName);
            } else {
                mTitle.setText(sUtil.propertyToString(getContext(), mSettingsListItem.getSettingId()));
            }
            //mDesc.setText("This setting is saved in your profile");
            String description = sUtil.getStringResource(getContext(), UiResourceConstant
                .PROFILE_SETTING_CONFIRMATION_TEXT);
            mDesc.setText(description);
            mMessage.setText(sUtil.getSettingDescriptionMessage(getContext(),
                mSettingsListItem.getSettingId()));
            //mMessage.setText("This is sample message and it will show when real value exists");
            mImageViewCloseButton.setOnClickListener(this);

            UserProfileKindType userProfileKindType = new UserProfileKindType();
            if (userProfileKindType.showSettingSavedSystemSettingKind(mSettingsListItem.getSettingId())
                || userProfileKindType.showSettingSavedVsmKind(mSettingsListItem.getSettingId())) {
                mDesc.setVisibility(View.VISIBLE);
                mUserImage.setVisibility(View.VISIBLE);
            } else {
                mDesc.setVisibility(View.GONE);
                mUserImage.setVisibility(View.GONE);
            }

        }

        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
            .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

    }


    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            Objects.requireNonNull(dialog.getWindow()).setLayout(width, height);
            //dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            //dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            //setStyle(DialogFragment.STYLE_NO_FRAME, android.R.style.f);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroy() {
        if (mListener != null) {
            mListener.onInfoFragListener(VehicleHmiConstants.INVALID_INT_VALUE, null);
        }
        super.onDestroy();
    }

    /**
     * @param view : Instance of the view which is clicked.
     * @brief This method is invoked when view is clicked.
     */
    @Override
    public void onClick(View view) {
        int buttonType = sUtil.getButtonType(mSettingsListItem.getSettingId(),
            mSettingsListItem.getSettingPossibleValues());
        if (view.getId() == R.id.image_view_icon_close) {
            dismiss();
        } else if (view.getId() == R.id.toggle_button_setting_detail) {
            if (mToggleButton.isChecked()) {
                if (buttonType == VsmServiceInterfaceConstants.ButtonType.SELECT) {
                    TraceLog.log(Log.INFO, "InfoFeagment",
                        "onClickcheck_SELECT_mSettingsListItem.getSettingId()"
                            + mSettingsListItem.getSettingId() + "index"
                            + mSettingsListItem.getSettingId() + "adapterPostion" + mAdapterPostion);

                    mListener.onSelectListClick(view, mAdapterPostion, true);
                } else {
                    mListener.onToggleListClick(view, mAdapterPostion, true,
                        true);
                }
                mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.CHECKBOX_ON));
            } else {

                if (buttonType == VsmServiceInterfaceConstants.ButtonType.SELECT) {
                    mListener.onSelectListClick(view, mAdapterPostion, true);
                } else {
                    mListener.onToggleListClick(view, mAdapterPostion, false,
                        true);
                }
                mToggleButton.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.CHECKBOX_OFF));
            }
            hidePopup();
        } else if (view.getId() == R.id.radio_button_label1) {

            mListener.onRadioListClick(view, mAdapterPostion, mRadioButtonArrayList, true);
            hidePopup();
        } else if (view.getId() == R.id.radio_button_label2) {

            mListener.onRadioListClick(view, mAdapterPostion, mRadioButtonArrayList, true);
            hidePopup();
        } else if (view.getId() == R.id.radio_button_label3) {
            mListener.onRadioListClick(view, mAdapterPostion, mRadioButtonArrayList, true);
            hidePopup();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid view Id");
        }
    }

    /**
     * NumberPicker onClick
     */
    @Override
    public void onClick() {

        mListener.onNumberPickerClick(mAdapterPostion, mNumberPicker
            .getNumberPickerValue());
    }

    /**
     * NumberPicker onLongClick
     */
    @Override
    public void onLongClick(int value) {

        mListener.onNumberPickerClick(mAdapterPostion, value);
        mListener.onNumberPickerLongClick();
    }

    /**
     * NumberPicker onLongClickRelease
     */
    @Override
    public void onLongClickRelease() {
        mListener.onNumberPickerClick(mAdapterPostion, mNumberPicker.getNumberPickerValue());

    }

    /**
     * NumberPicker on click
     */
    @Override
    public void onTouch(MotionEvent event) {

    }

    /**
     * @brief Method to hide info popup
     */
    public void hidePopup() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSIF " + "hidePopup called");
        TraceLog.entryLog();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @param propertyType : Setting Type Id
     * @return boolean : third level setting status
     * @brief Method to check if the setting detail is showing in third level
     */
    private boolean isThirdLevelSettingDetail(int propertyType) {
        TraceLog.entryLog();
        boolean result;
        int screenSize = mScreenResolution.getScreenSize();
        switch (propertyType) {
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                result = true;
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                if ((mVehicleSettingsDetailModel.getVehicleModel()
                    == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || mVehicleSettingsDetailModel.getVehicleModel()
                    == VsmServiceInterfaceConstants.VehicleModel.FASTBACK)
                    && (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                    result = true;
                } else {
                    result = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                result = true;
                break;
            default:
                result = false;
                break;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @param settingIndex : Setting Index
     * @return String : transformed setting name
     * @brief Method to set setting name of Auto on driver
     */
    private String getAutoOnDriverSettingName(int settingIndex) {
        TraceLog.entryLog();
        String propertyName = Util.getStringResource(getContext(), UiResourceConstant.AUTO_ON_SETTING);
        if (sUtil.isPnetArchitecture()) {
            propertyName = Util.getStringResource(getContext(),
                UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);
        } else if (VsmServiceInterfaceManager.getInstance().isDT25()) {
            propertyName = Util.getStringResource(getContext(),
                    UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);
        } else {
            switch (settingIndex) {
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(getContext(),
                        UiResourceConstant.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_STEERING_WHEEL:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(getContext(),
                        UiResourceConstant.HEATED_SEAT_STEERING_WHEEL);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_VENTED_SEAT:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(getContext(),
                        UiResourceConstant.HEATED_SEAT_VENTED_SEAT);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(getContext(), UiResourceConstant.HEATED_SEAT);
                    break;
                default:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(getContext(), UiResourceConstant.HEATED_SEAT);
            }
        }
        TraceLog.exitLog();
        return propertyName;
    }

}