/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceNameProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Optional;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PrepareAvdeccComminicationTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IAvbInterfaceNameProvider mAvbInterfaceNameProviderMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @InjectMocks private PrepareAvdeccComminication mPrepareAvdeccComminication;

    @Test(expected = NullPointerException.class)
    public void constructorWillNullProvider() {
        mPrepareAvdeccComminication =
                new PrepareAvdeccComminication(
                        mStateMachineMock, mStartStopRequestHandlerMock, null, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mPrepareAvdeccComminication =
                new PrepareAvdeccComminication(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mAvbInterfaceNameProviderMock,
                        null);
    }

    @Test
    public void onEnterTransitionToWaitForUsbConnected() {
        final Optional<String> name = Optional.empty();

        when(mAvbInterfaceNameProviderMock.getEavbInterfaceName()).thenReturn(name);

        mPrepareAvdeccComminication.onEnter();

        verify(mStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onEnterTransitionToStartupFailed() {
        final Optional<String> name = Optional.of("TEST_NAME");

        when(mAvbInterfaceNameProviderMock.getEavbInterfaceName()).thenReturn(name);
        when(mEpmDaemonMock.connect("TEST_NAME")).thenReturn(false);

        mPrepareAvdeccComminication.onEnter();

        verify(mStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onEnterTransitionToCheckIfEndpointStartedUpCorrectly() {
        final Optional<String> name = Optional.of("TEST_NAME");

        when(mAvbInterfaceNameProviderMock.getEavbInterfaceName()).thenReturn(name);
        when(mEpmDaemonMock.connect("TEST_NAME")).thenReturn(true);

        mPrepareAvdeccComminication.onEnter();

        verify(mStateMachineMock).transitionTo(CheckIfEndpointStartedUpCorrectly.class);
    }
}
