/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SharedPreferencesAdapterTest {
    private static final String PREFERENCE_FILE_KEY =
            "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.PREFERENCE_FILE";
    private static final String TEST_KEY = "key";
    private static final int TEST_INT = 0;
    private static final int PREFERENCES_DEFAULT_VALUE = -1;

    @Mock private Context mContextMock;

    @Mock private SharedPreferences mSharedPreferencesMock;

    @Mock private SharedPreferences.Editor mSharedPrefEditorMock;

    private SharedPreferencesAdapter mSharedPreferencesAdapter;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        when(mContextMock.getSharedPreferences(PREFERENCE_FILE_KEY, Context.MODE_PRIVATE))
                .thenReturn(mSharedPreferencesMock);
        when(mSharedPreferencesMock.getInt(TEST_KEY, PREFERENCES_DEFAULT_VALUE))
                .thenReturn(TEST_INT);
        when(mSharedPreferencesMock.edit()).thenReturn(mSharedPrefEditorMock);
        when(mSharedPrefEditorMock.commit()).thenReturn(true);
        mSharedPreferencesAdapter = new SharedPreferencesAdapter(mContextMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void instantiate_NullContext() {
        new SharedPreferencesAdapter(null);
    }

    @Test
    public void putInt() {
        mSharedPreferencesAdapter.putInt(TEST_KEY, TEST_INT);

        verify(mSharedPrefEditorMock).putInt(TEST_KEY, TEST_INT);
        verify(mSharedPrefEditorMock).commit();
    }

    @Test(expected = PersistentStorageException.class)
    public void putInt_CommitFail() {
        when(mSharedPrefEditorMock.commit()).thenReturn(false);

        mSharedPreferencesAdapter.putInt(TEST_KEY, TEST_INT);
    }

    @Test
    public void getInt() {
        assertEquals(
                TEST_INT, mSharedPreferencesAdapter.getInt(TEST_KEY, PREFERENCES_DEFAULT_VALUE));
    }

    @Test(expected = PersistentStorageException.class)
    public void getInt_StorageException() {
        when(mSharedPreferencesMock.getInt(TEST_KEY, PREFERENCES_DEFAULT_VALUE))
                .thenThrow(ClassCastException.class);

        mSharedPreferencesAdapter.getInt(TEST_KEY, PREFERENCES_DEFAULT_VALUE);
    }
}
