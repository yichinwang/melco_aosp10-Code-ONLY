/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.reflect.Whitebox;

@RunWith(MockitoJUnitRunner.class)
public class EpmsStateFactoryTest {
    @Spy
    private final Map<Class<? extends IEpmsState>, IStateCreator> mCreatorMapSpy = new HashMap<>();

    @Mock private IStateCreator mIStateCreatorMock;

    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IEpmsState mIEpmsStateMock;

    @InjectMocks private EpmsStateFactory mEpmsStateFactory;

    @Before
    public void setUp() {
        Whitebox.setInternalState(mEpmsStateFactory, "mCreatorMap", mCreatorMapSpy);
    }

    @Test
    public void getStateSuccess() {
        when(mIStateCreatorMock.create(mIEpmsStateMachineMock)).thenReturn(mIEpmsStateMock);

        mEpmsStateFactory.addCreator(AbstractEpmsState.class, mIStateCreatorMock);

        assertEquals(
                mIEpmsStateMock,
                mEpmsStateFactory.getState(AbstractEpmsState.class, mIEpmsStateMachineMock));

        verify(mCreatorMapSpy).get(AbstractEpmsState.class);
        verify(mIStateCreatorMock).create(mIEpmsStateMachineMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getStateException() {
        mEpmsStateFactory.getState(AbstractEpmsState.class, mIEpmsStateMachineMock);

        verify(mCreatorMapSpy, times(0)).get(AbstractEpmsState.class);
        verify(mIStateCreatorMock, times(0)).create(mIEpmsStateMachineMock);
    }

    @Test
    public void addCreator() {
        mEpmsStateFactory.addCreator(AbstractEpmsState.class, mIStateCreatorMock);

        verify(mCreatorMapSpy).put(AbstractEpmsState.class, mIStateCreatorMock);
        assertEquals(1, mCreatorMapSpy.size());
    }
}
