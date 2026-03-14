/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.PageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam.WidgetParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class GetBrandPagesInteractor {

    private static final String TAG = GetBrandPagesInteractor.class.getSimpleName();

    private final VehicleBrandPageParamsFactory mParamsFactory;
    private final BrandPageCommon mBrandPageCommon;
    private final OperationsQueue mOperationsQueue;

    public GetBrandPagesInteractor(VehicleBrandPageParamsFactory paramsFactory,
                                   BrandPageCommon brandPageCommon,
                                   OperationsQueue operationsQueue) {
        mParamsFactory = paramsFactory;
        mBrandPageCommon = brandPageCommon;
        mOperationsQueue = operationsQueue;
    }

    public CompletableFuture<List<Page>> getBrandPages() {
        GLog.d(TAG, "getBrandPages()");

        return CompletableFuture.supplyAsync(() -> {
                    PageParams[] pageParams = mParamsFactory.create().createPageParams();
                    return createPages(pageParams);
                },
                mOperationsQueue.getQueueExecutor());
    }

    private List<Page> createPages(PageParams[] pageParamsArray) {
        GLog.d(TAG, "getBrandPages(): " + Arrays.toString(pageParamsArray));

        ArrayList<Page> pages = new ArrayList<>();
        Arrays.stream(pageParamsArray)
                .forEach(pageParams -> {
                    PageLayoutType layoutType = pageParams.getLayoutType();
                    WidgetParams[] widgetParams = pageParams.getWidgetParams();
                    Page page = mBrandPageCommon.createPage(layoutType, widgetParams);
                    pages.add(page);
                });
        return pages;
    }
}
