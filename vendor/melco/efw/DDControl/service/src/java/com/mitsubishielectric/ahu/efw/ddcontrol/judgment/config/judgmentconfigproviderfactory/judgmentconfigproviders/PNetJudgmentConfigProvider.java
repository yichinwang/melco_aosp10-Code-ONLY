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
 * PNetJudgmentConfigProvider class serve to give VehicleConfig parameters according to PNet CAN bus
 * architecture.
 */
public final class PNetJudgmentConfigProvider extends JudgmentConfigAbstractProvider {
    private final VehicleConfigManagerInterface mVehicleConfig;

    private static final String GEAR_BOX_TYPE = "PNET_PROXI_TRANSMISSION_EQUIPED";

    public PNetJudgmentConfigProvider(VehicleConfigManagerInterface vehicleConfig) {
        super(vehicleConfig);

        mVehicleConfig = vehicleConfig;
    }

    @Override
    public ECanArchitecture getCanArchitecture() {
        return ECanArchitecture.P_NET;
    }

    @Override
    public boolean getGearBoxType() throws VehicleConfigManagerException {
        return identifyGearbox(mVehicleConfig.getByte(GEAR_BOX_TYPE));
    }

    private boolean identifyGearbox(int gearbox) {
        boolean answer = Const.DEFAULT_GEARBOX;
        switch (gearbox) {
            case Const.GEARBOX_P_NET_AUTOMATIC:
                answer = Const.AUTOMATIC_GEARBOX;
                break;
            case Const.GEARBOX_P_NET_MANUAL:
                answer = Const.MANUAL_GEARBOX;
                break;
            default:
                break;
        }
        return answer;
    }
}
