/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume.expanded;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.volume.VolumeData;
import com.android.systemui.service.statusbar.volume.VolumeDialog;
import com.android.systemui.service.statusbar.volume.VolumeViewHolderSingle;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.volume.IVolumeCallback;

import java.util.ArrayList;
import java.util.List;
import com.mitsubishielectric.ahu.verticalscroll.ScrollController;
import com.mitsubishielectric.ahu.verticalscroll.ScrollDirection;
import com.mitsubishielectric.ahu.verticalscroll.ScrollData;
import com.mitsubishielectric.ahu.verticalscroll.VerticalScrollBarListener;

import static com.android.systemui.service.statusbar.volume.VolumeController.UNDEFINED;


/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 11.07.19.
 */
public class VolumeControllerExpanded {

    private static final String TAG = VolumeControllerExpanded.class.getSimpleName();
    private static final int NO_BACKGROUND = 0;

    private VolumeViewHolderSingle mVolumeViewHolder;
    private int mVolumeMinValue;
    private int mVolumeMaxValue;
    private View.OnClickListener mOnClickListener;
    private List<VolumeData> mData;
    private VolumeAdapter mVolumeAdapter;
    private final RemoteCallbackList<IVolumeCallback> mListeners =
            new RemoteCallbackList<IVolumeCallback>();
    private int mItemHeight;
    private int mVerticalMargin;
    private int mItemMarginBottom;
    private int mItemMarginTop;
    private final VolumeDialog mVolumeDialog;
    private RecyclerView mExpandedView;

    private ScrollController mScrollController;
    private RecyclerView.OnScrollListener mOnScrollListener;

    public VolumeControllerExpanded(){
        mVolumeDialog = VolumeDialog.getInstance();
        initAdapter();
    }

    private void initAdapter() {
        mData = new ArrayList<>();
        mVolumeAdapter = new VolumeAdapter();
        mVolumeAdapter.setData(mData);

        mVolumeAdapter.setListener(new VolumeAdapter.IListener() {
            @Override
            public void onProgressChange(int adapterPosition, int progress) {
                GLog.d(TAG, "onProgressChange: " + adapterPosition + "; progress:" + progress);
                setValue(adapterPosition, progress);
                mVolumeDialog.rescheduleTimeoutH();
            }

            @Override
            public void onMinusClick(int adapterPosition) {
                GLog.d(TAG, "onMinusClick: " + adapterPosition);
                VolumeData data = mData.get(adapterPosition);
                int value = data.getValue();
                if (mVolumeMinValue < value) {
                    --value;
                    setValue(adapterPosition, value);
                }
                mVolumeDialog.rescheduleTimeoutH();
            }

            @Override
            public void onPlusClick(int adapterPosition) {
                GLog.d(TAG, "onPlusClick: " + adapterPosition);
                VolumeData data = mData.get(adapterPosition);
                int value = data.getValue();
                if (value < mVolumeMaxValue) {
                    ++value;
                    setValue(adapterPosition, value);
                }
                mVolumeDialog.rescheduleTimeoutH();
            }

            private void setValue(int adapterPosition, int progress) {
                if (adapterPosition != UNDEFINED) {
                    VolumeData data = mData.get(adapterPosition);
                    data.setValue(progress);
                    mVolumeAdapter.notifyItemChanged(adapterPosition, VolumeAdapter.UPDATE_VALUE);
                    notifyListenersGroupChangeVolume(data.getGroup(), data.getValue());
                }
            }
        });
    }

    private void notifyListenersGroupChangeVolume(int volumeGroup, int progress) {
        GLog.i(TAG, "notifyListenerGroupChangeVolume: " + mListeners);
        synchronized (mListeners) {
            RemoteCallbackList list = mListeners;
            int count = list.beginBroadcast();
            while (count > 0) {
                count--;
                final IVolumeCallback l =
                        (IVolumeCallback) list.getBroadcastItem(count);
                if (l != null) {
                    try {
                        l.onGroupChangeVolume(volumeGroup, progress);
                    } catch (RemoteException ignored) {
                    }
                }
            }
            list.finishBroadcast();
        }
    }

    public View getView() {
        return mVolumeViewHolder.getView();
    }

    public void updateUI(List<VolumeData> data) {
        mData = data;
        mVolumeAdapter.setData(mData);
        updateView();
    }

    private void updateView() {
        ImageView icon = mVolumeViewHolder.getIcon();
        if(icon.getVisibility() == View.GONE) {
            return;
        }
        icon.setVisibility(View.GONE);
        mVolumeViewHolder.getSeekBar().setVisibility(View.GONE);

        updateExpandedView();
        updateScrollBarView();
        updateExpandedButton();
        updateTextView();
    }

