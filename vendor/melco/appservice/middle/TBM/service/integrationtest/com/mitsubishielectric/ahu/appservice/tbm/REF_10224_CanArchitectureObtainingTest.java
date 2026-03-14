/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Test;
import org.mockito.Mockito;

public class REF_10224_CanArchitectureObtainingTest extends TbmEnvironment {

    @Test
    public void testCanArchitectureObtainingOnStartup() throws RemoteException {
        String canArchitectureKey = "CAN_ARCHI";
        Mockito.verify(mVehicleConfigServiceReader, Mockito.times(2)).getByte(
                Mockito.eq(canArchitectureKey),
                Mockito.any(VCByte.class));
    }
}
