/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.proxi;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

public class DefaultResolver implements IPROXINameResolver {
    @Override
    public String resolveName(String proxiNameToResolve) {
        CommonLog.d(LibOtaCommonLog.LogID.GENERAL_STRING,
                    "CAN architecture is unknown. Default resolver is used please fix!");
        return proxiNameToResolve;
    }
}
