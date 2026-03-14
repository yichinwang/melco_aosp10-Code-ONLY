/**
 * @file        DabAnnouncementSettingListAdapter.java
 * @brief       Adapter class used to populate and show setting list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioSettingsListItemCheckBoxClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;




/**
 * @brief Adapter implementation for DabAnnouncementSettings list screen.
 *        It extends RecyclerView Adapter class which is used for bind the data in list.
 */
public class DabAnnouncementSettingListAdapter
        extends RecyclerView.Adapter<DabAnnouncementSettingListAdapter.SettingListViewHolder> {
    /**
     * Static final string to store name of DabAnnouncementSettingListAdapter class.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Stores the item click listener object.
     */
    private IRadioSettingsListItemCheckBoxClickListener mItemListener;

    /**
     * String array to store items of setting list
     */
    private List<SettingsListItem> mSettingList;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = -1;

    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor class
     * @param settingList           : Pass the Setting list array into the constructor
     * @param checkBoxClickListener : Pass the checkbox click listener to constructor
     */
    public DabAnnouncementSettingListAdapter(List<SettingsListItem> settingList,
                                             IRadioSettingsListItemCheckBoxClickListener checkBoxClickListener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSettingList = ((List) ((ArrayList) settingList).clone());
        mItemListener = checkBoxClickListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new setting list item need to be created
     * @param parent   : Parent view group
     * @param viewType : view type of the new list
     * @return SettingListViewHolder : Returns a new SettingListViewHolder
     */
    @NonNull
    @Override
    public SettingListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_radio_dab_announcement_settings_list,
                parent, false);
        TraceLog.exitLog();
        return new SettingListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the setting list item
     * @param holder   : Instance of the SettingListViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(@NonNull SettingListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > MediaConstants.INVALID_POSITION && mSettingList != null && mSettingList.size() > position) {
            String settingListItemName = mSettingList.get(position).getListItemName();
            holder.mTextViewSettingListItemsName.setEllipsize(TextUtils.TruncateAt.END);
            holder.mTextViewSettingListItemsName.setSingleLine(true);
            holder.mTextViewSettingListItemsName.setText(settingListItemName);
            int listItemState = mSettingList.get(position).getListItemState();
            // Logic for enabling/disabling item Aux Vol Offset according to current Media Source
            holder.mCheckBoxItemState.setVisibility(View.VISIBLE);
            holder.mCheckBoxItemState.setChecked(listItemState == MediaConstants.SettingsListState.ENABLED);
            holder.mCheckBoxItemState.setClickable(false);
            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
            holder.itemView.setOnClickListener(view -> {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "getAdapterPosition : " + position);
                mItemListener.onClickSettingListItem(position,
                        !holder.mCheckBoxItemState.isChecked());
                TraceLog.exitLog();
            });
            if (holder.mCheckBoxItemState.isChecked()) {
                holder.mFrameLayoutButtonContainer.setSelected(true);
            } else {
                holder.mFrameLayoutButtonContainer.setSelected(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the total list item count
     * @return int : Returns the total list count
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int settingListSize = MediaConstants.CONST_ZERO;
        if (mSettingList != null) {
            settingListSize = mSettingList.size();
        }
        TraceLog.exitLog();
        return settingListSize;
    }

    /**
     * @breif Function is used to update the adapter when announcement disable happens
     * @param list : updated list
     */
    public void updateAdapterOnDisableDabAnnouncement(List<Integer> list) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_DAB_ANNOUNCEMENT_DISABLE_ADAPTER_SETTINGS, list.toString());
        TraceLog.log(Log.INFO, TAG, "updateAdapterOnDisableDabAnnouncement new list :"
                + list.toString() + " mSettingList" + mSettingList.size());
        List<Integer> announcementList = DabUtilities.getDabAnnouncementList();
        for (int i = RadioConstants.ZERO_VALUE; i < announcementList.size(); i++) {
            if (!list.contains(announcementList.get(i))) {
                mSettingList.get(i).setListItemState(MediaConstants.SettingsListState.DISABLED);
            }
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for paired setting list
     */
    public static class SettingListViewHolder extends CommonRecyclerViewHolder {

        /**
         * R1TextView to text of settings list item.
         */
        private final TextView mTextViewSettingListItemsName;

        /**
         * Check box to set radio settings item state
         */
        private CheckBox mCheckBoxItemState;

        /**
         * Framelayout reference.
         */
        private FrameLayout mFrameLayoutButtonContainer;

        /**
         * Variable to keep the current context.
         */
        private Context mContext;

        /**
         * @brief This is the view holder class constructor
         * @param view : variable to hold view
         */
        private SettingListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewSettingListItemsName = view.findViewById(R.id.text_view_item_name);
            mCheckBoxItemState = view.findViewById(R.id.check_box_settings_item_state);
            mFrameLayoutButtonContainer = view.findViewById(R.id.frame_layout_button_container);
            mCheckBoxItemState.setBackground(MediaUtils.getImageResource(view.getContext(),
                    hmi.common.resources.R.drawable.selector_r1checkbox));
            mContext = view.getContext();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void setCursorItemPosition(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the selected list item.
     * @return int : current cursor position.
     */
    public int getCursorItemPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSelectedItemPosition;
    }

    /**
     * @brief Method for updating the cursor visibility.
     * @param isVisible : is cursor visible.
     */
    public void setCursorVisibility(boolean isVisible) {
        TraceLog.entryLog();
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting the cursor visibility.
     * @return boolean : is cursor visible.
     */
    public boolean getCursorVisibility() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsCursorVisible;
    }
}
