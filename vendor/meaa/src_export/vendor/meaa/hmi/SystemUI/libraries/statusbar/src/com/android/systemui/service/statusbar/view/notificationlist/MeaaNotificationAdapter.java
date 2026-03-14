/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view.notificationlist;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Rect;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.text.BidiFormatter;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.controller.ItemIteratorController;
import com.android.systemui.service.statusbar.data.group.ITimeStampItem;
import com.android.systemui.service.statusbar.data.group.TimeStampGroupHolder;
import com.android.systemui.service.statusbar.notification.MeaaNotification;
import com.android.systemui.service.statusbar.notification.MeaaNotificationClickListener;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.text.DateFormat;
import java.util.List;
import java.util.Locale;

import static com.android.systemui.service.statusbar.controller.ItemIteratorController.CHANGE_FOCUS;
import static com.android.systemui.service.statusbar.controller.ItemIteratorController.CHANGE_SELECTION;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public final class MeaaNotificationAdapter extends RecyclerView.Adapter<MeaaNotificationAdapter.MeaaNotificationHolder> {
    private static final String TAG = MeaaNotificationAdapter.class.getSimpleName();

    private MeaaNotificationClickListener mListener;
    private Context mContext;
    private TimeStampGroupHolder<MeaaNotification> mTimeStampGroup;
    private String mTitleFormat;
    private ItemIteratorController mItemIteratorController;

    MeaaNotificationAdapter(Context context) {
        mContext = context;
        mTimeStampGroup = new TimeStampGroupHolder<>(context);
        mTitleFormat = mContext.getResources().getString(R.string.notification_item_title_format);
    }

    void updateDataSet(List<MeaaNotification> dataSet) {
        mTimeStampGroup.clear();
        addAll(dataSet);
    }

    @Override
    public MeaaNotificationHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == ITimeStampItem.HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_item_layout_header, parent, false);
            return new MeaaNotificationHolder(viewType, view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_item_layout, parent, false);
            return new MeaaNotificationHolder(viewType, view);
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (mTimeStampGroup.getItem(position) == null) {
            return -1;
        }
        return mTimeStampGroup.getItem(position).getType();
    }

    public void setItemIteratorController(ItemIteratorController itemIteratorController) {
        mItemIteratorController = itemIteratorController;
    }

    @Override
    public void onBindViewHolder(MeaaNotificationHolder holder, final int position) {
        setItemViewBackground(position, holder.itemView);
        MeaaNotification meaaNotification = mTimeStampGroup.getItem(position);
        if (meaaNotification.getType() == ITimeStampItem.CHILD) {
            BidiFormatter bidiFormatter = BidiFormatter.getInstance();
            String title = String.format(mTitleFormat,
                    bidiFormatter.unicodeWrap(meaaNotification.getTitle()));
            holder.mTitle.setText(title);
            holder.mTime.setText(meaaNotification.getTimeVerbose());
            holder.mIcon.setImageDrawable(meaaNotification.getSmallIcon().loadDrawable(mContext));

            if (meaaNotification.getActions() != null && meaaNotification.getActions().length > 0) {
                if (holder.mAction1 != null) {
                    holder.mAction1.setVisibility(View.VISIBLE);
                    Notification.Action action1 = meaaNotification.getActions()[0];

                    if (action1.actionIntent != null) {
                        holder.mAction1.setOnClickListener(v1 -> {
                            try {
                                action1.actionIntent.send();
                            } catch (PendingIntent.CanceledException e) {
                                GLog.d(TAG, "Couldn't send action intent (Canceled)");
                            }
                        });
                    }

                    holder.mAction1.setText(TextUtils.isEmpty(action1.title) ? "" : action1.title);
                }
            } else {
                if (holder.mAction1 != null) {
                    holder.mAction1.setVisibility(View.GONE);
                }
            }

            if (MeaaNotificationManager.getInstance().isSupportUpdateSettings(meaaNotification)) {
                holder.mMenu.setImageResource(hmi.common.resources.R.drawable.notification_arrow_down_selector);
            } else {
                holder.mMenu.setImageResource(hmi.common.resources.R.drawable.notification_delete_selector);
            }

            boolean hasSubtext = !TextUtils.isEmpty(meaaNotification.getSubText());
            if (holder.mSubText != null && hasSubtext) {
                String subText = String.format(Locale.US, "%s, ", meaaNotification.getSubText());
                holder.mSubText.setText(subText);
            }
        } else {
            holder.mTitle.setText(meaaNotification.getText());
        }
    }

    @Override
    public void onBindViewHolder(@NonNull MeaaNotificationHolder holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty() && payloads.contains(CHANGE_FOCUS)) {
            setItemViewBackground(position, holder.itemView);
        } else if (!payloads.isEmpty() && payloads.contains(CHANGE_SELECTION)) {
            setItemViewBackground(position, holder.itemView);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    private void setItemViewBackground(int itemPosition, View itemView) {
        int backgroundResId;
        if (isFocused(itemPosition)) {
            backgroundResId = hmi.common.resources.R.drawable.list_item_bg_focused;
        } else if(isSelected(itemPosition)) {
            backgroundResId = hmi.common.resources.R.drawable.list_item_bg_selected;
        } else {
            backgroundResId = hmi.common.resources.R.drawable.list_item_bg;
        }
        itemView.setBackground(mContext.getDrawable(backgroundResId));
    }

    private boolean isFocused(int itemPosition) {
        return mItemIteratorController != null && mItemIteratorController.isFocused(itemPosition);
    }

    private boolean isSelected(int itemPosition) {
        return mItemIteratorController != null && mItemIteratorController.isSelected(itemPosition);
    }

    void setNotificationListener(MeaaNotificationClickListener listener) {
        mListener = listener;
    }

    @Override
    public int getItemCount() {
        return mTimeStampGroup.getItemsSize();
    }

    void add(MeaaNotification item) {
        mTimeStampGroup.addNew(item);
        notifyDataSetChanged();
        GLog.d(TAG, "getItemCount: notify dataSet changed" );
    }

    MeaaNotification get(int position) {
        return mTimeStampGroup.getItem(position);
    }

    private void addAll(List<MeaaNotification> notifications) {
        mTimeStampGroup.setData(notifications);
        notifyDataSetChanged();
    }

    void remove(MeaaNotification item) {
        mTimeStampGroup.remove(item);
        notifyDataSetChanged();
        GLog.d(TAG, "remove: notify dataSet changed" );
    }

    void removeAll() {
        mTimeStampGroup.clear();
        notifyDataSetChanged();
    }

    public void onNewDay() {
        mTimeStampGroup.onNewDay();
        notifyDataSetChanged();
    }

    public void setDateFormat(DateFormat dateFormat) {
        mTimeStampGroup.setDateFormat(dateFormat);
    }

    public void updateItemDateFormat(DateFormat dateFormatNotificationItem) {
        for (MeaaNotification meaaNotification : mTimeStampGroup.getItems()) {
            meaaNotification.updateTime(dateFormatNotificationItem);
        }
        notifyDataSetChanged();
    }

    class MeaaNotificationHolder extends RecyclerView.ViewHolder {
        private ImageView mIcon;
        private TextView mTitle;
        private TextView mSubText;
        private TextView mTime;
        private ImageView mMenu;
        private Button mAction1;

        MeaaNotificationHolder(int type, View v) {
            super(v);
            mTitle = v.findViewById(R.id.notification_item_title);
            mTime = v.findViewById(R.id.notification_item_time);
            if (type == ITimeStampItem.HEADER) {
                return;
            }
            mIcon = v.findViewById(R.id.notification_item_icon);
            mSubText = v.findViewById(R.id.notification_item_sub_text);
            mMenu = v.findViewById(R.id.notification_item_menu);
            mAction1 = v.findViewById(R.id.notification_item_direct_action_1);

            v.setOnClickListener(v1 -> {
                if (mListener != null) {
                    mListener.onItemClick(mTimeStampGroup.getItem(getAdapterPosition()));
                }
            });

            mMenu.setOnClickListener(view -> {
                if (mListener != null) {
                    mMenu.setImageResource(hmi.common.resources.R.drawable.notification_arrow_up_selector);
                    Rect rect = new Rect();
                    view.getGlobalVisibleRect(rect);
                    mListener.onActionItemClick((mTimeStampGroup.getItem(getAdapterPosition())), rect);
                }
            });
        }
    }
}
