/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.util.AttributeSet;
import android.view.ViewGroup;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public class R1ConstraintLayout extends ConstraintLayout implements R1ThemeGroupEntity {
    private final Map<String, String> mValues = new HashMap<>();

    public R1ConstraintLayout(Context context) {
        super(context);
    }

    public R1ConstraintLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        parseAttributes(attrs);
    }

    public R1ConstraintLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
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
