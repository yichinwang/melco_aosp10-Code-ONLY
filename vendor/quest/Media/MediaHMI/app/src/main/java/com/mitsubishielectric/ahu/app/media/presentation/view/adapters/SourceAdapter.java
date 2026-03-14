/**
 * @file       SourceAdapter.java
 * @brief      This file contains implementation of SourceSelection grid.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @brief This class contains implementation of for SourceAdapter class
 */
public class SourceAdapter extends RecyclerView.Adapter<SourceAdapter.SourceSelectionViewHolder> {

    /**
    * Variable to store the object of MediaHmi TAG
    */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to hold selected color
     */
    private static int sHighlightColor;
    /**
     * Variable to hold disabled color
     */
    private static int sDisabledTextColor;
    /**
     * Variable to hold selected color
     */
    private static int sSelectedTextColor;
    /**
     * Variable to hold text base color
     */
    private static int sEnabledTextColor;
    /**
    * Variable of OnDragListener for drag and drop operations
    */
    private View.OnDragListener mDragListener;
    /**
    * Variable to store the object of LongClick listener
    */
    private final View.OnLongClickListener mLongClickListener;
    /**
    * Variable to store the object of click listener
    */
    private final View.OnClickListener mOnClickListener;
    /**
    * Variable to store list of source with it's information.
    */
    private ArrayList<SourceItems> mSourceItems = new ArrayList<>();
    /**
    * Variable to store list of source with it's information.
    */
    private List<Integer> mSourceSourceList = new ArrayList<>();
    /**
     * Context of current state of object
     */
    private Context mContext;
    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INDEX_ZERO;
    /**
     * Variable to store cursor visibility.
     */
    private boolean mIsCursorVisible;

    /**
     * Interface for Media Source Selection presenter.
     */
    private ISourceSelectionPresenter mSourceSelectionPresenter;

    /**
     * Variable to store selected source visibility.
     */
    private int mSelectedSource;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus;

