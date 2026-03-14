/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class SavePagesInteractor {
    private final HomePagesHolder mHomePagesHolder;
    private final OperationsQueue mOperationsQueue;

    public SavePagesInteractor(HomePagesHolder homePagesHolder,
                               OperationsQueue operationsQueue) {
        mHomePagesHolder = homePagesHolder;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<Void> save(List<Page> pages) {
        return CompletableFuture.runAsync(() -> mHomePagesHolder.savePages(pages),
                mOperationsQueue.getQueueExecutor());
    }
}
