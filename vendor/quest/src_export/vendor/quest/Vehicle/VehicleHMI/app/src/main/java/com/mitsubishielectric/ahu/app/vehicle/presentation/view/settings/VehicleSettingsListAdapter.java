/**
 * @file VehicleSettingsFragment.java
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.Context;
import android.os.Handler;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;

import java.util.ArrayList;
import java.util.List;
/**
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 */

public class VehicleSettingsListAdapter extends RecyclerView.Adapter<VehicleSettingsListAdapter
        .VehicleSettingsListViewHolder> {

    /**
     * Instance of Current selected position by Tune Knob.
     */
    private static int sSelectedItemPosition;
    /**
     * Instance of RecyclearView.
     */
    private static RecyclerView sRecyclerView;

    /**
     * Instance of list to store SettingListItem.
     */
    private List<SettingsListItem> mSettingListItems = new ArrayList<>();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ItemClickListener Class.
     */
    private VehicleSettingsListAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * @param settingListItems : Pass the Settings list array into the constructor.
     * @param listener         : Listener for Recycler View.
     * @brief Constructor class.
     */
    public VehicleSettingsListAdapter(List<SettingsListItem> settingListItems,
                                      VehicleSettingsListAdapter.ItemClickListener
                                              listener, boolean clickable) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        if (settingListItems != null) {
            this.mSettingListItems = new ArrayList<>(settingListItems);
        }
        this.mListener = listener;
        this.mClickable = clickable;
    }

    /**
     * @param parent   : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleSettingsListRadioViewHolder: Returns a new VehicleSettingsListRadioViewHolder.
     * @brief Called when a new Settings list item need to be created.
     */
    @NonNull
    @Override
    public VehicleSettingsListViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                            int viewType) {
        TraceLog.entryLog();

        View view;

        view = LayoutInflater.from(parent.getContext().getApplicationContext()).inflate(R.layout
                .vehicle_setting_list_item, parent, false);
        VehicleSettingsListFragment.assignArrowWithValueViewHolderReference(new
                VehicleSettingsListAdapter.VehicleSettingsListViewHolder(view, mListener,
                mClickable));
        TraceLog.exitLog();
        return new VehicleSettingsListAdapter.VehicleSettingsListViewHolder(view, mListener,
                mClickable);
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.sRecyclerView = recyclerView;
    }

    /**
     * @param holder   : Instance of the VehicleSettingsListRadioViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     * @brief Method to display the data in the Settings list item.
     */
    @Override
    public void onBindViewHolder(@NonNull VehicleSettingsListViewHolder holder, int position) {
        TraceLog.entryLog();

        if (mSettingListItems.size() > position) {
            SettingsListItem settingListItemData = mSettingListItems.get(position);
            TraceLog.log("list size", String.valueOf(settingListItemData
                    .getSettingId()));

            String settingPropertyName = mUtil.propertyToString(holder.itemView
                    .getContext().getApplicationContext(), settingListItemData
                    .getSettingId());
            if (VsmServiceInterfaceConstants.Kind
                    .LANGUAGE == settingListItemData.getSettingId()) {
                settingPropertyName = settingPropertyName + UiResourceConstant.EMPTY_SPACE
                        + UiResourceConstant.OPEN_BRACE
                        + mUtil.getLanguageNameFromLanguageMap(holder.itemView.getContext().getApplicationContext(),
                        settingListItemData.getSettingValue())
                        + UiResourceConstant.CLOSING_BRACE;
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LANGUAGE_ID_NOT_PRESENT);
            }
            holder.mTextViewSettingPropertyName.setText(settingPropertyName);

            if (settingListItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                    || (!settingListItemData.getIsEnable())) {
                holder.mViewGrayedOut.setVisibility(View.VISIBLE);
                holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants
                        .CONSTANT_BOOLEAN_FALSE);
                holder.mTextViewSettingPropertyName.setTextColor(Util.getColorFromResourceManager(
                        holder.mContext, VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                holder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(holder.mContext,
                        UiResourceConstant.IC_ARROW_RIGHT_DISABLE));
            } else {
                holder.mViewGrayedOut.setVisibility(View.GONE);
                holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants
                        .CONSTANT_BOOLEAN_TRUE);
                holder.mTextViewSettingPropertyName.setTextColor(Util.getColorFromResourceManager(
                        holder.mContext, VehicleHmiConstants.ColorConst.COLOR_BASE));
                holder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(holder.mContext,
                        UiResourceConstant.IC_CHEVRON_RIGHT
                ));
            }
            holder.updateTuneKnob(position, sSelectedItemPosition);

        }

        TraceLog.exitLog();
    }

    /**
     * @return int : Returns the total list count.
     * @brief Method which returns the total list item count.
     */
    @Override
    public int getItemCount() {
        return mSettingListItems.size();
    }

    /**
     * @param settingsDetailList : list of settings data.
     * @breif Method to set settings list.
     */
    public void setSettingsList(List<SettingsListItem> settingsDetailList) {
        if (settingsDetailList != null) {
            mSettingListItems = new ArrayList<>(settingsDetailList);
        }
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @param view     : Represents the view.
         * @param position : List clicked position.
         * @brief Interface for onClick recyclerView.
         */
        void onListClick(View view, int position);

        /**
         * @brief Interface for Touch view.
         */
        void onTouchView();
    }

    /**
     * @brief This is the view holder class for Settings list.
     */
    public class VehicleSettingsListViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener,
            IExternalKeyEvent, View.OnTouchListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewSettingPropertyName;

        /**
         * ImageView for arrow
         */
        private final ImageView mImageViewArrow;

        /**
         * Listener for Item Click.
         */
        private VehicleSettingsListAdapter.ItemClickListener mListener;

        /**
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Variable to keep the current context.
         */
        private Context mContext;

        /**
         * Variable to keep the ConstraintLayout row.
         */
        private ConstraintLayout mRootRow;

        /**
         * @param view : Represents the view.
         * @brief Constructor for VehicleSettingsListRadioViewHolder.
         */
        public VehicleSettingsListViewHolder(View view, ItemClickListener listener,
                                             boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mContext = view.getContext().getApplicationContext();
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mViewGrayedOut = view.findViewById(R.id.main_list_grayed_out_layout);
            mRootRow = view.findViewById(R.id.constraint_layout_row);
            mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(view.getContext().getApplicationContext(),
                    UiResourceConstant.IC_CHEVRON_RIGHT));
            view.setClickable(clickable);
            setListener(view);
            setRootView(mRootRow);
            setCommonSelector();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set Listener.
         * @param view : Represents the view.
         */
        private void setListener(View view) {
            TraceLog.entryLog();
            mImageViewArrow.setOnClickListener(this);
            mRootRow.setOnClickListener(this);
            view.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            view.setOnTouchListener(this);
            mViewGrayedOut.setOnTouchListener(this);
            mImageViewArrow.setOnTouchListener(this);
            TraceLog.exitLog();
        }

        /**
         * @param v : view.
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View v) {
            mListener.onListClick(v, getAdapterPosition());
        }

        /**
         * @brief Method to handle Tune knob enter button pressed.
         */
        @Override
        public void handleTuneKnobEnterPressed() {
            TraceLog.entryLog();
            handleClickHighlight();
            mListener.onListClick(null, sSelectedItemPosition);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof VehicleSettingsListViewHolder) {
                VehicleSettingsListViewHolder holder =
                        (VehicleSettingsListViewHolder) tempViewHolder;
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
            TraceLog.log("handleTuneKnobLeftScroll");
        }

        /**
         * @brief Method to handle Tune knob rotate right side.
         */
        @Override
        public void handleTuneKnobRightScroll() {
            TraceLog.log("handleTuneKnobRightScroll");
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
     * @param position               : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     * @brief Method to update the selected position by Tune knob scroll.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        sSelectedItemPosition = position;
        if (handleNotifySetChanged) {
            notifyDataSetChanged();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLE_NOTIFY_SET_CHANGED);
        }
        TraceLog.exitLog();
    }
}
