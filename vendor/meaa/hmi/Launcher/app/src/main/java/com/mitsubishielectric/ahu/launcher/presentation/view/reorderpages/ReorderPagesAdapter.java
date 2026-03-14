/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class ReorderPagesAdapter extends RecyclerView.Adapter<ReorderPagesAdapter.ViewHolder>
        implements ItemTouchHelperAdapter {

    private static String TAG = ReorderPagesAdapter.class.getSimpleName();

    private List<Integer> mItems = new ArrayList<>();
    private final String mPageTitle;
    private final HomePagesManager mHomePagesManager;
    private ItemTouchHelper mItemTouchHelper;

    ReorderPagesAdapter(Context context) {
        mHomePagesManager = HomePagesManager.getInstance();
        mPageTitle = context.getResources().getString(hmi.common.resources.R.string.home_page_delete);
    }

    void init() {
        GLog.d(TAG, "init()");

        for (int i = 0; i < mHomePagesManager.getCountPages(); i++) {
            mItems.add(i, i);
        }
        notifyItemRangeInserted(0, mItems.size());
    }

    void reset() {
        GLog.d(TAG, "reset()");

        for (int i = 0; i < mHomePagesManager.getCountPages(); i++) {
            mItems.set(i, i);
        }
        notifyDataSetChanged();

    }

    void deInit() {
        GLog.d(TAG, "deInit()");

        int itemCount = mItems.size();
        notifyItemRangeRemoved(0, itemCount);
        mItems.clear();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        GLog.d(TAG, "onAttachedToRecyclerView()");

        super.onAttachedToRecyclerView(recyclerView);

        ReorderPagesTouchHelperCallback callback = new ReorderPagesTouchHelperCallback(this);

        mItemTouchHelper = new ItemTouchHelper(callback);
        mItemTouchHelper.attachToRecyclerView(recyclerView);

        setSpacesBetweenItemsDecorator(recyclerView);
    }

    private void setSpacesBetweenItemsDecorator(RecyclerView recyclerView) {
        GLog.d(TAG, "setSpacesBetweenItemsDecorator()");

        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
                if (layoutManager instanceof ShiftedLastRowLayoutManager) {
                    ShiftedLastRowLayoutManager shiftedLastRowLayoutManager =
                            (ShiftedLastRowLayoutManager) layoutManager;
                    int columnCount = shiftedLastRowLayoutManager.getSpanCount();
                    int itemPosition = parent.getChildAdapterPosition(view);
                    if (itemPosition >= columnCount) {
                        outRect.top = view.getResources().getDimensionPixelSize(
                                R.dimen.reorder_pages_vertical_space_between_items);
                    }
                }
            }
        });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        GLog.d(TAG, "onCreateViewHolder()");

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reorder_page, parent, false);
        return new ViewHolder(view);
    }

    @Override
    @SuppressLint({"StringFormatMatches", "ClickableViewAccessibility"})
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        String logString = String.format(Locale.US, "onBindViewHolder(%d)", position);
        GLog.d(TAG, logString);

        mHomePagesManager.getHomePageContentSnapshot(mItems.get(position))
                .ifPresent(holder.mPageImageView::setImageBitmap);

        holder.mIndex = holder.getAdapterPosition();
        holder.mPageTitle.setText(String.format(Locale.ENGLISH, mPageTitle, holder.mIndex + 1));

        holder.itemView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                mItemTouchHelper.startDrag(holder);
            }
            return false;
        });
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull List<Object> payloads) {
        String logString = String.format(Locale.US, "onBindViewHolder_withPayLoad(%d)", position);
        GLog.d(TAG, logString);

        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads);
        } else {
            holder.mIndex = holder.getAdapterPosition();
            holder.mPageTitle.setText(String.format(Locale.ENGLISH, mPageTitle, holder.mIndex + 1));
        }
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @Override
    public int getItemViewType(final int position) {
        return ViewTypes.Common;
    }

    @Override
    public void onItemMove(int fromPosition, int toPosition) {
        String logString = String.format(Locale.US, "onItemMove(%d, %d)", fromPosition, toPosition);
        GLog.d(TAG, logString);

        Integer itemToMove = mItems.remove(fromPosition);
        mItems.add(toPosition, itemToMove);
        notifyItemMoved(fromPosition, toPosition);
    }

    @Override
    public void onItemMoved(int fromPosition, int toPosition) {
        String logString = String.format(Locale.US, "onItemMoved(%d, %d)", fromPosition, toPosition);
        GLog.d(TAG, logString);

        int startPos = Math.min(fromPosition, toPosition);
        int range = Math.abs(toPosition - fromPosition) + 1;
        notifyItemRangeChanged(startPos, range, startPos);
    }

    List<Integer> getReorderedIndexes() {
        return mItems;//NOSONAR
    }

    private @interface ViewTypes {
        int Common = 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements ItemTouchHelperViewHolder {

        int mIndex;
        final ImageView mPageImageView;
        final TextView mPageTitle;
        final ImageView mDecorImageView;
        private final Context mContext;

        ViewHolder(View itemView) {
            super(itemView);
            mContext = itemView.getContext();
            mPageTitle = itemView.findViewById(R.id.page_name);
            mPageImageView = itemView.findViewById(R.id.page_image);
            mDecorImageView = itemView.findViewById(R.id.page_background);
        }

        public int getIndex() {
            return mIndex;
        }

        @Override
        public void onItemClear() {
            GLog.d(TAG, "ViewHolder onItemClear()");

            if (getItemViewType() == ViewTypes.Common) {
                mDecorImageView.setBackgroundColor(
                        mContext.getColor(R.color.screen_decor_color_bg)
                );
            }
        }

        @Override
        public void onItemDragged() {
            GLog.d(TAG, "ViewHolder onItemDragged()");

            if (getItemViewType() == ViewTypes.Common) {
                mDecorImageView.setBackgroundColor(
                        mContext.getColor(R.color.pageDragColor)
                );
            }
        }
    }
}