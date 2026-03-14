/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.PageRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class GetPagesInteractor {

    private final PageRepository mPageRepository;
    private final OperationsQueue mOperationsQueue;

    public GetPagesInteractor(PageRepository pageRepository,
                              OperationsQueue operationsQueue) {
        mPageRepository = pageRepository;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<List<Page>> getPages() {
        return CompletableFuture.supplyAsync(mPageRepository::getPages,
                mOperationsQueue.getQueueExecutor());
    }

    public List<Page> getPagesSync() {
        return mPageRepository.getPages();
    }
}
