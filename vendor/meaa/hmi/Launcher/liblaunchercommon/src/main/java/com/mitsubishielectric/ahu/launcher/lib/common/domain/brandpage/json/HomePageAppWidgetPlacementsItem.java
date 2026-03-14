/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class HomePageAppWidgetPlacementsItem {

    static final String KEY_HOME_PAGE_APP_WIDGET_NAME = "HomePageAppWidgetName";
    static final String KEY_HOME_PAGE_NUMBER = "HomePageNumber";
    static final String KEY_WIDGET_SIZE = "WidgetSize";
    static final String KEY_PAGE_SIDE = "PageSide";

    private final int mPageNumber;
    private final PageSide mPageSide;
    private final String mWidgetName;
    private final String mWidgetSize;
    private final VehicleLine mVehicleLine;

    public HomePageAppWidgetPlacementsItem(final int pageNumber,
                                           final PageSide pageSide,
                                           final String widgetName,
                                           final String widgetSize,
                                           final VehicleLine vehicleLine) {
        mPageNumber = pageNumber;
        mPageSide = pageSide;
        mWidgetName = widgetName;
        mWidgetSize = widgetSize;
        mVehicleLine = vehicleLine;
    }

    public PageSide getPageSide() {
        return mPageSide;
    }

    public int getPageNumber() {
        return mPageNumber;
    }

    public String getWidgetName() {
        return mWidgetName;
    }

    public String getWidgetSize() {
        return mWidgetSize;
    }

    public VehicleLine getVehicleLine() {
        return mVehicleLine;
    }
}