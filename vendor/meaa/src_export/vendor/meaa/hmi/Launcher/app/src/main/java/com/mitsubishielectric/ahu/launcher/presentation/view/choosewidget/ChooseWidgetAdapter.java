/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ChooseWidgetFragment.OnChooseWidgetTypeListener;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController;
import static com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController.CHANGE_SELECTION;

import java.util.List;
import java.util.Objects;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 27/04/20.
 */

class ChooseWidgetAdapter extends RecyclerView.Adapter<ChooseWidgetAdapter.WidgetViewHolder> {
    private final List<WidgetType> mWidgetTypes;
    private final OnChooseWidgetTypeListener mOnChooseWidgetTypeListener;
    private final ChooseWidgetFragment.OnItemClickListener mOnItemClickListener;
    private final int mItemWidth;
    private final List<WidgetType> mDisabledWidgetTypes;
    private final ItemIteratorController mItemIteratorController;

    ChooseWidgetAdapter(OnChooseWidgetTypeListener onChooseWidgetTypeListener,
                        ChooseWidgetFragment.OnItemClickListener onItemClickListener,
                        List<WidgetType> widgetTypes, List<WidgetType> disabledWidgetTypes,
                        int itemWidth, ItemIteratorController iteratorController) {
        mWidgetTypes = widgetTypes;
        mDisabledWidgetTypes = disabledWidgetTypes;
        mOnItemClickListener = onItemClickListener;
        mOnChooseWidgetTypeListener = onChooseWidgetTypeListener;
        mItemWidth = itemWidth;
        mItemIteratorController = iteratorController;
    }

    @NonNull
    @Override
    public WidgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).
                inflate(R.layout.item_choose_widget, parent, false);
        return new WidgetViewHolder(view, mItemWidth);
    }

    @Override
    public void onBindViewHolder(@NonNull WidgetViewHolder holder, int position) {
        setItemViewBackground(position, holder.itemView);
        WidgetType widgetType = mWidgetTypes.get(position);
        if (widgetType != null) {  // in case of Horizontal scroll
            holder.itemView.setVisibility(View.VISIBLE);
            holder.mLabel.setText(widgetType.getLabel());
            holder.mIcon.setImageDrawable(widgetType.getIcon());
            boolean isEnabled = mDisabledWidgetTypes.stream()
                    .noneMatch(w -> Objects.equals(w.getName(), widgetType.getName()));
            holder.setEnabled(isEnabled);
            holder.itemView.setOnClickListener(v -> selectWidget(position));
        } else {
            holder.itemView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull WidgetViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty() && payloads.contains(CHANGE_SELECTION)) {
            setItemViewBackground(position, holder.itemView);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    private void setItemViewBackground(int itemPosition, View itemView) {
        int backgroundResId;
        if (mItemIteratorController.isSelected(itemPosition)) {
            backgroundResId = hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused;
        } else {
            backgroundResId = hmi.common.resources.R.drawable.app_grp_bt_1_bg;
        }
        itemView.setBackground(itemView.getContext().getDrawable(backgroundResId));
    }

    @Override
    public int getItemCount() {
        return mWidgetTypes.size();
    }

    private void selectWidget(int position) {
        WidgetType widgetType = mWidgetTypes.get(position);
        mOnChooseWidgetTypeListener.onChooseWidgetType(widgetType);
        mOnItemClickListener.onItemClick();
    }

    static class WidgetViewHolder extends RecyclerView.ViewHolder {
        final TextView mLabel;
        final ImageView mIcon;

        WidgetViewHolder(View itemView, int itemWidth) {
            super(itemView);

            ViewGroup.LayoutParams layoutParams = itemView.getLayoutParams();
            layoutParams.width = itemWidth;

            mLabel = itemView.findViewById(R.id.item_choose_label);
            mIcon = itemView.findViewById(R.id.item_choose_image);
        }

        void setEnabled(boolean enabled) {
            itemView.setEnabled(enabled);
            mIcon.setEnabled(enabled);
            mLabel.setEnabled(enabled);
        }
    }
}
