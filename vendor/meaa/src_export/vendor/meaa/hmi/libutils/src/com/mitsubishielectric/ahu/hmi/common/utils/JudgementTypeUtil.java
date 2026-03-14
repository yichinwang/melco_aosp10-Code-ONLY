/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.utils;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 * Updated by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class JudgementTypeUtil {

    private static final String TAG = JudgementTypeUtil.class.getSimpleName();
    private static final int HONG_KONG_COUNTRY_CODE = 91;

    public static EJudgmentType chooseJudgmentType() {
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager == null) {
            GLog.i(TAG, "chooseJudgmentType: mVehicleConfigManager is null. return EJudgmentType.Type4");
            return EJudgmentType.Type4;
        }

        int countryCode = VehicleConfig.getCountryCode(vehicleConfigManager);
        GLog.i(TAG, "chooseJudgmentType: country code = " + countryCode);
        if (countryCode == HONG_KONG_COUNTRY_CODE) {
            return EJudgmentType.Type1;
        }
        return EJudgmentType.Type4;
    }
}
