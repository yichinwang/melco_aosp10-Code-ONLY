/**
 * @file      ComfortShortcutGridAdapter.java
 * @brief     ComfortShortcutGridAdapter is to populate the items in Comfort shortcut.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

import static com.mitsubishielectric.ahu.app.climate.common.components.Util.getColorResource;
import static com.mitsubishielectric.ahu.app.climate.common.components.Util.getStringResource;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Adapter for Comfort Shortcuts.
 */
public class ComfortShortcutGridAdapter extends RecyclerView.Adapter<ComfortShortcutGridAdapter
        .VehicleComfortShortcutGridViewHolder>  {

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
    //private Util mUtil = new Util();

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of list to store ComfortListItem.
     */
    private List<ComfortShortcutListItem> mShortcutComfortItems = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private IVehicleComfortShortcutClickListener mListener;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store shortcut id.
     */
    private int mShortcutId;

    /**
     * @brief Constructor class.
     * @param context : Current Context.
     * @param shortcutId : widget id of shortcut.
     * @param shortcutComfortItems : Shortcut items
     */
    public ComfortShortcutGridAdapter(Context context, List<ComfortShortcutListItem> shortcutComfortItems,
                                      int shortcutId) {
        TraceLog.entryLog();
        mContext = context;
        mShortcutId = shortcutId;
        if (shortcutComfortItems != null) {
            mShortcutComfortItems = new ArrayList<>(shortcutComfortItems);
        }
        mDisabledTextColor = getColorResource(mContext, ResourceConstants.COLOR_WIDGET_TEXT_DISABLED);
        mEnabledTextColor = getColorResource(mContext, ResourceConstants.COLOR_WIDGET_TEXT_DEFAULT);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new shortcut controls grid item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return VehicleComfortShortcutGridViewHolder: Returns a new VehicleComfortShortcutGridViewHolder.
     */
    @NonNull
    @Override
    public VehicleComfortShortcutGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                .item_shortcut_view, parent, false);
        TraceLog.exitLog();
        return new VehicleComfortShortcutGridViewHolder(view);
    }

    /**
     * @brief Method to display the data in the ComfortShortcut list item.
     * @param holder : Instance of the VehicleComfortGridViewHolder for the corresponding
     *              list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull VehicleComfortShortcutGridViewHolder holder, int position) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        Context context = holder.mComfortItemMainLayout.getContext();
        ComfortShortcutListItem itemData = mShortcutComfortItems.get(position);
        holder.mTextViewComfortLabel.setText(getStringResource(context,
                itemData.getTitleKey()));
        holder.mImageViewIcon.clearColorFilter();
        //holder.mImageViewIcon.setImageDrawable(getImageDrawable(context, itemData));
        TraceLog.log(Log.INFO, Constants.TAG, "List Items are " + itemData);
        TraceLog.log(Log.INFO, Constants.TAG, "Shortcut comfortId : "
                + itemData.getComfortShortcutId());
        mLogUtility.info(Constants.LOG_COMFORT_SHORTCUT_GRID_ADAPTER,
                "Status " + itemData.getStatus() + "Shortcut comfortId : " + itemData.getComfortShortcutId());

        int comfortId = itemData.getComfortId();
        if (itemData.getComfortShortcutId() != ComfortSeatInterfaceConstants.INVALID_VALUE) {
            holder.itemView.setEnabled(false);
            holder.mTextViewComfortLabel.setTextColor(mDisabledTextColor);
            holder.mImageViewIcon.setImageDrawable(Util.getInstance().getComfortListItemDrawable(mContext,
                    comfortId, false));
            holder.mImageViewIcon.setEnabled(false);
            holder.mTextViewComfortLabel.setEnabled(false);
        } else {
            holder.itemView.setEnabled(true);
            holder.mTextViewComfortLabel.setTextColor(mEnabledTextColor);
            holder.mImageViewIcon.setImageDrawable(Util.getInstance().getComfortListItemDrawable(mContext,
                    comfortId, true));
            holder.mImageViewIcon.setEnabled(true);
            holder.mTextViewComfortLabel.setEnabled(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add click listener.
     * @param mListener : IVehicleComfortShortcutClickListener listener.
     */
    public void setClickListener(IVehicleComfortShortcutClickListener mListener) {
        TraceLog.entryLog();
        this.mListener = mListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return list size
     * @return Size of control items list
     */
    @Override
    public int getItemCount() {
        TraceLog.log("Items count " + mShortcutComfortItems.size());
        return mShortcutComfortItems.size();
    }

    /**
     * @brief Set items to Shortcut Comfort list array
     * @param shortcutComfortItems Array of control list items
     */
    public void setComfortListItems(List<ComfortShortcutListItem> shortcutComfortItems) {
        TraceLog.entryLog();
        if (shortcutComfortItems != null) {
            this.mShortcutComfortItems = new ArrayList<>(shortcutComfortItems);
        }
        TraceLog.log(Log.INFO, Constants.TAG, "Shortcut control List Items are "
                + mShortcutComfortItems.size());
        notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for Comfort list in shortcut.
     */
    public class VehicleComfortShortcutGridViewHolder extends CommonRecyclerViewHolder
            implements View.OnClickListener,  ITouchToneListener {

        /**
         * TextView for storing the Comfort item label.
         */
        private final TextView mTextViewComfortLabel;

        /**
         * ImageView for comfort icon
         */
        private final ImageView mImageViewIcon;

        /**
         * Reference to ComfortListMainLayout in shortcut.
         */
        private CustomRelativeLayout mComfortItemMainLayout;


        /**
         * @brief Constructor for VehicleComfortGridViewHolder
         * @param view Represents the view
         */
        public VehicleComfortShortcutGridViewHolder(View view) {
            super(view);
            mComfortItemMainLayout = view.findViewById(R.id.comfort_item_container_view);
            mTextViewComfortLabel = view.findViewById(R.id.text_view_shortcut_name);
            mImageViewIcon = view.findViewById(R.id.image_view_shortcut_icon);
            setRootView(mComfortItemMainLayout);
            //setCommonSelector();
            mComfortItemMainLayout.setOnTouchListener((v, event) -> false);
            mComfortItemMainLayout.setOnTouchToneListener(this);
            view.setOnClickListener(this);
        }


        /**
         * @brief Method to handle shortcut item clicks. On clicking the the source list.
         *        item, it will be informed to the SourceSelectionAction fragment to update the screen.
         * @param view : variable to hold view.
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (mListener != null) {
                if (itemView.isEnabled()) {
                    mListener.onSelectShortcutSource(mShortcutId, mShortcutComfortItems.get(getAdapterPosition()));
                } else {
                    mListener.onSelectAlreadyAddedSource(mShortcutComfortItems.get(getAdapterPosition()));
                }
                TraceLog.log(Log.INFO, "ComfortShortcutGridAdap", "shortcutId" + mShortcutId
                        + ",itemEnable: " + itemView.isEnabled() + ",adapterPos: "
                        + mShortcutComfortItems.get(getAdapterPosition()));
                mLogUtility.info(Constants.LOG_COMFORT_SHORTCUT_GRID_ADAPTER,
                        "ComfortShortcutGridAdap" + "shortcutId" + mShortcutId
                                + ",itemEnable: " + itemView.isEnabled());
            } else {
                TraceLog.log(Log.WARN, "ComfortShortcutGridAdap", "mListener null");
            }
            TraceLog.exitLog();
        }

        @Override
        public boolean onTouched(View view) {
            TraceLog.log(Log.INFO, "ComfortShortcutGridAdap", "onTouched");
            return Util.getInstance().playSoundEffect(mContext, view);
        }
    }

}
