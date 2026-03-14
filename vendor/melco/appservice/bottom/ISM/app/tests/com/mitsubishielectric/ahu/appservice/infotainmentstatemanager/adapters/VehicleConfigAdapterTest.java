/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({VehicleConfigManager.class, MLog.class})
public class VehicleConfigAdapterTest {
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;

    @InjectMocks private VehicleConfigAdapter mVehicleConfigAdapter;

    private static final int DEFAULT_SELF_REBOOT_TIMER_LIMIT_VALUE = 69120000; // 8 days

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void readSelfRebootLimitValueSuccess() {
        when(mVehicleConfigManagerMock.getInt(anyString(), any(VCInt.class)))
                .thenReturn(ERR_SUCCESS);
        assertEquals(0, mVehicleConfigAdapter.readSelfRebootLimitValue());
    }

    @Test
    public void readSelfRebootLimitValueFailed() {
        when(mVehicleConfigManagerMock.getInt(anyString(), any(VCInt.class)))
                .thenReturn(ERR_FAILED);
        assertEquals(
                DEFAULT_SELF_REBOOT_TIMER_LIMIT_VALUE,
                mVehicleConfigAdapter.readSelfRebootLimitValue());
    }
}
