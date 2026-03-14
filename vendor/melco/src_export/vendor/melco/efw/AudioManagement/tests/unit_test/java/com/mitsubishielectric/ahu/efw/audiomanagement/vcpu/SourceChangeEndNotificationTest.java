/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceChangeEndNotification.class})
public class SourceChangeEndNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        SourceChangeEndNotification sourceChangeEndNotification = new SourceChangeEndNotification(
                0x05);
        sourceChangeEndNotification.setSequenceNumber(0x05);
        assertEquals(sourceChangeEndNotification.getSequenceNumber(), 0x05);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        SourceChangeEndNotification sourceChangeEndNotification = new SourceChangeEndNotification();
        sourceChangeEndNotification.setSequenceNumber(0x01);
        assertEquals(sourceChangeEndNotification.getSequenceNumber(), 0x01);
        sourceChangeEndNotification.setSequenceNumber(0xff);
        assertEquals(sourceChangeEndNotification.getSequenceNumber(), 0xff);
    }

    @Test
    public void MRL_1289_UT_003_test_getSubCmdValue() {
        SourceChangeEndNotification sourceChangeEndNotification = new SourceChangeEndNotification();
        assertEquals(sourceChangeEndNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_END_NOTIFICATION);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        SourceChangeEndNotification sourceChangeEndNotification = new SourceChangeEndNotification();
        sourceChangeEndNotification.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_BOTTOM_RANGE -1);

    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException{
        SourceChangeEndNotification sourceChangeEndNotification = new SourceChangeEndNotification();
        sourceChangeEndNotification.setSequenceNumber(AbstractCommand.SEQUENCE_NUMBER_TOP_RANGE + 1);
    }
}