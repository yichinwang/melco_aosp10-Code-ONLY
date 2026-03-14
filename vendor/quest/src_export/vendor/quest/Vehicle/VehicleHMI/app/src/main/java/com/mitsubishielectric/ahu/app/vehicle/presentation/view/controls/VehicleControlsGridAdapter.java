/**
 * @file VehicleControlsGridAdapter.java
 * @brief VehicleControlsGridAdapter to populate Control items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls;

import android.content.Context;
import android.graphics.Rect;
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

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleControlsGridAdapter to populate Control items.
 */
public class VehicleControlsGridAdapter extends RecyclerView.Adapter<VehicleControlsGridAdapter
        .VehicleControlsGridViewHolder> {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of list to store ControlListItem.
     */
    private List<ControlListItem> mControlListItems = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private VehicleControlsGridAdapter.ItemClickListener mListener;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * @param listener : Listener for Recycler View.
     * @brief Constructor class.
     */
    public VehicleControlsGridAdapter(VehicleControlsGridAdapter.ItemClickListener listener) {
        this.mListener = listener;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @param parent   : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleControlsGridViewHolder: Returns a new VehicleControlsGridViewHolder.
     * @brief Called when a new controls grid item need to be created.
     */
    @NonNull
    @Override
    public VehicleControlsGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;

        view = LayoutInflater.from(parent.getContext().getApplicationContext()).inflate(R.layout
                .vehicle_controls_list_item, parent, false);
        TraceLog.exitLog();
        return new VehicleControlsGridViewHolder(view, mListener);
    }

    /**
     * @param holder   : Instance of the VehicleControlsGridViewHolder for the corresponding
     *                 list item.
     * @param position : Position of the current list item.
     * @brief Method to display the data in the Controls list item.
     */
    @Override
    public void onBindViewHolder(@NonNull VehicleControlsGridViewHolder holder, int position) {
        TraceLog.entryLog();
        Context context = holder.mControlsItemMainLayout.getContext().getApplicationContext();
        ControlListItem itemData = mControlListItems.get(position);
        if (itemData != null) {
            holder.mTextViewControlLabel.setText(Util.getStringResource(context,
                    itemData.getTitleKey()));
            if (holder.mImageViewIcon != null) {
                holder.mImageViewIcon.clearColorFilter();
                holder.mImageViewIcon.setImageDrawable(getImageDrawable(context, itemData));
                if (isTextViewAvailableItem(itemData)) {
                    if (itemData.isEnabled()) {
                        holder.mViewGrayedOut.setVisibility(View.GONE);
                        holder.mTextViewControlLabel.setEnabled(true);
                        holder.mControlsItemMainLayout.setEnabled(true);
                        holder.mViewGrayedOut.setEnabled(false);
                        holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                    } else {
                        holder.mViewGrayedOut.setVisibility(View.VISIBLE);
                        holder.mTextViewControlLabel.setEnabled(false);
                        holder.mControlsItemMainLayout.setEnabled(false);
                        holder.mViewGrayedOut.setEnabled(true);
                        holder.mViewGrayedOut.setSoundEffectsEnabled(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    }
                } else {
                    holder.mViewGrayedOut.setVisibility(View.GONE);
                    holder.mTextViewControlLabel.setEnabled(true);
                    holder.mControlsItemMainLayout.setEnabled(true);
                }
            }
            if (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
                holder.mControlsItemMainLayout.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " onTouch");
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID);
                        int i = event.getAction();
                        if (i == MotionEvent.ACTION_DOWN) {
                            mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
                            mActionDown = true;
                            v.setPressed(true);
                        } else if ((i == MotionEvent.ACTION_UP
                                || i == MotionEvent.ACTION_CANCEL)) {
                            if (mActionDown) {
                                mActionDown = false;
                                v.setPressed(false);
                            }
                        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {

                            if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                                    v.getTop() + (int) event.getY()) && mActionDown) {

                                // User moved outside bounds, trigger Not Pressed
                                mActionDown = false;
                                v.setPressed(false);
                            }
                        } else {
                            TraceLog.log(VehicleHmiConstants.TAG, " Touch event getAction " + event.getAction());
                        }
                        if (holder.getAdapterPosition() >= 0 && holder.getAdapterPosition() < getItemCount()) {
                            mListener.onViewTouchEvent(v, holder.getAdapterPosition(), mActionDown);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                    "ControlItem_Position" + holder.getAdapterPosition());
                        }
                        TraceLog.exitLog();

                        return false;
                    }
                });
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "itemData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param itemData Instance of ControlListItem
     * @return textColourValue
     * @brief Method to handle textcolor selection color
     */
    private boolean isTextViewAvailableItem(ControlListItem itemData) {
        boolean isTextViewAvailable = false;
        if ((itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP)) {
            isTextViewAvailable = true;
        }
        return isTextViewAvailable;
    }

    /**
     * @param context Current context
     * @param control Instance of ControlListItem
     * @return drawable icon drawable for the view
     * @brief Method to handle icon selection color
     */
    private Drawable getImageDrawable(Context context, ControlListItem control) {
        TraceLog.entryLog();
        String drawableId = control.getDrawableId();
        Drawable drawable = Util.getImageFromResourceManager(context, drawableId);
        if (drawable != null) {
            TraceLog.log(" control status " + control.getStatus());
            if (control.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                if (control.isEnabled()) {
                    drawable = Util.getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD);
                } else {
                    drawable = Util.getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED);
                }
            } else {
                drawable.clearColorFilter();
            }
        }
        return drawable;
    }

    /**
     * @return Size of control items list
     * @brief Method to return list size
     */
    @Override
    public int getItemCount() {
        return mControlListItems.size();
    }

    /**
     * @param controlListItems Array of control list items
     * @brief Set items to Controls list array
     */
    public void setControlListItems(List<ControlListItem> controlListItems) {
        TraceLog.entryLog();
        if (controlListItems != null) {
            this.mControlListItems = new ArrayList<>(controlListItems);
        }
        notifyDataSetChanged();
        TraceLog.exitLog();

    }

    /**
     * @param controlItem Item to be updated
     * @brief Method to set update control option
     */
    public void setControlListItem(ControlListItem controlItem) {
        int position = mControlListItems.indexOf(controlItem);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION, position);

        if (position >= CommonControlConstants.INDEX_ZERO) {
            int status = controlItem.getStatus();
            mControlListItems.get(position).setStatus(status);
            mControlListItems.get(position).setTitleKey(controlItem.getTitleKey());
            mControlListItems.get(position).setDrawableId(controlItem.getDrawableId());
            mControlListItems.get(position).setCurrentValue(controlItem.getCurrentValue());
            mControlListItems.get(position).setEnabled(controlItem.isEnabled());
            if (controlItem.getControlId() == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                mControlListItems.get(position).setCurrentValue(controlItem.getCurrentValue());
            }
            notifyItemChanged(position);
        }
    }

    /**
     * @brief method to null the instance of mListener.
     */
    public void nullifyInstance() {
        mListener = null;
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @param view     : Represents the view.
         * @param position : List clicked position.
         * @brief Interface for onClick recyclerView.
         */
        void onListClick(View view, int position);

        /**
         * @param view     : Represents the view.
         * @param position : List clicked position.
         * @brief Interface for onClick recyclerView.
         */
        void onViewTouchEvent(View view, int position, boolean status);

        /**
         * @brief Method to play rejection tone;.
         */
        void playRejectionTone(int kind);
    }

    /**
     * @brief This is the view holder class for Controls list.
     */
    public class VehicleControlsGridViewHolder extends CommonRecyclerViewHolder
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
         * View to greyed out list.
         */
        private View mViewGrayedOut;

        /**
         * Listener for Item Click.
         */
        private VehicleControlsGridAdapter.ItemClickListener mListener;

        /**
         * Reference to ControlsListMainLayout.
         */
        private LinearLayout mControlsItemMainLayout;

        /**
         * @param view          Represents the view
         * @param clickListener instance of ItemClickListener
         * @brief Constructor for VehicleControlsGridViewHolder
         */
        public VehicleControlsGridViewHolder(View view, ItemClickListener clickListener) {
            super(view);
            mListener = clickListener;
            mControlsItemMainLayout = view.findViewById(R.id.container_controls_item);
            mTextViewControlLabel = view.findViewById(R.id.text_control_label);
            mImageViewIcon = view.findViewById(R.id.image_control_icon);
            mViewGrayedOut = view.findViewById(R.id.view_grayed_out_list_with_select);
            setListener(view);
            setRootView(mControlsItemMainLayout);
        }
        /**
         * @brief Method to set Listener.
         * @param view View.
         */

        private void setListener(View view) {
            mControlsItemMainLayout.setOnClickListener(this);
            mViewGrayedOut.setOnClickListener(this);
            view.setOnClickListener(this);
        }
        /**
         * Method invoked when the view has been clicked.
         * @param view The view that was clicked.
         */

        @Override
        public void onClick(View view) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " onClick" + getAdapterPosition());
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID, getAdapterPosition());

            if (getAdapterPosition() >= 0 && getAdapterPosition() < mControlListItems.size()) {
                int controlId = mControlListItems.get(getAdapterPosition()).getControlId();
                if (view.getId() == R.id.view_grayed_out_list_with_select) {
                    mListener.playRejectionTone(controlId);
                    mListener.onListClick(view, getAdapterPosition());
                } else {
                    if (!mControlListItems.get(getAdapterPosition()).isEnabled()) {
                        mListener.playRejectionTone(controlId);
                    }
                    mListener.onListClick(view, getAdapterPosition());
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "ControlItem_Position" + getAdapterPosition());
            }
        }
    }

}
