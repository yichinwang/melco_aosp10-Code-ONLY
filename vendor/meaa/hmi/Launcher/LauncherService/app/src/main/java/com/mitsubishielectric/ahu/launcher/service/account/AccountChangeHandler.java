/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.account;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IOnAccountInitializedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.DeleteAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.GetAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.service.page.PagesUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.shortcut.ShortcutViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.widget.SystemWidgetViewsUpdateHandler;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountChangeHandler {
    private static final String TAG = AccountChangeHandler.class.getSimpleName();
    private final AccountManager mAccountManager;
    private final PagesProcessor mPagesProcessor;
    private final ShortcutViewsUpdateHandler mShortcutViewsUpdateHandler;
    private final AccountChangeNotifier mAccountChangeNotifier;
    private final KeepCurrentDataResolver mKeepCurrentDataResolver;
    private final MainThreadExecutor mMainThreadExecutor;
    private final SystemWidgetViewsUpdateHandler mSystemWidgetViewsUpdateHandler;
    private final PagesUpdateHandler mPagesUpdateHandler;
    private final GetAccountDataInteractor mGetAccountDataInteractor;
    private final DeleteAccountDataInteractor mDeleteAccountDataInteractor;
    private DisposableContainer mDisposableContainer;
    private boolean mIsDataChecked;
    private RemoteCallbackList<IOnAccountInitializedListener> mAccountInitializedListeners;

    public AccountChangeHandler(AccountManager accountManager,
                                PagesProcessor pagesProcessor,
                                ShortcutViewsUpdateHandler shortcutViewsUpdateHandler,
                                AccountChangeNotifier accountChangeNotifier,
                                KeepCurrentDataResolver keepCurrentDataResolver,
                                MainThreadExecutor mainThreadExecutor,
                                SystemWidgetViewsUpdateHandler systemWidgetViewsUpdateHandler,
                                PagesUpdateHandler pagesUpdateHandler,
                                GetAccountDataInteractor getAccountDataInteractor,
                                DeleteAccountDataInteractor deleteAccountDataInteractor) {
        GLog.d(TAG, "AccountChangeHandler()");
        mAccountManager = accountManager;
        mPagesProcessor = pagesProcessor;
        mShortcutViewsUpdateHandler = shortcutViewsUpdateHandler;
        mAccountChangeNotifier = accountChangeNotifier;
        mKeepCurrentDataResolver = keepCurrentDataResolver;
        mMainThreadExecutor = mainThreadExecutor;
        mSystemWidgetViewsUpdateHandler = systemWidgetViewsUpdateHandler;
        mPagesUpdateHandler = pagesUpdateHandler;
        mGetAccountDataInteractor = getAccountDataInteractor;
        mDeleteAccountDataInteractor = deleteAccountDataInteractor;
    }

    public void init() {
        GLog.d(TAG, "init()");
        mDisposableContainer = new DisposableContainer();
        mAccountInitializedListeners = new RemoteCallbackList<>();
        GLog.d(TAG, "created RemoteCallbackList=" + mAccountInitializedListeners);
        setAccountChangeListener();
    }

    private void setAccountChangeListener() {
        GLog.d(TAG, "setAccountChangeListener()");
        AccountChangeNotifier.AccountChangeListener accountChangeListener =
                new AccountChangeNotifier.AccountChangeListener() {

                    @Override
                    public void onAccountSwitching(int id) {
                        GLog.d(TAG, "onAccountSwitching(); id = " + id);
                        notifyAccountChanged();
                        resetState();
                    }

                    @Override
                    public void onAccountLoaded(int id) {
                        GLog.d(TAG, "onAccountLoaded(); id = " + id);
                        notifyDataChecked(false);
                        handleAccountData(id);
                    }

                    @Override
                    public void onAccountChanging(int id) {
                        GLog.d(TAG, "onAccountChanging(); id = " + id);
                        notifyAccountChanged();
                        reInitContainer();
                        mKeepCurrentDataResolver.onAccountChanged(id);
                    }

                    @Override
                    public void onAccountChangedViaDeletion() {
                        GLog.d(TAG, "onAccountChangedViaDeletion();");
                        mKeepCurrentDataResolver.onAccountChangedViaDeletion();
                        onDeleteAccountData();
                    }

                    @Override
                    public void onClearAllData() {
                        GLog.d(TAG, "onClearAllData();");
                        reInitContainer();
                        clearAllData();
                    }

                    @Override
                    public void onDisablingValetMode() {
                        GLog.d(TAG, "onDisablingValetMode()");
                        onDeleteAccountData();
                        notifyAccountChanged();
                        resetState();
                    }

                    @Override
                    public void onDisconnected() {
                        GLog.d(TAG, "onDisconnected()");
                        resetState();
                    }
                };

        mAccountChangeNotifier.setListenerAndBindToService(accountChangeListener);
    }

    private void handleAccountData(int id) {
        GLog.d(TAG, "handleAccountData(); account id = " + id);
        mAccountManager.updateAccountId(id);
        CompletableFuture<Void> future = mGetAccountDataInteractor.getPagesForAccount(id)
                .thenComposeAsync(mKeepCurrentDataResolver::onAccountDataLoaded,
                        mMainThreadExecutor)
                .thenCompose(mPagesProcessor::process)
                .thenAcceptAsync(pages -> {
                    GLog.d(TAG, "handleAccountData: data has been checked");
                    GLog.i(TAG, "data has been checked; pages = " + pages.toString());
                    mPagesUpdateHandler.onPagesUpdated(pages);
                    mPagesUpdateHandler.startListeningPageRepositoryUpdates();

                    GLog.d(TAG, "handleAccountData: notify user changed");
                    mShortcutViewsUpdateHandler.onUserChanged(pages);
                    mSystemWidgetViewsUpdateHandler.onUserChanged(pages);

                    GLog.d(TAG, "handleAccountData: call notifyDataChecked");
                    notifyDataChecked(true);
                }, mMainThreadExecutor);
        boolean isStarted = mDisposableContainer.add(future);
        if (!isStarted) {
            GLog.d(TAG, "handleAccountData(): disposed");
        }
    }

    private void onDeleteAccountData() {
        GLog.d(TAG, "onDeleteAccountData(); account id = " + mAccountManager
                .getCurrentAccountId());
        mDeleteAccountDataInteractor.removePagesForAccount(mAccountManager.getCurrentAccountId())
                .thenAcceptAsync(aVoid -> GLog.d(TAG, "Account data removed"),
                        mMainThreadExecutor);
    }

    private void clearAllData() {
        GLog.d(TAG, "clearAllData()");
        mDeleteAccountDataInteractor.clearAccountsData()
                .thenAcceptAsync(aVoid -> GLog.d(TAG, "Accounts data has been cleared"),
                        mMainThreadExecutor);
    }

    private void resetState() {
        GLog.d(TAG, "resetState()");
        notifyDataChecked(false);
        reInitContainer();
        mPagesUpdateHandler.stopListeningPageRepositoryUpdates();
    }

    private void reInitContainer() {
        mDisposableContainer.dispose();
        mDisposableContainer = new DisposableContainer();
    }

    private void notifyDataChecked(boolean isDataChecked) {
        GLog.d(TAG, "notifyDataChecked(); mIsDataChecked = " + isDataChecked);
        mIsDataChecked = isDataChecked;
        int count = mAccountInitializedListeners.beginBroadcast();
        for (int i = 0; i < count; i++) {
            try {
                mAccountInitializedListeners.getBroadcastItem(i).onAccountInitialized(mIsDataChecked);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while notifying a listener that the account" +
                        "data checking status changed");
            }
        }
        mAccountInitializedListeners.finishBroadcast();
    }

    private void notifyAccountChanged() {
        GLog.d(TAG, "notifyAccountChanged()");
        int count = mAccountInitializedListeners.beginBroadcast();
        for (int i = 0; i < count; i++) {
            try {
                mAccountInitializedListeners.getBroadcastItem(i).onAccountChanged();
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while notifying a listener " +
                        "that the account changed");
            }
        }
        mAccountInitializedListeners.finishBroadcast();
    }

    public void registerOnAccountInitializedListener(IOnAccountInitializedListener l) {
        GLog.d(TAG, "registerOnAccountInitializedListener(); listener = " + l);
        mAccountInitializedListeners.register(l);
        GLog.d(TAG, "registerOnAccountInitializedListener RemoteCallbackList=" + mAccountInitializedListeners.toString()
                + " list size=" + mAccountInitializedListeners.getRegisteredCallbackCount());
        try {
            l.onAccountInitialized(mIsDataChecked);
        } catch (RemoteException e) {
            GLog.d(TAG, "Error occurred while notifying a listener the current status" +
                    "of the account data checking");
        }
    }

    public void unregisterOnAccountInitializedListener(IOnAccountInitializedListener l) {
        GLog.d(TAG, "unregisterOnAccountInitializedListener(); listener = " + l);
        mAccountInitializedListeners.unregister(l);
        GLog.d(TAG, "unregisterOnAccountInitializedListener RemoteCallbackList=" + mAccountInitializedListeners.toString()
                + " list size=" + mAccountInitializedListeners.getRegisteredCallbackCount());
    }
}