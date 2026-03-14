/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut;

import android.appwidget.AppWidgetManager;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ItemRestorerCommon.EXTRA_SHORTCUT_RECOVERY_MODE;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutModeManager {

    /**
     * This flag indicates if a shortcut is in edit mode. See the implementation of this
     * {@link #process(List, boolean, boolean)} method for more details. After an update, a
     * provider should update the shortcut view accordingly, if necessary.
     */
    public static final String EXTRA_SHORTCUT_EDIT_MODE = "edit_mode";

    /**
     * This flag is used to indicate if a car is in motion. This parameter is applicable
     * only if the edit mode is enabled, otherwise providers should not process it. See the
     * implementation of this {@link #process(List, boolean, boolean)} method for more details.
     * After an update, a provider should update the appearance of a shortcut accordingly, if
     * necessary.
     */
    public static final String EXTRA_SHORTCUT_CAR_IN_MOTION = "car_in_motion";

    /**
     * This flag indicates whether a provider should process an update request or not. The launcher
     * should always use true as a value.
     * See the implementation of this {@link #process(List, boolean, boolean)} method for more
     * details. False should be used by a provider to prevent an update request from being
     * processed.
     */
    public static final String EXTRA_SHORTCUT_EXTERNAL_UPDATE = "external_update";

    /*
     * Launcher sets this flag to false before updating a shortcut. When the associated provider
     * updates the shortcut, it must set this flag to true. This means that the shortcut has
     * been updated and the launcher can handle it.
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /**
     * This value is used to update Shortcut providers internal logic based on the WidgetSize where
     * the shortcuts should be placed.
     */
    public static final String EXTRA_WIDGET_SIZE = "widget_size";

    /**
     * This value is used to handle changing the UI mode in runtime - when it was changed right
     * before the provider's activity was created with a new UI mode.
     */
    public static final String EXTRA_THEME_MODE = "ui_mode";

    private static final String TAG = ShortcutModeManager.class.getSimpleName();
    private final AppWidgetManager mAppWidgetManager;
    private boolean mEditMode;

    public ShortcutModeManager(AppWidgetManager appWidgetManager) {
        mAppWidgetManager = appWidgetManager;
    }

    public void enableEditMode(List<Shortcut> shortcuts, boolean isCarInMotion) {
        GLog.d(TAG, String.format(Locale.US,
                "enableEditMode(); shortcuts = %s, isCarInMotion [%b]",
                shortcuts, isCarInMotion));
        process(shortcuts, true, isCarInMotion);
        mEditMode = true;
    }

    public void disableEditMode(List<Shortcut> shortcuts, boolean isCarInMotion) {
        GLog.d(TAG, String.format(Locale.US,
                "disableEditMode(); shortcuts = %s, isCarInMotion [%b]",
                shortcuts, isCarInMotion));
        process(shortcuts, false, isCarInMotion);
        mEditMode = false;
    }

    public void disableEditModeById(List<Integer> ids) {
        GLog.d(TAG, "disableEditModeById(); ids = " + ids);
        ids.forEach(id -> {
            if (mAppWidgetManager.getAppWidgetOptions(id).getBoolean(EXTRA_SHORTCUT_EDIT_MODE)) {
                Bundle bundle = new Bundle();
                bundle.putBoolean(EXTRA_SHORTCUT_EDIT_MODE, false);
                bundle.putBoolean(EXTRA_SHORTCUT_CAR_IN_MOTION, false);
                finishUpdate(id, bundle);
            }
        });
    }

    public void updateCarInMotion(Shortcut shortcut, boolean isCarInMotion) {
        GLog.d(TAG, String.format(Locale.US,
                "updateCarInMotion(); shortcut = %s, isCarInMotion [%b]",
                shortcut.toString(), isCarInMotion));
        updateCarInMotion(Collections.singletonList(shortcut), isCarInMotion);
    }

    public void updateCarInMotion(List<Shortcut> shortcuts, boolean isCarInMotion) {
        GLog.d(TAG, String.format(Locale.US,
                "updateCarInMotion(); shortcuts = %s, isCarInMotion [%b]",
                shortcuts.toString(), isCarInMotion));
        enableEditMode(shortcuts, isCarInMotion);
    }

    public void updateWidgetSize(List<Shortcut> shortcuts, WidgetSize widgetSize) {
        GLog.d(TAG, String.format(Locale.US,
                "updateWidgetSize(); shortcuts = %s, widgetSize = %s",
                shortcuts.toString(), widgetSize));

        shortcuts.forEach(shortcut -> {
            GLog.d(TAG, "updateWidgetSize(); shortcut = " + shortcut);
            int id = shortcut.getId();
            Bundle bundle = new Bundle();
            bundle.putString(EXTRA_WIDGET_SIZE, widgetSize.toString());
            finishUpdate(id, bundle);
        });
    }

    public void updateShortcutsBundle(List<Shortcut> shortcuts, boolean isCarInMotion) {
        GLog.d(TAG, "updateShortcutsBundle()");
        shortcuts.forEach(shortcut -> {
            GLog.d(TAG, "updateShortcutsBundle(); shortcut = " + shortcut);
            Bundle bundle = shortcut.getBundle();
            bundle.putBoolean(EXTRA_SHORTCUT_CAR_IN_MOTION, isCarInMotion);
            bundle.putBoolean(EXTRA_SHORTCUT_EDIT_MODE, false);
            bundle.putBoolean(EXTRA_SHORTCUT_RECOVERY_MODE, true);
            shortcut.setNeedToUpdateBundle(true);
            finishUpdate(shortcut.getId(), bundle);
        });
    }

    /**
     * When the current theme or the current user is changed,
     * {@link AppWidgetManager#updateAppWidgetOptions(int, Bundle)}
     * is called for all added shortcuts to update shortcut views.
     *
     * @param ids shortcut ids to update.
     */
    public void requestUpdate(List<Integer> ids) {
        GLog.d(TAG, "requestUpdate(); ids = " + ids);
        ids.forEach(id -> finishUpdate(id, new Bundle()));
    }

    public boolean isEditMode() {
        return mEditMode;
    }

    private void process(List<Shortcut> shortcuts, boolean isInEditMode, boolean isCarInMotion) {
        shortcuts.forEach(shortcut -> {
            GLog.d(TAG, "process(); shortcut = " + shortcut);
            int id = shortcut.getId();
            Bundle bundle = new Bundle();
            bundle.putBoolean(EXTRA_SHORTCUT_EDIT_MODE, isInEditMode);
            bundle.putBoolean(EXTRA_SHORTCUT_CAR_IN_MOTION, isCarInMotion);
            finishUpdate(id, bundle);
        });
    }

    private void finishUpdate(int id, Bundle bundle) {
        bundle.putBoolean(EXTRA_SHORTCUT_EXTERNAL_UPDATE, true);
        bundle.putBoolean(EXTRA_SHORTCUT_IS_UPDATED, false);
        GLog.d(TAG, String.format(Locale.US, "finishUpdate(); id = %d, bundle = %s",
                id, bundle));
        mAppWidgetManager.updateAppWidgetOptions(id, bundle);
    }
}
