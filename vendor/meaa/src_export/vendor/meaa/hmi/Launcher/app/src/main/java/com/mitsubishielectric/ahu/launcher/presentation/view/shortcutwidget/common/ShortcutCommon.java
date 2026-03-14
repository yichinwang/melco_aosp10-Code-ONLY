/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common;

import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RemoteViews;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.GetShortcutsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.UpdateShortcutsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.ShortcutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.widget.WidgetCommon;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com) 07.05.2019
 */
public class ShortcutCommon {
    public static final int REQUEST_CREATE_SHORTCUT = 5;
    public static final String EXTRA_CHOOSE_SHORTCUT = "choose_shortcut";
    private static final String TAG = ShortcutCommon.class.getSimpleName();
    private final Context mContext;
    private final UpdateShortcutsInteractor mUpdateAppShortcutsInteractor;
    private final GetShortcutsInteractor mGetShortcutsInteractor;
    private final AppWidgetManager mAppWidgetManager;
    private final LauncherServiceProxy mLauncherServiceProxy;
    private final AndroidShortcutsReader mAndroidShortcutsReader;
    private final AndroidShortcutHelper mAndroidShortcutHelper;
    private final ShortcutModeManager mShortcutModeManager;
    private final Set<Integer> mRemovedUnsyncedShortcutIds = new HashSet<>();
    private final ShortcutUpdatesListenerWrapper mShortcutUpdatesListener;

    public ShortcutCommon(Context context, UpdateShortcutsInteractor updateAppShortcutsInteractor,
                          GetShortcutsInteractor getShortcutsInteractor,
                          AppWidgetManager appWidgetManager,
                          LauncherServiceProxy launcherServiceProxy,
                          AndroidShortcutsReader androidShortcutsReader,
                          AndroidShortcutHelper androidShortcutHelper,
                          ShortcutModeManager shortcutModeManager,
                          ShortcutUpdatesListenerWrapper shortcutUpdatesListener) {
        GLog.d(TAG, "ShortcutCommon()");
        mContext = context;
        mUpdateAppShortcutsInteractor = updateAppShortcutsInteractor;
        mGetShortcutsInteractor = getShortcutsInteractor;
        mAppWidgetManager = appWidgetManager;
        mLauncherServiceProxy = launcherServiceProxy;
        mAndroidShortcutsReader = androidShortcutsReader;
        mAndroidShortcutHelper = androidShortcutHelper;
        mShortcutModeManager = shortcutModeManager;
        mShortcutUpdatesListener = shortcutUpdatesListener;
    }

    public void addOnShortcutUpdateListener() {
        GLog.d(TAG, "addOnShortcutUpdateListener()");
        mShortcutUpdatesListener.setListener(
                new ShortcutUpdatesListenerWrapper.ShortcutUpdatesListener() {
                    @Override
                    public void onShortcutRemoved(int id) {
                        GLog.d(TAG, "onShortcutRemoved(); id = " + id);
                        mRemovedUnsyncedShortcutIds.add(id);
                    }
                });
        mLauncherServiceProxy.registerOnShortcutUpdatesListener(mShortcutUpdatesListener);
    }

    public void removeOnShortcutUpdateListener() {
        GLog.d(TAG, "removeOnShortcutUpdateListener()");
        mShortcutUpdatesListener.destroy();
        mLauncherServiceProxy.unregisterOnShortcutUpdatesListener(mShortcutUpdatesListener);
    }

    /**
     * Returns the shortcut count for default widget size (50% - all screen sizes).
     *
     * @return The shortcut count
     */
    public final int getDefaultShortcutsCount() {
        return mContext.getResources().getInteger(R.integer.shortcuts_count);
    }

    /**
     * Returns the shortcut count for widget with smaller size (33% - 10.25" or 25% - 10.1").
     *
     * @return The shortcut count
     */
    public final int getSmallShortcutsCount() {
        return mContext.getResources().getInteger(R.integer.shortcuts_small_count);
    }

