/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.AppIntentFactory;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.exception.InvalidAppIntentException;

import java.util.Locale;

import static android.graphics.PorterDuff.Mode.MULTIPLY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_LAND;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_PORT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_25_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_7_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_8_4_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_TRAILER_SURROUND;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutCommon {

    /**
     * This flag indicates whether a shortcut is in edit mode. Depending on this flag, for
     * example,the appearance of a shortcut can be updated.
     */
    public static final String EXTRA_SHORTCUT_EDIT_MODE = "edit_mode";

    /**
     * This flag indicates whether the car is moving or not. This flag is applicable only when
     * edit mode is enabled. Depending on this flag, for example, the appearance of a shortcut
     * can be updated.
     */
    public static final String EXTRA_SHORTCUT_CAR_IN_MOTION = "car_in_motion";
    /**
     * This flag indicates whether a shortcut needs to be recovered. This flag is applicable when
     * user wants to restore deleted shortcut. Depending on this flag, for example, the appearance of a shortcut
     * can be updated.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";

    /**
     * The external update flag is needed to prevent an infinite
     * {@link android.appwidget.AppWidgetProvider#onAppWidgetOptionsChanged(Context, AppWidgetManager, int, Bundle)}
     * method call if a provider calls the
     * {@link AppWidgetManager#updateAppWidgetOptions(int, Bundle)} method while a shortcut is
     * updating. This flag must be set to false during an update.
     * Example:
     * Bundle bundle = new Bundle();
     * bundle.putBoolean("external_update", false);
     * ...
     * mAppWidgetManager.updateAppWidgetOptions(shortcutId, bundle);
     * The launcher, in turn, sets the value to true.
     */
    public static final String EXTRA_SHORTCUT_EXTERNAL_UPDATE = "external_update";

    /*
     * Launcher sets this flag to false before updating a shortcut. When the associated provider
     * updates the shortcut, it must set this flag to true. This means that the shortcut has
     * been updated and the launcher can handle it.
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /*
     * The Launcher uses this flag to receive a broadcast about choosing a shortcut. When provider
     * and Launcher activities recreate during configuration change broadcast helps to obtain a
     * selected shortcut id and the launcher can save it.
     */
    public static final String EXTRA_CHOOSE_SHORTCUT = "choose_shortcut";

    /**
     * This value is used to update Shortcut providers internal logic based on the WidgetSize where
     * the shortcuts should be placed.
     */
    private static final String EXTRA_WIDGET_SIZE = "widget_size";

    /**
     * This value is used to store widgetSize where the shortcut has been put into. It is required
     * when the HU is started and the state should be restored.
     */
    private static final String PREF_KEY_WIDGET_SIZE = "shared_pref_widget_size_";

    /**
     * This value is used to handle changing the UI mode in runtime - when it was changed right
     * before the provider's activity was created with a new UI mode.
     */
    public static final String EXTRA_THEME_MODE = "ui_mode";

    private static final String WIDGET_SIZE_H100_W50 = "H100_W50";
    private static final String WIDGET_SIZE_H50_W50 = "H50_W50";

    static final String KEY_SHORTCUT_ID = "KEY_SHORTCUT_ID";
    private static final String TAG = ShortcutCommon.class.getSimpleName();
    private Context mContext;
    private AppWidgetManager mAppWidgetManager;
    private SharedPreferences mPreferences;
    private final ShortcutProjectionHelper mShortcutProjectionHelper = new ShortcutProjectionHelper();

    private ShortcutCommon() {
    }

    public static ShortcutCommon getInstance() {
        return InstanceHolder.sInstance;
    }

    void init(Context context, AppWidgetManager appWidgetManager) {
        mContext = context;
        mAppWidgetManager = appWidgetManager;
        mPreferences = context.getSharedPreferences(context.getPackageName(), Context.MODE_PRIVATE);
    }

    public final void updateShortcut(R1LApplication app, int shortcutId, boolean isInEditMode)
            throws InvalidAppIntentException {
        GLog.d(TAG, String.format(Locale.US,
                "updateShortcut(); app name [%s], shortcutId = %d, isInEditMode [%b]",
                app.getUniqueName(), shortcutId, isInEditMode));

        String widgetSize = getWidgetSize(shortcutId);
        writeWidgetSizeToPrefs(shortcutId, widgetSize);

        boolean isEnabled = app.isEnabled() && app.isAvailable()
                && !app.isDisabledByAppManager() && !app.isDisabledByCarInMotion();

        //Projection modes
        if (mShortcutProjectionHelper.isProjectionShortcut(app)) {
            if (mShortcutProjectionHelper.isProjectionAaShortcut(app)) {
                //AA case
                isEnabled = app.isShortcutEnabled();
                GLog.d(TAG, "updateShortcut(); aa = " + isEnabled);
            }
            if (mShortcutProjectionHelper.isProjectionCpShortcut(app)) {
                //CP case
                isEnabled = app.isAvailable();
                GLog.d(TAG, "updateShortcut(); cp = " + isEnabled);
            }
            if (isInEditMode && isCarInMotion(shortcutId)) {
                GLog.d(TAG, "updateShortcut(); projection = " + isCarInMotion(shortcutId));
                isEnabled = false;
            }
        } else {
            if (isEnabled && isInEditMode && isCarInMotion(shortcutId)) {
                isEnabled = false;
            }
        }
        if (app.isDisabledByTBM()
                || app.isDisabledByCarInMotion()
                || (app.isEnabled() && app.isDisabledByAppManager())
                // So that the shortcut has the ability to respond to clicks on it when the Trailer
                // Surround camera application is disabled (this is needed to send a broadcast).
                || (app.getUniqueName().equals(PACKAGE_CAMERA_TRAILER_SURROUND) && !app.isEnabled())) {
            isEnabled = false;
        }

        GLog.d(TAG, "updateShortcut(); app isEnabled: " + isEnabled);

        int layoutId;
        if (mShortcutProjectionHelper.isProjectionShortcut(app)) {
            layoutId = getShortcutLayoutResId(widgetSize, isInEditMode);
        } else {
            layoutId = isEnabled ? getShortcutLayoutResId(widgetSize, isInEditMode)
                    : getShortcutLayoutNoSoundResId(widgetSize, isInEditMode);
        }
        RemoteViews views = new RemoteViews(mContext.getPackageName(), layoutId);

        setShortcutEnabledView(views, isEnabled);
        setText(views, app);
        setIcon(views, app);
        setIntent(views, app);
        updateInManager(views, app, shortcutId);
    }

    private void setShortcutEnabledView(RemoteViews views, boolean isEnabled) {
        views.setBoolean(R.id.shortcut_icon, "setEnabled", isEnabled);
        views.setBoolean(R.id.shortcut_name, "setEnabled", isEnabled);
    }

    private void setText(RemoteViews remoteViews, R1LApplication app) {
        final String shortcutLabel;
        if (mShortcutProjectionHelper.isProjectionShortcut(app)) {
            shortcutLabel = app.getLabel();
            if (!app.isAvailable() && mShortcutProjectionHelper.isProjectionCpShortcut(app)) {
                GLog.d(TAG, "setText(); CP disabled");
                remoteViews.setBoolean(R.id.shortcut_name, "setEnabled", false);
            }
            if (!app.isShortcutEnabled() && mShortcutProjectionHelper.isProjectionAaShortcut(app)) {
                GLog.d(TAG, "setText(); AA disabled");
                remoteViews.setBoolean(R.id.shortcut_name, "setEnabled", false);
            }
        } else {
            shortcutLabel = app.getShortLabel();
        }
        remoteViews.setTextViewText(R.id.shortcut_name, shortcutLabel);
    }

    private void setIcon(RemoteViews remoteViews, R1LApplication app) {
        Icon icon = null;
        if (!TextUtils.isEmpty(app.getImageRes())) {
            icon = Icon.createWithResource(mContext, Utils.findDrawableResourceByName(
                    mContext, app.getImageRes()));
        } else if (app.isSecondPartyApp()) {
            try {
                icon = Utils.convertDrawableToIcon(mContext,
                        R1LApplication.getImageDrawable(mContext, app.getPackageName()));
            } catch (PackageManager.NameNotFoundException e) {
                GLog.d(TAG, "Cannot set image icon, NameNotFoundException");
            }
        }
        if (app.getImageData() != null) {
            icon = Icon.createWithBitmap(app.getImageData());
        }
        if (icon != null && (app.isDisabledByTBM() || app.isDisabledByAppManager() || app.isDisabledByCarInMotion())) {
            GLog.d(TAG, "setIcon: apply tint color for " + app.getUniqueName());
            if (!mShortcutProjectionHelper.isProjectionShortcut(app)) {
                icon.setTintMode(MULTIPLY);
            } else {
                Drawable drawable = Utils.findDrawableByName(mContext, app.getImageRes());
                icon = Utils.convertDrawableToIcon(mContext, Utils.getDisabledDrawable(drawable));
            }
        } else {
            if (icon != null && !app.isShortcutEnabled() && mShortcutProjectionHelper.isProjectionAaShortcut(app)) {
                GLog.d(TAG, "AA, setIcon: apply disabled icon for " + app.getUniqueName());
                Drawable drawable = Utils.findDrawableByName(mContext, app.getImageRes());
                icon = Utils.convertDrawableToIcon(mContext, Utils.getDisabledDrawable(drawable));
            }
            if (icon != null && !app.isAvailable() && mShortcutProjectionHelper.isProjectionCpShortcut(app)) {
                GLog.d(TAG, "CP, setIcon: apply disabled icon for " + app.getUniqueName());
                Drawable drawable = Utils.findDrawableByName(mContext, app.getImageRes());
                icon = Utils.convertDrawableToIcon(mContext, Utils.getDisabledDrawable(drawable));
            }
        }
        remoteViews.setImageViewIcon(R.id.shortcut_icon, icon);
    }

    private void setIntent(RemoteViews remoteViews, R1LApplication app) throws InvalidAppIntentException {
        PendingIntent pendingIntent = AppIntentFactory.createPendingIntent(mContext, app);
        remoteViews.setOnClickPendingIntent(R.id.shortcut_root, pendingIntent);
    }

    private void updateInManager(RemoteViews remoteViews, R1LApplication app, int shortcutId) {
        GLog.d(TAG, "updateInManager(); shortcutId = " + shortcutId);
        Bundle bundle = new Bundle();
        bundle.putString(KEY_SHORTCUT_ID, app.getUniqueName());
        bundle.putBoolean(EXTRA_SHORTCUT_EXTERNAL_UPDATE, false);
        bundle.putBoolean(EXTRA_SHORTCUT_IS_UPDATED, true);
        bundle.putBoolean(EXTRA_SHORTCUT_RECOVERY_MODE, false);
        GLog.d(TAG, "bundle to update in manager = " + bundle);
        mAppWidgetManager.updateAppWidgetOptions(shortcutId, bundle);
        mAppWidgetManager.updateAppWidget(shortcutId, remoteViews);
    }

    void updateShortcutsWithLoadingSate(int[] shortcutIds) {
        RemoteViews views = new RemoteViews(mContext.getPackageName(),
                R.layout.item_shortcut_loading);
        for (int id : shortcutIds) {
            mAppWidgetManager.updateAppWidget(id, views);
        }
    }

    public boolean isInEditMode(int shortcutId) {
        Bundle bundle = new Bundle(mAppWidgetManager.getAppWidgetOptions(shortcutId));
        return bundle.getBoolean(EXTRA_SHORTCUT_EDIT_MODE);
    }

    public int getInitialUIMode(int shortcutId) {
        Bundle bundle = new Bundle(mAppWidgetManager.getAppWidgetOptions(shortcutId));
        return bundle.getInt(EXTRA_THEME_MODE);
    }

    public boolean isCarInMotion(int shortcutId) {
        Bundle bundle = new Bundle(mAppWidgetManager.getAppWidgetOptions(shortcutId));
        return bundle.getBoolean(EXTRA_SHORTCUT_CAR_IN_MOTION);
    }

    /**
     * Provides the widgetSize information retrieved from AppWidgetOptions bundle.
     * The bundle may be empty if Launcher didn't update and notify ShortcutProvider.
     * Usually this happens at HU startup.
     * In this case we read widgetSize from SharedPrefs saved state.
     */
    private String getWidgetSize(int shortcutId) {
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(shortcutId);
        return bundle.getString(EXTRA_WIDGET_SIZE, readWidgetSizeFromPrefs(shortcutId));
    }

    /**
     * Reads the saved state of widgetSize for a certain ShortcutId.
     * This mechanism is required to restore WidgetSize after HU reboot.
     * If no data is stored in SharedPrefs - we use the default WidgetSize = WIDGET_SIZE_H100_W50
     */
    private String readWidgetSizeFromPrefs(int shortcutId) {
        return mPreferences.getString(PREF_KEY_WIDGET_SIZE + shortcutId, WIDGET_SIZE_H100_W50);
    }

    /**
     * Saves the widgetSize for a certain ShortcutId.
     * This mechanism is required to save WidgetSize before HU reboot
     */
    private void writeWidgetSizeToPrefs(int shortcutId, String widgetSize) {
        mPreferences.edit().putString(PREF_KEY_WIDGET_SIZE + shortcutId, widgetSize).apply();
    }

    private int getShortcutLayoutResId(String widgetSize, boolean isInEditMode) {
        String displayType = mContext.getString(R.string.display_type);
        if (isInEditMode) {
            return R.layout.item_shortcut_vertical_edit;
        }
        switch (displayType) {
            case DISPLAY_TYPE_7_INCH:
            case DISPLAY_TYPE_10_25_INCH:
            case DISPLAY_TYPE_10_1_INCH_PORT:
                return R.layout.item_shortcut_vertical;
            case DISPLAY_TYPE_10_1_INCH_LAND:
                if (widgetSize.equals(WIDGET_SIZE_H50_W50)) {
                    return R.layout.item_shortcut_vertical;
                } else {
                    return R.layout.item_shortcut_horizontal;
                }
            case DISPLAY_TYPE_8_4_INCH:
            default:
                return R.layout.item_shortcut_horizontal;
        }
    }

    private int getShortcutLayoutNoSoundResId(String widgetSize, boolean isInEditMode) {
        String displayType = mContext.getString(R.string.display_type);
        if (isInEditMode) {
            return R.layout.item_shortcut_vertical_edit_no_sound;
        }
        switch (displayType) {
            case DISPLAY_TYPE_7_INCH:
            case DISPLAY_TYPE_10_25_INCH:
            case DISPLAY_TYPE_10_1_INCH_PORT:
                return R.layout.item_shortcut_vertical_no_sound;
            case DISPLAY_TYPE_10_1_INCH_LAND:
                if (widgetSize.equals(WIDGET_SIZE_H50_W50)) {
                    return R.layout.item_shortcut_vertical_no_sound;
                } else {
                    return R.layout.item_shortcut_horizontal_no_sound;
                }
            case DISPLAY_TYPE_8_4_INCH:
            default:
                return R.layout.item_shortcut_horizontal_no_sound;
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutCommon sInstance = new ShortcutCommon();
    }
}
