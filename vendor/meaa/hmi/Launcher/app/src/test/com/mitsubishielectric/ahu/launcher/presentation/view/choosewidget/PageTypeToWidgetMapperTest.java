/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;


import static com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType.LAYOUT_50x50;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType.LAYOUT_50x25x25;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType.LAYOUT_25x25x50;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType.LAYOUT_25x25x25x25;
import static org.junit.Assert.assertEquals;
/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
@PrepareForTest({GLog.class})
@RunWith(RobolectricTestRunner.class)
public class PageTypeToWidgetMapperTest {

    private static final int WIDGET_POSITION_0 = 0;
    private static final int WIDGET_POSITION_1 = 1;
    private static final int WIDGET_POSITION_2 = 2;
    private static final int WIDGET_POSITION_3 = 3;

    @Test
    public void getIconResLayout50x50Position0() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_50x50, WIDGET_POSITION_0);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_50_50_first_active);
    }

    @Test
    public void getIconResLayout50x50Position1() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_50x50, WIDGET_POSITION_1);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_50_50_second_active);
    }

    @Test
    public void getIconResLayout50x25x25Position0() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_50x25x25, WIDGET_POSITION_0);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_50_25_25_first_active);
    }

    @Test
    public void getIconResLayout50x25x25Position1() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_50x25x25, WIDGET_POSITION_1);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_50_25_25_second_active);
    }

    @Test
    public void getIconResLayout50x25x25Position2() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_50x25x25, WIDGET_POSITION_2);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_50_25_25_third_active);
    }

    @Test
    public void getIconResLayout25x25x50Position0() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x50, WIDGET_POSITION_0);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_50_first_active);
    }

    @Test
    public void getIconResLayout25x25x50Position1() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x50, WIDGET_POSITION_1);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_50_second_active);
    }

    @Test
    public void getIconResLayout25x25x50Position2() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x50, WIDGET_POSITION_2);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_50_third_active);
    }

    @Test
    public void getIconResLayout25x25x25x25Position0() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x25x25, WIDGET_POSITION_0);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_25_25_first_active);
    }

    @Test
    public void getIconResLayout25x25x25x25Position1() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x25x25, WIDGET_POSITION_1);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_25_25_third_active);
    }

    @Test
    public void getIconResLayout25x25x25x25Position2() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x25x25, WIDGET_POSITION_2);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_25_25_second_active);
    }

    @Test
    public void getIconResLayout25x25x25x25Position3() {
        int iconRes = PageTypeToWidgetMapper.getIconResource(LAYOUT_25x25x25x25, WIDGET_POSITION_3);
        assertEquals(iconRes, hmi.common.resources.R.drawable.ic_widget_25_25_25_25_fourth_active);
    }
}