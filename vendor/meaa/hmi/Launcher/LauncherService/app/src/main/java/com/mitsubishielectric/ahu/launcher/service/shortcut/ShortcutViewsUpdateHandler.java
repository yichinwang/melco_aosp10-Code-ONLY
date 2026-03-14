/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.shortcut;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.Bundle;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IShortcutUpdatesListener;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.ModifyShortcutInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutsCommon;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.AppWidgetViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.MeaaWidgetHost;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ShortcutViewsUpdateHandler extends AppWidgetViewsUpdateHandler {
    private static final String EXTRA_DELETE_SHORTCUT = "delete_shortcut";
    private static final String TAG = ShortcutViewsUpdateHandler.class.getSimpleName();
    private final AppWidgetManager mAppWidgetManager;
    private final ShortcutResourceCleaner mResourceCleaner;
    private final ModifyShortcutInteractor mModifyShortcutInteractor;
    private final ShortcutModeManager mShortcutModeManager;
    private final ShortcutsCommon mShortcutsCommon;
    private RemoteCallbackList<IShortcutUpdatesListener> mShortcutUpdateListeners;

    public ShortcutViewsUpdateHandler(MeaaWidgetHost meaaWidgetHost,
                                      AppWidgetManager appWidgetManager, Context context,
                                      ShortcutResourceCleaner resourceCleaner,
                                      ModifyShortcutInteractor modifyShortcutInteractor,
                                      ShortcutModeManager shortcutModeManager,
                                      ShortcutsCommon shortcutsCommon) {
        super(meaaWidgetHost, appWidgetManager, context);
        mAppWidgetManager = appWidgetManager;
        mResourceCleaner = resourceCleaner;
        mModifyShortcutInteractor = modifyShortcutInteractor;
        mShortcutModeManager = shortcutModeManager;
        mShortcutsCommon = shortcutsCommon;
    }

    @Override
    public void init() {
        GLog.d(TAG, "init()");
        super.init();
        mShortcutUpdateListeners = new RemoteCallbackList<>();
        GLog.d(TAG, "created RemoteCallbackList=" + mShortcutUpdateListeners);
    }

    @Override
    public void onUserChanged(List<Page> pages) {
        GLog.d(TAG, "onUserChanged()");
        super.onUserChanged(pages);
        mShortcutModeManager.requestUpdate(new ArrayList<>(mIdToHostView.keySet()));
    }

    @Override
    public List<Integer> getIds(List<Page> pages) {
        return pages.stream()
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .filter(widget -> widget instanceof ShortcutWidget)
                .flatMap((Function<Widget, Stream<Shortcut>>) widget ->
                        ((ShortcutWidget) widget).getShortcuts().stream())
                .flatMap((Function<Shortcut, Stream<Integer>>) shortcut ->
                        Stream.of(shortcut.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public void onUpdated(int shortcutId) {
        if (!mIdToHostView.containsKey(shortcutId)) {
            GLog.d(TAG, "onUpdated(" + shortcutId + "); ID not found! Skip update! mIdToHostView: "
                    + mIdToHostView.keySet());
            return;
        }
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(shortcutId);
        boolean needToDelete = bundle.getBoolean(EXTRA_DELETE_SHORTCUT);
        GLog.d(TAG, String.format(Locale.US,
                "onUpdated(); id (%d), needToDelete (%b)", shortcutId, needToDelete));
        if (needToDelete) {
            removeId(shortcutId);
            mResourceCleaner.clean(shortcutId);
            mModifyShortcutInteractor.removeShortcut(shortcutId)
                    .thenRun(() -> GLog.d(TAG, "shortcut removed; id = " + shortcutId));

            notifyListeners(listener -> {
                try {
                    listener.onShortcutRemoved(shortcutId);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Error occurred while notifying the shortcut is removed: " +
                            e.getMessage());
                }
            });
        } else {
            if (mShortcutsCommon.isShortcutUpdated(shortcutId)) {
                GLog.d(TAG, String.format(Locale.US,
                        "onUpdated(); isShortcutUpdated(%d)", shortcutId));

                notifyListeners(listener -> {
                    try {
                        listener.onShortcutUpdated(shortcutId);
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Error occurred while notifying the shortcut is updated: " +
                                e.getMessage());
                    }
                });
            }
        }
    }

    private void notifyListeners(Consumer<IShortcutUpdatesListener> consumer) {
        int count = mShortcutUpdateListeners.beginBroadcast();
        for (int i = 0; i < count; i++) {
            IShortcutUpdatesListener listener = mShortcutUpdateListeners.getBroadcastItem(i);
            consumer.accept(listener);
        }
        mShortcutUpdateListeners.finishBroadcast();
    }

    public void onThemeChanged() {
        GLog.d(TAG, "onThemeChanged()");
        List<Integer> shortcutIds = new ArrayList<>(mIdToHostView.keySet());
        mShortcutModeManager.disableEditModeById(shortcutIds);
        mShortcutModeManager.requestUpdate(shortcutIds);
    }

    public RemoteViews getRemoteView(int id) {
        GLog.d(TAG, "getRemoteView(); id = " + id);
        if (!mIdToHostView.containsKey(id)) {
            GLog.d(TAG, "getRemoteView(); MeaaWidgetHostView for id = " + id + " not found");
            return null;
        }
        return mIdToHostView.get(id).getRemoteView();
    }

    public void registerOnShortcutUpdatedListener(IShortcutUpdatesListener listener) {
        GLog.d(TAG, "registerOnShortcutUpdatedListener(); listener =" + listener + " RemoteCallbackList="
                + mShortcutUpdateListeners.toString() + " list size=" + mShortcutUpdateListeners.getRegisteredCallbackCount());
        mShortcutUpdateListeners.register(listener);
        try {
            listener.onListenerRegistered();
        } catch (RemoteException e) {
            GLog.d(TAG, "Error occurred while notifying the shortcut listener is registered: " +
                    e.getMessage());
        }
    }

    public void unregisterOnShortcutUpdatedListener(IShortcutUpdatesListener listener) {
        GLog.d(TAG, "unregisterOnShortcutUpdatedListener(); listener = " + listener
                + " RemoteCallbackList=" + mShortcutUpdateListeners.toString() + " list size=" + mShortcutUpdateListeners.getRegisteredCallbackCount());
        mShortcutUpdateListeners.unregister(listener);
    }
}
