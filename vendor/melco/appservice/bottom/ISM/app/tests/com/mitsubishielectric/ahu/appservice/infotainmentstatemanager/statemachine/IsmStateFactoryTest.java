/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class IsmStateFactoryTest {
    private static final class DummyState extends IsmAbstractState {
        DummyState(
                IIsmStateMachine stateMachine,
                ISystemUiWindowsControlInterface hmiDisplayModeController) {
            super(stateMachine, hmiDisplayModeController);
        }
    }

    @Mock private IIsmStateMachine mIsmStateMachineMock;

    @Mock private IStateCreator mStateCreatorMock;

    private IsmStateFactory mIsmStateFactory;

    @Before
    public void setUp() {
        mIsmStateFactory = new IsmStateFactory();
    }

    @Test
    public void getStateCreatorPresent() {
        mIsmStateFactory.addCreator(DummyState.class, mStateCreatorMock);

        mIsmStateFactory.getState(DummyState.class, mIsmStateMachineMock);

        verify(mStateCreatorMock, times(1)).create(mIsmStateMachineMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getStateCreatorNotPresent() {
        mIsmStateFactory.getState(DummyState.class, mIsmStateMachineMock);
    }
}
