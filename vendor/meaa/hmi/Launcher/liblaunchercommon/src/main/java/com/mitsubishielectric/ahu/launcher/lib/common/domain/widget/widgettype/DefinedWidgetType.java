/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public enum DefinedWidgetType implements DefinedWidgetName {
    MEDIA("media"),
    PHONE_FAVORITES("phone_favorites"),
    PHONE_RECENTS("phone_recents"),
    SEATS("seats"),
    CHARGE_SCHEDULE("charge_schedule"),
    BATTERY_USAGE("battery_usage"),
    TRIP_A("trip_a"),
    TRIP_B("trip_b"),
    SHORTCUTS("shortcuts"),
    ADD_WIDGET("add_widget"),
    COMFORT("climate"),
    NAVI("av_navi");

    private final String mName;

    DefinedWidgetType(String name) {
        mName = name;
    }

    public static DefinedWidgetType create(String name) {
        switch (name) {
            case "media":
                return MEDIA;
            case "phone_favorites":
                return PHONE_FAVORITES;
            case "phone_recents":
                return PHONE_RECENTS;
            case "seats":
                return SEATS;
            case "charge_schedule":
                return CHARGE_SCHEDULE;
            case "battery_usage":
                return BATTERY_USAGE;
            case "trip_a":
                return TRIP_A;
            case "trip_b":
                return TRIP_B;
            case "shortcuts":
                return SHORTCUTS;
            case "climate":
                return COMFORT;
            case "av_navi":
                return NAVI;

            default:
            case "add_widget":
                return ADD_WIDGET;
        }
    }

    @Override
    public String toString() {
        return mName;
    }

    @Override
    public String getName() {
        return mName;
    }
}