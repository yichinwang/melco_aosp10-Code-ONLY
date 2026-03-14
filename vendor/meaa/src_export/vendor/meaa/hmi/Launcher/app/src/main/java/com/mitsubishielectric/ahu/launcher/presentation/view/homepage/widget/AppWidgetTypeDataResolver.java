/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget;

import android.content.ComponentName;
import android.os.Bundle;

import com.mitsubishielectric.ahu.launcher.presentation.view.activityviewwidget.FragmentActivityView;
import com.mitsubishielectric.ahu.launcher.presentation.view.addwidget.FragmentAddWidget;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.WidgetShortcutsFragment;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.ADD_WIDGET;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.BATTERY_USAGE;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.CHARGE_SCHEDULE;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.COMFORT;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.MEDIA;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.NAVI;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.PHONE_FAVORITES;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.PHONE_RECENTS;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.SEATS;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.SHORTCUTS;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.TRIP_A;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.TRIP_B;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeDataResolver {

    public Data resolve(String widgetTypeName) {
        String className = null;
        Bundle bundle = null;
        if (widgetTypeName.equals(MEDIA.toString())) {
            className = "com.mitsubishielectric.ahu.app.media.MediaWidgetFragment";
        }
        if (widgetTypeName.equals(PHONE_FAVORITES.toString())) {
            className = "com.mitsubishielectric.ahu.app.phone.PhoneFavoriteWidgetFragment";
        }
        if (widgetTypeName.equals(PHONE_RECENTS.toString())) {
            className = "com.mitsubishielectric.ahu.app.phone.PhoneRecentWidgetFragment";
        }
        if (widgetTypeName.equals(SEATS.toString())) {
            className = "com.mitsubishielectric.ahu.app.climate.ComfortWidgetFragment";
        }
        if (widgetTypeName.equals(CHARGE_SCHEDULE.toString())) {
            className = "";
        }
        if (widgetTypeName.equals(BATTERY_USAGE.toString())) {
            className = "";
        }
        if (widgetTypeName.equals(TRIP_A.toString())) {
            className = "com.mitsubishielectric.ahu.app.vehicle.TripAWidgetFragment";
        }
        if (widgetTypeName.equals(TRIP_B.toString())) {
            className = "com.mitsubishielectric.ahu.app.vehicle.TripBWidgetFragment";
        }
        if (widgetTypeName.equals(SHORTCUTS.toString())) {
            className = WidgetShortcutsFragment.class.getName();
        }
        if (widgetTypeName.equals(ADD_WIDGET.toString())) {
            className = FragmentAddWidget.class.getName();
        }
        if (widgetTypeName.equals(COMFORT.toString())) {
            className = "com.mitsubishielectric.ahu.app.climate.ClimateWidgetFragment";
        }
        if (widgetTypeName.equals(NAVI.toString())) {
            className = FragmentActivityView.class.getName();
            bundle = new Bundle();
            bundle.putParcelable(FragmentActivityView.ARG_ACTIVITY_VIEW_COMPONENT_NAME,
                    new ComponentName("com.tomtom.r1navapp", "com.tomtom.r1navapp.R1MiniAppActivity"));
            bundle.putParcelable(FragmentActivityView.ARG_ACTIVITY_VIEW_FULLSCREEN_COMPONENT_NAME,
                    new ComponentName("com.tomtom.r1navapp", "com.tomtom.r1navapp.R1MainActivity"));
        }
        return new Data(className, bundle);
    }

    public static class Data {
        private final String mClassName;
        private final Bundle mBundle;

        public Data(String className, Bundle bundle) {
            mClassName = className;
            mBundle = bundle;
        }

        public String getClassName() {
            return mClassName;
        }

        public Bundle getBundle() {
            return mBundle;
        }
    }
}
