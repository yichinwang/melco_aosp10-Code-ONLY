/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.EnumSet;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class VehicleWidgetTypesFilter {
    private final String TAG = getClass().getSimpleName();
    private final LauncherExtServiceManager mLauncherExtServiceManager;

    public VehicleWidgetTypesFilter(LauncherExtServiceManager launcherExtServiceManager) {
        mLauncherExtServiceManager = launcherExtServiceManager;
    }

    public EnumSet<DefinedWidgetType> filter(EnumSet<DefinedWidgetType> widgetTypes) {
        EnumSet<DefinedWidgetType> availableWidgetTypes = EnumSet.noneOf(DefinedWidgetType.class);

        IFeatureSetService featureSetService = mLauncherExtServiceManager
                .getFeatureSetService();

        for (DefinedWidgetType widgetType : widgetTypes) {
            switch (widgetType) {
                case NAVI:
                    if (VehicleConfig.isNaviAvailable(featureSetService)) {
                        GLog.i(TAG, "navi is present");
                        availableWidgetTypes.add(widgetType);
                    }
                    break;
                case COMFORT:
                    if (VehicleConfig.isComfortAvailable(featureSetService)) {
                        GLog.i(TAG, "comfort is present");
                        availableWidgetTypes.add(widgetType);
                    }
                    break;
                case SEATS:

                    boolean result;
                    result = VehicleConfig.isHeatedSteeringWheelAvailable(featureSetService);
                    GLog.i(TAG, "wheel, result=" + result);
                    if (!result) {
                        result = VehicleConfig.isHeatedSeatsAvailable(featureSetService);
                        GLog.i(TAG, "seats, result=" + result);
                    }
                    if (result) {
                        availableWidgetTypes.add(widgetType);
                    }
                    break;
                case TRIP_A:
                case TRIP_B:
                    // TODO: 1/30/21 Refresh. Missing method in VehicleConfig. Commented for now
//                    if (VehicleConfig.isVehicleTripAvailable(featureSetService)) {
//                        GLog.i(TAG, "trip is present, widgetType "+ widgetType.toString());
//                        availableWidgetTypes.add(widgetType);
//                    }
                    break;
                default:
                    availableWidgetTypes.add(widgetType);
                    break;
            }
        }
        return availableWidgetTypes;
    }
}