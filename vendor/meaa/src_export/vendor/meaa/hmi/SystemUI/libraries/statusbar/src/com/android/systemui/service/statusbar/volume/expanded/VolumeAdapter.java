/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume.expanded;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.content.Context;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.volume.VolumeData;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.android.systemui.service.statusbar.StatusBar.Constants.HMI_RESOURCES_PACKAGE_NAME;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 12.07.19.
 */
public class VolumeAdapter extends RecyclerView.Adapter<VolumeAdapter.VolumeVH> {

    private static final String TAG = VolumeAdapter.class.getSimpleName();
    static final String UPDATE_VALUE = "VALUE_UPDATE";
    private static final String UPDATE_MIN_MAX = "VALUE_MIN_MAX";
    private List<VolumeData> mData;

    private IListener mListener;
    private int mVolumeMinValue;
    private int mVolumeMaxValue;

    public void setListener(IListener listener) {
        mListener = listener;
    }

    public void setData(List<VolumeData> data) {
        mData = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VolumeVH onCreateViewHolder(ViewGroup parent, int viewType) {
        GLog.d(TAG, "onCreateViewHolder: ");
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.volume_item_view, parent, false);
        VolumeVH volumeVH = new VolumeVH(mListener, itemView);
        volumeVH.mSeekBar.setMin(0);
        volumeVH.mSeekBar.setMax(mVolumeMaxValue - mVolumeMinValue);
        return volumeVH;
    }

    @Override
    public void onBindViewHolder(@NonNull VolumeVH holder, int position, List<Object> payloads) {
        if (!payloads.isEmpty() && payloads.contains(UPDATE_VALUE)) {
            VolumeData data = mData.get(position);
            updateValue(holder, data.getValue());
        } else if (!payloads.isEmpty() && payloads.contains(UPDATE_MIN_MAX)) {
            holder.mSeekBar.setMax(mVolumeMaxValue - mVolumeMinValue);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull VolumeVH holder, int position) {
        GLog.d(TAG, "onBindViewHolder: ");
        VolumeData data = mData.get(position);
        updateValue(holder, data.getValue());
        updateImage(holder, data);
        updateText(holder, data);
        holder.mSeekBar.setSelected(data.isActive());
    }

    private void updateText(VolumeVH holder, VolumeData data) {
        if (holder.mName != null && data.getLabelResId() != null) {
            holder.mName.setText(Utils.getResourceIdByName(holder.mName.getContext(),
                    HMI_RESOURCES_PACKAGE_NAME,  data.getLabelResId(), "string"));
            holder.mName.setSelected(data.isActive());
        }
    }

    private void updateImage(VolumeVH holder, VolumeData data) {
        ImageView icon = holder.mIcon;
        icon.setImageResource(data.getChannelIconId());
        icon.setSelected(data.isActive());
    }

    private void updateValue(VolumeVH holder, int value) {
        holder.mSeekBar.setProgress(value - mVolumeMinValue);
        holder.mTextView.setText(String.valueOf(value));
        holder.mMinus.setEnabled(value != mVolumeMinValue);
        holder.mPlus.setEnabled(value != mVolumeMaxValue);
        if (value == mVolumeMinValue) {
            holder.mShouldDecreaseMore.set(false);
        }
        if (value == mVolumeMaxValue) {
            holder.mShouldIncreaseMore.set(false);
        }
    }

    @Override
    public int getItemCount() {
        GLog.d(TAG, "getItemCount: ");
        return mData == null ? 0 : mData.size();
    }

    public void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        GLog.d(TAG, "setVolumeRange: " + volumeMinValue + ".." + volumeMaxValue);
        mVolumeMinValue = volumeMinValue;
        mVolumeMaxValue = volumeMaxValue;
        notifyItemRangeChanged(0, getItemCount(), UPDATE_MIN_MAX);
    }

