/**
 * @file      PartitionListAdapter.java
 * @brief     Adapter class used to populate and show partition list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.PartitionListItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief   Implementation for PartitionListAdapter class.
 *          PartitionListAdapter class manipulates the each partition list item.
 */
public class PartitionListAdapter
        extends RecyclerView.Adapter<PartitionListAdapter.PartitionListViewHolder> {

    /**
     * Static final string to store name of PartitionListAdapter class.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Stores the item click listener object.
     */
    private PartitionListAdapter.IPartitionListItemClickListener mItemListener;
    /**
     * String array to store items of partition list
     */
    private List<PartitionListItem> mPartitionList;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = -1;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;

    /**
     * @brief Constructor class
     * @param partitionList : Pass the partition list array into the constructor
     * @param listener : Pass the list item click listener to constructor
     */
    public PartitionListAdapter(List<PartitionListItem> partitionList,
                              PartitionListAdapter.IPartitionListItemClickListener listener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPartitionList = new ArrayList<>();
        mPartitionList.addAll(partitionList);
        mItemListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new partition list item need to be created
     * @param parent : Parent view group
     * @param viewType : view type of the new list
     * @return PartitionListViewHolder : Returns a new PartitionListListViewHolder
     */
    @NonNull
    @Override
    public PartitionListAdapter.PartitionListViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                                               int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.partition_list_item,
                parent, false);
        TraceLog.exitLog();
        return new PartitionListAdapter.PartitionListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the partition list item
     * @param holder : Instance of the PartitionListViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(PartitionListAdapter.PartitionListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (holder != null && position > MediaConstants.INVALID_POSITION
                && mPartitionList != null && mPartitionList.size() > position) {
            String partitionListItemName = mPartitionList.get(position).getListItemName();
            holder.mTextViewPartitionListItemsName.setEllipsize(TextUtils.TruncateAt.END);
            Context context = holder.mTextViewPartitionListItemsName.getContext();
            holder.mTextViewPartitionListItemsName.setSingleLine(true);
            holder.mTextViewPartitionListItemsName.setText(partitionListItemName);
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder
                    .mRelativeLayoutPartitionsItem.getLayoutParams();
            if (position == mPartitionList.size() - MediaConstants.INDEX_ONE) {
                params.setMargins(MediaConstants.CONST_ZERO,
                        MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            } else {
                params.setMargins(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                        (int) context.getResources().getDimension(R.dimen.list_item_divider_height));
            }
            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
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
        int listSize = MediaConstants.SIZE_ZERO;
        if (mPartitionList != null) {
            listSize = mPartitionList.size();
        }
        TraceLog.exitLog();
        return listSize;
    }

    /**
     * @brief This is the view holder class for partition list
     */
    public class PartitionListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {

        /**
         * TextView to text of partition list item.
         */
        private final TextView mTextViewPartitionListItemsName;

        /**
         * RelativeLayout to keep the partition list item.
         */
        private RelativeLayout mRelativeLayoutPartitionsItem;
        /**
         * Variable to keep the current context.
         */
        private Context mContext;

        /**
         * @param view : variable to hold view
         * @brief This is the view holder class constructor
         */
        public PartitionListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewPartitionListItemsName = view.findViewById(R.id.text_partition_list_items_name);
            mRelativeLayoutPartitionsItem = view.findViewById(R.id.item_partition_list);
            mContext = view.getContext();
            mRelativeLayoutPartitionsItem.setOnClickListener(PartitionListViewHolder.this);
            setRootView(mRelativeLayoutPartitionsItem);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle partition list function item clicks. On clicking the partition list
         *     item, it will be informed to the PartitionList fragment to update the screen.
         * @param view : variable to hold view
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int position = getAdapterPosition();
            TraceLog.log(Log.INFO, TAG, "getAdapterPosition : " + position);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTING_LIST_ADAPTER_ON_CLICK_ADAPTER_POS, position);
            mItemListener.onClickPartitionList(position, mPartitionList.get(position).getListItemName());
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
     * @brief  Interface for partition item click.
     */
    public interface IPartitionListItemClickListener {
        /**
         * @brief  method call for partition item click.
         * @param position : partition position
         * @param itemName : partition name
         */
        void onClickPartitionList(int position, String itemName);
    }
}