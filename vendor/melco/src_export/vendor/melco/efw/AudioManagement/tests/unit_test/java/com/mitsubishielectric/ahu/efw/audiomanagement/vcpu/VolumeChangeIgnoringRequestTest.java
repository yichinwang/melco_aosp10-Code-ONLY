/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VolumeChangeIgnoringRequest.class})
public class VolumeChangeIgnoringRequestTest {

    @Test
    public void MRL_2547_UT_001_test_VolumeChangeIgnoringRequest_1() {
        VolumeChangeIgnoringRequest instance =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF,
                        VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT);

        int result = instance.getIntertainmentMuteState();
        assertEquals(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF, result);
    }

    @Test
    public void MRL_2547_UT_001_test_VolumeChangeIgnoringRequest_2() {
        VolumeChangeIgnoringRequest instance =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_ON,
                        VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT);

        int result = instance.getIntertainmentMuteState();
        assertEquals(VolumeChangeIgnoringRequest.IGNORE_STATE_ON, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_003_test_setVolumeChangeIgnoringIllegalVolumeGroupEntertainmentException()
            throws IllegalArgumentException {
        VolumeChangeIgnoringRequest instance =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF,
                        VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT);
        instance.setVolumeChangeIgnoring(TestConstants.ILLEGAL_VALUE_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_2547_UT_004_test_setVolumeGroupIllegalMuteStateException()
            throws IllegalArgumentException {
        VolumeChangeIgnoringRequest instance =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF,
                        VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT);
        instance.setVolumeGroup(TestConstants.ILLEGAL_VALUE_1);
    }
}