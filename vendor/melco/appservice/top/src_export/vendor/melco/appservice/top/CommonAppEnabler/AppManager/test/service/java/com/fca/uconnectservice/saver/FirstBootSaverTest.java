/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(FirstBootSaver.class)
@RunWith(PowerMockRunner.class)
public final class FirstBootSaverTest {

    private final static String ATTRIBUTE_NAME = "FIRST_BOOT";

    private final static long FIRST_BOOT_COMPLETED = 1;

    private final static long FIRST_BOOT_NOT_COMPLETED = 0;

    private FirstBootSaver mSaver;

    @Before
    public void before() {
        mSaver = Mockito.spy(new FirstBootSaver(Mockito.mock(Context.class)));
    }

    @Test
    public void REF_29584_UT_001_saveFirstBoot() {
        AppManagerSaverSuppressor.suppressSaveLong();

        mSaver.saveFirstBoot();

        verify(mSaver).saveLong(ATTRIBUTE_NAME, FIRST_BOOT_COMPLETED);
    }

    @Test
    public void REF_29584_UT_002_isFirstBoot_true() {
        AppManagerSaverSuppressor.suppressGetLong();
        when(mSaver.getLong(ATTRIBUTE_NAME, FIRST_BOOT_NOT_COMPLETED))
                .thenReturn(FIRST_BOOT_NOT_COMPLETED);

        assertTrue(mSaver.isFirstBoot());
    }

    @Test
    public void REF_29584_UT_003_isFirstBoot_false() {
        AppManagerSaverSuppressor.suppressGetLong();
        when(mSaver.getLong(ATTRIBUTE_NAME, FIRST_BOOT_NOT_COMPLETED))
                .thenReturn(FIRST_BOOT_COMPLETED);

        assertFalse(mSaver.isFirstBoot());
    }

    @Test
    public void REF_29584_UT_004_isFirstBoot_true_set_of_values() {
        long[] testData = {Long.MIN_VALUE, 42, 5959587, Long.MAX_VALUE};
        AppManagerSaverSuppressor.suppressGetLong();
        when(mSaver.getLong(ATTRIBUTE_NAME, FIRST_BOOT_NOT_COMPLETED))
                .thenReturn(testData[0], testData[1], testData[2], testData[3]);

        for (int i = 0; i < testData.length; ++i) {
            assertTrue(mSaver.isFirstBoot());
        }
    }

    @Test
    public void REF_29584_UT_005_clearData() {
        AppManagerSaverSuppressor.suppressClear();

        mSaver.clearData();

        verify(mSaver).clear();
    }

}
