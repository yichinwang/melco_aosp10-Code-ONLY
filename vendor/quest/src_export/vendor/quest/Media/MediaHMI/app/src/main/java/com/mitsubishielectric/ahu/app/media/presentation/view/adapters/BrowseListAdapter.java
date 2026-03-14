/**
 * @file      BrowseListAdapter.java
 * @brief     Adapter class used to populate and show Browse list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Prasant Pradhan
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IBrowseListItemClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


public class BrowseListAdapter
        extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements
        FastScrollRecyclerView.SectionedAdapter {
    /**
     * Variable to store the value of the browse list view type.
     */
    private static final int VIEW_TYPE_LIST = 0;
    /**
     * Variable to store the value of the browse search list view type.
     */
    private static final int VIEW_TYPE_SEARCH = 1;

    /**
     * Variable to store the value guideline textview start with folder icon.
     */
    private static final float TEXT_VIEW_START_WITH_FOLDER_ICON = 0.1445F;

    /**
     * Variable to store the value guideline textview start without folder icon.
     */
    private static final float TEXT_VIEW_START_WITHOUT_FOLDER_ICON = 0.04819F;
    /**
     * Static final string to store name of Trace Tag.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * String array to store items of Brows list.
     */
    private static List<BrowseListItem> sBrowseList;
    /**
     * String array contains special chars.
     */
    private static String[] sSpecialCharArr = new String[]{"Æ", "æ", "Đ", "đ", "Ð", "ð", "ſ", "Ħ", "ħ",
        "Ĳ", "ĳ", "ĸ", "Ŀ", "ŀ", "Ŋ", "ŋ", "ŉ", "Ø", "Œ", "œ", "ø", "Þ", "þ", "ß", "ẞ", "Ŧ", "ŧ",
        "Ł", "ł", "ﾞ", "ﾟ", " ", "　", "Й", "й", "Ñ", "ñ"};
    /**
     * String array to contains equivalent char of special char.
     */
    private static String[] sNormalCharArr = new String[]{"A", "a", "D", "d", "D", "d", "f", "H", "h",
        "i", "i", "k", "L", "l", "N", "n", "n", "O", "O", "o", "o", "P", "p", "ss", "SS", "T", "t",
        "L", "l", "", "", " ", "　", "Й", "й", "Ñ", "ñ"};
    /**
     * Stores the item click listener object.
     */
    private IBrowseListItemClickListener mItemListener;
    /**
     * String to store search keyword
     */
    @Nullable private String mSearchKeyword;
    /**
     * Variable to store current song id.
     */
    private int mCurrentSongId;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;
    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = Boolean.FALSE;
    /**
     * Variable to store divider margin.
     */
    private int mDividerHeight;
    /**
     * Variable  store current state of the object
     */
    private Context mContext;
    /**
     * Variable  store enabled color
     */
    private int mColorEnabled;
    /**
     * Variable  store disabled color
     */
    private int mColorDisabled;
    /**
     * Variable  store formatted string
     */
    private String mFormattedString;
    /**
     * Variable  store loading string
     */
    private String mLoadingText;
    /**
     * Variable to check if list type is search
     */
    private boolean mIsSearchList = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mIsEightPointFour;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mIsTenPointOneL;

    /**
     * Member variable to store position of current highlighted items
     */
    private int mItemPosition = Constants.DEFAULT_INT_VALUE_ZERO;

    /**
     * Variable  store current browse category.
     */
    private int mCurrentBrowseCategory;

    /**
     * Variable to store seek bar background.
     */
    private int mColorSeekBarBackground;

    /**
     * @brief Constructor class.
     * @param browseList : Pass the Browse list array into the constructor.
     * @param listener : Pass the list item click listener to constructor.
     */
    public BrowseListAdapter(Context context, List<BrowseListItem> browseList,
                             IBrowseListItemClickListener listener) {
        TraceLog.entryLog();
        mContext = context;
        mIsEightPointFour = MediaUtils.isEightPointFour(mContext);
        mIsTenPointOneL = MediaUtils.isTenPointOneL(mContext);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        sBrowseList = new ArrayList<>();
        sBrowseList.addAll(browseList);
        mItemListener = listener;
        //Display image from external apk
        try {
            mColorEnabled = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_list_item_fg_text_color_1);
            mColorDisabled = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1);
            mFormattedString = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_browse_search_item_title_text);
            mLoadingText = MediaUtils.getStringResource(context,
                    hmi.common.resources.R.string.media_textview_list_loading_text);
            mColorSeekBarBackground = ContextCompat.getColor(mContext, R.color.seek_bar_background);
        } catch (NoSuchFieldError suchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION,
                    suchFieldError);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new Browse list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return BrowseListViewHolder : Returns a new BrowseListViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        RecyclerView.ViewHolder viewHolder;

        mDividerHeight = mContext.getResources().getDimensionPixelSize(R.dimen.list_item_divider_height);
        if (viewType == VIEW_TYPE_LIST) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_browse_list,
                    parent, false);
            viewHolder = new BrowseListViewHolder(view, view.getContext());
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_browse_search,
                    parent, false);
            viewHolder = new BrowseListSearchViewHolder(view);
        }
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Called to display the data in the Browse list item.
     * @param viewHolder : Instance of the Browse for the corresponding list item.
     * @param adapterPosition : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int adapterPosition) {
        mItemPosition = adapterPosition;
        viewHolder.itemView.setTag(adapterPosition);
        if (viewHolder instanceof  BrowseListViewHolder) {
            int position = adapterPosition;
            if (mIsSearchList) {
                position = adapterPosition - MediaConstants.INDEX_ONE;
            }
            if (position > MediaConstants.INVALID_POSITION
                    && sBrowseList != null && sBrowseList.size() > position) {
                BrowseListViewHolder holder = (BrowseListViewHolder) viewHolder;
                holder.setPosition(position);
                BrowseListItem browseListItem = sBrowseList.get(position);
                String songId = MediaConstants.EMPTY_STRING;
                if (browseListItem != null) {
                    songId = browseListItem.getListItemId();
                }
                // This is for extracting track number from song id in case of MTP
                if ((songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER)
                        || songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_FOLDER_BROWSE))
                        && !songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_UNDERSCORE)) {
                    songId = songId.replaceAll(MediaConstants.MTP_TRACK_IDENTIFIER_REGEX, "");
                }

                holder.mTextViewBrowseListItemsName.setTextColor(mColorEnabled);
                holder.mTextViewBrowseListItemsName.setSingleLine(MediaConstants.CONST_TRUE);
                holder.mTextViewBrowseListItemsName.setEllipsize(TextUtils.TruncateAt.END);
                if (browseListItem != null) {
                    String browseListItemName = MediaUtils.getTruncatedString(browseListItem.getListItemName());
                    holder.mTextViewBrowseListItemsName.setText(browseListItemName);

                    if (sBrowseList.get(position).getItemState() == MediaConstants.BrowseListItemState.ENABLED) {
                        holder.mTextViewBrowseListItemsName.setTextColor(mColorEnabled);
                        holder.mRelativeLayoutBrowseItem.setEnabled(MediaConstants.CONST_TRUE);
                        holder.mRelativeLayoutBrowseItem.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                    } else {
                        holder.mTextViewBrowseListItemsName.setTextColor(mColorDisabled);
                        holder.mRelativeLayoutBrowseItem.setEnabled(MediaConstants.CONST_FALSE);
                        holder.mRelativeLayoutBrowseItem.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                    }
                    if (mIsSearchList) {
                        String asciiName = normalizeString(browseListItemName).toLowerCase();
                        String searchKey = mSearchKeyword.toLowerCase();
                        int startIndex = asciiName.indexOf(searchKey);
                        int endIndex = asciiName.indexOf(searchKey)
                                + mSearchKeyword.length();

                        String itemName = browseListItemName.toLowerCase();


                        if (startIndex != MediaConstants.INVALID_POSITION) {
                            if (!itemName.contains(String.valueOf(MediaConstants.SPECIAL_CHAR_BETA))) {
                                SpannableString spannableString
                                        = new SpannableString(browseListItemName);
                                spannableString.setSpan(new UnderlineSpan(),
                                        startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                holder.mTextViewBrowseListItemsName
                                        .setText(spannableString, TextView.BufferType.SPANNABLE);
                            } else {

                                int updateSindex = startIndex;
                                int updateEindex;
                                String updateItemName;

                                if (startIndex != MediaConstants.INDEX_ZERO) {

                                    //Process to find start index based on the Beta(ß) occurrence
                                    int startProcessCnt = MediaConstants.INDEX_ZERO;
                                    int sTraverseCnt = MediaConstants.INDEX_ZERO;
                                    for (int i = MediaConstants.INDEX_ZERO; i <= (startIndex); i++) {
                                        for (int j = sTraverseCnt; j <= (startIndex); j++) {
                                            if (itemName.charAt(i) == MediaConstants.SPECIAL_CHAR_BETA) {
                                                if (asciiName.charAt(j) == MediaConstants.CHAR_S
                                                        && asciiName.charAt(j + MediaConstants.INDEX_ONE)
                                                        == MediaConstants.CHAR_S
                                                        && (j + MediaConstants.INDEX_ONE) <= startIndex) {
                                                    sTraverseCnt += MediaConstants.CONST_TWO;
                                                    startProcessCnt = startProcessCnt + MediaConstants.INDEX_ONE;
                                                    break;
                                                } else if (asciiName.charAt(j)
                                                        == MediaConstants.CHAR_S
                                                        && (asciiName.charAt(j + MediaConstants.INDEX_ONE)
                                                        != MediaConstants.CHAR_S)
                                                        && (j + MediaConstants.INDEX_ONE) <= startIndex) {
                                                    sTraverseCnt++;
                                                    startProcessCnt = startProcessCnt + MediaConstants.INDEX_ONE;
                                                    break;
                                                } else {
                                                    TraceLog.log(Log.INFO, TAG, "start index not calculated");
                                                }
                                            } else {
                                                sTraverseCnt++;
                                                break;
                                            }
                                        }
                                    }
                                    updateSindex = (startIndex - startProcessCnt);
                                    if ((updateSindex + mSearchKeyword.length())
                                            <= itemName.length()) {
                                        updateItemName = itemName.substring(updateSindex,
                                                updateSindex + mSearchKeyword.length());
                                    } else {
                                        updateItemName = itemName.substring(updateSindex,
                                                (updateSindex + mSearchKeyword.length()) - MediaConstants.INDEX_ONE);
                                    }
                                } else {
                                    updateItemName = itemName
                                            .substring(MediaConstants.INDEX_ZERO, mSearchKeyword.length());
                                }


                                //Process to find end index based on the Beta(ß) occurrence
                                int endProcessCnt = MediaConstants.INDEX_ZERO;
                                int eTraverseCnt = MediaConstants.INDEX_ZERO;

                                for (int i = MediaConstants.INDEX_ZERO; i < mSearchKeyword.length(); i++) {
                                    for (int j = eTraverseCnt; j < mSearchKeyword.length(); j++) {
                                        if (updateItemName.charAt(i) == MediaConstants.SPECIAL_CHAR_BETA) {
                                            if (searchKey.charAt(j)
                                                    == MediaConstants.CHAR_S
                                                    && (j + MediaConstants.INDEX_ONE) < mSearchKeyword.length()
                                                    && searchKey.charAt(j + MediaConstants.INDEX_ONE)
                                                    == MediaConstants.CHAR_S) {
                                                eTraverseCnt += MediaConstants.CONST_TWO;
                                                endProcessCnt = endProcessCnt + MediaConstants.INDEX_ONE;
                                                break;
                                            } else if (searchKey.charAt(j) == MediaConstants.CHAR_S
                                                    || ((j + MediaConstants.INDEX_ONE) < mSearchKeyword.length()
                                                    && searchKey.charAt(j + MediaConstants.INDEX_ONE)
                                                    != MediaConstants.CHAR_S)) {
                                                eTraverseCnt++;
                                                endProcessCnt = endProcessCnt + MediaConstants.INDEX_ONE;
                                                break;
                                            } else {
                                                TraceLog.log(Log.INFO, TAG, "end index not calculated");
                                            }
                                        } else {
                                            char spclChar = getSpecialChar(String.valueOf(updateItemName.charAt(i)));
                                            if (spclChar == searchKey.charAt(j)) {
                                                eTraverseCnt++;
                                                endProcessCnt = endProcessCnt + MediaConstants.INDEX_ONE;
                                                break;
                                            }
                                        }
                                    }
                                }

                                updateEindex = updateSindex + endProcessCnt;

                                SpannableString spannableString
                                        = new SpannableString(browseListItemName);
                                spannableString.setSpan(new UnderlineSpan(),
                                        updateSindex, updateEindex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                holder.mTextViewBrowseListItemsName
                                        .setText(spannableString, TextView.BufferType.SPANNABLE);
                            }
                        }
                    }
                }
                if (browseListItem != null) {
                    if (sBrowseList.get(position).getListItemNextLevelIcon()) {
                        holder.mLinearLayoutPlayArrow.setVisibility(View.VISIBLE);
                        holder.mImageViewBrowseListNextLevelIcon.setVisibility(View.VISIBLE);
                        holder.mImageViewBrowseListPlayIcon.setVisibility(View.GONE);
                        if (mIsEightPointFour || mIsTenPointOneL) {
                            if (!sBrowseList.get(position).getIsAllSong()
                                    && sBrowseList.get(position).getItemType()
                                    == Constants.FolderKind.FOLDERKIND_FOLDER) {
                                holder.mLinearLayoutFolderIcon.setVisibility(View.VISIBLE);
                                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                                        holder.mGuidelineTextViewStart.getLayoutParams();
                                params.guidePercent = TEXT_VIEW_START_WITH_FOLDER_ICON;
                                holder.mGuidelineTextViewStart.setLayoutParams(params);
                                holder.mTextViewBrowseListItemsName.setWidth((int) mContext.getResources()
                                        .getDimension(R.dimen.text_view_width_with_folder_icon));
                            } else {
                                holder.mLinearLayoutFolderIcon.setVisibility(View.GONE);
                                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                                        holder.mGuidelineTextViewStart.getLayoutParams();
                                params.guidePercent = TEXT_VIEW_START_WITHOUT_FOLDER_ICON;
                                holder.mGuidelineTextViewStart.setLayoutParams(params);
                                holder.mTextViewBrowseListItemsName.setWidth((int) mContext.getResources()
                                        .getDimension(R.dimen.text_view_width_without_folder_icon));
                            }
                        }
                    } else {
                        if (mIsEightPointFour || mIsTenPointOneL) {
                            holder.mLinearLayoutFolderIcon.setVisibility(View.GONE);
                            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                                    holder.mGuidelineTextViewStart.getLayoutParams();
                            params.guidePercent = TEXT_VIEW_START_WITHOUT_FOLDER_ICON;
                            holder.mGuidelineTextViewStart.setLayoutParams(params);
                            holder.mTextViewBrowseListItemsName.setWidth((int) mContext.getResources()
                                    .getDimension(R.dimen.text_view_width_without_next_icon));
                        }
                        if (songId.equals(String.valueOf(mCurrentSongId))
                                && mItemListener.isCurrentPlayingList()) {
                            holder.mLinearLayoutPlayArrow.setVisibility(View.VISIBLE);
                            holder.mImageViewBrowseListPlayIcon.setVisibility(View.VISIBLE);
                            holder.mImageViewBrowseListNextLevelIcon.setVisibility(View.GONE);
                        } else {
                            holder.mLinearLayoutPlayArrow.setVisibility(View.GONE);
                            holder.mImageViewBrowseListPlayIcon.setVisibility(View.GONE);
                            holder.mImageViewBrowseListNextLevelIcon.setVisibility(View.GONE);

                        }
                    }
                }
                holder.updateTuneKnob(adapterPosition, mSelectedItemPosition, mIsCursorVisible);
            }
        } else if (viewHolder instanceof  BrowseListSearchViewHolder) {
            BrowseListSearchViewHolder holder = (BrowseListSearchViewHolder) viewHolder;
            if (!TextUtils.isEmpty(mFormattedString)) {
                String searchKeyWord = MediaConstants.EMPTY_STRING;
                if (mIsSearchList) {
                    searchKeyWord = mSearchKeyword;
                }
                holder.mTextViewBrowseListItemsName.setText(String.format(mFormattedString,
                        MediaUtils.unicodeWrap(searchKeyWord)));
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Not an instance of viewholder");
        }
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        int browseListSize = MediaConstants.CONST_ZERO;
        if (sBrowseList != null) {
            browseListSize = sBrowseList.size();
        }
        //Logic to add item on top search result
        if (browseListSize != MediaConstants.CONST_ZERO
                && mIsSearchList) {
            browseListSize = browseListSize + MediaConstants.CONST_ONE;
        }
        return browseListSize;
    }

    /**
     * @brief Method to identify the view type of the depending on the position.
     * @param position : position of the viewHolder.
     * @return Integer : {@link #VIEW_TYPE_LIST} for noraml case else {@link #VIEW_TYPE_SEARCH}
     */
    @Override
    public int getItemViewType(int position) {
        int viewType = VIEW_TYPE_LIST;
        if (position == MediaConstants.CONST_ZERO) {
            if (mIsSearchList) {
                viewType = VIEW_TYPE_SEARCH;
            }
        }
        return viewType;
    }

    /**
     * @brief Function which returns the section name from browse list.
     * @param position : position on the list.
     * @return String : Returns the section name.
     */
    @Nullable
    @Override
    public String getSectionName(int position) {
        TraceLog.entryLog();
        String sectionName = null;
        if (sBrowseList != null && sBrowseList.size() > position) {
            String itemName = sBrowseList.get(position).getListItemName();
            if (itemName != null && !TextUtils.isEmpty(itemName)) {
                // To avoid prefix The from Artist name
                if (mCurrentBrowseCategory == Constants.BrowseCategory.BROWSE_ARTIST
                        && itemName.startsWith(MediaConstants.STRING_THE)
                        && itemName.length() > MediaConstants.CONST_FOUR) {
                    sectionName = String.valueOf(itemName.charAt(MediaConstants.CONST_FOUR));
                    TraceLog.log(Log.INFO, TAG, "Artist Name Starts With Prefix The :"
                            + itemName + " sectionName: " + sectionName);
                } else {
                    sectionName = String.valueOf(itemName.charAt(MediaConstants.INDEX_ZERO));
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getSectionName sBrowseList is null or empty");
        }
        TraceLog.log(Log.INFO, TAG, "getSectionName: " + sectionName);
        TraceLog.exitLog();
        return sectionName;
    }

    /**
     * @brief This is the view holder class for paired Browse list.
     */
    public class BrowseListViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener {
        /**
         * TextView to text of browse list item.
         */
        private final TextView mTextViewBrowseListItemsName;
        /**
         * ImageView to keep the next icon image of browse list item.
         */
        private final ImageView mImageViewBrowseListNextLevelIcon;
        /**
         * ImageView to keep the play icon image of browse list item.
         */
        private final ImageView mImageViewBrowseListPlayIcon;
        /**
         * RelativeLayout to keep the browse list item.
         */
        private final RelativeLayout mRelativeLayoutBrowseItem;
        /**
         * LinearLayout to keep the play button and next level indicator
         */
        private final LinearLayout mLinearLayoutPlayArrow;
        /**
         * LinearLayout to keep the folder icon
         */
        private final LinearLayout mLinearLayoutFolderIcon;
        /**
         * Variable to keep the current context.
         */
        private Context mContext;
        /**
         * Variable to store current item position of the view holder.
         */
        private  int mPosition = MediaConstants.INVALID_POSITION;
        /**
         * Variable to keep guideline horizontal.
         */
        private Guideline mGuidelineTextViewStart;
        /**
         * @brief Method of create the view of list.
         * @param view : current view.
         */

        public BrowseListViewHolder(View view, Context context) {
            super(view);
            TraceLog.entryLog();
            mTextViewBrowseListItemsName = view.findViewById(R.id.text_view_item_name);
            mRelativeLayoutBrowseItem = view.findViewById(R.id.layout_browse_item);
            mLinearLayoutPlayArrow = view.findViewById(R.id.layout_arrow_play);
            mImageViewBrowseListNextLevelIcon = view
                    .findViewById(R.id.image_view_item_next_level_icon);
            mImageViewBrowseListPlayIcon = view
                    .findViewById(R.id.image_view_item_play_icon);
            mLinearLayoutFolderIcon = view
                    .findViewById(R.id.layout_folder_icon);
            mContext = view.getContext();
            mRelativeLayoutBrowseItem.setOnClickListener(BrowseListViewHolder.this);

            // setting the text from common control.
            mTextViewBrowseListItemsName.setText(mLoadingText);
            setRootView(mRelativeLayoutBrowseItem);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mGuidelineTextViewStart = view.findViewById(R.id.guideline_text_view_item_name);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set the current position of the view holder.
         * @param position : position of the view holder
         */
        public void setPosition(int position) {
            mPosition = position;
        }

        /**
         * @brief Method to handle Browse list function item clicks. On clicking the Browse list.
         *        item, it will be informed to the BrowseList fragment to update the screen.
         * @param view : variable to hold view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            int position = mPosition;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_ADAPTER_ON_CLICK_ADAPTER_POS, position);
            if (position >= MediaConstants.INDEX_ZERO && position < sBrowseList.size()) {
                BrowseListItem browseListItem = sBrowseList.get(position);
                mItemListener.onClickBrowseList(position, browseListItem);
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid position : " + position);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief View holder class for browse search list
     */
    class BrowseListSearchViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * TextView to text of browse list search item.
         */
        private final TextView mTextViewBrowseListItemsName;
        /**
         * TextView to show the search clear button.
         */
        private final TextView mClearSearchButton;

        /**
         * @brief Method of create the view of list.
         * @param itemView : current view.
         */
        BrowseListSearchViewHolder(View itemView) {
            super(itemView);
            mTextViewBrowseListItemsName = itemView.findViewById(R.id.text_view_item_name);
            mClearSearchButton = itemView.findViewById(R.id.text_view_item_clear_icon);
            mClearSearchButton.setOnClickListener(BrowseListSearchViewHolder.this);
            ((ViewGroup) itemView).setAddStatesFromChildren(false);
        }

        /**
         * @brief Called when a view has been clicked.
         * @param v The view that was clicked.
         */
        @Override
        public void onClick(View v) {
            TraceLog.entryLog();
            if (mItemListener != null) {
                mItemListener.clearSearch();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to update the list changes on the adapter.
     * @param browseList : browse items list.
     */
    public void updateBrowseListAdapter(List<BrowseListItem> browseList) {
        TraceLog.entryLog();
        int listSize = sBrowseList.size();
        TraceLog.log(Log.INFO, TAG, "trackList.size : " + browseList.size()
                + "sBrowseList.size()" + listSize);
        sBrowseList.clear();
        sBrowseList.addAll(browseList);
        notifyItemRangeInserted(listSize, (sBrowseList.size() - listSize));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the list changes on the adapter.
     * @param browseList : browse items list.
     */
    public void updateBrowseListAdapterForUsb(List<BrowseListItem> browseList, int start, int end) {
        TraceLog.entryLog();
        sBrowseList.clear();
        sBrowseList.addAll(browseList);
        notifyItemRangeChanged(start, end);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update search keyword.
     * @param searchKeyword : searched keyword
     */
    public void setSearchKeyword(String searchKeyword) {
        TraceLog.entryLog();
        mSearchKeyword = searchKeyword;
        if (!TextUtils.isEmpty(mSearchKeyword)) {
            mIsSearchList = true;
        } else {
            mIsSearchList = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current song id.
     * @param currentSongId : current song id.
     */
    public void setCurrentSongId(int currentSongId) {
        TraceLog.entryLog();
        mCurrentSongId = currentSongId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current browse category
     * @param currentBrowseCategory current browse category
     */
    public void setCurrentBrowseCategory(int currentBrowseCategory) {
        TraceLog.entryLog();
        mCurrentBrowseCategory = currentBrowseCategory;
        TraceLog.entryLog();
    }

    /**
     * @brief  Method for updating the selected list item.
     * @param  position : selected list position.
     */
    public void setCursorItemPosition(int position) {
        if (!TextUtils.isEmpty(mSearchKeyword)
                && position == MediaConstants.CONST_ZERO) {
            position = MediaConstants.CONST_ONE;
        }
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
     * @brief  Method for getting the normalized string.
     * @return String : Normalized String.
     */
    public String normalizeString(String inputText) {

        String outputText = "";
        StringBuilder buf = new StringBuilder();
        for (int i = MediaConstants.INDEX_ZERO; i < inputText.length(); i++) {
            buf.setLength(MediaConstants.INDEX_ZERO);
            buf.append(outputText);
            String text = inputText.substring(i, (i + MediaConstants.INDEX_ONE));
            buf.append(normalizeChar(text));
            outputText = buf.toString();
        }

        return outputText;
    }

    /**
     * @brief  Method for getting the normalized string.
     * @return String : Normalized char.
     */
    public String normalizeChar(String inputText) {
        String outputText = "";
        boolean hasValue = false;
        for (int i = MediaConstants.INDEX_ZERO; i < sSpecialCharArr.length; i++) {
            if (inputText.equals(sSpecialCharArr[i])) {
                outputText = sNormalCharArr[i];
                hasValue = true;
                break;
            }
        }
        if (!hasValue) {
            outputText = java.text.Normalizer.normalize(inputText, java.text.Normalizer.Form.NFKD);
            if (outputText.length() > MediaConstants.INDEX_ONE) {
                outputText = outputText.substring(MediaConstants.INDEX_ZERO, MediaConstants.INDEX_ONE);
            }
        }

        return outputText;
    }

    /**
     * @brief Method to return first alphabet.
     * @return String : Letter popup text.
     */
    public String getLetterPopupText() {
        return getSectionName(mItemPosition);
    }

    /**
     * @brief  Method for getting the normalized char.
     * @return char : Normalized char.
     */
    private char getSpecialChar(String data) {
        char normalChar = data.charAt(MediaConstants.INDEX_ZERO);
        for (int i = MediaConstants.INDEX_ZERO; i < sSpecialCharArr.length; i++) {
            if (sSpecialCharArr[i].equals(data)) {
                String normalStr = sNormalCharArr[i];
                normalChar = normalStr.charAt(MediaConstants.INDEX_ZERO);
                break;
            }
        }

        return normalChar;
    }
}