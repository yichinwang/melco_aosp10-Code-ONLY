/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.account;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.InitPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.service.availablepages.AvailablePageLayoutTypesFilter;
import com.mitsubishielectric.ahu.launcher.service.defaultpages.DefaultPagesProvider;
import com.mitsubishielectric.ahu.launcher.service.defaultpages.DefaultPagesProviderFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.GetBrandPagesInteractor;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesProcessor {
    private static final String TAG = PagesProcessor.class.getSimpleName();

    private final DefaultPagesProvider mDefaultPagesProvider;
    private final AvailablePageLayoutTypesFilter mAvailablePageLayoutTypesFilter;
    private final InitPagesInteractor mInitPagesInteractor;
    private final GetBrandPagesInteractor mGetBrandPagesInteractor;

    public PagesProcessor(DefaultPagesProviderFactory defaultPagesProviderFactory,
                          InitPagesInteractor initPagesInteractor,
                          AvailablePageLayoutTypesFilter availablePageLayoutTypesFilter,
                          GetBrandPagesInteractor getBrandPagesInteractor) {

        mDefaultPagesProvider = defaultPagesProviderFactory.create();
        mAvailablePageLayoutTypesFilter = availablePageLayoutTypesFilter;
        mInitPagesInteractor = initPagesInteractor;
        mGetBrandPagesInteractor = getBrandPagesInteractor;
    }

    public CompletableFuture<List<Page>> process(List<Page> pages) {
        GLog.d(TAG, "process(); pages = " + pages.toString());

        boolean init = false;

        List<Page> newPages = pages;
        if (pages.isEmpty()) {
            GLog.d(TAG, "process(); add default pages");
            newPages = mDefaultPagesProvider.getDefaultPages();
            init = true;
        }

        List<Page> filteredPages = mAvailablePageLayoutTypesFilter.filter(newPages);
        if (!newPages.equals(filteredPages)) {
            GLog.d(TAG, "process(); filtered pages and original pages are different");
            init = true;
        }

        if (init) {
            return mGetBrandPagesInteractor.getBrandPages()
                    .thenApply(brandPages -> {
                        filteredPages.addAll(brandPages);
                        return filteredPages;
                    })
                    .thenCompose(filteredWidthBrandPages ->
                            mInitPagesInteractor.init(filteredWidthBrandPages)
                                    .thenApply(aVoid -> filteredWidthBrandPages));
        } else {
            return CompletableFuture.completedFuture(pages);
        }
    }
}
