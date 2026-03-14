/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.saver;

import static android.content.Context.MODE_PRIVATE;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

@PrepareForTest({
        AppManagerSaver.class,
        Context.class,
        SharedPreferences.class,
        SharedPreferences.Editor.class,
        MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class AppManagerSaverTest {

    class AppManagerSaverExtender extends AppManagerSaver {

        public AppManagerSaverExtender(Context context, String fileName) {
            super(context, fileName);
        }

    }

    private static final String FILE_NAME = "FILE_NAME";

    private static final String KEY_NAME = "KEY_NAME";

    private static final String STRING_VALUE = "STRING_VALUE";

    private static final int INT_VALUE = Integer.MAX_VALUE;

    private static final long LONG_VALUE = Long.MAX_VALUE;

    private static final float FLOAT_VALUE = Float.MAX_VALUE;

    private static final float ZERO_DELTA = 0.0F;

    private static final boolean BOOLEAN_VALUE = Boolean.TRUE;

    private static final float[] FLOAT_DATA = {FLOAT_VALUE, FLOAT_VALUE, FLOAT_VALUE};

    private static final float[] EMPTY_FLOAT_DATA = {};

    private static final int[] INT_DATA = {INT_VALUE, INT_VALUE, INT_VALUE};

    private static final int[] EMPTY_INT_DATA = {};

    private static final String[] KEYS = {KEY_NAME, KEY_NAME, KEY_NAME};

    private static final String[] OTHER_KEYS = {KEY_NAME, KEY_NAME};

    private static final String[] EMPTY_KEYS = {};

    @Mock Context mContextMock;

    @Mock SharedPreferences mPrefsMock;

    @Mock SharedPreferences.Editor mEditorMock;

    private AppManagerSaver mSaver;

    @Before
    public void before() {
        mockStatic(MLog.class);

        when(mContextMock.getSharedPreferences(FILE_NAME, MODE_PRIVATE)).thenReturn(mPrefsMock);

        mSaver = new AppManagerSaverExtender(mContextMock, FILE_NAME);
    }

    @Test
    public void REF_29511_UT_001_saveString() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.putString(anyString(), anyString())).thenReturn(mEditorMock);

        mSaver.saveString(KEY_NAME, STRING_VALUE);

        verify(mEditorMock).putString(KEY_NAME, STRING_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_002_getString() {
        when(mPrefsMock.getString(KEY_NAME, STRING_VALUE)).thenReturn(STRING_VALUE);

        assertEquals(STRING_VALUE, mSaver.getString(KEY_NAME, STRING_VALUE));
    }

    @Test
    public void REF_29511_UT_003_saveLong() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.putLong(anyString(), anyLong())).thenReturn(mEditorMock);

        mSaver.saveLong(KEY_NAME, LONG_VALUE);

        verify(mEditorMock).putLong(KEY_NAME, LONG_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_004_getLong() {
        when(mPrefsMock.getLong(KEY_NAME, LONG_VALUE)).thenReturn(LONG_VALUE);

        assertEquals(LONG_VALUE, mSaver.getLong(KEY_NAME, LONG_VALUE));
    }

    @Test
    public void REF_29511_UT_005_saveInt() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.putInt(anyString(), anyInt())).thenReturn(mEditorMock);

        mSaver.saveInt(KEY_NAME, INT_VALUE);

        verify(mEditorMock).putInt(KEY_NAME, INT_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_006_getInt() {
        when(mPrefsMock.getInt(KEY_NAME, INT_VALUE)).thenReturn(INT_VALUE);

        assertEquals(INT_VALUE, mSaver.getInt(KEY_NAME, INT_VALUE));
    }

    @Test
    public void REF_29511_UT_007_saveFloat() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.putFloat(anyString(), anyFloat())).thenReturn(mEditorMock);

        mSaver.saveFloat(KEY_NAME, FLOAT_VALUE);

        verify(mEditorMock).putFloat(KEY_NAME, FLOAT_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_008_getFloat() {
        when(mPrefsMock.getFloat(KEY_NAME, FLOAT_VALUE)).thenReturn(FLOAT_VALUE);

        assertEquals(FLOAT_VALUE, mSaver.getFloat(KEY_NAME, FLOAT_VALUE), ZERO_DELTA);
    }

    @Test
    public void REF_29511_UT_009_saveFloatData() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveFloatData(KEYS, FLOAT_DATA);

        verify(mEditorMock, times(FLOAT_DATA.length)).putFloat(KEY_NAME, FLOAT_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_010_saveFloatData_empty_keys() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveFloatData(EMPTY_KEYS, FLOAT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_011_saveFloatData_empty_values() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveFloatData(KEYS, EMPTY_FLOAT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_012_saveFloatData_empty_values_empty_data() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveFloatData(EMPTY_KEYS, EMPTY_FLOAT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_013_saveFloatData_different_lengths() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveFloatData(OTHER_KEYS, FLOAT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_014_saveIntData() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveIntData(KEYS, INT_DATA);

        verify(mEditorMock, times(INT_DATA.length)).putInt(KEY_NAME, INT_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_015_saveIntData_empty_keys() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveIntData(EMPTY_KEYS, INT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_016_saveIntData_empty_values() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveIntData(KEYS, EMPTY_INT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_017_saveIntData_empty_values_empty_data() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveIntData(EMPTY_KEYS, EMPTY_INT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_018_saveIntData_different_lengths() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);

        mSaver.saveIntData(OTHER_KEYS, INT_DATA);

        verifyNoInteractions(mEditorMock);
    }

    @Test
    public void REF_29511_UT_019_saveBoolean() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.putBoolean(anyString(), anyBoolean())).thenReturn(mEditorMock);

        mSaver.saveBoolean(KEY_NAME, BOOLEAN_VALUE);

        verify(mEditorMock).putBoolean(KEY_NAME, BOOLEAN_VALUE);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_020_getBoolean() {
        when(mPrefsMock.getBoolean(KEY_NAME, BOOLEAN_VALUE)).thenReturn(BOOLEAN_VALUE);

        assertEquals(BOOLEAN_VALUE, mSaver.getBoolean(KEY_NAME, BOOLEAN_VALUE));
    }

    @Test
    public void REF_29511_UT_021_removeValue() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        when(mEditorMock.remove(anyString())).thenReturn(mEditorMock);

        mSaver.removeValue(KEY_NAME);

        verify(mEditorMock).remove(KEY_NAME);
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_022_contains() {
        when(mPrefsMock.contains(KEY_NAME)).thenReturn(BOOLEAN_VALUE);

        assertEquals(BOOLEAN_VALUE, mSaver.contains(KEY_NAME));
    }

    @Test
    public void REF_29511_UT_023_clear() {
        when(mPrefsMock.edit()).thenReturn(mEditorMock);
        doReturn(mEditorMock).when(mEditorMock).clear();

        mSaver.clear();

        verify(mEditorMock).clear();
        verify(mEditorMock).apply();
    }

    @Test
    public void REF_29511_UT_024_getAll() {
        Map<String, Object> expected = new HashMap<String, Object>();
        when(mPrefsMock.getAll()).then(inv -> { return expected; });

        assertEquals(expected, mSaver.getAll());
    }

    @Test
    public void REF_29511_UT_025_getAll_nulled_return_from_prefs() {
        when(mPrefsMock.getAll()).then(inv -> { return null; });

        assertNull(mSaver.getAll());
    }

}
