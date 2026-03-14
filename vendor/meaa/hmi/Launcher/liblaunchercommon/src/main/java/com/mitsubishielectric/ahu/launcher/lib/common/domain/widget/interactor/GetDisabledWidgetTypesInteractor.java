/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor;


import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.WidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Created by Pavlo Martovskyi (pavlo.martovskyi@globallogic.com)
 */
public class GetDisabledWidgetTypesInteractor {
    private static final String TAG = GetDisabledWidgetTypesInteractor.class.getSimpleName();
    public static final String NAVI_TYPE = DefinedWidgetType.NAVI.toString();

    private final WidgetTypeRepository mWidgetTypeRepository;
    private final GetAppPagesInteractor mGetAppPagesInteractor;

    public GetDisabledWidgetTypesInteractor(WidgetTypeRepository widgetTypeRepository,
                                            GetAppPagesInteractor getAppPagesInteractor) {
        mWidgetTypeRepository = widgetTypeRepository;
        mGetAppPagesInteractor = getAppPagesInteractor;
    }

    public CompletableFuture<List<WidgetType>> getDisabledWidgetTypes(String currentPageId) {
        return mGetAppPagesInteractor.getPages()
                .thenApply((pages) -> mapPagesToWidgetTypeSet(pages, currentPageId));
    }

    private List<WidgetType> mapPagesToWidgetTypeSet(List<Page> pages, String currentPageId) {

        final boolean isNaviAdded = isNaviWasAdded(pages);
        final Page currentPage = pages.stream()
                                      .filter(page -> page.getId().equals(currentPageId))
                                      .findFirst()
                                      .orElse(null);
        final boolean isNaviOnSamePage = isNaviOnPage(currentPage);
        GLog.v(TAG, "map() isNaviAdded = " + isNaviAdded + "; isNaveOnSamePage = " +
                isNaviOnSamePage);

        if (isNaviAdded && !isNaviOnSamePage) {
            return mWidgetTypeRepository
                    .getWidgetTypes()
                    .stream()
                    .filter(widgetType -> NAVI_TYPE.equals(widgetType.getName()))
                    .collect(Collectors.toList());
        } else {
            return Collections.emptyList();
        }
    }

    private boolean isNaviWasAdded(List<Page> pages) {
        return pages.stream()
                .flatMap(page -> page.getWidgets().stream())
                .anyMatch(widget -> NAVI_TYPE.equals(widget.getType()));
    }

    private boolean isNaviOnPage(@Nullable Page currentPage) {
            return currentPage != null &&
                    currentPage.getWidgets().stream()
                               .anyMatch(widget -> NAVI_TYPE.equals(widget.getType()));
    }
}