package com.mitsubishielectric.ahu.efw.cms.representation.melco;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.util.HashMap;
import java.util.Map;

public class VehicleConfigManagerRepr implements IRepresentation<VehicleConfigManager> {
    public static final String ALT_VEHICLE_LINE = "PROXI_VEHICLE_LINE_CONFIGURATION";
    public static final String PNET_VEHICLE_LINE = "PNET_PROXI_VEHICLE_LINE";

    private final Map<String, Byte> mBytes = new HashMap<>();

    public void setByte(String key, byte value) {
        mBytes.put(key, value);
    }

    @Override
    public VehicleConfigManager initMock() {
        VehicleConfigManager mock = mock(VehicleConfigManager.class);
        doAnswer(i -> {
            int result = Error.ERR_FAILED;
            VCByte vcByte = i.getArgument(1);
            String key = i.getArgument(0);
            Byte value = mBytes.get(key);
            if (value != null && vcByte != null) {
                vcByte.value = value;
                result = 0;
            }
            return result;
        }).when(mock).getByte(anyString(), any());

        return mock;
    }
}
