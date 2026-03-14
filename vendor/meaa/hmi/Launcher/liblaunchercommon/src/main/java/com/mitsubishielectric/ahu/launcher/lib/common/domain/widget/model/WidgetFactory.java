/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import android.content.ComponentName;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.IdGenerator;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.SystemWidgetManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.AppWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.SystemWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;

import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class WidgetFactory {
    private static final String TAG = WidgetFactory.class.getSimpleName();
    private final IdGenerator mIdGenerator;
    private final SystemWidgetManager mSystemWidgetManager;

    public WidgetFactory(IdGenerator idGenerator, SystemWidgetManager systemWidgetManager) {
        mIdGenerator = idGenerator;
        mSystemWidgetManager = systemWidgetManager;
    }

    public Widget create(int widgetIndex, WidgetSize size, WidgetType widgetType) {
        String id = mIdGenerator.generateId();
        Widget widget = null;
        String widgetTypeName = widgetType.getName();
        if (widgetType instanceof AppWidgetType) {
            if (widgetTypeName.equals(DefinedWidgetType.SHORTCUTS.toString())) {
                widget = createShortcutWidget(id, widgetIndex, size);
            } else if (widgetTypeName.equals(DefinedWidgetType.ADD_WIDGET.toString())) {
                widget = createEmptyWidget(id, widgetIndex, size);
            } else {
                widget = createAppWidget(id, widgetIndex, size, widgetTypeName);
            }
        }
        if (widgetType instanceof SystemWidgetType) {
            SystemWidgetType systemWidgetType = ((SystemWidgetType) widgetType);
            ComponentName componentName = systemWidgetType.getComponentName();
            int systemWidgetId = mSystemWidgetManager.bindWidget(componentName, size);
            List<WidgetSize> supportedSizes = systemWidgetType.getSupportedSizes();
            widget = createSystemWidget(id, widgetIndex, size, widgetTypeName, systemWidgetId,
                    supportedSizes);
            if (Utils.isDebug(TAG)) {
                GLog.d(TAG, "Generated system widget id = " + systemWidgetId);
            }
        }
        if (widget == null) {
            throw new NullPointerException("Error occurs while creating the widget instance.");
        }
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "create(); widget = " + widget);
        }
        return widget;
    }

    public Widget createEmptyWidget(String id, int widgetIndex, WidgetSize size) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "createEmptyWidget(); id = " + id);
        }
        return new EmptyWidget(id, widgetIndex, size);
    }

    public Widget createEmptyWidget(int widgetIndex, WidgetSize size) {
        String id = mIdGenerator.generateId();
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "createEmptyWidget(); generated id = " + id);
        }
        return createEmptyWidget(id, widgetIndex, size);
    }

    public ShortcutWidget createShortcutWidget(String id, int widgetIndex, WidgetSize size) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "createShortcutWidget(); id = " + id);
        }
        return new ShortcutWidget(id, widgetIndex, size);
    }

    public SystemWidget createSystemWidget(String id, int widgetIndex, WidgetSize size, String type,
                                           int systemId, List<WidgetSize> supportedSizes) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "createSystemWidget(); id = " + id);
        }
        return new SystemWidget(id, widgetIndex, size, type, systemId, supportedSizes);
    }

    public AppWidget createAppWidget(String id, int widgetIndex, WidgetSize size, String type) {
        if (Utils.isDebug(TAG)) {
            GLog.d(TAG, "createAppWidget(); id = " + id);
        }
        return new AppWidget(id, widgetIndex, size, type);
    }
}
