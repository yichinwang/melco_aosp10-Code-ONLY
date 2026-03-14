/**
 * @file      RadioSettingListAdapter.java
 * @brief     Adapter class used to populate and show setting list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsListItemClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioSettingsListItemCheckBoxClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Adapter implementation for RadioSettings list screen.
 *        It extends RecyclerView Adapter class which is used for bind the data in list.
 */
public class RadioSettingListAdapter
        extends RecyclerView.Adapter<RadioSettingListAdapter.SettingListViewHolder> {
    /**
     * Static final string to store name of RadioSettingListAdapter class.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Stores the item click listener object.
     */
    private ISettingsListItemClickListener mSettingsItemListener;

    /**
     * Stores the radio settings checkbox click listener
     */
    private IRadioSettingsListItemCheckBoxClickListener mRadioSettingsListItemCheckBoxClickListener;

    /**
     * String array to store items of setting list
     */
    private List<SettingsListItem> mSettingList;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = -1;

    /**
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store enabled text color.
     */
    private int mEnabledTextColor;

    /**
     * Variable to store enabled text color.
     */
    private int mTextColorGrey;

    /**
     * Variable to enabled next icon drawable.
     */
    private Drawable mDrawableEnabled;

    /**
     * Variable to disabled next icon drawable.
     */
    private Drawable mDrawableDisabled;

    /**
     * Variable to store enabled background color.
     */
    private Drawable mEnabledBackgroundDrawable;

    /**
     * Variable to store disabled background color.
     */
    private Drawable mDisabledBackgroundColor;

    /**
     * Variable  store current state of the object
     */
    private Context mContext;

    /**
     * @brief Constructor class
     * @param settingList : Pass the Setting list array into the constructor
     * @param listener : Pass the list item click listener to constructor
     */
    public RadioSettingListAdapter(Context context, List<SettingsListItem> settingList,
                                   ISettingsListItemClickListener listener,
                                   IRadioSettingsListItemCheckBoxClickListener checkBoxClickListener) {
        TraceLog.entryLog();
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSettingList = ((List) ((ArrayList) settingList).clone());
        mSettingsItemListener = listener;
        mRadioSettingsListItemCheckBoxClickListener = checkBoxClickListener;
        mDrawableEnabled = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_arrow_right_64);
        mDrawableDisabled = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
        mEnabledTextColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mTextColorGrey = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_fg_text_color_2);
        mEnabledBackgroundDrawable = MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.list_item_bg);
        mDisabledBackgroundColor = MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.list_item_bg_disabled);


        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new setting list item need to be created
     * @param parent : Parent view group
     * @param viewType : view type of the new list
     * @return SettingListViewHolder : Returns a new SettingListViewHolder
     */
    @NonNull
    @Override
    public SettingListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_radio_settings_list,
                parent, false);
        TraceLog.exitLog();
        return new SettingListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the setting list item
     * @param holder : Instance of the SettingListViewHolder for the corresponding list item
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SettingListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > MediaConstants.INVALID_POSITION && mSettingList != null && mSettingList.size() > position) {
            String settingListItemName = mSettingList.get(position).getListItemName();
            holder.mTextViewSettingListItemsName.setEllipsize(TextUtils.TruncateAt.END);
            holder.mTextViewSettingListItemsName.setSingleLine(true);
            holder.mTextViewSettingListItemsName.setText(settingListItemName);
            // Logic for enabling/disabling item Aux Vol Offset according to current Media Source
            if (ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
                holder.mCheckBoxItemState.setVisibility(position
                        != MediaConstants.CONST_TWO ? View.VISIBLE : View.GONE);
                holder.mImageViewNextLevelArrow.setVisibility(position
                        == MediaConstants.CONST_TWO ? View.VISIBLE : View.GONE);
            } else {
                holder.mCheckBoxItemState.setVisibility(View.VISIBLE);
                holder.mImageViewNextLevelArrow.setVisibility(View.GONE);
            }
            int listItemState = mSettingList.get(position).getListItemState();
            TraceLog.log(Log.INFO, TAG, "getAdapterPosition : " + position);
            if (position == MediaConstants.CONST_TWO
                    && ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
                holder.mTextViewSettingListItemsName.setTextColor(listItemState
                        == MediaConstants.SettingsListState.ENABLED ? mEnabledTextColor : mTextColorGrey);
                holder.mImageViewNextLevelArrow.setImageDrawable(listItemState
                        == MediaConstants.SettingsListState.ENABLED ? mDrawableEnabled : mDrawableDisabled);
                holder.mBrowseListItem.setBackground(listItemState
                        == MediaConstants.SettingsListState
                        .ENABLED ? mEnabledBackgroundDrawable : mDisabledBackgroundColor);

            } else {
                holder.mTextViewSettingListItemsName.setTextColor(mEnabledTextColor);
                holder.mImageViewNextLevelArrow.setBackground(mDrawableEnabled);
                holder.mBrowseListItem.setBackground(mEnabledBackgroundDrawable);
            }
            holder.mCheckBoxItemState.setChecked(listItemState == MediaConstants.SettingsListState.ENABLED);
            if (position == MediaConstants.CONST_TWO && listItemState == MediaConstants.SettingsListState.DISABLED
                    && ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
                holder.itemView.setSoundEffectsEnabled(false);
            } else {
                holder.itemView.setSoundEffectsEnabled(true);
            }
            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);

            holder.itemView.setOnClickListener(view -> {
                TraceLog.entryLog();
                if (position == MediaConstants.CONST_TWO
                        && ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .getDabPresence()) {
                    mSettingsItemListener.onClickSettingList(position);
                } else {
                    mRadioSettingsListItemCheckBoxClickListener
                            .onClickSettingListItem(position,
                                    !holder.mCheckBoxItemState.isChecked());
                }
                TraceLog.exitLog();
            });
            if (holder.mCheckBoxItemState.isChecked()) {
                holder.mFrameLayoutButtonContainer.setSelected(true);
            } else {
                holder.mFrameLayoutButtonContainer.setSelected(false);
            }

        }
        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition);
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
     */
    public void updateAdapterOnDisableAnnouncement() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_ADAPTER_SETTINGS);
        if (!mSettingList.isEmpty()) {
            mSettingList.get(MediaConstants.INDEX_ZERO).setListItemState(MediaConstants.SettingsListState.DISABLED);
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
         * Relative Layout of settings list item.
         */
        private RelativeLayout mBrowseListItem;
        /**
         *Check box to set radio settings item state
         */
        private CheckBox mCheckBoxItemState;

        /**
         * Image button to go to DAB announcement settings
         */
        private ImageView mImageViewNextLevelArrow;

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
            mBrowseListItem = view.findViewById(R.id.layout_browse_item);
            mTextViewSettingListItemsName = view.findViewById(R.id.text_view_item_name);
            mCheckBoxItemState = view.findViewById(R.id.check_box_settings_item_state);
            mImageViewNextLevelArrow = view.findViewById(R.id.image_button_next_level_icon);
            mFrameLayoutButtonContainer = view.findViewById(R.id.frame_layout_button_container);
            mCheckBoxItemState.setBackground(MediaUtils.getImageResource(view.getContext(),
                    hmi.common.resources.R.drawable.selector_r1checkbox));
            mContext = view.getContext();
            mImageViewNextLevelArrow.setClickable(false);
            TraceLog.exitLog();

        }
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void setCursorItemPosition(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @return int : current cursor position.
     */
    public int getCursorItemPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSelectedItemPosition;
    }

    /**
     * @brief  Method for updating the cursor visibility.
     * @param  isVisible : is cursor visible.
     */
    public void setCursorVisibility(boolean isVisible) {
        TraceLog.entryLog();
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for getting the cursor visibility.
     * @return boolean : is cursor visible.
     */
    public boolean getCursorVisibility() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsCursorVisible;
    }
}
