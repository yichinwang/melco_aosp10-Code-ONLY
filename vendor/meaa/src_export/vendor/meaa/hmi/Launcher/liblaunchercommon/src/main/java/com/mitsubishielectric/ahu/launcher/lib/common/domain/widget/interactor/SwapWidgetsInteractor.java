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
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.SystemWidgetManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.exception.WidgetNotSupportSizeException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SwapWidgetsInteractor {
    private static final String TAG = SwapWidgetsInteractor.class.getSimpleName();

    private final GetAppPagesInteractor mGetAppPagesInteractor;
    private final SavePagesInteractor mSavePagesInteractor;
    private final OperationsQueue mOperationsQueue;
    private final SystemWidgetManager mSystemWidgetManager;
    private final PageUtil mPageUtil;

    public SwapWidgetsInteractor(GetAppPagesInteractor getAppPagesInteractor,
                                 SavePagesInteractor savePagesInteractor,
                                 OperationsQueue operationsQueue,
                                 SystemWidgetManager systemWidgetManager,
                                 PageUtil pageUtil) {
        mGetAppPagesInteractor = getAppPagesInteractor;
        mSavePagesInteractor = savePagesInteractor;
        mOperationsQueue = operationsQueue;
        mSystemWidgetManager = systemWidgetManager;
        mPageUtil = pageUtil;
    }

    public CompletableFuture<Void> swapWidgets(Page page, int from, int to)
            throws WidgetNotSupportSizeException {
        String logString = String.format(Locale.US, "swapWidgets from (%d) to (%d)", from, to);
        GLog.d(TAG, logString);

        Widget widget1 = page.getWidget(from);
        Widget widget2 = page.getWidget(to);

        boolean canBeSwapped = doesFirstWidgetSupportSizeOfSecond(widget1, widget2)
                && doesFirstWidgetSupportSizeOfSecond(widget2, widget1);

        if (canBeSwapped) {
            GLog.d(TAG, "canBeSwapped");
            return mGetAppPagesInteractor.getPages()
                    .thenApply(pages -> {
                        try {
                            GLog.d(TAG, "try to update widget indices");
                            Page pageToUpdate = mPageUtil.findPageById(pages, page.getId());
                            pageToUpdate.swapWidgets(from, to);
                            updateSystemWidgetsSize(widget1, widget2);
                        } catch (PageNotFoundException e) {
                            String msg = String.format(Locale.US,
                                    "Page (%s) not found", page.getId());
                            GLog.d(TAG, msg);
                        }
                        return pages;
                    })
                    .thenComposeAsync(mSavePagesInteractor::save,
                            mOperationsQueue.getQueueExecutor());
        } else {
            throw new WidgetNotSupportSizeException();
        }
    }

    private boolean doesFirstWidgetSupportSizeOfSecond(Widget widget1, Widget widget2) {
        boolean result = true;
        if (widget1 instanceof SystemWidget) {
            List<WidgetSize> supportedSizes = ((SystemWidget) widget1).getSupportedSizes();
            WidgetSize widgetSize = widget2.getWidgetSize();
            result = supportedSizes.contains(widgetSize);
        }
        return result;
    }

    private void updateSystemWidgetsSize(Widget widget1, Widget widget2) {
        GLog.d(TAG, "updateSystemWidgetsSize()");
        if (widget1.getWidgetSize() != widget2.getWidgetSize()) {
            updateSystemWidgetSize(widget1);
            updateSystemWidgetSize(widget2);
        }
    }

    private void updateSystemWidgetSize(Widget widget) {
        if (widget instanceof SystemWidget) {
            int systemId = ((SystemWidget) widget).getSystemId();
            WidgetSize widgetSize = widget.getWidgetSize();
            mSystemWidgetManager.updateWidgetSize(systemId, widgetSize);
        }
    }
}
