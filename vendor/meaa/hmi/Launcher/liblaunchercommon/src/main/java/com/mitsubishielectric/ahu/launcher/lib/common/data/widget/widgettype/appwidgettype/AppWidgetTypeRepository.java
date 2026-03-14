/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.AppWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.EnumSet;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeRepository {
    private static final String TAG = AppWidgetTypeRepository.class.getSimpleName();
    private VehicleWidgetTypes mVehicleWidgetTypes;
    private final AppWidgetTypeMapper mAppWidgetTypeMapper;
    private final VehicleWidgetTypesFilter mVehicleWidgetTypesFilter;

    public AppWidgetTypeRepository(AppWidgetTypeMapper appWidgetTypeMapper,
                                   VehicleWidgetTypesFilter vehicleWidgetTypesFilter) {
        mAppWidgetTypeMapper = appWidgetTypeMapper;
        mVehicleWidgetTypesFilter = vehicleWidgetTypesFilter;
    }

    public List<AppWidgetType> getAppWidgetTypes() {
        GLog.d(TAG, "getAppWidgetTypes()");
        if (mVehicleWidgetTypes == null) {
            mVehicleWidgetTypes = new VehicleWidgetTypes();
        }
        return prepareWidgetTypes(mVehicleWidgetTypes);
    }

    private List<AppWidgetType> prepareWidgetTypes(VehicleWidgetTypes widgetTypes) {
        EnumSet<DefinedWidgetType> definedWidgetTypes = widgetTypes.getDefinedWidgetTypes();
        definedWidgetTypes = mVehicleWidgetTypesFilter.filter(definedWidgetTypes);
        return mAppWidgetTypeMapper.map(definedWidgetTypes);
    }


}