    public class VolumeVH extends RecyclerView.ViewHolder implements SeekBar.OnSeekBarChangeListener {
        private static final int LONG_CLICK_DETECTION_TIME_MS = 500;
        private static final int LONG_CLICK_STEP_MS = 200;

        private final IListener mListener;
        private final TextView mTextView;
        public ImageView mIcon;
        public TextView mName;
        public ImageView mPlus;
        public ImageView mMinus;
        private SeekBar mSeekBar;
        private Handler mH = new Handler();
        private Runnable mRunningRunnable;
        public AtomicBoolean mShouldIncreaseMore = new AtomicBoolean(false);
        public AtomicBoolean mShouldDecreaseMore = new AtomicBoolean(false);

        @SuppressLint("ClickableViewAccessibility")
        VolumeVH(IListener listener, View itemView) {
            super(itemView);
            mListener = listener;
            mSeekBar = itemView.findViewById(R.id.progress_expanded);
            mSeekBar.setOnSeekBarChangeListener(this);
            Rect seekBarRect = new Rect();
            mSeekBar.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mSeekBar.getDrawingRect(seekBarRect);
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        break;
                    case MotionEvent.ACTION_UP:
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        break;
                }
                boolean isInsideView = seekBarRect.contains((int) event.getX(), (int) event.getY());
                return !isInsideView;
            });
            mTextView = itemView.findViewById(R.id.value_expanded);
            mIcon = itemView.findViewById(R.id.icon);
            mName = itemView.findViewById(R.id.name);
            mPlus = itemView.findViewById(R.id.plus);
            mMinus = itemView.findViewById(R.id.minus);
            mMinus.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_OUTSIDE:
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP:
                        mShouldDecreaseMore.set(false);
                        if (mRunningRunnable != null) {
                            mH.removeCallbacks(mRunningRunnable);
                        }
                        break;
                    case MotionEvent.ACTION_DOWN:
                        notifyMinusClick();
                        mShouldDecreaseMore.set(true);
                        mRunningRunnable = getDecreaseVolumeRunnable();
                        mH.postDelayed(mRunningRunnable, LONG_CLICK_DETECTION_TIME_MS);
                        break;
                }
                return true;
            });
            mPlus.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_OUTSIDE:
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP:
                        mShouldIncreaseMore.set(false);
                        if (mRunningRunnable != null) {
                            mH.removeCallbacks(mRunningRunnable);
                        }
                        break;
                    case MotionEvent.ACTION_DOWN:
                        notifyPlusClick();
                        mShouldIncreaseMore.set(true);
                        mRunningRunnable = getIncreaseVolumeRunnable();
                        mH.postDelayed(mRunningRunnable, LONG_CLICK_DETECTION_TIME_MS);
                        break;
                }
                return true;
            });
        }

        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            if (fromUser) {
                mListener.onProgressChange(getAdapterPosition(), progress + mVolumeMinValue);
            }
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {

        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {

        }

        private Runnable getIncreaseVolumeRunnable() {
            return () -> {
                if (mShouldIncreaseMore.get()) {
                    notifyPlusClick();
                    mRunningRunnable = getIncreaseVolumeRunnable();
                    mH.postDelayed(mRunningRunnable, LONG_CLICK_STEP_MS);
                }
            };
        }

        private Runnable getDecreaseVolumeRunnable() {
            return () -> {
                if (mShouldDecreaseMore.get()) {
                    notifyMinusClick();
                    mRunningRunnable = getDecreaseVolumeRunnable();
                    mH.postDelayed(mRunningRunnable, LONG_CLICK_STEP_MS);
                }
            };
        }

        private void notifyMinusClick() {
            if (mListener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    mListener.onMinusClick(position);
                }
            }
        }

        private void notifyPlusClick() {
            if (mListener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    mListener.onPlusClick(position);
                }
            }
        }
    }

    public interface IListener {
        void onProgressChange(int adapterPosition, int progress);

        void onMinusClick(int adapterPosition);

        void onPlusClick(int adapterPosition);
    }
}
