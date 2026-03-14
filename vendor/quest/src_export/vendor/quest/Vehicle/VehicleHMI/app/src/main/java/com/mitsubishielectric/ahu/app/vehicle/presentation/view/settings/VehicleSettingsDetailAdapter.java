/**
 * @file VehicleSettingsDetailAdapter.java
 * @brief VehicleSettingsDetailAdapter is the adapter class for the Setting Detail List
 *     RecyclerView.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.os.ConfigurationCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.INumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.NumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.RelativeRadioGroup;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.CustomImageSpan;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.ButtonType;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief VehicleSettingsDetailAdapter is the adapter class for the Setting Detail List Recycler
   View.
 */
public class VehicleSettingsDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Variable to hold a boolean value to identify trailer surround camera vailability.
     */
    public static boolean sIsTrailerSurroundCameraAvailable = false;

    /**
     * Instance of boolean to hmi info popup open state.
     */
    public static boolean sIsInfoPopupOpen = false;

    /**
     * Instance of list to store SettingsDetailItem.
     */
    private static List<SettingsListItem> sSettingListItem = new ArrayList<>();

    /**
     * Instance of Current selected position by Tune Knob.
     */
    private static int sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;

    /**
     * Instance of IUtil class.
     */
    private static Util sUtil = new Util();

    /**
     * Instance of RecyclearView.
     */
    private static RecyclerView sRecyclerView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ItemClickListener Class.
     */
    private VehicleSettingsDetailAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;

    /**
     * Instance of Handler.
     */
    private Handler mDataHandler = new Handler();

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
        VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * String constant hmi resources project.
     */
    private boolean mIconEnable = true;

    /**
     * Instance of VehicleSettingsInfoFragment.
     */
    private VehicleSettingsInfoFragment mVehicleSettingsInfoFragment;

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyDataSetRunnable implements Runnable {

        public NotifyDataSetRunnable() {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "NotifyDataSetRunnable: ");
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            VehicleSettingsDetailAdapter.this.notifyDataSetChanged();
        }
    }

    /**
     * @param settingListItem : Pass the Settings Detail list array into the constructor.
     * @param listener        : Listener for Recycler View.
     * @brief Constructor class
     */
    public VehicleSettingsDetailAdapter(List<SettingsListItem> settingListItem,
                                        ItemClickListener listener, boolean clickable) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        if (settingListItem != null) {
            this.sSettingListItem = new ArrayList<>(settingListItem);
        }
        this.mListener = listener;
        this.mClickable = clickable;

        mData.setmDriverDistractionStatus(JudgmentState.NOT_RESTRICTED);
    }

    /**
     * @param recyclerView : Reference to RecyclearView.
     * @brief Called once attached to RecyclearView.
     */
    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.sRecyclerView = recyclerView;
    }

    /**
     * @param parent   : Parent view group.
     * @param viewType : view type of the new list.
     * @return RecyclerView.ViewHolder : Returns a new RecyclerView.ViewHolder.
     * @brief Called when a new Settings list item need to be created.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                      int viewType) {
        TraceLog.entryLog();

        View view;
        RecyclerView.ViewHolder viewHolder;
        switch (viewType) {
            case ButtonType.TOGGLE:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_toggle);
                viewHolder = new VehicleSettingsToggleListViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignToggleViewHolderReference(
                    (VehicleSettingsToggleListViewHolder) viewHolder);
                break;

            case ButtonType.TOGGLE_TEXT:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_select_toggle_text);
                viewHolder = new VehicleSettingsToggleListTextViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignToggleTextViewHolderReference(
                    (VehicleSettingsToggleListTextViewHolder) viewHolder);
                break;

            case ButtonType.MULTITEXTTOGGLE:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_multitext_toggle);
                viewHolder = new VehicleSettingsMultiTextToggleListViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignMultiTextToggleViewHolderReference(
                    (VehicleSettingsMultiTextToggleListViewHolder) viewHolder);

                break;
            case ButtonType.SELECTOR:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_increment);
                viewHolder = new VehicleSettingsDetailNumberPickerViewHolder(view,
                    mListener);
                VehicleSettingsDetailsFragment.assignNumberPickerViewHolderReference(
                    (VehicleSettingsDetailNumberPickerViewHolder) viewHolder);
                break;
            case ButtonType.RADIO:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_radio);
                viewHolder = new VehicleSettingsListRadioViewHolder(view, mListener);
                VehicleSettingsDetailsFragment.assignRadioViewHolderReference(
                    (VehicleSettingsListRadioViewHolder) viewHolder);
                break;
            case ButtonType.RADIOTWOROWS:
                view = getChildView(parent, R.layout
                    .vehicle_settings_detail_list_item_radio_multi_rows);
                viewHolder = new VehicleSettingsListRadioViewTwoRowsHolder(view,
                    mListener);
                VehicleSettingsDetailsFragment.assignRadioTwoRowsViewHolderReference(
                    (VehicleSettingsListRadioViewTwoRowsHolder) viewHolder);
                break;
            case ButtonType.ARROW:
                view = getChildView(parent, R.layout.vehicle_setting_detail_list_item_with_arrow);
                viewHolder = new VehicleSettingsListViewHolderWithArrow(view, mListener,
                    mClickable);
                VehicleSettingsDetailsFragment.assignArrowViewHolderReference(
                    (VehicleSettingsListViewHolderWithArrow) viewHolder);
                break;

            case ButtonType.ARROWVALUE:
                view = getChildView(parent, R.layout
                    .vehicle_setting_detail_list_item_with_arrow_and_value);
                viewHolder = new VehicleSettingsListViewHolderWithArrowAndValue(view, mListener,
                    mClickable);
                VehicleSettingsDetailsFragment.assignArrowWithValueViewHolderReference(
                    (VehicleSettingsListViewHolderWithArrowAndValue) viewHolder);
                break;
            case ButtonType.SELECT:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_select);
                viewHolder = new VehicleSettingsListViewHolderSelect(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignSelectViewHolderReference(
                    (VehicleSettingsListViewHolderSelect) viewHolder);
                break;
            case ButtonType.SELECT_RADIO:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_select_radio);
                viewHolder = new VehicleSettingsListViewHolderSelectRadio(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignSelectRadioViewHolderReference(
                    (VehicleSettingsListViewHolderSelectRadio) viewHolder);
                break;
            case ButtonType.OPTION_TEXT:
                view = getChildView(parent, R.layout.vehicle_setting_detail_list_option_text);
                viewHolder = new VehicleSettingsListOptionTextViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignOptionTextViewHolderReference(
                    (VehicleSettingsListOptionTextViewHolder) viewHolder);
                break;
            case ButtonType.BUTTONS:
                view = getChildView(parent, R.layout.vehicle_settings_detail_list_item_buttons);
                viewHolder = new VehicleSettingsButtonsListViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignButtonsViewHolderReference(
                    (VehicleSettingsButtonsListViewHolder) viewHolder);
                break;
            case ButtonType.ARROW_WITH_ICONS:
                view = getChildView(parent, R.layout.vehicle_setting_detail_list_item_with_icon_and_arrow);
                viewHolder = new VehicleSettingsListViewHolderArrowWithIcons(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignArrowsWithIconsViewHolderReference(
                    (VehicleSettingsListViewHolderArrowWithIcons) viewHolder);
                break;
            case ButtonType.ARROW_WITH_SPACE:
                view = getChildView(parent, R.layout.vehicle_setting_trailer_detail_list_item_with_arrow_with_space);
                viewHolder = new VehicleSettingsListViewHolderArrowWithSpace(view, mListener, mClickable);
                break;
            case ButtonType.TOGGLE_WITH_SPACE:
                view = getChildView(parent, R.layout.vehicle_setting_trailer_detail_list_item_with_toggle);
                viewHolder = new VehicleSettingsToggleSpaceListViewHolder(view, mListener, mClickable);
                break;
            default:
                view = getChildView(parent, R.layout.vehicle_setting_detail_list_item);
                viewHolder = new VehicleSettingsListViewHolder(view, mListener, mClickable);
                VehicleSettingsDetailsFragment.assignDefaultViewHolderReference(
                    (VehicleSettingsListViewHolder) viewHolder);
                break;
        }
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @param holder   : Instance of the VehicleSettingsDetailListViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     * @brief Method to display the data in the Settings Detail list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BIND_HOLDER_VIEW_TYPE, holder.getItemViewType());
        switch (holder.getItemViewType()) {
            case ButtonType.TOGGLE:
                VehicleSettingsToggleListViewHolder lToggleHolder = (VehicleSettingsToggleListViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        lToggleHolder.mToggleButton.setChecked(settingsItemData.getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED);

                        String settingPropertyName;
                        if (settingsItemData.getSettingId() == SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ) {
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                settingPropertyName = Util.getStringResource(holder.itemView.getContext(),
                                    UiResourceConstant.SETTINGS_RADIO_DAB_DE_SELECT_ALL);
                            } else {
                                settingPropertyName = Util.getStringResource(holder.itemView.getContext(),
                                    UiResourceConstant.SETTINGS_RADIO_DAB_SELECT_ALL);
                            }
                        } else {
                            settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                settingsItemData.getSettingId());

                        }
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BIND_HOLDER_SETTING_PROPERTY_NAME,
                            settingPropertyName);
                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            lToggleHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            lToggleHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            mIconEnable = false;
                            ((VehicleSettingsToggleListViewHolder) holder).mViewGrayedOut
                                    .setVisibility(View.VISIBLE);
                            ((VehicleSettingsToggleListViewHolder) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lToggleHolder.mTextViewSettingPropertyName
                                    .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolder.mToggleButton.setBackground(
                                        Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleHolder.mToggleButton.setBackground(
                                        Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                            lToggleHolder.mTextViewSettingPropertyName
                                    .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            lToggleHolder.mToggleButton.setSoundEffectsEnabled(false);

                        } else {
                            mIconEnable = true;
                            ((VehicleSettingsToggleListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.GONE);
                            ((VehicleSettingsToggleListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lToggleHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));

                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }

                            lToggleHolder.mToggleButton.setSoundEffectsEnabled(true);
                        }

                        if (!settingsItemData.getIsEnable()) {
                            mIconEnable = false;
                            lToggleHolder.mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            lToggleHolder
                                .mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                        } else {
                            mIconEnable = true;
                            lToggleHolder.mViewGrayedOut
                                .setVisibility(View.GONE);
                            lToggleHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                        }
                        String currentLanguage = String.valueOf(ConfigurationCompat.getLocales(Resources
                            .getSystem().getConfiguration()));
                        LayoutParams params = lToggleHolder.mTextViewSettingPropertyName.getLayoutParams();
                        if (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = getInfoIcon(holder.itemView.getContext());
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        showInfoPopup(sSettingListItem.get(position), holder, position);
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder.itemView.getContext(),
                                        mIcon);
                                    span.setSpan(mCustomImageSpan, text.length() - 1,
                                        text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, text.length() - 1,
                                        text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lToggleHolder.mTextViewSettingPropertyName.setText(span);
                                lToggleHolder.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lToggleHolder.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                                if (lToggleHolder.mTextViewSettingPropertyName.getLineCount()
                                    > VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    params.height = LayoutParams.WRAP_CONTENT;
                                } else {
                                    params.width = LayoutParams.WRAP_CONTENT;
                                    params.height = LayoutParams.WRAP_CONTENT;
                                }
                                if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    params.width = LayoutParams.WRAP_CONTENT;
                                    params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                } else if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                                    if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.FRENCH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES
                                        || settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS
                                        || settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS
                                        || settingsItemData.getSettingId()
                                        == Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE
                                        || settingsItemData.getSettingId()
                                        == Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                                        || settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES
                                        || settingsItemData.getSettingId()
                                        == Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS
                                        || settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES
                                        || settingsItemData.getSettingId()
                                        == Kind.RESET_WIFI_PASSWORD_PROJECTION
                                        || settingsItemData.getSettingId()
                                        == Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.SPANISH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS
                                        || settingsItemData.getSettingId()
                                        == Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                                        || settingsItemData.getSettingId()
                                        == Kind.RKE_MEMORY_LINK_ENABLE
                                        || settingsItemData.getSettingId()
                                        == Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE
                                        || settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS
                                        || settingsItemData.getSettingId()
                                        == Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                                        || settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER
                                        || settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER
                                        || settingsItemData.getSettingId()
                                        == Kind.DOORS_POWER_LIFT_GATE_ALERT
                                        || settingsItemData.getSettingId()
                                        == Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.PORTUGAL_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS
                                        || settingsItemData.getSettingId()
                                        == Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB
                                        || settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS
                                        || settingsItemData.getSettingId()
                                        == Kind.RKE_MEMORY_LINK_ENABLE
                                        || settingsItemData.getSettingId()
                                        == Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF
                                        || settingsItemData.getSettingId()
                                        == Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS
                                        || settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR
                                        || settingsItemData.getSettingId()
                                        == Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DEUTSCH_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB)
                                        || (settingsItemData.getSettingId()
                                        == Kind.RKE_MEMORY_LINK_ENABLE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF)
                                        || (settingsItemData.getSettingId()
                                        == Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.ITALIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.RUSSIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MIRROR_AUTO_FOLD)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_DELAY)
                                        || (settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.RKE_MEMORY_LINK_ENABLE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB)
                                        || (settingsItemData.getSettingId()
                                        == Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES)
                                        || (settingsItemData.getSettingId()
                                        == Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF)
                                        || (settingsItemData.getSettingId()
                                        == Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DUTCH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || settingsItemData.getSettingId()
                                        == Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                                        || (settingsItemData.getSettingId()
                                        == Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.TURKISH_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.POLISH_STRING_VALUE))
                                        && (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR)
                                        || (settingsItemData.getSettingId()
                                         == Kind.DOORS_POWER_LIFT_GATE_ALERT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.RUSSIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MIRROR_AUTO_FOLD)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)
                                        || (settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.RKE_MEMORY_LINK_ENABLE)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB)
                                        || (settingsItemData.getSettingId()
                                        == Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_POWER_LIFT_GATE_ALERT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.TURKISH_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.POLISH_STRING_VALUE))
                                        && (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                            .contains(VehicleHmiConstants.ARABIC_STRING_VALUE)
                                            && ((settingsItemData.getSettingId()
                                            == Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF))
                                    ) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    } else {
                                        if (settingsItemData.getSettingId()
                                            == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES
                                            || settingsItemData.getSettingId()
                                            == Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES
                                            || settingsItemData.getSettingId()
                                            == Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES) {
                                            params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                            params.height = LayoutParams.WRAP_CONTENT;
                                        }
                                    }
                                } else if (mScreenSize.getData()
                                    == CommonControlConstants
                                    .ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                                    if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.RUSSIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.FRENCH_STRING_VALUE))
                                        && (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DEUTSCH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.POLISH_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.ITALIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;

                                    } else {
                                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                            "currentLanguage - " + currentLanguage);
                                    }

                                } else if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                    if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.ENGILISH_GB_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.PORTUGAL_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DEUTSCH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS
                                        || settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.TURKISH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.SPANISH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.FRENCH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.ITALIAN_STRING_VALUE))
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.POLISH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.MIRROR_RAIN_SENSOR)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_AUTO_UNLOCK_ON_EXIT)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.RUSSIAN_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.SHOW_MAIN_CATEGORY_BAR_LABELS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_DELAY)
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DUTCH_STRING_VALUE)
                                        && (settingsItemData.getSettingId()
                                        == Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS
                                        || (settingsItemData.getSettingId()
                                        == Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else {
                                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                            " mScreenSize.getData() " + mScreenSize.getData());
                                    }
                                } else {
                                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                        "onBindViewHolder : mScreenSize.getData() " + mScreenSize
                                            .getData());
                                }
                                lToggleHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                            } else {
                                params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                params.height = LayoutParams.WRAP_CONTENT;
                                lToggleHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                                lToggleHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            if (mScreenSize.getData()
                                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                                params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                params.height = LayoutParams.WRAP_CONTENT;
                                lToggleHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                            }
                            lToggleHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }
                        if (settingsItemData.getSettingId() == Kind.ACTIVE_PARK_PROX_CHIME) {
                            if (sSettingListItem.get(Util.getPositionOfItemFromList(
                                    Kind.ACTIVE_PARK_MODE,
                                    sSettingListItem)).getSettingValue() == VehicleHmiConstants
                                    .ToggleSelection.NOT_CHECKED && (settingsItemData.getIsEnable())) {
                                mIconEnable = true;
                                lToggleHolder.mViewGrayedOut
                                        .setVisibility(View.GONE);
                                lToggleHolder.mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                                .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                    lToggleHolder.mToggleButton.setBackground(
                                            Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                    UiResourceConstant.CHECKBOX_ON));
                                } else {
                                    lToggleHolder.mToggleButton.setBackground(
                                            Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                    UiResourceConstant.CHECKBOX_OFF));
                                }
                            } else {
                                mIconEnable = false;
                                lToggleHolder.mViewGrayedOut
                                        .setVisibility(View.VISIBLE);
                                lToggleHolder
                                        .mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                                .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                    lToggleHolder.mToggleButton.setBackground(
                                            Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                    UiResourceConstant.CHECKBOX_ON_DISABLED));
                                } else {
                                    lToggleHolder.mToggleButton.setBackground(
                                            Util.getImageFromResourceManager(holder.itemView.getContext(),
                                                    UiResourceConstant.CHECKBOX_OFF_DISABLED));
                                }
                            }
                        }
                    }
                }
                break;
            case ButtonType.TOGGLE_TEXT:
                VehicleSettingsToggleListTextViewHolder lToggleHolderText
                    = (VehicleSettingsToggleListTextViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        lToggleHolderText.mToggleButton.setChecked(settingsItemData.getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED);
                        String settingPropertyName = "";
                        String settingPropertyToggleTextName = "";
                        settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                            settingsItemData.getSettingId());
                        settingPropertyToggleTextName = Util.getStringResource(holder.itemView.getContext(),
                            UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_COMFORT_WITH_VEHICLE);
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "getAutoOnDriverComfort Value : " + mListener.getAutoOnDriverComfort());
                        if (settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                            settingPropertyName = getAutoOnDriverSettingName(mListener.getAutoOnDriverComfort(),
                                holder.itemView.getContext());
                        }

                        //lToggleHolderText.mTextViewToggleLable.setText(settingPropertyToggleTextName);
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "settingPropertyName : " + settingPropertyName);
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BIND_HOLDER_STG_PROP_TOGGLE_TEXT_NAME,
                            settingPropertyToggleTextName);
                        lToggleHolderText.updateTuneKnob(position, sSelectedItemPosition);
                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            mIconEnable = false;
                            ((VehicleSettingsToggleListTextViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            ((VehicleSettingsToggleListTextViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                            lToggleHolderText.mToggleButton.setSoundEffectsEnabled(false);
                        } else {
                            mIconEnable = true;
                            ((VehicleSettingsToggleListTextViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.GONE);
                            ((VehicleSettingsToggleListTextViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lToggleHolderText.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                            lToggleHolderText.mToggleButton.setSoundEffectsEnabled(true);
                        }
                        if (!settingsItemData.getIsEnable()) {
                            mIconEnable = false;
                            lToggleHolderText.mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                        } else {
                            mIconEnable = true;
                            lToggleHolderText.mViewGrayedOut
                                .setVisibility(View.GONE);
                            lToggleHolderText.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleHolderText.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                        }
                        lToggleHolderText.mTextViewSettingPropertyName.setText(settingPropertyName);
                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants
                                .DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = getInfoIcon(holder.itemView.getContext());
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        showInfoPopup(sSettingListItem.get(position), holder, position);
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder
                                        .itemView.getContext(), mIcon);
                                    span.setSpan(mCustomImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lToggleHolderText.mTextViewSettingPropertyName.setText(span);
                                lToggleHolderText.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lToggleHolderText.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                                if ((settingsItemData.getSettingId()
                                    == Kind.AUTO_ON_DRIVER_COMFORT)) {
                                    LayoutParams params = lToggleHolderText
                                        .mTextViewSettingPropertyName.getLayoutParams();
                                    if (mListener.getAutoOnDriverComfort()
                                        == VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT) {
                                        params.width = LayoutParams.WRAP_CONTENT;
                                        params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    } else {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    }
                                    lToggleHolderText.mTextViewSettingPropertyName.setLayoutParams(params);
                                }

                            } else {
                                lToggleHolderText.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            lToggleHolderText.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }
                    }
                }
                break;
            case ButtonType.MULTITEXTTOGGLE:
                VehicleSettingsMultiTextToggleListViewHolder lMultiTextToggleHolder
                    = (VehicleSettingsMultiTextToggleListViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        if (settingsItemData.getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED) {
                            lMultiTextToggleHolder.mToggleButton.setBackground(
                                Util.getImageFromResourceManager(holder.itemView.getContext(),
                                    UiResourceConstant.CHECKBOX_ON));
                        } else {
                            lMultiTextToggleHolder.mToggleButton.setBackground(
                                Util.getImageFromResourceManager(holder.itemView.getContext(),
                                    UiResourceConstant.CHECKBOX_OFF));
                        }
                        if (settingsItemData.getSettingType() == Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM
                            || settingsItemData.getSettingType() == Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS) {
                            lMultiTextToggleHolder.mTextViewSettingPropertyName.setText(settingsItemData
                                .getSettingName());
                            lMultiTextToggleHolder.mTextViewSettingPropertySubText.setText(settingsItemData
                                .getSettingSubText());
                        } else {
                            String settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                settingsItemData.getSettingId());
                            lMultiTextToggleHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            lMultiTextToggleHolder.mTextViewSettingPropertySubText.setText(settingPropertyName);
                        }
                        lMultiTextToggleHolder.updateTuneKnob(position, sSelectedItemPosition);
                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            ((VehicleSettingsMultiTextToggleListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            ((VehicleSettingsMultiTextToggleListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lMultiTextToggleHolder.mToggleButton.setSoundEffectsEnabled(false);
                        } else {
                            ((VehicleSettingsMultiTextToggleListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.GONE);
                            ((VehicleSettingsMultiTextToggleListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lMultiTextToggleHolder.mToggleButton.setSoundEffectsEnabled(true);
                        }
                        if (!settingsItemData.getIsEnable()) {
                            lMultiTextToggleHolder.mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                        } else {
                            lMultiTextToggleHolder.mViewGrayedOut
                                .setVisibility(View.GONE);
                        }
                    }
                }
                break;
            case ButtonType.SELECTOR:
                VehicleSettingsDetailNumberPickerViewHolder lNumberPickerHolder
                    = (VehicleSettingsDetailNumberPickerViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    boolean applyStepBasisIncrement = false;
                    SettingsListItem settingsItemData = sSettingListItem.get(position);
                    if (settingsItemData != null) {
                        lNumberPickerHolder.mGrayedLayout.setVisibility(View.GONE);
                        switch (settingsItemData.getSettingId()) {
                            case Kind.SET_TIME_HOURS:
                            case Kind.SET_TIME_MINUTES:
                                lNumberPickerHolder.mNumberPicker
                                        .setMinMax(settingsItemData.getSettingPossibleValues());
                                handleSelectorView(Kind.SYNC_TIME_WITH_GPS, holder, true, false,
                                    settingsItemData.getIsEnable());
                                break;
                            case Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                            case Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY:
                            case Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                            case Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                            case Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY:
                            case Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                            case Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                                lNumberPickerHolder.mNumberPicker.handleTonePlay(true);
                                applyStepBasisIncrement = true;
                                break;
                            case Kind.VOLUME_MEDIA:
                            case Kind.VOLUME_PHONE:
                            case Kind.VOLUME_RINGTONE:
                            case Kind.VOLUME_NAVIGATION:
                            case Kind.VOLUME_VOICE:
                                lNumberPickerHolder.mNumberPicker.handleTonePlay(false);
                                applyStepBasisIncrement = false;
                                break;
                            default:
                                lNumberPickerHolder.mNumberPicker.handleTonePlay(true);
                                applyStepBasisIncrement = false;
                                break;
                        }
                        if (settingsItemData.getSettingId() == Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED) {
                            String countryNameForSpeedUnit = getCountryName();
                            applyStepBasisIncrement = true;
                            Log.e("getCountryCode", "KEYSENSE_MAXIMUM_VEHICLE_SPEED" + countryNameForSpeedUnit);
                            TraceLog.log(Log.INFO, "VehicleSettingsDetailAdapter",
                                    "Keysense_Maximum_Speed_CountryName" + countryNameForSpeedUnit
                                            + "Step" + applyStepBasisIncrement);
                            lNumberPickerHolder.mNumberPicker.setSpeedLimitCountryName(countryNameForSpeedUnit);
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_COUNTRY_NAME,
                                 countryNameForSpeedUnit);
                        }
                        String settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                            settingsItemData.getSettingId());
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BIND_HOLDER_SETTING_PROPERTY_NAME,
                             settingPropertyName);
                        if (applyStepBasisIncrement) {
                            lNumberPickerHolder.mNumberPicker.setMinMaxBasedOnIndex(settingsItemData
                                .getSettingPossibleValues());
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_BASED_ON_INDEX);
                        } else {
                            lNumberPickerHolder.mNumberPicker.setMinMax(settingsItemData.getSettingPossibleValues());
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_POSSIBLE_VALUES);
                        }
                        if (settingsItemData.getSettingUnit() != null) {
                            lNumberPickerHolder.mNumberPicker.setArrayOfNumPickerUnit(
                                sUtil.getUnit(settingsItemData.getSettingUnit()));
                        }

                        int value = settingsItemData.getSettingValue();
                        if (Kind.SET_DATE_YEAR == settingsItemData.getSettingId()) {
                            int expectedValue = value % 100;
                            lNumberPickerHolder.mNumberPicker.setNumberPickerCurrentValue(expectedValue);
                        } else {
                            lNumberPickerHolder.mNumberPicker.setNumberPickerCurrentValue(value);
                        }

                        if (settingsItemData.getSettingId() == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF
                            || settingsItemData.getSettingId() == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON
                            || settingsItemData.getSettingId() == Kind.COMPASS) {
                            lNumberPickerHolder.mNumberPicker.setLongPressDelay(VehicleHmiConstants.LONG_PRESS_DELAY);
                        }
                        lNumberPickerHolder.updateTuneKnob(position, sSelectedItemPosition);
                        if (settingsItemData.getSettingId() == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF
                            || settingsItemData.getSettingId() == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON
                                || settingsItemData.getSettingId() == Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY) {
                            if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                                || (!settingsItemData.getIsEnable())) {
                                mIconEnable = false;
                                handleGrayoutInDayNightMode(holder, JudgmentState.RESTRICTED);
                                ((VehicleSettingsDetailNumberPickerViewHolder) holder).mGrayedLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants
                                        .CONSTANT_BOOLEAN_FALSE);
                                lNumberPickerHolder.mNumberPicker.disableNumberPicker();
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setEnabled(false);
                            } else {
                                mIconEnable = true;
                                handleGrayoutInDayNightMode(holder, JudgmentState.NOT_RESTRICTED);
                                ((VehicleSettingsDetailNumberPickerViewHolder) holder).mGrayedLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants
                                        .CONSTANT_BOOLEAN_TRUE);
                                lNumberPickerHolder.mNumberPicker.enableNumberPicker();
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setEnabled(true);
                            }
                        } else if (settingsItemData.getSettingId() != Kind.SET_TIME_HOURS
                            && settingsItemData.getSettingId() != Kind.SET_TIME_MINUTES) {
                            if (!settingsItemData.getIsEnable()) {
                                mIconEnable = false;
                                lNumberPickerHolder.mGrayedLayout.setVisibility(View.VISIBLE);
                                ((VehicleSettingsDetailNumberPickerViewHolder) holder).mGrayedLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants
                                        .CONSTANT_BOOLEAN_FALSE);
                                lNumberPickerHolder.mNumberPicker.disableNumberPicker();
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setEnabled(false);
                            } else {
                                mIconEnable = true;
                                lNumberPickerHolder.mNumberPicker.enableNumberPicker();
                                lNumberPickerHolder.mGrayedLayout.setVisibility(View.GONE);
                                ((VehicleSettingsDetailNumberPickerViewHolder) holder).mGrayedLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants
                                        .CONSTANT_BOOLEAN_TRUE);
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setEnabled(true);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "ButtonType.SELECTOR: Unknown SettingId");
                        }

                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(settingsItemData.getSettingId()) && !settingPropertyName
                                .equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = (getInfoIcon(holder.itemView.getContext()));
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        showInfoPopup(sSettingListItem.get(position), holder, position);
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder
                                        .itemView.getContext(), mIcon);
                                    span.setSpan(mCustomImageSpan, text.length() - 1,
                                        text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setText(span);
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName
                                    .setHighlightColor(Color.TRANSPARENT);
                            } else {
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setText(settingPropertyName);
                            }
                        } else if (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SEVEN_INCH_SETTING_PROPERTY_NAME,
                                    settingPropertyName);
                            if (isKeySenseRedundentSettings(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                final Resources res = holder.itemView.getContext().getResources();
                                Drawable keySenseIcon = res.getDrawable(hmi.common.resources.R.drawable.ic_keysence_40);
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) keySenseIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setText(span);
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName
                                    .setHighlightColor(Color.TRANSPARENT);
                            } else {
                                lNumberPickerHolder.mTextViewSettingsDetailPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            lNumberPickerHolder.mTextViewSettingsDetailPropertyName
                                .setText(settingPropertyName);
                        }

                        String currentLanguage = String.valueOf(ConfigurationCompat
                            .getLocales(Resources.getSystem().getConfiguration()));
                        LayoutParams params = lNumberPickerHolder.mTextViewSettingsDetailPropertyName.getLayoutParams();
                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                .contains(VehicleHmiConstants.FRENCH_STRING_VALUE)
                                && (settingsItemData.getSettingId()
                                == Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)) {
                                params.width = LayoutParams.WRAP_CONTENT;
                                params.height = LayoutParams.WRAP_CONTENT;
                            }
                        }
                    }
                }
                break;
            case ButtonType.RADIO:
                VehicleSettingsListRadioViewHolder lRadioViewHolder = (VehicleSettingsListRadioViewHolder) holder;
                lRadioViewHolder.removeSelector();
                boolean enableStatus = sSettingListItem.get(position).getIsEnable();
                lRadioViewHolder.mRadioListItemLayout.setTag(enableStatus);
                lRadioViewHolder.mRadioButtonFirst.setTag(enableStatus);
                lRadioViewHolder.mRadioButtonSecond.setTag(enableStatus);
                lRadioViewHolder.mRadioButtonThird.setTag(enableStatus);
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem.get(position);
                    if (settingsItemData != null && settingsItemData
                        .getSettingPossibleValues() != null) {
                        lRadioViewHolder.mRadioGroup.setVisibility(View.VISIBLE);
                        lRadioViewHolder.mRadioGroup.clearCheck();
                        for (int i = VehicleHmiConstants.ZERO_INDEX; i < settingsItemData
                            .getSettingPossibleValues().length; i++) {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "HMI isPnetArchitecture " + sUtil.isPnetArchitecture());
                            lRadioViewHolder.mRadioButtonArrayList.get(i).setVisibility(View.VISIBLE);
                            if (settingsItemData.getSettingId() == Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY
                                && sUtil.isPnetArchitecture()) {
                                lRadioViewHolder.mRadioButtonArrayList.get(i).setText(sUtil.getRadioOffDelayText(holder
                                    .itemView.getContext(), settingsItemData.getSettingPossibleValues()[i]));
                            } else {
                                TraceLog.log("RAIN_SENSOR_RADIO", "setting list item : " + sUtil
                                    .checkBoxToString(holder.itemView
                                        .getContext(), settingsItemData.getSettingPossibleValues()[i]));
                                lRadioViewHolder.mRadioButtonArrayList.get(i).setText(sUtil.checkBoxToString(holder
                                    .itemView.getContext(), settingsItemData.getSettingPossibleValues()[i]));
                            }
                            int tempConsumptionUnit = VsmServiceInterfaceConstants.ZERO_INDEX;
                            if ((settingsItemData.getSettingPossibleValues().length < VsmServiceInterfaceConstants
                                .THIRD_INDEX) && (i == settingsItemData.getSettingPossibleValues().length
                                - VsmServiceInterfaceConstants.FIRST_INDEX)) {
                                for (int j = settingsItemData.getSettingPossibleValues().length;
                                     j < VsmServiceInterfaceConstants.THIRD_INDEX; j++) {
                                    lRadioViewHolder.mRadioButtonArrayList.get(j).setVisibility(View.GONE);
                                }
                            }
                            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) lRadioViewHolder
                                    .mGuideline.getLayoutParams();
                                if (settingsItemData.getSettingPossibleValues().length
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                                    params.guidePercent = VehicleHmiConstants.TEN_POINT_TWO_FIVE_WIDTH;
                                } else {
                                    params.guidePercent = VehicleHmiConstants.TEN_POINT_TWO_FIVE_DEFAULT_WIDTH;
                                }
                                lRadioViewHolder.mGuideline.setLayoutParams(params);

                            } else if (mScreenSize.getData() == CommonControlConstants
                                .ScreenSize.TEN_POINT_ONE) {
                                if (settingsItemData.getSettingPossibleValues().length
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                                    ConstraintLayout.LayoutParams params
                                        = (ConstraintLayout.LayoutParams) lRadioViewHolder
                                        .mGuideline.getLayoutParams();
                                    params.guidePercent = VehicleHmiConstants.TEN_POINT_ONE_WIDTH;
                                    lRadioViewHolder.mGuideline.setLayoutParams(params);
                                }
                            } else {
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unknown value ");
                            }
                            if (i == settingsItemData.getSettingValue()) {
                                ((VehicleSettingsListRadioViewHolder) holder).mRadioButtonArrayList
                                    .get(i).setChecked(true);
                                if (!settingsItemData.getIsEnable()) {
                                    lRadioViewHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                        null, Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_ON_DISABLED), null);
                                    lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(sUtil.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    lRadioViewHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_ON), null);
                                    lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(sUtil.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                                int timeFormatIndex = Util.getPositionOfItemFromList(Kind.TIME_FORMAT_12_24,
                                    sSettingListItem);
                                if (timeFormatIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    if (settingsItemData.getSettingId() == Kind.TIME_CONVERSION
                                        && sSettingListItem.get(timeFormatIndex).getSettingValue()
                                        != VehicleHmiConstants.ToggleSelection.NOT_CHECKED) {
                                        lRadioViewHolder.mRadioButtonArrayList
                                            .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                            Util.getImageFromResourceManager(
                                                holder.itemView.getContext(),
                                                UiResourceConstant.RADIOBOX_ON_DISABLED), null);
                                        lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                            .getColorFromResourceManager(holder.itemView
                                                .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                    }
                                } else {
                                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_NA_IN_LIST);
                                }
                                // Set the setting value of consumption to original value
                                if (tempConsumptionUnit > VsmServiceInterfaceConstants.ZERO_INDEX) {
                                    settingsItemData.setSettingValue(tempConsumptionUnit);
                                }
                            } else {
                                ((VehicleSettingsListRadioViewHolder) holder).mRadioButtonArrayList
                                    .get(i).setChecked(false);
                                if (!settingsItemData.getIsEnable()) {
                                    lRadioViewHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_OFF_DISABLED), null);
                                    lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    lRadioViewHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_OFF), null);
                                    lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                                int timeFormatIndex = Util.getPositionOfItemFromList(Kind.TIME_FORMAT_12_24,
                                    sSettingListItem);
                                if (timeFormatIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    if (settingsItemData.getSettingId() == Kind.TIME_CONVERSION
                                        && sSettingListItem.get(timeFormatIndex).getSettingValue()
                                        != VehicleHmiConstants.ToggleSelection.NOT_CHECKED) {
                                        lRadioViewHolder.mRadioButtonArrayList
                                            .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                            Util.getImageFromResourceManager(
                                                holder.itemView.getContext(),
                                                UiResourceConstant.RADIOBOX_OFF_DISABLED), null);
                                        lRadioViewHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                            .getColorFromResourceManager(holder.itemView
                                                .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                    }
                                } else {
                                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_NA_IN_LIST);
                                }
                            }
                        }
                        if (settingsItemData.getSettingPossibleValues().length
                            == VehicleHmiConstants.MAX_RADIO_INDEX_CHECKED) {
                            lRadioViewHolder.mRadioButtonArrayList.get(VehicleHmiConstants.MAX_RADIO_INDEX_CHECKED)
                                .setVisibility(View.GONE);
                        }
                        String settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                            settingsItemData.getSettingId());
                        lRadioViewHolder.mRadioGrayedLayout.setVisibility(View.GONE);
                        switch (settingsItemData.getSettingId()) {
                            case Kind.TIME_CONVERSION:
                                if (sSettingListItem.get(Util.getPositionOfItemFromList(
                                    Kind.TIME_FORMAT_12_24,
                                    sSettingListItem)).getSettingValue() == VehicleHmiConstants
                                    .ToggleSelection.NOT_CHECKED && (settingsItemData.getIsEnable())) {
                                    mIconEnable = true;
                                    handleRadioGrayedOutLayoutVisibility(holder,
                                        VehicleHmiConstants.Visibility.VIEW_INVISIBLE);
                                    ((VehicleSettingsListRadioViewHolder) holder).mRadioGrayedLayout
                                        .setSoundEffectsEnabled(VehicleHmiConstants
                                            .CONSTANT_BOOLEAN_TRUE);
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                } else {
                                    mIconEnable = false;
                                    handleRadioGrayedOutLayoutVisibility(holder,
                                        VehicleHmiConstants.Visibility.VIEW_VISIBLE);
                                    ((VehicleSettingsListRadioViewHolder) holder).mRadioGrayedLayout
                                        .setSoundEffectsEnabled(VehicleHmiConstants
                                            .CONSTANT_BOOLEAN_FALSE);
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                }
                                break;
                            default:
                                if (!settingsItemData.getIsEnable()) {
                                    mIconEnable = false;
                                    lRadioViewHolder.mRadioGrayedLayout
                                        .setVisibility(View.VISIBLE);
                                    ((VehicleSettingsListRadioViewHolder) holder).mRadioGrayedLayout
                                        .setSoundEffectsEnabled(VehicleHmiConstants
                                            .CONSTANT_BOOLEAN_FALSE);
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    mIconEnable = true;
                                    lRadioViewHolder.mRadioGrayedLayout
                                        .setVisibility(View.GONE);
                                    ((VehicleSettingsListRadioViewHolder) holder).mRadioGrayedLayout
                                        .setSoundEffectsEnabled(VehicleHmiConstants
                                            .CONSTANT_BOOLEAN_TRUE);
                                    lRadioViewHolder.mTextViewSettingPropertyName
                                        .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                                break;
                        }
                        if ((mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            && (settingsItemData.getSettingId() == Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)
                            || (settingsItemData.getSettingId() == Kind.SAFETY_POWER_SIDE_STEP)
                            || (settingsItemData.getSettingId() == Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)
                            || (settingsItemData.getSettingId() == Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)) {
                            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) lRadioViewHolder
                                .mGuideline.getLayoutParams();
                            params.guidePercent = 0.52F;
                            lRadioViewHolder.mGuideline.setLayoutParams(params);
                        }
                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants
                                .DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = getInfoIcon(holder.itemView.getContext());
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon)
                                        .getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        showInfoPopup(sSettingListItem.get(position), holder, position);
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder
                                        .itemView.getContext(), mIcon);
                                    span.setSpan(mCustomImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lRadioViewHolder.mTextViewSettingPropertyName.setText(span);
                                lRadioViewHolder.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lRadioViewHolder.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                            } else {
                                lRadioViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SEVEN_INCH_SETTING_PROPERTY_NAME,
                                    settingPropertyName);
                            if (isKeySenseRedundentSettings(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                final Resources res = holder.itemView.getContext().getResources();
                                Drawable keySenseIcon = res.getDrawable(hmi.common.resources.R.drawable.ic_keysence_40);
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) keySenseIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                lRadioViewHolder.mTextViewSettingPropertyName.setText(span);
                                lRadioViewHolder.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lRadioViewHolder.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                            } else {
                                lRadioViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            lRadioViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }

                        String currentLanguage = String.valueOf(ConfigurationCompat.getLocales(Resources.getSystem()
                            .getConfiguration()));
                        LayoutParams params = lRadioViewHolder.mTextViewSettingPropertyName.getLayoutParams();
                        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                    .contains(VehicleHmiConstants.SPANISH_STRING_VALUE)
                                    && (settingsItemData.getSettingId() == Kind.DISPLAY_MODE)) {
                                params.width = LayoutParams.WRAP_CONTENT;
                                params.height = LayoutParams.WRAP_CONTENT;
                            }
                        }

                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            lRadioViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            lRadioViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                    }
                }
                break;
            case ButtonType.RADIOTWOROWS:
                VehicleSettingsListRadioViewTwoRowsHolder lRadioTwoRowHolder
                    = (VehicleSettingsListRadioViewTwoRowsHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        lRadioTwoRowHolder.mRadioGroup.setVisibility(View.VISIBLE);
                        for (int i = VehicleHmiConstants.ZERO_INDEX; i < settingsItemData
                            .getSettingPossibleValues().length; i++) {
                            lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setVisibility(View.VISIBLE);
                            lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setText(sUtil.checkBoxToString(holder
                                .itemView.getContext(), settingsItemData.getSettingPossibleValues()[i]));
                            if (i == settingsItemData.getSettingValue()) {
                                lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setChecked(true);
                                if (!settingsItemData.getIsEnable()) {
                                    lRadioTwoRowHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_ON_DISABLED), null);
                                    lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    lRadioTwoRowHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_ON), null);
                                    lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                            } else {
                                lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setChecked(false);
                                if (!settingsItemData.getIsEnable()) {
                                    lRadioTwoRowHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_OFF_DISABLED), null);
                                    lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    lRadioTwoRowHolder.mRadioButtonArrayList
                                        .get(i).setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                                        Util.getImageFromResourceManager(
                                            holder.itemView.getContext(),
                                            UiResourceConstant.RADIOBOX_OFF), null);
                                    lRadioTwoRowHolder.mRadioButtonArrayList.get(i).setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                            }
                        }
                        String settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                            settingsItemData.getSettingId());
                        lRadioTwoRowHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        lRadioTwoRowHolder.updateTuneKnob(position, sSelectedItemPosition);
                        if (!settingsItemData.getIsEnable()) {
                            lRadioTwoRowHolder.mViewGrayedOut.setVisibility(View.VISIBLE);
                            lRadioTwoRowHolder.mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_FALSE);
                            lRadioTwoRowHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                        } else {
                            lRadioTwoRowHolder.mViewGrayedOut.setVisibility(View.GONE);
                            lRadioTwoRowHolder.mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_TRUE);
                            lRadioTwoRowHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                        }
                    }
                }
                break;
            case ButtonType.ARROW:
                VehicleSettingsListViewHolderWithArrow lArrowViewHolder
                    = (VehicleSettingsListViewHolderWithArrow) holder;
                lArrowViewHolder.mTextViewSelectedItemName.setVisibility(View.GONE);
                LayoutParams params = lArrowViewHolder.mTextViewSettingPropertyName.getLayoutParams();
                String currentLanguage = String.valueOf(ConfigurationCompat.getLocales(Resources.getSystem()
                    .getConfiguration()));
                if (sSettingListItem.size() > position) {
                    for (SettingsListItem item : sSettingListItem) {
                        if (item.getSettingId() == Kind.TRAILER_SURROUND_CAMERA) {
                            sIsTrailerSurroundCameraAvailable = true;
                            break;
                        }
                    }
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName;
                        if (settingsItemData.getSettingId()
                            == Kind.SET_DATE) {
                            settingPropertyName = sUtil.propertyToString(holder.itemView
                                .getContext(), settingsItemData
                                .getSettingId());
                        } else if (settingsItemData.getSettingId()
                            == Kind.LANGUAGE) {
                            lArrowViewHolder.mTextViewSelectedItemName.setVisibility(View.VISIBLE);
                            String selectedLanguage = UiResourceConstant.OPEN_BRACE
                                + sUtil.getLanguageNameFromLanguageMap(holder.itemView.getContext(),
                                settingsItemData.getSettingValue()) + UiResourceConstant.CLOSING_BRACE;
                            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                && currentLanguage.toLowerCase(Locale.ENGLISH)
                                .contains(VehicleHmiConstants.PORTUGAL_STRING_VALUE)) {
                                ConstraintLayout.LayoutParams param = (ConstraintLayout.LayoutParams) lArrowViewHolder
                                    .mTextViewSelectedItemName.getLayoutParams();
                                param.matchConstraintPercentWidth = 0.4F;
                                lArrowViewHolder.mTextViewSelectedItemName.setLayoutParams(param);
                            }
                            lArrowViewHolder.mTextViewSelectedItemName.setText(selectedLanguage);
                            settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                settingsItemData.getSettingId());
                        } else if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1
                            || settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2
                            || settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3
                            || settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4) {

                            if (getActualTrailerSettingsPosition(position) == VsmServiceInterfaceManager
                                .getInstance().getStatus(Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
                                lArrowViewHolder.mTextViewSelectedItemName.setVisibility(View.VISIBLE);
                                settingPropertyName = new Util()
                                    .getCurrentTrailerStringFromTrailerValue(holder.itemView.getContext(),
                                        getActualTrailerSettingsPosition(position));
                                String selectedTrailer = UiResourceConstant.EMPTY_SPACE
                                    + UiResourceConstant.OPEN_BRACE
                                    + Util.getStringResource(holder.itemView.getContext(),
                                    UiResourceConstant.TRAILER_SETTING_CURRENT_TEXT)
                                    + UiResourceConstant.CLOSING_BRACE;
                                lArrowViewHolder.mTextViewSelectedItemName.setText(selectedTrailer);

                            } else {
                                lArrowViewHolder.mTextViewSelectedItemName.setVisibility(View.GONE);

                                settingPropertyName = new Util()
                                    .getCurrentTrailerStringFromTrailerValue(holder.itemView.getContext(),
                                        getActualTrailerSettingsPosition(position));
                            }
                        } else if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO
                            || settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO
                            || settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO) {
                            String currentTrailer = sUtil.getCurrentTrailerString(holder.itemView
                                .getContext(), settingsItemData.getSettingValue(), VsmServiceInterfaceManager
                                .getInstance().getStatus(Kind.TRAILER_SETTING_TRAILER_NAME));
                            if (currentTrailer != null && !currentTrailer.isEmpty()) {
                                settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                    settingsItemData.getSettingId());
                            } else {
                                settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                    settingsItemData.getSettingId());
                            }
                        } else if (settingsItemData.getSettingType() == Kind.MY_PROFILE
                            && settingsItemData.getSettingId() == Kind.UNITS) {
                            settingPropertyName = sUtil.propertyToString(holder.itemView
                                .getContext(), Kind.MY_PROFILE_UNIT_SETTINGS);
                        } else {
                            settingPropertyName = sUtil.propertyToString(holder.itemView
                                .getContext(), settingsItemData
                                .getSettingId());
                        }
                        lArrowViewHolder.mArrowListItemLayout.setSoundEffectsEnabled(true);
                        switch (settingsItemData.getSettingId()) {
                            case Kind.SET_DATE:
                                settingPropertyName = sUtil.getFormattedDate(
                                    settingPropertyName, settingsItemData
                                        .getSettingPossibleValues());
                                break;
                            default:
                                break;
                        }
                        if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SURROUND_CAMERA
                            && (settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            || SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            mIconEnable = false;
                            lArrowViewHolder.removeSelector();
                            handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext(),
                                UiResourceConstant.IC_ARROW_RIGHT_DISABLE));

                            lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(
                                    holder.itemView
                                        .getContext(), VehicleHmiConstants.ColorConst
                                        .COLOR_DISABLED));
                            lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(false);
                        } else if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SURROUND_CAMERA
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            mIconEnable = true;
                            lArrowViewHolder.setCommonSelector();
                            handleArrowGrayedOutLayoutVisibility(holder,
                                JudgmentState.NOT_RESTRICTED);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext(),
                                UiResourceConstant.IC_CHEVRON_RIGHT));
                            lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(holder.itemView.getContext(),
                                    VehicleHmiConstants.ColorConst.COLOR_ENABLED));
                            lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(true);
                        } else {
                            TraceLog.log(Log.INFO, "VehicleSettingsDetailAdapter",
                                "Trailer surround camera else invoked..");
                        }
                        if ((settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                                && settingsItemData.getSettingId() != Kind.RESET_RESTORE_APPS_USER_ACTION
                                && settingsItemData.getSettingId() != Kind.SOFTWARE_DOWNLOADS_OVER_WIFI
                                && settingsItemData.getSettingId() != Kind.SET_DATE
                                && settingsItemData.getSettingId() != Kind.TRAILER_SURROUND_CAMERA
                                && settingsItemData.getSettingId() != Kind.DISPLAY_SET_THEME
                                && settingsItemData.getSettingId() != Kind.AUX_VOLUME_OFFSET
                                && settingsItemData.getSettingId() != Kind.SURROUND_SOUND)
                                || (!settingsItemData.getIsEnable())) {
                            if (settingsItemData.getSettingId() != Kind.TRAILER_SURROUND_CAMERA) {
                                mIconEnable = false;
                                lArrowViewHolder.removeSelector();
                                handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                                ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                                lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                    holder.itemView.getContext(),
                                    UiResourceConstant.IC_ARROW_RIGHT_DISABLE));

                                lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                    .getColorFromResourceManager(
                                        holder.itemView
                                            .getContext(), VehicleHmiConstants.ColorConst
                                            .COLOR_DISABLED));
                                lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(false);
                            }
                        } else {
                            if (settingsItemData.getSettingId() != Kind.TRAILER_SURROUND_CAMERA) {
                                mIconEnable = true;
                                lArrowViewHolder.setCommonSelector();
                                handleArrowGrayedOutLayoutVisibility(holder,
                                    JudgmentState.NOT_RESTRICTED);
                                ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                                lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                    holder.itemView.getContext(),
                                    UiResourceConstant.IC_CHEVRON_RIGHT));
                                lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                    .getColorFromResourceManager(holder.itemView.getContext(),
                                        VehicleHmiConstants.ColorConst.COLOR_ENABLED));
                                lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(true);
                            }
                        }

                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                                && (settingsItemData.getSettingId() == Kind.RESET_RESTORE_APPS_USER_ACTION
                                || settingsItemData.getSettingId() == Kind.SOFTWARE_DOWNLOADS_OVER_WIFI
                                || settingsItemData.getSettingId() == Kind.DISPLAY_SET_THEME
                                || settingsItemData.getSettingId() == Kind.AUX_VOLUME_OFFSET
                                || settingsItemData.getSettingId() == Kind.SURROUND_SOUND)) {
                            mIconEnable = false;
                            lArrowViewHolder.removeSelector();
                            handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mArrowListItemLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mImageViewArrow
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mTextViewSettingPropertyName
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext(), UiResourceConstant.IC_ARROW_RIGHT_DISABLE));
                            lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(sUtil
                                    .getColorFromResourceManager(holder.itemView.getContext(),
                                            VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingId() == Kind.DISPLAY_SET_THEME) {
                                lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(false);
                            } else {
                                lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(true);
                            }

                        }
                        if (settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            && (settingsItemData.getSettingId() == Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES)) {
                            ((VehicleSettingsListViewHolderWithArrow) holder).mArrowListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        }
                        if (settingsItemData.getRestrictionStatus()
                                == JudgmentState.RESTRICTED
                                && (settingsItemData.getSettingId() == Kind.SOFTWARE_DOWNLOADS_OVER_WIFI)) {
                            mIconEnable = false;
                            lArrowViewHolder.removeSelector();
                            handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                    holder.itemView.getContext(),
                                    UiResourceConstant.IC_ARROW_RIGHT_DISABLE));

                            lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                    .getColorFromResourceManager(
                                            holder.itemView
                                                    .getContext(), VehicleHmiConstants.ColorConst
                                                    .COLOR_DISABLED));
                            lArrowViewHolder.mTextViewSettingPropertyName.setEnabled(false);
                        }
                        if (settingsItemData.getSettingId()
                            == Kind.SET_DATE) {
                            int syncWithGpsIndex = Util.getPositionOfItemFromList(Kind
                                .SYNC_TIME_WITH_GPS, sSettingListItem);
                            if (syncWithGpsIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                int syncWithGpsValue = sSettingListItem.get(syncWithGpsIndex).getSettingValue();
                                if (syncWithGpsValue == VehicleHmiConstants.ToggleSelection.CHECKED
                                    || (!settingsItemData.getIsEnable())) {
                                    mIconEnable = false;
                                    handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                                    ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                        .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                                    lArrowViewHolder.mImageViewArrow.setImageDrawable(Util
                                        .getImageFromResourceManager(holder.itemView.getContext(),
                                            UiResourceConstant.IC_ARROW_RIGHT_DISABLE));
                                    lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView.getContext(),
                                            VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                                } else {
                                    mIconEnable = true;
                                    handleArrowGrayedOutLayoutVisibility(holder,
                                        JudgmentState.NOT_RESTRICTED);
                                    ((VehicleSettingsListViewHolderWithArrow) holder).mViewGrayedOut
                                        .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                                    lArrowViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                        holder.itemView.getContext(),
                                        UiResourceConstant.IC_CHEVRON_RIGHT));
                                    lArrowViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                                        .getColorFromResourceManager(holder.itemView.getContext(),
                                            VehicleHmiConstants.ColorConst.COLOR_BASE));
                                }
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_NA_IN_LIST);
                            }
                        }
                        if (settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                            settingPropertyName = getAutoOnDriverSettingName(mListener.getAutoOnDriverComfort(),
                                holder.itemView.getContext());
                        }

                        if (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = getInfoIcon(holder.itemView.getContext());
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        if (settingsItemData.getIsEnable()
                                                || settingsItemData.getRestrictionStatus()
                                            == JudgmentState.NOT_RESTRICTED) {
                                            showInfoPopup(sSettingListItem.get(position), holder, position);
                                        }
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder
                                        .itemView.getContext(), mIcon);
                                    span.setSpan(mCustomImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lArrowViewHolder.mTextViewSettingPropertyName.setText(span);
                                lArrowViewHolder.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                                lArrowViewHolder.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                                    if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.PORTUGAL_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.PAM_ALERT_FRONT_VOLUME)
                                        || (settingsItemData.getSettingId()
                                        == Kind.FORWARD_COLLISION_SENSITIVITY)
                                        || (settingsItemData.getSettingId()
                                        == Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.SPANISH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DEUTSCH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.FRENCH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.ITALIAN_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.POLISH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else {
                                        params.width = LayoutParams.WRAP_CONTENT;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    }
                                    lArrowViewHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                                } else if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                                    if ((settingsItemData.getSettingId()
                                        == Kind.AUTO_ON_DRIVER_COMFORT)) {
                                        if (mListener.getAutoOnDriverComfort()
                                            == VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT) {
                                            params.width = LayoutParams.WRAP_CONTENT;
                                            params.height = LayoutParams.WRAP_CONTENT;
                                        } else {
                                            params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                            params.height = LayoutParams.WRAP_CONTENT;
                                        }
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.SPANISH_STRING_VALUE))
                                        && (settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if (currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.DEUTSCH_STRING_VALUE)
                                        && ((settingsItemData.getSettingId()
                                        == Kind.DOORS_REMOTE_DOOR_UNLOCK)
                                        || (settingsItemData.getSettingId()
                                        == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                        .contains(VehicleHmiConstants.FRENCH_STRING_VALUE))
                                        && (settingsItemData.getSettingId()
                                        == Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER)) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else if ((currentLanguage.toLowerCase(Locale.ENGLISH)
                                            .contains(VehicleHmiConstants.ARABIC_STRING_VALUE))
                                            && ((settingsItemData.getSettingId()
                                            == Kind.DOORS_REMOTE_DOOR_UNLOCK)
                                            || (settingsItemData.getSettingId()
                                            == Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS))) {
                                        params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    } else {
                                        params.width = LayoutParams.WRAP_CONTENT;
                                        params.height = LayoutParams.WRAP_CONTENT;
                                    }
                                    lArrowViewHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                                } else if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    if ((settingsItemData.getSettingId()
                                        == Kind.AUTO_ON_DRIVER_COMFORT)) {
                                        if (mListener.getAutoOnDriverComfort()
                                            == VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT) {
                                            params.width = LayoutParams.WRAP_CONTENT;
                                            params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        } else {
                                            params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                            params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                        }
                                        lArrowViewHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                                    }
                                } else {
                                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid screen size");
                                }
                            } else {
                                if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                                    && currentLanguage.toLowerCase(Locale.ENGLISH)
                                    .contains(VehicleHmiConstants.RUSSIAN_STRING_VALUE)
                                    && (settingsItemData.getSettingId()
                                    == Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER)) {
                                    params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    params.height = LayoutParams.WRAP_CONTENT;
                                } else if ((mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)
                                    || (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)) {
                                    params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                    params.height = LayoutParams.WRAP_CONTENT;
                                } else {
                                    params.width = LayoutParams.WRAP_CONTENT;
                                    params.height = LayoutParams.WRAP_CONTENT;
                                }
                                lArrowViewHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                                lArrowViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else if (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SEVEN_INCH_SETTING_PROPERTY_NAME,
                                settingPropertyName);
                            if (isKeySenseRedundentSettings(settingsItemData.getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                final Resources res = holder.itemView.getContext().getResources();
                                Drawable keySenseIcon = res.getDrawable(hmi.common.resources.R.drawable.ic_keysence_40);
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) keySenseIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                String defaultString = VehicleHmiConstants.BLANK_STRING_VALUE;
                                SpannableStringBuilder span = new SpannableStringBuilder(text + defaultString);
                                span.setSpan(mImageSpan, text.length() - 1, text.length(),
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                lArrowViewHolder.mTextViewSettingPropertyName.setText(span);
                                lArrowViewHolder.mTextViewSettingPropertyName
                                    .setMovementMethod(LinkMovementMethod.getInstance());
                            } else {
                                lArrowViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            if (mScreenSize.getData()
                                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                                params.width = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                params.height = VehicleHmiConstants.DEFAULT_INT_VALUE;
                                lArrowViewHolder.mTextViewSettingPropertyName.setLayoutParams(params);
                            }
                            lArrowViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }

                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            lArrowViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            lArrowViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                    }
                }
                break;
            case ButtonType.ARROWVALUE:
                VehicleSettingsListViewHolderWithArrowAndValue lArrowAndValueHolder
                    = (VehicleSettingsListViewHolderWithArrowAndValue) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName = sUtil.propertyToString(holder.itemView
                            .getContext(), settingsItemData
                            .getSettingId());
                        lArrowAndValueHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        lArrowAndValueHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        lArrowAndValueHolder.updateTuneKnob(position, sSelectedItemPosition);
                        if (!settingsItemData.getIsEnable()) {
                            lArrowAndValueHolder.mViewGrayedOut.setVisibility(View.VISIBLE);
                            ((VehicleSettingsListViewHolderWithArrowAndValue) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lArrowAndValueHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext(),
                                UiResourceConstant.IC_ARROW_RIGHT_DISABLE));
                            lArrowAndValueHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(holder.itemView.getContext(),
                                    VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                        } else {
                            lArrowAndValueHolder.mViewGrayedOut.setVisibility(View.GONE);
                            ((VehicleSettingsListViewHolderWithArrowAndValue) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lArrowAndValueHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext(),
                                UiResourceConstant.IC_CHEVRON_RIGHT));
                            lArrowAndValueHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(holder.itemView.getContext(),
                                    VehicleHmiConstants.ColorConst.COLOR_BASE));
                        }
                    }
                }
                break;
            case ButtonType.SELECT:
                VehicleSettingsListViewHolderSelect lSelectorHolder = (VehicleSettingsListViewHolderSelect) holder;
                if (sSettingListItem.get(position).getSettingType() != Kind.DISPLAY_SET_THEME) {
                    lSelectorHolder.mTextViewSelectedItemName.setVisibility(View.GONE);
                }
                if (position >= VehicleHmiConstants.ZERO_VALUE && sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName;
                        if (settingsItemData.getSettingType()
                            == Kind.DISPLAY_SET_THEME) {
                            settingPropertyName = settingsItemData.getSettingName();
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DETAIL_ADAPTER_SELECT_THEME,
                                settingPropertyName);
                        } else if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER) {
                            settingPropertyName = Util.getCurrentTrailer(holder.itemView.getContext()
                                    .getApplicationContext(),
                                VsmServiceInterfaceManager.getInstance()
                                    .getStatus(Kind.TRAILER_SETTING_CURRENT_TRAILER));
                        } else {
                            settingPropertyName = sUtil.propertyToString(holder.itemView
                                .getContext(), settingsItemData
                                .getSettingId());
                        }
                        lSelectorHolder.mRadioButtonFirst.setChecked(settingsItemData
                            .getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED);
                        if (settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())
                            || (VsmServiceInterfaceManager.getInstance()
                                .getStatus(Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) == JudgmentState.RESTRICTED
                                && settingsItemData.getSettingType() == Kind.DISPLAY_SET_THEME)) {
                            mIconEnable = false;
                            handleSelectGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolderSelect) holder).mViewGrayedOut
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mSelectListItemLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mSelectView
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mTextViewSettingPropertyName
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mRadioButtonFirst
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mSelectListItemLayout
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mSelectView
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mTextViewSettingPropertyName
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolderSelect) holder).mRadioButtonFirst
                                    .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            if (!settingsItemData.getIsEnable()) {
                                lSelectorHolder.mViewGrayedOut.setClickable(true);
                            } else {
                                lSelectorHolder.mViewGrayedOut.setClickable(false);
                            }
                            lSelectorHolder
                                .mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                        } else {
                            mIconEnable = true;
                            handleSelectGrayedOutLayoutVisibility(holder, JudgmentState.NOT_RESTRICTED);
                            ((VehicleSettingsListViewHolderSelect) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lSelectorHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                        }
                        if (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                            || mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                            if (setIcon(sSettingListItem.get(position).getSettingId())
                                && !settingPropertyName.equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                                settingPropertyName = settingPropertyName + VehicleHmiConstants.TWO_BLANK_STRING_VALUE;
                                Drawable infoIcon = getInfoIcon(holder.itemView.getContext());
                                ImageSpan mImageSpan = new ImageSpan(holder.itemView.getContext(),
                                    ((BitmapDrawable) infoIcon).getBitmap());
                                SpannableString text = new SpannableString(settingPropertyName);
                                Spannable span = Spannable.Factory.getInstance().newSpannable(text);
                                span.setSpan(new ClickableSpan() {
                                    @Override
                                    public void onClick(View v) {
                                        showInfoPopup(sSettingListItem.get(position), holder, position);
                                    }

                                    @Override
                                    public void updateDrawState(TextPaint ds) {
                                        ds.setUnderlineText(false);
                                    }
                                }, 0, span.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                if (mScreenSize.getData()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                    int mIcon = getInfoIcon();
                                    CustomImageSpan mCustomImageSpan = new CustomImageSpan(holder.itemView
                                        .getContext(), mIcon);
                                    span.setSpan(mCustomImageSpan, span.length() - 1, span.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                } else {
                                    span.setSpan(mImageSpan, span.length() - 1, span.length(),
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                lSelectorHolder.mTextViewSettingPropertyName.setText(span);
                                lSelectorHolder.mTextViewSettingPropertyName.setMovementMethod(LinkMovementMethod
                                    .getInstance());
                                lSelectorHolder.mTextViewSettingPropertyName.setHighlightColor(Color.TRANSPARENT);
                            } else {
                                lSelectorHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                            }
                        } else {
                            lSelectorHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }

                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            lSelectorHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            lSelectorHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_DATA_ITEM_NULL);
                    }
                }
                break;
            case ButtonType.SELECT_RADIO:
                VehicleSettingsListViewHolderSelectRadio radioSelectorHolder =
                    (VehicleSettingsListViewHolderSelectRadio) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        if (settingsItemData.getSettingType()
                            == Kind.DISPLAY_SET_THEME) {
                            radioSelectorHolder.mTextViewSettingPropertyName.setText(settingsItemData.getSettingName());
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DETAIL_ADAPTER_SELECTRADIO_THEME,
                                settingsItemData.getSettingName());
                        } else {
                            String settingPropertyName = sUtil.propertyToString(holder.itemView
                                .getContext(), settingsItemData
                                .getSettingId());
                            TraceLog.log("RAIN_SENSOR_SELECT_RADIO",
                                "setting list item : " + settingPropertyName);
                            radioSelectorHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        }
                        radioSelectorHolder.mRadioButtonFirst.setChecked(settingsItemData
                            .getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED);
                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            handleSelectRadioGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolderSelectRadio) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            if (!settingsItemData.getIsEnable()) {
                                radioSelectorHolder.mViewGrayedOut.setClickable(true);
                            } else {
                                radioSelectorHolder.mViewGrayedOut.setClickable(false);
                            }
                            radioSelectorHolder
                                .mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                radioSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.RADIOBOX_ON_DISABLED));
                            } else {
                                radioSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.RADIOBOX_OFF_DISABLED));
                            }
                        } else {
                            handleSelectRadioGrayedOutLayoutVisibility(holder, JudgmentState.NOT_RESTRICTED);
                            ((VehicleSettingsListViewHolderSelectRadio) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            radioSelectorHolder
                                .mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                radioSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.RADIOBOX_ON));
                            } else {
                                radioSelectorHolder.mRadioButtonFirst.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.RADIOBOX_OFF));
                            }
                        }

                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            radioSelectorHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            radioSelectorHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                    }
                }
                break;
            case ButtonType.OPTION_TEXT:
                VehicleSettingsListOptionTextViewHolder optionHolder
                    = (VehicleSettingsListOptionTextViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName = sUtil.propertyToString(holder.itemView
                            .getContext(), settingsItemData.getSettingId());
                        if (settingsItemData.getSettingId()
                            == Kind.VERSION_BUILD_NUMBER) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getBuildVersion());
                        } else if (settingsItemData.getSettingId()
                            == Kind.VERSION_ANDROID_VERSION) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getAndroidVersion());
                        } else if (settingsItemData.getSettingId()
                            == Kind.VERSION_SECURITY_PATCH_LEVEL) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getSecurityPatchLevel());
                        } else if (settingsItemData.getSettingId()
                            == Kind.VERSION_KERNEL_VERSION) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getKernelVersion());
                        } else if (settingsItemData.getSettingId()
                            == Kind.VERSION_DEVICE_MODEL) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getDeviceModel());
                        } else if (settingsItemData.getSettingId()
                            == Kind.ENCRYPT_STORAGE_TYPE) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getStorageTypeOption(holder
                                .itemView.getContext(), settingsItemData.getSettingValue()));
                        } else if (settingsItemData.getSettingId()
                            == Kind.ENCRYPT_ENCRYPT_DEVICE) {
                            optionHolder.mTextViewSettingOption.setText(sUtil.getEncryptDeviceValue(holder
                                .itemView.getContext()));
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "ButtonType.OPTION_TYPE: Unknown SettingId");
                        }
                        if (((mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)
                            || (mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P))
                            && (settingsItemData.getSettingId()
                            == Kind.ENCRYPT_ENCRYPT_DEVICE
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_BUILD_NUMBER
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_ANDROID_VERSION
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_SECURITY_PATCH_LEVEL
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_KERNEL_VERSION
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_DEVICE_MODEL)) {

                            ConstraintLayout.LayoutParams setParams = (ConstraintLayout.LayoutParams)
                                optionHolder.mTextViewSettingPropertyName.getLayoutParams();
                            setParams.verticalBias = VehicleHmiConstants.DEFAULT_INT_VALUE;
                            optionHolder.mTextViewSettingPropertyName.setLayoutParams(setParams);

                        } else if (((mScreenSize.getData()
                            == CommonControlConstants.ScreenSize.SEVEN_INCH))
                            && (settingsItemData.getSettingId()
                            == Kind.ENCRYPT_STORAGE_TYPE)) {
                            String storageTypeVal = sUtil.getStorageTypeOption(holder
                                .itemView.getContext(), settingsItemData.getSettingValue());
                            if ((null != storageTypeVal) && (storageTypeVal.isEmpty()
                                || storageTypeVal.equalsIgnoreCase(VehicleHmiConstants.BLANK_STRING_VALUE))) {
                                ConstraintLayout.LayoutParams storageTypeParams = (ConstraintLayout.LayoutParams)
                                    optionHolder.mTextViewSettingPropertyName.getLayoutParams();
                                storageTypeParams.verticalBias = 0.5f;
                                optionHolder.mTextViewSettingPropertyName.setLayoutParams(storageTypeParams);
                            } else {
                                TraceLog.log(Log.WARN, "ENCRYPT_STORAGE_TYPE val is not blank:", storageTypeVal);
                            }
                        } else if ((mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH)
                            && (settingsItemData.getSettingId()
                            == Kind.ENCRYPT_ENCRYPT_DEVICE
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_BUILD_NUMBER
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_ANDROID_VERSION
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_SECURITY_PATCH_LEVEL
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_KERNEL_VERSION
                            || settingsItemData.getSettingId()
                            == Kind.VERSION_DEVICE_MODEL)) {
                            ConstraintLayout.LayoutParams setParams = (ConstraintLayout.LayoutParams)
                                optionHolder.mTextViewSettingPropertyName.getLayoutParams();
                            setParams.verticalBias = 0.2f;
                            optionHolder.mTextViewSettingPropertyName.setLayoutParams(setParams);

                        } else {
                            TraceLog.log(Log.WARN, "ENCRYPT_STORAGE_TYPE", "7 storage type");
                        }

                        optionHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                    }
                    if (settingsItemData != null) {
                        if ((settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            && settingsItemData.getSettingId()
                            != Kind.RESET_RESTORE_APPS_USER_ACTION
                            && settingsItemData.getSettingId()
                            != Kind.SAFETY_AND_ASSISTANCE
                            && settingsItemData.getSettingId()
                            != Kind.CHECK_FOR_SOFTWARE_UPDATES)
                            || (!settingsItemData.getIsEnable())) {
                            handleOptionSelectGrayedOutLayoutVisibility(holder,
                                JudgmentState.RESTRICTED);
                            ((VehicleSettingsListOptionTextViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListOptionTextViewHolder) holder).mDetailListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                        } else {
                            handleOptionSelectGrayedOutLayoutVisibility(holder,
                                JudgmentState.NOT_RESTRICTED);
                            ((VehicleSettingsListOptionTextViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            ((VehicleSettingsListOptionTextViewHolder) holder).mDetailListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        }
                    }

                    if (settingsItemData != null
                        && settingsItemData.getRestrictionStatus()
                        == JudgmentState.RESTRICTED
                        && (settingsItemData.getSettingId()
                        == Kind.RESET_RESTORE_APPS_USER_ACTION
                        || settingsItemData.getSettingId()
                        == Kind.SAFETY_AND_ASSISTANCE)) {
                        ((VehicleSettingsListOptionTextViewHolder) holder).mViewGrayedOut
                            .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                        ((VehicleSettingsListOptionTextViewHolder) holder).mDetailListItemLayout
                            .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    }
                    optionHolder.updateTuneKnob(position, sSelectedItemPosition);
                }
                break;
            case ButtonType.BUTTONS:
                VehicleSettingsButtonsListViewHolder lButtonHolder = (VehicleSettingsButtonsListViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        if (settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            ((VehicleSettingsButtonsListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            ((VehicleSettingsButtonsListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lButtonHolder.mSelectAllButton.setSoundEffectsEnabled(false);
                            lButtonHolder.mDeselectAllButton.setSoundEffectsEnabled(false);
                        } else {
                            ((VehicleSettingsButtonsListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.GONE);
                            ((VehicleSettingsButtonsListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lButtonHolder.mSelectAllButton.setSoundEffectsEnabled(true);
                            lButtonHolder.mDeselectAllButton.setSoundEffectsEnabled(true);
                        }
                        if (!settingsItemData.getIsEnable()) {
                            lButtonHolder.mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                        } else {
                            lButtonHolder.mViewGrayedOut
                                .setVisibility(View.GONE);
                        }
                    }
                }
                break;
            case ButtonType.ARROW_WITH_ICONS:
                VehicleSettingsListViewHolderArrowWithIcons lArrowWithIconViewHolder
                    = (VehicleSettingsListViewHolderArrowWithIcons) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName;
                        settingPropertyName = sUtil.propertyToString(holder.itemView
                            .getContext(), settingsItemData
                            .getSettingId());
                        lArrowWithIconViewHolder.mArrowListItemLayout.setSoundEffectsEnabled(true);

                        lArrowWithIconViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);

                        ((VehicleSettingsListViewHolderArrowWithIcons) holder).mViewGrayedOut
                            .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        String settingsIcon = getNavigationSettingsIcon(settingsItemData.getSettingId());
                        lArrowWithIconViewHolder.mImageViewSettingsIcon.setImageDrawable(Util
                            .getImageFromResourceManager(holder.itemView.getContext(), settingsIcon));
                        lArrowWithIconViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                            holder.itemView.getContext(), UiResourceConstant.IC_CHEVRON_RIGHT));
                        lArrowWithIconViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                            .getColorFromResourceManager(holder.itemView.getContext(),
                                VehicleHmiConstants.ColorConst.COLOR_BASE));

                        lArrowWithIconViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                    }
                }
                break;
            case ButtonType.ARROW_WITH_SPACE:

                VehicleSettingsListViewHolderArrowWithSpace lArrowWithSpaceViewHolder
                    = (VehicleSettingsListViewHolderArrowWithSpace) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName;
                        settingPropertyName = sUtil.propertyToString(holder.itemView
                            .getContext(), settingsItemData
                            .getSettingId());

                        lArrowWithSpaceViewHolder.mArrowListItemLayout.setSoundEffectsEnabled(true);

                        lArrowWithSpaceViewHolder.mTextViewSettingPropertyName.setText(settingPropertyName);

                        ((VehicleSettingsListViewHolderArrowWithSpace) holder).mViewGrayedOut
                            .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        lArrowWithSpaceViewHolder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(
                            holder.itemView.getContext(), UiResourceConstant.IC_CHEVRON_RIGHT));
                        lArrowWithSpaceViewHolder.mTextViewSettingPropertyName.setTextColor(Util
                            .getColorFromResourceManager(holder.itemView.getContext(),
                                VehicleHmiConstants.ColorConst.COLOR_BASE));

                        lArrowWithSpaceViewHolder.updateTuneKnob(position, sSelectedItemPosition);
                    }
                }
                break;
            case ButtonType.TOGGLE_WITH_SPACE:
                VehicleSettingsToggleSpaceListViewHolder lToggleSpaceHolder
                    = (VehicleSettingsToggleSpaceListViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        lToggleSpaceHolder.mToggleButton.setChecked(settingsItemData.getSettingValue()
                            == VehicleHmiConstants.ToggleSelection.CHECKED);
                        String settingPropertyName;
                        if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV) {
                            settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                settingsItemData.getSettingId()) + UiResourceConstant.EMPTY_SPACE
                                + UiResourceConstant.OPEN_BRACE
                                + UiResourceConstant.TRAILER1
                                + UiResourceConstant.CLOSING_BRACE;
                            TraceLog.log(VehicleHmiConstants.TAG, "settingPropertyName : " + settingPropertyName);
                        }
                        if (settingsItemData.getSettingId() == SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ) {
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                settingPropertyName = Util.getStringResource(holder.itemView.getContext(),
                                    UiResourceConstant.SETTINGS_RADIO_DAB_DE_SELECT_ALL);
                            } else {
                                settingPropertyName = Util.getStringResource(holder.itemView.getContext(),
                                    UiResourceConstant.SETTINGS_RADIO_DAB_SELECT_ALL);
                            }
                        } else {
                            settingPropertyName = sUtil.propertyToString(holder.itemView.getContext(),
                                settingsItemData.getSettingId());
                        }
                        TraceLog.log("RAIN_SENSOR_TOGGLE", "setting list item : " + settingPropertyName);
                        lToggleSpaceHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        lToggleSpaceHolder.updateTuneKnob(position, sSelectedItemPosition);
                        if (settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            || (!settingsItemData.getIsEnable())) {
                            ((VehicleSettingsToggleSpaceListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            ((VehicleSettingsToggleSpaceListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lToggleSpaceHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                            lToggleSpaceHolder.mToggleButton.setSoundEffectsEnabled(false);
                        } else {
                            ((VehicleSettingsToggleSpaceListViewHolder) holder).mViewGrayedOut
                                .setVisibility(View.GONE);
                            ((VehicleSettingsToggleSpaceListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lToggleSpaceHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue() == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                            lToggleSpaceHolder.mToggleButton.setSoundEffectsEnabled(true);
                        }
                        if (!settingsItemData.getIsEnable()) {
                            lToggleSpaceHolder.mViewGrayedOut
                                .setVisibility(View.VISIBLE);
                            lToggleSpaceHolder
                                .mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON_DISABLED));
                            } else {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF_DISABLED));
                            }
                        } else {
                            lToggleSpaceHolder.mViewGrayedOut
                                .setVisibility(View.GONE);
                            lToggleSpaceHolder.mTextViewSettingPropertyName
                                .setTextColor(Util.getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                            if (settingsItemData.getSettingValue()
                                == VehicleHmiConstants.ToggleSelection.CHECKED) {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_ON));
                            } else {
                                lToggleSpaceHolder.mToggleButton.setBackground(
                                    Util.getImageFromResourceManager(holder.itemView.getContext(),
                                        UiResourceConstant.CHECKBOX_OFF));
                            }
                        }
                    }
                }
                break;
            default:
                VehicleSettingsListViewHolder lHolder = (VehicleSettingsListViewHolder) holder;
                if (sSettingListItem.size() > position) {
                    SettingsListItem settingsItemData = sSettingListItem
                        .get(position);
                    if (settingsItemData != null) {
                        String settingPropertyName = sUtil.propertyToString(holder.itemView
                            .getContext(), settingsItemData
                            .getSettingId());
                        lHolder.mTextViewSettingPropertyName.setText(settingPropertyName);
                        if ((settingsItemData.getRestrictionStatus()
                            == JudgmentState.RESTRICTED
                            && settingsItemData.getSettingId()
                            != Kind.RESET_RESTORE_APPS_USER_ACTION && settingsItemData.getSettingId()
                            != Kind.SAFETY_AND_ASSISTANCE
                            && settingsItemData.getSettingId()
                            != Kind.CHECK_FOR_SOFTWARE_UPDATES)
                            || (!settingsItemData.getIsEnable())) {
                            handleDefaultGrayedOutLayoutVisibility(holder,
                                JudgmentState.RESTRICTED);
                            ((VehicleSettingsListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolder) holder).mDetailListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            lHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                        } else {
                            handleDefaultGrayedOutLayoutVisibility(holder,
                                JudgmentState.NOT_RESTRICTED);
                            ((VehicleSettingsListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            ((VehicleSettingsListViewHolder) holder).mDetailListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                            lHolder.mTextViewSettingPropertyName.setTextColor(Util
                                .getColorFromResourceManager(holder.itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                        }
                        if (settingsItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                            && (settingsItemData.getSettingId()
                            == Kind.RESET_RESTORE_APPS_USER_ACTION)) {
                            ((VehicleSettingsListViewHolder) holder).mViewGrayedOut
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                            ((VehicleSettingsListViewHolder) holder).mDetailListItemLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                        }
                        if (position == sSelectedItemPosition && !mData.getmIsExternalKeyPress()
                                || mData.getmIsReturnFromPopup()) {
                            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
                            lHolder.updateTuneKnob(position, sSelectedItemPosition);
                        } else {
                            lHolder.updateTuneKnob(position, sSelectedItemPosition);
                        }
                    }
                }
                break;
        }
        TraceLog.exitLog();
    }

    private int getInfoIcon() {
        int mInfoIcon;
        if (mIconEnable) {
            mInfoIcon = hmi.common.resources.R.drawable.ic_info_40;
        } else {
            mInfoIcon = hmi.common.resources.R.drawable.ic_info_disabled_40;
        }
        return mInfoIcon;
    }


    private Drawable getInfoIcon(Context mContext) {
        final Resources res = mContext.getResources();
        Drawable mDrawable;
        switch (mScreenSize.getData()) {
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                if (mIconEnable) {
                    mDrawable = res.getDrawable(hmi.common.resources.R.drawable.ic_info_24);
                } else {
                    mDrawable = res.getDrawable(hmi.common.resources.R.drawable.ic_info_disabled_24);
                }
                break;
            default:
                if (mIconEnable) {
                    mDrawable = res.getDrawable(hmi.common.resources.R.drawable.ic_info_40);

                } else {
                    mDrawable = res.getDrawable(hmi.common.resources.R.drawable.ic_info_disabled_40);

                }
                break;
        }
        return mDrawable;
    }

    private boolean setIcon(int kind) {
        boolean returnValue = false;
        switch (kind) {
            case Kind.UNITS:
            case Kind.DISPLAY_MODE:
            case Kind.DISPLAY_SET_THEME:
            case Kind.DISPLAY_UNITS:
            case Kind.TOUCH_SCREEN_BEEP:
            case Kind.SHOW_MAIN_CATEGORY_BAR_LABELS:
            case Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
            case Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
            case Kind.READY_TO_DRIVE_POP_UP:
            case Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS:
            case Kind.FORWARD_COLLISION_WARNING:
            case Kind.FORWARD_COLLISION_SENSITIVITY:
            case Kind.PEDESTRIAN_EMERGENCY_BRAKING:
            case Kind.SEAT_BELT_PULL:
            case Kind.STEERING_WHEEL_VIBRATION:
            case Kind.SAFETY_LANE_SENSE_WARNING:
            case Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF:
            case Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case Kind.THEME_MODE:
            case Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
            case Kind.SAFETY_LANE_SENSE_STRENGTH:
            case Kind.PAM_ALERT_MODE:
            case Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case Kind.PAM_ALERT_FRONT_VOLUME:
            case Kind.PAM_ALERT_REAR_VOLUME:
            case Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case Kind.KEY_SENSE_PAM_ALERT_MODE:
            case Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
            case Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
            case Kind.ACTIVE_PARK_MODE:
            case Kind.ACTIVE_PARK_PROX_CHIME:
            case Kind.RKE_MEMORY_LINK_ENABLE:
            case Kind.SDW_SETTING:
            case Kind.DROWSY_DRIVER_ALERT:
            case Kind.SAFETY_BLIND_SPOT_ALERT:
            case Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT:
            case Kind.SAFETY_PADDLE_SHIFTERS:
            case Kind.SAFETY_POWER_SIDE_STEP:
            case Kind.SAFETY_HILL_START_ASSIST:
            case Kind.SAFETY_TIRE_FILL_ASSIST:
            case Kind.TIRE_FILL_ALERT:
            case Kind.EASY_EXIT_D:
            case Kind.SYNC_TIME_WITH_GPS:
            case Kind.PED_EM_BREAK_WARN_ACT:
            case Kind.SHOW_TIME_IN_STATUS_BAR:
            case Kind.SET_DATE:
            case Kind.DO_NOT_DISTURB_ALL:
            case Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER:
            case Kind.SVC_DELAY:
            case Kind.SVC_GUIDELINES:
            case Kind.PARK_VIEW_CAMERA_DELAY:
            case Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES:
            case Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES:
            case Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES:
            case Kind.VEHICLE_CARGO_CAMERA:
            case Kind.VEHICLE_FWD_FACING_CAMERA:
            case Kind.VEHICLE_AUX_CAMERA_1:
            case Kind.VEHICLE_AUX_CAMERA_2:
            case Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case Kind.MIRROR_AUTO_FOLD:
            case Kind.MIRROR_RAIN_SENSOR:
            case Kind.MIRROR_HEADLIGHTS_WITH_WIPERS:
            case Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            case Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case Kind.LIGHT_GREETING_LIGHTS_LEVEL:
            case Kind.LIGHT_GREETING_LIGHTS:
            case Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case Kind.LIGHT_STEERING_DIRECTED_LIGHTS:
            case Kind.LIGHT_HEADLIGHT_DIP:
            case Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
            case Kind.BRAKES_AUTO_PARK_BRAKE:
            case Kind.DOORS_AUTO_DOOR_LOCKS:
            case Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:
            case Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS:
            case Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
            case Kind.DOORS_PASSIVE_ENTRY:
            case Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB:
            case Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case Kind.DOORS_SLIDING_DOOR_ALERT:
            case Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case Kind.SEATS_COMFORT_EASY_EXIT_SEATS:
            case Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT:
            case Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY:
            case Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY:
            case Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY:
            case Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION:
            case Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
            case Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
            case Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
            case Kind.AUTO_ON_DRIVER_COMFORT:
            case Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
            case Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
            case Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case Kind.SUSPENSION_AERO_MODE:
            case Kind.SUSPENSION_TIRE_JACK_MODE:
            case Kind.SUSPENSION_TRANSPORT_MODE:
            case Kind.SUSPENSION_WHEEL_ALIGNMENT:
            case Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
            case Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ:
            case Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES:
            case Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ:
            case Kind.RADIO_REGIONAL_REQ:
            case Kind.RADIO_DAB_SLIDESHOW_REQ:
            case Kind.RADIO_EMERGENCY_ALARM_REQ:
            case Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
            case Kind.CAMERA_CHMSL_GUIDEANCELINE:
            case Kind.THIRD_ROW_POWER_LKT:
            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_SIX_TYPE:
            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_SIX_POWER_SOURCE:
            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                returnValue = true;
                break;
            case Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                if (mListener.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                    || mListener.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                    returnValue = true;
                } else {
                    returnValue = false;
                }
                break;
            default:
                break;
        }
        if (sSettingListItem.get(Util.getPositionOfItemFromList(kind,
            sSettingListItem)).getSettingType() == Kind.DISPLAY_SET_THEME) {
            returnValue = false;
        }

        return returnValue;
    }

    /**
     * @param kind KInd value
     * @return isKeySenseRedundantSettings
     * @brief Method to check Key sense icon required or not
     */
    private boolean isKeySenseRedundentSettings(int kind) {
        boolean returnValue = false;
        switch (kind) {
            case Kind.PAM_ALERT_MODE:
            case Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case Kind.PAM_ALERT_FRONT_VOLUME:
            case Kind.PAM_ALERT_REAR_VOLUME:
            case Kind.FORWARD_COLLISION_WARNING:
            case Kind.FORWARD_COLLISION_SENSITIVITY:
            case Kind.SAFETY_BLIND_SPOT_ALERT:
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_KEY_SENSE_REDUNDANT_SETTING_TRUE);
                returnValue = true;
                break;
            default:
                returnValue = false;
                break;
        }
        boolean teenKeyPresent = (VsmServiceInterfaceManager.getInstance()
            .getStatus(Kind.KEY_SENSE_TEEN_KEY_PRESENCE) == 1 ? true : false);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_KEY_SENSE_TEEN_KEY_PRESENT, teenKeyPresent);
        return returnValue && teenKeyPresent;
    }

    /**
     * @param kind KInd value
     * @return value indicating isKeySenseRedundantSettingsSpeedLimiter
     * @brief Method to check Key sense icon required or not
     */

    private boolean isKeySenseRedundentSettingsSpeedLimiter(int kind) {
        boolean returnValue = false;
        switch (kind) {
            case Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
                returnValue = true;
                break;
            default:
                returnValue = false;
                break;
        }
        boolean prndlDisp = (VsmServiceInterfaceManager.getInstance().getStatus(Kind.PRNDL_DISP)
            == 1 ? true : false);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_KEY_SENSE_PRNDL_DISP, prndlDisp);
        return returnValue && prndlDisp;
    }

    /**
     * @param settingId : Navigation settings id
     * @return iconResource : Resource icon string
     * @breif Method to get Navigation settings icon resource name
     */
    private String getNavigationSettingsIcon(int settingId) {
        String iconResource;
        if (settingId == Kind.SHOW) {
            iconResource = UiResourceConstant.NAVIGATION_ICON_SHOW_MAP;
        } else if (settingId == Kind.MAPVIEW) {
            iconResource = UiResourceConstant.NAVIGATION_ICON_MAP_VIEW;
        } else if (settingId == Kind.ROUTING) {
            iconResource = UiResourceConstant.NAVIGATION_ICON_ROUTING;
        } else if (settingId == Kind.SOUND) {
            iconResource = UiResourceConstant.NAVIGATION_ICON_SOUNDS_AND_ALERTS;
        } else {
            iconResource = UiResourceConstant.NAVIGATION_ICON_OTHERS;
        }

        return iconResource;
    }


    /**
     * @param parent   : Parent view group.
     * @param layoutId : Child layout Id.
     * @return view : Child view of the recycler view.
     * @brief Method to get child layout of the recycler view.
     */
    private View getChildView(ViewGroup parent, int layoutId) {
        View view = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent,
                false);
        }
        return view;
    }

    /**
     * @param settingsDetailList : list of settings detail data.
     * @breif Method to set settings details list.
     */
    public void setSettingsDetailList(List<SettingsListItem> settingsDetailList) {
        if (settingsDetailList != null) {
            sSettingListItem = new ArrayList<>(settingsDetailList);
        }
    }

    /**
     * @return int : Returns the total list count.
     * @brief Method which returns the total list item count.
     */
    @Override
    public int getItemViewType(int position) {
        int viewType;
        if (sSettingListItem.get(position).getSettingType() == Kind.DISPLAY_SET_THEME) {
            viewType = ButtonType.SELECT;
        } else if (sSettingListItem.get(position).getSettingType() == Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM
            || sSettingListItem.get(position).getSettingType() == Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS) {
            viewType = ButtonType.MULTITEXTTOGGLE;
        } else {
            viewType = sUtil.getButtonType(sSettingListItem.get(position).getSettingId(),
                sSettingListItem.get(position).getSettingPossibleValues());
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_VIEW_TYPE, viewType);
        return viewType;
    }

    /**
     * @return int : Returns the total list count.
     * @brief Method which returns the total list item count.
     */
    @Override
    public int getItemCount() {
        return sSettingListItem.size();
    }

    /**
     * @brief Method to handle selector graying out.
     */
    private void handleSelectorView(int constantValue, RecyclerView.ViewHolder selectorHolder,
                                    boolean isSelected, boolean checkForHeadlights, boolean ignitionStatus) {
        SettingsListItem settingsListItem = new SettingsListItem(Kind
            .SYNC_TIME_WITH_GPS, Kind.CLOCK_AND_DATE, 0,
            null, true);
        if (sSettingListItem.contains(settingsListItem)) {
            int settingIndex = Util.getPositionOfItemFromList(
                constantValue, sSettingListItem);
            if (isSelected && settingIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                if (sSettingListItem.get(settingIndex).getSettingValue() == VehicleHmiConstants
                    .ToggleSelection.CHECKED || (!ignitionStatus)) {
                    handleSelectorGrayedOutLayoutVisibility(selectorHolder,
                        VehicleHmiConstants.Visibility.VIEW_VISIBLE);
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mGrayedLayout
                            .setSoundEffectsEnabled(VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_FALSE);
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mNumberPicker
                        .disableNumberPicker();
                } else {
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mNumberPicker.enableNumberPicker();
                    handleSelectorGrayedOutLayoutVisibility(selectorHolder,
                            VehicleHmiConstants.Visibility.VIEW_INVISIBLE);
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mTextViewSettingsDetailPropertyName
                            .setTextColor(Util.getColorFromResourceManager(((
                                    VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).itemView
                                    .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                }
            } else if (settingIndex >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                if (sSettingListItem.get(settingIndex).getSettingValue() == VehicleHmiConstants
                    .ToggleSelection.NOT_CHECKED) {
                    handleSelectorGrayedOutLayoutVisibility(selectorHolder,
                        VehicleHmiConstants.Visibility.VIEW_VISIBLE);
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mGrayedLayout
                            .setSoundEffectsEnabled(VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_FALSE);
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mNumberPicker
                        .disableNumberPicker();
                } else {
                    ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mNumberPicker
                        .enableNumberPicker();
                    if (checkForHeadlights) {
                        handleSelectorGrayedOutLayoutVisibility(selectorHolder,
                            VehicleHmiConstants.Visibility.VIEW_INVISIBLE);
                        ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder)
                            .mTextViewSettingsDetailPropertyName
                            .setTextColor(Util.getColorFromResourceManager(((
                                VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).itemView
                                .getContext(), VehicleHmiConstants.ColorConst.COLOR_BASE));
                    } else {
                        handleSelectorGrayedOutLayoutVisibility(selectorHolder,
                            VehicleHmiConstants.Visibility.VIEW_VISIBLE);
                        ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mGrayedLayout
                                .setSoundEffectsEnabled(VehicleHmiConstants
                                        .CONSTANT_BOOLEAN_FALSE);
                        ((VehicleSettingsDetailNumberPickerViewHolder) selectorHolder).mNumberPicker
                            .disableNumberPicker();
                    }
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_NA_IN_LIST);
            }
        }
    }

    /**
     * @param grayedHolder :
     * @param visibility   : visibility of view
     * @brief Method to handle selector graying out
     */
    private void handleSelectorGrayedOutLayoutVisibility(RecyclerView.ViewHolder grayedHolder,
                                                         int visibility) {
        if (visibility == VehicleHmiConstants.Visibility.VIEW_VISIBLE) {
            ((VehicleSettingsDetailNumberPickerViewHolder) grayedHolder).mGrayedLayout
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsDetailNumberPickerViewHolder) grayedHolder).mGrayedLayout
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder :
     * @param visibility   : visibility of view
     * @brief Method to handle selector graying out
     */
    private void handleGrayoutInDayNightMode(RecyclerView.ViewHolder grayedHolder,
                                             int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsDetailNumberPickerViewHolder) grayedHolder).mGrayedLayout
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsDetailNumberPickerViewHolder) grayedHolder).mGrayedLayout
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility of view.
     * @brief Method to handle selector graying out
     */
    private void handleRadioGrayedOutLayoutVisibility(RecyclerView.ViewHolder grayedHolder,
                                                      int visibility) {
        if (visibility == VehicleHmiConstants.Visibility.VIEW_VISIBLE) {
            ((VehicleSettingsListRadioViewHolder) grayedHolder).mRadioGrayedLayout
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListRadioViewHolder) grayedHolder).mRadioGrayedLayout
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle arrow layout graying out.
     */
    private void handleArrowGrayedOutLayoutVisibility(
        RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsListViewHolderWithArrow) grayedHolder).mViewGrayedOut
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListViewHolderWithArrow) grayedHolder).mViewGrayedOut
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle select layout graying out.
     */
    private void handleSelectGrayedOutLayoutVisibility(
        RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsListViewHolderSelect) grayedHolder).mViewGrayedOut
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListViewHolderSelect) grayedHolder).mViewGrayedOut
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle select layout graying out.
     */
    private void handleSelectRadioGrayedOutLayoutVisibility(
        RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsListViewHolderSelectRadio) grayedHolder).mViewGrayedOut
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListViewHolderSelectRadio) grayedHolder).mViewGrayedOut
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle option text layout graying out.
     */
    private void handleOptionSelectGrayedOutLayoutVisibility(
        RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsListOptionTextViewHolder) grayedHolder).mViewGrayedOut
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListOptionTextViewHolder) grayedHolder).mViewGrayedOut
                .setVisibility(View.GONE);
        }
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle default layout graying out.
     */
    private void handleDefaultGrayedOutLayoutVisibility(
        RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((VehicleSettingsListViewHolder) grayedHolder).mViewGrayedOut
                .setVisibility(View.VISIBLE);
        } else {
            ((VehicleSettingsListViewHolder) grayedHolder).mViewGrayedOut
                .setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to change Tune Knob Hold status based on item grayed or not.
     */
    public void handleTuneKnobHoldControlStatus() {

        if (sRecyclerView.findViewHolderForAdapterPosition(sSelectedItemPosition)
            instanceof VehicleSettingsDetailNumberPickerViewHolder) {
            VehicleSettingsDetailNumberPickerViewHolder holder =
                (VehicleSettingsDetailNumberPickerViewHolder) sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (holder.mGrayedLayout.getVisibility() == View.VISIBLE) {

                Data.getInstance().setmHandleExternalKnobIncrementDecrement(
                    VehicleHmiConstants.TUNE_KNOB_HOLD_STATUS_FALSE);
            }
        } else {

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INSTANE_NOT_RELATED_TO_NUMBER_PICKER);

            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Instance is not "
                + "related to VehicleSettingsDetailNumberPickerViewHolder");
        }
    }

    /**
     * @param position : value
     * @return : integer value as position
     * @brief : This method is used to get the acual position
     */
    private int getActualTrailerSettingsPosition(int position) {
        int actualPosition = position;
        if (sIsTrailerSurroundCameraAvailable) {
            actualPosition -= 1;
        }
        return actualPosition;
    }

    /**
     * @param settingIndex : Setting Index
     * @param context      : Context
     * @return String : transformed setting name
     * @brief Method to set setting name of Auto on driver
     */
    private String getAutoOnDriverSettingName(int settingIndex, Context context) {
        TraceLog.entryLog();
        String propertyName = Util.getStringResource(context, UiResourceConstant.AUTO_ON_SETTING);
        if (sUtil.isPnetArchitecture()) {
            propertyName = Util.getStringResource(context,
                UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);
        } else if (VsmServiceInterfaceManager.getInstance().isDT25()) {
            propertyName = Util.getStringResource(context,
                    UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);
        } else {
            switch (settingIndex) {
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(context,
                        UiResourceConstant.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_STEERING_WHEEL:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(context, UiResourceConstant.HEATED_SEAT_STEERING_WHEEL);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT_VENTED_SEAT:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(context, UiResourceConstant.HEATED_SEAT_VENTED_SEAT);
                    break;
                case VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(context, UiResourceConstant.HEATED_SEAT);
                    break;
                default:
                    propertyName = propertyName + VehicleHmiConstants.BLANK_STRING_VALUE
                        + Util.getStringResource(context, UiResourceConstant.HEATED_SEAT);
            }
        }
        TraceLog.exitLog();
        return propertyName;
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @param view     : view Id
         * @param position : position of the list item
         * @brief Interface for item onClick recyclerView;
         */
        void onLayoutClick(View view, int position);

        /**
         * @param view     : view Id
         * @param position : position of the list item
         * @param isUpdate : boolean
         * @brief Interface for item onClick recyclerView;
         */
        void onListClick(View view, int position, boolean isUpdate);

        /**
         * @brief Interface for item onClick recyclerView;
         * @param view : view Id
         * @param position : position of the list item
         * @param isUpdate : boolean
         * @param isTuneKnob : boolean
         */
        default void onListClick(View view, int position, boolean isUpdate, boolean isTuneKnob) {}

        /**
         * @brief Interface for item on selected List
         * @param view : view Id
         * @param position : position of the list item
         * @param isUpdate : boolean
         * @brief Interface for item on selected List
         */
        void onListValueClick(View view, int position, boolean isUpdate);

        /**
         * @param view                 : view Id
         * @param position             : position of the list item
         * @param radioButtonArrayList : List of Radio Button
         * @param isUpdate             : boolean
         * @brief Interface for radio List onClick recyclerView;
         */
        void onRadioListClick(View view, int position, ArrayList<RadioButton> radioButtonArrayList,
                              boolean isUpdate);

        /**
         * @param view      : view Id
         * @param position  : position of the list item
         * @param ischecked : item checked or not
         * @param isUpdate  : boolean
         * @brief Interface for Toggle list onClick recyclerView;
         */
        void onToggleListClick(View view, int position, boolean ischecked, boolean isUpdate);

        /**
         * @param position : position of the list item
         * @param value    : item value
         * @brief Interface for Number Pick onClick recyclerView;
         */
        void onNumberPickerClick(int position, int value);

        /**
         * @param view            : view Id
         * @param adapterPosition : position of the list item
         * @param isUpdate        : boolean
         * @brief Interface for Select list onClick recyclerView;
         */
        void onSelectListClick(View view, int adapterPosition, boolean isUpdate);

        /**
         * @param view       : view Id
         * @param position   : position of the list item
         * @param isSelected : boolean
         * @param isUpdate   : boolean
         * @brief Interface for Toggle list onClick recyclerView;
         */
        void onButtonClick(View view, int position, boolean isSelected, boolean isUpdate);

        /**
         * @param view            : view Id
         * @param adapterPosition : position of the list item
         * @param isUpdate        : boolean
         * @brief Interface for Select list onClick recyclerView;
         */
        void onShortcutListClick(View view, int adapterPosition, boolean isUpdate);

        /**
         * @param adapterPosition : position of the list item
         * @param isUpdate        : boolean
         * @brief Interface for highlight Selected list;
         */
        void highlightSelectedList(int adapterPosition, boolean isUpdate);

        /**
         * @brief Method to play rejection tone;.
         */
        void playRejectionTone();

        /**
         * @brief Interface for Number Pick long click;
         */
        void onNumberPickerLongClick();

        /**
         * @brief Interface for Touch view.
         */
        void onTouchView();

        /**
         * @param view      : view Id
         * @param position  : position of the list item
         * @param ischecked : item checked or not
         * @param isUpdate  : boolean
         * @brief Interface for Toggle list onClick recyclerView;
         */
        void onMultiTextToggleListClick(View view, int position, boolean ischecked, boolean isUpdate);


        /**
         * @param settingId : Setting ID
         * @param listener  : Instance of listener
         * @brief Interface to add listener for notification
         */
        void onInfoFragListener(int settingId, IVehicleSettingsInfoListener listener);

        /**
         * @brief Interface to add listener for vehicleModel
         */
        int getVehicleModel();

        /**
         * @brief Interface to add listener for Auto On Driver Comfort status
         */
        int getAutoOnDriverComfort();

        /**
         * @param kind  : kind
         * @param value : value
         * @brief Interface to update show the popoup related to DDC
         */
        void showDdcPopup(int kind, int value);

    }

    /**
     * @brief This is the view holder class for Settings Detail list for Number Picker.
     */
    public static class VehicleSettingsDetailNumberPickerViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, INumberPicker, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingsDetailPropertyName;

        /**
         * Listener for Item Click.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Listener for Item Click.
         */
        private View mGrayedLayout;

        /**
         * Instance of NumberPicker.
         */
        private NumberPicker mNumberPicker;

        /**
         * Main RelativeLayout for SelectorListItemLayout.
         */
        private RelativeLayout mSelectorListItemLayout;

        /**
         * Variable to keep the ConstraintLayout Main View.
         */
        private ConstraintLayout mConstraintLayoutMain;

        /**
         * @param view     : Represents the view.
         * @param listener : listener of VehicleSettingsDetailAdapter.ItemClickListener
         * @brief Constructor for VehicleSettingsDetailNumberPickerViewHolder.
         */
        public VehicleSettingsDetailNumberPickerViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingsDetailPropertyName = view.findViewById(R.id.text_view_label);
            mNumberPicker = view.findViewById(R.id.number_picker_display_setting);
            mConstraintLayoutMain = view.findViewById(R.id.constraint_layout_main);
            mSelectorListItemLayout = view.findViewById(R.id
                .relative_layout_selector_list_tiem_layout);
            mSelectorListItemLayout.setClickable(false);
            mGrayedLayout = view.findViewById(R.id.increment_list_grayed);
            setListener(view);
            setRootView(mConstraintLayoutMain);
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mConstraintLayoutMain.setOnClickListener(this);
            mNumberPicker.addPresenterListener(this);
            mNumberPicker.setOnClickListener(this);
            mSelectorListItemLayout.setOnClickListener(this);
            mGrayedLayout.setOnClickListener(this);
            mSelectorListItemLayout.setOnTouchListener(this);
            mGrayedLayout.setOnTouchListener(this);
            TraceLog.exitLog();

        }

        /**
         * @param v : view.
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View v) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                SettingsListItem settingsItemData = sSettingListItem.get(getAdapterPosition());
                if (v.getId() == R.id.increment_list_grayed || v.getId() == R.id.constraint_layout_main) {
                    mListener.playRejectionTone();
                    if (!settingsItemData.getIsEnable()
                            && (settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED)) {
                        mListener.showDdcPopup(VsmServiceInterfaceConstants
                                        .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    }
                } else {
                    mListener.onLayoutClick(v, getAdapterPosition());
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to call INumberPicker Abstract Method
         */
        @Override
        public void onClick() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_LIST_ITEM_SIZE, sSettingListItem.size());
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CLICK);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_CLICK_NUMBER_PICKER_VALUE,
                     mNumberPicker.getNumberPickerValue());
                mListener.onNumberPickerClick(getAdapterPosition(), mNumberPicker
                    .getNumberPickerValue());

            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle long click event
         */
        @Override
        public void onLongClick(int value) {
            TraceLog.entryLog();

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (sSettingListItem.get(getAdapterPosition()).getSettingId() == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON
                    || sSettingListItem.get(getAdapterPosition()).getSettingId()
                    == Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF
                    || sSettingListItem.get(getAdapterPosition()).getSettingId()
                    == Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY) {
                    mListener.onNumberPickerClick(getAdapterPosition(), value);
                }
            }
            mListener.onNumberPickerLongClick();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle long click event release
         */
        @Override
        public void onLongClickRelease() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_LONG_CLICK_RELEASE);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if ((sSettingListItem.get(getAdapterPosition()).getSettingId() != Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON
                    && sSettingListItem.get(getAdapterPosition()).getSettingId()
                    != Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF)
                    || sSettingListItem.get(getAdapterPosition()).getSettingId()
                    != Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY) {
                    mListener.onNumberPickerClick(getAdapterPosition(), mNumberPicker.getNumberPickerValue());
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_TUNE_KNOB_ENTER);
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VSDA  handleTuneKnobLeftScroll ");
            handleClickHighlight();
            RecyclerView.ViewHolder tempSelectorViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempSelectorViewHolder != null) {
                if (tempSelectorViewHolder instanceof VehicleSettingsDetailNumberPickerViewHolder) {
                    VehicleSettingsDetailNumberPickerViewHolder holder =
                        (VehicleSettingsDetailNumberPickerViewHolder) tempSelectorViewHolder;
                    if (holder.mGrayedLayout.getVisibility() == View.VISIBLE) {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GRAYED_LAYOUT_VISIBLE);
                    } else {
                        if (holder.mNumberPicker.checkNegativeButtonClickable()) {
                            holder.mNumberPicker.onNegativeButtonClick();
                            mListener.onNumberPickerClick(sSelectedItemPosition, holder.mNumberPicker
                                .getNumberPickerValue());
                        }
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId
                        .VEHICLE_HMI_INSTANCE_NOT_RELATED_VIEW_HOLDER);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_RECYCLER_VIEW_HOLDER_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VSDA  handleClickHighlight ");
            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsDetailNumberPickerViewHolder) {
                VehicleSettingsDetailNumberPickerViewHolder holder =
                    (VehicleSettingsDetailNumberPickerViewHolder) tempViewHolder;
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    holder.updateTuneKnob(true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VSDA  handleTuneKnobRightScroll ");
            RecyclerView.ViewHolder tempSelectorViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempSelectorViewHolder != null) {
                if (tempSelectorViewHolder instanceof VehicleSettingsDetailNumberPickerViewHolder) {
                    VehicleSettingsDetailNumberPickerViewHolder holder =
                        (VehicleSettingsDetailNumberPickerViewHolder) tempSelectorViewHolder;
                    if (holder.mGrayedLayout.getVisibility() == View.VISIBLE) {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_DONE);
                    } else {
                        if (holder.mNumberPicker.checkPositiveButtonClickable()) {
                            holder.mNumberPicker.onPositivButtonClick();
                            mListener.onNumberPickerClick(sSelectedItemPosition, holder.mNumberPicker
                                .getNumberPickerValue());
                        }
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NUMBERPICKER_RECYCLERVIEW_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        @Override
        public void handleBackKyPress() {

        }

        /**
         * @param event : object of MotionEvent.
         * @brief Method to handle settings list function item touch.
           it will be informed changed the item highlight on touch.
         */
        @Override
        public void onTouch(MotionEvent event) {
            TraceLog.entryLog();
            mSelectorListItemLayout.setForeground(null);
            TraceLog.exitLog();
        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_NUMBER_PICKER_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list Radio button.
     */
    public static class VehicleSettingsListRadioViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * Instance of Guideline
         */
        Guideline mGuideline;

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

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
         * Grayed Layout for the Radio
         */
        private View mRadioGrayedLayout;

        /**
         * Main RelativeLayout for RadioListItemLayout.
         */
        private RelativeLayout mRadioListItemLayout;

        /**
         * List OF Radio Buttons
         */
        private ArrayList<RadioButton> mRadioButtonArrayList = new ArrayList<>();

        /**
         * Instance of Guideline.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListRadioViewHolder(View view, VehicleSettingsDetailAdapter.ItemClickListener listener) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mRadioGrayedLayout = view.findViewById(R.id.radio_item_grayed_out_layout);
            mRadioGroup = view.findViewById(R.id.radio_group_display_setting);
            mRadioButtonFirst = view.findViewById(R.id.radio_button_label1);
            mRadioButtonSecond = view.findViewById(R.id.radio_button_label2);
            mRadioButtonThird = view.findViewById(R.id.radio_button_label3);
            mRadioListItemLayout = view.findViewById(R.id.relative_layout_radio_list_item_layout);
            mRadioListItemLayout.setTag(false);
            mGuideline = view.findViewById(R.id.guideline_text_view_label);
            mRadioButtonArrayList.add(mRadioButtonFirst);
            mRadioButtonArrayList.add(mRadioButtonSecond);
            mRadioButtonArrayList.add(mRadioButtonThird);

            mRadioButtonFirst.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            mRadioButtonSecond.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            mRadioButtonThird.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            setListener(view);
            setRootView(mRadioListItemLayout);
            setCommonSelector();

            mRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.radio_button_label1) {
                    if ((boolean) mRadioButtonFirst.getTag()) {
                        mRadioButtonFirst.setSelected(true);
                        mRadioButtonSecond.setSelected(false);
                        mRadioButtonThird.setSelected(false);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonFirst.setEnabled(false);
                        mRadioButtonSecond.setEnabled(true);
                        mRadioButtonThird.setEnabled(true);
                    }
                } else if (checkedId == R.id.radio_button_label2) {
                    if ((boolean) mRadioButtonSecond.getTag()) {
                        mRadioButtonFirst.setSelected(false);
                        mRadioButtonSecond.setSelected(true);
                        mRadioButtonThird.setSelected(false);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonFirst.setEnabled(true);
                        mRadioButtonSecond.setEnabled(false);
                        mRadioButtonThird.setEnabled(true);
                    }
                } else if (checkedId == R.id.radio_button_label3) {
                    if ((boolean) mRadioButtonThird.getTag()) {
                        mRadioButtonFirst.setSelected(false);
                        mRadioButtonSecond.setSelected(false);
                        mRadioButtonThird.setSelected(true);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonFirst.setEnabled(true);
                        mRadioButtonSecond.setEnabled(true);
                        mRadioButtonThird.setEnabled(false);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VehicleSettingsListRadioViewHolder: Unknown RB CheckedId");
                }
            });
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            //Adding radio button clicklistener
            mRadioButtonFirst.setOnClickListener(this);
            mRadioButtonSecond.setOnClickListener(this);
            mRadioButtonThird.setOnClickListener(this);
            mRadioGroup.setOnClickListener(this);
            mRadioGrayedLayout.setOnClickListener(this);
            mRadioGrayedLayout.setOnTouchListener(this);
            mRadioListItemLayout.setOnClickListener(this);
            mRadioListItemLayout.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            mData.setmIsExternalKeyPress(false);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                SettingsListItem settingsItemData = sSettingListItem.get(getAdapterPosition());
                if ((view.getTag() != null) && (!(Boolean) view.getTag())) {
                    mListener.playRejectionTone();
                } else if (view.getId() == R.id.radio_button_label1 || view.getId() == R.id.radio_button_label2
                    || view.getId() == R.id.radio_button_label3) {
                    if (view.getId() == R.id.radio_button_label1 && mRadioButtonFirst.isChecked()) {
                        mRadioButtonFirst.setSelected(true);
                        mRadioButtonSecond.setSelected(false);
                        mRadioButtonThird.setSelected(false);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonFirst.setEnabled(false);
                        mRadioButtonSecond.setEnabled(true);
                        mRadioButtonThird.setEnabled(true);
                    } else if (view.getId() == R.id.radio_button_label2 && mRadioButtonSecond.isChecked()) {
                        mRadioButtonFirst.setSelected(false);
                        mRadioButtonSecond.setSelected(true);
                        mRadioButtonThird.setSelected(false);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonSecond.setEnabled(false);
                        mRadioButtonFirst.setEnabled(true);
                        mRadioButtonThird.setEnabled(true);
                    } else if (view.getId() == R.id.radio_button_label3 && mRadioButtonThird.isChecked()) {
                        mRadioButtonFirst.setSelected(false);
                        mRadioButtonSecond.setSelected(false);
                        mRadioButtonThird.setSelected(true);
                        mRadioListItemLayout.setSelected(false);
                        mRadioButtonThird.setEnabled(false);
                        mRadioButtonFirst.setEnabled(true);
                        mRadioButtonSecond.setEnabled(true);
                    } else {
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
                    }
                    mListener.onRadioListClick(view, getAdapterPosition(), mRadioButtonArrayList, true);
                } else if (view.getId() == R.id.radio_item_grayed_out_layout) {
                    mListener.playRejectionTone();
                    if (!settingsItemData.getIsEnable()
                            && (settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                            || settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT
                            || settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND
                            || settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING)) {
                        mListener.showDdcPopup(VsmServiceInterfaceConstants
                                        .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    }
                } else {
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        handleButtonState(getAdapterPosition());
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VSDA  handleTuneKnobEnterPressed ");
            TraceLog.entryLog();
            mData.setmIsExternalKeyPress(true);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_TUNE_KNOB_ENTER);
            handleClickHighlight();
            handleButtonState(sSelectedItemPosition);
            TraceLog.exitLog();
        }

        /**
         * @param selectedPosition : selected item position
         * @brief Method to handle RadioButton state.
         */
        public void handleButtonState(int selectedPosition) {
            TraceLog.entryLog();
            int positionToSelect;
            if (sSettingListItem.get(selectedPosition).getIsEnable()) {

                if (sSettingListItem.get(selectedPosition).getSettingValue()
                    == VehicleHmiConstants.ZERO_INDEX && sSettingListItem.size() > 0) {
                    int[] possibleValues = sSettingListItem.get(selectedPosition).getSettingPossibleValues();
                    if (possibleValues != null) {
                        positionToSelect = sSettingListItem.get(selectedPosition)
                                .getSettingPossibleValues().length - VehicleHmiConstants.DECREMENT_VALUE;
                    } else {
                        positionToSelect = VehicleHmiConstants.ZERO_INDEX;
                    }
                } else {
                    positionToSelect = sSettingListItem.get(selectedPosition)
                        .getSettingValue() - VehicleHmiConstants.DECREMENT_VALUE;
                }

                RecyclerView.ViewHolder tempRadioViewHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(selectedPosition);
                if (tempRadioViewHolder != null) {
                    if (tempRadioViewHolder instanceof VehicleSettingsListRadioViewHolder) {
                        VehicleSettingsListRadioViewHolder radioViewHolder =
                            (VehicleSettingsListRadioViewHolder) tempRadioViewHolder;
                        if (radioViewHolder.mRadioGrayedLayout.getVisibility() == View.VISIBLE) {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_RADIO_ACTION_NOT_DONE);
                        } else {
                            radioViewHolder.mRadioGroup.check(radioViewHolder.mRadioButtonArrayList
                                .get(positionToSelect).getId());
                            mListener.onRadioListClick(null, selectedPosition, radioViewHolder
                                .mRadioButtonArrayList, false);
                        }
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INSTACE_NOT_RELATED_RADIO);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_RADIO_ADAPTER_POSITION_NULL);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListRadioViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("RadioViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("RadioViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list Radio button.
     */
    public static class VehicleSettingsListRadioViewTwoRowsHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * RadioButton for selecting ID.
         */
        int mSelectedId = -1;

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * RadioGroup for grouping Radio buttons.
         */
        private RelativeRadioGroup mRadioGroup;

        /**
         * RadioButtons for first radio button.
         */
        private RadioButton mRadioButton1;

        /**
         * RadioButtons for second radio button.
         */
        private RadioButton mRadioButton2;

        /**
         * RadioButtons for third radio button.
         */
        private RadioButton mRadioButton3;

        /**
         * RadioButtons for fourth radio button.
         */
        private RadioButton mRadioButton4;

        /**
         * RadioButtons for selected radio button.
         */
        private RadioButton mRadioButton;

        /**
         * Main LinearLayout for RadioTwoRowsMainLayout.
         */
        private LinearLayout mRadioTwoRowsListItemLayout;

        /**
         * List OF Radio Buttons
         */
        private ArrayList<RadioButton> mRadioButtonArrayList = new ArrayList<>();


        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListRadioViewTwoRowsHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);

            mRadioGroup = view.findViewById(R.id.radio_group_display_setting);
            mRadioButton1 = view.findViewById(R.id.radio_button_label1);
            mRadioButton2 = view.findViewById(R.id.radio_button_label2);
            mRadioButton3 = view.findViewById(R.id.radio_button_label3);
            mRadioButton4 = view.findViewById(R.id.radio_button_label4);
            mRadioTwoRowsListItemLayout = view.findViewById(R.id
                .linear_layout_radio_two_rows_list_item_layout);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);

            mRadioButton1.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            mRadioButton2.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            mRadioButton3.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);
            mRadioButton4.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.TOGGLE_BUTTON_STATES), null);

            mRadioButtonArrayList.add(mRadioButton1);
            mRadioButtonArrayList.add(mRadioButton2);
            mRadioButtonArrayList.add(mRadioButton3);
            mRadioButtonArrayList.add(mRadioButton4);
            setListener(view);
            setRootView(mRadioTwoRowsListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            //Adding radio button clicklistener
            mRadioButton1.setOnClickListener(this);
            mRadioButton2.setOnClickListener(this);
            mRadioButton3.setOnClickListener(this);
            mRadioButton4.setOnClickListener(this);
            mRadioGroup.setOnClickListener(this);
            mRadioTwoRowsListItemLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mRadioTwoRowsListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }


        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.radio_button_label1 || view.getId() == R.id.radio_button_label2
                    || view.getId() == R.id.radio_button_label3 || view.getId() == R.id.radio_button_label4) {
                    // get selected radio button from radioGroup
                    //selectedId = mRadioGroup.getCheckedRadioButtonId();
                    mSelectedId = view.getId();

                    // find the radiobutton by returned id
                    mRadioButton = view.findViewById(mSelectedId);

                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Radio button is already selected : "
                        + mRadioButton.getText().toString());

                    if (view.getId() == R.id.radio_button_label1 && mRadioButton.isChecked()) {
                        mRadioButton1.setEnabled(false);
                        mRadioButton2.setEnabled(true);
                        mRadioButton3.setEnabled(true);
                        mRadioButton4.setEnabled(true);
                    } else if (view.getId() == R.id.radio_button_label2 && mRadioButton.isChecked()) {
                        mRadioButton1.setEnabled(true);
                        mRadioButton2.setEnabled(false);
                        mRadioButton3.setEnabled(true);
                        mRadioButton4.setEnabled(true);
                    } else if (view.getId() == R.id.radio_button_label3 && mRadioButton.isChecked()) {
                        mRadioButton1.setEnabled(true);
                        mRadioButton2.setEnabled(true);
                        mRadioButton3.setEnabled(false);
                        mRadioButton4.setEnabled(true);
                    } else if (view.getId() == R.id.radio_button_label4 && mRadioButton.isChecked()) {
                        mRadioButton1.setEnabled(true);
                        mRadioButton2.setEnabled(true);
                        mRadioButton3.setEnabled(true);
                        mRadioButton4.setEnabled(false);
                    } else {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Invalid radio button");
                    }

                    mListener.onRadioListClick(view, getAdapterPosition(), mRadioButtonArrayList, true);
                } else if (view.getId() == R.id.view_grayed_out) {
                    mListener.playRejectionTone();
                } else {
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        sSelectedItemPosition = getAdapterPosition();
                        handleTuneKnobEnterPressed();
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TUNE_KNOB_ENTER);
            handleClickHighlight();
            int positionToSelect;
            if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                if (sSettingListItem.get(sSelectedItemPosition).getSettingValue()
                    == VehicleHmiConstants.ZERO_INDEX) {
                    positionToSelect = sSettingListItem.get(sSelectedItemPosition)
                        .getSettingPossibleValues().length - VehicleHmiConstants.DECREMENT_VALUE;
                } else {
                    positionToSelect = sSettingListItem.get(sSelectedItemPosition)
                        .getSettingValue() - VehicleHmiConstants.DECREMENT_VALUE;
                }
                RecyclerView.ViewHolder tempRadioTwoRowsHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
                if (tempRadioTwoRowsHolder != null) {
                    if (tempRadioTwoRowsHolder instanceof VehicleSettingsListRadioViewTwoRowsHolder) {
                        VehicleSettingsListRadioViewTwoRowsHolder radioTwoRowsHolder =
                            (VehicleSettingsListRadioViewTwoRowsHolder) tempRadioTwoRowsHolder;
                        radioTwoRowsHolder.mRadioGroup.setCheckedStateForView(radioTwoRowsHolder
                            .mRadioButtonArrayList.get(positionToSelect).getId(), true);
                        mListener.onRadioListClick(null, sSelectedItemPosition, radioTwoRowsHolder
                            .mRadioButtonArrayList, false);
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId
                            .VEHICLE_HMI_RADIO_VIEW_INSTANCE_NOT_PRESENT);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_RADIO_VIEW_ADAPTER_POSITION_NULL);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListRadioViewTwoRowsHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListRadioViewTwoRowsHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListRadioViewTwoRowsHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_TWO_ROW_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list ofr toggle list.
     */
    public static class VehicleSettingsToggleListViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private ToggleButton mToggleButton;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Main RelativeLayout for ToggleListItemLayout.
         */
        private RelativeLayout mToggleListItemLayout;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Outer ConstraintLayout for touch area highlights.
         */

        private ConstraintLayout mSelectView;


        /**
         * Inner ConstraintLayout for touch area highlights
         */

        private ConstraintLayout mSelectSubView;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsToggleListViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mToggleListItemLayout = view.findViewById(R.id.relative_layout_toggle_list_item_layout);
            mSelectView = view.findViewById(R.id
                .constraint_layout_select_main);
            mSelectSubView = view.findViewById(R.id
                .constraint_layout_select_sub);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mSelectView);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mSelectView.setOnClickListener(this);
            mSelectSubView.setOnClickListener(this);
            mTextViewSettingPropertyName.setOnClickListener(this);
            mToggleButton.setOnClickListener(this);
            mToggleListItemLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mToggleListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_CLICK_VIEW);
            mData.setmIsExternalKeyPress(false);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size() && !sIsInfoPopupOpen) {
                SettingsListItem settingsItemData = sSettingListItem.get(getAdapterPosition());
                if (view.getId() == R.id.toggle_button_setting_detail) {
                    TraceLog.log(Log.INFO, "Togglebutton_viewholder", "item clicked item clicked toggle button");
                    mListener.onToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked(),
                        true);
                }  else if (view.getId() == R.id.view_grayed_out) {
                    mListener.onToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked(),
                            mToggleButton.isChecked());
                    mListener.playRejectionTone();
                    if (!settingsItemData.getIsEnable()
                            && (settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE
                            || settingsItemData.getSettingId()
                            == VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT)) {
                        mListener.showDdcPopup(VsmServiceInterfaceConstants
                                        .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    }
                } else {
                    TraceLog.log(Log.WARN, "Togglebutton_viewholder", "item clicked else case");
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        handleButtonState(getAdapterPosition(), true);
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                        if (mToggleButton.isChecked()) {
                            mListener.onToggleListClick(view, getAdapterPosition(), false,
                                true);
                        } else {
                            mListener.onToggleListClick(view, getAdapterPosition(), true,
                                true);
                        }
                    }
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onClick event not triggered");
            }
            sIsInfoPopupOpen = false;
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mData.setmIsExternalKeyPress(true);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER);
            handleClickHighlight();
            handleButtonState(sSelectedItemPosition, false);
            TraceLog.exitLog();
        }

        /**
         * @param selectedPosition : selected item position
         * @brief Method to handle ToggleButton state.
         */
        public void handleButtonState(int selectedPosition, boolean isUpdateRequired) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, "Tire_Fill_alert",
                "handleButtonState() method called position:" + selectedPosition
                        + "isUpdateRequired: " + isUpdateRequired);
            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(selectedPosition);
            if (tempToggleViewHolder != null) {
                if (tempToggleViewHolder instanceof VehicleSettingsToggleListViewHolder) {
                    if (sSettingListItem.get(selectedPosition).getIsEnable()) {
                        VehicleSettingsToggleListViewHolder holder =
                            (VehicleSettingsToggleListViewHolder) tempToggleViewHolder;
                        if (holder.mToggleButton.isChecked()) {
                            holder.mToggleButton.setChecked(false);
                        } else {
                            holder.mToggleButton.setChecked(true);
                        }
                        mListener.onToggleListClick(null, selectedPosition,
                            holder.mToggleButton.isChecked(), isUpdateRequired);
                    } else {
                        TraceLog.log(Log.WARN, "Tire_Fill_alert",
                            "item is not enabled");
                    }
                } else {
                    TraceLog.log(Log.WARN, "Tire_Fill_alert",
                        "tempToggleViewHolder is not instance of VehicleSettingsToggleListViewHolder");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND);
                }
            } else {
                TraceLog.log(Log.WARN, "Tire_Fill_alert",
                    "tempToggleViewHolder is null");
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempToggleViewHolder instanceof VehicleSettingsToggleListViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }


    /**
     * @brief This is the view holder class for Settings detail list of toggle text list .
     */
    public static class VehicleSettingsToggleListTextViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewToggleLable;

        /**
         * TextView for storing the Property name.
         */
        private ToggleButton mToggleButton;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Main RelativeLayout for ToggleListItemLayout.
         */
        private RelativeLayout mToggleListItemLayout;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Outer ConstraintLayout for touch area highlights.
         */

        private ConstraintLayout mSelectView;

        /**
         * Inner ConstraintLayout for touch area highlights
         */

        private ConstraintLayout mSelectSubView;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsToggleListTextViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mTextViewToggleLable = view.findViewById(R.id.text_view_toggle_label);
            mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mToggleListItemLayout = view.findViewById(R.id.relative_layout_toggle_list_item_layout);
            mSelectView = view.findViewById(R.id
                .constraint_layout_select_main);
            mSelectSubView = view.findViewById(R.id
                .constraint_layout_select_sub);
            view.setClickable(clickable);
            setRootView(mSelectView);
            setCommonSelector();
            setListener(view);
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mSelectView.setOnClickListener(this);
            mSelectSubView.setOnClickListener(this);
            view.setOnClickListener(this);
            mToggleButton.setOnClickListener(this);
            mToggleListItemLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mToggleListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }


        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.relative_layout_toggle_list_item_layout
                    || view.getId() == R.id.constraint_layout_select_main
                    || view.getId() == R.id.constraint_layout_select_sub) {
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        handleButtonState(getAdapterPosition());
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                        if (mToggleButton.isChecked()) {
                            mListener.onToggleListClick(view, getAdapterPosition(), false,
                                true);
                        } else {
                            mListener.onToggleListClick(view, getAdapterPosition(), true,
                                true);
                        }
                    }
                } else {
                    mListener.onToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked(),
                        true);
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER);
            handleClickHighlight();
            handleButtonState(sSelectedItemPosition);
            TraceLog.exitLog();
        }

        /**
         * @param selectedPosition : selected item position
         * @brief Method to handle ToggleButton state.
         */
        public void handleButtonState(int selectedPosition) {
            TraceLog.entryLog();
            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(selectedPosition);
            if (tempToggleViewHolder != null) {
                if (tempToggleViewHolder instanceof VehicleSettingsToggleListViewHolder) {
                    if (sSettingListItem.get(selectedPosition).getIsEnable()) {
                        VehicleSettingsToggleListViewHolder holder =
                            (VehicleSettingsToggleListViewHolder) tempToggleViewHolder;
                        if (holder.mToggleButton.isChecked()) {
                            holder.mToggleButton.setChecked(false);
                        } else {
                            holder.mToggleButton.setChecked(true);
                        }
                        mListener.onToggleListClick(null, selectedPosition,
                            holder.mToggleButton.isChecked(), false);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempToggleViewHolder instanceof VehicleSettingsToggleListTextViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }


    /**
     * @brief This is the view holder class for Settings detail list ofr toggle list.
     */
    public static class VehicleSettingsMultiTextToggleListViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertySubText;

        /**
         * TextView for storing the Property name.
         */
        private ToggleButton mToggleButton;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Main RelativeLayout for ToggleListItemLayout.
         */
        private RelativeLayout mToggleListItemLayout;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsMultiTextToggleListViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mTextViewSettingPropertySubText = view.findViewById(R.id.text_view_label2);
            mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mToggleListItemLayout = view.findViewById(R.id.relative_layout_toggle_list_item_layout);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mToggleListItemLayout);
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mToggleButton.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mToggleListItemLayout.setAddStatesFromChildren(true);
            mToggleListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.relative_layout_toggle_list_item_layout) {
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        sSelectedItemPosition = getAdapterPosition();
                        handleTuneKnobEnterPressed();
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                        mToggleButton.setChecked(!mToggleButton.isChecked());
                    }
                    mListener.onMultiTextToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked(),
                        true);
                } else {
                    mToggleButton.setChecked(!mToggleButton.isChecked());
                    View parent = (View) view.getParent().getParent();
                    parent.performClick();
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempToggleViewHolder instanceof VehicleSettingsMultiTextToggleListViewHolder) {
                VehicleSettingsMultiTextToggleListViewHolder holder =
                    (VehicleSettingsMultiTextToggleListViewHolder) tempToggleViewHolder;
                holder.selectRootView();
                Handler handler = new Handler();
                handler.postDelayed(holder::setCommonSelector, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("MultiTextToggleListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("MultiTextToggleListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MULTI_TOGGLE_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class VehicleSettingsListViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, View.OnTouchListener, IExternalKeyEvent {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for DetailListItemLayout.
         */
        private RelativeLayout mDetailListItemLayout;

        /**
         * Instance of Data class
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mDetailListItemLayout = view.findViewById(R.id.relative_layout_detail_list_item_layout);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mDetailListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                    && getAdapterPosition() < sSettingListItem.size()) {
                mListener.onShortcutListClick(view, getAdapterPosition(), true);
                SettingsListItem settingsItemData = sSettingListItem.get(getAdapterPosition());
                if (settingsItemData.getSettingId() == Kind.SET_UP_ALL_TIRES
                        || settingsItemData.getSettingId() == Kind.REPLACE_SINGLE_TIRE
                        || settingsItemData.getSettingId() == Kind.SET_TARGET_TIRE_PRESSURE
                        || settingsItemData.getSettingId() == Kind.DELETE_TIRE_SETTINGS) {
                    mListener.onListClick(view, getAdapterPosition(), true, false);
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mData.setmIsExternalKeyPress(true);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_TUNE_KNOB_ENTER);
            handleClickHighlight();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    " handleTuneKnobEnterPressed sSelectedItemPosition " + sSelectedItemPosition);
            if (sSelectedItemPosition != VehicleHmiConstants.VALUE_INVALID) {
                if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                    RecyclerView.ViewHolder tempListViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                    if (tempListViewHolder != null) {
                        if (tempListViewHolder instanceof VehicleSettingsListViewHolder) {
                            mListener.onListClick(null, sSelectedItemPosition, true, true);
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId
                                    .VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_INSTANCE_NOT_FOUND);
                        }
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_VIEW_HOLDER_POSITION_NULL);
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for category having subcategory selection Settings list.
     */
    public static class VehicleSettingsListViewHolderWithArrow extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {


        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * ImageView for arrow
         */
        private final ImageView mImageViewArrow;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for ArrowListItemLayout.
         */
        private RelativeLayout mArrowListItemLayout;
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSelectedItemName;
        /**
         * ConstarintLayout for row
         */
        private ConstraintLayout mRootRow;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * variable to store of speedConst.
         */
        private double mSpeedConst;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolderWithArrow(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mSpeedConst = Util.getSpeedConstant();
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_arrow);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mArrowListItemLayout = view.findViewById(R.id
                .relative_layout_arrow_list_item_layout);
            mTextViewSelectedItemName = view.findViewById(R.id.text_view_selected_item_name);
            mRootRow = view.findViewById(R.id.constraint_layout_row);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mRootRow);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mImageViewArrow.setOnClickListener(this);
            mTextViewSettingPropertyName.setOnClickListener(this);
            mRootRow.setOnClickListener(this);
            view.setOnClickListener(this);
            mArrowListItemLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mData.setmIsExternalKeyPress(false);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size() && !sIsInfoPopupOpen) {
                SettingsListItem settingsItemData = sSettingListItem.get(getAdapterPosition());
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW,
                        settingsItemData.toString());

                if (view.getId() == R.id.view_grayed_out_list_with_arrow || (settingsItemData.getRestrictionStatus()
                        == JudgmentState.RESTRICTED)) {
                    if (settingsItemData.getSettingId()
                            == Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                        if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                                .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                            mListener.onListClick(view, getAdapterPosition(), true, false);
                        } else {
                            mListener.playRejectionTone();
                        }
                    } else if (settingsItemData.getSettingId()
                        == Kind.TRAILER_SURROUND_CAMERA
                        || settingsItemData.getSettingId()
                        == Kind.DEVICE_MAMAGER) {
                        TraceLog.log(Log.INFO, "VehicleSettingsDetailAdpater:", "Driver distarction");
                        mListener.onListClick(view, getAdapterPosition(), true, false);
                    } else {
                        mListener.playRejectionTone();
                        if ((!settingsItemData.getIsEnable() || settingsItemData.getRestrictionStatus()
                                == JudgmentState.RESTRICTED)
                                && (settingsItemData.getSettingId()
                                == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                                || settingsItemData.getSettingId()
                                == VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING
                                || settingsItemData.getSettingId()
                                == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                                || settingsItemData.getSettingId()
                                == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                                || settingsItemData.getSettingId()
                                == VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY)) {
                            mListener.showDdcPopup(VsmServiceInterfaceConstants
                                            .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                                    VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        } else {
                            mListener.showDdcPopup(sSettingListItem.get(getAdapterPosition()).getSettingId(),
                                    VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        }
                    }
                } else {
                    mListener.onListClick(view, getAdapterPosition(), true, false);
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onClick event not triggered");
            }
            sIsInfoPopupOpen = false;
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER);
            mData.setmIsExternalKeyPress(true);
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {
            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderWithArrow) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    if (sSelectedItemPosition >= VehicleHmiConstants.ZERO_INDEX
                            && sSelectedItemPosition < sSettingListItem.size()) {
                        if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                            RecyclerView.ViewHolder tempArrowViewHolder = sRecyclerView
                                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
                            if (tempArrowViewHolder != null) {
                                if (tempArrowViewHolder instanceof VehicleSettingsListViewHolderWithArrow) {
                                    mListener.onListClick(null, sSelectedItemPosition, true, true);
                                } else {
                                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
                                }
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
                            }
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderWithArrow: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderWithArrow: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class VehicleSettingsListViewHolderWithArrowAndValue extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * ImageView for arrow
         */
        private final ImageView mImageViewArrow;

        /**
         * Main RelativeLayout for ArrowValueListItemLayout.
         */
        private RelativeLayout mArrowValueListItemLayout;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolderWithArrowAndValue(View view,
                                                              VehicleSettingsDetailAdapter.ItemClickListener listener,
                                                              boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mArrowValueListItemLayout = view.findViewById(R.id
                .relative_layout_arrow_value_list_item_layout);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(view.getContext(),
                UiResourceConstant.IC_CHEVRON_RIGHT));
            view.setClickable(clickable);
            setListener(view);
            setRootView(mArrowValueListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mArrowValueListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.view_grayed_out) {
                    mListener.playRejectionTone();
                } else {
                    mListener.onListValueClick(view, getAdapterPosition(), true);
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TUNE_KNOB_ENTER);
            handleClickHighlight();
            if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                mListener.onListValueClick(null, sSelectedItemPosition, false);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderWithArrowAndValue) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderWithArrowAndValue: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderWithArrowAndValue: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_VALUE_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class VehicleSettingsListViewHolderSelect extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * RadioButtons for selecting checked radio button.
         */
        private RadioButton mRadioButtonFirst;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for SelectListItemLayout.
         */
        private RelativeLayout mSelectListItemLayout;

        /**
         * TextView for storing the Property name.
         */
        private TextView mTextViewSelectedItemName;

        /**
         * Variable to keep the current context.
         */
        private ConstraintLayout mSelectView;

        /**
         * Variable to keep the current context.
         */
        private ConstraintLayout mSelectSubView;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolderSelect(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mTextViewSelectedItemName = view.findViewById(R.id.text_view_selected_item_name);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_select);
            mRadioButtonFirst = view.findViewById(R.id.toggle_button_setting_detail);
            mSelectListItemLayout = view.findViewById(R.id
                .relative_layout_select_list_item_layout);
            mSelectView = view.findViewById(R.id
                .constraint_layout_select_main);
            mSelectSubView = view.findViewById(R.id
                .constraint_layout_select_sub);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mSelectListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mRadioButtonFirst.setOnClickListener(this);
            mSelectListItemLayout.setOnClickListener(this);
            mSelectListItemLayout.setOnTouchListener(this);
            mSelectView.setOnClickListener(this);
            mTextViewSettingPropertyName.setOnClickListener(this);
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();

        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SELECT_CLICK_VIEW);

            mData.setmIsExternalKeyPress(false);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size() && !sIsInfoPopupOpen) {
                if (VsmServiceInterfaceManager.getInstance().getStatus(
                    Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3)
                    == JudgmentState.RESTRICTED) {
                    if (sSettingListItem.get(getAdapterPosition())
                        .getSettingType()
                        == Kind.DISPLAY_SET_THEME) {
                        mListener.playRejectionTone();
                        mListener.showDdcPopup(sSettingListItem.get(getAdapterPosition()).getSettingType(),
                                VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                    } else {
                        sSelectedItemPosition = getAdapterPosition();
                        handleTuneKnobEnterPressed();
                    }
                } else {
                    if (sSettingListItem.get(getAdapterPosition()).getSettingId()
                        == Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                        if (view.getId() != R.id.text_view_label) {
                            mListener.onSelectListClick(view, getAdapterPosition(), true);
                        } else {
                            TraceLog.log(Log.INFO, "vehiclesettingdetailadapter",
                                "trying to click invalid view");
                        }
                    } else {
                        mListener.onSelectListClick(view, getAdapterPosition(), true);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, "vehiclesettingdetailadapter",
                    "Clicked-Adapter position is not correct");
            }
            sIsInfoPopupOpen = false;
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SELECT_TUNE_KNOB_ENTER);
            mData.setmIsExternalKeyPress(true);
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderSelect) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    try {
                        if (sSelectedItemPosition != VsmServiceInterfaceConstants.INVALID_VALUE
                            && sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                            RecyclerView.ViewHolder tempSelectViewHolder = sRecyclerView
                                .findViewHolderForAdapterPosition(sSelectedItemPosition);
                            if (tempSelectViewHolder != null) {
                                if (tempSelectViewHolder instanceof VehicleSettingsListViewHolderSelect) {
                                    mListener.onSelectListClick(null, sSelectedItemPosition, true);
                                } else {
                                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT);
                                }
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL);
                            }
                        }
                    } catch (ArrayIndexOutOfBoundsException ex) {
                        TraceLog.exceptionLog("vehiclesettingdetailadapter ", ex);
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderSelect: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderSelect: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SELECT_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class VehicleSettingsListViewHolderSelectRadio extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * RadioButtons for selecting checked radio button.
         */
        private RadioButton mRadioButtonFirst;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for SelectListItemLayout.
         */
        private RelativeLayout mSelectListItemLayout;

        /**
         * Variable to keep the current context.
         */
        private ConstraintLayout mSelectView;

        /**
         * Variable to keep the current context.
         */
        private ConstraintLayout mSelectSubView;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolderSelectRadio(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_select);
            mRadioButtonFirst = view.findViewById(R.id.toggle_button_setting_detail);
            mSelectListItemLayout = view.findViewById(R.id
                .relative_layout_select_list_item_layout);
            mSelectView = view.findViewById(R.id
                .constraint_layout_select_main);
            mSelectSubView = view.findViewById(R.id
                .constraint_layout_select_sub);
            setListener(view);
            view.setClickable(clickable);
            setRootView(mSelectView);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mRadioButtonFirst.setOnClickListener(this);
            mSelectListItemLayout.setOnClickListener(this);
            mSelectView.setOnClickListener(this);
            mSelectSubView.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mSelectListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mData.setmIsExternalKeyPress(false);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.toggle_button_setting_detail
                    || view.getId() == R.id.view_grayed_out_list_with_select
                    || view.getId() == R.id.relative_layout_select_list_item_layout
                    || view.getId() == R.id.constraint_layout_select_sub
                    || view.getId() == R.id.constraint_layout_select_main) {
                    mListener.onSelectListClick(view, getAdapterPosition(), true);
                    TraceLog.log(Log.INFO, "TUNEKNOB", "onSelectListClick");
                } else if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                    handleButtonState(getAdapterPosition());
                    TraceLog.log(Log.INFO, "TUNEKNOB", "handleTuneKnobEnterPressed");
                } else {
                    mListener.onLayoutClick(view, getAdapterPosition());
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, "TUNEKNOB", "enter Pressed : " + sSelectedItemPosition);
            mData.setmIsExternalKeyPress(true);
            handleClickHighlight();
            handleButtonState(sSelectedItemPosition);
            TraceLog.exitLog();
        }

        /**
         * @param selectedPosition : selected item position
         * @brief Method to handle RadioButton state.
         */
        public void handleButtonState(int selectedPosition) {
            TraceLog.entryLog();
            RecyclerView.ViewHolder tempRadioViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(selectedPosition);
            if (tempRadioViewHolder != null) {
                if (tempRadioViewHolder instanceof VehicleSettingsListViewHolderSelectRadio) {
                    if (sSettingListItem.get(selectedPosition).getIsEnable()) {
                        VehicleSettingsListViewHolderSelectRadio holder =
                            (VehicleSettingsListViewHolderSelectRadio) tempRadioViewHolder;
                        Handler handler = new Handler();
                        handler.postDelayed(() -> {
                            if (holder.mRadioButtonFirst.isChecked()) {
                                holder.mRadioButtonFirst.setChecked(false);
                            } else {
                                holder.mRadioButtonFirst.setChecked(true);
                                mListener.onSelectListClick(null, selectedPosition, true);
                            }
                        }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {
            TraceLog.entryLog();
            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderSelect) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        RecyclerView.ViewHolder tempSelectViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                        if (tempSelectViewHolder != null) {
                            if (tempSelectViewHolder instanceof VehicleSettingsListViewHolderSelect) {
                                mListener.onSelectListClick(null, sSelectedItemPosition, true);
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SELECT_INSTANCE_NOT_PRESENT);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SELECT_ADAPTER_POSITION_NULL);
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderSelectRadio: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderSelectRadio: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class VehicleSettingsListOptionTextViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingOption;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for DetailListItemLayout.
         */
        private RelativeLayout mDetailListItemLayout;

        private ConstraintLayout mConstraintLayoutOptions;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListOptionTextViewHolder.
         */
        public VehicleSettingsListOptionTextViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mTextViewSettingOption = view.findViewById(R.id.text_view_option);
            mConstraintLayoutOptions = view.findViewById(R.id.constraint_layout_option);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mDetailListItemLayout = view.findViewById(R.id.relative_layout_detail_list_item_layout);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mDetailListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mDetailListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                mListener.onListClick(view, getAdapterPosition(), false);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onClick event not triggered");
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListOptionTextViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListOptionTextViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListOptionTextViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list for buttons list view.
     */
    public static class VehicleSettingsButtonsListViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Button for select all option.
         */
        private Button mSelectAllButton;

        /**
         * Button for deselect all option.
         */
        private Button mDeselectAllButton;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Main RelativeLayout for ButtonListItemLayout.
         */
        private RelativeLayout mButtonsListItemLayout;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsButtonsListViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mSelectAllButton = view.findViewById(R.id.button_select_all);
            mDeselectAllButton = view.findViewById(R.id.button_deselect_all);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mButtonsListItemLayout = view.findViewById(R.id.relative_layout_buttons_list_item_layout);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mButtonsListItemLayout);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            view.setOnClickListener(this);
            mSelectAllButton.setOnClickListener(this);
            mDeselectAllButton.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mButtonsListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            mSelectAllButton.setOnTouchListener(this);
            mDeselectAllButton.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BUTTONS_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.button_select_all) {
                    mSelectAllButton.setSelected(true);
                    mDeselectAllButton.setSelected(false);
                    mListener.onButtonClick(view, getAdapterPosition(), true,
                        false);
                } else if (view.getId() == R.id.button_deselect_all) {
                    mDeselectAllButton.setSelected(true);
                    mSelectAllButton.setSelected(false);
                    mListener.onButtonClick(view, getAdapterPosition(), false,
                        false);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "onClick: SettingListVH-Unknown ViewId");
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();

            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ButtonsListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ButtonsListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BUTTONS_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list for Arrows with icon list view.
     */
    public static class VehicleSettingsListViewHolderArrowWithIcons extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * ImageView for settings icon
         */
        private final ImageView mImageViewSettingsIcon;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * ImageView for arrow
         */
        private final ImageView mImageViewArrow;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for ArrowListItemLayout.
         */
        private RelativeLayout mArrowListItemLayout;

        /**
         * ConstarintLayout for row
         */
        private ConstraintLayout mRootRow;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListViewHolderArrowWithIcons.
         */
        public VehicleSettingsListViewHolderArrowWithIcons(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_arrow);
            mImageViewSettingsIcon = view.findViewById(R.id.image_view_settings_icon);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mArrowListItemLayout = view.findViewById(R.id
                .relative_layout_arrow_list_item_layout);
            mRootRow = view.findViewById(R.id.constraint_layout_row);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mRootRow);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mImageViewArrow.setOnClickListener(this);
            mRootRow.setOnClickListener(this);
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mArrowListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * /**
         *
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                mListener.onListClick(view, getAdapterPosition(), true);
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER);
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {
            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderArrowWithIcons) {
                VehicleSettingsListViewHolderArrowWithIcons holder =
                    (VehicleSettingsListViewHolderArrowWithIcons) tempViewHolder;
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        RecyclerView.ViewHolder tempArrowViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                        if (tempArrowViewHolder != null) {
                            if (tempArrowViewHolder instanceof VehicleSettingsListViewHolderArrowWithIcons) {
                                mListener.onListClick(null, sSelectedItemPosition, true);
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            } else if (tempViewHolder instanceof VehicleSettingsListViewHolderArrowWithSpace) {
                VehicleSettingsListViewHolderArrowWithSpace holder =
                    (VehicleSettingsListViewHolderArrowWithSpace) tempViewHolder;
                holder.selectRootView();
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    holder.setCommonSelector();
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        RecyclerView.ViewHolder tempArrowViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                        if (tempArrowViewHolder != null) {
                            if (tempArrowViewHolder instanceof VehicleSettingsListViewHolderArrowWithSpace) {
                                mListener.onListClick(null, sSelectedItemPosition, true);
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            } else {
                TraceLog.log(VehicleHmiConstants.TAG, "Unknown view");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderArrowWithIcons: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderArrowWithIcons: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_WITH_ICONS_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list for Arrows with Space list view.
     */
    public static class VehicleSettingsListViewHolderArrowWithSpace extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * ImageView for settings icon
         */
        private final ImageView mImageViewSettingsIcon;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * ImageView for arrow
         */
        private final ImageView mImageViewArrow;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Main RelativeLayout for ArrowListItemLayout.
         */
        private RelativeLayout mArrowListItemLayout;

        /**
         * ConstarintLayout for row
         */
        private ConstraintLayout mRootRow;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListViewHolderArrowWithSpace.
         */
        public VehicleSettingsListViewHolderArrowWithSpace(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_arrow);
            mImageViewSettingsIcon = view.findViewById(R.id.image_view_settings_icon);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mArrowListItemLayout = view.findViewById(R.id
                .relative_layout_arrow_list_item_layout);
            mRootRow = view.findViewById(R.id.constraint_layout_row);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mRootRow);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mImageViewArrow.setOnClickListener(this);
            mRootRow.setOnClickListener(this);
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mArrowListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * /**
         *
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                mListener.onListClick(view, getAdapterPosition(), true);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "onClick ARROWICON event not triggered : ");
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_TUNE_KNOB_ENTER);
            handleClickHighlight();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolderArrowWithIcons) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        RecyclerView.ViewHolder tempArrowViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                        if (tempArrowViewHolder != null) {
                            if (tempArrowViewHolder instanceof VehicleSettingsListViewHolderArrowWithIcons) {
                                mListener.onListClick(null, sSelectedItemPosition, true);
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            } else if (tempViewHolder instanceof VehicleSettingsListViewHolderArrowWithSpace) {
                VehicleSettingsListViewHolderArrowWithSpace holder =
                    (VehicleSettingsListViewHolderArrowWithSpace) tempViewHolder;
                holder.selectRootView();
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    holder.setCommonSelector();
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        RecyclerView.ViewHolder tempArrowViewHolder = sRecyclerView
                            .findViewHolderForAdapterPosition(sSelectedItemPosition);
                        if (tempArrowViewHolder != null) {
                            if (tempArrowViewHolder instanceof VehicleSettingsListViewHolderArrowWithSpace) {
                                mListener.onListClick(null, sSelectedItemPosition, true);
                            } else {
                                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_INSTANCE_NOT_FOUND);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ARAAOW_ADAPTER_POSITION_NULL);
                        }
                    }
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            } else {
                TraceLog.log(VehicleHmiConstants.TAG, "Unknown view");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ListViewHolderArrowWithIcons: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ListViewHolderArrowWithIcons: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LISTVIEW_ARROW_WITH_ICONS_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list for Toggle with Space with icon list view.
     */
    public static class VehicleSettingsToggleSpaceListViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener, IExternalKeyEvent, View.OnTouchListener {
        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private ToggleButton mToggleButton;

        /**
         * Listener for Item Click for VehicleSettingsDetailAdapter.
         */
        private VehicleSettingsDetailAdapter.ItemClickListener mListener;

        /**
         * Main RelativeLayout for ToggleListItemLayout.
         */
        private RelativeLayout mToggleListItemLayout;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Outer ConstraintLayout for touch area highlights.
         */

        private ConstraintLayout mSelectView;


        /**
         * Inner ConstraintLayout for touch area highlights
         */

        private ConstraintLayout mSelectSubView;

        /**
         * Instance of Data.
         */
        private Data mData = Data.getInstance();

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsToggleSpaceListViewHolder(View view, VehicleSettingsDetailAdapter
            .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out);
            mToggleListItemLayout = view.findViewById(R.id.relative_layout_toggle_list_item_layout);
            mSelectView = view.findViewById(R.id
                .constraint_layout_select_main);
            mSelectSubView = view.findViewById(R.id
                .constraint_layout_select_sub);
            view.setClickable(clickable);
            setListener(view);
            setRootView(mSelectView);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @param view : view
         * @brief Method for setting listener.
         */
        public void setListener(View view) {
            TraceLog.entryLog();
            mSelectView.setOnClickListener(this);
            mSelectSubView.setOnClickListener(this);
            view.setOnClickListener(this);
            mToggleButton.setOnClickListener(this);
            mToggleListItemLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            mToggleListItemLayout.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            mToggleButton.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_CLICK_VIEW);
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                && getAdapterPosition() < sSettingListItem.size()) {
                if (view.getId() == R.id.relative_layout_toggle_list_item_layout
                    || view.getId() == R.id.constraint_layout_select_sub
                    || view.getId() == R.id.constraint_layout_select_main) {
                    if (mData.getmDriverDistractionStatus() == JudgmentState.RESTRICTED) {
                        sSelectedItemPosition = getAdapterPosition();
                        handleTuneKnobEnterPressed();
                    } else {
                        mListener.onLayoutClick(view, getAdapterPosition());
                        if (mToggleButton.isChecked()) {
                            mListener.onToggleListClick(view, getAdapterPosition(), false,
                                true);
                        } else {
                            mListener.onToggleListClick(view, getAdapterPosition(), true,
                                true);
                        }
                    }
                } else {
                    mListener.onToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked(),
                        true);
                }
            }
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TUNE_KNOB_ENTER);
            handleClickHighlight();
            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempToggleViewHolder != null) {
                if (tempToggleViewHolder instanceof VehicleSettingsToggleListViewHolder) {
                    if (sSettingListItem.get(sSelectedItemPosition).getIsEnable()) {
                        VehicleSettingsToggleListViewHolder holder =
                            (VehicleSettingsToggleListViewHolder) tempToggleViewHolder;
                        if (holder.mToggleButton.isChecked()) {
                            holder.mToggleButton.setChecked(false);
                        } else {
                            holder.mToggleButton.setChecked(true);
                        }
                        mListener.onToggleListClick(null, sSelectedItemPosition,
                            holder.mToggleButton.isChecked(), false);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_NOT_FOUND);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_INSTANCE_POSITION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempToggleViewHolder = sRecyclerView
                .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempToggleViewHolder instanceof VehicleSettingsToggleListViewHolder) {
                Handler handler = new Handler();
                handler.postDelayed(() -> {
                    mListener.highlightSelectedList(sSelectedItemPosition, true);
                }, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
        }

        /**
         * @brief Method to handle Tune knob rotate left side.
         */
        @Override
        public void handleTuneKnobLeftScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("ToggleListViewHolder: handleTuneKnobRightScroll");
        }

        @Override
        public void handleBackKyPress() {

        }

        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOGGLE_TOUCH);
            mListener.onTouchView();
            TraceLog.exitLog();
            return false;
        }
    }


    /**
     * @param position               : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     * @brief Method to update the selected position by Tune knob scroll.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        if (VehicleSettingsDetailPresenter.getInitialItemPosition() == true) {
            sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
            VehicleSettingsDetailPresenter.setInitialItemPosition(false);
        } else {
            sSelectedItemPosition = position;
        }
        if (handleNotifySetChanged) {
            notifyDatachanges();
        } else {
            TraceLog.log(Log.WARN, "Tire_Fill_alert",
                "notify changed is not called : ");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VIEW_UPDATE_NOT_REQUIRED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        NotifyDataSetRunnable updateListThread = new NotifyDataSetRunnable();
        mDataHandler.post(updateListThread);
    }

    /**
     * @param settingListItem : Instance of SettingListItem
     * @param holder          : Instance of RecyclerView.ViewHolder
     * @brief Method to show info popup
     */
    private void showInfoPopup(SettingsListItem settingListItem, RecyclerView.ViewHolder holder, int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "showInfoPopup", "SettingsListItem ID = "
            + settingListItem.getSettingId() + "Selectedpostion" + position);

        sIsInfoPopupOpen = true;
        mVehicleSettingsInfoFragment =
            VehicleSettingsInfoFragment.newInstance(settingListItem);
        mVehicleSettingsInfoFragment.setListener(mListener, settingListItem.getSettingId(), position);
        mVehicleSettingsInfoFragment.show(((FragmentActivity) holder
            .itemView.getContext()).getSupportFragmentManager(), "INFO_POPUP");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide info popup
     */
    public void hideInfoPopup() {
        TraceLog.entryLog();
        if (mVehicleSettingsInfoFragment != null && mVehicleSettingsInfoFragment.isVisible()) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_HIDE_INFO_POPUP_YES);
            mVehicleSettingsInfoFragment.hidePopup();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ADAPTER_HIDE_INFO_POPUP_NO);
        }
        TraceLog.exitLog();
    }

    /**
     * @return return String value.
     * @brief This method is used to get the country name.
     */
    private String getCountryName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (sUtil.getCountryCode()
            == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA)
            ? VehicleHmiConstants.COUNTRY_USA : VehicleHmiConstants.COUNTRY_OTHERS;
    }
}
