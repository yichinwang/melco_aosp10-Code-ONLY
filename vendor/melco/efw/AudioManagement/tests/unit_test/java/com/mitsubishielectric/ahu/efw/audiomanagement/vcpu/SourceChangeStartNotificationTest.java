/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_BOTTOM_RANGE;
import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand
        .SEQUENCE_NUMBER_TOP_RANGE;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SourceChangeStartNotification.class})
public class SourceChangeStartNotificationTest {

    @Test
    public void MRL_1289_UT_001_test_getSequenceNumber() {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setSequenceNumber(TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(sourceChangeStartNotification.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
    }

    @Test
    public void MRL_1289_UT_002_test_setSequenceNumber() {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE);
        assertEquals(sourceChangeStartNotification
                .getSequenceNumber(), SEQUENCE_NUMBER_BOTTOM_RANGE);
        sourceChangeStartNotification.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE);
        assertEquals(sourceChangeStartNotification
                .getSequenceNumber(), SEQUENCE_NUMBER_TOP_RANGE);
    }

    @Test
    public void MRL_1289_UT_003_test_getNotifyType() {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
        assertEquals(sourceChangeStartNotification.getNotifyType(),
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
    }

    @Test
    public void MRL_1289_UT_004_test_setNotifyType() {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
        assertEquals(sourceChangeStartNotification.getNotifyType(),
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
        assertEquals(sourceChangeStartNotification.getNotifyType(),
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE);
    }

    @Test
    public void MRL_1289_UT_005_test_getSubCmdValue() {
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        assertEquals(sourceChangeStartNotification.getSubCmdValue(),
                VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION);
    }

    @Test
    public void MRL_1289_UT_006_test_createSourceChangeStartNotification() {
        CpuCommand command = new CpuCommand();
        command.data = new byte[] {
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE
        };
        command.cmd = VCpuCommands.CMD_AUDIO;
        command.subCmd = VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION;
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification(command);
        assertEquals(sourceChangeStartNotification.getSequenceNumber(),
                TestConstants.STANDARD_SEQUENCE_NUMBER_1);
        assertEquals(sourceChangeStartNotification.getNotifyType(),
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_001_test_setSequenceNumberExceptionLowerBound()
            throws IllegalArgumentException{
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setSequenceNumber(SEQUENCE_NUMBER_BOTTOM_RANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_002_test_setSequenceNumberExceptionUpperBound()
            throws IllegalArgumentException{
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setSequenceNumber(SEQUENCE_NUMBER_TOP_RANGE + 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setNotifyTypeExceptionLowerBound()
            throws IllegalArgumentException{
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE - 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setNotifyTypeExceptionUpperBound()
            throws IllegalArgumentException{
        SourceChangeStartNotification sourceChangeStartNotification =
                new SourceChangeStartNotification();
        sourceChangeStartNotification.setNotifyType(
                SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE + 1);
    }
}