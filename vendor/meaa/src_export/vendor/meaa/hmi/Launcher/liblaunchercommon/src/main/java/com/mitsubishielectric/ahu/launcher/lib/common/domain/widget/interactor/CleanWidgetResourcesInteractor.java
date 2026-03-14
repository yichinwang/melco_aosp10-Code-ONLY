/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.WidgetResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class CleanWidgetResourcesInteractor {
    private static final String TAG = CleanWidgetResourcesInteractor.class.getSimpleName();
    private final WidgetResourceCleaner mWidgetResourceCleaner;

    public CleanWidgetResourcesInteractor(WidgetResourceCleaner widgetResourceCleaner) {
        mWidgetResourceCleaner = widgetResourceCleaner;
    }

    public void clean(Widget widget) {
        GLog.d(TAG, "clean(); widget = " + widget);
        mWidgetResourceCleaner.clean(widget);
    }
}
