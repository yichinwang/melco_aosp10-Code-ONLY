/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

public class VehicleConfigManagerMock implements IEnsEnvironment {

    @Mock private VehicleConfigManager mVehicleConfigManager;

    @Override
    public void before() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        Mockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);

        Mockito.doAnswer(invocation -> Error.ERR_SUCCESS)
                .when(mVehicleConfigManager)
                .getByte(anyString(), any(VCByte.class));
        Mockito.doAnswer(invocation -> Error.ERR_SUCCESS)
                .when(mVehicleConfigManager)
                .getString(anyString(), any(VCString.class));
    }

    @Override
    public <T> T getInstance() {
        return (T) mVehicleConfigManager;
    }
}
