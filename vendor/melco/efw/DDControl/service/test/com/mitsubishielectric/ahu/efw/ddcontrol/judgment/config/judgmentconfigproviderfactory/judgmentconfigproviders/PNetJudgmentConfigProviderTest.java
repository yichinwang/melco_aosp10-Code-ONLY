/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import java.util.HashMap;
import java.util.Map;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class PNetJudgmentConfigProviderTest extends TestCase {
    @Mock private VehicleConfigManagerInterface mVehicleConfigMock;

    private PNetJudgmentConfigProvider mUutPNetJudgmentConfigProvider;

    @Before
    public void setUp() {
        mUutPNetJudgmentConfigProvider = new PNetJudgmentConfigProvider(mVehicleConfigMock);
    }

    @Test
    public void getCanArchitecture_should_return_PNet_CAN_arch() {
        assertEquals(ECanArchitecture.P_NET, mUutPNetJudgmentConfigProvider.getCanArchitecture());
    }

    @Test
    public void getGearBoxType_should_return_corresponding_type_of_gearbox() {
        Map<Byte, Boolean> givenGearboxTypes = new HashMap<>();
        givenGearboxTypes.put(Const.GEARBOX_P_NET_AUTOMATIC, Const.AUTOMATIC_GEARBOX);
        givenGearboxTypes.put(Const.GEARBOX_P_NET_MANUAL, Const.MANUAL_GEARBOX);
        Byte unknownGearboxVCValue = Byte.MAX_VALUE;
        givenGearboxTypes.put(unknownGearboxVCValue, Const.DEFAULT_GEARBOX);

        for (final Byte value : givenGearboxTypes.keySet()) {
            when(mVehicleConfigMock.getByte("PNET_PROXI_TRANSMISSION_EQUIPED")).thenReturn(value);
            Boolean actual = mUutPNetJudgmentConfigProvider.getGearBoxType();
            assertEquals(givenGearboxTypes.get(value), actual);
        }
    }
}
