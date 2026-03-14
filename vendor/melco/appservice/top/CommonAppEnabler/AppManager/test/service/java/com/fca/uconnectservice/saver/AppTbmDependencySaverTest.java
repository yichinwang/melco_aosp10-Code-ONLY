/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static com.fca.uconnectservice.AppManagerConstants.TBM_PRESENT_FALSE_VAL;
import static com.fca.uconnectservice.AppManagerConstants.TBM_PRESENT_TRUE_VAL;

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

@PrepareForTest(AppTbmDependencySaver.class)
@RunWith(PowerMockRunner.class)
public final class AppTbmDependencySaverTest {

    private final static String PACKAGE_NAME = "PACKAGE_NAME";

    private final static boolean TBM_PRESENCE_NOT_NEEDED = false;

    private final static boolean TBM_PRESENCE_NEEDED = true;

    private AppTbmDependencySaver mSaver;

    @Before
    public void before() {
        mSaver = spy(new AppTbmDependencySaver(mock(Context.class)));
    }

    @Test
    public void REF_29569_UT_001_saveTbmPresenceStatusForApp_tbm_presence_not_needed() {
        AppManagerSaverSuppressor.suppressSaveInt();

        mSaver.saveTbmPresenceStatusForApp(PACKAGE_NAME, TBM_PRESENCE_NOT_NEEDED);

        verify(mSaver).saveInt(PACKAGE_NAME, TBM_PRESENT_FALSE_VAL);
    }

    @Test
    public void REF_29569_UT_002_saveTbmPresenceStatusForApp_tbm_presence_needed() {
        AppManagerSaverSuppressor.suppressSaveInt();

        mSaver.saveTbmPresenceStatusForApp(PACKAGE_NAME, TBM_PRESENCE_NEEDED);

        verify(mSaver).saveInt(PACKAGE_NAME, TBM_PRESENT_TRUE_VAL);
    }

    @Test
    public void REF_29569_UT_003_getTbmPresenceStatusForApp_false() {
        AppManagerSaverSuppressor.suppressGetInt();
        when(mSaver.getInt(PACKAGE_NAME, TBM_PRESENT_FALSE_VAL)).thenReturn(TBM_PRESENT_FALSE_VAL);

        assertEquals(TBM_PRESENCE_NOT_NEEDED, mSaver.getTbmPresenceStatusForApp(PACKAGE_NAME));
    }

    @Test
    public void REF_29569_UT_004_getTbmPresenceStatusForApp_true() {
        AppManagerSaverSuppressor.suppressGetInt();
        when(mSaver.getInt(PACKAGE_NAME, TBM_PRESENT_FALSE_VAL)).thenReturn(TBM_PRESENT_TRUE_VAL);

        assertEquals(TBM_PRESENCE_NEEDED, mSaver.getTbmPresenceStatusForApp(PACKAGE_NAME));
    }

    @Test
    public void REF_29569_UT_005_getTbmPresenceStatusForApp_saved_val_not_in_valid_range() {
        AppManagerSaverSuppressor.suppressGetInt();
        int[] testData = {-1, 0, Integer.MIN_VALUE, Integer.MAX_VALUE};
        when(mSaver.getInt(PACKAGE_NAME, TBM_PRESENT_FALSE_VAL))
                .thenReturn(testData[0], testData[1], testData[2], testData[3]);

        for (int i = 0; i < testData.length; ++i) {
            assertEquals(TBM_PRESENCE_NOT_NEEDED, mSaver.getTbmPresenceStatusForApp(PACKAGE_NAME));
        }
    }

}
