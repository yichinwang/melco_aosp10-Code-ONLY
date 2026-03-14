/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;

/**
 * CommonJudgmentConfigProvider class serve to give VehicleConfig parameters according to Common CAN
 * bus architecture.
 */
public final class CommonJudgmentConfigProvider extends JudgmentConfigAbstractProvider {
    private final VehicleConfigManagerInterface mVehicleConfig;

    private static final String GEAR_BOX_TYPE = "PROXI_GEAR_BOX_TYPE";

    public CommonJudgmentConfigProvider(VehicleConfigManagerInterface vehicleConfig) {
        super(vehicleConfig);

        mVehicleConfig = vehicleConfig;
    }

    @Override
    public ECanArchitecture getCanArchitecture() {
        return ECanArchitecture.COMMON;
    }

    @Override
    public boolean getGearBoxType() throws VehicleConfigManagerException {
        return identifyGearbox(mVehicleConfig.getByte(GEAR_BOX_TYPE));
    }

    private boolean identifyGearbox(byte gearbox) {
        boolean answer = Const.DEFAULT_GEARBOX;
        switch (gearbox) {
            case Const.GEARBOX_MTX: // Fallthrough
            case Const.GEARBOX_MTA:
                answer = Const.MANUAL_GEARBOX;
                break;
            case Const.GEARBOX_DDCT: // Fallthrough
            case Const.GEARBOX_ATX:
                answer = Const.AUTOMATIC_GEARBOX;
                break;
            default:
                break;
        }
        return answer;
    }
}
