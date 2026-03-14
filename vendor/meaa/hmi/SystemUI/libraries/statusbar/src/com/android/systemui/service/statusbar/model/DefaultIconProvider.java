/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.model;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Icon;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.meaastatusbarservice.TempInfoResolver;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 */
final class DefaultIconProvider {
    private final String LOG_TAG = DefaultIconProvider.class.getSimpleName();

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final DefaultIconProvider sInstance = new DefaultIconProvider();
    }

    static DefaultIconProvider getInstance() {
        return DefaultIconProvider.LazyHolder.sInstance;
    }

    final Icon getDefaultIcon(Context c, String id, String iconPackage,
            String iconResName, boolean isFavoritesIcon) {
        Icon resultIcon = null;

        if (id.equals(c.getString(R.string.meaa_statusbar_shortcut_temp))) {
            resultIcon = GraphicUtils
                    .drawExtTempToIcon(c, TempInfoResolver.getDefaultTempText(), isFavoritesIcon,
                            false);
            return resultIcon;
        }
        if (iconPackage == null) {
            GLog.w(LOG_TAG, "mIconPackage == null");
            return resultIcon;
        }
        if (iconResName == null) {
            GLog.w(LOG_TAG, "mIconResName == null");
            return resultIcon;
        }
        Resources resources = Utils.getResourcesFromPackage(c, iconPackage);
        if (resources == null) {
            GLog.w(LOG_TAG, "iconPackage:" + iconPackage +
                    " iconResName:" + iconResName +
                    " resources:" + resources);
            return resultIcon;
        }
        int iconResId = resources.getIdentifier(iconResName, null, null);
        if (iconResId != 0) {
            resultIcon = Icon.createWithResource(iconPackage, iconResId);
        } else {
            GLog.d(LOG_TAG, "Resource wasn't found for iconResName = " + iconResName);
        }

        return resultIcon;
    }
}
