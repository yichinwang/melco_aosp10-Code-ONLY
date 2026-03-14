/**
 * @file      TrackListPopupAdapter.java
 * @brief     Adapter class used to populate and track list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Pooja Hari
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IBrowseListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for TrackListPopupAdapter class.
 *          TrackListPopupAdapter class manipulates the each track list item.
 */
public class TrackListPopupAdapter extends RecyclerView.Adapter<TrackListPopupAdapter.TrackListViewHolder> {

    /**
     * Static final string to store name of Trace Tag.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Stores the item click listener object.
     */
    private  IBrowseListItemClickListener mItemClickListener;
    /**
     * String array to store items of Browse list.
     */
    private List<BrowseListItem> mBrowseList;
    /**
     * Variable to store current song id.
     */
    private int mCurrentSongId;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;
    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = MediaConstants.CONST_FALSE;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Context to store current state of the object
     */
    private Context mContext;
    /**
     * Variable to store enabled text color.
     */
    private int mEnabledTextColor;
    /**
     * Variable to store disabled text color.
     */
    private int mDisabledTextColor;

    /**
     * Variable to store current source.
     */
    private int mCurrentSource;

    /**
     * @brief Constructor class.
     * @param browseList : Pass the Browse list array into the constructor.
     * @param listener : Pass the Browse list item click listener.
     */
    public TrackListPopupAdapter(Context context, List<BrowseListItem> browseList, int currentSource,
                            IBrowseListItemClickListener listener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mBrowseList = new ArrayList<>();
        mBrowseList.addAll(browseList);
        mCurrentSource = currentSource;
        mItemClickListener = listener;
        mContext = context;
        mEnabledTextColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mDisabledTextColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new track list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return TrackListViewHolder : a new TrackListViewHolder.
     */
    @NonNull
    @Override
    public TrackListPopupAdapter.TrackListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_track_list,
                parent, MediaConstants.CONST_FALSE);
        TraceLog.exitLog();
        return new TrackListPopupAdapter.TrackListViewHolder(view);
    }

    /**
     * @brief Called to display the data in the track list item.
     * @param holder : Instance of the Browse for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull TrackListPopupAdapter.TrackListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (position > MediaConstants.INVALID_POSITION
                && mBrowseList != null && mBrowseList.size() > position) {
            BrowseListItem browseListItem = mBrowseList.get(position);
            holder.mTextViewTrackListItemsName.setSingleLine(true);
            holder.mTextViewTrackListItemsName.setEllipsize(TextUtils.TruncateAt.END);
            String trackListItemName = browseListItem.getListItemName();
            if (browseListItem.getItemState() == MediaConstants.BrowseListItemState.ENABLED) {
                holder.mTextViewTrackListItemsName.setTextColor(mEnabledTextColor);
                String numberedTrackName = (position + MediaConstants.INDEX_ONE) + ". "
                        + MediaUtils.unicodeWrap(trackListItemName);
                holder.mTextViewTrackListItemsName.setText(numberedTrackName);
            } else {
                holder.mTextViewTrackListItemsName.setTextColor(mDisabledTextColor);
                holder.mTextViewTrackListItemsName.setText(MediaUtils.unicodeWrap(trackListItemName));
            }
            String songId = browseListItem.getListItemId();
            // This is for extracting track number from song id in case of MTP
            if ((songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER)
                    || songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_FOLDER_BROWSE))
                    && !songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_UNDERSCORE)) {
                songId = songId.replaceAll(MediaConstants.MTP_TRACK_IDENTIFIER_REGEX, "");
            }
            if ((mCurrentSource == Constants.SourceType.BTA && mCurrentSongId == position)
                    || (!TextUtils.isEmpty(songId) && songId.equals(String.valueOf(mCurrentSongId)))) {
                holder.mLinearLayoutPlayArrow.setVisibility(View.VISIBLE);
                holder.mCurrentSongPlayIcon.setVisibility(View.VISIBLE);
            } else {
                holder.mLinearLayoutPlayArrow.setVisibility(View.GONE);
                holder.mCurrentSongPlayIcon.setVisibility(View.GONE);
            }
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder
                    .mRelativeLayoutTrackListItem.getLayoutParams();
            if (position == mBrowseList.size() - MediaConstants.INDEX_ONE) {
                params.setMargins(MediaConstants.CONST_ZERO,
                        MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            } else {
                params.setMargins(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                        (int) mContext.getResources().getDimension(R.dimen.list_item_divider_height));
            }

            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : the total list count.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int browseListSize = MediaConstants.SIZE_ZERO;
        if (mBrowseList != null) {
            browseListSize = mBrowseList.size();
        }
        TraceLog.exitLog();
        return browseListSize;
    }

    /**
     * @brief This is the view holder class for track list.
     */
    public class TrackListViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener {

        /**
         * TextView to keep text of track list item.
         */
        private final TextView mTextViewTrackListItemsName;
        /**
         * ImageView to keep the next icon image of browse list item.
         */
        private final ImageView mCurrentSongPlayIcon;
        /**
         * RelativeLayout to keep the track list item.
         */
        private final RelativeLayout mRelativeLayoutTrackListItem;
        /**
         * LinearLayout to keep the track list item.
         */
        private final LinearLayout mLinearLayoutPlayArrow;


        /**
         * Variable to keep the current context.
         */
        private Context mContext;

        /**
         * @brief Method of create the view of list.
         * @param view : current view.
         */
        public TrackListViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            mTextViewTrackListItemsName = view.findViewById(R.id.text_view_item_name);
            mRelativeLayoutTrackListItem = view.findViewById(R.id.layout_browse_item);
            mLinearLayoutPlayArrow = view.findViewById(R.id.layout_arrow_play);
            mCurrentSongPlayIcon = view.findViewById(R.id.image_view_item_play_icon);
            mContext = view.getContext();
            mCurrentSongPlayIcon.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_play_icon_selector));
            mRelativeLayoutTrackListItem.setOnClickListener(TrackListViewHolder.this);

            // setting the text from common control.
            mTextViewTrackListItemsName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_list_loading_text));
            setRootView(mRelativeLayoutTrackListItem);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle track list item clicks. On clicking the track list item,
         *          it will be informed to the track list dialog fragment to update the screen.
         * @param view : variable to hold view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int position = getAdapterPosition();
            if (position != MediaConstants.INVALID_POSITION
                    && mBrowseList != null && mBrowseList.size() > position) {
                BrowseListItem browseListItem = mBrowseList.get(position);
                mItemClickListener.onClickBrowseList(position, browseListItem);
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Method to set current song id.
     * @param currentSongId : current song id.
     */
    public void setCurrentSongId(int currentSongId) {
        TraceLog.entryLog();
        mCurrentSongId = currentSongId;
        notifyDataSetChanged();
        TraceLog.exitLog();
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
     * @brief  Method for updating the cursor visibility.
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
     * @brief Method to update the list changes on the adapter.
     * @param trackList : track items list.
     */
    public void updateTrackListAdapter(List<BrowseListItem> trackList) {
        TraceLog.entryLog();
        int listSize = mBrowseList.size();
        TraceLog.log(Log.INFO, TAG, "trackList.size : " + trackList.size()
                + "mBrowseList.size()" + listSize);
        mBrowseList.clear();
        mBrowseList.addAll(trackList);
        if (!mBrowseList.isEmpty()) {
            notifyItemRangeInserted(listSize, (mBrowseList.size() - listSize));
        } else {
            notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the list changes on the adapter.
     * @param trackList : track list.
     */
    public void updateTrackListAdapterForUsb(List<BrowseListItem> trackList, int start, int end) {
        TraceLog.entryLog();
        mBrowseList.clear();
        mBrowseList.addAll(trackList);
        notifyItemRangeChanged(start, end);
        TraceLog.exitLog();
    }


    /**
     * @brief  Method for getting the cursor visibility.
     * @return boolean : is cursor visible.
     */
    public boolean getCursorVisibility() {
        return mIsCursorVisible;
    }
}
