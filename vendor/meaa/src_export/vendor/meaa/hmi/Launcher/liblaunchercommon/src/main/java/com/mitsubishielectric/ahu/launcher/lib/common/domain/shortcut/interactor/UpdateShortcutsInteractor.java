/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SavePagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class UpdateShortcutsInteractor {
    private static final String TAG = UpdateShortcutsInteractor.class.getSimpleName();
    private final GetAppPagesInteractor mGetAppPagesInteractor;
    private final SavePagesInteractor mSavePagesInteractor;
    private final ShortcutRepository mShortcutRepository;
    private final OperationsQueue mOperationsQueue;

    public UpdateShortcutsInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                     SavePagesInteractor savePagesInteractor,
                                     ShortcutRepository shortcutRepository,
                                     OperationsQueue operationsQueue) {
        mGetAppPagesInteractor = getAppPagesInteractor;
        mSavePagesInteractor = savePagesInteractor;
        mShortcutRepository = shortcutRepository;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<Void> updateShortcuts(String widgetId, List<Shortcut> shortcuts) {
        GLog.d(TAG, "updateShortcuts(); widgetId = " + widgetId);

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages ->
                        mShortcutRepository.updateShortcuts(pages, widgetId, shortcuts))
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }
}
