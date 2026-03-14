/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.proxi;

public class PNETResolver implements IPROXINameResolver {

    @Override
    public String resolveName(String proxiNameToResolve) {
        String resolvedName;

        switch (proxiNameToResolve) {
        case "PROXI_CAN_NODE_35":
            resolvedName = "PNET_PROXI_TBM";
            break;
        case "PROXI_BRAND_CONFIGURATION_2":
            resolvedName = "PNET_PROXI_VEHICLE_BRAND";
            break;
        case "PROXI_VEHICLE_LINE_CONFIGURATION":
            resolvedName = "PNET_PROXI_VEHICLE_LINE";
            break;
        default:
            resolvedName = proxiNameToResolve;
            break;
        }
        return resolvedName;
    }
}
