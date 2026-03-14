/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.ILauncherServiceInterface;
import com.mitsubishielectric.ahu.launcher.lib.common.IOnAccountInitializedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IPagesUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IShortcutUpdatesListener;
import com.mitsubishielectric.ahu.launcher.lib.common.ITBMAppsStatusUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IWidgetUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.ModifyShortcutInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.service.account.AccountChangeHandler;
import com.mitsubishielectric.ahu.launcher.service.lastmode.LastMode;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.AppWidgetViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.MeaaWidgetHost;
import com.mitsubishielectric.ahu.launcher.service.page.PagesUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.shortcut.ShortcutViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.tbm.TBMAppsStatusUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.widget.SystemWidgetViewsUpdateHandler;
import com.mitsubishielectric.ahu.hmi.support.homeapp.ILauncherServiceSupportInterface;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy.INTENT_EXTRA_LAUNCHER_SERVICE_CALL;


/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherServiceInterface {
    private static final String TAG = LauncherServiceInterface.class.getSimpleName();
    private final MeaaWidgetHost mMeaaWidgetHost;
    private final ShortcutViewsUpdateHandler mShortcutViewsUpdateHandler;
    private final TBMAppsStatusUpdateHandler mTBMAppsStatusUpdateHandler;
    private final AppWidgetManager mAppWidgetManager;
    private final AccountChangeHandler mAccountChangeHandler;
    private final MainThreadExecutor mMainThreadExecutor;
    private final SystemWidgetViewsUpdateHandler mSystemWidgetViewsUpdateHandler;
    private final PagesUpdateHandler mPagesUpdateHandler;
    private final LastMode mLastMode;
    private final ModifyShortcutInteractor mModifyShortcutInteractor;
    private Interface mInterface;
    private SupportInterface mSupportInterface;

    public LauncherServiceInterface(MeaaWidgetHost meaaWidgetHost,
                                    ShortcutViewsUpdateHandler shortcutViewsUpdateHandler,
                                    TBMAppsStatusUpdateHandler tbmAppsStatusUpdateHandler,
                                    AppWidgetManager appWidgetManager,
                                    AccountChangeHandler accountChangeHandler,
                                    MainThreadExecutor mainThreadExecutor,
                                    SystemWidgetViewsUpdateHandler systemWidgetViewManager,
                                    PagesUpdateHandler pagesUpdateHandler,
                                    LastMode lastMode,
                                    ModifyShortcutInteractor modifyShortcutInteractor) {
        GLog.d(TAG, "LauncherServiceInterface()");
        mMeaaWidgetHost = meaaWidgetHost;
        mShortcutViewsUpdateHandler = shortcutViewsUpdateHandler;
        mTBMAppsStatusUpdateHandler = tbmAppsStatusUpdateHandler;
        mAppWidgetManager = appWidgetManager;
        mAccountChangeHandler = accountChangeHandler;
        mMainThreadExecutor = mainThreadExecutor;
        mSystemWidgetViewsUpdateHandler = systemWidgetViewManager;
        mPagesUpdateHandler = pagesUpdateHandler;
        mLastMode = lastMode;
        mModifyShortcutInteractor = modifyShortcutInteractor;
    }

    public IBinder createBinder(Intent intent) {
        GLog.d(TAG, "createBinder()");
        if (INTENT_EXTRA_LAUNCHER_SERVICE_CALL.equals(intent.getAction())) {
            GLog.d(TAG, "Binding to ILauncherServiceInterface");
            if (mInterface == null) {
                mInterface = new Interface();
            }
            return mInterface;
        }
        GLog.d(TAG, "Binding to ILauncherServiceSupportInterface");
        if (mSupportInterface == null) {
            mSupportInterface = new SupportInterface();
        }
        return mSupportInterface;
    }

    private class Interface extends ILauncherServiceInterface.Stub {
        @Override
        public void removeShortcutIdFromSystem(int shortcutId) {
            GLog.d(TAG, "removeShortcutIdFromSystem(); shortcutId = " + shortcutId);
            runOnUIThread(() -> {
                mShortcutViewsUpdateHandler.removeId(shortcutId);
                mMeaaWidgetHost.deleteAppWidgetId(shortcutId);
            });
        }

        private void runOnUIThread(Runnable runnable) {
            mMainThreadExecutor.execute(runnable);
        }

        @Override
        public RemoteViews getShortcutRemoteView(int id) {
            GLog.d(TAG, "getShortcutRemoteView(); id = " + id);
            return CompletableFuture
                    .supplyAsync(() ->
                            mShortcutViewsUpdateHandler.getRemoteView(id), mMainThreadExecutor)
                    .join();
        }

        @Override
        public int recoverShortcut(ComponentName componentName, Bundle bundle,
                                   RemoteViews remoteViews) {
            GLog.d(TAG, "recoverShortcut(); componentName = " + componentName + " bundle = " +
                    bundle + " remoteViews = " + remoteViews);
            Supplier<Integer> supplier = () -> {
                int id = allocateIdAndBindItemInternal(componentName, bundle,
                        mShortcutViewsUpdateHandler);
                mAppWidgetManager.updateAppWidget(id, remoteViews);
                GLog.d(TAG, "recoverShortcut(); id = " + id);
                return id;
            };
            return run(supplier);
        }

        private int allocateIdAndBindItemInternal(ComponentName componentName, Bundle bundle,
                                                  AppWidgetViewsUpdateHandler appWidgetViewsUpdateHandler) {
            int id = mMeaaWidgetHost.allocateAppWidgetId();
            mAppWidgetManager.bindAppWidgetIdIfAllowed(id, componentName, bundle);
            appWidgetViewsUpdateHandler.addId(id);
            GLog.d(TAG, "allocateIdAndBind(); id = " + id);
            return id;
        }

        private <T> T run(Supplier<T> supplier) {
            // workaround if the method is called on UI thread. It can happen when the method is
            // called within the same process.
            if (isRunningOnUiThread()) {
                GLog.d(TAG, "run(); runningOnUiThread");
                return supplier.get();
            } else {
                return CompletableFuture
                        .supplyAsync(supplier, mMainThreadExecutor)
                        .join();
            }
        }

        private boolean isRunningOnUiThread() {
            return Looper.getMainLooper().getThread() == Thread.currentThread();
        }

        @Override
        public void registerOnShortcutUpdatesListener(IShortcutUpdatesListener listener) {
            GLog.d(TAG, "registerOnShortcutUpdatesListener(); listener = " + listener);
            runOnUIThread(() ->
                    mShortcutViewsUpdateHandler.registerOnShortcutUpdatedListener(listener));
        }

        @Override
        public void unregisterOnShortcutUpdatesListener(IShortcutUpdatesListener listener) {
            GLog.d(TAG, "unregisterOnShortcutUpdatesListener(); listener = " + listener);
            runOnUIThread(() ->
                    mShortcutViewsUpdateHandler.unregisterOnShortcutUpdatedListener(listener));
        }

        @Override
        public int allocateIdAndBindShortcut(ComponentName componentName, Bundle bundle) {
            GLog.d(TAG, "allocateIdAndBind(); componentName = " + componentName +
                    " bundle = " + bundle);
            return CompletableFuture
                    .supplyAsync(() -> allocateIdAndBindItemInternal(componentName, bundle,
                            mShortcutViewsUpdateHandler),
                            mMainThreadExecutor)
                    .join();
        }

        @Override
        public void registerOnAccountInitializedListener(IOnAccountInitializedListener l) {
            GLog.d(TAG, "registerOnAccountInitializedListener(); listener = " + l);
            runOnUIThread(() -> mAccountChangeHandler.registerOnAccountInitializedListener(l));
        }

        @Override
        public void unregisterOnAccountInitializedListener(IOnAccountInitializedListener l) {
            GLog.d(TAG, "unregisterOnAccountInitializedListener(); listener = " + l);
            runOnUIThread(() -> mAccountChangeHandler.unregisterOnAccountInitializedListener(l));
        }

        @Override
        public int allocateIdAndBindWidget(ComponentName componentName, Bundle bundle) {
            GLog.d(TAG, "allocateIdAndBindWidget(); componentName = " + componentName +
                    " bundle = " + bundle);
            Supplier<Integer> supplier = () -> allocateIdAndBindItemInternal(componentName, bundle,
                    mSystemWidgetViewsUpdateHandler);
            return run(supplier);
        }

        @Override
        public void registerOnWidgetUpdatedListener(IWidgetUpdatedListener l) {
            GLog.d(TAG, "registerOnWidgetUpdatedListener(); listener = " + l);
            runOnUIThread(() -> mSystemWidgetViewsUpdateHandler.registerOnWidgetUpdatedListener(l));
        }

        @Override
        public void unregisterOnWidgetUpdatedListener(IWidgetUpdatedListener l) {
            GLog.d(TAG, "unregisterOnWidgetUpdatedListener(); listener = " + l);
            runOnUIThread(() -> mSystemWidgetViewsUpdateHandler.unregisterOnWidgetUpdatedListener(l));
        }

        @Override
        public int registerOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener l) {
            GLog.d(TAG, "registerOnTBMAppsStatusUpdatedListener(); listener = " + l);
            Supplier<Integer> supplier = () ->
                    mTBMAppsStatusUpdateHandler.registerOnTBMAppsStatusUpdatedListener(l);
            return run(supplier);
        }

        @Override
        public void unregisterOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener l) {
            GLog.d(TAG, "unregisterOnTBMAppsStatusUpdatedListener(); listener = " + l);
            runOnUIThread(() -> mTBMAppsStatusUpdateHandler.unregisterOnTBMAppsStatusUpdatedListener(l));
        }

        @Override
        public void removeWidgetIdFromSystem(int id) {
            GLog.d(TAG, "removeWidgetIdFromSystem(); id = " + id);
            runOnUIThread(() -> {
                mSystemWidgetViewsUpdateHandler.removeId(id);
                mMeaaWidgetHost.deleteAppWidgetId(id);
            });
        }

        @Override
        public void registerOnPagesUpdatedListener(IPagesUpdatedListener l) {
            GLog.d(TAG, "registerOnPagesUpdatedListener(); listener = " + l);
            runOnUIThread(() -> mPagesUpdateHandler.registerOnPagesUpdatedListener(l));
        }

        @Override
        public void unregisterOnPagesUpdatedListener(IPagesUpdatedListener l) {
            GLog.d(TAG, "unregisterOnPagesUpdatedListener(); listener = " + l);
            runOnUIThread(() -> mPagesUpdateHandler.unregisterOnPagesUpdatedListener(l));
        }

        @Override
        public void savePages(String pages) {
            GLog.d(TAG, "savePages(); pages = " + pages);
            runOnUIThread(() -> mPagesUpdateHandler.savePages(pages));
        }

        @Override
        public void setLastModeSkippedPackage(String packageName) {
            GLog.d(TAG, "setLastModeSkippedPackage(); packageName = " + packageName);
            runOnUIThread(() -> mLastMode.setLastModeSkippedPackage(packageName));
        }

        @Override
        public void updateShortcutBundle(int id, Bundle bundle) {
            GLog.d(TAG, "updateShortcutBundle(); id = " + id);
            runOnUIThread(() -> mModifyShortcutInteractor.updateShortcutBundle(id, bundle));
        }
    }

    private class SupportInterface extends ILauncherServiceSupportInterface.Stub {
        @Override
        public void setLastModeSkippedPackage(String packageName) {
            GLog.d(TAG, "setLastModeSkippedPackage(); packageName = " + packageName);
            mMainThreadExecutor.execute(() -> mLastMode.setLastModeSkippedPackage(packageName));
        }
    }
}
