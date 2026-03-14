/**
 * @file       RadioPopupPresetPagerPlayingAdapterFragment.java.
 * @brief      This file contains implementation
 *             of RadioPopupPresetPagerPlayingAdapterFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Archana VG.
 */


package com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPresetPopupPagerListClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPagerPlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.holders.RadioPopupPresetPlayingHolder;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RadioPopupPresetClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collection;


/**
 * @brief Implementation of RadioPopupPresetPlayingAdapter class.
 */
public class RadioPopupPresetPagerPlayingAdapter extends
        RecyclerView.Adapter<RecyclerView.ViewHolder> implements RadioPopupPresetClickListener {

    /**
     * Variable to store TAG.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;

    /**
     * Variable to store item count.
     */
    private int mItemCount = 10;

    /**
     * Interface of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPagerPlayingFragment mRadioPopupPresetPagerPlayingFragment;

    /**
     * Variable to store PresetInfo List.
     */
    private ArrayList<PresetInfo> mPresetInfoList;

    /**
     * Variable to store Context object.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store highlight index.
     */
    private int mCurrentPresetIndex = -1;

    /**
     * Variable to store IPresetPopupPagerListClickListener.
     */
    private IPresetPopupPagerListClickListener mIPresetPopupPagerListClickListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;

    /**
     * Variable to store Screen Size.
     */
    private int mCurrentScreenSize;

    /**
     * Variable to store region.
     */
    private int mRegion;

    /**
     * @brief RadioPopupPresetPlayingAdapter Constructor class.
     * @param context : Context object.
     * @param radioPopupPresetPagerPlayingFragment : RadioPopupPresetPagerPlayingFragment
     * @param presetInfoList : PresetInfo List.
     * @param clickListener : Instance of RadioPopupPresetClickListener.
     * @param presetIndex : int current preset index.
     */

    public RadioPopupPresetPagerPlayingAdapter(
            Context context, RadioPopupPresetPagerPlayingFragment radioPopupPresetPagerPlayingFragment,
            ArrayList<PresetInfo> presetInfoList,
            IPresetPopupPagerListClickListener clickListener, int presetIndex) {
        mPresetInfoList = (ArrayList<PresetInfo>) presetInfoList.clone();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mCurrentScreenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        mIPresetPopupPagerListClickListener = clickListener;
        mRadioPopupPresetPagerPlayingFragment = radioPopupPresetPagerPlayingFragment;
        mCurrentPresetIndex = presetIndex;
        mRegion = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getRegion();
    }

    /**
     * @brief  Called when a recycler view needs to construct a view based on holder.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return RadioPopupPresetPagerPlayingHolder : Returns holder class.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        TraceLog.entryLog();
        View inflatedView;
        inflatedView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_radio_popup_preset_playing, parent, false);
        TraceLog.exitLog();
        return new RadioPopupPresetPlayingHolder(inflatedView, mCurrentScreenSize);
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param myViewHolder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder myViewHolder, int position) {
        if (mPresetInfoList != null && mContext != null) {
            PresetInfo presetInfo = mPresetInfoList.get(position);
            // pass the channelInfo of current index.
            bindOperation(mContext, presetInfo, myViewHolder, position);
            if (getItemCount() <= mItemCount) {
                if (MediaUtils.isEightPointFour(mContext)) {
                    ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                            (int) mContext.getResources().getDimension(R.dimen.all_preset_item_width),
                            (int) mContext.getResources().getDimension(R.dimen.all_preset_item_height));
                    ((RadioPopupPresetPlayingHolder) myViewHolder).getRelativeParent().setLayoutParams(layoutParams);
                } else {
                    ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                            (int) mContext.getResources().getDimension(
                                    R.dimen.root_item_preset_non_latam_wl_playing_layout_width),
                            (int) mContext.getResources().getDimension(R.dimen.all_preset_item_height));
                    ((RadioPopupPresetPlayingHolder) myViewHolder).getRelativeParent().setLayoutParams(layoutParams);
                }
            } else {
                if (MediaUtils.isEightPointFour(mContext)) {
                    ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                            (int) mContext.getResources().getDimension(
                                    R.dimen.root_item_preset_non_latam_playing_layout_width),
                            (int) mContext.getResources().getDimension(
                                    R.dimen.root_item_preset_non_latam_playing_layout_height));
                    ((RadioPopupPresetPlayingHolder) myViewHolder).getRelativeParent().setLayoutParams(layoutParams);

                } else {
                    ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                            (int) mContext.getResources().getDimension(
                                    R.dimen.root_item_preset_non_latam_wl_playing_layout_width),
                            (int) mContext.getResources().getDimension(
                                    R.dimen.root_item_preset_non_latam_playing_layout_height));
                    ((RadioPopupPresetPlayingHolder) myViewHolder).getRelativeParent().setLayoutParams(layoutParams);
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "PresetInfo List  and context null");
        }
    }

    /**
     * @brief  Method, returns the total list item count.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        return mPresetInfoList.size();
    }

    /**
     * @brief Method for binding RadioPopupPresetPlayingFragment operation.
     * @param context : Context instance.
     * @param presetInfo : {@link PresetInfo} instance.
     * @param myViewHolder : Recycler view holder instance.
     * @param position : Current list position..
     */
    private void bindOperation(Context context, PresetInfo presetInfo,
                               @NonNull RecyclerView.ViewHolder myViewHolder, int position) {
        if (presetInfo != null) {
            // Checking selected item for highlighting
            boolean isTuneKnobItemSelected;
            boolean isHighlightedIndex;
            if (mSelectedItemPosition == position) {
                isTuneKnobItemSelected = true;
            } else {
                isTuneKnobItemSelected = false;
            }
            if (mPresetInfoList.get(position).getPresetIndex() == mCurrentPresetIndex + MediaConstants.CONST_ONE) {
                isHighlightedIndex = true;
            } else {
                isHighlightedIndex = false;
            }

            ((RadioPopupPresetPlayingHolder) myViewHolder)
                    .bindData(context, presetInfo, isHighlightedIndex, isTuneKnobItemSelected,
                            mSelectedItemPosition, mRegion);
            ((RadioPopupPresetPlayingHolder) myViewHolder)
                    .onClickConfigure(myViewHolder.getAdapterPosition(), this);
        }
        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetInfo");
    }

    /**
     * @brief Method to store presetI highlight index.
     * @param index : Current preset.
     */
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_ADAPTER_HIGHLIGHTED_INDEX, index);
        mCurrentPresetIndex = index;
        TraceLog.exitLog();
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

    public void clearSelectedPosition() {
        mSelectedItemPosition = RadioConstants.INVALID_VALUE;
        notifyDataSetChanged();
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        TraceLog.log(Log.INFO, TAG, "onTouch ()() : updateHighlight:" + mSelectedItemPosition + " view:" + view);
        mSelectedItemPosition = DEFAULT_HIGHLIGHT_POSITION;
        if (view != null) {
            ConstraintLayout constraintLayout = view.findViewById(R.id.relative_layout_container_item_popup_preset);
            constraintLayout.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.mixed_preset_bg));
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Item view is null");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Item view is null");
        }
    }

    /**
     * @brief Method to to remove the list items from the adapter.
     * @param spanCount : Span count.
     */
    public void removeItem(int spanCount) {
        TraceLog.entryLog();
        if (!mPresetInfoList.isEmpty() && mPresetInfoList.size() >= spanCount) {
            mPresetInfoList = new ArrayList<>(mPresetInfoList.subList(
                    Constants.DEFAULT_INT_VALUE_ZERO, mPresetInfoList.size() - spanCount));
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to to add items to the adapter.
     * @param item : list item.
     */
    public void addItem(Object item) {
        TraceLog.entryLog();
        mPresetInfoList.addAll((Collection<? extends PresetInfo>) item);
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke item touch.
     * @param highlightPosition : position of the touched item.
     */
    @Override
    public void onTouch(int highlightPosition) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to fetch the preset fallback status.
     * @return boolean : False for default.
     */
    @Override
    public boolean getPresetFallbackStatus() {
        return false;
    }

    /**
     * @brief Method to invoke item click.
     * @param position : position of the clicked item.
     */
    @Override
    public void onItemLongPress(int position) {
        TraceLog.entryLog();
        if (mIPresetPopupPagerListClickListener != null) {
            mIPresetPopupPagerListClickListener.onLongClick(mPresetInfoList.get(position), position);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mIPresetPopupPagerListClickListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke item click.
     * @param pos : Position of the clicked item.
     */
    @Override
    public void onItemClick(int pos) {
        TraceLog.entryLog();
        if (mIPresetPopupPagerListClickListener != null && pos >= Constants.DEFAULT_INT_VALUE_ZERO) {
            mIPresetPopupPagerListClickListener.onClick(mPresetInfoList.get(pos), pos);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mIPresetPopupPagerListClickListener is null");
        }
        TraceLog.exitLog();
    }
}

