/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.List;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public interface ShortcutRepository {

    /**
     * Gets the list of shortcuts from repository for requested widget
     *
     * @param pages requested List of pages
     * @param widgetId requested widget id
     * @return list of shortcuts
     */
    List<Shortcut> getShortcuts(List<Page> pages, String widgetId);

    /**
     * Saves the provided List of shortcuts for requested widget.
     *
     * @param pages requested List of pages
     * @param widgetId requested widget id
     * @param shortcuts shortcuts to save
     * @return updated List of pages
     */
    List<Page> updateShortcuts(List<Page> pages, String widgetId, List<Shortcut> shortcuts);
}
