/**
 * @file       EngModeDetailAdapter.java
 * @brief      EngModeDetailAdapter is the adapter class for the EngMode Detail List
 *             RecyclerView.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import android.content.pm.PackageManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.common.constants.UiResourceConstant;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This is the adapter class for the EngMode Detail List Recycler
 *        View.
 */
public class EngModeDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Instance of list to store EngModeListItem.
     */
    private List<EngModeListItem> mEngModeListItem = new ArrayList<>();

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of ItemClickListener Class.
     */
    private EngModeDetailAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;


    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);


    /**
     * @brief Constructor class
     * @param engModeListItem : Pass the EngMode Detail list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public EngModeDetailAdapter(List<EngModeListItem> engModeListItem,
                                ItemClickListener listener, boolean clickable) {
        if (engModeListItem != null) {
            mEngModeListItem.clear();
            mEngModeListItem.addAll(engModeListItem);
            this.mListener = listener;
            this.mClickable = clickable;
        } else {
            this.mClickable = false;
        }
    }

    /**
     * @brief Called when a new EngMode list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return EngModeDetailListViewHolder: Returns a new EngModeDetailListViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                      int viewType) {
        TraceLog.entryLog();
        View view;
        RecyclerView.ViewHolder viewHolder;
        switch (viewType) {
            case EngModeHmiConstants.ButtonType.ARROW:
                view = getChildView(parent, R.layout.engmode_detail_list_item_with_arrow);
                viewHolder = new EngModeListViewHolderWithArrow(view, mListener,
                        mClickable);
                break;
            case EngModeHmiConstants.ButtonType.TOGGLE:
                view = getChildView(parent, R.layout.engmode_detail_list_item_toggle);
                viewHolder = new EngModeToggleListViewHolder(view, mListener, mClickable);
                break;
            case EngModeHmiConstants.ButtonType.SELECTOR:
                view = getChildView(parent, R.layout.engmode_details_item);
                viewHolder = new EngModeSelectListViewHolder(view, mListener, mClickable);
                break;
            case EngModeHmiConstants.ButtonType.SELECT:
                view = getChildView(parent, R.layout.engmode_settings_detail_list_item_select);
                viewHolder = new EngModeListViewHolderSelect(view, mListener, mClickable);
                break;
            case EngModeHmiConstants.ButtonType.DISPLAY:
                view = getChildView(parent, R.layout.engmode_memory_partition);
                viewHolder = new EngModeDisplayListViewHolder(view);
                break;
            case EngModeHmiConstants.ButtonType.RADIO:
                view = getChildView(parent, R.layout.engmode_radio_group);
                viewHolder = new EngModeListRadioViewHolder(view, mListener);
                break;
            default:
                view = getChildView(parent, R.layout.engmode_details_item);
                viewHolder = new EngModeDetailListViewHolder(view);
                break;
        }
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Method to display the data in the EngMode Detail list item.
     * @param holder : Instance of the EngModeDetailListViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TraceLog.entryLog();
        switch (holder.getItemViewType()) {
            case EngModeHmiConstants.ButtonType.ARROW:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeItemData = mEngModeListItem.get(position);
                    if (engModeItemData != null) {
                        String settingPropertyName = holder.itemView.getResources()
                                .getString(mUtil.propertyToString(engModeItemData
                                        .getPropertyId()));
                        ((EngModeListViewHolderWithArrow) holder)
                                .mTextViewSettingPropertyName.setText(settingPropertyName);
                        ((EngModeListViewHolderWithArrow) holder)
                                .mTextViewSettingPropertyName.setText(settingPropertyName);
                    }
                }
                break;
            case EngModeHmiConstants.ButtonType.TOGGLE:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeItemData = mEngModeListItem.get(position);
                    if (engModeItemData != null) {
                        String settingPropertyName = holder.itemView.getResources()
                                .getString(mUtil.propertyToString(engModeItemData.getPropertyId()));
                        ((EngModeToggleListViewHolder) holder)
                                .mTextViewSettingPropertyName.setText(settingPropertyName);
                        ((EngModeToggleListViewHolder) holder).mToggleButton
                                .setChecked(engModeItemData.getPropertyValue()
                                        .equals(EngModeHmiConstants.TOGGLE_STATUS_ENABLE));
                    }
                }
                break;
            case EngModeHmiConstants.ButtonType.SELECTOR:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeItemData = mEngModeListItem.get(position);
                    if (engModeItemData != null) {
                        String settingPropertyName = holder.itemView.getResources()
                                .getString(mUtil.propertyToString(engModeItemData
                                        .getPropertyId()));
                        ((EngModeSelectListViewHolder) holder)
                                .mTextViewEngModePropertyName.setText(settingPropertyName);
                    }
                }
                break;
            case EngModeHmiConstants.ButtonType.RADIO:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeItemData = mEngModeListItem.get(position);
                    if (engModeItemData != null) {
                        if (engModeItemData.getPropertyId() == EngModeHmiConstants
                                .EngModeMainList.USB_CONTROLLER_OPTIONS) {
                            ((EngModeListRadioViewHolder) holder).mRadioButtonThird
                                    .setVisibility(View.GONE);
                        }
                        ((EngModeListRadioViewHolder) holder).mRadioGroup
                                .setVisibility(View.VISIBLE);
                        for (int i = EngModeHmiConstants.ZERO_INDEX; i < engModeItemData
                                .getPropertyOptionList().length; i++) {
                            ((EngModeListRadioViewHolder) holder).mRadioButtonArrayList
                                    .get(i).setVisibility(View.VISIBLE);
                            ((EngModeListRadioViewHolder) holder).mRadioButtonArrayList
                                    .get(i).setText(mUtil.checkBoxToString(holder.itemView
                                    .getContext(), engModeItemData
                                    .getPropertyOptionList()[i]));
                            if (engModeItemData.getPropertyId() == EngModeHmiConstants
                                    .EngModeMainList.USB_CONTROLLER_OPTIONS) {
                                if (i == engModeItemData.getPropertyStatus()) {
                                    ((EngModeListRadioViewHolder) holder).mRadioButtonArrayList
                                            .get(i).setChecked(true);
                                }
                            } else {
                                if (i == engModeItemData.getPropertyStatus() - 1) {
                                    ((EngModeListRadioViewHolder) holder).mRadioButtonArrayList
                                            .get(i).setChecked(true);
                                }
                            }
                        }
                        if (engModeItemData.getPropertyOptionList().length
                                == EngModeHmiConstants.MAX_RADIO_INDEX_CHECKED) {
                            ((EngModeListRadioViewHolder) holder).mRadioButtonArrayList
                                    .get(EngModeHmiConstants.MAX_RADIO_INDEX_CHECKED)
                                    .setVisibility(View.INVISIBLE);
                        }

                    }
                }
                break;
            case EngModeHmiConstants.ButtonType.DISPLAY:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeDetailsData = mEngModeListItem.get(position);
                    if (engModeDetailsData != null) {
                        String engModePropertyValue = engModeDetailsData.getPropertyValue();
                        ((EngModeDisplayListViewHolder) holder).mTextViewEngModePropertyName
                                .setText(engModePropertyValue);
                    }
                }
                break;
            case EngModeHmiConstants.ButtonType.SELECT:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeListItem = mEngModeListItem.get(position);
                    if (engModeListItem != null) {
                        if (engModeListItem.getPropertyId() == EngModeHmiConstants
                                .EngModeMainList.THEMES_OPTION_LIST) {
                            String settingPropertyName = engModeListItem.getPropertyName();
                            ((EngModeListViewHolderSelect) holder)
                                    .mTextViewSettingPropertyName.setText(settingPropertyName);
                            ((EngModeListViewHolderSelect) holder)
                                    .mRadioButtonFirst.setChecked(Integer.parseInt(engModeListItem
                                    .getPropertyValue()) == EngModeHmiConstants
                                    .ToggleSelection.CHECKED);
                        } else if (engModeListItem.getPropertyType() == EngModeHmiConstants
                                .EngModeMainList.FOTA_FIX_NWK_PATH) {
                            String settingPropertyName = holder.itemView.getResources()
                                    .getString(mUtil.propertyToString(engModeListItem.getPropertyId()));

                            ((EngModeListViewHolderSelect) holder)
                                    .mTextViewSettingPropertyName.setText(settingPropertyName);
                            ((EngModeListViewHolderSelect) holder).mRadioButtonFirst
                                    .setChecked(Integer.parseInt(engModeListItem
                                    .getPropertyValue()) == EngModeHmiConstants
                                    .ToggleSelection.CHECKED);

                        } else {
                            String settingPropertyName = mUtil.propertyToStringLanguage(holder
                                    .itemView.getContext(), engModeListItem.getPropertyId());
                            ((EngModeListViewHolderSelect) holder)
                                    .mTextViewSettingPropertyName.setText(settingPropertyName);
                            ((EngModeListViewHolderSelect) holder)
                                    .mRadioButtonFirst.setChecked(Integer.parseInt(engModeListItem
                                    .getPropertyValue()) == EngModeHmiConstants
                                    .ToggleSelection.CHECKED);
                        }
                    }
                }
                break;
            default:
                if (mEngModeListItem.size() > position) {
                    EngModeListItem engModeDetailsData = mEngModeListItem.get(position);
                    if (engModeDetailsData != null) {
                        getDataForLastList(engModeDetailsData, holder);
                    }
                }
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get bind data for last  engMode details list.
     * @param engModeDetailsData : list of last engMode detail data.
     * @param holder : RecyclerView holder.
     */
    private void getDataForLastList(EngModeListItem engModeDetailsData,
                                    RecyclerView.ViewHolder holder) {
        double textsize = ((double) holder.itemView.getResources().getDimension(R.dimen.list_item_text_size)
                / (double) holder.itemView.getResources().getDisplayMetrics().density);
        double textsizedownload = ((double) holder.itemView.getResources()
                .getDimension(R.dimen.list_item_text_size_download)
                / (double) holder.itemView.getResources().getDisplayMetrics().density);

        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.matchConstraintPercentWidth = 0.94f;
        lp.startToStart = R.id.guidelineleftforlinear;

        switch (engModeDetailsData.getPropertyId()) {
            case EngModeHmiConstants.EngModeMainList.APPINFO_APP_XX:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_PHONE_DEVICES_LIST:
            case EngModeHmiConstants
                    .EngModeMainList.BT_AUDIO_STREAMING_DEVICES_LIST:
            case EngModeHmiConstants
                    .EngModeMainList
                    .FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_EACH_CONNECTED_DEVICE:
            case EngModeHmiConstants
                    .EngModeMainList
                    .SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE:
                String engModePropertyValue = engModeDetailsData.getPropertyValue();
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyName
                        .setText(engModeDetailsData.getPropertyName());
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setText(engModePropertyValue);
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsize);
                break;
            case EngModeHmiConstants
                    .EngModeMainList
                    .USB_INFORMATION_DEVICE_STATUS:
            case EngModeHmiConstants
                    .EngModeMainList
                    .USB_INFORMATION_CE_DEVICE_ID:
                String engModeUsbDeviceStatus = holder.itemView.getResources()
                        .getString(mUtil.propertyToString(engModeDetailsData.getPropertyId()));
                engModePropertyValue = engModeDetailsData.getPropertyValue();
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyName
                        .setText(engModeUsbDeviceStatus);
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setText(engModePropertyValue);
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsize);
                break;
            case EngModeHmiConstants
                    .EngModeMainList
                    .DOWNLOAD_HISTORY_INCLUDING_ERROR_HISTORY:
                if (!engModeDetailsData.getPropertyValue().equals("")) {
                    ((EngModeDetailListViewHolder) holder).mLinearItem
                            .setLayoutParams(lp);
                    ((EngModeDetailListViewHolder) holder).mLinearItem
                            .setGravity(Gravity.CENTER_VERTICAL);
                    ((EngModeDetailListViewHolder) holder).mLinearItem
                            .setOrientation(LinearLayout.HORIZONTAL);
                    ((EngModeDetailListViewHolder) holder).mLinearItem
                            .setWeightSum(10f);
                    ((EngModeDetailListViewHolder) holder).mLinearItem
                            .setBackgroundResource(R.drawable.selector_item);
                }
                String engModePropertyValues = engModeDetailsData.getPropertyValue();
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyName
                        .setText(R.string.hwinfo_download_history);
                if (engModePropertyValues.equals("")) {
                    ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                            .setText(EngModeHmiConstants.ENGMODE_DEFAULT_VALUE);
                } else {
                    ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                            .setText(engModePropertyValues);
                }
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyName
                        .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsize);
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsizedownload);
                break;
            default:
                if (engModeDetailsData.getPropertyId()
                        == EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_FLASH_LOADER_VERSION
                        || engModeDetailsData.getPropertyId()
                        == EngModeHmiConstants.EngModeMainList.MAP_DATA_BASE_VERSION) {
                    double textsizeflash = ((double) holder.itemView.getResources()
                            .getDimension(R.dimen.list_item_text_size_flash) / (double) holder.itemView
                            .getResources().getDisplayMetrics().density);
                    ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                            .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsizeflash);
                } else {
                    ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                            .setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) textsize);
                }
                String engModePropertyName = holder.itemView.getResources().getString(mUtil
                        .propertyToString(engModeDetailsData.getPropertyId()));
                String propertyValue = engModeDetailsData.getPropertyValue() + " " + mUtil
                        .getPropertyUnitName(holder.itemView.getContext(),
                                engModeDetailsData.getPropertyUnitId());
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyName
                        .setText(engModePropertyName);
                ((EngModeDetailListViewHolder) holder).mTextViewEngModePropertyValue
                        .setText(propertyValue);
                break;
        }
    }

    /**
     * @brief Method to get child layout of the recycler view.
     * @param parent : Parent view group.
     * @param layoutId : Child layout Id.
     * @return view : Child view of the recycler view.
     */
    private View getChildView(ViewGroup parent, int layoutId) {
        TraceLog.entryLog();
        View view = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent,
                    false);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @breif Method to set engMode details list.
     * @param engModeDetailList : list of engMode detail data.
     */
    public void setEngModeDetailList(List<EngModeListItem> engModeDetailList) {
        mEngModeListItem.clear();
        this.mEngModeListItem.addAll(engModeDetailList);
    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemViewType(int position) {
        return mUtil.getButtonType(mEngModeListItem.get(position).getPropertyId());
    }


    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mEngModeListItem.size();
    }

    /**
     * @brief This is the view holder class for engMode list.
     */
    public class EngModeDetailListViewHolder extends RecyclerView.ViewHolder {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewEngModePropertyName;

        /**
         * TextView for storing the Property Value.
         */
        private final TextView mTextViewEngModePropertyValue;

        /**
         * LinearLayout for storing the Property Name and Value.
         */
        private LinearLayout mLinearItem;

        /**
         * ConstraintLayout for storing the Property name.
         */
        private ConstraintLayout mConstraintLayoutPropertyName;

        /**
         * ConstraintLayout for storing the Property Value.
         */
        private ConstraintLayout mConstraintLayoutPropertyValue;



        /**
         * @brief Constructor for EngModeDetailListViewHolder.
         * @param view : Represents the view.
         */
        public EngModeDetailListViewHolder(View view) {

            super(view);
            TraceLog.entryLog();

            mTextViewEngModePropertyName = view.findViewById(R.id.text_view_property_name);
            mTextViewEngModePropertyValue = view.findViewById(R.id.text_view_property_value);
            mConstraintLayoutPropertyName = view.findViewById(R.id.constraint_layout_property_name);
            mConstraintLayoutPropertyValue = view.findViewById(R.id.constraint_layout_property_value);
            mLinearItem = view.findViewById(R.id.linear_item);
            TraceLog.exitLog();

        }

    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public static class EngModeListViewHolderSelect extends RecyclerView
            .ViewHolder implements View.OnClickListener {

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
         * Listener for Item Click for EngModeDetailAdapter.
         */
        private EngModeDetailAdapter.ItemClickListener mListener;


        /**@brief Constructor for EngModeListViewHolderSelect.
         * @param view : Represents the view.
         * @param listener : listener for Item click.
         * @param clickable : status of click event.
         */
        EngModeListViewHolderSelect(View view, EngModeDetailAdapter
                .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mRadioButtonFirst = view.findViewById(R.id.toggle_button_setting_detail);
            try {
                mRadioButtonFirst.setButtonDrawable(ResourceHandler.getDrawableImage(
                        view.getContext(),
                        UiResourceConstant.TOGGLE_BUTTON_STATES));
            } catch (PackageManager.NameNotFoundException e) {
                mLoggerInstance.warn(EngModeLogIds.ENGMODE_HMI_NULL,
                        UiResourceConstant.NO_DRAWABLE_FOUND + e);
            }
            mRadioButtonFirst.setOnClickListener(EngModeListViewHolderSelect.this);
            TraceLog.exitLog();

        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            if (view.getId() == R.id.toggle_button_setting_detail) {
                mListener.onSelectListClick(view, getAdapterPosition());
            }
        }
    }

    /**
     * @brief This is the view holder class for engMode list.
     */
    public class EngModeDisplayListViewHolder extends RecyclerView.ViewHolder {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewEngModePropertyName;

        /**
         * @brief Constructor for EngModeDetailListViewHolder.
         * @param view : Represents the view.
         */
        EngModeDisplayListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewEngModePropertyName = view.findViewById(R.id.text_view_property_name);
            TraceLog.exitLog();

        }

    }

    /**
     * @brief This is the view holder class for EngMode detail list Radio button.
     */
    public static class EngModeListRadioViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * Listener for Item Click for EngModeDetailAdapter.
         */
        private EngModeDetailAdapter.ItemClickListener mListener;

        /**
         * RadioGroup for grouping Radio buttons.
         */
        private RadioGroup mRadioGroup;

        /**
         * RadioButtons for selecting first radio button.
         */
        private RadioButton mRadioButtonFirst;

        /**
         * RadioButtons for selecting first radio button.
         */
        private RadioButton mRadioButtonThird;

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);


        /**
         * RadioButtons for selecting second radio button.
         */
        private RadioButton mRadioButtonSecond;

        /**
         * List OF Radio Buttons
         */
        private ArrayList<RadioButton> mRadioButtonArrayList = new ArrayList<>();


        /**@brief Constructor for EngModeListRadioViewHolder.
         * @param view : Represents the view.
         * @param listener : listener for on Item Click.
         */
        EngModeListRadioViewHolder(View view, EngModeDetailAdapter
                .ItemClickListener listener) {
            super(view);
            TraceLog.entryLog();

            mListener = listener;

            mRadioGroup = view.findViewById(R.id.radio_group_display_setting);
            mRadioButtonFirst = view.findViewById(R.id.radio_button_label1);
            mRadioButtonSecond = view.findViewById(R.id.radio_button_label2);
            mRadioButtonThird = view.findViewById(R.id.radio_button_label3);
            mRadioButtonArrayList.add(mRadioButtonFirst);
            mRadioButtonArrayList.add(mRadioButtonSecond);
            mRadioButtonArrayList.add(mRadioButtonThird);
            try {
                mRadioButtonFirst.setButtonDrawable(ResourceHandler
                        .getDrawableImage(view.getContext(),
                                EngModeHmiConstants.TOGGLE_BUTTON_STATES));
                mRadioButtonSecond.setButtonDrawable(ResourceHandler
                        .getDrawableImage(view.getContext(),
                                EngModeHmiConstants.TOGGLE_BUTTON_STATES));
                mRadioButtonThird.setButtonDrawable(ResourceHandler
                        .getDrawableImage(view.getContext(),
                                EngModeHmiConstants.TOGGLE_BUTTON_STATES));
            } catch (PackageManager.NameNotFoundException nameNotFoundException) {
                mLoggerInstance.info(EngModeLogIds.ENG_MODE_ADAPTER_NAME_NOT_FOUND_EXCEPTION,
                        "NameNotFoundException" + nameNotFoundException);

            }
            //Adding radio button clicklistener
            mRadioButtonFirst.setOnClickListener(EngModeListRadioViewHolder.this);
            mRadioButtonSecond.setOnClickListener(EngModeListRadioViewHolder.this);
            mRadioButtonThird.setOnClickListener(EngModeListRadioViewHolder.this);
            mRadioGroup.setOnClickListener(EngModeListRadioViewHolder.this);
            TraceLog.exitLog();
        }

        /**
         * @param view : view clicked
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            mListener.onRadioListClick(view, getAdapterPosition(), mRadioButtonArrayList);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This is the view holder class for Settings detail list ofr toggle list.
     */
    public static class EngModeToggleListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * TextView for storing the Property name.
         */
        private ToggleButton mToggleButton;

        /**
         * Listener for Item Click for EngModeDetailAdapter.
         */
        private EngModeDetailAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for EngModeToggleListViewHolder.
         * @param view : Represents the view.
         * @param listener : listener for Item click.
         * @param clickable : status of click event.
         */
        EngModeToggleListViewHolder(View view, EngModeDetailAdapter
                .ItemClickListener listener, boolean clickable) {
            super(view);
            TraceLog.entryLog();

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mToggleButton = view.findViewById(R.id.toggle_button_setting_detail);
            mToggleButton.setClickable(clickable);
            mToggleButton.setOnClickListener(EngModeToggleListViewHolder.this);

            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param view : view clicked
         */
        @Override
        public void onClick(View view) {
            mListener.onToggleListClick(view, getAdapterPosition(), mToggleButton.isChecked());
        }
    }


    /**
     * @brief This is the view holder class for category having subcategory selection Settings list.
     */
    public static class EngModeListViewHolderWithArrow extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * Listener for Item Click for EngModeDetailAdapter.
         */
        private EngModeDetailAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for EngModeListViewHolderWithArrow.
         * @param view : Represents the view.
         * @param listener : listener for Item click.
         * @param clickable : status of click event.
         */
        EngModeListViewHolderWithArrow(View view, EngModeDetailAdapter
                .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();

            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            view.setOnClickListener(EngModeListViewHolderWithArrow.this);
            view.setClickable(clickable);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param view : view clicked
         */
        @Override
        public void onClick(View view) {
            mListener.onListClick(view, getAdapterPosition());
        }

    }


    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @brief Interface for item onClick recyclerView;
         * @param position : index of EngModeListItem
         */
        void onListClick(View view, int position);

        /**
         * @brief Interface for radio List onClick recyclerView;
         * @param view : view Id
         * @param position : position of the list item
         * @param radioButtonArrayList : List of Radio Button
         */
        void onRadioListClick(View view, int position, ArrayList<RadioButton> radioButtonArrayList);

        /**
         * @brief Interface for Toggle list onClick recyclerView;
         * @param view : view Id
         * @param position : position of the list item
         * @param ischecked : item checked or not
         */
        void onToggleListClick(View view, int position, boolean ischecked);

        /**
         * @brief Interface for Select list onClick recyclerView;
         * @param view : view Id
         * @param adapterPosition : position of the list item
         */
        void onSelectListClick(View view, int adapterPosition);
    }

    private class EngModeSelectListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewEngModePropertyName;

        /**
         * Listener for Item Click.
         */
        private EngModeDetailAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for EngModeListViewHolderWithArrow.
         * @param view : Represents the view.
         */
        EngModeSelectListViewHolder(View view, EngModeDetailAdapter
                .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mListener = listener;
            mTextViewEngModePropertyName = view.findViewById(R.id.text_view_property_name);
            view.setOnClickListener(EngModeSelectListViewHolder.this);
            view.setClickable(clickable);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param view : view clicked
         */
        @Override
        public void onClick(View view) {
            mListener.onListClick(view, getAdapterPosition());
        }
    }

    /**
     * @brief Method to update the selected position by Tune knob scroll.
     * @param position : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        if (handleNotifySetChanged) {
            notifyDataSetChanged();
        } else {
            mLoggerInstance.info(EngModeLogIds
                    .ENG_MODE_N0_NEED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }
}
