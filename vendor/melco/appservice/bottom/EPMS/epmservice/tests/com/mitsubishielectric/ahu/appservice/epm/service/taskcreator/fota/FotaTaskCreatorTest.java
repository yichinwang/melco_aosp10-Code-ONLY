/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IFotaUpdateRequestListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FotaTask.class, FotaTaskCreator.class})
public class FotaTaskCreatorTest {
    @Mock private IFotaUpdateRequestListener mFotaUpdateRequestListenerMock;

    @Mock private FotaTask mFotaTask;

    @InjectMocks private FotaTaskCreator mFotaTaskCreator;

    @Test
    public void create() throws Exception {
        whenNew(FotaTask.class)
                .withArguments(mFotaUpdateRequestListenerMock, "PATH")
                .thenReturn(mFotaTask);

        assertEquals(mFotaTask, mFotaTaskCreator.create("PATH"));
    }
}
