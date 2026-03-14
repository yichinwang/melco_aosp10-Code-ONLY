/**
 * @file       EngModeListAdapter.java
 * @brief      EngModeListAdapter to show view of EngMode.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief EngModeListAdapter is the adapter class for the EngMode List Recycler View.
 */
public class EngModeListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Instance of list to store EngModeListItem.
     */
    private List<EngModeListItem> mEngModeListItems = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private EngModeListAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * @brief Constructor class.
     * @param engModeListItems : Pass the EngMode list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public EngModeListAdapter(List<EngModeListItem> engModeListItems,
                              EngModeListAdapter.ItemClickListener listener, boolean clickable) {
        TraceLog.entryLog();
        if (mEngModeListItems != null) {
            mEngModeListItems.clear();
            mEngModeListItems.addAll(engModeListItems);
        }
        this.mListener = listener;
        this.mClickable = clickable;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new EngMode list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return EngModeListViewHolder : Returns a new EngModeListViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                      int viewType) {
        TraceLog.entryLog();
        View view;
        RecyclerView.ViewHolder viewHolder;
        if (viewType == EngModeHmiConstants.ButtonType.SELECTOR) {
            view = getChildView(parent, R.layout.engmode_details_item);
            viewHolder = new EngModeListAdapter.EngModeSelectListViewHolder(view, mListener, mClickable);
        } else {
            view = getChildView(parent, R.layout.engmode_list_item);
            viewHolder = new EngModeListAdapter.EngModeListViewHolder(view, mListener,
                    mClickable);

        }
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Method to display the data in the EngMode list item.
     * @param holder : Instance of the EngModeListViewHolder for the corresponding
     *              list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TraceLog.entryLog();
        if (holder.getItemViewType() == EngModeHmiConstants.ButtonType.SELECTOR) {
            if (mEngModeListItems.size() > position) {
                EngModeListItem engModeItemData = mEngModeListItems.get(position);
                if (engModeItemData != null) {
                    String settingPropertyName = holder.itemView.getResources()
                            .getString(mUtil.propertyToString(engModeItemData
                                    .getPropertyId()));
                    ((EngModeListAdapter.EngModeSelectListViewHolder) holder)
                            .mTextViewEngModePropertyName.setText(settingPropertyName);
                }
            }
        } else {
            if (mEngModeListItems.size() > position) {
                EngModeListItem engModeItemData = mEngModeListItems.get(position);
                if (engModeItemData != null) {
                    String settingPropertyName = holder.itemView.getResources()
                            .getString(mUtil.propertyToString(engModeItemData
                                    .getPropertyId()));
                    ((EngModeListAdapter.EngModeListViewHolder) holder)
                            .mTextViewEngModePropertyName.setText(settingPropertyName);
                    ((EngModeListAdapter.EngModeListViewHolder) holder)
                            .mTextViewEngModePropertyName.setText(settingPropertyName);
                }
            }

        }

    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemViewType(int position) {
        return mUtil.getButtonType(mEngModeListItems.get(position).getPropertyId());
    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mEngModeListItems.size();
    }

    /**
     * @brief Method to get child layout of the recycler view.
     * @param parent : Parent view group.
     * @param layoutId : Child layout Id.
     * @return view : Child view of the recycler view.
     */
    private View getChildView(ViewGroup parent, int layoutId) {
        TraceLog.entryLog();
        View view = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent,
                    false);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This is the view holder class for EngMode list.
     */
    public  class EngModeListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewEngModePropertyName;

        /**
         * Listener for Item Click.
         */
        private EngModeListAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for EngModeListViewHolder.
         * @param view : Represents the view.
         */
        EngModeListViewHolder(View view, ItemClickListener listener,
                              boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mListener = listener;
            mTextViewEngModePropertyName = view.findViewById(R.id.text_view_label);
            view.setOnClickListener(EngModeListViewHolder.this);
            view.setClickable(clickable);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param v : view.
         */
        @Override
        public void onClick(View v) {
            mListener.onListClick(v, getAdapterPosition());
        }

    }

    private class EngModeSelectListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {
        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewEngModePropertyName;

        /**
         * Listener for Item Click.
         */
        private EngModeListAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for EngModeListViewHolderWithArrow.
         * @param view : Represents the view.
         */
        EngModeSelectListViewHolder(View view, EngModeListAdapter
                .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mListener = listener;
            mTextViewEngModePropertyName = view.findViewById(R.id.text_view_property_name);
            view.setOnClickListener(EngModeSelectListViewHolder.this);
            view.setClickable(clickable);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param view : view clicked
         */
        @Override
        public void onClick(View view) {
            mListener.onListClick(view, getAdapterPosition());
        }
    }


    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @brief Interface for onClick recyclerView.
         * @param view : view
         * @param position : index
         */
        void onListClick(View view, int position);
    }
}
