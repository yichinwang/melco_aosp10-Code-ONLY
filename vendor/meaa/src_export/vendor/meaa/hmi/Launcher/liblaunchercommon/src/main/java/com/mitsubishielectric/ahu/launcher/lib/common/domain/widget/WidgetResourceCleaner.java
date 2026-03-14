/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetResourceCleaner {
    private static final String TAG = WidgetResourceCleaner.class.getSimpleName();
    private final ShortcutResourceCleaner mShortcutResourceCleaner;
    private final LauncherServiceProxy mLauncherServiceProxy;

    public WidgetResourceCleaner(ShortcutResourceCleaner shortcutResourceCleaner,
                                 LauncherServiceProxy launcherServiceProxy) {
        mShortcutResourceCleaner = shortcutResourceCleaner;
        mLauncherServiceProxy = launcherServiceProxy;
    }

    public void clean(List<Widget> widgets) {
        GLog.d(TAG, "clean(); widgets = " + widgets.toString());
        widgets.stream()
                .filter(widget -> widget instanceof ShortcutWidget)
                .flatMap((Function<Widget, Stream<Shortcut>>) widget ->
                        ((ShortcutWidget) widget).getShortcuts().stream())
                .forEach(mShortcutResourceCleaner::clean);
        widgets.stream()
                .filter(widget -> widget instanceof SystemWidget)
                .map(widget -> ((SystemWidget) widget))
                .forEach(systemWidget ->
                        mLauncherServiceProxy.removeWidgetIdFromSystem(systemWidget.getSystemId()));
    }

    public void clean(Widget widget) {
        GLog.d(TAG, "clean(); widget = " + widget);
        clean(Stream.of(widget).collect(Collectors.toList()));
    }
}