/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public interface ShortcutsRepository {
    String[] getFavoriteShortcutNames();
    void saveFavoriteShortcutNames(String[] shortcutNames);

    List<OverloadedShortcutIcon> getOverloadedShortcutIcons();
    void saveOverloadedShortcutIcons(Collection<OverloadedShortcutIcon> overloadedShortcutIcons);

    List<StatusBarShortcut> getShortcuts();
    void saveShortcuts(LinkedHashSet<StatusBarShortcut> l);

    void saveShortcutEnabledDisabledState(String shortcutId, boolean state);

    byte getCarline();
    void saveCarline(byte VCByteValue);

    void loadEnabledDisabledShortcuts(Collection<StatusBarShortcut> shortcuts);
    void loadClickableNonClickable(Collection<StatusBarShortcut> shortcuts);
}