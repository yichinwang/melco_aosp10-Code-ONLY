/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(RtnSaver.class)
@RunWith(PowerMockRunner.class)
public final class RtnSaverTest {

    /** Copied from the {@link com.fca.uconnectservice.saver.RtnSaver#ATTRIBUTE_NAME} */
    private final static String ATTRIBUTE_NAME = "timeRtn";

    private final static long[] TEST_DATA = {Long.MIN_VALUE, -967436, 42, 0, 87725, Long.MAX_VALUE};

    private final static long DEF_VALUE = 0;

    private RtnSaver mSaver;

    @Before
    public void before() {
        mSaver = spy(new RtnSaver(mock(Context.class)));
    }

    @Test
    public void REF_29592_UT_001_saveRtnTime() {
        AppManagerSaverSuppressor.suppressSaveLong();
        for (long value : TEST_DATA) {
            mSaver.saveRtnTime(value);
            verify(mSaver).saveLong(ATTRIBUTE_NAME, value);
        }
    }

    @Test
    public void REF_29592_UT_002_loadRtnTime() {
        AppManagerSaverSuppressor.suppressGetLong();
        when(mSaver.getLong(ATTRIBUTE_NAME, DEF_VALUE)).thenReturn(
                TEST_DATA[0], TEST_DATA[1], TEST_DATA[2], TEST_DATA[3], TEST_DATA[4], TEST_DATA[5]);

        for (long expected : TEST_DATA) {
            assertEquals(expected, mSaver.loadRtnTime());
        }
    }

}
