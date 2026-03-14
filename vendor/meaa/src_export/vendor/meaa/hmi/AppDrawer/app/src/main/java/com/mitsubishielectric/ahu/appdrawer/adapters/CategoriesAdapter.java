/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.adapters.SimpleIteratorAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */

public final class CategoriesAdapter extends SimpleIteratorAdapter<CategoriesAdapter.CategoriesViewHolder> {
    private static final String TAG = CategoriesAdapter.class.getSimpleName();
    private final List<String> mData = new ArrayList<>();
    private OnCategoryClickListener mOnCategoryClickListener;
    private int mSelectedPosition;
    private boolean mHighlightSelectedItem;
    private boolean mIsGridItemView;

    public CategoriesAdapter() {
    }

    @NonNull
    @Override
    public CategoriesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View rootView = LayoutInflater.from(parent.getContext()).inflate(R.layout.category_list_item, parent, false);
        String displayType = parent.getContext().getString(R.string.display_type);
        mIsGridItemView = !(Constants.DISPLAY_TYPE_7_INCH.equals(displayType)
                || Constants.DISPLAY_TYPE_10_1_INCH_PORT.equals(displayType));
        return new CategoriesViewHolder(rootView);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriesViewHolder holder, int position) {
        holder.itemView.setSelected(mHighlightSelectedItem && mSelectedPosition == position);
        String category = mData.get(position);
        holder.title.setText(Utils.findCommonStringByName(holder.itemView.getContext(), category));
    }

    @Override
    protected void setItemViewDefaultBackground(View itemView) {
        itemView.setBackground(itemView.getContext().getResources().getDrawable(
                mIsGridItemView ?
                        hmi.common.resources.R.drawable.app_grp_vtl_arr_bt_bg :
                        hmi.common.resources.R.drawable.list_item_bg,
                itemView.getContext().getTheme()));
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public void setOnCategoryClickListener(OnCategoryClickListener listener) {
        mOnCategoryClickListener = listener;
    }

    public interface OnCategoryClickListener {
        void onCategoryClick(int position, String category);
    }

    class CategoriesViewHolder extends RecyclerView.ViewHolder {

        TextView title;

        CategoriesViewHolder(final View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.category_list_item_title);
            itemView.setOnClickListener(onClickListener);
        }

        private final View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mOnCategoryClickListener != null) {
                    final int position = getLayoutPosition();
                    if (position >= 0) {
                        mOnCategoryClickListener.onCategoryClick(position, mData.get(position));
                        mSelectedPosition = getLayoutPosition();
                    } else {
                        GLog.d(TAG, "onClick, adapterPosition=" + getAdapterPosition() +
                                ",layoutPosition" + getLayoutPosition());
                    }
                }
            }
        };
    }

    public void setCategories(List<String> data) {
        GLog.v(TAG, "setCategories()" + data.toString());
        mData.clear();
        mData.addAll(data);
        checkSelectedPositionCategoryAvailable();
    }

    private void checkSelectedPositionCategoryAvailable() {
        if (mSelectedPosition >= mData.size()) {
            mSelectedPosition = 0;
        }
    }

    public int getSelectedPosition() {
        return mSelectedPosition;
    }

    public void setSelectedPosition(int position) {
        mSelectedPosition = position;
    }

    public void setHighlightSelectedItem(boolean isHighlight) {
        mHighlightSelectedItem = isHighlight;
    }
}
