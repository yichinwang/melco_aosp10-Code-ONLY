/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.DefinedShortcutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ShortcutWidgetParams extends WidgetParams {

    private final DefinedShortcutType[] mDefinedShortcutTypes;

    public ShortcutWidgetParams(DefinedShortcutType[] definedShortcutTypes) {
        super(DefinedWidgetType.SHORTCUTS);
        mDefinedShortcutTypes = definedShortcutTypes;
    }

    public DefinedShortcutType[] getDefinedShortcutTypes() {
        return mDefinedShortcutTypes;
    }
}
