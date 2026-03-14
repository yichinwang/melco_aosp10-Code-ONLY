/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EAmmRequest;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IAmmEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AmmTaskCreator.class, AmmRequestNotificationTask.class})
public class AmmTaskCreatorTest {
    @Mock private IAmmEventListener mAmmEventListenerMock;

    @Mock private AmmRequestNotificationTask mAmmRequestNotificationTaskMock;

    @InjectMocks private AmmTaskCreator mAmmTaskCreator;

    @Test
    public void create() throws Exception {
        final EAmmRequest request = EAmmRequest.START_STREAM;
        whenNew(AmmRequestNotificationTask.class)
                .withArguments(mAmmEventListenerMock, request)
                .thenReturn(mAmmRequestNotificationTaskMock);

        assertEquals(mAmmRequestNotificationTaskMock, mAmmTaskCreator.create(request));
    }
}
