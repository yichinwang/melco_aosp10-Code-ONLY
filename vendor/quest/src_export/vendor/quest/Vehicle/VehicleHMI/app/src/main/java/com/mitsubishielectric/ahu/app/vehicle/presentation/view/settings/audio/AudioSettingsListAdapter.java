/**
 * @file VehicleSettingsFragment.java
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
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
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 */
public class AudioSettingsListAdapter extends RecyclerView.Adapter<AudioSettingsListAdapter
        .AudioSettingsListViewHolder> {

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
    private AudioSettingsListAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Selected item position
     */
    private int mSelectedItemPostion;

    /**
     * @param settingListItems : Pass the Settings list array into the constructor.
     * @param listener         : Listener for Recycler View.
     * @brief Constructor class.
     */
    public AudioSettingsListAdapter(List<SettingsListItem> settingListItems,
                                    AudioSettingsListAdapter.ItemClickListener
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
    public AudioSettingsListViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                          int viewType) {
        TraceLog.entryLog();

        View view;

        view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                .vehicle_setting_list_item, parent, false);
        TraceLog.exitLog();
        return new AudioSettingsListAdapter.AudioSettingsListViewHolder(view, mListener,
                mClickable);
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.sRecyclerView = recyclerView;
    }

    /**
     * @brief - Method to update selected position
     */
    public void setSelectedItemposition(int position) {
        mSelectedItemPostion = position;
    }

    /**
     * @param holder   : Instance of the VehicleSettingsListRadioViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     * @brief Method to display the data in the Settings list item.
     */
    @Override
    public void onBindViewHolder(@NonNull AudioSettingsListViewHolder holder, int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onBindViewHolder");
        if (mSettingListItems.size() > position) {
            SettingsListItem settingListItemData = mSettingListItems.get(position);
            TraceLog.log("list size", String.valueOf(settingListItemData
                    .getSettingId()));

            String settingPropertyName = mUtil.propertyToString(holder.itemView
                    .getContext(), settingListItemData
                    .getSettingId());
            holder.mTextViewSettingPropertyName.setText(settingPropertyName);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "settingPropertyName" + settingPropertyName);
            if (settingListItemData.getRestrictionStatus() == JudgmentState.RESTRICTED
                    || (!settingListItemData.getIsEnable())) {
                holder.mViewGrayedOut.setVisibility(View.VISIBLE);
                handleArrowGrayedOutLayoutVisibility(holder, JudgmentState.RESTRICTED);
                holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants
                        .CONSTANT_BOOLEAN_FALSE);
                holder.mTextViewSettingPropertyName.setTextColor(Util.getColorFromResourceManager(
                        holder.mContext, VehicleHmiConstants.ColorConst.COLOR_DISABLED));
                holder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(holder.mContext,
                        UiResourceConstant.IC_ARROW_RIGHT_DISABLE));
                holder.mTextViewSettingPropertyName.setEnabled(false);
                if (position == mSelectedItemPostion) {
                    holder.mRootRow.setSelected(true);
                } else {
                    holder.mRootRow.setSelected(false);
                }
            } else {
                holder.mViewGrayedOut.setVisibility(View.GONE);
                handleArrowGrayedOutLayoutVisibility(holder,
                        JudgmentState.NOT_RESTRICTED);
                holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants
                        .CONSTANT_BOOLEAN_TRUE);
                holder.mTextViewSettingPropertyName.setTextColor(Util.getColorFromResourceManager(
                        holder.mContext, VehicleHmiConstants.ColorConst.COLOR_BASE));
                holder.mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(holder.mContext,
                        UiResourceConstant.IC_CHEVRON_RIGHT));
                holder.mTextViewSettingPropertyName.setEnabled(true);
                if (position == mSelectedItemPostion) {
                    holder.mRootRow.setSelected(true);
                } else {
                    holder.mRootRow.setSelected(false);
                }

            }

        }

        TraceLog.exitLog();
    }

    /**
     * @param grayedHolder : view holder.
     * @param visibility   : visibility.
     * @brief Method to handle arrow layout graying out.
     */
    private void handleArrowGrayedOutLayoutVisibility(RecyclerView.ViewHolder grayedHolder, int visibility) {
        if (visibility == JudgmentState.RESTRICTED) {
            ((AudioSettingsListViewHolder) grayedHolder).mViewGrayedOut
                    .setVisibility(View.VISIBLE);
        } else {
            ((AudioSettingsListViewHolder) grayedHolder).mViewGrayedOut
                    .setVisibility(View.GONE);
        }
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
        } else {
            mSettingListItems.clear();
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
    public class AudioSettingsListViewHolder extends CommonRecyclerViewHolder implements View
            .OnClickListener {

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
        private AudioSettingsListAdapter.ItemClickListener mListener;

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
        public AudioSettingsListViewHolder(View view, ItemClickListener listener,
                                           boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mContext = view.getContext();
            mListener = listener;
            mTextViewSettingPropertyName = view.findViewById(R.id.text_view_label);
            mImageViewArrow = view.findViewById(R.id.image_view_icon);
            mViewGrayedOut = view.findViewById(R.id.main_list_grayed_out_layout);
            mRootRow = view.findViewById(R.id.constraint_layout_row);
            mImageViewArrow.setImageDrawable(Util.getImageFromResourceManager(view.getContext(),
                    UiResourceConstant.IC_CHEVRON_RIGHT));
            view.setClickable(clickable);
            setRootView(mRootRow);
            setListener(view);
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
            TraceLog.exitLog();
        }

        /**
         * @param v : view.
         * @brief Method for handling click event.
         */
        @Override
        public void onClick(View v) {
            if (getAdapterPosition() >= VehicleHmiConstants.ZERO_INDEX
                    && getAdapterPosition() < mSettingListItems.size()) {
                mListener.onListClick(v, getAdapterPosition());

            }
        }

        /**
         * @brief Method to handle Tune knob click highlight.
         */
        public void handleClickHighlight() {

            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder instanceof AudioSettingsListViewHolder) {
                AudioSettingsListViewHolder holder =
                        (AudioSettingsListViewHolder) tempViewHolder;
                holder.selectRootView();
                Handler handler = new Handler();
                handler.postDelayed(holder::setCommonSelector, VehicleHmiConstants.BROWSE_ENTER_ACTION_DELAY);
            }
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
