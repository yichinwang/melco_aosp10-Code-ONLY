/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public class AddPageInteractor extends BasePageInteractor{
    private static final String TAG = AddPageInteractor.class.getSimpleName();

    public AddPageInteractor(GetAppPagesInteractor getAppPagesInteractor,
                             SavePagesInteractor savePagesInteractor,
                             OperationsQueue operationsQueue,
                             PageUtil pageUtil) {
        super(getAppPagesInteractor, savePagesInteractor, operationsQueue, pageUtil);
    }

    /**
     * Adds a page to the end of the pages list
     *
     * @param page - page to add
     */
    public CompletableFuture<Integer> add(Page page) {

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> {
                    GLog.d(TAG, "add page: " + page.toString());
                    return mPageUtil.addNewPage(pages, page);
                })
                .thenApply(pages -> {
                    GLog.d(TAG, "save pages: " + pages.toString());
                    mSavePagesInteractor.save(pages);
                    return pages;
                })
                .thenComposeAsync(pages -> CompletableFuture.supplyAsync(() -> {
                    GLog.d(TAG, "Page index = " + (pages.size() - 1));
                    return pages.size() - 1;
                }), mOperationsQueue.getQueueExecutor());
    }
}
