/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironment;
import com.mitsubishielectric.ahu.efw.ens.environment.ExtSrvManagerMock;
import com.mitsubishielectric.ahu.efw.ens.environment.VehiclePowerManagerServiceMock;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Context.class, ExtSrvManager.class})
public class REF_4626_4627_ENSSetupExternalServices extends EnsEnvironment {

    private static final String ENS_SERVICE = ExtNetworkService.class.getCanonicalName();
    private ExtSrvManager mEsm;
    private VehiclePowerServiceManager mVps;
    private Context mContext;
    private Intent mIntent;
    private boolean setBinder = false;

    @InjectMocks private ExtNetworkService mService;

    @Before
    public void setUp() {
        super.before();

        mContext = getMock(AndroidOsCumulativeMock.class).getContext();
        mEsm = getMock(ExtSrvManagerMock.class).getInstance();
        mVps = getMock(VehiclePowerManagerServiceMock.class).getInstance();
        mIntent = getMock(AndroidOsCumulativeMock.class).getIntent();

        MockitoAnnotations.initMocks(this);
        mService.onCreate();
    }

    @Test
    public void testSetupExternalServices() {
        mService.onStartCommand(mIntent, 0, 0);

        // Verify ExtNetworkService sets binder to ExtSrvManager
        assertEquals(1, getMock(ExtSrvManagerMock.class).getNumberOfSetBinderCalls());

        // Verify ExtNetworkService registers its binder to ExtSrvManager
        verify(mEsm).addService(eq(ENS_SERVICE), any(IBinder.class));

        // Verify ExtNetworkService get VPS from ExtSrvManager
        verify(mEsm).getService(eq(Const.VEHICLE_POWER_SERVICE));

        // Verify ExtNetworkService registers listener to VehiclePowerService
        try {
            verify(mVps)
                    .subscribeFWService(any(IVehiclePowerServiceListener.class), eq(ENS_SERVICE));
        } catch (RemoteException e) {
            fail("onStartCommand # subscribeFWService exception: " + e.getMessage());
        }
    }
}
