/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.adapters;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.List;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 03.05.23.
 */

public abstract class SimpleIteratorAdapter<T extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<T> {

    private ItemIteratorController mItemIteratorController;

    private boolean mIsGridItemView;

    private boolean isSelected(int position) {
        return mItemIteratorController != null && mItemIteratorController.getSelected() == position;
    }

    public void setItemIteratorController(ItemIteratorController itemIteratorController) {
        mItemIteratorController = itemIteratorController;
    }

    @Override
    public void onBindViewHolder(@NonNull T holder, int position, @NonNull List<Object> payloads) {
        super.onBindViewHolder(holder, position, payloads);
        setItemViewBackground(position, holder.itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull T holder, int position) {
        setItemViewBackground(position, holder.itemView);
    }

    private void setItemViewBackground(int itemPosition, View itemView) {
        String displayType = itemView.getContext().getString(R.string.display_type);
        mIsGridItemView = !(Constants.DISPLAY_TYPE_7_INCH.equals(displayType)
                || Constants.DISPLAY_TYPE_10_1_INCH_PORT.equals(displayType));
        if (isSelected(itemPosition)) {
            itemView.setBackground(itemView.getContext().getResources().getDrawable(
                    mIsGridItemView ?
                            hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused :
                            hmi.common.resources.R.drawable.list_item_bg_focused,
                    itemView.getContext().getTheme()));
        } else {
            setItemViewDefaultBackground(itemView);
        }
    }

    protected abstract void setItemViewDefaultBackground(View itemView);
}