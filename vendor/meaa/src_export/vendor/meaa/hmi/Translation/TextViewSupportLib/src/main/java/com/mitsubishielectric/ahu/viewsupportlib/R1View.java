/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RemoteViews;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
@RemoteViews.RemoteView
public class R1View extends View implements R1ThemeEntity {

    private final Map<String, String> mValues = new HashMap<>();

    public R1View(Context context) {
        super(context);
    }

    public R1View(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        parseAttributes(attrs);
    }

    public R1View(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        parseAttributes(attrs);
    }

    public R1View(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        parseAttributes(attrs);
    }

    @NonNull
    @Override
    public final View view() {
        return this;
    }

    @NonNull
    @Override
    public final Map<String, String> values() {
        return mValues;
    }
}
