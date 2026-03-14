/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public enum DefinedSysWidgetType implements DefinedWidgetName {
    // todo@ fake data
    POWERFLOW("PowerFlowWidget"),
    E_HYBRID("BatteryLevelWidget"),
    PITCH_ROLL("PitchAndRollWidget"),
    WHEEL_ARTICULATION("SuspensionWidget"),
    GAUGES("AppWidget5"),
    TIMERS("AppWidget6");

    private final String mName;

    DefinedSysWidgetType(String name) {
        mName = name;
    }

    @Override
    public String getName() {
        return mName;
    }
}
