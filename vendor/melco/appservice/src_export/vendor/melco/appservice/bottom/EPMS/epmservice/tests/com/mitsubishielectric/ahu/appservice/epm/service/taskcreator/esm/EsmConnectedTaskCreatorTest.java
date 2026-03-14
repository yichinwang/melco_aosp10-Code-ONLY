/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.esm;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEsmConnecetedEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EsmConnectedTaskCreator.class, EsmConnectedTask.class})
public class EsmConnectedTaskCreatorTest {
    @Mock private IEsmConnecetedEventListener mEsmConnecetedEventListenerMock;

    @Mock private EsmConnectedTask mEsmConnectedTaskMock;

    @InjectMocks private EsmConnectedTaskCreator mEsmConnectedTaskCreator;

    @Test(expected = NullPointerException.class)
    public void constructorEsmConnecetedEventListenerIsNull() {
        mEsmConnectedTaskCreator = new EsmConnectedTaskCreator(null);
    }

    @Test
    public void create() throws Exception {
        whenNew(EsmConnectedTask.class)
                .withArguments(mEsmConnecetedEventListenerMock)
                .thenReturn(mEsmConnectedTaskMock);

        assertEquals(mEsmConnectedTaskMock, mEsmConnectedTaskCreator.create());
    }
}