    public void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        GLog.d(TAG, "setVolumeRange: " + volumeMinValue + ".." + volumeMaxValue);
        if (mVolumeMinValue != volumeMinValue || mVolumeMaxValue != volumeMaxValue) {
            mVolumeMinValue = volumeMinValue;
            mVolumeMaxValue = volumeMaxValue;
            mVolumeAdapter.setVolumeRange(volumeMinValue, volumeMaxValue);
        }
    }

    private void updateExpandedView() {
        View expandedRootView = mVolumeViewHolder.getExpandedRootView();
        expandedRootView.setVisibility(View.VISIBLE);
        mExpandedView = mVolumeViewHolder.getExpandedView();
        mExpandedView.scrollToPosition(0);

        if (mExpandedView.getAdapter() == null) {
            mExpandedView.setAdapter(mVolumeAdapter);
            mExpandedView.setLayoutManager(new LinearLayoutManager(mExpandedView.getContext()) {
                @Override
                public boolean canScrollVertically() {
                    return true;
                }
                @Override
                public boolean canScrollHorizontally() {
                    return false;
                }
            });
        }
        setExpandedViewMargin();
    }

    private void setExpandedViewMargin() {
        Context context = mVolumeViewHolder.getExpandedRootView().getContext();
        int visibleGroups = context.getResources().
                getInteger(R.integer.number_of_visible_volume_groups);
        RelativeLayout.LayoutParams layoutParams =
                (RelativeLayout.LayoutParams) mExpandedView.getLayoutParams();
        if (mData.size() <= visibleGroups) {
            layoutParams.setMarginStart(context.getResources()
                    .getDimensionPixelSize(R.dimen.volume_dialog_recycler_view_gone_margin_start));
            layoutParams.setMarginEnd(context.getResources()
                    .getDimensionPixelSize(R.dimen.volume_dialog_recycler_view_gone_margin_end));
            mExpandedView.requestLayout();
        } else {
            layoutParams.setMarginStart(0);
            layoutParams.setMarginEnd(context.getResources()
                    .getDimensionPixelSize(R.dimen.volume_dialog_recycler_view_margin_end));
            mExpandedView.requestLayout();
        }
    }

    private void updateScrollBarView() {
        if (mScrollController != null) {
            mScrollController.clear();
        }
        initScrollController();
    }

    private void initScrollController() {
        mScrollController = new ScrollController();
        mScrollController.init(getScrollData());
        mScrollController.setVerticalScrollBarListener(new VerticalScrollBarListener() {
            @Override
            public boolean canScroll(ScrollDirection scrollDirection) {
                return true;
            }
            @Override
            public void canNotScroll() {
                AudioManager.getInstance().playRejectionTone();
            }
        });
        mScrollController.recalculateRangeRecyclerView();
    }

    private ScrollData getScrollData() {
        Context context = mVolumeViewHolder.getExpandedRootView().getContext();
        boolean isInnerScroll = context.getResources().
                getBoolean(R.bool.config_is_inner_notification_scroll);
        int size = context.getResources().getDimensionPixelSize(R.dimen.volume_dialog_item_height);
        int visibleGroups = context.getResources()
                .getInteger(R.integer.number_of_visible_volume_groups);
        return new ScrollData.ScrollDataBuilder()
                .setRootView(mVolumeViewHolder.getExpandedRootView())
                .setRecyclerView(mVolumeViewHolder.getExpandedView())
                .setScrollContainer(mVolumeViewHolder.getExpandedRootView()
                        .findViewById(R.id.include_tabs_scroll_layout))
                .setVisibleItemForGrid(visibleGroups)
                .setIsTimeDelayedScrollbarVisibility(false)
                .setIsUseInternalScrollBar(isInnerScroll)
                .setHeightItemWithDimens(size)
                .setContentHide(true)
                .setDisableScrollBarStatus(true)
                .build();
    }

    private void updateExpandedButton() {
        ImageView expandButton = mVolumeViewHolder.getExpandButton();
        expandButton.setBackgroundDrawable(null);
        expandButton.setImageResource(hmi.common.resources.R.drawable.ic_close_40);
        expandButton.setOnClickListener(mOnClickListener);
        int marginStart = expandButton.getResources()
                .getDimensionPixelSize(R.dimen.volume_dialog_expand_margin_start_expanded);
        LinearLayout.LayoutParams layoutParams =
                (LinearLayout.LayoutParams) expandButton.getLayoutParams();
        layoutParams.setMarginStart(marginStart);
        expandButton.requestLayout();
    }

    private void updateTextView() {
        TextView volumeValue = mVolumeViewHolder.getVolumeValueTextView();
        volumeValue.setVisibility(View.GONE);

        mVolumeViewHolder.getVolumeHeaderExpendedTextView().setVisibility(View.VISIBLE);
    }

    public void setView(VolumeViewHolderSingle volumeViewHolder) {
        mVolumeViewHolder = volumeViewHolder;
        Context context = mVolumeViewHolder.getExpandButton().getContext();
        mItemHeight = context.getResources().getDimensionPixelSize(R.dimen.volume_dialog_item_height);
        mVerticalMargin = context.getResources().getDimensionPixelSize(R.dimen.volume_dialog_recycler_view_margin_vertical);
        mItemMarginBottom = context.getResources().getDimensionPixelSize(R.dimen.volume_dialog_item_margin_bottom);
        mItemMarginTop = context.getResources().getDimensionPixelSize(R.dimen.volume_dialog_item_margin_top);
    }

    public void setOnClickListener(View.OnClickListener onClickListener) {
        mOnClickListener = onClickListener;
    }

    public void addCallback(IVolumeCallback callback) {
        GLog.i(TAG, "addCallback: " + callback);
        if (callback != null) {
            mListeners.register(callback);
        }
    }

    public int getHeight() {
        Context context = mVolumeViewHolder.getExpandButton().getContext();
        int visibleGroups = context.getResources().
                getInteger(R.integer.number_of_visible_volume_groups);
        int volumeDialogHeight = context.getResources().
                getDimensionPixelSize(R.dimen.volume_dialog_height);
        int padding = context.getResources().
                getDimensionPixelSize(R.dimen.volume_dialog_expand_root_padding);
        int minPopupHeight = context.getResources().
                getDimensionPixelSize(R.dimen.volume_dialog_expand_min_height);
        int max = Math.min(mData.size(), visibleGroups);
        int recycleViewHeight = max * mItemHeight;
        int marginBottom = (max - 1) * mItemMarginBottom;
        int marginTop = (max - 1) * mItemMarginTop;
        int verticalMargin = 2 * mVerticalMargin;
        int calculatedHeight = recycleViewHeight + marginBottom + marginTop + verticalMargin + volumeDialogHeight + padding;
        return Math.max(calculatedHeight, minPopupHeight);
    }
}
