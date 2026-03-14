/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 12.07.19.
 */
public final class VolumeData {
    private final int mGroup;
    @DrawableRes
    private int mChannelIconId;
    private int mValue;
    private boolean mIsActive;

    @Nullable
    private String mLabelResId;

    public VolumeData(int group, int value, @DrawableRes int channelIconId) {
        mGroup = group;
        mValue = value;
        mChannelIconId = channelIconId;
    }

    public int getValue() {
        return mValue;
    }

    public void setValue(int value) {
        mValue = value;
    }

    public void setActive(boolean isActive) {
        mIsActive = isActive;
    }

    public boolean isActive() {
        return mIsActive;
    }

    public int getGroup() {
        return mGroup;
    }

    @DrawableRes
    public int getChannelIconId() {
        return mChannelIconId;
    }

    @NonNull
    public String getLabelResId() {
        return mLabelResId;
    }

    public void setLabelResId(@Nullable String labelResId) {
        mLabelResId = labelResId;
    }
}
