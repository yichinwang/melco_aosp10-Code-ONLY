/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verifyNoInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InvalidCarlineTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IVehiclePowerService mVehiclePowerServiceMock;

    @InjectMocks private InvalidCarline mInvalidCarline;

    @Test(expected = NullPointerException.class)
    public void constructorTest() {
        new InvalidCarline(mStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test
    public void onEnter() {
        mInvalidCarline.onEnter();
    }

    private void verifyNoInteractionsWithDependencies() {
        verifyNoInteractions(mStateMachineMock);
        verifyNoInteractions(mStartStopRequestHandlerMock);
        verifyNoInteractions(mVehiclePowerServiceMock);
    }

    @Test
    public void doesNothingWhenUsbDisconnectionHappened() {
        mInvalidCarline.onUsbDisconnected();

        verifyNoInteractionsWithDependencies();
    }

    @Test
    public void doesNothingWhenOnAppStopHappened() {
        mInvalidCarline.onAppStop();

        verifyNoInteractionsWithDependencies();
    }
}
