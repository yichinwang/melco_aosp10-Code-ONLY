package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PersistentStoreTest {
    @Mock private Context mockContext;
    @Mock private SharedPreferences mockPrefs;
    @Mock private SharedPreferences.Editor mockEditor;

    private PersistentStore mPersistentStore;

    @Test
    public void preferencesUsb() {
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_USB);
        final String PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.google.USB_UPDATE_PREFS";
        verify(mockContext).getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Test
    public void preferencesWifi() {
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        final String PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.WIFI_UPDATE_PREFS";
        verify(mockContext).getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Test
    public void preferencesTBMWifi() {
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_TBM_WIFI);
        final String PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.TBM_WIFI_UPDATE_PREFS";
        verify(mockContext).getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Test
    public void preferencesModeName() {
        final String PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.google.USB_UPDATE_PREFS";
        final int PREFERENCES_MODE = Context.MODE_PRIVATE;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        mPersistentStore = new PersistentStore(mockContext, PREFERENCES_NAME, PREFERENCES_MODE);
        verify(mockContext).getSharedPreferences(PREFERENCES_NAME, PREFERENCES_MODE);
    }

    @Test
    public void readInt() {
        final String givenKey = "key";
        int givenInitialValue = 100;
        int expectedValue = 101;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.getInt(anyString(), anyInt())).thenReturn(expectedValue);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        int value = mPersistentStore.readInt(givenKey, givenInitialValue);

        verify(mockPrefs).getInt(anyString(), anyInt());
        assertEquals(expectedValue, value);
    }

    @Test
    public void readLong() {
        final String givenKey = "key";
        long givenInitialValue = 100;
        long expectedValue = 101;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.getLong(anyString(), anyLong())).thenReturn(expectedValue);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        long value = mPersistentStore.readLong(givenKey, givenInitialValue);

        verify(mockPrefs).getLong(anyString(), anyLong());
        assertEquals(expectedValue, value);
    }

    @Test
    public void readBoolean() {
        final String givenKey = "key";
        final boolean givenInitialValue = false;
        final boolean expectedValue = true;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.getBoolean(anyString(), eq(givenInitialValue))).thenReturn(expectedValue);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        Boolean value = mPersistentStore.readBoolean(givenKey, givenInitialValue);
        verify(mockPrefs).getBoolean(anyString(), eq(givenInitialValue));
        assertEquals(expectedValue, value);
    }

    @Test
    public void readString() {
        final String givenKey = "key";
        final String givenInitialValue = "foo";
        final String expectedValue = "bar";
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.getString(anyString(), eq(givenInitialValue))).thenReturn(expectedValue);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        String value = mPersistentStore.readString(givenKey, givenInitialValue);
        verify(mockPrefs).getString(anyString(), eq(givenInitialValue));
        assertEquals(expectedValue, value);
    }

    @Test
    public void writeInt() {
        final String givenKey = "Key";
        int expectedValue = 101;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        mPersistentStore.writeInt(givenKey, expectedValue);
        verify(mockEditor).putInt(anyString(), eq(expectedValue));
        verify(mockEditor).commit();
    }

    @Test
    public void writeLong() {
        final String givenKey = "Key";
        long expectedValue = Long.MAX_VALUE;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.putLong(anyString(), anyLong())).thenReturn(mockEditor);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        mPersistentStore.writeLong(givenKey, expectedValue);
        verify(mockEditor).putLong(anyString(), eq(expectedValue));
        verify(mockEditor).commit();
    }

    @Test
    public void writeString() {
        final String givenKey = "Key";
        final String expectedValue = "Some what's new!";
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        mPersistentStore.writeString(givenKey, expectedValue);
        verify(mockEditor).putString(anyString(), eq(expectedValue));
        verify(mockEditor).commit();
    }

    @Test
    public void remove() {
        final String givenKey = "Key";
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.remove(anyString())).thenReturn(mockEditor);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        mPersistentStore.remove(givenKey);
        verify(mockEditor).remove(eq(givenKey));
        verify(mockEditor).commit();
    }

    @Test
    public void writeBoolean() {
        final String givenKey = "Key";
        final boolean expectedValue = true;
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        when(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor);
        mPersistentStore = new PersistentStore(mockContext, UpdateType.TYPE_WIFI);
        mPersistentStore.writeBoolean(givenKey, expectedValue);
        verify(mockEditor).putBoolean(anyString(), eq(expectedValue));
        verify(mockEditor).commit();
    }
}
