/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.RemoteViews;
import android.widget.SeekBar;

public class SeekBar extends AbsSeekBar {
    public SeekBar(Context context) {

    }

    public SeekBar(Context context, AttributeSet attrs) {

    }

    public SeekBar(Context context, AttributeSet attrs, int defStyleAttr) {

    }

    public SeekBar(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {

    }

    @android.view.RemotableViewMethod
    public void setMin(int min) {

    }

    @android.view.RemotableViewMethod
    public void setMax(int max) {

    }

    public interface OnSeekBarChangeListener {
        void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser);
        void onStartTrackingTouch(SeekBar seekBar);
        void onStopTrackingTouch(SeekBar seekBar);
    }

    public void setOnSeekBarChangeListener(OnSeekBarChangeListener l) {
        l.onProgressChanged(this, 0, true);
        l.onStartTrackingTouch(this);
        l.onStopTrackingTouch(this);
    }
}