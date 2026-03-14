/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.manualreset;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TimerTaskLogAcquisitionTest {
    @Mock private ILogSnapshotWriter mLogSnapshotWriterMock;

    @InjectMocks private TimerTaskLogAcquisition mTimerTask;

    @Test
    public void runTest() {
        mTimerTask.run();

        verify(mLogSnapshotWriterMock).backupEventLog();
        assertTrue(mTimerTask.isTaskFinished());
    }

    @Test
    public void cancelTest() {
        mTimerTask.cancel();
        assertTrue(mTimerTask.isTaskFinished());
    }

    @Test
    public void isTaskFinishedTest() {
        assertFalse(mTimerTask.isTaskFinished());
    }
}
