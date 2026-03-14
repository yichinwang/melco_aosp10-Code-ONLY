/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.exception.PageNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.WidgetResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public class RemovePageInteractor extends BasePageInteractor {
    private static final String TAG = RemovePageInteractor.class.getSimpleName();
    private final WidgetResourceCleaner mWidgetResourceCleaner;

    public RemovePageInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                SavePagesInteractor savePagesInteractor,
                                WidgetResourceCleaner widgetResourceCleaner,
                                OperationsQueue operationsQueue,
                                PageUtil pageUtil) {
        super(getAppPagesInteractor, savePagesInteractor, operationsQueue, pageUtil);
        mWidgetResourceCleaner = widgetResourceCleaner;
    }

    /**
     * Removes list of pages at the specified positions.
     * Shifts any subsequent elements to the left (subtracts one from their indices)
     * each time a page is removed
     *
     * @param pageIndexes - indexes of the pages to remove
     */
    public CompletableFuture<Void> remove(List<Integer> pageIndexes) {
        GLog.d(TAG, "remove(); pageIndexes = " + pageIndexes.toString());

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> {
                    releaseWidgetResources(pages, pageIndexes);
                    return mPageUtil.removePages(pages, pageIndexes);
                })
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }

    /**
     * Removes a page at the specified position.
     * Shifts any subsequent elements to the left (subtracts one from their indices).
     *
     * @param pageIndex - index of the page to remove
     */
    public CompletableFuture<Void> remove(int pageIndex) {
        GLog.d(TAG, "remove(); pageIndex = " + pageIndex);

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> {
                    try {
                        GLog.d(TAG, "try to remove page");
                        releaseWidgetResources(pages, Stream.of(pageIndex).collect(Collectors.toList()));
                        return mPageUtil.removePage(pages, pageIndex);
                    } catch (PageNotFoundException e) {
                        GLog.d(TAG, "Page index not found; index = " + pageIndex);
                    }
                    return pages;
                })
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }

    /**
     * Inserts the specified page at the specified position
     * Shifts subsequents pages in the list to the right
     *
     * @param pageIndex     - position to insert page to
     * @param pageToRecover - page to add
     */
    public CompletableFuture<Void> undoRemove(int pageIndex, Page pageToRecover) {
        GLog.d(TAG, "undoRemove(); pageIndex = " + pageIndex);

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> mPageUtil.addPageToPosition(pages, pageIndex, pageToRecover))
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }

    private void releaseWidgetResources(List<Page> pages, List<Integer> indicesToDelete) {
        List<Widget> widgets = IntStream
                .range(0, pages.size())
                .filter(indicesToDelete::contains)
                .mapToObj(pages::get)
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .collect(Collectors.toList());
        mWidgetResourceCleaner.clean(widgets);
    }
}
