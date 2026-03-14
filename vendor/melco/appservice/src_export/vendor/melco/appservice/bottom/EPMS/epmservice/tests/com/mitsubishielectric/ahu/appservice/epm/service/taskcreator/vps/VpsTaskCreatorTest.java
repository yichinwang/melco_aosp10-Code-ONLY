/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.EVpsEvent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VpsTaskCreator.class, VpsEventTask.class})
public class VpsTaskCreatorTest {
    @Mock private IVpsEventListener mVpsEventListenerMock;

    @Mock private VpsEventTask mVpsEventTaskMock;

    @InjectMocks private VpsTaskCreator mVpsTaskCreator;

    @Test(expected = NullPointerException.class)
    public void constructorVpsEventListenerIsNull() {
        mVpsTaskCreator = new VpsTaskCreator(null);
    }

    @Test
    public void create() throws Exception {
        final EVpsEvent event = EVpsEvent.APP_START;
        whenNew(VpsEventTask.class)
                .withArguments(mVpsEventListenerMock, event)
                .thenReturn(mVpsEventTaskMock);

        assertEquals(mVpsEventTaskMock, mVpsTaskCreator.create(event));
    }
}
