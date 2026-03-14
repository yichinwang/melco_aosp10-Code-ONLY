/**
 * @file       DabGenreChildManagerListAdapter.java
 * @brief      This file implement for binding the data in list
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabGenreChildManagerListAdapter class.
 *        DabGenreChildManagerListAdapter binds the list data to recycler view.
 */
public class DabGenreChildManagerListAdapter extends RecyclerView.Adapter
        <DabGenreChildManagerListAdapter.DabGenreViewHolder> {

    /**
     * Constant String value to log string
     */
    private static final String LOG_CONSTANT_COMPONENT_NULL = "Component type NULL";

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
    private List<StationInfo> mStationInfoArrayList;

    /**
     * Variable is object of IRecyclerViewClickListener.
     */
    private IRecyclerViewClickListener mRecyclerViewClickListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     *LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store current station info.
     */
    private StationInfo mCurrentStationInfo;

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
     * Variable to store adapter recycler view.
     */
    private RecyclerView mRecyclerView;

    /**
     * @brief Constructor of DabGenreChildManagerListAdapter.
     * @param clickListener         : object of IRecyclerViewClickListener.
     * @param context               : Application context.
     */
    public DabGenreChildManagerListAdapter(Context context,
                                           IRecyclerViewClickListener clickListener, StationInfo currentStationInfo) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mRecyclerViewClickListener = clickListener;
        mCurrentStationInfo = currentStationInfo;

        mHighlightColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mEnabledTextColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mStationName = MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_station_name);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for setting Genre sublist
     * @param stationInfoArrayList  : array list for station information.
     */
    public void setStationInfoArrayList(List<StationInfo> stationInfoArrayList) {
        mStationInfoArrayList = ((List) ((ArrayList) stationInfoArrayList).clone());
    }

    /**
     * @brief  Method to create view for list.
     * @param  parent                  : which is contain items.
     * @param  viewType                : indicate which type of view holder need show.
     * @return DabGenreViewHolder : the view holder class object.
     */
    @NonNull
    @Override
    public DabGenreChildManagerListAdapter.DabGenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                                                 int viewType) {
        TraceLog.entryLog();
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dab_genre_list_item, parent, false);
        TraceLog.exitLog();
        return new DabGenreChildManagerListAdapter.DabGenreViewHolder(itemView, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder    : object of DabGenreViewHolder.
     * @param position  : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull DabGenreChildManagerListAdapter.DabGenreViewHolder holder, int position) {
        TraceLog.entryLog();
        StationInfo stationInfo = mStationInfoArrayList.get(position);
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_STATION_INFO, stationInfo.toString());
            DabComponentInfo dabComponentInfo = stationInfo.getDabComponentInfo();
            DabServiceInfo dabServiceInfo = stationInfo.getDabServiceInfo();
            String serviceLabel = dabServiceInfo.getLabel();
            String componentLabel = dabComponentInfo.getLabel();
            String componentShortLabel = dabComponentInfo.getShortLabel();
            int stationComponentType = dabComponentInfo.getSCIdSType();
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "DAB_STATION_TYPE : "
                    + "serviceLabel: " + serviceLabel + "stationComponentType: "
                    + stationComponentType + "ComponentLAbel : " + componentLabel
                    + "ComponentShortLabel: " + componentShortLabel);
            if (stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY) {
                holder.mTxtStationName.setText(serviceLabel);
            } else {

                if (componentLabel != null) {
                    holder.mTxtStationName.setText(serviceLabel + MediaConstants.HYPHEN_STRING_SPACE + componentLabel);
                } else {
                    holder.mTxtStationName.setText(serviceLabel);
                }
            }
        }
        // Highlight the selected active frequency
        if (isSameStation(mCurrentStationInfo.getId(), mStationInfoArrayList.get(position).getId())) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "playing station highlighted");
            holder.mTxtStationName.setTextColor(mHighlightColor);
            holder.mLinearLayoutListItems.setSelected(true);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "not a playing station");
            holder.mTxtStationName.setTextColor(mEnabledTextColor);
            holder.mLinearLayoutListItems.setSelected(false);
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
        return mStationInfoArrayList.size();
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "on updateSelectedListItem");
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set current station info.
     * @param mStationInfo : Object of station info.
     */
    public void setCurrentStationInfo(StationInfo mStationInfo) {
        TraceLog.entryLog();
        if (mContext != null && !isSameStation(mCurrentStationInfo.getId(), mStationInfo.getId())) {
            ((Activity) mContext).runOnUiThread(() -> {
                for (int position = RadioConstants.ZERO_VALUE; position < mStationInfoArrayList.size(); position++) {
                    if (isSameStation(mStationInfoArrayList.get(position).getId(), mStationInfo.getId())) {
                        if (mRecyclerView != null) {
                            mRecyclerView.getLayoutManager().scrollToPosition(position);
                        }
                        break;
                    }
                }
                if (mStationInfo != null) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "SET_HIGHLIGHTEDINDEX  " + mStationInfo.toString());
                    mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_HIGHLIGHTED_INDEX,
                            mStationInfo.toString());
                }
                mCurrentStationInfo = mStationInfo;
                notifyDataSetChanged();
            });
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

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        mRecyclerView = recyclerView;
    }

    /**
     * @brief Its view holder inner class.
     */
    public class DabGenreViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener {

        /**
         * Variable store object of R1TextView holds station name.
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
         * Variable is object of IRecyclerViewClickListener.
         */
        private ImageView mImageRightArrow;

        /**
         * @brief constructor of DabGenreViewHolder.
         * @param itemView           : object of View.
         * @param viewClickListener  : object of IRecyclerViewClickListener
         */
        private DabGenreViewHolder(View itemView, IRecyclerViewClickListener viewClickListener) {
            super(itemView);
            TraceLog.entryLog();
            mViewClickListener = viewClickListener;
            // LinearLayout widget initialization
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_parent);
            mImageRightArrow = itemView.findViewById(R.id.image_right_arrow);
            // TextView widget initialization
            mTxtStationName = itemView.findViewById(R.id.text_view_station_name);
            mTxtStationName.setText(mStationName);
            itemView.setOnClickListener(DabGenreViewHolder.this);
            itemView.setOnTouchListener(DabGenreViewHolder.this);
            setRootView(mLinearLayoutListItems);
            TraceLog.exitLog();
        }

        /**
         * @brief Item click event.
         * @param view : object of View.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            mViewClickListener.onClick(view, getAdapterPosition());
            updateSelectedListItem(MediaConstants.INVALID_POSITION);
            TraceLog.exitLog();
        }

        /**
         * @brief   Touch event listener for recycler adapter.
         * @param   view         : which is indicate the click item view.
         * @param   motionEvent  : it will tell the motion of touch.
         * @return  boolean      : status of receiving rest of the events.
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

    /**
     * @brief  Method to identify the station is same or not.
     * @param  playingId : Playing station id.
     * @param  newId : New station id.
     * @return boolean : status of same station.
     */
    private boolean isSameStation(StationIdInfo playingId, StationIdInfo newId) {
        TraceLog.entryLog();
        boolean isSameStation = false;
        if (playingId != null && newId != null) {
            if ((playingId.getPhysicalid() == newId.getPhysicalid())
                    && (playingId.getLogicalid() == newId.getLogicalid())) {
                isSameStation = true;
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "playingId and newId is null");
        }
        TraceLog.exitLog();
        return isSameStation;
    }
}
