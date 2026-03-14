/**
 * @file      BrowseCategoryAdapter.java
 * @brief     Adapter class used to populate and show media browse categories
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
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
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IBrowseCategoryItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief   Implementation for BrowseCategoryAdapter class.
 *          BrowseCategoryAdapter class manipulates the each browse category item.
 */
public class BrowseCategoryAdapter extends RecyclerView.Adapter<BrowseCategoryAdapter.BrowseCategoryViewHolder> {

    /**
     * Static final string to store name of Trace Tag
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String array to store items of Browse category list
     */
    private static List<Integer> sBrowseCategoryList;

    /**
     * String array to store items of Brows list
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Browse category item click listener object
     */
    private IBrowseCategoryItemClickListener mListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INDEX_ZERO;

    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = false;

    /**
     * Variable to store screen resolution for 10.1 P screen
     */
    private boolean mScreenDensityTpop = false;

    /**
     * @brief Constructor for BrowseCategoryAdapter.
     * @param context : current context.
     * @param browseCategoryList : browse category list.
     * @param listener : browse category item click listener.
     */
    public BrowseCategoryAdapter(Context context, List<Integer> browseCategoryList,
                                 IBrowseCategoryItemClickListener listener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        sBrowseCategoryList = new ArrayList<>();
        sBrowseCategoryList.addAll(browseCategoryList);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when view holder created.
     * @param parent : Parent view group.
     * @param viewType : View type of the item.
     * @return BrowseCategoryViewHolder : Returns a new BrowseCategoryViewHolder.
     */
    @NonNull
    @Override
    public BrowseCategoryAdapter.BrowseCategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_browse_category, parent, false);
        TraceLog.exitLog();
        return new BrowseCategoryAdapter.BrowseCategoryViewHolder(view);
    }

    /**
     * @brief Called to display the data in the browse category.
     * @param holder : Instance of the Browse for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull BrowseCategoryAdapter.BrowseCategoryViewHolder holder, int position) {
        TraceLog.entryLog();
        if (!sBrowseCategoryList.isEmpty()) {
            Drawable browseCategoryIcon = getBrowseCategoryIcon(sBrowseCategoryList.get(position));
            if (browseCategoryIcon != null) {
                holder.mBrowseCategoryIcon.setImageDrawable(browseCategoryIcon);
            }
            String browseCategoryText = getBrowseCategoryText(sBrowseCategoryList.get(position));
            holder.mBrowseCategoryTitle.setText(browseCategoryText);
            // Checking selected item for highlighting
            holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsCursorVisible);
            TraceLog.log(Log.INFO, TAG, "Browsing category added :" + sBrowseCategoryList.get(position));
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_ADAPTER_NO_ITMS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int browseListSize = MediaConstants.CONST_ZERO;
        if (sBrowseCategoryList != null) {
            browseListSize = sBrowseCategoryList.size();
        }
        TraceLog.exitLog();
        return browseListSize;
    }

    /**
     * @brief  Method to get browse Category icon.
     * @param  browseCategory : Browse Category.
     * @return drawable : Icon.
     */
    private Drawable getBrowseCategoryIcon(int browseCategory) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseCategory : " + browseCategory);
        Drawable drawable;
        switch (browseCategory) {
            case Constants.BrowseCategory.BROWSE_TRACKS:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_64);
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_song_64);
                break;
            case Constants.BrowseCategory.BROWSE_ARTIST:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_profile_64);
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_album_64);
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_genre_64);
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_folder_64);
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_playlist_64);
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_podcast_64);
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_audiobook_64);
                break;
            default:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_64);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_ADAPTER_ICON_INVALD_CAT);
                break;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief  Method to get browse Category text.
     * @param  browseCategory : BrowseCategory.
     * @return string : Browse category text.
     */
    private String getBrowseCategoryText(int browseCategory) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseCategory : " + browseCategory);
        String browseCategoryText;
        switch (browseCategory) {
            case Constants.BrowseCategory.BROWSE_TRACKS:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_tracks);
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_songs);
                break;
            case Constants.BrowseCategory.BROWSE_ARTIST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_artist);
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_album);
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_genre);
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_folder);
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_playlist);
                break;
            case Constants.BrowseCategory.BROWSE_COMPOSER:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_composer);
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_audiobook);
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_podcast);
                break;
            case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                browseCategoryText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_category_musicradio);
                break;
            default:
                browseCategoryText = null;
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_ADAPTER_TEXT_INVALD_CAT);
                break;
        }
        TraceLog.exitLog();
        return browseCategoryText;
    }

    /**
     * @brief BrowseCategoryViewHolder implementation
     */
    public class BrowseCategoryViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * TextView to keep the browse category title
         */
        private TextView mBrowseCategoryTitle;

        /**
         * ImageView to keep the browse category icon
         */
        private ImageView mBrowseCategoryIcon;

        /**
         * RelativeLayout to keep the browse list item
         */
        private RelativeLayout mBrowseCategoryItemLayout;

        /**
         * Constraint to keep the browse list item
         */
        private ConstraintLayout mBrowseCategoryConstraintItemLayout;

        /**
         * @brief Constructor for BrowseCategoryViewHolder.
         * @param itemView : View holder view.
         */
        public BrowseCategoryViewHolder(View itemView) {
            super(itemView);
            TraceLog.entryLog();
            mBrowseCategoryTitle = itemView.findViewById(R.id.browse_category_item_text_view);
            mBrowseCategoryIcon = itemView.findViewById(R.id.browse_category_item_img_view);
            mBrowseCategoryItemLayout = itemView.findViewById(R.id.browse_category_item_layout);
            mBrowseCategoryConstraintItemLayout = itemView.findViewById(R.id.ibrowse_category_item_constraint_layout);
            if (sBrowseCategoryList.size() > MediaConstants.VISIBLE_SOURCE_COUNT
                    && !mScreenDensityTpop) {
                mBrowseCategoryItemLayout.getLayoutParams().width = (int) mContext.getResources()
                        .getDimension(R.dimen.browse_category_item_width_min);
            }
            mBrowseCategoryItemLayout.setOnClickListener(BrowseCategoryViewHolder.this);
            setRootView(mBrowseCategoryConstraintItemLayout);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle Browse category item clicks,
         *        it will be informed to the BrowseCategory fragment to update the screen.
         * @param view : variable to hold view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int viewId = view.getId();
            if (viewId == R.id.browse_category_item_layout) {
                int position = getAdapterPosition();
                mListener.onBrowseCategoryItemClick(sBrowseCategoryList.get(position));
            }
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
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsCursorVisible;
    }

}
