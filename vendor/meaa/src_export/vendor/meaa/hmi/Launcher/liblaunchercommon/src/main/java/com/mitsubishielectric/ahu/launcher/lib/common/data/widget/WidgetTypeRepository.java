/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.systemwidgettype.SystemWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.AppWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.SystemWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetTypeRepository {
    private static final String TAG = WidgetTypeRepository.class.getSimpleName();
    private final AppWidgetTypeRepository mAppWidgetTypeRepository;
    private final SystemWidgetTypeRepository mSystemWidgetTypeRepository;

    public WidgetTypeRepository(AppWidgetTypeRepository appWidgetTypeRepository,
                                SystemWidgetTypeRepository systemWidgetTypeRepository) {
        mAppWidgetTypeRepository = appWidgetTypeRepository;
        mSystemWidgetTypeRepository = systemWidgetTypeRepository;
    }

    public List<WidgetType> getWidgetTypes() {
        GLog.d(TAG, "getWidgetTypes()");
        List<AppWidgetType> appWidgetTypes = mAppWidgetTypeRepository.getAppWidgetTypes();
        List<SystemWidgetType> systemWidgetTypes = mSystemWidgetTypeRepository
                .getSystemWidgetTypes();
        return Stream.of(appWidgetTypes, systemWidgetTypes)
                .flatMap((Function<List<? extends WidgetType>, Stream<? extends WidgetType>>)
                        Collection::stream)
                .collect(Collectors.toList());
    }
}
