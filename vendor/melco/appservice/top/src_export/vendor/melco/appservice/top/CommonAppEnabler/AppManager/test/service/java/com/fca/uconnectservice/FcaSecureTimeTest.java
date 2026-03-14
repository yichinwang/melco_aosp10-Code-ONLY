/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;

@PrepareForTest({MLog.class, FcaSecureTime.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class FcaSecureTimeTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8355_UT_001_constructor() {
        assertNotNull(new FcaSecureTime());
    }

    @Test
    public void REF_8355_UT_002_getTimeMilli() throws Exception {
        final long time = 123;

        Date dateMock = mock(Date.class);
        whenNew(Date.class).withAnyArguments().thenReturn(dateMock);

        when(dateMock.getTime()).thenReturn(time);

        assertEquals(FcaSecureTime.getTimeMilli(), time);
    }

}
