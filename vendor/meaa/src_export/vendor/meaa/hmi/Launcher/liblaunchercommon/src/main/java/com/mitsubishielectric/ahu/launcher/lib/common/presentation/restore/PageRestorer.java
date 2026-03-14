/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.ShortcutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class PageRestorer {
    private static final String TAG = PageRestorer.class.getSimpleName();
    private final WidgetRestorer mWidgetRestorer;
    private final WidgetFactory mWidgetFactory;
    private final ShortcutRestorer mShortcutRestorer;
    private final ItemSaver mItemSaver;

    public PageRestorer(WidgetRestorer widgetRestorer, WidgetFactory widgetFactory,
                        ShortcutRestorer shortcutRestorer, ItemSaver itemSaver) {
        mWidgetRestorer = widgetRestorer;
        mWidgetFactory = widgetFactory;
        mShortcutRestorer = shortcutRestorer;
        mItemSaver = itemSaver;
    }

    public RestorablePage saveState(int pageIndex, Page page) {
        GLog.d(TAG, "saveState()");
        List<RestorableItem> restorableWidgets = saveSystemWidgets(page);
        List<RestorableItem> restorableShortcuts = saveShortcuts(page);
        List<Shortcut> androidShortcut = filterAndroidShortcuts(page);
        return new RestorablePage(pageIndex, page, restorableWidgets, restorableShortcuts,
                androidShortcut);
    }

    private List<RestorableItem> saveSystemWidgets(Page page) {
        GLog.d(TAG, "saveSystemWidgets()");
        return page.getWidgets().stream()
                .filter(widget -> widget instanceof SystemWidget)
                .map(widget -> {
                    SystemWidget systemWidget = (SystemWidget) widget;
                    try {
                        return mItemSaver.saveState(systemWidget.getSystemId());
                    } catch (SaveStateException e) {
                        GLog.d(TAG, "Failed to save widget state: " + e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // since there can be only one shortcut widget on a page, this structure simplifies saving the
    // states of shortcuts; it allows not to create additional class structures.
    private List<RestorableItem> saveShortcuts(Page page) {
        List<RestorableItem> restorableShortcuts = new ArrayList<>();
        page.getWidgets().stream()
                .filter(widget -> widget instanceof ShortcutWidget)
                .map(widget -> ((ShortcutWidget) widget))
                .findFirst()
                .ifPresent(shortcutWidget -> {
                    List<Shortcut> shortcuts = shortcutWidget.getShortcuts();
                    List<RestorableItem> restorableItems = shortcuts.stream()
                            .filter(shortcut -> shortcut.getShortcutType() ==
                                    ShortcutType.CUSTOM_SHORTCUT.mType)
                            .map(shortcut -> {
                                GLog.d(TAG, "before save id = " + shortcut.getId()
                                        + " type = " + shortcut.getShortcutType());
                                try {
                                    return mItemSaver.saveState(shortcut.getId());
                                } catch (SaveStateException e) {
                                    GLog.d(TAG, "Failed to save shortcut state: " + e.getMessage());
                                    return null;
                                }
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    restorableShortcuts.addAll(restorableItems);
                });
        return restorableShortcuts;
    }

    public Page restore(RestorablePage restorablePage) {
        GLog.d(TAG, "restore()");
        Page page = restorablePage.getPage();
        restoreWidgets(restorablePage);
        restoreShortcuts(restorablePage);
        return page;
    }

    private void restoreWidgets(RestorablePage restorablePage) {
        Page page = restorablePage.getPage();
        List<RestorableItem> restorableWidgets = restorablePage.getRestorableWidgets();
        List<Widget> originalWidgets = page.getWidgets();
        List<Widget> restoredWidgets = new ArrayList<>();
        restorableWidgets.forEach(restorableItem -> {
            int newId = mWidgetRestorer.restore(restorableItem);
            originalWidgets.stream()
                    .filter(widget -> widget instanceof SystemWidget)
                    .map(widget -> ((SystemWidget) widget))
                    .filter(systemWidget -> restorableItem.getId() == systemWidget.getSystemId())
                    .findFirst()
                    .ifPresent(systemWidget -> {
                        Widget restoredWidget =
                                mWidgetFactory.createSystemWidget(systemWidget.getId(),
                                        systemWidget.getWidgetIndex(),
                                        systemWidget.getWidgetSize(),
                                        systemWidget.getType(),
                                        newId,
                                        systemWidget.getSupportedSizes());
                        restoredWidgets.add(restoredWidget);
                    });
        });
        restoredWidgets.forEach(page::insertWidget);
    }

    private void restoreShortcuts(RestorablePage restorablePage) {
        Page page = restorablePage.getPage();
        page.getWidgets().stream().filter(widget -> widget instanceof ShortcutWidget)
                .map(widget -> ((ShortcutWidget) widget))
                .findFirst()
                .ifPresent(shortcutWidget -> {
                    List<RestorableItem> restorableShortcuts =
                            restorablePage.getRestorableShortcuts();
                    List<Shortcut> originalShortcuts = shortcutWidget.getShortcuts();
                    List<Shortcut> restoredShortcuts =
                            mShortcutRestorer.restoreShortcuts(restorableShortcuts,
                                    originalShortcuts);
                    restoredShortcuts.addAll(restorablePage.getAndroidShortcuts());
                    shortcutWidget.setShortcuts(restoredShortcuts);
                });
    }

    private List<Shortcut> filterAndroidShortcuts(Page page) {
        List<Shortcut> restorableShortcuts = new ArrayList<>();
        page.getWidgets().stream()
                .filter(widget -> widget instanceof ShortcutWidget)
                .map(widget -> ((ShortcutWidget) widget))
                .findFirst()
                .ifPresent(shortcutWidget -> {
                    List<Shortcut> shortcuts = shortcutWidget.getShortcuts();
                    List<Shortcut> restorableItems = shortcuts.stream()
                            .filter(shortcut -> shortcut.getShortcutType() ==
                                    ShortcutType.ANDROID_SHORTCUT.mType)
                            .collect(Collectors.toList());
                    restorableShortcuts.addAll(restorableItems);
                });
        return restorableShortcuts;
    }
}
