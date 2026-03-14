/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.UserStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

@RunWith(MockitoJUnitRunner.class)
public class IsmInteractionTest {

    @Test
    public void testSubscriptionToIsm() throws RemoteException {
        IBinder ismBinder = Mockito.mock(IBinder.class);
        IInfotainmentStateManagerService ismService
                = Mockito.mock(IInfotainmentStateManagerService.class);
        Mockito.when(ismBinder.queryLocalInterface(Mockito.anyString())).thenReturn(ismService);
        IInternalVcpuSubscription vcpuSubscription = Mockito.mock(IInternalVcpuSubscription.class);
        IAvailabilityChangeListener availabilityChangeListener = new UserStatus();
        NoCallHandler noCallHandler = Mockito.mock(NoCallHandler.class);

        IsmInteraction ismInteraction = new IsmInteraction(vcpuSubscription,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                ismBinder, availabilityChangeListener, EArchitectureType.ATL_MI, noCallHandler);
        Mockito.verifyZeroInteractions(ismService);
        Assert.assertNotNull(ismInteraction.getIsmAdapter());

        ismInteraction.onAppStart();
        ismInteraction.onAppRestart();
        ismInteraction.onAppResume();
        Mockito.verify(ismService, Mockito.times(1))
                .subscribeAvailability(availabilityChangeListener);
        Mockito.verify(ismService, Mockito.times(1))
                .subscribeSystemState(Mockito.any(ISystemStateListener.class));
        Mockito.verify(ismService, Mockito.times(1))
                .subscribeRearCameraDisplayState(
                        Mockito.any(IRearCameraDisplayStateListener.class));
    }

    @Test
    public void testSubscriptionPNet() {
        IBinder ismBinder = Mockito.mock(IBinder.class);
        IInfotainmentStateManagerService ismService
                = Mockito.mock(IInfotainmentStateManagerService.class);
        Mockito.when(ismBinder.queryLocalInterface(Mockito.anyString())).thenReturn(ismService);
        IInternalVcpuSubscription vcpuSubscription = Mockito.mock(IInternalVcpuSubscription.class);
        IAvailabilityChangeListener availabilityChangeListener = new UserStatus();
        NoCallHandler noCallHandler = Mockito.mock(NoCallHandler.class);

        IsmInteraction ismInteraction = new IsmInteraction(vcpuSubscription,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                ismBinder, availabilityChangeListener, EArchitectureType.PNET, noCallHandler);
        Mockito.verifyZeroInteractions(ismService);
        Assert.assertNotNull(ismInteraction.getIsmAdapter());
        Mockito.verify(vcpuSubscription, Mockito.times(1))
                .subscribeCallState(Mockito.any(PNetIsmNotificator.class));
        Mockito.verifyNoMoreInteractions(vcpuSubscription);
    }
}
