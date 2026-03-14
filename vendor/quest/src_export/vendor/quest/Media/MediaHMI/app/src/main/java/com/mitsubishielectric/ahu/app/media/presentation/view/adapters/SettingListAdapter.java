/**
 * @file      SettingListAdapter.java
 * @brief     Adapter class used to populate and show setting list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


public class SettingListAdapter
        extends RecyclerView.Adapter<SettingListAdapter.SettingListViewHolder> {
    /**
     * Static final string to store name of SettingListAdapter class.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Stores the item click listener object.
     */
    private ISettingsListItemClickListener mItemListener;
    /**
     * String array to store items of setting list
     */
    private List<SettingsListItem> mSettingList;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;
    /**
     * Variable to enabled next icon drawable.
     */
    private Drawable mDrawableEnabled;
    /**
     * Variable to disabled next icon drawable.
     */
    private Drawable mDrawableDisabled;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;
    /**
     * Variable to hold disabled color
     */
    private int mDisabledTextColor;
    /**
     * Variable to hold enabled color
     */
    private int mEnabledTextColor;
    /**
     * Context to store current state of the object
     */
    private Context mContext;

    /**
     * @brief Constructor class
     * @param settingList : Pass the Setting list array into the constructor
     * @param listener : Pass the list item click listener to constructor
     */
    public SettingListAdapter(Context context, List<SettingsListItem> settingList,
                              ISettingsListItemClickListener listener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mSettingList = new ArrayList<>();
        mSettingList.addAll(settingList);
        mItemListener = listener;
        mDisabledTextColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
        mEnabledTextColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1);
        //Display image from external apk
        if (!MediaUtils.isTenPointOneP(mContext)) {
            try {
                mDrawableEnabled = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_arrow_right_40);
                mDrawableDisabled = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
            } catch (NoSuchFieldError suchFieldError) {
                TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, suchFieldError);
                mDrawableEnabled = null;
            }
        }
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.setting_list_item,
                    parent, false);
        TraceLog.exitLog();
        return new SettingListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the setting list item
     * @param holder : Instance of the SettingListViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(SettingListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (holder != null && position > MediaConstants.INVALID_POSITION
                && mSettingList != null && mSettingList.size() > position) {
            String settingListItemName = mSettingList.get(position).getListItemName();
            holder.mTextViewSettingListItemsName.setEllipsize(TextUtils.TruncateAt.END);
            holder.mTextViewSettingListItemsName.setSingleLine(true);
            holder.mTextViewSettingListItemsName.setText(settingListItemName);
            int listItemState = mSettingList.get(position).getListItemState();
            //Logic for enabling/disabling item Aux Vol Offset according to current Media Source
            if (listItemState == MediaConstants.SettingsListState.DISABLED) {
                holder.mTextViewSettingListItemsName.setEnabled(false);
                holder.mTextViewSettingListItemsName.setTextColor(mDisabledTextColor);
                holder.mRelativeLayoutSettingsItem.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                if (!MediaUtils.isTenPointOneP(mContext)) {
                    holder.mConstraintLayoutNextLevelIcon.setEnabled(false);
                    holder.mImageViewSettingsListNextLevelIcon.setImageDrawable(mDrawableDisabled);
                }
                holder.itemView.setEnabled(false);
            } else {
                holder.mTextViewSettingListItemsName.setEnabled(true);
                holder.mTextViewSettingListItemsName.setTextColor(mEnabledTextColor);
                holder.mRelativeLayoutSettingsItem.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                if (!MediaUtils.isTenPointOneP(mContext)) {
                    holder.mConstraintLayoutNextLevelIcon.setEnabled(true);
                    holder.mImageViewSettingsListNextLevelIcon.setImageDrawable(mDrawableEnabled);
                }
                holder.itemView.setEnabled(true);
            }

            if (MediaUtils.isTenPointOneP(mContext) && listItemState == MediaConstants.SettingsListState.ENABLED) {
                if ((mSelectedItemPosition == MediaConstants.INVALID_POSITION
                        && position == MediaConstants.CONST_ZERO) || position == mSelectedItemPosition) {
                    holder.selectAudioView();
                } else {
                    holder.setCommonSelector();
                }
            } else {
                holder.setCommonSelector();
            }

            // Checking selected item for highlighting
            if (mIsCursorVisible) {
                holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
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
        int settingListSize = MediaConstants.SIZE_ZERO;
        if (mSettingList != null) {
            settingListSize = mSettingList.size();
        }
        TraceLog.exitLog();
        return settingListSize;
    }

    /**
     * @brief This is the view holder class for paired setting list
     */
    public class SettingListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {

        /**
         * TextView to text of settings list item.
         */
        private final TextView mTextViewSettingListItemsName;
        /**
         * RelativeLayout to keep the settings list item.
         */
        private RelativeLayout mRelativeLayoutSettingsItem;
        /**
         * ImageView to keep the next icon image of settings list item.
         */
        private ImageView mImageViewSettingsListNextLevelIcon;
        /**
         * ImageView to keep the next icon image of settings list item.
         */
        private ConstraintLayout mConstraintLayoutNextLevelIcon;
        /**
         * Variable to keep the current context.
         */
        private Context mContext;

        /**
         * @brief This is the view holder class constructor
         * @param view : variable to hold view
         */
        public SettingListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewSettingListItemsName = view.findViewById(R.id.text_setting_list_items_name);
            mRelativeLayoutSettingsItem = view.findViewById(R.id.item_setting_list);
            if (!MediaUtils.isTenPointOneP(mContext)) {
                mImageViewSettingsListNextLevelIcon = view.findViewById(R.id.img_settings_list_item_nxt_level);
                mConstraintLayoutNextLevelIcon = view.findViewById(R.id.img_settings_list_item_nxt_level_layout);
            }
            mContext = view.getContext();
            mRelativeLayoutSettingsItem.setOnClickListener(SettingListViewHolder.this);
            setRootView(mRelativeLayoutSettingsItem);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle setting list function item clicks. On clicking the settings list
         *        item, it will be informed to the SettingList fragment to update the screen.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, TAG, "getAdapterPosition : " + position);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTING_LIST_ADAPTER_ON_CLICK_ADAPTER_POS, position);
            if (!MediaUtils.isTenPointOneP(mContext)) {
                mItemListener.onClickSettingList(position);
            } else if (position != MediaConstants.INVALID_POSITION && position != mSelectedItemPosition) {
                setCursorItemPosition(position);
                mItemListener.onClickSettingList(position);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid position");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void setCursorItemPosition(int position) {
        mSelectedItemPosition = position;
        notifyDataSetChanged();

    }

    /**
     * @brief  Method for updating the selected list item.
     * @return int : current cursor position.
     */
    public int getCursorItemPosition() {
        return mSelectedItemPosition;
    }

    /**
     * @brief  Method for updating the cursor visiblity.
     * @param  isVisible : is cursor visible.
     */
    public void setCursorVisibility(boolean isVisible) {
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
    }

    /**
     * @brief  Method for updating the cursor visibility when touch any item.
     * @param  isVisible : is cursor visible.
     */
    public void setCursorVisibilityOnTouch(boolean isVisible) {
        TraceLog.entryLog();
        mIsCursorVisible = isVisible;
        notifyItemChanged(mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for getting the cursor visiblity.
     * @return boolean : is cursor visible.
     */
    public boolean getCursorVisibility() {
        return mIsCursorVisible;
    }

    /**
     * @brief  Method for updating the setting list.
     * @param  settingList : setting list.
     */
    public void updateSettingsList(List<SettingsListItem> settingList)  {
        mSettingList.clear();
        mSettingList.addAll(settingList);
        notifyDataSetChanged();
    }
}
