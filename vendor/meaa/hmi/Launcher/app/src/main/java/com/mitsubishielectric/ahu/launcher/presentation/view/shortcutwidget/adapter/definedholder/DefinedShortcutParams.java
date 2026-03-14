/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.definedholder;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutParams;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class DefinedShortcutParams extends BaseShortcutParams {
    private final Shortcut mShortcut;

    public DefinedShortcutParams(Shortcut shortcut) {
        mShortcut = shortcut;
    }

    public Shortcut getShortcut() {
        return mShortcut;
    }
}
