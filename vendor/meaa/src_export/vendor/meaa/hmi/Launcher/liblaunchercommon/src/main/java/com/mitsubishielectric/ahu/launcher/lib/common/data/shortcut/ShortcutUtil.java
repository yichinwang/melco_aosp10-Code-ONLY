/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut;

import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutUtil {
    private static final String TAG = ShortcutUtil.class.getSimpleName();

    public Optional<ShortcutWidget> getWidget(String widgetId, List<Page> pages) {
        String msg = String.format(Locale.US, "getWidget() by id[%s]", widgetId);
        GLog.d(TAG, msg);
        return pages.stream()
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .filter(widget -> widget.getId().equals(widgetId)
                        && widget instanceof ShortcutWidget)
                .findFirst()
                .map(widget -> ((ShortcutWidget) widget));
    }

    public boolean removeShortcut(List<Page> pages, int id) {
        String msg = String.format(Locale.US, "removeShortcut() with id[%s] from pages [%s]",
                id, pages.toString());
        GLog.d(TAG, msg);

        AtomicBoolean isShortcutFound = new AtomicBoolean(false);
        pages.stream()
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .filter(widget -> widget instanceof ShortcutWidget)
                .map(widget -> ((ShortcutWidget) widget))
                .filter(shortcutWidget -> shortcutWidget.getShortcuts().stream()
                        .anyMatch(shortcut -> shortcut.getId() == id))
                .findFirst()
                .ifPresent(shortcutWidget -> isShortcutFound.set(shortcutWidget.getShortcuts()
                        .removeIf(shortcut -> shortcut.getId() == id)));

        return isShortcutFound.get();
    }

    public boolean updateShortcutBundle(List<Page> pages, int id, Bundle bundle) {
        String msg = String.format(Locale.US, "updateShortcutBundle() with id[%s] on pages [%s]",
                id, pages.toString());
        GLog.d(TAG, msg);

        AtomicBoolean isShortcutFound = new AtomicBoolean(false);
        pages.stream()
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .filter(widget -> widget instanceof ShortcutWidget)
                .map(widget -> ((ShortcutWidget) widget))
                .filter(shortcutWidget -> shortcutWidget.getShortcuts().stream()
                        .anyMatch(shortcut -> shortcut.getId() == id))
                .findFirst()
                .ifPresent(shortcutWidget -> shortcutWidget.getShortcuts().stream()
                        .filter(shortcut -> shortcut.getId() == id)
                        .findFirst()
                        .ifPresent(shortcut -> {
                            shortcut.setBundle(bundle);
                            shortcut.setNeedToUpdateBundle(false);
                            isShortcutFound.set(true);
                            GLog.d(TAG, "updateShortcutBundle() with id[" + id + "] updated");
                        }));
        return isShortcutFound.get();
    }
}
