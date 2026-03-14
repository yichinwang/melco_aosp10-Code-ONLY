/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume;

import android.content.Context;
import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.android.systemui.R;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 09.07.19.
 */
public class VolumeViewHolderSingle {

    private final ViewGroup mView;
    private final RecyclerView mExpandedView;
    private final View mHeader;
    private final TextView mVolumeHeaderExpendedTextView;
    private final SeekBar mSeekBar;
    private final TextView mVolumeValueTextView;
    private final ImageView mExpandButton;
    private final ImageView mIcon;
    private final View mExpandedRootView;

    public VolumeViewHolderSingle(Context context) {
        final LayoutInflater inflater = (LayoutInflater)
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE );

        mView = (ViewGroup) inflater.inflate(R.layout.volume_controller, null);
        mHeader = mView.findViewById(R.id.volume_header);
        mSeekBar = mView.findViewById(R.id.progress);
        mVolumeValueTextView = mView.findViewById(R.id.volume_value);
        mVolumeHeaderExpendedTextView = mView.findViewById(R.id.volume_header_expended);
        mIcon = mView.findViewById(R.id.volume_icon);
        mExpandButton = mView.findViewById(R.id.expand_button);
        mExpandedView = mView.findViewById(R.id.expanded_layout);
        mExpandedRootView = mView.findViewById(R.id.container_recycler_view);

        Rect seekBarRect = new Rect();
        mSeekBar.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mSeekBar.getDrawingRect(seekBarRect);
                    break;
            }
            boolean isInsideView = seekBarRect.contains((int) event.getX(), (int) event.getY());
            return !isInsideView;
        });
    }

    public void destroy() {
        mSeekBar.setOnTouchListener(null);
        mSeekBar.setOnSeekBarChangeListener(null);
        mExpandButton.setOnClickListener(null);
        mView.removeAllViews();
    }

    public TextView getVolumeValueTextView() {
        return mVolumeValueTextView;
    }

    public SeekBar getSeekBar() {
        return mSeekBar;
    }

    public ViewGroup getView() {
        return mView;
    }

    public ImageView getExpandButton() {
        return mExpandButton;
    }

    public ImageView getIcon() {
        return mIcon;
    }

    public RecyclerView getExpandedView() {
        return mExpandedView;
    }

    public View getExpandedRootView() {
        return mExpandedRootView;
    }

    public View getHeader() {
        return mHeader;
    }

    public TextView getVolumeHeaderExpendedTextView() {
        return mVolumeHeaderExpendedTextView;
    }
}
