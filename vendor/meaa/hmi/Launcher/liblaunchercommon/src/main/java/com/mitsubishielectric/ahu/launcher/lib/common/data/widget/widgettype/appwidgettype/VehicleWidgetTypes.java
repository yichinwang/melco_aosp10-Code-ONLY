/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.EnumSet;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class VehicleWidgetTypes {

    EnumSet<DefinedWidgetType> getDefinedWidgetTypes() {
        return EnumSet.of(
                DefinedWidgetType.MEDIA,
                DefinedWidgetType.PHONE_FAVORITES,
                DefinedWidgetType.PHONE_RECENTS,
                DefinedWidgetType.TRIP_A,
                DefinedWidgetType.TRIP_B,
                DefinedWidgetType.COMFORT,
                DefinedWidgetType.SEATS,
                DefinedWidgetType.ADD_WIDGET,
                DefinedWidgetType.SHORTCUTS,
                DefinedWidgetType.NAVI
        );
    }
}
