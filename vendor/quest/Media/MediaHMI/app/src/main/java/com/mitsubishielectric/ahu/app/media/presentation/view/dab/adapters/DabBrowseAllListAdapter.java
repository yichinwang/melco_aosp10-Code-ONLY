/**
 * @file       DabBrowseAllListAdapter.java
 * @brief      This file implement for binding the data in list
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.app.Activity;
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
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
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
 * @brief Implementation for DabBrowseAllListAdapter class.
 *        DabBrowseAllListAdapter binds the list data to recycler view.
 */
public class DabBrowseAllListAdapter extends RecyclerView.Adapter<DabBrowseAllListAdapter.DabAllStationViewHolder> {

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
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;

    /**
     * Variable to store current station info.
     */
    private StationInfo mCurrentStationInfo;

    /**
     * Variable to store highlight color
     */
    private int mHighlightColor;


    /**
     * Variable to store station name
     */
    private String mStationName;

    /**
     * Variable to store adapter recycler view.
     */
    private RecyclerView mRecyclerView;

    /**
     * @brief Constructor of DabBrowseAllListAdapter.
     * @param stationInfoArrayList  : array list for station information.
     * @param clickListener         : object of IRecyclerViewClickListener.
     * @param context               : Application context.
     */
    public DabBrowseAllListAdapter(Context context, List<StationInfo> stationInfoArrayList,
                                   IRecyclerViewClickListener clickListener, StationInfo currentStationInfo) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mStationInfoArrayList = new ArrayList<>(stationInfoArrayList);
        mRecyclerViewClickListener = clickListener;
        mCurrentStationInfo = currentStationInfo;
        mHighlightColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mStationName = MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_station_name);
        TraceLog.exitLog();

    }

    /**
     * @brief This methos is to update the list
     * @param stationInfoArrayList : .array list for station information
     */
    public void setStationListData(List<StationInfo> stationInfoArrayList) {
        TraceLog.entryLog();
        if (stationInfoArrayList != null) {
            if (!stationInfoArrayList.isEmpty()) {
                mStationInfoArrayList = null;
                mStationInfoArrayList = new ArrayList<>(stationInfoArrayList);
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_ADAPTER, mStationInfoArrayList.size());
                TraceLog.log(Log.INFO, TAG, "setStationListData::lIST SIZE" + mStationInfoArrayList.size());
                notifyDataSetChanged();
            } else {
                TraceLog.log(Log.INFO, TAG, "station list is empty");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "station list is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to create view for list.
     * @param  parent                  : which is contain items.
     * @param  viewType                : indicate which type of view holder need show.
     * @return DabAllStationViewHolder : the view holder class object.
     */
    @NonNull
    @Override
    public DabBrowseAllListAdapter.DabAllStationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dab_station_list_item, parent, false);
        TraceLog.exitLog();
        return new DabBrowseAllListAdapter.DabAllStationViewHolder(itemView, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder    : object of DabAllStationViewHolder.
     * @param position  : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull DabBrowseAllListAdapter.DabAllStationViewHolder holder, int position) {

        TraceLog.entryLog();
        StationInfo stationInfo = mStationInfoArrayList.get(position);
        if (stationInfo != null) {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "All station list onBindViewHolder stationInfo : "
                    + stationInfo.toString());
            mLogUtility.info(DabHmiLogIds.DAB_BROWSE_ALL_LIST_ADAPTER_STATION_INFO, stationInfo.toString());
            String genreNameLabel = stationInfo.getGenreName();
            if (genreNameLabel != null && !genreNameLabel.isEmpty()) {
                String genreName = MediaUtils.getStringResource(mContext, genreNameLabel);
                holder.mTxtStationDetail.setText(genreName);
            }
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
                    holder.mTxtStationName.setText(serviceLabel
                            + MediaConstants.HYPHEN_STRING_SPACE + componentLabel);
                } else {
                    holder.mTxtStationName.setText(serviceLabel);
                }
            }
        }

        // Highlight the selected active station
        if (mCurrentStationInfo != null) {
            if (isSameStation(mCurrentStationInfo.getId(), mStationInfoArrayList.get(position).getId())) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "playing station highlighted");
                holder.mTxtStationName.setTextColor(mHighlightColor);
                holder.mTxtStationDetail.setTextColor(mHighlightColor);
                holder.mLinearLayoutListItems.setSelected(true);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "not a playing station");
                holder.mTxtStationName.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_list_item_fg_text_color_1));
                holder.mTxtStationDetail.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_list_item_fg_text_color_1));
                holder.mLinearLayoutListItems.setSelected(false);
            }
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
        return (mStationInfoArrayList == null) ? 0 : mStationInfoArrayList.size();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        TraceLog.entryLog();
        mRecyclerView = recyclerView;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked Postion in updateSelectedListItem " + position);
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_UPDATING_ITEM_POSITION, position);
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
        if (view != null) {
            view.setSelected(true);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Item view is null");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Item view is null");
        }
    }

    /**
     * @brief  Method to identify the station is same or not.
     * @param  playingId : Playing station id.
     * @param  newId : New station id.
     * @return boolean : status of same station.
     */
    private boolean isSameStation(StationIdInfo playingId, StationIdInfo newId) {
        boolean isSameStation = false;
        if (playingId != null && newId != null) {
            if ((playingId.getPhysicalid() == newId.getPhysicalid())
                    && (playingId.getLogicalid() == newId.getLogicalid())) {
                isSameStation = true;
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "playing and new station is not same");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "playingId and newId is null");
        }
        return isSameStation;
    }

    /**
     * @brief Method to set the current station info.
     * @param mStationInfo : Object of current station info.
     */
    public void setCurrentStationInfo(StationInfo mStationInfo) {
        TraceLog.entryLog();
        if (mContext != null && mCurrentStationInfo != null
                && !isSameStation(mCurrentStationInfo.getId(), mStationInfo.getId())) {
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
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "SET_HIGHLIGHTEDINDEX: "
                            + mStationInfo.toString());
                    mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ADAPTER_HIGH_LIGHTER_INDEX,
                            mStationInfo.toString());
                }
                mCurrentStationInfo = mStationInfo;
                notifyDataSetChanged();
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for updating the cursor visibility.
     * @param  isVisible : Cursor visibility status.
     */
    public void setCursorVisibility(boolean isVisible) {
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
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
     * @brief  Method for updating the selected list item.
     * @return int : Current cursor position.
     */
    public int getCursorItemPosition() {
        return mSelectedItemPosition;
    }

    /**
     * @brief Its view holder inner class.
     */
    public class DabAllStationViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener {

        /**
         * Variable store object of TextView holds station name.
         */
        private TextView mTxtStationName;

        /**
         * Variable to store object of TextView holds station detail.
         */
        private TextView mTxtStationDetail;

        /**
         * Variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutListItems;

        /**
         * Variable is object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mViewClickListener;

        /**
         * @brief constructor of DabAllStationViewHolder.
         * @param itemView           : object of View.
         * @param viewClickListener  : object of IRecyclerViewClickListener
         */
        public DabAllStationViewHolder(View itemView, IRecyclerViewClickListener viewClickListener) {
            super(itemView);
            TraceLog.entryLog();
            mViewClickListener = viewClickListener;
            // LinearLayout widget initialization
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_dab_list_items);
            // TextView widget initialization
            mTxtStationDetail = itemView.findViewById(R.id.text_view_dab_station_detail);
            mTxtStationName = itemView.findViewById(R.id.text_view_station_name);
            mTxtStationName.setText(mStationName);
            itemView.setOnClickListener(DabAllStationViewHolder.this);
            itemView.setOnTouchListener(DabAllStationViewHolder.this);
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
            TraceLog.log(Log.INFO, TAG, " adapterPosition :" + getAdapterPosition());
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
}
