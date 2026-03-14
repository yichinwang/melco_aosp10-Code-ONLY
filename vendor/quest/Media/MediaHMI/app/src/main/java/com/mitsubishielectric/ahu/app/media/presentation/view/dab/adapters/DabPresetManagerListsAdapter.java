/**
 * @file DabPresetManagerListsAdapter.java
 * @brief This file implement for binding the data in list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabPresetManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabPresetListsAdapter class.
 *        It extends RecyclerView Adapter class which is used for bind the data in list.
 */
public class DabPresetManagerListsAdapter extends RecyclerView
        .Adapter<DabPresetManagerListsAdapter.PresetViewHolder> {

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;

    /**
     * Constant for initializing the frequency value.
     */
    private static final String CONST_EMPTY_STRING = "";

    /**
     * Constant for storing symbol.
     */
    private static final String CONST_SYMBOL = " - ";

    /**
     * Constant for storing white space symbol.
     */
    private static final String CONST_SPACE = " ";

    /**
     * Constant for storing display freq string value.
     */
    private static final String CONST_DISPLAY_FRQ = "display freq : ";

    /**
     * Constant for storing station name value.
     */
    private static final String CONST_STATION_NAME = "stationName : ";

    /**
     * Variable store object of List.
     */
    @Nullable
    private List<PresetInfo> mPresetmanagerInfoArrayList;

    /**
     * Variable is object of IRecyclerViewClickListener.
     */
    private IRecyclerViewClickListener mRecyclerViewClickListener;

    /**
     * Variable to store selected index.
     */
    private int mSelectedIndex = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Application context instance.
     */
    private final Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable for keeping instance of mDabPresetManagerFragment.
     */
    private DabPresetManagerFragment mDabPresetManagerFragment;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable to store highlight color
     */
    private int mHighlightColor;

    /**
     * Variable to store enabled text color.
     */
    private int mEnabledTextColor;

    /**
     * Variable to store Hold to save text.
     */
    private String mHoldToSaveText;

    /**
     * Variable to disabled next icon drawable.
     */
    private Drawable mDrawableDisabled;

    /**
     * Variable to store cursor visiblity.
     */
    private boolean mIsCursorVisible = false;

    /**
     * @brief Constructor of DabPresetListAdapter.
     * @param context : Application context.
     * @param dabPresetManagerFragment : Object of DabPresetManagerFragment.
     * @param managerInfoArrayList : List of preset info.
     */
    public DabPresetManagerListsAdapter(Context context,
                                        DabPresetManagerFragment dabPresetManagerFragment,
                                        List<PresetInfo> managerInfoArrayList,
                                        IRecyclerViewClickListener clickListener) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mDabPresetManagerFragment = dabPresetManagerFragment;
        mPresetmanagerInfoArrayList = ((List) ((ArrayList) managerInfoArrayList).clone());
        mRecyclerViewClickListener = clickListener;
        mHighlightColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mEnabledTextColor = MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mHoldToSaveText = MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_hold_to_save);
        // Display trash-disabled image from external apk
        mDrawableDisabled = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_delete_disabled_64);
    }

    /**
     * @brief Method to create view list.
     * @param  parent : Which is contain items.
     * @param  viewType : Indicate which type of viewholder need show.
     * @return PresetViewHolder : The viewholder class object.
     */
    @NonNull
    @Override
    public PresetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemview = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dab_preset_manager_list_item, parent, false);
        return new PresetViewHolder(itemview, mRecyclerViewClickListener);

    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder : Object of ScanViewHolder.
     * @param position : Item position.
     */
    @Override
    public void onBindViewHolder(@NonNull PresetViewHolder holder, int position) {
        TraceLog.entryLog();
        holder.setIsRecyclable(false);
        if (mPresetmanagerInfoArrayList != null) {
            String presetIndex = String.valueOf(mPresetmanagerInfoArrayList
                    .get(position).getPresetIndex());

            //Binds the item to the view
            bindViews(holder, position, presetIndex);

            //Highlights the selected active frequency
            highlightSelectedActiveFrequency(holder, position);

            //Checking the selected item for highlighting
            highlightingSelectedItem(holder, position);

        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mPresetmanagerInfoArrayList");
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                    "PresetmanagerInfoArrayList null");
        }
        // Checking selected item for highlighting
        holder.updateTuneKnob(position, mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for checking selected item for highlighting
     * @param holder : object of Preset view holder.
     * @param position : item position.
     */
    private void highlightingSelectedItem(PresetViewHolder holder, int position) {
        TraceLog.entryLog();
        // Checking selected item for highlighting
        if (mSelectedItemPosition == position) {
            holder.mLinearLayoutListItems.setBackgroundResource(hmi.common.resources.R.drawable.selecter_list_item);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight the selected active frequency
     * @param holder : object of Preset view holder.
     * @param position : item position.
     */
    private void highlightSelectedActiveFrequency(PresetViewHolder holder, int position) {
        TraceLog.entryLog();
        // Highlight the selected active frequency
        if (mSelectedIndex == position
                && (mPresetmanagerInfoArrayList.get(mSelectedIndex)
                .getBand() != ITEM_INVALID)) {
            holder.mTxtStationName.setTextColor(mHighlightColor);
        } else {
            holder.mTxtStationName.setTextColor(mEnabledTextColor);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind the data from list to views.
     * @param holder : object of Preset view holder.
     * @param position : item position.
     * @param presetIndex : Preset index
     */
    private void bindViews(PresetViewHolder holder, int position, String presetIndex) {
        TraceLog.entryLog();
        if (mPresetmanagerInfoArrayList.get(position).getBand() != ITEM_INVALID) {

            //Binds view with valid items
            bindViewValidItem(holder, position, presetIndex);
        } else {
            //Binds view when no item
            bindViewInvalidItem(holder, presetIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Binds view with valid items from list.
     * @param holder : object of Preset view holder.
     * @param presetIndex : Preset index
     */
    private void bindViewInvalidItem(PresetViewHolder holder, String presetIndex) {
        TraceLog.entryLog();
        String index;
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            index = MediaConstants.EMPTY_STRING;
            holder.mTvPresetItemSerialNo.setText(presetIndex);
        } else {
            index = presetIndex + CONST_SYMBOL;
        }
        holder.mTxtStationName
                .setText((index + mHoldToSaveText));
        holder.mTxtDabBand.setVisibility(View.INVISIBLE);
        holder.mImageView.setImageDrawable(mDrawableDisabled);
        holder.mLinearLayoutDelete.setTag(MediaStringConstants.DISABLED_TRASH);
        holder.mLinearLayoutDelete.setSoundEffectsEnabled(false);
        for (int childItemIndex = 0; childItemIndex < holder.mLinearLayoutChildTwo
                .getChildCount(); childItemIndex++) {
            View child = holder.mLinearLayoutChildTwo.getChildAt(childItemIndex);
            child.setEnabled(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Binds view when no item from list.
     * @param holder : object of Preset view holder.
     * @param presetIndex : Preset index
     */
    private void bindViewValidItem(PresetViewHolder holder, int position, String presetIndex) {
        TraceLog.entryLog();
        String frequency = CONST_EMPTY_STRING;
        int band = ITEM_INVALID;
        String genre = mPresetmanagerInfoArrayList.get(position).getGenreName();
        if (genre != null && !genre.isEmpty()) {
            holder.mGenreName.setVisibility(View.VISIBLE);
            holder.mGenreName.setText(MediaUtils.getStringResource(mContext, genre));
        } else {
            holder.mGenreName.setVisibility(View.INVISIBLE);
        }
        if (mPresetmanagerInfoArrayList.get(position) != null) {
            band = mPresetmanagerInfoArrayList.get(position).getBand();
        }
        if (mPresetmanagerInfoArrayList.get(position).getBand()
                == Constants.SourceType.RADIO_FM) {
            frequency = String.valueOf(RadioUtils.getFreqForPresetInfo(
                    mPresetmanagerInfoArrayList.get(position)));
        } else if (mPresetmanagerInfoArrayList.get(position).getBand()
                == Constants.SourceType.RADIO_AM) {
            frequency = String.valueOf(mPresetmanagerInfoArrayList.get(position)
                    .getFrequency());
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Event not handled ");
        }
        String index;
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            index = MediaConstants.EMPTY_STRING;
            holder.mTvPresetItemSerialNo.setText(presetIndex);
        } else {
            index = presetIndex + CONST_SYMBOL;
        }

        if (band == Constants.SourceType.DAB) {
            StationInfo stationInfo = mPresetmanagerInfoArrayList.get(position).getStationinfo();
            if (stationInfo != null && stationInfo.getDabServiceInfo() != null) {
                String serviceLabel = stationInfo.getDabServiceInfo().getLabel();
                if (serviceLabel != null) {
                    holder.mTxtStationName.setText((index + serviceLabel));
                }
            }

        } else {
            String stationName =
                    mPresetmanagerInfoArrayList.get(position).getStationName();
            if (stationName != null) {
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, CONST_DISPLAY_FRQ + frequency
                        + CONST_STATION_NAME + stationName + " " + mPresetmanagerInfoArrayList.get(position).getBand());
                mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_LISTS_ADAPTER_DISPLAY_FREQUENCY, frequency);

                mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_LISTS_ADAPTER_STATION_NAME, stationName);

                holder.mTxtStationName.setText((index + frequency)
                        .concat(CONST_SPACE + stationName));
            } else {
                holder.mTxtStationName.setText((index + frequency));
            }
        }

        if (mPresetmanagerInfoArrayList.get(position).getBand()
                == Constants.SourceType.RADIO_AM) {
            holder.mTxtDabBand.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_text_am));
        } else if (mPresetmanagerInfoArrayList.get(position).getBand()
                == Constants.SourceType.DAB) {
            holder.mTxtDabBand.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.radio_dab_textview_src));
        } else {
            holder.mTxtDabBand.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_text_fm));
        }
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "band name :  "
                + mPresetmanagerInfoArrayList.get(position).getBand());
        TraceLog.exitLog();
    }

    /**
     * @brief Return the list item total count.
     * @return int : Array size.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPresetmanagerInfoArrayList.size();
    }

    /**
     * @brief Method for notifying preset list change.
     */
    public void notifyDataOnDelete(List<PresetInfo> presetList) {
        TraceLog.entryLog();
        this.mPresetmanagerInfoArrayList = ((List) ((ArrayList) presetList).clone());
        notifyDataSetChanged();
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "notifyDataOnDelete");
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying preset list change.
     * @param presetList : List holding preset items.
     */
    public void notifyDataOnWidgetClick(List<PresetInfo> presetList) {
        TraceLog.entryLog();
        this.mPresetmanagerInfoArrayList = ((List) ((ArrayList) presetList).clone());
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Inner class which is used for make item view holder.
     */
    public class PresetViewHolder extends CommonRecyclerViewHolder implements
            View.OnLongClickListener, View.OnClickListener, View.OnTouchListener {

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtStationName;

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtDabBand;

        /**
         * Variable to store object of Textview
         */
        private TextView mTvPresetItemSerialNo;

        /**
         * Variable store object of LinearLayout.
         */
        private LinearLayout mLinearLayoutChildTwo;

        /**
         * Variable store object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mClickListener;

        /**
         * Variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutListItems;

        /**
         * Variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutDelete;

        /**
         * Variable to store reference of Linearlayout
         */
        private LinearLayout mLinearLayoutDeleteContainer;

        /**
         * Variable store object of ImageView.
         */
        private ImageView mImageView;

        /**
         * Variable store object of TextView.
         */
        private TextView mGenreName;

        /**
         * @brief Constructor of ScanViewHolder.
         * @param itemView : Object of View.
         * @param dabBrowsePmListFragment : Is object of FragmentActivity.
         */
        public PresetViewHolder(View itemView,
                                IRecyclerViewClickListener dabBrowsePmListFragment) {
            super(itemView);
            TraceLog.entryLog();
            this.mClickListener = dabBrowsePmListFragment;
            // LinearLayout widget initialization
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_pm_list_items_info);
            mLinearLayoutChildTwo = itemView.findViewById(R.id.linear_layout_child_two);
            mLinearLayoutDelete =  itemView.findViewById(R.id.linear_layout_delete_container);

            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mLinearLayoutDeleteContainer = itemView.findViewById(R.id.linear_layout_delete_container);
            }
            // TextView widget initialization
            mTxtStationName = itemView.findViewById(R.id.txt_station_name);
            mTxtDabBand = itemView.findViewById(R.id.txt_category_name);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mTvPresetItemSerialNo = itemView.findViewById(R.id.tv_preset_item_serial_no);
            }
            // ImageView widget initialization
            mImageView = itemView.findViewById(R.id.image_view_trash);
            mGenreName = itemView.findViewById(R.id.text_view_genre_name);
            mTxtStationName.setText(mHoldToSaveText);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mLinearLayoutDeleteContainer.setOnClickListener(PresetViewHolder.this);
            } else {
                mLinearLayoutDelete.setOnClickListener(PresetViewHolder.this);
            }
            mLinearLayoutListItems.setOnLongClickListener(PresetViewHolder.this);
            mLinearLayoutListItems.setOnClickListener(PresetViewHolder.this);
            mLinearLayoutListItems.setOnTouchListener(PresetViewHolder.this);
            setRootView(mLinearLayoutListItems);
            TraceLog.exitLog();
        }

        /**
         * @brief Click long press event.
         * @param  view : Which is indicate the long lick item view.
         * @return boolean : True means that the event is consumed.
         */
        @Override
        public boolean onLongClick(View view) {
            TraceLog.entryLog();
            mClickListener.onLongClick(view, getAdapterPosition());
            mSelectedIndex = getAdapterPosition();
            if (mPresetmanagerInfoArrayList.get(mSelectedIndex).getBand() != ITEM_INVALID) {
                mDabPresetManagerFragment.setHighlightedIndex(mSelectedIndex);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_LISTS_ADAPTER_SELECTED_INDEX_EMPTY);
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Selected index is empty");
            }
            TraceLog.exitLog();
            return true;
        }

        /**
         * @brief Click event.
         * @param view : Which is indicate the click item view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (view.getId() == R.id.linear_layout_delete_container
                    || view.getId() == R.id.image_view_trash) {
                mClickListener.onClick(view, getAdapterPosition());
                mSelectedIndex = getAdapterPosition();
                updateSelectedListItem(MediaConstants.INVALID_POSITION);
            } else {
                mClickListener.onClick(view, getAdapterPosition());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Touch event listener for recycler adapter.
         * @param  view : Which is indicate the click item view.
         * @param  motionEvent : It will tell the motion of touch.
         * @return boolean : Status of receiving rest of the events.
         */
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            int invalidItemSize = MediaConstants.CONST_ZERO;
            if (mPresetmanagerInfoArrayList != null) {
                for (int index = MediaConstants.INDEX_ZERO; index < mPresetmanagerInfoArrayList.size(); index++) {
                    if (mPresetmanagerInfoArrayList.get(index) != null
                            && mPresetmanagerInfoArrayList.get(index).getBand() == ITEM_INVALID) {
                        invalidItemSize = invalidItemSize + MediaConstants.DIGIT_ONE;
                    }
                }
            }
            if (mPresetmanagerInfoArrayList != null && invalidItemSize == mPresetmanagerInfoArrayList.size()) {
                view.setSoundEffectsEnabled(false);
            } else {
                view.setSoundEffectsEnabled(true);
            }
            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                mClickListener.onTouch(mSelectedItemPosition);
                updateTuneKnob(false);
            }
            TraceLog.exitLog();
            // Required only ACTION_DOWN event so returning false.
            return false;
        }
    }

    /**
     * @brief Method to set the index of highlighted item.
     * @param index : Current highlighted index.
     */
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_LISTS_ADAPTER_HIGHLIGHTED_INDEX,
                index);
        mSelectedIndex = index;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the highlighted index from Mixed preset.
     * @return int : Index of highlighted preset.
     */
    public int getHighLightedIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSelectedIndex;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : Selected list position.
     */
    public void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        notifyDataSetChanged();
        TraceLog.exitLog();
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

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : Selected item view.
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

}