    public Optional<Shortcut> findShortcutForPosition(List<Shortcut> shortcuts, int position) {
        return shortcuts.stream()
                .filter(shortcut -> shortcut.getPosition() == position)
                .findFirst();
    }

    public void addShortcutView(int id, ViewGroup container) {
        GLog.d(TAG, "addShortcutView(); id = " + id);
        AppWidgetHostView view = new AppWidgetHostView(mContext);
        AppWidgetProviderInfo appWidgetInfo = mAppWidgetManager.getAppWidgetInfo(id);
        view.setAppWidget(id, appWidgetInfo);
        RemoteViews remoteViews = mLauncherServiceProxy.getShortcutRemoteView(id);
        view.updateAppWidget(remoteViews);
        view.setPadding(0, 0, 0, 0);
        container.removeAllViews();
        container.addView(view);
    }

    public void selectShortcutView(Shortcut shortcut, ViewGroup container, boolean mIsCarInMotion) {
        GLog.d(TAG, String.format(Locale.US,
                "selectShortcutView(); shortcutType(%d), androidShortcutId(%s), position(%d)",
                shortcut.getShortcutType(), shortcut.getAndroidShortcutId(), shortcut.getPosition()));
        if (shortcut.getShortcutType() == ShortcutType.CUSTOM_SHORTCUT.mType) {
            addShortcutView(shortcut.getId(), container);
        } else {
            addAndroidShortcutView(shortcut, container, mIsCarInMotion);
        }
    }

    public void addAndroidShortcutView(Shortcut shortcut, ViewGroup container,
                                       boolean mIsCarInMotion) {
        GLog.d(TAG, "addAndroidShortcutView(); id = " + shortcut.getId());
        ShortcutInfo shortcutInfo = mAndroidShortcutsReader.getShortcutById(
                shortcut.getAndroidShortcutId(),
                shortcut.getAndroidShortcutPackage());
        if (shortcutInfo == null) {
            GLog.d(TAG, String.format(Locale.US,
                    "Could not find shortcutInfo for shortcutId %s, skip item view",
                    shortcut.getAndroidShortcutId()));
            return;
        }
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View rootView = inflater.inflate(getCurrentViewId(), null);
        TextView textView = rootView.findViewById(R.id.text_view_shortcut_name);
        textView.setText(shortcutInfo.getShortLabel());
        ImageView imageView = rootView.findViewById(R.id.image_view_shortcut_icon);
        imageView.setImageDrawable(mAndroidShortcutHelper.loadShortcutIcon(shortcutInfo));
        textView.setEnabled(!mIsCarInMotion);
        imageView.setEnabled(!mIsCarInMotion);
        rootView.setEnabled(!mIsCarInMotion);
        container.addView(rootView);
        container.setOnClickListener(v -> mAndroidShortcutHelper.startShortcut(shortcut));
    }

    private int getCurrentViewId() {
        return mShortcutModeManager.isEditMode() ? R.layout.shortcut_layout_edit_mode :
                R.layout.shortcut_layout;
    }

    public void removeShortcutAndNotifyItemChanged(int id, List<Shortcut> shortcuts,
                                                   RecyclerView.Adapter<?> adapter) {
        GLog.d(TAG, "removeShortcutAndNotifyItemChanged(); id = " + id);
        shortcuts.stream()
                .filter(shortcut -> shortcut.getId() == id)
                .findFirst()
                .ifPresent(shortcut -> {
                    shortcuts.remove(shortcut);
                    adapter.notifyItemChanged(shortcut.getPosition());
                });
    }

    public void removeShortcutsAndNotifyItemChanged(Set<Integer> ids, List<Shortcut> shortcuts,
                                                   RecyclerView.Adapter<?> adapter) {
        ids.forEach(id -> removeShortcutAndNotifyItemChanged(id, shortcuts, adapter));
    }

    public void removeShortcutsByIds(Collection<Integer> ids, List<Shortcut> shortcuts) {
        GLog.d(TAG, "removeShortcutsByIds(); ids = " + ids);
        shortcuts.removeIf(x -> {
            if (ids.contains(x.getId())) {
                mRemovedUnsyncedShortcutIds.remove(x.getId());
                return true;
            }
            return false;
        });
    }

