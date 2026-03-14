/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public class ReorderPagesInteractor extends BasePageInteractor {
    private static final String TAG = RemovePageInteractor.class.getSimpleName();

    public ReorderPagesInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                  SavePagesInteractor savePagesInteractor,
                                  OperationsQueue operationsQueue,
                                  PageUtil pageUtil) {
        super(getAppPagesInteractor, savePagesInteractor, operationsQueue, pageUtil);
    }

    /**
     * Reorders pages in according to provided list of positions.
     *
     * @param newIndexes new pages indices
     */
    public CompletableFuture<Void> reorder(List<Integer> newIndexes) {
        GLog.d(TAG, "reorder(); newIndexes = " + newIndexes.toString());

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> mPageUtil.reorderPages(pages, newIndexes))
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }
}
