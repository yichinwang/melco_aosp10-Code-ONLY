/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AddShortcutInteractor {
    private static final String TAG = AddShortcutInteractor.class.getSimpleName();
    private final GetShortcutsInteractor mGetShortcutsInteractor;
    private final UpdateShortcutsInteractor mUpdateAppShortcutsInteractor;
    private final OperationsQueue mOperationsQueue;

    public AddShortcutInteractor(GetShortcutsInteractor getShortcutsInteractor,
                                 UpdateShortcutsInteractor updateAppShortcutsInteractor,
                                 OperationsQueue operationsQueue) {
        mGetShortcutsInteractor = getShortcutsInteractor;
        mUpdateAppShortcutsInteractor = updateAppShortcutsInteractor;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<Void> addShortcut(String widgetId, Shortcut shortcut) {
        GLog.d(TAG, "addShortcut(); widgetId = " + widgetId + "; shortcut = " + shortcut);

        return mGetShortcutsInteractor.getShortcuts(widgetId)
                .thenApply(shortcuts -> {
                    shortcuts.add(shortcut);
                    return shortcuts;
                })
                .thenComposeAsync(shortcuts ->
                                mUpdateAppShortcutsInteractor.updateShortcuts(widgetId, shortcuts),
                        mOperationsQueue.getQueueExecutor());
    }
}
