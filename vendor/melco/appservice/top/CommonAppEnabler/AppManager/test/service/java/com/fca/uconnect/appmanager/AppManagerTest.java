/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.appmanager;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class AppManagerTest {

    @Test
    public void REF_8354_UT_001_AppManager_constructor() {
        assertNotNull(new AppManager());
    }

    @Test
    public void REF_8354_UT_002_AppManager_Permission_constructor() {
        assertNotNull(new AppManager.Permission());
    }
}
