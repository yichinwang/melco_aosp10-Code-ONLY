/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class AppManagerSaverDelayedTest {

    private static final String FILE_NAME = "file_name";
    private static final String KEY = "key";
    private static final String STRING_VALUE = "value";
    private static final String STRING_DEF_VALUE = "defValue";
    private static final long LONG_VALUE = 42L;
    private static final long LONG_DEF_VALUE = 0L;
    private static final int INT_VALUE = 42;
    private static final int INT_DEF_VALUE = 0;
    private static final float FLOAT_VALUE = 42.0F;
    private static final float FLOAT_DEF_VALUE = 0.0F;
    private static final float FLOAT_DELTA = 0.0F;

    private Context mContextMock;
    private SharedPreferences mPrefsMock;
    private SharedPreferences.Editor mEditorMock;
    private DelayedSaverExtender mSaver;

    class DelayedSaverExtender extends AppManagerSaverDelayed {

        public DelayedSaverExtender(Context ctx, String fileName) {
            super(ctx, fileName);
        }

    }

    private void verifyDelayed() {
        verify(mContextMock, times(1)).getSharedPreferences(FILE_NAME,
                Context.MODE_PRIVATE);
        verify(mEditorMock, never()).apply();
    }

    @Before
    public void setup() {
        mContextMock = mock(Context.class);
        mPrefsMock = mock(SharedPreferences.class);
        mEditorMock = mock(SharedPreferences.Editor.class);
        when(mContextMock.getSharedPreferences(FILE_NAME,
                Context.MODE_PRIVATE)).thenReturn(mPrefsMock);
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        mSaver = new DelayedSaverExtender(mContextMock, FILE_NAME);
    }

    @Test
    public void REF_30821_UT_001_constructor() {
        verify(mContextMock).getSharedPreferences(FILE_NAME,
                Context.MODE_PRIVATE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_002_saveString() {
        mSaver.saveString(KEY, STRING_VALUE);
        verify(mEditorMock).putString(KEY, STRING_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_003_getString() {
        when(mPrefsMock.getString(KEY, STRING_DEF_VALUE)).
                thenReturn(STRING_VALUE);
        assertEquals(mSaver.getString(KEY, STRING_DEF_VALUE),
                STRING_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_004_saveLong() {
        mSaver.saveLong(KEY, LONG_VALUE);
        verify(mEditorMock).putLong(KEY, LONG_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_005_getLong() {
        when(mPrefsMock.getLong(KEY, LONG_DEF_VALUE)).
                thenReturn(LONG_VALUE);
        assertEquals(mSaver.getLong(KEY, LONG_DEF_VALUE), LONG_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_006_saveInt() {
        mSaver.saveInt(KEY, INT_VALUE);
        verify(mEditorMock).putInt(KEY, INT_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_007_getInt() {
        when(mPrefsMock.getInt(KEY, INT_DEF_VALUE)).
                thenReturn(INT_VALUE);
        assertEquals(mSaver.getInt(KEY, INT_DEF_VALUE), INT_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_008_saveFloat() {
        mSaver.saveFloat(KEY, FLOAT_VALUE);
        verify(mEditorMock).putFloat(KEY, FLOAT_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_009_getFloat() {
        when(mPrefsMock.getFloat(KEY, FLOAT_DEF_VALUE)).
                thenReturn(FLOAT_VALUE);
        assertEquals(mSaver.getFloat(KEY, FLOAT_DEF_VALUE),
                FLOAT_VALUE, FLOAT_DELTA);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_010_saveIntData() {
        String[] keys = new String[] {KEY, KEY, KEY};
        int[] values = new int[] {INT_VALUE, INT_VALUE, INT_VALUE};
        mSaver.saveIntData(keys, values);
        verify(mEditorMock, times(3)).putInt(KEY, INT_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_011_saveFloatData() {
        String[] keys = new String[] {KEY, KEY, KEY};
        float[] values =
                new float[] {FLOAT_VALUE, FLOAT_VALUE, FLOAT_VALUE};
        mSaver.saveFloatData(keys, values);
        verify(mEditorMock, times(3)).putFloat(KEY, FLOAT_VALUE);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_012_removeValue() {
        mSaver.removeValue(KEY);
        verify(mEditorMock).remove(KEY);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_013_contains() {
        when(mPrefsMock.contains(KEY)).thenReturn(false);
        assertFalse(mSaver.contains(KEY));
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_014_getAll() {
        when(mPrefsMock.getAll()).thenReturn(null);
        assertEquals(mSaver.getAll(), null);
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_015_clear() {
        mSaver.clear();
        verify(mEditorMock).clear();
        verifyDelayed();
    }

    @Test
    public void REF_30821_UT_016_apply() {
        mSaver.apply();
        verify(mEditorMock).apply();
        verify(mContextMock, times(1)).getSharedPreferences(FILE_NAME,
                Context.MODE_PRIVATE);
    }

    @Test
    public void REF_30821_UT_017_saveIntData_wrongValuesCount() {
        String[] keys = new String[] {KEY, KEY, KEY};
        int[] values = new int[] {INT_VALUE, INT_VALUE};
        mSaver.saveIntData(keys, values);
        verify(mEditorMock, never()).putInt(anyString(), anyInt());
    }

    @Test
    public void REF_30821_UT_018_saveIntData_wrongKeysCount() {
        String[] keys = new String[] {KEY, KEY, KEY, KEY, KEY, KEY};
        int[] values = new int[] {INT_VALUE, INT_VALUE};
        mSaver.saveIntData(keys, values);
        verify(mEditorMock, never()).putInt(anyString(), anyInt());
    }

    @Test
    public void REF_30821_UT_019_saveFloatData_wrongValuesCount() {
        String[] keys = new String[] {KEY, KEY, KEY};
        float[] values = new float[] {FLOAT_VALUE, FLOAT_VALUE};
        mSaver.saveFloatData(keys, values);
        verify(mEditorMock, never()).putFloat(anyString(), anyFloat());
    }

    @Test
    public void REF_30821_UT_020_saveFloatData_wrongKeysCount() {
        String[] keys = new String[] {KEY, KEY, KEY, KEY, KEY, KEY};
        float[] values = new float[] {FLOAT_VALUE, FLOAT_VALUE};
        mSaver.saveFloatData(keys, values);
        verify(mEditorMock, never()).putFloat(anyString(), anyFloat());
    }

}
