/**
 * @file RadioBrowseScanListAdapter.java
 * @brief This file implement for binding the data in list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharn N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of scan list adapter class.
 */
public class RadioBrowseScanListAdapter
        extends RecyclerView.Adapter<RadioBrowseScanListAdapter.ScanViewHolder> implements
        FastScrollRecyclerView.SectionedAdapter {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;

    /**
     * Application context instance.
     */
    private Context mContext;

    /**
     * variable to store the list of station information.
     */
    private List<StationInfo> mStationInfoArrayList;

    /**
     * variable is object of IRecyclerViewClickListener.
     */
    private IRecyclerViewClickListener mRecyclerViewClickListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable to store current playing station position.
     */
    private int mCurrentPlayingStationPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     *LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store status of Fm2 Presence.
     */
    private int mFm2Presence;

    /**
     * Variable  store highlight color
     */
    private int mHighlightedColor;

    /**
     * Variable  store text color of enabled station list item
     */

    private int mEnabledColor;

    /**
     * Variable to store station name
     */
    private String mStationName;

    /**
     * Variable to store current station info.
     */
    private StationInfo mCurrentStationInfo;

    /**
     * Variable to store adapter recycler view.
     */
    private RecyclerView mRecyclerView;

    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = Boolean.FALSE;

    /**
     * @brief Constructor of RadioBrowseScanListAdapter.
     * @param clickListener : object of IRecyclerViewClickListener.
     * @param context : Application context.
     * @param fm2Presence : Status of Fm2 Presence.
     */
    public RadioBrowseScanListAdapter(Context context,
                                      IRecyclerViewClickListener clickListener, int fm2Presence,
                                      StationInfo currentStationInfo) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mRecyclerViewClickListener = clickListener;
        mFm2Presence = fm2Presence;
        mCurrentStationInfo = currentStationInfo;
        mHighlightedColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mEnabledColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mStationName = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_station_name);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for setting Radio station list
     * @param stationInfoArrayList  : array list for station information.
     */
    public void setStationInfoArrayList(List<StationInfo> stationInfoArrayList) {
        mStationInfoArrayList = ((List) ((ArrayList) stationInfoArrayList).clone());
    }

    /**
     * @brief Method to create view for list.
     * @param  parent : which is contain items.
     * @param  viewType : indicate which type of viewholder need show.
     * @return ScanViewHolder : the viewholder class object.
     */
    @NonNull
    @Override
    public ScanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.radio_station_list_item, parent, false);
        TraceLog.exitLog();
        return new ScanViewHolder(itemView, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder : object of ScanViewHolder.
     * @param position : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull ScanViewHolder holder, int position) {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            holder.setCommonTransparentSelector();
        }
        StationInfo stationInfo = mStationInfoArrayList.get(position);
        if (stationInfo != null && stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "stationInfo : " + stationInfo.toString());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_STATION_INFO,
                    stationInfo.toString());
            String stationName = stationInfo.getStationName();
            String fmStationFreq = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
            String genreName = stationInfo.getGenreName();
            if (genreName != null) {
                String genreNameFromResourceManager = MediaUtils
                        .getStringResource(mContext, genreName);
                holder.mGenreName.setText(genreNameFromResourceManager);
            }
            // This checking added for all station FM2 presence
            if (mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT
                    && stationName != null && stationName.length() != RadioConstants.ZERO_VALUE) {
                holder.mTxtStationName.setText(stationName.trim());
            } else if (stationName != null) {
                holder.mTxtStationName.setText(fmStationFreq.concat(" " + stationName.trim()));
            } else {
                holder.mTxtStationName.setText(fmStationFreq.trim());
            }

        } else if (stationInfo != null) {
            holder.mTxtStationName.setText(
                    String.valueOf(stationInfo.getFrequency()).trim());
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "stationInfo is null");
        }
        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder
                .mLinearLayoutListItems.getLayoutParams();

        if (position == MediaConstants.CONST_ZERO) {
            params.setMargins(MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        } else {
            params.setMargins(MediaConstants.CONST_ZERO,
                    (int) mContext.getResources().getDimension(R.dimen.list_item_divider_height),
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        }

        // Highlight the selected active frequency
        if (mCurrentStationInfo != null && isSameStation(mCurrentStationInfo.getId(),
                mStationInfoArrayList.get(position).getId())) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "playing station highlighted");
            holder.mTxtStationName.setTextColor(mHighlightedColor);
            holder.mGenreName.setTextColor(mHighlightedColor);
            holder.mRelativeLayoutContainer.setVisibility(View.VISIBLE);
            setCurrentPlayingStationPosition(position);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "not a playing station");
            holder.mTxtStationName.setTextColor(mEnabledColor);
            holder.mGenreName.setTextColor(mEnabledColor);
            holder.mRelativeLayoutContainer.setVisibility(View.GONE);
        }

        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
        TraceLog.exitLog();
    }

    /**
     * @brief Return the list item total count.
     * @return int : array size.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mStationInfoArrayList.size();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        mRecyclerView = recyclerView;
    }

    /**
     * @brief  Method to get currently playing station position.
     * @return int : currently playing station position.
     */
    public int getCurrentPlayingStationPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCurrentPlayingStationPosition;
    }

    /**
     * @brief Method to set currently playing station position.
     * @param currentPlayingStationPosition : currently playing station position.
     */
    public void setCurrentPlayingStationPosition(int currentPlayingStationPosition) {
        TraceLog.entryLog();
        mCurrentPlayingStationPosition = currentPlayingStationPosition;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll to position of currently playing station.
     */
    public void scrollToCurrentPlayingStation() {
        TraceLog.entryLog();
        LinearLayoutManager layoutManager = (LinearLayoutManager) mRecyclerView.getLayoutManager();
        layoutManager.scrollToPositionWithOffset(getCurrentPlayingStationPosition(), MediaConstants.INDEX_ZERO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the current station info.
     * @param mStationInfo : Object of current station info.
     */
    public void setCurrentStationInfo(StationInfo mStationInfo) {
        TraceLog.entryLog();
        if (mCurrentStationInfo != null && mStationInfo != null) {
            if (mContext != null) {
                ((Activity) mContext).runOnUiThread(() -> {
                    for (int position = RadioConstants.ZERO_VALUE;
                         position < mStationInfoArrayList.size(); position++) {
                        if (isSameStation(mStationInfoArrayList.get(position).getId(), mStationInfo.getId())) {
                            int scrollPos = position;
                            if (mRecyclerView != null) {
                                mRecyclerView.post(() -> {
                                    LinearLayoutManager linearLayoutManager
                                            = (LinearLayoutManager) mRecyclerView.getLayoutManager();
                                    linearLayoutManager
                                            .scrollToPositionWithOffset(scrollPos, RadioConstants.ZERO_VALUE);
                                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                                            "Browse scan setCurrentStationInfo scrollPos " + scrollPos);
                                });
                            }
                            break;
                        }
                    }
                    if (mStationInfo != null) {
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                "Browse scan SET_HIGHLIGHTEDINDEX  " + mStationInfo.getFrequency());
                        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_HIGHLIGHTED_INDEX,
                                mStationInfo.getFrequency());
                    }
                    mCurrentStationInfo = mStationInfo;
                    notifyDataSetChanged();
                });
            }
        }
        TraceLog.exitLog();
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
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "playingId and newId is null");
        }
        return isSameStation;
    }

    /**
     * @brief This method is invoked to return the current section name for the given position.
     * @param position : position on the list.
     * @return String : returns the string which represents section name at given position.
     */
    @NonNull
    @Override
    public String getSectionName(int position) {
        TraceLog.entryLog();
        String sectionName = MediaConstants.EMPTY_STRING;
        if (mStationInfoArrayList != null && mStationInfoArrayList.size() > position) {
            String stationName = mStationInfoArrayList.get(position).getStationName();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "getSectionName:" + stationName);
            if (stationName != null && !stationName.isEmpty()) {
                sectionName = String.valueOf(stationName.charAt(RadioConstants.ZERO_VALUE));
            }
        }
        TraceLog.exitLog();
        return sectionName;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM,
                position);
        mSelectedItemPosition = position;
        notifyDataSetChanged();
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
     * @brief  Method for updating the selected list item.
     * @return int : Current cursor position.
     */
    public int getCursorItemPosition() {
        return mSelectedItemPosition;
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
     * @brief  Method for getting the cursor visibility.
     * @return boolean : Cursor visibility status.
     */
    public boolean getCursorVisibility() {
        return mIsCursorVisible;
    }

    /**
     * @brief Its view holder inner class.
     */
    public class ScanViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener {

        /**
         * variable store object of TextView.
         */
        private TextView mTxtStationName;

        /**
         * variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutListItems;

        /**
         * variable is object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mViewClickListener;

        /**
         * variable to store object of RelativeLayout.
         */
        private RelativeLayout mRelativeLayoutContainer;

        /**
         * Variable to store object of genre name TextView.
         */
        private TextView mGenreName;

        /**
         * Variable to store parent constraint layout.
         */
        private ConstraintLayout mConstraintLayoutParent;

        /**
         * @brief constructor of ScanViewHolder.
         * @param itemView : object of View.
         * @param viewClickListener : object of IRecyclerViewClickListener
         */
        public ScanViewHolder(View itemView, IRecyclerViewClickListener viewClickListener) {
            super(itemView);
            TraceLog.entryLog();
            mViewClickListener = viewClickListener;
            //ConstraintLayout parent initialization
            mConstraintLayoutParent = itemView.findViewById(R.id.constraint_layout_parent);
            // LinearLayout widget initilization
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_scan_list_items);
            mGenreName = itemView.findViewById(R.id.text_station_genre);
            // TextView widget initilization
            mTxtStationName = itemView.findViewById(R.id.text_station_name);
            mTxtStationName.setText(MediaUtils.getStringResource(itemView.getContext(),
                    hmi.common.resources.R.string.radio_amfm_textview_text_station_name));
            mTxtStationName.setText(mStationName.trim());
            itemView.setOnClickListener(ScanViewHolder.this);
            itemView.setOnTouchListener(ScanViewHolder.this);
            mRelativeLayoutContainer = itemView.findViewById(R.id.relative_layout_now_playing_indicator_container);
            setRootView(mConstraintLayoutParent);
            setCommonSelector();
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
         * @brief Touch event listener for recycler adapter.
         * @param  view : which is indicate the click item view.
         * @param  motionEvent : it will tell the motion of touch.
         * @return boolean : status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            int action = motionEvent.getAction();
            mLogUtility.info(DabHmiLogIds.RADIO_BROWSE_SCAN_ADAPTER_ON_TOUCH, action);
            if (action == MotionEvent.ACTION_DOWN && getCursorVisibility()) {
                setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
            TraceLog.exitLog();
            // Required only ACTION_DOWN event so returning false.
            return false;
        }
    }
}
