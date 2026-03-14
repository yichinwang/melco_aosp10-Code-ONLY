/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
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

import java.util.HashMap;

@PrepareForTest(InstallerSaver.class)
@RunWith(PowerMockRunner.class)
public final class InstallerSaverTest {

    private static final String PACKAGE = "PACKAGE";

    private static final String HASH_ARRAY = "HASH_ARRAY";

    private InstallerSaver mSaver;

    @Before
    public void before() {
        mSaver = spy(new InstallerSaver(mock(Context.class)));
    }

    @Test
    public void REF_29586_UT_001_saveApplication() {
        AppManagerSaverSuppressor.suppressSaveString();

        mSaver.saveApplication(PACKAGE, HASH_ARRAY);

        verify(mSaver).saveString(PACKAGE, HASH_ARRAY);
    }

    @Test
    public void REF_29586_UT_002_getApplicationHash() {
        AppManagerSaverSuppressor.suppressGetString();
        when(mSaver.getString(PACKAGE, null)).thenReturn(HASH_ARRAY);

        assertEquals(HASH_ARRAY, mSaver.getApplicationHash(PACKAGE));
    }

    @Test
    public void REF_29586_UT_003_removeApplication() {
        AppManagerSaverSuppressor.suppressRemoveValue();

        mSaver.removeApplication(PACKAGE);

        verify(mSaver).removeValue(PACKAGE);
    }

    @Test
    public void REF_29586_UT_004_removeAllApplications() {
        AppManagerSaverSuppressor.suppressClear();

        mSaver.removeAllApplications();

        verify(mSaver).clear();
    }

    @Test
    public void REF_29586_UT_005_getAllInstalledAplication() {
        HashMap<String, String> expected = new HashMap<String, String>() {{
            put(PACKAGE, HASH_ARRAY);
        }};
        AppManagerSaverSuppressor.suppressGetAll();
        when(mSaver.getAll()).then(inv -> { return expected; });

        assertEquals(expected, mSaver.getAllInstalledAplication());
    }

    @Test
    public void REF_29586_UT_006_isAppInstalled_false() {
        AppManagerSaverSuppressor.suppressContains();
        when(mSaver.contains(PACKAGE)).thenReturn(false);

        assertFalse(mSaver.isAppInstalled(PACKAGE));
    }

    @Test
    public void REF_29586_UT_007_isAppInstalled_true() {
        AppManagerSaverSuppressor.suppressContains();
        when(mSaver.contains(PACKAGE)).thenReturn(true);

        assertTrue(mSaver.isAppInstalled(PACKAGE));
    }

}
