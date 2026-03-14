/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InitialStateTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @InjectMocks private InitialState mInitialState;

    @Test
    public void onEsmConnected() {
        mInitialState.onEsmConnected();

        verify(mIEpmsStateMachineMock).transitionTo(CheckCarline.class);
    }
}
