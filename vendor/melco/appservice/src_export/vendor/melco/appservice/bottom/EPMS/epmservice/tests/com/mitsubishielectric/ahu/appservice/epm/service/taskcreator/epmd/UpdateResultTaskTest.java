/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class UpdateResultTaskTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    private UpdateResultTask mUpdateResultTask;

    @Test
    public void run() {
        mUpdateResultTask = new UpdateResultTask(mEpmdEventListenerMock, EUpdateStatus.NO_ERROR);

        mUpdateResultTask.run();

        verify(mEpmdEventListenerMock).onUpdateResult(EUpdateStatus.NO_ERROR);
    }
}