    /**
     * @brief Constructor for source selection adapter
     * @param sources            : list of sources.
     * @param dragListener       : interface for source drag & drop operations.
     * @param longClickListener : interface for source item longClick action.
     * @param onClickListener   : interface callback to switch between sources.
     * @param sourceSelectionPresenter : Instance of the source selection presenter
     */
    public SourceAdapter(Context context, List<Integer> sources, int emergencyCallStatus,
                         View.OnDragListener dragListener,
                         View.OnLongClickListener longClickListener,
                         View.OnClickListener onClickListener,
                         ISourceSelectionPresenter sourceSelectionPresenter) {
        TraceLog.entryLog();
        mContext = context;
        mSourceItems.clear();
        mSourceSourceList = new ArrayList<>(sources);
        for (Integer source : sources) {
            SourceItems sourceItem = new SourceItems(source);
            mSourceItems.add(sourceItem);
        }

        mEmergencyCallStatus = emergencyCallStatus;
        mDragListener = dragListener;
        mLongClickListener = longClickListener;
        mOnClickListener = onClickListener;
        mSourceSelectionPresenter = sourceSelectionPresenter;
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            sDisabledTextColor = MediaUtils.getColorResource(context,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
            sEnabledTextColor = MediaUtils.getColorResource(
                    context, hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1);
            sSelectedTextColor = MediaUtils.getColorResource(context,
                    hmi.common.resources.R.color.color_app_grp_bt_1_selected_fg_text_color_1);
        } else {
            sDisabledTextColor = MediaUtils.getColorResource(context,
                    hmi.common.resources.R.color.color_app_grp_bt_2_disabled_fg_text_color_1);
            sEnabledTextColor = MediaUtils.getColorResource(
                    context, hmi.common.resources.R.color.color_app_grp_bt_2_fg_text_color_1);
            sSelectedTextColor = MediaUtils.getColorResource(context,
                    hmi.common.resources.R.color.color_app_grp_bt_2_selected_fg_text_color_1);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the selected item in the list.
     * @param selectedSource :selected source.
     */
    public void setSelectedSource(int selectedSource) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "mSelectedSource = ["
                + selectedSource + "]");
        mSelectedSource = selectedSource;
        for (int i = 0; i < mSourceItems.size(); i++) {
            SourceItems sourceItem = mSourceItems.get(i);
            if (selectedSource == sourceItem.getSourceType()
                    && !sourceItem.isSelected()) {
                sourceItem.setIsSelected(true);
                mSourceItems.set(i, sourceItem);
                notifyItemChanged(i);
            } else if (selectedSource != sourceItem.getSourceType()
                    && sourceItem.isSelected()) {
                sourceItem.setIsSelected(false);
                mSourceItems.set(i, sourceItem);
                notifyItemChanged(i);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid selected state");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update source is enabled or not on the adapter.
     * @param sourceType  :sourceType selected source.
     * @param enabled :enabled true if device is available else false.
     * @param deviceType : device type.
     */
    public void enableSource(int sourceType, int deviceType, boolean enabled) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "source = ["
                + sourceType + "], enabled = [" + enabled + "]");
        SourceItems sourceItem = mSourceItems.stream()
                .filter(sourceItems -> sourceType == sourceItems.getSourceType())
                .findFirst()
                .orElse(null);
        if (sourceItem != null) {
            sourceItem.setIsEnabled(enabled);
            sourceItem.setDeviceType(deviceType);
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update source projection values in the list.
     * @param sourceType     :     source type.
     * @param projectionType : projection type.
     * @param connectionStatus : connection status.
     */
    public void updateProjection(int sourceType, int projectionType,
                                              int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(TAG, " sourceType = [" + sourceType + "], projectionType = ["
                + projectionType + "], connectionStatus = [" + connectionStatus + "]");
        if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
            removeProjectionSource(sourceType, projectionType, mSourceItems);
        } else if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            SourceItems newProjectionSource = mSourceItems.stream()
                    .filter(sourceItems -> sourceType == sourceItems.getSourceType())
                    .findFirst()
                    .orElse(null);

            newProjectionSource = addRemoveProjectionSources(sourceType,
                    mSourceItems, mSourceSourceList, newProjectionSource);

            updateProjectionStatus(sourceType, projectionType,
                    connectionStatus, newProjectionSource);
        } else {
            TraceLog.log(TAG, "event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update projection status in sources.
     * @param sourceType : source type.
     * @param projectionType : projection type.
     * @param connectionStatus : connection status.
     * @param newProjectionSource : new projection source.
     */
    private void updateProjectionStatus(int sourceType, int projectionType,
                                               int connectionStatus, SourceItems newProjectionSource) {
        if (newProjectionSource != null) {
            if (sourceType  == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2) {
                if (projectionType == Constants.ProjectionType.APPLE_CARPLAY
                        || projectionType == Constants.ProjectionType.ANDROID_AUTO
                        || projectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                    newProjectionSource.setProjectionType(projectionType);
                    newProjectionSource.setIsEnabled(false);
                } else  {
                    newProjectionSource.setProjectionType(Constants.ProjectionType.NONE);
                    newProjectionSource.setIsEnabled(connectionStatus == Constants.ConnectionStatus.CONNECTED);
                }
            } else  if (sourceType == Constants.SourceType.CP_PROJECTION
                    || sourceType == Constants.SourceType.AA_PROJECTION
                    || sourceType == Constants.SourceType.CL_PROJECTION) {
                if (mSelectedSource == sourceType) {
                    newProjectionSource.setIsSelected(true);
                }
                newProjectionSource.setProjectionType(projectionType);
                newProjectionSource.setIsEnabled(true);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateProjection invalid source.");
            }
        }
    }

    /**
     * @brief Method to add and remove projection source method.
     * @param sourceType : source type.
     * @param activeSources : active source.
     * @param defaultSources : default source list.
     * @param newProjectionSource : projection source.
     * @return SourceItems : source item.
     */
    private SourceItems addRemoveProjectionSources(int sourceType,
                                                         List<SourceItems> activeSources,
                                                         List<Integer> defaultSources,
                                                         SourceItems newProjectionSource) {
        TraceLog.entryLog();
        if ((sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION)
                && newProjectionSource == null) {
            List<Integer> sources = new ArrayList<>();
            activeSources.forEach(item -> sources.add(item.getSourceType()));
            int index = MediaUtils.getProjectionSourceIndex(sourceType,
                    new ArrayList<>(sources), new ArrayList<>(defaultSources));
            TraceLog.log(TAG, "newIndex:" + index);
            if (index > activeSources.size() || index < 0) {
                TraceLog.log(Log.WARN, TAG, "addRemoveProjectionSources Invalid index position");
                index = activeSources.size() - MediaConstants.DIGIT_ONE;
            }
            newProjectionSource = new SourceItems(sourceType);
            activeSources.add(index, newProjectionSource);
        } else {
            TraceLog.log(Log.WARN, TAG, "addRemoveProjectionSources Event not handled");
        }
        TraceLog.exitLog();
        return newProjectionSource;
    }

    /**
     * @brief Method to remove disconnect projection source.
     * @param sourceType : disconnected source.
     * @param projectionType : projection type.
     * @param defaultSources : default sources.
     */
    private void removeProjectionSource(int sourceType,
                                               int projectionType,
                                               List<SourceItems> defaultSources) {
        SourceItems source = defaultSources.stream()
                .filter(sourceItem -> sourceItem.getSourceType() == sourceType)
                .findFirst()
                .orElse(null);
        ArrayList<SourceItems> removedItems = new ArrayList<>();
        if (source != null && sourceType == source.getSourceType()) {
            if (sourceType == Constants.SourceType.CP_PROJECTION
                    || sourceType == Constants.SourceType.AA_PROJECTION
                    || sourceType == Constants.SourceType.CL_PROJECTION) {
                removedItems.add(source);
            } else if (sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2) {
                source.setProjectionType(projectionType);
                source.setIsEnabled(MediaConstants.CONST_FALSE);
            } else {
                source.setProjectionType(Constants.ProjectionType.NONE);
            }
        }
        for (SourceItems removedItem : removedItems) {
            defaultSources.remove(removedItem);
        }
    }

    /**
     * @brief Method to interchange items on drag and drop and applying animations.
     * @param firstSourceId  : first source index of one element to be swapped.
     * @param secondSourceId : second source index of the other element to be swapped.
     */
    public void swapListItem(int firstSourceId, int secondSourceId,
                             List<Integer> currentSourceOrder) {
        TraceLog.entryLog();
        mSourceSourceList = new ArrayList<>(currentSourceOrder);
        ArrayList<SourceItems> tempData = (ArrayList<SourceItems>) mSourceItems.clone();
        int firstSourceIndex = MediaConstants.INVALID_POSITION;
        int secondSourceIndex = MediaConstants.INVALID_POSITION;
        int sourceSize = mSourceItems.size();
        for (int i = 0; i < sourceSize; i++) {
            SourceItems sourceItem = mSourceItems.get(i);
            if (sourceItem.getSourceType() == firstSourceId) {
                firstSourceIndex = i;
            } else if (sourceItem.getSourceType() == secondSourceId) {
                secondSourceIndex = i;
            } else {
                TraceLog.log(Log.INFO, TAG, "swapListItem invalid source id");
            }
        }
        if (firstSourceIndex != MediaConstants.INVALID_POSITION
                && secondSourceIndex != MediaConstants.INVALID_POSITION) {
            Collections.swap(mSourceItems, firstSourceIndex, secondSourceIndex);
        }
        DiffUtil.DiffResult diffUtil = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            /**
             * @brief Method to return the size of the old list.
             * @return The size of the old list.
             */
            @Override
            public int getOldListSize() {
                return tempData.size();
            }

            /**
             * @brief Method to return the size of the new list.
             * @return The size of the new list.
             */
            @Override
            public int getNewListSize() {
                return mSourceItems.size();
            }

            /**
             * @brief Called by the DiffUtil to decide whether two object represent the same Item.
             * @param oldItem The position of the item in the old list
             * @param newItemPos The position of the item in the new list
             * @return True if the two items represent the same object or false if they are different.
             */
            @Override
            public boolean areItemsTheSame(int oldItem, int newItemPos) {
                return tempData.get(oldItem).equals(mSourceItems.get(newItemPos));
            }

            /**
             * @brief Called by the DiffUtil when it wants to check whether two items have the same data.
             * @param oldItemPos : old item position.
             * @param newItemPos : new item position.
             * @return True if contents of the two items ar ethe same else False.
             */
            @Override
            public boolean areContentsTheSame(int oldItemPos, int newItemPos) {
                return tempData.get(oldItemPos).isSelected()
                        == mSourceItems.get(newItemPos).isSelected()
                        && tempData.get(oldItemPos).isEnabled()
                        == mSourceItems.get(newItemPos).isEnabled()
                        && tempData.get(oldItemPos).getSourceType()
                        == mSourceItems.get(newItemPos).getSourceType();
            }
        });
        diffUtil.dispatchUpdatesTo(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new source list item need to be created
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return SourceSelectionViewHolder : Returns a new SourceSelectionViewHolder
     */
    @NonNull
    @Override
    public SourceSelectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.source_selection_button_layout, parent, false);
        TraceLog.exitLog();
        return new SourceSelectionViewHolder(view);
    }

    /**
     * @brief Called to display the data in the source list item
     * @param holder : Instance of the SourceSelectionViewHolder for the corresponding list item
     * @param position : Position of the current list item
     */
    @Override
    public void onBindViewHolder(@NonNull SourceSelectionViewHolder holder, int position) {
        TraceLog.entryLog();
        SourceItems sourceItem = mSourceItems.get(position);
        if (sourceItem.getSourceType() == Constants.SourceType.BTA
                && mEmergencyCallStatus != Constants.EPhoneCallStatus.STARTED) {
            sourceItem.setIsEnabled(true);
        }

        configureBtnTone(holder, sourceItem);
        TraceLog.log(TAG, "sourcesItem = [" + sourceItem.toString() + "], position = [" + position + "]");
        holder.onBind(sourceItem, mEmergencyCallStatus,
                mDragListener,
                mLongClickListener,
                mOnClickListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the total list item count
     * @return int : Returns the total list count
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        int size = 0;
        if (mSourceItems != null) {
            size = mSourceItems.size();
        }
        TraceLog.exitLog();
        return size;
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
     * @brief  Method for getting the cursor visibility.
     * @return boolean : is cursor visible.
     */
    public boolean getCursorVisibility() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsCursorVisible;
    }

    /**
     * @brief Method to select source if not selected.
     * @param sourceType : source type.
     * @return boolean : true if already selected.
     */
    public boolean isSelected(int sourceType) {
        TraceLog.entryLog();
        boolean isSelectedSource = false;
        for (SourceItems sourceItem : mSourceItems) {
            if (sourceType == sourceItem.getSourceType()) {
                isSelectedSource = sourceItem.isSelected();
            }
        }
        TraceLog.log(TAG, "isSelected :" + isSelectedSource);
        TraceLog.exitLog();
        return isSelectedSource;
    }

    /**
     * @brief Method to update the favorites list in the adapter.
     * @param favoriteSources : added favorites list.
     */
    public void updateFavorites(List<Integer> favoriteSources) {
        TraceLog.entryLog();
        if (favoriteSources != null || mSourceItems != null) {
            for (SourceItems sourceItem : mSourceItems) {
                if (sourceItem != null && favoriteSources != null) {
                    sourceItem.setIsFavorite(MediaConstants.CONST_FALSE);
                    if (favoriteSources.contains(sourceItem.getSourceType())) {
                        sourceItem.setIsFavorite(MediaConstants.CONST_TRUE);
                    }
                }
            }
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set emergency call status.
     * @param emergencyCallStatus : emergency call status
     */
    public void updateEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        mEmergencyCallStatus = emergencyCallStatus;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for source items list
     */
    static class SourceSelectionViewHolder extends CommonRecyclerViewHolder {

        /**
         * Variable to keep the current context.
         */
        private Context mContext;
        /**
         * TextView to text of source list item.
         */
        private TextView mChildButton;
        /**
         * ImageView of source list item.
         */
        private ImageView mImageView;
        /**
         * Linear layout for source image
         */
        private LinearLayout mSourceImageLayout;

        /**
         * Variable to store screen resolution for 8.4 screen.
         */
        private boolean mScreenDensityEpf = false;

        /**
         * Variable to store screen resolution for 10.1 screen.
         */
        private boolean mScreenDensityTpo = false;

        /**
         * @brief This is the view holder class constructor
         * @param itemView : variable to hold view
         */
        SourceSelectionViewHolder(View itemView) {
            super(itemView);
            LinearLayout parentLayout = (LinearLayout) itemView;
            updateParentLayout(parentLayout);
            mChildButton = parentLayout
                    .findViewById(R.id.source_selection_item_text);
            mImageView = parentLayout
                    .findViewById(R.id.source_selection_item_img);
            mContext = itemView.getContext();
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                mSourceImageLayout = parentLayout
                        .findViewById(R.id.linear_layout_source_image);
            }
            mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
            mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        }

        /**
         * @brief updates layout params the common parent layout for source items.
         * @param parentLayout : source grid parent view
         */
        private void updateParentLayout(LinearLayout parentLayout) {
            TraceLog.entryLog();
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) getResources().getDimension(R.dimen.layout_width_source_button),
                    (int) getResources().getDimension(R.dimen.layout_height_source_button));
            params.setMargins(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                    (int) getResources().getDimension(R.dimen.layout_margin_source_button_top),
                    (int) getResources().getDimension(R.dimen.layout_margin_source_button_top));
            parentLayout.setLayoutParams(params);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to bind sources to the viewHolder
         * @param sourceItem : current source information.
         * @param dragListener : drag and drop event listener.
         * @param longClickListener :long click listener.
         * @param clickListener : item selection listener.
         */
        void onBind(SourceItems sourceItem, int emergencyCallStatus,
                    View.OnDragListener dragListener,
                    View.OnLongClickListener longClickListener,
                    View.OnClickListener clickListener) {
            TraceLog.entryLog();
            boolean enabledOrDisabled = true;
            if (mScreenDensityEpf || mScreenDensityTpo) {
                itemView.setBackground(MediaUtils.getImageResource(
                        itemView.getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg));
            } else {
                itemView.setBackground(MediaUtils.getImageResource(
                        itemView.getContext(), hmi.common.resources.R.drawable.app_grp_bt_2_bg));
            }
            itemView.setEnabled(true);
            int sourceType = sourceItem.getSourceType();
            if (sourceItem.isSelected()) {
                itemView.setSelected(true);
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                    mSourceImageLayout.setSelected(true);
                }
            } else {
                itemView.setSelected(false);
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                    mSourceImageLayout.setSelected(false);
                }
            }
            itemView.setId(sourceType);
            mChildButton.setText(getSourceName(sourceType, sourceItem.getDeviceType()));
            mChildButton.setAllCaps(false);
            int textColor = sEnabledTextColor;
            if (!sourceItem.isEnabled() || (sourceType == Constants.SourceType.BTA
                    && emergencyCallStatus == Constants.EPhoneCallStatus.STARTED)) {
                textColor = sDisabledTextColor;
                enabledOrDisabled = false;
            }
            if (sourceItem.isSelected() && sourceItem.isEnabled()) {
                textColor = sSelectedTextColor;
            }
            mChildButton.setTextColor(textColor);
            itemView.setOnDragListener(dragListener);
            itemView.setOnLongClickListener(longClickListener);
            itemView.setOnClickListener(clickListener);
            if (Constants.SourceType.NONE == sourceType) {
                itemView.setEnabled(false);
            }
            MediaUtils.geSourceSelectionGridImageIcon(sourceType, sourceItem.getDeviceType(),
                    enabledOrDisabled, itemView.getContext(), mImageView);
            if (sourceType == Constants.SourceType.CP_PROJECTION) {
                mChildButton.setText(MediaUtils.getStringResource(itemView.getContext(),
                        hmi.common.resources.R.string.media_projection_button_carplay));
            } else if (sourceType == Constants.SourceType.AA_PROJECTION) {
                mChildButton.setText(MediaUtils.getStringResource(itemView.getContext(),
                        hmi.common.resources.R.string.media_projection_button_androidauto));
            } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
                mChildButton.setText(MediaUtils.getStringResource(itemView.getContext(),
                        hmi.common.resources.R.string.media_projection_button_carlife
                ));
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid projection source");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get source name.
         * @param sourceType  : source type.
         * @return String : source name.
         */
        private String getSourceName(int sourceType, int deviceType) {
            TraceLog.entryLog();
            String sourceName = MediaConstants.EMPTY_STRING;
            switch (sourceType) {
                case Constants.SourceType.USB1:
                    if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                    hmi.common.resources.R.string.media_ipod_textview_metadata_source_name);
                        } else {
                            sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                    hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                        }
                    } else {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                    hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_one);
                        } else {
                            sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                    hmi.common.resources.R.string.media_usb_textview_metadata_source_name_one);
                        }
                    }
                    break;
                case Constants.SourceType.USB2:
                    if (deviceType == Constants.DeviceType.IPOD) {
                        sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_two);
                    } else {
                        sourceName = MediaUtils.getStringResource(itemView.getContext(),
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name_two);
                    }
                    break;
                case Constants.SourceType.BTA:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.media_bt_textview_src_one);
                    break;
                case Constants.SourceType.AUX:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.media_aux_textview_src);
                    break;
                case Constants.SourceType.RADIO_AM:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.radio_amfm_textview_src_am);
                    break;
                case Constants.SourceType.RADIO_FM:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.radio_amfm_textview_src_fm);
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.media_src_siriusxm_textview);
                    break;
                case Constants.SourceType.DAB:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                        hmi.common.resources.R.string.dab_textview_label_source_type);
                    break;
                case Constants.SourceType.ALEXA:
                    sourceName = MediaUtils.getStringResource(itemView.getContext(),
                            hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "source not handled");
                    break;
            }
            TraceLog.log(Log.INFO, TAG, "sourceName : " + sourceName);
            TraceLog.exitLog();
            return sourceName;
        }

        /**
         * @brief Method to get Resources object.
         * @return Resources object
         */
        public Resources getResources() {
            return itemView.getResources();
        }
    }

    /**
     * @brief Class to store source state information.
     */
    private static class SourceItems {

        /**
         * Variable to store source type.
         */
        private final int mSourceType;
        /**
         * Variable to store projection type.
         */
        private int mProjectionType = Constants.ProjectionType.NONE;
        /**
         * Variable to store deviceType
         */
        private int mDeviceType = Constants.DeviceType.NONE;
        /**
         * Variable to store source status enabled or disabled.
         */
        private boolean mIsEnabled = true;
        /**
         * Variable to store source selected status.
         */
        private boolean mIsSelected = false;
        /**
         * Variable to check if the current source is added to favorites.
         */
        private boolean mIsFavorite = false;

        /**
         * Construction to init sourceItem class.
         * @param sourceType :source type.
         */
        private SourceItems(@Constants.SourceType int sourceType) {
            TraceLog.entryLog();
            mSourceType = sourceType;
            if (mSourceType == Constants.SourceType.BTA) {
                mIsEnabled = true;
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get the projection value of the source.
         * @return type of the projection.
         */
        public int getProjectionType() {
            return mProjectionType;
        }

        /**
         * @brief Method to set the projection value of the source.
         * @param projectionType : value of the projection type.
         */
        public void setProjectionType(@Constants.ProjectionType int projectionType) {
            mProjectionType = projectionType;
        }

        /**
         * @brief Method to get the source type.
         * @return source type.
         */
        public int getSourceType() {
            return mSourceType;
        }

        /**
         * @brief Method to get status of source if its enabled or disabled.
         * @return true if source is active else false.
         */
        public boolean isEnabled() {
            return mIsEnabled;
        }

        /**
         * @brief Method to change status of source to enabled or disabled.
         * @param isEnabled : true if source is enabled.
         */
        public void setIsEnabled(boolean isEnabled) {
            mIsEnabled = isEnabled;
        }

        /**
         * @brief Method to set selected source item.
         * @param isSelected : flag to check view is selected or not.
         */
        public void setIsSelected(boolean isSelected) {
            mIsSelected = isSelected;
        }

        /**
         * @brief Method to get source device type.
         * @return deviceType : for the device.
         */
        public int getDeviceType() {
            return mDeviceType;
        }

        /**
         * @brief Method to set device type in side the source.
         * @param deviceType : device type of the source.
         */
        public void setDeviceType(int deviceType) {
            mDeviceType = deviceType;
        }

        /**
         * @brief Method to get the if the source is favorite.
         * @return boolean : true if the source is in favorite else false.
         */
        public boolean isFavorite() {
            return mIsFavorite;
        }

        /**
          @brief Method to set the if the source is favorite.
         * @param isFavorite : true if the source is in favorite else false.
         */
        public void setIsFavorite(boolean isFavorite) {
            mIsFavorite = isFavorite;
        }

        /**
         * @brief Method to check current source is selected.
         * @return boolean to check source is selected or not.
         */
        public boolean isSelected() {
            return mIsSelected;
        }

        @Override
        public String toString() {
            return "SourceItems{"
                    + "mSourceType=" + mSourceType
                    + ", mProjectionType=" + mProjectionType
                    + ", mDeviceType=" + mDeviceType
                    + ", mIsEnabled=" + mIsEnabled
                    + ", mIsSelected=" + mIsSelected
                    + ", mIsFavorite=" + mIsFavorite + '}';
        }
    }

    /**
     * @brief Method to set CONF 2 tone based on button state and error.
     * @param holder : Instance of the source for the corresponding list item.
     * @param sourceItem : Variable holding source item info.
     */
    private void configureBtnTone(SourceSelectionViewHolder holder, SourceItems sourceItem) {
        if (sourceItem.getSourceType() == Constants.SourceType.BTA) {
            if (this.mSourceSelectionPresenter != null) {
                if (this.mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB1)
                        == Constants.IpodA2DpConnectionStatus.CONNECTED
                        || (this.mSourceSelectionPresenter.getA2dpConnectionStatus(Constants.SourceType.USB2)
                        == Constants.IpodA2DpConnectionStatus.CONNECTED)
                        ||  this.mSourceSelectionPresenter.getEmergencyCallStatus()
                        == Constants.EPhoneCallStatus.STARTED) {
                    holder.itemView.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                } else {
                    holder.itemView.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                }
            }
        } else {
            if (!sourceItem.isEnabled()) {
                holder.itemView.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            } else {
                holder.itemView.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            }
        }
    }
}
