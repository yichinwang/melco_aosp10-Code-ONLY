/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CommonJudgmentConfigProviderTest {
    @Mock private VehicleConfigManagerInterface mVehicleConfigMock;

    private CommonJudgmentConfigProvider mUutCommonJudgmentConfigProvider;

    @Before
    public void setUp() {
        mUutCommonJudgmentConfigProvider = new CommonJudgmentConfigProvider(mVehicleConfigMock);
    }

    @Test
    public void getCanArchitecture_should_return_Common_CAN_arch() {
        assertEquals(
                ECanArchitecture.COMMON, mUutCommonJudgmentConfigProvider.getCanArchitecture());
    }

    @Test
    public void getGearBoxType_should_return_corresponding_type_of_gearbox() {
        Map<Byte, Boolean> givenGearboxTypes = new HashMap<>();
        givenGearboxTypes.put(Const.GEARBOX_MTX, Const.MANUAL_GEARBOX);
        givenGearboxTypes.put(Const.GEARBOX_MTA, Const.MANUAL_GEARBOX);
        givenGearboxTypes.put(Const.GEARBOX_DDCT, Const.AUTOMATIC_GEARBOX);
        givenGearboxTypes.put(Const.GEARBOX_ATX, Const.AUTOMATIC_GEARBOX);
        Byte unknownGearboxVCValue = Byte.MAX_VALUE;
        givenGearboxTypes.put(unknownGearboxVCValue, Const.DEFAULT_GEARBOX);

        for (final Byte value : givenGearboxTypes.keySet()) {
            when(mVehicleConfigMock.getByte("PROXI_GEAR_BOX_TYPE")).thenReturn(value);
            Boolean actual = mUutCommonJudgmentConfigProvider.getGearBoxType();
            assertEquals(givenGearboxTypes.get(value), actual);
        }
    }
}
