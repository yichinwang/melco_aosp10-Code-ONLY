/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.adapters;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.List;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 22.04.19.
 */
public abstract class BaseIteratorAdapter<T extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<T> {

    public static final Integer CHANGE_SELECTION = 1;
    protected ItemIteratorController mItemIteratorController;

    private boolean isSelected(int position) {
        return mItemIteratorController != null && mItemIteratorController.getSelected() == position;
    }

    public void setItemIteratorController(ItemIteratorController itemIteratorController) {
        mItemIteratorController = itemIteratorController;
    }

    @Override
    public void onBindViewHolder(@NonNull T holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty() && payloads.contains(CHANGE_SELECTION)) {
            setItemViewBackground(position, holder);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull T holder, int position) {
            setItemViewBackground(position, holder);
    }

    protected final void setItemViewBackground(int itemPosition, T holder) {
        if (isSelected(itemPosition)) {
            setItemViewFocusedBackground(itemPosition, holder);
        } else {
            setItemViewDefaultBackground(itemPosition, holder);
        }
    }

    protected void setItemViewFocusedBackground(int itemPosition, T holder) {
        holder.itemView.setBackground(holder.itemView.getContext().getResources().getDrawable(
                hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused, holder.itemView.getContext().getTheme()));
    }

    protected void setItemViewDefaultBackground(int itemPosition, T holder) {
        holder.itemView.setBackground(holder.itemView.getContext().getResources().getDrawable(
                hmi.common.resources.R.drawable.app_grp_bt_2_bg, holder.itemView.getContext().getTheme()));
    }

}