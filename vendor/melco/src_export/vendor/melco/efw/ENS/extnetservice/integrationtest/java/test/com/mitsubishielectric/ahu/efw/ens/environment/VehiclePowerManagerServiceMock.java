/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

public class VehiclePowerManagerServiceMock implements IEnsEnvironment {

    private static final String ENS_CANONICAL = ExtNetworkService.class.getCanonicalName();

    @Mock private VehiclePowerServiceManager mManager;

    private IVehiclePowerServiceListener ensListener;

    @Override
    @Before
    public void before() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        Mockito.when(VehiclePowerServiceManager.getInstance()).thenReturn(mManager);

        try {
            Mockito.doAnswer(
                            invocation -> {
                                ensListener = invocation.getArgument(0);
                                return null;
                            })
                    .when(mManager)
                    .subscribeFWService(any(IVehiclePowerServiceListener.class), eq(ENS_CANONICAL));
        } catch (RemoteException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Override
    public <T> T getInstance() {
        return (T) mManager;
    }

    public void simulateCall(VpsEventType type) throws RemoteException {
        if (ensListener != null) {
            switch (type) {
                case ON_APP_START:
                    ensListener.onAppStart();
                    break;
                case ON_APP_STOP:
                    ensListener.onAppStop();
                    break;
                case ON_APP_RESUME:
                    ensListener.onAppResume();
                    break;
                case ON_APP_RESTART:
                    ensListener.onAppRestart();
                    break;
                default:
                    fail("Unknown VpsEventType");
            }
        } else {
            fail("ensListener == null");
        }
    }

    public enum VpsEventType {
        ON_APP_START,
        ON_APP_STOP,
        ON_APP_RESTART,
        ON_APP_RESUME;
    }
}
