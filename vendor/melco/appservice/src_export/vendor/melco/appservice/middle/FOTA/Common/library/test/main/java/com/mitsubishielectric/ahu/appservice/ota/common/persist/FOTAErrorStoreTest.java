/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FOTAErrorStoreTest {
    @Mock private PersistentStore mockPersistentStore;
    private static final String NEEDED_KEY = "fota_error_code";
    private final int NEEDED_INITIAL_VALUE = 0; // Error.ERROR_OK

    private FOTAErrorStore mFOTAErrorStore;

    @Before
    public void setUp() {
        mFOTAErrorStore = new FOTAErrorStore(mockPersistentStore);
    }

    @Test
    public void save() {
        final int expectedValue = 123;
        when(mockPersistentStore.writeInt(anyString(), anyInt())).thenReturn(true);
        mFOTAErrorStore.save(expectedValue);
        verify(mockPersistentStore).writeInt(NEEDED_KEY, expectedValue);
    }

    @Test
    public void get() {
        final int expectedValue = 123;
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(expectedValue);
        assertEquals(mFOTAErrorStore.get(), expectedValue);
        verify(mockPersistentStore).readInt(NEEDED_KEY, NEEDED_INITIAL_VALUE);
    }

    @Test
    public void clear() {
        when(mockPersistentStore.remove(anyString())).thenReturn(true);
        mFOTAErrorStore.clear();
        verify(mockPersistentStore).remove(NEEDED_KEY);
    }

    @Test
    public void isErrorStoredTrue() {
        final boolean expectedValue = true;
        final int neededValue = 123;
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(neededValue);
        assertEquals(mFOTAErrorStore.isErrorStored(), expectedValue);
    }

    @Test
    public void isErrorStoredFalse() {
        final boolean expectedValue = false;
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(NEEDED_INITIAL_VALUE);
        assertEquals(mFOTAErrorStore.isErrorStored(), expectedValue);
    }
}
