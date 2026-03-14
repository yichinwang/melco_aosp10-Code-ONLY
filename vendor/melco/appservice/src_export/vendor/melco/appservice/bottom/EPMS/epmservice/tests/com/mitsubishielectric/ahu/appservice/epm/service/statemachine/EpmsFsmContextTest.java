/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EpmsFsmContextTest {
    private EpmsFsmContext mEpmsFsmContext;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mEpmsFsmContext = new EpmsFsmContext();
    }

    @Test
    public void getUpdating() {
        assertFalse(mEpmsFsmContext.getUpdating());
    }

    @Test
    public void setUpdating() {
        mEpmsFsmContext.setUpdating(true);
        assertTrue(mEpmsFsmContext.getUpdating());
    }

    @Test
    public void getHwResetRequested() {
        assertFalse(mEpmsFsmContext.getHwResetRequested());
    }

    @Test
    public void setHwResetRequested() {
        mEpmsFsmContext.setHwResetRequested(true);
        assertTrue(mEpmsFsmContext.getHwResetRequested());
    }

    @Test
    public void isGetStatusSupported() {
        assertFalse(mEpmsFsmContext.isGetStatusSupported());
    }

    @Test
    public void setGetSupportedFlag() {
        mEpmsFsmContext.setGetSupportedFlag(true);
        assertTrue(mEpmsFsmContext.isGetStatusSupported());
    }

    @Test
    public void startupResult() {
        final EStartupResult result = EStartupResult.NO_ERROR_NORMAL_OPERATION;
        mEpmsFsmContext.setStartupResult(result);
        assertEquals(mEpmsFsmContext.getStartupResult(), result);
    }
}
