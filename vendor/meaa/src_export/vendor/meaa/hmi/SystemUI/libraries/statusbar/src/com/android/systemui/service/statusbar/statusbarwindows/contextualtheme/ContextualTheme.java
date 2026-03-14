/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.contextualtheme;

import androidx.annotation.AnimatorRes;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Objects;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class ContextualTheme {

    private final String mName;
    @AnimatorRes
    private final int mAnimationResourceId;
    private final String mDate;
    private final int mType;

    public static final int TYPE_NORTH = 0;
    public static final int TYPE_SOUTH = 1;

    @IntDef({TYPE_NORTH, TYPE_SOUTH})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Type {
    }

    public ContextualTheme(@AnimatorRes int animation, @NonNull String date, @Type int type) {
        this(null, animation, date, type);
    }

    public ContextualTheme(@Nullable String name, @AnimatorRes int animation, @NonNull String date, @Type int type) {
        mName = name;
        mAnimationResourceId = animation;
        mDate = date;
        mType = type;
    }

    @Nullable
    public String getName() {
        return mName;
    }

    public int getAnimationResId() {
        return mAnimationResourceId;
    }

    @NonNull
    public String getDate() {
        return mDate;
    }

    @Type
    public int getType() {
        return mType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContextualTheme that = (ContextualTheme) o;
        return mType == that.mType &&
                Objects.equals(mDate, that.mDate);
    }

    @Override
    public String toString() {
        return mName + " " + mDate;
    }

    @Override
    public int hashCode() {

        return Objects.hash(mDate, mType);
    }
}
