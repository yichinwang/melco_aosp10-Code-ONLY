/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.exception.PageNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SavePagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.WidgetResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class InsertWidgetInteractor {
    private static final String TAG = InsertWidgetInteractor.class.getSimpleName();

    private final GetAppPagesInteractor mGetAppPagesInteractor;
    private final SavePagesInteractor mSavePagesInteractor;
    private final PageUtil mPageUtil;
    private final OperationsQueue mOperationsQueue;
    private final WidgetResourceCleaner mWidgetResourceCleaner;

    public InsertWidgetInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                  SavePagesInteractor savePagesInteractor,
                                  PageUtil pageUtil,
                                  OperationsQueue operationsQueue,
                                  WidgetResourceCleaner widgetResourceCleaner) {
        mGetAppPagesInteractor = getAppPagesInteractor;
        mSavePagesInteractor = savePagesInteractor;
        mPageUtil = pageUtil;
        mOperationsQueue = operationsQueue;
        mWidgetResourceCleaner = widgetResourceCleaner;
    }

    public CompletableFuture<Void> insertWidget(Page page, Widget widget) {
        String msg = String.format(Locale.US, "insertWidget (%s) into page (%s)",
                widget.getType(), page.getId());
        GLog.d(TAG, msg);

        return mGetAppPagesInteractor.getPages()
                .thenApply(pages -> {
                    try {
                        GLog.d(TAG, "try to insert widget");
                        Page pageToUpdate = mPageUtil.findPageById(pages, page.getId());
                        Widget oldWidget = pageToUpdate.getWidget(widget.getWidgetIndex());
                        mWidgetResourceCleaner.clean(oldWidget);
                        pageToUpdate.insertWidget(widget);
                    } catch (PageNotFoundException e) {
                        String msg1 = String.format(Locale.US, "Page (%s) not found",
                                page.getId());
                        GLog.d(TAG, msg1);
                    }
                    return pages;
                })
                .thenComposeAsync(mSavePagesInteractor::save, mOperationsQueue.getQueueExecutor());
    }
}
