/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json;

import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleLineConfiguration;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.json.CanArch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class VehicleLine {

    static final String KEY_VEHICLE_LINE = "VC_VEH_LINE";

    static final String KEY_CAN_ARCHITECTURE_PNET = "PNET";
    static final String KEY_CAN_ARCHITECTURE_PNET2 = "PNET2";
    static final String KEY_CAN_ARCHITECTURE_ALT_M = "ALT_M";
    static final String KEY_CAN_ARCHITECTURE_ALT_H = "ALT_H";

    private final Map<CanArch, List<Integer>> mVehicleLineMap = new HashMap<>();

    /**
     * Use {@link com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleLineConfiguration}
     * for int values
     */
    public void addVehicleLines(CanArch canArch, List<Integer> vehicleLines) {
        List<Integer> vehicleLineList = mVehicleLineMap.getOrDefault(canArch, new ArrayList<>());
        vehicleLineList.addAll(vehicleLines);
        mVehicleLineMap.put(canArch, vehicleLineList);
    }

    /**
     * Use {@link com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleLineConfiguration}
     * for int values
     */
    public boolean containsVehicleLine(CanArch canArch, @VehicleLineConfiguration int vehicleLine) {
        List<Integer> vehicleLines = mVehicleLineMap.getOrDefault(canArch, new ArrayList<>());
        for (int vLine : vehicleLines) {
            if (vLine == vehicleLine) {
                return true;
            }
        }
        return false;
    }
}
