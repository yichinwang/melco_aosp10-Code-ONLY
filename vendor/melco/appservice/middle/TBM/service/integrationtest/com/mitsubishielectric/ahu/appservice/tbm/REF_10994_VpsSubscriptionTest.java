/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import org.junit.Test;
import org.mockito.Mockito;

public class REF_10994_VpsSubscriptionTest extends TbmEnvironment {

    @Test
    public void testVpsSubscription() throws RemoteException {
        Mockito.verify(mExtSrvMngService).getService(Const.VEHICLE_POWER_SERVICE);
        Mockito.verify(mVehiclePowerService).subscribeApp(
                Mockito.any(IVehiclePowerServiceListener.class),
                Mockito.eq(TbmService.class.getCanonicalName()));
    }
}
