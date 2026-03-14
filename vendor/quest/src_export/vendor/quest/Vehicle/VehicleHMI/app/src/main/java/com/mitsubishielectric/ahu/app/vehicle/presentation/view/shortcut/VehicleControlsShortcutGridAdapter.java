/**
 * @file VehicleControlsShortcutGridAdapter.java
 * @brief VehicleControlsShortcutGridAdapter is to populate the items in Controls shortcut.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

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
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

public class VehicleControlsShortcutGridAdapter extends RecyclerView.Adapter<VehicleControlsShortcutGridAdapter
    .VehicleControlsShortcutGridViewHolder> {

    /**
     * Instance of RecyclerView.
     */
    private static RecyclerView sRecyclerView;

    /**
     * Variable to store Current selected position by Tune Knob.
     */
    private static int sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;

    /**
     * Variable to hold disabled color
     */
    private int mDisabledTextColor;

    /**
     * Variable to hold enabled color
     */
    private int mEnabledTextColor;

    /**
     * Instance of Util class
     */
    private Util mUtil = new Util();

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of list to store ControlListItem.
     */
    private List<ShortcutControlListItem> mShortcutControlItems = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private IVehicleControlsShortcutClickListener mListener;

    /**
     * Variable to store shortcut id.
     */
    private int mShortcutId;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @param context              : Current Context.
     * @param shortcutId           : widget id of shortcut.
     * @param shortcutControlItems : Shortcut items
     * @brief Constructor class.
     */
    public VehicleControlsShortcutGridAdapter(Context context, ArrayList<ShortcutControlListItem> shortcutControlItems,
                                              int shortcutId) {
        mContext = context.getApplicationContext();
        mShortcutId = shortcutId;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        if (shortcutControlItems != null) {
            mShortcutControlItems = (List<ShortcutControlListItem>) shortcutControlItems.clone();
        } else {
            mShortcutControlItems.clear();
        }
        mDisabledTextColor = Util.getColorFromResourceManager(mContext, UiResourceConstant.COLOR_DISABLED_TEXT);
        mEnabledTextColor = Util.getColorFromResourceManager(mContext, UiResourceConstant.COLOR_TEXT_WHITE);
    }

    /**
     * @param parent   : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleControlsShortcutGridViewHolder: Returns a new VehicleControlsShortcutGridViewHolder.
     * @brief Called when a new shortcut controls grid item need to be created.
     */
    @NonNull
    @Override
    public VehicleControlsShortcutGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout
            .controls_shortcut_list_item, parent, false);
        TraceLog.exitLog();
        return new VehicleControlsShortcutGridViewHolder(view);
    }

    /**
     * @param holder   : Instance of the VehicleControlsGridViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     * @brief Method to display the data in the ControlsShortcut list item.
     */
    @Override
    public void onBindViewHolder(@NonNull VehicleControlsShortcutGridViewHolder holder, int position) {
        TraceLog.entryLog();
        Context context = holder.mControlsItemMainLayout.getContext().getApplicationContext();
        ShortcutControlListItem itemData = mShortcutControlItems.get(position);
        holder.mTextViewControlLabel.setText(Util.getStringResource(context,
            itemData.getTitleKey()));
        holder.mImageViewIcon.clearColorFilter();
        holder.mImageViewIcon.setImageDrawable(getImageDrawable(context, itemData));
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "List Items are " + itemData.getControlId());
        int controlId = itemData.getControlId();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_GRID_ADAPTER, "onBindViewHolder"
                + itemData.getControlShortcutId(), "Enabled" + itemData.isEnabled());
        if (itemData.getControlShortcutId() != VehicleHmiConstants.INVALID_INT_VALUE) {
            holder.mShortcutLayout.setEnabled(false);
            holder.mShortcutDisableView.setVisibility(View.VISIBLE);
            holder.mTextViewControlLabel.setTextColor(mDisabledTextColor);
            holder.mImageViewIcon.setImageDrawable(mUtil.getControlDrawableShortcut(mContext, controlId, false));
            holder.mShortcutDisableView.setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        } else if (!itemData.isEnabled() && itemData.getControlShortcutId() == VehicleHmiConstants.INVALID_INT_VALUE) {
            holder.mShortcutLayout.setEnabled(true);
            holder.mShortcutDisableView.setVisibility(View.GONE);
            holder.mTextViewControlLabel.setTextColor(mEnabledTextColor);
            holder.mImageViewIcon.setImageDrawable(mUtil.getControlDrawableShortcut(mContext, controlId, true));
            holder.mShortcutDisableView.setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {
            holder.mShortcutLayout.setEnabled(true);
            holder.mShortcutDisableView.setVisibility(View.GONE);
            holder.mTextViewControlLabel.setTextColor(mEnabledTextColor);
            holder.mImageViewIcon.setImageDrawable(mUtil.getControlDrawableShortcut(mContext, controlId, true));
            holder.mShortcutDisableView.setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            Util.saveEcMirrorWidgetId(context, VehicleHmiConstants.PREFS_KEY_EC_MIRROR, 0);
        }
        holder.updateTuneKnobForGridLayout(position, sSelectedItemPosition, true);
        TraceLog.exitLog();
    }

    /**
     * @param mListener : IVehicleControlsShortcutClickListener listener.
     * @brief Method to add click listener.
     */
    public void setClickListener(IVehicleControlsShortcutClickListener mListener) {
        this.mListener = mListener;
    }

    /**
     * @param context Current context
     * @param control Instance of ShortcutControlListItem
     * @return drawable icon drawable for the view
     * @brief Method to handle icon selection color
     */
    private Drawable getImageDrawable(Context context, ShortcutControlListItem control) {
        TraceLog.entryLog();
        String drawableId = control.getDrawableId();
        Drawable drawable = Util.getImageFromResourceManager(context, drawableId);
        drawable.clearColorFilter();
        return drawable;
    }

    /**
     * @return Size of control items list
     * @brief Method to return list size
     */
    @Override
    public int getItemCount() {
        TraceLog.log("Items count " + mShortcutControlItems.size());
        return mShortcutControlItems.size();
    }

    /**
     * @param shortcutControlItems Array of control list items
     * @brief Set items to Shortcut Controls list array
     */
    public void setControlListItems(List<ShortcutControlListItem> shortcutControlItems) {
        TraceLog.entryLog();
        if (shortcutControlItems != null) {
            this.mShortcutControlItems = new ArrayList<>(shortcutControlItems);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Shortcut control List Items are "
                + mShortcutControlItems.size());
        } else {
            this.mShortcutControlItems.clear();
        }
        sSelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for Controls list in shortcut.
     */
    public class VehicleControlsShortcutGridViewHolder extends CommonRecyclerViewHolder
        implements View.OnClickListener {

        /**
         * TextView for storing the Control item label.
         */
        private final TextView mTextViewControlLabel;

        /**
         * ImageView for control icon
         */
        private final ImageView mImageViewIcon;

        /**
         * Reference to ControlsListMainLayout in shortcut.
         */
        private RelativeLayout mControlsItemMainLayout;

        /**
         * Reference to parent of Shortcut items.
         */
        private final RelativeLayout mShortcutLayout;

        /**
         * Reference to Shortcut disable view.
         */
        private final View mShortcutDisableView;

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * @param view Represents the view
         * @brief Constructor for VehicleControlsGridViewHolder
         */
        public VehicleControlsShortcutGridViewHolder(View view) {
            super(view);
            mControlsItemMainLayout = view.findViewById(R.id.shortcut_source_selection_recycler_view_item_rl);
            mShortcutLayout = view.findViewById(R.id.rl_shortcut_parent);
            mShortcutDisableView = view.findViewById(R.id.view_grayed_out_shortcut);
            mTextViewControlLabel = view.findViewById(R.id.shortcut_source_list_item_source_name_text_view);
            mImageViewIcon = view.findViewById(R.id.shortcut_source_list_item_image_view);
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            setRootView(mControlsItemMainLayout);
            //setCommonSelector();
            setListener(view);
        }
        /**
         * @brief Method to set Listener.
         * @param view : Represents the view.
         */

        private void setListener(View view) {
            view.setOnClickListener(this);
            mShortcutLayout.setOnClickListener(this);
            mShortcutDisableView.setOnClickListener(this);
        }

        /**
         * @param view : variable to hold view.
         * @brief Method to handle shortcut item clicks. On clicking the the source list.
           item, it will be informed to the SourceSelectionAction fragment to update the screen.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (view.getId() == R.id.rl_shortcut_parent) {
                try {
                    TraceLog.log(Log.INFO, "ShortcutGridAdapter", "CLick called shrtcutId:"
                            + mShortcutControlItems.get(getAdapterPosition()).getControlShortcutId());
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_GRID_ADAPTER,
                            "updated Ids" + "CLick called shrtcutId:"
                                    + mShortcutControlItems.get(getAdapterPosition()).getControlShortcutId()
                                    + "Shortcut id" + mShortcutId);
                    if (mListener != null) {
                        if (itemView.isEnabled()) {
                            mListener.onSelectShortcutSource(mShortcutId,
                                    mShortcutControlItems.get(getAdapterPosition()));
                        } else {
                            mListener.onSelectAlreadyAddedSource(
                                    mShortcutControlItems.get(getAdapterPosition()));
                        }
                    }
                } catch (ArrayIndexOutOfBoundsException ex) {
                    TraceLog.exceptionLog(" vehiclesettingdetailadapter ", ex);
                }
            } else if (view.getId() == R.id.view_grayed_out_shortcut) {
                if (mListener != null) {
                    mListener.playRejectionTone();
                }
            } else {
                TraceLog.log(Log.INFO, "ShortcutGridAdapter", "CLick not called");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to update the selected position by Tune knob scroll.
     * @param position : selected item position.
     * @param handleNotifySetChanged : boolean to check notify.
     */
    public void updateSelectedListItem(int position, boolean handleNotifySetChanged) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateSelectedListItem position:"
                + position + "handleNotifySetChanged:" + handleNotifySetChanged);
        sSelectedItemPosition = position;
        if (handleNotifySetChanged) {
            notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @param recyclerView : Reference to RecyclearView.
     * @brief Called once attached to RecyclearView.
     */
    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.sRecyclerView = recyclerView;
    }

    /**
     * @brief Method to handle Tune knob enter button pressed.
     */
    public void handleTuneKnobEnterPressed() {
        TraceLog.entryLog();
        try {
            RecyclerView.ViewHolder tempViewHolder = sRecyclerView
                    .findViewHolderForAdapterPosition(sSelectedItemPosition);
            if (tempViewHolder != null) {
                if (tempViewHolder instanceof VehicleControlsShortcutGridAdapter
                        .VehicleControlsShortcutGridViewHolder) {
                    VehicleControlsShortcutGridViewHolder holder =
                            (VehicleControlsShortcutGridViewHolder) tempViewHolder;
                    if (mListener != null) {
                        if (holder.mShortcutLayout.isEnabled()) {
                            mListener.onSelectShortcutSource(mShortcutId,
                                    mShortcutControlItems.get(sSelectedItemPosition));
                        } else {
                            mListener.playRejectionTone();
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, "ShortcutGridAdapter",
                        "Not an instance of VehicleControlsShortcutGridViewHolder");
            }
        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
            TraceLog.exceptionLog(" VehicleSettingDetailAdapter handleTuneKnobEnterPressed ",
                    arrayIndexOutOfBoundsException);
        }
        TraceLog.exitLog();
    }
}
