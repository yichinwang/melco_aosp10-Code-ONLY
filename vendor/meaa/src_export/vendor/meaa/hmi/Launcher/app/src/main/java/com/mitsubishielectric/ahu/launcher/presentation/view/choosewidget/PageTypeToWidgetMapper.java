/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;

import java.util.Locale;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public final class PageTypeToWidgetMapper {
    private static final String TAG = PageTypeToWidgetMapper.class.getSimpleName();

    public static int getIconResource(PageLayoutType layoutType, int widgetIndex) {
        String msg = String.format(Locale.US, "getIconResource() for pageLayoutType(%s), widgetIndex(%d)",
                layoutType.getName(), widgetIndex);
        GLog.d(TAG, msg);
        switch (layoutType) {
            default:
            case LAYOUT_50x50:
                return getIconResourceForLayout50x50(widgetIndex);
            case LAYOUT_50x25x25:
                return getIconResourceForLayout50x25x25(widgetIndex);
            case LAYOUT_25x25x50:
                return getIconResourceForLayout25x25x50(widgetIndex);
            case LAYOUT_25x25x25x25:
                return getIconResourceForLayout25x25x25x25(widgetIndex);
        }
    }

    private static int getIconResourceForLayout50x50(int widgetIndex) {
        switch (widgetIndex) {
            default:
            case 0:
                return hmi.common.resources.R.drawable.ic_widget_50_50_first_active;
            case 1:
                return hmi.common.resources.R.drawable.ic_widget_50_50_second_active;
        }
    }

    private static int getIconResourceForLayout50x25x25(int widgetIndex) {
        switch (widgetIndex) {
            default:
            case 0:
                return hmi.common.resources.R.drawable.ic_widget_50_25_25_first_active;
            case 1:
                return hmi.common.resources.R.drawable.ic_widget_50_25_25_second_active;
            case 2:
                return hmi.common.resources.R.drawable.ic_widget_50_25_25_third_active;
        }
    }

    private static int getIconResourceForLayout25x25x50(int widgetIndex) {
        switch (widgetIndex) {
            default:
            case 0:
                return hmi.common.resources.R.drawable.ic_widget_25_25_50_first_active;
            case 1:
                return hmi.common.resources.R.drawable.ic_widget_25_25_50_second_active;
            case 2:
                return hmi.common.resources.R.drawable.ic_widget_25_25_50_third_active;
        }
    }

    private static int getIconResourceForLayout25x25x25x25(int widgetIndex) {
        switch (widgetIndex) {
            default:
            case 0:
                return hmi.common.resources.R.drawable.ic_widget_25_25_25_25_first_active;
            case 1:
                return hmi.common.resources.R.drawable.ic_widget_25_25_25_25_third_active;
            case 2:
                return hmi.common.resources.R.drawable.ic_widget_25_25_25_25_second_active;
            case 3:
                return hmi.common.resources.R.drawable.ic_widget_25_25_25_25_fourth_active;
        }
    }
}
