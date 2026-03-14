/**
 * @file       ShortcutSourceListAdapter.java
 * @brief      Adapter class to populate shortcut sources
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut;

import android.content.Context;
import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IShortcutSelectionPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @brief This class contains implementation of for ShortcutSourceListAdapter class
 */
public class ShortcutSourceListAdapter extends RecyclerView.Adapter<ShortcutSourceListAdapter.SourceListViewHolder> {

    /**
    * String to store trace log tag
    */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to hold disabled color
     */
    private static int sDisabledTextColor;
    /**
     * Variable to hold enabled color
     */
    private static int sEnabledTextColor;

    /**
     * Variable to store Current selected position by Tune Knob.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
    * List of available media sources
    */
    private List<Integer> mSources;
    /**
    * List of available media sources
    */
    private List<Integer> mCurrentSources;
    /**
     * List of projected devices.
     */
    private ArrayMap<Integer, Integer> mProjections;
    /**
    * Variable to store the object of selected sources
    */
    @Nullable
    private List<ShortcutData> mSelectedShortcuts;
    /**
    * Variable to store the object of IShortcutSourceSelect
    */
    private IShortcutSourceSelect mShortcutSourceSelect;
    /**
     * Variable to store the object of ISourceSelectionPresenter
     */
    private IShortcutSelectionPresenter mShortcutSourceSelectionPresenter;
    /**
     * Variable to store context object.
     */
    private Context mContext;

