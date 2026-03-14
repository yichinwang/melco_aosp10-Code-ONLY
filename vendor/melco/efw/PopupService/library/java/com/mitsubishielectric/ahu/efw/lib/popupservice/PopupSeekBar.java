package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.RemoteViews;
import android.widget.SeekBar;

@RemoteViews.RemoteView
public class PopupSeekBar extends SeekBar {
    public PopupSeekBar(Context context) {
        super(context);
    }

    public PopupSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public PopupSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public PopupSeekBar(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @android.view.RemotableViewMethod
    public void setMin(int min) {
        super.setMin(min);
    }

    @android.view.RemotableViewMethod
    public void setMax(int max) {
        super.setMax(max);
    }
}

