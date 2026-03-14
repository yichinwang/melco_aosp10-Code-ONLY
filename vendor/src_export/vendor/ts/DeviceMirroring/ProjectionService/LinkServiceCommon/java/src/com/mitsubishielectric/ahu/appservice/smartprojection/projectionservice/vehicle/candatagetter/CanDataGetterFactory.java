package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;

public class CanDataGetterFactory {

    /**
     * Return different instance objects.
     */
    public ICanDataGetter createGetter(int canType) {
        if (canType == VehicleConst.CAN_ATLLO || canType == VehicleConst.CAN_ATLMI
            || canType == VehicleConst.CAN_ATLHI) {
            return new ProxiDataGetter();
        } else if (canType == VehicleConst.CAN_PNET) {
            return new PNetDataGetter();
        }
        return null;
    }
}
