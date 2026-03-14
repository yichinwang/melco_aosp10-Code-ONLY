/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VolumeChangeIgnoringResponseTest.class, CpuCommand.class})

public class VolumeChangeIgnoringResponseTest {

    private CpuCommand mCommand = null;

    @Before
    public void init(){
        mCommand = new CpuCommand();
        mCommand.cmd = VCpuCommands.CMD_AUDIO;
        mCommand.subCmd = VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION;
        mCommand.data = new byte[]{
                VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                VolumeChangeIgnoringResponse.IGNORE_STATE_ON
        };
    }

    @Test
    public void MRL_2547_UT_001_test_setVolumeChangeIgnoring(){
        mCommand.data[1] = VolumeChangeIgnoringResponse.IGNORE_STATE_ON;
        VolumeChangeIgnoringResponse instanceOn = new VolumeChangeIgnoringResponse(mCommand);
        assertEquals(VolumeChangeIgnoringResponse.IGNORE_STATE_ON,
                instanceOn.getVolumeChangeIgnoringState());
        assertEquals(VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                instanceOn.getVolumeChangeVolumeGroup());
    }

    @Test
    public void MRL_2547_UT_002_test_setVolumeChangeIgnoring() {
        mCommand.data[1] = VolumeChangeIgnoringResponse.IGNORE_STATE_OFF;
        VolumeChangeIgnoringResponse instanceOff = new VolumeChangeIgnoringResponse(mCommand);
        assertEquals(VolumeChangeIgnoringResponse.IGNORE_STATE_OFF,
                instanceOff.getVolumeChangeIgnoringState());
        assertEquals(VolumeChangeIgnoringResponse.VOLUME_GROUP_ENTERTAINMENT,
                instanceOff.getVolumeChangeVolumeGroup());
    }

    @Test
    public void MRL_2547_UT_003_test_setVolumeChangeIgnoringException()
            throws IllegalArgumentException{
        mCommand.data[1] = TestConstants.ILLEGAL_VALUE_1;
        VolumeChangeIgnoringResponse response = new VolumeChangeIgnoringResponse(mCommand);
        Assert.assertTrue(response.isInvalidCommand());
    }

    @Test
    public void MRL_2547_UT_004_test_setVolumeChangeIgnoringException()
            throws IllegalArgumentException{
        mCommand.data[0] = TestConstants.ILLEGAL_VALUE_1;
        VolumeChangeIgnoringResponse response = new VolumeChangeIgnoringResponse(mCommand);
        Assert.assertTrue(response.isInvalidCommand());
    }
}
