/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.EmptyWidget;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 06.03.20
 */
public class Page implements Cloneable {
    private static final String LOG_TAG = Page.class.getSimpleName();

    private final String mId;
    private final PageLayoutType mLayoutType;
    private Widget[] mWidgets;

    public Page(String pageId, PageLayoutType layoutType) {
        mId = pageId;
        mLayoutType = layoutType;
        mWidgets = new Widget[mLayoutType.getWidgetsCount()];
    }

    public PageLayoutType getLayoutType() {
        return mLayoutType;
    }

    public void insertWidget(Widget widget) throws IndexOutOfBoundsException {
        GLog.d(LOG_TAG, "insertWidget(); widget = " + widget.toString());
        int widgetIndex = widget.getWidgetIndex();
        if (widgetIndex >= getLayoutType().getWidgetsCount()) {
            throw new IndexOutOfBoundsException("widgetIndex is out of Page bounds");
        }

        WidgetSize widgetSize = getLayoutType().getWidgetSizes().get(widgetIndex);
        widget.setWidgetSize(widgetSize);
        mWidgets[widgetIndex] = widget;
    }

    public Widget getWidget(int widgetIndex) throws IndexOutOfBoundsException {
        if (widgetIndex < mWidgets.length) {
            return mWidgets[widgetIndex];
        } else {
            throw new IndexOutOfBoundsException("widgetIndex is out of Page bounds");
        }
    }

    public String getId() {
        return mId;
    }

    public void swapWidgets(int indexLeft, int indexRight) {
        GLog.d(LOG_TAG, "swapWidgets(); indexLeft = " + indexLeft +
                ", indexRight = " + indexRight);
        mWidgets[indexLeft].setWidgetIndex(indexRight);
        mWidgets[indexRight].setWidgetIndex(indexLeft);
        Arrays.sort(mWidgets);

        List<WidgetSize> sizeList = mLayoutType.getWidgetSizes();
        mWidgets[indexLeft].setWidgetSize(sizeList.get(indexLeft));
        mWidgets[indexRight].setWidgetSize(sizeList.get(indexRight));
    }

    public List<Widget> getWidgets() {
        return Arrays.stream(mWidgets).collect(Collectors.toList());
    }

    public boolean isEmpty() {
        for (Widget widget : mWidgets) {
            if (!(widget instanceof EmptyWidget)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Object clone() {
        Page clone = null;
        try {
            clone = (Page) super.clone();

            clone.mWidgets = new Widget[mWidgets.length];
            for (int i = 0; i < mWidgets.length; i++) {
                clone.mWidgets[i] = (Widget) mWidgets[i].clone();
            }
        } catch (CloneNotSupportedException e) {
            GLog.w(LOG_TAG, e.getMessage());
        }
        return clone;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        final Page otherPage = (Page) object;
        return mId.equals(otherPage.mId) && mLayoutType.equals(otherPage.mLayoutType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mId);
    }

    @Override
    public String toString() {
        return "Page{" +
                "mId='" + mId + '\'' +
                ", mLayoutType=" + mLayoutType +
                ", mWidgets=" + Arrays.toString(mWidgets) +
                '}';
    }
}
