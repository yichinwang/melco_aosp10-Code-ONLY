/**
 * @file        DealerModeDetailAdapter.java
 * @brief       DealerModeDetailAdapter is the adapter class for the DealerMode Detail List
 *              RecyclerView.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import android.content.Context;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.dealermode.R;

import com.mitsubishielectric.ahu.app.dealermode.common.components.RadioButton;
import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.UiResourceConstant;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This is the adapter class for the DealerMode Detail List
 *        RecyclerView.
 */

public class DealerModeDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Instance of list to store DealerModeListItem.
     */
    private List<DealerModeListItem> mDealerModeListItem = new ArrayList<>();

    /**
     * Instance of ItemClickListener Class.
     */
    private DealerModeDetailAdapter.ItemClickListener mListener;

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
     * Instance of Contex
     */
    private Context mContext;

    /**
     * @brief Constructor class
     * @param dealerModeListItem : Pass the DealerMode Detail list array into the constructor.
     * @param listener : Listener for Recycler View.
     */
    public DealerModeDetailAdapter(List<DealerModeListItem> dealerModeListItem,
                                   ItemClickListener listener, boolean clickable) {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        if (dealerModeListItem != null) {
            mDealerModeListItem.clear();
            this.mDealerModeListItem.addAll(dealerModeListItem);
            this.mListener = listener;
            this.mClickable = clickable;
        } else {
            this.mClickable = false;
        }
    }

    /**
     * @brief Called when a new DealerMode list item need to be created.
     * @param parent   :   Parent view group.
     * @param viewType : view type of the new list.
     * @return DealerModeDetailListViewHolder: Returns a new DealerModeDetailListViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TraceLog.entryLog();
        RecyclerView.ViewHolder viewHolder = null;
        if (parent != null) {
            View view = getChildView(parent, R.layout.dealermode_details_item);
            viewHolder = new DealerModeDetailListViewHolder(view, mListener, mClickable);
            mContext = parent.getContext();
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_ADAPTER_VH_PARENT_NULL);
        }
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Method to display the data in the DealerMode Detail list item.
     * @param holder : Instance of the DealerModeDetailListViewHolder for the corresponding
     *                list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TraceLog.entryLog();
        double textsize = (double) (holder.itemView.getResources().getDimension(R.dimen.text_style_23))
                / (double) (holder.itemView.getResources().getDisplayMetrics().density);
        if (mDealerModeListItem.size() > position) {
            DealerModeListItem dealerModeDetailsData = mDealerModeListItem.get(position);
            DealerModeDetailListViewHolder dealerModeDetailListViewHolder = ((DealerModeDetailListViewHolder) holder);

            if (dealerModeDetailsData != null) {
                String dealerModePropertyName = holder.itemView.getResources()
                        .getString(mUtil.propertyToString(dealerModeDetailsData
                                .getPropertyId()));
                int buttonType = mUtil.getButtonType(dealerModeDetailsData.getPropertyId());
                dealerModeDetailListViewHolder.mTextViewDealerModePropertyName
                        .setText(dealerModePropertyName);
                switch (buttonType) {
                    case DealerModeHmiConstants.ButtonType.ARROW_BUTTON:
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.GONE);
                        dealerModeDetailListViewHolder.mImageArrowIcon.setVisibility(View.VISIBLE);
                        dealerModeDetailListViewHolder.mRadioButtonFirst.setVisibility(View.GONE);
                        dealerModeDetailListViewHolder.mRelativLayoutListItem.setClickable(true);

                        break;
                    case DealerModeHmiConstants.ButtonType.DEFAULT_TEXT:
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.VISIBLE);
                        dealerModeDetailListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        String dealerModePropertyValue = dealerModeDetailsData.getPropertyValue();
                        if (dealerModeDetailsData.getPropertyId() == DealerModeHmiConstants
                                .DealerModeMainList.SWINFO_SWVERSION_FLASH_LOADER
                                || dealerModeDetailsData.getPropertyId() == DealerModeHmiConstants
                                .DealerModeMainList.MAP_DATA_BASE_VERSION) {
                            dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue
                                    .setTextSize(DealerModeHmiConstants.FLASH_LOADER_VERSION_TEXT_SIZE);
                        } else {
                            dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue
                                    .setTextSize((float) textsize);
                        }
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue
                                .setText(dealerModePropertyValue);
                        dealerModeDetailListViewHolder.mRelativLayoutListItem.setClickable(false);
                        break;
                    case DealerModeHmiConstants.ButtonType.DOWNLOAD_DATA:
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.VISIBLE);
                        dealerModeDetailListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        String dealerModePropertyValueDownload = dealerModeDetailsData.getPropertyValue();
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue
                                .setText(dealerModePropertyValueDownload);
                        dealerModeDetailListViewHolder.mRelativLayoutListItem.setClickable(true);
                        break;
                    case DealerModeHmiConstants.ButtonType.TOGGLE_SELECTOR:
                        dealerModeDetailListViewHolder.mView.setClickable(false);
                        dealerModeDetailListViewHolder.mRadioButtonFirst.setVisibility(View.VISIBLE);
                        dealerModeDetailListViewHolder.mImageArrowIcon.setVisibility(View.GONE);

                        try {
                            dealerModeDetailListViewHolder.mRadioButtonFirst.setButtonDrawable(ResourceHandler
                                    .getDrawableImage(mContext, UiResourceConstant.TOGGLE_BUTTON_STATES));
                        } catch (PackageManager.NameNotFoundException e) {
                            TraceLog.exceptionLog("NameNotFoundException Name: "
                                    + UiResourceConstant.TOGGLE_BUTTON_STATES, e);
                        }
                        dealerModeDetailListViewHolder.mRadioButtonFirst.setChecked(Integer
                                .parseInt(dealerModeDetailsData.getPropertyValue())
                                == DealerModeHmiConstants.ToggleSelection.CHECKED);
                        break;
                    default:
                        dealerModeDetailListViewHolder.mImageArrowIcon.setVisibility(View.GONE);
                        dealerModeDetailListViewHolder.mTextViewDealerModePropertyValue.setVisibility(View.GONE);
                        dealerModeDetailListViewHolder.mRelativLayoutListItem.setClickable(false);
                        if (mDealerModeListItem.size() > position) {
                            DealerModeListItem dealerModeListItem = mDealerModeListItem.get(position);
                            if (dealerModeListItem != null) {
                                getDataForLastList(dealerModeListItem, holder);
                            }
                        }
                        break;
                }

            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_BIND_VIEW_HOLDER);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get child layout of the recycler view.
     * @param parent   : Parent view group.
     * @param layoutId : Child layout Id.
     * @return view : Child view of the recycler view.
     */
    private View getChildView(@NonNull ViewGroup parent, int layoutId) {
        TraceLog.entryLog();
        View view = null;
        if (parent != null) {
            view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent,
                    false);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_GET_CHILD_VIEW);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to set dealerMode details list.
     * @param dealerModeDetailList : list of dealerMode detail data.
     */
    public void setDealerModeDetailList(List<DealerModeListItem> dealerModeDetailList) {
        TraceLog.entryLog();
        if (mDealerModeListItem != null) {
            mDealerModeListItem.clear();
            mDealerModeListItem.addAll(dealerModeDetailList);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_SET_DETAIL_LIST);
        }
        TraceLog.exitLog();

    }


    /**
     * @brief Method which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mDealerModeListItem == null) ? 0 : mDealerModeListItem.size();
    }

    /**
     * @brief This is the view holder class for dealerMode list.
     */
    public class DealerModeDetailListViewHolder extends RecyclerView
            .ViewHolder implements View.OnClickListener {

        /**
         * TextView for storing the Property name.
         */
        private final TextView mTextViewDealerModePropertyName;

        /**
         * TextView for storing the Property Value.
         */
        private final TextView mTextViewDealerModePropertyValue;

        /**
         * ImageView for sub list indication .
         */
        private final ImageView mImageArrowIcon;

        /**
         * ImageView for sub list item indication .
         */
        private final RelativeLayout mRelativLayoutListItem;

        /**
         * RadioButtons for selecting checked radio button.
         */
        private RadioButton mRadioButtonFirst;

        /**
         * Listener for Item Click.
         */
        private DealerModeDetailAdapter.ItemClickListener mListener;

        /**
         * parent view.
         */
        private View mView;

        /**
         * @brief Constructor for DealerModeDetailListViewHolder.
         * @param view     : Represents the view.
         * @param listener : Represents DealerModeDetailAdapter
         */
        public DealerModeDetailListViewHolder(View view, DealerModeDetailAdapter
                .ItemClickListener listener, boolean clickable) {

            super(view);
            TraceLog.entryLog();
            mView = view;
            mListener = listener;
            mTextViewDealerModePropertyName = mView.findViewById(R.id.dealermode_textview_sublistname);
            mTextViewDealerModePropertyValue = mView.findViewById(R.id.dealermode_textview_property_value);
            mImageArrowIcon = mView.findViewById(R.id.dealermode_imageview_icon);
            mRadioButtonFirst = mView.findViewById(R.id.toggle_button_setting_detail);
            mRelativLayoutListItem = mView.findViewById(R.id.dealer_mode_relative_layout_main);
            mView.setOnClickListener(DealerModeDetailListViewHolder.this);
            mView.setClickable(clickable);
            mRadioButtonFirst.setClickable(clickable);
            mRadioButtonFirst.setOnClickListener(DealerModeDetailListViewHolder.this);
            TraceLog.exitLog();

        }

        /**
         * @brief Method for handling click event.
         * @param view : view clicked
         */
        @Override
        public void onClick(View view) {
            TraceLog.entryLog();
            if (view.getId() == R.id.toggle_button_setting_detail) {
                mListener.onToggleClick(view, getAdapterPosition());
            } else {
                mListener.onListClick(view, getAdapterPosition());
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Interface to listen onClick event.
     */
    public interface ItemClickListener {

        /**
         * @brief Interface for item onClick recyclerView.
         * @param view     : view clicked.
         * @param position : position clicked .
         */
        void onListClick(View view, int position);

        /**
         * @brief Interface for toogle button Click recyclerView.
         * @param view     : view clicked.
         * @param adapterPosition : position clicked .
         */
        void onToggleClick(View view, int adapterPosition);
    }

    /**
     * @brief Method to get bind data for last  engMode details list.
     * @param engModeDetailsData : list of last engMode detail data.
     * @param holder : RecyclerView holder.
     */
    private void getDataForLastList(DealerModeListItem engModeDetailsData,
                                    RecyclerView.ViewHolder holder) {

        String engModePropertyName = holder.itemView.getResources().getString(mUtil
                .propertyToString(engModeDetailsData.getPropertyId()));
        String propertyValue = engModeDetailsData.getPropertyValue() + " " + mUtil
                .getPropertyUnitName(holder.itemView.getContext(),
                        engModeDetailsData.getPropertyUnitId());
        ((DealerModeDetailListViewHolder) holder).mTextViewDealerModePropertyName
                .setText(engModePropertyName);
        ((DealerModeDetailListViewHolder) holder).mTextViewDealerModePropertyValue
                .setText(propertyValue);
    }
}