    /**
     * @brief Constructor of the class
     * @param sources : available media sources
     * @param selectedShortcuts : already added sources for shortcuts.
     * @param iShortcutSourceSelect : interface to update click event.
     */
    ShortcutSourceListAdapter(Context context, int[] sources, @Nullable List<ShortcutData> selectedShortcuts,
                              @NonNull IShortcutSourceSelect iShortcutSourceSelect,
                              @NonNull IShortcutSelectionPresenter shortcutSelectionPresenter) {
        TraceLog.entryLog();
        mSources = Arrays.stream(sources).boxed().collect(Collectors.toList());
        mCurrentSources = new ArrayList<>(mSources);
        mContext = context;
        mProjections = new ArrayMap<>();
        mSelectedShortcuts = new ArrayList<>();
        mSelectedShortcuts.addAll(selectedShortcuts);
        mShortcutSourceSelect = iShortcutSourceSelect;
        mShortcutSourceSelectionPresenter = shortcutSelectionPresenter;
        sDisabledTextColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
        sEnabledTextColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new source list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return SourceListViewHolder : Returns a new SourceListViewHolder.
     */
    @NonNull
    @Override
    public SourceListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.shortcut_source_list_item, parent, false);
        return new SourceListViewHolder(view, mShortcutSourceSelect, mShortcutSourceSelectionPresenter);
    }

    /**
     * @brief Called to display the data in the source list item.
     * @param holder : Instance of the Browse for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SourceListViewHolder holder, int position) {
        if (position > MediaConstants.INVALID_POSITION && mSources != null && mSources.size() > position) {
            int selectedItem = Constants.SourceType.NONE;
            int sourceType = mSources.get(position);
            ShortcutData data = Objects.requireNonNull(mSelectedShortcuts).stream()
                    .filter(shortcutData -> shortcutData.getSourceType() == sourceType)
                    .findFirst()
                    .orElse(null);
            if (data != null) {
                selectedItem = data.getSourceType();
            }
            int projection = Constants.ProjectionType.NONE;
            if (mProjections.containsKey(sourceType)) {
                projection = mProjections.get(sourceType);
            }
            holder.bindSource(sourceType, projection,
                    selectedItem != Constants.SourceType.NONE);
            holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, true);
        }
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mSources.size();
    }

    /**
     * @brief Function to notify source item projection types.
     * @param sourceType : type of the source.
     * @param projectionType : type of projection.
     * @param connectionStatus : connection status.
     */
    public void updateProjection(int sourceType, int projectionType, int connectionStatus) {
        TraceLog.entryLog();
        boolean isProjectionAlreadyAdded = isProjectionAlreadyAdded(sourceType);
        TraceLog.log(Log.INFO, TAG, "isProjectionAlreadyAdded: " + isProjectionAlreadyAdded);
        if ((connectionStatus == Constants.ConnectionStatus.DISCONNECTED) || (isProjectionAlreadyAdded)) {
            removeProjectionSources(sourceType, projectionType);
        } else {
            addProjectionSources(sourceType, projectionType);
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the source list.
     * @return int : Returns the source list.
     */
    public List<Integer> getSourceList() {
        return new ArrayList<>(mSources);
    }


    /**
     * @brief Method to remove projection source from the list.
     * @param sourceType : source type.
     * @param projectionType : projection type.
     */
    private void removeProjectionSources(int sourceType, int projectionType) {
        TraceLog.entryLog();
        ArrayList<Integer> removedItems = new ArrayList<>();
        if (sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) {
            removedItems.add(sourceType);
        } else  if (sourceType == Constants.SourceType.USB1
                || sourceType == Constants.SourceType.USB2) {
            mProjections.put(sourceType, projectionType);
        } else {
            mProjections.put(sourceType, Constants.ProjectionType.NONE);
        }
        for (Integer removedItem : removedItems) {
            mSources.remove(removedItem);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add and update projection sources to in the list.
     * @param sourceType : source type.
     * @param projectionType : projection type.
     */
    private void addProjectionSources(int sourceType, int projectionType) {
        TraceLog.entryLog();
        Integer sourcesItem = mSources.stream()
                .filter(sourceItems -> sourceType == sourceItems)
                .findFirst()
                .orElse(null);
        if (sourcesItem == null) {
            int index = MediaUtils.getProjectionSourceIndex(sourceType,
                    new ArrayList<>(mSources),
                    new ArrayList<>(mCurrentSources));
            TraceLog.log(TAG, "index:" + index);
            if (index > mSources.size() || index < 0) {
                index = mSources.size() - MediaConstants.DIGIT_ONE;
            }
            mSources.add(index, sourceType);
        } else {
            TraceLog.log(Log.WARN, TAG, "Source already exists");
        }
        if (sourceType  == Constants.SourceType.USB1
            || sourceType == Constants.SourceType.USB2) {
            if (projectionType == Constants.ProjectionType.APPLE_CARPLAY
                    || projectionType == Constants.ProjectionType.ANDROID_AUTO
                    || projectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                mProjections.put(sourceType, projectionType);
            } else  {
                mProjections.put(sourceType, Constants.ProjectionType.NONE);
            }
        } else if (sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) {
            mProjections.put(sourceType, projectionType);
        } else {
            TraceLog.log(Log.WARN, TAG, "addProjectionSources Event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether projection item is already added in the shortcut.
     * @param sourceType source type.
     */
    private boolean isProjectionAlreadyAdded(int sourceType) {
        TraceLog.entryLog();
        boolean addedStatus = false;
        if ((sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION) && mSelectedShortcuts != null) {
            ShortcutData data = mSelectedShortcuts.stream()
                    .filter(shortcutData -> shortcutData.getSourceType() == sourceType)
                    .findFirst()
                    .orElse(null);
            if (data != null) {
                addedStatus = true;
            }
        }
        TraceLog.exitLog();
        return addedStatus;
    }

    /**
     * @brief Method to update the selected position by Tune knob scroll.
     * @param position : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        mSelectedItemPosition = position;
        if (handleNotifySetChanged) {
            notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for SourceList.
     */
    static class SourceListViewHolder extends CommonRecyclerViewHolder implements View.OnClickListener {

        /**
         * Interface to notify shortcut is selected event.
         */
        private final IShortcutSourceSelect mShortcutSourceSelect;
        /**
         * Interface for Media Shortcut Source Selection presenter.
         */
        private final IShortcutSelectionPresenter mShortcutPresenter;
        /**
         * TextView to show source name in the list.
         */
        private final TextView mSourceName;
        /**
         * ImageView to show source icon in the list.
         */
        private final ImageView mSourceIcon;
        /**
         * Type of current source item in the list.
         */
        private int mSourceType;
        /**
         * Variable to store projection type.
         */
        private int mProjectionType;
        /**
         * Variable to check if the source is already added.
         */
        private boolean mIsSelected;

        /**
         * @brief Method of create the view of list.
         * @param itemView : current view.
         */
        SourceListViewHolder(View itemView, IShortcutSourceSelect mShortcutSourceSelect,
                             IShortcutSelectionPresenter mShortcutPresenter) {
            super(itemView);
            this.mShortcutSourceSelect = mShortcutSourceSelect;
            this.mShortcutPresenter = mShortcutPresenter;
            mSourceName = itemView.findViewById(R.id.shortcut_source_list_item_source_name_text_view);
            mSourceIcon = itemView.findViewById(R.id.shortcut_source_list_item_image_view);
            itemView.setEnabled(true);
            itemView.setSoundEffectsEnabled(false);
            itemView.setOnClickListener(SourceListViewHolder.this);
        }

        /**
         * @brief binds available source list item.
         * @param sourceType : source type.
         * @param projectionType : projection type.
         * @param isSelected : is selected source.
         */
        private void bindSource(int sourceType, int projectionType, boolean isSelected) {
            mProjectionType = projectionType;
            mIsSelected = isSelected;
            TraceLog.log(Log.INFO, TAG, "sourceType :" + sourceType);
            this.mSourceType = sourceType;
            int deviceType = mShortcutPresenter.getConnectedDeviceType(sourceType);
            if (isSelected) {
                mSourceName.setTextColor(sDisabledTextColor);
                mSourceIcon.setImageDrawable(MediaUtils.geShortcutGridImageIcon(sourceType, deviceType,
                        MediaConstants.CONST_FALSE, itemView.getContext()));
            } else {
                mSourceName.setTextColor(sEnabledTextColor);
                mSourceIcon.setImageDrawable(MediaUtils.geShortcutGridImageIcon(sourceType, deviceType,
                        MediaConstants.CONST_TRUE, itemView.getContext()));
                itemView.setSoundEffectsEnabled(true);
            }
            mSourceName.setText(ShortcutSelectionActionFragment.getShortcutName(sourceType,
                        itemView.getContext(), deviceType));
        }

        /**
         * @brief Method to handle shortcut item clicks. On clicking the the source list.
         *        item, it will be informed to the SourceSelectionAction fragment to update the screen.
         * @param view : variable to hold view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (!mIsSelected) {
                mShortcutSourceSelect.onSelectShortcutSource(mSourceType, mProjectionType);
            } else {
                mShortcutSourceSelect.onSelectAlreadyAddedSource(mSourceType);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to handle Tune knob enter button pressed.
     */
    public void handleTuneKnobEnterPressed() {
        if (mSources != null && mSources.size() > mSelectedItemPosition
                && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            int sourceType = mSources.get(mSelectedItemPosition);
            int projectionType = Constants.ProjectionType.NONE;
            if (mProjections.containsKey(sourceType)) {
                projectionType = mProjections.get(sourceType);
            }
            mShortcutSourceSelect.onSelectShortcutSource(sourceType, projectionType);
        } else {
            TraceLog.log(Log.INFO, TAG, "handleTuneKnobEnterPressed else case");
        }
    }

    /**
     * @brief Method returns source selected status.
     * @return source selected status.
     */
    public boolean getIsShortcutAlreadyAdded(int position) {
        int selectedItem = Constants.SourceType.NONE;
        if (mSources != null && mSources.size() > position) {
            int sourceType = mSources.get(position);
            ShortcutData data = Objects.requireNonNull(mSelectedShortcuts).stream()
                    .filter(shortcutData -> shortcutData.getSourceType() == sourceType)
                    .findFirst()
                    .orElse(null);
            if (data != null) {
                selectedItem = data.getSourceType();
            }
        }
        return selectedItem != Constants.SourceType.NONE;
    }
}

