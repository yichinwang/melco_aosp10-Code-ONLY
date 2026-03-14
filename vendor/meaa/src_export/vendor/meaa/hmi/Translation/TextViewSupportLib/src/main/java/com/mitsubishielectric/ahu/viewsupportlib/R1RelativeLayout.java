/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.content.Context;
import androidx.annotation.NonNull;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.RemoteViews;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
@RemoteViews.RemoteView
public class R1RelativeLayout extends RelativeLayout implements R1ThemeGroupEntity {

    private final Map<String, String> mValues = new HashMap<>();

    public R1RelativeLayout(Context context) {
        super(context);
    }

    public R1RelativeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        parseAttributes(attrs);
    }

    public R1RelativeLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        parseAttributes(attrs);
    }

    public R1RelativeLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        parseAttributes(attrs);
    }

    @NonNull
    @Override
    public final ViewGroup viewGroup() {
        return this;
    }

    @NonNull
    @Override
    public final Map<String, String> values() {
        return mValues;
    }
}
