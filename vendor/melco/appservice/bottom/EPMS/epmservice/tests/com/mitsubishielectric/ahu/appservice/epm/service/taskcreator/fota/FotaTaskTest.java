/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IFotaUpdateRequestListener;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class FotaTaskTest {
    @Mock private IFotaUpdateRequestListener mFotaUpdateRequestListenerMock;

    private static final String TEST_PATH = "TEST_PATH";

    private FotaTask mFotaTask;

    @Before
    public void setUp() {
        mFotaTask = new FotaTask(mFotaUpdateRequestListenerMock, TEST_PATH);
    }

    @Test
    public void run() {
        mFotaTask.run();

        verify(mFotaUpdateRequestListenerMock).onFotaUpdate(TEST_PATH);
    }
}
