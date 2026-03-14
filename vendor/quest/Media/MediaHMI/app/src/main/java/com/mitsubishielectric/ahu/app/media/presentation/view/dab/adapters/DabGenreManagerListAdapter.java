/**
 * @file       DabGenreManagerListAdapter.java
 * @brief      This file implement for binding the data in list
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabGenrePtyData;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabGenreManagerListAdapter class.
 *        DabGenreManagerListAdapter binds the list data to recycler view.
 */
public class DabGenreManagerListAdapter extends RecyclerView.Adapter
        <DabGenreManagerListAdapter.DabGenreViewHolder> {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;

    /**
     * Application context instance.
     */
    private Context mContext;

    /**
     * Variable to store the list of station information.
     */
    private List<DabGenrePtyData> mGenreList;

    /**
     * Variable to store selected index.
     */
    private int mSelectedIndex = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable is object of IRecyclerViewClickListener.
     */
    private IRecyclerViewClickListener mRecyclerViewClickListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     *LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store highlight color
     */
    private int mHighlightColor;

    /**
     * Variable to store enabled text color.
     */
    private int mEnabledTextColor;

    /**
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;

    /**
     * Variable to store station name
     */
    private String mStationName;

    /**
     * @brief Constructor of DabGenreManagerListAdapter.
     * @param genreList             : array list for genre information.
     * @param clickListener         : object of IRecyclerViewClickListener.
     * @param context               : Application context.
     */
    public DabGenreManagerListAdapter(Context context, List<DabGenrePtyData>   genreList,
                                      IRecyclerViewClickListener clickListener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mGenreList = ((List) ((ArrayList) genreList).clone());
        mRecyclerViewClickListener = clickListener;
        mHighlightColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mEnabledTextColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mStationName = MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_station_name);

        TraceLog.exitLog();
    }

    /**
     * @brief  Method to create view for list.
     * @param  parent                  : which is contain items.
     * @param  viewType                : indicate which type of view holder need show.
     * @return DabGenreViewHolder      : the view holder class object.
     */
    @NonNull
    @Override
    public DabGenreManagerListAdapter.DabGenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                                            int viewType) {
        TraceLog.entryLog();
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dab_genre_list_item, parent, false);
        TraceLog.exitLog();
        return new DabGenreManagerListAdapter.DabGenreViewHolder(itemView, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder    : object of DabGenreViewHolder.
     * @param position  : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull DabGenreManagerListAdapter.DabGenreViewHolder holder, int position) {

        TraceLog.entryLog();
        DabGenrePtyData genreInfo = mGenreList.get(position);
        if (genreInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_STATION_INFO, genreInfo.toString());
            String genreName = genreInfo.getmGenreName();
            if (genreName != null) {
                holder.mTxtStationName.setText(genreName);
            } else {
                holder.mTxtStationName.setText("");
            }
        }

        // Highlight the selected active frequency
        if (mSelectedIndex == position) {

            holder.mTxtStationName.setTextColor(mHighlightColor);
        } else {
            holder.mTxtStationName.setTextColor(mEnabledTextColor);
        }

        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
        TraceLog.exitLog();
    }

    /**
     * @brief  Return the list item total count.
     * @return int  : array size.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mGenreList.size();
    }


    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        TraceLog.entryLog();
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
        if (view != null) {
            view.setSelected(true);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Item view is null");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Item view is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @return int : Current cursor position.
     */
    public int getCursorItemPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSelectedItemPosition;
    }

    /**
     * @brief  Method for updating the cursor visibility.
     * @param  isVisible : Cursor visibility status.
     */
    public void setCursorVisibility(boolean isVisible) {
        TraceLog.entryLog();
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for getting the cursor visibility.
     * @return boolean : Cursor visibility status.
     */
    public boolean getCursorVisibility() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsCursorVisible;
    }

    /**
     * @brief  Method for updating the cursor visibility when touch any item.
     * @param  isVisible : Cursor visibility status.
     */
    public void setCursorVisibilityOnTouch(boolean isVisible) {
        TraceLog.entryLog();
        mIsCursorVisible = isVisible;
        notifyItemChanged(mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Its view holder inner class.
     */
    public class DabGenreViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener {

        /**
         * Variable store object of TextView holds station name.
         */
        private TextView mTxtStationName;

        /**
         * Variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutListItems;

        /**
         * Variable is object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mViewClickListener;

        /**
         * @param itemView          : object of View.
         * @param viewClickListener : object of IRecyclerViewClickListener.
         * @brief constructor of DabGenreViewHolder.
         */
        private DabGenreViewHolder(View itemView, IRecyclerViewClickListener viewClickListener) {
            super(itemView);
            TraceLog.entryLog();
            mViewClickListener = viewClickListener;
            // LinearLayout widget initialization
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_parent);
            // TextView widget initialization
            mTxtStationName = itemView.findViewById(R.id.text_view_station_name);
            mTxtStationName.setText(mStationName);
            itemView.setOnClickListener(DabGenreViewHolder.this);
            itemView.setOnTouchListener(DabGenreViewHolder.this);
            setRootView(mLinearLayoutListItems);
            TraceLog.exitLog();
        }

        /**
         * @param view : object of View.
         * @brief Item click event.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            mViewClickListener.onClick(view, getAdapterPosition());
            mSelectedIndex = getAdapterPosition();
            updateSelectedListItem(MediaConstants.INVALID_POSITION);
            TraceLog.exitLog();
        }

        /**
         * @param view        : which is indicate the click item view.
         * @param motionEvent : it will tell the motion of touch.
         * @return boolean      : status of receiving rest of the events.
         * @brief Touch event listener for recycler adapter.
         */
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            int action = motionEvent.getAction();
            if (action == MotionEvent.ACTION_DOWN && getCursorVisibility()) {
                setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
            TraceLog.exitLog();
            // Required only ACTION_DOWN event so returning false.
            return false;
        }
    }
}

