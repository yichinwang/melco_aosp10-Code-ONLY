/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.navigationbar.utils;


import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;


import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class CarMenuBarIconProvider {
    private static final String TAG = CarMenuBarIconProvider.class.getSimpleName();

    @DrawableRes
    private static final int DEFAULT_VEHICLE_RESOURCE_ID = hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_226mca_selector;

    public static Map<String, Integer> getMenuBarDefaultIcons(
            @VCConstants.VehicleLineConfiguration int vehicleLine,
            @VCConstants.VehicleModel String vehicleModel) {
        GLog.d(TAG, "getMenuBarDefaultIcons: vehicle line = " + vehicleLine + ", model = "
                + vehicleModel);
        final Map<String, Integer> result = new HashMap<>();
        result.put(MenuBarSupport.ITEM_VEHICLE, getVehicleResourceIdByModel(vehicleModel));
        return result;
    }

    @DrawableRes
    private static int getVehicleResourceIdByModel(@Nullable String model) {

        if (model == null) {
            return DEFAULT_VEHICLE_RESOURCE_ID;
        }

        switch (model) {
            case VCConstants.VehicleModel.TORO:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_226_selector;
            case VCConstants.VehicleModel.TOROMCA:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_226mca_selector;
            case VCConstants.VehicleModel.DUCATO:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_250_selector;
            case VCConstants.VehicleModel.STRADA:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_2810_selector;
            case VCConstants.VehicleModel.F500BEV:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_332bev_selector;
            case VCConstants.VehicleModel.TIPO:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_356_selector;
            case VCConstants.VehicleModel.RENEGADE:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_521_selector;
            case VCConstants.VehicleModel.COMPASS:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_552_selector;
            case VCConstants.VehicleModel.WL:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_wl75_selector;
            case VCConstants.VehicleModel.DT:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_dt_selector;
            case VCConstants.VehicleModel.DJ_D2:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_d2_selector;
            case VCConstants.VehicleModel.DS:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_ds_selector;
            case VCConstants.VehicleModel.RU:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_ru_selector;
            case VCConstants.VehicleModel.Promaster:
                return hmi.common.resources.R.drawable.ic_vehicle_menubar_icon_637_selector;
            default:
                return DEFAULT_VEHICLE_RESOURCE_ID;
        }
    }

    private CarMenuBarIconProvider() {};
}
