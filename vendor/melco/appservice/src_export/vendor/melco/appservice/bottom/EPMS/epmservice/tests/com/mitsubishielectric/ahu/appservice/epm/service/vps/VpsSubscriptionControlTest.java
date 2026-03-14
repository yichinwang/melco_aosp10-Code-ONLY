/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, VehiclePowerServiceManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VpsSubscriptionControlTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    @Mock private IVehiclePowerServiceListener mVehiclePowerServiceListenerMock;

    @InjectMocks private VpsSubscriptionControl mVpsSubscriptionControl;

    private static final String EPMS = EndPointManagerService.class.getCanonicalName();

    @Before
    public void setUp() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
    }

    @Test
    public void subscribeVpsListenerSuccess() throws RemoteException {
        mVpsSubscriptionControl.subscribeVpsListener();

        verify(mVehiclePowerServiceManagerMock)
                .subscribeApp(mVehiclePowerServiceListenerMock, EPMS);
    }

    @Test
    public void subscribeVpsListenerException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .subscribeApp(mVehiclePowerServiceListenerMock, EPMS);

        mVpsSubscriptionControl.subscribeVpsListener();

        verify(mVehiclePowerServiceManagerMock)
                .subscribeApp(mVehiclePowerServiceListenerMock, EPMS);
    }

    @Test
    public void unsubscribeVpsListenerSuccess() throws RemoteException {
        mVpsSubscriptionControl.unsubscribeVpsListener();

        verify(mVehiclePowerServiceManagerMock).unsubscribe(mVehiclePowerServiceListenerMock, EPMS);
    }

    @Test
    public void unsubscribeVpsListenerException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .unsubscribe(mVehiclePowerServiceListenerMock, EPMS);

        mVpsSubscriptionControl.unsubscribeVpsListener();

        verify(mVehiclePowerServiceManagerMock).unsubscribe(mVehiclePowerServiceListenerMock, EPMS);
    }
}
