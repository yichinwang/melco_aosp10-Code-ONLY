/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public abstract class ECallEnvironment extends TbmEnvironment {

    private static final String PNET_TBM_PRESENCE_KEY_DEFAULT = "PNET_PROXI_TBM_SECOND_GENERATION";
    private static final String TBM_PRESENT_KEY = "PROXI_CAN_NODE_35";

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);

        // Vehicle configuration
        Answer<Void> answer =
                invocation -> {
                    VCByte vcByte = invocation.getArgument(1);
                    vcByte.value = (byte) 1;
                    return null;
                };
        Mockito.doAnswer(answer)
                .when(mVehicleConfigServiceReader)
                .getByte(Mockito.eq(TBM_PRESENT_KEY), Mockito.any(VCByte.class));
        Mockito.doAnswer(answer)
                .when(mVehicleConfigServiceReader)
                .getByte(Mockito.eq(PNET_TBM_PRESENCE_KEY_DEFAULT), Mockito.any(VCByte.class));
    }
}
