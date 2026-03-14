/**
 * @file        DealerModeListAdapter.java
 * @brief       DealerModeListAdapter to show view of DealerMode.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.dealermode.R;
import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief DealerModeListAdapter is the adapter class for the DealerMode List Recycler View.
 */
public class DealerModeListAdapter extends
        RecyclerView.Adapter<DealerModeListAdapter.DealerModeListViewHolder> {

    /**
     * Instance of list to store DealerModeListItem.
     */
    private List<DealerModeListItem> mDealerModeListItems = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private DealerModeListAdapter.ItemClickListener mListener;

    /**
     * Instance of boolean to set clickable action on recycler view.
     */
    private boolean mClickable;


    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor class.
     * @param dealerModeListItems : Pass the DealerMode list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public DealerModeListAdapter(
            List<DealerModeListItem> dealerModeListItems,
            DealerModeListAdapter.ItemClickListener listener, boolean clickable) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        if (dealerModeListItems != null) {
            mDealerModeListItems.clear();
            this.mDealerModeListItems.addAll(dealerModeListItems);
        }
        this.mListener = listener;
        this.mClickable = clickable;
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a new DealerMode list item need to be created.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return DealerModeListViewHolder: Returns a new DealerModeListViewHolder.
     */
    @NonNull
    @Override
    public DealerModeListViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        TraceLog.entryLog();

        View view = null;
        if (parent != null && mDealerModeListItems.size() > viewType) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .dealermode_list_item, parent, false);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_LIST_VIEW_HOLDER);
        }
        TraceLog.exitLog();
        return new DealerModeListViewHolder(view, mListener, mClickable);
    }

    /**
     * @brief Method to display the data in the DealerMode list item.
     * @param holder : Instance of the DealerModeListViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull DealerModeListViewHolder holder, int position) {
        TraceLog.entryLog();
        if (mDealerModeListItems.size() > position) {
            DealerModeListItem dealerModeListItemData = mDealerModeListItems.get(position);
            DealerModeListViewHolder dealerModeListViewHolder = holder;
            if (dealerModeListItemData != null) {
                String dealerModePropertyName = holder.itemView.getResources()
                        .getString(mUtil.propertyToString(dealerModeListItemData
                                .getPropertyId()));
                int buttonType = mUtil.getButtonType(dealerModeListItemData.getPropertyId());
                dealerModeListViewHolder.mTextViewDealerModePropertyName
                        .setText(dealerModePropertyName);
                switch (buttonType) {
                    case DealerModeHmiConstants.ButtonType.ARROW_BUTTON:
                        dealerModeListViewHolder.mImageArrowIcon.setVisibility(View.VISIBLE);
                        dealerModeListViewHolder.mRelativLayoutListItem.setClickable(true);
                        break;
                    case DealerModeHmiConstants.ButtonType.DEFAULT_TEXT:
                        dealerModeListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.VISIBLE);
                        dealerModeListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        String dealerModePropertyValue = dealerModeListItemData.getPropertyValue();
                        dealerModeListViewHolder.mTextViewDealerModePropertyValue
                                .setText(dealerModePropertyValue);
                        dealerModeListViewHolder.mRelativLayoutListItem.setClickable(false);
                        break;
                    case DealerModeHmiConstants.ButtonType.DOWNLOAD_DATA:
                        dealerModeListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.VISIBLE);
                        dealerModeListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        String dealerModePropertyValueDownload = dealerModeListItemData.getPropertyValue();
                        dealerModeListViewHolder.mTextViewDealerModePropertyValue
                                .setText(dealerModePropertyValueDownload);
                        dealerModeListViewHolder.mRelativLayoutListItem.setClickable(true);
                        break;
                    default:
                        dealerModeListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        dealerModeListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.GONE);
                        dealerModeListViewHolder.mRelativLayoutListItem.setClickable(false);
                        break;
                }

            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_BIND_VIEW_HOLDER);

            }
        }

    }

    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mDealerModeListItems == null) ? 0 : mDealerModeListItems.size();
    }

    /**
     * @brief Method to set dealerMode details list.
     * @param dealerModeDetailList : list of dealerMode detail data.
     */
    public void setDealerModeList(List<DealerModeListItem> dealerModeDetailList) {
        TraceLog.entryLog();
        if (mDealerModeListItems != null) {
            mDealerModeListItems = new ArrayList<>(dealerModeDetailList);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_SET_DETAIL_LIST);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for DealerMode list.
     */
    public class DealerModeListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewDealerModePropertyName;

        private final ImageView mImageArrowIcon;

        /**
         * TextView for storing the Property Value.
         */
        private final TextView mTextViewDealerModePropertyValue;

        /**
         * ImageView for sub list item indication .
         */
        private final RelativeLayout mRelativLayoutListItem;
        /**
         * Listener for Item Click.
         */
        private DealerModeListAdapter.ItemClickListener mListener;

        /**
         * @brief Constructor for DealerModeListViewHolder.
         * @param view : Represents the view.
         */
        public DealerModeListViewHolder(View view, ItemClickListener listener,
                                        boolean clickable) {
            super(view);
            TraceLog.entryLog();
            mListener = listener;
            mTextViewDealerModePropertyName = view.findViewById(R.id.dealermode_textview_listname);
            mImageArrowIcon = view.findViewById(R.id.dealermode_imageview_sublist);
            mRelativLayoutListItem = view.findViewById(R.id.dealer_mode_list_item_relative_layout);
            mTextViewDealerModePropertyValue = view.findViewById(R.id.dealermode_textview_property_value);
            view.setOnClickListener(DealerModeListViewHolder.this);
            view.setClickable(clickable);

            TraceLog.exitLog();
        }

        /**
         * @brief Method for handling click event.
         * @param v : view.
         *
         */
        @Override
        public void onClick(View v) {
            TraceLog.entryLog();
            mListener.onListClick(v, mDealerModeListItems.get(getAdapterPosition()).getPropertyId());
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @brief Interface for onClick recyclerView.
         * @param view     : view clicked.
         * @param position : position clicked
         */
        void onListClick(View view, int position);
    }
}
