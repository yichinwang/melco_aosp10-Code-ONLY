/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutRepositoryImpl implements ShortcutRepository {
    private static final String TAG = ShortcutRepositoryImpl.class.getSimpleName();

    private final ShortcutUtil mShortcutUtil;

    public ShortcutRepositoryImpl(ShortcutUtil shortcutUtil) {
        mShortcutUtil = shortcutUtil;
    }

    @Override
    public List<Shortcut> getShortcuts(List<Page> pages, String widgetId) {
        String msg = String.format(Locale.US, "getShortcuts() from pages [%s], widget id[%s]",
                pages.toString(), widgetId);
        GLog.d(TAG, msg);
        Optional<List<Shortcut>> optionalShortcuts = mShortcutUtil.getWidget(widgetId, pages)
                .map(ShortcutWidget::getShortcuts);
        return optionalShortcuts.orElseGet(ArrayList::new);
    }

    @Override
    public List<Page> updateShortcuts(List<Page> pages, String widgetId, List<Shortcut> shortcuts) {
        String msg = String.format(Locale.US, "updateShortcuts() in widget [%s]", widgetId);
        GLog.d(TAG, msg);

        mShortcutUtil.getWidget(widgetId, pages).ifPresent(widget -> widget.setShortcuts(shortcuts));

        return pages;
    }
}
