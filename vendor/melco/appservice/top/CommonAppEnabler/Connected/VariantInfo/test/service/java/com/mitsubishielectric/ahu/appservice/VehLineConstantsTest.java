/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import static org.junit.Assert.assertNotNull;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.VehLineConstants;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VehLineConstantsTest {

    @Test
    public void REF_8406_UT_001_VehLineConstants_constructor() {
        assertNotNull(new VehLineConstants());
    }
}
