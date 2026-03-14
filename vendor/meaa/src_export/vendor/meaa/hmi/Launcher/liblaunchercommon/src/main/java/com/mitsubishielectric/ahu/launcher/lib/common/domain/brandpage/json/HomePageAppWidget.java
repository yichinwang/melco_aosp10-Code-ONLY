/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json;

import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class HomePageAppWidget {

    static final String KEY_HOME_PAGE_APP_WIDGET_PLACEMENTS = "HomePageAppWidgetPlacements";

    private List<HomePageAppWidgetPlacementsItem> mHomePageAppWidgetPlacements;

    public HomePageAppWidget(final List<HomePageAppWidgetPlacementsItem> homePageAppWidgetPlacements) {
        mHomePageAppWidgetPlacements = homePageAppWidgetPlacements;
    }

    public List<HomePageAppWidgetPlacementsItem> getHomePageAppWidgetPlacements() {
        return mHomePageAppWidgetPlacements;
    }
}