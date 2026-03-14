/**
 * @file      RadioPopupPresetPlayingAdapter.java.
 * @brief     This file contains RadioPopupPresetPlayingAdapter implementation
 *            for setting up Adapter for Preset List
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Hemen.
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
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.holders.RadioPopupPresetPlayingHolder;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RadioPopupPresetClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation of RadioPopupPresetPlayingAdapter class.
 */
public class RadioPopupPresetPlayingAdapter extends
        RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Variable to store TAG.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Constant for keeping the list highlight position.
     */
    private static final int DEFAULT_HIGHLIGHT_POSITION = -1;

    /**
     * Interface of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPlayingFragment mRadioPopupPresetPlayingFragment;

    /**
     * Variable to store PresetInfo List.
     */
    private final List<PresetInfo> mPresetInfoList;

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
     * Variable to store RadioPopupPreset Click Listener.
     */
    private RadioPopupPresetClickListener mClickListener;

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
     * @param radioPopupPresetPlayingFragment : RadioPopupPresetPlayingFragment
     * @param presetInfoList : PresetInfo List.
     * @param clickListener : Instance of RadioPopupPresetClickListener.
     * @param presetIndex : int current preset index.
     */

    public RadioPopupPresetPlayingAdapter(
            Context context, RadioPopupPresetPlayingFragment radioPopupPresetPlayingFragment,
            ArrayList<PresetInfo> presetInfoList,
            RadioPopupPresetClickListener clickListener, int presetIndex) {
        mPresetInfoList = (List<PresetInfo>) presetInfoList.clone();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mCurrentScreenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        mClickListener = clickListener;
        mRadioPopupPresetPlayingFragment = radioPopupPresetPlayingFragment;
        mCurrentPresetIndex = presetIndex;
        mRegion = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getRegion();
    }

    /**
     * @brief  Called when a recycler view needs to construct a view based on holder.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return RadioPopupPresetPlayingHolder : Returns holder class.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View inflatedView;
        if (mRadioPopupPresetPlayingFragment.getMarketArea()
                == RadioConstants.MarketType.MARKET_TYPE_LATAM
                && MediaUtils.isSeven(mContext)) {
            inflatedView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_radio_popup_preset_playing, parent, false);
        } else {
            inflatedView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_radio_popup_preset_playing_non_latam, parent, false);
        }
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
            boolean isTuneKnobItemSelected = false;
            if (mSelectedItemPosition == position) {
                isTuneKnobItemSelected = true;
            } else {
                isTuneKnobItemSelected = false;
            }
            ((RadioPopupPresetPlayingHolder) myViewHolder)
                    .onClickConfigure(myViewHolder.getAdapterPosition(), mClickListener);
            if (position == mCurrentPresetIndex) {
                ((RadioPopupPresetPlayingHolder) myViewHolder)
                        .bindData(context, presetInfo, true, isTuneKnobItemSelected,
                                mSelectedItemPosition, mRegion);

            } else {
                ((RadioPopupPresetPlayingHolder) myViewHolder)
                        .bindData(context, presetInfo, false, isTuneKnobItemSelected,
                                mSelectedItemPosition, mRegion);
            }
        }
        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetInfo");
    }

    /**
     * @brief Method to store presetI highlight index.
     * @param index : Current preset.
     */
    public void setHighlightedIndex(int index) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_ADAPTER_HIGHLIGHTED_INDEX, index);
        mCurrentPresetIndex = index;

    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        mSelectedItemPosition = position;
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
            ConstraintLayout constraintParent = view.findViewById(R.id.relative_layout_container_item_popup_preset);
            constraintParent.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.media_preset_bt_bg));
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Item view is null");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Item view is null");
        }
    }
}

