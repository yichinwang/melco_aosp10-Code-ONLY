/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.AppWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeMapper {
    private final Context mContext;

    public AppWidgetTypeMapper(Context context) {
        mContext = context;
    }

    List<AppWidgetType> map(EnumSet<DefinedWidgetType> definedWidgetTypes) {
        return definedWidgetTypes.stream()
                .map(this::map)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private AppWidgetType map(DefinedWidgetType widgetType) {
        int iconId = 0;
        int labelId = 0;
        boolean widgetWasFound = true;

        switch (widgetType) {
            case MEDIA:
                iconId = hmi.common.resources.R.drawable.ic_music_64;
                labelId = hmi.common.resources.R.string.home_widget_now_playing;
                break;
            case PHONE_FAVORITES:
                iconId = hmi.common.resources.R.drawable.ic_phone_favorites_64;
                labelId = hmi.common.resources.R.string.home_widget_phone_favorites;
                break;
            case PHONE_RECENTS:
                iconId = hmi.common.resources.R.drawable.ic_phone_recents_64;
                labelId = hmi.common.resources.R.string.home_widget_phone_recents;
                break;
            case SEATS:
                iconId = hmi.common.resources.R.drawable.ic_seat_wheel_64;
                labelId = hmi.common.resources.R.string.home_widget_seats_and_wheel;
                break;
            case CHARGE_SCHEDULE:
                iconId = hmi.common.resources.R.drawable.ic_charge_schedule_64;
                labelId = hmi.common.resources.R.string.home_widget_charge_schedule;
                break;
            case BATTERY_USAGE:
                iconId = hmi.common.resources.R.drawable.ic_battery_charging_3_64;
                labelId = hmi.common.resources.R.string.home_widget_battery_usage;
                break;
            case TRIP_A:
                iconId = hmi.common.resources.R.drawable.ic_vehicle_64;
                labelId = hmi.common.resources.R.string.home_widget_trip_a;
                break;
            case TRIP_B:
                iconId = hmi.common.resources.R.drawable.ic_vehicle_64;
                labelId = hmi.common.resources.R.string.home_widget_trip_b;
                break;
            case SHORTCUTS:
                iconId = hmi.common.resources.R.drawable.ic_custom_shortcuts_64;
                labelId = hmi.common.resources.R.string.home_widget_shortcuts;
                break;
            case ADD_WIDGET:
                // todo create on the presentation layer?
                iconId = hmi.common.resources.R.drawable.ic_delete_64;
                labelId = hmi.common.resources.R.string.home_remove_widget;
                break;
            case COMFORT:
                iconId = hmi.common.resources.R.drawable.ic_comfort_64;
                labelId = hmi.common.resources.R.string.home_widget_comfort;
                break;
            case NAVI:
                iconId = hmi.common.resources.R.drawable.ic_navigation_64;
                labelId = hmi.common.resources.R.string.pa_title_profile_info_box5;
                break;
            default:
                widgetWasFound = false;
        }

        //noinspection ConstantConditions
        if (widgetWasFound) {
            Drawable icon = mContext.getResources()
                    .getDrawableForDensity(iconId,
                            mContext.getResources().getConfiguration().densityDpi,
                            mContext.getTheme());
            String label = mContext.getString(labelId);
            String name = widgetType.toString();
            return new AppWidgetType(icon, label, name);
        } else {
            return null;
        }
    }
}
