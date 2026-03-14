/**
 * @file VehicleCameraGridAdapter.java
 * @brief VehicleControlsGridAdapter to populate Control items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleCameraGridAdapter to populate Control items.
 */
public class VehicleCameraGridAdapter extends RecyclerView.Adapter<VehicleCameraGridAdapter
        .VehicleCameraGridViewHolder> {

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
    private VehicleCameraGridAdapter.ItemClickListener mListener;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance of action tracker.
     */
    private int mCameraItemKind;

    /**
     * * Variable to hold mouse X coordinate.
     */
    private float mX = 0;

    /**
     * Variable to hold mouse Y coordinate.
     */
    private float mY = 0;

    /**
     * @brief Constructor class.
     * @param listener : Listener for Recycler View.
     */
    public VehicleCameraGridAdapter(VehicleCameraGridAdapter.ItemClickListener listener) {
        this.mListener = listener;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @brief Called when a new controls grid item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleCameraGridViewHolder: Returns a new VehicleCameraGridViewHolder.
     */
    @NonNull
    @Override
    public VehicleCameraGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;

        view = LayoutInflater.from(parent.getContext().getApplicationContext()).inflate(R.layout
                .vehicle_camera_list_item, parent, false);
        TraceLog.exitLog();
        return new VehicleCameraGridViewHolder(view, mListener);
    }

    /**
     * @brief Method to display the data in the Controls list item.
     * @param holder : Instance of the VehicleCameraGridViewHolder for the corresponding
     *              list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull VehicleCameraGridViewHolder holder, int position) {
        TraceLog.entryLog();
        Context context = holder.mControlsItemMainLayout.getContext().getApplicationContext();
        ControlListItem itemData = mControlListItems.get(position);
        if (itemData != null) {
            holder.mTextViewControlLabel.setText(Util.getStringResource(context,
                    itemData.getTitleKey()));

            if (holder.mImageViewIcon != null) {
                holder.mImageViewIcon.clearColorFilter();
                holder.mImageViewIcon.setImageDrawable(getImageDrawable(context, itemData));
                holder.mImageViewFavoriteIconLayout.setVisibility(View.VISIBLE);
                if (mCameraItemKind == VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE) {
                    holder.mImageViewFavoriteIcon.setImageDrawable(Util.getImageFromResourceManager(
                            holder.itemView.getContext().getApplicationContext(),
                            UiResourceConstant.IC_CAMERA_FAVORITE));
                } else {
                    if (itemData.getFavoriteStatus()) {
                        holder.mImageViewFavoriteIcon.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext().getApplicationContext(),
                                UiResourceConstant.IC_CAMERA_FAVORITE));
                    } else {
                        holder.mImageViewFavoriteIcon.setImageDrawable(Util.getImageFromResourceManager(
                                holder.itemView.getContext().getApplicationContext(),
                                UiResourceConstant.IC_CAMERA_UNFAVORITE));
                    }
                }

                if (isTextViewAvailableItem(itemData)) {
                    if (itemData.isEnabled()) {
                        holder.mTextViewControlLabel.setEnabled(true);
                    } else {
                        holder.mTextViewControlLabel.setEnabled(false);
                        if (itemData.getRejectionStatus() == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            holder.mControlsItemMainLayout.setSoundEffectsEnabled(VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_FALSE);
                        }

                    }
                } else {
                    holder.mTextViewControlLabel.setEnabled(true);
                    TraceLog.log(Log.INFO, "Text Not Disabled", "Trailer" + itemData.getControlId());
                }

            }
            TraceLog.exitLog();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "itemData is null");
        }
    }

    /**
     * @brief Method to handle textcolor selection color
     * @param itemData Instance of ControlListItem
     * @return textColourValue
     */
    private boolean isTextViewAvailableItem(ControlListItem itemData) {
        boolean isTextViewAvailable = false;
        if ((itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.LEFT_MIRROR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.RIGHT_MIRROR_VIEW)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_AUX_CAMERA_1)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_AUX_CAMERA_2)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_CARGO_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TRAILER_REVERSE_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_FWD_FACING_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_SURROUND_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_REAR_VIEW_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_TOP_PLUS_REAR_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA)
                || (itemData.getControlId() == VsmServiceInterfaceConstants
                .Kind.VEHICLE_REAR_CROSS_PATH_CAMERA)) {
            isTextViewAvailable = true;
        }
        return isTextViewAvailable;
    }

    /**
     * @brief Method to handle icon selection color
     * @param context Current context
     * @param control Instance of ControlListItem
     * @return drawable icon drawable for the view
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
                if (control.getStatus() == VehicleHmiConstants.ControlStatus.SELECTED) {
                    int selectedColor = Util.getColorFromResourceManager(context,
                            UiResourceConstant.COLOR_SELECTED);
                    drawable.setColorFilter(new PorterDuffColorFilter(selectedColor,
                            PorterDuff.Mode.SRC_IN));
                } else {
                    TraceLog.log(" Control status not selected");
                }
            }
        }
        return drawable;
    }

    /**
     * @brief Method to return list size
     * @return Size of control items list
     */
    @Override
    public int getItemCount() {
        TraceLog.log("Items count " + mControlListItems.size());
        return mControlListItems.size();
    }

    /**
     * @brief Set items to Controls list array
     * @param controlListItems Array of control list items
     */
    public void setControlListItems(List<ControlListItem> controlListItems, int kind) {
        TraceLog.entryLog();
        mCameraItemKind = kind;
        if (controlListItems != null) {
            this.mControlListItems = new ArrayList<>(controlListItems);
        }
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set update control option
     * @param controlItem Item to be updated
     */
    public void setControlListItem(ControlListItem controlItem) {
        int position = mControlListItems.indexOf(controlItem);
        TraceLog.log(" position " + position);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_POSITION, position);

        if (position >= CommonControlConstants.INDEX_ZERO) {
            int status = controlItem.getStatus();
            mControlListItems.get(position).setStatus(status);
            mControlListItems.get(position).setTitleKey(controlItem.getTitleKey());
            mControlListItems.get(position).setDrawableId(controlItem.getDrawableId());
            mControlListItems.get(position).setCurrentValue(controlItem.getCurrentValue());
            mControlListItems.get(position).setEnabled(controlItem.isEnabled());
            mControlListItems.get(position).setFavoriteStatus(controlItem.getFavoriteStatus());
            if (status == VehicleHmiConstants.ControlStatus.DISABLED) {
                mControlListItems.get(position).setRejectionStatus(controlItem.getRejectionStatus());
            }
            notifyItemChanged(position);
        }
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @param view : Represents the view.
         * @brief Interface for onClick recyclerView.
         */
        void onListClick(View view, ControlListItem controlListItem);

        /**
         * @param view     : Represents the view.
         * @param position : List clicked position.
         * @brief Interface for onClick favorite item from recyclerView.
         */
        void onListFavoriteClick(View view, int position, boolean value);

        /**
         * @param view     : Represents the view.
         * @param position : List clicked position.
         * @brief Interface for onClick recyclerView.
         */
        void onViewTouchEvent(View view, int position, boolean status);

        /**
         * @brief Interface for handling empty favorite item click.
         */
        void updateEmptyFavoriteText();

        /**
         * @brief Interface for handling rejection tune.
         */
        void playRejectionTone();

        /**
         * @brief Interface for handling click tune.
         */
        void playClickTone();
    }

    /**
     * @brief This is the view holder class for Camera list.
     */
    public class VehicleCameraGridViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener, View.OnTouchListener {

        /**
         * TextView for storing the Control item label.
         */
        private final TextView mTextViewControlLabel;

        /**
         * ImageView for camera icon
         */
        private final ImageView mImageViewIcon;

        /**
         * ImageView for camera favorite icon
         */
        private final ImageView mImageViewFavoriteIcon;

        /**
         * Relative layout for favorite layout
         */
        private final RelativeLayout mImageViewFavoriteIconLayout;

        /**
         * RelativeLayout for remove aux
         */
        private final RelativeLayout mImageViewEditIconLayout;

        /**
         * ImageView for close icon
         */
        private final ImageView mImageViewEditIcon;

        /**
         * RelativeLayout for main layout.
         */
        private RelativeLayout mControlsItemMainLayout;

        /**
         * Listener for Item Click.
         */
        private VehicleCameraGridAdapter.ItemClickListener mListener;


        /**
         * @brief Constructor for VehicleCameraGridViewHolder
         * @param view Represents the view
         * @param clickListener instance of ItemClickListener
         */
        public VehicleCameraGridViewHolder(View view, ItemClickListener clickListener) {
            super(view);
            mListener = clickListener;
            mControlsItemMainLayout = view.findViewById(R.id.view_grayed_out_list_with_select);
            mTextViewControlLabel = view.findViewById(R.id.text_control_label);
            mImageViewIcon = view.findViewById(R.id.image_control_icon);
            mImageViewEditIconLayout = view.findViewById(R.id.relative_layout_edit);
            mImageViewFavoriteIcon = view.findViewById(R.id.image_favorite_icon);
            mImageViewFavoriteIconLayout = view.findViewById(R.id.relative_layout_favorite);
            mImageViewEditIcon = view.findViewById(R.id.image_edit_icon);
            setListener(view);
            setRootView(mControlsItemMainLayout);
        }

        /**
         * @brief Method to set Listener.
         * @param view view.
         */
        private void setListener(View view) {
            mControlsItemMainLayout.setOnClickListener(this);
            mControlsItemMainLayout.setOnTouchListener(this);
            mImageViewFavoriteIconLayout.setOnTouchListener(this);
            mImageViewFavoriteIconLayout.setOnClickListener(this);
            mImageViewEditIconLayout.setOnClickListener(this);
        }


        /**
         * Method invoked when the view has been clicked.
         * @param view The view that was clicked.
         */
        @Override
        public void onClick(View view) {
            TraceLog.log(Log.INFO, "CAMERA", "onClick called");
        }

        /**
         * Method invoked when the view has been clicked.
         * @param v The view that was clicked.
         */
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            TraceLog.entryLog();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN: {
                    mX = event.getRawX();
                    mY = event.getRawY();
                    v.setPressed(true);
                    break;
                }
                case MotionEvent.ACTION_MOVE: {
                    v.setPressed(false);
                    break;
                }
                case MotionEvent.ACTION_UP: {
                    if (Math.abs(event.getRawX() - mX) < 50 && Math.abs(event.getRawY() - mY) < 50) {
                        try {
                            handleOnClick(v);
                        } catch (ArrayIndexOutOfBoundsException e) {
                            Log.i("mandroid.cn", e.getMessage());
                        }
                    } else {
                        Log.i("mandroid.cn", "button has moved");
                    }
                    v.setPressed(false);
                    break;
                }
                case MotionEvent.ACTION_CANCEL: {
                    v.setPressed(false);
                    break;
                }
                default:
                    Log.d("mandroid.cn", "default");

            }
            return true;
        }

        /**
         * Method invoked when the view has been clicked.
         * @param view The view that was clicked.
         */
        private void handleOnClick(View view) {
            if (getAdapterPosition() >= 0 && getAdapterPosition() < mControlListItems.size()) {
                ControlListItem itemData = mControlListItems.get(getAdapterPosition());
                if (view.getId() == R.id.relative_layout_favorite) {
                    boolean favStatus;
                    TraceLog.log(Log.INFO, "CAMERA",
                            "Favourite PRESSED ControlId :: "
                                    + mControlListItems.get(getAdapterPosition()).getControlId());
                    if (mControlListItems.get(getAdapterPosition()).getFavoriteStatus()) {
                        favStatus = false;
                    } else {
                        favStatus = true;
                    }
                    mListener.playClickTone();
                    mControlListItems.get(getAdapterPosition()).setFavoriteStatus(favStatus);
                    mListener.onListFavoriteClick(view, mControlListItems.get(getAdapterPosition()).getControlId(),
                            favStatus);
                    if (mCameraItemKind == VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE) {
                        mControlListItems.remove(getAdapterPosition());
                    }
                    notifyDataSetChanged();
                    if (mControlListItems.size() == 0) {
                        mListener.updateEmptyFavoriteText();
                    }
                } else if (view.getId() == R.id.relative_layout_edit) {
                    TraceLog.log(Log.INFO, "CAMERA",
                            "EDIT PRESSED ControlId :: " + mControlListItems.get(getAdapterPosition()).getControlId());
                } else {
                    TraceLog.log(Log.INFO, "CAMERA",
                            "Item clicked ControlId :: " + mControlListItems.get(getAdapterPosition()).getControlId());
                    if (itemData.isEnabled()) {
                        mListener.playClickTone();
                        mListener.onListClick(view, mControlListItems.get(getAdapterPosition()));
                    } else {
                        if (itemData.getRejectionStatus() == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            mListener.playRejectionTone();
                        } else {
                            mListener.onListClick(view, mControlListItems.get(getAdapterPosition()));
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "CameraItem_Position" + getAdapterPosition());
            }
        }

    }
}




