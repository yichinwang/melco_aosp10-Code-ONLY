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

import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
    ERestoreCause.class,
    RestoreApplicationSaver.class})
@RunWith(PowerMockRunner.class)
public final class RestoreApplicationSaverTest {

    /**
     * A copy of the
     * {@link com.fca.uconnectservice.saver.RestoreApplicationSaver#ATTRIBUTE_DRM_SAVED}
     */
    private final static String ATTRIBUTE_DRM_SAVED = "HASH";

    /**
     * A copy of the
     * {@link com.fca.uconnectservice.saver.RestoreApplicationSaver#ATTRIBUTE_DRM_PROPERTIES_SAVED}
     */
    private final static String ATTRIBUTE_DRM_PROPERTIES_SAVED = "PROPERTIES_HASH";

    /**
     * A copy of the
     * {@link com.fca.uconnectservice.saver.RestoreApplicationSaver#ATTRIBUTE_RESTORE_CAUSE}
     */
    private final static String ATTRIBUTE_RESTORE_CAUSE = "RESTORE_CAUSE";

    /**
     * A copy of the
     * {@link com.fca.uconnectservice.saver.RestoreApplicationSaver#ATTRIBUTE_CONFIG_UPDATED_VALUE}
     */
    private final static String ATTRIBUTE_CONFIG_UPDATED_VALUE = "CONFIG_UPDATED_VALUE";

    /**
     * A copy of the
     * {@link com.fca.uconnectservice.saver.RestoreApplicationSaver#ATTRIBUTE_DRM_UPDATED_VALUE}
     */
    private final static String ATTRIBUTE_DRM_UPDATED_VALUE = "DRM_UPDATED_VALUE";

    private static final String SOME_STRING_DATA = "SOME_STRING_DATA";

    private static final String DEF_GET_STRING_VALUE = "";

    private static final int ENUM_INT_VALUE = 42;

    @Mock ERestoreCause mERestoreCauseMock;

    private RestoreApplicationSaver mSaver;

    @Before
    public void before() {
        mSaver = spy(new RestoreApplicationSaver(mock(Context.class)));
    }

    @Test
    public void REF_29590_UT_001_saveDrmHash() {
        AppManagerSaverSuppressor.suppressSaveString();
        mSaver.saveDrmHash(SOME_STRING_DATA);

        verify(mSaver).saveString(ATTRIBUTE_DRM_SAVED, SOME_STRING_DATA);
    }

    @Test
    public void REF_29590_UT_002_loadDrmHash() {
        AppManagerSaverSuppressor.suppressGetString();
        when(mSaver.getString(ATTRIBUTE_DRM_SAVED, DEF_GET_STRING_VALUE))
                .thenReturn(SOME_STRING_DATA);

        assertEquals(SOME_STRING_DATA, mSaver.loadDrmHash());
    }

    @Test
    public void REF_29590_UT_003_saveDrmPropertiesHash() {
        AppManagerSaverSuppressor.suppressSaveString();
        mSaver.saveDrmPropertiesHash(SOME_STRING_DATA);

        verify(mSaver).saveString(ATTRIBUTE_DRM_PROPERTIES_SAVED, SOME_STRING_DATA);
    }

    @Test
    public void REF_29590_UT_004_loadDrmPropertiesHash() {
        AppManagerSaverSuppressor.suppressGetString();
        when(mSaver.getString(ATTRIBUTE_DRM_PROPERTIES_SAVED, DEF_GET_STRING_VALUE))
                .thenReturn(SOME_STRING_DATA);

        assertEquals(SOME_STRING_DATA, mSaver.loadDrmPropertiesHash());
    }

    @Test
    public void REF_29590_UT_005_saveRestoreCause() {
        AppManagerSaverSuppressor.suppressSaveInt();
        setupRestoreCauseEnum();
        mSaver.saveRestoreCause(mERestoreCauseMock);

        verify(mSaver).saveInt(ATTRIBUTE_RESTORE_CAUSE, ENUM_INT_VALUE);
    }

    @Test
    public void REF_29590_UT_006_getLastRestoreCause() {
        AppManagerSaverSuppressor.suppressGetInt();
        setupRestoreCauseEnum();
        when(mSaver.getInt(ATTRIBUTE_RESTORE_CAUSE, ERestoreCause.NONE.toValue()))
                .thenReturn(ENUM_INT_VALUE);

        assertEquals(mERestoreCauseMock, mSaver.getLastRestoreCause());
    }

    @Test
    public void REF_29590_UT_007_saveConfigUpdated_false() {
        AppManagerSaverSuppressor.suppressSaveBoolean();
        mSaver.saveConfigUpdated(false);

        verify(mSaver).saveBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, false);
    }

    @Test
    public void REF_29590_UT_008_saveConfigUpdated_true() {
        AppManagerSaverSuppressor.suppressSaveBoolean();
        mSaver.saveConfigUpdated(true);

        verify(mSaver).saveBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, true);
    }

    @Test
    public void REF_29590_UT_009_getConfigUpdated_false() {
        AppManagerSaverSuppressor.suppressGetBoolean();
        when(mSaver.getBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, false)).thenReturn(false);

        assertFalse(mSaver.getConfigUpdated());
    }

    @Test
    public void REF_29590_UT_010_getConfigUpdated_true() {
        AppManagerSaverSuppressor.suppressGetBoolean();
        when(mSaver.getBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, false)).thenReturn(true);

        assertTrue(mSaver.getConfigUpdated());
    }

    @Test
    public void REF_29590_UT_011_saveDrmUpdated_false() {
        AppManagerSaverSuppressor.suppressSaveBoolean();
        mSaver.saveDrmUpdated(false);

        verify(mSaver).saveBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, false);
    }

    @Test
    public void REF_29590_UT_012_saveDrmUpdated_true() {
        AppManagerSaverSuppressor.suppressSaveBoolean();
        mSaver.saveDrmUpdated(true);

        verify(mSaver).saveBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, true);
    }

    @Test
    public void REF_29590_UT_013_getDrmUpdated_false() {
        AppManagerSaverSuppressor.suppressGetBoolean();
        when(mSaver.getBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, false)).thenReturn(false);

        assertFalse(mSaver.getDrmUpdated());
    }

    @Test
    public void REF_29590_UT_014_getDrmUpdated_true() {
        AppManagerSaverSuppressor.suppressGetBoolean();
        when(mSaver.getBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, false)).thenReturn(true);

        assertTrue(mSaver.getDrmUpdated());
    }

    @Test
    public void REF_29590_UT_015_resetRestoreProcessingData() {
        AppManagerSaverSuppressor.suppressSaveBoolean();
        mSaver.resetRestoreProcessingData();

        verify(mSaver).saveBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, false);
        verify(mSaver).saveBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, false);
    }

    private void setupRestoreCauseEnum() {
        PowerMockito.mockStatic(ERestoreCause.class);
        when(ERestoreCause.fromValue(ENUM_INT_VALUE)).thenReturn(mERestoreCauseMock);
        when(mERestoreCauseMock.toValue()).thenReturn(ENUM_INT_VALUE);
    }

}
