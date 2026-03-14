/**
 * @file        RadioPresetListsAdapter.java
 * @brief       This file implement for binding the data in list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharn N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPresetManagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for RadioPresetListsAdapter class.
 *        It extends RecyclerView Adapter class which is used for bind the data in list.
 */
public class RadioPresetManagerListsAdapter extends RecyclerView
        .Adapter<RadioPresetManagerListsAdapter.PresetViewHolder> {

    /**
     * Tag for class name.
     */
    private static final String TAG = RadioPresetManagerListsAdapter.class.getSimpleName();

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;
    /**
     * Variable to store screen resolution for 7inch screen
     */
    private final boolean mIsSevenInch;
    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private final boolean mIsTenPointTwoFive;

    /**
     * Variable store object of List.
     */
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
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible = MediaConstants.CONST_FALSE;

    /**
     * Application context instance.
     */
    private final Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable for keeping instance of mRadioPresetManagerFragment.
     */
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable  store enabled color
     */
    private int mColorEnabled;

    /**
     * Variable to store hold to save text
     */
    private String mHoldToSave;

    /**
     * Variable  store highlight color
     */
    private int mHighlightColor;

    /**
     * Handler for touch event.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mIsTenPointOneP;

    /**
     * Variable to store the list scroll status.
     */
    private boolean mIsScrollStatus = true;

    /**
     * Variable to store the instance of RecyclerView.
     */
    private FastScrollRecyclerView mRecyclerView;

    /**
     * @brief Constructor of RadioPresetListAdapter.
     * @param context : Application context.
     * @param radioPresetManagerFragment : Object of RadioPresetManagerFragment.
     * @param managerInfoArrayList : List of preset info.
     */
    public RadioPresetManagerListsAdapter(Context context,
                                          RadioPresetManagerFragment radioPresetManagerFragment,
                                          List<PresetInfo> managerInfoArrayList,
                                          IRecyclerViewClickListener clickListener) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mRadioPresetManagerFragment = radioPresetManagerFragment;
        mPresetmanagerInfoArrayList = ((List) ((ArrayList) managerInfoArrayList).clone());
        mRecyclerViewClickListener = clickListener;
        mColorEnabled = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_fg_text_color_1);
        mHighlightColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_list_item_selected_fg_text_color_1);
        mHoldToSave = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_hold_to_save);

        mIsSevenInch = MediaUtils.isSeven(mContext);
        mIsTenPointTwoFive = MediaUtils.isTenPointTwoFive(mContext);
        mIsTenPointOneP = MediaUtils.isTenPointOneP(mContext);

    }

    /**
     * @brief  method to create view list.
     * @param  parent : which is contain items.
     * @param  viewType : indicate which type of viewholder need show.
     * @return PresetViewHolder : the viewholder class object.
     */
    @NonNull
    @Override
    public PresetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemview = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.radio_preset_manager_list_item, parent, false);
        return new PresetViewHolder(itemview, mRecyclerViewClickListener);
    }

    /**
     * @brief Method to bind the data from list to widgets.
     * @param holder : object of ScanViewHolder.
     * @param position : item position.
     */
    @Override
    public void onBindViewHolder(@NonNull PresetViewHolder holder, int position) {

        if (mPresetmanagerInfoArrayList != null) {
            holder.mRelativeLayout.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
            PresetInfo presetInfo = mPresetmanagerInfoArrayList.get(position);
            String presetIndex = String.valueOf(presetInfo.getPresetIndex());
            if (presetInfo.getSourceType() == SiriusxmConstants
                    .PRESET_SOURCE_SIRIUS) {
                holder.mTxtRadioGenre.setVisibility(View.GONE);
                holder.mEmptyPresetText.setVisibility(View.GONE);
                holder.mLinearLayoutParent.setSoundEffectsEnabled(false);
                holder.mLinearLayoutListItems.setSoundEffectsEnabled(false);
                holder.mLinearLayoutParent.setSelected(false);
                // inflate siriusxm contents
                holder.mTxtRadioBand.setText(MediaConstants.EMPTY_STRING);
                holder.mTxtRadioBand.setVisibility(View.GONE);
                holder.mCloseLinearLayout.setVisibility(View.VISIBLE);
                if (mIsSevenInch) {
                    Drawable drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_delete_64);
                    holder.mImageView.setImageDrawable(drawable);
                    holder.mCloseLinearLayout.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.list_item_bt_1_bg));
                }
                holder.mCloseLinearLayout.setTag(null);
                ChannelContent channelContent = presetInfo.getChannelContent();
                if (channelContent != null) {
                    String index;
                    if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                        index = MediaConstants.EMPTY_STRING;
                        holder.mTxtRadioCount.setText(presetIndex);
                    } else {
                        index = presetIndex;
                        holder.mTxtRadioCount.setVisibility(View.GONE);
                    }
                    if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                            || channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                        holder.mImageSxmIcon.setVisibility(View.GONE);
                        holder.mTxtStationName.setVisibility(View.VISIBLE);
                        Uri imageUri = null;
                        if (channelContent.getChannelLogo() != null) {
                            imageUri = Uri.parse(channelContent.getChannelLogo());
                        }
                        if (imageUri != null) {
                            holder.mImageSxmIcon.setImageURI(imageUri);
                            if (holder.mImageSxmIcon.getDrawable() == null) {
                                holder.mImageSxmIcon.setVisibility(View.GONE);
                                if (mIsSevenInch) {
                                    holder.mTxtStationName
                                            .setText(index.concat(MediaConstants.SPACE_HYPHEN_STRING
                                                    + channelContent.getChannelName()));
                                } else {
                                    holder.mTxtStationName
                                            .setText(index.concat(channelContent.getChannelName()));
                                }
                            } else {
                                if (mIsSevenInch) {
                                    holder.mTxtStationName.setText(index.concat(MediaConstants.SPACE_HYPHEN_STRING));
                                } else {
                                    holder.mTxtStationName.setVisibility(View.GONE);
                                }
                                holder.mImageSxmIcon.setVisibility(View.VISIBLE);
                            }
                        } else {
                            if (mIsSevenInch) {
                                holder.mTxtStationName
                                        .setText(index.concat(MediaConstants.SPACE_HYPHEN_STRING
                                                + channelContent.getChannelName()));
                            } else {
                                holder.mTxtStationName
                                        .setText(index.concat(channelContent.getChannelName()));
                            }
                        }
                        if (channelContent.isMature() || !SiriusxmUtils.handleTeamAndChannelAvailability(presetInfo)) {
                            holder.mLinearLayoutParent.setBackground(ContextCompat.getDrawable(mContext,
                                    hmi.common.resources.R.drawable.list_item_bg_disabled));
                            holder.mImageSxmIcon.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                            holder.mTxtStationName.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1));
                            holder.mTxtRadioBand.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_2));
                            holder.mTxtRadioCount.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1));
                            if (mSelectedIndex == position) {
                                // For removing highlight if preset item is disabled
                                mRadioPresetManagerFragment.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                            }
                        } else {
                            holder.mLinearLayoutParent.setBackground(ContextCompat.getDrawable(mContext,
                                    hmi.common.resources.R.drawable.list_item_bg));
                            holder.mImageSxmIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                            holder.mTxtStationName.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_fg_text_color_1));
                            holder.mTxtRadioBand.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_fg_text_color_2));
                            holder.mTxtRadioCount.setTextColor(MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color.color_list_item_fg_text_color_1));
                        }
                    }
                } else {
                    holder.mTxtStationName.setVisibility(View.VISIBLE);
                    holder.mTxtStationName.setText(MediaConstants.EMPTY_STRING);
                }
                if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                    holder.setCommonSelector();
                } else {
                    holder.setCommonTransparentSelector();
                }
            } else if (presetInfo.getSourceType() == SiriusxmConstants
                    .PRESET_SOURCE_RADIO) {
                holder.mEmptyPresetText.setVisibility(View.GONE);
                holder.mCloseLinearLayout.setVisibility(View.VISIBLE);
                holder.mImageSxmIcon.setVisibility(View.GONE);
                holder.mTxtStationName.setVisibility(View.VISIBLE);
                holder.mLinearLayoutParent.setSelected(false);
                if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                    Drawable drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_delete_64);
                    holder.mImageView.setImageDrawable(drawable);
                    holder.mCloseLinearLayout.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.list_item_bt_1_bg));
                }
                holder.mCloseLinearLayout.setTag(null);
                if (presetInfo.getBand() != ITEM_INVALID) {
                    String frequency = "";
                    if (presetInfo.getBand() == Constants
                            .SourceType.RADIO_FM) {
                        frequency = String.valueOf(RadioUtils.getFreqForPresetInfo(
                                presetInfo));
                    } else if (presetInfo.getBand() == Constants
                            .SourceType.RADIO_AM) {
                        frequency = String.valueOf(presetInfo
                                .getFrequency());
                    } else {
                        TraceLog.log(Log.INFO, TAG, "presetInfo not valid");
                    }

                    String stationName = MediaConstants.EMPTY_STRING;
                    String genreName;
                    if ((mIsSevenInch || mIsTenPointTwoFive) && (presetInfo.getBand() == Constants
                            .SourceType.DAB) && (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode()))) {
                        if (presetInfo.getStationShortName() != null) {
                            stationName = presetInfo.getStationShortName().trim();
                        }
                    } else {
                        if (presetInfo.getStationName() != null) {
                            stationName = presetInfo
                                    .getStationName().trim();
                        }
                    }
                    if (stationName != null) {
                        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "display freq : "
                                + frequency + "stationName : " + stationName);
                        mLogUtility.info(MediaHmiLogIds
                                .RADIO_PRESET_MANAGER_LISTS_ADAPTER_DISPLAY_FREQUENCY, frequency);

                        mLogUtility.info(MediaHmiLogIds
                                .RADIO_PRESET_MANAGER_LISTS_ADAPTER_STATION_NAME, stationName);
                    }
                    genreName = presetInfo.getGenreName();
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "display genreName : "
                            + genreName);
                    screenDensityChanged(holder, genreName, presetIndex, stationName, frequency);
                    if (presetInfo.getBand() == Constants.SourceType.RADIO_AM) {

                        if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                            holder.mTxtRadioBand.setVisibility(View.VISIBLE);
                            holder.mTxtRadioBand.setText(MediaUtils.getStringResource(
                                    mContext, hmi.common.resources.R.string.radio_amfm_textview_text_am));
                        } else {

                            holder.mTxtRadioBand.setVisibility(View.GONE);

                        }


                    } else if (presetInfo.getBand() == Constants.SourceType.DAB) {

                        if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                            holder.mTxtRadioBand.setVisibility(View.VISIBLE);
                            holder.mTxtRadioBand.setText(MediaUtils.getStringResource(
                                    mContext, hmi.common.resources.R.string.radio_dab_textview_src));
                        } else {

                            holder.mTxtRadioBand.setVisibility(View.GONE);

                        }
                    } else {

                        if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                            holder.mTxtRadioBand.setVisibility(View.VISIBLE);
                            holder.mTxtRadioBand.setText(MediaUtils.getStringResource(
                                    mContext, hmi.common.resources.R.string.radio_amfm_textview_text_fm));
                        } else {
                            holder.mTxtRadioBand.setVisibility(View.GONE);
                        }
                    }
                }

                if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                    holder.setCommonSelector();
                } else {
                    holder.setCommonTransparentSelector();
                }

            } else {
                holder.mImageSxmIcon.setVisibility(View.GONE);
                holder.mEmptyPresetText.setVisibility(View.VISIBLE);
                holder.mTxtStationName.setText(MediaConstants.EMPTY_STRING);
                if (mIsSevenInch || mIsTenPointTwoFive || mIsTenPointOneP) {
                    holder.removeSelector();
                    holder.mEmptyPresetText.setText(presetIndex.concat(" - " + mHoldToSave));
                    Drawable drawable;
                    // Display trash-disabled image from external apk
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_delete_disabled_64);
                    holder.mCloseLinearLayout.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
                    holder.mImageView.setImageDrawable(drawable);
                    holder.mCloseLinearLayout.setTag(MediaStringConstants.DISABLED_TRASH);
                    holder.mCloseLinearLayout.setSoundEffectsEnabled(false);
                } else {
                    holder.mTxtRadioCount.setVisibility(View.VISIBLE);
                    holder.setCommonTransparentSelector();
                    holder.mTxtRadioCount.setText(presetIndex);
                    holder.mEmptyPresetText.setText(mHoldToSave);
                    holder.mCloseLinearLayout.setVisibility(View.GONE);
                }
                holder.mTxtRadioGenre.setVisibility(View.GONE);
                holder.mTxtRadioBand.setVisibility(View.INVISIBLE);

                for (int childItemIndex = 0; childItemIndex < holder.mLinearLayoutChildTwo
                        .getChildCount(); childItemIndex++) {
                    View child = holder.mLinearLayoutChildTwo.getChildAt(childItemIndex);
                    child.setEnabled(true);
                }
            }
            // Highlight the selected active frequency
            if (mSelectedIndex == position
                    && (mPresetmanagerInfoArrayList.get(mSelectedIndex)
                    .getSourceType() != ITEM_INVALID)) {
                holder.mLinearLayoutParent.setSelected(true);
                holder.mTxtStationName.setTextColor(mHighlightColor);
                if (holder.mTxtRadioGenre != null) {
                    holder.mTxtRadioGenre.setTextColor(mHighlightColor);
                }
                if (holder.mTxtRadioCount != null) {
                    holder.mTxtRadioCount.setTextColor(mHighlightColor);
                }
            } else if (presetInfo.getSourceType() != SiriusxmConstants
                    .PRESET_SOURCE_SIRIUS) {
                holder.mLinearLayoutParent.setSelected(false);
                holder.mTxtStationName.setTextColor(mColorEnabled);
                if (holder.mTxtRadioGenre != null) {
                    holder.mTxtRadioGenre.setTextColor(mColorEnabled);
                }
                if (holder.mTxtRadioCount != null) {
                    holder.mTxtRadioCount.setTextColor(mColorEnabled);
                }
            } else {
                holder.mLinearLayoutParent.setSelected(false);
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Selected index not highlighted");
            }

            // Checking selected item for highlighting
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsCursorVisible);

        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mPresetmanagerInfoArrayList");
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                    "PresetmanagerInfoArrayList null");
        }
    }

    /**
     * @brief  Return the list item total count.
     * @return int : Array size.
     */
    @Override
    public int getItemCount() {
        return mPresetmanagerInfoArrayList.size();
    }

    /**
     * @brief Method for notifying preset list change.
     */
    public void notifyDataOnDelete(List<PresetInfo> presetList) {
        TraceLog.entryLog();
        this.mPresetmanagerInfoArrayList =  ((List) ((ArrayList) presetList).clone());
        TraceLog.log(Log.INFO, TAG, "on notifyDataOnDelete");
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying preset list change.
     * @param presetList : List holding preset items.
     */
    public void notifyDataOnWidgetClick(List<PresetInfo> presetList) {
        TraceLog.entryLog();
        this.mPresetmanagerInfoArrayList = ((List) ((ArrayList) presetList).clone());
        TraceLog.log(Log.INFO, TAG, "on notifyDataOnWidgetClick");
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update preset list.
     * @param presetList : List of preset contents.
     */
    public void updatePresetList(List<PresetInfo> presetList) {
        TraceLog.entryLog();
        this.mPresetmanagerInfoArrayList = ((List) ((ArrayList) presetList).clone());
        notifyDataSetChanged();
        TraceLog.log(Log.INFO, TAG, "on updatePresetList");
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
     * @brief  Method for updating the cursor visibility.
     * @param  isVisible : Cursor visibility status.
     */
    public void setCursorVisibility(boolean isVisible) {
        mIsCursorVisible = isVisible;
        notifyDataSetChanged();
    }

    /**
     * @brief Method to set the scroll status for tune scroll.
     * @param scrollStatus : Scroll status.
     */
    public void setScrollStatus(boolean scrollStatus) {
        mIsScrollStatus  = scrollStatus;
    }

    /**
     * @brief  Method to get the scroll status for tune scroll.
     * @return boolean : Returns the scroll status.
     */
    public boolean getScrollStatus() {
        return mIsScrollStatus;
    }

    /**
     * @brief  Method for updating the cursor visibility when touch any item.
     * @param  isVisible : Cursor visibility status.
     */
    public void setCursorVisibilityOnTouch(boolean isVisible) {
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
        return mIsCursorVisible;
    }

    /**
     * @brief Method to store the instance of Recycler view.
     * @param mRecyclerViewPresetList : Instance of Recycler view.
     */
    public void setRecyclerView(FastScrollRecyclerView mRecyclerViewPresetList) {
        mRecyclerView = mRecyclerViewPresetList;
    }

    /**
     * @brief inner class which is used for make item view holder.
     */
    public class PresetViewHolder extends CommonRecyclerViewHolder implements
            View.OnClickListener {

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtStationName;

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtRadioBand;

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtRadioCount;

        /**
         * Variable store object of TextView.
         */
        private TextView mTxtRadioGenre;

        /**
         * Variable store object of TextView.
         */
        private TextView mEmptyPresetText;

        /**
         * Variable store object of LinearLayout.
         */
        private RelativeLayout mLinearLayoutChildTwo;

        /**
         * Variable store object of IRecyclerViewClickListener.
         */
        private IRecyclerViewClickListener mClickListener;

        /**
         * variable of parent LinearLayout.
         */
        private LinearLayout mLinearLayoutListItems;

        /**
         * Variable to store Parent View.
         */
        private LinearLayout mLinearLayoutParent;

        /**
         * Variable store object of ImageView.
         */
        private ImageView mImageView;

        /**
         * Variable to store siriusxm channel logo.
         */
        private ImageView mImageSxmIcon;

        /**
         * Variable to store layout of text content.
         */
        private RelativeLayout mRelativeLayout;

        /**
         * Variable to store layout of text content.
         */
        private LinearLayout mCloseLinearLayout;

        /**
         * Variable to store parent constraint layout.
         */
        private ConstraintLayout mConstraintLayoutParent;

        /**
         * @brief constructor of ScanViewHolder.
         * @param itemView : object of View.
         * @param radioBrowsePmListFragment : is object of FragmentActivity.
         */

        public PresetViewHolder(View itemView,
                                IRecyclerViewClickListener radioBrowsePmListFragment) {
            super(itemView);
            TraceLog.entryLog();
            this.mClickListener = radioBrowsePmListFragment;
            //ConstraintLayout parent initialization
            mConstraintLayoutParent = itemView.findViewById(R.id.constraint_layout_parent);
            // LinearLayout widget initialization
            mLinearLayoutParent = itemView.findViewById(R.id.linear_layout_parent_view);
            mLinearLayoutListItems = itemView.findViewById(R.id.linear_layout_parent);
            mLinearLayoutChildTwo = itemView.findViewById(R.id.linear_layout_child_two);
            // TextView widget initialization
            mTxtStationName = itemView.findViewById(R.id.text_station_name);
            mTxtRadioBand = itemView.findViewById(R.id.text_radio_band);
            mTxtRadioCount = itemView.findViewById(R.id.pm_list_item_count_text);
            mTxtRadioGenre = itemView.findViewById(R.id.text_radio_genre_name);
            mEmptyPresetText = itemView.findViewById(R.id.textview_empty_preset);
            // ImageView widget initialization
            mImageView = itemView.findViewById(R.id.image_view_trash);
            mImageSxmIcon = itemView.findViewById(R.id.image_sxm_icon);
            mRelativeLayout = itemView.findViewById(R.id.linear_layout_pm_list_items_info);
            mCloseLinearLayout = itemView.findViewById(R.id.preset_list_close_layout);
            mEmptyPresetText.setText(mHoldToSave);
            mCloseLinearLayout.setOnClickListener(PresetViewHolder.this);
            mLinearLayoutParent.setOnClickListener(PresetViewHolder.this);
            mLinearLayoutParent.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onItemClickAction(view, event);
                }
            });
            mLinearLayoutListItems.setOnClickListener(PresetViewHolder.this);
            mLinearLayoutListItems.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onItemClickAction(view, event);
                }
            });
            mLinearLayoutParent.setSoundEffectsEnabled(false);
            mLinearLayoutListItems.setSoundEffectsEnabled(false);
            setRootView(mConstraintLayoutParent);
            TraceLog.exitLog();
        }

        /**
         * @brief click event.
         * @param view : which is indicate the click item view.
         */
        @Override
        public void onClick(View view) {
            if (view.getId() == R.id.preset_list_close_layout) {
                int adapterPosition = getAdapterPosition();
                if (adapterPosition != SiriusxmConstants.INVALID_VALUE
                        && mPresetmanagerInfoArrayList.get(adapterPosition).getSourceType()
                        != SiriusxmConstants.INVALID_VALUE) {
                    updateSelectedListItem(MediaConstants.INVALID_POSITION);
                }
                mClickListener.onClick(view, adapterPosition);
            } else {
                mClickListener.onClick(view, getAdapterPosition());
            }
        }

        /**
         * @brief  Touch event listener for recycler adapter.
         * @param  view        : Indicate the click item view.
         * @param  motionEvent : Motion of touch.
         */
        private void onItemClickAction(View view, MotionEvent motionEvent) {
            TraceLog.entryLog();
            final Runnable mAction = () -> {
                mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_ON_LONG_PRESS);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Preset manager long press");
                mIsCursorVisible = false;
                mClickListener.onLongClick(view, getAdapterPosition());
                mSelectedIndex = getAdapterPosition();
                if (mPresetmanagerInfoArrayList.get(mSelectedIndex).getBand() != ITEM_INVALID) {
                    mRadioPresetManagerFragment.setHighlightedIndex(mSelectedIndex);
                } else {
                    mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_LISTS_ADAPTER_SELECTED_INDEX_EMPTY);
                }
            };
            int invalidItemSize = MediaConstants.CONST_ZERO;
            for (int index = MediaConstants.INDEX_ZERO; index < mPresetmanagerInfoArrayList.size(); index++) {
                if (mPresetmanagerInfoArrayList.get(index).getBand() == ITEM_INVALID) {
                    invalidItemSize = invalidItemSize + MediaConstants.DIGIT_ONE;
                }
            }
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH_ACTION,
                    motionEvent.getAction());
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Preset Manager touch action "
                    + motionEvent.getAction());
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH_ADAPTER,
                    new Integer[]{motionEvent.getAction(), mSelectedItemPosition,
                            MediaUtils.booleanToInt(getCursorVisibility())});

            switch (motionEvent.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    setScrollStatus(false);
                    mClickListener.onTouch(mSelectedItemPosition);
                    mHandlerInstance.postDelayed(mAction, MediaConstants.PRESET_HOLD_TO_SAVE_HANDLER_DELAY);
                    break;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (getCursorVisibility() && mRecyclerView != null
                            && !mRecyclerView.isComputingLayout()) {
                        setCursorVisibilityOnTouch(false);
                    }
                    mHandlerInstance.removeCallbacksAndMessages(null);
                    setScrollStatus(true);
                    break;
                default:
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Preset manager list onTouch default");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set the index of highlighted item.
     * @param index : Current highlighted index.
     */
    public void setHighlightedIndex(int index) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_LISTS_ADAPTER_HIGHLIGHTED_INDEX,
                index);
        mSelectedIndex = index;
    }

    /**
     * @brief  Method to get the highlighted index from Mixed preset.
     * @return int : Index of highlighted preset.
     */
    public int getHighLightedIndex() {
        return mSelectedIndex;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_LISTS_ADAPTER_UPDATE_SELECTED_ITEM,
                position);
        mSelectedItemPosition = position;
        notifyDataSetChanged();
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
    }


    private void screenDensityChanged(@NonNull PresetViewHolder holder, String genreName,
                                      String presetIndex, String stationName, String frequency) {
        TraceLog.entryLog();
        holder.mTxtRadioGenre.setVisibility(View.GONE);
        holder.mTxtStationName.setVisibility(View.VISIBLE);
        if (mIsSevenInch || mIsTenPointOneP) {
            holder.mTxtStationName.setText(presetIndex.concat(MediaConstants.SPACE_HYPHEN_STRING
                    + frequency).concat(MediaConstants.EMPTY_SPACE_STRING + stationName));
        } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            holder.mTxtRadioCount.setVisibility(View.VISIBLE);
            holder.mTxtRadioBand.setVisibility(View.VISIBLE);
            holder.mTxtRadioCount.setText(presetIndex);
            holder.mTxtStationName.setText(frequency
                    .concat(MediaConstants.EMPTY_SPACE_STRING + stationName));
        } else {
            holder.mTxtRadioBand.setVisibility(View.VISIBLE);
            holder.mTxtStationName.setText(presetIndex.concat(MediaConstants.SPACE_HYPHEN_STRING
                    + frequency).concat(MediaConstants.EMPTY_SPACE_STRING + stationName));
        }
        if (genreName != null) {
            genreName = MediaUtils.getStringResource(mContext, genreName);
            holder.mTxtRadioGenre.setVisibility(View.VISIBLE);
            holder.mTxtRadioGenre.setText(genreName);
        }
        TraceLog.exitLog();
    }
}
