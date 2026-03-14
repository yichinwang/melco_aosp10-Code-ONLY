/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IDoorStateListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class DoorStateProxyTest {
    @Mock private FOTAStateMachine mockFOFotaStateMachine;
    private DoorStateProxy mDoorStateProxy;

    @Before
    public void setUp() {
        mDoorStateProxy = new DoorStateProxy(mockFOFotaStateMachine);
    }


    @Test
    public void onDoorStateChanged_opened() {
        mDoorStateProxy.onDoorStateChanged(IDoorStateListener.DOOR_OPENED);
        verify(mockFOFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_DRIVER_DOOR_OPEN);
    }

    @Test
    public void onDoorStateChanged_closed() {
        mDoorStateProxy.onDoorStateChanged(IDoorStateListener.DOOR_CLOSED);
        verify(mockFOFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_DRIVER_DOOR_CLOSED);
    }
}
