/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 18.02.20.
 */
public abstract class Widget implements Cloneable, Comparable<Widget> {
    private static final String LOG_TAG = Widget.class.getSimpleName();
    private final String mId;
    private final String mType;
    private int mWidgetIndex;
    private WidgetSize mWidgetSize;

    Widget(String id, int widgetIndex, WidgetSize widgetSize, String type) {
        mId = id;
        mWidgetIndex = widgetIndex;
        mWidgetSize = widgetSize;
        mType = type;
    }

    public int getWidgetIndex() {
        return mWidgetIndex;
    }

    public void setWidgetIndex(int newWidgetIndex) {
        mWidgetIndex = newWidgetIndex;
    }

    public WidgetSize getWidgetSize() {
        return mWidgetSize;
    }

    public void setWidgetSize(WidgetSize widgetSize) {
        mWidgetSize = widgetSize;
    }

    public String getType() {
        return mType;
    }

    @Override
    public int compareTo(@NonNull Widget that) {
        return mWidgetIndex - that.getWidgetIndex();
    }

    @Override
    public Object clone() {
        Widget clone = null;
        try {
            clone = (Widget) super.clone();
        } catch (CloneNotSupportedException e) {
            GLog.w(LOG_TAG, e.getMessage());
        }
        return clone;
    }

    public String getId() {
        return mId;
    }

    @Override
    public String toString() {
        return "Widget{" +
                "mId='" + mId + '\'' +
                ", mType='" + mType + '\'' +
                ", mWidgetIndex=" + mWidgetIndex +
                ", mWidgetSize=" + mWidgetSize +
                '}';
    }
}
