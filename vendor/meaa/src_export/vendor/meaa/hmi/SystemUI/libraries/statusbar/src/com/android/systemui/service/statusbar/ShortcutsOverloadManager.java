/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar;

import android.content.Context;
import android.graphics.drawable.Icon;

import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.overload.OverloadPropertyManager;

import static com.android.systemui.service.statusbar.StatusBar.Constants.OVERLOADED_FAVORITES_ICON_PROPERTY_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.OVERLOADED_ICON_PROPERTY_NAME;


import java.util.List;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class ShortcutsOverloadManager extends OverloadPropertyManager<StatusBarShortcut> {
    // for future use
    private Context mContext;

    public ShortcutsOverloadManager(Context context) {
        init(context);
    }

    private void init(Context context) {
        mContext = context;
        addProperty(SHORTCUT_ICON_OVERLOADED_PROPERTY.getName(),
                SHORTCUT_ICON_OVERLOADED_PROPERTY);
        addProperty(SHORTCUT_FAVORITES_ICON_OVERLOADED_PROPERTY.getName(),
                SHORTCUT_FAVORITES_ICON_OVERLOADED_PROPERTY);
    }

    @Override
    public StatusBarShortcut getTarget(String targetId) {
        final List<StatusBarShortcut> overloadedData = getOverloadedData();
        for (StatusBarShortcut shortcut : overloadedData) {
            if (targetId.equals(shortcut.getUniqueId())) {
                return shortcut;
            }
        }
        return null;
    }

    private static final OverloadedProperty<StatusBarShortcut, Icon>
            SHORTCUT_ICON_OVERLOADED_PROPERTY = new OverloadedProperty<StatusBarShortcut, Icon>() {
        @Override
        public boolean overload(StatusBarShortcut object, Icon property) {
            if (object != null) {
                object.setIcon(property);
                return true;
            }
            return false;
        }

        @Override
        public String getName() {
            return OVERLOADED_ICON_PROPERTY_NAME;
        }

        @Override
        public Class<Icon> getType() {
            return Icon.class;
        }
    };

    private static final OverloadedProperty<StatusBarShortcut, Icon>
            SHORTCUT_FAVORITES_ICON_OVERLOADED_PROPERTY = new OverloadedProperty<StatusBarShortcut, Icon>() {
        @Override
        public boolean overload(StatusBarShortcut object, Icon property) {
            if (object != null) {
                object.setFavoriteIcon(property);
                return true;
            }
            return false;
        }

        @Override
        public String getName() {
            return OVERLOADED_FAVORITES_ICON_PROPERTY_NAME;
        }

        @Override
        public Class<Icon> getType() {
            return Icon.class;
        }
    };
}
