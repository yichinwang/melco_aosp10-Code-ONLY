/**
 * @file WidgetSourceListAdapter.java
 * @brief This file contains the implementation of the source selection list adapter
 * @copyright COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for WidgetSourceListAdapter class.
 */
public class WidgetBackgroundAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Variable to store the value of the browse list view type.
     */
    private static final int VIEW_TYPE_FULL = 0;

    /**
     * Variable to store the value of the browse search list view type.
     */
    private static final int VIEW_TYPE_HALF = 1;

    /**
     * Context
     */
    private Context mContext;

    /**
     * Integer value to store widget width.
     */
    private int mWidth;

    /**
     * Integer value to store widget height.
     */
    private int mHeight;

    /**
     * Variable to store screen resolution for 7 screen.
     */
    private boolean mScreenDensitySeven;

    /**
     * Variable to store screen resolution for 8.4 screen.
     */
    private boolean mScreenDensityEpf;

    /**
     * Variable to store screen resolution for 10.25 screen.
     */
    private boolean mScreenDensityTptf;


    /**
     * Variable to store screen resolution for 10.1 screen.
     */
    private boolean mScreenDensityTpo;

    /**
     * Variable to store screen resolution for 10.1 P screen.
     */
    private boolean mScreenDensityTpop;
    /**
     * Variable to store the source items.
     */
    private List<Integer> mSourceItems;
    /**
     * Variable to check next page available.
     */
    private  boolean mIsNextPage = false;



    static class SourceListFullViewHolder extends RecyclerView.ViewHolder {
        /**
         * Variable to store the widget background.
         */
        private View mWidgetBackground;

        /**
         * @brief Constructor for SourceListFullViewHolder.
         * @param view : ViewHolder view.
         * @param isWidgetSmall : Widget is small or not
         */
        SourceListFullViewHolder(View view, boolean isWidgetSmall) {
            super(view);
            mWidgetBackground = view.findViewById(R.id.widget_item_selection_container);
            View divider = view.findViewById(R.id.divider);
            if (mWidgetBackground == null) {
                mWidgetBackground = view;
                mWidgetBackground.setVisibility(View.INVISIBLE);
            }
            if (divider != null && !isWidgetSmall) {
                divider.setVisibility(View.VISIBLE);
            }
            if (view.getLayoutParams() instanceof RecyclerView.LayoutParams) {
                RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) view.getLayoutParams();
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                view.setLayoutParams(params);
            }
        }
    }

    static class SourceListHalfViewHolder extends RecyclerView.ViewHolder {

        /**
         * @brief Constructor for SourceListHalfViewHolder.
         * @param view : ViewHolder view.
         */
        SourceListHalfViewHolder(View view) {
            super(view);
        }
    }

    /**
     * @brief Widget nowplay fragment constructor.
     * @param context    : Context
     * @param sourceList : Source list
     * @param isNextPage : Widget next page availability
     * @param widgetWidth : Widget Width
     * @param widgetHeight : Widget height
     */
    public WidgetBackgroundAdapter(Context context, List<Integer> sourceList, boolean isNextPage,
                                   int widgetWidth, int widgetHeight) {
        mContext = context;
        mSourceItems = new ArrayList<>(sourceList);
        mIsNextPage = isNextPage;
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mWidth = widgetWidth;
        mHeight = widgetHeight;
    }

    /**
     * @brief Called when a new source list item need to be created.
     * @param parent   : Parent view group.
     * @param viewType : view type of the new list.
     * @return SourceListViewHolder : Returns a new SourceListViewHolder.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView;
        boolean isWidgetSmall = false;
        RecyclerView.ViewHolder viewHolder;
        if (mScreenDensityTptf && (mWidth > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN
                && mWidth < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX)) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_one_third, parent, false);
        } else if (mScreenDensityTpop && mWidth == MediaConstants.WIDGET_HALF) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_half, parent, false);
        } else if (mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row_small, parent, false);
            isWidgetSmall = true;
        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.custom_source_list_row, parent, false);
        }
        viewHolder = new SourceListFullViewHolder(itemView, isWidgetSmall);
        if (viewType == VIEW_TYPE_HALF) {
            if (mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL) {
                itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.widget_backround_half_small, parent, false);
            } else {
                itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.widget_backround_half, parent, false);
            }
            int width;
            if (mScreenDensityTptf && (mWidth > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN
                    && mWidth < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX)) {
                width = (int) mContext.getResources()
                        .getDimension(R.dimen.widget_txt_width_one_third);
            } else if (mScreenDensityTpop && mWidth == MediaConstants.WIDGET_HALF) {
                width = (int) mContext.getResources()
                        .getDimension(R.dimen.widget_txt_width_half);
            } else if (mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL) {
                width = (int) mContext.getResources()
                        .getDimension(R.dimen.widget_txt_source_name_width_small);
            } else {
                width = (int) mContext.getResources()
                        .getDimension(R.dimen.widget_txt_width);
            }
            View view = itemView.findViewById(R.id.widget_background);
            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) view.getLayoutParams();
            params.width = width;
            view.setLayoutParams(params);
            viewHolder = new SourceListHalfViewHolder(itemView);
        }
        return viewHolder;
    }

    /**
     * @brief Called to display the data in the source list item.
     * @param holder   : Instance of the source for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof SourceListFullViewHolder) {
            int id = hmi.common.resources.R.drawable.source_widget_item_bg;
            holder.itemView.setBackground(
                    mContext.getResources().getDrawable(id));
        }

    }

    /**
     * @brief Method to set source items
     * @param sourceItems : Array holding source types.
     * @param isNextPage : Next page availability.
     */
    public void setSourceItems(List<Integer> sourceItems, boolean isNextPage) {
        mSourceItems = new ArrayList<>(sourceItems);
        mIsNextPage = isNextPage;
    }

    /**
     * @brief Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return (int) Math.round((double) mSourceItems.size() / 2);
    }

    /**
     * @brief Method to identify the view type of the depending on the position.
     * @param position : position of the viewHolder.
     * @return Integer : {@link #VIEW_TYPE_FULL} for noraml case else {@link #VIEW_TYPE_HALF}
     */
    @Override
    public int getItemViewType(int position) {
        int viewType = VIEW_TYPE_FULL;
        int size = mSourceItems.size();
        if ((getItemCount() - MediaConstants.CONST_ONE) == position) {
            if ((size % MediaConstants.CONST_TWO != MediaConstants.CONST_ZERO)
                    && ((mIsNextPage && size != MediaConstants.CONST_FIVE) || !mIsNextPage
                    || (mScreenDensityTpo && mHeight < MediaConstants.WIDGET_SMALL))) {
                viewType = VIEW_TYPE_HALF;
            }
        }
        return viewType;
    }
}
