/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.fca.uconnectservice.log;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ConstTest {

    @Test
    public void REF_30222_UT_001_constructor() {
        assertNotNull(new Const());
    }

}
