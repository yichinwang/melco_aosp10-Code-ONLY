/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class GetShortcutsInteractor {
    private static final String TAG = GetShortcutsInteractor.class.getSimpleName();
    private final GetAppPagesInteractor mGetAppPagesInteractor;
    private final ShortcutRepository mShortcutRepository;
    private final OperationsQueue mOperationsQueue;

    public GetShortcutsInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                  ShortcutRepository shortcutRepository,
                                  OperationsQueue operationsQueue) {
        mGetAppPagesInteractor = getAppPagesInteractor;
        mShortcutRepository = shortcutRepository;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<List<Shortcut>> getShortcuts(String widgetId) {
        GLog.d(TAG, "getShortcuts(); widgetId = " + widgetId);

        return mGetAppPagesInteractor.getPages()
                .thenApplyAsync(pages -> mShortcutRepository.getShortcuts(pages, widgetId),
                        mOperationsQueue.getQueueExecutor());
    }
}
