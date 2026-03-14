/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.deletepages;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;

import java.util.List;
import java.util.Locale;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public class HomeDeletePagesAdapter extends RecyclerView.Adapter<HomeDeletePagesAdapter.ViewHolder> {
    private static final String EVENT_UPDATE_ITEM_CONTENT_VISIBILITY =
            "EVENT_UPDATE_ITEM_CONTENT_VISIBILITY";
    private final List<Integer> mIndices;
    private final SnapHelper mSnapHelper;
    private final HomePagesManager mHomePagesManager;
    private final String mPageTitle;
    private OnRemovePageListener mOnRemovePageListener;
    private int centerViewPosition = 0;
    private final RecyclerView.OnScrollListener scrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            View centerView = mSnapHelper.findSnapView(recyclerView.getLayoutManager());
            if (centerView != null) {
                int viewPosition =
                        recyclerView.getLayoutManager().getPosition(centerView);
                if (viewPosition != centerViewPosition) {
                    int tempCenterViewPosition = centerViewPosition;
                    centerViewPosition = viewPosition;
                    recyclerView.post(() -> {
                        notifyItemChanged(tempCenterViewPosition, EVENT_UPDATE_ITEM_CONTENT_VISIBILITY);
                        notifyItemChanged(viewPosition, EVENT_UPDATE_ITEM_CONTENT_VISIBILITY);
                    });
                }
            }
        }
    };

    HomeDeletePagesAdapter(Context context, List<Integer> indices, SnapHelper snapHelper) {
        mPageTitle = context.getResources().getString(hmi.common.resources.R.string.home_page_delete);
        mHomePagesManager = HomePagesManager.getInstance();
        mSnapHelper = snapHelper;
        mIndices = indices;//NOSONAR
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_delete_page, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return mIndices.size();
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        mHomePagesManager.getHomePageContentSnapshot(mIndices.get(position))
                .ifPresent(holder.pageImageView::setImageBitmap);

        holder.deleteTextView.setText(String.format(Locale.ENGLISH, mPageTitle,
                mIndices.get(position) + 1));

        holder.deleteIconView.setOnClickListener(v -> {
            if (mOnRemovePageListener != null) {
                mOnRemovePageListener.onRemovePage(holder.getAdapterPosition());
            }
        });

        updateItemContentVisibility(holder, position);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads);
        } else {
            Object object = payloads.get(0);
            if (object instanceof String) {
                String string = (String) object;
                if (string.equals(EVENT_UPDATE_ITEM_CONTENT_VISIBILITY)) {
                    updateItemContentVisibility(holder, position);
                }
            }
        }
    }

    private void updateItemContentVisibility(ViewHolder holder, int position) {
        if (centerViewPosition == position) {
            holder.deleteIconView.setVisibility(View.VISIBLE);
            holder.deleteTextView.setVisibility(View.VISIBLE);
        } else {
            holder.deleteIconView.setVisibility(View.GONE);
            holder.deleteTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        recyclerView.addOnScrollListener(scrollListener);
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        recyclerView.removeOnScrollListener(scrollListener);
    }

    void setOnRemovePageListener(OnRemovePageListener onRemovePageListener) {
        mOnRemovePageListener = onRemovePageListener;
    }

    public interface OnRemovePageListener {
        void onRemovePage(int position);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView deleteIconView;
        final View handleView;
        final ImageView pageImageView;
        final TextView deleteTextView;

        ViewHolder(View itemView) {
            super(itemView);
            handleView = itemView;
            pageImageView = itemView.findViewById(R.id.delete_page_screen);
            deleteTextView = handleView.findViewById(R.id.delete_page_label);
            deleteIconView = handleView.findViewById(R.id.delete_page_icon);
        }
    }
}