    public void removeShortcutById(int id, List<Shortcut> shortcuts) {
        GLog.d(TAG, "removeShortcutById(); id = " + id);
        shortcuts.stream()
                .filter(shortcut -> shortcut.getId() == id)
                .findFirst()
                .ifPresent(shortcut -> {
                    shortcuts.remove(shortcut);
                    mRemovedUnsyncedShortcutIds.remove(shortcut.getId());
                });
    }

    public void updateShortcutsAndSave(String widgetId, List<Shortcut> shortcuts) {
        GLog.d(TAG, String.format(Locale.US,
                "updateShortcutsAndSave(); widgetId(%s); shortcuts[%s]", widgetId, shortcuts));
        mUpdateAppShortcutsInteractor.updateShortcuts(widgetId, shortcuts);
    }

    public void notifyShortcutViewUpdated(int id, List<Shortcut> shortcuts,
                                          RecyclerView.Adapter<?> adapter) {
        GLog.d(TAG, "notifyShortcutViewUpdated(); id = " + id);
        shortcuts.stream()
                .filter(shortcut -> shortcut.getId() == id)
                .findFirst()
                .ifPresent(shortcut -> adapter.notifyItemChanged(shortcut.getPosition()));
    }

    public String getWidgetId(Bundle bundle) {
        return bundle.getString(WidgetCommon.KEY_EXTRA_WIDGET_ID);
    }

    /**
     * Returns the widget size.
     * WidgetSize passed to Bundle as String, so we need to extract valueOf.
     *
     * @return {@link WidgetSize} The size of selected widget.
     */
    public final WidgetSize getWidgetSize(Bundle bundle) {
        return WidgetSize.valueOf(bundle.getString(WidgetCommon.KEY_EXTRA_WIDGET_SIZE));
    }

    public CompletableFuture<List<Shortcut>> getShortcuts(String widgetId) {
        return mGetShortcutsInteractor.getShortcuts(widgetId);
    }

    public void ifValidShortcutId(Intent intent, Consumer<Integer> consumer) {
        int shortcutId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        if (shortcutId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            GLog.d(TAG, "ifValidShortcutId(); valid shortcutId = " + shortcutId);
            consumer.accept(shortcutId);
        } else {
            GLog.d(TAG, "ifValidShortcutId(); invalid shortcutId = " + shortcutId);
        }
    }

    public void ifValidAndroidShortcutId(Intent intent, BiConsumer<String, String> consumer) {
        String shortcutId = intent.getStringExtra(AndroidShortcutHelper.ANDROID_SHORTCUTS);
        String packageId = intent.getStringExtra(AndroidShortcutHelper.ANDROID_PACKAGE_SHORTCUTS);
        if (shortcutId != null && !shortcutId.isEmpty() && packageId != null) {
            GLog.d(TAG, "ifValidAndroidShortcutId(); valid shortcutId = " + shortcutId);
            consumer.accept(shortcutId, packageId);
        } else {
            GLog.d(TAG, "ifValidAndroidShortcutId(); invalid shortcutId = " + shortcutId);
        }
    }

    public Bundle getShortcutBundle(int id) {
        return mAppWidgetManager.getAppWidgetOptions(id).deepCopy();
    }

    public boolean isShortcutBundleEmpty(int id) {
        return mAppWidgetManager.getAppWidgetOptions(id).isEmpty();
    }

    public Set<Integer> getRemovedUnsyncedShortcutIds() {
        GLog.d(TAG, "getRemovedUnsyncedShortcutIds(); ids = " + mRemovedUnsyncedShortcutIds);
        return mRemovedUnsyncedShortcutIds;//NOSONAR
    }

    public void clearRemovedUnsyncedShortcutIds() {
        GLog.d(TAG, "clearRemovedUnsyncedShortcutIds()");
        mRemovedUnsyncedShortcutIds.clear();
    }
}