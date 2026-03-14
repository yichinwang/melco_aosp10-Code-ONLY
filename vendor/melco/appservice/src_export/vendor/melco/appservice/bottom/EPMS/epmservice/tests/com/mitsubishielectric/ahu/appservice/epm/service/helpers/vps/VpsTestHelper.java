/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.helpers.vps;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class VpsTestHelper {
    public VehiclePowerServiceManager vehiclePowerServiceManager =
            mock(VehiclePowerServiceManager.class);
    public IVehiclePowerServiceListener mListener;

    public VpsTestHelper() throws Exception {
        whenNew(VehiclePowerServiceManager.class)
                .withAnyArguments()
                .thenReturn(vehiclePowerServiceManager);

        // subscribeApp
        doAnswer(new SubscribeAppSpy())
                .when(vehiclePowerServiceManager)
                .subscribeApp(
                        any(IVehiclePowerServiceListener.class),
                        eq(EndPointManagerService.class.getCanonicalName()));
    }

    private final class SubscribeAppSpy implements Answer<Void> {
        @Override
        public Void answer(InvocationOnMock invocation) throws Throwable {
            Object[] args = invocation.getArguments();
            mListener = (IVehiclePowerServiceListener) args[0];
            return null;
        }
    }

    public void onAppStart() throws RemoteException {
        if (mListener != null) {
            mListener.onAppStart();
        }
    }
};
