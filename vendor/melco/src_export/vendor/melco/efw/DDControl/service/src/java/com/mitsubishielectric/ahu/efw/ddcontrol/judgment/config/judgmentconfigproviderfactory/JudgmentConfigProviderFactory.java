/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.CAN_ARCHITECTURE_CONFIG_READ_FAILED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

/**
 * JudgmentConfigProviderFactory class serve to give VehicleConfig dependencies for JudgmentConfig
 * class according to CAN bus architecture.
 */
public final class JudgmentConfigProviderFactory implements IJudgmentConfigProviderFactory {
    private final EnumMap<ECanArchitecture, IJudgmentConfigProvider> mJudgmentConfigProviders =
            new EnumMap<>(ECanArchitecture.class);
    private final VehicleConfigManagerInterface mVehicleConfigManager;
    private static final String VEH_CONF_KEY_CAN_ARCHITECTURE = "CAN_ARCHI";
    private final ECanArchitecture mECanArchitecture;

    /**
     * JudgmentConfigProviderFactory constructor.
     *
     * @param vehicleConfigManager for read current vehicle CAN architecture
     * @param judgmentConfigProviderList providers that current class will give depending on CAN
     *     architecture
     */
    public JudgmentConfigProviderFactory(
            VehicleConfigManagerInterface vehicleConfigManager,
            List<IJudgmentConfigProvider> judgmentConfigProviderList) {
        mVehicleConfigManager =
                Objects.requireNonNull(
                        vehicleConfigManager,
                        "DDC. "
                                + "JudgmentConfigProviderFactory(): VehicleConfigManagerInterface"
                                + " is NULL.");

        Objects.requireNonNull(
                judgmentConfigProviderList,
                "DDC. JudgmentConfigProviderFactory():"
                        + " List<IJudgmentConfigProvider> is NULL.");

        if (judgmentConfigProviderList.size() == 0) {
            throw new IllegalArgumentException(
                    "DDC. JudgmentConfigProviderFactory(): Size of List<IJudgmentConfigProvider> "
                            + "is NULL.");
        }

        if (judgmentConfigProviderList.contains(null)) {
            throw new IllegalArgumentException(
                    "DDC. JudgmentConfigProviderFactory(): List<IJudgmentConfigProvider> contains"
                            + " NULL.");
        }

        setJudgmentConfigProviders(judgmentConfigProviderList);
        mECanArchitecture = getCanArchFromVehConf();

        MLog.i(
                DDC_SRV_FUNCTION_ID,
                CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE,
                mECanArchitecture.toString());
    }

    private void setJudgmentConfigProviders(List<IJudgmentConfigProvider> providerList) {
        for (IJudgmentConfigProvider provider : providerList) {
            mJudgmentConfigProviders.put(provider.getCanArchitecture(), provider);
        }
    }

    private ECanArchitecture getCanArchFromVehConf() {
        ECanArchitecture canArchitecture = Const.DEFAULT_CAN_ARCH;

        try {
            byte canArchitectureVCValue =
                    mVehicleConfigManager.getByte(VEH_CONF_KEY_CAN_ARCHITECTURE);

            canArchitecture = identifyCanArchitecture(canArchitectureVCValue);

        } catch (VehicleConfigManagerException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, CAN_ARCHITECTURE_CONFIG_READ_FAILED, e.toString());
        }

        return canArchitecture;
    }

    private ECanArchitecture identifyCanArchitecture(byte canValue) {
        return canValue == Const.CAN_P_NET ? ECanArchitecture.P_NET : ECanArchitecture.COMMON;
    }

    @Override
    public IJudgmentConfigProvider createJudgmentConfigProvider() {
        return mJudgmentConfigProviders.get(mECanArchitecture);
    }
}
