/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;


import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.audiomanagement.TestConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VrBlowerSettingRequestTest {

    @Test
    public void MRL_72956_UT_001_getSetStatus() {
        VrBlowerSettingRequest request = new VrBlowerSettingRequest(
                VrBlowerSettingRequest.STATUS_NOT_ACTIVE);
        assertEquals(VrBlowerSettingRequest.STATUS_NOT_ACTIVE, request.getStatus());
        request = new VrBlowerSettingRequest(
                VrBlowerSettingRequest.STATUS_ACTIVE);
        assertEquals(VrBlowerSettingRequest.STATUS_ACTIVE, request.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void MRL_72956_UT_002_setStatusIllegalArgumentException() {
        VrBlowerSettingRequest request = new VrBlowerSettingRequest(TestConstants.ILLEGAL_VALUE_1);
    }
}