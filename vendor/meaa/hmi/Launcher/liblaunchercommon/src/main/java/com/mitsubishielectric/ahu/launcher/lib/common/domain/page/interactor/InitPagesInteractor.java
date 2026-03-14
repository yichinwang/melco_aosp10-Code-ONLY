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
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 15.05.20
 */
public class InitPagesInteractor {

    private final PageRepository mPageRepository;
    private final OperationsQueue mOperationsQueue;

    public InitPagesInteractor(PageRepository pageRepository,
                               OperationsQueue operationsQueue) {
        mPageRepository = pageRepository;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<Void> init(List<Page> pages) {
        return CompletableFuture.runAsync(() -> mPageRepository.savePages(pages),
                mOperationsQueue.getQueueExecutor());
    }

    public CompletableFuture<Void> init(String pages) {
        return CompletableFuture.runAsync(() -> mPageRepository.savePages(pages),
                mOperationsQueue.getQueueExecutor());
    }

    public void initSync(String pages) {
        mPageRepository.savePages(pages);
    }
}
