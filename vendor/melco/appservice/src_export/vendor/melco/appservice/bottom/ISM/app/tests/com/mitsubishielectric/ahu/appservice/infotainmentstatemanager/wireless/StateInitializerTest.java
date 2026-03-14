/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.AcceptWirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.BluetoothOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.RejectWirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.WirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.WirelessOn;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    RejectWirelessOff.class,
    AcceptWirelessOff.class,
    WirelessOn.class,
    WirelessOff.class
})
public class StateInitializerTest {
    private IWirelessStateMachine mStateMachineMock;

    private StateInitializer mStateInitializer;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(RejectWirelessOff.class);
        PowerMockito.mockStatic(AcceptWirelessOff.class);
        PowerMockito.mockStatic(WirelessOn.class);
        PowerMockito.mockStatic(WirelessOff.class);
        PowerMockito.mockStatic(BluetoothOff.class);

        final IConnectionManagerAdapter mConnectionManagerAdapterMock =
                PowerMockito.mock(IConnectionManagerAdapter.class);
        mStateMachineMock = PowerMockito.mock(IWirelessStateMachine.class);

        mStateInitializer = new StateInitializer(mStateMachineMock, mConnectionManagerAdapterMock);
    }

    @Test
    public void initStates() {
        mStateInitializer.initStates();
        verify(mStateMachineMock).transitionTo(RejectWirelessOff.getInstance());
    }
}
